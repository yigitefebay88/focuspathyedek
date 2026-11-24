import SwiftUI
import PhotosUI

struct SettingsView: View {
    @EnvironmentObject var appVM: AppViewModel
    @EnvironmentObject var lang: LanguageManager
    @State private var showAIKeyAlert = false
    @State private var aiKeyInput = ""
    @State private var showAuthSheet = false
    @State private var showDeleteAccountAlert = false
    @State private var photoItem: PhotosPickerItem?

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
                        blockedSection
                        aboutSection
                        Spacer().frame(height: 30)
                    }
                    .padding()
                }
                .id(lang.code)
            }
            .navigationTitle(L.tt("Ayarlar", "Settings"))
            .navigationBarTitleDisplayMode(.inline)
            .alert(L.tt("Gemini API Anahtarı", "Gemini API Key"), isPresented: $showAIKeyAlert) {
                TextField(L.tt("API Anahtarı", "API Key"), text: $aiKeyInput)
                Button(L.tt("İptal", "Cancel"), role: .cancel) {}
                Button(L.tt("Kaydet", "Save")) {
                    saveAPIKey()
                }
            } message: {
                Text(L.tt("Google AI Studio'dan aldığınız API anahtarını girin", "Enter the API key you got from Google AI Studio"))
            }
            .alert(L.tt("Hesabımı Sil", "Delete My Account"), isPresented: $showDeleteAccountAlert) {
                Button(L.tt("İptal", "Cancel"), role: .cancel) {}
                Button(L.tt("Sil", "Delete"), role: .destructive) {
                    appVM.deleteAccount()
                }
            } message: {
                Text(L.tt("Hesabınız ve tüm verileriniz kalıcı olarak silinecek. Bu işlem geri alınamaz.", "Your account and all your data will be permanently deleted. This cannot be undone."))
            }
        }
    }

    private var profileCard: some View {
        HStack(spacing: 16) {
            PhotosPicker(selection: $photoItem, matching: .images, photoLibrary: .shared()) {
                ZStack(alignment: .bottomTrailing) {
                    avatarView
                        .frame(width: 56, height: 56)
                        .clipShape(Circle())
                    ZStack {
                        Circle().fill(Color.terminalGreen).frame(width: 20, height: 20)
                        if appVM.isUploadingProfile {
                            ProgressView().scaleEffect(0.5).tint(.black)
                        } else {
                            Image(systemName: "camera.fill")
                                .font(.system(size: 9, weight: .bold))
                                .foregroundColor(.black)
                        }
                    }
                    .overlay(Circle().stroke(Color.surfaceColor, lineWidth: 2))
                }
            }
            .disabled(appVM.isUploadingProfile)
            .onChange(of: photoItem) { _, item in
                guard let item else { return }
                Task {
                    if let data = try? await item.loadTransferable(type: Data.self) {
                        appVM.updateProfilePicture(data: data)
                    }
                    photoItem = nil
                }
            }

            VStack(alignment: .leading, spacing: 4) {
                Text(appVM.displayName)
                    .font(.system(size: 18, weight: .semibold))
                    .foregroundColor(.white)
                Text(appVM.userProfile.email)
                    .font(.system(size: 13))
                    .foregroundColor(.dimText)
                Text(L.f("Seviye %d • %@", "Level %d • %@", appVM.userProfile.level, appVM.userProfile.rank))
                    .font(.system(size: 12))
                    .foregroundColor(.terminalGreen)
            }
            Spacer()
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    @ViewBuilder
    private var avatarView: some View {
        ProfileAvatarView(
            photo: appVM.userProfile.photoUrl,
            initial: appVM.displayName,
            size: 56,
            initialFontSize: 24,
            initialColor: .black,
            initialBackground: .terminalGreen
        )
    }

    private var appearanceSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader(L.tt("Görünüm", "Appearance"))

            Toggle(L.tt("Karanlık Mod", "Dark Mode"), isOn: Binding(
                get: { appVM.isDarkMode },
                set: { appVM.isDarkMode = $0; appVM.dataManager.isDarkMode = $0 }
            ))
            .tint(.terminalGreen)
            .foregroundColor(.white)

            HStack {
                Text(L.tt("Tema Rengi", "Theme Color"))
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
                Text(L.tt("Dil", "Language"))
                    .foregroundColor(.white)
                Spacer()
                LanguagePickerMenu()
            }
        }
        .settingsCard()
    }

    private var notificationsSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader(L.tt("Bildirimler", "Notifications"))

            Toggle(L.tt("Bildirimler", "Notifications"), isOn: Binding(
                get: { appVM.dataManager.isNotificationEnabled },
                set: { appVM.dataManager.isNotificationEnabled = $0 }
            ))
            .tint(.terminalGreen)
            .foregroundColor(.white)

            Toggle(L.tt("Su Hatırlatıcı", "Water Reminder"), isOn: Binding(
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

            Toggle(L.tt("Haptik Geri Bildirim", "Haptic Feedback"), isOn: Binding(
                get: { appVM.dataManager.isHapticEnabled },
                set: { appVM.dataManager.isHapticEnabled = $0 }
            ))
            .tint(.terminalGreen)
            .foregroundColor(.white)

            HStack {
                Text(L.tt("Alarm Sesi", "Alarm Sound"))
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
            sectionHeader(L.tt("AI Ayarları", "AI Settings"))

            HStack {
                Image(systemName: AppConfig.hasGeminiKey ? "checkmark.circle.fill" : "exclamationmark.triangle.fill")
                    .foregroundColor(AppConfig.hasGeminiKey ? .terminalGreen : .accentYellow)
                Text(L.tt("Gemini API", "Gemini API"))
                    .foregroundColor(.white)
                Spacer()
                Text(AppConfig.hasGeminiKey ? L.tt("Yapılandırıldı", "Configured") : L.tt("Yapılandırılmadı", "Not configured"))
                    .font(.system(size: 13))
                    .foregroundColor(AppConfig.hasGeminiKey ? .terminalGreen : .accentYellow)
            }

            Button {
                aiKeyInput = ""
                showAIKeyAlert = true
            } label: {
                Text(L.tt("API Anahtarı Ayarla", "Set API Key"))
                    .font(.system(size: 14, weight: .medium))
                    .foregroundColor(.terminalGreen)
            }

            Toggle(L.tt("ADHD Minimalist Mod", "ADHD Minimalist Mode"), isOn: Binding(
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
            sectionHeader(L.tt("Oyunlaştırma", "Gamification"))

            HStack {
                Label(L.tt("Toplam XP", "Total XP"), systemImage: "star.fill")
                    .foregroundColor(.white)
                Spacer()
                Text("\(appVM.userProfile.xp)")
                    .foregroundColor(.accentYellow)
            }
            HStack {
                Label(L.tt("Jeton Bakiyesi", "Token Balance"), systemImage: "dollarsign.circle.fill")
                    .foregroundColor(.white)
                Spacer()
                Text("\(appVM.userProfile.coins)")
                    .foregroundColor(.terminalGreen)
            }
            HStack {
                Label(L.tt("Giriş Serisi", "Login Streak"), systemImage: "flame.fill")
                    .foregroundColor(.white)
                Spacer()
                Text(L.f("%d gün", "%d days", appVM.userProfile.loginStreak))
                    .foregroundColor(.accentRed)
            }
            HStack {
                Label(L.tt("Ömürlük Jeton", "Lifetime Tokens"), systemImage: "trophy.fill")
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
            sectionHeader(L.tt("Hesap", "Account"))

            if appVM.authState == .authenticated || appVM.authState == .localMode {
                Button {
                    appVM.logout()
                } label: {
                    HStack {
                        Image(systemName: "rectangle.portrait.and.arrow.right")
                        Text(L.tt("Çıkış Yap", "Log Out"))
                        Spacer()
                    }
                    .foregroundColor(.accentRed)
                }

                Button {
                    showDeleteAccountAlert = true
                } label: {
                    HStack {
                        Image(systemName: "trash")
                        Text(L.tt("Hesabımı Sil", "Delete My Account"))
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
                        Text(L.tt("Giriş Yap / Kayıt Ol", "Log In / Sign Up"))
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
                    Text(L.tt("Gizlilik Politikası", "Privacy Policy"))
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

    private var blockedSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            sectionHeader(L.tt("Engellenenler", "Blocked Users"))
            if appVM.blockedEmails.isEmpty {
                Text(L.tt("Engellenen kullanıcı yok.", "No blocked users."))
                    .font(.system(size: 13))
                    .foregroundColor(.dimText)
                    .frame(maxWidth: .infinity, alignment: .leading)
            } else {
                ForEach(appVM.blockedEmails.sorted(), id: \.self) { email in
                    HStack {
                        Text(email)
                            .font(.system(size: 13))
                            .foregroundColor(.white)
                            .lineLimit(1)
                        Spacer()
                        Button(L.tt("Engeli Kaldır", "Unblock")) {
                            appVM.unblockUser(email: email)
                        }
                        .font(.system(size: 12, weight: .bold))
                        .foregroundColor(Color.terminalGreen)
                    }
                }
            }
        }
        .settingsCard()
    }

    private var aboutSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            sectionHeader(L.tt("Hakkında", "About"))
            HStack {
                Text(L.tt("Versiyon", "Version"))
                    .foregroundColor(.dimText)
                Spacer()
                Text("1.0.0")
                    .foregroundColor(.white)
            }
            Text(L.tt("FocusPath - Odaklan ve Başar", "FocusPath - Focus and Succeed"))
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
