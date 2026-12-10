import Foundation
import FirebaseCore
import FirebaseFirestore
import FirebaseStorage

enum FirestoreServiceError: Error {
    case notConfigured
}

private func numberInt64(_ any: Any?) -> Int64? {
    switch any {
    case let value as Int64: return value
    case let value as Int: return Int64(value)
    case let value as Double: return Int64(value)
    case let value as NSNumber: return value.int64Value
    case let value as String: return Int64(value)
    default: return nil
    }
}

private final class NoopListener: NSObject, ListenerRegistration {
    func remove() {}
}

private final class CompositeListener: NSObject, ListenerRegistration {
    private let registrations: [ListenerRegistration]

    init(_ registrations: [ListenerRegistration]) {
        self.registrations = registrations
    }

    func remove() {
        registrations.forEach { $0.remove() }
    }
}

final class FirestoreService {
    static let shared = FirestoreService()

    private init() {}

    private var isConfigured: Bool {
        FirebaseApp.app() != nil
    }

    private var db: Firestore { Firestore.firestore() }
    private var storage: Storage { Storage.storage() }

    private func cleanEmail(_ email: String?) -> String {
        (email ?? "").trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
    }

    private func isGuestEmail(_ email: String) -> Bool {
        email.hasPrefix("misafir_") || email.hasPrefix("guest_")
    }

    // MARK: - User Profile

    func fetchUserDoc(email: String?, uid: String?) async -> [String: Any]? {
        guard isConfigured else { return nil }
        let emailId = cleanEmail(email)
        if !emailId.isEmpty,
           let snapshot = try? await db.collection(FirestorePaths.Collection.users).document(emailId).getDocument(),
           let data = snapshot.data() {
            return data
        }
        let uidId = uid ?? ""
        if !uidId.isEmpty,
           let snapshot = try? await db.collection(FirestorePaths.Collection.users).document(uidId).getDocument(),
           let data = snapshot.data() {
            return data
        }
        return nil
    }

    func syncProfile(map: [String: Any], email: String?, uid: String?) {
        guard isConfigured else { return }
        let emailId = cleanEmail(email)
        if !emailId.isEmpty {
            db.collection(FirestorePaths.Collection.users).document(emailId).setData(map, merge: true)
        }
        if let uid = uid, !uid.isEmpty {
            db.collection(FirestorePaths.Collection.users).document(uid).setData(map, merge: true)
        }
    }

    // MARK: - Leaderboard

    func syncLeaderboard(map: [String: Any], uid: String, email: String) async {
        guard isConfigured, !uid.isEmpty else { return }
        try? await db.collection(FirestorePaths.Collection.leaderboard).document(uid).setData(map, merge: true)
    }

    func cleanupStaleLeaderboard(email: String, keepUid: String) async {
        guard isConfigured else { return }
        let emailId = cleanEmail(email)
        guard !emailId.isEmpty else { return }
        guard let snapshot = try? await db.collection(FirestorePaths.Collection.leaderboard)
            .whereField(FirestorePaths.LeaderboardField.email, isEqualTo: emailId)
            .getDocuments() else { return }
        for document in snapshot.documents where document.documentID != keepUid {
            try? await document.reference.delete()
        }
    }

    func deleteLeaderboard(uid: String) async {
        guard isConfigured, !uid.isEmpty else { return }
        try? await db.collection(FirestorePaths.Collection.leaderboard).document(uid).delete()
    }

