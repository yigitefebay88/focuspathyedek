import SwiftUI
import Lottie

struct SplashView: View {
    var body: some View {
        ZStack {
            Color.black.ignoresSafeArea()

            VStack(spacing: 12) {
                Spacer()

                Image("app_robot")
                    .resizable()
                    .scaledToFit()
                    .frame(width: 132, height: 132)
                    .clipShape(RoundedRectangle(cornerRadius: 28, style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: 28, style: .continuous)
                            .stroke(Color.terminalGreen.opacity(0.35), lineWidth: 1)
                    )
                    .shadow(color: Color.terminalGreen.opacity(0.25), radius: 18, y: 6)

                Text("FocusPath Pro")
                    .font(.system(size: 34, weight: .heavy, design: .monospaced))
                    .foregroundColor(.terminalGreen)

                Spacer()

                VStack(spacing: 6) {
                    Text(L.tt("DAHA İYİ ODAKLAN", "FOCUS BETTER"))
                        .font(.system(size: 18, weight: .heavy, design: .monospaced))
                        .foregroundColor(.white)
                    Text(L.tt("ZİHNİNİ GÜÇLENDİR", "STRENGTHEN YOUR MIND"))
                        .font(.system(size: 18, weight: .heavy, design: .monospaced))
                        .foregroundColor(.terminalGreen)
                    Text(L.tt("BİLİNÇLİ YAŞA", "LIVE MINDFULLY"))
                        .font(.system(size: 18, weight: .heavy, design: .monospaced))
                        .foregroundColor(.white)
                }

                Text(L.tt("Sistem Hazırlanıyor...", "System is preparing..."))
                    .font(.system(size: 13, weight: .bold, design: .monospaced))
                    .foregroundColor(.white.opacity(0.8))
                    .padding(.top, 28)

                ProgressView()
                    .tint(.terminalGreen)
                    .padding(.top, 6)

                Spacer().frame(height: 60)
            }
        }
    }
}

struct IntroView: View {
    let onFinish: () -> Void
    @State private var bgIndex = 0

    private let backgrounds: [String] = [
        "ancient_library",
        "https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?q=80&w=1000&auto=format&fit=crop",
        "beyin"
    ]

    var body: some View {
        ZStack {
            Color.black.ignoresSafeArea()

            GeometryReader { geo in
                ZStack {
                    ForEach(backgrounds.indices, id: \.self) { index in
                        backgroundImage(backgrounds[index])
                            .frame(width: geo.size.width, height: geo.size.height)
                            .clipped()
                            .opacity(bgIndex == index ? 1 : 0)
                    }
                }
            }
            .ignoresSafeArea()
            .animation(.easeInOut(duration: 1.2), value: bgIndex)

            LinearGradient(
                colors: [Color.black.opacity(0.5), Color.black.opacity(0.95)],
                startPoint: .top,
                endPoint: .bottom
            )
            .ignoresSafeArea()

            VStack(spacing: 0) {
                Spacer()

                LottieView(animation: .named("robot_says_hello"))
                    .looping()
                    .frame(width: 180, height: 180)

                Text(L.tt("ODAKLANMAYA HAZIR MISIN?", "ARE YOU READY TO FOCUS?"))
                    .font(.system(size: 20, weight: .bold, design: .monospaced))
                    .foregroundColor(.terminalGreen)
                    .multilineTextAlignment(.center)
                    .padding(.top, 40)

                Text(L.tt("FocusPath ile Hedefine Ulaş", "Reach Your Goal with FocusPath"))
                    .font(.system(size: 16))
                    .foregroundColor(.white.opacity(0.7))
                    .multilineTextAlignment(.center)
                    .padding(.top, 10)

                Spacer()

                Button(action: onFinish) {
                    Text(L.tt("EVET, BAŞLA", "YES, START"))
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 18)
                        .background(Color.accentBlue)
                        .cornerRadius(14)
                }
                .padding(.horizontal, 24)
                .padding(.bottom, 40)
            }
            .frame(maxWidth: 450)
        }
        .task {
            while !Task.isCancelled {
                try? await Task.sleep(nanoseconds: 2_500_000_000)
                bgIndex = (bgIndex + 1) % backgrounds.count
            }
        }
    }

    @ViewBuilder
    private func backgroundImage(_ source: String) -> some View {
        if source.hasPrefix("http"), let url = URL(string: source) {
            AsyncImage(url: url) { image in
                image.resizable().scaledToFill()
            } placeholder: {
                Color.black
            }
        } else if let uiImage = UIImage(named: source) {
            Image(uiImage: uiImage).resizable().scaledToFill()
        } else {
            Color.black
        }
    }
}
