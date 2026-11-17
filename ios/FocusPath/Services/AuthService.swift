import Foundation
import UIKit
import FirebaseCore
import FirebaseAuth

enum AuthState {
    case loading
    case authenticated
    case unauthenticated
    case localMode
}

final class AuthService: ObservableObject {
    static let shared = AuthService()

    @Published var authState: AuthState = .loading
    @Published var currentUser: User?
    @Published var userEmail: String = ""
    @Published var userName: String = ""
    @Published var userPhotoUrl: String? = nil
    @Published var errorMessage: String = ""
    var isFirebaseConfigured: Bool = false

    private let defaults = UserDefaults.standard
    private var didAttemptAutoLogin = false

    private init() {
        if let email = defaults.string(forKey: "saved_email"), !email.isEmpty {
            userEmail = email
        }
        if let name = defaults.string(forKey: "user_username"), !name.isEmpty {
            userName = name
        }
    }

    func observeAuthState() {
        if !isFirebaseConfigured {
            if defaults.bool(forKey: "is_local_mode") {
                userEmail = defaults.string(forKey: "saved_email") ?? ""
                userName = defaults.string(forKey: "user_username") ?? "Kullanıcı"
                userPhotoUrl = defaults.string(forKey: "user_photoUrl")
                authState = .localMode
            } else {
                authState = .unauthenticated
            }
            return
        }

        Auth.auth().addStateDidChangeListener { [weak self] _, user in
            guard let self = self else { return }
            let isLocal = self.defaults.bool(forKey: "is_local_mode")
            if let user = user {
                self.currentUser = user
                if isLocal {
                    self.authState = .localMode
                } else {
                    self.userEmail = user.email ?? ""
                    self.userName = user.displayName ?? String((user.email ?? "").split(separator: "@").first ?? "")
                    self.userPhotoUrl = user.photoURL?.absoluteString
                    self.authState = .authenticated
                }
            } else {
                self.currentUser = nil
                self.authState = isLocal ? .localMode : .unauthenticated
            }
        }
        autoLogin()
    }

    private func autoLogin() {
        guard !didAttemptAutoLogin else { return }
        didAttemptAutoLogin = true
        guard defaults.bool(forKey: "remember_me") else { return }
        guard let savedEmail = KeychainStore.load("saved_email"), !savedEmail.isEmpty,
              let savedPassword = KeychainStore.load("saved_password"), !savedPassword.isEmpty else { return }
        let current = Auth.auth().currentUser
        guard current == nil || current!.isAnonymous else { return }
        loginEmail(email: savedEmail, password: savedPassword, rememberMe: true) { [weak self] result in
            if case .failure = result {
                self?.loginLocal(email: savedEmail, password: savedPassword, rememberMe: false) { _ in }
            }
        }
    }

    func loginEmail(email: String, password: String, rememberMe: Bool, completion: @escaping (Result<Void, Error>) -> Void) {
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        let cleanPass = password.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !cleanEmail.isEmpty else {
            fail("E-posta boş olamaz.", completion)
            return
        }
        guard isFirebaseConfigured else {
            loginLocal(email: cleanEmail, password: cleanPass, rememberMe: rememberMe, completion: completion)
            return
        }

        Auth.auth().signIn(withEmail: cleanEmail, password: cleanPass) { [weak self] result, error in
            guard let self = self else { return }
            if error == nil, let user = result?.user {
                self.handleSuccessfulLogin(user: user, email: cleanEmail, password: cleanPass, rememberMe: rememberMe)
                completion(.success(()))
                return
            }
            if (error as NSError?)?.code == AuthErrorCode.networkError.rawValue {
                self.loginLocal(email: cleanEmail, password: cleanPass, rememberMe: rememberMe, completion: completion)
                return
            }
            Auth.auth().createUser(withEmail: cleanEmail, password: cleanPass) { [weak self] created, createError in
                guard let self = self else { return }
                if createError == nil, let user = created?.user {
                    self.handleSuccessfulLogin(user: user, email: cleanEmail, password: cleanPass, rememberMe: rememberMe)
                    completion(.success(()))
                    return
                }
                let code = (createError as NSError?)?.code
                if code == AuthErrorCode.emailAlreadyInUse.rawValue {
                    self.fail("Şifre yanlış. Şifrenizi unuttuysanız sıfırlayabilirsiniz.", completion)
                } else if code == AuthErrorCode.weakPassword.rawValue {
                    self.fail("Şifre en az 6 karakter olmalı.", completion)
                } else if code == AuthErrorCode.invalidCredential.rawValue || code == AuthErrorCode.invalidEmail.rawValue {
                    self.fail("Geçersiz e-posta veya şifre.", completion)
                } else if code == AuthErrorCode.networkError.rawValue {
                    self.loginLocal(email: cleanEmail, password: cleanPass, rememberMe: rememberMe, completion: completion)
                } else {
                    self.fail(Self.describe(createError), completion)
                }
            }
        }
    }

