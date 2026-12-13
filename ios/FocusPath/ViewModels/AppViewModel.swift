import Foundation
import SwiftUI
import Combine
import AudioToolbox
import FirebaseFirestore

@MainActor
final class AppViewModel: ObservableObject {
    @Published var authState: AuthState = .loading
    @Published var userProfile = UserProfile()
    @Published var tasks: [TaskItem] = []
    @Published var books: [Book] = []
    @Published var habits: [Habit] = []
    @Published var focusHistory: [FocusHistory] = []
    @Published var isDarkMode = true
    @Published var themeColorIndex = UserDefaults.standard.integer(forKey: "theme_color_index") {
        didSet { dataManager.themeColorIndex = themeColorIndex }
    }
    @Published var selectedTabIndex = 0
    @Published var showAuth = false
    @Published var showSettings = false
    @Published var showAIChat = false
    @Published var welcomeBanner = ""
    @Published var liveFocusUsers: [LiveFocusUser] = []
    @Published var leaderboard: [UserProfile] = []

    @Published var leaderboardUsers: [LeaderboardUser] = []
    @Published var teamLeaderboard: [Team] = []
    @Published var userTeam: Team? = nil
    @Published var teamMembers: [LeaderboardUser] = []
    @Published var directMessages: [DirectMessage] = []
    @Published var blockedEmails: Set<String> = Set(UserDefaults.standard.stringArray(forKey: "blocked_emails") ?? []) {
        didSet { UserDefaults.standard.set(Array(blockedEmails), forKey: "blocked_emails") }
    }
    @Published var friendsList: [LeaderboardUser] = []
    @Published var cloudFriendRequests: [LeaderboardUser] = []
    @Published var friendSearchStatus: String = ""
    @Published var searchedUser: LeaderboardUser? = nil
    @Published var isTeamLoading = false
    @Published var livePeers: [LiveFocusPeer] = []
    @Published var librarySubRoomCounts: [String: Int] = [:]
    @Published var libraryRoomError: String? = nil
    @Published var isPremium: Bool = UserDefaults.standard.bool(forKey: "is_premium") {
        didSet { UserDefaults.standard.set(isPremium, forKey: "is_premium") }
    }
    @Published var hasUpdate = false
    @Published var updateInfo: AppUpdateInfo? = nil
    @Published var showUpdateDialog = false
    @Published var isUploadingProfile = false
    @Published var isTeamOfficeMode = false
    @Published var profilePhotoUrl: String? = nil

    var listeners: [String: ListenerRegistration] = [:]
    var socialSeenMessageIds: Set<String> = []
    var cloudHeartbeat: Timer?
    var libraryHeartbeat: Timer?
    var leaderboardCleanupDoneFor: String? = nil
    let adEvents = PassthroughSubject<String, Never>()

    @Published var timerSeconds: Int = 0
    @Published var timerIsRunning = false
    @Published var timerIsPomodoro = true
    @Published var timerDuration: Int = 25 * 60
    @Published var timerBreakDuration: Int = 5 * 60
    @Published var timerMode: TimerMode = .idle
    @Published var activeTaskTitle: String = ""
    @Published var dopamineMultiplier: Double = 1.0

    @Published var aiMessages: [AIMessage] = []
    @Published var aiIsLoading = false
    @Published var errorMessage: String = ""

    @Published var showLofiFocus = false
    @Published var showZenMode = false
    @Published var showLibrary = false
    @Published var showResearch = false
    @Published var showFriends = false
    @Published var showMysteryBox = false
    @Published var showDecisionSpinner = false
    @Published var showDailyBriefing = false
    @Published var showDailyReward = false
    @Published var dailyRewardMessage = ""
    @Published var showQuest = false
    @Published var showIncomingTasks = false
    @Published var showAchievements = false
    @Published var showNotes = false
    @Published var incomingTasks: [IncomingTask] = []
    @Published var brainDumpNotes: [String] = []
    @Published var hiredWorkers: [WorkerType] = []
    @Published var ownedUpgrades: [String] = []
    @Published var showMonotasking = false
    @Published var monotaskTask: TaskItem? = nil
    @Published var showTomorrowPlanning = false
    @Published var tomorrowPlanningDate = Date()
    @Published var showTaskSlicer = false
    @Published var slicedSteps: [String] = []
    @Published var isSlicingTask = false
    @Published var showWeeklyAnalytics = false
    @Published var showCoffeeBreak = false
    @Published var selectedFocusSound = "rain"

