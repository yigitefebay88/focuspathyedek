import Foundation
import UIKit
import FirebaseCore
import FirebaseFirestore

private func libInt64(_ any: Any?) -> Int64 {
    switch any {
    case let value as Int64: return value
    case let value as Int: return Int64(value)
    case let value as Double: return Int64(value)
    case let value as NSNumber: return value.int64Value
    case let value as String: return Int64(value) ?? 0
    default: return 0
    }
}

extension AppViewModel {
    func libraryIdentity() -> String {
        let email = userEmail.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if !email.isEmpty { return email }
        return authService.currentUser?.uid ?? ""
    }

    func joinLibraryRoom() {
        let identity = libraryIdentity()
        if identity.isEmpty {
            libraryRoomError = "Kütüphane oturumu başlatılamadı. Tekrar deneyin."
            return
        }
        if !LibraryConstants.roomIds.contains(currentLibraryRoom) {
            currentLibraryRoom = LibraryConstants.defaultRoomId
            UserDefaults.standard.set(currentLibraryRoom, forKey: "LIBRARY_ROOM_ID")
        }
        isInLibraryRoom = true
        if libraryRoomJoinedAt == 0 { libraryRoomJoinedAt = nowMs() }
        writeLibraryPresence()
        libraryHeartbeat?.invalidate()
        libraryHeartbeat = Timer.scheduledTimer(withTimeInterval: 30, repeats: true) { [weak self] _ in
            Task { @MainActor in
                guard let self = self else { return }
                self.writeLibraryPresence()
                self.rebuildLibraryMembers()
            }
        }
        startLibraryRoomListener()
        startLibraryForegroundObserver()
    }

    func switchLibraryRoom(_ roomId: String) {
        guard roomId != currentLibraryRoom, LibraryConstants.roomIds.contains(roomId) else { return }
        currentLibraryRoom = roomId
        UserDefaults.standard.set(roomId, forKey: "LIBRARY_ROOM_ID")
        libraryRoomJoinedAt = nowMs()
        rebuildLibraryMembers()
        if isInLibraryRoom { writeLibraryPresence() }
    }

    func switchLibraryPlanet(_ planetId: String) {
        let parts = currentLibraryRoom.split(separator: "_")
        let subRoom = parts.count > 1 ? (Int(parts[1]) ?? 1) : 1
        let clamped = min(max(subRoom, 1), LibraryConstants.roomsPerPlanet)
        let newRoomId = "\(planetId)_\(clamped)"
        guard newRoomId != currentLibraryRoom else { return }
        switchLibraryRoom(newRoomId)
    }

    func refreshLibraryPresence() {
        guard isInLibraryRoom else { return }
        writeLibraryPresence()
        if listeners["library"] == nil { startLibraryRoomListener() }
        rebuildLibraryMembers()
    }

    func leaveLibraryRoom() {
        isInLibraryRoom = false
        libraryHeartbeat?.invalidate()
        libraryHeartbeat = nil
        listeners["library"]?.remove()
        listeners["library"] = nil
        libraryRoomError = nil
        libraryRoomConnected = false
        libraryRoomMembers = []
        libraryPlanetCounts = [:]
        librarySubRoomCounts = [:]
        lastLibrarySnapshot = nil
        libraryReadingTitle = nil
        libraryRoomJoinedAt = 0
        let identity = libraryIdentity()
        if !identity.isEmpty {
            firestoreService.leaveLibrary(docId: livePresenceDocId(fallbackEmail: identity))
        }
    }

    func setLibraryReading(_ title: String?) {
        libraryReadingTitle = title
        if isInLibraryRoom { writeLibraryPresence() }
    }

