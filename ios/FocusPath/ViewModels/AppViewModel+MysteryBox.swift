import Foundation

private let mysteryBoxLastOpenDayKey = "mystery_box_last_open_day"

extension AppViewModel {
    var canOpenMysteryBoxToday: Bool {
        UserDefaults.standard.string(forKey: mysteryBoxLastOpenDayKey) != FocusHistory.todayDateString()
    }

    func markMysteryBoxOpened() {
        UserDefaults.standard.set(FocusHistory.todayDateString(), forKey: mysteryBoxLastOpenDayKey)
        objectWillChange.send()
        scheduleMysteryBoxReminderIfNeeded()
    }

    func scheduleMysteryBoxReminderIfNeeded() {
        let calendar = Calendar.current
        let now = Date()
        var target = calendar.date(bySettingHour: 10, minute: 0, second: 0, of: now) ?? now
        if !canOpenMysteryBoxToday || now >= target {
            target = calendar.date(byAdding: .day, value: 1, to: target) ?? target
        }
        notificationService.scheduleMysteryBoxReminder(at: target)
    }
}
