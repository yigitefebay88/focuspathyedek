import SwiftUI

final class LanguageManager: ObservableObject {
    static let shared = LanguageManager()
    static let prefKey = "app_language"

    static let supported = ["tr", "en", "es", "de", "fr", "it", "pt", "ru", "ar", "zh", "ja", "ko", "hi", "nl", "pl"]

    static let names: [String: String] = [
        "tr": "Türkçe", "en": "English", "es": "Español", "de": "Deutsch", "fr": "Français",
        "it": "Italiano", "pt": "Português", "ru": "Русский", "ar": "العربية", "zh": "中文",
        "ja": "日本語", "ko": "한국어", "hi": "हिन्दी", "nl": "Nederlands", "pl": "Polski"
    ]

    static let flags: [String: String] = [
        "tr": "🇹🇷", "en": "🇬🇧", "es": "🇪🇸", "de": "🇩🇪", "fr": "🇫🇷",
        "it": "🇮🇹", "pt": "🇧🇷", "ru": "🇷🇺", "ar": "🇸🇦", "zh": "🇨🇳",
        "ja": "🇯🇵", "ko": "🇰🇷", "hi": "🇮🇳", "nl": "🇳🇱", "pl": "🇵🇱"
    ]

    @Published var code: String {
        didSet { UserDefaults.standard.set(code, forKey: Self.prefKey) }
    }

    var displayName: String { Self.names[code] ?? code }
    var flag: String { Self.flags[code] ?? "" }
    var locale: Locale { Locale(identifier: code) }
    var layoutDirection: LayoutDirection { code == "ar" ? .rightToLeft : .leftToRight }

    private init() {
        let stored = UserDefaults.standard.string(forKey: Self.prefKey)
        if let stored, Self.supported.contains(stored) {
            code = stored
        } else if let stored, let match = Self.names.first(where: { $0.value == stored })?.key {
            code = match
        } else {
            code = Self.deviceDefault()
        }
        UserDefaults.standard.set(code, forKey: Self.prefKey)
    }

    static func deviceDefault() -> String {
        let lang = Locale.preferredLanguages.first.map { String($0.prefix(2)) } ?? "en"
        return supported.contains(lang) ? lang : "en"
    }
}

enum L {
    private static let strings: [String: [String: String]] = {
        guard let url = Bundle.main.url(forResource: "AppStrings", withExtension: "json"),
              let data = try? Data(contentsOf: url),
              let dict = try? JSONSerialization.jsonObject(with: data) as? [String: [String: String]] else { return [:] }
        return dict
    }()

    private static let enReverse: [String: [String: String]] = {
        var map: [String: [String: String]] = [:]
        for lang in LanguageManager.supported {
            guard let url = Bundle.main.url(forResource: "ExtraStrings_\(lang)", withExtension: "json"),
                  let data = try? Data(contentsOf: url),
                  let dict = try? JSONSerialization.jsonObject(with: data) as? [String: String] else { continue }
            for (en, value) in dict { map[en, default: [:]][lang] = value }
        }
        for (_, t) in strings {
            guard let en = t["en"] else { continue }
            for (lang, value) in t { map[en, default: [:]][lang] = value }
        }
        return map
    }()

    static var code: String { LanguageManager.shared.code }

    static func t(_ key: String) -> String {
        strings[key]?[code] ?? strings[key]?["en"] ?? key
    }

    static func tt(_ tr: String, _ en: String) -> String {
        if code == "tr" { return tr }
        if code == "en" { return en }
        return enReverse[en]?[code] ?? en
    }

    static func f(_ tr: String, _ en: String, _ args: CVarArg...) -> String {
        String(format: tt(tr, en), locale: LanguageManager.shared.locale, arguments: args)
    }

    static var languageName: String {
        LanguageManager.names[code] ?? "English"
    }
}
