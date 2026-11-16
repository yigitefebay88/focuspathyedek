import SwiftUI

// MARK: - IQ Test Game

struct IQTestGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var finished = false
    @State private var questions: [IQQuestion] = []
    @State private var curIdx = 0
    @State private var selectedOpt: Int? = nil
    @State private var advanceDelay: UInt64 = 1_500_000_000

    struct IQQuestion {
        let text: String
        let options: [String]
        let correctIdx: Int
    }

    private static var allQuestions: [IQQuestion] {
        [
            IQQuestion(text: L.tt("Sayı Dizisi: 2, 4, 8, 16, ?\n\nSoru işareti yerine ne gelmelidir?", "Number Sequence: 2, 4, 8, 16, ?\n\nWhat should replace the question mark?"), options: ["24", "32", "30", "20"], correctIdx: 1),
            IQQuestion(text: L.tt("Mantık: Hangi sayı diğerlerinden farklıdır?", "Logic: Which number is different from the others?"), options: ["13", "17", "21", "19"], correctIdx: 2),
            IQQuestion(text: L.tt("Hesaplama: 2 elma (5 TL) + 1 armut (10 TL) toplam kaç TL?", "Calculation: 2 apples (5 TL) + 1 pear (10 TL) — what is the total in TL?"), options: ["15", "25", "20", "30"], correctIdx: 2),
            IQQuestion(text: L.tt("Analoji: Kitap : Sayfa :: Araba : ?", "Analogy: Book : Page :: Car : ?"), options: [L.tt("Tekerlek", "Wheel"), L.tt("Hız", "Speed"), L.tt("Yol", "Road"), L.tt("Sürücü", "Driver")], correctIdx: 0),
            IQQuestion(text: L.tt("Harf Dizisi: A, C, E, G, ?", "Letter Sequence: A, C, E, G, ?"), options: ["H", "I", "J", "K"], correctIdx: 1)
        ]
    }

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: L.tt("IQ Testi", "IQ Test"), reward: score / 5, onRetry: start, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "brain.head.profile", title: L.tt("IQ Testi", "IQ Test"), description: L.tt("Zekâ sorularını yanıtla.", "Answer the IQ questions."), buttonTitle: L.tt("BAŞLAT", "START"), onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            HStack {
                Text(L.f("Soru %d/%d", "Question %d/%d", curIdx + 1, questions.count))
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.terminalGreen)
                Spacer()
                MoreHintButton {
                    guard selectedOpt == nil, !finished else { return }
                    advanceDelay = 1_000_000_000
                    selectedOpt = questions[curIdx].correctIdx
                    score += 25
                }
            }
            .padding(.horizontal, 12)
            Text(questions[curIdx].text)
                .font(.system(size: 16, weight: .medium))
                .foregroundColor(.white)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 16)
            VStack(spacing: 10) {
                ForEach(questions[curIdx].options.indices, id: \.self) { i in
                    let opt = questions[curIdx].options[i]
                    let isCorrect = i == questions[curIdx].correctIdx
                    Button {
                        guard selectedOpt == nil else { return }
                        selectedOpt = i
                        if isCorrect {
                            score += 25
                            NotificationService.shared.haptic(.light)
                            if (curIdx + 1) % 4 == 0 {
                                GameCelebration.shared.celebrate()
                            }
                        } else {
                            NotificationService.shared.haptic(.heavy)
                        }
                    } label: {
                        Text(opt)
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 14)
                            .background(optionColor(index: i, isCorrect: isCorrect))
                            .cornerRadius(10)
                    }
                }
            }
            .padding(.horizontal, 16)
            Spacer()
        }
        .task(id: selectedOpt) {
            guard selectedOpt != nil else { return }
            try? await Task.sleep(nanoseconds: advanceDelay)
            if curIdx < questions.count - 1 {
                curIdx += 1
                selectedOpt = nil
            } else {
                finished = true
            }
        }
    }

    private func optionColor(index: Int, isCorrect: Bool) -> Color {
        guard let selected = selectedOpt else { return Color.surfaceColor }
        if index == selected && isCorrect { return Color.terminalGreen.opacity(0.3) }
        if index == selected && !isCorrect { return Color.accentRed.opacity(0.3) }
        if isCorrect { return Color.terminalGreen.opacity(0.3) }
        return Color.surfaceColor
    }

    private func start() {
        score = 0
        finished = false
        questions = Self.allQuestions.shuffled()
        curIdx = 0
        selectedOpt = nil
        isPlaying = true
    }

    private func claim() {
        isPlaying = false
        finished = false
    }
}

