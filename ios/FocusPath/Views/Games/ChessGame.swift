import SwiftUI

enum ChessColor: String, Sendable {
    case white, black

    var opposite: ChessColor { self == .white ? .black : .white }
}

enum ChessKind: String, Sendable {
    case pawn, knight, bishop, rook, queen, king

    var value: Int {
        switch self {
        case .pawn: return 100
        case .knight: return 320
        case .bishop: return 330
        case .rook: return 500
        case .queen: return 900
        case .king: return 20000
        }
    }

    func symbol(for color: ChessColor) -> String {
        switch (self, color) {
        case (.king, .white): return "♔"
        case (.queen, .white): return "♕"
        case (.rook, .white): return "♖"
        case (.bishop, .white): return "♗"
        case (.knight, .white): return "♘"
        case (.pawn, .white): return "♙"
        case (.king, .black): return "♚"
        case (.queen, .black): return "♛"
        case (.rook, .black): return "♜"
        case (.bishop, .black): return "♝"
        case (.knight, .black): return "♞"
        case (.pawn, .black): return "♟"
        }
    }
}

struct ChessPiece: Equatable, Sendable {
    let color: ChessColor
    let kind: ChessKind

    var symbol: String { kind.symbol(for: color) }
}

struct ChessState: Equatable, Sendable {
    var board: [ChessPiece?]
    var whiteKingSide: Bool
    var whiteQueenSide: Bool
    var blackKingSide: Bool
    var blackQueenSide: Bool
    var enPassant: Int?

    static func initial() -> ChessState {
        ChessState(
            board: ChessEngine.initialBoard(),
            whiteKingSide: true,
            whiteQueenSide: true,
            blackKingSide: true,
            blackQueenSide: true,
            enPassant: nil
        )
    }
}

enum ChessEngine {
    static func initialBoard() -> [ChessPiece?] {
        var board = [ChessPiece?](repeating: nil, count: 64)
        let back: [ChessKind] = [.rook, .knight, .bishop, .queen, .king, .bishop, .knight, .rook]
        for column in 0..<8 {
            board[column] = ChessPiece(color: .black, kind: back[column])
            board[8 + column] = ChessPiece(color: .black, kind: .pawn)
            board[48 + column] = ChessPiece(color: .white, kind: .pawn)
            board[56 + column] = ChessPiece(color: .white, kind: back[column])
        }
        return board
    }

    static func row(_ index: Int) -> Int { index / 8 }
    static func col(_ index: Int) -> Int { index % 8 }

    static func inside(_ row: Int, _ col: Int) -> Bool {
        row >= 0 && row < 8 && col >= 0 && col < 8
    }

    static func attackSquares(_ board: [ChessPiece?], from index: Int) -> [Int] {
        guard let piece = board[index] else { return [] }
        var result: [Int] = []
        let r = row(index)
        let c = col(index)

        switch piece.kind {
        case .pawn:
            let direction = piece.color == .white ? -1 : 1
            for dc in [-1, 1] where inside(r + direction, c + dc) {
                result.append((r + direction) * 8 + c + dc)
            }
        case .knight:
            for (dr, dc) in [(-2, -1), (-2, 1), (-1, -2), (-1, 2), (1, -2), (1, 2), (2, -1), (2, 1)] where inside(r + dr, c + dc) {
                result.append((r + dr) * 8 + c + dc)
            }
        case .king:
            for dr in -1...1 {
                for dc in -1...1 where !(dr == 0 && dc == 0) {
                    if inside(r + dr, c + dc) { result.append((r + dr) * 8 + c + dc) }
                }
            }
        case .bishop, .rook, .queen:
            var directions: [(Int, Int)] = []
            if piece.kind != .rook { directions += [(-1, -1), (-1, 1), (1, -1), (1, 1)] }
            if piece.kind != .bishop { directions += [(-1, 0), (1, 0), (0, -1), (0, 1)] }
            for (dr, dc) in directions {
                var rr = r + dr
                var cc = c + dc
                while inside(rr, cc) {
                    result.append(rr * 8 + cc)
                    if board[rr * 8 + cc] != nil { break }
                    rr += dr
                    cc += dc
                }
            }
        }
        return result
    }

    static func isAttacked(_ board: [ChessPiece?], square: Int, by color: ChessColor) -> Bool {
        for index in 0..<64 {
            guard let piece = board[index], piece.color == color else { continue }
            if attackSquares(board, from: index).contains(square) { return true }
        }
        return false
    }

