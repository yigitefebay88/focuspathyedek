import SwiftUI

struct TimerView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var selectedDuration = 25
    @State private var showDopamineMenu = false
    @State private var showTaskPicker = false
    @State private var showBrainDump = false
    @State private var brainDumpText = ""

    private let durations = [25, 45, 60, 90, 120]

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 24) {
                        MonthCalendarView()
                        focusTimerHeader
                        timerModeToggle
                        timerRing
                        durationSelector
                        activeTaskDisplay
                        controlButtons
                        brainDumpButton
                        dopamineSection
                        quickActions
                        statsRow
                        leaderboardList
                        Spacer().frame(height: 30)
                    }
                    .padding()
                }
            }
            .navigationTitle("")
            .navigationBarTitleDisplayMode(.inline)
            .sheet(isPresented: $showTaskPicker) {
                TaskPickerView()
            }
            .sheet(isPresented: $showDopamineMenu) {
                DopamineMenuView()
            }
            .alert(L.tt("Zihni Temizle", "Clear Your Mind"), isPresented: $showBrainDump) {
                Button(L.tt("KAYDET VE UNUT", "SAVE AND FORGET")) {
                    appVM.addBrainDumpNote(brainDumpText)
                    brainDumpText = ""
                }
                Button(L.tt("İPTAL", "CANCEL"), role: .cancel) {
                    brainDumpText = ""
                }
            } message: {
                Text(L.tt("Aklına takılan alakasız düşünceyi buraya yaz ve odaklanmaya geri dön. Biz onu senin için saklayacağız.", "Write the unrelated thought stuck in your head here and get back to focusing. We will keep it for you."))
                TextField(L.tt("Örn: Sütü almayı unutma...", "E.g. Don't forget to buy milk..."), text: $brainDumpText)
            }
        }
    }

    private var focusTimerHeader: some View {
        HStack {
            VStack(alignment: .leading, spacing: 3) {
                Text(L.tt("FOCUS TIMER", "FOCUS TIMER"))
                    .font(.system(size: 13, weight: .bold))
                    .foregroundColor(.terminalGreen)
                if appVM.completedPomodorosToday > 0 {
                    Text(L.f("Bugün: %d", "Today: %d", appVM.completedPomodorosToday))
                        .font(.system(size: 11))
                        .foregroundColor(.accentYellow)
                }
            }
            Spacer()
            HStack(spacing: 10) {
                Button {
                    appVM.setFocusSound("rain")
                } label: {
                    Text("🌧️")
                        .font(.system(size: 18))
                        .opacity(appVM.selectedFocusSound == "rain" ? 1 : 0.3)
                }
                Button {
                    appVM.setFocusSound("fireplace")
                } label: {
                    Text("🔥")
                        .font(.system(size: 18))
                        .opacity(appVM.selectedFocusSound == "fireplace" ? 1 : 0.3)
                }
                Button {
                    appVM.showZenMode = true
                } label: {
                    Image(systemName: "circle.hexagongrid.fill")
                        .font(.system(size: 16))
                        .foregroundColor(.accentYellow)
                }
            }
        }
        .padding(14)
        .background(Color.surfaceColor)
        .cornerRadius(12)
    }

    private var brainDumpButton: some View {
        Group {
            if appVM.timerIsRunning {
                Button {
                    showBrainDump = true
                } label: {
                    HStack(spacing: 8) {
                        Image(systemName: "brain.head.profile")
                            .font(.system(size: 15))
                        Text(L.tt("ZİHNİNİ BOŞALT (BRAIN DUMP)", "BRAIN DUMP"))
                            .font(.system(size: 11, weight: .bold))
                    }
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Color.accentYellow)
                    .cornerRadius(12)
                }
            }
        }
    }

    private var timerModeToggle: some View {
        HStack {
            Button {
                appVM.timerIsPomodoro = true
            } label: {
                Text(L.tt("Pomodoro", "Pomodoro"))
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundColor(appVM.timerIsPomodoro ? .black : .white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12)
                    .background(appVM.timerIsPomodoro ? Color.terminalGreen : Color.surfaceColor)
                    .cornerRadius(12)
            }
            Button {
                appVM.timerIsPomodoro = false
            } label: {
                Text(L.tt("Kronometre", "Stopwatch"))
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundColor(!appVM.timerIsPomodoro ? .black : .white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12)
                    .background(!appVM.timerIsPomodoro ? Color.terminalGreen : Color.surfaceColor)
                    .cornerRadius(12)
            }
        }
    }

    private var timerRing: some View {
        ZStack {
            Circle()
                .stroke(Color.surfaceColor, lineWidth: 12)
                .frame(width: 240, height: 240)

            Circle()
                .trim(from: 0, to: appVM.timerProgress)
                .stroke(
                    LinearGradient(colors: [.terminalGreen, .accentCyan],
                                  startPoint: .topLeading, endPoint: .bottomTrailing),
                    style: StrokeStyle(lineWidth: 12, lineCap: .round)
                )
                .rotationEffect(.degrees(-90))
                .frame(width: 240, height: 240)
                .animation(.linear(duration: 1), value: appVM.timerSeconds)

            VStack(spacing: 8) {
                Text(appVM.formattedTimer)
                    .font(.system(size: 44, weight: .bold, design: .monospaced))
                    .foregroundColor(.white)

                Text(timerStatusText)
                    .font(.system(size: 14))
                    .foregroundColor(.terminalGreen)

                if appVM.timerIsPomodoro && appVM.timerMode == .break_ {
                    Text(L.tt("Mola!", "Break!"))
                        .font(.system(size: 12, weight: .medium))
                        .foregroundColor(.accentYellow)
                }
            }
        }
    }

    private var timerStatusText: String {
        switch appVM.timerMode {
        case .idle: return L.tt("Hazır", "Ready")
        case .focusing: return L.tt("Odaklanıyor...", "Focusing...")
        case .break_: return L.tt("Mola", "Break")
        case .completed: return L.tt("Tamamlandı!", "Completed!")
        }
    }

    private var durationSelector: some View {
        Group {
            if appVM.timerMode == .idle {
                HStack(spacing: 8) {
                    ForEach(durations, id: \.self) { dur in
                        Button {
                            selectedDuration = dur
                            appVM.timerDuration = dur * 60
                        } label: {
                            Text("\(dur)")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(selectedDuration == dur ? .black : .white)
                                .frame(width: 52, height: 52)
                                .background(selectedDuration == dur ? Color.terminalGreen : Color.surfaceColor)
                                .clipShape(Circle())
                        }
                    }
                }
            }
        }
    }

    private var activeTaskDisplay: some View {
        Button { showTaskPicker = true } label: {
            HStack(spacing: 10) {
                Image(systemName: "target")
                    .foregroundColor(.terminalGreen)
                Text(appVM.activeTaskTitle.isEmpty ? L.tt("Görev Seç (opsiyonel)", "Select Task (optional)") : appVM.activeTaskTitle)
                    .font(.system(size: 14))
                    .foregroundColor(appVM.activeTaskTitle.isEmpty ? .dimText : .white)
                Spacer()
                Image(systemName: "chevron.right")
                    .foregroundColor(.dimText)
            }
            .padding(14)
            .background(Color.surfaceColor)
            .cornerRadius(12)
        }
    }

    private var controlButtons: some View {
        HStack(spacing: 16) {
            if appVM.timerMode == .idle {
                Button {
                    appVM.startTimer(taskTitle: appVM.activeTaskTitle, duration: appVM.timerDuration)
                } label: {
                    HStack(spacing: 8) {
                        Image(systemName: "play.fill")
                        Text(L.tt("Başlat", "Start"))
                    }
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 18)
                    .background(Color.terminalGreen)
                    .cornerRadius(16)
                }
            } else if appVM.timerIsRunning {
                Button {
                    appVM.pauseTimer()
                } label: {
                    HStack(spacing: 8) {
                        Image(systemName: "pause.fill")
                        Text(L.tt("Duraklat", "Pause"))
                    }
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 18)
                    .background(Color.accentYellow)
                    .cornerRadius(16)
                }
            } else {
                Button {
                    appVM.resumeTimer()
                } label: {
                    HStack(spacing: 8) {
                        Image(systemName: "play.fill")
                        Text(L.tt("Devam Et", "Resume"))
                    }
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 18)
                    .background(Color.terminalGreen)
                    .cornerRadius(16)
                }
            }

            Button {
                appVM.stopTimer()
            } label: {
                HStack(spacing: 8) {
                    Image(systemName: "stop.fill")
                    Text(L.tt("Durdur", "Stop"))
                }
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.white)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 18)
                .background(Color.accentRed.opacity(0.8))
                .cornerRadius(16)
            }
        }
    }

    private var dopamineSection: some View {
        VStack(spacing: 12) {
            HStack {
                Image(systemName: "brain.fill")
                    .foregroundColor(.accentCyan)
                Text(L.tt("Dopamin Çarpanı", "Dopamine Multiplier"))
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundColor(.white)
                Spacer()
                Text(String(format: "%.1fx", appVM.dopamineMultiplier))
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.terminalGreen)
            }

            Button { showDopamineMenu = true } label: {
                HStack {
                    Image(systemName: "list.bullet")
                    Text(L.tt("Dopamin Menüsü", "Dopamine Menu"))
                    Spacer()
                    Image(systemName: "chevron.right")
                }
                .font(.system(size: 14))
                .foregroundColor(.terminalGreen)
                .padding(12)
                .background(Color.terminalGreen.opacity(0.1))
                .cornerRadius(10)
            }
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var quickActions: some View {
        HStack(spacing: 12) {
            Button { appVM.showLofiFocus = true } label: {
                VStack(spacing: 8) {
                    Image(systemName: "waveform.circle.fill")
                        .font(.system(size: 24))
                        .foregroundColor(.accentCyan)
                    Text(L.tt("Ambient Ses", "Ambient Sound"))
                        .font(.system(size: 12, weight: .medium))
                        .foregroundColor(.white)
                    Text(L.tt("Odak Müziği", "Focus Music"))
                        .font(.system(size: 10))
                        .foregroundColor(.dimText)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 14)
                .background(Color.surfaceColor)
                .cornerRadius(12)
            }
            Button { appVM.showZenMode = true } label: {
                VStack(spacing: 8) {
                    Image(systemName: "leaf.circle.fill")
                        .font(.system(size: 24))
                        .foregroundColor(.terminalGreen)
                    Text(L.tt("Zen Modu", "Zen Mode"))
                        .font(.system(size: 12, weight: .medium))
                        .foregroundColor(.white)
                    Text(L.tt("Derin Odak", "Deep Focus"))
                        .font(.system(size: 10))
                        .foregroundColor(.dimText)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 14)
                .background(Color.surfaceColor)
                .cornerRadius(12)
            }
        }
    }

    private var statsRow: some View {
        HStack {
            statBox(value: "\(appVM.userProfile.dailyFocusMinutes)", label: L.tt("Bugün (dk)", "Today (min)"), color: .accentBlue)
            statBox(value: "\(appVM.userProfile.xp)", label: L.tt("Toplam XP", "Total XP"), color: .accentYellow)
            statBox(value: "\(appVM.userProfile.coins)", label: L.tt("Jeton", "Tokens"), color: .terminalGreen)
        }
    }

    private var leaderboardRows: [LeaderboardUser] {
        if !appVM.leaderboardUsers.isEmpty { return appVM.leaderboardUsers }
        guard appVM.authState == .localMode else { return [] }
        let name = appVM.userProfile.username.isEmpty ? L.tt("Siz", "You") : appVM.userProfile.username
        return [LeaderboardUser(uid: "me", name: name, email: appVM.userEmail, score: Int64(appVM.userProfile.xp))]
    }

    private var leaderboardList: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack {
                Text(L.tt("LİDERLİK TABLOSU", "LEADERBOARD"))
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(Color.terminalGreen.opacity(0.8))
                Spacer()
                Button {
                    appVM.syncXpToFirestore()
                    appVM.startLeaderboardListener()
                } label: {
                    Image(systemName: "arrow.clockwise")
                        .font(.system(size: 15))
                        .foregroundColor(Color.terminalGreen.opacity(0.7))
                }
            }
            .padding(.bottom, 12)

            HStack(spacing: 0) {
                Text("#").frame(width: 28)
                Text(L.tt("KULLANICI", "USER")).frame(maxWidth: .infinity, alignment: .leading)
                Text(L.tt("RÜTBE", "RANK")).frame(width: 78)
                Text("XP").frame(width: 50, alignment: .trailing)
            }
            .font(.system(size: 10))
            .foregroundColor(.gray)
            .padding(.bottom, 4)

            Divider().background(Color.terminalGreen.opacity(0.1))

            let rows = leaderboardRows
            if rows.isEmpty {
                Text(L.tt("VERİLER YÜKLENİYOR...", "FETCHING DATA..."))
                    .font(.system(size: 11))
                    .foregroundColor(.gray)
                    .frame(maxWidth: .infinity)
                    .padding(16)
            } else {
                ForEach(Array(rows.enumerated()), id: \.element.id) { index, user in
                    leaderboardRow(index: index, user: user)
                }
            }
        }
        .padding(16)
        .background(Color.surfaceColor)
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1))
    }

    private func leaderboardRow(index: Int, user: LeaderboardUser) -> some View {
        let isMe = user.uid == "me" || (!appVM.userEmail.isEmpty && user.email.lowercased() == appVM.userEmail.lowercased())
        let photo = isMe ? (appVM.userProfile.photoUrl ?? user.photoUrl) : user.photoUrl
        let displayName = user.name.isEmpty ? "ANONYMOUS" : user.name.uppercased()
        return HStack(spacing: 0) {
            Text("\(index + 1)")
                .font(.system(size: 12, weight: .black))
                .foregroundColor(index < 3 ? Color.accentYellow.opacity(0.9) : Color.terminalGreen.opacity(0.7))
                .frame(width: 28)
            HStack(spacing: 10) {
                ProfileAvatarView(photo: photo, initial: user.name, size: 24, initialFontSize: 11)
                    .frame(width: 24, height: 24)
                    .clipShape(Circle())
                Text(displayName)
                    .font(.system(size: 11, weight: isMe ? .bold : .medium))
                    .foregroundColor(isMe ? .terminalGreen : .white.opacity(0.8))
                    .lineLimit(1)
                    .truncationMode(.tail)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            Text(Self.rankTitle(user.score))
                .font(.system(size: 9))
                .foregroundColor(.gray.opacity(0.7))
                .lineLimit(1)
                .frame(width: 78)
            Text("\(user.score)")
                .font(.system(size: 12, weight: .bold))
                .foregroundColor(.terminalGreen)
                .frame(width: 50, alignment: .trailing)
        }
        .padding(.vertical, 10)
        .background(isMe ? Color.terminalGreen.opacity(0.05) : Color.clear)
    }

    private static func rankTitle(_ score: Int64) -> String {
        switch score {
        case ...500: return L.tt("Stajyer (Garaj Girişimi)", "Intern (Garage Startup)")
        case ...2000: return L.tt("Girişimci (Serbest Çalışan)", "Entrepreneur (Freelancer)")
        case ...7500: return L.tt("Kurucu Ortak (Startup)", "Co-Founder (Startup)")
        case ...20000: return L.tt("Müdür (Küçük İşletme)", "Manager (Small Business)")
        case ...50000: return L.tt("CEO (Şirket Merkezi)", "CEO (HQ)")
        case ...150000: return L.tt("Başkan (Gökdelen CEO'su)", "President (Skyscraper CEO)")
        default: return L.tt("Sektör Devi (Global İmparatorluk)", "Industry Giant (Global Empire)")
        }
    }

    private func statBox(value: String, label: String, color: Color) -> some View {
        VStack(spacing: 4) {
            Text(value)
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(color)
            Text(label)
                .font(.system(size: 11))
                .foregroundColor(.dimText)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 14)
        .background(Color.surfaceColor)
        .cornerRadius(12)
    }
}

