import SwiftUI

struct DialogCloseButton: View {
    @Environment(\.dismiss) var dismiss
    let blue: Bool

    var body: some View {
        Button {
            dismiss()
        } label: {
            Text(L.tt("Kapat", "Close"))
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.white)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 14)
                .background(blue ? Color(red: 0.098, green: 0.463, blue: 0.824) : Color.themePrimary)
                .cornerRadius(12)
        }
    }
}

struct DailyQuestView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    private let questTarget = 30
    private let questReward = 50

    private var questProgress: Int {
        min(appVM.userProfile.dailyFocusMinutes, questTarget)
    }

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            VStack(spacing: 20) {
                HStack(spacing: 12) {
                    Text("🎯")
                        .font(.system(size: 24))
                    Text(L.tt("GÜNLÜK CHALLENGE", "DAILY CHALLENGE"))
                        .font(.system(size: 22, weight: .heavy))
                        .foregroundColor(Color.themePrimary)
                    Spacer()
                }
                .padding(.top, 20)
                .padding(.horizontal, 20)

                questCard

                Spacer()

                DialogCloseButton(blue: true)
                    .padding(.horizontal, 20)
                    .padding(.bottom, 20)
            }
        }
    }

    private var questCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L.tt("30 Dakika Odaklan", "Focus for 30 Minutes"))
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.white)

            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    Capsule()
                        .fill(Color.white.opacity(0.1))
                    Capsule()
                        .fill(Color.themePrimary)
                        .frame(width: geo.size.width * CGFloat(Double(questProgress) / Double(questTarget)))
                }
            }
            .frame(height: 8)

            HStack {
                Text(L.f("%d/%d dk", "%d/%d min", questProgress, questTarget))
                    .font(.system(size: 12))
                    .foregroundColor(Color.white.opacity(0.7))
                Spacer()
                Text(appVM.dailyQuestDone ? L.tt("✅ TAMAMLANDI", "✅ COMPLETED") : L.f("💰 +%d COIN", "💰 +%d COIN", questReward))
                    .font(.system(size: 11, weight: .heavy))
                    .foregroundColor(appVM.dailyQuestDone ? .green : Color.themePrimary)
            }
        }
        .padding(16)
        .background(Color.cardBackground)
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.white.opacity(0.15), lineWidth: 0.5))
        .padding(.horizontal, 20)
    }
}

struct IncomingTasksView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            VStack(spacing: 0) {
                HStack(spacing: 12) {
                    Image(systemName: "tray.full.fill")
                        .font(.system(size: 22))
                        .foregroundColor(Color.themePrimary)
                    Text(L.tt("GELEN GÖREVLER", "INCOMING TASKS"))
                        .font(.system(size: 22, weight: .heavy))
                        .foregroundColor(Color.themePrimary)
                    Spacer()
                }
                .padding(.horizontal, 20)
                .padding(.top, 20)
                .padding(.bottom, 16)

                if appVM.incomingTasks.isEmpty {
                    Spacer()
                    VStack(spacing: 12) {
                        Text("📭")
                            .font(.system(size: 48))
                        Text(L.tt("Şu an bekleyen görev yok.", "No pending tasks right now."))
                            .font(.system(size: 14))
                            .foregroundColor(.dimText)
                    }
                    Spacer()
                } else {
                    ScrollView {
                        LazyVStack(spacing: 10) {
                            ForEach(appVM.incomingTasks) { task in
                                incomingCard(task)
                            }
                        }
                        .padding(.horizontal, 20)
                    }
                }

                DialogCloseButton(blue: true)
                    .padding(20)
            }
        }
        .task {
            await appVM.fetchIncomingTasks()
        }
    }

    private func incomingCard(_ task: IncomingTask) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(L.f("GÖNDEREN: %@", "FROM: %@", task.senderName))
                .font(.system(size: 11, weight: .bold))
                .foregroundColor(Color.themePrimary)
            Text(task.title)
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.white)
            HStack(spacing: 4) {
                Text("💰")
                    .font(.system(size: 12))
                Text(L.f("+%d Coin", "+%d Coins", task.reward))
                    .font(.system(size: 12))
                    .foregroundColor(Color.white.opacity(0.7))
                Spacer()
                Button {
                    Task { await appVM.acceptIncomingTask(task) }
                } label: {
                    Text(L.tt("Kabul Et", "Accept"))
                        .font(.system(size: 12, weight: .bold))
                        .foregroundColor(.black)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 8)
                        .background(Color.themePrimary)
                        .cornerRadius(12)
                }
            }
        }
        .padding(14)
        .background(Color.black.opacity(0.4))
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.white.opacity(0.2), lineWidth: 0.5))
    }
}

