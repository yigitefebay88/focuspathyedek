import SwiftUI

struct GamesView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var selectedGame: GameType?

    enum GameType: String, CaseIterable, Identifiable {
        case stroop = "Stroop Testi"
        case maze = "Labirent Serüveni"
        case puzzle = "Görsel Yapboz"
        case cubeTracking = "Küp Takibi"
        case archer = "Okçu Terminali"
        case sudoku = "Sudoku"
        case wordHunter = "Kelime Avcısı"
        case mathStorm = "Matematik Fırtınası"
        case spotDifference = "Farkı Bul"
        case memoryMatrix = "Hafıza Matrisi"
        case findBall = "Bardak Bulmacası"
        case iqTest = "IQ Testi"
        case patternRepeat = "Desen Tekrarı"
        case ringNail = "Halka ve Çivi"
        case cubeTower = "Küp Kulesi"
        case memory = "Hafıza Kartları"
        case reaction = "Hızlı Tepki"
        case numberSequence = "Sayı Bulmacası"
        case whatIsMissing = "Ne Eksik?"
        case colorMatch = "Renk Eşleştirme"
        case chess = "Satranç"
        case sos = "SOS Oyunu"
        case balls = "Top Bulmacası"
        case quickSum = "Hızlı Toplama"

        var id: String { rawValue }

        var title: String {
            switch self {
            case .stroop: return L.tt("Stroop Testi", "Stroop Test")
            case .maze: return L.tt("Labirent Serüveni", "Maze Adventure")
            case .puzzle: return L.tt("Görsel Yapboz", "Visual Puzzle")
            case .cubeTracking: return L.tt("Küp Takibi", "Cube Tracking")
            case .archer: return L.tt("Okçu Terminali", "Archer Terminal")
            case .sudoku: return L.tt("Sudoku", "Sudoku")
            case .wordHunter: return L.tt("Kelime Avcısı", "Word Hunter")
            case .mathStorm: return L.tt("Matematik Fırtınası", "Math Storm")
            case .spotDifference: return L.tt("Farkı Bul", "Spot the Difference")
            case .memoryMatrix: return L.tt("Hafıza Matrisi", "Memory Matrix")
            case .findBall: return L.tt("Bardak Bulmacası", "Cup Puzzle")
            case .iqTest: return L.tt("IQ Testi", "IQ Test")
            case .patternRepeat: return L.tt("Desen Tekrarı", "Pattern Repeat")
            case .ringNail: return L.tt("Halka ve Çivi", "Ring and Nail")
            case .cubeTower: return L.tt("Küp Kulesi", "Cube Tower")
            case .memory: return L.tt("Hafıza Kartları", "Memory Cards")
            case .reaction: return L.tt("Hızlı Tepki", "Quick Reaction")
            case .numberSequence: return L.tt("Sayı Bulmacası", "Number Puzzle")
            case .whatIsMissing: return L.tt("Ne Eksik?", "What Is Missing?")
            case .colorMatch: return L.tt("Renk Eşleştirme", "Color Match")
            case .chess: return L.tt("Satranç", "Chess")
            case .sos: return L.tt("SOS Oyunu", "SOS Game")
            case .balls: return L.tt("Top Bulmacası", "Balls Puzzle")
            case .quickSum: return L.tt("Hızlı Toplama", "Quick Sum")
            }
        }

        var icon: String {
            switch self {
            case .stroop: return "paintpalette.fill"
            case .maze: return "circle.grid.cross"
            case .puzzle: return "puzzlepiece.fill"
            case .cubeTracking: return "cube.fill"
            case .archer: return "scope"
            case .sudoku: return "square.grid.3x3"
            case .wordHunter: return "text.magnifyingglass"
            case .mathStorm: return "function"
            case .spotDifference: return "magnifyingglass"
            case .memoryMatrix: return "square.grid.2x2"
            case .findBall: return "basketball.fill"
            case .iqTest: return "brain.head.profile"
            case .patternRepeat: return "square.grid.3x3.square"
            case .ringNail: return "circle.dashed"
            case .cubeTower: return "chart.bar.fill"
            case .memory: return "brain.fill"
            case .reaction: return "bolt.fill"
            case .numberSequence: return "number"
            case .whatIsMissing: return "eye.slash.fill"
            case .colorMatch: return "paintbrush.fill"
            case .chess: return "crown.fill"
            case .sos: return "square.grid.3x3.fill"
            case .balls: return "circle.grid.2x2.fill"
            case .quickSum: return "plus.circle.fill"
            }
        }

        var color: Color {
            switch self {
            case .stroop: return .accentRed
            case .maze: return .terminalGreen
            case .puzzle: return .accentYellow
            case .cubeTracking: return .accentCyan
            case .archer: return .accentRed
            case .sudoku: return .accentBlue
            case .wordHunter: return .accentYellow
            case .mathStorm: return .accentBlue
            case .spotDifference: return .accentYellow
            case .memoryMatrix: return .terminalGreen
            case .findBall: return .accentRed
            case .iqTest: return .accentBlue
            case .patternRepeat: return .accentCyan
            case .ringNail: return .accentYellow
            case .cubeTower: return .terminalGreen
            case .memory: return .terminalGreen
            case .reaction: return .accentCyan
            case .numberSequence: return .accentBlue
            case .whatIsMissing: return .accentRed
            case .colorMatch: return .accentRed
            case .chess: return .accentYellow
            case .sos: return .terminalGreen
            case .balls: return .accentCyan
            case .quickSum: return .accentBlue
            }
        }

        var description: String {
            switch self {
            case .stroop: return L.tt("Renk adlarıyla zihnini test et", "Test your mind with color names")
            case .maze: return L.tt("Labirentten çıkış bul", "Find the way out of the maze")
            case .puzzle: return L.tt("Görsel parçaları birleştir", "Put the visual pieces together")
            case .cubeTracking: return L.tt("Hareketli küpleri takip et", "Track the moving cubes")
            case .archer: return L.tt("Hedefleri vur", "Hit the targets")
            case .sudoku: return L.tt("Klasik sayı bulmacası", "Classic number puzzle")
            case .wordHunter: return L.tt("Kelimeleri bul ve topla", "Find and collect the words")
            case .mathStorm: return L.tt("Hızlı matematik çöz", "Solve math fast")
            case .spotDifference: return L.tt("Farklı olan sembolü bul", "Find the different symbol")
            case .memoryMatrix: return L.tt("Kareleri hatırla ve seç", "Remember the squares and pick them")
            case .findBall: return L.tt("Topun yerini takip et", "Track where the ball is")
            case .iqTest: return L.tt("Zekâ sorularıyla kendini test et", "Test yourself with IQ questions")
            case .patternRepeat: return L.tt("Deseni tekrar et", "Repeat the pattern")
            case .ringNail: return L.tt("Halkayı çiviye geçir", "Slide the ring onto the nail")
            case .cubeTower: return L.tt("Kuleyi kat kat yükselt", "Raise the tower floor by floor")
            case .memory: return L.tt("Hafızanı güçlendir", "Strengthen your memory")
            case .reaction: return L.tt("Reflekslerini ölç", "Measure your reflexes")
            case .numberSequence: return L.tt("Sayıları sırayla 1'den 12'ye bul", "Find the numbers in order from 1 to 12")
            case .whatIsMissing: return L.tt("Kaybolan nesneyi bul", "Find the missing object")
            case .colorMatch: return L.tt("Renkleri eşleştir", "Match the colors")
            case .chess: return L.tt("Rakibin şahını mat et", "Checkmate the opponent")
            case .sos: return L.tt("S-O-S dizisini tamamla", "Complete the S-O-S line")
            case .balls: return L.tt("Topları renklerine göre topla", "Sort the balls by color")
            case .quickSum: return L.tt("Komşu sayıları bağlayıp hedefe ulaş", "Chain neighbors to reach the target")
            }
        }
    }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                        ForEach(GameType.allCases) { game in
                            GameCard(game: game)
                                .onTapGesture {
                                    selectedGame = game
                                    NotificationService.shared.haptic(.light)
                                }
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle(L.tt("Beyin Oyunları", "Brain Games"))
            .navigationBarTitleDisplayMode(.inline)
            .sheet(item: $selectedGame, onDismiss: {
                AdsManager.shared.onGameFinished(
                    isPremium: appVM.userProfile.isPremium,
                    isFocusActive: appVM.isFocusActive
                )
            }) { game in
                GamePlayerView(game: game)
            }
        }
    }

    struct GameCard: View {
        let game: GameType

        var body: some View {
            VStack(spacing: 10) {
                ZStack {
                    Circle()
                        .fill(game.color.opacity(0.15))
                        .frame(width: 56, height: 56)
                    Image(systemName: game.icon)
                        .font(.system(size: 26))
                        .foregroundColor(game.color)
                }
                Text(game.title)
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundColor(.white)
                    .multilineTextAlignment(.center)
                Text(game.description)
                    .font(.system(size: 11))
                    .foregroundColor(.dimText)
                    .multilineTextAlignment(.center)
                    .lineLimit(2)
            }
            .frame(maxWidth: .infinity)
            .padding()
            .background(Color.surfaceColor)
            .cornerRadius(14)
        }
    }
}

