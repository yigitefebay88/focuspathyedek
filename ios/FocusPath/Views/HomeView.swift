import SwiftUI

struct HomeView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var selectedDate = Date()
    @State private var motivationalQuote = ""
    @State private var showWeeklyReport = false

    private let quotes = [
        "Bugün attığın her adım, yarının temelidir.",
        "Odaklan, vazgeçme, başaracaksın.",
        "Küçük adımlar büyük yolculuklar yaratır.",
        "Başarı, odaklanmış zihnin ürünüdür.",
        "Hayallerin gerçek olmak için senin çabana ihtiyacı var.",
        "Bugünün işi yarına bırakılmaz.",
        "Disiplin, hedef ile başarı arasındaki köprüdür.",
        "Her tamamlanan görev, bir adım daha yakınlaştırır.",
        "Zamanını yönet, hayatını yönet.",
        "Odak, modern dünyanın en değerli becerisidir."
    ]

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 16) {
                        headerSection
                        statsGrid
                        quickAccessGrid
                        quoteCard
                        weeklyFocusChart
                        todaysTasksSection
                        liveFocusSection
                        Spacer().frame(height: 30)
                    }
                    .padding()
                }
            }
            .toolbar(.hidden, for: .navigationBar)
            .overlay(alignment: .bottomTrailing) {
                Button { appVM.showAIChat = true } label: {
                    Image(systemName: "bubble.left.and.bubble.right.fill")
                        .font(.system(size: 20, weight: .semibold))
                        .foregroundColor(.black)
                        .frame(width: 54, height: 54)
                        .background(Circle().fill(Color.terminalGreen))
                        .shadow(color: .terminalGreen.opacity(0.4), radius: 8)
                }
                .padding(20)
            }
            .onAppear {
                motivationalQuote = quotes.randomElement() ?? ""
            }
        }
    }

    private var headerSection: some View {
        HStack(spacing: 16) {
            statChip(icon: "star.fill", value: "\(appVM.userProfile.xp)", label: "XP", color: .accentYellow)
            statChip(icon: "dollarsign.circle.fill", value: "\(appVM.userProfile.coins)", label: "Jeton", color: .terminalGreen)
            statChip(icon: "flame.fill", value: "\(appVM.userProfile.loginStreak)", label: "Seri", color: .accentRed)
        }
        .frame(maxWidth: .infinity)
    }

    private func statChip(icon: String, value: String, label: String, color: Color) -> some View {
        VStack(spacing: 6) {
            Image(systemName: icon)
                .font(.system(size: 20))
                .foregroundColor(color)
            Text(value)
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(.white)
            Text(label)
                .font(.system(size: 11))
                .foregroundColor(.dimText)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 14)
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var statsGrid: some View {
        LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
            statCard(icon: "checkmark.circle.fill", value: "\(appVM.completedTasks.count)", label: "Tamamlanan", color: .terminalGreen)
            statCard(icon: "circle", value: "\(appVM.pendingTasks.count)", label: "Bekleyen", color: .accentYellow)
            statCard(icon: "clock.fill", value: "\(appVM.userProfile.dailyFocusMinutes)d", label: "Bugün Odak", color: .accentBlue)
            statCard(icon: "trophy.fill", value: "Lv.\(appVM.userProfile.level)", label: "Seviye", color: .accentRed)
        }
    }

    private func statCard(icon: String, value: String, label: String, color: Color) -> some View {
        HStack(spacing: 12) {
            Image(systemName: icon)
                .font(.system(size: 24))
                .foregroundColor(color)
                .frame(width: 36)
            VStack(alignment: .leading, spacing: 2) {
                Text(value)
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.white)
                Text(label)
                    .font(.system(size: 12))
                    .foregroundColor(.dimText)
            }
            Spacer()
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var quickAccessGrid: some View {
        LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
            quickButton(icon: "books.vertical.fill", label: "Kütüphane", color: .accentBlue) {
                appVM.showLibrary = true
            }
            quickButton(icon: "gift.fill", label: "Gizemli Kutu", color: .accentYellow) {
                appVM.showMysteryBox = true
            }
            quickButton(icon: "sun.max.fill", label: "Brifing", color: .accentRed) {
                appVM.showDailyBriefing = true
            }
            quickButton(icon: "brain.head.profile", label: "Araştırma", color: .terminalGreen) {
                appVM.showResearch = true
            }
            quickButton(icon: "person.2.fill", label: "Sosyal", color: .accentCyan) {
                appVM.showFriends = true
            }
            quickButton(icon: "circle.hexagonpath", label: "Karar", color: .accentYellow) {
                appVM.showDecisionSpinner = true
            }
        }
    }

    private func quickButton(icon: String, label: String, color: Color, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 8) {
                ZStack {
                    Circle()
                        .fill(color.opacity(0.15))
                        .frame(width: 36, height: 36)
                    Image(systemName: icon)
                        .font(.system(size: 16))
                        .foregroundColor(color)
                }
                Text(label)
                    .font(.system(size: 10, weight: .medium))
                    .foregroundColor(.white)
                    .lineLimit(1)
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, 12)
            .background(Color.surfaceColor)
            .cornerRadius(12)
        }
    }

    private var quoteCard: some View {
        HStack(spacing: 14) {
            Image(systemName: "quote.bubble.fill")
                .font(.system(size: 28))
                .foregroundColor(.terminalGreen.opacity(0.6))
            Text(motivationalQuote)
                .font(.system(size: 14, weight: .medium))
                .foregroundColor(.white)
                .multilineTextAlignment(.leading)
            Spacer()
        }
        .padding()
        .background(
            LinearGradient(colors: [Color.terminalGreen.opacity(0.08), Color.surfaceColor],
                          startPoint: .leading, endPoint: .trailing)
        )
        .cornerRadius(14)
    }

    private var weeklyFocusChart: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Haftalık Odak")
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundColor(.white)
                Spacer()
                Button("Rapor") { showWeeklyReport = true }
                    .font(.system(size: 13))
                    .foregroundColor(.terminalGreen)
            }

            HStack(alignment: .bottom, spacing: 8) {
                ForEach(0..<7, id: \.self) { i in
                    let dayNames = ["Pt", "Sa", "Ça", "Pe", "Cu", "Ct", "Pz"]
                    let minutes = appVM.focusHistory.indices.contains(i) ? appVM.focusHistory[i].totalFocusMinutes : 0
                    let height = CGFloat(min(minutes, 120)) * 1.2

                    VStack(spacing: 4) {
                        RoundedRectangle(cornerRadius: 4)
                            .fill(minutes > 0 ? Color.terminalGreen : Color.surfaceColor)
                            .frame(width: 28, height: max(height, 4))
                        Text(dayNames[i])
                            .font(.system(size: 10))
                            .foregroundColor(.dimText)
                    }
                    .frame(maxWidth: .infinity)
                }
            }
            .frame(height: 160)
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var todaysTasksSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack {
                Text("Bugünün Görevleri")
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundColor(.white)
                Spacer()
                Text("\(appVM.todaysTasks.count)")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.terminalGreen)
            }

            if appVM.todaysTasks.isEmpty {
                Text("Bugün için görev yok")
                    .font(.system(size: 14))
                    .foregroundColor(.dimText)
                    .padding(.vertical, 20)
                    .frame(maxWidth: .infinity)
            } else {
                ForEach(appVM.todaysTasks.prefix(5)) { task in
                    HStack(spacing: 10) {
                        Circle()
                            .fill(AppTheme.categoryColor(task.taskCategory))
                            .frame(width: 8, height: 8)
                        Text(task.title)
                            .font(.system(size: 14))
                            .foregroundColor(.white)
                            .lineLimit(1)
                        Spacer()
                        Text("\(task.rewardCoins)")
                            .font(.system(size: 12))
                            .foregroundColor(.accentYellow)
                    }
                    .padding(.vertical, 8)
                    .padding(.horizontal, 12)
                    .background(Color.cardBackground)
                    .cornerRadius(8)
                }
            }
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var liveFocusSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Circle().fill(Color.terminalGreen).frame(width: 8, height: 8)
                Text("Şu An Odakta")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundColor(.white)
                Spacer()
                Text("\(appVM.liveFocusUsers.count) kişi")
                    .font(.system(size: 12))
                    .foregroundColor(.dimText)
            }
            if appVM.liveFocusUsers.isEmpty {
                Text("Şu an odakta kimse yok")
                    .font(.system(size: 13))
                    .foregroundColor(.dimText)
                    .padding(.vertical, 8)
            } else {
                ForEach(appVM.liveFocusUsers.prefix(5)) { user in
                    HStack(spacing: 10) {
                        Image(systemName: "person.circle.fill")
                            .foregroundColor(.terminalGreen)
                        Text(user.email.components(separatedBy: "@").first ?? user.email)
                            .font(.system(size: 13))
                            .foregroundColor(.white)
                        Spacer()
                        Text(user.taskTitle)
                            .font(.system(size: 12))
                            .foregroundColor(.dimText)
                            .lineLimit(1)
                    }
                    .padding(.vertical, 4)
                }
            }
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }
}