    @Published var showVirtualLibrary = false
    @Published var libraryRoomMembers: [LibraryRoomMember] = []
    @Published var libraryPlanetCounts: [String: Int] = [:]
    @Published var currentLibraryRoom: String = LibraryConstants.defaultRoomId
    @Published var isInLibraryRoom = false
    @Published var libraryRoomConnected = false

    var libraryRoomJoinedAt: Int64 = 0
    var libraryReadingTitle: String? = nil
    var libraryServerClockOffset: Int64 = 0
    var lastLibrarySnapshot: QuerySnapshot? = nil
    var libraryForegroundObserver: NSObjectProtocol? = nil

    private var timer: Timer?
    private var cancellables = Set<AnyCancellable>()

    let authService = AuthService.shared
    let firestoreService = FirestoreService.shared
    let geminiService = GeminiService.shared
    let dataManager = DataManager.shared
    let notificationService = NotificationService.shared

    enum TimerMode {
        case idle
        case focusing
        case break_
        case completed
    }

    struct AIMessage: Identifiable {
        let id = UUID()
        let text: String
        let isUser: Bool
        let timestamp: Date
    }

    func initialize() {
        isDarkMode = dataManager.isDarkMode
        userProfile = dataManager.userProfile
        loadTasks()
        loadBooks()
        loadHabits()
        loadFocusHistory()
        brainDumpNotes = dataManager.brainDumpNotes
        resetDailyQuestIfNeeded()
        initOfficeState()

        authService.observeAuthState()
        authService.$authState
            .receive(on: DispatchQueue.main)
            .sink { [weak self] state in
                self?.authState = state
                if state == .authenticated || state == .localMode {
                    self?.onAuthenticated()
                } else if state == .unauthenticated {
                    self?.onUnauthenticated()
                }
            }
            .store(in: &cancellables)

        notificationService.requestPermission { _ in }
        notificationService.ensureWaterReminderScheduled()
        scheduleMysteryBoxReminderIfNeeded()
        restoreTimerState()
    }

    private func onAuthenticated() {
        userEmail = authService.userEmail
        var profile = dataManager.userProfile
        profile.email = authService.userEmail
        if !authService.userName.isEmpty {
            profile.username = authService.userName
        }
        if let photoUrl = authService.userPhotoUrl, !photoUrl.isEmpty {
            profile.photoUrl = photoUrl
        } else if authService.userPhotoUrl == nil {
            profile.photoUrl = nil
        }
        dataManager.userProfile = profile
        userProfile = profile
        loadTasks()
        loadBooks()
        loadOfficeData()
        startCloudServices()
        checkDailyStreak()
    }

    private func onUnauthenticated() {
        stopCloudServices()
        userEmail = ""
        var profile = dataManager.userProfile
        profile.email = ""
        profile.photoUrl = nil
        dataManager.userProfile = profile
        userProfile = profile
    }

    func startCloudServices() {
        stopCloudServices()
        guard !userEmail.isEmpty else { return }
        Task { @MainActor in
            await fetchUserDataFromFirestore()
            syncProfileToFirestore()
            syncXpToFirestore()
            startLeaderboardListener()
            startSocialListeners()
            startTeamListeners()
            startLiveFocusListener()
            startCloudHeartbeat()
            await checkForUpdates()
        }
    }

    func stopCloudServices() {
        listeners.values.forEach { $0.remove() }
        listeners.removeAll()
        cloudHeartbeat?.invalidate()
        cloudHeartbeat = nil
        libraryHeartbeat?.invalidate()
        libraryHeartbeat = nil
    }