struct GamePlayerView: View {
    let game: GamesView.GameType
    @Environment(\.dismiss) var dismiss
    @State private var score = 0
    @State private var isPlaying = false
    @StateObject private var celebration = GameCelebration.shared

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 24) {
                    HStack {
                        Text(L.f("Skor: %d", "Score: %d", score))
                            .font(.system(size: 24, weight: .bold))
                            .foregroundColor(.terminalGreen)
                        Spacer()
                        Text(game.title)
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundColor(.white)
                    }
                    .padding(.horizontal)

                    switch game {
                    case .stroop:
                        StroopGameView(score: $score, isPlaying: $isPlaying)
                    case .mathStorm:
                        MathGameView(score: $score, isPlaying: $isPlaying)
                    case .reaction:
                        ReactionGameView(score: $score, isPlaying: $isPlaying)
                    case .memory:
                        MemoryGameView(score: $score, isPlaying: $isPlaying)
                    case .wordHunter:
                        WordScrambleGameView(score: $score, isPlaying: $isPlaying)
                    case .numberSequence:
                        NumberPuzzleGameView(score: $score, isPlaying: $isPlaying)
                    case .colorMatch:
                        ColorMatchGameView(score: $score, isPlaying: $isPlaying)
                    case .sudoku:
                        SudokuGameView(score: $score, isPlaying: $isPlaying)
                    case .cubeTracking:
                        CubeCountGameView(score: $score, isPlaying: $isPlaying)
                    case .archer:
                        ArcherGameView(score: $score, isPlaying: $isPlaying)
                    case .puzzle:
                        SlidingPuzzleGameView(score: $score, isPlaying: $isPlaying)
                    case .maze:
                        MazeGameView(score: $score, isPlaying: $isPlaying)
                    case .spotDifference:
                        SpotDifferenceGameView(score: $score, isPlaying: $isPlaying)
                    case .memoryMatrix:
                        MemoryMatrixGameView(score: $score, isPlaying: $isPlaying)
                    case .findBall:
                        FindBallGameView(score: $score, isPlaying: $isPlaying)
                    case .iqTest:
                        IQTestGameView(score: $score, isPlaying: $isPlaying)
                    case .patternRepeat:
                        PatternRepeatGameView(score: $score, isPlaying: $isPlaying)
                    case .ringNail:
                        RingNailGameView(score: $score, isPlaying: $isPlaying)
                    case .cubeTower:
                        CubeTowerGameView(score: $score, isPlaying: $isPlaying)
                    case .whatIsMissing:
                        WhatIsMissingGameView(score: $score, isPlaying: $isPlaying)
                    case .chess:
                        ChessGameView(score: $score, isPlaying: $isPlaying)
                    case .sos:
                        SosGameView(score: $score, isPlaying: $isPlaying)
                    case .balls:
                        BallsPuzzleGameView(score: $score, isPlaying: $isPlaying)
                    case .quickSum:
                        QuickSumGameView(score: $score, isPlaying: $isPlaying)
                    }

                    Spacer(minLength: 16)

                    AdBannerSlot()
                }
                .padding(.top)

                if celebration.token > 0 {
                    ConfettiView()
                        .id(celebration.token)
                        .ignoresSafeArea()
                }
            }
            .navigationTitle(game.title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.tt("Kapat", "Close")) { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
        }
    }
}