    func registerEmail(email: String, password: String, rememberMe: Bool, completion: @escaping (Result<Void, Error>) -> Void) {
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        let cleanPass = password.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !cleanEmail.isEmpty else {
            fail("E-posta boş olamaz.", completion)
            return
        }
        guard isFirebaseConfigured else {
            loginLocal(email: cleanEmail, password: cleanPass, rememberMe: rememberMe, completion: completion)
            return
        }

        Auth.auth().createUser(withEmail: cleanEmail, password: cleanPass) { [weak self] result, error in
            guard let self = self else { return }
            if error == nil, let user = result?.user {
                self.handleSuccessfulLogin(user: user, email: cleanEmail, password: cleanPass, rememberMe: rememberMe)
                completion(.success(()))
                return
            }
            let code = (error as NSError?)?.code
            if code == AuthErrorCode.emailAlreadyInUse.rawValue {
                self.fail("Bu e-posta zaten kayıtlı. Giriş yapmayı deneyin.", completion)
            } else if code == AuthErrorCode.weakPassword.rawValue {
                self.fail("Şifre en az 6 karakter olmalı.", completion)
            } else if code == AuthErrorCode.invalidEmail.rawValue || code == AuthErrorCode.invalidCredential.rawValue {
                self.fail("Geçersiz e-posta adresi.", completion)
            } else if code == AuthErrorCode.networkError.rawValue {
                self.loginLocal(email: cleanEmail, password: cleanPass, rememberMe: true, completion: completion)
            } else {
                self.fail(Self.describe(error), completion)
            }
        }
    }

    private func handleSuccessfulLogin(user: User?, email: String, password: String, rememberMe: Bool) {
        if rememberMe {
            defaults.set(true, forKey: "remember_me")
            defaults.set(email, forKey: "saved_email")
            KeychainStore.save(email, for: "saved_email")
            KeychainStore.save(password, for: "saved_password")
        }
        defaults.set(false, forKey: "is_local_mode")
        currentUser = user
        userEmail = email.lowercased()
        userName = user?.displayName ?? String(email.split(separator: "@").first ?? "")
        userPhotoUrl = user?.photoURL?.absoluteString
        defaults.set(userName, forKey: "user_username")
        defaults.set(userPhotoUrl ?? "", forKey: "user_photoUrl")
    }

    func loginLocal(email: String, password: String, rememberMe: Bool, completion: @escaping (Result<Void, Error>) -> Void) {
        var cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if cleanEmail.isEmpty {
            if let saved = defaults.string(forKey: "saved_email"), !saved.isEmpty {
                cleanEmail = saved
            } else if let existing = defaults.string(forKey: "guest_email"), !existing.isEmpty {
                cleanEmail = existing
            } else {
                cleanEmail = "misafir_\(Self.randomHex(8))@focuspath.app"
                defaults.set(cleanEmail, forKey: "guest_email")
            }
        }
        if rememberMe {
            defaults.set(true, forKey: "remember_me")
            defaults.set(cleanEmail, forKey: "saved_email")
            KeychainStore.save(cleanEmail, for: "saved_email")
            KeychainStore.save(password, for: "saved_password")
        }

        let nameFromEmail = String(cleanEmail.split(separator: "@").first ?? "User")
        let storedName = defaults.string(forKey: "user_username")
        let storedEmail = defaults.string(forKey: "saved_email")?.lowercased()
        let resolvedName: String
        if isGuestEmail(cleanEmail) {
            var suffix = nameFromEmail
            if suffix.hasPrefix("misafir_") { suffix.removeFirst("misafir_".count) }
            if suffix.hasPrefix("guest_") { suffix.removeFirst("guest_".count) }
            resolvedName = "Misafir-\(suffix)"
        } else if let storedName = storedName, !isGuestName(storedName), storedEmail == cleanEmail {
            resolvedName = storedName
        } else {
            resolvedName = nameFromEmail
        }

        let storedPhoto = defaults.string(forKey: "user_photoUrl")
        let sameAccount = storedEmail == cleanEmail
        userEmail = cleanEmail
        userName = resolvedName
        userPhotoUrl = sameAccount ? storedPhoto : nil
        defaults.set(resolvedName, forKey: "user_username")
        if sameAccount, let storedPhoto = storedPhoto {
            defaults.set(storedPhoto, forKey: "user_photoUrl")
        } else {
            defaults.removeObject(forKey: "user_photoUrl")
        }
        defaults.set(true, forKey: "is_local_mode")
        defaults.set(cleanEmail, forKey: "local_mode_email")
        authState = .localMode

        if isFirebaseConfigured, Auth.auth().currentUser == nil {
            Auth.auth().signInAnonymously { [weak self] result, _ in
                self?.currentUser = result?.user
            }
        }
        completion(.success(()))
    }

