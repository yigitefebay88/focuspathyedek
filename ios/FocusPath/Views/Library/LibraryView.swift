import SwiftUI
import UniformTypeIdentifiers
import PDFKit

struct LibraryView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var showImport = false
    @State private var showInternetSearch = false
    @State private var showResearch = false
    @State private var showVisualSearch = false
    @State private var searchText = ""
    @State private var selectedBook: Book?

    var filteredBooks: [Book] {
        if searchText.isEmpty {
            return appVM.books
        }
        return appVM.books.filter {
            $0.title.localizedCaseInsensitiveContains(searchText) ||
            $0.author.localizedCaseInsensitiveContains(searchText)
        }
    }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 16) {
                        actionGrid
                        searchBar

                        if filteredBooks.isEmpty {
                            emptyState
                        } else {
                            bookList
                        }
                        Spacer().frame(height: 30)
                    }
                    .padding()
                }
            }
            .navigationTitle(L.tt("Kütüphane", "Library"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button { dismiss() } label: {
                        Image(systemName: "xmark.circle.fill")
                            .font(.system(size: 20))
                    }
                    .foregroundColor(.terminalGreen)
                }
            }
            .sheet(isPresented: $showImport) {
                DocumentPickerView { url in
                    importBook(from: url)
                }
            }
            .sheet(isPresented: $showInternetSearch) {
                InternetBookSearchView()
            }
            .sheet(isPresented: $showVisualSearch) {
                VisualSearchView()
            }
            .sheet(item: $selectedBook) { book in
                BookReaderView(book: book)
            }
        }
    }

    private var actionGrid: some View {
        LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
            actionButton(icon: "square.and.arrow.down", title: L.tt("Kitap İçe Aktar", "Import Book"), color: .accentBlue) {
                showImport = true
            }
            actionButton(icon: "magnifyingglass", title: L.tt("İnternette Ara", "Search Online"), color: .accentYellow) {
                showInternetSearch = true
            }
            actionButton(icon: "brain.head.profile", title: L.tt("AI Araştırma", "AI Research"), color: .terminalGreen) {
                appVM.showResearch = true
            }
            actionButton(icon: "eye.circle", title: L.tt("Görsel Arama", "Visual Search"), color: .accentCyan) {
                showVisualSearch = true
            }
        }
    }

    private func actionButton(icon: String, title: String, color: Color, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 10) {
                ZStack {
                    Circle()
                        .fill(color.opacity(0.15))
                        .frame(width: 48, height: 48)
                    Image(systemName: icon)
                        .font(.system(size: 20))
                        .foregroundColor(color)
                }
                Text(title)
                    .font(.system(size: 12, weight: .medium))
                    .foregroundColor(.white)
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, 16)
            .background(Color.surfaceColor)
            .cornerRadius(14)
        }
    }

    private var searchBar: some View {
        HStack {
            Image(systemName: "magnifyingglass")
                .foregroundColor(.dimText)
            TextField(L.tt("Kitap ara...", "Search books..."), text: $searchText)
                .foregroundColor(.white)
        }
        .padding(12)
        .background(Color.surfaceColor)
        .cornerRadius(12)
    }

    private var emptyState: some View {
        VStack(spacing: 12) {
            Image(systemName: "books.vertical.fill")
                .font(.system(size: 48))
                .foregroundColor(.terminalGreen.opacity(0.3))
            Text(L.tt("Kütüphane boş", "Library is empty"))
                .font(.system(size: 16))
                .foregroundColor(.dimText)
            Text(L.tt("Kitap içe aktar veya internette ara", "Import a book or search online"))
                .font(.system(size: 13))
                .foregroundColor(.dimText)
        }
        .padding(.top, 40)
    }

    private var bookList: some View {
        VStack(spacing: 10) {
            ForEach(filteredBooks) { book in
                Button { selectedBook = book } label: {
                    HStack(spacing: 14) {
                        ZStack {
                            RoundedRectangle(cornerRadius: 6)
                                .fill(Color.surfaceColor)
                                .frame(width: 50, height: 70)
                            Image(systemName: book.bookFileType.icon)
                                .font(.system(size: 20))
                                .foregroundColor(.terminalGreen)
                        }
                        VStack(alignment: .leading, spacing: 4) {
                            Text(book.title)
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundColor(.white)
                                .lineLimit(2)
                            if !book.author.isEmpty {
                                Text(book.author)
                                    .font(.system(size: 12))
                                    .foregroundColor(.dimText)
                            }
                            HStack(spacing: 8) {
                                if book.totalPages > 0 {
                                    Text(L.f("Sayfa %d/%d", "Page %d/%d", book.currentPage, book.totalPages))
                                        .font(.system(size: 11))
                                        .foregroundColor(.terminalGreen)
                                }
                                if !book.summary.isEmpty {
                                    Image(systemName: "sparkles")
                                        .font(.system(size: 10))
                                        .foregroundColor(.accentYellow)
                                }
                            }
                        }
                        Spacer()
                        if book.progress > 0 {
                            CircularProgressView(progress: book.progress)
                                .frame(width: 32, height: 32)
                        }
                    }
                    .padding(12)
                    .background(Color.surfaceColor)
                    .cornerRadius(12)
                }
                .contextMenu {
                    if let url = book.fileURL {
                        ShareLink(item: url) {
                            Label(L.tt("Paylaş", "Share"), systemImage: "square.and.arrow.up")
                        }
                    }
                    Button(L.tt("Sil", "Delete"), role: .destructive) {
                        appVM.deleteBook(book)
                    }
                }
            }
        }
    }

    private func importBook(from url: URL) {
        let securityScope = url.startAccessingSecurityScopedResource()
        defer {
            if securityScope {
                url.stopAccessingSecurityScopedResource()
            }
        }

        guard let localURL = LibraryService.shared.importLocalFile(url) else { return }

        let title = localURL.deletingPathExtension().lastPathComponent
        let ext = localURL.pathExtension.lowercased()
        let fileType: BookFileType
        switch ext {
        case "pdf": fileType = .pdf
        case "epub": fileType = .epub
        case "txt": fileType = .txt
        default: fileType = .unknown
        }

        let attributes = (try? FileManager.default.attributesOfItem(atPath: localURL.path)) ?? [:]
        let fileSize = (attributes[.size] as? Int64) ?? 0

        var textContent = ""
        if fileType == .txt {
            textContent = LibraryService.shared.extractTextFromTXT(at: localURL) ?? ""
        } else if fileType == .pdf {
            textContent = LibraryService.shared.extractTextFromPDF(at: localURL) ?? ""
        }

        let book = Book(
            title: title,
            author: "",
            filePath: localURL.path,
            fileType: fileType,
            fileSize: fileSize,
            textContent: textContent
        )

        if fileType == .pdf {
            if let pdfDoc = PDFDocument(url: localURL) {
                book.totalPages = pdfDoc.pageCount
            }
        }

        appVM.addBook(book)
    }
}

