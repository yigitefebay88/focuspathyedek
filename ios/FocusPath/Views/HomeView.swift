import SwiftUI

struct HomeView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var selectedDate = Date()
    @State private var motivationalQuote = ""
    @State private var showWeeklyReport = false
    @State private var leaderboardTab = 0
    @State private var showTeamManagement = false

    private var quotes: [String] {
        [
            L.tt("Bugün attığın her adım, yarının temelidir.", "Every step you take today is the foundation of tomorrow."),
            L.tt("Odaklan, vazgeçme, başaracaksın.", "Focus, don't give up, you will succeed."),
            L.tt("Küçük adımlar büyük yolculuklar yaratır.", "Small steps create big journeys."),
            L.tt("Başarı, odaklanmış zihnin ürünüdür.", "Success is the product of a focused mind."),
            L.tt("Hayallerin gerçek olmak için senin çabana ihtiyacı var.", "Your dreams need your effort to come true."),
            L.tt("Bugünün işi yarına bırakılmaz.", "Today's work is not left for tomorrow."),
            L.tt("Disiplin, hedef ile başarı arasındaki köprüdür.", "Discipline is the bridge between goal and success."),
            L.tt("Her tamamlanan görev, bir adım daha yakınlaştırır.", "Every completed task brings you one step closer."),
            L.tt("Zamanını yönet, hayatını yönet.", "Manage your time, manage your life."),
            L.tt("Odak, modern dünyanın en değerli becerisidir.", "Focus is the most valuable skill of the modern world.")
        ]
    }

    private var onlineCount: Int {
        appVM.leaderboardUsers.filter { $0.isFocusing }.count
    }

    private var todayInterruptedSessions: Int {
        let today = FocusHistory.todayDateString()
        return appVM.focusHistory.filter { $0.date == today }.reduce(0) { $0 + $1.sessionsInterrupted }
    }

    private var upcomingTasks: [TaskItem] {
        let startOfToday = Calendar.current.startOfDay(for: Date())
        return appVM.tasks
            .filter { task in
                guard !task.isCompleted, task.parentId == nil, let due = task.dueDate else { return false }
                return due >= startOfToday
            }
            .sorted { ($0.dueDate ?? Date()) < ($1.dueDate ?? Date()) }
    }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 16) {
                        statusRow
                        headerSection
                        statsGrid
                        quickAccessGrid
                        leaderboardCard
                        rewardsCard
                        sessionsCard
                        remindersCard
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
            .onAppear {
                motivationalQuote = quotes.randomElement() ?? ""
            }
            .sheet(isPresented: $showTeamManagement) {
                TeamManagementView()
                    .environmentObject(appVM)
            }
        }
    }

    private var statusRow: some View {
        HStack(spacing: 12) {
            Spacer()
            HStack(spacing: 6) {
                Circle()
                    .fill(Color.terminalGreen)
                    .frame(width: 6, height: 6)
                Text(L.f("%d AKTİF", "%d ACTIVE", onlineCount))
                    .font(.system(size: 10, weight: .bold))
                    .foregroundColor(Color.terminalGreen)
            }
            .padding(.horizontal, 8)
            .padding(.vertical, 4)
            .background(Color.terminalGreen.opacity(0.1))
            .cornerRadius(12)
            .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.terminalGreen.opacity(0.5), lineWidth: 1))

            Button {
                showTeamManagement = true
            } label: {
                Image(systemName: "person.3.fill")
                    .font(.system(size: 16))
                    .foregroundColor(appVM.userTeam != nil ? Color.terminalGreen : .dimText)
            }
        }
    }

    private var headerSection: some View {
        HStack(spacing: 16) {
            statChip(icon: "star.fill", value: "\(appVM.userProfile.xp)", label: L.tt("XP", "XP"), color: .accentYellow)
            statChip(icon: "dollarsign.circle.fill", value: "\(appVM.userProfile.coins)", label: L.tt("Jeton", "Tokens"), color: .terminalGreen)
            statChip(icon: "flame.fill", value: "\(appVM.userProfile.loginStreak)", label: L.tt("Seri", "Streak"), color: .accentRed)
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
            statCard(icon: "checkmark.circle.fill", value: "\(appVM.completedTasks.count)", label: L.tt("Tamamlanan", "Completed"), color: .terminalGreen)
            statCard(icon: "circle", value: "\(appVM.pendingTasks.count)", label: L.tt("Bekleyen", "Pending"), color: .accentYellow)
            statCard(icon: "clock.fill", value: "\(appVM.userProfile.dailyFocusMinutes)d", label: L.tt("Bugün Odak", "Focus Today"), color: .accentBlue)
            statCard(icon: "trophy.fill", value: "Lv.\(appVM.userProfile.level)", label: L.tt("Seviye", "Level"), color: .accentRed)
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
            quickButton(icon: "books.vertical.fill", label: L.tt("Kütüphane", "Library"), color: .accentBlue) {
                appVM.showLibrary = true
            }
            quickButton(icon: "gift.fill", label: L.tt("Gizemli Kutu", "Mystery Box"), color: .accentYellow, badge: appVM.canOpenMysteryBoxToday) {
                appVM.showMysteryBox = true
            }
            quickButton(icon: "sun.max.fill", label: L.tt("Brifing", "Briefing"), color: .accentRed) {
                appVM.showDailyBriefing = true
            }
            quickButton(icon: "brain.head.profile", label: L.tt("Araştırma", "Research"), color: .terminalGreen) {
                appVM.showResearch = true
            }
            quickButton(icon: "person.2.fill", label: L.tt("Sosyal", "Social"), color: .accentCyan) {
                appVM.showFriends = true
            }
            quickButton(icon: "circle.hexagonpath", label: L.tt("Karar", "Decision"), color: .accentYellow) {
                appVM.showDecisionSpinner = true
            }
        }
    }

    private func quickButton(icon: String, label: String, color: Color, badge: Bool = false, action: @escaping () -> Void) -> some View {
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
                .overlay(alignment: .topTrailing) {
                    if badge {
                        Circle()
                            .fill(Color.accentRed)
                            .frame(width: 8, height: 8)
                    }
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

    private var leaderboardCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text(L.tt("LİDERLİK TABLOSU", "LEADERBOARD"))
                    .font(.system(size: 10))
                    .foregroundColor(.gray)
                Spacer()
                HStack(spacing: 12) {
                    Button {
                        leaderboardTab = 0
                    } label: {
                        Text(L.tt("OYUNCULAR", "PLAYERS"))
                            .font(.system(size: 10))
                            .foregroundColor(leaderboardTab == 0 ? Color.terminalGreen : .gray)
                    }
                    Button {
                        leaderboardTab = 1
                    } label: {
                        Text(L.tt("TAKIMLAR", "TEAMS"))
                            .font(.system(size: 10))
                            .foregroundColor(leaderboardTab == 1 ? Color.terminalGreen : .gray)
                    }
                }
            }

            if leaderboardTab == 0 {
                playersRow
            } else {
                teamsRow
            }
        }
        .padding(16)
        .background(Color.surfaceColor)
        .cornerRadius(16)
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1))
    }

    @ViewBuilder
    private var playersRow: some View {
        let top3 = Array(appVM.leaderboardUsers.prefix(3))
        if top3.isEmpty {
            Text(L.tt("Henüz oyuncu yok.", "No players yet."))
                .font(.system(size: 12))
                .foregroundColor(.gray)
        } else {
            HStack(alignment: .top, spacing: 0) {
                ForEach(Array(top3.enumerated()), id: \.element.id) { index, user in
                    let isMe = !appVM.userEmail.isEmpty && user.email.lowercased() == appVM.userEmail.lowercased()
                    VStack(spacing: 4) {
                        ZStack(alignment: .bottomTrailing) {
                            playerAvatar(user, isMe: isMe, borderColor: medalColor(index))
                            if user.isFocusing {
                                Circle()
                                    .fill(Color.terminalGreen)
                                    .frame(width: 10, height: 10)
                                    .overlay(Circle().stroke(Color.surfaceColor, lineWidth: 1.5))
                            }
                        }
                        Text(isMe ? L.tt("Siz", "You") : (user.name.split(separator: " ").first.map(String.init) ?? L.tt("User", "User")))
                            .font(.system(size: 10, weight: .bold))
                            .foregroundColor(isMe ? Color.terminalGreen : .white)
                            .lineLimit(1)
                        Text("\(user.score) XP")
                            .font(.system(size: 8))
                            .foregroundColor(.gray)
                    }
                    .frame(maxWidth: .infinity)
                }
            }
        }
    }

    @ViewBuilder
    private var teamsRow: some View {
        let top3Teams = homeTeams
        if top3Teams.isEmpty {
            Text(L.tt("Henüz takım bulunamadı.", "No teams found yet."))
                .font(.system(size: 12))
                .foregroundColor(.gray)
        } else {
            HStack(alignment: .top, spacing: 0) {
                ForEach(Array(top3Teams.enumerated()), id: \.element.id) { index, team in
                    VStack(spacing: 4) {
                        ZStack {
                            Circle()
                                .fill(Color.black.opacity(0.4))
                                .frame(width: 48, height: 48)
                            Text(String(team.name.prefix(1)).uppercased())
                                .font(.system(size: 18, weight: .black))
                                .foregroundColor(.white)
                        }
                        .overlay(Circle().stroke(medalColor(index), lineWidth: 2))
                        Text(team.name.uppercased())
                            .font(.system(size: 10, weight: .bold))
                            .foregroundColor(.white)
                            .lineLimit(1)
                        Text("\(team.totalTeamXp) XP")
                            .font(.system(size: 8))
                            .foregroundColor(.gray)
                    }
                    .frame(maxWidth: .infinity)
                }
            }
        }
    }

    private var homeTeams: [Team] {
        var result: [Team] = []
        if let own = appVM.userTeam {
            result.append(own)
        }
        for team in appVM.teamLeaderboard where !result.contains(where: { $0.id == team.id }) {
            result.append(team)
            if result.count == 3 { break }
        }
        return Array(result.prefix(3))
    }

    private func medalColor(_ index: Int) -> Color {
        switch index {
        case 0: return Color(red: 1.0, green: 0.843, blue: 0.0)
        case 1: return Color(red: 0.753, green: 0.753, blue: 0.753)
        default: return Color(red: 0.804, green: 0.498, blue: 0.196)
        }
    }

    private func playerAvatar(_ user: LeaderboardUser, isMe: Bool, borderColor: Color) -> some View {
        let photo = isMe ? (appVM.userProfile.photoUrl ?? user.photoUrl) : user.photoUrl
        return Group {
            if let photoUrl = photo, let url = URL(string: photoUrl), !photoUrl.isEmpty {
                AsyncImage(url: url) { phase in
                    if let image = phase.image {
                        image.resizable().scaledToFill()
                    } else {
                        avatarInitial(user)
                    }
                }
            } else {
                avatarInitial(user)
            }
        }
        .frame(width: 48, height: 48)
        .clipShape(Circle())
        .overlay(Circle().stroke(borderColor, lineWidth: 2))
    }

    private func avatarInitial(_ user: LeaderboardUser) -> some View {
        ZStack {
            Circle().fill(Color.terminalGreen.opacity(0.2))
            Text(String(user.name.prefix(1)).uppercased())
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(Color.terminalGreen)
        }
    }

    private var rewardsCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L.tt("ÖDÜLLER VE İLERLEME", "REWARDS AND PROGRESS"))
                .font(.system(size: 10))
                .foregroundColor(.gray)
            HStack(alignment: .top, spacing: 0) {
                VStack(spacing: 2) {
                    Text("🪙")
                        .font(.system(size: 24))
                    Text("\(appVM.userProfile.coins)")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(.white)
                    Text(L.tt("Coin", "Coin"))
                        .font(.system(size: 10))
                        .foregroundColor(.gray)
                }
                .frame(maxWidth: .infinity)
                VStack(spacing: 2) {
                    Text("⭐")
                        .font(.system(size: 24))
                    Text("\(appVM.userProfile.rank) / \(appVM.userProfile.xp)")
                        .font(.system(size: 12, weight: .bold))
                        .foregroundColor(.white)
                        .multilineTextAlignment(.center)
                    Text(L.tt("Şirket Unvanı / Seviyesi", "Company Title / Level"))
                        .font(.system(size: 10))
                        .foregroundColor(.gray)
                }
                .frame(maxWidth: .infinity)
                VStack(spacing: 2) {
                    Text("🔥")
                        .font(.system(size: 24))
                    Text("\(appVM.userProfile.loginStreak)")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(.white)
                    Text(L.tt("Seri", "Streak"))
                        .font(.system(size: 10))
                        .foregroundColor(.gray)
                }
                .frame(maxWidth: .infinity)
            }
        }
        .padding(16)
        .background(Color.surfaceColor)
        .cornerRadius(16)
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1))
    }

    private var sessionsCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L.tt("ODAKLANMA SEANSLARI (BUGÜN)", "FOCUS SESSIONS (TODAY)"))
                .font(.system(size: 10))
                .foregroundColor(.gray)
            HStack(spacing: 0) {
                VStack(spacing: 4) {
                    Text("\(appVM.completedPomodorosToday)")
                        .font(.system(size: 20, weight: .black))
                        .foregroundColor(Color.terminalGreen)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 8)
                        .background(Color.terminalGreen.opacity(0.1))
                        .cornerRadius(12)
                    Text(L.tt("TAMAMLANAN", "COMPLETED"))
                        .font(.system(size: 9, weight: .bold))
                        .foregroundColor(.white)
                }
                .frame(maxWidth: .infinity)
                VStack(spacing: 4) {
                    Text("\(todayInterruptedSessions)")
                        .font(.system(size: 20, weight: .black))
                        .foregroundColor(Color.accentRed)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 8)
                        .background(Color.accentRed.opacity(0.1))
                        .cornerRadius(12)
                    Text(L.tt("YARIM KALAN", "INTERRUPTED"))
                        .font(.system(size: 9, weight: .bold))
                        .foregroundColor(.white)
                }
                .frame(maxWidth: .infinity)
            }
        }
        .padding(16)
        .background(Color.surfaceColor)
        .cornerRadius(16)
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1))
    }

    private var remindersCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text(L.tt("HATIRLATMALAR VE SIRADAKİLER", "REMINDERS AND UPCOMING"))
                    .font(.system(size: 10))
                    .foregroundColor(.gray)
                Spacer()
                Image(systemName: "bell.fill")
                    .font(.system(size: 12))
                    .foregroundColor(.gray)
            }

            if upcomingTasks.isEmpty {
                Text(L.tt("Yaklaşan hatırlatıcı yok.", "No upcoming reminders."))
                    .font(.system(size: 12))
                    .foregroundColor(.gray)
            } else {
                ForEach(Array(upcomingTasks.prefix(5))) { task in
                    HStack(spacing: 12) {
                        Circle()
                            .fill(task.priority == 2 ? Color.accentRed : Color.terminalGreen)
                            .frame(width: 8, height: 8)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(task.title)
                                .font(.system(size: 13, weight: .bold))
                                .foregroundColor(.white)
                                .lineLimit(1)
                            Text(dueTimeString(task))
                                .font(.system(size: 10))
                                .foregroundColor(.gray)
                        }
                        Spacer()
                    }
                    .padding(.vertical, 4)
                }
            }
        }
        .padding(16)
        .background(Color.surfaceColor)
        .cornerRadius(16)
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1))
    }

    private func dueTimeString(_ task: TaskItem) -> String {
        guard let due = task.dueDate else { return "" }
        let formatter = DateFormatter()
        formatter.locale = LanguageManager.shared.locale
        formatter.dateFormat = "HH:mm"
        return formatter.string(from: due)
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
                Text(L.tt("Haftalık Odak", "Weekly Focus"))
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundColor(.white)
                Spacer()
                Button(L.tt("Rapor", "Report")) { showWeeklyReport = true }
                    .font(.system(size: 13))
                    .foregroundColor(.terminalGreen)
            }

            HStack(alignment: .bottom, spacing: 8) {
                ForEach(0..<7, id: \.self) { i in
                    let dayNames = [L.tt("Pt", "Mo"), L.tt("Sa", "Tu"), L.tt("Ça", "We"), L.tt("Pe", "Th"), L.tt("Cu", "Fr"), L.tt("Ct", "Sa"), L.tt("Pz", "Su")]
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
                Text(L.tt("Bugünün Görevleri", "Today's Tasks"))
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundColor(.white)
                Spacer()
                Text("\(appVM.todaysTasks.count)")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.terminalGreen)
            }

            if appVM.todaysTasks.isEmpty {
                Text(L.tt("Bugün için görev yok", "No tasks for today"))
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
                Text(L.tt("Şu An Odakta", "Focusing Now"))
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundColor(.white)
                Spacer()
                Text(L.f("%d kişi", "%d people", appVM.liveFocusUsers.count))
                    .font(.system(size: 12))
                    .foregroundColor(.dimText)
            }
            if appVM.liveFocusUsers.isEmpty {
                Text(L.tt("Şu an odakta kimse yok", "No one is focusing right now"))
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
