import Foundation

func nowMs() -> Int64 {
    Int64((Date().timeIntervalSince1970 * 1000).rounded())
}

private func intValue(_ any: Any?) -> Int? {
    switch any {
    case let value as Int: return value
    case let value as Int64: return Int(value)
    case let value as Double: return Int(value)
    case let value as NSNumber: return value.intValue
    case let value as String: return Int(value)
    default: return nil
    }
}

private func int64Value(_ any: Any?) -> Int64? {
    switch any {
    case let value as Int64: return value
    case let value as Int: return Int64(value)
    case let value as Double: return Int64(value)
    case let value as NSNumber: return value.int64Value
    case let value as String: return Int64(value)
    default: return nil
    }
}

private func boolValue(_ any: Any?) -> Bool? {
    switch any {
    case let value as Bool: return value
    case let value as NSNumber: return value.boolValue
    case let value as String: return value == "true" || value == "1"
    default: return nil
    }
}

private func stringValue(_ any: Any?) -> String? {
    switch any {
    case let value as String: return value
    case let value as NSNumber: return value.stringValue
    default: return nil
    }
}

struct LeaderboardUser: Codable, Identifiable, Equatable, Hashable {
    var uid: String
    var name: String
    var email: String
    var score: Int64
    var level: Int
    var photoUrl: String?
    var timestamp: Int64
    var sessionDuration: Int
    var isFocusing: Bool
    var latestEmoji: String?
    var emojiTime: Int64
    var focusBuddyEmail: String?
    var currentTaskTitle: String?
    var teamId: String?

    var id: String { uid.isEmpty ? email : uid }

    init(
        uid: String = "",
        name: String = "",
        email: String = "",
        score: Int64 = 0,
        level: Int = 1,
        photoUrl: String? = nil,
        timestamp: Int64 = 0,
        sessionDuration: Int = 0,
        isFocusing: Bool = false,
        latestEmoji: String? = nil,
        emojiTime: Int64 = 0,
        focusBuddyEmail: String? = nil,
        currentTaskTitle: String? = nil,
        teamId: String? = nil
    ) {
        self.uid = uid
        self.name = name
        self.email = email
        self.score = score
        self.level = level
        self.photoUrl = photoUrl
        self.timestamp = timestamp
        self.sessionDuration = sessionDuration
        self.isFocusing = isFocusing
        self.latestEmoji = latestEmoji
        self.emojiTime = emojiTime
        self.focusBuddyEmail = focusBuddyEmail
        self.currentTaskTitle = currentTaskTitle
        self.teamId = teamId
    }

