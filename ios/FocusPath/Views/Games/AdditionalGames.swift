import SwiftUI

struct WordScrambleGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var scrambledWord = ""
    @State private var originalWord = ""
    @State private var userAnswer = ""
    @State private var timeRemaining = 60
    @State private var timer: Timer?
    @State private var feedback = ""
    @State private var revealedCount = 0
    @EnvironmentObject private var appVM: AppViewModel

    private let words = ["odaklanma", "verimlilik", "başarı", "disiplin", "motivasyon",
                         "hedef", "çalışma", "planlama", "gelişim", "kararlılık",
                         "sabır", "azim", "bilgi", "zaman", "enerji"]

    var body: some View {
        VStack(spacing: 24) {
            if !isPlaying {
                startView
            } else {
                gameView
            }
        }
        .onDisappear { endGame() }
    }

    private var startView: some View {
        VStack(spacing: 16) {
            Image(systemName: "text.magnifyingglass")
                .font(.system(size: 48))
                .foregroundColor(.accentYellow)
            Text(L.tt("Kelime Avcı", "Word Hunter"))
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(.white)
            Text(L.tt("Karışık harfleri doğru kelimeye çevir", "Turn the mixed letters into the correct word"))
                .font(.system(size: 14))
                .foregroundColor(.dimText)
            Button {
                startGame()
            } label: {
                Text(L.tt("Başla", "Start"))
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Color.terminalGreen)
                    .cornerRadius(14)
            }
        }
        .padding()
    }

    private var gameView: some View {
        VStack(spacing: 20) {
            HStack {
                Text(L.f("Süre: %ds", "Time: %ds", timeRemaining))
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(timeRemaining < 10 ? .accentRed : .terminalGreen)
                Spacer()
                Text(L.f("Skor: %d", "Score: %d", score))
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(.accentYellow)
            }

            Text(scrambledWord.uppercased())
                .font(.system(size: 32, weight: .bold, design: .monospaced))
                .foregroundColor(.white)
                .tracking(4)

            TextField(L.tt("Cevabını yaz...", "Type your answer..."), text: $userAnswer)
                .foregroundColor(.white)
                .multilineTextAlignment(.center)
                .font(.system(size: 18))
                .padding()
                .background(Color.surfaceColor)
                .cornerRadius(12)
                .autocorrectionDisabled()

            if !feedback.isEmpty {
                Text(feedback)
                    .font(.system(size: 14, weight: .medium))
                    .foregroundColor(feedback == L.tt("Doğru!", "Correct!") ? .terminalGreen : .accentRed)
            }

            if revealedCount > 0 {
                Text(L.f("İpucu: %@", "Hint: %@", hintText))
                    .font(.system(size: 15, weight: .bold, design: .monospaced))
                    .foregroundColor(.accentYellow)
            }

            Button {
                checkAnswer()
            } label: {
                Text(L.tt("Kontrol Et", "Check"))
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Color.terminalGreen)
                    .cornerRadius(14)
            }

            Button {
                revealHint()
            } label: {
                Text(L.tt("İpucu (-20 🪙)", "Hint (-20 🪙)"))
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12)
                    .background(Color.accentYellow)
                    .cornerRadius(12)
            }
            .disabled(revealedCount >= max(0, originalWord.count - 1))

            Button(L.tt("Pas", "Pass")) {
                nextWord()
            }
            .foregroundColor(.dimText)
        }
        .padding()
    }

    private func startGame() {
        score = 0
        isPlaying = true
        timeRemaining = 60
        nextWord()
        startTimer()
    }

    private func startTimer() {
        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { _ in
            timeRemaining -= 1
            if timeRemaining <= 0 {
                endGame()
            }
        }
    }

    private func checkAnswer() {
        if userAnswer.lowercased().trimmingCharacters(in: .whitespaces) == originalWord {
            score += 10
            feedback = L.tt("Doğru!", "Correct!")
            NotificationService.shared.haptic(.light)
            GameCelebration.shared.celebrate()
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                nextWord()
            }
        } else {
            feedback = L.tt("Yanlış", "Wrong")
            NotificationService.shared.haptic(.heavy)
        }
    }

    private var hintText: String {
        let letters = Array(originalWord)
        let shown = min(revealedCount, max(0, letters.count - 1))
        var result = ""
        for index in letters.indices {
            if index < shown {
                result.append(letters[index])
            } else {
                result.append("_")
            }
            if index < letters.count - 1 { result.append(" ") }
        }
        return result
    }

    private func revealHint() {
        guard revealedCount < max(0, originalWord.count - 1) else { return }
        guard appVM.spendCoins(20) else { return }
        revealedCount += 1
        NotificationService.shared.haptic(.light)
    }

    private func nextWord() {
        originalWord = words.randomElement() ?? "odak"
        scrambledWord = String(originalWord.shuffled())
        userAnswer = ""
        feedback = ""
        revealedCount = 0
    }

    private func endGame() {
        timer?.invalidate()
        isPlaying = false
    }
}

