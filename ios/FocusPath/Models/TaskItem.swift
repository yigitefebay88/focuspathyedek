import Foundation
import SwiftData

enum TaskCategory: String, Codable, CaseIterable {
    case genel = "Genel"
    case work = "İş"
    case ders = "Ders"
    case saglik = "Sağlık"

    var icon: String {
        switch self {
        case .genel: return "circle.fill"
        case .work: return "briefcase.fill"
        case .ders: return "book.fill"
        case .saglik: return "heart.fill"
        }
    }
}

@Model
final class TaskItem {
    var id: UUID
    var title: String
    var notes: String
    var category: String
    var priority: Int
    var isCompleted: Bool
    var dueDate: Date?
    var rewardCoins: Int
    var energyLevel: Int
    var estimatedMinutes: Int
    var actualMinutes: Int
    var parentId: UUID?
    var createdAt: Date
    var completedAt: Date?
    var reminderDate: Date?

    init(title: String = "", notes: String = "", category: TaskCategory = .genel, priority: Int = 0,
         dueDate: Date? = nil, rewardCoins: Int = 5, energyLevel: Int = 1,
         estimatedMinutes: Int = 25, parentId: UUID? = nil) {
        self.id = UUID()
        self.title = title
        self.notes = notes
        self.category = category.rawValue
        self.priority = priority
        self.isCompleted = false
        self.dueDate = dueDate
        self.rewardCoins = rewardCoins
        self.energyLevel = energyLevel
        self.estimatedMinutes = estimatedMinutes
        self.actualMinutes = 0
        self.parentId = parentId
        self.createdAt = Date()
        self.completedAt = nil
        self.reminderDate = nil
    }

    var taskCategory: TaskCategory {
        TaskCategory(rawValue: category) ?? .genel
    }

    var subtasks: [TaskItem] { [] }
}

extension TaskItem {
    var isOverdue: Bool {
        guard let due = dueDate, !isCompleted else { return false }
        return due < Date()
    }

    var formattedDueDate: String {
        guard let due = dueDate else { return "" }
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "tr_TR")
        formatter.dateFormat = "dd MMM, HH:mm"
        return formatter.string(from: due)
    }
}
