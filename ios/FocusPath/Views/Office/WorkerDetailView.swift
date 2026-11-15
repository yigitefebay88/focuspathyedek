import SwiftUI

struct WorkerDetailView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    let worker: WorkerInfo
    @Binding var buddy: WorkerInfo?

    @State private var showFriends = false

    private let reactions = ["🔥", "👏", "☕", "🚀", "💡", "🎮"]

    private var isMyBuddy: Bool {
        buddy?.id == worker.id
    }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView(showsIndicators: false) {
                    VStack(alignment: .leading, spacing: 16) {
                        if isMyBuddy, let text = worker.interactionText, !text.isEmpty {
                            buddyBanner(text)
                        }
                        if let email = worker.email, !email.isEmpty, !worker.isMe {
                            toolsSection(email: email)
                        }
                        roleCard
                        statsRow
                        xpBar
                    }
                    .padding()
                }
            }
            .navigationTitle(worker.name.uppercased())
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.tt("KAPAT", "CLOSE")) { dismiss() }
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(.terminalGreen)
                }
            }
            .sheet(isPresented: $showFriends) {
                FriendsView()
                    .environmentObject(appVM)
            }
        }
    }

    private func buddyBanner(_ text: String) -> some View {
        HStack(spacing: 8) {
            Image(systemName: "bolt.fill")
                .font(.system(size: 14))
                .foregroundColor(.accentYellow)
            Text(L.f("ODAKLANDIĞI KONU: %@", "FOCUS TOPIC: %@", text))
                .font(.system(size: 10, weight: .bold))
                .foregroundColor(.accentYellow)
        }
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.accentYellow.opacity(0.1))
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.accentYellow, lineWidth: 1))
    }

    private func toolsSection(email: String) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(L.tt("DEHB ARAÇLARI", "ADHD TOOLS"))
                .font(.system(size: 10, weight: .bold))
                .foregroundColor(.accentYellow)

            HStack(spacing: 8) {
                Button {
                    if isMyBuddy {
                        buddy = nil
                    } else {
                        buddy = worker
                    }
                    dismiss()
                } label: {
                    HStack(spacing: 6) {
                        Image(systemName: isMyBuddy ? "link.badge.plus" : "person.2.fill")
                            .font(.system(size: 13))
                            .foregroundColor(isMyBuddy ? .white : .accentYellow)
                        Text(isMyBuddy ? L.tt("BAĞI KOPAR", "UNLINK") : L.tt("BODY DOUBLING", "BODY DOUBLING"))
                            .font(.system(size: 8, weight: .bold))
                            .foregroundColor(.white)
                            .lineLimit(1)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 10)
                    .background(isMyBuddy ? Color.accentRed : Color(white: 0.25))
                    .cornerRadius(8)
                }
                .buttonStyle(.plain)

                if worker.isFriend {
                    Button {
                        showFriends = true
                    } label: {
                        HStack(spacing: 6) {
                            Image(systemName: "bubble.left.fill")
                                .font(.system(size: 12))
                                .foregroundColor(.black)
                            Text(L.tt("MESAJ", "MESSAGE"))
                                .font(.system(size: 9, weight: .bold))
                                .foregroundColor(.black)
                        }
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 10)
                        .background(Color.terminalGreen)
                        .cornerRadius(8)
                    }
                    .buttonStyle(.plain)
                }
            }

            Text(L.tt("HIZLI REAKSİYON", "QUICK REACTION"))
                .font(.system(size: 10, weight: .bold))
                .foregroundColor(.terminalGreen)

            HStack {
                ForEach(reactions, id: \.self) { emoji in
                    Button {
                        sendReaction(emoji, email: email)
                        dismiss()
                    } label: {
                        Text(emoji)
                            .font(.system(size: 22))
                            .frame(width: 44, height: 44)
                            .background(Color.white.opacity(0.1))
                            .clipShape(Circle())
                            .overlay(Circle().stroke(Color.gray.opacity(0.3), lineWidth: 1))
                    }
                    .buttonStyle(.plain)
                    .frame(maxWidth: .infinity)
                }
            }
        }
    }

    private var roleCard: some View {
        HStack {
            VStack(alignment: .leading, spacing: 2) {
                Text(L.tt("Rol", "Role"))
                    .font(.system(size: 10))
                    .foregroundColor(.dimText)
                Text(worker.position)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.white)
            }
            Spacer()
            Text(worker.currentAction.rawValue)
                .font(.system(size: 10, weight: .black))
                .foregroundColor(.terminalGreen)
                .padding(.horizontal, 6)
                .padding(.vertical, 2)
                .background(Color.terminalGreen.opacity(0.2))
                .cornerRadius(8)
        }
        .padding(12)
        .background(Color.terminalGreen.opacity(0.1))
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1))
    }

    private var statsRow: some View {
        HStack(spacing: 8) {
            VStack(spacing: 2) {
                Text(L.tt("Çalışma", "Work"))
                    .font(.system(size: 10))
                    .foregroundColor(.dimText)
                Text("\(worker.totalWorkTime)m")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.white)
            }
            .frame(maxWidth: .infinity)
            .padding(8)
            .background(Color.surfaceColor)
            .cornerRadius(10)
            .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.gray.opacity(0.2), lineWidth: 1))

            VStack(spacing: 2) {
                Text(L.tt("Verim", "Efficiency"))
                    .font(.system(size: 10))
                    .foregroundColor(.dimText)
                Text("%\(worker.productivity)")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.terminalGreen)
            }
            .frame(maxWidth: .infinity)
            .padding(8)
            .background(Color.surfaceColor)
            .cornerRadius(10)
            .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.gray.opacity(0.2), lineWidth: 1))
        }
    }

    private var xpBar: some View {
        VStack(alignment: .leading, spacing: 6) {
            GeometryReader { geometry in
                ZStack(alignment: .leading) {
                    RoundedRectangle(cornerRadius: 4)
                        .fill(Color.terminalGreen.opacity(0.1))
                    RoundedRectangle(cornerRadius: 4)
                        .fill(Color.terminalGreen)
                        .frame(width: geometry.size.width * min(max(Double(worker.xpContribution) / 100, 0), 1))
                }
            }
            .frame(height: 8)

            Text(L.f("XP Katkısı: %d", "XP Contribution: %d", worker.xpContribution))
                .font(.system(size: 10))
                .foregroundColor(.dimText)
        }
    }

    private func sendReaction(_ emoji: String, email: String) {
        let peer = LiveFocusPeer(
            email: email,
            name: worker.name,
            photoUrl: worker.photoUrl,
            lastUpdate: worker.lastUpdate,
            latestEmoji: worker.latestEmoji,
            emojiTime: worker.emojiTime
        )
        appVM.sendEmoji(to: peer, emoji: emoji)
    }
}
