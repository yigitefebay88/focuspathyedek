import SwiftUI

// MARK: - Shared Helpers

struct MoreGameTopBar: View {
    let title: String
    var timerText: String? = nil
    var timerUrgent: Bool = false
    let onFinish: () -> Void

    var body: some View {
        HStack {
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.terminalGreen)
                if let timerText {
                    Text(timerText)
                        .font(.system(size: 14, weight: .heavy))
                        .foregroundColor(timerUrgent ? .accentRed : .terminalGreen)
                }
            }
            Spacer()
            Button(L.tt("BİTİR", "FINISH")) { onFinish() }
                .font(.system(size: 11, weight: .bold))
                .foregroundColor(.accentRed)
        }
        .padding(.horizontal, 12)
    }
}

struct MoreGameIntroView: View {
    let icon: String
    let title: String
    let description: String
    let buttonTitle: String
    let onStart: () -> Void

    var body: some View {
        VStack(spacing: 16) {
            Image(systemName: icon)
                .font(.system(size: 48))
                .foregroundColor(.terminalGreen)
            Text(title)
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(.white)
            Text(description)
                .font(.system(size: 14))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
            Button {
                onStart()
            } label: {
                Text(buttonTitle)
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Color.terminalGreen)
                    .cornerRadius(14)
            }
            .padding(.horizontal, 32)
        }
        .padding()
    }
}

enum MoreGameOutcome {
    case automatic, win, lose, draw
}

struct MoreGameResultView: View {
    let score: Int
    let gameTitle: String
    let reward: Int
    var outcome: MoreGameOutcome = .automatic
    var onRetry: (() -> Void)? = nil
    let onClaim: () -> Void
    @EnvironmentObject var appVM: AppViewModel

    private var resolvedOutcome: MoreGameOutcome {
        if outcome != .automatic { return outcome }
        return score > 0 ? .win : .lose
    }

    private var feedbackText: String {
        switch resolvedOutcome {
        case .draw:
            return L.tt("Berabere kaldın, tekrar dene. 🤝", "It is a draw, try again. 🤝")
        case .win:
            return score >= 80 ? L.tt("Çok başarılısın! 🏆", "You are very successful! 🏆") : L.tt("Daha iyi olabilirsin. ✨", "You can do better. ✨")
        default:
            return score >= 40 ? L.tt("Daha iyi olabilirsin. ✨", "You can do better. ✨") : L.tt("Maalesef, yetersizsin. ✍️", "Unfortunately, that is not enough. ✍️")
        }
    }

    var body: some View {
        VStack(spacing: 14) {
            switch resolvedOutcome {
            case .win:
                Image(systemName: "trophy.fill")
                    .font(.system(size: 64))
                    .foregroundColor(.accentYellow)
                Text(L.tt("TEBRİKLER!", "CONGRATULATIONS!"))
                    .font(.system(size: 28, weight: .black))
                    .foregroundColor(.terminalGreen)
            case .draw:
                Image(systemName: "equal.circle.fill")
                    .font(.system(size: 56))
                    .foregroundColor(.accentYellow)
                Text(L.tt("BERABERE", "DRAW"))
                    .font(.system(size: 24, weight: .black))
                    .foregroundColor(.accentYellow)
            default:
                Image(systemName: "timer")
                    .font(.system(size: 56))
                    .foregroundColor(.dimText)
                Text(L.tt("BAŞARISIZ", "FAILED"))
                    .font(.system(size: 24, weight: .black))
                    .foregroundColor(.dimText)
            }
            Text(L.f("%@ testini tamamladın.", "You completed the %@ test.", gameTitle))
                .font(.system(size: 14))
                .foregroundColor(.white)
                .multilineTextAlignment(.center)
            Text(feedbackText)
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(resolvedOutcome == .draw ? .accentYellow : (score >= 40 ? .terminalGreen : .accentRed))
                .multilineTextAlignment(.center)
            Text(L.f("Skorun: %d", "Your score: %d", score))
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(.terminalGreen)
            if score > 0 {
                Text(L.f("Kazancın: +%d 🪙", "Your reward: +%d 🪙", reward))
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(.accentYellow)
            }
            if let onRetry {
                Button {
                    appVM.addCoins(reward)
                    onRetry()
                } label: {
                    Text(L.tt("YENİDEN OYNA", "PLAY AGAIN"))
                        .font(.system(size: 17, weight: .bold))
                        .foregroundColor(.black)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 14)
                        .background(Color.terminalGreen)
                        .cornerRadius(12)
                }
                .frame(maxWidth: 280)
                Button {
                    appVM.addCoins(reward)
                    onClaim()
                } label: {
                    Text(L.tt("ÇIK", "EXIT"))
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(.dimText)
                }
            } else {
                Button {
                    appVM.addCoins(reward)
                    onClaim()
                } label: {
                    Text(L.tt("ÖDÜLÜ AL VE ÇIK", "CLAIM REWARD AND EXIT"))
                        .font(.system(size: 17, weight: .bold))
                        .foregroundColor(.black)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 14)
                        .background(Color.terminalGreen)
                        .cornerRadius(12)
                }
                .frame(maxWidth: 280)
            }
        }
        .padding(20)
    }
}

struct MoreHintButton: View {
    @EnvironmentObject var appVM: AppViewModel
    let onHint: () -> Void

    var body: some View {
        Button {
            if appVM.spendCoins(20) {
                onHint()
            }
        } label: {
            HStack(spacing: 4) {
                Image(systemName: "lightbulb.fill")
                    .font(.system(size: 12))
                    .foregroundColor(.black)
                Text(L.tt("İpucu (-20 🪙)", "Hint (-20 🪙)"))
                    .font(.system(size: 10, weight: .bold))
                    .foregroundColor(.black)
            }
            .padding(.horizontal, 8)
            .padding(.vertical, 4)
            .background(Color.accentYellow)
            .cornerRadius(8)
        }
        .disabled(appVM.userProfile.coins < 20)
        .opacity(appVM.userProfile.coins < 20 ? 0.5 : 1)
    }
}

// MARK: - Cube Count Game

