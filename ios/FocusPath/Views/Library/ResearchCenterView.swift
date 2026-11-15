import SwiftUI
import PhotosUI
import SafariServices
import PDFKit

struct ResearchCenterView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    var embedded: Bool = false
    @State private var topic = ""
    @State private var result = ""
    @State private var isLoading = false
    @State private var history: [String] = []

    var body: some View {
        Group {
            if embedded {
                content
            } else {
                NavigationStack {
                    content
                        .navigationTitle(L.tt("AI Araştırma Merkezi", "AI Research Center"))
                        .navigationBarTitleDisplayMode(.inline)
                        .toolbar {
                            ToolbarItem(placement: .navigationBarLeading) {
                                Button(L.tt("Kapat", "Close")) { dismiss() }
                                    .foregroundColor(.terminalGreen)
                            }
                        }
                }
            }
        }
    }

    private var content: some View {
        Group {
            if embedded {
                embeddedContent
            } else {
                ZStack {
                    Color.darkBackground.ignoresSafeArea()
                    ScrollView {
                        scrollContent
                            .padding(.horizontal, 12)
                    }
                }
            }
        }
    }

    private var embeddedContent: some View {
        scrollContent
    }

    private var scrollContent: some View {
        VStack(spacing: 12) {
            headerCard
            searchSection
            if isLoading {
                loadingCard
            } else if !result.isEmpty {
                resultCard
            }
            if !history.isEmpty {
                historySection
            }
            Spacer().frame(height: 20)
        }
        .padding(.top, embedded ? 4 : 0)
    }

    private var headerCard: some View {
        VStack(spacing: 8) {
            Image(systemName: "brain.head.profile.fill")
                .font(.system(size: embedded ? 28 : 40))
                .foregroundColor(.terminalGreen)
            Text(L.tt("YİME Araştırma", "DEEP Research"))
                .font(.system(size: embedded ? 14 : 18, weight: .bold))
                .foregroundColor(.white)
            if !embedded {
                Text(L.tt("Her konuda detaylı araştırma yap. AI destekli özet, kaynak ve öneriler.", "Do in-depth research on any topic. AI-powered summary, sources and suggestions."))
                    .font(.system(size: 12))
                    .foregroundColor(.dimText)
                    .multilineTextAlignment(.center)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, embedded ? 8 : 12)
        .padding(.horizontal, 12)
        .background(Color.surfaceColor)
        .cornerRadius(12)
    }

    private var searchSection: some View {
        VStack(spacing: 10) {
            HStack {
                TextField("Araştırma konusu...", text: $topic)
                    .foregroundColor(.white)
                    .padding(12)
                    .background(Color.surfaceColor)
                    .cornerRadius(10)
                Button {
                    performResearch()
                } label: {
                    Image(systemName: "magnifyingglass")
                        .font(.system(size: 18))
                        .foregroundColor(.black)
                        .padding(12)
                        .background(Color.terminalGreen)
                        .cornerRadius(10)
                }
                .disabled(topic.isEmpty || isLoading)
            }

            HStack(spacing: 8) {
                ForEach(["Verimlilik", "Odaklanma", "Uyku"], id: \.self) { suggestion in
                    Button {
                        topic = suggestion
                        performResearch()
                    } label: {
                        Text(researchSuggestionDisplayName(suggestion))
                            .font(.system(size: 12))
                            .foregroundColor(.terminalGreen)
                            .padding(.horizontal, 12)
                            .padding(.vertical, 6)
                            .background(Color.terminalGreen.opacity(0.1))
                            .cornerRadius(16)
                    }
                }
            }
        }
    }

    private var loadingCard: some View {
        VStack(spacing: 12) {
            ProgressView().tint(.terminalGreen).scaleEffect(1.2)
            Text(L.tt("AI araştırıyor...", "AI is researching..."))
                .font(.system(size: 14))
                .foregroundColor(.dimText)
        }
        .frame(maxWidth: .infinity)
        .padding(30)
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var resultCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Image(systemName: "doc.text.fill")
                    .foregroundColor(.terminalGreen)
                Text(L.tt("Araştırma Sonucu", "Research Result"))
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundColor(.white)
                Spacer()
                Button {
                    UIPasteboard.general.string = result
                } label: {
                    Image(systemName: "doc.on.doc")
                        .font(.system(size: 14))
                        .foregroundColor(.terminalGreen)
                }
            }
            Text(result)
                .font(.system(size: 14))
                .foregroundColor(.white)
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var historySection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(L.tt("Geçmiş", "History"))
                .font(.system(size: 14, weight: .semibold))
                .foregroundColor(.dimText)
            ForEach(history, id: \.self) { item in
                Button {
                    topic = item
                    performResearch()
                } label: {
                    HStack {
                        Image(systemName: "clock.arrow.circlepath")
                            .font(.system(size: 12))
                            .foregroundColor(.dimText)
                        Text(item)
                            .font(.system(size: 13))
                            .foregroundColor(.white)
                        Spacer()
                    }
                    .padding(10)
                    .background(Color.cardBackground)
                    .cornerRadius(8)
                }
            }
        }
    }

    private func performResearch() {
        let topicText = topic.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !topicText.isEmpty else { return }

        result = ""
        isLoading = true

        appVM.researchTopic(topicText) { result in
            isLoading = false
            switch result {
            case .success(let text):
                self.result = text
                history.insert(topicText, at: 0)
                if history.count > 10 { history.removeLast() }
            case .failure(let error):
                self.result = L.f("Hata: %@", "Error: %@", error.localizedDescription)
            }
        }
    }
}

