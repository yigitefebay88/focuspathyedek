import Foundation
import UIKit
import GoogleMobileAds
import UserMessagingPlatform
import AppTrackingTransparency
import FirebaseFirestore

@MainActor
final class AdsManager: NSObject, ObservableObject {
    static let shared = AdsManager()

    private let releaseUnitID = "ca-app-pub-7737712979922293/6249382290"
    private let testUnitID = "ca-app-pub-3940256099942544/1033173712"

    private var adUnitID: String {
        #if DEBUG
        return testUnitID
        #else
        return releaseUnitID.contains("XXXX") ? testUnitID : releaseUnitID
        #endif
    }

    private(set) var enabled = true
    /// UMP rıza durumu. false ise reklam isteği gönderilmez.
    private(set) var canRequestAds = true
    private(set) var cooldown: TimeInterval = 180
    private(set) var tabSwitchEvery = 6
    private(set) var startupGrace: TimeInterval = 60

    private var lastShownAt = Date.distantPast
    private let processStart = Date()
    private var gameCount = 0
    private let gameEvery = 2
    private let gameCooldown: TimeInterval = 30
    private var levelCount = 0
    private let levelEvery = 3
    private let levelCooldown: TimeInterval = 90
    private var interstitial: InterstitialAd?
    @Published private(set) var bannerReady = false
    private var isLoading = false
    private var isShowing = false

    private override init() {
        super.init()
    }

    private var started = false

    /// Reklam SDK'sını başlatır. Birden çok kez çağrılabilir; yalnızca ilki iş yapar.
    /// UMP rıza akışı SDK başlatmayı bloklamaz: pencere hazır olmadığı için form
    /// gösterilemezse eskiden hiçbir reklam yüklenmiyordu.
    func start() {
        guard !started else { return }
        started = true
        loadConfig()

        MobileAds.shared.start { _ in
            Task { @MainActor in
                NSLog("[AdMob] SDK hazir")
                AdsManager.shared.bannerReady = true
                AdsManager.shared.loadAd()
            }
        }

        // Rıza akışı ayrı yürür; tamamlanınca durumu tazeler.
        requestConsent { [weak self] in
            Task { @MainActor in
                guard let self else { return }
                NSLog("[AdMob] riza tamam, canRequestAds=%@", self.canRequestAds ? "true" : "false")
                self.bannerReady = self.canRequestAds
                self.loadAd()
            }
        }

        // Rıza geri çağrısı hiç gelmezse banner'ların sonsuza kadar gizli kalmaması için
        // kısa bir bekleme sonrası yüklemeye devam et.
        Task { @MainActor in
            try? await Task.sleep(nanoseconds: 5_000_000_000)
            if !AdsManager.shared.bannerReady {
                NSLog("[AdMob] riza zaman asimi, banner yine de aciliyor")
                AdsManager.shared.bannerReady = true
                AdsManager.shared.loadAd()
            }
        }
    }

    /// Pencere hazır olduğunda çağrılır: SDK başlamamışsa başlatır, banner hâlâ
    /// kapalıysa yeniden dener. `start()` tekrar çağrılabilir olduğu için güvenli.
    func ensureStarted() {
        if !started {
            start()
            return
        }
        if !bannerReady {
            bannerReady = true
            loadAd()
        }
    }

    // MARK: - Gizlilik akışı (UMP rıza formu + ATT)

    /// Google UMP ile GDPR/AB rızasını toplar, gerekiyorsa formu gösterir.
    private func requestConsent(completion: @escaping () -> Void) {
        let parameters = RequestParameters()
        parameters.isTaggedForUnderAgeOfConsent = false

        ConsentInformation.shared.requestConsentInfoUpdate(with: parameters) { [weak self] error in
            guard error == nil else {
                // Bilgi güncellenemezse reklamları tamamen kapatma; kişiselleştirilmemiş
                // isteklerle devam et. Aksi halde tek bir ağ hatası tüm reklamları susturuyordu.
                NSLog("[AdMob] riza bilgisi alinamadi: %@", error?.localizedDescription ?? "-")
                Task { @MainActor in self?.canRequestAds = true }
                completion()
                return
            }

            Task { @MainActor in
                self?.canRequestAds = ConsentInformation.shared.canRequestAds
            }

            ConsentForm.loadAndPresentIfRequired(from: Self.topViewController()) { _ in
                Task { @MainActor in
                    self?.canRequestAds = ConsentInformation.shared.canRequestAds
                }
                completion()
            }
        }
    }

    /// iOS 14+ için IDFA iznini ister. Sistem izni zaten verildiyse tekrar sorulmaz.
    private func requestTrackingAuthorization(completion: @escaping () -> Void) {
        guard #available(iOS 14, *) else {
            completion()
            return
        }
        guard ATTrackingManager.trackingAuthorizationStatus == .notDetermined else {
            completion()
            return
        }
        // ATT istemi uygulama ön planda ve aktifken gösterilebilir.
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.6) {
            ATTrackingManager.requestTrackingAuthorization { _ in
                DispatchQueue.main.async { completion() }
            }
        }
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
        guard canRequestAds, interstitial == nil, !isLoading else { return }
        isLoading = true
        InterstitialAd.load(with: adUnitID, request: Request()) { [weak self] ad, error in
            Task { @MainActor in
                guard let self else { return }
                self.isLoading = false
                guard let ad else {
                    NSLog("[AdMob] interstitial yuklenemedi: %@", error?.localizedDescription ?? "-")
                    try? await Task.sleep(nanoseconds: 15_000_000_000)
                    self.loadAd()
                    return
                }
                NSLog("[AdMob] interstitial hazir")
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

    func onLevelCompleted(isPremium: Bool, isFocusActive: Bool) {
        levelCount += 1
        guard levelCount % levelEvery == 0 else { return }
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.2) { [weak self] in
            self?.maybeShow(placement: "level_completed", isPremium: isPremium, isFocusActive: isFocusActive, cooldownOverride: self?.levelCooldown)
        }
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