struct CubeCountGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @EnvironmentObject var appVM: AppViewModel
    @State private var state: State = .preview
    @State private var finished = false
    @State private var counts: [Int: Int] = [:]
    @State private var activeCubeIndex = -1
    @State private var targetColorIndex = 0
    @State private var level = 1
    @State private var round = 1
    @State private var selectedOption: Int? = nil
    @State private var questionOptions: [Int] = []
    @State private var lastAnswerCorrect: Bool? = nil

    enum State { case preview, flashing, question }

    private let cubeColors: [Color] = [.accentRed, .accentBlue, .terminalGreen, .accentYellow]

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: L.f("Küp Takibi (LVL %d)", "Cube Tracking (LVL %d)", level), reward: score / 2, onRetry: start, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "cube.fill", title: L.tt("Küp Takibi", "Cube Tracking"), description: L.tt("Küplerin hangi renklerde kaç kez yandığını say.", "Count how many times the cubes light up in each color."), buttonTitle: L.tt("BAŞLAT", "START"), onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            MoreGameTopBar(title: L.f("Skor: %d | Seviye: %d", "Score: %d | Level: %d", score, level), onFinish: { finished = true })
            switch state {
            case .preview:
                Spacer()
                Text(L.tt("DİKKATLE İZLE!", "WATCH CAREFULLY!"))
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(.white)
                Text(L.tt("Hangi renk küpün kaç kez yandığını soracağım.", "I will ask how many times each color cube lit up."))
                    .font(.system(size: 12))
                    .foregroundColor(.dimText)
                    .multilineTextAlignment(.center)
                Spacer()
                Button(L.tt("BAŞLAT", "START")) { startRound() }
                    .buttonStyle(.gameStart)
                Spacer()
            case .flashing:
                Spacer()
                Text(L.f("TUR %d • SAYIYOR MUSUN?", "ROUND %d • ARE YOU COUNTING?", round))
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(.terminalGreen)
                Spacer()
                HStack(spacing: 12) {
                    ForEach(0..<4, id: \.self) { i in
                        RoundedRectangle(cornerRadius: 8)
                            .fill(activeCubeIndex == i ? cubeColors[i] : cubeColors[i].opacity(0.1))
                            .frame(width: 50, height: 50)
                            .overlay(
                                RoundedRectangle(cornerRadius: 8)
                                    .stroke(activeCubeIndex == i ? cubeColors[i] : Color.gray.opacity(0.3), lineWidth: 2)
                            )
                    }
                }
                Spacer()
            case .question:
                Text(L.tt("SORU VAKTİ!", "QUESTION TIME!"))
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.white)
                Text(L.f("%@ küp kaç kez yandı?", "How many times did the %@ cube light up?", colorName(targetColorIndex)))
                    .font(.system(size: 20, weight: .black))
                    .foregroundColor(cubeColors[targetColorIndex])
                Spacer()
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                    ForEach(questionOptions, id: \.self) { opt in
                        Button {
                            answer(opt)
                        } label: {
                            Text("\(opt)")
                                .font(.system(size: 22, weight: .bold))
                                .foregroundColor(optionTextColor(opt))
                                .frame(maxWidth: .infinity)
                                .frame(height: 70)
                                .background(optionColor(opt))
                                .cornerRadius(12)
                        }
                        .disabled(selectedOption != nil)
                    }
                }
                .padding(.horizontal, 24)
                if let correct = lastAnswerCorrect {
                    Text(correct ? L.tt("DOĞRU! +25 PUAN", "CORRECT! +25 POINTS") : L.f("YANLIŞ! DOĞRU CEVAP: %d", "WRONG! CORRECT ANSWER: %d", correctAnswer))
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(correct ? .terminalGreen : .accentRed)
                        .multilineTextAlignment(.center)
                        .padding(.horizontal, 24)
                }
            }
            Spacer()
        }
        .task(id: selectedOption) {
            guard selectedOption != nil else { return }
            try? await Task.sleep(nanoseconds: 1_400_000_000)
            guard selectedOption != nil else { return }
            let wasCorrect = lastAnswerCorrect == true
            selectedOption = nil
            lastAnswerCorrect = nil
            round += 1
            if wasCorrect {
            }
            startRound()
        }
    }

    private var correctAnswer: Int {
        counts[targetColorIndex] ?? 0
    }

    private func colorName(_ index: Int) -> String {
        switch index {
        case 0: return L.tt("KIRMIZI", "RED")
        case 1: return L.tt("MAVİ", "BLUE")
        case 2: return L.tt("YEŞİL", "GREEN")
        default: return L.tt("SARI", "YELLOW")
        }
    }

    private func optionColor(_ opt: Int) -> Color {
        guard let selected = selectedOption else { return .surfaceColor }
        if opt == correctAnswer { return .terminalGreen }
        if opt == selected { return .accentRed }
        return .surfaceColor
    }

    private func optionTextColor(_ opt: Int) -> Color {
        guard let selected = selectedOption else { return .white }
        if opt == correctAnswer { return .black }
        if opt == selected { return .white }
        return .white.opacity(0.5)
    }

    private func makeOptions(answer: Int) -> [Int] {
        var list = [answer]
        var candidates = Set<Int>()
        for delta in -3...3 where delta != 0 {
            let value = answer + delta
            if value >= 0 { candidates.insert(value) }
        }
        for value in candidates.shuffled() where list.count < 4 {
            list.append(value)
        }
        var extra = answer + 4
        while list.count < 4 {
            list.append(extra)
            extra += 1
        }
        return list.shuffled()
    }

    private func answer(_ opt: Int) {
        guard selectedOption == nil else { return }
        selectedOption = opt
        let correct = opt == correctAnswer
        lastAnswerCorrect = correct
        if correct {
            score += 25
            level += 1
            GameCelebration.shared.celebrate()
            NotificationService.shared.haptic(.light)
        } else {
            NotificationService.shared.haptic(.heavy)
        }
    }

    private func start() {
        score = 0
        level = 1
        round = 1
        finished = false
        state = .preview
        selectedOption = nil
        lastAnswerCorrect = nil
        isPlaying = true
    }

    private func startRound() {
        state = .flashing
        flash()
    }

    private func claim() {
        isPlaying = false
        finished = false
        state = .preview
    }

    @State private var taskToken = 0

    private func flash() {
        taskToken += 1
        let token = taskToken
        counts = [:]
        selectedOption = nil
        let flashCount = 10 + level
        let delayMs = 700 - min(level * 20, 400)
        Task {
            for _ in 0..<flashCount {
                guard token == taskToken else { return }
                let r = Int.random(in: 0..<4)
                counts[r, default: 0] += 1
                activeCubeIndex = r
                try? await Task.sleep(nanoseconds: UInt64(max(1, delayMs)) * 1_000_000)
                activeCubeIndex = -1
                try? await Task.sleep(nanoseconds: 200_000_000)
            }
            guard token == taskToken else { return }
            targetColorIndex = Int.random(in: 0..<4)
            questionOptions = makeOptions(answer: counts[targetColorIndex] ?? 0)
            state = .question
        }
    }
}