    func writeLibraryPresence() {
        let identity = libraryIdentity()
        guard !identity.isEmpty else { return }
        guard authService.currentUser != nil else { return }
        let now = nowMs()
        let focusing = isFocusActive
        let pomodoro = timerIsPomodoro
        let ttl: Int64 = (focusing && pomodoro)
            ? max(Int64(timerSeconds) * 1000 + 180000, 600000)
            : 1800000
        let data: [String: Any] = [
            FirestorePaths.LiveFocusField.email: identity,
            FirestorePaths.LiveFocusField.name: displayName,
            FirestorePaths.LiveFocusField.photoUrl: libraryPhotoUrl(),
            FirestorePaths.LibraryField.inLibrary: true,
            FirestorePaths.LibraryField.room: currentLibraryRoom,
            FirestorePaths.LibraryField.ttlMs: ttl,
            FirestorePaths.LibraryField.joinedAt: libraryRoomJoinedAt,
            FirestorePaths.LibraryField.lastUpdate: now,
            FirestorePaths.LibraryField.isFocusing: focusing,
            FirestorePaths.LibraryField.isPomodoro: pomodoro,
            FirestorePaths.LibraryField.focusEndsAt: (focusing && pomodoro) ? now + Int64(timerSeconds) * 1000 : 0,
            FirestorePaths.LibraryField.focusStartedAt: (focusing && !pomodoro) ? now - Int64(timerDuration - timerSeconds) * 1000 : 0,
            FirestorePaths.LibraryField.readingTitle: libraryReadingTitle ?? ""
        ]
        let docId = livePresenceDocId(fallbackEmail: identity)
        Task { try? await firestoreService.writeLibraryPresence(docId: docId, data: data) }
    }

    func startLibraryRoomListener() {
        listeners["library"]?.remove()
        guard FirebaseApp.app() != nil else {
            listeners["library"] = nil
            return
        }
        listeners["library"] = Firestore.firestore()
            .collection(FirestorePaths.Collection.liveFocus)
            .whereField(FirestorePaths.LibraryField.inLibrary, isEqualTo: true)
            .addSnapshotListener { [weak self] snapshot, error in
                Task { @MainActor in
                    guard let self = self else { return }
                    if let error = error {
                        let nsError = error as NSError
                        let denied = nsError.domain == FirestoreErrorDomain
                            && nsError.code == FirestoreErrorCode.permissionDenied.rawValue
                        self.libraryRoomConnected = false
                        self.libraryRoomError = denied
                            ? "Sunucu kütüphane erişimini reddetti (Firestore kuralları)."
                            : nil
                        self.listeners["library"] = nil
                        self.scheduleLibraryListenerRetry()
                        return
                    }
                    guard let snapshot = snapshot else { return }
                    if !snapshot.metadata.isFromCache { self.libraryRoomError = nil }
                    self.libraryRoomConnected = true
                    self.lastLibrarySnapshot = snapshot
                    let identity = self.libraryIdentity()
                    for document in snapshot.documents {
                        let data = document.data()
                        let docEmail = ((data[FirestorePaths.LiveFocusField.email] as? String) ?? document.documentID)
                            .trimmingCharacters(in: .whitespacesAndNewlines)
                            .lowercased()
                        guard docEmail == identity else { continue }
                        guard let serverTs = (data[FirestorePaths.LibraryField.serverTs] as? Timestamp)?.dateValue().timeIntervalSince1970,
                              let localTs = data[FirestorePaths.LibraryField.lastUpdate] as? NSNumber,
                              !document.metadata.hasPendingWrites else { continue }
                        self.libraryServerClockOffset = Int64(serverTs * 1000) - localTs.int64Value
                    }
                    self.rebuildLibraryMembers()
                }
            }
    }

