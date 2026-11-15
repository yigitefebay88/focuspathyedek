import Foundation
import PDFKit

final class LibraryService {
    static let shared = LibraryService()

    private let session: URLSession
    private let gutendexSession: URLSession
    private let downloadSession: URLSession
    private let googleBooksURL = "https://www.googleapis.com/books/v1/volumes"
    private let openLibraryURL = "https://openlibrary.org/search.json"
    private let gutendexURL = "https://gutendex.com/books/"

    private init() {
        let config = URLSessionConfiguration.default
        config.timeoutIntervalForRequest = 15
        self.session = URLSession(configuration: config)

        let gutendexConfig = URLSessionConfiguration.default
        gutendexConfig.timeoutIntervalForRequest = 12
        self.gutendexSession = URLSession(configuration: gutendexConfig)

        let downloadConfig = URLSessionConfiguration.default
        downloadConfig.timeoutIntervalForRequest = 120
        downloadConfig.timeoutIntervalForResource = 120
        self.downloadSession = URLSession(configuration: downloadConfig)
    }

    func searchInternetBooks(query: String, completion: @escaping (Result<[InternetBookResult], Error>) -> Void) {
        let group = DispatchGroup()
        var openLibraryBooks: [InternetBookResult] = []
        var gutendexBooks: [InternetBookResult] = []

        group.enter()
        searchOpenLibraryBooks(query: query) { result in
            if case .success(let books) = result {
                openLibraryBooks = books
            }
            group.leave()
        }

        group.enter()
        searchGutendexBooks(query: query) { result in
            if case .success(let books) = result {
                gutendexBooks = books
            }
            group.leave()
        }

        group.notify(queue: .global()) {
            let merged = openLibraryBooks + gutendexBooks
            guard !merged.isEmpty else {
                self.searchGoogleBooks(query: query, completion: completion)
                return
            }
            let downloadable = merged.filter { $0.pdfDownloadLink != nil || $0.txtDownloadLink != nil }
            let rest = merged.filter { $0.pdfDownloadLink == nil && $0.txtDownloadLink == nil }
            completion(.success(downloadable + rest))
        }
    }

    private func searchOpenLibraryBooks(query: String, completion: @escaping (Result<[InternetBookResult], Error>) -> Void) {
        var components = URLComponents(string: openLibraryURL)
        components?.queryItems = [
            URLQueryItem(name: "q", value: query),
            URLQueryItem(name: "limit", value: "20"),
            URLQueryItem(name: "fields", value: "key,title,author_name,first_publish_year,cover_i,ia,has_fulltext,number_of_pages_median,ebook_access")
        ]
        guard let url = components?.url else {
            completion(.success([]))
            return
        }

        session.dataTask(with: url) { data, response, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            guard let http = response as? HTTPURLResponse, http.statusCode == 200,
                  let data = data,
                  let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
                  let docs = json["docs"] as? [[String: Any]], !docs.isEmpty else {
                completion(.success([]))
                return
            }

            let books = docs.compactMap { doc -> InternetBookResult? in
                let key = doc["key"] as? String
                let title = doc["title"] as? String ?? ""
                guard !title.isEmpty || key != nil else { return nil }

                let authors = doc["author_name"] as? [String] ?? []
                let coverId = doc["cover_i"] as? Int
                let thumbnail = coverId.map { "https://covers.openlibrary.org/b/id/\($0)-M.jpg" }
                let publishYear = (doc["first_publish_year"] as? Int).map { String($0) }
                let pageCount = doc["number_of_pages_median"] as? Int
                let ia = doc["ia"] as? [String] ?? []
                let ebookAccess = doc["ebook_access"] as? String

                var pdfDownloadLink: String?
                var archiveIds: [String]?
                if ebookAccess == "public", let archiveId = ia.first, !archiveId.isEmpty {
                    pdfDownloadLink = "https://archive.org/download/\(archiveId)/\(archiveId).pdf"
                    archiveIds = Array(ia.prefix(3))
                }

                let previewLink: String?
                if let archiveId = ia.first, !archiveId.isEmpty {
                    previewLink = "https://archive.org/details/\(archiveId)"
                } else if let key = key, !key.isEmpty {
                    previewLink = "https://openlibrary.org\(key)"
                } else {
                    var searchComponents = URLComponents(string: "https://openlibrary.org/search")
                    searchComponents?.queryItems = [URLQueryItem(name: "q", value: title)]
                    previewLink = searchComponents?.url?.absoluteString
                }

                return InternetBookResult(
                    id: key ?? title,
                    title: title,
                    authors: authors,
                    thumbnail: thumbnail,
                    previewLink: previewLink,
                    pageCount: pageCount,
                    publishYear: publishYear,
                    pdfDownloadLink: pdfDownloadLink,
                    epubDownloadLink: nil,
                    archiveIds: archiveIds
                )
            }
            completion(.success(books))
        }.resume()
    }

