import SwiftUI

struct MysteryBoxView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var isOpening = false
    @State private var isOpened = false
    @State private var reward = ""
    @State private var rewardIcon = ""
    @State private var rewardColor: Color = .terminalGreen
    @State private var rotation: Double = 0
    @State private var now = Date()

    private let countdownTimer = Timer.publish(every: 1, on: .main, in: .common).autoconnect()

    private var canOpen: Bool { appVM.canOpenMysteryBoxToday }

    private var timeUntilMidnight: String {
        let calendar = Calendar.current
        let startOfTomorrow = calendar.startOfDay(for: calendar.date(byAdding: .day, value: 1, to: now) ?? now)
        let remaining = max(0, Int(startOfTomorrow.timeIntervalSince(now)))
        return String(format: "%02d:%02d:%02d", remaining / 3600, (remaining % 3600) / 60, remaining % 60)
    }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 30) {
                    Spacer()

                    ZStack {
                        Circle()
                            .fill(Color.terminalGreen.opacity(0.08))
                            .frame(width: 160, height: 160)

                        if isOpening {
                            Image(systemName: "gift.fill")
                                .font(.system(size: 64))
                                .foregroundColor(.terminalGreen)
                                .rotationEffect(.degrees(rotation))
                                .animation(.linear(duration: 0.5).repeatForever(autoreverses: false), value: rotation)
                        } else if isOpened {
                            Image(systemName: rewardIcon)
                                .font(.system(size: 64))
                                .foregroundColor(rewardColor)
                                .transition(.scale.combined(with: .opacity))
                        } else {
                            Image(systemName: "gift.fill")
                                .font(.system(size: 64))
                                .foregroundColor(canOpen ? .terminalGreen : .dimText)
                                .opacity(canOpen ? 1 : 0.4)
                        }
                    }

                    if isOpened {
                        VStack(spacing: 8) {
                            Text(L.tt("Tebrikler!", "Congratulations!"))
                                .font(.system(size: 20, weight: .bold))
                                .foregroundColor(.white)
                            Text(reward)
                                .font(.system(size: 16))
                                .foregroundColor(rewardColor)
                                .multilineTextAlignment(.center)
                        }
                        .transition(.opacity)
                    } else if isOpening {
                        Text(L.tt("Açılıyor...", "Opening..."))
                            .font(.system(size: 16))
                            .foregroundColor(.dimText)
                    } else if canOpen {
                        VStack(spacing: 8) {
                            Text(L.tt("Gizemli Kutu", "Mystery Box"))
                                .font(.system(size: 22, weight: .bold))
                                .foregroundColor(.white)
                            Text(L.tt("Her gün 1 ücretsiz gizemli kutu! Rastgele ödül kazan.", "1 free mystery box every day! Win a random reward."))
                                .font(.system(size: 13))
                                .foregroundColor(.dimText)
                                .multilineTextAlignment(.center)
                        }
                    } else {
                        nextBoxInfo
                    }

                    Spacer()

                    if canOpen && !isOpened && !isOpening {
                        Button {
                            openBox()
                        } label: {
                            Text(L.tt("Kutuyu Aç", "Open Box"))
                                .font(.system(size: 18, weight: .bold))
                                .foregroundColor(.black)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 18)
                                .background(Color.terminalGreen)
                                .cornerRadius(16)
                        }
                        .padding(.horizontal, 30)
                    } else if isOpened {
                        nextBoxInfo
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 14)
                            .background(Color.dimText.opacity(0.1))
                            .cornerRadius(14)
                            .padding(.horizontal, 30)
                    }

                    Spacer().frame(height: 30)
                }
                .animation(.spring(), value: isOpened)
            }
            .navigationTitle(L.tt("Gizemli Kutu", "Mystery Box"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.tt("Kapat", "Close")) { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
            .onReceive(countdownTimer) { now = $0 }
        }
    }

    private var nextBoxInfo: some View {
        VStack(spacing: 6) {
            Text(L.tt("Yeni kutu yarın açılacak", "Next box unlocks tomorrow"))
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.dimText)
            Text(L.f("Kalan süre: %@", "Time left: %@", timeUntilMidnight))
                .font(.system(size: 13))
                .foregroundColor(.dimText)
        }
    }

    private func openBox() {
        guard appVM.canOpenMysteryBoxToday else { return }

        appVM.markMysteryBoxOpened()
        isOpening = true
        rotation = 360

        DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
            isOpening = false
            isOpened = true
            rotation = 0

            let rewards: [(text: String, icon: String, color: Color, coins: Int, xp: Int)] = [
                (L.tt("10 XP kazandın!", "You earned 10 XP!"), "star.fill", .accentYellow, 0, 10),
                (L.tt("25 jeton kazandın!", "You earned 25 tokens!"), "dollarsign.circle.fill", .terminalGreen, 25, 0),
                (L.tt("50 XP kazandın!", "You earned 50 XP!"), "bolt.fill", .accentCyan, 0, 50),
                (L.tt("100 jeton kazandın!", "You earned 100 tokens!"), "trophy.fill", .accentYellow, 100, 0),
                (L.tt("5 XP kazandın!", "You earned 5 XP!"), "sparkles", .terminalGreen, 0, 5),
                (L.tt("Şanslı gün! 200 jeton!", "Lucky day! 200 tokens!"), "crown.fill", .accentRed, 200, 0)
            ]

            let rewardPick = rewards.randomElement()!
            reward = rewardPick.text
            rewardIcon = rewardPick.icon
            rewardColor = rewardPick.color

            if rewardPick.coins > 0 {
                appVM.addCoins(rewardPick.coins)
            } else {
                appVM.addXP(rewardPick.xp)
            }

            appVM.notificationService.notificationHaptic()
        }
    }
}