// MARK: - Archer Game

struct ArcherGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var finished = false
    @State private var targetX: Double = 0
    @State private var direction: Double = 1
    @State private var arrowY: Double = 0
    @State private var isFiring = false
    @State private var shotsLeft = 5
    @State private var gameMessage = L.tt("HEDEFE ODAKLAN VE DOKUN!", "FOCUS ON THE TARGET AND TAP!")

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: L.tt("Okçu Terminali", "Archer Terminal"), reward: score / 10, onRetry: start, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "scope", title: L.tt("Okçu Terminali", "Archer Terminal"), description: L.tt("Hedefe odaklan ve ateş et!", "Focus on the target and shoot!"), buttonTitle: L.tt("BAŞLAT", "START"), onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            MoreGameTopBar(title: L.f("Skor: %d", "Score: %d", score), onFinish: { finished = true })
            Text(L.f("Kalan Ok: %d", "Arrows Left: %d", shotsLeft))
                .font(.system(size: 15, weight: .bold))
                .foregroundColor(.white)
            Text(gameMessage)
                .font(.system(size: 12))
                .foregroundColor(.terminalGreen)
                .multilineTextAlignment(.center)
            ZStack {
                RoundedRectangle(cornerRadius: 12)
                    .fill(Color.black.opacity(0.2))
                RoundedRectangle(cornerRadius: 12)
                    .stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1)
                Circle()
                    .fill(Color.accentRed)
                    .overlay(Circle().stroke(Color.white, lineWidth: 4))
                    .frame(width: 40, height: 40)
                    .offset(x: CGFloat(targetX) * 140, y: 0)
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
                    .padding(.top, 20)
                VStack(spacing: 0) {
                    Image(systemName: "triangle.fill")
                        .font(.system(size: 10))
                        .foregroundColor(isFiring ? .terminalGreen : .gray)
                        .rotationEffect(.degrees(180))
                    Rectangle()
                        .fill(isFiring ? Color.terminalGreen : Color.gray)
                        .frame(width: 4, height: 40)
                }
                .offset(y: CGFloat(arrowY) * 300)
                .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottom)
                .padding(.bottom, 10)
            }
            .frame(height: 300)
            .padding(.horizontal, 20)
            .contentShape(Rectangle())
            .onTapGesture {
                guard !isFiring else { return }
                isFiring = true
            }
            Spacer()
            Text(L.tt("Ateş Etmek İçin Ekrana Dokun!", "Tap the Screen to Shoot!"))
                .font(.system(size: 10))
                .foregroundColor(.gray)
            Spacer()
        }
        .task(id: "\(isFiring)-\(shotsLeft)") {
            if isFiring {
                while arrowY > -0.92 {
                    try? await Task.sleep(nanoseconds: 10_000_000)
                    arrowY -= 0.04
                }
                if abs(0 - targetX) < 0.15 {
                    score += 50
                    gameMessage = L.tt("TAM İSABET! 🎯", "BULLSEYE! 🎯")
                    GameCelebration.shared.celebrate()
                } else {
                    gameMessage = L.tt("ISKALADIN! 💨", "MISSED! 💨")
                    while arrowY > -0.95 {
                        try? await Task.sleep(nanoseconds: 10_000_000)
                        arrowY -= 0.05
                    }
                }
                try? await Task.sleep(nanoseconds: 800_000_000)
                isFiring = false
                arrowY = 0
                shotsLeft -= 1
                if shotsLeft > 0 {
                    gameMessage = L.tt("SIRADAKİ ATIŞ...", "NEXT SHOT...")
                }
            } else if shotsLeft > 0 {
                while !Task.isCancelled {
                    try? await Task.sleep(nanoseconds: 16_000_000)
                    let speed = min(0.02 + Double(score) * 0.0004, 0.12)
                    targetX += speed * direction
                    if targetX > 0.72 {
                        targetX = 0.72
                        direction = -1
                    } else if targetX < -0.72 {
                        targetX = -0.72
                        direction = 1
                    }
                }
            }
        }
        .task(id: shotsLeft) {
            if shotsLeft <= 0 {
                try? await Task.sleep(nanoseconds: 1_000_000_000)
                shotsLeft = 5
                gameMessage = L.tt("OKLAR YENİLENDİ!", "ARROWS REPLENISHED!")
            }
        }
    }

    private func start() {
        score = 0
        finished = false
        shotsLeft = 5
        gameMessage = L.tt("HEDEFE ODAKLAN VE DOKUN!", "FOCUS ON THE TARGET AND TAP!")
        arrowY = 0
        isPlaying = true
    }

    private func claim() {
        isPlaying = false
        finished = false
        shotsLeft = 5
    }
}

// MARK: - Sliding Puzzle Game

