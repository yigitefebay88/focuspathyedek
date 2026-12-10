import Foundation
import UIKit
import FirebaseAuth
import FirebaseFirestore

private func csInt64(_ any: Any?) -> Int64? {
    switch any {
    case let value as Int64: return value
    case let value as Int: return Int64(value)
    case let value as Double: return Int64(value)
    case let value as NSNumber: return value.int64Value
    case let value as String: return Int64(value)
    default: return nil
    }
}

private func csString(_ any: Any?) -> String? {
    switch any {
    case let value as String: return value
    case let value as NSNumber: return value.stringValue
    default: return nil
    }
}

private func csBool(_ any: Any?) -> Bool? {
    switch any {
    case let value as Bool: return value
    case let value as NSNumber: return value.boolValue
    case let value as String: return value == "true" || value == "1"
    default: return nil
    }
}

extension AppViewModel {
    var isFocusActive: Bool {
        timerIsRunning && timerMode == .focusing
    }

    var displayName: String {
        let name = authService.userName.trimmingCharacters(in: .whitespacesAndNewlines)
        if !name.isEmpty && name != "ANONYMOUS" && name != "Kullanıcı" { return name }
        let prefix = String(userEmail.split(separator: "@").first ?? "")
        return prefix.isEmpty ? "Kullanıcı" : prefix
    }

    func applyUserDataDoc(_ data: [String: Any]) {
        var profile = dataManager.userProfile
        if let xp = csInt64(data[FirestorePaths.UserField.userXp]), Int(xp) > profile.xp {
            profile.xp = Int(xp)
        }
        if let coins = csInt64(data[FirestorePaths.UserField.userCoins]) {
            profile.coins = Int(coins)
        }
        if let lifetime = csInt64(data[FirestorePaths.UserField.lifetimeCoins]) {
            profile.lifetimeCoins = Int(lifetime)
        }
        if let office = csInt64(data[FirestorePaths.UserField.officeLevel]), Int(office) > profile.officeLevel {
            profile.officeLevel = Int(office)
        }
        if csBool(data[FirestorePaths.UserField.isPremium]) == true {
            profile.isPremium = true
            isPremium = true
        }
        if let items = data[FirestorePaths.UserField.unlockedItems] as? [String] {
            var owned = dataManager.ownedUpgradeIds
            for item in items where !owned.contains(item) {
                owned.append(item)
            }
            dataManager.ownedUpgradeIds = owned
            ownedUpgrades = owned
        }
        if let name = csString(data[FirestorePaths.UserField.name]), !name.isEmpty, name != "ANONYMOUS" {
            profile.username = name
            authService.userName = name
            UserDefaults.standard.set(name, forKey: "user_username")
        }
        if let photo = csString(data[FirestorePaths.UserField.photoUrl]), !photo.isEmpty {
            let current = profile.photoUrl ?? ""
            if current.isEmpty || !current.hasPrefix("http") {
                profile.photoUrl = photo
                profilePhotoUrl = photo
                authService.userPhotoUrl = photo
                UserDefaults.standard.set(photo, forKey: "user_photoUrl")
            }
        }
        dataManager.userProfile = profile
        userProfile = profile
    }

    func fetchUserDataFromFirestore() async {
        let email = userEmail.lowercased()
        guard !email.isEmpty else { return }
        let uid = authService.currentUser?.uid
        if let data = await firestoreService.fetchUserDoc(email: email, uid: uid) {
            applyUserDataDoc(data)
            await mergeTasksFromCloud()
            syncXpToFirestore()
        } else {
            syncXpToFirestore()
        }
    }

    func mergeTasksFromCloud() async {
        let docs = await firestoreService.fetchTasks(email: userEmail, uid: authService.currentUser?.uid)
        guard !docs.isEmpty else { return }
        var byRemoteId: [Int64: TaskItem] = [:]
        for task in dataManager.fetchTasks() {
            byRemoteId[task.remoteId] = task
        }
        var changed = false
        var pendingParents: [(TaskItem, Int64)] = []
        for doc in docs {
            guard let remote = TaskItem(firestore: doc) else { continue }
            let parentRemoteId = csInt64(doc[FirestorePaths.TaskField.parentId]) ?? 0
            if let local = byRemoteId[remote.remoteId] {
                local.title = remote.title
                local.notes = remote.notes
                local.category = remote.category
                local.priority = remote.priority
                local.isCompleted = remote.isCompleted
                local.dueDate = remote.dueDate
                local.rewardCoins = remote.rewardCoins
                local.energyLevel = remote.energyLevel
                local.estimatedMinutes = remote.estimatedMinutes
                local.actualMinutes = remote.actualMinutes
                if parentRemoteId > 0 { pendingParents.append((local, parentRemoteId)) }
            } else {
                dataManager.addTask(remote)
                byRemoteId[remote.remoteId] = remote
                if parentRemoteId > 0 { pendingParents.append((remote, parentRemoteId)) }
            }
            changed = true
        }
        for (task, parentRemoteId) in pendingParents {
            if let parent = byRemoteId[parentRemoteId] {
                task.parentId = parent.id
            }
        }
        if changed {
            dataManager.save()
            loadTasks()
        }
    }