private func researchSuggestionDisplayName(_ suggestion: String) -> String {
    switch suggestion {
    case "Verimlilik": return L.tt("Verimlilik", "Productivity")
    case "Odaklanma": return L.tt("Odaklanma", "Focus")
    case "Uyku": return L.tt("Uyku", "Sleep")
    default: return suggestion
    }
}

struct VisualSearchView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var showCamera = false
    @State private var showPhotoPicker = false
    @State private var showCameraUnavailable = false
    @State private var showBookSearch = false
    @State private var photoItem: PhotosPickerItem?
    @State private var selectedImage: UIImage?
    @State private var result: VisualSearchResult?
    @State private var isLoading = false
    @State private var errorText = ""

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 20) {
                    headerCard
                    imagePreview
                    actionButtons
                    if isLoading {
                        ProgressView().tint(.terminalGreen)
                    } else if let result = result {
                        resultCard(result)
                    }
                    if !errorText.isEmpty {
                        Text(errorText)
                            .font(.system(size: 12))
                            .foregroundColor(.accentRed)
                            .multilineTextAlignment(.center)
                    }
                    Spacer()
                }
                .padding()
            }
            .navigationTitle(L.tt("Görsel Arama", "Visual Search"))
            .navigationBarTitleDisplayMode(.inline)
            .photosPicker(isPresented: $showPhotoPicker, selection: $photoItem, matching: .images)
            .fullScreenCover(isPresented: $showCamera) {
                CameraImagePicker { image in
                    selectedImage = image
                    analyze(image)
                }
                .ignoresSafeArea()
            }
            .alert(L.tt("Kamera bu cihazda kullanılamıyor.", "Camera is not available on this device."), isPresented: $showCameraUnavailable) {
                Button(L.tt("Tamam", "OK"), role: .cancel) {}
            }
            .sheet(isPresented: $showBookSearch) {
                InternetBookSearchView(initialQuery: result?.searchQuery ?? "")
            }
            .onChange(of: photoItem) { _, newItem in
                guard let newItem else { return }
                Task {
                    guard let data = try? await newItem.loadTransferable(type: Data.self),
                          let image = UIImage(data: data) else { return }
                    await MainActor.run {
                        selectedImage = image
                        analyze(image)
                    }
                }
            }
        }
    }

    private var headerCard: some View {
        VStack(spacing: 8) {
            Image(systemName: "eye.circle.fill")
                .font(.system(size: 36))
                .foregroundColor(.accentCyan)
            Text(L.tt("Görsel Arama", "Visual Search"))
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.white)
            Text(L.tt("Bir görsel yükle, AI analiz etsin", "Upload an image and let AI analyze it"))
                .font(.system(size: 12))
                .foregroundColor(.dimText)
        }
    }

    private var imagePreview: some View {
        Group {
            if let image = selectedImage {
                Image(uiImage: image)
                    .resizable()
                    .scaledToFit()
                    .frame(maxHeight: 200)
                    .cornerRadius(12)
            } else {
                ZStack {
                    RoundedRectangle(cornerRadius: 12)
                        .fill(Color.surfaceColor)
                        .frame(height: 150)
                    VStack(spacing: 8) {
                        Image(systemName: "photo.on.rectangle.angled")
                            .font(.system(size: 32))
                            .foregroundColor(.dimText)
                        Text(L.tt("Görsel seç", "Select an image"))
                            .font(.system(size: 13))
                            .foregroundColor(.dimText)
                    }
                }
            }
        }
    }

    private var actionButtons: some View {
        HStack(spacing: 12) {
            Button {
                if UIImagePickerController.isSourceTypeAvailable(.camera) {
                    showCamera = true
                } else {
                    showCameraUnavailable = true
                }
            } label: {
                VStack(spacing: 6) {
                    Image(systemName: "camera.fill")
                    Text(L.tt("Kamera", "Camera"))
                }
                .font(.system(size: 13, weight: .medium))
                .foregroundColor(.white)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 14)
                .background(Color.surfaceColor)
                .cornerRadius(12)
            }
            Button { showPhotoPicker = true } label: {
                VStack(spacing: 6) {
                    Image(systemName: "photo.fill")
                    Text(L.tt("Galeri", "Gallery"))
                }
                .font(.system(size: 13, weight: .medium))
                .foregroundColor(.white)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 14)
                .background(Color.surfaceColor)
                .cornerRadius(12)
            }
        }
    }

    private func resultCard(_ result: VisualSearchResult) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Text(L.tt("Tür:", "Type:"))
                    .font(.system(size: 13))
                    .foregroundColor(.dimText)
                Text(result.kind)
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundColor(.terminalGreen)
            }
            if !result.title.isEmpty {
                Text(result.title)
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundColor(.white)
            }
            if let author = result.author, !author.isEmpty {
                Text(L.f("Yazar: %@", "Author: %@", author))
                    .font(.system(size: 13))
                    .foregroundColor(.dimText)
            }
            Text(result.description)
                .font(.system(size: 13))
                .foregroundColor(.white)
            if !result.searchQuery.isEmpty {
                Button {
                    showBookSearch = true
                } label: {
                    Text(L.tt("Bu kitabı internette ara", "Search this online"))
                        .font(.system(size: 12, weight: .medium))
                        .foregroundColor(.terminalGreen)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 8)
                        .background(Color.terminalGreen.opacity(0.1))
                        .cornerRadius(8)
                }
            }
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private func analyze(_ image: UIImage) {
        errorText = ""
        result = nil
        isLoading = true

        let payload = downscaledImage(image, maxDimension: 1024).jpegData(compressionQuality: 0.7) ?? Data()

        GeminiService.shared.visualSearch(imageData: payload) { res in
            DispatchQueue.main.async {
                isLoading = false
                switch res {
                case .success(let value):
                    result = value
                case .failure(let error):
                    if let geminiError = error as? GeminiError, case .notConfigured = geminiError {
                        errorText = L.tt("Gemini API anahtarı ayarlı değil. Ayarlar'dan ekleyebilirsin.", "Gemini API key is not set. You can add it in Settings.")
                    } else {
                        errorText = L.f("Analiz başarısız: %@", "Analysis failed: %@", error.localizedDescription)
                    }
                }
            }
        }
    }

    private func downscaledImage(_ image: UIImage, maxDimension: CGFloat) -> UIImage {
        let size = image.size
        let largest = max(size.width, size.height)
        guard largest > maxDimension else { return image }
        let scale = maxDimension / largest
        let newSize = CGSize(width: size.width * scale, height: size.height * scale)
        let renderer = UIGraphicsImageRenderer(size: newSize)
        return renderer.image { _ in
            image.draw(in: CGRect(origin: .zero, size: newSize))
        }
    }
}

