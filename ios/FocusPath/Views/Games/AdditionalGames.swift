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

    private func nextWord() {
        originalWord = words.randomElement() ?? "odak"
        scrambledWord = String(originalWord.shuffled())
        userAnswer = ""
        feedback = ""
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
