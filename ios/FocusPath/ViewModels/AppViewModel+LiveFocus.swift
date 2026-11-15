import Foundation
import FirebaseFirestore

extension AppViewModel {
    func livePresenceDocId(fallbackEmail: String) -> String {
        guard let user = authService.currentUser else { return fallbackEmail }
        if let email = user.email?.lowercased(), !email.isEmpty { return email }
        return user.uid
    }

    func updateLiveFocusStatus(isFocusing active: Bool, forcedPhotoUrl: String? = nil) {
        let email = userEmail.lowercased()
        guard !email.isEmpty else { return }
        let docId = livePresenceDocId(fallbackEmail: email)
        if active {
            let user = authService.currentUser
            let currentPhoto = profilePhotoUrl ?? userProfile.photoUrl
            var remoteUrl: String
            if let forced = forcedPhotoUrl, !forced.isEmpty {
                remoteUrl = forced
            } else if let currentPhoto = currentPhoto,
                      currentPhoto.hasPrefix("http") || currentPhoto.hasPrefix("data:image") {
                remoteUrl = currentPhoto
            } else {
                remoteUrl = user?.photoURL?.absoluteString ?? ""
            }
            if remoteUrl.isEmpty || remoteUrl == "null" {
                let finalName = displayName
                let encoded = finalName.replacingOccurrences(of: " ", with: "+")
                remoteUrl = "https://ui-avatars.com/api/?name=\(encoded)&background=0D8ABC&color=fff"
            }
            let finalUrl: String
            if remoteUrl.contains("ui-avatars.com") {
                finalUrl = remoteUrl
            } else {
                let cleanUrl = remoteUrl.components(separatedBy: "?t=").first ?? remoteUrl
                finalUrl = "\(cleanUrl)?t=\(nowMs())"
            }
            let data: [String: Any] = [
                FirestorePaths.LiveFocusField.email: email,
                FirestorePaths.LiveFocusField.name: displayName,
                FirestorePaths.LiveFocusField.photoUrl: finalUrl,
                FirestorePaths.LiveFocusField.photoUrlAlt: finalUrl,
                FirestorePaths.LiveFocusField.lastUpdate: nowMs()
            ]
            firestoreService.setLiveFocus(docId: docId, data: data)
        } else if isInLibraryRoom {
            firestoreService.setLiveFocus(docId: docId, data: [FirestorePaths.LiveFocusField.lastUpdate: 0])
        } else {
            firestoreService.deleteLiveFocus(docId: docId)
        }
    }

    func startLiveFocusListener() {
        guard !userEmail.isEmpty else { return }
        listeners["live_focus"]?.remove()
        listeners["live_focus"] = firestoreService.listenLiveFocus { [weak self] peers in
            Task { @MainActor in
                self?.livePeers = peers
            }
        }
    }

    func sendEmoji(to peer: LiveFocusPeer, emoji: String) {
        let target = peer.email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        guard !target.isEmpty else { return }
        firestoreService.sendEmoji(targetDocId: target, emoji: emoji)
        sendDirectMessage(toEmail: target, toName: "Arkadaş", text: "Sana bir tepki gönderdi: \(emoji)")
    }

    func updateTimerTargetEnd(_ targetEndMs: Int64) {
        guard let uid = authService.currentUser?.uid, !uid.isEmpty else { return }
        firestoreService.updateTimerTargetEnd(uid: uid, ms: targetEndMs)
    }
}