    func logout() {
        stopCloudServices()
        let wasLocal = dataManager.userProfile.isLocalMode || authState == .localMode
        let savedEmail = authService.userEmail
        let savedXp = userProfile.xp
        let savedCoins = userProfile.coins
        let savedLifetimeCoins = userProfile.lifetimeCoins
        let uid = authService.currentUser?.uid
        let isAnonymous = authService.currentUser?.isAnonymous ?? false

        if !isAnonymous, let uid = uid, !uid.isEmpty {
            Task { await firestoreService.deleteLeaderboard(uid: uid) }
        }
        leaderboardCleanupDoneFor = nil
        authService.signOut()

        if wasLocal {
            var profile = dataManager.userProfile
            profile.email = savedEmail
            profile.xp = savedXp
            profile.coins = savedCoins
            profile.lifetimeCoins = savedLifetimeCoins
            profile.isLocalMode = false
            dataManager.userProfile = profile
            userProfile = profile
        } else {
            var profile = dataManager.userProfile
            profile.xp = 0
            profile.coins = 0
            profile.lifetimeCoins = 0
            profile.username = "Kullanıcı"
            profile.photoUrl = nil
            profile.email = ""
            profile.isLocalMode = false
            dataManager.userProfile = profile
            userProfile = profile
        }
        leaderboard = []
        leaderboardUsers = []
        userEmail = ""
    }

    func deleteAccount() {
        stopCloudServices()
        authService.deleteAccount { [weak self] result in
            guard let self = self else { return }
            if case .failure(let error) = result {
                self.errorMessage = error.localizedDescription
                return
            }
            var profile = self.dataManager.userProfile
            profile.xp = 0
            profile.coins = 0
            profile.lifetimeCoins = 0
            profile.username = "Kullanıcı"
            profile.photoUrl = nil
            profile.email = ""
            profile.isLocalMode = false
            self.dataManager.userProfile = profile
            self.userProfile = profile
            self.leaderboard = []
            self.leaderboardUsers = []
            self.userEmail = ""
            self.authState = .unauthenticated
        }
    }

    func showWelcomeBanner(email: String) {
        welcomeBanner = "Hoş geldin, \(email)"
        Task { @MainActor in
            try? await Task.sleep(for: .seconds(2.5))
            if welcomeBanner == "Hoş geldin, \(email)" {
                welcomeBanner = ""
            }
        }
    }

    var userEmail: String {
        get { authService.userEmail }
        set { authService.userEmail = newValue }
    }

    // MARK: - Tasks

    func loadTasks() {
        tasks = dataManager.fetchTasks()
    }

    func addTask(title: String, notes: String = "", category: TaskCategory = .genel, priority: Int = 0, dueDate: Date? = nil, estimatedMinutes: Int = 25, rewardCoins: Int = 5, parentId: UUID? = nil) {
        let task = TaskItem(title: title, notes: notes, category: category, priority: priority, dueDate: dueDate, rewardCoins: rewardCoins, estimatedMinutes: estimatedMinutes, parentId: parentId)
        dataManager.addTask(task)
        loadTasks()
        syncTaskToCloud(task)
    }

    func toggleTask(_ task: TaskItem) {
        dataManager.toggleTaskCompletion(task)
        if task.isCompleted {
            addXP(task.rewardCoins * 2)
            addCoins(task.rewardCoins)
            notificationService.haptic(.medium)
            notificationService.notificationHaptic()
        }
        loadTasks()
        syncTaskToCloud(task)
    }

    func deleteTask(_ task: TaskItem) {
        let subtaskRemoteIds = tasks.filter { $0.parentId == task.id }.map { $0.remoteId }
        dataManager.deleteTask(task)
        loadTasks()
        deleteTaskFromCloud(task, subtaskRemoteIds: subtaskRemoteIds)
    }

    func updateTask(_ task: TaskItem) {
        dataManager.updateTask(task)
        loadTasks()
        syncTaskToCloud(task)
    }

    var pendingTasks: [TaskItem] {
        tasks.filter { !$0.isCompleted }
    }

