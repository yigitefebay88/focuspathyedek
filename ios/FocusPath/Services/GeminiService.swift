import Foundation
import GoogleGenerativeAI

final class GeminiService: ObservableObject {
    static let shared = GeminiService()

    @Published var isLoading = false

    private var model: GenerativeModel?
    private var chatSession: Chat?

    private init() {
        if AppConfig.hasGeminiKey {
            model = GenerativeModel(
                name: AppConfig.geminiModel,
                apiKey: AppConfig.geminiAPIKey,
                systemInstruction: "Sen FocusPath'in AI asistanısın. Kullanıcının görevlerini yönetmesine, odaklanmasına ve üretken olmasına yardım edersin. Türkçe yanıt ver. Kısa ve öz ol."
            )
            startNewChat()
        }
    }

    func startNewChat() {
        chatSession = model?.startChat()
    }

    // MARK: - AI Chat

    func sendMessage(_ message: String, completion: @escaping (Result<String, Error>) -> Void) {
        guard AppConfig.hasGeminiKey else {
            completion(.success(getLocalResponse(for: message)))
            return
        }

        isLoading = true

        Task {
            do {
                guard let chat = chatSession else {
                    await MainActor.run {
                        self.isLoading = false
                        completion(.failure(GeminiError.notConfigured))
                    }
                    return
                }

                let response = try await chat.sendMessage(message)
                let text = response.text ?? "Üzgünüm, yanıt üretemedim."

                await MainActor.run {
                    self.isLoading = false
                    completion(.success(text))
                }
            } catch {
                await MainActor.run {
                    self.isLoading = false
                    completion(.failure(error))
                }
            }
        }
    }

    // MARK: - Book Summary

    func summarizeBook(title: String, author: String, content: String, completion: @escaping (Result<String, Error>) -> Void) {
        guard AppConfig.hasGeminiKey else {
            completion(.success("AI özelliği için API anahtarı gerekiyor. Ayarlardan yapılandırabilirsiniz."))
            return
        }

        let truncatedContent = String(content.prefix(30000))
        let prompt = """
        Aşağıdaki kitabı özetle. Kitap adı: \(title), Yazar: \(author)

        5-7 paragraflık kapsamlı bir özet yaz. Ana fikirleri, önemli bölümleri ve çıkarımları belirt.

        Kitap içeriği:
        \(truncatedContent)
        """

        generateContent(prompt, completion: completion)
    }

    // MARK: - Research

    func researchTopic(_ topic: String, completion: @escaping (Result<String, Error>) -> Void) {
        guard AppConfig.hasGeminiKey else {
            completion(.success(generateDynamicResearchResponse(for: topic)))
            return
        }

        let prompt = """
        Sen uzman bir web araştırma motorusun. Aşağıdaki konu hakkında detaylı araştırma yap:

        Konu: \(topic)

        Yap:
        1. Konunun genel bir özetini yaz
        2. Önemli noktaları madde madde listele
        3. İlgili kaynak ve referanslar öner
        4. Pratik öneriler ver

        Türkçe yanıt ver.
        """

        generateContent(prompt, completion: completion)
    }

    // MARK: - Task Slicing

    func sliceTask(_ taskTitle: String, completion: @escaping (Result<[String], Error>) -> Void) {
        guard AppConfig.hasGeminiKey else {
            completion(.success(getLocalTaskSlices(for: taskTitle)))
            return
        }

        let prompt = """
        "\(taskTitle)" görevini 5 mantıklı alt parçaya böl. Her parçayı yeni satırda yaz, sadece parça adını yaz, numara veya işaret kullanma.
        """

        generateContent(prompt) { result in
            switch result {
            case .success(let text):
                let slices = text.components(separatedBy: "\n")
                    .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
                    .filter { !$0.isEmpty }
                completion(.success(Array(slices.prefix(5))))
            case .failure(let error):
                completion(.failure(error))
            }
        }
    }

    // MARK: - Day Planning

    func planDay(tasks: [String], completion: @escaping (Result<String, Error>) -> Void) {
        guard AppConfig.hasGeminiKey else {
            completion(.success("AI planlama için API anahtarı gerekiyor."))
            return
        }

        let taskList = tasks.enumerated().map { "\($0 + 1). \($1)" }.joined(separator: "\n")
        let prompt = """
        Aşağıdaki görevleri mantıklı bir sırayla düzenle ve her biri için önerilen odak süresi ver.

        Görevler:
        \(taskList)

        Format: [Sıra]. [Görev] - [Önerilen süre] - [Neden bu sırada]
        """

        generateContent(prompt, completion: completion)
    }

    // MARK: - Weekly Focus Report

    func generateWeeklyReport(focusMinutes: [Int], tasksCompleted: [Int], completion: @escaping (Result<String, Error>) -> Void) {
        guard AppConfig.hasGeminiKey else {
            completion(.success("AI raporu için API anahtarı gerekiyor."))
            return
        }

        let prompt = """
        Haftalık odak verisini analiz et ve içgörüler üret.

        Günlük odak dakikaları (Paz-Cmt): \(focusMinutes.map(String.init).joined(separator: ", "))
        Tamamlanan görevler: \(tasksCompleted.map(String.init).joined(separator: ", "))

        Yap:
        1. Haftalık özet
        2. En iyi/en zayıf gün analizi
        3. Öneriler
        """

        generateContent(prompt, completion: completion)
    }

    // MARK: - Visual Search

