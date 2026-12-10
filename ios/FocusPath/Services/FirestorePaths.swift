import Foundation

enum FirestorePaths {
    enum Collection {
        static let users = "users"
        static let leaderboard = "leaderboard"
        static let liveFocus = "live_focus"
        static let messages = "messages"
        static let teams = "teams"
        static let appConfig = "app_config"
        static let tasks = "tasks"
        static let incomingTasks = "incoming_tasks"
        static let friends = "friends"
        static let friendRequests = "friend_requests"
        static let reports = "reports"
    }

    enum Document {
        static let updateInfo = "update_info"
        static let ads = "ads"
    }

    enum UserField {
        static let uid = "uid"
        static let name = "name"
        static let email = "email"
        static let photoUrl = "photoUrl"
        static let userXp = "user_xp"
        static let userCoins = "user_coins"
        static let lifetimeCoins = "lifetime_coins"
        static let officeLevel = "office_level"
        static let unlockedItems = "unlocked_items"
        static let isPremium = "is_premium"
        static let lastSync = "last_sync"
        static let totalFocusMinutes = "total_focus_minutes"
        static let teamId = "teamId"
        static let timerTargetEnd = "timer_target_end"
        static let blockedEmails = "blocked_emails"
    }

    enum ReportField {
        static let reporterEmail = "reporter_email"
        static let reportedEmail = "reported_email"
        static let reportedName = "reported_name"
        static let reason = "reason"
        static let detail = "detail"
        static let createdAt = "created_at"
    }

    enum LeaderboardField {
        static let uid = "uid"
        static let email = "email"
        static let score = "score"
        static let userXp = "user_xp"
        static let userCoins = "user_coins"
        static let lifetimeCoins = "lifetime_coins"
        static let level = "level"
        static let officeLevel = "office_level"
        static let photoUrl = "photoUrl"
        static let photoUrlAlt = "photo_url"
        static let photo = "photo"
        static let name = "name"
        static let timestamp = "timestamp"
        static let isFocusing = "isFocusing"
        static let focusing = "focusing"
        static let currentTaskTitle = "currentTaskTitle"
        static let latestEmoji = "latestEmoji"
        static let emojiTime = "emojiTime"
        static let sessionDuration = "sessionDuration"
        static let focusBuddyEmail = "focusBuddyEmail"
        static let teamId = "teamId"
    }

    enum LiveFocusField {
        static let email = "email"
        static let name = "name"
        static let photoUrl = "photoUrl"
        static let photoUrlAlt = "photo_url"
        static let lastUpdate = "lastUpdate"
        static let latestEmoji = "latestEmoji"
        static let emojiTime = "emojiTime"
    }

    enum LibraryField {
        static let inLibrary = "inLibrary"
        static let room = "lib_room"
        static let ttlMs = "lib_ttlMs"
        static let joinedAt = "lib_joinedAt"
        static let lastUpdate = "lib_lastUpdate"
        static let serverTs = "lib_serverTs"
        static let isFocusing = "lib_isFocusing"
        static let isPomodoro = "lib_isPomodoro"
        static let focusEndsAt = "lib_focusEndsAt"
        static let focusStartedAt = "lib_focusStartedAt"
        static let readingTitle = "lib_readingTitle"
    }

    enum TaskField {
        static let id = "id"
        static let title = "title"
        static let notes = "notes"
        static let category = "category"
        static let priority = "priority"
        static let dueDate = "dueDate"
        static let rewardCoins = "rewardCoins"
        static let energyLevel = "energyLevel"
        static let estimatedMinutes = "estimatedMinutes"
        static let actualMinutes = "actualMinutes"
        static let parentId = "parentId"
        static let completed = "completed"
        static let isCompleted = "isCompleted"
    }

    enum IncomingTaskField {
        static let title = "title"
        static let reward = "reward"
        static let senderName = "senderName"
        static let timestamp = "timestamp"
    }

    enum MessageField {
        static let id = "id"
        static let from = "from"
        static let fromName = "fromName"
        static let to = "to"
        static let toName = "toName"
        static let text = "text"
        static let timestamp = "timestamp"
    }

    enum TeamField {
        static let id = "id"
        static let name = "name"
        static let inviteCode = "inviteCode"
        static let creatorUid = "creatorUid"
        static let memberEmails = "memberEmails"
        static let weeklyXpGoal = "weeklyXpGoal"
        static let currentWeeklyXp = "currentWeeklyXp"
        static let totalTeamXp = "totalTeamXp"
        static let badges = "badges"
        static let mvpEmail = "mvpEmail"
        static let lastGoalResetTimestamp = "lastGoalResetTimestamp"
        static let createdAt = "createdAt"
    }

    enum UpdateField {
        static let versionCode = "version_code"
        static let iosVersionCode = "ios_version_code"
        static let notes = "notes"
        static let versionName = "version_name"
    }

    enum AdsField {
        static let interstitialEnabled = "interstitial_enabled"
        static let cooldownSec = "cooldown_sec"
        static let tabSwitchEvery = "tab_switch_every"
        static let startupGraceSec = "startup_grace_sec"
    }

    enum Storage {
        static let profiles = "profiles"
    }

    static let docIdKey = "__id"
}