    var completedTasks: [TaskItem] {
        tasks.filter { $0.isCompleted }
    }

    var todaysTasks: [TaskItem] {
        let calendar = Calendar.current
        return tasks.filter { task in
            guard let due = task.dueDate else { return false }
            return calendar.isDateInToday(due)
        }
    }

    // MARK: - Gamification

    func addXP(_ amount: Int) {
        dataManager.addXP(amount)
        userProfile = dataManager.userProfile
        syncXpToFirestore()
        syncProfileToFirestore()
        incrementTeamXp(amount)
    }

    func addCoins(_ amount: Int) {
        dataManager.addCoins(amount)
        userProfile = dataManager.userProfile
        syncProfileToFirestore()
        syncXpToFirestore()
    }

    // MARK: - Office Vault

    @Published var officeVaultCoins: Int = 0
    @Published var officeNeglectDays: Int = 0

    private static let vaultCoinsKey = "office_vault_coins"
    private static let vaultTickKey = "office_vault_tick"
    private static let lastSeenKey = "office_last_seen_date"

    func officeCoinsPerHour() -> Int {
        6 + userProfile.officeLevel * 4
    }

    func officeVaultCap() -> Int {
        officeCoinsPerHour() * 8
    }

    func refreshOfficeVault() {
        let defaults = UserDefaults.standard
        let now = Date().timeIntervalSince1970
        let last = defaults.double(forKey: Self.vaultTickKey)
        var vault = defaults.integer(forKey: Self.vaultCoinsKey)
        if last > 0 {
            let hours = max(0, now - last) / 3600.0
            vault = min(vault + Int(hours * Double(officeCoinsPerHour())), officeVaultCap())
        }
        let newTick = last > 0 ? last + floor((now - last) / 60.0) * 60.0 : now
        defaults.set(vault, forKey: Self.vaultCoinsKey)
        defaults.set(vault >= officeVaultCap() ? now : newTick, forKey: Self.vaultTickKey)
        officeVaultCoins = vault
    }

    func addOfficeFocusIncome(minutes: Int) {
        refreshOfficeVault()
        let value = min(officeVaultCoins + minutes * userProfile.officeLevel * 2, officeVaultCap())
        officeVaultCoins = value
        UserDefaults.standard.set(value, forKey: Self.vaultCoinsKey)
    }

    func collectOfficeVault() {
        refreshOfficeVault()
        let value = officeVaultCoins
        if value > 0 {
            addCoins(value)
            officeVaultCoins = 0
            UserDefaults.standard.set(0, forKey: Self.vaultCoinsKey)
            UserDefaults.standard.set(Date().timeIntervalSince1970, forKey: Self.vaultTickKey)
        }
        officeNeglectDays = 0
    }

    func initOfficeState() {
        let defaults = UserDefaults.standard
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        let today = formatter.string(from: Date())
        let seen = defaults.string(forKey: Self.lastSeenKey) ?? ""
        if !seen.isEmpty, seen != today,
           let seenDate = formatter.date(from: seen), let todayDate = formatter.date(from: today) {
            let days = Calendar.current.dateComponents([.day], from: seenDate, to: todayDate).day ?? 0
            officeNeglectDays = max(0, days)
        }
        defaults.set(today, forKey: Self.lastSeenKey)
        refreshOfficeVault()
    }

    func spendCoins(_ amount: Int) -> Bool {
        let success = dataManager.spendCoins(amount)
        if success {
            userProfile = dataManager.userProfile
            syncProfileToFirestore()
            syncXpToFirestore()
        }
        return success
    }

    // MARK: - Timer

