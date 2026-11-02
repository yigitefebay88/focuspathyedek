import SwiftUI

struct FriendsView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var showAddFriend = false
    @State private var friendEmail = ""
    @State private var showLeaderboard = false
    @State private var selectedTab = 0

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 0) {
                    segmentControl

                    if selectedTab == 0 {
                        friendsList
                    } else if selectedTab == 1 {
                        requestsList
                    } else {
                        leaderboardList
                    }
                }
            }
            .navigationTitle("Sosyal")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button { dismiss() } label: {
                        Image(systemName: "xmark.circle.fill")
                            .foregroundColor(.terminalGreen)
                    }
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button { showAddFriend = true } label: {
                        Image(systemName: "person.badge.plus")
                            .foregroundColor(.terminalGreen)
                    }
                }
            }
            .alert("Arkadaş Ekle", isPresented: $showAddFriend) {
                TextField("E-posta adresi", text: $friendEmail)
                Button("İptal", role: .cancel) {}
                Button("Gönder") {
                    appVM.sendFriendRequest(to: friendEmail)
                    friendEmail = ""
                }
            } message: {
                Text("Arkadaşının e-posta adresini gir")
            }
        }
    }

    private var segmentControl: some View {
        Picker("", selection: $selectedTab) {
            Text("Arkadaşlar").tag(0)
            Text("İstekler (\(appVM.friendRequests.count))").tag(1)
            Text("Liderlik").tag(2)
        }
        .pickerStyle(.segmented)
        .padding()
    }

    private var friendsList: some View {
        ScrollView {
            VStack(spacing: 10) {
                if appVM.friends.isEmpty {
                    emptyState(icon: "person.2.fill", text: "Henüz arkadaş yok", subtext: "Arkadaş eklemek için + butonuna dokun")
                } else {
                    ForEach(appVM.friends) { friend in
                        friendCard(friend)
                    }
                }
            }
            .padding()
        }
    }

    private var requestsList: some View {
        ScrollView {
            VStack(spacing: 10) {
                if appVM.friendRequests.isEmpty {
                    emptyState(icon: "envelope.open.fill", text: "İstek yok", subtext: "Yeni arkadaşlık isteği yok")
                } else {
                    ForEach(appVM.friendRequests) { request in
                        HStack(spacing: 12) {
                            ZStack {
                                Circle()
                                    .fill(Color.terminalGreen.opacity(0.15))
                                    .frame(width: 44, height: 44)
                                Image(systemName: "person.circle.fill")
                                    .foregroundColor(.terminalGreen)
                            }
                            VStack(alignment: .leading, spacing: 2) {
                                Text(request.from.components(separatedBy: "@").first ?? request.from)
                                    .font(.system(size: 14, weight: .medium))
                                    .foregroundColor(.white)
                                Text("Arkadaşlık isteği")
                                    .font(.system(size: 11))
                                    .foregroundColor(.dimText)
                            }
                            Spacer()
                            Button {
                                appVM.acceptFriendRequest(request)
                            } label: {
                                Image(systemName: "checkmark.circle.fill")
                                    .font(.system(size: 24))
                                    .foregroundColor(.terminalGreen)
                            }
                        }
                        .padding(12)
                        .background(Color.surfaceColor)
                        .cornerRadius(12)
                    }
                }
            }
            .padding()
        }
    }

    private var leaderboardList: some View {
        ScrollView {
            VStack(spacing: 8) {
                ForEach(Array(appVM.leaderboard.enumerated()), id: \.element.id) { index, user in
                    HStack(spacing: 12) {
                        ZStack {
                            Circle()
                                .fill(index < 3 ? [Color.accentYellow, Color.dimText, Color.accentRed][index].opacity(0.2) : Color.surfaceColor)
                                .frame(width: 40, height: 40)
                            Text("\(index + 1)")
                                .font(.system(size: 16, weight: .bold))
                                .foregroundColor(index < 3 ? [Color.accentYellow, Color.dimText, Color.accentRed][index] : .white)
                        }
                        VStack(alignment: .leading, spacing: 2) {
                            Text(user.username)
                                .font(.system(size: 14, weight: .medium))
                                .foregroundColor(.white)
                            Text("Seviye \(user.level)")
                                .font(.system(size: 11))
                                .foregroundColor(.dimText)
                        }
                        Spacer()
                        Text("\(user.xp) XP")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(.terminalGreen)
                    }
                    .padding(12)
                    .background(Color.surfaceColor)
                    .cornerRadius(12)
                }
            }
            .padding()
        }
    }

    private func friendCard(_ friend: UserProfile) -> some View {
        HStack(spacing: 12) {
            ZStack {
                Circle()
                    .fill(Color.terminalGreen.opacity(0.15))
                    .frame(width: 44, height: 44)
                Text(String(friend.username.prefix(1)).uppercased())
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(.terminalGreen)
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(friend.username)
                    .font(.system(size: 14, weight: .medium))
                    .foregroundColor(.white)
                Text("Seviye \(friend.level) • \(friend.xp) XP")
                    .font(.system(size: 11))
                    .foregroundColor(.dimText)
            }
            Spacer()
            Circle()
                .fill(friend.isFocusing ? Color.terminalGreen : Color.dimText)
                .frame(width: 8, height: 8)
        }
        .padding(12)
        .background(Color.surfaceColor)
        .cornerRadius(12)
    }

    private func emptyState(icon: String, text: String, subtext: String) -> some View {
        VStack(spacing: 12) {
            Image(systemName: icon)
                .font(.system(size: 40))
                .foregroundColor(.dimText)
            Text(text)
                .font(.system(size: 15))
                .foregroundColor(.dimText)
            Text(subtext)
                .font(.system(size: 13))
                .foregroundColor(.dimText)
                .multilineTextAlignment(.center)
        }
        .padding(.top, 60)
    }
}

