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
        guard defaults.object(forKey: "is_water_reminder_enabled") as? Bool ?? true else { return }

        let content = UNMutableNotificationContent()
        content.title = "Su İçme Zamanı"
        content.body = "Sağlığınız için bir bardak su için!"
        content.sound = .default
        content.categoryIdentifier = "WATER_REMINDER"

        let trigger = UNTimeIntervalNotificationTrigger(
            timeInterval: TimeInterval(intervalHours * 3600),
            repeats: true
        )

        let request = UNNotificationRequest(
            identifier: "water_reminder",
            content: content,
            trigger: trigger
        )

        center.add(request)
    }

    func cancelWaterReminder() {
        center.removePendingNotificationRequests(withIdentifiers: ["water_reminder"])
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