struct SlidingPuzzleGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @Environment(\.dismiss) var dismiss
    @State private var level = 0
    @State private var tiles: [Int] = []
    @State private var moves = 0
    @State private var timeLeft = 60
    @State private var started = false
    @State private var finished = false
    @State private var outcome: MoreGameOutcome = .automatic
    @State private var timer: Timer?

    private let configs: [(size: Int, seconds: Int, par: Int)] = [(3, 60, 30), (4, 120, 80), (5, 180, 150)]

    private var size: Int { configs[level].size }
    private var par: Int { configs[level].par }

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: L.tt("Görsel Yapboz", "Visual Puzzle"), reward: score / 4, outcome: outcome, onRetry: start, onClaim: claim)
            } else if !started {
                introView
            } else {
                puzzleView
            }
        }
        .onDisappear { timer?.invalidate() }
    }

    private var introView: some View {
        VStack(spacing: 12) {
            Spacer()
            Image(systemName: "puzzlepiece.fill")
                .font(.system(size: 48))
                .foregroundColor(.terminalGreen)
            Text(L.tt("GÖRSEL YAPBOZ", "VISUAL PUZZLE"))
                .font(.system(size: 20, weight: .black))
                .foregroundColor(.terminalGreen)
            Text(L.tt("3 seviye. Süre dolmadan tamamla, hedef hamlenin altında bitir.", "3 levels. Finish before time runs out and under par moves."))
                .font(.system(size: 12))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 24)
            Spacer().frame(height: 8)
            ForEach(configs.indices, id: \.self) { i in
                Text(L.f("SEVİYE %d: %dx%d · %d sn · hedef %d hamle", "LEVEL %d: %dx%d · %d s · par %d moves", i + 1, configs[i].size, configs[i].size, configs[i].seconds, configs[i].par))
                    .font(.system(size: 12))
                    .foregroundColor(.terminalGreen)
            }
            Spacer().frame(height: 12)
            Button(L.tt("BAŞLAT", "START")) { start() }
                .frame(maxWidth: 260)
                .frame(height: 48)
                .buttonStyle(.gameStart)
            Button(L.tt("İPTAL", "CANCEL")) { dismiss() }
                .font(.system(size: 14, weight: .semibold))
                .foregroundColor(.gray)
                .padding(.top, 8)
            Spacer()
        }
    }

    private var puzzleView: some View {
        let cell = (min(UIScreen.main.bounds.width, 320) - CGFloat(size + 1) * 4) / CGFloat(size)
        return VStack(spacing: 10) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(L.f("SEVİYE %d/%d", "LEVEL %d/%d", level + 1, configs.count))
                        .font(.system(size: 15, weight: .black))
                        .foregroundColor(.terminalGreen)
                    Text(L.f("Hamle: %d / hedef %d", "Moves: %d / par %d", moves, par))
                        .font(.system(size: 11))
                        .foregroundColor(.dimText)
                }
                Spacer()
                Text(L.f("⏳ %d", "⏳ %d", timeLeft))
                    .font(.system(size: 18, weight: .black))
                    .foregroundColor(timeLeft < 10 ? .accentRed : .terminalGreen)
            }
            .padding(.horizontal, 16)

            Text(L.f("SKOR: %d", "SCORE: %d", score))
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(.terminalGreen)

            LazyVGrid(columns: Array(repeating: GridItem(.fixed(cell), spacing: 4), count: size), spacing: 4) {
                ForEach(tiles.indices, id: \.self) { index in
                    let value = tiles[index]
                    if value != 0 {
                        Button {
                            moveTile(index)
                        } label: {
                            Text("\(value)")
                                .font(.system(size: size > 4 ? 14 : 18, weight: .bold))
                                .foregroundColor(.white)
                                .frame(width: cell, height: cell)
                                .background(Color.terminalGreen.opacity(0.2))
                                .overlay(RoundedRectangle(cornerRadius: 4).stroke(Color.terminalGreen, lineWidth: 1))
                        }
                    } else {
                        Color.black.opacity(0.1).frame(width: cell, height: cell)
                    }
                }
            }
            Spacer()
            Button(L.tt("ZORLUĞU DEĞİŞTİR", "CHANGE DIFFICULTY")) { stop() }
                .font(.system(size: 12))
                .foregroundColor(.terminalGreen.opacity(0.7))
            Spacer()
        }
        .padding(.horizontal)
    }

    private func solved(for size: Int) -> [Int] { Array(1..<(size * size)) + [0] }

    private func shuffled(_ size: Int) -> [Int] {
        let count = size * size
        var list = solved(for: size)
        var empty = count - 1
        var last = -1
        for _ in 0..<(count * count * 8) {
            let row = empty / size
            let col = empty % size
            var cand: [Int] = []
            if row > 0 { cand.append(empty - size) }
            if row < size - 1 { cand.append(empty + size) }
            if col > 0 { cand.append(empty - 1) }
            if col < size - 1 { cand.append(empty + 1) }
            cand.removeAll { $0 == last }
            guard let next = cand.randomElement() else { continue }
            list[empty] = list[next]
            list[next] = 0
            last = empty
            empty = next
        }
        if list == solved(for: size) {
            let target = empty / size > 0 ? empty - size : empty + size
            list[empty] = list[target]
            list[target] = 0
        }
        return list
    }

    private func loadLevel(_ index: Int) {
        tiles = shuffled(configs[index].size)
        moves = 0
        timeLeft = configs[index].seconds
        startTimer()
    }

    private func startTimer() {
        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { _ in
            if timeLeft > 0 {
                timeLeft -= 1
            } else {
                timer?.invalidate()
                outcome = .lose
                finished = true
            }
        }
    }

    private func moveTile(_ index: Int) {
        let emptyIdx = tiles.firstIndex(of: 0) ?? 0
        let isNeighbor = (index == emptyIdx - 1 && emptyIdx % size != 0)
            || (index == emptyIdx + 1 && index % size != 0)
            || index == emptyIdx - size
            || index == emptyIdx + size
        guard isNeighbor else { return }
        tiles[emptyIdx] = tiles[index]
        tiles[index] = 0
        moves += 1
        GameCelebration.shared.playMove()
        if tiles == solved(for: size) {
            let bonus = max(0, par - moves) * 2
            score += 100 + timeLeft * 2 + bonus
            if level < configs.count - 1 {
                level += 1
                loadLevel(level)
            } else {
                outcome = .win
                timer?.invalidate()
                finished = true
                GameCelebration.shared.celebrate()
            }
        }
    }

    private func start() {
        score = 0
        level = 0
        outcome = .automatic
        finished = false
        started = true
        isPlaying = true
        loadLevel(0)
    }

    private func stop() {
        timer?.invalidate()
        started = false
        finished = false
    }

    private func claim() {
        timer?.invalidate()
        isPlaying = false
        finished = false
        started = false
    }
}

// MARK: - Maze Game