    init(from dict: [String: Any], docId: String) {
        let resolvedUid = stringValue(dict[FirestorePaths.LeaderboardField.uid]) ?? docId
        self.uid = resolvedUid.isEmpty ? docId : resolvedUid
        self.name = stringValue(dict[FirestorePaths.LeaderboardField.name]) ?? ""
        self.email = stringValue(dict[FirestorePaths.LeaderboardField.email]) ?? ""
        self.score = int64Value(dict[FirestorePaths.LeaderboardField.score]) ?? 0
        self.level = intValue(dict[FirestorePaths.LeaderboardField.level]) ?? 1
        self.photoUrl = stringValue(dict[FirestorePaths.LeaderboardField.photoUrl])
            ?? stringValue(dict[FirestorePaths.LeaderboardField.photoUrlAlt])
            ?? stringValue(dict[FirestorePaths.LeaderboardField.photo])
        self.timestamp = int64Value(dict[FirestorePaths.LeaderboardField.timestamp]) ?? 0
        self.sessionDuration = intValue(dict[FirestorePaths.LeaderboardField.sessionDuration]) ?? 0
        self.isFocusing = boolValue(dict[FirestorePaths.LeaderboardField.isFocusing])
            ?? boolValue(dict[FirestorePaths.LeaderboardField.focusing])
            ?? false
        self.latestEmoji = stringValue(dict[FirestorePaths.LeaderboardField.latestEmoji])
        self.emojiTime = int64Value(dict[FirestorePaths.LeaderboardField.emojiTime]) ?? 0
        self.focusBuddyEmail = stringValue(dict[FirestorePaths.LeaderboardField.focusBuddyEmail])
        self.currentTaskTitle = stringValue(dict[FirestorePaths.LeaderboardField.currentTaskTitle])
        self.teamId = stringValue(dict[FirestorePaths.LeaderboardField.teamId])
    }

    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        uid = try container.decodeIfPresent(String.self, forKey: .uid) ?? ""
        name = try container.decodeIfPresent(String.self, forKey: .name) ?? ""
        email = try container.decodeIfPresent(String.self, forKey: .email) ?? ""
        score = try container.decodeIfPresent(Int64.self, forKey: .score) ?? 0
        level = try container.decodeIfPresent(Int.self, forKey: .level) ?? 1
        photoUrl = try container.decodeIfPresent(String.self, forKey: .photoUrl)
        timestamp = try container.decodeIfPresent(Int64.self, forKey: .timestamp) ?? 0
        sessionDuration = try container.decodeIfPresent(Int.self, forKey: .sessionDuration) ?? 0
        isFocusing = try container.decodeIfPresent(Bool.self, forKey: .isFocusing) ?? false
        latestEmoji = try container.decodeIfPresent(String.self, forKey: .latestEmoji)
        emojiTime = try container.decodeIfPresent(Int64.self, forKey: .emojiTime) ?? 0
        focusBuddyEmail = try container.decodeIfPresent(String.self, forKey: .focusBuddyEmail)
        currentTaskTitle = try container.decodeIfPresent(String.self, forKey: .currentTaskTitle)
        teamId = try container.decodeIfPresent(String.self, forKey: .teamId)
    }

    func encode(to encoder: Encoder) throws {
        var container = encoder.container(keyedBy: CodingKeys.self)
        try container.encode(uid, forKey: .uid)
        try container.encode(name, forKey: .name)
        try container.encode(email, forKey: .email)
        try container.encode(score, forKey: .score)
        try container.encode(level, forKey: .level)
        try container.encodeIfPresent(photoUrl, forKey: .photoUrl)
        try container.encode(timestamp, forKey: .timestamp)
        try container.encode(sessionDuration, forKey: .sessionDuration)
        try container.encode(isFocusing, forKey: .isFocusing)
        try container.encodeIfPresent(latestEmoji, forKey: .latestEmoji)
        try container.encode(emojiTime, forKey: .emojiTime)
        try container.encodeIfPresent(focusBuddyEmail, forKey: .focusBuddyEmail)
        try container.encodeIfPresent(currentTaskTitle, forKey: .currentTaskTitle)
        try container.encodeIfPresent(teamId, forKey: .teamId)
    }

    enum CodingKeys: String, CodingKey {
        case uid, name, email, score, level, photoUrl, timestamp, sessionDuration, isFocusing, latestEmoji, emojiTime, focusBuddyEmail, currentTaskTitle, teamId
    }
}

struct Team: Identifiable, Equatable {
    var id: String
    var name: String
    var inviteCode: String
    var creatorUid: String
    var memberEmails: [String]
    var weeklyXpGoal: Int64
    var currentWeeklyXp: Int64
    var totalTeamXp: Int64
    var badges: [String]
    var mvpEmail: String?
    var lastGoalResetTimestamp: Int64
    var createdAt: Int64