struct NumberSequenceGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var numbers: [Int] = []
    @State private var nextExpected = 1
    @State private var timeRemaining = 45
    @State private var timer: Timer?
    @State private var gridSize = 5

    var body: some View {
        VStack(spacing: 24) {
            if !isPlaying {
                startView
            } else {
                gameView
            }
        }
        .onDisappear { endGame() }
    }

    private var startView: some View {
        VStack(spacing: 16) {
            Image(systemName: "number.square")
                .font(.system(size: 48))
                .foregroundColor(.accentBlue)
            Text(L.tt("Sayı Sıralama", "Number Ordering"))
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(.white)
            Text(L.tt("1'den başlayarak sayıları sırayla bul", "Find the numbers in order starting from 1"))
                .font(.system(size: 14))
                .foregroundColor(.dimText)
            Button {
                startGame()
            } label: {
                Text(L.tt("Başla", "Start"))
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Color.terminalGreen)
                    .cornerRadius(14)
            }
        }
        .padding()
    }

    private var gameView: some View {
        VStack(spacing: 16) {
            HStack {
                Text(L.f("Süre: %ds", "Time: %ds", timeRemaining))
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(timeRemaining < 10 ? .accentRed : .terminalGreen)
                Spacer()
                Text(L.f("Sıradaki: %d", "Next: %d", nextExpected))
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(.accentYellow)
            }

            LazyVGrid(columns: Array(repeating: GridItem(.flexible()), count: gridSize), spacing: 8) {
                ForEach(numbers.indices, id: \.self) { i in
                    Button {
                        tapNumber(i)
                    } label: {
                        Text("\(numbers[i])")
                            .font(.system(size: 20, weight: .bold))
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .frame(height: 56)
                            .background(numbers[i] == 0 ? Color.clear : Color.surfaceColor)
                            .cornerRadius(8)
                    }
                    .disabled(numbers[i] == 0)
                }
            }
        }
        .padding()
    }

    private func startGame() {
        score = 0
        isPlaying = true
        nextExpected = 1
        timeRemaining = 45
        generateGrid()
        startTimer()
    }

    private func generateGrid() {
        let total = gridSize * gridSize
        numbers = Array(1...total).shuffled()
    }

    private func tapNumber(_ index: Int) {
        if numbers[index] == nextExpected {
            numbers[index] = 0
            nextExpected += 1
            score += 1
            NotificationService.shared.haptic(.light)
            if nextExpected > gridSize * gridSize {
                score += 5
                GameCelebration.shared.celebrate()
                generateGrid()
                nextExpected = 1
            }
        } else {
            NotificationService.shared.haptic(.heavy)
            timeRemaining = max(0, timeRemaining - 2)
        }
    }

    private func startTimer() {
        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { _ in
            timeRemaining -= 1
            if timeRemaining <= 0 {
                endGame()
            }
        }
    }

    private func endGame() {
        timer?.invalidate()
        isPlaying = false
    }
}

