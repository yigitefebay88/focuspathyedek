import Foundation
import PDFKit

final class LibraryService {
    static let shared = LibraryService()

    private let session: URLSession
    private let googleBooksURL = "https://www.googleapis.com/books/v1/volumes"

    private init() {
        let config = URLSessionConfiguration.default
        config.timeoutIntervalForRequest = 15
        self.session = URLSession(configuration: config)
    }

    func searchInternetBooks(query: String, completion: @escaping (Result<[InternetBookResult], Error>) -> Void) {
        guard let encodedQuery = query.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed),
              let url = URL(string: "\(googleBooksURL)?q=\(encodedQuery)&maxResults=20&printType=books") else {
            completion(.success([]))
            return
        }

        session.dataTask(with: url) { data, _, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            guard let data = data,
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
}