struct InternetBookSearchView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    var initialQuery: String = ""
    @State private var query = ""
    @State private var results: [InternetBookResult] = []
    @State private var isLoading = false
    @State private var searched = false
    @State private var errorText = ""
    @State private var downloadingId: String?
    @State private var readerBook: Book?
    @State private var safariItem: SafariItem?
    @State private var alertMessage = ""
    @State private var showAlert = false

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 0) {
                    searchBar
                    if isLoading {
                        Spacer()
                        ProgressView().tint(.terminalGreen)
                        Spacer()
                    } else if results.isEmpty {
                        Spacer()
                        VStack(spacing: 12) {
                            Image(systemName: "magnifyingglass.circle")
                                .font(.system(size: 40))
                                .foregroundColor(.dimText)
                            if searched {
                                Text(errorText.isEmpty ? L.tt("Sonuç bulunamadı.", "No results found.") : errorText)
                                    .font(.system(size: 14))
                                    .foregroundColor(.dimText)
                                    .multilineTextAlignment(.center)
                            } else {
                                Text(L.tt("Kitap ara...", "Search books..."))
                                    .font(.system(size: 14))
                                    .foregroundColor(.dimText)
                            }
                        }
                        Spacer()
                    } else {
                        ScrollView {
                            LazyVStack(spacing: 10) {
                                ForEach(results) { book in
                                    internetBookCard(book)
                                }
                            }
                            .padding()
                        }
                    }
                }
            }
            .navigationTitle(L.tt("İnternet Kitapları", "Internet Books"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.tt("Kapat", "Close")) { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
            .onAppear {
                if query.isEmpty && !initialQuery.isEmpty {
                    query = initialQuery
                    search()
                }
            }
            .sheet(item: $safariItem) { item in
                SafariView(url: item.url)
                    .ignoresSafeArea()
            }
            .fullScreenCover(item: $readerBook) { book in
                BookReaderView(book: book)
            }
            .alert(L.tt("İndirilemedi", "Download Failed"), isPresented: $showAlert) {
                Button(L.tt("Tamam", "OK"), role: .cancel) {}
            } message: {
                Text(alertMessage)
            }
        }
    }

    private var searchBar: some View {
        HStack {
            TextField(L.tt("Kitap adı veya yazar...", "Book title or author..."), text: $query)
                .foregroundColor(.white)
                .padding(12)
                .background(Color.surfaceColor)
                .cornerRadius(10)
                .submitLabel(.search)
                .onSubmit { search() }
            Button {
                search()
            } label: {
                Image(systemName: "magnifyingglass")
                    .foregroundColor(.black)
                    .padding(12)
                    .background(Color.terminalGreen)
                    .cornerRadius(10)
            }
        }
        .padding()
    }

    private func internetBookCard(_ book: InternetBookResult) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 12) {
                if let thumbnail = book.thumbnail, let url = URL(string: thumbnail) {
                    AsyncImage(url: url) { image in
                        image.resizable().scaledToFit()
                    } placeholder: {
                        Color.surfaceColor
                    }
                    .frame(width: 50, height: 70)
                    .cornerRadius(4)
                } else {
                    ZStack {
                        Color.surfaceColor
                            .frame(width: 50, height: 70)
                            .cornerRadius(4)
                        Image(systemName: "book.closed")
                            .foregroundColor(.dimText)
                    }
                }

                VStack(alignment: .leading, spacing: 4) {
                    Text(book.title)
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundColor(.white)
                        .lineLimit(2)
                    Text(book.authors.joined(separator: ", "))
                        .font(.system(size: 12))
                        .foregroundColor(.dimText)
                    HStack(spacing: 8) {
                        if let year = book.publishYear {
                            Label(year, systemImage: "calendar")
                                .font(.system(size: 10))
                                .foregroundColor(.dimText)
                        }
                        if let pages = book.pageCount {
                            Label(L.f("%d s", "%d p", pages), systemImage: "book")
                                .font(.system(size: 10))
                                .foregroundColor(.dimText)
                        }
                    }
                }
                Spacer()
            }

            if book.pdfDownloadLink != nil || book.txtDownloadLink != nil {
                Button {
                    download(book)
                } label: {
                    HStack(spacing: 8) {
                        if downloadingId == book.id {
                            ProgressView()
                                .tint(.black)
                            Text(L.tt("İndiriliyor...", "Downloading..."))
                        } else {
                            Image(systemName: "arrow.down.circle.fill")
                            Text(L.tt("İndir ve Oku", "Download & Read"))
                        }
                    }
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 8)
                    .background(Color.terminalGreen)
                    .cornerRadius(8)
                }
                .disabled(downloadingId != nil)
            } else {
                Text(L.tt("Telif nedeniyle ücretsiz indirilemiyor", "Not freely downloadable due to copyright"))
                    .font(.system(size: 10))
                    .foregroundColor(.dimText)
            }

            if let preview = book.previewLink, let url = URL(string: preview) {
                Button {
                    safariItem = SafariItem(url: url)
                } label: {
                    Text(L.tt("Önizleme Aç", "Open Preview"))
                        .font(.system(size: 12, weight: .medium))
                        .foregroundColor(.terminalGreen)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 8)
                        .background(Color.terminalGreen.opacity(0.1))
                        .cornerRadius(8)
                }
            }
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(12)
    }

    private func download(_ result: InternetBookResult) {
        guard downloadingId == nil else { return }
        downloadingId = result.id

        LibraryService.shared.downloadBook(result) { res in
            DispatchQueue.main.async {
                downloadingId = nil
                switch res {
                case .success(let url):
                    let book = makeBook(result, url: url)
                    appVM.addBook(book)
                    readerBook = book
                case .failure(let error):
                    alertMessage = error.localizedDescription
                    showAlert = true
                }
            }
        }
    }

    private func makeBook(_ result: InternetBookResult, url: URL) -> Book {
        let ext = url.pathExtension.lowercased()
        let fileType: BookFileType
        switch ext {
        case "pdf": fileType = .pdf
        case "epub": fileType = .epub
        case "txt": fileType = .txt
        default: fileType = .unknown
        }

        let attributes = (try? FileManager.default.attributesOfItem(atPath: url.path)) ?? [:]
        let fileSize = (attributes[.size] as? Int64) ?? 0

        var textContent = ""
        if fileType == .txt {
            textContent = LibraryService.shared.extractTextFromTXT(at: url) ?? ""
        } else if fileType == .pdf {
            textContent = LibraryService.shared.extractTextFromPDF(at: url) ?? ""
        }

        let book = Book(
            title: result.title,
            author: result.authors.joined(separator: ", "),
            filePath: url.path,
            fileType: fileType,
            fileSize: fileSize,
            textContent: textContent
        )

        if fileType == .pdf, let pdfDoc = PDFDocument(url: url) {
            book.totalPages = pdfDoc.pageCount
        }

        return book
    }

    private func search() {
        let q = query.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !q.isEmpty else { return }

        isLoading = true
        results = []
        errorText = ""

        LibraryService.shared.searchInternetBooks(query: q) { result in
            DispatchQueue.main.async {
                isLoading = false
                searched = true
                switch result {
                case .success(let books):
                    results = books
                case .failure(let error):
                    results = []
                    errorText = L.f("Hata: %@", "Error: %@", error.localizedDescription)
                }
            }
        }
    }
}

