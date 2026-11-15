import SwiftUI

struct WaterView: View {
    @EnvironmentObject var appVM: AppViewModel
    private let goal = 8

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 24) {
                    Spacer()

                    ZStack {
                        Circle()
                            .stroke(Color.surfaceColor, lineWidth: 16)
                            .frame(width: 220, height: 220)

                        Circle()
                            .trim(from: 0, to: CGFloat(appVM.waterCount) / CGFloat(goal))
                            .stroke(
                                LinearGradient(colors: [.accentCyan, .accentBlue],
                                              startPoint: .top, endPoint: .bottom),
                                style: StrokeStyle(lineWidth: 16, lineCap: .round)
                            )
                            .rotationEffect(.degrees(-90))
                            .frame(width: 220, height: 220)

                        VStack(spacing: 6) {
                            Image(systemName: "drop.fill")
                                .font(.system(size: 36))
                                .foregroundColor(.accentCyan)
                            Text("\(appVM.waterCount)/\(goal)")
                                .font(.system(size: 28, weight: .bold))
                                .foregroundColor(.white)
                            Text(L.tt("bardak", "glasses"))
                                .font(.system(size: 13))
                                .foregroundColor(.dimText)
                        }
                    }

                    Text(appVM.waterCount >= goal ? L.tt("Günlük hedef tamamlandı!", "Daily goal completed!") : L.tt("Sağlığınız için su için", "Drink water for your health"))
                        .font(.system(size: 16, weight: .medium))
                        .foregroundColor(appVM.waterCount >= goal ? .terminalGreen : .dimText)

                    HStack(spacing: 12) {
                        ForEach(0..<goal, id: \.self) { i in
                            Image(systemName: i < appVM.waterCount ? "drop.fill" : "drop")
                                .font(.system(size: 20))
                                .foregroundColor(i < appVM.waterCount ? .accentCyan : .dimText)
                        }
                    }

                    Button {
                        appVM.drinkWater()
                    } label: {
                        HStack(spacing: 10) {
                            Image(systemName: "plus.circle.fill")
                            Text(L.tt("Su İç (+2 Jeton)", "Drink Water (+2 Tokens)"))
                        }
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(.black)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 18)
                        .background(Color.accentCyan)
                        .cornerRadius(16)
                    }
                    .padding(.horizontal)
                    .disabled(appVM.waterCount >= goal)

                    Spacer()

                    HStack {
                        statBox(value: "+2", label: L.tt("Her bardak jeton", "Tokens per glass"), color: .accentYellow)
                        statBox(value: "\(appVM.waterCount * 250)ml", label: L.tt("Toplam", "Total"), color: .accentCyan)
                    }
                    .padding(.horizontal)
                    .padding(.bottom, 20)
                }
            }
            .navigationTitle("")
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private func statBox(value: String, label: String, color: Color) -> some View {
        VStack(spacing: 4) {
            Text(value)
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(color)
            Text(label)
                .font(.system(size: 11))
                .foregroundColor(.dimText)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 14)
        .background(Color.surfaceColor)
        .cornerRadius(12)
    }
}
