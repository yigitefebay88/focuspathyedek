import SwiftUI
import UIKit
import Combine

struct WaterView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var toastMessage = ""
    @State private var interval: Double = 1
    @State private var permissionAuthorized = false
    @State private var permissionNotDetermined = false
    @State private var reminderScheduled = false
    @State private var confettiToken = 0
    @State private var tick = 0

    private let goal = 8
    private let ticker = Timer.publish(every: 30, on: .main, in: .common).autoconnect()

    private var progress: Double {
        min(max(Double(appVM.waterCount) / Double(goal), 0), 1)
    }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 24) {
                        WaterWaveOrb(
                            count: appVM.waterCount,
                            goal: goal,
                            progress: progress,
                            isActive: appVM.selectedTabIndex == 5
                        )

                        drinkButton

                        reminderCard

                        Text(L.tt("Su içmek odaklanmayı artırır ve yorgunluğu azaltır.", "Drinking water improves focus and reduces fatigue."))
                            .font(.system(size: 13))
                            .foregroundColor(.dimText)
                            .multilineTextAlignment(.center)
                            .padding(.top, 8)
                    }
                    .padding(16)
                }
            }
            .overlay(alignment: .bottom) {
                if !toastMessage.isEmpty {
                    Text(toastMessage)
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundColor(.black)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 10)
                        .background(Color.terminalGreen)
                        .cornerRadius(12)
                        .padding(.bottom, 90)
                        .transition(.opacity)
                }
            }
            .animation(.easeInOut(duration: 0.2), value: toastMessage)
            .overlay {
                if appVM.showWaterConfetti {
                    ConfettiView()
                        .id(confettiToken)
                        .ignoresSafeArea()
                }
            }
            .navigationTitle("")
            .navigationBarTitleDisplayMode(.inline)
        }
        .onAppear {
            interval = Double(appVM.dataManager.waterReminderInterval)
            refreshStatus()
        }
        .onReceive(ticker) { _ in
            tick += 1
        }
        .onReceive(NotificationCenter.default.publisher(for: UIApplication.willEnterForegroundNotification)) { _ in
            refreshStatus()
        }
    }

    private var drinkButton: some View {
        Button {
            handleDrink()
        } label: {
            HStack(spacing: 8) {
                Image(systemName: "cup.and.saucer.fill")
                Text(L.tt("SU İÇTİM", "I DRANK WATER") + (appVM.isWaterRewardAvailable ? " (+5 Coin)" : ""))
            }
            .font(.system(size: 20, weight: .heavy))
            .foregroundColor(.white)
            .frame(maxWidth: .infinity)
            .frame(height: 64)
            .background(Color(red: 0.008, green: 0.533, blue: 0.82))
            .cornerRadius(16)
        }
        .buttonStyle(.plain)
    }

    private var reminderCard: some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack(spacing: 8) {
                Image(systemName: "bell.fill")
                    .foregroundColor(.terminalGreen)
                Text(L.tt("Hatırlatıcı Ayarları", "Reminder Settings"))
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(.white)
            }

            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(L.tt("Aktif", "Active"))
                        .font(.system(size: 14))
                        .foregroundColor(.white)
                    Text(L.tt("Su içmemi hatırlat", "Remind me to drink water"))
                        .font(.system(size: 11))
                        .foregroundColor(.dimText)
                }
                Spacer()
                Toggle("", isOn: Binding(
                    get: { appVM.dataManager.isWaterReminderEnabled },
                    set: {
                        appVM.setWaterReminder(enabled: $0, intervalHours: Int(interval)) { refreshStatus() }
                    }
                ))
                .labelsHidden()
                .tint(.terminalGreen)
            }

            if appVM.dataManager.isWaterReminderEnabled {
                VStack(alignment: .leading, spacing: 4) {
                    Text(L.tt("Aralık: ", "Interval: ") + "\(Int(interval)) " + L.tt("saat", "hours"))
                        .font(.system(size: 13))
                        .foregroundColor(.white)

                    Slider(value: $interval, in: 1...12, step: 1) { editing in
                        if !editing {
                            appVM.setWaterReminder(enabled: true, intervalHours: Int(interval)) { refreshStatus() }
                        }
                    }
                    .tint(.terminalGreen)
                }

                diagnostics
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.surfaceColor)
        .cornerRadius(16)
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(Color.terminalGreen.opacity(0.2), lineWidth: 1)
        )
    }

    private var diagnostics: some View {
        VStack(alignment: .leading, spacing: 10) {
            Divider()
                .background(Color.terminalGreen.opacity(0.15))
                .padding(.top, 4)

            Text(L.tt("Hatırlatıcı durumu", "Reminder status"))
                .font(.system(size: 11, weight: .medium))
                .foregroundColor(.terminalGreen)

            statusLine(permissionAuthorized, L.tt("Bildirim izni", "Notification permission"))
            statusLine(reminderScheduled, L.tt("Hatırlatıcı planlandı", "Reminder scheduled"))

            Button {
                if permissionNotDetermined {
                    NotificationService.shared.requestPermission { _ in refreshStatus() }
                } else if let url = URL(string: UIApplication.openNotificationSettingsURLString) {
                    UIApplication.shared.open(url)
                }
            } label: {
                Text(L.tt("Bildirim izni", "Notifications"))
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundColor(.terminalGreen)
                    .padding(.horizontal, 14)
                    .padding(.vertical, 8)
                    .overlay(
                        RoundedRectangle(cornerRadius: 10)
                            .stroke(Color.terminalGreen.opacity(0.5), lineWidth: 1)
                    )
            }
            .buttonStyle(.plain)

            Button {
                NotificationService.shared.sendWaterTestNotification()
                showToast(L.tt("Test bildirimi 5 saniye içinde gelecek. Görmek için uygulamayı arka plana al.", "Test notification arrives in 5 seconds. Send the app to the background to see it."))
            } label: {
                Text(L.tt("Şimdi test et", "Test now"))
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12)
                    .background(Color.terminalGreen)
                    .cornerRadius(12)
            }
            .buttonStyle(.plain)
        }
    }

    private func statusLine(_ ok: Bool, _ text: String) -> some View {
        HStack(spacing: 6) {
            Text(ok ? "✅" : "⚠️")
                .font(.system(size: 12))
            Text(text)
                .font(.system(size: 11))
                .foregroundColor(ok ? .dimText : Color(red: 1.0, green: 0.757, blue: 0.027))
        }
        .padding(.vertical, 2)
    }

    private func handleDrink() {
        switch appVM.drinkWater() {
        case .goalReached:
            showToast(L.tt("Günlük hedefine zaten ulaştın! (8/8) 💧", "You've already reached your daily goal! (8/8) 💧"))
        case .rewarded:
            confettiToken += 1
            showToast(L.tt("Harika! +5 jeton, +5 XP 💧", "Great! +5 coins, +5 XP 💧"))
        case .noReminder:
            showToast(L.tt("Su içtin! 💧 (Hatırlatıcı bekleyerek coin kazanabilirsin)", "Water logged! 💧 (Wait for the reminder to earn coins)"))
        case .windowExpired:
            showToast(L.tt("Hatırlatıcı süresi dolmuş! 💧", "Reminder window expired! 💧"))
        }
    }

    private func refreshStatus() {
        NotificationService.shared.waterReminderStatus { authorized, notDetermined, scheduled in
            permissionAuthorized = authorized
            permissionNotDetermined = notDetermined
            reminderScheduled = scheduled
        }
    }

    private func showToast(_ message: String) {
        toastMessage = message
        Task { @MainActor in
            try? await Task.sleep(for: .seconds(2))
            if toastMessage == message { toastMessage = "" }
        }
    }
}

