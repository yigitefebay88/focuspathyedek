import Foundation
import SwiftData
import UIKit

@MainActor
final class DataManager: ObservableObject {
    static let shared = DataManager()

    let container: ModelContainer
    let context: ModelContext

    private let defaults = UserDefaults.standard

    private init() {
        do {
            container = try ModelContainer(
                for: TaskItem.self, Book.self, FocusHistory.self, Habit.self,
                configurations: ModelConfiguration(isStoredInMemoryOnly: false)
            )
            context = ModelContext(container)
        } catch {
            fatalError("SwiftData başlatılamadı: \(error)")
        }
    }

    // MARK: - Tasks

    func fetchTasks() -> [TaskItem] {
        let descriptor = FetchDescriptor<TaskItem>(
            sortBy: [SortDescriptor(\.createdAt, order: .reverse)]
        )
        let tasks = (try? context.fetch(descriptor)) ?? []
        ensureRemoteIds(tasks)
        return tasks
    }

    func fetchTasks(category: TaskCategory? = nil, showCompleted: Bool = false) -> [TaskItem] {
        let descriptor = FetchDescriptor<TaskItem>(
            sortBy: [SortDescriptor(\.priority, order: .reverse), SortDescriptor(\.createdAt, order: .reverse)]
        )
        let all = (try? context.fetch(descriptor)) ?? []
        ensureRemoteIds(all)
        return all.filter { task in
            if !showCompleted && task.isCompleted { return false }
            if let category = category, task.category != category.rawValue { return false }
            return true
        }
    }

    private func ensureRemoteIds(_ tasks: [TaskItem]) {
        var changed = false
        for task in tasks where task.remoteId == 0 {
            task.remoteId = TaskItem.nextRemoteId()
            changed = true
        }
        if changed { save() }
    }

    func fetchSubtasks(parentId: UUID) -> [TaskItem] {
        let descriptor = FetchDescriptor<TaskItem>(
            predicate: #Predicate { $0.parentId == parentId },
            sortBy: [SortDescriptor(\.createdAt)]
        )
        return (try? context.fetch(descriptor)) ?? []
    }

    func addTask(_ task: TaskItem) {
        context.insert(task)
        save()
    }

    func updateTask(_ task: TaskItem) {
        save()
    }

    func deleteTask(_ task: TaskItem) {
        let subtasks = fetchSubtasks(parentId: task.id)
        subtasks.forEach { context.delete($0) }
        context.delete(task)
        save()
    }

    func toggleTaskCompletion(_ task: TaskItem) {
        task.isCompleted.toggle()
        task.completedAt = task.isCompleted ? Date() : nil
        save()
    }

    // MARK: - Books

    func fetchBooks() -> [Book] {
        let descriptor = FetchDescriptor<Book>(
            sortBy: [SortDescriptor(\.lastOpenedAt, order: .reverse)]
        )
        return (try? context.fetch(descriptor)) ?? []
    }

    func addBook(_ book: Book) {
        context.insert(book)
        save()
    }

    func updateBook(_ book: Book) {
        save()
    }

    func deleteBook(_ book: Book) {
        context.delete(book)
        save()
    }

    // MARK: - Focus History

    func fetchFocusHistory(date: String) -> FocusHistory? {
        let descriptor = FetchDescriptor<FocusHistory>(
            predicate: #Predicate { $0.date == date }
        )
        return (try? context.fetch(descriptor))?.first
    }

    func fetchWeeklyFocusHistory() -> [FocusHistory] {
        let calendar = Calendar.current
        let weekAgo = calendar.date(byAdding: .day, value: -7, to: Date())!
        let weekAgoStr = FocusHistory.todayDateString()
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        let weekAgoFormatted = formatter.string(from: weekAgo)

        let descriptor = FetchDescriptor<FocusHistory>(
            predicate: #Predicate { $0.date >= weekAgoFormatted },
            sortBy: [SortDescriptor(\.date)]
        )
        return (try? context.fetch(descriptor)) ?? []
    }

    func updateFocusHistory(date: String, focusMinutes: Int, taskCompleted: Bool, sessionCompleted: Bool, sessionInterrupted: Bool) {
        if let existing = fetchFocusHistory(date: date) {
            existing.totalFocusMinutes += focusMinutes
            if taskCompleted { existing.tasksCompleted += 1 }
            if sessionCompleted { existing.sessionsCompleted += 1 }
            if sessionInterrupted { existing.sessionsInterrupted += 1 }
        } else {
            let history = FocusHistory(
                date: date,
                totalFocusMinutes: focusMinutes,
                tasksCompleted: taskCompleted ? 1 : 0,
                sessionsCompleted: sessionCompleted ? 1 : 0,
                sessionsInterrupted: sessionInterrupted ? 1 : 0
            )
            context.insert(history)
        }
        save()
    }

    // MARK: - Habits