// MARK: - Stroop Game

struct StroopGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var currentColor = Color.terminalGreen
    @State private var currentWord = L.tt("YEŞİL", "GREEN")
    @State private var options: [Color] = []
    @State private var timeRemaining = 30
    @State private var timer: Timer?
    @State private var correctStreak = 0

    private var colorMap: [(String, Color)] {
        [
            (L.tt("YEŞİL", "GREEN"), .terminalGreen), (L.tt("KIRMIZI", "RED"), .accentRed),
            (L.tt("SARI", "YELLOW"), .accentYellow), (L.tt("MAVI", "BLUE"), .accentBlue),
            (L.tt("TURKUAZ", "TURQUOISE"), .accentCyan)
        ]
    }

    var body: some View {
        VStack(spacing: 30) {
            if !isPlaying {
                Button(L.tt("Başla (30 sn)", "Start (30 sec)")) { startGame() }
                    .buttonStyle(.gameStart)
            } else {
                Text("\(timeRemaining)")
                    .font(.system(size: 40, weight: .bold))
                    .foregroundColor(.accentRed)

                Text(currentWord)
                    .font(.system(size: 48, weight: .black))
                    .foregroundColor(currentColor)

                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                    ForEach(options, id: \.self) { color in
                        Button {
                            checkAnswer(color)
                        } label: {
                            RoundedRectangle(cornerRadius: 16)
                                .fill(color)
                                .frame(height: 70)
                        }
                    }
                }
                .padding(.horizontal)
            }
        }
        .onDisappear { stopGame() }
    }

    private func startGame() {
        score = 0
        isPlaying = true
        timeRemaining = 30
        nextRound()
        timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { _ in
            timeRemaining -= 1
            if timeRemaining <= 0 {
                stopGame()
            }
        }
    }

    private func stopGame() {
        timer?.invalidate()
        timer = nil
        isPlaying = false
    }

    private func nextRound() {
        let wordIdx = Int.random(in: 0..<colorMap.count)
        let colorIdx = Int.random(in: 0..<colorMap.count)
        currentWord = colorMap[wordIdx].0
        currentColor = colorMap[colorIdx].1

        let correctColor = currentColor
        var opts = [correctColor]
        while opts.count < 4 {
            let rand = colorMap.randomElement()!.1
            if !opts.contains(rand) {
                opts.append(rand)
            }
        }
        options = opts.shuffled()
    }

    private func checkAnswer(_ color: Color) {
        if color == currentColor {
            score += 10
            correctStreak += 1
            NotificationService.shared.haptic(.light)
            if correctStreak % 5 == 0 {
                GameCelebration.shared.celebrate()
            }
        } else {
            score -= 5
            correctStreak = 0
            NotificationService.shared.haptic(.heavy)
        }
        nextRound()
    }
}

