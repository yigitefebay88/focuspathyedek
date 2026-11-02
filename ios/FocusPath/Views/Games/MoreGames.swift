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
            Button("BİTİR") { onFinish() }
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

struct MoreGameResultView: View {
    let score: Int
    let gameTitle: String
    let reward: Int
    let onClaim: () -> Void
    @EnvironmentObject var appVM: AppViewModel

    var body: some View {
        VStack(spacing: 14) {
            if score > 0 {
                Image(systemName: "trophy.fill")
                    .font(.system(size: 64))
                    .foregroundColor(.accentYellow)
                Text("TEBRİKLER!")
                    .font(.system(size: 28, weight: .black))
                    .foregroundColor(.terminalGreen)
            } else {
                Image(systemName: "timer")
                    .font(.system(size: 56))
                    .foregroundColor(.dimText)
                Text("BAŞARISIZ")
                    .font(.system(size: 24, weight: .black))
                    .foregroundColor(.dimText)
            }
            Text("\(gameTitle) testini tamamladın.")
                .font(.system(size: 14))
                .foregroundColor(.white)
                .multilineTextAlignment(.center)
            Text(score >= 80 ? "Çok başarılısın! 🏆" : score >= 40 ? "Daha iyi olabilirsin. ✨" : "Maalesef, yetersizsin. ✍️")
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(score >= 40 ? .terminalGreen : .accentRed)
                .multilineTextAlignment(.center)
            Text("Skorun: \(score)")
                .font(.system(size: 20, weight: .bold))
                .foregroundColor(.terminalGreen)
            if score > 0 {
                Text("Kazancın: +\(reward) 🪙")
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(.accentYellow)
            }
            Button {
                appVM.addCoins(reward)
                onClaim()
            } label: {
                Text("ÖDÜLÜ AL VE ÇIK")
                    .font(.system(size: 17, weight: .bold))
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
                Text("İpucu (-20 🪙)")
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
    @State private var state: State = .preview
    @State private var finished = false
    @State private var counts: [Int: Int] = [:]
    @State private var activeCubeIndex = -1
    @State private var targetColorIndex = 0
    @State private var level = 1
    @State private var selectedOption: Int? = nil
    @State private var questionOptions: [Int] = []

    enum State { case preview, flashing, question }

    private let cubeColors: [Color] = [.accentRed, .accentBlue, .terminalGreen, .accentYellow]

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: "Küp Takibi (LVL \(level))", reward: score / 2, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "cube.fill", title: "Küp Takibi", description: "Küplerin hangi renklerde kaç kez yandığını say.", buttonTitle: "BAŞLAT", onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            MoreGameTopBar(title: "Skor: \(score) | Seviye: \(level)", onFinish: { finished = true })
            switch state {
            case .preview:
                Spacer()
                Text("DİKKATLE İZLE!")
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(.white)
                Text("Hangi renk küpün kaç kez yandığını soracağım.")
                    .font(.system(size: 12))
                    .foregroundColor(.dimText)
                    .multilineTextAlignment(.center)
                Spacer()
                Button("BAŞLAT") { state = .flashing; flash() }
                    .buttonStyle(.gameStart)
                Spacer()
            case .flashing:
                Spacer()
                Text("SAYIYOR MUSUN?")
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
                Text("SORU VAKTİ!")
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.white)
                Text("\(colorName(targetColorIndex)) küp kaç kez yandı?")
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
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .frame(height: 70)
                                .background(optionColor(opt))
                                .cornerRadius(12)
                        }
                    }
                }
                .padding(.horizontal, 24)
            }
            Spacer()
        }
        .task(id: selectedOption) {
            guard selectedOption != nil else { return }
            try? await Task.sleep(nanoseconds: 1_000_000_000)
            if selectedOption == correctAnswer {
                level += 1
            }
            selectedOption = nil
            state = .preview
        }
    }

    private var correctAnswer: Int {
        counts[targetColorIndex] ?? 0
    }

    private func colorName(_ index: Int) -> String {
        switch index {
        case 0: return "KIRMIZI"
        case 1: return "MAVİ"
        case 2: return "YEŞİL"
        default: return "SARI"
        }
    }

    private func optionColor(_ opt: Int) -> Color {
        if let selected = selectedOption {
            if opt == correctAnswer { return .terminalGreen }
            if opt == selected { return .accentRed }
            return .gray
        }
        return .terminalGreen
    }

    private func makeOptions(answer: Int) -> [Int] {
        var list = [answer]
        while list.count < 4 {
            let fake = max(0, answer + Int.random(in: -3...3))
            if !list.contains(fake) { list.append(fake) }
        }
        return list.shuffled()
    }

    private func answer(_ opt: Int) {
        guard selectedOption == nil else { return }
        selectedOption = opt
        if opt == correctAnswer {
            score += 25
        }
    }

    private func start() {
        score = 0
        level = 1
        finished = false
        state = .preview
        isPlaying = true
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
    @State private var gameMessage = "HEDEFE ODAKLAN VE DOKUN!"

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: "Okçu Terminali", reward: score / 10, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "bowtie", title: "Okçu Terminali", description: "Hedefe odaklan ve ateş et!", buttonTitle: "BAŞLAT", onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            MoreGameTopBar(title: "Skor: \(score)", onFinish: { finished = true })
            Text("Kalan Ok: \(shotsLeft)")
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
            Text("Ateş Etmek İçin Ekrana Dokun!")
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
                    gameMessage = "TAM İSABET! 🎯"
                } else {
                    gameMessage = "ISKALADIN! 💨"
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
                    gameMessage = "SIRADAKİ ATIŞ..."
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
                gameMessage = "OKLAR YENİLENDİ!"
            }
        }
    }

    private func start() {
        score = 0
        finished = false
        shotsLeft = 5
        gameMessage = "HEDEFE ODAKLAN VE DOKUN!"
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
    @State private var difficulty: String? = nil
    @State private var tiles: [Int] = []
    @State private var moves = 0
    @State private var finished = false

    private var size: Int {
        switch difficulty {
        case "MEDIUM": return 4
        case "HARD": return 5
        default: return 3
        }
    }

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: "Görsel Yapboz", reward: score / 4, onClaim: claim)
            } else if difficulty == nil {
                difficultyView
            } else {
                puzzleView
            }
        }
    }

    private var difficultyView: some View {
        VStack(spacing: 16) {
            Spacer()
            Image(systemName: "puzzlepiece.fill")
                .font(.system(size: 48))
                .foregroundColor(.terminalGreen)
            Text("YAPBOZ ZORLUĞU SEÇ")
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(.terminalGreen)
            Spacer().frame(height: 12)
            Button("KOLAY (3x3)") { selectDifficulty("EASY") }
                .frame(maxWidth: 260)
                .frame(height: 48)
                .buttonStyle(.gameStart)
            Button("ORTA (4x4)") { selectDifficulty("MEDIUM") }
                .frame(maxWidth: 260)
                .frame(height: 48)
                .buttonStyle(.gameStart)
            Button("ZOR (5x5)") { selectDifficulty("HARD") }
                .frame(maxWidth: 260)
                .frame(height: 48)
                .buttonStyle(.gameStart)
            Button("İPTAL") { dismiss() }
                .font(.system(size: 14, weight: .semibold))
                .foregroundColor(.gray)
                .padding(.top, 8)
            Spacer()
        }
    }

    private var puzzleView: some View {
        VStack(spacing: 12) {
            Text("Hamle: \(moves)")
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.terminalGreen)
            LazyVGrid(columns: Array(repeating: GridItem(.fixed((min(UIScreen.main.bounds.width, 320) - CGFloat(size + 1) * 4) / CGFloat(size)), spacing: 4), count: size), spacing: 4) {
                ForEach(tiles.indices, id: \.self) { index in
                    let value = tiles[index]
                    if value != 0 {
                        Button {
                            moveTile(index)
                        } label: {
                            Text("\(value)")
                                .font(.system(size: size > 4 ? 14 : 18, weight: .bold))
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .frame(maxHeight: .infinity)
                                .background(Color.terminalGreen.opacity(0.2))
                                .overlay(RoundedRectangle(cornerRadius: 4).stroke(Color.terminalGreen, lineWidth: 1))
                        }
                    } else {
                        Color.black.opacity(0.1)
                    }
                }
            }
            .frame(width: min(UIScreen.main.bounds.width, 320), height: min(UIScreen.main.bounds.width, 320))
            .aspectRatio(1, contentMode: .fit)
            Spacer()
            Button("ZORLUĞU DEĞİŞTİR") { difficulty = nil }
                .font(.system(size: 12))
                .foregroundColor(.terminalGreen.opacity(0.7))
            Spacer()
        }
        .padding(.horizontal)
    }

    private func selectDifficulty(_ diff: String) {
        difficulty = diff
        isPlaying = true
        score = 0
        moves = 0
        finished = false
        let count = size * size
        let solved = Array((1..<count) + [0])
        var result = solved
        var emptyIdx = count - 1
        var lastSwap = count - 1
        for _ in 0..<(count * count * 10) {
            let row = emptyIdx / size
            let col = emptyIdx % size
            var candidates: [Int] = []
            if row > 0 { candidates.append(emptyIdx - size) }
            if row < size - 1 { candidates.append(emptyIdx + size) }
            if col > 0 { candidates.append(emptyIdx - 1) }
            if col < size - 1 { candidates.append(emptyIdx + 1) }
            candidates.removeAll { $0 == lastSwap }
            guard let next = candidates.randomElement() else { break }
            result[emptyIdx] = result[next]
            result[next] = 0
            lastSwap = emptyIdx
            emptyIdx = next
        }
        if result == solved {
            let row = emptyIdx / size
            let col = emptyIdx % size
            if row > 0 {
                result[emptyIdx] = result[emptyIdx - size]
                result[emptyIdx - size] = 0
            } else {
                result[emptyIdx] = result[emptyIdx + size]
                result[emptyIdx + size] = 0
            }
        }
        tiles = result
    }

    private func moveTile(_ index: Int) {
        let emptyIdx = tiles.firstIndex(of: 0) ?? 0
        let isNeighbor = (index == emptyIdx - 1 && emptyIdx % size != 0)
            || (index == emptyIdx + 1 && index % size != 0)
            || index == emptyIdx - size
            || index == emptyIdx + size
        if isNeighbor {
            tiles[emptyIdx] = tiles[index]
            tiles[index] = 0
            moves += 1
            if tiles == Array((1..<(size * size)) + [0]) {
                let baseScore = size == 5 ? 200 : size == 4 ? 150 : 100
                score = max(20, baseScore - moves)
                finished = true
            }
        }
    }

    private func claim() {
        isPlaying = false
        finished = false
        difficulty = nil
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
                MoreGameResultView(score: score, gameTitle: gameOver ? "Süre Bitti!" : "Labirent Serüveni", reward: score / 5, onClaim: claim)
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
            Text("LABİRENT ZORLUĞU SEÇ")
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(.terminalGreen)
            Spacer().frame(height: 12)
            Button("KOLAY") { selectDifficulty("EASY") }
                .frame(maxWidth: 240)
                .frame(height: 48)
                .buttonStyle(.gameStart)
            Button("ORTA") { selectDifficulty("MEDIUM") }
                .frame(maxWidth: 240)
                .frame(height: 48)
                .buttonStyle(.gameStart)
            Button("ZOR") { selectDifficulty("HARD") }
                .frame(maxWidth: 240)
                .frame(height: 48)
                .buttonStyle(.gameStart)
            Button("İPTAL") { dismiss() }
                .font(.system(size: 14, weight: .semibold))
                .foregroundColor(.gray)
                .padding(.top, 8)
            Spacer()
        }
    }

    private var gameView: some View {
        VStack(spacing: 8) {
            MoreGameTopBar(
                title: "Puan: \(score)",
                timerText: "Süre: \(timeLeft)",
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
                MoreGameResultView(score: score, gameTitle: finished ? "Farkı Bul (LVL \(level))" : "Süre Bitti!", reward: score / 4, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "magnifyingglass", title: "Farkı Bul", description: "Karışık sembollerin arasındaki farklı olanı bul.", buttonTitle: "BAŞLAT", onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 10) {
            MoreGameTopBar(
                title: "SEVİYE: \(level)",
                timerText: "SÜRE: \(timeLeft)",
                timerUrgent: timeLeft < 7,
                onFinish: { finished = true }
            )
            HStack {
                Text("Puan: \(score)")
                    .font(.system(size: 12))
                    .foregroundColor(.dimText)
                Spacer()
            }
            .padding(.horizontal, 12)
            Text("Farklı olan sembolü bul!")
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
                MoreGameResultView(score: score, gameTitle: "Hafıza Matrisi (LVL \(level))", reward: score / 5, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "square.grid.2x2", title: "Hafıza Matrisi", description: "Yeşil karelerin yerini hatırla ve seç.", buttonTitle: "BAŞLAT", onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            MoreGameTopBar(
                title: "SEVİYE: \(level)",
                timerText: state == .playing ? "SÜRE: \(timeLeft)" : nil,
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
                Button("BAŞLAT") { state = .showing }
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
        case .preview: return "HAZIR MISIN?"
        case .showing: return "YEŞİL KARELERİ HATIRLA!"
        case .playing: return "KARELERİ SEÇ!"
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
                MoreGameResultView(score: score, gameTitle: "Bardak Bulmacası", reward: score / 5, onClaim: claim)
            } else if !isPlaying {
                MoreGameIntroView(icon: "basketball.fill", title: "Bardak Bulmacası", description: "Topun hangi bardakta olduğunu takip et.", buttonTitle: "BAŞLAT", onStart: start)
            } else {
                gameView
            }
        }
    }

    private var gameView: some View {
        VStack(spacing: 12) {
            HStack {
                Spacer()
                Button("BİTİR") { finished = true }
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
                Button("KARIŞTIR") { shuffle() }
                    .buttonStyle(.gameStart)
            } else if state == .result {
                Text(selectedCupIndex == ballCupIndex ? "HARİKA! DOĞRU BARDAK! 🏆" : "ÜZGÜNÜM, YANLIŞ TERCİH! ❌")
                    .font(.system(size: 18, weight: .black))
                    .foregroundColor(selectedCupIndex == ballCupIndex ? .terminalGreen : .accentRed)
                    .multilineTextAlignment(.center)
                Button("DEVAM ET") {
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
        case .preview: return "TOPU UNUTMA!"
        case .shuffling: return "DİKKATLE TAKİP ET..."
        case .guessing: return "TOP HANGİ BARDAKTA?"
        case .result: return "SONUÇ"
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