struct CircularProgressView: View {
    let progress: Double

    var body: some View {
        ZStack {
            Circle()
                .stroke(Color.surfaceColor, lineWidth: 3)
            Circle()
                .trim(from: 0, to: progress)
                .stroke(Color.terminalGreen, style: StrokeStyle(lineWidth: 3, lineCap: .round))
                .rotationEffect(.degrees(-90))
            Text("\(Int(progress * 100))%")
                .font(.system(size: 9, weight: .bold))
                .foregroundColor(.terminalGreen)
        }
    }
}

struct DocumentPickerView: UIViewControllerRepresentable {
    let onPick: (URL) -> Void

    func makeUIViewController(context: Context) -> UIDocumentPickerViewController {
        let picker = UIDocumentPickerViewController(forOpeningContentTypes: [.pdf, .epub, .plainText, .text])
        picker.delegate = context.coordinator
        picker.allowsMultipleSelection = false
        return picker
    }

    func updateUIViewController(_ uiViewController: UIDocumentPickerViewController, context: Context) {}

    func makeCoordinator() -> Coordinator {
        Coordinator(onPick: onPick)
    }

    final class Coordinator: NSObject, UIDocumentPickerDelegate {
        let onPick: (URL) -> Void

        init(onPick: @escaping (URL) -> Void) {
            self.onPick = onPick
        }

        func documentPicker(_ controller: UIDocumentPickerViewController, didPickDocumentsAt urls: [URL]) {
            if let url = urls.first {
                onPick(url)
            }
        }
    }
}