    func deleteUserData(email: String?, uid: String?) async {
        guard isConfigured else { return }
        let emailId = cleanEmail(email)
        let uidId = uid ?? ""
        var ids: [String] = []
        if !emailId.isEmpty { ids.append(emailId) }
        if !uidId.isEmpty && uidId != emailId { ids.append(uidId) }

        for id in ids {
            let userRef = db.collection(FirestorePaths.Collection.users).document(id)
            for sub in [FirestorePaths.Collection.tasks, FirestorePaths.Collection.friends, FirestorePaths.Collection.friendRequests, FirestorePaths.Collection.incomingTasks] {
                if let snapshot = try? await userRef.collection(sub).getDocuments() {
                    for document in snapshot.documents {
                        try? await document.reference.delete()
                    }
                }
            }
            try? await userRef.delete()
            try? await db.collection(FirestorePaths.Collection.liveFocus).document(id).delete()
        }

        if !uidId.isEmpty {
            try? await db.collection(FirestorePaths.Collection.leaderboard).document(uidId).delete()
        }
        if !emailId.isEmpty {
            try? await db.collection(FirestorePaths.Collection.leaderboard).document(emailId).delete()
        }
    }

    func listenLeaderboard(limit: Int = 50, onChange: @escaping ([LeaderboardUser]) -> Void) -> ListenerRegistration {
        guard isConfigured else {
            onChange([])
            return NoopListener()
        }
        return db.collection(FirestorePaths.Collection.leaderboard)
            .order(by: FirestorePaths.LeaderboardField.score, descending: true)
            .limit(to: limit)
            .addSnapshotListener { snapshot, _ in
                guard let snapshot = snapshot else {
                    onChange([])
                    return
                }
                let users = snapshot.documents.compactMap { document -> LeaderboardUser? in
                    let user = LeaderboardUser(from: document.data(), docId: document.documentID)
                    if user.uid.hasPrefix("bot_") { return nil }
                    if user.email.hasSuffix("@focus.bot") { return nil }
                    if self.isGuestEmail(user.email) { return nil }
                    return user
                }
                var byKey: [String: LeaderboardUser] = [:]
                for user in users {
                    let key = user.email.isEmpty ? user.uid : user.email
                    if let existing = byKey[key], existing.score >= user.score { continue }
                    byKey[key] = user
                }
                onChange(byKey.values.sorted { $0.score > $1.score })
            }
    }

    func listenLeaderboardMembers(emails: [String], onChange: @escaping ([LeaderboardUser]) -> Void) -> ListenerRegistration? {
        guard isConfigured else {
            onChange([])
            return nil
        }
        let unique = Array(Set(emails.map { cleanEmail($0) }.filter { !$0.isEmpty }))
        guard !unique.isEmpty else {
            onChange([])
            return nil
        }
        let chunks = stride(from: 0, to: unique.count, by: 10).map { start in
            Array(unique[start..<min(start + 10, unique.count)])
        }
        var results: [Int: [LeaderboardUser]] = [:]
        let lock = NSLock()
        var registrations: [ListenerRegistration] = []
        for (index, chunk) in chunks.enumerated() {
            let registration = db.collection(FirestorePaths.Collection.leaderboard)
                .whereField(FirestorePaths.LeaderboardField.email, in: chunk)
                .addSnapshotListener { snapshot, _ in
                    let users = (snapshot?.documents ?? []).map { LeaderboardUser(from: $0.data(), docId: $0.documentID) }
                    lock.lock()
                    results[index] = users
                    let merged = results.keys.sorted().flatMap { results[$0] ?? [] }
                    lock.unlock()
                    onChange(merged)
                }
            registrations.append(registration)
        }
        return CompositeListener(registrations)
    }

    func searchUser(email: String) async -> LeaderboardUser? {
        guard isConfigured else { return nil }
        let emailId = cleanEmail(email)
        guard !emailId.isEmpty else { return nil }
        if let snapshot = try? await db.collection(FirestorePaths.Collection.leaderboard)
            .whereField(FirestorePaths.LeaderboardField.email, isEqualTo: emailId)
            .limit(to: 1)
            .getDocuments(),
           let document = snapshot.documents.first {
            return LeaderboardUser(from: document.data(), docId: document.documentID)
        }
        if let snapshot = try? await db.collection(FirestorePaths.Collection.users)
            .whereField(FirestorePaths.UserField.email, isEqualTo: emailId)
            .limit(to: 1)
            .getDocuments(),
           let document = snapshot.documents.first {
            let data = document.data()
            var user = LeaderboardUser(from: data, docId: document.documentID)
            if user.score == 0, let xp = numberInt64(data[FirestorePaths.UserField.userXp]) {
                user.score = xp
            }
            if user.email.isEmpty { user.email = emailId }
            return user
        }
        return nil
    }