    func syncProfileToFirestore() {
        let email = userEmail.lowercased()
        guard !email.isEmpty else { return }
        let user = authService.currentUser
        let name = displayName
        let map: [String: Any] = [
            FirestorePaths.UserField.uid: user?.uid ?? "local_\(email.hashValue)",
            FirestorePaths.UserField.name: name,
            FirestorePaths.UserField.email: email,
            FirestorePaths.UserField.photoUrl: resolvedPhotoUrl(name: name),
            FirestorePaths.UserField.userXp: userProfile.xp,
            FirestorePaths.UserField.userCoins: userProfile.coins,
            FirestorePaths.UserField.lifetimeCoins: userProfile.lifetimeCoins,
            FirestorePaths.UserField.officeLevel: userProfile.officeLevel,
            FirestorePaths.UserField.unlockedItems: ownedUpgrades,
            FirestorePaths.UserField.isPremium: isPremium,
            FirestorePaths.UserField.lastSync: nowMs()
        ]
        firestoreService.syncProfile(map: map, email: email, uid: user?.uid)
    }

    func syncXpToFirestore(isFocusing: Bool = false, forcedPhotoUrl: String? = nil) {
        let email = userEmail.lowercased()
        guard !email.isEmpty else { return }
        let user = authService.currentUser
        let uid = user?.uid ?? "local_\(email.hashValue)"
        let name = displayName
        let photo = forcedPhotoUrl ?? resolvedPhotoUrl(name: name)
        let activeTask = tasks.first { !$0.isCompleted && $0.priority == 2 } ?? tasks.first { !$0.isCompleted }
        let map: [String: Any] = [
            FirestorePaths.LeaderboardField.uid: uid,
            FirestorePaths.LeaderboardField.email: email,
            FirestorePaths.LeaderboardField.score: Int64(userProfile.xp),
            FirestorePaths.LeaderboardField.userXp: userProfile.xp,
            FirestorePaths.LeaderboardField.userCoins: userProfile.coins,
            FirestorePaths.LeaderboardField.lifetimeCoins: userProfile.lifetimeCoins,
            FirestorePaths.LeaderboardField.level: userProfile.level,
            FirestorePaths.LeaderboardField.officeLevel: userProfile.officeLevel,
            FirestorePaths.LeaderboardField.photoUrl: photo,
            FirestorePaths.LeaderboardField.name: name,
            FirestorePaths.LeaderboardField.timestamp: nowMs(),
            FirestorePaths.LeaderboardField.isFocusing: isFocusing,
            FirestorePaths.LeaderboardField.focusing: isFocusing,
            FirestorePaths.LeaderboardField.currentTaskTitle: isFocusing ? (activeTask?.title ?? "") : ""
        ]
        Task { @MainActor in
            await firestoreService.syncLeaderboard(map: map, uid: uid, email: email)
            if leaderboardCleanupDoneFor != email {
                await firestoreService.cleanupStaleLeaderboard(email: email, keepUid: uid)
                leaderboardCleanupDoneFor = email
            }
            firestoreService.syncProfile(map: map, email: email, uid: user?.uid)
        }
    }

    func startLeaderboardListener() {
        listeners["leaderboard"]?.remove()
        listeners["leaderboard"] = firestoreService.listenLeaderboard { [weak self] users in
            Task { @MainActor in
                guard let self = self else { return }
                self.leaderboardUsers = users
                self.leaderboard = users.map { user in
                    UserProfile(
                        email: user.email,
                        username: user.name.isEmpty ? String(user.email.split(separator: "@").first ?? "") : user.name,
                        xp: Int(user.score),
                        level: user.level,
                        photoUrl: user.photoUrl,
                        isFocusing: user.isFocusing
                    )
                }
            }
        }
    }

    func startCloudHeartbeat() {
        cloudHeartbeat?.invalidate()
        cloudHeartbeat = nil
        guard !userEmail.isEmpty else { return }
        scheduleCloudHeartbeat()
    }

    private func scheduleCloudHeartbeat() {
        cloudHeartbeat?.invalidate()
        cloudHeartbeat = Timer.scheduledTimer(withTimeInterval: isFocusActive ? 30 : 180, repeats: false) { [weak self] _ in
            Task { @MainActor in
                guard let self = self else { return }
                let focusing = self.isFocusActive
                self.syncXpToFirestore(isFocusing: focusing)
                self.scheduleCloudHeartbeat()
            }
        }
    }

    func syncTaskToCloud(_ task: TaskItem) {
        let email = userEmail.lowercased()
        guard !email.isEmpty, task.remoteId != 0 else { return }
        let parentRemoteId = task.parentId.flatMap { parentId in
            tasks.first { $0.id == parentId }?.remoteId
        } ?? 0
        firestoreService.setTask(email: email, data: task.toFirestore(parentRemoteId: parentRemoteId), id: task.remoteId)
    }

