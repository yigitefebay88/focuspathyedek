import Foundation
import FirebaseCore
import FirebaseFirestore
import FirebaseStorage

final class FirestoreService {
    static let shared = FirestoreService()

    private var db: Firestore { Firestore.firestore() }
    private var storage: Storage { Storage.storage() }

    private var isConfigured: Bool {
        FirebaseApp.app() != nil
    }

    private init() {}

    // MARK: - User Profile

    func syncUserProfile(email: String, profile: UserProfile, completion: @escaping (Result<UserProfile, Error>) -> Void) {
        guard isConfigured else {
            completion(.success(profile))
            return
        }
        let data: [String: Any] = [
            "email": email,
            "username": profile.username,
            "xp": profile.xp,
            "coins": profile.coins,
            "level": profile.level,
            "photoUrl": profile.photoUrl ?? "",
            "dailyFocusMinutes": profile.dailyFocusMinutes,
            "loginStreak": profile.loginStreak,
            "lifetimeCoins": profile.lifetimeCoins,
            "officeLevel": profile.officeLevel,
            "plantLevel": profile.plantLevel,
            "plantGrowthXp": profile.plantGrowthXp,
            "isPremium": profile.isPremium
        ]
        db.collection("users").document(email).setData(data, merge: true) { error in
            if let error = error {
                completion(.failure(error))
            } else {
                completion(.success(profile))
            }
        }
    }

    func fetchUserProfile(email: String, completion: @escaping (Result<UserProfile, Error>) -> Void) {
        guard isConfigured else {
            completion(.success(UserProfile(email: email)))
            return
        }
        db.collection("users").document(email).getDocument { snapshot, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            guard let data = snapshot?.data() else {
                completion(.success(UserProfile(email: email)))
                return
            }
            let profile = UserProfile(
                email: data["email"] as? String ?? email,
                username: data["username"] as? String ?? "Kullanıcı",
                xp: data["xp"] as? Int ?? 0,
                coins: data["coins"] as? Int ?? 0,
                level: data["level"] as? Int ?? 1,
                photoUrl: data["photoUrl"] as? String,
                dailyFocusMinutes: data["dailyFocusMinutes"] as? Int ?? 0,
                loginStreak: data["loginStreak"] as? Int ?? 0,
                lifetimeCoins: data["lifetimeCoins"] as? Int ?? 0,
                officeLevel: data["officeLevel"] as? Int ?? 1,
                plantLevel: data["plantLevel"] as? Int ?? 0,
                plantGrowthXp: data["plantGrowthXp"] as? Int ?? 0,
                isPremium: data["isPremium"] as? Bool ?? false,
                isLocalMode: false
            )
            completion(.success(profile))
        }
    }

    // MARK: - Leaderboard

    func fetchLeaderboard(completion: @escaping (Result<[UserProfile], Error>) -> Void) {
        guard isConfigured else {
            completion(.success([]))
            return
        }
        db.collection("users")
            .order(by: "xp", descending: true)
            .limit(to: 50)
            .getDocuments { snapshot, error in
                if let error = error {
                    completion(.failure(error))
                    return
                }
                guard let documents = snapshot?.documents else {
                    completion(.success([]))
                    return
                }
                let users = documents.compactMap { doc -> UserProfile? in
                    let data = doc.data()
                    return UserProfile(
                        email: data["email"] as? String ?? "",
                        username: data["username"] as? String ?? "Kullanıcı",
                        xp: data["xp"] as? Int ?? 0,
                        coins: data["coins"] as? Int ?? 0,
                        level: data["level"] as? Int ?? 1,
                        photoUrl: data["photoUrl"] as? String,
                        dailyFocusMinutes: data["dailyFocusMinutes"] as? Int ?? 0,
                        loginStreak: data["loginStreak"] as? Int ?? 0,
                        lifetimeCoins: data["lifetimeCoins"] as? Int ?? 0,
                        officeLevel: data["officeLevel"] as? Int ?? 1,
                        plantLevel: data["plantLevel"] as? Int ?? 0,
                        plantGrowthXp: data["plantGrowthXp"] as? Int ?? 0,
                        isPremium: data["isPremium"] as? Bool ?? false,
                        isLocalMode: false
                    )
                }
                completion(.success(users))
            }
    }