// MARK: - Pattern Repeat Game

struct PatternRepeatGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var state: State = .start
    @State private var pattern: [Int] = []
    @State private var userPattern: [Int] = []
    @State private var activeTile = -1

    enum State { case start, showing, playing, gameOver }

    private let tileColors: [Color] = [.accentRed, .accentBlue, .terminalGreen, .accentYellow]

    var body: some View {
        Group {
            if state == .gameOver {
                MoreGameResultView(score: score, gameTitle: L.tt("Desen Tekrarı", "Pattern Repeat"), reward: score / 3, onRetry: start, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "square.grid.3x3.square", title: L.tt("Desen Tekrarı", "Pattern Repeat"), description: L.tt("Yanıp sönen deseni sırasıyla tekrarla.", "Repeat the flashing pattern in order."), buttonTitle: L.tt("OYUNU BAŞLAT", "START GAME"), onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            Text(L.f("SKOR: %d", "SCORE: %d", score))
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.terminalGreen)
            if state == .start {
                Spacer()
                Button(L.tt("OYUNU BAŞLAT", "START GAME")) { beginRound() }
                    .buttonStyle(.gameStart)
                Spacer()
            } else {
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
                    ForEach(0..<4, id: \.self) { index in
                        RoundedRectangle(cornerRadius: 12)
                            .fill(activeTile == index ? tileColors[index] : tileColors[index].opacity(0.2))
                            .frame(width: 110, height: 110)
                            .overlay(
                                RoundedRectangle(cornerRadius: 12)
                                    .stroke(activeTile == index ? Color.white : Color.clear, lineWidth: 2)
                            )
                            .onTapGesture {
                                guard state == .playing else { return }
                                userPattern.append(index)
                                if userPattern.last != pattern[userPattern.count - 1] {
                                    state = .gameOver
                                } else if userPattern.count == pattern.count {
                                    score += 10
                                    GameCelebration.shared.celebrate()
                                    pattern.append(Int.random(in: 0..<4))
                                    state = .showing
                                }
                            }
                    }
                }
                Spacer()
            }
        }
        .padding(.horizontal)
        .task(id: state) {
            if state == .showing {
                userPattern = []
                for value in pattern {
                    activeTile = value
                    try? await Task.sleep(nanoseconds: 600_000_000)
                    activeTile = -1
                    try? await Task.sleep(nanoseconds: 200_000_000)
                }
                activeTile = -1
                state = .playing
            }
        }
    }

    private func beginRound() {
        pattern = [Int.random(in: 0..<4)]
        userPattern = []
        state = .showing
    }

    private func start() {
        score = 0
        pattern = []
        userPattern = []
        state = .start
        isPlaying = true
    }

    private func claim() {
        isPlaying = false
        state = .start
    }
}

// MARK: - Ring & Nail Game