    private func searchGutendexBooks(query: String, completion: @escaping (Result<[InternetBookResult], Error>) -> Void) {
        var components = URLComponents(string: gutendexURL)
        components?.queryItems = [URLQueryItem(name: "search", value: query)]
        guard let url = components?.url else {
            completion(.success([]))
            return
        }

        gutendexSession.dataTask(with: url) { data, response, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            guard let http = response as? HTTPURLResponse, http.statusCode == 200,
                  let data = data,
                  let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
                  let results = json["results"] as? [[String: Any]] else {
                completion(.success([]))
                return
            }

            let books = results.compactMap { item -> InternetBookResult? in
                guard let id = item["id"] as? Int else { return nil }
                let title = item["title"] as? String ?? ""
                guard !title.isEmpty else { return nil }

                let authors = (item["authors"] as? [[String: Any]] ?? []).compactMap { $0["name"] as? String }
                let formats = item["formats"] as? [String: Any] ?? [:]
                let txtLink = (formats["text/plain; charset=utf-8"] as? String)
                    ?? (formats.first { $0.key.hasPrefix("text/plain") }?.value as? String)
                let thumbnail = formats["image/jpeg"] as? String
                let epubLink = formats["application/epub+zip"] as? String

                return InternetBookResult(
                    id: "gutendex-\(id)",
                    title: title,
                    authors: authors,
                    thumbnail: thumbnail,
                    previewLink: "https://www.gutenberg.org/ebooks/\(id)",
                    pageCount: nil,
                    publishYear: nil,
                    pdfDownloadLink: nil,
                    epubDownloadLink: epubLink,
                    txtDownloadLink: txtLink
                )
            }
            completion(.success(books))
        }.resume()
    }

    private func searchGoogleBooks(query: String, completion: @escaping (Result<[InternetBookResult], Error>) -> Void) {
        guard let encodedQuery = query.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed),
              let url = URL(string: "\(googleBooksURL)?q=\(encodedQuery)&maxResults=20&printType=books") else {
            completion(.success([]))
            return
        }

