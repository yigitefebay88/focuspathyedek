import SwiftUI

struct FriendsView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var searchEmail = ""
    @State private var isSearching = false
    @State private var selectedFriendForTask: LeaderboardUser? = nil
    @State private var taskTargetFriend: LeaderboardUser? = nil
    @State private var taskTitleInput = ""
    @State private var taskRewardInput = "50"
    @State private var chatFriend: LeaderboardUser? = nil
    @State private var toastMessage = ""

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            VStack(spacing: 0) {
                header
                    .padding(.horizontal, 20)
                    .padding(.top, 20)

                Spacer().frame(height: 16)

                searchField
                    .padding(.horizontal, 20)

                Spacer().frame(height: 8)

                Button {
                    search()
                } label: {
                    Text("Kullanıcı Ara")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(.black)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(Color.terminalGreen)
                        .cornerRadius(12)
                }
                .padding(.horizontal, 20)

                if !appVM.friendSearchStatus.isEmpty {
                    Text(appVM.friendSearchStatus)
                        .font(.system(size: 12))
                        .foregroundColor(Color.terminalGreen)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .padding(.horizontal, 20)
                        .padding(.top, 4)
                }

                if let foundUser = appVM.searchedUser {
                    searchResultCard(foundUser)
                        .padding(.horizontal, 20)
                        .padding(.vertical, 8)
                }

                Spacer().frame(height: 12)

                if !appVM.cloudFriendRequests.isEmpty {
                    requestsSection
                    Spacer().frame(height: 12)
                }

                Text("👥 ARKADAŞLARIM")
                    .font(.system(size: 10, weight: .bold))
                    .foregroundColor(Color.white.opacity(0.8))
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.horizontal, 20)

                friendsList

                Spacer().frame(height: 16)

                Button {
                    dismiss()
                } label: {
                    Text("Kapat")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 14)
                        .background(Color(red: 0.098, green: 0.463, blue: 0.824))
                        .cornerRadius(12)
                }
                .padding(.horizontal, 20)
                .padding(.bottom, 20)
            }
        }
        .overlay(alignment: .bottom) {
            if !toastMessage.isEmpty {
                Text(toastMessage)
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundColor(.black)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 10)
                    .background(Color.terminalGreen)
                    .cornerRadius(12)
                    .padding(.bottom, 90)
                    .transition(.opacity)
            }
        }
        .animation(.easeInOut(duration: 0.2), value: toastMessage)
        .alert(
            "🎯 \(selectedFriendForTask?.name ?? "") adlı kullanıcıya görev yaz",
            isPresented: Binding(
                get: { selectedFriendForTask != nil },
                set: { if !$0 { selectedFriendForTask = nil } }
            )
        ) {
            TextField("Görev Açıklaması (Örn: 30 dk kod yaz)", text: $taskTitleInput)
            TextField("Ödül (Coin)", text: $taskRewardInput)
            Button("İptal", role: .cancel) {
                selectedFriendForTask = nil
                taskTargetFriend = nil
            }
            Button("Gönder") {
                sendTask()
            }
        }
        .sheet(item: $chatFriend) { friend in
            DirectChatView(friend: friend)
                .environmentObject(appVM)
        }
    }

    private var header: some View {
        HStack(spacing: 12) {
            Text("👥")
                .font(.system(size: 24))
            Text("ARKADAŞ SİSTEMİ")
                .font(.system(size: 22, weight: .heavy))
                .foregroundColor(Color.terminalGreen)
                .lineLimit(1)
                .minimumScaleFactor(0.7)
            Spacer()
        }
    }

    private var searchField: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("E-posta ile Ara")
                .font(.system(size: 11))
                .foregroundColor(.gray)
            TextField("", text: $searchEmail)
                .font(.system(size: 15))
                .foregroundColor(.white)
                .textInputAutocapitalization(.never)
                .keyboardType(.emailAddress)
                .padding(.vertical, 8)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 6)
        .background(Color.surfaceColor)
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.white.opacity(0.3), lineWidth: 1))
    }

    private func searchResultCard(_ foundUser: LeaderboardUser) -> some View {
        HStack {
            VStack(alignment: .leading, spacing: 2) {
                Text(foundUser.name)
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(.white)
                Text("XP: \(foundUser.score)")
                    .font(.system(size: 12))
                    .foregroundColor(Color.white.opacity(0.8))
            }
            Spacer()
            Button {
                addFriend(foundUser)
            } label: {
                Text("Ekle")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(.black)
                    .padding(.horizontal, 14)
                    .padding(.vertical, 8)
                    .background(Color.terminalGreen)
                    .cornerRadius(8)
            }
        }
        .padding(12)
        .background(Color.black.opacity(0.5))
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 0.5))
    }

    private var requestsSection: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("📩 GELEN İSTEKLER")
                .font(.system(size: 10, weight: .bold))
                .foregroundColor(Color.terminalGreen)
                .padding(.horizontal, 20)

            ScrollView {
                LazyVStack(spacing: 4) {
                    ForEach(appVM.cloudFriendRequests) { request in
                        HStack {
                            Text(request.name)
                                .font(.system(size: 13))
                                .foregroundColor(.white)
                            Spacer()
                            Button {
                                Task {
                                    let message = await appVM.acceptFriendRequest(request)
                                    showToast(message)
                                }
                            } label: {
                                Text("Kabul")
                                    .font(.system(size: 11, weight: .bold))
                                    .foregroundColor(.black)
                                    .padding(.horizontal, 8)
                                    .padding(.vertical, 4)
                                    .background(Color.green)
                                    .cornerRadius(8)
                            }
                        }
                        .padding(8)
                        .background(Color.white.opacity(0.05))
                        .cornerRadius(8)
                    }
                }
                .padding(.horizontal, 20)
            }
            .frame(height: 100)
        }
    }

    private var friendsList: some View {
        ScrollView {
            LazyVStack(spacing: 8) {
                ForEach(appVM.friendsList.filter { !appVM.isBlocked($0.email) }) { friend in
                    friendRow(friend)
                }
            }
            .padding(.horizontal, 20)
            .padding(.top, 4)
        }
    }

    private func friendRow(_ friend: LeaderboardUser) -> some View {
        let isOnline = abs(nowMs() - friend.timestamp) < 15 * 60 * 1000
        return HStack {
            VStack(alignment: .leading, spacing: 4) {
                Text(friend.name)
                    .font(.system(size: 13, weight: .bold))
                    .foregroundColor(.white)
                HStack(spacing: 4) {
                    Circle()
                        .fill(isOnline ? Color.green : Color.gray)
                        .frame(width: 6, height: 6)
                    Text(isOnline ? "Online" : "Offline")
                        .font(.system(size: 10))
                        .foregroundColor(isOnline ? Color.green.opacity(0.7) : .gray)
                }
            }
            Spacer()
            HStack(spacing: 8) {
                Button {
                    taskTitleInput = ""
                    taskRewardInput = "50"
                    taskTargetFriend = friend
                    selectedFriendForTask = friend
                } label: {
                    Text("🎯 Görev")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundColor(.black)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 4)
                        .background(Color.terminalGreen)
                        .cornerRadius(8)
                }
                Button {
                    chatFriend = friend
                } label: {
                    Image(systemName: "bubble.left.fill")
                        .font(.system(size: 13))
                        .foregroundColor(Color.terminalGreen)
                }
                Button {
                    Task {
                        let message = await appVM.removeFriend(uid: friend.uid, email: friend.email)
                        showToast(message)
                    }
                } label: {
                    Image(systemName: "trash.fill")
                        .font(.system(size: 13))
                        .foregroundColor(Color.red.opacity(0.6))
                }
            }
        }
        .padding(10)
        .background(Color.black.opacity(0.3))
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.white.opacity(0.1), lineWidth: 0.5))
    }

    private func search() {
        guard !isSearching else { return }
        isSearching = true
        let email = searchEmail
        Task {
            let status = await appVM.searchFriend(email: email)
            isSearching = false
            if status == "Kullanıcı bulunamadı! (Kullanıcının sistemde kaydı olmayabilir)" {
                showToast(status)
            }
        }
    }

    private func addFriend(_ user: LeaderboardUser) {
        Task {
            let message = await appVM.addFriend(user)
            showToast(message)
            if message == "İstek gönderildi!" {
                appVM.searchedUser = nil
                searchEmail = ""
            }
        }
    }

    private func sendTask() {
        guard let friend = taskTargetFriend ?? selectedFriendForTask else { return }
        let title = taskTitleInput
        guard !title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else { return }
        let reward = Int(taskRewardInput) ?? 50
        Task {
            let message = await appVM.sendTaskToFriend(friend: friend, title: title, reward: reward)
            showToast(message)
            if message == "Görev başarıyla gönderildi!" {
                selectedFriendForTask = nil
                taskTargetFriend = nil
                taskTitleInput = ""
            }
        }
    }

    private func showToast(_ message: String) {
        toastMessage = message
        Task { @MainActor in
            try? await Task.sleep(for: .seconds(2))
            if toastMessage == message { toastMessage = "" }
        }
    }
}