struct RingNailGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var nailY: Double = 0
    @State private var ringX: Double = 0
    @State private var ringDir: Double = 1
    @State private var isFalling = false
    @State private var attempts = 5

    var body: some View {
        Group {
            if !isPlaying && attempts > 0 {
                MoreGameIntroView(icon: "circle.dashed", title: L.tt("Halka ve Çivi", "Ring and Nail"), description: L.tt("Halka hareket ederken çiviyi bırak.", "Drop the nail while the ring is moving."), buttonTitle: L.tt("BAŞLAT", "START"), onStart: start)
            } else if attempts <= 0 && !isFalling {
                MoreGameResultView(score: score, gameTitle: L.tt("Halka ve Çivi", "Ring and Nail"), reward: score / 10, onRetry: start, onClaim: claim)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            Text(L.f("Kalan Deneme: %d", "Attempts Left: %d", attempts))
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.white)
            ZStack {
                RoundedRectangle(cornerRadius: 12)
                    .fill(Color.black.opacity(0.2))
                RoundedRectangle(cornerRadius: 12)
                    .stroke(Color.terminalGreen.opacity(0.4), lineWidth: 1)
                Rectangle()
                    .fill(isFalling ? Color.white : Color.terminalGreen)
                    .frame(width: 6, height: 45)
                    .offset(y: CGFloat(nailY) * 300)
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
                    .padding(.top, 15)
                RoundedRectangle(cornerRadius: 6)
                    .stroke(Color.accentYellow, lineWidth: 3)
                    .frame(width: 55, height: 26)
                    .offset(x: CGFloat(ringX) * 150, y: -30)
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottom)
            }
            .frame(height: 300)
            .padding(.horizontal, 20)
            .contentShape(Rectangle())
            .onTapGesture {
                guard !isFalling else { return }
                isFalling = true
            }
            Spacer()
            Text(L.tt("Halkayı Çiviyle Hizala Ve Dokun!", "Align the Ring with the Nail and Tap!"))
                .font(.system(size: 10))
                .foregroundColor(.gray)
            Spacer()
        }
        .task(id: isFalling) {
            guard attempts > 0 else { return }
            if isFalling {
                while nailY < 0.85 {
                    try? await Task.sleep(nanoseconds: 10_000_000)
                    nailY += 0.05
                }
                if abs(ringX) < 0.15 {
                    score += 40
                    NotificationService.shared.haptic(.medium)
                    GameCelebration.shared.celebrate()
                }
                try? await Task.sleep(nanoseconds: 1_000_000_000)
                isFalling = false
                nailY = 0
                attempts -= 1
            } else {
                while !Task.isCancelled {
                    try? await Task.sleep(nanoseconds: 16_000_000)
                    let speed = min(0.015 + Double(score) * 0.0005, 0.1)
                    ringX += speed * ringDir
                    if ringX > 0.8 || ringX < -0.8 { ringDir *= -1 }
                }
            }
        }
    }

    private func start() {
        score = 0
        attempts = 5
        nailY = 0
        isFalling = false
        ringX = Double.random(in: -0.4...0.4)
        isPlaying = true
    }

    private func claim() {
        isPlaying = false
        attempts = 5
    }
}

// MARK: - Cube Tower Game