struct AchievementsView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    private struct AchievementItem {
        let icon: String
        let title: String
        let description: String
        let isUnlocked: Bool
    }

    private var achievements: [AchievementItem] {
        [
            AchievementItem(icon: "🏆", title: L.tt("İlk Adım", "First Step"), description: L.tt("Uygulamaya giriş yap ve ilk seansını başlat.", "Sign in to the app and start your first session."), isUnlocked: true),
            AchievementItem(icon: "💰", title: L.tt("Para Avcısı", "Coin Hunter"), description: L.tt("Toplamda 100 altına ulaş.", "Reach a total of 100 coins."), isUnlocked: appVM.userProfile.lifetimeCoins >= 100),
            AchievementItem(icon: "💻", title: L.tt("Deneyimli Hacker", "Experienced Hacker"), description: L.tt("500 Şirket Puanına ulaş.", "Reach 500 Company Points."), isUnlocked: appVM.userProfile.xp >= 500),
            AchievementItem(icon: "👑", title: L.tt("Sistem Yetkilisi", "System Administrator"), description: L.tt("Kurucu Ortak rütbesine yüksel.", "Rise to the Founding Partner rank."), isUnlocked: appVM.userProfile.xp >= 2000)
        ]
    }

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            VStack(spacing: 0) {
                HStack(spacing: 12) {
                    Text("🏅")
                        .font(.system(size: 24))
                    Text(L.tt("BAŞARIMLAR", "ACHIEVEMENTS"))
                        .font(.system(size: 22, weight: .heavy))
                        .foregroundColor(Color.themePrimary)
                    Spacer()
                }
                .padding(.horizontal, 20)
                .padding(.top, 20)
                .padding(.bottom, 16)

                ScrollView {
                    LazyVStack(spacing: 10) {
                        ForEach(Array(achievements.enumerated()), id: \.offset) { _, item in
                            achievementCard(item)
                        }
                    }
                    .padding(.horizontal, 20)
                }

                DialogCloseButton(blue: true)
                    .padding(20)
            }
        }
    }

    private func achievementCard(_ item: AchievementItem) -> some View {
        HStack(spacing: 14) {
            ZStack {
                Circle()
                    .fill(item.isUnlocked ? Color.themePrimary.opacity(0.1) : Color.gray.opacity(0.1))
                    .frame(width: 48, height: 48)
                Text(item.icon)
                    .font(.system(size: 24))
                    .opacity(item.isUnlocked ? 1 : 0.4)
            }

            VStack(alignment: .leading, spacing: 2) {
                Text(item.title)
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(item.isUnlocked ? .white : .gray)
                Text(item.description)
                    .font(.system(size: 12))
                    .foregroundColor(item.isUnlocked ? Color.white.opacity(0.7) : Color.gray.opacity(0.7))
                Text(item.isUnlocked ? L.tt("KİLİT AÇILDI ✅", "UNLOCKED ✅") : L.tt("KİLİTLİ 🔒", "LOCKED 🔒"))
                    .font(.system(size: 10, weight: .heavy))
                    .foregroundColor(item.isUnlocked ? .green : .accentRed.opacity(0.7))
                    .padding(.top, 4)
            }
            Spacer()
        }
        .padding(14)
        .background(item.isUnlocked ? Color.cardBackground : Color.surfaceColor)
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(item.isUnlocked ? Color.themePrimary.opacity(0.3) : Color.white.opacity(0.1), lineWidth: 0.5))
    }
}

struct NotesView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var newNoteText = ""

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            VStack(spacing: 0) {
                HStack(spacing: 12) {
                    Text("🧠")
                        .font(.system(size: 24))
                    Text(L.tt("NOTLAR & ZİHİN DÖKÜMÜ", "NOTES & BRAIN DUMP"))
                        .font(.system(size: 20, weight: .heavy))
                        .foregroundColor(Color.themePrimary)
                    Spacer()
                }
                .padding(.horizontal, 20)
                .padding(.top, 20)
                .padding(.bottom, 16)

                HStack(spacing: 10) {
                    TextField(L.tt("Aklına gelen bir şeyi yaz...", "Write down whatever comes to mind..."), text: $newNoteText)
                        .textInputStyle()
                        .font(.system(size: 15))
                    Button {
                        addNote()
                    } label: {
                        Text(L.tt("Ekle", "Add"))
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(.black)
                            .padding(.horizontal, 18)
                            .padding(.vertical, 12)
                            .background(Color.themePrimary)
                            .cornerRadius(10)
                    }
                }
                .padding(.horizontal, 20)
                .padding(.bottom, 14)

                if appVM.brainDumpNotes.isEmpty {
                    Spacer()
                    Text(L.tt("Henüz kaydedilmiş not/zihin dökümü yok.", "No saved notes or brain dumps yet."))
                        .font(.system(size: 14))
                        .foregroundColor(.dimText)
                        .multilineTextAlignment(.center)
                        .padding(.horizontal, 30)
                    Spacer()
                } else {
                    ScrollView {
                        LazyVStack(spacing: 8) {
                            ForEach(appVM.brainDumpNotes.indices, id: \.self) { index in
                                noteRow(appVM.brainDumpNotes[index])
                            }
                        }
                        .padding(.horizontal, 20)
                    }
                }

                DialogCloseButton(blue: false)
                    .padding(20)
            }
        }
    }

    private func noteRow(_ note: String) -> some View {
        HStack(spacing: 10) {
            Text(note)
                .font(.system(size: 14))
                .foregroundColor(.white)
                .multilineTextAlignment(.leading)
            Spacer()
            Button {
                appVM.removeBrainDumpNote(note)
            } label: {
                Image(systemName: "trash.fill")
                    .font(.system(size: 14))
                    .foregroundColor(.accentRed.opacity(0.8))
            }
        }
        .padding(12)
        .background(Color.cardBackground)
        .cornerRadius(10)
        .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.white.opacity(0.15), lineWidth: 0.5))
    }

    private func addNote() {
        guard !newNoteText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else { return }
        appVM.addBrainDumpNote(newNoteText)
        newNoteText = ""
    }
}
