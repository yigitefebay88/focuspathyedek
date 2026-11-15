import SwiftUI
import Firebase

@main
struct FocusPathApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var delegate
    @StateObject private var appVM = AppViewModel()
    @StateObject private var lang = LanguageManager.shared

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(appVM)
                .environmentObject(lang)
                .environment(\.locale, lang.locale)
                .environment(\.layoutDirection, lang.layoutDirection)
                .preferredColorScheme(appVM.isDarkMode ? .dark : .light)
                .onAppear {
                    appVM.initialize()
                }
        }
    }
}

final class AppDelegate: NSObject, UIApplicationDelegate {
    func application(_ application: UIApplication, supportedInterfaceOrientationsFor window: UIWindow?) -> UIInterfaceOrientationMask {
        return .portrait
    }

    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey : Any]? = nil) -> Bool {
        if let path = Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist"),
           let options = FirebaseOptions(contentsOfFile: path),
           options.googleAppID.contains(":ios:") {
            FirebaseApp.configure(options: options)
            AuthService.shared.isFirebaseConfigured = true
        } else {
            print("Uyarı: GoogleService-Info.plist bulunamadı, uygulama çevrimdışı modda çalışacak.")
            AuthService.shared.isFirebaseConfigured = false
        }
        AdsManager.shared.start()
        return true
    }
}
