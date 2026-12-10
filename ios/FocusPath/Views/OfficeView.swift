import SwiftUI

struct OfficeView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var showTeamManagement = false
    @State private var showLayoutDialog = false
    @State private var showLiveSession = false
    @State private var selectedWorker: WorkerInfo?
    @State private var buddy: WorkerInfo?
    @State private var isTeamOfficeMode = UserDefaults.standard.bool(forKey: "is_team_office_mode")
    @State private var visibleItems: Set<String> = OfficeView.loadVisibleItems()
    @State private var itemPositions: [String: CGPoint] = OfficeView.loadItemPositions()
    @State private var scale: CGFloat = 1.0
    @State private var pinchBase: CGFloat = 1.0
    @State private var draggingId: String?
    @State private var dragStart: CGPoint = .zero

    private let deskOffsets: [CGFloat] = [-90, 0, 90]
    private let floorSize: CGFloat = 400

    private let sceneItems: [(String, String)] = [
        ("plant_1", "🪴"),
        ("coffee_1", "☕"),
        ("server_1", "🖥️"),
        ("glass_office_1", "🪟"),
        ("whiteboard_1", "📋"),
        ("lamp_1", "💡"),
        ("pc_1", "💻"),
        ("meeting_table_1", "🤝"),
        ("lava_lamp_1", "🏮"),
        ("arcade_1", "🕹️"),
        ("cat_1", "🐱"),
        ("robot_1", "🤖"),
        ("neon_sign_1", "✨")
    ]

    private let assetItems: [(String, String)] = [
        ("pc_1", "💻"), ("plant_1", "🪴"), ("glass_office_1", "🪟"), ("whiteboard_1", "📋"),
        ("server_1", "🖥️"), ("coffee_1", "☕"), ("lamp_1", "💡"),
        ("arcade_1", "🕹️"), ("cat_1", "🐱"), ("robot_1", "🤖"), ("lava_lamp_1", "🏮"), ("neon_sign_1", "✨")
    ]

    private let officeLayouts: [(String, String)] = [
        ("Yazılım Ofisi", "💻"),
        ("Tasarım Ofisi", "🎨"),
        ("Gaming Ofisi", "🎮"),
        ("CEO Ofisi", "🏆")
    ]

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            ScrollView(showsIndicators: false) {
                VStack(spacing: 12) {
                    headerRow
                    vaultCard
                    sceneBox
                    performanceCard
                    unlockedAssetsCard
                    upgradesCard
                    statsCard
                    joinSessionButton
                    Spacer().frame(height: 32)
                }
                .padding(.horizontal, 16)
                .padding(.top, 8)
            }
        }
        .sheet(isPresented: $showTeamManagement) {
            TeamManagementView()
                .environmentObject(appVM)
        }
        .fullScreenCover(isPresented: $showLiveSession) {
            VirtualLibraryView()
                .environmentObject(appVM)
        }
        .sheet(item: $selectedWorker) { worker in
            WorkerDetailView(worker: worker, buddy: $buddy)
                .environmentObject(appVM)
        }
        .alert(L.tt("Ofis Düzenleri", "Office Layouts"), isPresented: $showLayoutDialog) {
            Button(L.f("💻 Yazılım Ofisi · %@", "💻 Software Office · %@", layoutActionTitle("Yazılım Ofisi"))) { handleLayout("Yazılım Ofisi") }
            Button(L.f("🎨 Tasarım Ofisi · %@", "🎨 Design Office · %@", layoutActionTitle("Tasarım Ofisi"))) { handleLayout("Tasarım Ofisi") }
            Button(L.f("🎮 Gaming Ofisi · %@", "🎮 Gaming Office · %@", layoutActionTitle("Gaming Ofisi"))) { handleLayout("Gaming Ofisi") }
            Button(L.f("🏆 CEO Ofisi · %@", "🏆 CEO Office · %@", layoutActionTitle("CEO Ofisi"))) { handleLayout("CEO Ofisi") }
            Button(L.tt("Kapat", "Close"), role: .cancel) {}
        }
        .onChange(of: isTeamOfficeMode) { _, newValue in
            UserDefaults.standard.set(newValue, forKey: "is_team_office_mode")
            appVM.isTeamOfficeMode = newValue
        }
        .onAppear {
            appVM.isTeamOfficeMode = isTeamOfficeMode
        }
    }

    private var vaultCard: some View {
        let vault = appVM.officeVaultCoins
        let cap = max(appVM.officeVaultCap(), 1)
        let neglect = appVM.officeNeglectDays
        return VStack(alignment: .leading, spacing: 8) {
            if neglect >= 1 {
                Text(L.tt("Ofisin seni bekliyor! Çalışanlar tembelleşti, ofis tozlandı. Bir seans başlat ya da kasayı topla.",
                          "Your office is waiting! Workers got lazy and dust piled up. Start a session or collect the vault."))
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(.accentRed)
            }
            HStack(alignment: .center) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(L.tt("OFİS KASASI", "OFFICE VAULT"))
                        .font(.system(size: 10, weight: .black))
                        .foregroundColor(.accentYellow)
                    Text("\(vault) / \(cap) 🪙")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(.white)
                    Text(L.f("Ofis saatte %d altın kazanır (en çok 8 saat). Odaklanınca daha hızlı dolar.",
                             "Office earns %d coins/hour (max 8 hours). Focusing fills it faster.",
                             appVM.officeCoinsPerHour()))
                        .font(.system(size: 9))
                        .foregroundColor(.dimText)
                }
                Spacer()
                Button {
                    appVM.collectOfficeVault()
                } label: {
                    Text(L.tt("TOPLA", "COLLECT"))
                        .font(.system(size: 12, weight: .black))
                        .padding(.horizontal, 14)
                        .padding(.vertical, 8)
                        .background(vault > 0 ? Color.accentYellow : Color.white.opacity(0.08))
                        .foregroundColor(vault > 0 ? .black : .dimText)
                        .clipShape(Capsule())
                }
                .disabled(vault <= 0)
            }
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    Capsule().fill(Color.white.opacity(0.08))
                    Capsule()
                        .fill(Color.accentYellow)
                        .frame(width: geo.size.width * min(max(CGFloat(vault) / CGFloat(cap), 0), 1))
                }
            }
            .frame(height: 6)
        }
        .padding(14)
        .background(Color.cardBackground)
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(Color.accentYellow.opacity(0.4), lineWidth: 1)
        )
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .onAppear { appVM.refreshOfficeVault() }
    }

    private var headerRow: some View {
        HStack(alignment: .center) {
            VStack(alignment: .leading, spacing: 2) {
                Text(L.tt("YİME CENTER", "YİME CENTER"))
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(.terminalGreen)
                Text(L.f("SVL %d • %d 🪙", "SVL %d • %d 🪙", appVM.userProfile.officeLevel, appVM.userProfile.coins))
                    .font(.system(size: 11))
                    .foregroundColor(.dimText)
            }

            Spacer()

            HStack(spacing: 8) {
                if appVM.userTeam != nil {
                    VStack(spacing: 0) {
                        Text(L.tt("TAKIM", "TEAM"))
                            .font(.system(size: 7))
                            .foregroundColor(isTeamOfficeMode ? .terminalGreen : .dimText)
                        Toggle("", isOn: $isTeamOfficeMode)
                            .labelsHidden()
                            .tint(.terminalGreen)
                            .scaleEffect(0.6)
                            .frame(width: 34, height: 20)
                    }
                }

                Button { showTeamManagement = true } label: {
                    Image(systemName: "person.3.fill")
                        .font(.system(size: 17))
                        .foregroundColor(appVM.userTeam != nil ? .terminalGreen : .dimText)
                }

                Button { resetOfficePositions() } label: {
                    Image(systemName: "arrow.counterclockwise")
                        .font(.system(size: 17))
                        .foregroundColor(.accentRed)
                }
            }
        }
    }

    private var sceneBox: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 16)
                .fill(Color(red: 0.008, green: 0.008, blue: 0.008))
            RoundedRectangle(cornerRadius: 16)
                .stroke(Color.terminalGreen.opacity(0.2), lineWidth: 1)

            ZStack {
                floorView
                itemsView
                desksView
            }
            .scaleEffect(scale)
            .opacity(appVM.officeNeglectDays >= 1 ? 0.6 : 1)
        }
        .frame(height: 500)
        .clipped()
        .contentShape(Rectangle())
        .gesture(
            MagnificationGesture()
                .onChanged { value in
                    scale = min(max(pinchBase * value, 0.6), 2.2)
                }
                .onEnded { _ in
                    pinchBase = scale
                }
        )
    }

    private var floorView: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 4)
                .fill(
                    RadialGradient(
                        colors: [Color(white: 0.14), Color(white: 0.02)],
                        center: .center,
                        startRadius: 8,
                        endRadius: 260
                    )
                )
            Canvas { context, size in
                let step = size.width / 10
                for index in 0...10 {
                    var vertical = Path()
                    vertical.move(to: CGPoint(x: CGFloat(index) * step, y: 0))
                    vertical.addLine(to: CGPoint(x: CGFloat(index) * step, y: size.height))
                    context.stroke(vertical, with: .color(.white.opacity(0.04)), lineWidth: 1.5)

                    var horizontal = Path()
                    horizontal.move(to: CGPoint(x: 0, y: CGFloat(index) * step))
                    horizontal.addLine(to: CGPoint(x: size.width, y: CGFloat(index) * step))
                    context.stroke(horizontal, with: .color(.white.opacity(0.04)), lineWidth: 1.5)
                }
            }
            .frame(width: floorSize, height: floorSize)

            if appVM.isFocusActive, let myDesk = officeWorkers.first(where: { $0.isMe })?.deskId {
                let position = itemPositions[myDesk] ?? CGPoint(x: 0, y: 0)
                Circle()
                    .fill(
                        RadialGradient(
                            colors: [Color.terminalGreen.opacity(0.2), .clear],
                            center: .center,
                            startRadius: 4,
                            endRadius: 100
                        )
                    )
                    .frame(width: 200, height: 200)
                    .offset(x: position.x, y: position.y)
            }
        }
        .frame(width: floorSize, height: floorSize)
        .rotation3DEffect(.degrees(55), axis: (x: 1, y: 0, z: 0))
    }

    private var desksView: some View {
        ZStack {
            ForEach(0..<3, id: \.self) { index in
                let deskId = "desk_setup_\(index)"
                if visibleItems.contains(deskId) {
                    deskView(deskId: deskId, defaultX: deskOffsets[index])
                }
            }
        }
    }

    private func deskView(deskId: String, defaultX: CGFloat) -> some View {
        let worker = officeWorkers.first { $0.deskId == deskId }
        let position = itemPositions[deskId] ?? CGPoint(x: defaultX, y: 0)
        return VStack(spacing: 2) {
            if let worker = worker {
                Button { selectedWorker = worker } label: {
                    ZStack(alignment: .top) {
                        OfficeAvatar(photoUrl: worker.photoUrl, name: worker.name, size: 34)
                        if let emoji = worker.latestEmoji, nowMs() - worker.emojiTime < 10000 {
                            Text(emoji)
                                .font(.system(size: 14))
                                .offset(y: -16)
                        }
                    }
                }
                .buttonStyle(.plain)

                Text(worker.name.uppercased())
                    .font(.system(size: 7, weight: .bold))
                    .foregroundColor(worker.isMe ? .terminalGreen : .white.opacity(0.7))
                    .lineLimit(1)
                    .frame(width: 70)
            } else {
                Color.clear.frame(width: 34, height: 34)
            }

            ZStack(alignment: .bottom) {
                RoundedRectangle(cornerRadius: 12)
                    .fill(
                        LinearGradient(
                            colors: [Color(red: 0.63, green: 0.53, blue: 0.5), Color(red: 0.43, green: 0.3, blue: 0.25)],
                            startPoint: .top,
                            endPoint: .bottom
                        )
                    )
                    .frame(width: 70, height: 34)
                    .overlay(
                        RoundedRectangle(cornerRadius: 12)
                            .stroke(Color(red: 0.74, green: 0.67, blue: 0.64).opacity(0.5), lineWidth: 0.5)
                    )

                monitorView(focusing: worker?.isFocusing ?? false, content: worker?.monitorContent ?? "...")
                    .offset(y: -34)
            }
            .frame(width: 70, height: 68)

            RoundedRectangle(cornerRadius: 12)
                .fill(
                    LinearGradient(
                        colors: [Color(white: 0.17), Color(white: 0.07)],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )
                .frame(width: 36, height: 26)
        }
        .offset(x: position.x, y: position.y)
        .gesture(dragGesture(id: deskId, current: position))
    }

    private func monitorView(focusing: Bool, content: String) -> some View {
        RoundedRectangle(cornerRadius: 4)
            .fill(Color(red: 0.07, green: 0.07, blue: 0.07))
            .frame(width: 44, height: 32)
            .overlay(
                RoundedRectangle(cornerRadius: 4)
                    .stroke(Color(white: 0.2), lineWidth: 1)
            )
            .overlay(
                ZStack {
                    LinearGradient(
                        colors: [
                            Color.terminalGreen.opacity(focusing ? 0.6 : 0.3),
                            .clear,
                            Color.terminalGreen.opacity(0.1)
                        ],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                    if focusing {
                        Text(content)
                            .font(.system(size: 5))
                            .foregroundColor(Color.terminalGreen.opacity(0.7))
                            .lineLimit(1)
                            .padding(2)
                    }
                }
                .padding(2)
            )
    }

    private var itemsView: some View {
        ZStack {
            ForEach(sceneItems.indices, id: \.self) { index in
                let item = sceneItems[index]
                if isItemUnlocked(item.0) && visibleItems.contains(item.0) {
                    let position = itemPositions[item.0] ?? defaultItemPosition(item.0)
                    Text(item.1)
                        .font(.system(size: 24))
                        .frame(width: 48, height: 48)
                        .offset(x: position.x, y: position.y)
                        .gesture(dragGesture(id: item.0, current: position))
                }
            }
        }
    }

    private func dragGesture(id: String, current: CGPoint) -> some Gesture {
        DragGesture()
            .onChanged { value in
                if draggingId != id {
                    draggingId = id
                    dragStart = current
                }
                updateItemPosition(
                    id: id,
                    offset: CGPoint(
                        x: dragStart.x + value.translation.width,
                        y: dragStart.y + value.translation.height
                    ),
                    isDragging: true
                )
            }
            .onEnded { _ in
                let final = itemPositions[id] ?? current
                updateItemPosition(id: id, offset: final, isDragging: false)
                draggingId = nil
            }
    }

    private var performanceCard: some View {
        Button { appVM.showWeeklyAnalytics = true } label: {
            VStack(spacing: 16) {
                HStack {
                    Text(L.tt("PERFORMANS ANALİZİ", "PERFORMANCE ANALYSIS"))
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(.terminalGreen.opacity(0.7))
                    Spacer()
                    Image(systemName: "chart.bar.xaxis")
                        .font(.system(size: 16))
                        .foregroundColor(.terminalGreen.opacity(0.5))
                }

                HStack(spacing: 12) {
                    performanceStat(
                        value: "\(appVM.completedPomodorosToday)",
                        label: L.tt("Odak", "Focus"),
                        icon: "timer",
                        color: .accentYellow
                    )
                    performanceStat(
                        value: "\(Int(completionRate * 100))%",
                        label: "\(doneTasks)/\(totalTasks)",
                        icon: nil,
                        color: .terminalGreen
                    )
                    performanceStat(
                        value: "\(appVM.userProfile.loginStreak)",
                        label: L.tt("Seri", "Streak"),
                        icon: "flame.fill",
                        color: .accentRed
                    )
                }
            }
            .padding(16)
            .background(Color.surfaceColor.opacity(0.3))
            .cornerRadius(12)
            .overlay(
                RoundedRectangle(cornerRadius: 12)
                    .stroke(Color.terminalGreen.opacity(0.2), lineWidth: 1)
            )
        }
        .buttonStyle(.plain)
    }

    private func performanceStat(value: String, label: String, icon: String?, color: Color) -> some View {
        VStack(spacing: 8) {
            ZStack {
                Circle()
                    .stroke(color.opacity(0.05), lineWidth: 4)
                    .frame(width: 60, height: 60)
                if let icon = icon {
                    Image(systemName: icon)
                        .font(.system(size: 22))
                        .foregroundColor(color.opacity(0.6))
                } else {
                    Text(value)
                        .font(.system(size: 12, weight: .bold))
                        .foregroundColor(.white.opacity(0.9))
                }
            }
            Text(value)
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.white.opacity(0.9))
            Text(label)
                .font(.system(size: 10))
                .foregroundColor(.dimText)
        }
        .frame(maxWidth: .infinity)
    }

    private var unlockedAssetsCard: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(L.tt("AÇILAN EŞYALAR", "UNLOCKED ITEMS"))
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(.terminalGreen.opacity(0.8))

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 8) {
                    VStack(spacing: 0) {
                        Text("🪑")
                            .font(.system(size: 18))
                        Text("\(activeDeskCount)/\(totalAllowedDesks)")
                            .font(.system(size: 8, weight: .bold))
                            .foregroundColor(.terminalGreen.opacity(0.7))
                    }
                    .frame(width: 48, height: 48)
                    .background(Color.terminalGreen.opacity(0.1))
                    .cornerRadius(12)
                    .overlay(
                        RoundedRectangle(cornerRadius: 12)
                            .stroke(Color.terminalGreen.opacity(0.5), lineWidth: 1)
                    )

                    ForEach(assetItems.indices, id: \.self) { index in
                        let item = assetItems[index]
                        if isItemUnlocked(item.0) {
                            let isVisible = visibleItems.contains(item.0)
                            Button {
                                toggleItemVisibility(item.0, defaultPosition: CGPoint(x: 0, y: -30))
                            } label: {
                                ZStack(alignment: .topTrailing) {
                                    Text(item.1)
                                        .font(.system(size: 24))
                                        .opacity(isVisible ? 1 : 0.4)
                                        .frame(width: 48, height: 48)
                                    Image(systemName: isVisible ? "checkmark" : "plus")
                                        .font(.system(size: 9, weight: .bold))
                                        .foregroundColor(isVisible ? .terminalGreen.opacity(0.7) : .dimText)
                                        .padding(3)
                                }
                                .background(isVisible ? Color.terminalGreen.opacity(0.1) : Color.gray.opacity(0.05))
                                .cornerRadius(12)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 12)
                                        .stroke(
                                            isVisible ? Color.terminalGreen.opacity(0.4) : Color.gray.opacity(0.2),
                                            lineWidth: 1
                                        )
                                )
                            }
                            .buttonStyle(.plain)
                        } else {
                            Text("🔒")
                                .font(.system(size: 18))
                                .frame(width: 48, height: 48)
                                .background(Color.gray.opacity(0.1))
                                .cornerRadius(12)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 12)
                                        .stroke(Color.gray.opacity(0.3), lineWidth: 1)
                                )
                        }
                    }
                }
            }
        }
        .padding(16)
        .background(Color.surfaceColor)
        .cornerRadius(12)
        .overlay(
            RoundedRectangle(cornerRadius: 12)
                .stroke(Color.terminalGreen.opacity(0.2), lineWidth: 1)
        )
    }

    private var upgradesCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L.tt("OFİS YÜKSELTMELERİ", "OFFICE UPGRADES"))
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(.terminalGreen.opacity(0.8))

            HStack {
                VStack(alignment: .leading, spacing: 2) {
                    Text(L.tt("Maliyet", "Cost"))
                        .font(.system(size: 12))
                        .foregroundColor(.dimText)
                    Text("\(upgradeCost) 🪙")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(.accentYellow.opacity(0.9))
                }
                Spacer()
                Button { upgradeOffice() } label: {
                    Text(L.tt("YÜKSELT", "UPGRADE"))
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(.black)
                        .padding(.horizontal, 18)
                        .padding(.vertical, 10)
                        .background(canUpgrade ? Color.terminalGreen.opacity(0.8) : Color.gray.opacity(0.5))
                        .cornerRadius(8)
                }
                .disabled(!canUpgrade)
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.surfaceColor)
        .cornerRadius(12)
        .overlay(
            RoundedRectangle(cornerRadius: 12)
                .stroke(Color.terminalGreen.opacity(0.25), lineWidth: 1)
        )
    }

    private var statsCard: some View {
        HStack {
            statsColumn("3", L.tt("Masa", "Desk"), color: .terminalGreen)
            statsColumn("3", L.tt("Çalışan", "Employee"), color: .terminalGreen)
            statsColumn("\(appVM.userProfile.officeLevel)", L.tt("Seviye", "Level"), color: .terminalGreen)
            statsColumn("\(appVM.userProfile.coins)", L.tt("Coin", "Coin"), color: .accentYellow)
        }
        .padding(16)
        .background(Color.surfaceColor)
        .cornerRadius(12)
        .overlay(
            RoundedRectangle(cornerRadius: 12)
                .stroke(Color.terminalGreen.opacity(0.3), lineWidth: 1)
        )
    }

    private func statsColumn(_ value: String, _ label: String, color: Color) -> some View {
        VStack(spacing: 2) {
            Text(value)
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(color)
            Text(label)
                .font(.system(size: 11))
                .foregroundColor(.dimText)
        }
        .frame(maxWidth: .infinity)
    }

    private var joinSessionButton: some View {
        Button { showLiveSession = true } label: {
            Text(L.tt("AKTİF OTURUMA KATIL", "JOIN ACTIVE SESSION"))
                .font(.system(size: 15, weight: .bold))
                .foregroundColor(.black)
                .lineLimit(1)
                .frame(maxWidth: .infinity)
                .frame(height: 48)
                .background(Color.terminalGreen)
                .cornerRadius(10)
        }
    }

    private var totalTasks: Int {
        appVM.tasks.count
    }

    private var doneTasks: Int {
        appVM.tasks.filter { $0.isCompleted }.count
    }

    private var completionRate: Double {
        totalTasks > 0 ? Double(doneTasks) / Double(totalTasks) : 0
    }

    private var upgradeCost: Int {
        appVM.userProfile.officeLevel * 500
    }

    private var canUpgrade: Bool {
        appVM.userProfile.coins >= upgradeCost
    }

    private var totalAllowedDesks: Int {
        min(appVM.userProfile.officeLevel * 3, 12)
    }

    private var activeDeskCount: Int {
        (0..<totalAllowedDesks).filter { visibleItems.contains("desk_setup_\($0)") }.count
    }

    private var officeWorkers: [WorkerInfo] {
        let currentEmail = appVM.userEmail.lowercased()
        let deskIds = visibleItems.filter { $0.hasPrefix("desk_setup_") }.sorted()
        guard !deskIds.isEmpty else { return [] }

        let me = appVM.livePeers.first { $0.email == currentEmail }
        let buddyEmail = buddy?.email
        let buddyUser = appVM.leaderboardUsers.first { $0.email == buddyEmail }
        let activeFriends = appVM.leaderboardUsers.filter {
            $0.email != currentEmail && $0.email != buddyEmail && $0.isFocusing
        }
        let myTeamId = appVM.userTeam?.id

        let availableLivePeers: [LiveFocusPeer]
        if isTeamOfficeMode, let myTeamId = myTeamId {
            availableLivePeers = appVM.livePeers.filter { peer in
                peer.email != currentEmail && peer.email != buddyEmail &&
                appVM.leaderboardUsers.first { $0.email == peer.email }?.teamId == myTeamId
            }
        } else if isTeamOfficeMode {
            availableLivePeers = []
        } else {
            availableLivePeers = appVM.livePeers.filter { peer in
                peer.email != currentEmail && peer.email != buddyEmail &&
                !activeFriends.contains { $0.email == peer.email }
            }
        }

        var priority: [WorkerInfo] = []
        if let me = me {
            priority.append(
                WorkerInfo(
                    id: "me",
                    name: appVM.displayName,
                    deskId: "",
                    currentAction: .working,
                    isFocusing: true,
                    photoUrl: appVM.profilePhotoUrl ?? me.photoUrl,
                    email: me.email,
                    isLiveUser: true,
                    lastUpdate: me.lastUpdate,
                    latestEmoji: me.latestEmoji,
                    emojiTime: me.emojiTime,
                    isMe: true
                )
            )
        }

        if let buddyUser = buddyUser {
            let showBuddy = !isTeamOfficeMode || buddyUser.teamId == myTeamId
            if showBuddy {
                let liveBuddy = appVM.livePeers.first { $0.email == buddyUser.email }
                priority.append(
                    WorkerInfo(
                        id: "buddy_\(buddyUser.email)",
                        name: buddyUser.name,
                        deskId: "",
                        currentAction: buddyUser.isFocusing ? .working : .idle,
                        isFocusing: buddyUser.isFocusing,
                        photoUrl: liveBuddy?.photoUrl ?? buddyUser.photoUrl,
                        isFriend: true,
                        interactionText: buddyUser.currentTaskTitle,
                        email: buddyUser.email,
                        isLiveUser: true,
                        lastUpdate: liveBuddy?.lastUpdate ?? buddyUser.timestamp,
                        latestEmoji: liveBuddy?.latestEmoji ?? buddyUser.latestEmoji,
                        emojiTime: liveBuddy != nil ? liveBuddy!.emojiTime : buddyUser.emojiTime
                    )
                )
            }
        }

        for friend in activeFriends {
            if !isTeamOfficeMode || friend.teamId == myTeamId {
                let liveData = appVM.livePeers.first { $0.email == friend.email }
                priority.append(
                    WorkerInfo(
                        id: "friend_\(friend.email)",
                        name: friend.name,
                        deskId: "",
                        currentAction: .working,
                        isFocusing: true,
                        photoUrl: liveData?.photoUrl ?? friend.photoUrl,
                        isFriend: true,
                        email: friend.email,
                        isLiveUser: true,
                        lastUpdate: liveData?.lastUpdate ?? friend.timestamp,
                        latestEmoji: liveData?.latestEmoji ?? friend.latestEmoji,
                        emojiTime: liveData != nil ? liveData!.emojiTime : friend.emojiTime
                    )
                )
            }
        }

        for peer in availableLivePeers {
            priority.append(
                WorkerInfo(
                    id: "live_\(peer.email)",
                    name: peer.name.isEmpty ? L.tt("Peer", "Peer") : peer.name,
                    deskId: "",
                    currentAction: .working,
                    isFocusing: true,
                    photoUrl: peer.photoUrl,
                    email: peer.email,
                    isLiveUser: true,
                    lastUpdate: peer.lastUpdate,
                    latestEmoji: peer.latestEmoji,
                    emojiTime: peer.emojiTime
                )
            )
        }

        var result: [WorkerInfo] = []
        for (index, deskId) in deskIds.enumerated() {
            if index < priority.count {
                var worker = priority[index]
                worker.deskId = deskId
                if worker.isMe { worker.name = L.f("%@ (Siz)", "%@ (You)", worker.name) }
                result.append(worker)
            } else {
                result.append(localOfficeWorker(deskId: deskId, index: index))
            }
        }
        return result
    }

    private func localOfficeWorker(deskId: String, index: Int) -> WorkerInfo {
        let names = ["Ayşe", "Mehmet", "Zeynep", "Can", "Elif", "Burak", "Deniz", "Selin"]
        let neglect = appVM.officeNeglectDays
        let action: WorkerAction = neglect >= 1 ? .idle : (appVM.isFocusActive ? .typing : .idle)
        return WorkerInfo(
            id: "local_\(deskId)",
            name: names[index % names.count],
            deskId: deskId,
            currentAction: action,
            isFocusing: appVM.isFocusActive,
            monitorContent: appVM.isFocusActive ? "Terminal" : "..."
        )
    }

    private func isItemUnlocked(_ id: String) -> Bool {
        let level = appVM.userProfile.officeLevel
        if appVM.ownedUpgrades.contains(id) { return true }
        if id.hasPrefix("desk_setup_") || id == "pc_1" { return true }
        switch id {
        case "plant_1": return level >= 2
        case "glass_office_1": return level >= 3
        case "whiteboard_1": return level >= 4
        case "meeting_table_1": return level >= 4
        case "server_1": return level >= 5
        case "coffee_1": return level >= 6
        case "lamp_1": return level >= 7
        default: return false
        }
    }

    private func defaultItemPosition(_ id: String) -> CGPoint {
        switch id {
        case "meeting_table_1": return CGPoint(x: -120, y: 60)
        case "coffee_1": return CGPoint(x: 120, y: -60)
        case "server_1": return CGPoint(x: -120, y: -60)
        default: return CGPoint(x: 0, y: 0)
        }
    }

    private func updateItemPosition(id: String, offset: CGPoint, isDragging: Bool) {
        let limit = floorSize / 2 - 40
        itemPositions[id] = CGPoint(
            x: min(max(offset.x, -limit), limit),
            y: min(max(offset.y, -limit), limit)
        )
        if !isDragging { saveLayoutToPrefs("v2") }
    }

    private func toggleItemVisibility(_ id: String, defaultPosition: CGPoint) {
        if visibleItems.contains(id) {
            visibleItems.remove(id)
        } else {
            visibleItems.insert(id)
            if itemPositions[id] == nil { itemPositions[id] = defaultPosition }
        }
        UserDefaults.standard.set(Array(visibleItems), forKey: "visible_items")
        saveLayoutToPrefs("current")
    }

    private func resetOfficePositions() {
        itemPositions = [:]
        visibleItems = ["desk_setup_0", "desk_setup_1", "desk_setup_2"]
        for (index, offset) in deskOffsets.enumerated() {
            itemPositions["desk_setup_\(index)"] = CGPoint(x: offset, y: 0)
        }
        UserDefaults.standard.set(Array(visibleItems), forKey: "visible_items")
        saveLayoutToPrefs("v2")
    }

    private func saveLayoutToPrefs(_ slotName: String) {
        let serialized = itemPositions
            .map { "\($0.key):\($0.value.x),\($0.value.y)" }
            .joined(separator: "|")
        UserDefaults.standard.set(serialized, forKey: "office_layout_\(slotName)")
    }

    private func layoutActionTitle(_ name: String) -> String {
        UserDefaults.standard.string(forKey: "office_layout_\(name)") != nil ? L.tt("YÜKLE", "LOAD") : L.tt("KAYDET", "SAVE")
    }

    private func handleLayout(_ name: String) {
        if UserDefaults.standard.string(forKey: "office_layout_\(name)") == nil {
            saveLayoutToPrefs(name)
        }
    }

    private func upgradeOffice() {
        guard canUpgrade else { return }
        guard appVM.spendCoins(upgradeCost) else { return }
        appVM.userProfile.officeLevel += 1
        appVM.dataManager.userProfile = appVM.userProfile
        appVM.syncProfileToFirestore()
    }

    private static func loadVisibleItems() -> Set<String> {
        if let saved = UserDefaults.standard.stringArray(forKey: "visible_items") {
            return Set(saved)
        }
        return ["desk_setup_0"]
    }

    private static func loadItemPositions() -> [String: CGPoint] {
        guard let saved = UserDefaults.standard.string(forKey: "office_layout_v2") else { return [:] }
        var positions: [String: CGPoint] = [:]
        for pair in saved.split(separator: "|") {
            let parts = pair.split(separator: ":")
            guard parts.count == 2 else { continue }
            let coords = parts[1].split(separator: ",")
            guard coords.count == 2,
                  let x = Double(coords[0]),
                  let y = Double(coords[1]) else { continue }
            positions[String(parts[0])] = CGPoint(x: x, y: y)
        }
        return positions
    }
}

struct OfficeAvatar: View {
    let photoUrl: String?
    let name: String
    var size: CGFloat = 34

    private var initials: String {
        let trimmed = name.trimmingCharacters(in: .whitespacesAndNewlines)
        return trimmed.isEmpty ? "?" : String(trimmed.prefix(1)).uppercased()
    }

    var body: some View {
        ZStack {
            Circle()
                .fill(Color.terminalGreen.opacity(0.15))
            if let urlString = photoUrl, !urlString.isEmpty {
                ProfileAvatarView(
                    photo: urlString,
                    initial: initials,
                    size: size,
                    initialFontSize: size * 0.4
                )
            } else {
                Text(initials)
                    .font(.system(size: size * 0.4, weight: .bold))
                    .foregroundColor(.terminalGreen)
            }
        }
        .frame(width: size, height: size)
        .overlay(Circle().stroke(Color.terminalGreen.opacity(0.5), lineWidth: 1))
    }
}