struct CubeTowerGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var cubeX: Double = 0
    @State private var dir: Double = 1
    @State private var towerCubes: [Double] = []
    @State private var isGameOver = false
    @State private var outcome: MoreGameOutcome = .automatic

    private let cubeHeight: CGFloat = 30
    private let boardHeight: CGFloat = 300
    private var maxFloors: Int { Int(boardHeight / cubeHeight) }

    var body: some View {
        Group {
            if !isPlaying && !isGameOver {
                MoreGameIntroView(icon: "chart.bar.fill", title: L.tt("Küp Kulesi", "Cube Tower"), description: L.tt("Hareket eden küpü doğru zamanda bırak.", "Drop the moving cube at the right moment."), buttonTitle: L.tt("BAŞLAT", "START"), onStart: start)
            } else if isGameOver {
                MoreGameResultView(score: score, gameTitle: L.tt("Küp Kulesi", "Cube Tower"), reward: score / 5, outcome: outcome, onRetry: start, onClaim: claim)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            Text(L.f("Kat Sayısı: %d", "Floor Count: %d", towerCubes.count))
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.white)
            ZStack {
                RoundedRectangle(cornerRadius: 12)
                    .fill(Color.black.opacity(0.2))
                RoundedRectangle(cornerRadius: 12)
                    .stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1)
                ForEach(Array(towerCubes.enumerated()), id: \.offset) { index, x in
                    RoundedRectangle(cornerRadius: 2)
                        .fill(Color.terminalGreen.opacity(max(0.3, 0.8 - Double(index) * 0.05)))
                        .frame(width: 60, height: 30)
                        .overlay(Rectangle().stroke(Color.white.opacity(0.5), lineWidth: 1))
                        .offset(x: CGFloat(x) * 150, y: -CGFloat(index) * 30)
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottom)
                }
                RoundedRectangle(cornerRadius: 2)
                    .fill(Color.terminalGreen)
                    .frame(width: 60, height: 30)
                    .overlay(Rectangle().stroke(Color.white, lineWidth: 2))
                    .offset(x: CGFloat(cubeX) * 150, y: -CGFloat(towerCubes.count) * 30)
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottom)
            }
            .frame(height: 300)
            .padding(.horizontal, 20)
            .clipped()
            .contentShape(Rectangle())
            .onTapGesture {
                guard !isGameOver else { return }
                let lastX = towerCubes.last ?? 0
                if towerCubes.isEmpty || abs(cubeX - lastX) < 0.4 {
                    towerCubes.append(cubeX)
                    score += 20
                    GameCelebration.shared.playMove()
                    cubeX = Bool.random() ? -0.8 : 0.8
                    if towerCubes.count >= maxFloors {
                        outcome = .win
                        isGameOver = true
                        GameCelebration.shared.celebrate()
                    }
                } else {
                    isGameOver = true
                    if score > 0 {
                        GameCelebration.shared.celebrate()
                    }
                }
            }
            Spacer()
            Text(L.tt("Küpü Bırakmak İçin Dokun!", "Tap to Drop the Cube!"))
                .font(.system(size: 10))
                .foregroundColor(.gray)
            Spacer()
        }
        .task(id: isGameOver) {
            guard !isGameOver else { return }
            while !Task.isCancelled {
                try? await Task.sleep(nanoseconds: 16_000_000)
                cubeX += (0.02 + Double(towerCubes.count) * 0.002) * dir
                if cubeX > 0.8 || cubeX < -0.8 { dir *= -1 }
            }
        }
    }

    private func start() {
        score = 0
        towerCubes = []
        isGameOver = false
        outcome = .automatic
        cubeX = Bool.random() ? -0.8 : 0.8
        isPlaying = true
    }

    private func claim() {
        isPlaying = false
        isGameOver = false
        towerCubes = []
    }
}

// MARK: - Shadow Match Game

