import SwiftUI

struct ConfettiView: View {
    @State private var pieces: [Piece] = ConfettiView.makePieces()
    @State private var animate = false

    private struct Piece: Identifiable {
        let id = UUID()
        let x: CGFloat
        let delay: Double
        let duration: Double
        let size: CGFloat
        let color: Color
        let rotation: Double
        let drift: CGFloat
    }

    var body: some View {
        GeometryReader { geo in
            ZStack {
                ForEach(pieces) { piece in
                    RoundedRectangle(cornerRadius: 1.5)
                        .fill(piece.color)
                        .frame(width: piece.size, height: piece.size * 0.45)
                        .rotationEffect(.degrees(animate ? piece.rotation + 540 : piece.rotation))
                        .position(
                            x: piece.x * geo.size.width + (animate ? piece.drift : 0),
                            y: animate ? geo.size.height + 60 : -60
                        )
                        .animation(
                            .easeIn(duration: piece.duration).delay(piece.delay),
                            value: animate
                        )
                }
            }
            .clipped()
        }
        .allowsHitTesting(false)
        .onAppear { animate = true }
    }

    private static func makePieces() -> [Piece] {
        let colors: [Color] = [
            .terminalGreen,
            .accentCyan,
            .accentYellow,
            Color(red: 1.0, green: 0.843, blue: 0.0),
            Color(red: 0.898, green: 0.451, blue: 0.451),
            .white
        ]
        return (0..<70).map { _ in
            Piece(
                x: CGFloat.random(in: 0.02...0.98),
                delay: Double.random(in: 0...0.35),
                duration: Double.random(in: 1.1...1.9),
                size: CGFloat.random(in: 6...12),
                color: colors.randomElement() ?? .terminalGreen,
                rotation: Double.random(in: 0...360),
                drift: CGFloat.random(in: -60...60)
            )
        }
    }
}
