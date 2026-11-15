import SwiftUI
import PDFKit

struct BookReaderView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    let book: Book

    @State private var showSummary = false
    @State private var showBookQA = false
    @State private var summaryText = ""
    @State private var isLoadingSummary = false
    @State private var qaInput = ""
    @State private var qaResponse = ""
    @State private var isLoadingQA = false
    @State private var bookmarks: [Int] = []
    @State private var requestedPage: Int?

    private var isBookmarked: Bool {
        bookmarks.contains(book.currentPage)
    }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 0) {
                    bookContent
                    bottomBar
                }
            }
            .navigationTitle(book.title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(L.tt("Kapat", "Close")) { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    HStack(spacing: 14) {
                        Button {
                            bookmarks = BookmarkStore.toggle(book.currentPage, in: book)
                        } label: {
                            Image(systemName: isBookmarked ? "bookmark.fill" : "bookmark")
                                .foregroundColor(isBookmarked ? .red : .terminalGreen)
                        }
                        if let url = book.fileURL {
                            ShareLink(item: url) {
                                Image(systemName: "square.and.arrow.up")
                                    .foregroundColor(.terminalGreen)
                            }
                        }
                        Menu {
                            Button { loadSummary() } label: {
                                Label(L.tt("AI Özet", "AI Summary"), systemImage: "sparkles")
                            }
                            Button { showBookQA = true } label: {
                                Label(L.tt("Kitaba Sor", "Ask the Book"), systemImage: "questionmark.bubble")
                            }
                            Menu {
                                if bookmarks.isEmpty {
                                    Text(L.tt("Ayraç yok", "No bookmarks"))
                                } else {
                                    ForEach(bookmarks, id: \.self) { page in
                                        Button(L.f("Sayfa %d", "Page %d", page + 1)) {
                                            requestedPage = page
                                        }
                                    }
                                }
                            } label: {
                                Label(L.tt("Ayraçlar", "Bookmarks"), systemImage: "bookmark")
                            }
                        } label: {
                            Image(systemName: "ellipsis.circle")
                        }
                    }
                }
            }
            .sheet(isPresented: $showSummary) {
                summarySheet
            }
            .sheet(isPresented: $showBookQA) {
                bookQASheet
            }
            .onAppear {
                bookmarks = BookmarkStore.all(for: book)
            }
        }
    }

    private var bookContent: some View {
        Group {
            switch book.bookFileType {
            case .pdf, .txt:
                PageCurlBookView(
                    book: book,
                    requestedPage: $requestedPage,
                    bookmarks: bookmarks,
                    onPageChange: { page in
                        book.currentPage = page
                        book.lastOpenedAt = Date()
                        appVM.dataManager.updateBook(book)
                    },
                    onPageCountChange: { count in
                        guard book.totalPages != count else { return }
                        book.totalPages = count
                        appVM.dataManager.updateBook(book)
                    },
                    onPageTurnStart: {
                        PageFlipSound.shared.play()
                    }
                )
            case .epub, .unknown:
                VStack(spacing: 16) {
                    Image(systemName: "doc.text.fill")
                        .font(.system(size: 48))
                        .foregroundColor(.dimText)
                    Text(L.tt("Bu format henüz desteklenmiyor", "This format is not supported yet"))
                        .font(.system(size: 15))
                        .foregroundColor(.dimText)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
            }
        }
    }

    private var bottomBar: some View {
        HStack {
            if book.totalPages > 0 {
                Text(L.f("Sayfa %d / %d", "Page %d / %d", book.currentPage + 1, book.totalPages))
                    .font(.system(size: 13))
                    .foregroundColor(.dimText)
                Spacer()
                if book.progress > 0 {
                    Text("%\(Int(book.progress * 100))")
                        .font(.system(size: 13, weight: .medium))
                        .foregroundColor(.terminalGreen)
                }
            } else {
                Spacer()
            }
        }
        .padding()
        .background(Color.surfaceColor)
    }

    private var summarySheet: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(alignment: .leading, spacing: 16) {
                        if isLoadingSummary {
                            VStack(spacing: 12) {
                                ProgressView().tint(.terminalGreen)
                                Text(L.tt("AI özet oluşturuyor...", "AI is generating a summary..."))
                                    .font(.system(size: 14))
                                    .foregroundColor(.dimText)
                            }
                            .frame(maxWidth: .infinity)
                            .padding(.top, 40)
                        } else if summaryText.isEmpty {
                            Text(L.tt("Özet yok. 'AI Özet' butonuna dokunarak oluşturun.", "No summary yet. Tap the 'AI Summary' button to create one."))
                                .font(.system(size: 14))
                                .foregroundColor(.dimText)
                                .padding()
                        } else {
                            Text(summaryText)
                                .font(.system(size: 15))
                                .foregroundColor(.white)
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle(L.tt("AI Kitap Özeti", "AI Book Summary"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.tt("Kapat", "Close")) { showSummary = false }
                        .foregroundColor(.terminalGreen)
                }
            }
        }
    }

    private var bookQASheet: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 0) {
                    ScrollView {
                        VStack(alignment: .leading, spacing: 12) {
                            if !qaResponse.isEmpty {
                                Text(qaResponse)
                                    .font(.system(size: 15))
                                    .foregroundColor(.white)
                                    .padding()
                                    .background(Color.surfaceColor)
                                    .cornerRadius(12)
                            }
                            if isLoadingQA {
                                HStack {
                                    ProgressView().tint(.terminalGreen)
                                    Text(L.tt("AI düşünüyor...", "AI is thinking..."))
                                        .font(.system(size: 14))
                                        .foregroundColor(.dimText)
                                }
                                .padding()
                            }
                        }
                        .padding()
                    }

                    HStack {
                        TextField(L.tt("Kitapla ilgili soru sor...", "Ask a question about the book..."), text: $qaInput)
                            .foregroundColor(.white)
                            .padding(12)
                            .background(Color.surfaceColor)
                            .cornerRadius(10)
                        Button {
                            askQuestion()
                        } label: {
                            Image(systemName: "paperplane.fill")
                                .font(.system(size: 18))
                                .foregroundColor(.terminalGreen)
                                .padding(12)
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle(L.tt("Kitaba Sor", "Ask the Book"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.tt("Kapat", "Close")) { showBookQA = false }
                        .foregroundColor(.terminalGreen)
                }
            }
        }
    }

    private func loadSummary() {
        if !book.summary.isEmpty {
            summaryText = book.summary
            showSummary = true
            return
        }

        isLoadingSummary = true
        showSummary = true

        appVM.summarizeBook(book) { result in
            isLoadingSummary = false
            switch result {
            case .success(let summary):
                summaryText = summary
            case .failure(let error):
                summaryText = L.f("Hata: %@", "Error: %@", error.localizedDescription)
            }
        }
    }

    private func askQuestion() {
        let question = qaInput.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !question.isEmpty else { return }

        qaResponse = ""
        isLoadingQA = true
        qaInput = ""

        appVM.askBookQuestion(book, question: question) { result in
            isLoadingQA = false
            switch result {
            case .success(let answer):
                qaResponse = answer
            case .failure(let error):
                qaResponse = L.f("Hata: %@", "Error: %@", error.localizedDescription)
            }
        }
    }
}

