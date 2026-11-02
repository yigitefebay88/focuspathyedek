import SwiftUI

struct SettingsView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var showAIKeyAlert = false
    @State private var aiKeyInput = ""
    @State private var showAuthSheet = false

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 16) {
                        profileCard
                        appearanceSection
                        notificationsSection
                        aiSection
                        gamificationSection
                        accountSection
                        aboutSection
                        Spacer().frame(height: 30)
                    }
                    .padding()
                }
            }
            .navigationTitle("Ayarlar")
            .navigationBarTitleDisplayMode(.inline)
            .alert("Gemini API Anahtarı", isPresented: $showAIKeyAlert) {
                TextField("API Anahtarı", text: $aiKeyInput)
                Button("İptal", role: .cancel) {}
                Button("Kaydet") {
                    saveAPIKey()
                }
            } message: {
                Text("Google AI Studio'dan aldığınız API anahtarını girin")
            }
        }
    }

    private var profileCard: some View {
        HStack(spacing: 16) {
            ZStack {
                Circle()
                    .fill(LinearGradient(colors: [.terminalGreen, .accentCyan],
                                        startPoint: .topLeading, endPoint: .bottomTrailing))
                    .frame(width: 56, height: 56)
                Text(String(appVM.userProfile.username.prefix(1)).uppercased())
                    .font(.system(size: 24, weight: .bold))
                    .foregroundColor(.black)
            }

            VStack(alignment: .leading, spacing: 4) {
                Text(appVM.userProfile.username)
                    .font(.system(size: 18, weight: .semibold))
                    .foregroundColor(.white)
                Text(appVM.userProfile.email)
                    .font(.system(size: 13))
                    .foregroundColor(.dimText)
                Text("Seviye \(appVM.userProfile.level) • \(appVM.userProfile.rank)")
                    .font(.system(size: 12))
                    .foregroundColor(.terminalGreen)
            }
            Spacer()
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var appearanceSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader("Görünüm")

            Toggle("Karanlık Mod", isOn: Binding(
                get: { appVM.isDarkMode },
                set: { appVM.isDarkMode = $0; appVM.dataManager.isDarkMode = $0 }
            ))
            .tint(.terminalGreen)
            .foregroundColor(.white)

            HStack {
                Text("Tema Rengi")
                    .foregroundColor(.white)
                Spacer()
                HStack(spacing: 8) {
                    ForEach(0..<5, id: \.self) { i in
                        let colors: [Color] = [.baseGreen, .accentYellow, .accentCyan, .accentRed, .accentBlue]
                        Circle()
                            .fill(colors[i])
                            .frame(width: 24, height: 24)
                            .overlay(
                                Circle().stroke(.white, lineWidth: appVM.themeColorIndex == i ? 2 : 0)
                            )
                            .onTapGesture {
                                appVM.themeColorIndex = i
                            }
                    }
                }
            }

            HStack {
                Text("Dil")
                    .foregroundColor(.white)
                Spacer()
                Menu(appVM.dataManager.appLanguage) {
                    ForEach(AppConfig.supportedLanguages, id: \.self) { lang in
                        Button(lang) {
                            appVM.dataManager.appLanguage = lang
                        }
                    }
                }
                .tint(.terminalGreen)
            }
        }
        .settingsCard()
    }

    private var notificationsSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader("Bildirimler")

            Toggle("Bildirimler", isOn: Binding(
                get: { appVM.dataManager.isNotificationEnabled },
                set: { appVM.dataManager.isNotificationEnabled = $0 }
            ))
            .tint(.terminalGreen)
            .foregroundColor(.white)

            Toggle("Su Hatırlatıcı", isOn: Binding(
                get: { appVM.dataManager.isWaterReminderEnabled },
                set: {
                    appVM.dataManager.isWaterReminderEnabled = $0
                    if $0 {
                        NotificationService.shared.scheduleWaterReminder(intervalHours: 2)
                    } else {
                        NotificationService.shared.cancelWaterReminder()
                    }
                }
            ))
            .tint(.terminalGreen)
            .foregroundColor(.white)

            Toggle("Haptik Geri Bildirim", isOn: Binding(
                get: { appVM.dataManager.isHapticEnabled },
                set: { appVM.dataManager.isHapticEnabled = $0 }
            ))
            .tint(.terminalGreen)
            .foregroundColor(.white)

            HStack {
                Text("Alarm Sesi")
                    .foregroundColor(.white)
                Spacer()
                Slider(value: Binding(
                    get: { appVM.dataManager.alarmVolume },
                    set: { appVM.dataManager.alarmVolume = $0 }
                ), in: 0...1)
                .tint(.terminalGreen)
                .frame(width: 120)
            }
        }
        .settingsCard()
    }

    private var aiSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader("AI Ayarları")

            HStack {
                Image(systemName: AppConfig.hasGeminiKey ? "checkmark.circle.fill" : "exclamationmark.triangle.fill")
                    .foregroundColor(AppConfig.hasGeminiKey ? .terminalGreen : .accentYellow)
                Text("Gemini API")
                    .foregroundColor(.white)
                Spacer()
                Text(AppConfig.hasGeminiKey ? "Yapılandırıldı" : "Yapılandırılmadı")
                    .font(.system(size: 13))
                    .foregroundColor(AppConfig.hasGeminiKey ? .terminalGreen : .accentYellow)
            }

            Button {
                aiKeyInput = ""
                showAIKeyAlert = true
            } label: {
                Text("API Anahtarı Ayarla")
                    .font(.system(size: 14, weight: .medium))
                    .foregroundColor(.terminalGreen)
            }

            Toggle("ADHD Minimalist Mod", isOn: Binding(
                get: { appVM.dataManager.adhdMinimalistMode },
                set: { appVM.dataManager.adhdMinimalistMode = $0 }
            ))
            .tint(.terminalGreen)
            .foregroundColor(.white)
        }
        .settingsCard()
    }

    private var gamificationSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader("Oyunlaştırma")

            HStack {
                Label("Toplam XP", systemImage: "star.fill")
                    .foregroundColor(.white)
                Spacer()
                Text("\(appVM.userProfile.xp)")
                    .foregroundColor(.accentYellow)
            }
            HStack {
                Label("Jeton Bakiyesi", systemImage: "dollarsign.circle.fill")
                    .foregroundColor(.white)
                Spacer()
                Text("\(appVM.userProfile.coins)")
                    .foregroundColor(.terminalGreen)
            }
            HStack {
                Label("Giriş Serisi", systemImage: "flame.fill")
                    .foregroundColor(.white)
                Spacer()
                Text("\(appVM.userProfile.loginStreak) gün")
                    .foregroundColor(.accentRed)
            }
            HStack {
                Label("Ömürlük Jeton", systemImage: "trophy.fill")
                    .foregroundColor(.white)
                Spacer()
                Text("\(appVM.userProfile.lifetimeCoins)")
                    .foregroundColor(.accentYellow)
            }
        }
        .settingsCard()
    }

    private var accountSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader("Hesap")

            if appVM.authState == .authenticated || appVM.authState == .localMode {
                Button {
                    appVM.logout()
                } label: {
                    HStack {
                        Image(systemName: "rectangle.portrait.and.arrow.right")
                        Text("Çıkış Yap")
                        Spacer()
                    }
                    .foregroundColor(.accentRed)
                }
            } else {
                Button {
                    showAuthSheet = true
                } label: {
                    HStack {
                        Image(systemName: "person.crop.circle.badge.plus")
                        Text("Giriş Yap / Kayıt Ol")
                        Spacer()
                    }
                    .foregroundColor(.terminalGreen)
                }
            }

            Button {
                if let url = URL(string: "https://focuspath.com/privacy") {
                    UIApplication.shared.open(url)
                }
            } label: {
                HStack {
                    Image(systemName: "hand.raised.fill")
                    Text("Gizlilik Politikası")
                    Spacer()
                }
                .foregroundColor(.white)
            }
        }
        .settingsCard()
        .sheet(isPresented: $showAuthSheet) {
            AuthView()
                .presentationDetents([.large])
                .presentationBackground(Color.darkBackground)
        }
    }

    private var aboutSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            sectionHeader("Hakkında")
            HStack {
                Text("Versiyon")
                    .foregroundColor(.dimText)
                Spacer()
                Text("1.0.0")
                    .foregroundColor(.white)
            }
            Text("FocusPath - Odaklan ve Başar")
                .font(.system(size: 13))
                .foregroundColor(.dimText)
        }
        .settingsCard()
    }

    private func sectionHeader(_ title: String) -> some View {
        Text(title)
            .font(.system(size: 13, weight: .semibold))
            .foregroundColor(.terminalGreen)
    }

    private func saveAPIKey() {
        let trimmed = aiKeyInput.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return }

        let path = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
            .appendingPathComponent("Secrets.plist")
        let dict: NSDictionary = ["GEMINI_API_KEY": trimmed]
        dict.write(to: path, atomically: true)
        appVM.objectWillChange.send()
    }
}

extension View {
    func settingsCard() -> some View {
        self
            .padding()
            .background(Color.surfaceColor)
            .cornerRadius(14)
    }
}
