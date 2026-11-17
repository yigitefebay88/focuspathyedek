import SwiftUI

struct QuickSumGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @State private var level = 0
    @State private var cells: [Int] = []
    @State private var target = 0
    @State private var path: [Int] = []
    @State private var timeLeft = 45
    @State private var started = false
    @State private var finished = false
    @State private var difficulty: String? = nil
    @State private var outcome: MoreGameOutcome = .automatic
    @State private var showLike = false
    @State private var timer: Timer?

    private var configs: [(size: Int, length: Int, seconds: Int)] {
        switch difficulty {
        case "EASY": return [(4, 3, 45), (4, 3, 40), (4, 4, 40)]
        case "HARD": return [(5, 5, 30), (5, 5, 28), (5, 6, 25)]
        default: return [(4, 4, 40), (5, 4, 35), (5, 4, 35)]
        }
    }

    private var size: Int { configs[level].size }
    private var currentSum: Int { path.reduce(0) { $0 + cells[$1] } }

    var body: some View {
        Group {
            if finished {
                MoreGameResultView(score: score, gameTitle: L.tt("Hızlı Toplama", "Quick Sum"), reward: score / 5, outcome: outcome, onRetry: start, onClaim: claim)
            } else if !started {
                introView
            } else {
                gameView
            }
        }
        .onDisappear { timer?.invalidate() }
    }

    private var introView: some View {
        VStack(spacing: 10) {
            Spacer()
            Image(systemName: "plus.circle.fill")
                .font(.system(size: 48))
                .foregroundColor(.accentBlue)
            Text(L.tt("HIZLI TOPLAMA", "QUICK SUM"))
                .font(.system(size: 20, weight: .black))
                .foregroundColor(.terminalGreen)
            Text(L.tt("Komşu sayıları birbirine bağla, hedef toplamı en uzun zincirle bul.", "Chain neighboring numbers and reach the target with the longest chain."))
                .font(.system(size: 12))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 24)
            Spacer().frame(height: 8)
            Text(L.tt("ZORLUK SEÇ", "CHOOSE DIFFICULTY"))
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(.terminalGreen)
            ForEach([("KOLAY", "EASY"), ("ORTA", "MEDIUM"), ("ZOR", "HARD")], id: \.1) { label, key in
                Button {
                    difficulty = key
                } label: {
                    Text(L.tt(label, key))
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(difficulty == key ? .black : .white)
                        .frame(maxWidth: 260)
                        .frame(height: 44)
                        .background(difficulty == key ? Color.terminalGreen : Color.terminalGreen.opacity(0.25))
                        .clipShape(RoundedRectangle(cornerRadius: 8))
                }
            }
            Spacer().frame(height: 8)
            ForEach(configs.indices, id: \.self) { i in
                Text(L.f("SEVİYE %d: %dx%d · %d sayı · %d sn", "LEVEL %d: %dx%d · %d numbers · %d s", i + 1, configs[i].size, configs[i].size, configs[i].length, configs[i].seconds))
                    .font(.system(size: 11))
                    .foregroundColor(.terminalGreen.opacity(0.8))
            }
            Spacer().frame(height: 12)
            Button(L.tt("BAŞLAT", "START")) { start() }
                .frame(maxWidth: 260)
                .frame(height: 48)
                .buttonStyle(.gameStart)
                .disabled(difficulty == nil)
                .opacity(difficulty == nil ? 0.4 : 1)
            Button(L.tt("İPTAL", "CANCEL")) { claim() }
                .font(.system(size: 14, weight: .semibold))
                .foregroundColor(.gray)
                .padding(.top, 8)
            Spacer()
        }
    }

    private var gameView: some View {
        let cell = (min(UIScreen.main.bounds.width, 320) - CGFloat(size + 1) * 6) / CGFloat(size)
        return ZStack {
        VStack(spacing: 10) {
            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(L.f("SEVİYE %d/%d", "LEVEL %d/%d", level + 1, configs.count))
                        .font(.system(size: 15, weight: .black))
                        .foregroundColor(.terminalGreen)
                    Text(L.f("SKOR: %d", "SCORE: %d", score))
                        .font(.system(size: 11))
                        .foregroundColor(.dimText)
                }
                Spacer()
                Text(L.f("⏳ %d", "⏳ %d", timeLeft))
                    .font(.system(size: 18, weight: .black))
                    .foregroundColor(timeLeft < 8 ? .accentRed : .terminalGreen)
            }
            .padding(.horizontal, 16)

            Text(L.f("HEDEF: %d", "TARGET: %d", target))
                .font(.system(size: 26, weight: .black))
                .foregroundColor(.terminalGreen)
            Text(L.f("Toplam: %d / %d · Zincir: %d", "Sum: %d / %d · Chain: %d", currentSum, target, path.count))
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(currentSum == target ? .green : (currentSum > target ? .accentRed : .white))
            Text(L.tt("Komşu kutuya dokun. Son kutuya tekrar dokunursan geri alır.", "Tap a neighbor. Tap the last cell again to undo."))
                .font(.system(size: 11))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 16)

            LazyVGrid(columns: Array(repeating: GridItem(.fixed(cell), spacing: 6), count: size), spacing: 6) {
                ForEach(cells.indices, id: \.self) { index in
                    let inPath = path.contains(index)
                    let isLast = path.last == index
                    Button {
                        tap(index)
                    } label: {
                        Text("\(cells[index])")
                            .font(.system(size: size > 4 ? 16 : 20, weight: .bold))
                            .foregroundColor(isLast ? .black : .white)
                            .frame(width: cell, height: cell)
                            .background(isLast ? Color.terminalGreen : Color.terminalGreen.opacity(inPath ? 0.45 : 0.15))
                            .overlay(RoundedRectangle(cornerRadius: 8).stroke(Color.terminalGreen, lineWidth: inPath ? 2 : 1))
                            .clipShape(RoundedRectangle(cornerRadius: 8))
                    }
                }
            }
            Spacer()
            Button(L.tt("ZİNCİRİ TEMİZLE", "CLEAR CHAIN")) { path = [] }
                .font(.system(size: 12))
                .foregroundColor(.terminalGreen.opacity(0.8))
            Spacer()
        }
        .padding(.horizontal)
        if showLike {
            Circle()
                .fill(Color.green.opacity(0.92))
                .frame(width: 120, height: 120)
                .overlay(
                    Image(systemName: "hand.thumbsup.fill")
                        .font(.system(size: 56, weight: .bold))
                        .foregroundColor(.white)
                )
                .accessibilityIdentifier("likeBadge")
                .transition(.scale.combined(with: .opacity))
        }
        }
        .animation(.spring(response: 0.3, dampingFraction: 0.6), value: showLike)
    }

    private func tap(_ index: Int) {
        if path.last == index {
            path.removeLast()
            return
        }
        guard !path.contains(index) else { return }
        if let last = path.last {
            let r = last / size
            let c = last % size
            let adjacent = (index == last - size && r > 0)
                || (index == last + size && r < size - 1)
                || (index == last - 1 && c > 0)
                || (index == last + 1 && c < size - 1)
            guard adjacent else { return }
        }
        let next = path + [index]
        let sum = next.reduce(0) { $0 + cells[$1] }
        if sum > target {
            NotificationService.shared.haptic(.heavy)
            path = []
            return
        }
        path = next
        NotificationService.shared.haptic(.light)
        if sum == target {
            showLike = true
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.9) { showLike = false }
            score += next.count * 10 + timeLeft
            if level < configs.count - 1 {
                level += 1
                buildRound(level)
            } else {
                outcome = .win
                score += 100
                timer?.invalidate()
                finished = true
                GameCelebration.shared.celebrate()
            }
        }
    }

    private func buildRound(_ index: Int) {
        let size = configs[index].size
        let length = configs[index].length
        let grid = (0..<(size * size)).map { _ in Int.random(in: 1...9) }
        var built = [Int.random(in: 0..<(size * size))]
        while built.count < length {
            let cur = built.last!
            let r = cur / size
            let c = cur % size
            var nbrs: [Int] = []
            if r > 0 { nbrs.append(cur - size) }
            if r < size - 1 { nbrs.append(cur + size) }
            if c > 0 { nbrs.append(cur - 1) }
            if c < size - 1 { nbrs.append(cur + 1) }
            nbrs.removeAll { built.contains($0) }
            guard let next = nbrs.randomElement() else { break }
            built.append(next)
        }
        cells = grid
        target = built.reduce(0) { $0 + grid[$1] }
        path = []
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

    private func start() {
        score = 0
        level = 0
        outcome = .automatic
        finished = false
        started = true
        isPlaying = true
        buildRound(0)
    }

    private func claim() {
        timer?.invalidate()
        isPlaying = false
        finished = false
        started = false
    }
}