struct PageCurlBookView: UIViewControllerRepresentable {
    let book: Book
    @Binding var requestedPage: Int?
    let bookmarks: [Int]
    let onPageChange: (Int) -> Void
    let onPageCountChange: (Int) -> Void
    let onPageTurnStart: () -> Void

    func makeUIViewController(context: Context) -> CurlPageViewController {
        let controller = CurlPageViewController(
            transitionStyle: .pageCurl,
            navigationOrientation: .horizontal,
            options: [.spineLocation: UIPageViewController.SpineLocation.min.rawValue]
        )
        controller.isDoubleSided = false
        controller.dataSource = context.coordinator
        controller.delegate = context.coordinator
        controller.view.backgroundColor = UIColor(red: 0.969, green: 0.945, blue: 0.890, alpha: 1)
        controller.onLayout = { [weak coordinator = context.coordinator] size in
            coordinator?.layout(size: size)
        }
        context.coordinator.attach(controller)
        return controller
    }

    func updateUIViewController(_ uiView: CurlPageViewController, context: Context) {
        context.coordinator.parent = self
        context.coordinator.updateBookmarks(bookmarks)
        if let page = requestedPage {
            context.coordinator.go(to: page)
            DispatchQueue.main.async {
                requestedPage = nil
            }
        }
    }