    // MARK: - Tasks

    func setTask(email: String, data: [String: Any], id: Int64) {
        guard isConfigured else { return }
        let emailId = cleanEmail(email)
        guard !emailId.isEmpty else { return }
        db.collection(FirestorePaths.Collection.users).document(emailId)
            .collection(FirestorePaths.Collection.tasks).document(String(id))
            .setData(data)
    }

    func deleteTask(email: String, id: Int64) {
        guard isConfigured else { return }
        let emailId = cleanEmail(email)
        guard !emailId.isEmpty else { return }
        db.collection(FirestorePaths.Collection.users).document(emailId)
            .collection(FirestorePaths.Collection.tasks).document(String(id))
            .delete()
    }

    func fetchTasks(email: String?, uid: String?) async -> [[String: Any]] {
        guard isConfigured else { return [] }
        var results: [[String: Any]] = []
        var seen = Set<String>()
        let ids = [cleanEmail(email), uid ?? ""].filter { !$0.isEmpty }
        for id in ids {
            guard let snapshot = try? await db.collection(FirestorePaths.Collection.users).document(id)
                .collection(FirestorePaths.Collection.tasks).getDocuments() else { continue }
            for document in snapshot.documents where !seen.contains(document.documentID) {
                seen.insert(document.documentID)
                var data = document.data()
                data[FirestorePaths.docIdKey] = document.documentID
                results.append(data)
            }
        }
        return results
    }

    // MARK: - Live Focus

    func setLiveFocus(docId: String, data: [String: Any]) {
        guard isConfigured, !docId.isEmpty else { return }
        db.collection(FirestorePaths.Collection.liveFocus).document(docId).setData(data, merge: true)
    }

    func deleteLiveFocus(docId: String) {
        guard isConfigured, !docId.isEmpty else { return }
        db.collection(FirestorePaths.Collection.liveFocus).document(docId).delete()
    }

    func listenLiveFocus(onChange: @escaping ([LiveFocusPeer]) -> Void) -> ListenerRegistration {
        guard isConfigured else {
            onChange([])
            return NoopListener()
        }
        return db.collection(FirestorePaths.Collection.liveFocus)
            .addSnapshotListener { snapshot, _ in
                guard let snapshot = snapshot else {
                    onChange([])
                    return
                }
                let now = nowMs()
                let peers = snapshot.documents.compactMap { document -> LiveFocusPeer? in
                    let peer = LiveFocusPeer(from: document.data(), docId: document.documentID)
                    if now - peer.lastUpdate > 60000 { return nil }
                    return peer
                }
                onChange(peers)
            }
    }

    func sendEmoji(targetDocId: String, emoji: String) {
        guard isConfigured, !targetDocId.isEmpty else { return }
        let data: [String: Any] = [
            FirestorePaths.LeaderboardField.latestEmoji: emoji,
            FirestorePaths.LeaderboardField.emojiTime: nowMs()
        ]
        db.collection(FirestorePaths.Collection.liveFocus).document(targetDocId).setData(data, merge: true)
    }

    // MARK: - Library Presence

    func writeLibraryPresence(docId: String, data: [String: Any]) async throws {
        guard isConfigured else { throw FirestoreServiceError.notConfigured }
        guard !docId.isEmpty else { throw FirestoreServiceError.notConfigured }
        var payload = data
        payload[FirestorePaths.LibraryField.serverTs] = FieldValue.serverTimestamp()
        try await db.collection(FirestorePaths.Collection.liveFocus).document(docId).setData(payload, merge: true)
    }