struct ColorMatchGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var targetColor: Color = .terminalGreen
    @State private var options: [Color] = []
    @State private var timeRemaining = 30
    @State private var timer: Timer?
    @State private var correctStreak = 0

    private let colors: [Color] = [.terminalGreen, .accentBlue, .accentYellow, .accentRed, .accentCyan]

    var body: some View {
        VStack(spacing: 24) {
            if !isPlaying {
                startView
            } else {
                gameView
            }
        }
        .onDisappear { endGame() }
    }

    private var startView: some View {
        VStack(spacing: 16) {
            Image(systemName: "paintbrush.fill")
                .font(.system(size: 48))
                .foregroundColor(.accentRed)
            Text(L.tt("Renk Eşleştirme", "Color Match"))
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(.white)
            Text(L.tt("Aynı renkleri eşleştir", "Match the same colors"))
                .font(.system(size: 14))
                .foregroundColor(.dimText)
            Button {
                startGame()
            } label: {
                Text(L.tt("Başla", "Start"))
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Color.terminalGreen)
                    .cornerRadius(14)
            }
        }
        .padding()
    }

    private var gameView: some View {
        VStack(spacing: 20) {
            HStack {
                Text(L.f("Süre: %ds", "Time: %ds", timeRemaining))
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(timeRemaining < 10 ? .accentRed : .terminalGreen)
                Spacer()
                Text(L.f("Skor: %d", "Score: %d", score))
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(.accentYellow)
            }

            Text(L.tt("Bu rengi bul:", "Find this color:"))
                .font(.system(size: 14))
                .foregroundColor(.dimText)

            Circle()
                .fill(targetColor)
                .frame(width: 60, height: 60)

            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                ForEach(options.indices, id: \.self) { i in
                    Button {
                        matchColor(i)
                    } label: {
                        Circle()
                            .fill(options[i])
                            .frame(width: 60, height: 60)
                    }
                }
            }
        }
        .padding()
    }

    private func startGame() {
        score = 0
        isPlaying = true
        timeRemaining = 30
        nextRound()
        startTimer()
    }

    private func nextRound() {
        targetColor = colors.randomElement()!
        var opts = colors.shuffled()
        if !opts.contains(targetColor) {
            opts[0] = targetColor
        }
        opts = opts.shuffled()
        options = Array(opts.prefix(6))
        if !options.contains(targetColor) {
            options[0] = targetColor
        }
    }

    private func matchColor(_ index: Int) {
        if options[index] == targetColor {
            score += 1
            correctStreak += 1
            NotificationService.shared.haptic(.light)
            if correctStreak % 5 == 0 {
                GameCelebration.shared.celebrate()
            }
            nextRound()
        } else {
            correctStreak = 0
            NotificationService.shared.haptic(.heavy)
            timeRemaining = max(0, timeRemaining - 2)
        }
    }

    private func startTimer() {
        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { _ in
            timeRemaining -= 1
            if timeRemaining <= 0 {
                endGame()
            }
        }
    }

    private func endGame() {
        timer?.invalidate()
        isPlaying = false
    }
}