    func startTimer(taskTitle: String = "", duration: Int? = nil) {
        let dur = duration ?? timerDuration
        timerDuration = dur
        timerIsRunning = true
        timerMode = .focusing
        activeTaskTitle = taskTitle
        timerSeconds = dur

        let targetEnd = Date().addingTimeInterval(TimeInterval(dur))
        dataManager.timerTargetEnd = targetEnd.timeIntervalSince1970
        dataManager.timerIsPomodoro = timerIsPomodoro
        updateLiveFocusStatus(isFocusing: true)
        updateTimerTargetEnd(nowMs() + Int64(dur) * 1000)

        timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { [weak self] _ in
            Task { @MainActor in
                self?.tickTimer()
            }
        }

        startFocusSound()

        notificationService.scheduleTimerComplete(
            title: "Odak Seansı Tamamlandı!",
            body: "\(dur / 60) dakika odaklandınız. Tebrikler!",
            afterMinutes: dur / 60
        )
    }

    func stopTimer() {
        timer?.invalidate()
        timer = nil
        timerIsRunning = false
        timerMode = .idle
        timerSeconds = 0
        dataManager.timerTargetEnd = 0
        updateLiveFocusStatus(isFocusing: false)
        notificationService.cancelTimerNotification()
        AudioService.shared.stop()
    }

    func pauseTimer() {
        timer?.invalidate()
        timer = nil
        timerIsRunning = false
        updateLiveFocusStatus(isFocusing: false)
        AudioService.shared.stop()
    }

    func resumeTimer() {
        guard timerSeconds > 0 else { return }
        timerIsRunning = true
        timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { [weak self] _ in
            Task { @MainActor in
                self?.tickTimer()
            }
        }
        startFocusSound()
    }

    private func tickTimer() {
        guard timerSeconds > 0 else {
            completeTimer()
            return
        }
        timerSeconds -= 1

        if timerSeconds <= 0 {
            completeTimer()
        }
    }

    private func completeTimer() {
        timer?.invalidate()
        timer = nil
        let wasBreak = timerMode == .break_
        timerIsRunning = false
        timerMode = .completed

        if wasBreak {
            timerMode = .idle
            timerSeconds = 0
            notificationService.cancelTimerNotification()
            AudioService.shared.stop()
            return
        }

        let focusMinutes = timerDuration / 60
        dataManager.addFocusMinutes(focusMinutes)
        userProfile = dataManager.userProfile
        checkDailyQuest()

        addXP(Int(Double(focusMinutes) * dopamineMultiplier))
        addCoins(focusMinutes)
        addOfficeFocusIncome(minutes: focusMinutes)
        officeNeglectDays = 0

        notificationService.playTimerCompleteSound()
        notificationService.notificationHaptic()
        notificationService.cancelTimerNotification()

        if timerIsPomodoro {
            timerMode = .break_
            timerSeconds = timerBreakDuration
            timerIsRunning = true
            timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { [weak self] _ in
                Task { @MainActor in
                    self?.tickTimer()
                }
            }
            showCoffeeBreak = true
        } else {
            timerMode = .idle
            timerSeconds = 0
            AudioService.shared.stop()
        }
        loadFocusHistory()
    }

    func setFocusSound(_ sound: String) {
        let ambient = ambientSound(for: sound)
        if selectedFocusSound == sound,
           let ambient = ambient,
           AudioService.shared.currentSound == ambient,
           AudioService.shared.isPlaying {
            AudioService.shared.stop()
            selectedFocusSound = ""
            return
        }
        selectedFocusSound = sound
        if let ambient = ambient {
            AudioService.shared.play(ambient)
        }
    }

    private var focusSoundAmbient: AudioService.AmbientSound? {
        ambientSound(for: selectedFocusSound)
    }

    private func ambientSound(for sound: String) -> AudioService.AmbientSound? {
        switch sound {
        case "rain": return .rain
        case "fireplace": return .fireplace
        default: return nil
        }
    }

    private func startFocusSound() {
        guard timerIsRunning, let ambient = focusSoundAmbient else { return }
        if AudioService.shared.currentSound != ambient || !AudioService.shared.isPlaying {
            AudioService.shared.play(ambient)
        }
    }