struct MazeGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @Environment(\.dismiss) var dismiss
    @State private var difficulty: String? = nil
    @State private var finished = false
    @State private var gameOver = false
    @State private var mazeIndex = 0
    @State private var playerX = 0
    @State private var playerY = 0
    @State private var timeLeft = 60
    @State private var accX: CGFloat = 0
    @State private var accY: CGFloat = 0
    @State private var lastTX: CGFloat = 0
    @State private var lastTY: CGFloat = 0
    @State private var maze: [[Int]] = []

    private var size: Int {
        switch difficulty {
        case "MEDIUM": return 12
        case "HARD": return 14
        default: return 10
        }
    }

    private var mazes: [[[Int]]] {
        switch difficulty {
        case "MEDIUM":
            return [
                [
                    [0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1],
                    [1, 1, 1, 0, 1, 0, 0, 0, 0, 0, 0, 1],
                    [1, 0, 0, 0, 1, 0, 1, 1, 1, 1, 0, 1],
                    [1, 0, 1, 1, 1, 0, 1, 0, 0, 0, 0, 1],
                    [1, 0, 0, 0, 0, 0, 1, 0, 1, 1, 1, 1],
                    [1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0, 1],
                    [1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 1],
                    [1, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 1],
                    [1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1],
                    [1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 1],
                    [1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
                    [1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0]
                ],
                [
                    [0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1],
                    [0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1],
                    [1, 1, 1, 1, 1, 0, 1, 0, 1, 1, 0, 1],
                    [1, 0, 0, 0, 1, 0, 1, 0, 1, 0, 0, 1],
                    [1, 0, 1, 0, 1, 0, 0, 0, 1, 0, 1, 1],
                    [1, 0, 1, 0, 1, 1, 1, 1, 1, 0, 0, 1],
                    [1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 1],
                    [1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 1],
                    [1, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 1],
                    [1, 0, 1, 1, 1, 1, 1, 0, 0, 0, 0, 1],
                    [1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1],
                    [1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0]
                ]
            ]
        case "HARD":
            return [
                [
                    [0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1],
                    [0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 1],
                    [1, 1, 1, 0, 1, 0, 1, 1, 1, 1, 1, 1, 0, 1],
                    [1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 1],
                    [1, 0, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1],
                    [1, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1],
                    [1, 0, 1, 0, 1, 1, 1, 0, 1, 0, 1, 1, 0, 1],
                    [1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 1],
                    [1, 1, 1, 1, 1, 0, 1, 1, 1, 0, 1, 0, 1, 1],
                    [1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 1],
                    [1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1],
                    [1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1],
                    [1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1],
                    [1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
                ],
                [
                    [0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1],
                    [1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 0, 0, 1],
                    [1, 0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 0, 1, 1],
                    [1, 0, 1, 1, 1, 1, 0, 0, 0, 0, 1, 0, 0, 1],
                    [1, 0, 1, 0, 0, 0, 0, 1, 1, 1, 1, 1, 0, 1],
                    [1, 0, 1, 1, 1, 1, 0, 1, 0, 0, 0, 0, 0, 1],
                    [1, 0, 0, 0, 0, 1, 0, 1, 0, 1, 1, 1, 1, 1],
                    [1, 1, 1, 1, 0, 1, 0, 1, 0, 0, 0, 0, 0, 1],
                    [1, 0, 0, 0, 0, 1, 0, 1, 1, 1, 1, 1, 0, 1],
                    [1, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 1, 0, 1],
                    [1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 1, 0, 1],
                    [1, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0, 1, 0, 1],
                    [1, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 1],
                    [1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 0]
                ],
                [
                    [0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1],
                    [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1],
                    [1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1],
                    [1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1],
                    [1, 0, 1, 1, 1, 1, 1, 0, 1, 0, 1, 1, 1, 1],
                    [1, 0, 1, 0, 0, 0, 1, 0, 1, 0, 0, 0, 0, 1],
                    [1, 0, 1, 0, 1, 0, 1, 0, 1, 1, 1, 1, 0, 1],
                    [1, 0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 1, 0, 1],
                    [1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 0, 1],
                    [1, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 1],
                    [1, 1, 1, 1, 1, 1, 1, 1, 0, 1, 0, 1, 0, 1],
                    [1, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 0, 0, 1],
                    [1, 0, 1, 1, 1, 1, 0, 0, 0, 1, 1, 1, 1, 1],
                    [1, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0]
                ]
            ]
        default:
            return [
                [
                    [0, 1, 1, 1, 1, 1, 1, 1, 1, 1],
                    [0, 0, 0, 0, 1, 0, 0, 0, 0, 1],
                    [1, 1, 1, 0, 1, 0, 1, 1, 0, 1],
                    [1, 0, 0, 0, 0, 0, 1, 0, 0, 0],
                    [1, 0, 1, 1, 1, 1, 1, 0, 1, 1],
                    [1, 0, 0, 0, 0, 0, 0, 0, 0, 1],
                    [1, 1, 1, 1, 1, 1, 1, 1, 0, 1],
                    [1, 0, 0, 0, 1, 0, 0, 0, 0, 0],
                    [1, 0, 1, 0, 1, 1, 1, 1, 1, 0],
                    [1, 0, 0, 0, 0, 0, 0, 0, 0, 0]
                ],
                [
                    [0, 0, 0, 1, 1, 1, 1, 1, 1, 1],
                    [1, 1, 0, 0, 0, 0, 0, 0, 0, 1],
                    [1, 1, 1, 1, 1, 1, 1, 1, 0, 1],
                    [1, 0, 0, 0, 0, 0, 0, 0, 0, 1],
                    [1, 0, 1, 1, 1, 1, 1, 1, 1, 1],
                    [1, 0, 0, 0, 0, 0, 1, 1, 1, 1],
                    [1, 1, 1, 1, 1, 0, 1, 1, 1, 1],
                    [1, 1, 1, 0, 0, 0, 0, 0, 0, 1],
                    [1, 0, 0, 0, 1, 1, 1, 1, 0, 1],
                    [1, 0, 1, 1, 1, 1, 1, 1, 0, 0]
                ]
            ]
        }
    }

    var body: some View {
        Group {
            if finished || gameOver {
                MoreGameResultView(score: score, gameTitle: gameOver ? L.tt("Süre Bitti!", "Time's Up!") : L.tt("Labirent Serüveni", "Maze Adventure"), reward: score / 5, onRetry: { selectDifficulty(difficulty ?? "EASY") }, onClaim: claim)
            } else if difficulty == nil {
                difficultyView
            } else {
                gameView
            }
        }
    }

    private var difficultyView: some View {
        VStack(spacing: 16) {
            Spacer()
            Text(L.tt("LABİRENT ZORLUĞU SEÇ", "CHOOSE MAZE DIFFICULTY"))
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(.terminalGreen)
            Spacer().frame(height: 12)
            Button(L.tt("KOLAY", "EASY")) { selectDifficulty("EASY") }
                .frame(maxWidth: 240)
                .frame(height: 48)
                .buttonStyle(.gameStart)
            Button(L.tt("ORTA", "MEDIUM")) { selectDifficulty("MEDIUM") }
                .frame(maxWidth: 240)
                .frame(height: 48)
                .buttonStyle(.gameStart)
            Button(L.tt("ZOR", "HARD")) { selectDifficulty("HARD") }
                .frame(maxWidth: 240)
                .frame(height: 48)
                .buttonStyle(.gameStart)
            Button(L.tt("İPTAL", "CANCEL")) { dismiss() }
                .font(.system(size: 14, weight: .semibold))
                .foregroundColor(.gray)
                .padding(.top, 8)
            Spacer()
        }
    }

    private var gameView: some View {
        VStack(spacing: 8) {
            MoreGameTopBar(
                title: L.f("Puan: %d", "Points: %d", score),
                timerText: L.f("Süre: %d", "Time: %d", timeLeft),
                timerUrgent: timeLeft < 10,
                onFinish: { finished = true }
            )
            let cellSize = 272.0 / CGFloat(size)
            ZStack {
                VStack(spacing: 0) {
                    ForEach(0..<size, id: \.self) { y in
                        HStack(spacing: 0) {
                            ForEach(0..<size, id: \.self) { x in
                                let isWall = maze[y][x] == 1
                                let isPlayer = x == playerX && y == playerY
                                let isGoal = x == size - 1 && y == size - 1
                                RoundedRectangle(cornerRadius: 2)
                                    .fill(isWall ? Color.terminalGreen.opacity(0.8) : Color.clear)
                                    .padding(1)
                                    .frame(width: cellSize, height: cellSize)
                                    .overlay(
                                        ZStack {
                                            if isPlayer { Text("🐭").font(.system(size: cellSize * 0.6)) }
                                            if isGoal { Text("🧀").font(.system(size: cellSize * 0.6)) }
                                        }
                                    )
                            }
                        }
                    }
                }
            }
            .frame(width: 272, height: 272)
            .background(Color.black.opacity(0.2))
            .cornerRadius(8)
            .overlay(RoundedRectangle(cornerRadius: 8).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1))
            .contentShape(Rectangle())
            .gesture(
                DragGesture(minimumDistance: 0)
                    .onChanged { value in
                        accX += value.translation.width - lastTX
                        accY += value.translation.height - lastTY
                        lastTX = value.translation.width
                        lastTY = value.translation.height
                        if abs(accX) > 50 {
                            if accX > 0 { movePlayer(dx: 1, dy: 0) } else { movePlayer(dx: -1, dy: 0) }
                            accX = 0
                            accY = 0
                        } else if abs(accY) > 50 {
                            if accY > 0 { movePlayer(dx: 0, dy: 1) } else { movePlayer(dx: 0, dy: -1) }
                            accX = 0
                            accY = 0
                        }
                    }
                    .onEnded { _ in
                        accX = 0
                        accY = 0
                        lastTX = 0
                        lastTY = 0
                    }
            )
            Spacer()
            dPad
            Spacer()
        }
        .task(id: mazeIndex) {
            while timeLeft > 0 && !finished && !gameOver {
                try? await Task.sleep(nanoseconds: 1_000_000_000)
                timeLeft -= 1
            }
            if timeLeft == 0 { gameOver = true }
        }
        .task(id: "\(playerX)-\(playerY)") {
            if playerX == size - 1 && playerY == size - 1 {
                score += 50
                GameCelebration.shared.celebrate()
                playerX = 0
                playerY = 0
                mazeIndex += 1
                maze = mazes[mazeIndex % mazes.count]
                timeLeft = difficulty == "EASY" ? 60 : difficulty == "MEDIUM" ? 45 : 30
            }
        }
    }

    private var dPad: some View {
        VStack(spacing: 4) {
            Button { movePlayer(dx: 0, dy: -1) } label: {
                Image(systemName: "arrow.up").font(.system(size: 22, weight: .bold)).foregroundColor(.terminalGreen)
                    .frame(width: 44, height: 44)
            }
            HStack(spacing: 24) {
                Button { movePlayer(dx: -1, dy: 0) } label: {
                    Image(systemName: "arrow.left").font(.system(size: 22, weight: .bold)).foregroundColor(.terminalGreen)
                        .frame(width: 44, height: 44)
                }
                Button { movePlayer(dx: 1, dy: 0) } label: {
                    Image(systemName: "arrow.right").font(.system(size: 22, weight: .bold)).foregroundColor(.terminalGreen)
                        .frame(width: 44, height: 44)
                }
            }
            Button { movePlayer(dx: 0, dy: 1) } label: {
                Image(systemName: "arrow.down").font(.system(size: 22, weight: .bold)).foregroundColor(.terminalGreen)
                    .frame(width: 44, height: 44)
            }
        }
    }

    private func selectDifficulty(_ diff: String) {
        difficulty = diff
        isPlaying = true
        score = 0
        mazeIndex = 0
        playerX = 0
        playerY = 0
        finished = false
        gameOver = false
        timeLeft = diff == "EASY" ? 60 : diff == "MEDIUM" ? 45 : 30
        maze = mazes[0]
    }

    private func movePlayer(dx: Int, dy: Int) {
        let nx = playerX + dx
        let ny = playerY + dy
        if nx >= 0 && nx < size && ny >= 0 && ny < size && maze[ny][nx] == 0 {
            playerX = nx
            playerY = ny
            NotificationService.shared.haptic(.medium)
        }
    }

    private func claim() {
        isPlaying = false
        finished = false
        gameOver = false
        difficulty = nil
    }
}