struct SudokuGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var grid: [[Int]] = []
    @State private var solution: [[Int]] = []
    @State private var fixed: [[Bool]] = []
    @State private var selectedRow: Int? = nil
    @State private var selectedCol: Int? = nil
    @State private var mistakes = 0

    var body: some View {
        VStack(spacing: 20) {
            if !isPlaying {
                startView
            } else {
                gameView
            }
        }
    }

    private var startView: some View {
        VStack(spacing: 16) {
            Image(systemName: "square.grid.3x3")
                .font(.system(size: 48))
                .foregroundColor(.accentBlue)
            Text(L.tt("Sudoku", "Sudoku"))
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(.white)
            Text(L.tt("Sayıları yerleştir, hatasız tamamla", "Place the numbers and finish without mistakes"))
                .font(.system(size: 14))
                .foregroundColor(.dimText)
            Button {
                startGame()
            } label: {
                Text(L.tt("Başla", "Start"))
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Color.terminalGreen)
                    .cornerRadius(14)
            }
        }
        .padding()
    }

    private var gameView: some View {
        VStack(spacing: 16) {
            HStack {
                Text(L.f("Hata: %d/3", "Mistakes: %d/3", mistakes))
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(mistakes >= 2 ? .accentRed : .dimText)
                Spacer()
                Text(L.f("Skor: %d", "Score: %d", score))
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.accentYellow)
            }

            sudokuGrid

            numberPad
        }
        .padding()
    }

    private var sudokuGrid: some View {
        VStack(spacing: 0) {
            ForEach(0..<9, id: \.self) { row in
                HStack(spacing: 0) {
                    ForEach(0..<9, id: \.self) { col in
                        Button {
                            if !fixed[row][col] {
                                selectedRow = row
                                selectedCol = col
                            }
                        } label: {
                            Text(grid[row][col] == 0 ? "" : "\(grid[row][col])")
                                .font(.system(size: 18, weight: .medium))
                                .foregroundColor(fixed[row][col] ? .terminalGreen : .white)
                                .frame(width: 34, height: 34)
                                .background(
                                    selectedRow == row && selectedCol == col ?
                                    Color.terminalGreen.opacity(0.3) :
                                    Color.surfaceColor
                                )
                        }
                        .disabled(fixed[row][col])
                        .overlay(
                            Rectangle()
                                .stroke(Color.darkBackground, lineWidth: 1)
                        )
                        .overlay(
                            Group {
                                if (col + 1) % 3 == 0 && col < 8 {
                                    Rectangle()
                                        .fill(Color.dimText.opacity(0.3))
                                        .frame(width: 1)
                                        .padding(.leading, 33)
                                }
                            }
                        )
                    }
                }
                .overlay(
                    Group {
                        if (row + 1) % 3 == 0 && row < 8 {
                            Rectangle()
                                .fill(Color.dimText.opacity(0.3))
                                .frame(height: 1)
                        }
                    }
                )
            }
        }
        .background(Color.surfaceColor)
        .cornerRadius(8)
    }

    private var numberPad: some View {
        HStack(spacing: 8) {
            ForEach(1...9, id: \.self) { num in
                Button {
                    placeNumber(num)
                } label: {
                    Text("\(num)")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(.black)
                        .frame(width: 34, height: 34)
                        .background(Color.terminalGreen)
                        .cornerRadius(8)
                }
            }
        }
    }

    private func startGame() {
        score = 0
        mistakes = 0
        isPlaying = true
        selectedRow = nil
        selectedCol = nil
        generatePuzzle()
    }

    private func generatePuzzle() {
        let baseSolution = generateSudokuSolution()
        solution = baseSolution
        grid = baseSolution.map { $0 }

        var holes = 0
        let targetHoles = 35
        while holes < targetHoles {
            let r = Int.random(in: 0..<9)
            let c = Int.random(in: 0..<9)
            if grid[r][c] != 0 {
                grid[r][c] = 0
                holes += 1
            }
        }

        fixed = grid.map { row in row.map { $0 != 0 } }
    }

    private func generateSudokuSolution() -> [[Int]] {
        var board = Array(repeating: Array(repeating: 0, count: 9), count: 9)
        for i in 0..<9 {
            board[0][i] = ((i % 3) * 3 + i / 3) % 9 + 1
        }
        for r in 1..<9 {
            for c in 0..<9 {
                if r % 3 == 0 {
                    board[r][c] = board[r - 1][c] + 1 > 9 ? 1 : board[r - 1][c] + 1
                } else {
                    let shifted = board[r - 1][c] + 3
                    board[r][c] = shifted > 9 ? shifted - 9 : shifted
                }
            }
        }

        for _ in 0..<3 {
            let blocks = [[0,1,2].shuffled(), [3,4,5].shuffled(), [6,7,8].shuffled()].flatMap { $0 }
            var newBoard = Array(repeating: Array(repeating: 0, count: 9), count: 9)
            for r in 0..<9 {
                for c in 0..<9 {
                    newBoard[r][c] = board[blocks[r]][c]
                }
            }
            board = newBoard
        }
        return board
    }

    private func placeNumber(_ num: Int) {
        guard let r = selectedRow, let c = selectedCol else { return }
        grid[r][c] = num
        if num == solution[r][c] {
            score += 1
            NotificationService.shared.haptic(.light)
            if isComplete() {
                score += 50
                isPlaying = false
                GameCelebration.shared.celebrate()
            }
        } else {
            mistakes += 1
            NotificationService.shared.haptic(.heavy)
            if mistakes >= 3 {
                isPlaying = false
            }
        }
    }

    private func isComplete() -> Bool {
        for r in 0..<9 {
            for c in 0..<9 {
                if grid[r][c] != solution[r][c] {
                    return false
                }
            }
        }
        return true
    }
}

// MARK: - SOS Game

enum SosDifficulty: String, CaseIterable, Identifiable {
    case easy, medium, hard
    var id: String { rawValue }
    var size: Int {
        switch self {
        case .easy: return 3
        case .medium: return 4
        case .hard: return 5
        }
    }
    var title: String {
        switch self {
        case .easy: return L.tt("Kolay", "Easy")
        case .medium: return L.tt("Orta", "Medium")
        case .hard: return L.tt("Zor", "Hard")
        }
    }
}