    func makeCoordinator() -> Coordinator {
        Coordinator(self)
    }

    final class Coordinator: NSObject, UIPageViewControllerDataSource, UIPageViewControllerDelegate {
        var parent: PageCurlBookView
        private weak var controller: UIPageViewController?
        private var pageSize: CGSize = .zero
        private var pageCount = 0
        private var currentIndex = 0
        private var prepared = false
        private var pages: [String] = []
        private var pdfDocument: PDFDocument?
        private var bookmarkSet: Set<Int> = []
        private let imageCache = NSCache<NSNumber, UIImage>()

        init(_ parent: PageCurlBookView) {
            self.parent = parent
            super.init()
            imageCache.countLimit = 6
            currentIndex = max(parent.book.currentPage, 0)
        }

        func attach(_ controller: UIPageViewController) {
            self.controller = controller
        }

        func layout(size: CGSize) {
            guard size.width > 1, size.height > 1, let controller = controller else { return }
            if prepared && abs(size.width - pageSize.width) < 1 && abs(size.height - pageSize.height) < 1 {
                return
            }
            pageSize = size
            preparePages()
            prepared = true
            guard pageCount > 0 else { return }
            let start = min(max(currentIndex, 0), pageCount - 1)
            currentIndex = start
            controller.setViewControllers([pageViewController(at: start)], direction: .forward, animated: false, completion: nil)
        }

        func go(to index: Int) {
            guard let controller = controller, pageCount > 0 else { return }
            let target = min(max(index, 0), pageCount - 1)
            guard target != currentIndex else { return }
            let direction: UIPageViewController.NavigationDirection = target > currentIndex ? .forward : .reverse
            currentIndex = target
            controller.setViewControllers([pageViewController(at: target)], direction: direction, animated: true, completion: nil)
            parent.onPageChange(target)
        }

        func updateBookmarks(_ values: [Int]) {
            bookmarkSet = Set(values)
            if let current = controller?.viewControllers?.first as? BookPageViewController {
                current.setBookmarked(bookmarkSet.contains(current.index))
            }
        }

        private func preparePages() {
            switch parent.book.bookFileType {
            case .pdf:
                pdfDocument = parent.book.fileURL.flatMap { PDFDocument(url: $0) }
                pageCount = pdfDocument?.pageCount ?? 0
                imageCache.removeAllObjects()
            case .txt:
                pages = TextPaginator.paginate(parent.book.textContent, size: BookPageViewController.textAreaSize(for: pageSize))
                pageCount = pages.count
                let count = pageCount
                DispatchQueue.main.async { [weak self] in
                    self?.parent.onPageCountChange(count)
                }
            case .epub, .unknown:
                pageCount = 0
            }
        }

        private func pageViewController(at index: Int) -> BookPageViewController {
            var image: UIImage?
            var text: String?
            if parent.book.bookFileType == .pdf {
                image = pdfImage(at: index)
            } else if index < pages.count {
                text = pages[index]
            }
            return BookPageViewController(
                index: index,
                image: image,
                text: text,
                pageNumber: index + 1,
                totalPages: pageCount,
                bookmarked: bookmarkSet.contains(index)
            )
        }