    func leaveLibrary(docId: String) {
        guard isConfigured, !docId.isEmpty else { return }
        let data: [String: Any] = [
            FirestorePaths.LibraryField.inLibrary: false,
            FirestorePaths.LibraryField.ttlMs: 0
        ]
        db.collection(FirestorePaths.Collection.liveFocus).document(docId).setData(data, merge: true)
    }

    func listenLibrary(onChange: @escaping ([[String: Any]]) -> Void) -> ListenerRegistration {
        guard isConfigured else {
            onChange([])
            return NoopListener()
        }
        return db.collection(FirestorePaths.Collection.liveFocus)
            .whereField(FirestorePaths.LibraryField.inLibrary, isEqualTo: true)
            .addSnapshotListener { snapshot, _ in
                guard let snapshot = snapshot else {
                    onChange([])
                    return
                }
                let docs = snapshot.documents.map { document -> [String: Any] in
                    var data = document.data()
                    data[FirestorePaths.docIdKey] = document.documentID
                    return data
                }
                onChange(docs)
            }
    }

    // MARK: - Friends

    var isAvailable: Bool { isConfigured }

    private func ownerIds(uid: String?, email: String?) -> [String] {
        var ids: [String] = []
        if let uid, !uid.isEmpty, !ids.contains(uid) { ids.append(uid) }
        let clean = cleanEmail(email)
        if !clean.isEmpty, !ids.contains(clean) { ids.append(clean) }
        return ids
    }

    func listenFriendSubcollections(
        uid: String?,
        email: String?,
        onFriends: @escaping ([LeaderboardUser]) -> Void,
        onRequests: @escaping ([LeaderboardUser]) -> Void
    ) -> [ListenerRegistration] {
        guard isConfigured else {
            onFriends([])
            onRequests([])
            return []
        }
        let ids = ownerIds(uid: uid, email: email)
        guard !ids.isEmpty else {
            onFriends([])
            onRequests([])
            return []
        }
        var registrations: [ListenerRegistration] = []
        var friendBuckets: [String: [LeaderboardUser]] = [:]
        var requestBuckets: [String: [LeaderboardUser]] = [:]
        let lock = NSLock()

        for ownerId in ids {
            let ownerRef = db.collection(FirestorePaths.Collection.users).document(ownerId)
            let friendsListener = ownerRef.collection(FirestorePaths.Collection.friends)
                .addSnapshotListener { snapshot, _ in
                    let users = (snapshot?.documents ?? []).map { LeaderboardUser(from: $0.data(), docId: $0.documentID) }
                    lock.lock()
                    friendBuckets[ownerId] = users
                    let merged = Self.mergeUsers(friendBuckets)
                    lock.unlock()
                    onFriends(merged)
                }
            let requestsListener = ownerRef.collection(FirestorePaths.Collection.friendRequests)
                .addSnapshotListener { snapshot, _ in
                    let users = (snapshot?.documents ?? []).map { LeaderboardUser(from: $0.data(), docId: $0.documentID) }
                    lock.lock()
                    requestBuckets[ownerId] = users
                    let merged = Self.mergeUsers(requestBuckets)
                    lock.unlock()
                    onRequests(merged)
                }
            registrations.append(friendsListener)
            registrations.append(requestsListener)
        }
        return registrations
    }

    private static func mergeUsers(_ buckets: [String: [LeaderboardUser]]) -> [LeaderboardUser] {
        var seen = Set<String>()
        var merged: [LeaderboardUser] = []
        for users in buckets.values {
            for user in users {
                let key = user.email.isEmpty ? user.uid : user.email.lowercased()
                guard !key.isEmpty, !seen.contains(key) else { continue }
                seen.insert(key)
                merged.append(user)
            }
        }
        return merged
    }