    init(
        id: String = "",
        name: String = "",
        inviteCode: String = "",
        creatorUid: String = "",
        memberEmails: [String] = [],
        weeklyXpGoal: Int64 = 5000,
        currentWeeklyXp: Int64 = 0,
        totalTeamXp: Int64 = 0,
        badges: [String] = [],
        mvpEmail: String? = nil,
        lastGoalResetTimestamp: Int64 = nowMs(),
        createdAt: Int64 = nowMs()
    ) {
        self.id = id
        self.name = name
        self.inviteCode = inviteCode
        self.creatorUid = creatorUid
        self.memberEmails = memberEmails
        self.weeklyXpGoal = weeklyXpGoal
        self.currentWeeklyXp = currentWeeklyXp
        self.totalTeamXp = totalTeamXp
        self.badges = badges
        self.mvpEmail = mvpEmail
        self.lastGoalResetTimestamp = lastGoalResetTimestamp
        self.createdAt = createdAt
    }

    init(from dict: [String: Any], docId: String) {
        let resolvedId = stringValue(dict[FirestorePaths.TeamField.id]) ?? docId
        self.id = resolvedId.isEmpty ? docId : resolvedId
        self.name = stringValue(dict[FirestorePaths.TeamField.name]) ?? ""
        self.inviteCode = stringValue(dict[FirestorePaths.TeamField.inviteCode]) ?? ""
        self.creatorUid = stringValue(dict[FirestorePaths.TeamField.creatorUid]) ?? ""
        self.memberEmails = (dict[FirestorePaths.TeamField.memberEmails] as? [String]) ?? []
        self.weeklyXpGoal = int64Value(dict[FirestorePaths.TeamField.weeklyXpGoal]) ?? 5000
        self.currentWeeklyXp = int64Value(dict[FirestorePaths.TeamField.currentWeeklyXp]) ?? 0
        self.totalTeamXp = int64Value(dict[FirestorePaths.TeamField.totalTeamXp]) ?? 0
        self.badges = (dict[FirestorePaths.TeamField.badges] as? [String]) ?? []
        self.mvpEmail = stringValue(dict[FirestorePaths.TeamField.mvpEmail])
        self.lastGoalResetTimestamp = int64Value(dict[FirestorePaths.TeamField.lastGoalResetTimestamp]) ?? 0
        self.createdAt = int64Value(dict[FirestorePaths.TeamField.createdAt]) ?? 0
    }

    func toFirestore() -> [String: Any] {
        var data: [String: Any] = [
            FirestorePaths.TeamField.id: id,
            FirestorePaths.TeamField.name: name,
            FirestorePaths.TeamField.inviteCode: inviteCode,
            FirestorePaths.TeamField.creatorUid: creatorUid,
            FirestorePaths.TeamField.memberEmails: memberEmails,
            FirestorePaths.TeamField.weeklyXpGoal: weeklyXpGoal,
            FirestorePaths.TeamField.currentWeeklyXp: currentWeeklyXp,
            FirestorePaths.TeamField.totalTeamXp: totalTeamXp,
            FirestorePaths.TeamField.badges: badges,
            FirestorePaths.TeamField.lastGoalResetTimestamp: lastGoalResetTimestamp,
            FirestorePaths.TeamField.createdAt: createdAt
        ]
        data[FirestorePaths.TeamField.mvpEmail] = mvpEmail ?? NSNull()
        return data
    }
}

struct DirectMessage: Identifiable, Equatable {
    var id: String
    var from: String
    var fromName: String
    var to: String
    var toName: String
    var text: String
    var timestamp: Int64

    init(
        id: String = "",
        from: String = "",
        fromName: String = "",
        to: String = "",
        toName: String = "",
        text: String = "",
        timestamp: Int64 = 0
    ) {
        self.id = id
        self.from = from
        self.fromName = fromName
        self.to = to
        self.toName = toName
        self.text = text
        self.timestamp = timestamp
    }