    private func restoreTimerState() {
        let targetEnd = dataManager.timerTargetEnd
        if targetEnd > 0 {
            let remaining = Int(targetEnd - Date().timeIntervalSince1970)
            if remaining > 0 {
                timerSeconds = remaining
                timerIsRunning = true
                timerMode = .focusing
                resumeTimer()
            } else {
                dataManager.timerTargetEnd = 0
            }
        }
    }

    var timerProgress: Double {
        guard timerDuration > 0 else { return 0 }
        return 1.0 - Double(timerSeconds) / Double(timerDuration)
    }

    var formattedTimer: String {
        let m = timerSeconds / 60
        let s = timerSeconds % 60
        return String(format: "%02d:%02d", m, s)
    }

    // MARK: - AI Chat

    func sendAIMessage(_ text: String) {
        aiMessages.append(AIMessage(text: text, isUser: true, timestamp: Date()))
        aiIsLoading = true

        geminiService.sendMessage(text) { [weak self] result in
            Task { @MainActor in
                self?.aiIsLoading = false
                switch result {
                case .success(let response):
                    self?.aiMessages.append(AIMessage(text: response, isUser: false, timestamp: Date()))
                case .failure(let error):
                    self?.aiMessages.append(AIMessage(text: "Hata: \(error.localizedDescription)", isUser: false, timestamp: Date()))
                }
            }
        }
    }

    func clearAIChat() {
        aiMessages.removeAll()
        geminiService.startNewChat()
    }

    // MARK: - AI Features

    func summarizeBook(_ book: Book, completion: @escaping (Result<String, Error>) -> Void) {
        geminiService.summarizeBook(title: book.title, author: book.author, content: book.textContent) { result in
            Task { @MainActor in
                switch result {
                case .success(let summary):
                    book.summary = summary
                    self.dataManager.updateBook(book)
                    completion(.success(summary))
                case .failure(let error):
                    completion(.failure(error))
                }
            }
        }
    }

    func sliceTaskWithAI(_ task: TaskItem, completion: @escaping (Result<[String], Error>) -> Void) {
        geminiService.sliceTask(task.title) { result in
            Task { @MainActor in
                switch result {
                case .success(let slices):
                    for slice in slices {
                        self.addTask(title: slice, category: task.taskCategory, priority: task.priority, parentId: task.id)
                    }
                    completion(.success(slices))
                case .failure(let error):
                    completion(.failure(error))
                }
            }
        }
    }

    func researchTopic(_ topic: String, completion: @escaping (Result<String, Error>) -> Void) {
        geminiService.researchTopic(topic, completion: completion)
    }

    // MARK: - Water

    enum WaterDrinkResult {
        case goalReached
        case rewarded
        case noReminder
        case windowExpired
    }

    @Published var showWaterConfetti = false

    var waterCount: Int {
        guard dataManager.lastWaterDate == FocusHistory.todayDateString() else { return 0 }
        return dataManager.dailyWaterCount
    }

    var isWaterRewardAvailable: Bool {
        guard let lastFire = notificationService.lastWaterReminderFireDate() else { return false }
        guard Date().timeIntervalSince(lastFire) <= 2 * 3600 else { return false }
        return dataManager.lastWaterRewardTime < lastFire.timeIntervalSince1970
    }

    @discardableResult
    func drinkWater() -> WaterDrinkResult {
        let dailyLimit = 8
        if waterCount >= dailyLimit {
            return .goalReached
        }

        let today = FocusHistory.todayDateString()
        if dataManager.lastWaterDate != today {
            dataManager.dailyWaterCount = 0
            dataManager.lastWaterDate = today
        }
        dataManager.dailyWaterCount += 1
        notificationService.haptic(.light)
        AudioServicesPlaySystemSound(1104)

        let lastFire = notificationService.lastWaterReminderFireDate()
        if isWaterRewardAvailable, lastFire != nil {
            dataManager.lastWaterRewardTime = Date().timeIntervalSince1970
            addCoins(5)
            addXP(5)
            notificationService.notificationHaptic()
            showWaterConfetti = true
            Task { @MainActor in
                try? await Task.sleep(for: .seconds(2))
                showWaterConfetti = false
            }
            objectWillChange.send()
            return .rewarded
        }

        objectWillChange.send()
        return lastFire == nil ? .noReminder : .windowExpired
    }

