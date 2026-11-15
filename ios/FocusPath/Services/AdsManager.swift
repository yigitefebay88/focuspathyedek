import Foundation
import UIKit
import GoogleMobileAds
import FirebaseFirestore

@MainActor
final class AdsManager: NSObject, ObservableObject {
    static let shared = AdsManager()

    private let releaseUnitID = "ca-app-pub-7737712979922293/2161775154"
    private let testUnitID = "ca-app-pub-3940256099942544/1033173712"

    private var adUnitID: String {
        #if DEBUG
        return testUnitID
        #else
        return releaseUnitID.contains("XXXX") ? testUnitID : releaseUnitID
        #endif
    }

    private(set) var enabled = true
    private(set) var cooldown: TimeInterval = 180
    private(set) var tabSwitchEvery = 6
    private(set) var startupGrace: TimeInterval = 60

    private var lastShownAt = Date.distantPast
    private let processStart = Date()
    private var gameCount = 0
    private let gameEvery = 2
    private let gameCooldown: TimeInterval = 30
    private var interstitial: InterstitialAd?
    private var isLoading = false
    private var isShowing = false

    private override init() {
        super.init()
    }

    func start() {
        MobileAds.shared.start { _ in
            Task { @MainActor in
                AdsManager.shared.loadAd()
            }
        }
        loadConfig()
    }

    func loadConfig() {
        guard AuthService.shared.isFirebaseConfigured else { return }
        Firestore.firestore().collection(FirestorePaths.Collection.appConfig).document("ads").getDocument { [weak self] snapshot, _ in
            guard let self, let data = snapshot?.data() else { return }
            Task { @MainActor in
                if let value = data["interstitial_enabled"] as? Bool {
                    self.enabled = value
                }
                if let value = data["cooldown_sec"] as? NSNumber {
                    self.cooldown = max(30, value.doubleValue)
                }
                if let value = data["tab_switch_every"] as? NSNumber {
                    self.tabSwitchEvery = max(2, value.intValue)
                }
                if let value = data["startup_grace_sec"] as? NSNumber {
                    self.startupGrace = value.doubleValue
                }
            }
        }
    }

    func loadAd() {
        guard interstitial == nil, !isLoading else { return }
        isLoading = true
        InterstitialAd.load(with: adUnitID, request: Request()) { [weak self] ad, _ in
            Task { @MainActor in
                guard let self else { return }
                self.isLoading = false
                guard let ad else {
                    try? await Task.sleep(nanoseconds: 15_000_000_000)
                    self.loadAd()
                    return
                }
                ad.fullScreenContentDelegate = self
                self.interstitial = ad
            }
        }
    }

    func onGameFinished(isPremium: Bool, isFocusActive: Bool) {
        gameCount += 1
        guard gameCount % gameEvery == 0 else { return }
        maybeShow(placement: "game_finished", isPremium: isPremium, isFocusActive: isFocusActive, cooldownOverride: gameCooldown)
    }

    func maybeShow(placement: String, isPremium: Bool, isFocusActive: Bool, cooldownOverride: TimeInterval? = nil, onDone: (() -> Void)? = nil) {
        let now = Date()
        let effectiveCooldown = cooldownOverride ?? cooldown
        guard enabled,
              !isPremium,
              !isFocusActive,
              !isShowing,
              now.timeIntervalSince(processStart) >= startupGrace,
              now.timeIntervalSince(lastShownAt) >= effectiveCooldown,
              let controller = Self.topViewController() else {
            onDone?()
            return
        }

        guard let ad = interstitial else {
            loadAd()
            onDone?()
            return
        }

        isShowing = true
        pendingCompletion = onDone
        ad.present(from: controller)
    }

    private var pendingCompletion: (() -> Void)?

    private static func topViewController() -> UIViewController? {
        let scene = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .first { $0.activationState == .foregroundActive }
        guard var controller = scene?.windows.first(where: { $0.isKeyWindow })?.rootViewController else {
            return nil
        }
        while let presented = controller.presentedViewController {
            controller = presented
        }
        return controller
    }
}

extension AdsManager: FullScreenContentDelegate {
    nonisolated func adWillPresentFullScreenContent(_ ad: FullScreenPresentingAd) {
        Task { @MainActor in
            AdsManager.shared.lastShownAt = Date()
        }
    }

    nonisolated func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) {
        Task { @MainActor in
            let manager = AdsManager.shared
            manager.isShowing = false
            manager.interstitial = nil
            manager.loadAd()
            let completion = manager.pendingCompletion
            manager.pendingCompletion = nil
            completion?()
        }
    }

    nonisolated func ad(_ ad: FullScreenPresentingAd, didFailToPresentFullScreenContentWithError error: Error) {
        Task { @MainActor in
            let manager = AdsManager.shared
            manager.isShowing = false
            manager.interstitial = nil
            manager.loadAd()
            let completion = manager.pendingCompletion
            manager.pendingCompletion = nil
            completion?()
        }
    }
}
