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

private var lastGeneratedRemoteId: Int64 = 0

@Model
final class TaskItem {
    var id: UUID
    var remoteId: Int64 = 0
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
        self.remoteId = TaskItem.nextRemoteId()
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

private func taskInt64Value(_ any: Any?) -> Int64? {
    switch any {
    case let value as Int64: return value
    case let value as Int: return Int64(value)
    case let value as Double: return Int64(value)
    case let value as NSNumber: return value.int64Value
    case let value as String: return Int64(value)
    default: return nil
    }
}

private func taskBoolValue(_ any: Any?) -> Bool? {
    switch any {
    case let value as Bool: return value
    case let value as NSNumber: return value.boolValue
    case let value as String: return value == "true" || value == "1"
    default: return nil
    }
}

extension TaskItem {
    static func nextRemoteId() -> Int64 {
        let candidate = nowMs()
        let next = candidate > lastGeneratedRemoteId ? candidate : lastGeneratedRemoteId + 1
        lastGeneratedRemoteId = next
        return next
    }

    var dueDateMs: Int64 {
        guard let due = dueDate else { return 0 }
        return Int64((due.timeIntervalSince1970 * 1000).rounded())
    }

    func toFirestore(parentRemoteId: Int64 = 0) -> [String: Any] {
        [
            FirestorePaths.TaskField.id: remoteId,
            FirestorePaths.TaskField.title: title,
            FirestorePaths.TaskField.notes: notes,
            FirestorePaths.TaskField.category: category,
            FirestorePaths.TaskField.priority: priority,
            FirestorePaths.TaskField.dueDate: dueDateMs,
            FirestorePaths.TaskField.rewardCoins: rewardCoins,
            FirestorePaths.TaskField.energyLevel: energyLevel,
            FirestorePaths.TaskField.estimatedMinutes: estimatedMinutes,
            FirestorePaths.TaskField.actualMinutes: actualMinutes,
            FirestorePaths.TaskField.parentId: parentRemoteId,
            FirestorePaths.TaskField.completed: isCompleted
        ]
    }

    convenience init?(firestore data: [String: Any]) {
        guard let remoteId = taskInt64Value(data[FirestorePaths.docIdKey] ?? data[FirestorePaths.TaskField.id]),
              remoteId != 0 else { return nil }
        let title = data[FirestorePaths.TaskField.title] as? String ?? ""
        let notes = data[FirestorePaths.TaskField.notes] as? String ?? ""
        let categoryRaw = data[FirestorePaths.TaskField.category] as? String ?? TaskCategory.genel.rawValue
        let priority = Int(taskInt64Value(data[FirestorePaths.TaskField.priority]) ?? 1)
        let completed = taskBoolValue(data[FirestorePaths.TaskField.completed])
            ?? taskBoolValue(data[FirestorePaths.TaskField.isCompleted])
            ?? false
        let dueMs = taskInt64Value(data[FirestorePaths.TaskField.dueDate]) ?? 0
        let reward = Int(taskInt64Value(data[FirestorePaths.TaskField.rewardCoins]) ?? 0)
        let energy = Int(taskInt64Value(data[FirestorePaths.TaskField.energyLevel]) ?? 1)
        let estimated = Int(taskInt64Value(data[FirestorePaths.TaskField.estimatedMinutes]) ?? 0)
        let actual = Int(taskInt64Value(data[FirestorePaths.TaskField.actualMinutes]) ?? 0)

        self.init(
            title: title,
            notes: notes,
            category: TaskCategory(rawValue: categoryRaw) ?? .genel,
            priority: priority,
            dueDate: dueMs > 0 ? Date(timeIntervalSince1970: Double(dueMs) / 1000) : nil,
            rewardCoins: reward,
            energyLevel: energy,
            estimatedMinutes: estimated
        )
        self.remoteId = remoteId
        self.actualMinutes = actual
        self.isCompleted = completed
        self.completedAt = completed ? Date() : nil
    }
}