    func setWaterReminder(enabled: Bool, intervalHours: Int, completion: (() -> Void)? = nil) {
        dataManager.isWaterReminderEnabled = enabled
        dataManager.waterReminderInterval = intervalHours
        if enabled {
            notificationService.requestPermission { granted in
                if granted {
                    self.notificationService.scheduleWaterReminder(intervalHours: intervalHours)
                }
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) { completion?() }
            }
        } else {
            notificationService.cancelWaterReminder()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) { completion?() }
        }
        objectWillChange.send()
    }

    // MARK: - Books

    func loadBooks() {
        books = dataManager.fetchBooks()
    }

    // MARK: - Habits

    func loadHabits() {
        habits = dataManager.fetchHabits()
    }

    func addHabit(title: String, description: String = "", iconName: String = "checkmark.circle", colorHex: String = "#10E886") {
        let habit = Habit(title: title, description: description, iconName: iconName, colorHex: colorHex)
        dataManager.addHabit(habit)
        loadHabits()
    }

    func toggleHabit(_ habit: Habit) {
        let today = FocusHistory.todayDateString()
        if habit.lastCompletedDate == today { return }

        let calendar = Calendar.current
        let yesterday = calendar.date(byAdding: .day, value: -1, to: Date())!
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        let yesterdayStr = formatter.string(from: yesterday)

        if habit.lastCompletedDate == yesterdayStr {
            habit.streak += 1
        } else {
            habit.streak = 1
        }
        if habit.streak > habit.longestStreak {
            habit.longestStreak = habit.streak
        }
        habit.lastCompletedDate = today
        dataManager.updateHabit(habit)
        loadHabits()

        let todayKey = "habits_rewarded_\(today)"
        let rewarded = UserDefaults.standard.integer(forKey: todayKey)
        if rewarded < 5 {
            addXP(15)
            addCoins(5)
            UserDefaults.standard.set(rewarded + 1, forKey: todayKey)
        }
        notificationService.haptic(.medium)
    }

    func deleteHabit(_ habit: Habit) {
        dataManager.deleteHabit(habit)
        loadHabits()
    }

    var completedPomodorosToday: Int {
        let today = FocusHistory.todayDateString()
        return focusHistory.filter { $0.date == today }.reduce(0) { $0 + $1.sessionsCompleted }
    }

    // MARK: - Focus Dialogs

    func startMonotasking(_ task: TaskItem) {
        monotaskTask = task
        showMonotasking = true
    }

    func openTomorrowPlanning(for date: Date) {
        tomorrowPlanningDate = date
        showTomorrowPlanning = true
    }

    func sliceTaskWithAIShowing(_ task: TaskItem) {
        slicedSteps = []
        isSlicingTask = true
        showTaskSlicer = true
        geminiService.sliceTask(task.title) { result in
            Task { @MainActor in
                self.isSlicingTask = false
                switch result {
                case .success(let slices):
                    self.slicedSteps = slices
                    for slice in slices {
                        self.addTask(title: slice, category: task.taskCategory, priority: task.priority, parentId: task.id)
                    }
                case .failure(let error):
                    self.slicedSteps = ["Hata: \(error.localizedDescription)"]
                }
            }
        }
    }

    func loadFocusHistory() {
        focusHistory = dataManager.fetchWeeklyFocusHistory()
    }

    // MARK: - Office

    func loadOfficeData() {
        hiredWorkers = dataManager.hiredWorkerIds.compactMap { id in
            WorkerType.allWorkers.first { $0.id == id }
        }
        ownedUpgrades = dataManager.ownedUpgradeIds
    }

    func hireWorker(_ worker: WorkerType) {
        let isHired = hiredWorkers.contains { $0.id == worker.id }
        let cost = worker.baseCost * (isHired ? 2 : 1)
        guard spendCoins(cost) else { return }
        if isHired {
            if let idx = hiredWorkers.firstIndex(where: { $0.id == worker.id }) {
                let upgraded = WorkerType(
                    id: worker.id, name: worker.name, role: worker.role,
                    icon: worker.icon, baseCost: worker.baseCost * 2,
                    xpPerHour: worker.xpPerHour * 2, description: worker.description,
                    colorRed: worker.colorRed, colorGreen: worker.colorGreen, colorBlue: worker.colorBlue
                )
                hiredWorkers[idx] = upgraded
                dataManager.hiredWorkerIds = hiredWorkers.map { $0.id }
            }
        } else {
            hiredWorkers.append(worker)
            dataManager.hiredWorkerIds = hiredWorkers.map { $0.id }
        }
        notificationService.haptic(.medium)
    }

    func purchaseUpgrade(_ upgrade: OfficeUpgrade) {
        guard !ownedUpgrades.contains(upgrade.id) else { return }
        guard spendCoins(upgrade.cost) else { return }
        ownedUpgrades.append(upgrade.id)
        dataManager.ownedUpgradeIds = ownedUpgrades
        userProfile.plantGrowthXp += 50
        dataManager.userProfile = userProfile
        syncProfileToFirestore()
        syncXpToFirestore()
        notificationService.notificationHaptic()
    }

    // MARK: - Books

    func addBook(_ book: Book) {
        dataManager.addBook(book)
        loadBooks()
    }

    func deleteBook(_ book: Book) {
        dataManager.deleteBook(book)
        loadBooks()
    }

    func askBookQuestion(_ book: Book, question: String, completion: @escaping (Result<String, Error>) -> Void) {
        let context = String(book.textContent.prefix(20000))
        geminiService.askBookQuestion(title: book.title, content: context, question: question, completion: completion)
    }

    // MARK: - Daily Reward

    func checkDailyStreak() {
        let today = FocusHistory.todayDateString()
        if dataManager.lastRewardDate != today {
            let calendar = Calendar.current
            if let lastDate = dataManager.lastRewardDate.toDate(),
               calendar.dateComponents([.day], from: lastDate, to: Date()).day == 1 {
                userProfile.loginStreak += 1
            } else {
                userProfile.loginStreak = 1
            }
            dataManager.lastRewardDate = today
            dataManager.userProfile = userProfile

            let reward = 10 + userProfile.loginStreak * 5
            addCoins(reward)
            dailyRewardMessage = "Giriş serin \(userProfile.loginStreak) gün! \(reward) jeton kazandın."
            showDailyReward = true
        }
    }

    func claimDailyReward() {
        notificationService.notificationHaptic()
    }

    // MARK: - Daily Quest

    var dailyQuestDone: Bool {
        dataManager.dailyFocusDone
    }

    func checkDailyQuest() {
        guard !dataManager.dailyFocusDone else { return }
        if userProfile.dailyFocusMinutes >= 30 {
            dataManager.dailyFocusDone = true
            addCoins(50)
        }
    }

    private func resetDailyQuestIfNeeded() {
        let today = FocusHistory.todayDateString()
        guard dataManager.lastQuestDate != today else { return }
        dataManager.lastQuestDate = today
        dataManager.dailyFocusDone = false
        var profile = dataManager.userProfile
        profile.dailyFocusMinutes = 0
        dataManager.userProfile = profile
        userProfile = profile
    }

    // MARK: - Notes

    func addBrainDumpNote(_ note: String) {
        let trimmed = note.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return }
        brainDumpNotes.append(trimmed)
        dataManager.brainDumpNotes = brainDumpNotes
        addTask(title: "[ZİHİN] \(trimmed)", notes: "Odaklanma sırasında akla geldi.", category: .genel, priority: 0)
    }

    func removeBrainDumpNote(_ note: String) {
        brainDumpNotes.removeAll { $0 == note }
        dataManager.brainDumpNotes = brainDumpNotes
        if let task = tasks.first(where: { $0.title == "[ZİHİN] \(note)" }) {
            deleteTask(task)
        }
    }

    // MARK: - Incoming Tasks
}