struct SafariItem: Identifiable {
    let id = UUID()
    let url: URL
}

struct SafariView: UIViewControllerRepresentable {
    let url: URL

    func makeUIViewController(context: Context) -> SFSafariViewController {
        SFSafariViewController(url: url)
    }

    func updateUIViewController(_ uiViewController: SFSafariViewController, context: Context) {}
}

struct CameraImagePicker: UIViewControllerRepresentable {
    @Environment(\.dismiss) private var dismiss
    var onImage: (UIImage) -> Void

    func makeUIViewController(context: Context) -> UIImagePickerController {
        let picker = UIImagePickerController()
        picker.sourceType = .camera
        picker.delegate = context.coordinator
        return picker
    }

    func updateUIViewController(_ uiViewController: UIImagePickerController, context: Context) {}

    func makeCoordinator() -> Coordinator {
        Coordinator(self)
    }

    final class Coordinator: NSObject, UIImagePickerControllerDelegate, UINavigationControllerDelegate {
        private let parent: CameraImagePicker

        init(_ parent: CameraImagePicker) {
            self.parent = parent
        }

        func imagePickerController(_ picker: UIImagePickerController, didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey: Any]) {
            if let image = info[.originalImage] as? UIImage {
                parent.onImage(image)
            }
            parent.dismiss()
        }

        func imagePickerControllerDidCancel(_ picker: UIImagePickerController) {
            parent.dismiss()
        }
    }
}