    // MARK: - Live Focus

    func updateLiveFocus(email: String, taskTitle: String, sessionDuration: Int, isFocusing: Bool) {
        guard isConfigured else { return }
        let data: [String: Any] = [
            "email": email,
            "taskTitle": taskTitle,
            "sessionDuration": sessionDuration,
            "isFocusing": isFocusing,
            "lastUpdated": Timestamp()
        ]
        db.collection("live_focus").document(email).setData(data, merge: true)
    }

    func observeLiveFocus(completion: @escaping ([LiveFocusUser]) -> Void) {
        guard isConfigured else {
            completion([])
            return
        }
        db.collection("live_focus")
            .whereField("isFocusing", isEqualTo: true)
            .addSnapshotListener { snapshot, _ in
                guard let documents = snapshot?.documents else {
                    completion([])
                    return
                }
                let users = documents.compactMap { doc -> LiveFocusUser? in
                    let data = doc.data()
                    return LiveFocusUser(
                        email: data["email"] as? String ?? "",
                        taskTitle: data["taskTitle"] as? String ?? "",
                        sessionDuration: data["sessionDuration"] as? Int ?? 0
                    )
                }
                completion(users)
            }
    }

    // MARK: - Library Presence

    func joinLibraryPresence(email: String, room: String, isFocusing: Bool, isPomodoro: Bool, readingTitle: String?) {
        guard isConfigured else { return }
        let data: [String: Any] = [
            "email": email,
            "inLibrary": true,
            "lib_room": room,
            "lib_joinedAt": Timestamp(),
            "lib_lastUpdate": Timestamp(),
            "lib_isFocusing": isFocusing,
            "lib_isPomodoro": isPomodoro,
            "lib_readingTitle": readingTitle ?? "",
            "lib_ttlMs": 600000
        ]
        db.collection("live_focus").document(email).setData(data, merge: true)
    }

    func leaveLibraryPresence(email: String) {
        guard isConfigured else { return }
        db.collection("live_focus").document(email).setData(["inLibrary": false, "lib_ttlMs": 0], merge: true)
    }

    func updateLibraryReading(email: String, readingTitle: String?) {
        guard isConfigured else { return }
        db.collection("live_focus").document(email).setData(["lib_readingTitle": readingTitle ?? ""], merge: true)
    }

    func observeLibraryPresence(completion: @escaping ([LibraryRoomMember], [String: Int]) -> Void) {
        guard isConfigured else {
            completion([], [:])
            return
        }
        db.collection("live_focus").whereField("inLibrary", isEqualTo: true)
            .addSnapshotListener { snapshot, _ in
                guard let documents = snapshot?.documents else {
                    completion([], [:])
                    return
                }
                let members = documents.compactMap { doc -> LibraryRoomMember? in
                    let data = doc.data()
                    let email = data["email"] as? String ?? ""
                    let name = data["name"] as? String ?? email.components(separatedBy: "@").first ?? "Kullanıcı"
                    let room = data["lib_room"] as? String ?? "dunya_1"
                    let isFocusing = data["lib_isFocusing"] as? Bool ?? false
                    let readingTitle = data["lib_readingTitle"] as? String
                    return LibraryRoomMember(id: email, name: name, isFocusing: isFocusing, readingTitle: readingTitle, isMe: false, roomId: room)
                }
                let counts = libraryPlanets.reduce(into: [String: Int]()) { result, planet in
                    result[planet.id] = members.filter { $0.roomId.hasPrefix("\(planet.id)_") || $0.roomId == planet.id }.count
                }
                completion(members, counts)
            }
    }

    // MARK: - Friends

    func sendFriendRequest(from: String, to: String, completion: @escaping (Result<Void, Error>) -> Void) {
        guard isConfigured else {
            completion(.success(()))
            return
        }
        let data: [String: Any] = [
            "from": from,
            "to": to,
            "status": "pending",
            "createdAt": Timestamp()
        ]
        db.collection("friend_requests").addDocument(data: data) { error in
            if let error = error {
                completion(.failure(error))
            } else {
                completion(.success(()))
            }
        }
    }

