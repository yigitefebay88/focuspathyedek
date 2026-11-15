import Foundation

final class BackendService {
    static let shared = BackendService()

    static let isEnabled = false

    private init() {}

    // MARK: - Task Sync

    func syncTasks(email: String, tasks: [TaskSyncDTO], completion: @escaping (Result<Void, Error>) -> Void) {
        completion(.success(()))
    }

    func fetchTasks(email: String, completion: @escaping (Result<[TaskSyncDTO], Error>) -> Void) {
        completion(.success([]))
    }

    func deleteTasks(email: String, ids: [String], completion: @escaping (Result<Void, Error>) -> Void) {
        completion(.success(()))
    }

    // MARK: - User Sync

    func syncUser(email: String, username: String, xp: Int, coins: Int, level: Int, photoUrl: String?, completion: @escaping (Result<Void, Error>) -> Void) {
        completion(.success(()))
    }

    func fetchLeaderboard(completion: @escaping (Result<[LeaderboardEntry], Error>) -> Void) {
        completion(.success([]))
    }

    func searchUser(email: String, completion: @escaping (Result<LeaderboardEntry?, Error>) -> Void) {
        completion(.success(nil))
    }

    // MARK: - Friends

    func sendFriendRequest(from: String, to: String, completion: @escaping (Result<Void, Error>) -> Void) {
        completion(.success(()))
    }

    func fetchFriendRequests(email: String, completion: @escaping (Result<[FriendRequestDTO], Error>) -> Void) {
        completion(.success([]))
    }
}

enum BackendError: Error {
    case invalidURL
    case serverError
    case decodingError
}

// MARK: - DTOs

struct TaskSyncDTO {
    let id: String
    let title: String
    let notes: String
    let category: String
    let priority: Int
    let isCompleted: Bool
    let dueDate: Int64?
    let parentId: String?

    func toDict() -> [String: Any] {
        [
            "id": id,
            "title": title,
            "notes": notes,
            "category": category,
            "priority": priority,
            "isCompleted": isCompleted,
            "dueDate": dueDate ?? 0,
            "parentId": parentId ?? ""
        ]
    }

    static func fromDict(_ dict: [String: Any]) -> TaskSyncDTO? {
        guard let id = dict["id"] as? String,
              let title = dict["title"] as? String else { return nil }
        return TaskSyncDTO(
            id: id,
            title: title,
            notes: dict["notes"] as? String ?? "",
            category: dict["category"] as? String ?? "Genel",
            priority: dict["priority"] as? Int ?? 0,
            isCompleted: dict["isCompleted"] as? Bool ?? false,
            dueDate: dict["dueDate"] as? Int64,
            parentId: dict["parentId"] as? String
        )
    }
}

struct LeaderboardEntry: Identifiable {
    let id: String
    let email: String
    let username: String
    let xp: Int
    let coins: Int
    let level: Int
    let photoUrl: String?

    static func fromDict(_ dict: [String: Any]) -> LeaderboardEntry? {
        guard let email = dict["email"] as? String else { return nil }
        return LeaderboardEntry(
            id: email,
            email: email,
            username: dict["username"] as? String ?? "Kullanıcı",
            xp: dict["xp"] as? Int ?? 0,
            coins: dict["coins"] as? Int ?? 0,
            level: dict["level"] as? Int ?? 1,
            photoUrl: dict["photoUrl"] as? String
        )
    }
}

struct FriendRequestDTO: Identifiable {
    let id: String
    let fromEmail: String
    let toEmail: String

    static func fromDict(_ dict: [String: Any]) -> FriendRequestDTO? {
        guard let id = dict["id"] as? String ?? dict["fromEmail"] as? String else { return nil }
        return FriendRequestDTO(
            id: id,
            fromEmail: dict["fromEmail"] as? String ?? dict["from"] as? String ?? "",
            toEmail: dict["toEmail"] as? String ?? dict["to"] as? String ?? ""
        )
    }
}