    func fetchHabits() -> [Habit] {
        let descriptor = FetchDescriptor<Habit>(
            sortBy: [SortDescriptor(\.createdAt, order: .reverse)]
        )
        return (try? context.fetch(descriptor)) ?? []
    }

    func addHabit(_ habit: Habit) {
        context.insert(habit)
        save()
    }

    func updateHabit(_ habit: Habit) {
        save()
    }

    func deleteHabit(_ habit: Habit) {
        context.delete(habit)
        save()
    }

    // MARK: - User Profile (UserDefaults)

    var userProfile: UserProfile {
        get {
            UserProfile(
                email: defaults.string(forKey: "user_email") ?? "",
                username: defaults.string(forKey: "user_username") ?? "Kullanıcı",
                xp: defaults.integer(forKey: "user_xp"),
                coins: defaults.integer(forKey: "user_coins"),
                level: defaults.integer(forKey: "user_level"),
                photoUrl: defaults.string(forKey: "user_photoUrl"),
                dailyFocusMinutes: defaults.integer(forKey: "DAILY_FOCUS_CURRENT"),
                loginStreak: defaults.integer(forKey: "LOGIN_STREAK"),
                lifetimeCoins: defaults.integer(forKey: "lifetime_coins"),
                officeLevel: defaults.integer(forKey: "office_level"),
                plantLevel: defaults.integer(forKey: "plant_level"),
                plantGrowthXp: defaults.integer(forKey: "plant_growth_xp"),
                isPremium: defaults.bool(forKey: "is_premium"),
                isLocalMode: defaults.bool(forKey: "is_local_mode")
            )
        }
        set {
            defaults.set(newValue.email, forKey: "user_email")
            defaults.set(newValue.username, forKey: "user_username")
            defaults.set(newValue.xp, forKey: "user_xp")
            defaults.set(newValue.coins, forKey: "user_coins")
            defaults.set(newValue.level, forKey: "user_level")
            defaults.set(newValue.photoUrl, forKey: "user_photoUrl")
            defaults.set(newValue.dailyFocusMinutes, forKey: "DAILY_FOCUS_CURRENT")
            defaults.set(newValue.loginStreak, forKey: "LOGIN_STREAK")
            defaults.set(newValue.lifetimeCoins, forKey: "lifetime_coins")
            defaults.set(newValue.officeLevel, forKey: "office_level")
            defaults.set(newValue.plantLevel, forKey: "plant_level")
            defaults.set(newValue.plantGrowthXp, forKey: "plant_growth_xp")
            defaults.set(newValue.isPremium, forKey: "is_premium")
        }
    }

    // MARK: - Settings

    var isDarkMode: Bool {
        get { defaults.object(forKey: "is_dark_mode") as? Bool ?? true }
        set { defaults.set(newValue, forKey: "is_dark_mode") }
    }

    var themeColorIndex: Int {
        get { defaults.integer(forKey: "theme_color_index") }
        set { defaults.set(newValue, forKey: "theme_color_index") }
    }

    var appLanguage: String {
        get { defaults.string(forKey: "app_language") ?? "Türkçe" }
        set { defaults.set(newValue, forKey: "app_language") }
    }

    var isHapticEnabled: Bool {
        get { defaults.object(forKey: "is_haptic_enabled") as? Bool ?? true }
        set { defaults.set(newValue, forKey: "is_haptic_enabled") }
    }

    var isNotificationEnabled: Bool {
        get { defaults.object(forKey: "is_notification_enabled") as? Bool ?? true }
        set { defaults.set(newValue, forKey: "is_notification_enabled") }
    }

    var alarmVolume: Float {
        get { defaults.object(forKey: "alarm_volume") as? Float ?? 0.33 }
        set { defaults.set(newValue, forKey: "alarm_volume") }
    }

    var isWaterReminderEnabled: Bool {
        get { defaults.object(forKey: "is_water_reminder_enabled") as? Bool ?? false }
        set { defaults.set(newValue, forKey: "is_water_reminder_enabled") }
    }

    var waterReminderInterval: Int {
        get { min(max(defaults.object(forKey: "water_reminder_interval") as? Int ?? 1, 1), 12) }
        set { defaults.set(min(max(newValue, 1), 12), forKey: "water_reminder_interval") }
    }

    var lastWaterReminderAnchor: Double {
        get { defaults.double(forKey: "water_reminder_anchor") }
        set { defaults.set(newValue, forKey: "water_reminder_anchor") }
    }

    var lastWaterRewardTime: Double {
        get { defaults.double(forKey: "last_water_reward_time") }
        set { defaults.set(newValue, forKey: "last_water_reward_time") }
    }

    var isAutoDndEnabled: Bool {
        get { defaults.object(forKey: "is_auto_dnd_enabled") as? Bool ?? true }
        set { defaults.set(newValue, forKey: "is_auto_dnd_enabled") }
    }

