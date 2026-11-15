import Foundation
import UserNotifications
import FirebaseFirestore

private final class SocialListenerGroup: NSObject, ListenerRegistration {
    private let registrations: [ListenerRegistration]

    init(_ registrations: [ListenerRegistration]) {
        self.registrations = registrations
    }

    func remove() {
        registrations.forEach { $0.remove() }
    }
}

extension AppViewModel {
    static let localFriendsKey = "local_friends_list"

    func loadLocalFriends() {
        friendsList = readLocalFriends()
    }

    func saveLocalFriends(_ friends: [LeaderboardUser]) {
        guard let data = try? JSONEncoder().encode(friends) else { return }
        UserDefaults.standard.set(data, forKey: AppViewModel.localFriendsKey)
    }

    func searchFriend(email: String) async -> String {
        guard !userEmail.isEmpty else {
            friendSearchStatus = "Arkadaş aramak için lütfen giriş yapın veya misafir oturumu açın."
            return friendSearchStatus
        }
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        guard !cleanEmail.isEmpty else { return friendSearchStatus }
        friendSearchStatus = "Aranıyor..."
        guard var found = await firestoreService.searchUser(email: cleanEmail) else {
            searchedUser = nil
            friendSearchStatus = "Kullanıcı bulunamadı! (Kullanıcının sistemde kaydı olmayabilir)"
            return friendSearchStatus
        }
        if found.email.isEmpty { found.email = cleanEmail }
        searchedUser = found
        friendSearchStatus = "Kullanıcı bulundu!"
        return friendSearchStatus
    }

    func addFriend(_ user: LeaderboardUser) async -> String {
        var myEmail = userEmail.lowercased()
        if myEmail.isEmpty {
            myEmail = (authService.currentUser?.email ?? UserDefaults.standard.string(forKey: "saved_email") ?? "").lowercased()
        }
        if myEmail.isEmpty {
            myEmail = "guest_\(authService.currentUser?.uid ?? String(nowMs()))@focuspath.local"
            userEmail = myEmail
        }

        let cleanTargetEmail = user.email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        guard !cleanTargetEmail.isEmpty else { return "Hedef e-posta adresi geçerli değil." }
        guard myEmail != cleanTargetEmail else { return "Kendinizi arkadaş olarak ekleyemezsiniz." }

        let targetDocId = user.uid.isEmpty ? cleanTargetEmail : user.uid
        let friendUser = LeaderboardUser(
            uid: targetDocId,
            name: user.name,
            email: cleanTargetEmail,
            score: 0,
            timestamp: nowMs()
        )

        var local = readLocalFriends()
        if !local.contains(where: { $0.email.lowercased() == cleanTargetEmail || $0.uid == targetDocId }) {
            local.append(friendUser)
            saveLocalFriends(local)
        }
        if !friendsList.contains(where: { $0.email.lowercased() == cleanTargetEmail || $0.uid == targetDocId }) {
            friendsList.append(friendUser)
        }
        return "İstek gönderildi!"
    }

    func acceptFriendRequest(_ request: LeaderboardUser) -> String {
        guard !userEmail.isEmpty else { return "" }
        let requestEmail = request.email.lowercased()
        var local = readLocalFriends()
        if !local.contains(where: { $0.email.lowercased() == requestEmail || $0.uid == request.uid }) {
            local.append(request)
            saveLocalFriends(local)
        }
        if !friendsList.contains(where: { $0.email.lowercased() == requestEmail || $0.uid == request.uid }) {
            friendsList.append(request)
        }
        cloudFriendRequests.removeAll { $0.uid == request.uid || $0.email.lowercased() == requestEmail }
        return "Artık arkadaşsınız!"
    }

    func removeFriend(uid: String, email: String) -> String {
        let cleanEmail = email.lowercased()
        var local = readLocalFriends()
        local.removeAll { $0.uid == uid || $0.email.lowercased() == cleanEmail }
        saveLocalFriends(local)
        friendsList.removeAll { $0.uid == uid || $0.email.lowercased() == cleanEmail }
        return "Arkadaş silindi."
    }