    func sendFriendRequest(
        fromEmail: String,
        fromName: String,
        fromUid: String?,
        toEmail: String,
        toUid: String?
    ) async throws {
        guard isConfigured else { throw FirestoreServiceError.notConfigured }
        let targetIds = ownerIds(uid: toUid, email: toEmail)
        guard let targetId = targetIds.first else { throw FirestoreServiceError.notConfigured }
        let myId = (fromUid?.isEmpty == false ? fromUid! : cleanEmail(fromEmail))
        guard !myId.isEmpty else { throw FirestoreServiceError.notConfigured }
        let data: [String: Any] = [
            FirestorePaths.LeaderboardField.uid: myId,
            FirestorePaths.LeaderboardField.name: fromName,
            FirestorePaths.LeaderboardField.email: cleanEmail(fromEmail),
            FirestorePaths.LeaderboardField.score: 0,
            FirestorePaths.LeaderboardField.timestamp: nowMs()
        ]
        try await db.collection(FirestorePaths.Collection.users).document(targetId)
            .collection(FirestorePaths.Collection.friendRequests).document(myId)
            .setData(data, merge: true)
    }

    func acceptFriendRequest(
        myEmail: String,
        myUid: String?,
        request: LeaderboardUser
    ) async {
        guard isConfigured else { return }
        let myIds = ownerIds(uid: myUid, email: myEmail)
        guard !myIds.isEmpty else { return }
        let friendId = request.uid.isEmpty ? cleanEmail(request.email) : request.uid
        guard !friendId.isEmpty else { return }
        let data: [String: Any] = [
            FirestorePaths.LeaderboardField.uid: friendId,
            FirestorePaths.LeaderboardField.name: request.name,
            FirestorePaths.LeaderboardField.email: cleanEmail(request.email),
            FirestorePaths.LeaderboardField.score: request.score,
            FirestorePaths.LeaderboardField.timestamp: nowMs()
        ]
        for myId in myIds {
            let ownerRef = db.collection(FirestorePaths.Collection.users).document(myId)
            try? await ownerRef.collection(FirestorePaths.Collection.friends).document(friendId)
                .setData(data, merge: true)
            try? await ownerRef.collection(FirestorePaths.Collection.friendRequests).document(friendId).delete()
            if request.uid != friendId {
                try? await ownerRef.collection(FirestorePaths.Collection.friendRequests).document(request.uid).delete()
            }
        }
    }

    func removeFriend(myEmail: String, myUid: String?, friendUid: String, friendEmail: String) async {
        guard isConfigured else { return }
        let myIds = ownerIds(uid: myUid, email: myEmail)
        let friendIds = ownerIds(uid: friendUid, email: friendEmail)
        guard !myIds.isEmpty, !friendIds.isEmpty else { return }
        for myId in myIds {
            let ownerRef = db.collection(FirestorePaths.Collection.users).document(myId)
            for friendId in friendIds {
                try? await ownerRef.collection(FirestorePaths.Collection.friends).document(friendId).delete()
            }
        }
    }

    // MARK: - Incoming Tasks

    func sendIncomingTask(toEmail: String, title: String, reward: Int, senderName: String) async throws {
        guard isConfigured else { throw FirestoreServiceError.notConfigured }
        let emailId = cleanEmail(toEmail)
        guard !emailId.isEmpty else { throw FirestoreServiceError.notConfigured }
        let data: [String: Any] = [
            FirestorePaths.IncomingTaskField.title: title,
            FirestorePaths.IncomingTaskField.reward: reward,
            FirestorePaths.IncomingTaskField.senderName: senderName,
            FirestorePaths.IncomingTaskField.timestamp: nowMs()
        ]
        try await db.collection(FirestorePaths.Collection.users).document(emailId)
            .collection(FirestorePaths.Collection.incomingTasks)
            .addDocument(data: data)
    }

    func fetchIncomingTasks(email: String) async -> [(id: String, data: [String: Any])] {
        guard isConfigured else { return [] }
        let emailId = cleanEmail(email)
        guard !emailId.isEmpty else { return [] }
        guard let snapshot = try? await db.collection(FirestorePaths.Collection.users).document(emailId)
            .collection(FirestorePaths.Collection.incomingTasks).getDocuments() else { return [] }
        return snapshot.documents.map { ($0.documentID, $0.data()) }
    }

