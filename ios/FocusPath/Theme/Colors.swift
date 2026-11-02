import SwiftUI

extension Color {
    static let baseGreen = Color(red: 0.063, green: 0.910, blue: 0.525)
    static var terminalGreen: Color { themePrimary }
    static let accentRed = Color(red: 0.898, green: 0.451, blue: 0.451)
    static let accentYellow = Color(red: 1.0, green: 0.835, blue: 0.310)
    static let accentCyan = Color(red: 0.247, green: 0.866, blue: 0.851)
    static let accentBlue = Color(red: 0.282, green: 0.569, blue: 0.929)
    static let darkBackground = Color(red: 0.027, green: 0.071, blue: 0.055)
    static let surfaceColor = Color(red: 0.047, green: 0.098, blue: 0.078)
    static let cardBackground = Color(red: 0.071, green: 0.122, blue: 0.098)
    static let dimText = Color(red: 0.549, green: 0.549, blue: 0.549)
    static let cyberGreen = Color(red: 0.0, green: 1.0, blue: 0.4)
    static var neonMint: Color { themePrimary }

    static var themePrimary: Color {
        let index = UserDefaults.standard.integer(forKey: "theme_color_index")
        switch index {
        case 0: return .baseGreen
        case 1: return .accentYellow
        case 2: return .accentCyan
        case 3: return .accentRed
        case 4: return .accentBlue
        default: return .baseGreen
        }
    }
}

struct FocusPathColors {
    static let background = Color.darkBackground
    static let surface = Color.surfaceColor
    static let card = Color.cardBackground
    static var primary: Color { Color.terminalGreen }
    static let textPrimary = Color.white
    static let textSecondary = Color.dimText
    static let accent = Color.accentYellow
    static let danger = Color.accentRed
    static var success: Color { Color.terminalGreen }
}

enum AppTheme {
    static func categoryColor(_ category: TaskCategory) -> Color {
        switch category {
        case .genel: return .terminalGreen
        case .work: return .accentBlue
        case .ders: return .accentYellow
        case .saglik: return .accentRed
        }
    }

    static func priorityColor(_ priority: Int) -> Color {
        switch priority {
        case 0: return .dimText
        case 1: return .accentYellow
        case 2: return .accentRed
        default: return .dimText
        }
    }
}