struct TaskPickerView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    LazyVStack(spacing: 8) {
                        Button {
                            appVM.activeTaskTitle = ""
                            dismiss()
                        } label: {
                            HStack {
                                Image(systemName: "xmark.circle")
                                Text(L.tt("Görev Seçme", "No Task"))
                                Spacer()
                            }
                            .foregroundColor(.dimText)
                            .padding(14)
                            .background(Color.surfaceColor)
                            .cornerRadius(12)
                        }

                        ForEach(appVM.pendingTasks) { task in
                            Button {
                                appVM.activeTaskTitle = task.title
                                dismiss()
                            } label: {
                                HStack(spacing: 10) {
                                    Circle()
                                        .fill(AppTheme.categoryColor(task.taskCategory))
                                        .frame(width: 8, height: 8)
                                    Text(task.title)
                                        .foregroundColor(.white)
                                    Spacer()
                                }
                                .padding(14)
                                .background(Color.surfaceColor)
                                .cornerRadius(12)
                            }
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle(L.tt("Görev Seç", "Select Task"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.tt("Kapat", "Close")) { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
        }
    }
}

struct DopamineMenuView: View {
    @Environment(\.dismiss) var dismiss

    private var mezelar: [String] {
        [
            L.tt("Derin nefes al (2 dk)", "Take a deep breath (2 min)"),
            L.tt("Pencereden dışarı bak", "Look out the window"),
            L.tt("Esne", "Stretch")
        ]
    }
    private var anaYemekler: [String] {
        [
            L.tt("Kısa bir yürüyüş", "Take a short walk"),
            L.tt("10 sayfa kitap oku", "Read 10 pages of a book"),
            L.tt("Masayı topla", "Tidy up the desk")
        ]
    }
    private var tatlilar: [String] {
        [
            L.tt("En sevdiğin şarkıyı dinle", "Listen to your favorite song"),
            L.tt("Bir meyve ye", "Eat a fruit")
        ]
    }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(alignment: .leading, spacing: 24) {
                        VStack(alignment: .leading, spacing: 12) {
                            Text(L.tt("Mezelar (2-5 dk)", "Starters (2-5 min)"))
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundColor(.terminalGreen)
                            ForEach(mezelar, id: \.self) { item in
                                dopamineItem(icon: "wind", title: item)
                            }
                        }
                        VStack(alignment: .leading, spacing: 12) {
                            Text(L.tt("Ana Yemekler (15-20 dk)", "Main Courses (15-20 min)"))
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundColor(.terminalGreen)
                            ForEach(anaYemekler, id: \.self) { item in
                                dopamineItem(icon: "figure.walk", title: item)
                            }
                        }
                        VStack(alignment: .leading, spacing: 12) {
                            Text(L.tt("Tatlılar (Ödüller)", "Desserts (Rewards)"))
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundColor(.terminalGreen)
                            ForEach(tatlilar, id: \.self) { item in
                                dopamineItem(icon: "music.note", title: item)
                            }
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle(L.tt("Dopamin Menüsü", "Dopamine Menu"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.tt("Kapat", "Close")) { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
        }
    }

    private func dopamineItem(icon: String, title: String) -> some View {
        HStack(spacing: 14) {
            Image(systemName: icon)
                .font(.system(size: 18))
                .foregroundColor(.white)
                .frame(width: 28)
            Text(title)
                .font(.system(size: 15))
                .foregroundColor(.white)
            Spacer()
        }
        .padding(14)
        .background(Color.cardBackground)
        .cornerRadius(12)
    }
}