    func deleteIncomingTask(email: String, docId: String) async {
        guard isConfigured, !docId.isEmpty else { return }
        let emailId = cleanEmail(email)
        guard !emailId.isEmpty else { return }
        try? await db.collection(FirestorePaths.Collection.users).document(emailId)
            .collection(FirestorePaths.Collection.incomingTasks).document(docId).delete()
    }

    // MARK: - Messages

    func sendMessage(_ m: DirectMessage) async throws {
        guard isConfigured else { throw FirestoreServiceError.notConfigured }
        guard !m.id.isEmpty else { throw FirestoreServiceError.notConfigured }
        try await db.collection(FirestorePaths.Collection.messages).document(m.id).setData(m.toFirestore())
    }

    func listenMessages(email: String, onChange: @escaping ([DirectMessage]) -> Void) -> [ListenerRegistration] {
        guard isConfigured else {
            onChange([])
            return []
        }
        let emailId = cleanEmail(email)
        guard !emailId.isEmpty else {
            onChange([])
            return []
        }
        var incoming: [String: DirectMessage] = [:]
        var outgoing: [String: DirectMessage] = [:]
        let lock = NSLock()
        let emit = {
            lock.lock()
            var merged = incoming
            for (key, value) in outgoing { merged[key] = value }
            let messages = merged.values.sorted { $0.timestamp < $1.timestamp }
            lock.unlock()
            onChange(messages)
        }
        let incomingListener = db.collection(FirestorePaths.Collection.messages)
            .whereField(FirestorePaths.MessageField.to, isEqualTo: emailId)
            .addSnapshotListener { snapshot, _ in
                var latest: [String: DirectMessage] = [:]
                for document in snapshot?.documents ?? [] {
                    let message = DirectMessage(from: document.data(), docId: document.documentID)
                    latest[message.id] = message
                }
                lock.lock()
                incoming = latest
                lock.unlock()
                emit()
            }
        let outgoingListener = db.collection(FirestorePaths.Collection.messages)
            .whereField(FirestorePaths.MessageField.from, isEqualTo: emailId)
            .addSnapshotListener { snapshot, _ in
                var latest: [String: DirectMessage] = [:]
                for document in snapshot?.documents ?? [] {
                    let message = DirectMessage(from: document.data(), docId: document.documentID)
                    latest[message.id] = message
                }
                lock.lock()
                outgoing = latest
                lock.unlock()
                emit()
            }
        return [incomingListener, outgoingListener]
    }

    // MARK: - Moderasyon (şikayet / engelleme)

    func reportUser(reporterEmail: String, reportedEmail: String, reportedName: String, reason: String, detail: String) async throws {
        guard isConfigured else { throw FirestoreServiceError.notConfigured }
        let data: [String: Any] = [
            FirestorePaths.ReportField.reporterEmail: cleanEmail(reporterEmail),
            FirestorePaths.ReportField.reportedEmail: cleanEmail(reportedEmail),
            FirestorePaths.ReportField.reportedName: reportedName,
            FirestorePaths.ReportField.reason: reason,
            FirestorePaths.ReportField.detail: detail,
            FirestorePaths.ReportField.createdAt: FieldValue.serverTimestamp()
        ]
        try await db.collection(FirestorePaths.Collection.reports).addDocument(data: data)
    }

    func setBlockedEmails(email: String, blocked: [String]) async {
        guard isConfigured else { return }
        let emailId = cleanEmail(email)
        guard !emailId.isEmpty else { return }
        try? await db.collection(FirestorePaths.Collection.users).document(emailId)
            .setData([FirestorePaths.UserField.blockedEmails: blocked.map { cleanEmail($0) }], merge: true)
    }

    // MARK: - Teams

    func createTeam(_ t: Team) async throws {
        guard isConfigured else { throw FirestoreServiceError.notConfigured }
        guard !t.id.isEmpty else { throw FirestoreServiceError.notConfigured }
        try await db.collection(FirestorePaths.Collection.teams).document(t.id).setData(t.toFirestore())
    }