    func observeFriendRequests(email: String, completion: @escaping ([FriendRequest]) -> Void) {
        guard isConfigured else {
            completion([])
            return
        }
        db.collection("friend_requests")
            .whereField("to", isEqualTo: email)
            .whereField("status", isEqualTo: "pending")
            .addSnapshotListener { snapshot, _ in
                guard let documents = snapshot?.documents else {
                    completion([])
                    return
                }
                let requests = documents.compactMap { doc -> FriendRequest? in
                    let data = doc.data()
                    return FriendRequest(
                        id: doc.documentID,
                        from: data["from"] as? String ?? "",
                        to: data["to"] as? String ?? ""
                    )
                }
                completion(requests)
            }
    }

    func observeFriends(email: String, completion: @escaping ([UserProfile]) -> Void) {
        guard isConfigured else {
            completion([])
            return
        }
        db.collection("friends")
            .whereField("email", isEqualTo: email)
            .addSnapshotListener { snapshot, _ in
                guard let documents = snapshot?.documents else {
                    completion([])
                    return
                }
                let friends = documents.compactMap { doc -> UserProfile? in
                    let data = doc.data()
                    return UserProfile(
                        email: data["friendEmail"] as? String ?? "",
                        username: data["friendName"] as? String ?? "Kullanıcı",
                        xp: data["friendXp"] as? Int ?? 0,
                        coins: 0,
                        level: 1
                    )
                }
                completion(friends)
            }
    }

    func acceptFriendRequest(request: FriendRequest, myEmail: String, completion: @escaping (Result<Void, Error>) -> Void) {
        guard isConfigured else {
            completion(.success(()))
            return
        }
        db.collection("friend_requests").document(request.id).updateData(["status": "accepted"]) { error in
            if let error = error {
                completion(.failure(error))
                return
            }
            let friendData: [String: Any] = [
                "email": myEmail,
                "friendEmail": request.from,
                "friendName": request.from.components(separatedBy: "@").first ?? "Kullanıcı",
                "friendXp": 0,
                "createdAt": Timestamp()
            ]
            Firestore.firestore().collection("friends").addDocument(data: friendData) { _ in
                completion(.success(()))
            }
        }
    }

    // MARK: - Incoming Tasks

    func fetchIncomingTasks(email: String, completion: @escaping ([IncomingTask]) -> Void) {
        guard isConfigured else {
            completion([])
            return
        }
        db.collection("users").document(email).collection("incoming_tasks").getDocuments { snapshot, _ in
            guard let documents = snapshot?.documents else {
                completion([])
                return
            }
            let tasks = documents.compactMap { doc -> IncomingTask? in
                let data = doc.data()
                return IncomingTask(
                    id: doc.documentID,
                    title: data["title"] as? String ?? "Görev",
                    reward: data["reward"] as? Int ?? 50,
                    senderName: data["senderName"] as? String ?? "Bir Arkadaş"
                )
            }
            completion(tasks)
        }
    }

    func deleteIncomingTask(email: String, docId: String, completion: @escaping (Result<Void, Error>) -> Void) {
        guard isConfigured else {
            completion(.success(()))
            return
        }
        db.collection("users").document(email).collection("incoming_tasks").document(docId).delete { error in
            if let error = error {
                completion(.failure(error))
            } else {
                completion(.success(()))
            }
        }
    }

    // MARK: - Storage

    func uploadProfilePhoto(email: String, imageData: Data, completion: @escaping (Result<String, Error>) -> Void) {
        guard isConfigured else {
            completion(.failure(BackendError.serverError))
            return
        }
        let ref = storage.reference().child("profile_photos/\(email).jpg")
        ref.putData(imageData, metadata: nil) { _, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            ref.downloadURL { url, error in
                if let error = error {
                    completion(.failure(error))
                } else if let url = url {
                    completion(.success(url.absoluteString))
                }
            }
        }
    }
}

struct LiveFocusUser: Identifiable {
    let id = UUID()
    let email: String
    let taskTitle: String
    let sessionDuration: Int
}

struct FriendRequest: Identifiable {
    let id: String
    let from: String
    let to: String
}

struct IncomingTask: Identifiable {
    let id: String
    let title: String
    let reward: Int
    let senderName: String
}
