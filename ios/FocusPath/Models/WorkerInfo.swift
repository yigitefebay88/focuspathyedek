import Foundation
import SwiftUI

struct WorkerType: Identifiable, Codable {
    let id: String
    let name: String
    let role: String
    let icon: String
    let baseCost: Int
    let xpPerHour: Int
    let description: String
    let colorRed: Double
    let colorGreen: Double
    let colorBlue: Double

    var color: Color {
        Color(red: colorRed, green: colorGreen, blue: colorBlue)
    }

    static let allWorkers: [WorkerType] = [
        WorkerType(id: "intern", name: "Stajyer", role: "Temel Görevler", icon: "person.fill", baseCost: 50, xpPerHour: 5, description: "Basit görevleri tamamlar", colorRed: 0.282, colorGreen: 0.569, colorBlue: 0.929),
        WorkerType(id: "junior", name: "Uzman", role: "Odak Asistanı", icon: "person.2.fill", baseCost: 150, xpPerHour: 12, description: "Odak seanslarını destekler", colorRed: 0.063, colorGreen: 0.910, colorBlue: 0.525),
        WorkerType(id: "senior", name: "Kıdemli", role: "Stratejist", icon: "person.3.fill", baseCost: 400, xpPerHour: 25, description: "Stratejik planlama yapar", colorRed: 1.0, colorGreen: 0.835, colorBlue: 0.310),
        WorkerType(id: "manager", name: "Müdür", role: "Takım Lideri", icon: "crown.fill", baseCost: 1000, xpPerHour: 50, description: "Tüm takıma bonus sağlar", colorRed: 0.898, colorGreen: 0.451, colorBlue: 0.451),
        WorkerType(id: "ai_agent", name: "AI Ajan", role: "Otomasyon", icon: "cpu.fill", baseCost: 2500, xpPerHour: 100, description: "Görevleri otomatik tamamlar", colorRed: 0.247, colorGreen: 0.866, colorBlue: 0.851)
    ]
}

struct OfficeUpgrade: Identifiable {
    let id: String
    let name: String
    let icon: String
    let cost: Int
    let description: String
    let effect: String
}

enum WorkerAction: String {
    case working = "WORKING"
    case typing = "TYPING"
    case mouse = "MOUSE"
    case thinking = "THINKING"
    case asking = "ASKING"
    case walking = "WALKING"
    case coffee = "COFFEE"
    case idle = "IDLE"
}

struct WorkerInfo: Identifiable, Equatable {
    var id: String
    var name: String
    var position: String
    var deskId: String
    var currentAction: WorkerAction
    var isFocusing: Bool
    var totalWorkTime: Int
    var productivity: Int
    var monitorContent: String
    var xpContribution: Int
    var photoUrl: String?
    var isFriend: Bool
    var interactionText: String?
    var email: String?
    var isLiveUser: Bool
    var lastUpdate: Int64
    var latestEmoji: String?
    var emojiTime: Int64
    var isMe: Bool

    init(
        id: String = UUID().uuidString,
        name: String,
        position: String = "Developer",
        deskId: String,
        currentAction: WorkerAction = .idle,
        isFocusing: Bool = false,
        totalWorkTime: Int = 0,
        productivity: Int = Int.random(in: 80...100),
        monitorContent: String = "Terminal",
        xpContribution: Int = 0,
        photoUrl: String? = nil,
        isFriend: Bool = false,
        interactionText: String? = nil,
        email: String? = nil,
        isLiveUser: Bool = false,
        lastUpdate: Int64 = nowMs(),
        latestEmoji: String? = nil,
        emojiTime: Int64 = 0,
        isMe: Bool = false
    ) {
        self.id = id
        self.name = name
        self.position = position
        self.deskId = deskId
        self.currentAction = currentAction
        self.isFocusing = isFocusing
        self.totalWorkTime = totalWorkTime
        self.productivity = productivity
        self.monitorContent = monitorContent
        self.xpContribution = xpContribution
        self.photoUrl = photoUrl
        self.isFriend = isFriend
        self.interactionText = interactionText
        self.email = email
        self.isLiveUser = isLiveUser
        self.lastUpdate = lastUpdate
        self.latestEmoji = latestEmoji
        self.emojiTime = emojiTime
        self.isMe = isMe
    }
}

let officeUpgrades: [OfficeUpgrade] = [
    OfficeUpgrade(id: "plant1", name: "Ofis Bitkisi", icon: "leaf.fill", cost: 100, description: "Ofise biraz yeşillik", effect: "+5% XP"),
    OfficeUpgrade(id: "coffee", name: "Kahve Makinesi", icon: "cup.and.saucer.fill", cost: 200, description: "Sınırsız kahve", effect: "+10% Odak"),
    OfficeUpgrade(id: "whiteboard", name: "Akıllı Tahta", icon: "rectangle.on.rectangle.angled.fill", cost: 500, description: "Görsel planlama", effect: "+15% XP"),
    OfficeUpgrade(id: "standing_desk", name: "Ayakta Çalışma Masası", icon: "desk.view.fill", cost: 800, description: "Sağlıklı çalışma", effect: "+20% Odak"),
    OfficeUpgrade(id: "window", name: "Manzara Penceresi", icon: "window.awning", cost: 1500, description: "Harika bir manzara", effect: "+25% XP"),
    OfficeUpgrade(id: "lofi_speaker", name: "Lofi Hoparlör", icon: "hifi.speaker.fill", cost: 3000, description: "Ambient ses sistemi", effect: "+30% Odak"),
    OfficeUpgrade(id: "ai_server", name: "AI Sunucusu", icon: "server.rack", cost: 5000, description: "Yapay zeka altyapısı", effect: "+50% XP")
]