    static func castlingTargets(_ state: ChessState, kingIndex index: Int) -> [Int] {
        let board = state.board
        guard let king = board[index], king.kind == .king else { return [] }
        let homeRow = king.color == .white ? 7 : 0
        guard row(index) == homeRow, col(index) == 4 else { return [] }
        let enemy = king.color.opposite
        guard !inCheck(board, color: king.color) else { return [] }

        var result: [Int] = []
        let kingSideAllowed = king.color == .white ? state.whiteKingSide : state.blackKingSide
        let queenSideAllowed = king.color == .white ? state.whiteQueenSide : state.blackQueenSide

        if kingSideAllowed,
           let rook = board[homeRow * 8 + 7], rook.kind == .rook, rook.color == king.color,
           board[homeRow * 8 + 5] == nil, board[homeRow * 8 + 6] == nil,
           !isAttacked(board, square: homeRow * 8 + 5, by: enemy),
           !isAttacked(board, square: homeRow * 8 + 6, by: enemy) {
            result.append(homeRow * 8 + 6)
        }
        if queenSideAllowed,
           let rook = board[homeRow * 8], rook.kind == .rook, rook.color == king.color,
           board[homeRow * 8 + 1] == nil, board[homeRow * 8 + 2] == nil, board[homeRow * 8 + 3] == nil,
           !isAttacked(board, square: homeRow * 8 + 3, by: enemy),
           !isAttacked(board, square: homeRow * 8 + 2, by: enemy) {
            result.append(homeRow * 8 + 2)
        }
        return result
    }

    static func pseudoMoves(_ state: ChessState, from index: Int) -> [Int] {
        let board = state.board
        guard let piece = board[index] else { return [] }
        var result: [Int] = []
        let r = row(index)
        let c = col(index)

        switch piece.kind {
        case .pawn:
            let direction = piece.color == .white ? -1 : 1
            let startRow = piece.color == .white ? 6 : 1
            let one = r + direction
            if inside(one, c), board[one * 8 + c] == nil {
                result.append(one * 8 + c)
                let two = r + 2 * direction
                if r == startRow, inside(two, c), board[two * 8 + c] == nil {
                    result.append(two * 8 + c)
                }
            }
            for dc in [-1, 1] where inside(one, c + dc) {
                let target = one * 8 + c + dc
                if let other = board[target], other.color != piece.color {
                    result.append(target)
                } else if board[target] == nil, state.enPassant == target {
                    result.append(target)
                }
            }
        case .knight:
            for (dr, dc) in [(-2, -1), (-2, 1), (-1, -2), (-1, 2), (1, -2), (1, 2), (2, -1), (2, 1)] where inside(r + dr, c + dc) {
                let target = (r + dr) * 8 + c + dc
                if let other = board[target], other.color == piece.color { continue }
                result.append(target)
            }
        case .king:
            for dr in -1...1 {
                for dc in -1...1 where !(dr == 0 && dc == 0) {
                    guard inside(r + dr, c + dc) else { continue }
                    let target = (r + dr) * 8 + c + dc
                    if let other = board[target], other.color == piece.color { continue }
                    result.append(target)
                }
            }
            result += castlingTargets(state, kingIndex: index)
        case .bishop, .rook, .queen:
            var directions: [(Int, Int)] = []
            if piece.kind != .rook { directions += [(-1, -1), (-1, 1), (1, -1), (1, 1)] }
            if piece.kind != .bishop { directions += [(-1, 0), (1, 0), (0, -1), (0, 1)] }
            for (dr, dc) in directions {
                var rr = r + dr
                var cc = c + dc
                while inside(rr, cc) {
                    let target = rr * 8 + cc
                    if let other = board[target] {
                        if other.color != piece.color { result.append(target) }
                        break
                    }
                    result.append(target)
                    rr += dr
                    cc += dc
                }
            }
        }
        return result
    }