        private func pdfImage(at index: Int) -> UIImage? {
            if let cached = imageCache.object(forKey: NSNumber(value: index)) {
                return cached
            }
            guard let document = pdfDocument, let page = document.page(at: index) else { return nil }
            let scale = UIScreen.main.scale
            let size = CGSize(width: max(pageSize.width, 1) * scale, height: max(pageSize.height, 1) * scale)
            let image = page.thumbnail(of: size, for: .mediaBox)
            imageCache.setObject(image, forKey: NSNumber(value: index))
            return image
        }

        func pageViewController(_ pageViewController: UIPageViewController,
                                viewControllerBefore viewController: UIViewController) -> UIViewController? {
            guard let page = viewController as? BookPageViewController, page.index > 0 else { return nil }
            return self.pageViewController(at: page.index - 1)
        }

        func pageViewController(_ pageViewController: UIPageViewController,
                                viewControllerAfter viewController: UIViewController) -> UIViewController? {
            guard let page = viewController as? BookPageViewController, page.index + 1 < pageCount else { return nil }
            return self.pageViewController(at: page.index + 1)
        }

        func pageViewController(_ pageViewController: UIPageViewController,
                                willTransitionTo pendingViewControllers: [UIViewController]) {
            parent.onPageTurnStart()
        }

        func pageViewController(_ pageViewController: UIPageViewController,
                                didFinishAnimating finished: Bool,
                                previousViewControllers: [UIViewController],
                                transitionCompleted completed: Bool) {
            guard completed,
                  let current = pageViewController.viewControllers?.first as? BookPageViewController else { return }
            currentIndex = current.index
            parent.onPageChange(current.index)
        }
    }
}

final class CurlPageViewController: UIPageViewController {
    var onLayout: ((CGSize) -> Void)?

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        onLayout?(view.bounds.size)
    }
}

final class BookPageViewController: UIViewController {
    static let horizontalInset: CGFloat = 26
    static let topInset: CGFloat = 40
    static let bottomInset: CGFloat = 46

    static func textAreaSize(for size: CGSize) -> CGSize {
        CGSize(width: max(size.width - horizontalInset * 2, 1),
               height: max(size.height - topInset - bottomInset, 1))
    }

    let index: Int
    private let image: UIImage?
    private let text: String?
    private let pageNumber: Int
    private let totalPages: Int
    private let imageView = UIImageView()
    private let textView = UITextView()
    private let pageLabel = UILabel()
    private let spineGradient = CAGradientLayer()
    private let ribbon = BookmarkRibbonView()

    init(index: Int, image: UIImage?, text: String?, pageNumber: Int, totalPages: Int, bookmarked: Bool) {
        self.index = index
        self.image = image
        self.text = text
        self.pageNumber = pageNumber
        self.totalPages = totalPages
        super.init(nibName: nil, bundle: nil)
        ribbon.isHidden = !bookmarked
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = UIColor(red: 0.969, green: 0.945, blue: 0.890, alpha: 1)

        spineGradient.colors = [
            UIColor(white: 0, alpha: 0.16).cgColor,
            UIColor(white: 0, alpha: 0.05).cgColor,
            UIColor(white: 0, alpha: 0).cgColor
        ]
        spineGradient.startPoint = CGPoint(x: 0, y: 0.5)
        spineGradient.endPoint = CGPoint(x: 1, y: 0.5)
        view.layer.addSublayer(spineGradient)

        imageView.contentMode = .scaleAspectFit
        imageView.image = image
        imageView.isHidden = image == nil
        view.addSubview(imageView)

        textView.backgroundColor = .clear
        textView.isEditable = false
        textView.isScrollEnabled = false
        textView.isSelectable = false
        textView.textContainerInset = .zero
        textView.textContainer.lineFragmentPadding = 5
        textView.attributedText = TextPaginator.attributedString(text ?? "")
        textView.isHidden = text == nil
        view.addSubview(textView)

        pageLabel.text = "\(pageNumber) / \(totalPages)"
        pageLabel.font = UIFont(name: "Georgia", size: 12) ?? UIFont.systemFont(ofSize: 12)
        pageLabel.textColor = UIColor(red: 0.45, green: 0.41, blue: 0.35, alpha: 1)
        pageLabel.textAlignment = .center
        view.addSubview(pageLabel)

        view.addSubview(ribbon)
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        let bounds = view.bounds
        spineGradient.frame = CGRect(x: 0, y: 0, width: 26, height: bounds.height)
        let area = Self.textAreaSize(for: bounds.size)
        let areaFrame = CGRect(x: Self.horizontalInset, y: Self.topInset, width: area.width, height: area.height)
        imageView.frame = areaFrame
        textView.frame = areaFrame
        pageLabel.frame = CGRect(x: Self.horizontalInset, y: bounds.height - Self.bottomInset + 12, width: area.width, height: 20)
        ribbon.frame = CGRect(x: bounds.width - 36, y: 0, width: 22, height: 46)
    }