struct ShadowMatchGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @EnvironmentObject var appVM: AppViewModel
    @State private var currentItem = ""
    @State private var level = 1
    @State private var selectedOpt: String? = nil
    @State private var options: [String] = []
    @State private var finished = false

    private let items = ["desktopcomputer", "airplane", "anchor", "paintbrush.fill", "camera.fill", "car.fill", "puzzlepiece.fill", "heart.fill", "house.fill", "key.fill", "lightbulb.fill", "music.note", "paperplane.fill", "star.fill", "timer", "sun.max.fill"]

    private var currentIcon: String {
        currentItem.isEmpty ? "star.fill" : currentItem
    }

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: L.tt("Görsel Puzzle", "Shadow Puzzle"), reward: score / 5, onRetry: start, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "viewfinder", title: L.tt("Görsel Puzzle", "Shadow Puzzle"), description: L.tt("Nesnenin gölgesini bul.", "Find the object's shadow."), buttonTitle: L.tt("BAŞLAT", "START"), onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            Text(L.f("SEVİYE: %d/5", "LEVEL: %d/5", level))
                .font(.system(size: 15, weight: .bold))
                .foregroundColor(.white)
            Text(L.tt("NESNENİN GÖLGESİNİ BUL!", "FIND THE OBJECT'S SHADOW!"))
                .font(.system(size: 12, weight: .medium))
                .foregroundColor(.terminalGreen)
            RoundedRectangle(cornerRadius: 10)
                .fill(Color.terminalGreen.opacity(0.1))
                .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1))
                .frame(width: 80, height: 80)
                .overlay(
                    Image(systemName: currentIcon)
                        .font(.system(size: 44))
                        .foregroundColor(.terminalGreen)
                )
            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                ForEach(options, id: \.self) { opt in
                    Button {
                        guard selectedOpt == nil else { return }
                        selectedOpt = opt
                        if opt == currentItem {
                            score += 20
                            NotificationService.shared.haptic(.light)
                        } else {
                            NotificationService.shared.haptic(.heavy)
                        }
                    } label: {
                        RoundedRectangle(cornerRadius: 10)
                            .fill(optionColor(opt))
                            .frame(height: 110)
                            .overlay(
                                RoundedRectangle(cornerRadius: 10)
                                    .stroke(opt == currentItem && selectedOpt != nil ? Color.terminalGreen : Color.clear, lineWidth: 2)
                            )
                            .overlay(
                                Image(systemName: opt)
                                    .font(.system(size: 40))
                                    .foregroundColor(.white)
                            )
                    }
                }
            }
            .padding(.horizontal, 16)
            Spacer()
        }
        .task(id: selectedOpt) {
            guard selectedOpt != nil else { return }
            try? await Task.sleep(nanoseconds: 1_000_000_000)
            level += 1
            GameCelebration.shared.celebrate()
            selectedOpt = nil
            if level > 5 {
                finished = true
            } else {
                newRound()
            }
        }
    }

    private func optionColor(_ opt: String) -> Color {
        guard let selected = selectedOpt else { return Color.surfaceColor }
        if opt == selected && opt == currentItem { return Color.terminalGreen.opacity(0.2) }
        if opt == selected && opt != currentItem { return Color.accentRed.opacity(0.2) }
        if opt == currentItem { return Color.terminalGreen.opacity(0.2) }
        return Color.surfaceColor
    }

    private func newRound() {
        currentItem = items.randomElement() ?? "star.fill"
        var list = [currentItem]
        while list.count < 4 {
            let fake = items.randomElement() ?? "star.fill"
            if !list.contains(fake) { list.append(fake) }
        }
        options = list.shuffled()
    }

    private func start() {
        score = 0
        level = 1
        finished = false
        selectedOpt = nil
        newRound()
        isPlaying = true
    }

    private func claim() {
        isPlaying = false
        finished = false
        level = 1
    }
}

// MARK: - What Is Missing Game