// MARK: - Spot Difference Game

struct SpotDifferenceGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @EnvironmentObject var appVM: AppViewModel
    @State private var finished = false
    @State private var gameOver = false
    @State private var level = 1
    @State private var currentSetIndex = 0
    @State private var differentIndex = Int.random(in: 0..<36)
    @State private var timeLeft = 30

    private let sets: [(String, String)] = [("0", "O"), ("M", "N"), ("E", "F"), ("P", "R"), ("8", "B"), ("K", "X"), ("I", "L"), ("5", "S")]

    private var gridSize: Int {
        if level <= 5 { return 6 }
        if level <= 10 { return 8 }
        return 10
    }

    private var currentSet: (String, String) {
        sets[currentSetIndex]
    }

    var body: some View {
        Group {
            if finished || gameOver {
                MoreGameResultView(score: score, gameTitle: finished ? L.f("Farkı Bul (LVL %d)", "Spot the Difference (LVL %d)", level) : L.tt("Süre Bitti!", "Time's Up!"), reward: score / 4, onRetry: start, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "magnifyingglass", title: L.tt("Farkı Bul", "Spot the Difference"), description: L.tt("Karışık sembollerin arasındaki farklı olanı bul.", "Find the different one among the mixed symbols."), buttonTitle: L.tt("BAŞLAT", "START"), onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 10) {
            MoreGameTopBar(
                title: L.f("SEVİYE: %d", "LEVEL: %d", level),
                timerText: L.f("SÜRE: %d", "TIME: %d", timeLeft),
                timerUrgent: timeLeft < 7,
                onFinish: { finished = true }
            )
            HStack {
                Text(L.f("Puan: %d", "Points: %d", score))
                    .font(.system(size: 12))
                    .foregroundColor(.dimText)
                Spacer()
            }
            .padding(.horizontal, 12)
            Text(L.tt("Farklı olan sembolü bul!", "Find the different symbol!"))
                .font(.system(size: 12, weight: .medium))
                .foregroundColor(.terminalGreen)
            let gridWidth = min(UIScreen.main.bounds.width - 24, 380.0)
            let cell = (gridWidth - CGFloat(gridSize - 1) * 3) / CGFloat(gridSize)
            VStack(spacing: 3) {
                ForEach(0..<gridSize, id: \.self) { row in
                    HStack(spacing: 3) {
                        ForEach(0..<gridSize, id: \.self) { col in
                            let idx = row * gridSize + col
                            let isDifferent = idx == differentIndex
                            RoundedRectangle(cornerRadius: 4)
                                .fill(Color.black.opacity(0.1))
                                .frame(width: cell, height: cell)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 4)
                                        .stroke(Color.white.opacity(0.05), lineWidth: 1)
                                )
                                .overlay(
                                    Text(isDifferent ? currentSet.1 : currentSet.0)
                                        .font(.system(size: gridSize > 8 ? 12 : 16, weight: .bold))
                                        .foregroundColor(.white)
                                )
                                .onTapGesture {
                                    if isDifferent {
                                        score += 20
                                        level += 1
                                        GameCelebration.shared.celebrate()
                                        timeLeft = min(timeLeft + 5, 30)
                                        currentSetIndex = Int.random(in: 0..<sets.count)
                                        differentIndex = Int.random(in: 0..<(gridSize * gridSize))
                                        NotificationService.shared.haptic(.light)
                                    } else {
                                        score = max(0, score - 10)
                                        NotificationService.shared.haptic(.heavy)
                                    }
                                }
                        }
                    }
                }
            }
            .frame(width: gridWidth)
            .padding(.bottom, 10)
            Spacer()
        }
        .task(id: currentSetIndex) {
            guard !finished && !gameOver else { return }
            timeLeft = max(30 - level / 2, 5)
            while timeLeft > 0 && !finished && !gameOver {
                try? await Task.sleep(nanoseconds: 1_000_000_000)
                timeLeft -= 1
            }
            if timeLeft == 0 && !finished { gameOver = true }
        }
    }

    private func start() {
        score = 0
        level = 1
        finished = false
        gameOver = false
        currentSetIndex = Int.random(in: 0..<sets.count)
        differentIndex = Int.random(in: 0..<36)
        timeLeft = 30
        isPlaying = true
    }

    private func claim() {
        isPlaying = false
        finished = false
        gameOver = false
    }
}

