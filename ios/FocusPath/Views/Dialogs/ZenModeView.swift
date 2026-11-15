import SwiftUI

struct ZenModeView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var brainDumpText = ""
    @State private var distractions: [String] = []
    @State private var newDistraction = ""
    @State private var breathingScale: CGFloat = 1.0
    @State private var showBreathing = true
    @State private var elapsedSeconds = 0
    @State private var timer: Timer?

    var body: some View {
        ZStack {
            Color.black.ignoresSafeArea()

            VStack(spacing: 0) {
                topBar

                ScrollView {
                    VStack(spacing: 24) {
                        if showBreathing {
                            breathingCircle
                        }

                        taskDisplay

                        brainDumpSection

                        distractionLogSection

                        Spacer().frame(height: 40)
                    }
                    .padding()
                }
            }
        }
        .preferredColorScheme(.dark)
        .onAppear { startZenTimer() }
        .onDisappear { stopZenTimer() }
    }

    private var topBar: some View {
        HStack {
            Button {
                stopZenTimer()
                dismiss()
            } label: {
                HStack(spacing: 6) {
                    Image(systemName: "xmark.circle.fill")
                    Text(L.tt("Çık", "Exit"))
                }
                .font(.system(size: 15, weight: .medium))
                .foregroundColor(.dimText)
            }
            Spacer()
            Text(L.tt("ZEN MODU", "ZEN MODE"))
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.terminalGreen)
                .tracking(2)
            Spacer()
            Text(formattedElapsed)
                .font(.system(size: 15, weight: .medium, design: .monospaced))
                .foregroundColor(.terminalGreen)
        }
        .padding()
    }

    private var breathingCircle: some View {
        VStack(spacing: 16) {
            ZStack {
                Circle()
                    .fill(Color.terminalGreen.opacity(0.08))
                    .frame(width: 140, height: 140)
                    .scaleEffect(breathingScale)
                    .animation(.easeInOut(duration: 4).repeatForever(autoreverses: true), value: breathingScale)

                Circle()
                    .stroke(Color.terminalGreen.opacity(0.3), lineWidth: 2)
                    .frame(width: 100, height: 100)
                    .scaleEffect(breathingScale)

                Image(systemName: "leaf.fill")
                    .font(.system(size: 32))
                    .foregroundColor(.terminalGreen)
            }
            .onAppear {
                breathingScale = 1.3
            }

            Text(breathingPhase)
                .font(.system(size: 14, weight: .medium))
                .foregroundColor(.dimText)
        }
        .padding(.vertical, 20)
    }

    private var breathingPhase: String {
        breathingScale > 1.15 ? L.tt("Nefes al...", "Breathe in...") : L.tt("Nefes ver...", "Breathe out...")
    }

    private var taskDisplay: some View {
        Group {
            if !appVM.activeTaskTitle.isEmpty {
                VStack(spacing: 8) {
                    Text(L.tt("ODAKLAN", "FOCUS"))
                        .font(.system(size: 11, weight: .medium))
                        .foregroundColor(.dimText)
                        .tracking(2)
                    Text(appVM.activeTaskTitle)
                        .font(.system(size: 18, weight: .semibold))
                        .foregroundColor(.white)
                        .multilineTextAlignment(.center)
                }
                .padding()
                .frame(maxWidth: .infinity)
                .background(Color.terminalGreen.opacity(0.05))
                .cornerRadius(14)
            }
        }
    }

    private var brainDumpSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack {
                Image(systemName: "brain.head.profile")
                    .foregroundColor(.accentCyan)
                Text(L.tt("Zihin Dökümü", "Brain Dump"))
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundColor(.white)
            }
            Text(L.tt("Aklındaki her şeyi yaz, sonra odaklanmaya dön", "Write down everything on your mind, then get back to focusing"))
                .font(.system(size: 12))
                .foregroundColor(.dimText)

            TextField(L.tt("Düşüncelerini buraya dök...", "Pour your thoughts here..."), text: $brainDumpText, axis: .vertical)
                .font(.system(size: 14))
                .foregroundColor(.white)
                .padding()
                .background(Color(white: 0.08))
                .cornerRadius(10)
                .lineLimit(3...8)
        }
        .padding()
        .background(Color(white: 0.05))
        .cornerRadius(14)
    }

    private var distractionLogSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack {
                Image(systemName: "eye.slash")
                    .foregroundColor(.accentYellow)
                Text(L.tt("Dikkat Dağıtıcılar", "Distractions"))
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundColor(.white)
            }

            HStack {
                TextField(L.tt("Ne dikkatini dağıttı?", "What distracted you?"), text: $newDistraction)
                    .font(.system(size: 14))
                    .foregroundColor(.white)
                    .padding(10)
                    .background(Color(white: 0.08))
                    .cornerRadius(8)
                Button {
                    addDistraction()
                } label: {
                    Image(systemName: "plus.circle.fill")
                        .font(.system(size: 22))
                        .foregroundColor(.terminalGreen)
                }
            }

            if !distractions.isEmpty {
                ForEach(distractions.indices, id: \.self) { i in
                    HStack {
                        Image(systemName: "exclamationmark.triangle")
                            .font(.system(size: 12))
                            .foregroundColor(.accentRed)
                        Text(distractions[i])
                            .font(.system(size: 13))
                            .foregroundColor(.dimText)
                        Spacer()
                        Button {
                            distractions.remove(at: i)
                        } label: {
                            Image(systemName: "checkmark")
                                .font(.system(size: 12))
                                .foregroundColor(.terminalGreen)
                        }
                    }
                    .padding(10)
                    .background(Color(white: 0.06))
                    .cornerRadius(8)
                }
            }
        }
        .padding()
        .background(Color(white: 0.05))
        .cornerRadius(14)
    }

    private var formattedElapsed: String {
        let m = elapsedSeconds / 60
        let s = elapsedSeconds % 60
        return String(format: "%02d:%02d", m, s)
    }

    private func startZenTimer() {
        elapsedSeconds = 0
        timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { _ in
            elapsedSeconds += 1
        }
    }

    private func stopZenTimer() {
        timer?.invalidate()
        timer = nil
        if elapsedSeconds > 60 {
            let minutes = elapsedSeconds / 60
            appVM.addXP(minutes)
            appVM.dataManager.updateFocusHistory(
                date: FocusHistory.todayDateString(),
                focusMinutes: minutes,
                taskCompleted: false,
                sessionCompleted: true,
                sessionInterrupted: false
            )
        }
    }

    private func addDistraction() {
        let trimmed = newDistraction.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return }
        distractions.insert(trimmed, at: 0)
        newDistraction = ""
    }
}