        session.dataTask(with: url) { data, response, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            guard let http = response as? HTTPURLResponse, http.statusCode == 200,
                  let data = data,
                  let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
                  let items = json["items"] as? [[String: Any]] else {
                completion(.success([]))
                return
            }

            let books = items.compactMap { item -> InternetBookResult? in
                guard let id = item["id"] as? String,
                      let volumeInfo = item["volumeInfo"] as? [String: Any] else { return nil }

                let title = volumeInfo["title"] as? String ?? ""
                let authors = volumeInfo["authors"] as? [String] ?? []
                let imageLinks = volumeInfo["imageLinks"] as? [String: Any]
                let thumbnail = imageLinks?["thumbnail"] as? String
                let previewLink = volumeInfo["previewLink"] as? String
                let pageCount = volumeInfo["pageCount"] as? Int
                let publishedDate = volumeInfo["publishedDate"] as? String
                let accessInfo = item["accessInfo"] as? [String: Any]
                let pdf = accessInfo?["pdf"] as? [String: Any]
                let pdfLink = pdf?["downloadLink"] as? String
                let epub = accessInfo?["epub"] as? [String: Any]
                let epubLink = epub?["downloadLink"] as? String

                return InternetBookResult(
                    id: id,
                    title: title,
                    authors: authors,
                    thumbnail: thumbnail?.replacingOccurrences(of: "http://", with: "https://"),
                    previewLink: previewLink,
                    pageCount: pageCount,
                    publishYear: publishedDate?.prefix(4).description,
                    pdfDownloadLink: pdfLink,
                    epubDownloadLink: epubLink
                )
            }
            completion(.success(books))
        }.resume()
    }

    func extractTextFromTXT(at url: URL) -> String? {
        try? String(contentsOf: url, encoding: .utf8)
    }

    func extractTextFromPDF(at url: URL) -> String? {
        guard let document = PDFDocument(url: url) else { return nil }
        var text = ""
        let maxPages = min(document.pageCount, 100)
        for i in 0..<maxPages {
            if let page = document.page(at: i) {
                text += page.string ?? ""
            }
        }
        return text
    }

    static func booksDirectory() -> URL {
        let documents = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        let directory = documents.appendingPathComponent("Books", isDirectory: true)
        if !FileManager.default.fileExists(atPath: directory.path) {
            try? FileManager.default.createDirectory(at: directory, withIntermediateDirectories: true)
        }
        return directory
    }

    func importLocalFile(_ url: URL) -> URL? {
        let directory = Self.booksDirectory()
        var destination = directory.appendingPathComponent(url.lastPathComponent)
        if FileManager.default.fileExists(atPath: destination.path) {
            let base = url.deletingPathExtension().lastPathComponent
            let ext = url.pathExtension
            let suffix = UUID().uuidString.prefix(8)
            let name = ext.isEmpty ? "\(base)-\(suffix)" : "\(base)-\(suffix).\(ext)"
            destination = directory.appendingPathComponent(name)
        }
        do {
            try FileManager.default.copyItem(at: url, to: destination)
            return destination
        } catch {
            return nil
        }
    }

    func downloadBook(_ result: InternetBookResult, completion: @escaping (Result<URL, Error>) -> Void) {
        var pdfCandidates: [String] = []
        if let archiveIds = result.archiveIds {
            for archiveId in archiveIds where !archiveId.isEmpty {
                pdfCandidates.append("https://archive.org/download/\(archiveId)/\(archiveId).pdf")
            }
        }
        if let pdfLink = result.pdfDownloadLink, !pdfLink.isEmpty, !pdfCandidates.contains(pdfLink) {
            pdfCandidates.append(pdfLink)
        }

        downloadPDFCandidates(pdfCandidates, title: result.title, index: 0) { pdfResult in
            switch pdfResult {
            case .success(let url):
                completion(.success(url))
            case .failure:
                guard let txtLink = result.txtDownloadLink, let txtURL = URL(string: txtLink) else {
                    completion(.failure(self.downloadFailure()))
                    return
                }
                self.downloadText(txtURL, title: result.title, completion: completion)
            }
        }
    }

    private func downloadPDFCandidates(_ candidates: [String], title: String, index: Int,
                                       completion: @escaping (Result<URL, Error>) -> Void) {
        guard index < candidates.count else {
            completion(.failure(downloadFailure()))
            return
        }
        guard let url = URL(string: candidates[index]) else {
            downloadPDFCandidates(candidates, title: title, index: index + 1, completion: completion)
            return
        }

        downloadSession.downloadTask(with: url) { tempURL, response, error in
            guard error == nil,
                  let http = response as? HTTPURLResponse, http.statusCode == 200,
                  let tempURL = tempURL else {
                self.downloadPDFCandidates(candidates, title: title, index: index + 1, completion: completion)
                return
            }

            let contentType = (http.value(forHTTPHeaderField: "Content-Type") ?? "").lowercased()
            let isPDF = self.fileStartsWithPDF(tempURL) || contentType.contains("pdf")
            guard isPDF, let destination = self.destinationURL(title: title, extension: "pdf") else {
                self.downloadPDFCandidates(candidates, title: title, index: index + 1, completion: completion)
                return
            }

            do {
                try? FileManager.default.removeItem(at: destination)
                try FileManager.default.moveItem(at: tempURL, to: destination)
                completion(.success(destination))
            } catch {
                completion(.failure(error))
            }
        }.resume()
    }

    private func downloadText(_ url: URL, title: String, completion: @escaping (Result<URL, Error>) -> Void) {
        downloadSession.downloadTask(with: url) { tempURL, response, error in
            guard error == nil,
                  let http = response as? HTTPURLResponse, http.statusCode == 200,
                  let tempURL = tempURL,
                  let data = try? Data(contentsOf: tempURL),
                  let text = String(data: data, encoding: .utf8) ?? String(data: data, encoding: .isoLatin1),
                  let destination = self.destinationURL(title: title, extension: "txt") else {
                completion(.failure(self.downloadFailure()))
                return
            }

            do {
                try? FileManager.default.removeItem(at: destination)
                try text.write(to: destination, atomically: true, encoding: .utf8)
                completion(.success(destination))
            } catch {
                completion(.failure(error))
            }
        }.resume()
    }

    private func fileStartsWithPDF(_ url: URL) -> Bool {
        guard let handle = try? FileHandle(forReadingFrom: url) else { return false }
        defer { try? handle.close() }
        let data = handle.readData(ofLength: 4)
        return data == Data("%PDF".utf8)
    }

    private func destinationURL(title: String, extension ext: String) -> URL? {
        let directory = Self.booksDirectory()
        let sanitized = sanitizeFileName(title)
        let base = sanitized.isEmpty ? "book" : sanitized
        var url = directory.appendingPathComponent("\(base).\(ext)")
        if FileManager.default.fileExists(atPath: url.path) {
            let suffix = UUID().uuidString.prefix(8)
            url = directory.appendingPathComponent("\(base)-\(suffix).\(ext)")
        }
        return url
    }

    private func sanitizeFileName(_ value: String) -> String {
        let allowed = CharacterSet.alphanumerics.union(CharacterSet(charactersIn: " -"))
        let filtered = String(String.UnicodeScalarView(value.unicodeScalars.filter { allowed.contains($0) }))
        return String(filtered.trimmingCharacters(in: .whitespacesAndNewlines).prefix(60))
    }

    private func downloadFailure() -> Error {
        NSError(domain: "LibraryService", code: -1, userInfo: [
            NSLocalizedDescriptionKey: L.tt("Bu kitap indirilemedi. Telif nedeniyle ücretsiz sürümü olmayabilir.",
                                            "This book could not be downloaded. A free version may not exist due to copyright.")
        ])
    }
}