private func sosLines(_ size: Int) -> [(Int, Int, Int)] {
    var lines: [(Int, Int, Int)] = []
    if size >= 3 {
        for r in 0..<size {
            for c in 0...(size - 3) {
                lines.append((r * size + c, r * size + c + 1, r * size + c + 2))
            }
        }
        for c in 0..<size {
            for r in 0...(size - 3) {
                lines.append((r * size + c, (r + 1) * size + c, (r + 2) * size + c))
            }
        }
        for r in 0...(size - 3) {
            for c in 0...(size - 3) {
                lines.append((r * size + c, (r + 1) * size + c + 1, (r + 2) * size + c + 2))
            }
        }
        for r in 0...(size - 3) {
            for c in 2..<size {
                lines.append((r * size + c, (r + 1) * size + c - 1, (r + 2) * size + c - 2))
            }
        }
    }
    return lines
}

private func sosCount(_ board: [Character?], _ lines: [(Int, Int, Int)]) -> Int {
    lines.reduce(0) { acc, line in
        (board[line.0] == "S" && board[line.1] == "O" && board[line.2] == "S") ? acc + 1 : acc
    }
}

private func sosGain(_ board: [Character?], _ lines: [(Int, Int, Int)], _ index: Int, _ symbol: Character) -> Int {
    let before = sosCount(board, lines)
    var copy = board
    copy[index] = symbol
    return sosCount(copy, lines) - before
}

private func sosBestMove(_ board: [Character?], _ lines: [(Int, Int, Int)], smart: Bool) -> (Int, Character)? {
    let empties = board.indices.filter { board[$0] == nil }
    if empties.isEmpty { return nil }
    if smart {
        var bestGain = 0
        var best: (Int, Character)? = nil
        for i in empties {
            for sym in ["S", "O"] as [Character] {
                let gain = sosGain(board, lines, i, sym)
                if gain > bestGain {
                    bestGain = gain
                    best = (i, sym)
                }
            }
        }
        if let best { return best }
    }
    guard let index = empties.randomElement() else { return nil }
    return (index, Bool.random() ? "S" : "O")
}