    init(from dict: [String: Any], docId: String) {
        let resolvedId = stringValue(dict[FirestorePaths.MessageField.id]) ?? docId
        self.id = resolvedId.isEmpty ? docId : resolvedId
        self.from = stringValue(dict[FirestorePaths.MessageField.from]) ?? ""
        self.fromName = stringValue(dict[FirestorePaths.MessageField.fromName]) ?? ""
        self.to = stringValue(dict[FirestorePaths.MessageField.to]) ?? ""
        self.toName = stringValue(dict[FirestorePaths.MessageField.toName]) ?? ""
        self.text = stringValue(dict[FirestorePaths.MessageField.text]) ?? ""
        self.timestamp = int64Value(dict[FirestorePaths.MessageField.timestamp]) ?? 0
    }

    func toFirestore() -> [String: Any] {
        [
            FirestorePaths.MessageField.id: id,
            FirestorePaths.MessageField.from: from,
            FirestorePaths.MessageField.fromName: fromName,
            FirestorePaths.MessageField.to: to,
            FirestorePaths.MessageField.toName: toName,
            FirestorePaths.MessageField.text: text,
            FirestorePaths.MessageField.timestamp: timestamp
        ]
    }
}

struct LibraryRoomMember: Identifiable, Equatable {
    var email: String
    var name: String
    var photoUrl: String?
    var joinedAt: Int64
    var lastUpdate: Int64
    var isFocusing: Bool
    var isPomodoro: Bool
    var focusEndsAt: Int64
    var focusStartedAt: Int64
    var readingTitle: String?
    var isMe: Bool
    var roomId: String

    var id: String { email }

    init(
        email: String,
        name: String,
        photoUrl: String? = nil,
        joinedAt: Int64 = 0,
        lastUpdate: Int64 = 0,
        isFocusing: Bool = false,
        isPomodoro: Bool = false,
        focusEndsAt: Int64 = 0,
        focusStartedAt: Int64 = 0,
        readingTitle: String? = nil,
        isMe: Bool = false,
        roomId: String = LibraryConstants.defaultRoomId
    ) {
        self.email = email
        self.name = name
        self.photoUrl = photoUrl
        self.joinedAt = joinedAt
        self.lastUpdate = lastUpdate
        self.isFocusing = isFocusing
        self.isPomodoro = isPomodoro
        self.focusEndsAt = focusEndsAt
        self.focusStartedAt = focusStartedAt
        self.readingTitle = readingTitle
        self.isMe = isMe
        self.roomId = roomId
    }

    init(from dict: [String: Any], docId: String, isMe: Bool = false) {
        let resolvedEmail = (stringValue(dict[FirestorePaths.LiveFocusField.email]) ?? docId).trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        self.email = resolvedEmail
        self.name = stringValue(dict[FirestorePaths.LiveFocusField.name]) ?? String(resolvedEmail.split(separator: "@").first ?? "")
        self.photoUrl = stringValue(dict[FirestorePaths.LiveFocusField.photoUrl])
            ?? stringValue(dict[FirestorePaths.LiveFocusField.photoUrlAlt])
        self.joinedAt = int64Value(dict[FirestorePaths.LibraryField.joinedAt]) ?? 0
        self.lastUpdate = int64Value(dict[FirestorePaths.LibraryField.lastUpdate]) ?? 0
        self.isFocusing = boolValue(dict[FirestorePaths.LibraryField.isFocusing]) ?? false
        self.isPomodoro = boolValue(dict[FirestorePaths.LibraryField.isPomodoro]) ?? false
        self.focusEndsAt = int64Value(dict[FirestorePaths.LibraryField.focusEndsAt]) ?? 0
        self.focusStartedAt = int64Value(dict[FirestorePaths.LibraryField.focusStartedAt]) ?? 0
        self.readingTitle = stringValue(dict[FirestorePaths.LibraryField.readingTitle])
        self.isMe = isMe
        self.roomId = LibraryConstants.normalizeRoomId(stringValue(dict[FirestorePaths.LibraryField.room]) ?? LibraryConstants.defaultRoomId)
    }
}