    static func apply(_ state: ChessState, from: Int, to: Int) -> ChessState {
        var next = state
        guard var piece = next.board[from] else { return next }
        let movingColor = piece.color
        let fromRow = row(from)
        let fromCol = col(from)
        let toRow = row(to)
        let toCol = col(to)

        next.board[from] = nil

        if piece.kind == .pawn, toCol != fromCol, next.board[to] == nil, state.enPassant == to {
            let capturedRow = movingColor == .white ? toRow + 1 : toRow - 1
            next.board[capturedRow * 8 + toCol] = nil
        }

        if piece.kind == .king, abs(toCol - fromCol) == 2 {
            let homeRow = movingColor == .white ? 7 : 0
            if toCol == 6 {
                next.board[homeRow * 8 + 5] = next.board[homeRow * 8 + 7]
                next.board[homeRow * 8 + 7] = nil
            } else if toCol == 2 {
                next.board[homeRow * 8 + 3] = next.board[homeRow * 8]
                next.board[homeRow * 8] = nil
            }
        }

        if piece.kind == .pawn, abs(toRow - fromRow) == 2 {
            next.enPassant = ((fromRow + toRow) / 2) * 8 + fromCol
        } else {
            next.enPassant = nil
        }

        if piece.kind == .pawn, toRow == 0 || toRow == 7 {
            piece = ChessPiece(color: piece.color, kind: .queen)
        }
        next.board[to] = piece

        if piece.kind == .king {
            if movingColor == .white {
                next.whiteKingSide = false
                next.whiteQueenSide = false
            } else {
                next.blackKingSide = false
                next.blackQueenSide = false
            }
        }
        if piece.kind == .rook {
            if from == 63 { next.whiteKingSide = false }
            if from == 56 { next.whiteQueenSide = false }
            if from == 7 { next.blackKingSide = false }
            if from == 0 { next.blackQueenSide = false }
        }
        if to == 63 { next.whiteKingSide = false }
        if to == 56 { next.whiteQueenSide = false }
        if to == 7 { next.blackKingSide = false }
        if to == 0 { next.blackQueenSide = false }

        return next
    }

    static func kingIndex(_ board: [ChessPiece?], color: ChessColor) -> Int? {
        for index in 0..<64 {
            if let piece = board[index], piece.kind == .king, piece.color == color {
                return index
            }
        }
        return nil
    }

    static func inCheck(_ board: [ChessPiece?], color: ChessColor) -> Bool {
        guard let king = kingIndex(board, color: color) else { return false }
        for index in 0..<64 {
            guard let piece = board[index], piece.color != color else { continue }
            if attackSquares(board, from: index).contains(king) { return true }
        }
        return false
    }

    static func legalMoves(_ state: ChessState, from index: Int) -> [Int] {
        guard let piece = state.board[index] else { return [] }
        return pseudoMoves(state, from: index).filter { target in
            !inCheck(apply(state, from: index, to: target).board, color: piece.color)
        }
    }

    static func allLegalMoves(_ state: ChessState, color: ChessColor) -> [(Int, Int)] {
        var moves: [(Int, Int)] = []
        for index in 0..<64 {
            guard let piece = state.board[index], piece.color == color else { continue }
            for target in legalMoves(state, from: index) {
                moves.append((index, target))
            }
        }
        return moves
    }

    static func evaluate(_ board: [ChessPiece?]) -> Int {
        var total = 0
        for index in 0..<64 {
            guard let piece = board[index] else { continue }
            let sign = piece.color == .white ? 1 : -1
            let centerDistance = abs(row(index) - 3) + abs(col(index) - 3)
            total += sign * (piece.kind.value + (6 - centerDistance) * 2)
        }
        return total
    }

    static func minimax(_ state: ChessState, depth: Int, maximizing: Bool, alpha: Int, beta: Int) -> Int {
        if depth == 0 { return evaluate(state.board) }
        let color: ChessColor = maximizing ? .white : .black
        let moves = allLegalMoves(state, color: color)
        if moves.isEmpty {
            if inCheck(state.board, color: color) {
                return maximizing ? -100000 : 100000
            }
            return 0
        }
        var a = alpha
        var b = beta
        if maximizing {
            var best = Int.min
            for (from, to) in moves {
                let score = minimax(apply(state, from: from, to: to), depth: depth - 1, maximizing: false, alpha: a, beta: b)
                best = max(best, score)
                a = max(a, best)
                if b <= a { break }
            }
            return best
        } else {
            var best = Int.max
            for (from, to) in moves {
                let score = minimax(apply(state, from: from, to: to), depth: depth - 1, maximizing: true, alpha: a, beta: b)
                best = min(best, score)
                b = min(b, best)
                if b <= a { break }
            }
            return best
        }
    }

