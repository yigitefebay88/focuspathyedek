import SwiftUI

struct LiveSessionView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var heartbeat: Timer?
    @State private var ticker: Timer?
    @State private var joinedAt = Date()
    @State private var now = Date()

    private var myEmail: String { appVM.userEmail.lowercased() }

    private var peers: [LiveFocusPeer] {
        var seen = Set<String>()
        var list: [LiveFocusPeer] = []
        for peer in appVM.livePeers {
            let key = peer.email.lowercased()
            guard !key.isEmpty, !seen.contains(key) else { continue }
            seen.insert(key)
            list.append(peer)
        }
        if let index = list.firstIndex(where: { $0.email.lowercased() == myEmail }) {
            let me = list.remove(at: index)
            list.insert(me, at: 0)
        } else if !myEmail.isEmpty {
            list.insert(
                LiveFocusPeer(
                    email: myEmail,
                    name: appVM.displayName,
                    photoUrl: appVM.profilePhotoUrl ?? appVM.userProfile.photoUrl,
                    lastUpdate: nowMs()
                ),
                at: 0
            )
        }
        return list
    }

    private var others: [LiveFocusPeer] {
        peers.filter { $0.email.lowercased() != myEmail }
    }

    private var sessionElapsed: String {
        let seconds = max(0, Int(now.timeIntervalSince(joinedAt)))
        return String(format: "%02d:%02d", seconds / 60, seconds % 60)
    }

    var body: some View {
        ZStack {
            Color.black.opacity(0.95).ignoresSafeArea()

            VStack(spacing: 0) {
                ZStack(alignment: .bottom) {
                    Image("ancient_library")
                        .resizable()
                        .scaledToFill()
                        .frame(height: 140)
                        .frame(maxWidth: .infinity)
                        .clipped()
                    LinearGradient(
                        colors: [.clear, Color.black.opacity(0.6)],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                    .frame(height: 140)
                }
                .frame(height: 140)
                .clipShape(RoundedRectangle(cornerRadius: 12))
                .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.terminalGreen.opacity(0.5), lineWidth: 1))
                .padding(.bottom, 16)

                Text(L.tt("LIVE GLOBAL FOCUS ROOM", "LIVE GLOBAL FOCUS ROOM"))
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(.white)

                if myEmail.isEmpty {
                    Spacer()
                    Text(L.tt("Canlı oturuma katılmak için giriş yapmalısın.", "You need to sign in to join the live session."))
                        .font(.system(size: 14))
                        .foregroundColor(.dimText)
                        .multilineTextAlignment(.center)
                    Spacer()
                } else {
                    onlineHeader

                    Spacer().frame(height: 12)

                    ScrollView(showsIndicators: false) {
                        VStack(spacing: 12) {
                            ForEach(peers) { peer in
                                peerRow(peer)
                            }
                            if others.isEmpty {
                                Text(L.tt("Şu an senden başka çevrimiçi kimse yok. Arkadaşlarını davet et!", "No one else is online right now. Invite your friends!"))
                                    .font(.system(size: 12))
                                    .foregroundColor(.dimText)
                                    .multilineTextAlignment(.center)
                                    .padding(.top, 8)
                            }
                        }
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                }

                Spacer().frame(height: 24)

                Button { dismiss() } label: {
                    Text(L.tt("BAĞLANTIYI KES", "DISCONNECT"))
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 46)
                        .background(Color.accentRed)
                        .cornerRadius(10)
                }
            }
            .padding(24)
        }
        .onAppear {
            joinedAt = Date()
            now = Date()
            appVM.startLiveFocusListener()
            appVM.updateLiveFocusStatus(isFocusing: true)
            heartbeat = Timer.scheduledTimer(withTimeInterval: 20, repeats: true) { _ in
                Task { @MainActor in
                    appVM.updateLiveFocusStatus(isFocusing: true)
                }
            }
            ticker = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { _ in
                Task { @MainActor in
                    now = Date()
                }
            }
        }
        .onDisappear {
            heartbeat?.invalidate()
            heartbeat = nil
            ticker?.invalidate()
            ticker = nil
            appVM.updateLiveFocusStatus(isFocusing: appVM.timerIsRunning)
        }
    }

    private var onlineHeader: some View {
        HStack(spacing: 8) {
            Circle()
                .fill(Color.terminalGreen)
                .frame(width: 8, height: 8)
            Text(L.f("%d kişi çevrimiçi", "%d people online", peers.count))
                .font(.system(size: 12, weight: .semibold))
                .foregroundColor(.terminalGreen)
            Text("•")
                .font(.system(size: 12))
                .foregroundColor(.dimText)
            Text(sessionElapsed)
                .font(.system(size: 12, weight: .semibold))
                .foregroundColor(.white)
        }
        .padding(.top, 8)
    }

    private func peerRow(_ peer: LiveFocusPeer) -> some View {
        let isMe = peer.email.lowercased() == myEmail
        return HStack(spacing: 16) {
            OfficeAvatar(photoUrl: peer.photoUrl, name: peer.name, size: 32)
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 6) {
                    Text(peer.email.lowercased())
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(.white)
                        .lineLimit(1)
                        .truncationMode(.middle)
                    if isMe {
                        Text(L.tt("SEN", "YOU"))
                            .font(.system(size: 9, weight: .bold))
                            .foregroundColor(.black)
                            .padding(.horizontal, 6)
                            .padding(.vertical, 2)
                            .background(Color.terminalGreen)
                            .cornerRadius(6)
                    }
                    if let emoji = peer.latestEmoji, nowMs() - peer.emojiTime < 10000 {
                        Text(emoji)
                            .font(.system(size: 14))
                    }
                }
                Text(peer.name.uppercased())
                    .font(.system(size: 10))
                    .foregroundColor(.dimText)
                    .lineLimit(1)
                Text(L.tt("Durum: DERİN_ODAK", "Status: DEEP_FOCUS"))
                    .font(.system(size: 10))
                    .foregroundColor(.terminalGreen)
            }
            Spacer()
            if isMe {
                Image(systemName: "bolt.fill")
                    .font(.system(size: 14))
                    .foregroundColor(.accentYellow)
            } else {
                HStack(spacing: 6) {
                    ForEach(["👍", "🔥", "💪"], id: \.self) { emoji in
                        Button {
                            appVM.sendEmoji(to: peer, emoji: emoji)
                            appVM.notificationService.haptic(.light)
                        } label: {
                            Text(emoji)
                                .font(.system(size: 14))
                                .padding(6)
                                .background(Color.white.opacity(0.08))
                                .cornerRadius(8)
                        }
                    }
                }
            }
        }
        .padding(12)
        .background(Color.white.opacity(0.05))
        .cornerRadius(12)
        .overlay(
            RoundedRectangle(cornerRadius: 12)
                .stroke(Color.terminalGreen.opacity(0.2), lineWidth: 1)
        )
    }
}
