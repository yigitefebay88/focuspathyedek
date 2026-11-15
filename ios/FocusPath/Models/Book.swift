import Foundation
import SwiftData

enum BookFileType: String, Codable {
    case pdf
    case epub
    case txt
    case unknown

    var icon: String {
        switch self {
        case .pdf: return "doc.richtext"
        case .epub: return "book.closed"
        case .txt: return "doc.text"
        case .unknown: return "doc"
        }
    }
}

@Model
final class Book {
    var id: UUID
    var title: String
    var author: String
    var filePath: String
    var fileType: String
    var fileSize: Int64
    var coverPath: String?
    var category: String
    var tags: String
    var totalPages: Int
    var currentPage: Int
    var lastOpenedAt: Date?
    var addedAt: Date
    var summary: String
    var rating: Int
    var textContent: String

    init(title: String = "", author: String = "", filePath: String = "", fileType: BookFileType = .unknown,
         fileSize: Int64 = 0, coverPath: String? = nil, category: String = "Genel",
         tags: String = "", totalPages: Int = 0, currentPage: Int = 0,
         textContent: String = "") {
        self.id = UUID()
        self.title = title
        self.author = author
        self.filePath = filePath
        self.fileType = fileType.rawValue
        self.fileSize = fileSize
        self.coverPath = coverPath
        self.category = category
        self.tags = tags
        self.totalPages = totalPages
        self.currentPage = currentPage
        self.lastOpenedAt = nil
        self.addedAt = Date()
        self.summary = ""
        self.rating = 0
        self.textContent = textContent
    }

    var bookFileType: BookFileType {
        BookFileType(rawValue: fileType) ?? .unknown
    }

    var progress: Double {
        guard totalPages > 0 else { return 0 }
        return Double(currentPage) / Double(totalPages)
    }

    var formattedSize: String {
        let formatter = ByteCountFormatter()
        formatter.allowedUnits = [.useMB, .useKB]
        formatter.countStyle = .file
        return formatter.string(fromByteCount: fileSize)
    }
}

struct InternetBookResult: Identifiable, Codable {
    let id: String
    let title: String
    let authors: [String]
    let thumbnail: String?
    let previewLink: String?
    let pageCount: Int?
    let publishYear: String?
    let pdfDownloadLink: String?
    let epubDownloadLink: String?
    var txtDownloadLink: String? = nil
    var archiveIds: [String]? = nil
}

extension Book {
    var fileURL: URL? {
        guard !filePath.isEmpty else { return nil }

        let url: URL
        if filePath.hasPrefix("file://"), let parsed = URL(string: filePath) {
            url = parsed
        } else {
            url = URL(fileURLWithPath: filePath)
        }

        if FileManager.default.fileExists(atPath: url.path) {
            return url
        }

        let fallback = LibraryService.booksDirectory().appendingPathComponent(url.lastPathComponent)
        if FileManager.default.fileExists(atPath: fallback.path) {
            return fallback
        }

        return nil
    }
}