struct WhatIsMissingGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @EnvironmentObject var appVM: AppViewModel
    @State private var state: State = .preview
    @State private var level = 1
    @State private var currentIcons: [String] = []
    @State private var missingIcon: String? = nil
    @State private var options: [String] = []
    @State private var finished = false

    private let allIcons = ["heart.fill", "star.fill", "sun.max.fill", "bolt.fill", "timer", "gearshape.fill", "camera.fill", "anchor", "paintbrush.fill", "house.fill", "key.fill", "paperplane.fill", "puzzlepiece.fill", "car.fill", "airplane"]

    enum State { case preview, missing }

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: L.tt("Ne Eksik?", "What Is Missing?"), reward: score / 5, onRetry: start, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "eye.slash.fill", title: L.tt("Ne Eksik?", "What Is Missing?"), description: L.tt("Gördüğün nesnelerden hangisi kayboldu?", "Which of the objects you saw disappeared?"), buttonTitle: L.tt("BAŞLAT", "START"), onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            Text(L.f("SEVİYE: %d/5", "LEVEL: %d/5", level))
                .font(.system(size: 15, weight: .bold))
                .foregroundColor(.white)
            Text(state == .preview ? L.tt("NESNELERİ AKLINDA TUT!", "KEEP THE OBJECTS IN MIND!") : L.tt("HANGİSİ KAYBOLDU?", "WHICH ONE DISAPPEARED?"))
                .font(.system(size: 12, weight: .medium))
                .foregroundColor(.terminalGreen)
            let cell = (min(UIScreen.main.bounds.width, 330.0) - 40) / 4
            VStack(spacing: 10) {
                ForEach(0..<(currentIcons.count / 4 + (currentIcons.count % 4 == 0 ? 0 : 1)), id: \.self) { row in
                    HStack(spacing: 10) {
                        ForEach(0..<4, id: \.self) { col in
                            let idx = row * 4 + col
                            if idx < currentIcons.count {
                                RoundedRectangle(cornerRadius: 8)
                                    .fill(Color.terminalGreen.opacity(0.1))
                                    .overlay(RoundedRectangle(cornerRadius: 8).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1))
                                    .frame(width: cell, height: cell)
                                    .overlay(
                                        Image(systemName: currentIcons[idx])
                                            .font(.system(size: 26))
                                            .foregroundColor(.terminalGreen)
                                    )
                            } else {
                                Color.clear.frame(width: cell, height: cell)
                            }
                        }
                    }
                }
            }
            if state == .missing {
                Text(L.tt("SEÇENEKLER:", "OPTIONS:"))
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundColor(.white)
                HStack(spacing: 12) {
                    ForEach(options, id: \.self) { opt in
                        Button {
                            if opt == missingIcon {
                                score += 20
                                level += 1
                                GameCelebration.shared.celebrate()
                                if level > 5 {
                                    finished = true
                                } else {
                                    state = .preview
                                }
                                NotificationService.shared.haptic(.light)
                            } else {
                                level = 6
                                finished = true
                            }
                        } label: {
                            RoundedRectangle(cornerRadius: 8)
                                .fill(Color.surfaceColor)
                                .frame(width: 60, height: 60)
                                .overlay(
                                    Image(systemName: opt)
                                        .font(.system(size: 28))
                                        .foregroundColor(.white)
                                )
                        }
                    }
                }
            }
            Spacer()
        }
        .task(id: state) {
            if state == .preview {
                let selected = Array(allIcons.shuffled().prefix(min(level + 3, 8)))
                currentIcons = selected
                try? await Task.sleep(nanoseconds: 3_000_000_000)
                let missing = selected.randomElement() ?? "star.fill"
                missingIcon = missing
                currentIcons = selected.filter { $0 != missing }
                let fakes = Array(allIcons.filter { !selected.contains($0) }.shuffled().prefix(3))
                options = (fakes + [missing]).shuffled()
                state = .missing
            }
        }
    }

    private func start() {
        score = 0
        level = 1
        finished = false
        state = .preview
        currentIcons = []
        missingIcon = nil
        isPlaying = true
    }

    private func claim() {
        isPlaying = false
        finished = false
        level = 1
        state = .preview
    }
}

// MARK: - Number Puzzle Game

