import Foundation
import AVFoundation

final class PageFlipSound {
    static let shared = PageFlipSound()

    private var player: AVAudioPlayer?

    private init() {
        guard let url = Bundle.main.url(forResource: "page_flip", withExtension: "wav") else { return }
        player = try? AVAudioPlayer(contentsOf: url)
        player?.volume = 0.6
        player?.prepareToPlay()
    }

    func play() {
        let session = AVAudioSession.sharedInstance()
        if session.category == .soloAmbient {
            try? session.setCategory(.ambient, options: [.mixWithOthers])
        }
        player?.currentTime = 0
        player?.play()
    }
}