struct DecisionSpinnerView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    private let segmentCount = 8
    private let segmentAngle = 360.0 / 8
    private let wheelSize: CGFloat = 240
    private let segmentTitles = ["ŞİMDİ YAP", "ERTELE", "5 DK MOLA", "ODAKLAN", "DERİN ÇALIŞ", "HIZLI BİTİR", "PAS GEÇ", "BAŞLA"]
    private let segmentColors: [Color] = [
        Color(red: 0.914, green: 0.118, blue: 0.388),
        Color(red: 0.612, green: 0.153, blue: 0.690),
        Color(red: 0.404, green: 0.227, blue: 0.718),
        Color(red: 0.247, green: 0.318, blue: 0.710),
        Color(red: 0.129, green: 0.588, blue: 0.953),
        Color(red: 0.012, green: 0.663, blue: 0.957),
        Color(red: 0.0, green: 0.737, blue: 0.831),
        Color(red: 0.0, green: 0.588, blue: 0.533)
    ]

    @State private var rotation: Double = 0
    @State private var isSpinning = false
    @State private var resultAction: String?
    @State private var resultTask: TaskItem?

    private var pendingTasks: [TaskItem] { appVM.pendingTasks }

    private var canSpin: Bool { !isSpinning && !pendingTasks.isEmpty }

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            VStack(spacing: 10) {
                Spacer(minLength: 4)

                VStack(spacing: 3) {
                    Text("Karar Çarkı")
                        .font(.system(size: 22, weight: .heavy))
                        .foregroundColor(.accentYellow)
                    Text("Kaderin bir sonraki görevini seçmesine izin ver!")
                        .font(.system(size: 12))
                        .foregroundColor(.dimText)
                        .multilineTextAlignment(.center)
                }

                wheelGroup

                infoArea
                    .frame(height: 100)

                spinButton

                startButton

                Spacer(minLength: 4)
            }
            .padding(.top, 10)
            .padding(.horizontal, 16)
            .padding(.bottom, 20)
        }
        .presentationDetents([.large])
        .presentationBackground(Color.darkBackground)
        .interactiveDismissDisabled(isSpinning)
    }

    private var wheelGroup: some View {
        ZStack {
            Circle()
                .fill(RadialGradient(colors: [Color.terminalGreen.opacity(0.12), .clear], center: .center, startRadius: 30, endRadius: 140))
                .frame(width: wheelSize + 30, height: wheelSize + 30)
                .blur(radius: 2)

            ZStack {
                wheelCanvas
            }
            .frame(width: wheelSize, height: wheelSize)
            .rotationEffect(.degrees(rotation))
            .shadow(color: .black.opacity(0.45), radius: 10, y: 5)

            Circle()
                .stroke(Color.white.opacity(0.22), lineWidth: 3)
                .frame(width: wheelSize - 2, height: wheelSize - 2)

            Circle()
                .fill(Color.white)
                .frame(width: 12, height: 12)
                .overlay(Circle().stroke(Color.black, lineWidth: 2))

            Image(systemName: "arrowtriangle.down.fill")
                .font(.system(size: 32))
                .foregroundColor(.accentYellow)
                .shadow(color: .black.opacity(0.5), radius: 3, y: 2)
                .offset(y: -wheelSize / 2 + 4)
        }
        .frame(width: wheelSize, height: wheelSize)
    }

    private var wheelCanvas: some View {
        Canvas { context, size in
            let center = CGPoint(x: size.width / 2, y: size.height / 2)
            let radius = Double(size.width / 2)
            for i in 0..<segmentCount {
                let start = Double(i) * segmentAngle
                let end = start + segmentAngle
                let midAngle = start + segmentAngle / 2

                var path = Path()
                path.move(to: center)
                path.addLine(to: point(angle: start, radius: radius, center: center))
                let steps = 30
                for step in 1...steps {
                    path.addLine(to: point(angle: start + (end - start) * Double(step) / Double(steps), radius: radius, center: center))
                }
                path.closeSubpath()
                context.fill(path, with: .color(segmentColors[i]))
                context.stroke(path, with: .color(Color.black.opacity(0.35)), lineWidth: 1.2)

                let textPos = point(angle: midAngle, radius: radius * 0.62, center: center)
                var textAngle = midAngle + 90
                let normalized = textAngle.truncatingRemainder(dividingBy: 360)
                if normalized > 90 && normalized < 270 {
                    textAngle += 180
                }

                context.drawLayer { ctx in
                    ctx.translateBy(x: textPos.x, y: textPos.y)
                    ctx.rotate(by: .degrees(textAngle))
                    let resolvedText = ctx.resolve(
                        Text(segmentTitles[i])
                            .font(.system(size: 9, weight: .heavy))
                            .foregroundColor(.white)
                    )
                    ctx.draw(resolvedText, at: CGPoint(x: 0, y: 0))
                }
            }
        }
    }

    private var infoArea: some View {
        Group {
            if pendingTasks.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "dice.fill")
                        .font(.system(size: 30))
                        .foregroundColor(.accentYellow.opacity(0.6))
                    Text("Çevirmek için önce bir görev ekle.")
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundColor(.dimText)
                        .multilineTextAlignment(.center)
                }
            } else if let action = resultAction, let task = resultTask {
                VStack(spacing: 4) {
                    Text(action)
                        .font(.system(size: 20, weight: .black))
                        .foregroundColor(.accentYellow)
                    Text("GÖREV:")
                        .font(.system(size: 11, weight: .medium))
                        .foregroundColor(.dimText)
                    Text(task.title)
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(.white)
                        .multilineTextAlignment(.center)
                        .lineLimit(1)
                        .minimumScaleFactor(0.7)
                }
                .padding(.vertical, 12)
                .padding(.horizontal, 14)
                .frame(maxWidth: .infinity)
                .background(
                    RoundedRectangle(cornerRadius: 12)
                        .fill(Color.terminalGreen.opacity(0.10))
                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.terminalGreen, lineWidth: 2))
                )
                .transition(.scale(scale: 0.92).combined(with: .opacity))
            }
        }
    }

    private var spinButton: some View {
        Button {
            spin()
        } label: {
            Text(isSpinning ? "DÖNÜYOR..." : (resultAction == nil ? "ÇEVİR" : "TEKRAR ÇEVİR"))
                .font(.system(size: 16, weight: .heavy))
                .foregroundColor(.black)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 13)
                .background(canSpin ? Color.terminalGreen : Color.dimText)
                .cornerRadius(14)
        }
        .disabled(!canSpin)
    }

    private var startButton: some View {
        Button {
            dismiss()
        } label: {
            Text("HADİ BAŞLAYALIM!")
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(isSpinning ? .dimText : .terminalGreen)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 11)
                .background(isSpinning ? Color.cardBackground : Color.terminalGreen.opacity(0.12))
                .cornerRadius(14)
        }
        .disabled(isSpinning)
    }

    private func point(angle: Double, radius: Double, center: CGPoint) -> CGPoint {
        let rad = angle * .pi / 180
        return CGPoint(x: center.x + CGFloat(cos(rad) * radius), y: center.y + CGFloat(sin(rad) * radius))
    }

    private func textPosition(for index: Int) -> CGPoint {
        let center = CGPoint(x: wheelSize / 2, y: wheelSize / 2)
        return point(angle: Double(index) * segmentAngle + segmentAngle / 2, radius: Double(wheelSize) * 0.35, center: center)
    }

    private func textRotation(for index: Int) -> Double {
        var angle = Double(index) * segmentAngle + segmentAngle / 2 + 90
        let normalized = angle.truncatingRemainder(dividingBy: 360)
        if normalized > 90 && normalized < 270 {
            angle += 180
        }
        return angle
    }

    private func spin() {
        guard canSpin else { return }
        isSpinning = true
        resultAction = nil
        resultTask = nil

        let targetIndex = Int.random(in: 0..<segmentCount)
        let targetTask = pendingTasks.randomElement()
        let segmentMiddle = Double(targetIndex) * segmentAngle + segmentAngle / 2
        var delta = (270.0 - segmentMiddle - rotation).truncatingRemainder(dividingBy: 360.0)
        if delta < 0 {
            delta += 360
        }
        let target = rotation + 1440 + delta

        withAnimation(.easeOut(duration: 3.0)) {
            rotation = target
        }

        Task { @MainActor in
            for _ in 0..<40 {
                try? await Task.sleep(for: .milliseconds(75))
                guard isSpinning else { return }
                appVM.notificationService.haptic(.light)
            }
        }

        DispatchQueue.main.asyncAfter(deadline: .now() + 3.0) {
            guard isSpinning else { return }
            withAnimation(.spring(response: 0.4, dampingFraction: 0.85)) {
                isSpinning = false
                resultAction = segmentTitles[targetIndex]
                resultTask = targetTask
            }
            appVM.notificationService.notificationHaptic()
        }
    }
}

