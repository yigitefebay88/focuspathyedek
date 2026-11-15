import Foundation
import FirebaseFirestore

extension AppViewModel {
    func createTeam(name: String) async -> String? {
        let teamName = name.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !teamName.isEmpty else { return nil }

        let user = authService.currentUser
        let rawEmail = (user?.email ?? userEmail).lowercased()
        let email = rawEmail.isEmpty ? "local_user@focuspath.local" : rawEmail

        isTeamLoading = true
        defer { isTeamLoading = false }

        let teamId = UUID().uuidString
        let inviteCode = Self.randomInviteCode()
        let newTeam = Team(
            id: teamId,
            name: teamName,
            inviteCode: inviteCode,
            creatorUid: user?.uid ?? "local_uid",
            memberEmails: [email]
        )

        guard let user = user else {
            saveLocalTeam(newTeam)
            userTeam = newTeam
            teamMembers = [LeaderboardUser(uid: "me", name: displayName, email: email, score: Int64(userProfile.xp))]
            return nil
        }

        do {
            try await firestoreService.createTeam(newTeam)
        } catch {
            return error.localizedDescription
        }
        firestoreService.setUserTeamId(uid: user.uid, email: email, teamId: teamId)
        userTeam = newTeam
        teamMembers = [LeaderboardUser(uid: user.uid, name: displayName, email: email, score: Int64(userProfile.xp))]
        upsertTeamLeaderboard(newTeam)
        listenTeam(teamId)
        if listeners["top_teams"] == nil {
            startTeamListeners()
        }
        return nil
    }

    func joinTeam(code: String) async -> String? {
        let inviteCode = code.trimmingCharacters(in: .whitespacesAndNewlines).uppercased()
        let user = authService.currentUser
        let rawEmail = (user?.email ?? userEmail).lowercased()
        let email = rawEmail.isEmpty ? "local_user@focuspath.local" : rawEmail

        isTeamLoading = true
        defer { isTeamLoading = false }

        guard let user = user else {
            guard inviteCode.count == 6 else { return "Invalid code" }
            let simulatedTeam = Team(
                id: "local_join",
                name: "Local HQ",
                inviteCode: inviteCode,
                memberEmails: [email]
            )
            saveLocalTeam(simulatedTeam)
            userTeam = simulatedTeam
            teamMembers = [LeaderboardUser(uid: "me", name: displayName, email: email, score: Int64(userProfile.xp))]
            return nil
        }

        guard let team = await firestoreService.findTeam(inviteCode: inviteCode) else { return "Invalid code" }
        if team.memberEmails.contains(where: { $0.lowercased() == email }) { return "Already in team" }

        var members = team.memberEmails
        members.append(email)
        do {
            try await firestoreService.updateTeamMembers(teamId: team.id, emails: members)
        } catch {
            return error.localizedDescription
        }
        firestoreService.setUserTeamId(uid: user.uid, email: email, teamId: team.id)
        listenTeam(team.id)
        return nil
    }

    func leaveTeam() async {
        guard let currentTeam = userTeam else { return }
        let user = authService.currentUser
        let rawEmail = (user?.email ?? userEmail).lowercased()
        let email = rawEmail.isEmpty ? "local_user@focuspath.local" : rawEmail

        if let user = user {
            if let team = await firestoreService.fetchTeam(id: currentTeam.id) {
                let members = team.memberEmails.filter { $0.lowercased() != email }
                if members.isEmpty {
                    try? await firestoreService.deleteTeam(teamId: currentTeam.id)
                } else if team.creatorUid == user.uid {
                    try? await firestoreService.updateTeamMembers(
                        teamId: currentTeam.id,
                        emails: members,
                        creatorUid: members.first
                    )
                } else {
                    try? await firestoreService.updateTeamMembers(teamId: currentTeam.id, emails: members)
                }
            }
            listeners["team"]?.remove()
            listeners["team"] = nil
            listeners["team_members"]?.remove()
            listeners["team_members"] = nil
            firestoreService.setUserTeamId(uid: user.uid, email: email, teamId: nil)
        } else {
            saveLocalTeam(nil)
        }

        removeTeamFromLeaderboard(currentTeam.id)
        userTeam = nil
        teamMembers = []
    }

    func startTeamListeners() {
        listeners["top_teams"]?.remove()
        listeners["top_teams"] = firestoreService.listenTopTeams { [weak self] teams in
            Task { @MainActor in
                self?.teamLeaderboard = teams
            }
        }

        guard let uid = authService.currentUser?.uid, !uid.isEmpty else {
            if let localTeam = loadLocalTeam() {
                userTeam = localTeam
                teamMembers = [LeaderboardUser(uid: "me", name: displayName, email: userEmail, score: Int64(userProfile.xp))]
            } else {
                userTeam = nil
                teamMembers = []
            }
            return
        }

        Task { @MainActor in
            guard let data = await firestoreService.fetchUserDoc(email: userEmail, uid: uid),
                  let teamId = data[FirestorePaths.UserField.teamId] as? String,
                  !teamId.isEmpty else { return }
            listenTeam(teamId)
        }
    }

    private func listenTeam(_ teamId: String) {
        listeners["team"]?.remove()
        listeners["team"] = firestoreService.listenTeam(id: teamId) { [weak self] team in
            Task { @MainActor in
                guard let self = self else { return }
                self.userTeam = team
                guard let team = team else {
                    self.teamMembers = []
                    return
                }
                self.startTeamMemberListener(team.memberEmails)
            }
        }
    }

    private func startTeamMemberListener(_ emails: [String]) {
        listeners["team_members"]?.remove()
        listeners["team_members"] = firestoreService.listenLeaderboardMembers(emails: emails) { [weak self] members in
            Task { @MainActor in
                self?.teamMembers = members
            }
        }
    }

    private func upsertTeamLeaderboard(_ team: Team) {
        var teams = teamLeaderboard.filter { $0.id != team.id }
        teams.append(team)
        teams.sort { $0.totalTeamXp > $1.totalTeamXp }
        teamLeaderboard = Array(teams.prefix(10))
    }

    private func removeTeamFromLeaderboard(_ teamId: String) {
        teamLeaderboard.removeAll { $0.id == teamId }
    }

    private func saveLocalTeam(_ team: Team?) {
        guard let team = team else {
            UserDefaults.standard.removeObject(forKey: "local_team_data")
            UserDefaults.standard.removeObject(forKey: "local_team_id")
            return
        }
        if let data = try? JSONSerialization.data(withJSONObject: team.toFirestore()) {
            UserDefaults.standard.set(data, forKey: "local_team_data")
        }
        UserDefaults.standard.set(team.id, forKey: "local_team_id")
    }

    private func loadLocalTeam() -> Team? {
        guard let data = UserDefaults.standard.data(forKey: "local_team_data"),
              let dict = try? JSONSerialization.jsonObject(with: data) as? [String: Any] else { return nil }
        let teamId = UserDefaults.standard.string(forKey: "local_team_id") ?? ""
        return Team(from: dict, docId: teamId)
    }

    private static func randomInviteCode() -> String {
        let characters = Array("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789")
        return String((0..<6).map { _ in characters.randomElement() ?? "A" })
    }
}