    func sendPasswordReset(email: String, completion: @escaping (Result<Void, Error>) -> Void) {
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        guard isFirebaseConfigured else {
            completion(.success(()))
            return
        }
        Auth.auth().sendPasswordReset(withEmail: cleanEmail) { error in
            if let error = error {
                completion(.failure(error))
            } else {
                completion(.success(()))
            }
        }
    }

    func signOut() {
        if isFirebaseConfigured {
            do {
                try Auth.auth().signOut()
            } catch {
                errorMessage = error.localizedDescription
            }
        }
        let remembered = defaults.bool(forKey: "remember_me")
        if !remembered {
            KeychainStore.delete("saved_email")
            KeychainStore.delete("saved_password")
            defaults.removeObject(forKey: "saved_email")
            defaults.removeObject(forKey: "remember_me")
        }
        defaults.removeObject(forKey: "is_local_mode")
        defaults.removeObject(forKey: "rest_authenticated")
        currentUser = nil
        userEmail = ""
        userName = ""
        userPhotoUrl = nil
        authState = .unauthenticated
    }

    func deleteAccount(completion: @escaping (Result<Void, Error>) -> Void) {
        let email = userEmail
        let uid = currentUser?.uid
        Task {
            await FirestoreService.shared.deleteUserData(email: email, uid: uid)
            if isFirebaseConfigured, let user = Auth.auth().currentUser {
                do {
                    try await user.delete()
                } catch {
                    await MainActor.run {
                        self.errorMessage = error.localizedDescription
                        completion(.failure(error))
                    }
                    return
                }
            }
            await MainActor.run {
                self.clearLocalAccount()
                completion(.success(()))
            }
        }
    }

    private func clearLocalAccount() {
        KeychainStore.delete("saved_email")
        KeychainStore.delete("saved_password")
        for key in ["saved_email", "remember_me", "is_local_mode", "rest_authenticated", "user_username", "user_photo_url", "user_xp", "user_coins", "office_level", "unlocked_items", "is_premium"] {
            defaults.removeObject(forKey: key)
        }
        currentUser = nil
        userEmail = ""
        userName = ""
        userPhotoUrl = nil
        authState = .unauthenticated
    }

    private func fail(_ message: String, _ completion: @escaping (Result<Void, Error>) -> Void) {
        errorMessage = message
        completion(.failure(NSError(domain: "AuthService", code: -1, userInfo: [NSLocalizedDescriptionKey: message])))
    }

    static func describe(_ error: Error?) -> String {
        guard let error = error as NSError? else { return "Giriş yapılamadı." }
        print("[Auth] code=\(error.code) domain=\(error.domain) desc=\(error.localizedDescription) userInfo=\(error.userInfo)")
        let raw = (error.userInfo[NSLocalizedFailureReasonErrorKey] as? String)
            ?? (error.userInfo["message"] as? String)
            ?? error.localizedDescription
        if raw.contains("CONFIGURATION_NOT_FOUND") || raw.contains("configuration not found") {
            return "Sunucuda e-posta girişi yapılandırılmamış. Firebase Console'da Authentication bölümünü etkinleştirin."
        }
        if raw.contains("internal error") || raw.contains("Internal error") || error.code == 17999 {
            return "Firebase Authentication bu projede etkin değil. Console > Authentication > Sign-in method altından E-posta/Şifre yöntemini açın."
        }
        if raw.contains("OPERATION_NOT_ALLOWED") || raw.contains("operation-not-allowed") {
            return "E-posta/şifre girişi bu projede kapalı. Firebase Console'da Authentication > Sign-in method altından açın."
        }
        if raw.contains("API key not valid") || raw.contains("API_KEY_INVALID") {
            return "Firebase API anahtarı geçersiz. GoogleService-Info.plist dosyasını kontrol edin."
        }
        if raw.contains("TOO_MANY_ATTEMPTS_TRY_LATER") {
            return "Çok fazla deneme yapıldı. Lütfen biraz sonra tekrar deneyin."
        }
        if raw.contains("USER_DISABLED") {
            return "Bu hesap devre dışı bırakılmış."
        }
        return "Giriş yapılamadı: \(raw)"
    }

    private func isGuestEmail(_ email: String) -> Bool {
        email.hasPrefix("misafir_") || email.hasPrefix("guest_")
    }

    private func isGuestName(_ name: String?) -> Bool {
        guard let name = name?.trimmingCharacters(in: .whitespacesAndNewlines), !name.isEmpty else { return true }
        return name == "ANONYMOUS" || name == "User" || name.hasPrefix("Misafir-") || name.hasPrefix("guest_")
    }

    private static func randomHex(_ length: Int) -> String {
        let raw = UUID().uuidString.replacingOccurrences(of: "-", with: "").lowercased()
        return String(raw.prefix(length))
    }
}