    func rebuildLibraryMembers() {
        let identity = libraryIdentity()
        let serverNow = nowMs() + libraryServerClockOffset
        let localNow = nowMs()
        let inRoom = isInLibraryRoom
        var liveMembers: [String: LibraryRoomMember] = [:]

        if let snapshot = lastLibrarySnapshot {
            for document in snapshot.documents {
                let data = document.data()
                let email = ((data[FirestorePaths.LiveFocusField.email] as? String) ?? document.documentID)
                    .trimmingCharacters(in: .whitespacesAndNewlines)
                    .lowercased()
                if email.isEmpty { continue }
                let name = (data[FirestorePaths.LiveFocusField.name] as? String)
                    ?? String(email.split(separator: "@").first ?? "")
                let photoUrl = (data[FirestorePaths.LiveFocusField.photoUrl] as? String)
                    ?? (data[FirestorePaths.LiveFocusField.photoUrlAlt] as? String)
                let joinedAt = libInt64(data[FirestorePaths.LibraryField.joinedAt])
                let lastUpdate = libInt64(data[FirestorePaths.LibraryField.lastUpdate])
                let serverTs = (data[FirestorePaths.LibraryField.serverTs] as? Timestamp)?.dateValue().timeIntervalSince1970
                let isFocusing = (data[FirestorePaths.LibraryField.isFocusing] as? Bool) ?? false
                let isPomodoro = (data[FirestorePaths.LibraryField.isPomodoro] as? Bool) ?? false
                let focusEndsAt = libInt64(data[FirestorePaths.LibraryField.focusEndsAt])
                let focusStartedAt = libInt64(data[FirestorePaths.LibraryField.focusStartedAt])
                let readingTitle = data[FirestorePaths.LibraryField.readingTitle] as? String
                let rawRoom = (data[FirestorePaths.LibraryField.room] as? String) ?? LibraryConstants.defaultRoomId
                let docRoom = LibraryConstants.normalizeRoomId(rawRoom)
                let isMe = email == identity || document.documentID == identity
                let age: Int64
                if isMe {
                    age = 0
                } else if let serverTs = serverTs {
                    age = serverNow - Int64(serverTs * 1000)
                } else {
                    age = localNow - lastUpdate
                }
                if isMe && !inRoom { continue }
                guard isMe || age <= LibraryConstants.presenceWindowMs else { continue }
                liveMembers[email] = LibraryRoomMember(
                    email: email,
                    name: isMe ? displayName : name,
                    photoUrl: isMe ? libraryPhotoUrl() : photoUrl,
                    joinedAt: joinedAt,
                    lastUpdate: lastUpdate,
                    isFocusing: isFocusing,
                    isPomodoro: isPomodoro,
                    focusEndsAt: focusEndsAt,
                    focusStartedAt: focusStartedAt,
                    readingTitle: readingTitle,
                    isMe: isMe,
                    roomId: isMe ? currentLibraryRoom : docRoom
                )
            }
        }

        let allVisible = Array(liveMembers.values)

        var counts: [String: Int] = [:]
        for planet in LibraryConstants.planets {
            counts[planet.id] = allVisible.filter {
                ($0.isMe && inRoom) || $0.roomId.hasPrefix("\(planet.id)_") || $0.roomId == planet.id
            }.count
        }
        libraryPlanetCounts = counts

        let currentRoom = currentLibraryRoom
        let currentPlanet = String(currentRoom.split(separator: "_").first ?? "dunya")
        var subRoomCounts: [String: Int] = [:]
        for index in 1...LibraryConstants.roomsPerPlanet {
            let roomId = "\(currentPlanet)_\(index)"
            subRoomCounts[roomId] = allVisible.filter { $0.roomId == roomId && (!$0.isMe || inRoom) }.count
        }
        librarySubRoomCounts = subRoomCounts

        let roomMembers = allVisible.filter { $0.roomId == currentRoom && (!$0.isMe || inRoom) }
        libraryRoomMembers = roomMembers.sorted { first, second in
            if first.isMe != second.isMe { return first.isMe }
            if first.isFocusing != second.isFocusing { return first.isFocusing }
            return first.joinedAt > second.joinedAt
        }
    }

    private func scheduleLibraryListenerRetry() {
        Task { @MainActor in
            try? await Task.sleep(for: .seconds(5))
            guard isInLibraryRoom, listeners["library"] == nil else { return }
            startLibraryRoomListener()
        }
    }

    private func startLibraryForegroundObserver() {
        guard libraryForegroundObserver == nil else { return }
        libraryForegroundObserver = NotificationCenter.default.addObserver(
            forName: UIApplication.willEnterForegroundNotification,
            object: nil,
            queue: .main
        ) { [weak self] _ in
            Task { @MainActor in
                self?.refreshLibraryPresence()
            }
        }
    }

    private func libraryPhotoUrl() -> String {
        let current = profilePhotoUrl ?? userProfile.photoUrl ?? ""
        if current.hasPrefix("http") { return current }
        if let url = authService.currentUser?.photoURL?.absoluteString, !url.isEmpty { return url }
        return ""
    }
}