    func findTeam(inviteCode: String) async -> Team? {
        guard isConfigured else { return nil }
        let code = inviteCode.trimmingCharacters(in: .whitespacesAndNewlines).uppercased()
        guard !code.isEmpty else { return nil }
        guard let snapshot = try? await db.collection(FirestorePaths.Collection.teams)
            .whereField(FirestorePaths.TeamField.inviteCode, isEqualTo: code)
            .limit(to: 1)
            .getDocuments(),
              let document = snapshot.documents.first else { return nil }
        return Team(from: document.data(), docId: document.documentID)
    }

    func updateTeamMembers(teamId: String, emails: [String], creatorUid: String? = nil) async throws {
        guard isConfigured else { throw FirestoreServiceError.notConfigured }
        guard !teamId.isEmpty else { throw FirestoreServiceError.notConfigured }
        var data: [String: Any] = [FirestorePaths.TeamField.memberEmails: emails]
        if let creatorUid = creatorUid, !creatorUid.isEmpty {
            data[FirestorePaths.TeamField.creatorUid] = creatorUid
        }
        try await db.collection(FirestorePaths.Collection.teams).document(teamId)
            .updateData(data)
    }

    func fetchTeam(id: String) async -> Team? {
        guard isConfigured, !id.isEmpty else { return nil }
        guard let snapshot = try? await db.collection(FirestorePaths.Collection.teams).document(id).getDocument(),
              snapshot.exists else { return nil }
        return Team(from: snapshot.data() ?? [:], docId: snapshot.documentID)
    }

    func deleteTeam(teamId: String) async throws {
        guard isConfigured else { throw FirestoreServiceError.notConfigured }
        guard !teamId.isEmpty else { throw FirestoreServiceError.notConfigured }
        try await db.collection(FirestorePaths.Collection.teams).document(teamId).delete()
    }

    func listenTeam(id: String, onChange: @escaping (Team?) -> Void) -> ListenerRegistration {
        guard isConfigured, !id.isEmpty else {
            onChange(nil)
            return NoopListener()
        }
        return db.collection(FirestorePaths.Collection.teams).document(id)
            .addSnapshotListener { snapshot, _ in
                guard let snapshot = snapshot, snapshot.exists else {
                    onChange(nil)
                    return
                }
                onChange(Team(from: snapshot.data() ?? [:], docId: snapshot.documentID))
            }
    }

    func listenTopTeams(onChange: @escaping ([Team]) -> Void) -> ListenerRegistration {
        guard isConfigured else {
            onChange([])
            return NoopListener()
        }
        return db.collection(FirestorePaths.Collection.teams)
            .order(by: FirestorePaths.TeamField.totalTeamXp, descending: true)
            .limit(to: 10)
            .addSnapshotListener { snapshot, _ in
                let teams = (snapshot?.documents ?? []).map { Team(from: $0.data(), docId: $0.documentID) }
                onChange(teams)
            }
    }

    func incrementTeamXp(teamId: String, amount: Int) async {
        guard isConfigured, !teamId.isEmpty else { return }
        let ref = db.collection(FirestorePaths.Collection.teams).document(teamId)
        _ = try? await db.runTransaction { (transaction: Transaction, errorPointer: ErrorPointer) -> Void in
            do {
                let snapshot = try transaction.getDocument(ref)
                guard snapshot.exists else { return }
                let data = snapshot.data() ?? [:]
                let weekly = numberInt64(data[FirestorePaths.TeamField.currentWeeklyXp]) ?? 0
                let total = numberInt64(data[FirestorePaths.TeamField.totalTeamXp]) ?? 0
                transaction.updateData([
                    FirestorePaths.TeamField.currentWeeklyXp: weekly + Int64(amount),
                    FirestorePaths.TeamField.totalTeamXp: total + Int64(amount)
                ], forDocument: ref)
            } catch {
                if let pointer = errorPointer {
                    pointer.pointee = error as NSError
                }
            }
        }
    }