    func deleteTaskFromCloud(_ task: TaskItem, subtaskRemoteIds: [Int64] = []) {
        let email = userEmail.lowercased()
        guard !email.isEmpty else { return }
        var ids = subtaskRemoteIds
        if task.remoteId != 0 { ids.insert(task.remoteId, at: 0) }
        for id in ids where id != 0 {
            firestoreService.deleteTask(email: email, id: id)
        }
    }

    func incrementTeamXp(_ amount: Int) {
        guard let team = userTeam else { return }
        Task { await firestoreService.incrementTeamXp(teamId: team.id, amount: amount) }
    }

    func updateProfilePicture(data: Data) {
        guard let user = authService.currentUser, !user.uid.isEmpty else { return }
        guard let jpeg = compressedProfilePhoto(data) else { return }
        isUploadingProfile = true
        Task { @MainActor in
            defer { isUploadingProfile = false }
            do {
                let url = try await firestoreService.uploadProfilePhoto(uid: user.uid, data: jpeg)
                profilePhotoUrl = url
                authService.userPhotoUrl = url
                var profile = dataManager.userProfile
                profile.photoUrl = url
                dataManager.userProfile = profile
                userProfile = profile
                UserDefaults.standard.set(url, forKey: "user_photoUrl")
                let request = user.createProfileChangeRequest()
                request.photoURL = URL(string: url)
                try? await request.commitChanges()
                syncXpToFirestore(forcedPhotoUrl: url)
                syncProfileToFirestore()
            } catch {
                print("[Profile] foto yuklenemedi: \(error)")
                errorMessage = "Profil fotoğrafı yüklenemedi. Firebase Storage etkin mi kontrol edin."
            }
        }
    }

    func updateUserName(_ name: String) {
        let trimmed = name.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return }
        var profile = dataManager.userProfile
        profile.username = trimmed
        dataManager.userProfile = profile
        userProfile = profile
        authService.userName = trimmed
        UserDefaults.standard.set(trimmed, forKey: "user_username")
        if let user = authService.currentUser {
            let request = user.createProfileChangeRequest()
            request.displayName = trimmed
            Task { try? await request.commitChanges() }
        }
        syncProfileToFirestore()
        syncXpToFirestore()
    }

    func checkForUpdates() async {
        guard let info = await firestoreService.fetchUpdateInfo() else { return }
        let currentVersionCode = Int(Bundle.main.infoDictionary?["CFBundleVersion"] as? String ?? "0") ?? 0
        // iOS kendi build numarasıyla karşılaştırılır. ios_version_code tanımlıysa o kullanılır;
        // tanımlı değilse Android'in version_code alanına düşülür (geriye dönük uyumluluk).
        let targetVersionCode = info.iosVersionCode > 0 ? info.iosVersionCode : info.versionCode
        guard targetVersionCode > currentVersionCode else { return }
        let lastSeen = UserDefaults.standard.integer(forKey: "last_seen_update_version")
        guard targetVersionCode > lastSeen else { return }
        updateInfo = info
        hasUpdate = true
        showUpdateDialog = true
    }

    func markUpdateSeen() {
        hasUpdate = false
        showUpdateDialog = false
        let versionCode = updateInfo.map { $0.iosVersionCode > 0 ? $0.iosVersionCode : $0.versionCode } ?? 0
        guard versionCode > 0 else { return }
        UserDefaults.standard.set(versionCode, forKey: "last_seen_update_version")
    }

    private func resolvedPhotoUrl(name: String) -> String {
        let current = userProfile.photoUrl ?? ""
        if current.hasPrefix("http") { return current }
        if let url = authService.currentUser?.photoURL?.absoluteString, !url.isEmpty { return url }
        let encoded = name.replacingOccurrences(of: " ", with: "+")
        return "https://ui-avatars.com/api/?name=\(encoded)&background=0D8ABC&color=fff"
    }

    private func compressedProfilePhoto(_ data: Data) -> Data? {
        guard let image = UIImage(data: data) else { return nil }
        // Firestore belge sınırı 1 MB; base64 ~%33 büyür. 192 px yeterli ve küçük kalır.
        let maxSide: CGFloat = 192
        let scale = min(1, maxSide / max(image.size.width, image.size.height))
        let target = CGSize(width: max(1, image.size.width * scale),
                            height: max(1, image.size.height * scale))
        let format = UIGraphicsImageRendererFormat.default()
        format.scale = 1
        let renderer = UIGraphicsImageRenderer(size: target, format: format)
        let resized = renderer.image { _ in
            image.draw(in: CGRect(origin: .zero, size: target))
        }
        var quality: CGFloat = 0.8
        var result = resized.jpegData(compressionQuality: quality)
        while let current = result, current.count > 200_000, quality > 0.2 {
            quality -= 0.1
            result = resized.jpegData(compressionQuality: quality)
        }
        return result
    }
}