struct DailyBriefingView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var briefing = ""
    @State private var isLoading = false

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 16) {
                        headerCard
                        statsCard
                        briefingCard
                        Spacer().frame(height: 30)
                    }
                    .padding()
                }
            }
            .navigationTitle("Günlük Brifing")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Kapat") { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
            .onAppear { generateBriefing() }
        }
    }

    private var headerCard: some View {
        VStack(spacing: 12) {
            Image(systemName: "sun.max.fill")
                .font(.system(size: 36))
                .foregroundColor(.accentYellow)
            Text("Bugünün Brifingi")
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(.white)
            Text(Date().formatted(date: .long, time: .omitted))
                .font(.system(size: 13))
                .foregroundColor(.dimText)
        }
        .frame(maxWidth: .infinity)
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var statsCard: some View {
        LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
            statItem(icon: "checkmark.circle.fill", value: "\(appVM.pendingTasks.count)", label: "Bekleyen", color: .accentYellow)
            statItem(icon: "checkmark.seal.fill", value: "\(appVM.completedTasks.count)", label: "Tamamlanan", color: .terminalGreen)
            statItem(icon: "clock.fill", value: "\(appVM.userProfile.dailyFocusMinutes)d", label: "Odak", color: .accentBlue)
            statItem(icon: "flame.fill", value: "\(appVM.userProfile.loginStreak)", label: "Seri", color: .accentRed)
        }
    }

    private func statItem(icon: String, value: String, label: String, color: Color) -> some View {
        HStack(spacing: 10) {
            Image(systemName: icon)
                .font(.system(size: 20))
                .foregroundColor(color)
            VStack(alignment: .leading) {
                Text(value)
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(.white)
                Text(label)
                    .font(.system(size: 10))
                    .foregroundColor(.dimText)
            }
            Spacer()
        }
        .padding(12)
        .background(Color.surfaceColor)
        .cornerRadius(10)
    }

    private var briefingCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            if isLoading {
                HStack {
                    ProgressView().tint(.terminalGreen)
                    Text("AI brifing hazırlıyor...")
                        .font(.system(size: 14))
                        .foregroundColor(.dimText)
                }
                .padding()
            } else if briefing.isEmpty {
                Text("Brifing hazır değil. Tekrar deneyin.")
                    .font(.system(size: 14))
                    .foregroundColor(.dimText)
                    .padding()
            } else {
                Text(briefing)
                    .font(.system(size: 14))
                    .foregroundColor(.white)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private func generateBriefing() {
        isLoading = true

        let taskTitles = appVM.pendingTasks.prefix(5).map { $0.title }.joined(separator: ", ")
        let focusMin = appVM.userProfile.dailyFocusMinutes
        let streak = appVM.userProfile.loginStreak

        appVM.geminiService.generateContentPublic("""
        Günlük brifing hazırla. Bugün \(appVM.pendingTasks.count) bekleyen görev var: \(taskTitles). Bugün \(focusMin) dk odak yapıldı. Giriş serisi: \(streak) gün. Kısa ve motive edici bir brifing yaz. Türkçe olsun.
        """) { result in
            isLoading = false
            switch result {
            case .success(let text):
                briefing = text
            case .failure:
                briefing = "Bugün \(appVM.pendingTasks.count) görev bekliyor. Odak serin \(streak) gün. Hadi başlayalım!"
            }
        }
    }
}