struct DirectChatView: View {
    @EnvironmentObject var appVM: AppViewModel
    let friend: UserProfile
    @State private var messages: [ChatMessage] = []
    @State private var input = ""

    var body: some View {
        VStack(spacing: 0) {
            ScrollViewReader { proxy in
                ScrollView {
                    VStack(spacing: 10) {
                        ForEach(messages) { msg in
                            messageBubble(msg)
                                .id(msg.id)
                        }
                    }
                    .padding()
                }
                .onChange(of: messages.count) { _ in
                    withAnimation {
                        proxy.scrollTo(messages.last?.id, anchor: .bottom)
                    }
                }
            }

            inputBar
        }
        .navigationTitle(friend.username)
        .navigationBarTitleDisplayMode(.inline)
        .onAppear { loadMessages() }
    }

    private func messageBubble(_ msg: ChatMessage) -> some View {
        HStack {
            if msg.isFromMe { Spacer() }
            VStack(alignment: msg.isFromMe ? .trailing : .leading, spacing: 4) {
                Text(msg.text)
                    .font(.system(size: 14))
                    .foregroundColor(msg.isFromMe ? .black : .white)
                    .padding(12)
                    .background(msg.isFromMe ? Color.terminalGreen : Color.surfaceColor)
                    .cornerRadius(16)
                Text(msg.timestamp.formatted(date: .omitted, time: .shortened))
                    .font(.system(size: 10))
                    .foregroundColor(.dimText)
            }
            if !msg.isFromMe { Spacer() }
        }
        .frame(maxWidth: .infinity)
    }

    private var inputBar: some View {
        HStack {
            TextField("Mesaj...", text: $input)
                .foregroundColor(.white)
                .padding(12)
                .background(Color.surfaceColor)
                .cornerRadius(20)
            Button {
                sendMessage()
            } label: {
                Image(systemName: "paperplane.fill")
                    .foregroundColor(.terminalGreen)
                    .padding(8)
            }
        }
        .padding()
        .background(Color.darkBackground)
    }

    private func loadMessages() {
        messages = appVM.dataManager.loadChatMessages(with: friend.email)
    }

    private func sendMessage() {
        let text = input.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { return }
        let msg = ChatMessage(text: text, isFromMe: true, timestamp: Date())
        messages.append(msg)
        appVM.dataManager.saveChatMessage(msg, with: friend.email)
        input = ""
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