struct LiveFocusPeer: Identifiable, Equatable {
    var email: String
    var name: String
    var photoUrl: String?
    var lastUpdate: Int64
    var latestEmoji: String?
    var emojiTime: Int64

    var id: String { email }

    init(
        email: String,
        name: String = "",
        photoUrl: String? = nil,
        lastUpdate: Int64 = 0,
        latestEmoji: String? = nil,
        emojiTime: Int64 = 0
    ) {
        self.email = email
        self.name = name
        self.photoUrl = photoUrl
        self.lastUpdate = lastUpdate
        self.latestEmoji = latestEmoji
        self.emojiTime = emojiTime
    }

    init(from dict: [String: Any], docId: String) {
        let resolvedEmail = (stringValue(dict[FirestorePaths.LiveFocusField.email]) ?? docId).trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        self.email = resolvedEmail
        self.name = stringValue(dict[FirestorePaths.LiveFocusField.name]) ?? String(resolvedEmail.split(separator: "@").first ?? "")
        self.photoUrl = stringValue(dict[FirestorePaths.LiveFocusField.photoUrl])
            ?? stringValue(dict[FirestorePaths.LiveFocusField.photoUrlAlt])
        self.lastUpdate = int64Value(dict[FirestorePaths.LiveFocusField.lastUpdate]) ?? 0
        self.latestEmoji = stringValue(dict[FirestorePaths.LiveFocusField.latestEmoji])
        self.emojiTime = int64Value(dict[FirestorePaths.LiveFocusField.emojiTime]) ?? 0
    }
}

struct AppUpdateInfo: Equatable {
    var versionCode: Int
    var iosVersionCode: Int
    var notes: String
    var versionName: String

    init(versionCode: Int = 0, iosVersionCode: Int = 0, notes: String = "", versionName: String = "") {
        self.versionCode = versionCode
        self.iosVersionCode = iosVersionCode
        self.notes = notes
        self.versionName = versionName
    }
}

struct AdsRemoteConfig: Equatable {
    var interstitialEnabled: Bool
    var cooldownSec: Int
    var tabSwitchEvery: Int
    var startupGraceSec: Int

    init(
        interstitialEnabled: Bool = true,
        cooldownSec: Int = 180,
        tabSwitchEvery: Int = 6,
        startupGraceSec: Int = 60
    ) {
        self.interstitialEnabled = interstitialEnabled
        self.cooldownSec = cooldownSec
        self.tabSwitchEvery = tabSwitchEvery
        self.startupGraceSec = startupGraceSec
    }
}

enum LibraryConstants {
    static let planets: [LibraryPlanet] = [
        LibraryPlanet(id: "merkur", name: "Merkür", emoji: "☄️"),
        LibraryPlanet(id: "venus", name: "Venüs", emoji: "✨"),
        LibraryPlanet(id: "dunya", name: "Dünya", emoji: "🌍"),
        LibraryPlanet(id: "mars", name: "Mars", emoji: "🔴"),
        LibraryPlanet(id: "jupiter", name: "Jüpiter", emoji: "🌀"),
        LibraryPlanet(id: "saturn", name: "Satürn", emoji: "🪐"),
        LibraryPlanet(id: "uranus", name: "Uranüs", emoji: "🧊"),
        LibraryPlanet(id: "neptun", name: "Neptün", emoji: "🌊")
    ]

    static let roomsPerPlanet = 20
    static let defaultRoomId = "dunya_1"
    static let presenceWindowMs: Int64 = 180000

    static let roomIds: Set<String> = Set(planets.flatMap { planet in
        (1...roomsPerPlanet).map { "\(planet.id)_\($0)" }
    })

    static func normalizeRoomId(_ roomId: String) -> String {
        if roomId.contains("_") && roomIds.contains(roomId) { return roomId }
        if planets.contains(where: { $0.id == roomId }) { return "\(roomId)_1" }
        return defaultRoomId
    }
}