struct SosGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @EnvironmentObject var appVM: AppViewModel
    @StateObject private var celebration = GameCelebration.shared

    @State private var difficulty: SosDifficulty = .medium
    @State private var started = false
    @State private var finished = false
    @State private var board: [Character?] = []
    @State private var playerScore = 0
    @State private var aiScore = 0
    @State private var playerTurn = true
    @State private var thinking = false
    @State private var status = ""
    @State private var lastPlaced: Int? = nil
    @State private var symbol: Character = "S"
    @State private var level = 1

    private var size: Int { difficulty.size }
    private var lines: [(Int, Int, Int)] { sosLines(size) }

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(
                    score: score,
                    gameTitle: L.tt("SOS Oyunu", "SOS Game"),
                    reward: score / 2,
                    onRetry: start,
                    onClaim: claim
                )
            } else if !started {
                introView
            } else {
                gameView
            }
        }
    }

    private var introView: some View {
        VStack(spacing: 16) {
            Image(systemName: "square.grid.3x3.fill")
                .font(.system(size: 48))
                .foregroundColor(.terminalGreen)
            Text(L.tt("SOS Oyunu", "SOS Game"))
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(.white)
            Text(L.tt("Sırayla S veya O koy. S-O-S dizisini tamamlayan puan alır.", "Place S or O in turn. Whoever completes S-O-S scores."))
                .font(.system(size: 14))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
            Text(L.tt("Zorluk", "Difficulty"))
                .font(.system(size: 13, weight: .bold))
                .foregroundColor(.dimText)
            HStack(spacing: 8) {
                ForEach(SosDifficulty.allCases) { level in
                    Button {
                        difficulty = level
                    } label: {
                        Text(level.title)
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(difficulty == level ? .black : .white)
                            .padding(.horizontal, 16)
                            .padding(.vertical, 8)
                            .background(difficulty == level ? Color.terminalGreen : Color.cardBackground)
                            .cornerRadius(10)
                    }
                }
            }
            Button {
                start()
            } label: {
                Text(L.tt("BAŞLAT", "START"))
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Color.terminalGreen)
                    .cornerRadius(12)
            }
            .frame(maxWidth: 280)
        }
        .padding(20)
    }

    private var gameView: some View {
        VStack(spacing: 10) {
            MoreGameTopBar(
                title: status,
                timerText: L.f("Seviye: %d", "Level: %d", level),
                onFinish: { finished = true }
            )
            HStack(spacing: 8) {
                scoreChip(L.tt("Sen", "You"), playerScore, .terminalGreen)
                scoreChip(L.tt("Rakip", "Opponent"), aiScore, .accentRed)
            }
            .padding(.horizontal, 12)
            HStack(spacing: 8) {
                ForEach(["S", "O"] as [Character], id: \.self) { sym in
                    Button {
                        symbol = sym
                    } label: {
                        Text(String(sym))
                            .font(.system(size: 18, weight: .black))
                            .foregroundColor(symbol == sym ? .black : .white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 10)
                            .background(symbol == sym ? Color.terminalGreen : Color.cardBackground)
                            .cornerRadius(10)
                    }
                }
            }
            .padding(.horizontal, 12)
            gridView
            Text(L.tt("Bir kare seç, S veya O yerleşir. S-O-S yapan puan alır.", "Tap a square to place S or O. Completing S-O-S scores."))
                .font(.system(size: 11))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 12)
        }
        .padding(.top, 4)
    }

    private func scoreChip(_ label: String, _ value: Int, _ color: Color) -> some View {
        VStack(spacing: 2) {
            Text(label).font(.system(size: 10)).foregroundColor(.dimText)
            Text("\(value)").font(.system(size: 18, weight: .black)).foregroundColor(color)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 8)
        .background(Color.cardBackground)
        .cornerRadius(10)
    }

    private var gridView: some View {
        GeometryReader { geo in
            let cell = geo.size.width / CGFloat(size)
            VStack(spacing: 0) {
                ForEach(0..<size, id: \.self) { row in
                    HStack(spacing: 0) {
                        ForEach(0..<size, id: \.self) { col in
                            let index = row * size + col
                            let value = board.indices.contains(index) ? board[index] : nil
                            Button {
                                tap(index)
                            } label: {
                                ZStack {
                                    Rectangle()
                                        .fill(cellColor(row: row, col: col, index: index))
                                    if let value {
                                        Text(String(value))
                                            .font(.system(size: cell * 0.5, weight: .black))
                                            .foregroundColor(value == "S" ? Color(red: 0.05, green: 0.09, blue: 0.07) : .white)
                                    }
                                }
                                .frame(width: cell, height: cell)
                            }
                            .buttonStyle(.plain)
                            .disabled(value != nil || finished)
                        }
                    }
                }
            }
            .overlay(
                RoundedRectangle(cornerRadius: 8)
                    .stroke(Color.terminalGreen.opacity(0.4), lineWidth: 1)
            )
            .clipShape(RoundedRectangle(cornerRadius: 8))
        }
        .aspectRatio(1, contentMode: .fit)
        .padding(.horizontal, 12)
    }

    private func cellColor(row: Int, col: Int, index: Int) -> Color {
        if lastPlaced == index { return Color.accentYellow.opacity(0.25) }
        return (row + col) % 2 == 0 ? Color(red: 0.72, green: 0.80, blue: 0.75) : Color.cardBackground
    }

    private func tap(_ index: Int) {
        guard board.indices.contains(index), board[index] == nil else { return }
        guard playerTurn, !thinking, !finished else { return }
        place(index)
    }

    private func start() {
        board = Array(repeating: nil, count: size * size)
        playerScore = 0
        aiScore = 0
        playerTurn = true
        thinking = false
        lastPlaced = nil
        level = 1
        score = 0
        finished = false
        status = L.tt("Sıra sende", "Your turn")
        started = true
    }

    private func claim() {
        isPlaying = false
        finished = false
        started = false
    }

    private func clearBoard() {
        board = Array(repeating: nil, count: size * size)
        playerScore = 0
        aiScore = 0
        playerTurn = true
        thinking = false
        lastPlaced = nil
    }

    private func nextLevel() {
        clearBoard()
        level += 1
        celebration.celebrate()
        status = L.f("Seviye %d", "Level %d", level)
        AdsManager.shared.onLevelCompleted(isPremium: appVM.userProfile.isPremium, isFocusActive: appVM.isFocusActive)
    }

    private func finishGame() {
        if playerScore > aiScore {
            score += 100
            nextLevel()
            return
        }
        status = playerScore == aiScore ? L.tt("BERABERE", "DRAW") : L.tt("KAYBETTİN", "YOU LOST")
        finished = true
    }

    private func place(_ index: Int) {
        let gain = sosGain(board, lines, index, symbol)
        var next = board
        next[index] = symbol
        board = next
        lastPlaced = index
        if gain > 0 {
            playerScore += gain
            GameCelebration.shared.playMove()
            status = L.tt("SOS! Tekrar oyna", "SOS! Play again")
        } else {
            playerTurn = false
            status = L.tt("Rakip düşünüyor...", "Opponent is thinking...")
            runAI()
        }
        if board.allSatisfy({ $0 != nil }) { finishGame() }
    }

    private func runAI() {
        thinking = true
        let current = board
        let smart = difficulty != .easy
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.2) {
            guard !finished else { thinking = false; return }
            guard let move = sosBestMove(current, lines, smart: smart) else {
                thinking = false
                finishGame()
                return
            }
            thinking = false
            let gain = sosGain(current, lines, move.0, move.1)
            var next = current
            next[move.0] = move.1
            board = next
            lastPlaced = move.0
            if gain > 0 {
                aiScore += gain
                GameCelebration.shared.playMove()
                status = L.tt("Rakip SOS yaptı, tekrar oynuyor", "Opponent scored SOS, plays again")
                runAI()
            } else {
                playerTurn = true
                status = L.tt("Sıra sende", "Your turn")
                if board.allSatisfy({ $0 != nil }) { finishGame() }
            }
        }
    }
}

