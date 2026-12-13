import Foundation
import UIKit
import UserNotifications
import AVFoundation
import AudioToolbox

final class NotificationService: ObservableObject {
    static let shared = NotificationService()

    private let center = UNUserNotificationCenter.current()
    private let defaults = UserDefaults.standard

    private init() {}

    func requestPermission(completion: @escaping (Bool) -> Void) {
        center.requestAuthorization(options: [.alert, .badge, .sound]) { granted, _ in
            DispatchQueue.main.async {
                completion(granted)
            }
        }
    }

    // MARK: - Task Reminder

    func scheduleTaskReminder(title: String, body: String, date: Date) {
        guard defaults.object(forKey: "is_notification_enabled") as? Bool ?? true else { return }

        let content = UNMutableNotificationContent()
        content.title = title
        content.body = body
        content.sound = .default
        content.categoryIdentifier = "TASK_REMINDER"

        let triggerDate = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute], from: date)
        let trigger = UNCalendarNotificationTrigger(dateMatching: triggerDate, repeats: false)

        let request = UNNotificationRequest(
            identifier: "task_\(UUID().uuidString)",
            content: content,
            trigger: trigger
        )

        center.add(request)
    }

    // MARK: - Focus Timer Complete

    func scheduleTimerComplete(title: String, body: String, afterMinutes: Int) {
        let content = UNMutableNotificationContent()
        content.title = title
        content.body = body
        content.sound = .default
        content.categoryIdentifier = "FOCUS_COMPLETE"

        let trigger = UNTimeIntervalNotificationTrigger(timeInterval: TimeInterval(afterMinutes * 60), repeats: false)

        let request = UNNotificationRequest(
            identifier: "focus_timer_complete",
            content: content,
            trigger: trigger
        )

        center.add(request)
    }

    func cancelTimerNotification() {
        center.removePendingNotificationRequests(withIdentifiers: ["focus_timer_complete"])
    }

    // MARK: - Water Reminder

    func scheduleWaterReminder(intervalHours: Int) {
        guard defaults.object(forKey: "is_water_reminder_enabled") as? Bool ?? false else { return }

        let hours = min(max(intervalHours, 1), 12)

        let content = UNMutableNotificationContent()
        content.title = L.tt("Su İçme Zamanı 💧", "Time to Drink Water 💧")
        content.body = L.tt("Sağlığınız için bir bardak su için! Şimdi içersen +5 jeton kazanırsın.", "Drink a glass of water for your health! Drink now to earn +5 coins.")
        content.sound = .default
        content.categoryIdentifier = "WATER_REMINDER"

        let trigger = UNTimeIntervalNotificationTrigger(
            timeInterval: TimeInterval(hours * 3600),
            repeats: true
        )

        let request = UNNotificationRequest(
            identifier: "water_reminder",
            content: content,
            trigger: trigger
        )

        center.removePendingNotificationRequests(withIdentifiers: ["water_reminder"])
        center.add(request)
        defaults.set(Date().timeIntervalSince1970, forKey: "water_reminder_anchor")
    }

    func cancelWaterReminder() {
        center.removePendingNotificationRequests(withIdentifiers: ["water_reminder"])
        defaults.set(0, forKey: "water_reminder_anchor")
    }

    func lastWaterReminderFireDate(now: Date = Date()) -> Date? {
        guard defaults.object(forKey: "is_water_reminder_enabled") as? Bool ?? false else { return nil }

        let anchor = defaults.double(forKey: "water_reminder_anchor")
        let interval = min(max(defaults.object(forKey: "water_reminder_interval") as? Int ?? 1, 1), 12)
        guard anchor > 0, interval > 0 else { return nil }

        let intervalSeconds = Double(interval * 3600)
        let elapsed = now.timeIntervalSince1970 - anchor
        if elapsed < intervalSeconds { return nil }

        return Date(timeIntervalSince1970: anchor + floor(elapsed / intervalSeconds) * intervalSeconds)
    }

    func sendWaterTestNotification() {
        let content = UNMutableNotificationContent()
        content.title = L.tt("Su İçme Zamanı 💧", "Time to Drink Water 💧")
        content.body = L.tt("Sağlığınız için bir bardak su için! Şimdi içersen +5 jeton kazanırsın.", "Drink a glass of water for your health! Drink now to earn +5 coins.")
        content.sound = .default
        content.categoryIdentifier = "WATER_REMINDER"

        let trigger = UNTimeIntervalNotificationTrigger(timeInterval: 5, repeats: false)

        let request = UNNotificationRequest(
            identifier: "water_reminder_test",
            content: content,
            trigger: trigger
        )

        center.removePendingNotificationRequests(withIdentifiers: ["water_reminder_test"])
        center.add(request)
    }

    func waterReminderStatus(completion: @escaping (_ authorized: Bool, _ notDetermined: Bool, _ scheduled: Bool) -> Void) {
        center.getNotificationSettings { settings in
            let authorized = settings.authorizationStatus == .authorized
                || settings.authorizationStatus == .provisional
                || settings.authorizationStatus == .ephemeral
            let notDetermined = settings.authorizationStatus == .notDetermined
            self.center.getPendingNotificationRequests { requests in
                let scheduled = requests.contains { $0.identifier == "water_reminder" }
                DispatchQueue.main.async {
                    completion(authorized, notDetermined, scheduled)
                }
            }
        }
    }

    func ensureWaterReminderScheduled() {
        guard defaults.object(forKey: "is_water_reminder_enabled") as? Bool ?? false else { return }

        center.getPendingNotificationRequests { requests in
            let scheduled = requests.contains { $0.identifier == "water_reminder" }
            guard !scheduled else { return }
            let interval = min(max(self.defaults.object(forKey: "water_reminder_interval") as? Int ?? 1, 1), 12)
            self.scheduleWaterReminder(intervalHours: interval)
        }
    }

    // MARK: - Mystery Box Reminder

    func scheduleMysteryBoxReminder(at date: Date) {
        guard defaults.object(forKey: "is_notification_enabled") as? Bool ?? true else { return }

        let content = UNMutableNotificationContent()
        content.title = L.tt("🎁 Gizemli Kutu Hazır!", "🎁 Mystery Box Ready!")
        content.body = L.tt("Bugünkü ücretsiz gizemli kutun seni bekliyor. Aç ve ödülünü kap!", "Your free mystery box for today is waiting. Open it and grab your reward!")
        content.sound = .default
        content.categoryIdentifier = "MYSTERY_BOX"

        let triggerDate = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute], from: date)
        let trigger = UNCalendarNotificationTrigger(dateMatching: triggerDate, repeats: false)

        let request = UNNotificationRequest(
            identifier: "mystery_box_reminder",
            content: content,
            trigger: trigger
        )

        center.removePendingNotificationRequests(withIdentifiers: ["mystery_box_reminder"])
        center.add(request)
    }

    func cancelMysteryBoxReminder() {
        center.removePendingNotificationRequests(withIdentifiers: ["mystery_box_reminder"])
    }

    // MARK: - Haptic Feedback

    func haptic(_ style: UIImpactFeedbackGenerator.FeedbackStyle = .light) {
        guard defaults.object(forKey: "is_haptic_enabled") as? Bool ?? true else { return }
        let generator = UIImpactFeedbackGenerator(style: style)
        generator.impactOccurred()
    }

    func notificationHaptic() {
        guard defaults.object(forKey: "is_haptic_enabled") as? Bool ?? true else { return }
        UINotificationFeedbackGenerator().notificationOccurred(.success)
    }

    // MARK: - Timer Sound

    func playTimerCompleteSound() {
        guard let url = URL(string: "file:///System/Library/Audio/UISounds/Alarms/alarm.caf") else { return }
        do {
            let player = try AVAudioPlayer(contentsOf: url)
            player.volume = defaults.object(forKey: "alarm_volume") as? Float ?? 0.33
            player.numberOfLoops = 3
            player.play()
        } catch {
            AudioServicesPlaySystemSound(SystemSoundID(1304))
        }
    }
}