    var isRainEnabled: Bool {
        get { defaults.object(forKey: "is_rain_enabled") as? Bool ?? false }
        set { defaults.set(newValue, forKey: "is_rain_enabled") }
    }

    var isFireplaceEnabled: Bool {
        get { defaults.object(forKey: "is_fireplace_enabled") as? Bool ?? false }
        set { defaults.set(newValue, forKey: "is_fireplace_enabled") }
    }

    var adhdMinimalistMode: Bool {
        get { defaults.object(forKey: "adhd_minimalist_mode") as? Bool ?? false }
        set { defaults.set(newValue, forKey: "adhd_minimalist_mode") }
    }

    var adhdIntervalChime: Int {
        get { defaults.integer(forKey: "adhd_interval_chime") }
        set { defaults.set(newValue, forKey: "adhd_interval_chime") }
    }

    var dailyWaterCount: Int {
        get { defaults.integer(forKey: "daily_water_count") }
        set { defaults.set(newValue, forKey: "daily_water_count") }
    }

    var lastWaterDate: String {
        get { defaults.string(forKey: "last_water_date") ?? "" }
        set { defaults.set(newValue, forKey: "last_water_date") }
    }

    // MARK: - Timer State

    var timerTargetEnd: Double {
        get { defaults.double(forKey: "TIMER_TARGET_END") }
        set { defaults.set(newValue, forKey: "TIMER_TARGET_END") }
    }

    var timerIsPomodoro: Bool {
        get { defaults.bool(forKey: "TIMER_IS_POMODORO") }
        set { defaults.set(newValue, forKey: "TIMER_IS_POMODORO") }
    }

    // MARK: - Office State

    var hiredWorkerIds: [String] {
        get { defaults.stringArray(forKey: "hired_worker_ids") ?? [] }
        set { defaults.set(newValue, forKey: "hired_worker_ids") }
    }

    var ownedUpgradeIds: [String] {
        get { defaults.stringArray(forKey: "owned_upgrade_ids") ?? [] }
        set { defaults.set(newValue, forKey: "owned_upgrade_ids") }
    }

    var lastRewardDate: String {
        get { defaults.string(forKey: "last_reward_date") ?? "" }
        set { defaults.set(newValue, forKey: "last_reward_date") }
    }

    var brainDumpNotes: [String] {
        get { defaults.stringArray(forKey: "brain_dump_notes") ?? [] }
        set { defaults.set(newValue, forKey: "brain_dump_notes") }
    }

    var dailyFocusDone: Bool {
        get { defaults.bool(forKey: "DAILY_FOCUS_DONE") }
        set { defaults.set(newValue, forKey: "DAILY_FOCUS_DONE") }
    }

    var lastQuestDate: String {
        get { defaults.string(forKey: "LAST_QUEST_DATE") ?? "" }
        set { defaults.set(newValue, forKey: "LAST_QUEST_DATE") }
    }

    // MARK: - Chat Persistence

    func loadChatMessages(with email: String) -> [ChatMessage] {
        let key = "chat_\(email)"
        guard let data = defaults.data(forKey: key),
              let messages = try? JSONDecoder().decode([ChatMessage].self, from: data) else {
            return []
        }
        return messages
    }

    func saveChatMessage(_ message: ChatMessage, with email: String) {
        let key = "chat_\(email)"
        var messages = loadChatMessages(with: email)
        messages.append(message)
        if messages.count > 100 {
            messages.removeFirst(messages.count - 100)
        }
        if let data = try? JSONEncoder().encode(messages) {
            defaults.set(data, forKey: key)
        }
    }

    // MARK: - Save

    func save() {
        do {
            try context.save()
        } catch {
            print("DataManager save error: \(error)")
        }
    }

    // MARK: - Gamification

    func addXP(_ amount: Int) {
        var profile = userProfile
        profile.xp += amount
        let newLevel = (profile.xp / 100) + 1
        if newLevel > profile.level {
            profile.level = newLevel
        }
        userProfile = profile
    }

    func addCoins(_ amount: Int) {
        var profile = userProfile
        profile.coins += amount
        profile.lifetimeCoins += amount
        userProfile = profile
    }

    func spendCoins(_ amount: Int) -> Bool {
        var profile = userProfile
        if profile.coins >= amount {
            profile.coins -= amount
            userProfile = profile
            return true
        }
        return false
    }

    func addFocusMinutes(_ minutes: Int) {
        var profile = userProfile
        profile.dailyFocusMinutes += minutes
        profile.plantGrowthXp += minutes
        let newPlantLevel = profile.plantGrowthXp / 100
        if newPlantLevel > profile.plantLevel {
            profile.plantLevel = newPlantLevel
        }
        userProfile = profile

        updateFocusHistory(
            date: FocusHistory.todayDateString(),
            focusMinutes: minutes,
            taskCompleted: false,
            sessionCompleted: true,
            sessionInterrupted: false
        )
    }
}
