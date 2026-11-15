import Foundation
import AVFoundation
import SwiftUI

final class AudioService: ObservableObject {
    static let shared = AudioService()

    @Published var currentSound: AmbientSound? = nil
    @Published var isPlaying = false
    @Published var volume: Float = 0.4

    private var audioPlayer: AVAudioPlayer?
    private var audioSession: AVAudioSession {
        AVAudioSession.sharedInstance()
    }

    private init() {}

    enum AmbientSound: String, CaseIterable, Identifiable {
        case lofi = "lofi"
        case chill = "chill"
        case zen = "zen"
        case rain = "rain"
        case fireplace = "fireplace"

        var id: String { rawValue }

        var displayName: String {
            switch self {
            case .lofi: return L.tt("Lofi Focus", "Lofi Focus")
            case .chill: return L.tt("Chill Out", "Chill Out")
            case .zen: return L.tt("Deep Zen", "Deep Zen")
            case .rain: return L.tt("Rainy Mood", "Rainy Mood")
            case .fireplace: return L.tt("Fireplace", "Fireplace")
            }
        }

        var icon: String {
            switch self {
            case .lofi: return "🎧"
            case .chill: return "☕"
            case .zen: return "🧠"
            case .rain: return "🌧️"
            case .fireplace: return "🔥"
            }
        }

        var color: Color {
            switch self {
            case .lofi: return .accentCyan
            case .chill: return .accentYellow
            case .zen: return .accentBlue
            case .rain: return .accentBlue
            case .fireplace: return .accentRed
            }
        }
    }

    func play(_ sound: AmbientSound) {
        do {
            try audioSession.setCategory(.playback, mode: .default, options: [.mixWithOthers])
            try audioSession.setActive(true)

            if let url = Bundle.main.url(forResource: sound.rawValue, withExtension: "mp3") {
                audioPlayer = try AVAudioPlayer(contentsOf: url)
                audioPlayer?.numberOfLoops = -1
                audioPlayer?.volume = volume
                audioPlayer?.prepareToPlay()
                audioPlayer?.play()
                currentSound = sound
                isPlaying = true
            } else {
                try audioSession.setActive(false)
            }
        } catch {
            print("AudioService error: \(error)")
        }
    }

    func stop() {
        audioPlayer?.stop()
        audioPlayer = nil
        currentSound = nil
        isPlaying = false
        try? audioSession.setActive(false, options: .notifyOthersOnDeactivation)
    }

    func toggle(_ sound: AmbientSound) {
        if currentSound == sound && isPlaying {
            stop()
        } else {
            audioPlayer?.stop()
            audioPlayer = nil
            isPlaying = false
            play(sound)
        }
    }

    func setVolume(_ vol: Float) {
        volume = vol
        audioPlayer?.volume = vol
    }
}