private struct WaterWaveOrb: View {
    let count: Int
    let goal: Int
    let progress: Double
    let isActive: Bool

    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    private let orbBlue = Color(red: 0.008, green: 0.533, blue: 0.82)
    private let orbLightBlue = Color(red: 0.506, green: 0.831, blue: 0.980)

    private var isSubmerged: Bool { progress >= 0.48 }
    private var isPaused: Bool { reduceMotion || !isActive }

    var body: some View {
        ZStack {
            Circle()
                .fill(orbBlue.opacity(0.08))
                .frame(width: 204, height: 204)

            ZStack {
                Circle()
                    .fill(orbBlue.opacity(0.06))

                TimelineView(.animation(paused: isPaused)) { timeline in
                    let elapsed = timeline.date.timeIntervalSinceReferenceDate
                    WaterWaveCanvas(
                        progress: progress,
                        phase: isPaused ? 0 : 2 * Double.pi * elapsed.truncatingRemainder(dividingBy: 2.6) / 2.6,
                        bubbleCycle: isPaused ? 0 : elapsed.truncatingRemainder(dividingBy: 3.6) / 3.6,
                        reduceMotion: reduceMotion
                    )
                    .animation(reduceMotion ? nil : .spring(response: 0.6, dampingFraction: 0.72), value: progress)
                }

                VStack(spacing: 6) {
                    Image(systemName: "drop.fill")
                        .font(.system(size: 44))
                        .foregroundColor(isSubmerged ? .white : orbBlue)
                    Text("\(count) / \(goal)")
                        .font(.system(size: 28, weight: .bold))
                        .foregroundColor(isSubmerged ? .white : Color.white.opacity(0.92))
                    Text(L.tt("Bugünkü Bardak", "Cups Today"))
                        .font(.system(size: 12))
                        .foregroundColor(isSubmerged ? Color.white.opacity(0.85) : .dimText)
                }
                .animation(reduceMotion ? nil : .easeInOut(duration: 0.25), value: isSubmerged)
            }
            .frame(width: 192, height: 192)
            .clipShape(Circle())
            .overlay(
                Circle()
                    .strokeBorder(
                        LinearGradient(
                            colors: [orbLightBlue.opacity(0.55), orbBlue.opacity(0.35)],
                            startPoint: .top,
                            endPoint: .bottom
                        ),
                        lineWidth: 3
                    )
            )
        }
        .frame(width: 204, height: 204)
    }
}