// MARK: - Balls Puzzle

enum BallsDifficulty: String, CaseIterable, Identifiable {
    case easy, medium, hard
    var id: String { rawValue }
    var colors: Int {
        switch self {
        case .easy: return 3
        case .medium: return 4
        case .hard: return 5
        }
    }
    var title: String {
        switch self {
        case .easy: return L.tt("Kolay", "Easy")
        case .medium: return L.tt("Orta", "Medium")
        case .hard: return L.tt("Zor", "Hard")
        }
    }
}

private let ballsTubeCapacity = 4

private let ballsPalette: [Color] = [
    Color(red: 0.96, green: 0.19, blue: 0.43),
    Color(red: 0.25, green: 0.86, blue: 0.85),
    Color(red: 0.99, green: 0.88, blue: 0.54),
    Color(red: 0.71, green: 0.55, blue: 0.94),
    Color(red: 0.30, green: 0.69, blue: 0.31),
    Color(red: 1.00, green: 0.60, blue: 0.00)
]

private func ballsGenerateTubes(_ colors: Int) -> [[Int]] {
    var balls: [Int] = []
    for c in 0..<colors {
        for _ in 0..<ballsTubeCapacity { balls.append(c) }
    }
    balls.shuffle()
    var tubes: [[Int]] = []
    for c in 0..<colors {
        tubes.append(Array(balls[(c * ballsTubeCapacity)..<((c + 1) * ballsTubeCapacity)]))
    }
    tubes.append([])
    tubes.append([])
    return tubes
}

private func ballsSolved(_ tubes: [[Int]]) -> Bool {
    tubes.allSatisfy { tube in
        tube.isEmpty || (tube.count == ballsTubeCapacity && tube.allSatisfy { $0 == tube.first })
    }
}