// MARK: - Math Game

struct MathGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var num1 = 0
    @State private var num2 = 0
    @State private var operation = "+"
    @State private var correctAnswer = 0
    @State private var options: [Int] = []
    @State private var timeRemaining = 45
    @State private var timer: Timer?
    @State private var correctStreak = 0

    var body: some View {
        VStack(spacing: 30) {
            if !isPlaying {
                Button(L.tt("Başla (45 sn)", "Start (45 sec)")) { startGame() }
                    .buttonStyle(.gameStart)
            } else {
                Text("\(timeRemaining)")
                    .font(.system(size: 40, weight: .bold))
                    .foregroundColor(.accentRed)

                Text("\(num1) \(operation) \(num2)")
                    .font(.system(size: 48, weight: .bold, design: .monospaced))
                    .foregroundColor(.white)

                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                    ForEach(options, id: \.self) { opt in
                        Button {
                            checkAnswer(opt)
                        } label: {
                            Text("\(opt)")
                                .font(.system(size: 28, weight: .bold))
                                .foregroundColor(.black)
                                .frame(height: 70)
                                .frame(maxWidth: .infinity)
                                .background(Color.terminalGreen)
                                .cornerRadius(16)
                        }
                    }
                }
                .padding(.horizontal)
            }
        }
        .onDisappear { stopGame() }
    }

    private func startGame() {
        score = 0
        isPlaying = true
        timeRemaining = 45
        nextRound()
        timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { _ in
            timeRemaining -= 1
            if timeRemaining <= 0 { stopGame() }
        }
    }

    private func stopGame() {
        timer?.invalidate()
        timer = nil
        isPlaying = false
    }

    private func nextRound() {
        num1 = Int.random(in: 1...50)
        num2 = Int.random(in: 1...50)
        let ops = ["+", "-", "×"]
        operation = ops.randomElement()!
        switch operation {
        case "+": correctAnswer = num1 + num2
        case "-": correctAnswer = num1 - num2
        case "×": correctAnswer = num1 * num2
        default: break
        }
        var opts = [correctAnswer]
        while opts.count < 4 {
            let delta = Int.random(in: -10...10)
            let val = correctAnswer + delta
            if val != correctAnswer && !opts.contains(val) {
                opts.append(val)
            }
        }
        options = opts.shuffled()
    }

    private func checkAnswer(_ ans: Int) {
        if ans == correctAnswer {
            score += 10
            correctStreak += 1
            NotificationService.shared.haptic(.light)
            if correctStreak % 5 == 0 {
                GameCelebration.shared.celebrate()
            }
        } else {
            score -= 5
            correctStreak = 0
            NotificationService.shared.haptic(.heavy)
        }
        nextRound()
    }
}