    func setBookmarked(_ value: Bool) {
        ribbon.isHidden = !value
    }
}

final class BookmarkRibbonView: UIView {
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .clear
        isOpaque = false
        isUserInteractionEnabled = false
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func draw(_ rect: CGRect) {
        let width = rect.width
        let height = rect.height
        let path = UIBezierPath()
        path.move(to: CGPoint(x: 0, y: 0))
        path.addLine(to: CGPoint(x: width, y: 0))
        path.addLine(to: CGPoint(x: width, y: height))
        path.addLine(to: CGPoint(x: width / 2, y: height - 8))
        path.addLine(to: CGPoint(x: 0, y: height))
        path.close()
        UIColor(red: 0.78, green: 0.16, blue: 0.16, alpha: 1).setFill()
        path.fill()
    }
}

enum TextPaginator {
    static let font = UIFont(name: "Georgia", size: 18) ?? UIFont.systemFont(ofSize: 18)

    static func attributes() -> [NSAttributedString.Key: Any] {
        let paragraph = NSMutableParagraphStyle()
        paragraph.lineSpacing = 4
        return [
            .font: font,
            .foregroundColor: UIColor(red: 0.16, green: 0.14, blue: 0.12, alpha: 1),
            .paragraphStyle: paragraph
        ]
    }

    static func attributedString(_ text: String) -> NSAttributedString {
        NSAttributedString(string: text, attributes: attributes())
    }

    static func paginate(_ text: String, size: CGSize) -> [String] {
        guard size.width > 1, size.height > 1, !text.isEmpty else { return [] }
        let capped = String(text.prefix(1_500_000))
        let storage = NSTextStorage(attributedString: attributedString(capped))
        let layoutManager = NSLayoutManager()
        storage.addLayoutManager(layoutManager)

        var pages: [String] = []
        var container = makeContainer(size: size)
        layoutManager.addTextContainer(container)

        let nsText = capped as NSString
        var glyphIndex = 0
        let totalGlyphs = layoutManager.numberOfGlyphs
        while glyphIndex < totalGlyphs {
            let glyphRange = layoutManager.glyphRange(for: container)
            guard glyphRange.length > 0 else { break }
            let charRange = layoutManager.characterRange(forGlyphRange: glyphRange, actualGlyphRange: nil)
            pages.append(nsText.substring(with: charRange))
            glyphIndex = NSMaxRange(glyphRange)
            container = makeContainer(size: size)
            layoutManager.addTextContainer(container)
        }
        return pages
    }

    private static func makeContainer(size: CGSize) -> NSTextContainer {
        let container = NSTextContainer(size: size)
        container.lineFragmentPadding = 5
        return container
    }
}