// MARK: - Memory Matrix Game

struct MemoryMatrixGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @EnvironmentObject var appVM: AppViewModel
    @State private var state: State = .preview
    @State private var finished = false
    @State private var gameOver = false
    @State private var level = 1
    @State private var timeLeft = 10
    @State private var targetTiles: [Int] = []
    @State private var selectedTiles: [Int] = []

    enum State { case preview, showing, playing }

    private var gridSize: Int {
        if level <= 2 { return 3 }
        if level <= 4 { return 4 }
        return 5
    }

    private var tileCount: Int {
        level + 2
    }

    var body: some View {
        Group {
            if finished || gameOver {
                MoreGameResultView(score: score, gameTitle: L.f("Hafıza Matrisi (LVL %d)", "Memory Matrix (LVL %d)", level), reward: score / 5, onRetry: start, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "square.grid.2x2", title: L.tt("Hafıza Matrisi", "Memory Matrix"), description: L.tt("Yeşil karelerin yerini hatırla ve seç.", "Remember where the green squares are and pick them."), buttonTitle: L.tt("BAŞLAT", "START"), onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            MoreGameTopBar(
                title: L.f("SEVİYE: %d", "LEVEL: %d", level),
                timerText: state == .playing ? L.f("SÜRE: %d", "TIME: %d", timeLeft) : nil,
                timerUrgent: timeLeft < 3,
                onFinish: { finished = true }
            )
            HStack {
                MoreHintButton { state = .showing }
                Spacer()
            }
            .padding(.horizontal, 12)
            Text(stateText)
                .font(.system(size: 12, weight: .medium))
                .foregroundColor(.terminalGreen)
            if state == .preview {
                Spacer()
                Button(L.tt("BAŞLAT", "START")) { state = .showing }
                    .buttonStyle(.gameStart)
                Spacer()
            } else {
                let cell = (min(UIScreen.main.bounds.width, 320.0) - 20) / CGFloat(gridSize)
                VStack(spacing: 4) {
                    ForEach(0..<gridSize, id: \.self) { row in
                        HStack(spacing: 4) {
                            ForEach(0..<gridSize, id: \.self) { col in
                                let idx = row * gridSize + col
                                let isTarget = targetTiles.contains(idx)
                                let isSelected = selectedTiles.contains(idx)
                                RoundedRectangle(cornerRadius: 4)
                                    .fill(tileColor(isTarget: isTarget, isSelected: isSelected))
                                    .frame(width: cell, height: cell)
                                    .onTapGesture {
                                        guard state == .playing, !isSelected else { return }
                                        selectedTiles.append(idx)
                                        if !targetTiles.contains(idx) {
                                            gameOver = true
                                        } else if selectedTiles.count == targetTiles.count {
                                            score += level * 20
                                            level += 1
                                            GameCelebration.shared.celebrate()
                                            state = .preview
                                            selectedTiles = []
                                        }
                                    }
                            }
                        }
                    }
                }
                .frame(width: min(UIScreen.main.bounds.width, 320.0), height: min(UIScreen.main.bounds.width, 320.0))
                .aspectRatio(1, contentMode: .fit)
                Spacer()
            }
        }
        .task(id: state) {
            if state == .showing {
                targetTiles = Array(0..<(gridSize * gridSize)).shuffled().prefix(tileCount).map { $0 }
                selectedTiles = []
                try? await Task.sleep(nanoseconds: 2_000_000_000)
                state = .playing
            } else if state == .playing && !finished {
                timeLeft = max(10 - level / 3, 3)
                while timeLeft > 0 && state == .playing && !finished && !gameOver {
                    try? await Task.sleep(nanoseconds: 1_000_000_000)
                    timeLeft -= 1
                }
                if timeLeft == 0 && state == .playing && !finished { gameOver = true }
            }
        }
    }

    private var stateText: String {
        switch state {
        case .preview: return L.tt("HAZIR MISIN?", "ARE YOU READY?")
        case .showing: return L.tt("YEŞİL KARELERİ HATIRLA!", "REMEMBER THE GREEN SQUARES!")
        case .playing: return L.tt("KARELERİ SEÇ!", "PICK THE SQUARES!")
        }
    }

    private func tileColor(isTarget: Bool, isSelected: Bool) -> Color {
        switch state {
        case .showing:
            return isTarget ? .terminalGreen : Color.gray.opacity(0.3)
        case .playing:
            if isSelected {
                return targetTiles.contains(selectedTiles.last ?? -1) ? .terminalGreen : .accentRed
            }
            return Color.gray.opacity(0.3)
        case .preview:
            return Color.gray.opacity(0.3)
        }
    }

    private func start() {
        score = 0
        level = 1
        finished = false
        gameOver = false
        state = .preview
        targetTiles = []
        selectedTiles = []
        isPlaying = true
    }

    private func claim() {
        isPlaying = false
        finished = false
        gameOver = false
        state = .preview
    }
}

// MARK: - Find Ball Game

struct FindBallGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var state: State = .preview
    @State private var finished = false
    @State private var ballCupIndex = Int.random(in: 0..<3)
    @State private var selectedCupIndex: Int? = nil
    @State private var cupPositions: [CGFloat] = [0, 1, 2]
    @State private var shuffleToken = 0

    enum State { case preview, shuffling, guessing, result }

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: L.tt("Bardak Bulmacası", "Cup Puzzle"), reward: score / 5, onRetry: start, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "basketball.fill", title: L.tt("Bardak Bulmacası", "Cup Puzzle"), description: L.tt("Topun hangi bardakta olduğunu takip et.", "Track which cup the ball is under."), buttonTitle: L.tt("BAŞLAT", "START"), onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            HStack {
                Spacer()
                Button(L.tt("BİTİR", "FINISH")) { finished = true }
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(.accentRed)
            }
            .padding(.horizontal, 12)
            Text(stateText)
                .font(.system(size: 15, weight: .bold))
                .foregroundColor(.terminalGreen)
            ZStack {
                RoundedRectangle(cornerRadius: 12)
                    .fill(Color.black.opacity(0.2))
                ForEach(0..<3, id: \.self) { id in
                    let pos = cupPositions[id]
                    let isLifted = state == .preview || (state == .result && id == ballCupIndex)
                    RoundedRectangle(cornerRadius: 12)
                        .fill(Color(red: 0.259, green: 0.259, blue: 0.259))
                        .frame(width: 75, height: 95)
                        .overlay(
                            RoundedRectangle(cornerRadius: 12)
                                .stroke(Color.terminalGreen.opacity(0.6), lineWidth: 2)
                        )
                        .overlay(
                            VStack {
                                Spacer()
                                Rectangle().fill(Color.black.opacity(0.3)).frame(height: 6)
                            }
                        )
                        .offset(x: (pos - 1) * 100, y: isLifted ? -70 : 0)
                        .onTapGesture {
                            guard state == .guessing else { return }
                            selectedCupIndex = id
                            if id == ballCupIndex {
                                score += 100
                                NotificationService.shared.haptic(.light)
                                GameCelebration.shared.celebrate()
                            } else {
                                NotificationService.shared.haptic(.heavy)
                            }
                            state = .result
                        }
                }
                let ballPos = cupPositions[ballCupIndex]
                Circle()
                    .fill(Color.accentRed)
                    .overlay(Circle().stroke(Color.white, lineWidth: 2))
                    .frame(width: 30, height: 30)
                    .offset(x: (ballPos - 1) * 100, y: 40)
                    .opacity(state == .preview || state == .result ? 1 : 0)
            }
            .frame(height: 200)
            .padding(.horizontal, 20)
            .animation(.easeInOut(duration: 0.4), value: cupPositions)
            Spacer()
            if state == .preview {
                Button(L.tt("KARIŞTIR", "SHUFFLE")) { shuffle() }
                    .buttonStyle(.gameStart)
            } else if state == .result {
                Text(selectedCupIndex == ballCupIndex ? L.tt("HARİKA! DOĞRU BARDAK! 🏆", "GREAT! CORRECT CUP! 🏆") : L.tt("ÜZGÜNÜM, YANLIŞ TERCİH! ❌", "SORRY, WRONG CHOICE! ❌"))
                    .font(.system(size: 18, weight: .black))
                    .foregroundColor(selectedCupIndex == ballCupIndex ? .terminalGreen : .accentRed)
                    .multilineTextAlignment(.center)
                Button(L.tt("DEVAM ET", "CONTINUE")) {
                    state = .preview
                    ballCupIndex = Int.random(in: 0..<3)
                    selectedCupIndex = nil
                }
                .buttonStyle(.gameStart)
            }
            Spacer()
        }
        .task(id: state) {
            guard state == .shuffling else { return }
            try? await Task.sleep(nanoseconds: 1_000_000_000)
            shuffleToken += 1
            let token = shuffleToken
            for _ in 0..<10 {
                guard token == shuffleToken else { return }
                let idx1 = Int.random(in: 0..<3)
                var idx2 = Int.random(in: 0..<3)
                while idx1 == idx2 { idx2 = Int.random(in: 0..<3) }
                cupPositions.swapAt(idx1, idx2)
                try? await Task.sleep(nanoseconds: 450_000_000)
            }
            guard token == shuffleToken else { return }
            try? await Task.sleep(nanoseconds: 500_000_000)
            state = .guessing
        }
    }

    private var stateText: String {
        switch state {
        case .preview: return L.tt("TOPU UNUTMA!", "DON'T FORGET THE BALL!")
        case .shuffling: return L.tt("DİKKATLE TAKİP ET...", "FOLLOW CAREFULLY...")
        case .guessing: return L.tt("TOP HANGİ BARDAKTA?", "WHICH CUP IS THE BALL UNDER?")
        case .result: return L.tt("SONUÇ", "RESULT")
        }
    }

    private func shuffle() {
        state = .shuffling
    }

    private func start() {
        score = 0
        finished = false
        state = .preview
        ballCupIndex = Int.random(in: 0..<3)
        selectedCupIndex = nil
        cupPositions = [0, 1, 2]
        isPlaying = true
    }

    private func claim() {
        isPlaying = false
        finished = false
        state = .preview
    }
}