struct NumberPuzzleGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var finished = false
    @State private var level = 0
    @State private var numbers: [Int] = []
    @State private var nextTarget = 1
    @State private var timeLeft = 30
    @State private var wrongClicks = 0
    @State private var outcome: MoreGameOutcome = .automatic
    @State private var timer: Timer?

    private let levels: [(size: Int, seconds: Int)] = [(3, 30), (4, 25), (5, 20)]

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: L.tt("Sayı Bulmacası", "Number Puzzle"), reward: score / 5, outcome: outcome, onRetry: start, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "number", title: L.tt("Sayı Bulmacası", "Number Puzzle"), description: L.tt("3 seviyede sayıları sırayla bul. Süre dolmadan bitir.", "Find the numbers in order across 3 levels. Finish before time runs out."), buttonTitle: L.tt("BAŞLAT", "START"), onStart: start)
            } else {
                gameView
            }
        }
        .onDisappear { timer?.invalidate() }
    }

    private var gameView: some View {
        let size = levels[level].size
        let total = size * size
        let cell = (min(UIScreen.main.bounds.width, 340.0) - 32) / CGFloat(size)
        return VStack(spacing: 10) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(L.f("SEVİYE %d/%d", "LEVEL %d/%d", level + 1, levels.count))
                        .font(.system(size: 15, weight: .black))
                        .foregroundColor(.terminalGreen)
                    Text(L.f("SKOR: %d", "SCORE: %d", score))
                        .font(.system(size: 11))
                        .foregroundColor(.dimText)
                }
                Spacer()
                Text(L.f("⏳ %d", "⏳ %d", timeLeft))
                    .font(.system(size: 18, weight: .black))
                    .foregroundColor(timeLeft < 7 ? .accentRed : .terminalGreen)
            }
            .padding(.horizontal, 16)

            Text(L.f("HEDEF: %d", "TARGET: %d", nextTarget))
                .font(.system(size: 26, weight: .black))
                .foregroundColor(.terminalGreen)
            Text(L.f("1 -> %d sırayla bul. Yanlış dokunuş 3 saniye götürür.", "Find 1 -> %d in order. A wrong tap costs 3 seconds.", total))
                .font(.system(size: 11))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 16)

            LazyVGrid(columns: Array(repeating: GridItem(.fixed(cell), spacing: 6), count: size), spacing: 6) {
                ForEach(numbers.indices, id: \.self) { idx in
                    let num = numbers[idx]
                    let isFound = num < nextTarget
                    RoundedRectangle(cornerRadius: 8)
                        .fill(isFound ? Color.gray.opacity(0.2) : Color.terminalGreen.opacity(0.2))
                        .overlay(RoundedRectangle(cornerRadius: 8).stroke(isFound ? Color.clear : Color.terminalGreen, lineWidth: 1))
                        .frame(width: cell, height: cell)
                        .overlay(
                            Text(isFound ? "✓" : "\(num)")
                                .font(.system(size: size > 4 ? 14 : 18, weight: .bold))
                                .foregroundColor(isFound ? .gray : .white)
                        )
                        .onTapGesture {
                            guard !isFound else { return }
                            if num == nextTarget {
                                nextTarget += 1
                                score += 10
                                NotificationService.shared.haptic(.light)
                                GameCelebration.shared.playMove()
                                if nextTarget > total {
                                    if level < levels.count - 1 {
                                        level += 1
                                        loadLevel(level)
                                    } else {
                                        outcome = .win
                                        score += 100
                                        finish()
                                    }
                                }
                            } else {
                                wrongClicks += 1
                                timeLeft = max(0, timeLeft - 3)
                                NotificationService.shared.haptic(.heavy)
                            }
                        }
                }
            }
            .padding(.horizontal, 16)
            Spacer()
        }
    }

    private func loadLevel(_ index: Int) {
        let size = levels[index].size
        numbers = Array(1...(size * size)).shuffled()
        nextTarget = 1
        timeLeft = levels[index].seconds
        wrongClicks = 0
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
                finish()
            }
        }
    }

    private func finish() {
        timer?.invalidate()
        finished = true
        if outcome == .win {
            GameCelebration.shared.celebrate()
        }
    }

    private func start() {
        score = 0
        finished = false
        level = 0
        outcome = .automatic
        wrongClicks = 0
        isPlaying = true
        loadLevel(0)
    }

    private func claim() {
        timer?.invalidate()
        isPlaying = false
        finished = false
        nextTarget = 1
        wrongClicks = 0
    }
}