// MARK: - Reaction Game

struct ReactionGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var state: ReactionState = .waiting
    @State private var startTime = Date()
    @State private var reactionTime: Int = 0
    @State private var bestTime: Int = 9999

    enum ReactionState {
        case waiting, ready, go, result
    }

    var body: some View {
        VStack(spacing: 24) {
            switch state {
            case .waiting:
                Text(L.tt("Başlamak için dokun", "Tap to start"))
                    .font(.system(size: 18))
                    .foregroundColor(.white)
                Button {
                    startReaction()
                } label: {
                    RoundedRectangle(cornerRadius: 24)
                        .fill(Color.terminalGreen.opacity(0.3))
                        .frame(height: 300)
                        .overlay(Text(L.tt("BAŞLA", "START")).font(.system(size: 28, weight: .bold)).foregroundColor(.terminalGreen))
                }
            case .ready:
                Text(L.tt("Yeşili bekle...", "Wait for green..."))
                    .font(.system(size: 18))
                    .foregroundColor(.white)
                RoundedRectangle(cornerRadius: 24)
                    .fill(Color.accentRed)
                    .frame(height: 300)
                    .overlay(Text(L.tt("BEKLE", "WAIT")).font(.system(size: 28, weight: .bold)).foregroundColor(.white))
                    .onTapGesture { state = .waiting }
            case .go:
                Text(L.tt("ŞİMDİ!", "NOW!"))
                    .font(.system(size: 28, weight: .bold))
                    .foregroundColor(.terminalGreen)
                RoundedRectangle(cornerRadius: 24)
                    .fill(Color.terminalGreen)
                    .frame(height: 300)
                    .overlay(Text(L.tt("DOKUN!", "TAP!")).font(.system(size: 28, weight: .bold)).foregroundColor(.black))
                    .onTapGesture { handleTap() }
            case .result:
                Text("\(reactionTime) ms")
                    .font(.system(size: 48, weight: .bold))
                    .foregroundColor(.terminalGreen)
                if reactionTime < bestTime {
                    Text(L.tt("Yeni Rekor!", "New Record!"))
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(.accentYellow)
                }
                Text(L.f("En iyi: %d ms", "Best: %d ms", bestTime))
                    .font(.system(size: 14))
                    .foregroundColor(.dimText)
                Button(L.tt("Tekrar", "Again")) { startReaction() }
                    .buttonStyle(.gameStart)
            }
        }
        .padding(.horizontal)
    }

    private func startReaction() {
        state = .ready
        let delay = Double.random(in: 1.5...4.0)
        DispatchQueue.main.asyncAfter(deadline: .now() + delay) {
            if state == .ready {
                state = .go
                startTime = Date()
            }
        }
    }

    private func handleTap() {
        reactionTime = Int(Date().timeIntervalSince(startTime) * 1000)
        if reactionTime < bestTime {
            bestTime = reactionTime
            score += 50
            GameCelebration.shared.celebrate()
        } else {
            score += 20
        }
        state = .result
        NotificationService.shared.haptic(.medium)
    }
}