    static func bestMove(_ state: ChessState, for color: ChessColor, depth: Int) -> (Int, Int)? {
        let moves = allLegalMoves(state, color: color)
        guard !moves.isEmpty else { return nil }
        var bestScore = Int.max
        var candidates: [(Int, Int)] = []
        for (from, to) in moves {
            let score = minimax(
                apply(state, from: from, to: to),
                depth: depth - 1,
                maximizing: color == .black,
                alpha: Int.min / 2,
                beta: Int.max / 2
            )
            if score < bestScore {
                bestScore = score
                candidates = [(from, to)]
            } else if score == bestScore {
                candidates.append((from, to))
            }
        }
        return candidates.randomElement()
    }
}

enum ChessDifficulty: Int, CaseIterable {
    case easy = 1
    case medium = 2
    case hard = 3

    var label: String {
        switch self {
        case .easy: return L.tt("Kolay", "Easy")
        case .medium: return L.tt("Orta", "Medium")
        case .hard: return L.tt("Zor", "Hard")
        }
    }
}

struct ChessGameView: View {
    @Binding var score: Int
    @Binding var isPlaying: Bool
    @Environment(\.dismiss) private var dismiss
    @EnvironmentObject private var appVM: AppViewModel

    @State private var state = ChessState.initial()
    @State private var selected: Int? = nil
    @State private var targets: Set<Int> = []
    @State private var turn: ChessColor = .white
    @State private var finished = false
    @State private var isThinking = false
    @State private var lastMove: [Int] = []
    @State private var status = L.tt("Sıra sende", "Your turn")
    @State private var difficulty: ChessDifficulty = .medium
    @State private var outcome: MoreGameOutcome = .automatic

    private var board: [ChessPiece?] { state.board }

    private var checkedKingIndex: Int? {
        guard ChessEngine.inCheck(board, color: turn) else { return nil }
        return ChessEngine.kingIndex(board, color: turn)
    }

