import Foundation
import SwiftUI
import Combine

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
    @Published var friends: [UserProfile] = []
    @Published var friendRequests: [FriendRequest] = []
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
    @Published var libraryRoomCounts: [String: Int] = [:]
    @Published var currentLibraryRoomId: String = "dunya_1"

    private var timer: Timer?
    private var cancellables = Set<AnyCancellable>()

    let authService = AuthService.shared
    let firestoreService = FirestoreService.shared
    let backendService = BackendService.shared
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
        fetchLeaderboard()
        observeLiveFocus()
        observeFriends()
        checkDailyStreak()
    }

    private func onUnauthenticated() {
        userEmail = ""
        var profile = dataManager.userProfile
        profile.email = ""
        profile.photoUrl = nil
        dataManager.userProfile = profile
        userProfile = profile
    }

    func logout() {
        let wasLocal = dataManager.userProfile.isLocalMode || authState == .localMode
        let savedEmail = authService.userEmail
        authService.signOut()
        if wasLocal {
            var profile = dataManager.userProfile
            profile.email = savedEmail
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
        userEmail = ""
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
        syncTasksToCloud()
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
        syncTasksToCloud()
    }

    func deleteTask(_ task: TaskItem) {
        dataManager.deleteTask(task)
        loadTasks()
        syncTasksToCloud()
    }

    func updateTask(_ task: TaskItem) {
        dataManager.updateTask(task)
        loadTasks()
        syncTasksToCloud()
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
        syncUserToCloud()
    }

    func addCoins(_ amount: Int) {
        dataManager.addCoins(amount)
        userProfile = dataManager.userProfile
        syncUserToCloud()
    }

    func spendCoins(_ amount: Int) -> Bool {
        let success = dataManager.spendCoins(amount)
        if success {
            userProfile = dataManager.userProfile
            syncUserToCloud()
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

        timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { [weak self] _ in
            Task { @MainActor in
                self?.tickTimer()
            }
        }

        startFocusSound()

        firestoreService.updateLiveFocus(email: userEmail, taskTitle: taskTitle, sessionDuration: dur, isFocusing: true)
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
        notificationService.cancelTimerNotification()
        firestoreService.updateLiveFocus(email: userEmail, taskTitle: "", sessionDuration: 0, isFocusing: false)
        AudioService.shared.stop()
    }

    func pauseTimer() {
        timer?.invalidate()
        timer = nil
        timerIsRunning = false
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

        notificationService.playTimerCompleteSound()
        notificationService.notificationHaptic()
        notificationService.cancelTimerNotification()

        firestoreService.updateLiveFocus(email: userEmail, taskTitle: "", sessionDuration: 0, isFocusing: false)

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
        selectedFocusSound = sound
        guard timerIsRunning else { return }
        startFocusSound()
    }

    private var focusSoundAmbient: AudioService.AmbientSound? {
        switch selectedFocusSound {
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

    var waterCount: Int {
        get { dataManager.dailyWaterCount }
    }

    func drinkWater() {
        let today = FocusHistory.todayDateString()
        if dataManager.lastWaterDate != today {
            dataManager.dailyWaterCount = 0
            dataManager.lastWaterDate = today
        }
        dataManager.dailyWaterCount += 1
        addCoins(2)
        notificationService.haptic(.light)
        objectWillChange.send()
    }

    // MARK: - Cloud Sync

    func syncTasksToCloud() {
        guard !userEmail.isEmpty else { return }
        let dtos = tasks.map { task in
            TaskSyncDTO(
                id: task.id.uuidString,
                title: task.title,
                notes: task.notes,
                category: task.category,
                priority: task.priority,
                isCompleted: task.isCompleted,
                dueDate: task.dueDate.map { Int64($0.timeIntervalSince1970 * 1000) },
                parentId: task.parentId?.uuidString
            )
        }
        backendService.syncTasks(email: userEmail, tasks: dtos) { _ in }
    }

    func syncUserToCloud() {
        guard !userEmail.isEmpty else { return }
        backendService.syncUser(
            email: userEmail,
            username: userProfile.username,
            xp: userProfile.xp,
            coins: userProfile.coins,
            level: userProfile.level,
            photoUrl: userProfile.photoUrl
        ) { _ in }
    }

    func fetchLeaderboard() {
        firestoreService.fetchLeaderboard { [weak self] result in
            Task { @MainActor in
                switch result {
                case .success(let users):
                    self?.leaderboard = users
                case .failure:
                    break
                }
            }
        }
    }

    func observeLiveFocus() {
        firestoreService.observeLiveFocus { [weak self] users in
            Task { @MainActor in
                self?.liveFocusUsers = users
            }
        }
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

    // MARK: - Social

    func sendFriendRequest(to email: String) {
        guard !email.isEmpty else { return }
        firestoreService.sendFriendRequest(from: userEmail, to: email) { _ in }
    }

    func acceptFriendRequest(_ request: FriendRequest) {
        firestoreService.acceptFriendRequest(request: request, myEmail: userEmail) { [weak self] _ in
            Task { @MainActor in
                self?.friendRequests.removeAll { $0.id == request.id }
                self?.observeFriends()
            }
        }
    }

    func observeFriends() {
        guard !userEmail.isEmpty else { return }
        firestoreService.observeFriends(email: userEmail) { [weak self] friends in
            Task { @MainActor in
                self?.friends = friends
            }
        }
        firestoreService.observeFriendRequests(email: userEmail) { [weak self] requests in
            Task { @MainActor in
                self?.friendRequests = requests
            }
        }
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

    func loadIncomingTasks() {
        guard !userEmail.isEmpty else {
            incomingTasks = []
            return
        }
        firestoreService.fetchIncomingTasks(email: userEmail) { [weak self] tasks in
            Task { @MainActor in
                self?.incomingTasks = tasks
            }
        }
    }

    func acceptIncomingTask(_ task: IncomingTask) {
        addTask(
            title: "Arkadaştan: \(task.title)",
            notes: "Gönderen: \(task.senderName)",
            category: .genel,
            priority: 2,
            rewardCoins: task.reward
        )
        incomingTasks.removeAll { $0.id == task.id }
        deleteIncomingTask(task)
    }

    func rejectIncomingTask(_ task: IncomingTask) {
        incomingTasks.removeAll { $0.id == task.id }
        deleteIncomingTask(task)
    }

    private func deleteIncomingTask(_ task: IncomingTask) {
        firestoreService.deleteIncomingTask(email: userEmail, docId: task.id) { _ in }
    }

    func joinLibraryRoom() {
        currentLibraryRoomId = UserDefaults.standard.string(forKey: "LIBRARY_ROOM_ID") ?? "dunya_1"
        firestoreService.joinLibraryPresence(email: userEmail, room: currentLibraryRoomId, isFocusing: timerIsRunning, isPomodoro: timerIsPomodoro, readingTitle: nil)
        observeLibraryPresence()
    }

    func switchLibraryRoom(_ roomId: String) {
        currentLibraryRoomId = roomId
        UserDefaults.standard.set(roomId, forKey: "LIBRARY_ROOM_ID")
        firestoreService.joinLibraryPresence(email: userEmail, room: roomId, isFocusing: timerIsRunning, isPomodoro: timerIsPomodoro, readingTitle: nil)
    }

    func leaveLibraryRoom() {
        firestoreService.leaveLibraryPresence(email: userEmail)
        libraryRoomMembers = []
        libraryRoomCounts = [:]
    }

    func setLibraryReading(_ title: String?) {
        firestoreService.updateLibraryReading(email: userEmail, readingTitle: title)
    }

    private func observeLibraryPresence() {
        firestoreService.observeLibraryPresence { members, counts in
            Task { @MainActor in
                self.libraryRoomMembers = members
                self.libraryRoomCounts = counts
            }
        }
    }
}