// MARK: - Memory Game

struct MemoryGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var cards: [MemoryCard] = []
    @State private var flippedIndices: [Int] = []
    @State private var matchedPairs = 0

    struct MemoryCard: Identifiable {
        let id = UUID()
        let emoji: String
        var isFlipped = false
        var isMatched = false
    }

    private let emojis = ["🧠", "⚡", "🎯", "🔥", "💎", "🚀", "📚", "⭐"]

    var body: some View {
        VStack(spacing: 16) {
            if !isPlaying {
                Button(L.tt("Başla", "Start")) { startGame() }
                    .buttonStyle(.gameStart)
            } else {
                Text(L.f("Eşleşen: %d/8", "Matched: %d/8", matchedPairs))
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.terminalGreen)

                LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: 4), spacing: 8) {
                    ForEach(Array(cards.enumerated()), id: \.element.id) { idx, card in
                        Button {
                            flipCard(idx)
                        } label: {
                            ZStack {
                                RoundedRectangle(cornerRadius: 10)
                                    .fill(card.isFlipped || card.isMatched ? Color.terminalGreen : Color.surfaceColor)
                                    .frame(height: 70)
                                Text(card.isFlipped || card.isMatched ? card.emoji : "?")
                                    .font(.system(size: 28))
                                    .foregroundColor(card.isFlipped || card.isMatched ? .black : .dimText)
                            }
                        }
                        .disabled(card.isFlipped || card.isMatched)
                    }
                }
                .padding(.horizontal)
            }
        }
    }

    private func startGame() {
        score = 0
        isPlaying = true
        matchedPairs = 0
        flippedIndices = []
        let pairs = emojis.shuffled().prefix(8)
        cards = (pairs + pairs).shuffled().map { MemoryCard(emoji: $0) }
    }

    private func flipCard(_ idx: Int) {
        guard flippedIndices.count < 2 else { return }
        cards[idx].isFlipped = true
        flippedIndices.append(idx)
        NotificationService.shared.haptic(.light)

        if flippedIndices.count == 2 {
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.8) {
                checkMatch()
            }
        }
    }

    private func checkMatch() {
        let i1 = flippedIndices[0]
        let i2 = flippedIndices[1]

        if cards[i1].emoji == cards[i2].emoji {
            cards[i1].isMatched = true
            cards[i2].isMatched = true
            matchedPairs += 1
            score += 20
            NotificationService.shared.haptic(.medium)
        } else {
            cards[i1].isFlipped = false
            cards[i2].isFlipped = false
            score -= 5
        }
        flippedIndices = []

        if matchedPairs == 8 {
            isPlaying = false
            GameCelebration.shared.celebrate()
        }
    }
}

extension ButtonStyle where Self == GameStartButtonStyle {
    static var gameStart: GameStartButtonStyle { GameStartButtonStyle() }
}

struct GameStartButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 20, weight: .bold))
            .foregroundColor(.black)
            .padding(.horizontal, 32)
            .padding(.vertical, 14)
            .background(Color.terminalGreen)
            .cornerRadius(16)
            .scaleEffect(configuration.isPressed ? 0.95 : 1)
    }
}