struct DirectChatView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    let friend: LeaderboardUser
    @State private var chatInput = ""
    @State private var showReportSheet = false
    @State private var showBlockAlert = false
    @State private var reportReason = "Taciz veya zorbalık"
    @State private var reportDetail = ""
    @State private var toast = ""

    private let reportReasons = [
        "Taciz veya zorbalık",
        "Spam veya istenmeyen mesaj",
        "Nefret söylemi",
        "Uygunsuz içerik",
        "Diğer"
    ]

    private var messages: [DirectMessage] {
        let myEmail = appVM.userEmail.lowercased()
        let targetEmail = friend.email.lowercased()
        return appVM.directMessages.filter { message in
            (message.from.lowercased() == myEmail && message.to.lowercased() == targetEmail)
                || (message.to.lowercased() == myEmail && message.from.lowercased() == targetEmail)
        }.sorted { $0.timestamp < $1.timestamp }
    }

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            VStack(spacing: 0) {
                HStack(spacing: 8) {
                    Image(systemName: "person.fill")
                        .font(.system(size: 16))
                        .foregroundColor(Color.terminalGreen)
                    Text(friend.name.uppercased())
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(Color.terminalGreen)
                    Spacer()
                    Menu {
                        Button {
                            showReportSheet = true
                        } label: {
                            Label("Şikayet Et", systemImage: "exclamationmark.bubble")
                        }
                        Button(role: .destructive) {
                            showBlockAlert = true
                        } label: {
                            Label("Engelle", systemImage: "hand.raised.slash")
                        }
                    } label: {
                        Image(systemName: "ellipsis")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(.gray)
                            .frame(width: 32, height: 32)
                    }
                    Button {
                        dismiss()
                    } label: {
                        Image(systemName: "xmark")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(.gray)
                    }
                }
                .padding(.horizontal, 16)
                .padding(.top, 16)

                Divider()
                    .background(Color.gray.opacity(0.2))
                    .padding(.vertical, 8)

                ScrollViewReader { proxy in
                    ScrollView {
                        LazyVStack(spacing: 8) {
                            ForEach(messages) { message in
                                messageBubble(message)
                                    .id(message.id)
                            }
                        }
                        .padding(.horizontal, 16)
                    }
                    .onChange(of: messages.count) { _, _ in
                        if let last = messages.last {
                            withAnimation { proxy.scrollTo(last.id, anchor: .bottom) }
                        }
                    }
                }

                Spacer().frame(height: 12)

                HStack(spacing: 8) {
                    TextField("", text: $chatInput, prompt: Text("Bir şey sor...").foregroundColor(.gray))
                        .font(.system(size: 12))
                        .foregroundColor(.white)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 10)
                        .background(Color.surfaceColor)
                        .cornerRadius(24)
                    Button {
                        send()
                    } label: {
                        Image(systemName: "paperplane.fill")
                            .font(.system(size: 16))
                            .foregroundColor(Color.terminalGreen)
                    }
                }
                .padding(.horizontal, 16)
                .padding(.bottom, 16)
            }
        }
        .overlay(alignment: .bottom) {
            if !toast.isEmpty {
                Text(toast)
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundColor(.black)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 10)
                    .background(Color.terminalGreen)
                    .cornerRadius(12)
                    .padding(.bottom, 90)
                    .transition(.opacity)
            }
        }
        .animation(.easeInOut(duration: 0.2), value: toast)
        .sheet(isPresented: $showReportSheet) {
            reportSheet
        }
        .alert("\(friend.name) engellensin mi?", isPresented: $showBlockAlert) {
            Button("İptal", role: .cancel) {}
            Button("Engelle", role: .destructive) {
                appVM.blockUser(email: friend.email)
                dismiss()
            }
        } message: {
            Text("Engellediğin kullanıcı sana mesaj gönderemez ve mesajları sana gösterilmez. Engeli Ayarlar > Engellenenler bölümünden kaldırabilirsin.")
        }
    }

    private var reportSheet: some View {
        NavigationStack {
            Form {
                Section("Şikayet nedeni") {
                    Picker("Neden", selection: $reportReason) {
                        ForEach(reportReasons, id: \.self) { reason in
                            Text(reason).tag(reason)
                        }
                    }
                    .pickerStyle(.inline)
                    .labelsHidden()
                }
                Section("Ayrıntı (isteğe bağlı)") {
                    TextField("Ne olduğunu kısaca yaz", text: $reportDetail, axis: .vertical)
                        .lineLimit(3...6)
                }
                Section {
                    Text("Şikayetin moderasyon ekibine iletilir. Şikayet edilen kullanıcı bilgilendirilmez.")
                        .font(.footnote)
                        .foregroundColor(.secondary)
                }
            }
            .navigationTitle("Şikayet Et")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("İptal") { showReportSheet = false }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Gönder") {
                        appVM.reportUser(
                            email: friend.email,
                            name: friend.name,
                            reason: reportReason,
                            detail: reportDetail.trimmingCharacters(in: .whitespacesAndNewlines)
                        )
                        showReportSheet = false
                        reportDetail = ""
                        toast = "Şikayetin iletildi"
                        Task { @MainActor in
                            try? await Task.sleep(for: .seconds(2))
                            if toast == "Şikayetin iletildi" { toast = "" }
                        }
                    }
                }
            }
        }
    }

    private func messageBubble(_ message: DirectMessage) -> some View {
        let isUser = message.from.lowercased() == appVM.userEmail.lowercased()
        return HStack {
            if isUser { Spacer() }
            Text(message.text)
                .font(.system(size: 12))
                .foregroundColor(.white)
                .padding(8)
                .background(isUser ? Color.terminalGreen.opacity(0.1) : Color.gray.opacity(0.1))
                .cornerRadius(12)
                .overlay(
                    RoundedRectangle(cornerRadius: 12)
                        .stroke(isUser ? Color.terminalGreen : Color.gray.opacity(0.3), lineWidth: 0.5)
                )
            if !isUser { Spacer() }
        }
        .frame(maxWidth: .infinity)
    }

    private func send() {
        let text = chatInput.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { return }
        appVM.sendDirectMessage(toEmail: friend.email, toName: friend.name, text: text)
        chatInput = ""
    }
}

struct ChatMessage: Identifiable, Codable {
    let id: UUID
    let text: String
    let isFromMe: Bool
    let timestamp: Date

    init(text: String, isFromMe: Bool, timestamp: Date = Date()) {
        self.id = UUID()
        self.text = text
        self.isFromMe = isFromMe
        self.timestamp = timestamp
    }
}
