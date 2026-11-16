import Foundation
import AVFoundation
import SwiftUI

@MainActor
final class GameCelebration: ObservableObject {
    static let shared = GameCelebration()

    @Published private(set) var token = 0

    private var engine: AVAudioEngine?
    private var player: AVAudioPlayerNode?
    private var buffer: AVAudioPCMBuffer?
    private var movePlayer: AVAudioPlayerNode?
    private var moveBuffer: AVAudioPCMBuffer?

    private init() {}

    func celebrate() {
        token &+= 1
        playApplause()
    }

    func playMove() {
        let session = AVAudioSession.sharedInstance()
        if session.category != .playback && session.category != .ambient {
            try? session.setCategory(.ambient, options: [.mixWithOthers])
        }
        try? session.setActive(true)

        if engine == nil { setupEngine() }
        guard let engine = engine, let movePlayer = movePlayer, let moveBuffer = moveBuffer else { return }
        if !engine.isRunning { try? engine.start() }
        movePlayer.stop()
        movePlayer.scheduleBuffer(moveBuffer, at: nil, options: [], completionHandler: nil)
        movePlayer.play()
    }

    private func playApplause() {
        let session = AVAudioSession.sharedInstance()
        if session.category != .playback && session.category != .ambient {
            try? session.setCategory(.ambient, options: [.mixWithOthers])
        }
        try? session.setActive(true)

        if engine == nil { setupEngine() }
        guard let engine = engine, let player = player, let buffer = buffer else { return }
        if !engine.isRunning { try? engine.start() }
        player.stop()
        player.scheduleBuffer(buffer, at: nil, options: [], completionHandler: nil)
        player.play()
    }

    private func setupEngine() {
        let engine = AVAudioEngine()
        let player = AVAudioPlayerNode()
        guard let format = AVAudioFormat(standardFormatWithSampleRate: 44_100, channels: 1) else { return }
        engine.attach(player)
        engine.connect(player, to: engine.mainMixerNode, format: format)
        engine.mainMixerNode.outputVolume = 0.9
        let movePlayer = AVAudioPlayerNode()
        engine.attach(movePlayer)
        engine.connect(movePlayer, to: engine.mainMixerNode, format: format)
        self.engine = engine
        self.player = player
        self.buffer = Self.makeApplauseBuffer(format: format)
        self.movePlayer = movePlayer
        self.moveBuffer = Self.makeMoveBuffer(format: format)
    }

    private static func makeMoveBuffer(format: AVAudioFormat) -> AVAudioPCMBuffer? {
        let sampleRate = format.sampleRate
        let duration = 0.09
        let frameCount = AVAudioFrameCount(sampleRate * duration)
        guard let buffer = AVAudioPCMBuffer(pcmFormat: format, frameCapacity: frameCount),
              let channel = buffer.floatChannelData?[0] else { return nil }
        buffer.frameLength = frameCount

        let total = Int(frameCount)
        var rng = SystemRandomNumberGenerator()
        var previous = Float(0)
        for index in 0..<total {
            let progress = Float(index) / Float(total)
            let attack = min(1, progress * 60)
            let decay = expf(-progress * 14)
            let tone = sinf(2 * .pi * 420 * Float(index) / Float(sampleRate))
            let noise = Float.random(in: -1...1, using: &rng)
            let filtered = noise - previous * 0.7
            previous = noise
            channel[index] = (tone * 0.45 + filtered * 0.55) * attack * decay * 0.5
        }
        return buffer
    }

    private static func makeApplauseBuffer(format: AVAudioFormat) -> AVAudioPCMBuffer? {
        let sampleRate = format.sampleRate
        let duration = 1.7
        let frameCount = AVAudioFrameCount(sampleRate * duration)
        guard let buffer = AVAudioPCMBuffer(pcmFormat: format, frameCapacity: frameCount),
              let channel = buffer.floatChannelData?[0] else { return nil }
        buffer.frameLength = frameCount

        let total = Int(frameCount)
        for index in 0..<total { channel[index] = 0 }

        var rng = SystemRandomNumberGenerator()
        var time = 0.04
        while time < duration - 0.2 {
            let start = Int(time * sampleRate)
            let length = Int(Double.random(in: 0.02...0.05, using: &rng) * sampleRate)
            let amplitude = Float.random(in: 0.25...0.6, using: &rng)
            var previous = Float(0)
            for offset in 0..<length {
                let index = start + offset
                if index >= total { break }
                let progress = Float(offset) / Float(length)
                let attack = min(1, progress * 12)
                let decay = expf(-progress * 6.5)
                let noise = Float.random(in: -1...1, using: &rng)
                let filtered = noise - previous * 0.85
                previous = noise
                channel[index] += filtered * amplitude * attack * decay
            }
            time += Double.random(in: 0.012...0.055, using: &rng)
        }

        var peak: Float = 0
        for index in 0..<total { peak = max(peak, abs(channel[index])) }
        if peak > 0 {
            let gain = 0.85 / peak
            for index in 0..<total { channel[index] *= gain }
        }
        return buffer
    }
}
