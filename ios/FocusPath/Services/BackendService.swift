import Foundation

final class BackendService {
    static let shared = BackendService()

    private let baseURL: URL
    private let session: URLSession

    private init() {
        #if DEBUG
        self.baseURL = URL(string: "http://localhost:8080")!
        #else
        self.baseURL = URL(string: "https://api.focuspath.com")!
        #endif
        let config = URLSessionConfiguration.default
        config.timeoutIntervalForRequest = 15
        config.timeoutIntervalForResource = 30
        self.session = URLSession(configuration: config)
    }

    // MARK: - Task Sync

    func syncTasks(email: String, tasks: [TaskSyncDTO], completion: @escaping (Result<Void, Error>) -> Void) {
        let body: [String: Any] = [
            "email": email,
            "tasks": tasks.map { $0.toDict() }
        ]
        request("/api/v1/tasks/sync", method: "POST", body: body) { result in
            switch result {
            case .success: completion(.success(()))
            case .failure(let error): completion(.failure(error))
            }
        }
    }

    func fetchTasks(email: String, completion: @escaping (Result<[TaskSyncDTO], Error>) -> Void) {
        request("/api/v1/tasks?email=\(email)", method: "GET", body: nil) { result in
            switch result {
            case .success(let data):
                do {
                    if let data = data,
                       let json = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] {
                        let tasks = json.compactMap { TaskSyncDTO.fromDict($0) }
                        completion(.success(tasks))
                    } else {
                        completion(.success([]))
                    }
                } catch {
                    completion(.failure(error))
                }
            case .failure(let error):
                completion(.failure(error))
            }
        }
    }

    func deleteTasks(email: String, ids: [String], completion: @escaping (Result<Void, Error>) -> Void) {
        let body: [String: Any] = [
            "email": email,
            "ids": ids
        ]
        request("/api/v1/tasks/delete", method: "POST", body: body) { result in
            switch result {
            case .success: completion(.success(()))
            case .failure(let error): completion(.failure(error))
            }
        }
    }

    // MARK: - User Sync

    func syncUser(email: String, username: String, xp: Int, coins: Int, level: Int, photoUrl: String?, completion: @escaping (Result<Void, Error>) -> Void) {
        let body: [String: Any] = [
            "email": email,
            "username": username,
            "xp": xp,
            "coins": coins,
            "level": level,
            "photoUrl": photoUrl ?? ""
        ]
        request("/api/v1/users/sync", method: "POST", body: body) { result in
            switch result {
            case .success: completion(.success(()))
            case .failure(let error): completion(.failure(error))
            }
        }
    }

    func fetchLeaderboard(completion: @escaping (Result<[LeaderboardEntry], Error>) -> Void) {
        request("/api/v1/users/leaderboard", method: "GET", body: nil) { result in
            switch result {
            case .success(let data):
                do {
                    if let data = data,
                       let json = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] {
                        let entries = json.compactMap { LeaderboardEntry.fromDict($0) }
                        completion(.success(entries))
                    } else {
                        completion(.success([]))
                    }
                } catch {
                    completion(.failure(error))
                }
            case .failure(let error):
                completion(.failure(error))
            }
        }
    }

    func searchUser(email: String, completion: @escaping (Result<LeaderboardEntry?, Error>) -> Void) {
        request("/api/v1/users/search?email=\(email)", method: "GET", body: nil) { result in
            switch result {
            case .success(let data):
                do {
                    if let data = data,
                       let json = try JSONSerialization.jsonObject(with: data) as? [String: Any] {
                        completion(.success(LeaderboardEntry.fromDict(json)))
                    } else {
                        completion(.success(nil))
                    }
                } catch {
                    completion(.failure(error))
                }
            case .failure(let error):
                completion(.failure(error))
            }
        }
    }

    // MARK: - Friends

    func sendFriendRequest(from: String, to: String, completion: @escaping (Result<Void, Error>) -> Void) {
        let body: [String: Any] = ["fromEmail": from, "toEmail": to]
        request("/api/v1/friends/request", method: "POST", body: body) { result in
            switch result {
            case .success: completion(.success(()))
            case .failure(let error): completion(.failure(error))
            }
        }
    }

    func fetchFriendRequests(email: String, completion: @escaping (Result<[FriendRequestDTO], Error>) -> Void) {
        request("/api/v1/friends/requests?email=\(email)", method: "GET", body: nil) { result in
            switch result {
            case .success(let data):
                do {
                    if let data = data,
                       let json = try JSONSerialization.jsonObject(with: data) as? [[String: Any]] {
                        let requests = json.compactMap { FriendRequestDTO.fromDict($0) }
                        completion(.success(requests))
                    } else {
                        completion(.success([]))
                    }
                } catch {
                    completion(.failure(error))
                }
            case .failure(let error):
                completion(.failure(error))
            }
        }
    }

    // MARK: - Private

    private func request(_ path: String, method: String, body: [String: Any]?, completion: @escaping (Result<Data?, Error>) -> Void) {
        guard let url = URL(string: baseURL.absoluteString + path) else {
            completion(.failure(BackendError.invalidURL))
            return
        }
        var request = URLRequest(url: url)
        request.httpMethod = method
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        if let body = body {
            request.httpBody = try? JSONSerialization.data(withJSONObject: body)
        }

        session.dataTask(with: request) { data, response, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            guard let httpResponse = response as? HTTPURLResponse,
                  (200...299).contains(httpResponse.statusCode) else {
                completion(.failure(BackendError.serverError))
                return
            }
            completion(.success(data))
        }.resume()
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
