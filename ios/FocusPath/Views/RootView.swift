import SwiftUI

struct RootView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var showSplash = true
    @State private var showIntro = true

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            if showSplash {
                SplashView()
                    .transition(.opacity)
                    .onAppear {
                        DispatchQueue.main.asyncAfter(deadline: .now() + 2) {
                            withAnimation(.easeInOut(duration: 0.4)) {
                                showSplash = false
                            }
                        }
                    }
            } else if showIntro {
                IntroView {
                    UserDefaults.standard.set(true, forKey: "has_seen_intro")
                    withAnimation(.easeInOut(duration: 0.4)) {
                        showIntro = false
                    }
                }
                .transition(.opacity)
            } else {
                switch appVM.authState {
                case .loading:
                    VStack(spacing: 20) {
                        ProgressView()
                            .tint(.terminalGreen)
                            .scaleEffect(1.5)
                        Text("FocusPath")
                            .font(.system(size: 28, weight: .bold))
                            .foregroundColor(.terminalGreen)
                    }
                case .unauthenticated, .authenticated, .localMode:
                    ContentView()
                }
            }
        }
        .onAppear {
            // Pencere burada kesin hazır; reklam SDK'sı başlamamışsa başlat,
            // banner kapalıysa yeniden dene.
            AdsManager.shared.ensureStarted()
        }
    }
}