private struct WaterWaveCanvas: View, Animatable {
    var progress: Double
    let phase: Double
    let bubbleCycle: Double
    let reduceMotion: Bool

    var animatableData: Double {
        get { progress }
        set { progress = newValue }
    }

    var body: some View {
        Canvas { context, size in
            let width = size.width
            let height = size.height

            if progress > 0.005 {
                let levelY = height * (1 - progress)
                let levelFactor = min(max(sin(progress * Double.pi), 0), 1)
                let baseAmplitude = reduceMotion ? height * 0.015 : height * 0.042
                let frontAmplitude = baseAmplitude * levelFactor
                let backAmplitude = frontAmplitude * 0.85

                let backPath = wavePath(
                    size: size,
                    levelY: levelY - frontAmplitude * 0.25,
                    amplitude: backAmplitude,
                    frequency: 1.35,
                    phase: -phase + 1.4,
                    closeToBottom: true
                )
                context.fill(backPath, with: .color(Color(red: 0.506, green: 0.831, blue: 0.980).opacity(0.45)))

                let frontPath = wavePath(
                    size: size,
                    levelY: levelY,
                    amplitude: frontAmplitude,
                    frequency: 1.6,
                    phase: phase,
                    closeToBottom: true
                )
                context.fill(
                    frontPath,
                    with: .linearGradient(
                        Gradient(colors: [
                            Color(red: 0.310, green: 0.765, blue: 0.969),
                            Color(red: 0.008, green: 0.533, blue: 0.82),
                            Color(red: 0.004, green: 0.341, blue: 0.608)
                        ]),
                        startPoint: CGPoint(x: 0, y: min(max(levelY - frontAmplitude, 0), height)),
                        endPoint: CGPoint(x: 0, y: height)
                    )
                )

                let crestPath = wavePath(
                    size: size,
                    levelY: levelY,
                    amplitude: frontAmplitude,
                    frequency: 1.6,
                    phase: phase,
                    closeToBottom: false
                )
                context.stroke(crestPath, with: .color(.white.opacity(0.38)), style: StrokeStyle(lineWidth: 2, lineCap: .round))

                if !reduceMotion && progress > 0.10 {
                    var bubbleContext = context
                    bubbleContext.clip(to: frontPath)
                    let bubbles: [(CGFloat, Double, CGFloat)] = [
                        (0.24, 0.0, 3.2),
                        (0.45, 0.35, 2.2),
                        (0.66, 0.62, 3.8),
                        (0.78, 0.18, 2.5)
                    ]
                    for (xFraction, offset, radius) in bubbles {
                        let t = (bubbleCycle + offset).truncatingRemainder(dividingBy: 1)
                        let bx = width * xFraction + CGFloat(sin(t * 2 * Double.pi)) * 4
                        let by = height - CGFloat(t) * (height - levelY)
                        bubbleContext.fill(
                            Path(ellipseIn: CGRect(x: bx - radius, y: by - radius, width: radius * 2, height: radius * 2)),
                            with: .color(.white.opacity((1 - t) * 0.32))
                        )
                    }
                }
            }

            let inset = width * 0.08
            var arc = Path()
            arc.addArc(
                center: CGPoint(x: width / 2, y: height / 2),
                radius: (width - inset * 2) / 2,
                startAngle: .degrees(210),
                endAngle: .degrees(265),
                clockwise: false
            )
            context.stroke(arc, with: .color(.white.opacity(0.22)), style: StrokeStyle(lineWidth: 3, lineCap: .round))
        }
    }

    private func wavePath(
        size: CGSize,
        levelY: CGFloat,
        amplitude: CGFloat,
        frequency: CGFloat,
        phase: Double,
        closeToBottom: Bool
    ) -> Path {
        var path = Path()
        let step: CGFloat = 4
        let twoPiFrequency = 2 * CGFloat.pi * frequency

        func waveY(_ x: CGFloat) -> CGFloat {
            let ratio = min(max(x / size.width, 0), 1)
            return levelY + sin(twoPiFrequency * ratio + CGFloat(phase)) * amplitude
        }

        path.move(to: CGPoint(x: 0, y: waveY(0)))
        var x = step
        while x < size.width {
            path.addLine(to: CGPoint(x: x, y: waveY(x)))
            x += step
        }
        path.addLine(to: CGPoint(x: size.width, y: waveY(size.width)))

        if closeToBottom {
            path.addLine(to: CGPoint(x: size.width, y: size.height))
            path.addLine(to: CGPoint(x: 0, y: size.height))
            path.closeSubpath()
        }
        return path
    }
}
