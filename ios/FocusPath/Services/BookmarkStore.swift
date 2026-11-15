import Foundation

enum BookmarkStore {
    static func key(for book: Book) -> String {
        "book_bookmarks_\(book.id.uuidString)"
    }

    static func all(for book: Book) -> [Int] {
        let values = UserDefaults.standard.array(forKey: key(for: book)) as? [Int] ?? []
        return Array(Set(values)).sorted()
    }

    static func contains(_ page: Int, in book: Book) -> Bool {
        all(for: book).contains(page)
    }

    @discardableResult
    static func toggle(_ page: Int, in book: Book) -> [Int] {
        var values = all(for: book)
        if let index = values.firstIndex(of: page) {
            values.remove(at: index)
        } else {
            values.append(page)
        }
        values = Array(Set(values)).sorted()
        UserDefaults.standard.set(values, forKey: key(for: book))
        return values
    }
}