    func visualSearch(imageData: Data, completion: @escaping (Result<VisualSearchResult, Error>) -> Void) {
        guard AppConfig.hasGeminiKey else {
            completion(.failure(GeminiError.notConfigured))
            return
        }

        isLoading = true

        Task {
            do {
                let visionModel = GenerativeModel(
                    name: AppConfig.geminiVisionModel,
                    apiKey: AppConfig.geminiAPIKey
                )

                let promptText = """
                Bu görseli analiz et ve aşağıdaki JSON formatında yanıt ver:
                {"kind": "kitap/ürün/nesne/belge", "title": "başlık", "author": "yazar varsa", "searchQuery": "arama sorgusu", "description": "açıklama", "extractedText": "görseldeki metin"}
                """

                let content = ModelContent(role: "user", parts: [
                    .text(promptText),
                    .data(mimetype: "image/jpeg", imageData)
                ])
                let response = try await visionModel.generateContent([content])
                let text = response.text ?? "{}"
                let cleanedText = text
                    .trimmingCharacters(in: .whitespacesAndNewlines)
                    .replacingOccurrences(of: "```json", with: "")
                    .replacingOccurrences(of: "```", with: "")
                    .trimmingCharacters(in: .whitespacesAndNewlines)

                let data = cleanedText.data(using: .utf8) ?? Data()
                if let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any] {
                    let result = VisualSearchResult(
                        kind: json["kind"] as? String ?? "nesne",
                        title: json["title"] as? String ?? "",
                        author: json["author"] as? String,
                        searchQuery: json["searchQuery"] as? String ?? "",
                        description: json["description"] as? String ?? "",
                        extractedText: json["extractedText"] as? String
                    )
                    await MainActor.run {
                        self.isLoading = false
                        completion(.success(result))
                    }
                } else {
                    await MainActor.run {
                        self.isLoading = false
                        completion(.success(VisualSearchResult(
                            kind: "nesne", title: "", author: nil, searchQuery: text,
                            description: text, extractedText: nil
                        )))
                    }
                }
            } catch {
                await MainActor.run {
                    self.isLoading = false
                    completion(.failure(error))
                }
            }
        }
    }

    // MARK: - Book Q&A

    func askBookQuestion(title: String, content: String, question: String, completion: @escaping (Result<String, Error>) -> Void) {
        guard AppConfig.hasGeminiKey else {
            completion(.success("Kitaba soru sormak için Gemini API anahtarı gerekiyor."))
            return
        }

        let truncatedContent = String(content.prefix(20000))
        let prompt = """
        Aşağıdaki kitap hakkında bir soru soruldu. Kitap içeriğine dayanarak yanıt ver.

        Kitap: \(title)
        Soru: \(question)

        Kitap içeriği:
        \(truncatedContent)

        Türkçe yanıt ver. Eğer kitap içeriğinde cevap yoksa, genel bilgine dayanarak yanıtla.
        """

        generateContent(prompt, completion: completion)
    }

    // MARK: - Public Generate

    func generateContentPublic(_ prompt: String, completion: @escaping (Result<String, Error>) -> Void) {
        generateContent(prompt, completion: completion)
    }

    // MARK: - Private

    private func generateContent(_ prompt: String, completion: @escaping (Result<String, Error>) -> Void) {
        guard let model = model else {
            completion(.failure(GeminiError.notConfigured))
            return
        }

        isLoading = true

        Task {
            do {
                let response = try await model.generateContent(prompt)
                let text = response.text ?? ""

                await MainActor.run {
                    self.isLoading = false
                    completion(.success(text))
                }
            } catch {
                await MainActor.run {
                    self.isLoading = false
                    completion(.failure(error))
                }
            }
        }
    }

    private func getLocalResponse(for message: String) -> String {
        let lower = message.lowercased()

        if lower.contains("görev") || lower.contains("liste") {
            return "Görevlerinizi Görevler sekmesinden yönetebilirsiniz. AI komutları için Gemini API anahtarı gerekiyor."
        }
        if lower.contains("plan") {
            return "Gününüzü planlamak için Takvim sekmesindeki AI planlama aracını kullanabilirsiniz."
        }
        if lower.contains("merhaba") || lower.contains("selam") {
            return "Merhaba! Size nasıl yardımcı olabilirim?"
        }
        return "AI asistanı şu an çevrimdışı modda. Gemini API anahtarı yapılandırıldığında tam özellikli çalışacak."
    }

    private func generateDynamicResearchResponse(for topic: String) -> String {
        return """
        # \(topic) - Araştırma Özeti

        Bu konu hakkında detaylı araştırma için Gemini API anahtarı gerekiyor.

        ## Genel Bakış
        \(topic) hakkında araştırma yapılıyor...

        ## Öneriler
        - Konu hakkında kitaplar okuyun
        - İlgili makaleleri takip edin
        - Pratik uygulama yapın

        AI destekli detaylı araştırma için Ayarlar'dan Gemini API anahtarını yapılandırın.
        """
    }

    private func getLocalTaskSlices(for title: String) -> [String] {
        return [
            "\(title) - Araştırma ve planlama",
            "\(title) - Temel adımları belirle",
            "\(title) - Uygulama - 1. kısım",
            "\(title) - Uygulama - 2. kısım",
            "\(title) - Kontrol ve düzenleme"
        ]
    }
}

enum GeminiError: Error {
    case notConfigured
    case noResponse

    var localizedDescription: String {
        switch self {
        case .notConfigured: return "Gemini AI yapılandırılmamış. API anahtarı gerekiyor."
        case .noResponse: return "AI yanıt üretmedi."
        }
    }
}

struct VisualSearchResult: Codable {
    let kind: String
    let title: String
    let author: String?
    let searchQuery: String
    let description: String
    let extractedText: String?
}
