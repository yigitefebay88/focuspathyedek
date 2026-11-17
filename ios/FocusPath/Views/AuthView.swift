import SwiftUI

struct AuthView: View {
    @EnvironmentObject var appVM: AppViewModel
    @EnvironmentObject var lang: LanguageManager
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
                    HStack {
                        Spacer()
                        LanguagePickerMenu()
                    }
                    .padding(.top, 8)

                    VStack(spacing: 12) {
                        ZStack {
                            Circle()
                                .fill(RadialGradient(
                                    colors: [Color.terminalGreen.opacity(0.3), Color.clear],
                                    center: .center, startRadius: 40, endRadius: 110
                                ))
                                .frame(width: 200, height: 200)

                            Image("app_robot")
                                .resizable()
                                .scaledToFill()
                                .frame(width: 140, height: 140)
                                .clipShape(RoundedRectangle(cornerRadius: 32, style: .continuous))
                                .shadow(color: Color.terminalGreen.opacity(0.5), radius: 20)
                        }
                        .padding(.top, 4)

                        Text("FOCUSPATH")
                            .font(.system(size: 28, weight: .bold))
                            .foregroundColor(.terminalGreen)

                        Text(modeTitle)
                            .font(.system(size: 16))
                            .foregroundColor(.dimText)
                    }

                    VStack(spacing: 14) {
                        TextField(L.tt("E-posta Adresi", "Email Address"), text: $email)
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
                            SecureField(L.tt("Şifre", "Password"), text: $password)
                                .textInputStyle()
                                .textContentType(mode == .register ? .newPassword : .password)
                                .focused($focusedField, equals: .password)
                                .submitLabel(.done)
                                .onSubmit { submit() }

                            if mode == .login {
                                Button {
                                    switchToReset()
                                } label: {
                                    Text(L.tt("Şifremi Unuttum", "Forgot Password"))
                                        .font(.system(size: 13))
                                        .foregroundColor(.dimText)
                                        .frame(maxWidth: .infinity, alignment: .trailing)
                                }
                            }

                            Toggle(L.tt("Beni Hatırla", "Remember Me"), isOn: $rememberMe)
                                .onChange(of: rememberMe) { _, newValue in
                                    if !newValue {
                                        UserDefaults.standard.set(false, forKey: "remember_me")
                                        UserDefaults.standard.removeObject(forKey: "saved_email")
                                        KeychainStore.delete("saved_email")
                                        KeychainStore.delete("saved_password")
                                    }
                                }
                                .tint(.terminalGreen)
                                .foregroundColor(.white)
                                .font(.system(size: 13))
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
                                        Text(L.tt("⚠️ Servis Hatası: Yerel Modda Devam Et", "⚠️ Service Error: Continue in Local Mode"))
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
                                Text(mode == .register ? L.tt("Giriş Yap", "Log In") : L.tt("Yeni Hesap", "New Account"))
                                    .font(.system(size: 14))
                                    .foregroundColor(.terminalGreen)
                            }

                            Spacer()

                            if mode == .login {
                                Button {
                                    handleGuestLogin()
                                } label: {
                                    Text(L.tt("Misafir Girişi", "Guest Login"))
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
                            Text(L.tt("İptal", "Cancel"))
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
            .id(lang.code)
            .onAppear {
                let remembered = UserDefaults.standard.bool(forKey: "remember_me")
                rememberMe = remembered
                if remembered {
                    if let savedEmail = KeychainStore.load("saved_email"), !savedEmail.isEmpty {
                        email = savedEmail
                    } else if let storedEmail = UserDefaults.standard.string(forKey: "saved_email"), !storedEmail.isEmpty {
                        email = storedEmail
                    }
                    if let savedPassword = KeychainStore.load("saved_password"), !savedPassword.isEmpty {
                        password = savedPassword
                    }
                } else if email.isEmpty {
                    email = AuthService.shared.userEmail
                }
            }
        }
    }

    private var modeTitle: String {
        switch mode {
        case .login: return L.tt("Hesabına Giriş Yap", "Sign In to Your Account")
        case .register: return L.tt("Yeni Hesap Oluştur", "Create a New Account")
        case .reset: return L.tt("Şifre Sıfırla", "Reset Password")
        }
    }

    private var confirmTitle: String {
        switch mode {
        case .login: return L.tt("Giriş Yap", "Log In")
        case .register: return L.tt("Kayıt Ol", "Sign Up")
        case .reset: return L.tt("Gönder", "Send")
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
            showError(L.tt("Lütfen e-posta adresinizi girin.", "Please enter your email address."))
            return
        }

        if mode == .reset {
            isLoading = true
            appVM.authService.sendPasswordReset(email: cleanEmail) { result in
                Task { @MainActor in
                    isLoading = false
                    switch result {
                    case .success:
                        infoMessage = L.tt("Sıfırlama bağlantısı gönderildi. Lütfen e-postanızı (ve Spam/Gereksiz klasörünü) kontrol edin.", "Reset link sent. Please check your email (and your Spam/Junk folder).")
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
            showError(L.tt("Lütfen şifrenizi girin.", "Please enter your password."))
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
