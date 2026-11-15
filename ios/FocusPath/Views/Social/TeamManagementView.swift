import SwiftUI
import UIKit

struct TeamManagementView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var teamNameInput = ""
    @State private var joinCodeInput = ""
    @State private var toastMessage = ""

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            VStack(spacing: 0) {
                header
                    .padding(.horizontal, 20)
                    .padding(.top, 20)

                Spacer().frame(height: 20)

                if appVM.isTeamLoading {
                    Spacer()
                    ProgressView()
                        .tint(Color.terminalGreen)
                    Spacer()
                } else if let team = appVM.userTeam {
                    teamContent(team)
                } else {
                    joinContent
                }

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
    }

    private var header: some View {
        HStack(spacing: 12) {
            Image(systemName: "person.3.fill")
                .font(.system(size: 24))
                .foregroundColor(Color.terminalGreen)
            Text("TAKIM MERKEZİ")
                .font(.system(size: 22, weight: .heavy))
                .foregroundColor(.white)
                .tracking(1)
            Spacer()
            Button {
                dismiss()
            } label: {
                Image(systemName: "xmark")
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(.gray)
            }
        }
    }

    private var joinContent: some View {
        ScrollView {
            VStack(spacing: 16) {
                VStack(alignment: .leading, spacing: 12) {
                    HStack(spacing: 8) {
                        Text("🚀")
                            .font(.system(size: 20))
                        Text("Yeni Takım Kur")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(.white)
                    }
                    TextField("", text: $teamNameInput, prompt: Text("Girişim Adı...").foregroundColor(.gray))
                        .textInputStyle()
                        .font(.system(size: 14))
                    Button {
                        let name = teamNameInput
                        Task {
                            if let error = await appVM.createTeam(name: name) {
                                showToast(error)
                            } else {
                                showToast("Takım başarıyla oluşturuldu!")
                                teamNameInput = ""
                            }
                        }
                    } label: {
                        Text("TAKIMI BAŞLAT")
                            .font(.system(size: 13, weight: .black))
                            .foregroundColor(.black)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(Color.terminalGreen)
                            .cornerRadius(10)
                    }
                }
                .padding(16)
                .background(Color.black.opacity(0.4))
                .cornerRadius(12)
                .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 0.5))

                VStack(alignment: .leading, spacing: 12) {
                    HStack(spacing: 8) {
                        Text("🔑")
                            .font(.system(size: 20))
                        Text("Mevcut Takıma Katıl")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(.white)
                    }
                    TextField("", text: $joinCodeInput, prompt: Text("######").foregroundColor(.gray))
                        .textInputStyle()
                        .font(.system(size: 15, weight: .black))
                        .multilineTextAlignment(.center)
                        .tracking(4)
                        .onChange(of: joinCodeInput) { _, newValue in
                            let upper = newValue.uppercased()
                            joinCodeInput = String(upper.prefix(6))
                        }
                    Button {
                        let code = joinCodeInput
                        Task {
                            if let error = await appVM.joinTeam(code: code) {
                                showToast(error)
                            } else {
                                showToast("Takıma katıldınız!")
                                joinCodeInput = ""
                            }
                        }
                    } label: {
                        Text("TAKIMA KATIL")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(Color.white.opacity(0.1))
                            .cornerRadius(10)
                            .overlay(RoundedRectangle(cornerRadius: 10).stroke(Color.white.opacity(0.3), lineWidth: 1))
                    }
                }
                .padding(16)
                .background(Color.black.opacity(0.4))
                .cornerRadius(12)
                .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.white.opacity(0.1), lineWidth: 0.5))
            }
            .padding(.horizontal, 20)
        }
    }

    private func teamContent(_ team: Team) -> some View {
        VStack(spacing: 16) {
            teamCard(team)

            VStack(alignment: .leading, spacing: 8) {
                Text("EKİP ÜYELERİ")
                    .font(.system(size: 10, weight: .bold))
                    .foregroundColor(.gray)

                ScrollView {
                    LazyVStack(spacing: 8) {
                        ForEach(appVM.teamMembers) { member in
                            memberRow(member)
                        }
                    }
                }
            }
            .frame(maxHeight: .infinity, alignment: .top)
            .padding(.horizontal, 20)

            Button {
                Task {
                    await appVM.leaveTeam()
                    showToast("Takımdan ayrıldınız.")
                    dismiss()
                }
            } label: {
                HStack(spacing: 8) {
                    Image(systemName: "rectangle.portrait.and.arrow.right")
                        .font(.system(size: 12))
                    Text("TAKIMDAN AYRIL")
                        .font(.system(size: 10, weight: .bold))
                }
                .foregroundColor(Color.accentRed.opacity(0.7))
                .frame(maxWidth: .infinity)
                .padding(.vertical, 8)
            }
        }
    }

    private func teamCard(_ team: Team) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(alignment: .top) {
                VStack(alignment: .leading, spacing: 4) {
                    Text(team.name.uppercased())
                        .font(.system(size: 22, weight: .black))
                        .foregroundColor(Color.terminalGreen)
                    HStack(spacing: 4) {
                        Text("TAKIM KODU: ")
                            .font(.system(size: 11))
                            .foregroundColor(.gray)
                        Text(team.inviteCode)
                            .font(.system(size: 13, weight: .black))
                            .foregroundColor(Color.accentYellow)
                            .tracking(1)
                        Button {
                            UIPasteboard.general.string = team.inviteCode
                            showToast("Kod kopyalandı!")
                        } label: {
                            Image(systemName: "doc.on.doc")
                                .font(.system(size: 10))
                                .foregroundColor(.gray)
                        }
                    }
                }
                Spacer()
                Text("LVL \(team.totalTeamXp / 5000 + 1)")
                    .font(.system(size: 10, weight: .black))
                    .foregroundColor(Color.terminalGreen)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .background(Color.black.opacity(0.4))
                    .cornerRadius(8)
                    .overlay(RoundedRectangle(cornerRadius: 8).stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1))
            }

            let progress = min(max(Double(team.currentWeeklyXp) / Double(max(team.weeklyXpGoal, 1)), 0), 1)
            VStack(spacing: 6) {
                HStack {
                    Text("HAFTALIK HEDEF")
                        .font(.system(size: 9, weight: .bold))
                        .foregroundColor(.white)
                    Spacer()
                    Text("%\(Int(progress * 100))")
                        .font(.system(size: 9, weight: .bold))
                        .foregroundColor(Color.terminalGreen)
                }
                GeometryReader { geo in
                    ZStack(alignment: .leading) {
                        Capsule().fill(Color.white.opacity(0.1))
                        Capsule()
                            .fill(Color.terminalGreen)
                            .frame(width: geo.size.width * progress)
                    }
                }
                .frame(height: 8)
                HStack {
                    Text("\(team.currentWeeklyXp) XP")
                        .font(.system(size: 10))
                        .foregroundColor(Color.white.opacity(0.8))
                    Spacer()
                    Text("\(team.weeklyXpGoal) XP")
                        .font(.system(size: 10))
                        .foregroundColor(.gray)
                }
            }

            if !team.badges.isEmpty {
                HStack(spacing: 8) {
                    ForEach(team.badges, id: \.self) { badge in
                        let resolved = badgeInfo(badge)
                        HStack(spacing: 4) {
                            Text(resolved.emoji)
                                .font(.system(size: 10))
                            Text(resolved.label)
                                .font(.system(size: 8, weight: .bold))
                                .foregroundColor(.white)
                        }
                        .padding(.horizontal, 6)
                        .padding(.vertical, 2)
                        .background(Color.white.opacity(0.1))
                        .cornerRadius(6)
                        .overlay(RoundedRectangle(cornerRadius: 6).stroke(Color.accentYellow.opacity(0.3), lineWidth: 0.5))
                    }
                }
            }
        }
        .padding(16)
        .background(Color.terminalGreen.opacity(0.15))
        .cornerRadius(12)
        .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color.terminalGreen.opacity(0.4), lineWidth: 1))
        .padding(.horizontal, 20)
    }

    private func memberRow(_ member: LeaderboardUser) -> some View {
        let topScore = appVM.teamMembers.map { $0.score }.max() ?? 0
        let isMvp = topScore > 0 && member.score == topScore
        return HStack(spacing: 12) {
            ZStack(alignment: .topTrailing) {
                memberAvatar(member)
                if isMvp {
                    Text("👑")
                        .font(.system(size: 10))
                        .offset(x: 6, y: -6)
                }
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(member.name)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(isMvp ? Color.accentYellow : .white)
                Text(isMvp ? "TAKIM LİDERİ" : "Saha Ajanı")
                    .font(.system(size: 9))
                    .foregroundColor(isMvp ? Color.accentYellow.opacity(0.7) : .gray)
            }
            Spacer()
            VStack(alignment: .trailing, spacing: 2) {
                Text("\(member.score) XP")
                    .font(.system(size: 12, weight: .black))
                    .foregroundColor(Color.terminalGreen)
                if member.isFocusing {
                    Text("ODAKLANIYOR")
                        .font(.system(size: 7, weight: .bold))
                        .foregroundColor(.green)
                }
            }
        }
        .padding(10)
        .background(Color.white.opacity(0.05))
        .cornerRadius(12)
        .overlay(
            RoundedRectangle(cornerRadius: 12)
                .stroke(isMvp ? Color.accentYellow.opacity(0.3) : Color.clear, lineWidth: 1)
        )
    }

    private func memberAvatar(_ member: LeaderboardUser) -> some View {
        Group {
            if let photoUrl = member.photoUrl, let url = URL(string: photoUrl), !photoUrl.isEmpty {
                AsyncImage(url: url) { phase in
                    if let image = phase.image {
                        image.resizable().scaledToFill()
                    } else {
                        avatarInitial(member)
                    }
                }
            } else {
                avatarInitial(member)
            }
        }
        .frame(width: 32, height: 32)
        .clipShape(Circle())
    }

    private func avatarInitial(_ member: LeaderboardUser) -> some View {
        ZStack {
            Circle().fill(Color.terminalGreen.opacity(0.2))
            Text(String(member.name.prefix(1)).uppercased())
                .font(.system(size: 13, weight: .bold))
                .foregroundColor(Color.terminalGreen)
        }
    }

    private func badgeInfo(_ badge: String) -> (emoji: String, label: String) {
        switch badge {
        case "startup": return ("🚀", "Girişim")
        case "unicorn": return ("🦄", "Unicorn")
        case "social": return ("🤝", "Sosyal")
        default: return ("🏅", "Badge")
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
