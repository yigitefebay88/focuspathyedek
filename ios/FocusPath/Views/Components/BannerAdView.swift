import SwiftUI
import GoogleMobileAds

/// Alt barda gösterilen banner reklam. Android'deki AdMobBanner ile aynı yerleşim.
struct BannerAdView: UIViewRepresentable {
    private let releaseUnitID = "ca-app-pub-7737712979922293/6247393194"
    private let testUnitID = "ca-app-pub-3940256099942544/2934735716"

    private var adUnitID: String {
        #if DEBUG
        return testUnitID
        #else
        return releaseUnitID
        #endif
    }

    func makeCoordinator() -> Coordinator { Coordinator() }

    func makeUIView(context: Context) -> BannerView {
        let banner = BannerView()
        banner.adSize = AdSizeBanner
        banner.adUnitID = adUnitID
        banner.delegate = context.coordinator
        var controller = UIApplication.shared.connectedScenes
            .compactMap { ($0 as? UIWindowScene)?.keyWindow }
            .first?.rootViewController
        while let presented = controller?.presentedViewController {
            controller = presented
        }
        banner.rootViewController = controller
        banner.load(Request())
        return banner
    }

    func updateUIView(_ uiView: BannerView, context: Context) {
        // Sheet/dialog içinde kök denetleyici sonradan değişebilir; yükleme için güncel tut.
        if uiView.rootViewController == nil {
            var controller = UIApplication.shared.connectedScenes
                .compactMap { ($0 as? UIWindowScene)?.keyWindow }
                .first?.rootViewController
            while let presented = controller?.presentedViewController {
                controller = presented
            }
            uiView.rootViewController = controller
        }
    }

    final class Coordinator: NSObject, BannerViewDelegate {
        func bannerViewDidReceiveAd(_ bannerView: BannerView) {
            NSLog("[AdMobBanner] yuklendi: %@", bannerView.adUnitID ?? "-")
        }

        func bannerView(_ bannerView: BannerView, didFailToReceiveAdWithError error: Error) {
            NSLog("[AdMobBanner] yuklenemedi: %@", error.localizedDescription)
            // Tek bir başarısız istek banner'ı kalıcı olarak boş bırakmasın.
            DispatchQueue.main.asyncAfter(deadline: .now() + 20) {
                bannerView.load(Request())
            }
        }
    }
}

extension View {
    func bannerAdFooter() -> some View {
        safeAreaInset(edge: .bottom, spacing: 0) { AdBannerSlot() }
    }
}

/// Reklam yüklenene kadar yer kaplamayan sarmalayıcı.
struct AdBannerSlot: View {
    @State private var ready = false
    @ObservedObject private var ads = AdsManager.shared
    @AppStorage("is_premium") private var isPremium = false

    private var showsBanner: Bool { ready && ads.bannerReady && !isPremium }

    var body: some View {
        // Kapsayıcı her zaman çizilir: koşullu boş bir Group'a bağlanan .task hiç
        // çalışmıyordu, bu yüzden ready hiç true olmuyor ve banner hiç görünmüyordu.
        ZStack {
            Color.clear
                .frame(height: showsBanner ? 50 : 0)
            if showsBanner {
                BannerAdView()
                    .frame(maxWidth: .infinity)
                    .frame(height: 50)
                    .background(Color.darkBackground)
            }
        }
        .frame(maxWidth: .infinity)
        .onAppear {
            NSLog("[AdMobBanner] slot gorundu")
            AdsManager.shared.ensureStarted()
            DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
                ready = true
                NSLog("[AdMobBanner] slot hazir, banner=%@", showsBanner ? "acik" : "kapali")
            }
        }
    }
}
