import SwiftUI

struct AppHeaderView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var toastVisible = false
    @State private var showLogoutConfirm = false

    private var tabTitles: [String] {
        [
            L.tt("Ana Sayfa", "Home"),
            L.tt("Görevler", "Tasks"),
            L.tt("Oyunlar", "Games"),
            L.tt("Takvim", "Calendar"),
            L.tt("Sanal Ofis", "Virtual Office"),
            L.tt("Su Hatırlatıcı", "Water Reminder")
        ]
    }

    private var currentTitle: String {
        guard appVM.selectedTabIndex >= 0 && appVM.selectedTabIndex < tabTitles.count else { return "FocusPath" }
        return tabTitles[appVM.selectedTabIndex]
    }

    private var isActiveAuth: Bool {
        appVM.authState == .authenticated || appVM.authState == .localMode
    }

    var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: 18) {
                Text(currentTitle)
                    .font(.system(size: 21, weight: .bold))
                    .foregroundColor(.white)
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
                Spacer()
                headerIcon("magnifyingglass") { appVM.selectedTabIndex = 1 }
                headerIcon("bell") { handleBellTap() }
                headerIcon("gearshape.fill") { appVM.showSettings = true }
                profileIcon
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 10)

            HStack(spacing: 0) {
                stripButton(L.tt("QUEST", "QUEST")) { appVM.showQuest = true }
                stripButton(L.tt("INCOMING", "INCOMING")) { appVM.showIncomingTasks = true }
                stripButton(L.tt("ACHIEVE", "ACHIEVE")) { appVM.showAchievements = true }
                stripButton(L.tt("NOTES", "NOTES")) { appVM.showNotes = true }
            }

            Text(isActiveAuth ? L.f("Giriş: %@", "Signed in: %@", appVM.userEmail) : L.tt("ÇEVRİMDIŞI MOD", "OFFLINE MODE"))
                .font(.system(size: 11))
                .foregroundColor(Color.themePrimary.opacity(0.6))
                .lineLimit(1)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.horizontal, 16)
                .padding(.vertical, 3)
        }
        .background(Color.darkBackground.ignoresSafeArea(edges: .top))
        .overlay(alignment: .top) {
            if toastVisible {
                Text(L.tt("Yeni bildirim yok.", "No new notifications."))
                    .font(.system(size: 13))
                    .foregroundColor(.white)
                    .padding(.horizontal, 14)
                    .padding(.vertical, 8)
                    .background(Color.surfaceColor)
                    .cornerRadius(16)
                    .overlay(RoundedRectangle(cornerRadius: 16).stroke(Color.terminalGreen.opacity(0.4), lineWidth: 1))
                    .shadow(color: .black.opacity(0.5), radius: 8)
                    .padding(.top, 52)
                    .transition(.move(edge: .top).combined(with: .opacity))
            }
        }
        .confirmationDialog(L.tt("Çıkış Yap", "Log Out"), isPresented: $showLogoutConfirm, titleVisibility: .visible) {
            Button(L.tt("Çıkış Yap", "Log Out"), role: .destructive) {
                appVM.logout()
            }
            Button(L.tt("İptal", "Cancel"), role: .cancel) {}
        } message: {
            Text(L.tt("Oturumu kapat. Yerel verilerin korunur.", "Close the session. Your local data is preserved."))
        }
    }

    private func headerIcon(_ systemName: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: systemName)
                .font(.system(size: 18))
                .foregroundColor(.white)
                .overlay(alignment: .topTrailing) {
                    if systemName == "bell" && appVM.hasUpdate {
                        Circle()
                            .fill(Color.accentRed)
                            .frame(width: 7, height: 7)
                            .offset(x: 3, y: -2)
                    }
                }
        }
    }

    private func handleBellTap() {
        if appVM.hasUpdate {
            appVM.showUpdateDialog = true
        } else {
            showNoNotificationToast()
        }
    }

    private func stripButton(_ label: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(label)
                .font(.system(size: 10, weight: .heavy))
                .foregroundColor(Color.themePrimary)
                .frame(maxWidth: .infinity)
                .lineLimit(1)
                .padding(.vertical, 6)
        }
    }

    @ViewBuilder
    private var profileIcon: some View {
        if isActiveAuth {
            Button {
                showLogoutConfirm = true
            } label: {
                Group {
                    ProfileAvatarView(
                        photo: appVM.userProfile.photoUrl,
                        initial: appVM.displayName,
                        size: 30,
                        initialFontSize: 14
                    )
                }
                .frame(width: 30, height: 30)
                .clipShape(Circle())
                .overlay(Circle().stroke(Color.terminalGreen.opacity(0.5), lineWidth: 1))
            }
        } else {
            Button {
                appVM.showAuth = true
            } label: {
                Image(systemName: "person.crop.circle.badge.plus")
                    .font(.system(size: 20))
                    .foregroundColor(.white)
            }
        }
    }

    private var displayName: String {
        if !appVM.userProfile.username.isEmpty && appVM.userProfile.username != "Kullanıcı" {
            return appVM.userProfile.username
        }
        if appVM.userEmail.contains("@") {
            if let atIndex = appVM.userEmail.firstIndex(of: "@") {
                return String(appVM.userEmail[..<atIndex])
            }
        }
        return appVM.userProfile.username
    }

    private var avatarInitial: some View {
        ZStack {
            Circle()
                .fill(LinearGradient(colors: [.terminalGreen, .accentCyan], startPoint: .topLeading, endPoint: .bottomTrailing))
            Text(String(displayName.prefix(1)).uppercased())
                .font(.system(size: 13, weight: .bold))
                .foregroundColor(.black)
        }
    }

    private func showNoNotificationToast() {
        withAnimation(.easeOut(duration: 0.2)) {
            toastVisible = true
        }
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.8) {
            withAnimation(.easeIn(duration: 0.3)) {
                toastVisible = false
            }
        }
    }
}
