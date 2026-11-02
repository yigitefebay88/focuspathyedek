import SwiftUI

struct LofiFocusView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @StateObject private var audioService = AudioService.shared
    @State private var selectedSound: AudioService.AmbientSound? = nil

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 24) {
                        headerCard
                        soundGrid
                        volumeControl
                        Spacer().frame(height: 30)
                    }
                    .padding()
                }
            }
            .navigationTitle("Ambient Sesler")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Kapat") { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
            .onDisappear {
                if audioService.isPlaying && !appVM.timerIsRunning {
                    audioService.stop()
                }
            }
        }
    }

    private var headerCard: some View {
        VStack(spacing: 12) {
            Image(systemName: "waveform.circle.fill")
                .font(.system(size: 48))
                .foregroundColor(.terminalGreen)
            Text("Odaklanmayı Kolaylaştır")
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(.white)
            Text("Arka plan sesleri ile derin odaklanma moduna geç")
                .font(.system(size: 13))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity)
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var soundGrid: some View {
        LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
            ForEach(AudioService.AmbientSound.allCases) { sound in
                Button {
                    selectedSound = sound
                    audioService.toggle(sound)
                    appVM.notificationService.haptic(.light)
                } label: {
                    VStack(spacing: 10) {
                        ZStack {
                            Circle()
                                .fill(sound.color.opacity(0.15))
                                .frame(width: 64, height: 64)
                            Text(sound.icon)
                                .font(.system(size: 28))
                            if audioService.currentSound == sound && audioService.isPlaying {
                                Circle()
                                    .stroke(sound.color, lineWidth: 3)
                                    .frame(width: 72, height: 72)
                                    .scaleEffect(audioService.isPlaying ? 1.1 : 1.0)
                                    .animation(.easeInOut(duration: 1).repeatForever(autoreverses: true), value: audioService.isPlaying)
                            }
                        }
                        Text(sound.displayName)
                            .font(.system(size: 14, weight: .semibold))
                            .foregroundColor(.white)
                        Text(audioService.currentSound == sound && audioService.isPlaying ? "Çalıyor" : "Duruyor")
                            .font(.system(size: 11))
                            .foregroundColor(audioService.currentSound == sound && audioService.isPlaying ? .terminalGreen : .dimText)
                    }
                    .frame(maxWidth: .infinity)
                    .padding()
                    .background(Color.surfaceColor)
                    .cornerRadius(14)
                }
            }
        }
    }

    private var volumeControl: some View {
        VStack(spacing: 12) {
            HStack {
                Image(systemName: "speaker.wave.1")
                    .foregroundColor(.dimText)
                Slider(value: Binding(
                    get: { audioService.volume },
                    set: { audioService.setVolume($0) }
                ), in: 0...1)
                .tint(.terminalGreen)
                Image(systemName: "speaker.wave.3")
                    .foregroundColor(.dimText)
            }
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }
}
