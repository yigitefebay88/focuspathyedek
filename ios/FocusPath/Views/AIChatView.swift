import SwiftUI

struct AIChatView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var inputText = ""
    @FocusState private var isInputFocused: Bool

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 0) {
                    ScrollViewReader { proxy in
                        ScrollView {
                            VStack(spacing: 12) {
                                if appVM.aiMessages.isEmpty {
                                    VStack(spacing: 16) {
                                        Image(systemName: "brain.head.profile.fill")
                                            .font(.system(size: 48))
                                            .foregroundColor(.terminalGreen.opacity(0.5))
                                        Text("FocusPath AI")
                                            .font(.system(size: 20, weight: .bold))
                                            .foregroundColor(.terminalGreen)
                                        Text("Sana nasıl yardımcı olabilirim?")
                                            .font(.system(size: 15))
                                            .foregroundColor(.dimText)

                                        VStack(spacing: 8) {
                                            suggestionButton("Günlük plan yap", text: "Bugünkü görevlerimi planla")
                                            suggestionButton("Görev öner", text: "Bana odaklanabileceğim görev önerileri ver")
                                            suggestionButton("Motivasyon", text: "Bana motivasyon ver")
                                        }
                                        .padding(.top, 8)
                                    }
                                    .padding(.top, 40)
                                }

                                ForEach(appVM.aiMessages) { msg in
                                    AIMessageBubble(message: msg)
                                        .id(msg.id)
                                }

                                if appVM.aiIsLoading {
                                    HStack {
                                        TypingIndicator()
                                        Spacer()
                                    }
                                    .padding(.horizontal)
                                }
                            }
                            .padding()
                        }
                        .onChange(of: appVM.aiMessages.count) { _, _ in
                            withAnimation {
                                proxy.scrollTo(appVM.aiMessages.last?.id, anchor: .bottom)
                            }
                        }
                    }

                    inputBar
                }
            }
            .navigationTitle("AI Asistan")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("Kapat") { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button {
                        appVM.clearAIChat()
                    } label: {
                        Image(systemName: "trash")
                    }
                    .foregroundColor(.dimText)
                }
            }
        }
    }

    private func suggestionButton(_ title: String, text: String) -> some View {
        Button {
            inputText = text
            sendMessage()
        } label: {
            Text(title)
                .font(.system(size: 14, weight: .medium))
                .foregroundColor(.terminalGreen)
                .padding(.horizontal, 16)
                .padding(.vertical, 10)
                .background(Color.terminalGreen.opacity(0.1))
                .cornerRadius(20)
        }
    }

    private var inputBar: some View {
        HStack(spacing: 10) {
            TextField("Mesaj yaz...", text: $inputText, axis: .vertical)
                .textFieldStyle(PlainTextFieldStyle())
                .padding(12)
                .background(Color.surfaceColor)
                .cornerRadius(20)
                .foregroundColor(.white)
                .lineLimit(1...4)
                .focused($isInputFocused)

            Button {
                sendMessage()
            } label: {
                Image(systemName: "arrow.up.circle.fill")
                    .font(.system(size: 30))
                    .foregroundColor(inputText.trimmingCharacters(in: .whitespaces).isEmpty ? .dimText : .terminalGreen)
            }
            .disabled(inputText.trimmingCharacters(in: .whitespaces).isEmpty || appVM.aiIsLoading)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 8)
        .background(Color.darkBackground)
    }

    private func sendMessage() {
        let text = inputText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { return }
        inputText = ""
        appVM.sendAIMessage(text)
    }
}

struct AIMessageBubble: View {
    let message: AppViewModel.AIMessage

    var body: some View {
        HStack {
            if message.isUser { Spacer() }

            VStack(alignment: message.isUser ? .trailing : .leading, spacing: 4) {
                Text(message.text)
                    .font(.system(size: 15))
                    .foregroundColor(message.isUser ? .black : .white)
                    .padding(.horizontal, 14)
                    .padding(.vertical, 10)
                    .background(message.isUser ? Color.terminalGreen : Color.surfaceColor)
                    .cornerRadius(16, corners: message.isUser ? [.topLeft, .topRight, .bottomLeft] : [.topLeft, .topRight, .bottomRight])
            }
            .frame(maxWidth: 280, alignment: message.isUser ? .trailing : .leading)

            if !message.isUser { Spacer() }
        }
    }
}

struct TypingIndicator: View {
    @State private var offset = 0.0

    var body: some View {
        HStack(spacing: 4) {
            ForEach(0..<3, id: \.self) { i in
                Circle()
                    .fill(Color.terminalGreen)
                    .frame(width: 8, height: 8)
                    .offset(y: offset)
                    .animation(
                        .easeInOut(duration: 0.5)
                            .repeatForever()
                            .delay(Double(i) * 0.15),
                        value: offset
                    )
            }
        }
        .padding(12)
        .background(Color.surfaceColor)
        .cornerRadius(16)
        .onAppear {
            offset = -6
        }
    }
}

extension View {
    func cornerRadius(_ radius: CGFloat, corners: UIRectCorner) -> some View {
        clipShape(RoundedCorner(radius: radius, corners: corners))
    }
}

struct RoundedCorner: Shape {
    var radius: CGFloat
    var corners: UIRectCorner

    func path(in rect: CGRect) -> Path {
        let path = UIBezierPath(roundedRect: rect, byRoundingCorners: corners, cornerRadii: CGSize(width: radius, height: radius))
        return Path(path.cgPath)
    }
}