struct BallsPuzzleGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @EnvironmentObject var appVM: AppViewModel
    @StateObject private var celebration = GameCelebration.shared

    @State private var difficulty: BallsDifficulty = .medium
    @State private var started = false
    @State private var finished = false
    @State private var tubes: [[Int]] = []
    @State private var selected: Int? = nil
    @State private var moves = 0
    @State private var status = ""
    @State private var level = 1

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(
                    score: score,
                    gameTitle: L.tt("Top Bulmacası", "Balls Puzzle"),
                    reward: score / 2,
                    onRetry: start,
                    onClaim: claim
                )
            } else if !started {
                introView
            } else {
                gameView
            }
        }
    }

    private var introView: some View {
        VStack(spacing: 16) {
            Image(systemName: "circle.grid.2x2.fill")
                .font(.system(size: 48))
                .foregroundColor(.terminalGreen)
            Text(L.tt("Top Bulmacası", "Balls Puzzle"))
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(.white)
            Text(L.tt("Tüpleri seç, topları aynı renkler bir araya gelecek şekilde taşı.", "Pick tubes and move balls so matching colors stack."))
                .font(.system(size: 14))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
            Text(L.tt("Zorluk", "Difficulty"))
                .font(.system(size: 13, weight: .bold))
                .foregroundColor(.dimText)
            HStack(spacing: 8) {
                ForEach(BallsDifficulty.allCases) { level in
                    Button {
                        difficulty = level
                    } label: {
                        Text(level.title)
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(difficulty == level ? .black : .white)
                            .padding(.horizontal, 16)
                            .padding(.vertical, 8)
                            .background(difficulty == level ? Color.terminalGreen : Color.cardBackground)
                            .cornerRadius(10)
                    }
                }
            }
            Button {
                start()
            } label: {
                Text(L.tt("BAŞLAT", "START"))
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Color.terminalGreen)
                    .cornerRadius(12)
            }
            .frame(maxWidth: 280)
        }
        .padding(20)
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            MoreGameTopBar(
                title: status,
                timerText: L.f("Seviye: %d | Hamle: %d", "Level: %d | Moves: %d", level, moves),
                onFinish: { finished = true }
            )
            LazyVGrid(columns: [GridItem(.adaptive(minimum: 62), spacing: 10)], spacing: 12) {
                ForEach(tubes.indices, id: \.self) { index in
                    tubeView(index)
                }
            }
            .padding(.horizontal, 12)
            Text(L.tt("Bir tüp seç, sonra hedef tüpü seç. Aynı renkler üst üste yığılır.", "Tap a tube, then tap the target tube. Matching colors stack."))
                .font(.system(size: 11))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 12)
        }
        .padding(.top, 4)
    }

    private func tubeView(_ index: Int) -> some View {
        let tube = tubes[index]
        let isSelected = selected == index
        return Button {
            tapTube(index)
        } label: {
            VStack(spacing: 2) {
                Spacer(minLength: 0)
                ForEach(Array(tube.enumerated().reversed()), id: \.offset) { _, colorIndex in
                    Circle()
                        .fill(ballsPalette[colorIndex % ballsPalette.count])
                        .frame(width: 26, height: 26)
                }
            }
            .frame(width: 54, height: 124)
            .padding(.vertical, 6)
            .background(Color.cardBackground.opacity(0.6))
            .overlay(
                RoundedRectangle(cornerRadius: 10)
                    .stroke(isSelected ? Color.terminalGreen : Color.terminalGreen.opacity(0.35), lineWidth: isSelected ? 2 : 1)
            )
            .cornerRadius(10)
        }
        .buttonStyle(.plain)
    }

    private func start() {
        level = 1
        tubes = ballsGenerateTubes(difficulty.colors)
        selected = nil
        moves = 0
        score = 0
        finished = false
        status = L.tt("Bir tüp seç, topu taşı", "Pick a tube, move the ball")
        started = true
    }

    private func claim() {
        isPlaying = false
        finished = false
        started = false
    }

    private func nextLevel() {
        score += 100
        level += 1
        let colors = min(ballsPalette.count, difficulty.colors + (level - 1) / 2)
        tubes = ballsGenerateTubes(colors)
        selected = nil
        moves = 0
        celebration.celebrate()
        status = L.f("Seviye %d", "Level %d", level)
        AdsManager.shared.onLevelCompleted(isPremium: appVM.userProfile.isPremium, isFocusActive: appVM.isFocusActive)
    }

    private func tapTube(_ index: Int) {
        guard tubes.indices.contains(index) else { return }
        guard let from = selected else {
            if !tubes[index].isEmpty { selected = index }
            return
        }
        if from == index {
            selected = nil
            return
        }
        guard tubes[from].indices.contains(tubes[from].count - 1) else {
            selected = nil
            return
        }
        let ball = tubes[from][tubes[from].count - 1]
        let target = tubes[index]
        let canMove = target.count < ballsTubeCapacity && (target.isEmpty || target.last == ball)
        if canMove {
            var next = tubes
            next[from].removeLast()
            next[index].append(ball)
            tubes = next
            moves += 1
            selected = nil
            GameCelebration.shared.playMove()
            if ballsSolved(tubes) {
                nextLevel()
            }
        } else {
            selected = index
        }
    }
}
