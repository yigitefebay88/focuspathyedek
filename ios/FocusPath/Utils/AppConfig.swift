import Foundation

enum AppConfig {
    static var geminiAPIKey: String {
        if let key = ProcessInfo.processInfo.environment["GEMINI_API_KEY"], !key.isEmpty {
            return key
        }
        if let path = Bundle.main.path(forResource: "Secrets", ofType: "plist"),
           let dict = NSDictionary(contentsOfFile: path) as? [String: Any],
           let key = dict["GEMINI_API_KEY"] as? String, !key.isEmpty {
            return key
        }
        return ""
    }

    static var hasGeminiKey: Bool {
        !geminiAPIKey.isEmpty
    }

    static var firebaseAPIKey: String {
        if let path = Bundle.main.path(forResource: "Secrets", ofType: "plist"),
           let dict = NSDictionary(contentsOfFile: path) as? [String: Any],
           let key = dict["FIREBASE_API_KEY"] as? String, !key.isEmpty {
            return key
        }
        return ""
    }

    static var hasFirebaseAPIKey: Bool {
        !firebaseAPIKey.isEmpty
    }

    static let geminiModel = "gemini-2.5-flash"
    static let geminiVisionModel = "gemini-2.5-flash"

    static let supportedLanguages = [
        "Türkçe", "English", "Español", "Deutsch", "Français",
        "Italiano", "Português", "Русский", "العربية", "中文",
        "日本語", "한국어", "हिन्दी", "Nederlands", "Polski"
    ]
}
