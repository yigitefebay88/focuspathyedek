import Foundation
import UIKit
import FirebaseCore
import FirebaseAuth
import FirebaseFirestore
import GoogleSignIn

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

    private var db: Firestore { Firestore.firestore() }
    private let defaults = UserDefaults.standard

    private init() {
        if let email = defaults.string(forKey: "saved_email"), !email.isEmpty {
            userEmail = email
        }
        if let name = defaults.string(forKey: "user_username"), !name.isEmpty {
            userName = name
        }
    }

    private struct RESTAuthResponse: Decodable {
        let idToken: String?
        let refreshToken: String?
        let email: String?
        let displayName: String?
        let photoUrl: String?
    }

    private func parseRESTError(data: Data) -> String {
        guard let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              let err = json["error"] as? [String: Any],
              let msg = err["message"] as? String else { return "Bilinmeyen hata oluştu." }
        if msg.contains("EMAIL_NOT_FOUND") { return "Bu e-posta ile kayıtlı hesap bulunamadı." }
        if msg.contains("INVALID_PASSWORD") || msg.contains("MISSING_PASSWORD") { return "Şifre yanlış." }
        if msg.contains("EMAIL_EXISTS") { return "Bu e-posta zaten kayıtlı. Giriş yapmayı deneyin." }
        if msg.contains("WEAK_PASSWORD") { return "Şifre en az 6 karakter olmalı." }
        if msg.contains("INVALID_EMAIL") { return "Geçersiz e-posta adresi." }
        if msg.contains("TOO_MANY_ATTEMPTS") { return "Çok fazla deneme. Daha sonra tekrar deneyin." }
        if msg.contains("OPERATION_NOT_ALLOWED") { return "E-posta/şifre girişi devre dışı." }
        if msg.contains("USER_DISABLED") { return "Bu hesap devre dışı bırakılmış." }
        return msg
    }

    private func handleRESTSuccess(email: String, displayName: String?, photoUrl: String?, rememberMe: Bool) {
        if rememberMe {
            defaults.set(true, forKey: "remember_me")
            defaults.set(email, forKey: "saved_email")
        }
        defaults.set(false, forKey: "is_local_mode")
        defaults.set(true, forKey: "rest_authenticated")
        userEmail = email
        userName = displayName ?? String(email.split(separator: "@").first ?? "Kullanıcı")
        userPhotoUrl = photoUrl
        defaults.set(userName, forKey: "user_username")
        defaults.set(userPhotoUrl ?? "", forKey: "user_photoUrl")
        authState = .authenticated
    }

    private func restRequest(endpoint: String, body: [String: Any], completion: @escaping (RESTAuthResponse?, String?) -> Void) {
        let url = URL(string: "https://identitytoolkit.googleapis.com/v1/accounts:\(endpoint)?key=\(AppConfig.firebaseAPIKey)")!
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpBody = try? JSONSerialization.data(withJSONObject: body)
        URLSession.shared.dataTask(with: request) { [weak self] data, _, error in
            if let error = error {
                completion(nil, error.localizedDescription)
                return
            }
            guard let data = data else {
                completion(nil, "Bilinmeyen hata oluştu.")
                return
            }
            if let resp = try? JSONDecoder().decode(RESTAuthResponse.self, from: data), resp.idToken != nil {
                completion(resp, nil)
            } else {
                completion(nil, self?.parseRESTError(data: data) ?? "Bilinmeyen hata.")
            }
        }.resume()
    }

    private func loginWithEmailREST(email: String, password: String, rememberMe: Bool, completion: @escaping (Result<Void, Error>) -> Void) {
        restRequest(endpoint: "signInWithPassword", body: ["email": email, "password": password, "returnSecureToken": true]) { [weak self] resp, errMsg in
            guard let self = self else { return }
            if let resp = resp {
                self.handleRESTSuccess(email: email, displayName: resp.displayName, photoUrl: resp.photoUrl, rememberMe: rememberMe)
                completion(.success(()))
            } else if let msg = errMsg {
                if msg.lowercased().contains("network") || msg.lowercased().contains("internet") {
                    self.loginLocal(email: email, password: password, rememberMe: rememberMe, completion: completion)
                } else {
                    self.errorMessage = msg
                    completion(.failure(NSError(domain: "AuthService", code: -1, userInfo: [NSLocalizedDescriptionKey: msg])))
                }
            }
        }
    }

    private func registerWithEmailREST(email: String, password: String, rememberMe: Bool, completion: @escaping (Result<Void, Error>) -> Void) {
        restRequest(endpoint: "signUp", body: ["email": email, "password": password, "returnSecureToken": true]) { [weak self] resp, errMsg in
            guard let self = self else { return }
            if let resp = resp {
                self.handleRESTSuccess(email: email, displayName: resp.displayName, photoUrl: resp.photoUrl, rememberMe: rememberMe)
                completion(.success(()))
            } else if let msg = errMsg {
                self.errorMessage = msg
                completion(.failure(NSError(domain: "AuthService", code: -1, userInfo: [NSLocalizedDescriptionKey: msg])))
            }
        }
    }

    private func sendPasswordResetREST(email: String, completion: @escaping (Result<Void, Error>) -> Void) {
        let url = URL(string: "https://identitytoolkit.googleapis.com/v1/accounts:sendOobCode?key=\(AppConfig.firebaseAPIKey)")!
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpBody = try? JSONSerialization.data(withJSONObject: ["requestType": "PASSWORD_RESET", "email": email])
        URLSession.shared.dataTask(with: request) { [weak self] data, _, error in
            if let error = error {
                completion(.failure(error))
                return
            }
            guard let data = data else {
                completion(.failure(NSError(domain: "AuthService", code: -1, userInfo: [NSLocalizedDescriptionKey: "Bilinmeyen hata."])))
                return
            }
            if let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any], json["error"] != nil {
                let msg = self?.parseRESTError(data: data) ?? "Bilinmeyen hata."
                completion(.failure(NSError(domain: "AuthService", code: -1, userInfo: [NSLocalizedDescriptionKey: msg])))
            } else {
                completion(.success(()))
            }
        }.resume()
    }

    func observeAuthState() {
        if !isFirebaseConfigured {
            if defaults.bool(forKey: "rest_authenticated") {
                userEmail = defaults.string(forKey: "saved_email") ?? ""
                userName = defaults.string(forKey: "user_username") ?? "Kullanıcı"
                userPhotoUrl = defaults.string(forKey: "user_photoUrl")
                authState = .authenticated
            } else if defaults.bool(forKey: "is_local_mode") || defaults.bool(forKey: "remember_me") {
                userEmail = defaults.string(forKey: "saved_email") ?? "misafir@focuspath.com"
                authState = .localMode
            } else {
                authState = .unauthenticated
            }
            return
        }

        Auth.auth().addStateDidChangeListener { [weak self] _, user in
            guard let self = self else { return }
            if let user = user {
                self.currentUser = user
                self.userEmail = user.email ?? ""
                self.userName = user.displayName ?? String(user.email?.split(separator: "@").first ?? "")
                self.userPhotoUrl = user.photoURL?.absoluteString
                self.authState = .authenticated
                self.defaults.set(false, forKey: "is_local_mode")
            } else {
                if self.defaults.bool(forKey: "is_local_mode") {
                    self.authState = .localMode
                } else {
                    self.authState = .unauthenticated
                }
            }
        }
    }

    func loginEmail(email: String, password: String, rememberMe: Bool, completion: @escaping (Result<Void, Error>) -> Void) {
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        let cleanPass = password.trimmingCharacters(in: .whitespacesAndNewlines)
        if !isFirebaseConfigured {
            if AppConfig.hasFirebaseAPIKey {
                loginWithEmailREST(email: cleanEmail, password: cleanPass, rememberMe: rememberMe, completion: completion)
            } else {
                loginLocal(email: cleanEmail, password: cleanPass, rememberMe: rememberMe, completion: completion)
            }
            return
        }

        Auth.auth().signIn(withEmail: cleanEmail, password: cleanPass) { [weak self] result, error in
            guard let self = self else { return }
            if let error = error {
                let nsError = error as NSError
                if nsError.code == AuthErrorCode.networkError.rawValue {
                    self.loginLocal(email: cleanEmail, password: cleanPass, rememberMe: rememberMe, completion: completion)
                } else {
                    self.createAccountOnLoginFailure(email: cleanEmail, password: cleanPass, rememberMe: rememberMe, completion: completion)
                }
            } else {
                self.handleSuccessfulLogin(user: result?.user, email: cleanEmail, rememberMe: rememberMe)
                completion(.success(()))
            }
        }
    }

    private func createAccountOnLoginFailure(email: String, password: String, rememberMe: Bool, completion: @escaping (Result<Void, Error>) -> Void) {
        Auth.auth().createUser(withEmail: email, password: password) { [weak self] result, error in
            guard let self = self else { return }
            if let error = error {
                let nsError = error as NSError
                if nsError.code == AuthErrorCode.emailAlreadyInUse.rawValue {
                    self.errorMessage = "Şifre yanlış. Bu e-posta Google ile kayıtlıysa \"Google ile Devam Et\"i kullanın ya da şifrenizi sıfırlayın."
                } else if nsError.code == AuthErrorCode.weakPassword.rawValue {
                    self.errorMessage = "Şifre en az 6 karakter olmalı."
                } else if nsError.code == AuthErrorCode.invalidEmail.rawValue {
                    self.errorMessage = "Geçersiz e-posta adresi."
                } else if nsError.code == AuthErrorCode.networkError.rawValue {
                    self.loginLocal(email: email, password: password, rememberMe: rememberMe, completion: completion)
                    return
                } else {
                    self.errorMessage = error.localizedDescription
                }
                completion(.failure(error))
            } else {
                self.handleSuccessfulLogin(user: result?.user, email: email, rememberMe: rememberMe)
                self.createUserProfile(email: email)
                completion(.success(()))
            }
        }
    }

    private func handleSuccessfulLogin(user: User?, email: String, rememberMe: Bool) {
        if rememberMe {
            defaults.set(true, forKey: "remember_me")
            defaults.set(email, forKey: "saved_email")
        }
        defaults.set(false, forKey: "is_local_mode")
        currentUser = user
        userEmail = email
        userName = user?.displayName ?? String(email.split(separator: "@").first ?? "")
        userPhotoUrl = user?.photoURL?.absoluteString
        defaults.set(userName, forKey: "user_username")
        defaults.set(userPhotoUrl ?? "", forKey: "user_photoUrl")
    }

    func registerEmail(email: String, password: String, rememberMe: Bool, completion: @escaping (Result<Void, Error>) -> Void) {
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        let cleanPass = password.trimmingCharacters(in: .whitespacesAndNewlines)
        if !isFirebaseConfigured {
            if AppConfig.hasFirebaseAPIKey {
                registerWithEmailREST(email: cleanEmail, password: cleanPass, rememberMe: rememberMe, completion: completion)
            } else {
                loginLocal(email: cleanEmail, password: cleanPass, rememberMe: rememberMe, completion: completion)
            }
            return
        }

        Auth.auth().createUser(withEmail: cleanEmail, password: cleanPass) { [weak self] result, error in
            guard let self = self else { return }
            if let error = error {
                self.errorMessage = error.localizedDescription
                completion(.failure(error))
            } else if let user = result?.user {
                self.handleSuccessfulLogin(user: user, email: cleanEmail, rememberMe: rememberMe)
                self.createUserProfile(email: cleanEmail)
                completion(.success(()))
            }
        }
    }

    func loginLocal(email: String, password: String, rememberMe: Bool, completion: @escaping (Result<Void, Error>) -> Void) {
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        let finalEmail = cleanEmail.isEmpty ? "misafir@focuspath.com" : cleanEmail
        defaults.set(true, forKey: "is_local_mode")
        if rememberMe {
            defaults.set(true, forKey: "remember_me")
            defaults.set(finalEmail, forKey: "saved_email")
        } else {
            defaults.set(false, forKey: "remember_me")
        }
        userEmail = finalEmail
        userName = String(finalEmail.split(separator: "@").first ?? "Kullanıcı")
        userPhotoUrl = nil
        defaults.set(userName, forKey: "user_username")
        defaults.set("", forKey: "user_photoUrl")
        currentUser = nil
        authState = .localMode
        if isFirebaseConfigured {
            Auth.auth().signInAnonymously { [weak self] result, _ in
                self?.currentUser = result?.user
            }
        }
        completion(.success(()))
    }

    func sendPasswordReset(email: String, completion: @escaping (Result<Void, Error>) -> Void) {
        if !isFirebaseConfigured {
            if AppConfig.hasFirebaseAPIKey {
                let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
                sendPasswordResetREST(email: cleanEmail, completion: completion)
            } else {
                completion(.success(()))
            }
            return
        }
        let cleanEmail = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        Auth.auth().sendPasswordReset(withEmail: cleanEmail) { error in
            if let error = error {
                completion(.failure(error))
            } else {
                completion(.success(()))
            }
        }
    }

    func signInWithGoogle(presenting viewController: UIViewController, completion: @escaping (Result<Void, Error>) -> Void) {
        guard isFirebaseConfigured, let clientID = FirebaseApp.app()?.options.clientID else {
            let error = NSError(
                domain: "AuthService",
                code: -1,
                userInfo: [NSLocalizedDescriptionKey: "Google girişi için GoogleService-Info.plist gerekli. Yerel modda devam edebilirsiniz."]
            )
            completion(.failure(error))
            return
        }
        Task { @MainActor in
            do {
                GIDSignIn.sharedInstance.configuration = GIDConfiguration(clientID: clientID)
                let result = try await GIDSignIn.sharedInstance.signIn(withPresenting: viewController)
                guard let idToken = result.user.idToken?.tokenString else {
                    let error = NSError(
                        domain: "AuthService",
                        code: -2,
                        userInfo: [NSLocalizedDescriptionKey: "Google kimlik doğrulaması başarısız."]
                    )
                    self.errorMessage = error.localizedDescription
                    completion(.failure(error))
                    return
                }
                let credential = GoogleAuthProvider.credential(withIDToken: idToken, accessToken: result.user.accessToken.tokenString)
                let authResult = try await Auth.auth().signIn(with: credential)
                let user = authResult.user
                self.currentUser = user
                self.userEmail = user.email ?? ""
                self.userName = user.displayName ?? String(self.userEmail.split(separator: "@").first ?? "")
                self.userPhotoUrl = user.photoURL?.absoluteString
                self.defaults.set(false, forKey: "is_local_mode")
                self.defaults.set(self.userName, forKey: "user_username")
                self.defaults.set(self.userPhotoUrl ?? "", forKey: "user_photoUrl")
                completion(.success(()))
            } catch {
                self.errorMessage = error.localizedDescription
                completion(.failure(error))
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
        defaults.removeObject(forKey: "remember_me")
        defaults.removeObject(forKey: "is_local_mode")
        defaults.removeObject(forKey: "rest_authenticated")
        currentUser = nil
        userEmail = ""
        userName = ""
        userPhotoUrl = nil
        authState = .unauthenticated
    }

    private func createUserProfile(email: String) {
        guard isFirebaseConfigured else { return }
        let username = email.components(separatedBy: "@").first ?? "Kullanıcı"
        let profile: [String: Any] = [
            "email": email,
            "username": username,
            "xp": 0,
            "coins": 0,
            "level": 1,
            "photoUrl": "",
            "createdAt": Timestamp()
        ]
        db.collection("users").document(email).setData(profile) { _ in }
    }
}
