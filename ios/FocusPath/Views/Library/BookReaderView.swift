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
                    Button("Kapat") { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    Menu {
                        Button { loadSummary() } label: {
                            Label("AI Özet", systemImage: "sparkles")
                        }
                        Button { showBookQA = true } label: {
                            Label("Kitaba Sor", systemImage: "questionmark.bubble")
                        }
                    } label: {
                        Image(systemName: "ellipsis.circle")
                    }
                }
            }
            .sheet(isPresented: $showSummary) {
                summarySheet
            }
            .sheet(isPresented: $showBookQA) {
                bookQASheet
            }
        }
    }

    private var bookContent: some View {
        Group {
            switch book.bookFileType {
            case .pdf:
                PDFReaderView(filePath: book.filePath, currentPage: book.currentPage) {
                    book.currentPage = $0
                    book.lastOpenedAt = Date()
                    appVM.dataManager.updateBook(book)
                }
            case .txt:
                ScrollView {
                    Text(book.textContent)
                        .font(.system(size: 16))
                        .foregroundColor(.white)
                        .padding()
                }
            case .epub, .unknown:
                VStack(spacing: 16) {
                    Image(systemName: "doc.text.fill")
                        .font(.system(size: 48))
                        .foregroundColor(.dimText)
                    Text("Bu format henüz desteklenmiyor")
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
                Text("Sayfa \(book.currentPage + 1) / \(book.totalPages)")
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
                                Text("AI özet oluşturuyor...")
                                    .font(.system(size: 14))
                                    .foregroundColor(.dimText)
                            }
                            .frame(maxWidth: .infinity)
                            .padding(.top, 40)
                        } else if summaryText.isEmpty {
                            Text("Özet yok. 'AI Özet' butonuna dokunarak oluşturun.")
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
            .navigationTitle("AI Kitap Özeti")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Kapat") { showSummary = false }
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
                                    Text("AI düşünüyor...")
                                        .font(.system(size: 14))
                                        .foregroundColor(.dimText)
                                }
                                .padding()
                            }
                        }
                        .padding()
                    }

                    HStack {
                        TextField("Kitapla ilgili soru sor...", text: $qaInput)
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
            .navigationTitle("Kitaba Sor")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Kapat") { showBookQA = false }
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
                summaryText = "Hata: \(error.localizedDescription)"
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
                qaResponse = "Hata: \(error.localizedDescription)"
            }
        }
    }
}

struct PDFReaderView: UIViewRepresentable {
    let filePath: String
    let currentPage: Int
    let onPageChange: (Int) -> Void

    func makeUIView(context: Context) -> PDFView {
        let pdfView = PDFView()
        pdfView.autoScales = true
        pdfView.displayMode = .singlePage
        pdfView.displayDirection = .vertical

        if let url = URL(string: filePath),
           let document = PDFDocument(url: url) {
            pdfView.document = document
            if currentPage < document.pageCount {
                pdfView.go(to: document.page(at: currentPage) ?? document.page(at: 0)!)
            }
        }

        pdfView.backgroundColor = .black
        pdfView.tintColor = UIColor(Color.terminalGreen)

        NotificationCenter.default.addObserver(forName: .PDFViewPageChanged, object: pdfView, queue: .main) { _ in
            if let doc = pdfView.document {
                let page = pdfView.currentPage
                let idx = doc.index(for: page ?? PDFPage())
                onPageChange(idx)
            }
        }

        return pdfView
    }

    func updateUIView(_ uiView: PDFView, context: Context) {}
}