    func setUserTeamId(uid: String?, email: String?, teamId: String?) {
        guard isConfigured else { return }
        let data: [String: Any] = [FirestorePaths.UserField.teamId: teamId ?? NSNull()]
        if let uid = uid, !uid.isEmpty {
            db.collection(FirestorePaths.Collection.users).document(uid).setData(data, merge: true)
        }
        let emailId = cleanEmail(email)
        if !emailId.isEmpty {
            db.collection(FirestorePaths.Collection.users).document(emailId).setData(data, merge: true)
        }
    }

    // MARK: - Remote Config

    func fetchUpdateInfo() async -> AppUpdateInfo? {
        guard isConfigured else { return nil }
        guard let snapshot = try? await db.collection(FirestorePaths.Collection.appConfig)
            .document(FirestorePaths.Document.updateInfo).getDocument(),
              snapshot.exists else { return nil }
        let data = snapshot.data() ?? [:]
        return AppUpdateInfo(
            versionCode: Int(numberInt64(data[FirestorePaths.UpdateField.versionCode]) ?? 0),
            iosVersionCode: Int(numberInt64(data[FirestorePaths.UpdateField.iosVersionCode]) ?? 0),
            notes: data[FirestorePaths.UpdateField.notes] as? String ?? "",
            versionName: data[FirestorePaths.UpdateField.versionName] as? String ?? "Yeni Sürüm"
        )
    }

    func fetchAdsConfig() async -> AdsRemoteConfig {
        var config = AdsRemoteConfig()
        guard isConfigured else { return config }
        guard let snapshot = try? await db.collection(FirestorePaths.Collection.appConfig)
            .document(FirestorePaths.Document.ads).getDocument(),
              snapshot.exists else { return config }
        let data = snapshot.data() ?? [:]
        if let enabled = data[FirestorePaths.AdsField.interstitialEnabled] as? Bool {
            config.interstitialEnabled = enabled
        }
        if let cooldown = numberInt64(data[FirestorePaths.AdsField.cooldownSec]) {
            config.cooldownSec = max(30, Int(cooldown))
        }
        if let every = numberInt64(data[FirestorePaths.AdsField.tabSwitchEvery]) {
            config.tabSwitchEvery = max(2, Int(every))
        }
        if let grace = numberInt64(data[FirestorePaths.AdsField.startupGraceSec]) {
            config.startupGraceSec = Int(grace)
        }
        return config
    }

    // MARK: - Storage

    func uploadProfilePhoto(uid: String, data: Data) async throws -> String {
        guard isConfigured else { throw FirestoreServiceError.notConfigured }
        guard !uid.isEmpty else { throw FirestoreServiceError.notConfigured }
        do {
            let ref = storage.reference().child("\(FirestorePaths.Storage.profiles)/\(uid).jpg")
            let metadata = StorageMetadata()
            metadata.contentType = "image/jpeg"
            _ = try await ref.putDataAsync(data, metadata: metadata)
            let url = try await ref.downloadURL()
            return "\(url.absoluteString)?t=\(nowMs())"
        } catch {
            // Firebase Storage kurulu değilse fotoğrafı Firestore'da base64 olarak sakla.
            print("[Profile] Storage yuklenemedi, Firestore base64'e dusuluyor: \(error)")
            let dataUri = "data:image/jpeg;base64,\(data.base64EncodedString())"
            try await db.collection(FirestorePaths.Collection.users).document(uid)
                .setData([FirestorePaths.UserField.photoUrl: dataUri], merge: true)
            return dataUri
        }
    }

    // MARK: - Timer

    func updateTimerTargetEnd(uid: String, ms: Int64) {
        guard isConfigured, !uid.isEmpty else { return }
        db.collection(FirestorePaths.Collection.users).document(uid)
            .updateData([FirestorePaths.UserField.timerTargetEnd: ms])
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