    func sendTaskToFriend(friend: LeaderboardUser, title: String, reward: Int) async -> String {
        let senderName = authService.currentUser?.displayName ?? "Bir Arkadaş"
        do {
            try await firestoreService.sendIncomingTask(
                toEmail: friend.email,
                title: title,
                reward: reward,
                senderName: senderName
            )
            return "Görev başarıyla gönderildi!"
        } catch {
            return "Görev gönderilemedi."
        }
    }

    func fetchIncomingTasks() async {
        guard !userEmail.isEmpty else {
            incomingTasks = []
            return
        }
        let docs = await firestoreService.fetchIncomingTasks(email: userEmail)
        incomingTasks = docs.map { doc in
            IncomingTask(
                id: doc.id,
                title: doc.data[FirestorePaths.IncomingTaskField.title] as? String ?? "Görev",
                reward: (doc.data[FirestorePaths.IncomingTaskField.reward] as? NSNumber)?.intValue ?? 50,
                senderName: doc.data[FirestorePaths.IncomingTaskField.senderName] as? String ?? "Bir Arkadaş"
            )
        }
    }

    func acceptIncomingTask(_ task: IncomingTask) async {
        let item = TaskItem(
            title: "Arkadaştan: \(task.title)",
            notes: "Gönderen: \(task.senderName)",
            category: .genel,
            priority: 2,
            rewardCoins: task.reward
        )
        item.category = "Arkadaş"
        dataManager.addTask(item)
        loadTasks()
        syncTaskToCloud(item)
        incomingTasks.removeAll { $0.id == task.id }
        await firestoreService.deleteIncomingTask(email: userEmail, docId: task.id)
    }

    func sendDirectMessage(toEmail: String, toName: String, text: String) {
        let message = DirectMessage(
            id: UUID().uuidString,
            from: userEmail.lowercased(),
            fromName: displayName,
            to: toEmail,
            toName: toName,
            text: text,
            timestamp: nowMs()
        )
        socialSeenMessageIds.insert(message.id)
        Task { try? await firestoreService.sendMessage(message) }
    }

    func startSocialListeners() {
        loadLocalFriends()

        listeners["social_friends"]?.remove()
        listeners["social_requests"]?.remove()
        listeners["messages"]?.remove()

        let registrations = firestoreService.listenFriendSubcollections(
            uid: authService.currentUser?.uid,
            email: userEmail,
            onFriends: { [weak self] users in
                Task { @MainActor in
                    guard let self = self, !users.isEmpty else { return }
                    for user in users {
                        let exists = self.friendsList.contains {
                            $0.uid == user.uid || (!$0.email.isEmpty && $0.email.lowercased() == user.email.lowercased())
                        }
                        if !exists { self.friendsList.append(user) }
                    }
                }
            },
            onRequests: { [weak self] users in
                Task { @MainActor in
                    self?.cloudFriendRequests = users
                }
            }
        )
        if registrations.count == 2 {
            listeners["social_friends"] = registrations[0]
            listeners["social_requests"] = registrations[1]
        }

        let messageRegistrations = firestoreService.listenMessages(email: userEmail) { [weak self] messages in
            Task { @MainActor in
                self?.handleIncomingMessages(messages)
            }
        }
        if !messageRegistrations.isEmpty {
            listeners["messages"] = SocialListenerGroup(messageRegistrations)
        }
    }

    private func handleIncomingMessages(_ messages: [DirectMessage]) {
        directMessages = messages
        let myEmail = userEmail.lowercased()
        for message in messages where message.to.lowercased() == myEmail {
            if socialSeenMessageIds.contains(message.id) { continue }
            socialSeenMessageIds.insert(message.id)
            if nowMs() - message.timestamp < 10000 {
                postSocialNotification(body: "\(message.fromName): \(message.text)")
            }
        }
    }

    private func postSocialNotification(body: String) {
        let content = UNMutableNotificationContent()
        content.title = "FocusPath Sosyal"
        content.body = body
        content.sound = .default
        let request = UNNotificationRequest(
            identifier: "social_\(UUID().uuidString)",
            content: content,
            trigger: nil
        )
        UNUserNotificationCenter.current().add(request)
    }

    private func readLocalFriends() -> [LeaderboardUser] {
        guard let data = UserDefaults.standard.data(forKey: AppViewModel.localFriendsKey),
              let friends = try? JSONDecoder().decode([LeaderboardUser].self, from: data) else { return [] }
        return friends
    }
}