    var body: some View {
        VStack(spacing: 12) {
            if finished {
                MoreGameResultView(
                    score: score,
                    gameTitle: L.tt("Satranç", "Chess"),
                    reward: score / 2,
                    outcome: outcome,
                    onRetry: start,
                    onClaim: { dismiss() }
                )
            } else if !isPlaying {
                VStack(spacing: 16) {
                    Image(systemName: "crown.fill")
                        .font(.system(size: 48))
                        .foregroundColor(.terminalGreen)
                    Text(L.tt("Satranç", "Chess"))
                        .font(.system(size: 20, weight: .bold))
                        .foregroundColor(.white)
                    Text(L.tt("Beyaz taşlarla oyna, rakibin şahını mat et.", "Play as white and checkmate the opponent."))
                        .font(.system(size: 14))
                        .foregroundColor(.dimText)
                        .multilineTextAlignment(.center)

                    Text(L.tt("Zorluk", "Difficulty"))
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(.dimText)

                    HStack(spacing: 8) {
                        ForEach(ChessDifficulty.allCases, id: \.rawValue) { level in
                            Button {
                                difficulty = level
                            } label: {
                                Text(level.label)
                                    .font(.system(size: 13, weight: .bold))
                                    .foregroundColor(difficulty == level ? .black : .white)
                                    .padding(.horizontal, 16)
                                    .padding(.vertical, 9)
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
                            .cornerRadius(14)
                    }
                    .padding(.horizontal, 32)
                }
                .padding(.horizontal, 24)
            } else {
                gameView
            }
        }
        .padding(.top, 4)
    }

    private var gameView: some View {
        VStack(spacing: 10) {
            MoreGameTopBar(title: status, onFinish: { finished = true })

            GeometryReader { geo in
                let cell = geo.size.width / 8
                VStack(spacing: 0) {
                    ForEach(0..<8, id: \.self) { row in
                        HStack(spacing: 0) {
                            ForEach(0..<8, id: \.self) { col in
                                square(index: row * 8 + col, cell: cell)
                            }
                        }
                    }
                }
            }
            .aspectRatio(1, contentMode: .fit)
            .padding(.horizontal, 8)
            .overlay {
                if isThinking {
                    ProgressView()
                        .tint(.terminalGreen)
                }
            }

            Text(L.tt("Beyaz taşlar sende. Bir taşa dokun, sonra hedef kareye dokun.", "White pieces are yours. Tap a piece, then tap a target square."))
                .font(.system(size: 11))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 16)
        }
    }

    private func square(index: Int, cell: CGFloat) -> some View {
        let isLight = (ChessEngine.row(index) + ChessEngine.col(index)) % 2 == 0
        let piece = board[index]
        let isSelected = selected == index
        let isTarget = targets.contains(index)
        let wasLast = lastMove.contains(index)
        let isCheckedKing = checkedKingIndex == index

        return ZStack {
            Rectangle()
                .fill(isCheckedKing
                      ? Color.accentRed
                      : (isLight
                         ? Color(red: 0.74, green: 0.82, blue: 0.76)
                         : Color(red: 0.13, green: 0.23, blue: 0.19)))

            if wasLast {
                Rectangle().fill(Color.accentYellow.opacity(0.25))
            }
            if isSelected {
                Rectangle().fill(Color.accentCyan.opacity(0.35))
            }
            if isTarget {
                if piece == nil {
                    Circle()
                        .fill(Color.accentCyan.opacity(0.55))
                        .frame(width: cell * 0.22, height: cell * 0.22)
                } else {
                    Circle()
                        .stroke(Color.accentCyan, lineWidth: 2)
                        .padding(2)
                }
            }
            if let piece {
                Text(piece.symbol)
                    .font(.system(size: cell * 0.66))
                    .foregroundColor(piece.color == .white
                                     ? Color(white: 0.99)
                                     : Color(red: 0.05, green: 0.09, blue: 0.07))
                    .shadow(color: .black.opacity(0.45), radius: 1)
            }
        }
        .frame(width: cell, height: cell)
        .contentShape(Rectangle())
        .onTapGesture { handleTap(index) }
    }

    private func handleTap(_ index: Int) {
        guard isPlaying, !finished, !isThinking, turn == .white else { return }

        if let current = selected {
            if targets.contains(index) {
                performPlayerMove(from: current, to: index)
                return
            }
            if current == index {
                selected = nil
                targets = []
                return
            }
        }

        if let piece = board[index], piece.color == .white {
            selected = index
            targets = Set(ChessEngine.legalMoves(state, from: index))
            NotificationService.shared.haptic(.light)
        } else {
            selected = nil
            targets = []
        }
    }

    private func performPlayerMove(from: Int, to: Int) {
        state = ChessEngine.apply(state, from: from, to: to)
        lastMove = [from, to]
        selected = nil
        targets = []
        turn = .black
        GameCelebration.shared.playMove()
        NotificationService.shared.haptic(.medium)
        evaluatePosition()
    }

    private func evaluatePosition() {
        let moves = ChessEngine.allLegalMoves(state, color: turn)
        let checked = ChessEngine.inCheck(state.board, color: turn)

        if moves.isEmpty {
            if checked {
                if turn == .black {
                    score = 100
                    outcome = .win
                    status = L.tt("ŞAH MAT! KAZANDIN", "CHECKMATE! YOU WON")
                    GameCelebration.shared.celebrate()
                } else {
                    outcome = .lose
                    status = L.tt("ŞAH MAT! KAYBETTİN", "CHECKMATE! YOU LOST")
                }
            } else {
                outcome = .draw
                status = L.tt("PAT! BERABERE", "STALEMATE! DRAW")
            }
            finished = true
            isPlaying = false
            return
        }

        if checked {
            status = turn == .white ? L.tt("ŞAH! Sıra sende", "CHECK! Your turn") : L.tt("ŞAH!", "CHECK!")
        } else {
            status = turn == .white ? L.tt("Sıra sende", "Your turn") : L.tt("Rakip düşünüyor...", "Opponent is thinking...")
        }

        if turn == .black {
            runAI()
        }
    }

    private func runAI() {
        isThinking = true
        let snapshot = state
        Task {
            try? await Task.sleep(nanoseconds: 3_000_000_000)
            let move = await Task.detached(priority: .userInitiated) {
                ChessEngine.bestMove(snapshot, for: .black, depth: difficulty.rawValue)
            }.value
            await MainActor.run {
                isThinking = false
                guard let move else { return }
                state = ChessEngine.apply(state, from: move.0, to: move.1)
                lastMove = [move.0, move.1]
                GameCelebration.shared.playMove()
                turn = .white
                NotificationService.shared.haptic(.light)
                evaluatePosition()
            }
        }
    }

    private func start() {
        state = ChessState.initial()
        selected = nil
        targets = []
        lastMove = []
        turn = .white
        finished = false
        score = 0
        outcome = .automatic
        isPlaying = true
        status = L.tt("Sıra sende", "Your turn")
    }
}
