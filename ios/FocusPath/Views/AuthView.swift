import SwiftUI

struct AuthView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    private enum AuthMode {
        case login
        case register
        case reset
    }

    private enum Field {
        case email
        case password
    }

    @State private var mode: AuthMode = .login
    @State private var email = ""
    @State private var password = ""
    @State private var rememberMe = false
    @State private var errorMessage = ""
    @State private var infoMessage = ""
    @State private var isLoading = false
    @State private var isServiceError = false
    @FocusState private var focusedField: Field?

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            ScrollView {
                VStack(spacing: 22) {
                    VStack(spacing: 12) {
                        ZStack {
                            Circle()
                                .fill(RadialGradient(
                                    colors: [Color.terminalGreen.opacity(0.3), Color.clear],
                                    center: .center, startRadius: 20, endRadius: 80
                                ))
                                .frame(width: 160, height: 160)

                            Circle()
                                .fill(LinearGradient(
                                    colors: [Color.terminalGreen, Color.accentCyan],
                                    startPoint: .topLeading, endPoint: .bottomTrailing
                                ))
                                .frame(width: 90, height: 90)
                                .shadow(color: Color.terminalGreen.opacity(0.5), radius: 20)

                            Image(systemName: "brain.head.profile.fill")
                                .font(.system(size: 40))
                                .foregroundColor(.white)
                        }
                        .padding(.top, 30)

                        Text("FOCUSPATH")
                            .font(.system(size: 28, weight: .bold))
                            .foregroundColor(.terminalGreen)

                        Text(modeTitle)
                            .font(.system(size: 16))
                            .foregroundColor(.dimText)
                    }

                    VStack(spacing: 14) {
                        TextField("E-posta Adresi", text: $email)
                            .textInputStyle()
                            .keyboardType(.emailAddress)
                            .textContentType(.username)
                            .autocapitalization(.none)
                            .focused($focusedField, equals: .email)
                            .submitLabel(mode == .reset ? .send : .next)
                            .onSubmit {
                                if mode == .reset {
                                    submit()
                                } else {
                                    focusedField = .password
                                }
                            }

                        if mode != .reset {
                            SecureField("Şifre", text: $password)
                                .textInputStyle()
                                .textContentType(mode == .register ? .newPassword : .password)
                                .focused($focusedField, equals: .password)
                                .submitLabel(.done)
                                .onSubmit { submit() }

                            if mode == .login {
                                Button {
                                    switchToReset()
                                } label: {
                                    Text("Şifremi Unuttum")
                                        .font(.system(size: 13))
                                        .foregroundColor(.dimText)
                                        .frame(maxWidth: .infinity, alignment: .trailing)
                                }
                            }

                            Toggle("Beni Hatırla (Otomatik Giriş)", isOn: $rememberMe)
                                .tint(.terminalGreen)
                                .foregroundColor(.white)
                                .font(.system(size: 13))
                        }

                        if mode == .login {
                            HStack(spacing: 12) {
                                Divider()
                                    .background(Color.white.opacity(0.15))
                                Text(" veya ")
                                    .font(.system(size: 12))
                                    .foregroundColor(.dimText)
                                Divider()
                                    .background(Color.white.opacity(0.15))
                            }
                            .padding(.vertical, 4)

                            Button {
                                handleGoogleSignIn()
                            } label: {
                                HStack(spacing: 10) {
                                    Image(systemName: "g.circle.fill")
                                        .font(.system(size: 20))
                                    Text("Google ile Devam Et")
                                        .font(.system(size: 15, weight: .medium))
                                }
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 14)
                                .background(Color.surfaceColor)
                                .cornerRadius(12)
                                .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.white.opacity(0.12), lineWidth: 1))
                            }
                            .disabled(isLoading)
                        }

                        if !errorMessage.isEmpty {
                            VStack(alignment: .leading, spacing: 8) {
                                Text(errorMessage)
                                    .font(.system(size: 13))
                                    .foregroundColor(.accentRed)
                                    .fixedSize(horizontal: false, vertical: true)
                                if isServiceError {
                                    Button {
                                        handleLocalFallback()
                                    } label: {
                                        Text("⚠️ Servis Hatası: Yerel Modda Devam Et")
                                            .font(.system(size: 13, weight: .bold))
                                            .foregroundColor(.terminalGreen)
                                    }
                                    .disabled(isLoading)
                                }
                            }
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .padding(10)
                            .background(Color.accentRed.opacity(0.1))
                            .cornerRadius(10)
                        }

                        if !infoMessage.isEmpty {
                            Text(infoMessage)
                                .font(.system(size: 13))
                                .foregroundColor(.terminalGreen)
                                .fixedSize(horizontal: false, vertical: true)
                                .frame(maxWidth: .infinity, alignment: .leading)
                                .padding(10)
                                .background(Color.terminalGreen.opacity(0.1))
                                .cornerRadius(10)
                        }

                        HStack {
                            Button {
                                withAnimation {
                                    mode = mode == .register ? .login : .register
                                    errorMessage = ""
                                    infoMessage = ""
                                    isServiceError = false
                                }
                            } label: {
                                Text(mode == .register ? "Giriş Yap" : "Yeni Hesap")
                                    .font(.system(size: 14))
                                    .foregroundColor(.terminalGreen)
                            }

                            Spacer()

                            if mode == .login {
                                Button {
                                    handleGuestLogin()
                                } label: {
                                    Text("Misafir Girişi")
                                        .font(.system(size: 14))
                                        .foregroundColor(.dimText)
                                }
                                .disabled(isLoading)
                            }
                        }
                        .padding(.vertical, 6)

                        Button {
                            submit()
                        } label: {
                            HStack {
                                if isLoading {
                                    ProgressView()
                                        .tint(.black)
                                }
                                Text(confirmTitle)
                                    .font(.system(size: 17, weight: .bold))
                            }
                            .foregroundColor(.black)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 16)
                            .background(Color.terminalGreen)
                            .cornerRadius(14)
                        }
                        .disabled(isLoading)

                        Button {
                            dismiss()
                        } label: {
                            Text("İptal")
                                .font(.system(size: 15))
                                .foregroundColor(.dimText)
                                .padding(.vertical, 8)
                        }
                        .disabled(isLoading)

                        Spacer().frame(height: 24)
                    }
                    .padding(.horizontal)
                }
            }
            .onAppear {
                if email.isEmpty {
                    email = AuthService.shared.userEmail
                }
                rememberMe = UserDefaults.standard.bool(forKey: "remember_me")
            }
        }
    }

    private var modeTitle: String {
        switch mode {
        case .login: return "Hesabına Giriş Yap"
        case .register: return "Yeni Hesap Oluştur"
        case .reset: return "Şifre Sıfırla"
        }
    }

    private var confirmTitle: String {
        switch mode {
        case .login: return "Giriş Yap"
        case .register: return "Kayıt Ol"
        case .reset: return "Gönder"
        }
    }

    private func showError(_ message: String) {
        errorMessage = message
        isServiceError = message.localizedCaseInsensitiveContains("API key") || message.localizedCaseInsensitiveContains("internal error")
        infoMessage = ""
    }

    private func switchToReset() {
        mode = .reset
        errorMessage = ""
        infoMessage = ""
        isServiceError = false
        focusedField = .email
    }

    private func submit() {
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        guard !cleanEmail.isEmpty else {
            showError("Lütfen e-posta adresinizi girin.")
            return
        }

        if mode == .reset {
            isLoading = true
            appVM.authService.sendPasswordReset(email: cleanEmail) { result in
                Task { @MainActor in
                    isLoading = false
                    switch result {
                    case .success:
                        infoMessage = "Sıfırlama bağlantısı gönderildi. Lütfen e-postanızı (ve Spam/Gereksiz klasörünü) kontrol edin."
                        errorMessage = ""
                        isServiceError = false
                    case .failure(let error):
                        showError(error.localizedDescription)
                    }
                }
            }
            return
        }

        guard !password.isEmpty else {
            showError("Lütfen şifrenizi girin.")
            return
        }

        isLoading = true
        let completion: (Result<Void, Error>) -> Void = { [self] result in
            Task { @MainActor in
                isLoading = false
                switch result {
                case .success:
                    appVM.showWelcomeBanner(email: appVM.authService.userEmail)
                    dismiss()
                case .failure(let error):
                    showError(error.localizedDescription)
                }
            }
        }

        if mode == .register {
            appVM.authService.registerEmail(email: cleanEmail, password: password, rememberMe: rememberMe, completion: completion)
        } else {
            appVM.authService.loginEmail(email: cleanEmail, password: password, rememberMe: rememberMe, completion: completion)
        }
    }

    private func handleGoogleSignIn() {
        guard appVM.authService.isFirebaseConfigured else {
            showError("Google girişi için GoogleService-Info.plist gerekli. Yerel modda devam edebilirsiniz.")
            isServiceError = true
            return
        }
        guard let root = rootViewController() else { return }
        isLoading = true
        appVM.authService.signInWithGoogle(presenting: root) { result in
            Task { @MainActor in
                isLoading = false
                switch result {
                case .success:
                    appVM.showWelcomeBanner(email: appVM.authService.userEmail)
                    dismiss()
                case .failure(let error):
                    showError(error.localizedDescription)
                }
            }
        }
    }

    private func handleGuestLogin() {
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        let guestEmail: String
        if !cleanEmail.isEmpty && cleanEmail.contains("@") {
            guestEmail = cleanEmail
        } else {
            guestEmail = "guest_\(Int(Date().timeIntervalSince1970 * 1000) % 10000)@focuspath.local"
        }
        isLoading = true
        appVM.authService.loginLocal(email: guestEmail, password: "", rememberMe: false) { result in
            Task { @MainActor in
                isLoading = false
                appVM.showWelcomeBanner(email: guestEmail)
                dismiss()
            }
        }
    }

    private func handleLocalFallback() {
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        isLoading = true
        appVM.authService.loginLocal(email: cleanEmail, password: password, rememberMe: rememberMe) { result in
            Task { @MainActor in
                isLoading = false
                appVM.showWelcomeBanner(email: appVM.authService.userEmail)
                dismiss()
            }
        }
    }

    private func rootViewController() -> UIViewController? {
        let scenes = UIApplication.shared.connectedScenes
        let windowScene = scenes.compactMap { $0 as? UIWindowScene }.first
        return windowScene?.windows.first(where: { $0.isKeyWindow })?.rootViewController
    }
}

extension View {
    func textInputStyle() -> some View {
        self
            .padding()
            .background(Color.surfaceColor)
            .cornerRadius(12)
            .foregroundColor(.white)
            .font(.system(size: 16))
    }
}
