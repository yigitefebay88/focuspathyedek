import Foundation
import SwiftData

@Model
final class FocusHistory {
    var date: String
    var totalFocusMinutes: Int
    var tasksCompleted: Int
    var sessionsCompleted: Int
    var sessionsInterrupted: Int
    var categoryDistribution: String

    init(date: String = "", totalFocusMinutes: Int = 0, tasksCompleted: Int = 0,
         sessionsCompleted: Int = 0, sessionsInterrupted: Int = 0,
         categoryDistribution: String = "") {
        self.date = date
        self.totalFocusMinutes = totalFocusMinutes
        self.tasksCompleted = tasksCompleted
        self.sessionsCompleted = sessionsCompleted
        self.sessionsInterrupted = sessionsInterrupted
        self.categoryDistribution = categoryDistribution
    }

    static func todayDateString() -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: Date())
    }
}

@Model
final class Habit {
    var id: UUID
    var title: String
    var habitDescription: String
    var iconName: String
    var colorHex: String
    var streak: Int
    var longestStreak: Int
    var lastCompletedDate: String?
    var createdAt: Date

    init(title: String = "", description: String = "", iconName: String = "checkmark.circle",
         colorHex: String = "#10E886") {
        self.id = UUID()
        self.title = title
        self.habitDescription = description
        self.iconName = iconName
        self.colorHex = colorHex
        self.streak = 0
        self.longestStreak = 0
        self.lastCompletedDate = nil
        self.createdAt = Date()
    }
}

struct UserProfile: Codable, Identifiable {
    var email: String
    var username: String
    var xp: Int
    var coins: Int
    var level: Int
    var photoUrl: String?
    var dailyFocusMinutes: Int
    var loginStreak: Int
    var lifetimeCoins: Int
    var officeLevel: Int
    var plantLevel: Int
    var plantGrowthXp: Int
    var isPremium: Bool
    var isLocalMode: Bool
    var isFocusing: Bool

    var id: String { email.isEmpty ? UUID().uuidString : email }

    init(email: String = "", username: String = "Kullanıcı", xp: Int = 0, coins: Int = 0,
         level: Int = 1, photoUrl: String? = nil, dailyFocusMinutes: Int = 0,
         loginStreak: Int = 0, lifetimeCoins: Int = 0, officeLevel: Int = 1,
         plantLevel: Int = 0, plantGrowthXp: Int = 0, isPremium: Bool = false,
         isLocalMode: Bool = false, isFocusing: Bool = false) {
        self.email = email
        self.username = username
        self.xp = xp
        self.coins = coins
        self.level = level
        self.photoUrl = photoUrl
        self.dailyFocusMinutes = dailyFocusMinutes
        self.loginStreak = loginStreak
        self.lifetimeCoins = lifetimeCoins
        self.officeLevel = officeLevel
        self.plantLevel = plantLevel
        self.plantGrowthXp = plantGrowthXp
        self.isPremium = isPremium
        self.isLocalMode = isLocalMode
        self.isFocusing = isFocusing
    }

    var levelProgress: Double {
        let xpForCurrentLevel = level * 100
        let xpForNextLevel = (level + 1) * 100
        let progress = Double(xp - xpForCurrentLevel) / Double(xpForNextLevel - xpForCurrentLevel)
        return min(max(progress, 0), 1)
    }

    var rank: String {
        switch level {
        case 1...2: return L.tt("Stajyer", "Intern")
        case 3...5: return L.tt("Girişimci", "Entrepreneur")
        case 6...10: return L.tt("Kurucu Ortak", "Founding Partner")
        case 11...15: return L.tt("Müdür", "Manager")
        case 16...25: return "CEO"
        case 26...40: return L.tt("Başkan", "President")
        default: return L.tt("Sektör Devi", "Industry Giant")
        }
    }
}

extension String {
    func toDate() -> Date? {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.date(from: self)
    }
}
