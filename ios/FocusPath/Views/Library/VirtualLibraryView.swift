import SwiftUI
import PDFKit

struct LibraryPlanet {
    let id: String
    let name: String
    let emoji: String
}

struct LibraryRoom {
    let id: String
    let planetId: String
    let subRoom: Int
    let name: String
    let emoji: String
}

let libraryPlanets: [LibraryPlanet] = LibraryConstants.planets

let roomsPerPlanet = 20

let libraryRooms: [LibraryRoom] = libraryPlanets.flatMap { planet in
    (1...roomsPerPlanet).map { n in
        LibraryRoom(id: "\(planet.id)_\(n)", planetId: planet.id, subRoom: n, name: planet.name, emoji: planet.emoji)
    }
}

struct VirtualLibraryView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    @State private var step: Int = -1
    @State private var strictMode: Bool = UserDefaults.standard.bool(forKey: "STRICT_MODE_DEFAULT")
    @State private var selectedTab: Int = 0
    @State private var searchText: String = ""
    @State private var selectedBook: Book?
    @State private var showImport: Bool = false
    @State private var sessionStartTime: Date = Date()
    @State private var soundEnabled: Bool = false
    @State private var savedFocusSound: String = ""

    var body: some View {
        ZStack {
            Color(red: 0.05, green: 0.05, blue: 0.05)
                .ignoresSafeArea()

            Image("ancient_library")
                .resizable()
                .scaledToFill()
                .ignoresSafeArea()

            LinearGradient(
                colors: [Color.black.opacity(0.5), Color.black.opacity(0.95)],
                startPoint: .top,
                endPoint: .bottom
            )
            .ignoresSafeArea()

            switch step {
            case -1:
                introView
            case 0, 1, 2:
                loadingView
            default:
                mainView
            }
        }
        .onAppear {
            if appVM.timerIsRunning && step == -1 {
                step = 3
            }
        }
        .task(id: step) {
            if step == 0 {
                try? await Task.sleep(for: .seconds(1))
                step = 1
            } else if step == 1 {
                try? await Task.sleep(for: .milliseconds(1500))
                step = 2
            } else if step == 2 {
                try? await Task.sleep(for: .milliseconds(1200))
                step = 3
            } else if step == 3 {
                appVM.joinLibraryRoom()
            }
        }
        .onDisappear {
            appVM.leaveLibraryRoom()
            if !soundEnabled {
                appVM.selectedFocusSound = savedFocusSound
            }
        }
        .sheet(item: $selectedBook) { book in
            BookReaderView(book: book)
        }
        .sheet(isPresented: $showImport) {
            DocumentPickerView { url in
                importBook(from: url)
            }
        }
    }

    private var introView: some View {
        VStack(spacing: 16) {
            Spacer()

            Image(systemName: "book.closed")
                .font(.system(size: 44))
                .foregroundColor(.terminalGreen)

            Text(L.tt("Sanal Kütüphane", "Virtual Library"))
                .font(.system(size: 20, weight: .heavy))
                .foregroundColor(.white)

            Text(L.tt("Dünya çapındaki üyelerle sessizce odaklan.", "Focus silently with members around the world."))
                .font(.system(size: 12))
                .foregroundColor(.white.opacity(0.8))
                .multilineTextAlignment(.center)

            strictModeToggle

            durationButtons

            Spacer()

            Button {
                dismiss()
            } label: {
                HStack(spacing: 6) {
                    Image(systemName: "arrow.left")
                        .font(.system(size: 13))
                    Text(L.tt("GERİ DÖN", "GO BACK"))
                        .font(.system(size: 13, weight: .medium))
                }
                .foregroundColor(.white.opacity(0.7))
            }
            .padding(.bottom, 16)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .padding(.horizontal, 16)
    }

    private var strictModeToggle: some View {
        HStack(spacing: 6) {
            Image(systemName: strictMode ? "lock.fill" : "lock.open")
                .font(.system(size: 13))
                .foregroundColor(strictMode ? .terminalGreen : .dimText)

            VStack(alignment: .leading, spacing: 1) {
                Text(L.tt("SERT MOD", "STRICT MODE"))
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(strictMode ? .terminalGreen : .white)
                Text(L.tt("Otomatik DND aktif", "Auto DND active"))
                    .font(.system(size: 8))
                    .foregroundColor(.dimText)
            }

            Spacer()

            Toggle("", isOn: $strictMode)
                .labelsHidden()
                .tint(.terminalGreen)
                .scaleEffect(0.85)
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 6)
        .background(
            RoundedRectangle(cornerRadius: 10)
                .fill(strictMode ? Color.terminalGreen.opacity(0.1) : Color.clear)
        )
        .overlay(
            RoundedRectangle(cornerRadius: 10)
                .stroke(strictMode ? Color.terminalGreen : Color.gray.opacity(0.3), lineWidth: 1)
        )
    }

    private var durationButtons: some View {
        HStack(spacing: 8) {
            ForEach([25, 45, 60], id: \.self) { mins in
                Button {
                    startSession(pomodoro: true, duration: mins * 60)
                } label: {
                    Text("\(mins)m")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(.black)
                        .frame(width: 52, height: 38)
                        .background(Color.terminalGreen)
                        .cornerRadius(8)
                }
            }

            Button {
                startSession(pomodoro: false, duration: 86400)
            } label: {
                Text(L.tt("∞ Sınırsız", "∞ Unlimited"))
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(.black)
                    .frame(height: 38)
                    .padding(.horizontal, 12)
                    .background(Color.accentYellow)
                    .cornerRadius(8)
            }
        }
    }

    private func startSession(pomodoro: Bool, duration: Int) {
        UserDefaults.standard.set(strictMode, forKey: "STRICT_MODE_DEFAULT")
        appVM.timerIsPomodoro = pomodoro
        savedFocusSound = appVM.selectedFocusSound
        appVM.selectedFocusSound = "none"
        if pomodoro {
            appVM.startTimer(taskTitle: "Sanal Kütüphane", duration: duration)
        } else {
            appVM.startTimer(taskTitle: "Sanal Kütüphane", duration: 86400)
            sessionStartTime = Date()
        }
        step = 0
    }

    private var loadingView: some View {
        VStack(spacing: 16) {
            Image(systemName: "clock.arrow.circlepath")
                .font(.system(size: 48))
                .foregroundColor(.terminalGreen)

            Text(loadingText)
                .font(.system(size: 13, weight: .medium))
                .foregroundColor(.terminalGreen)

            ProgressView()
                .tint(.terminalGreen)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    private var loadingText: String {
        switch step {
        case 0: return L.tt("KÜTÜPHANE KAPILARI AÇILIYOR...", "LIBRARY DOORS ARE OPENING...")
        case 1: return L.tt("SESSİZ MASALAR BULUNUYOR...", "FINDING QUIET DESKS...")
        case 2: return L.tt("ÇALIŞMA GRUBUNA KATILINIYOR...", "JOINING THE STUDY GROUP...")
        default: return ""
        }
    }

    private var mainView: some View {
        VStack(spacing: 0) {
            headerView
            subTabs
                .padding(.top, 4)
                .padding(.bottom, 4)

            ScrollView(showsIndicators: false) {
                Group {
                    switch selectedTab {
                    case 0:
                        libraryTabContent
                            .frame(maxWidth: .infinity)
                    case 1:
                        ResearchCenterView(embedded: true)
                            .frame(maxWidth: .infinity)
                    case 2:
                        membersTabContent
                            .frame(maxWidth: .infinity)
                    default:
                        EmptyView()
                    }
                }
                .padding(.bottom, 50)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .clipped()
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .padding(.horizontal, 12)
        .padding(.top, 2)
        .safeAreaInset(edge: .bottom) {
            leaveButton
                .padding(.horizontal, 12)
                .padding(.bottom, 4)
        }
    }

    private var headerView: some View {
        HStack(spacing: 6) {
            VStack(alignment: .leading, spacing: 1) {
                Text(L.tt("AI ARAŞTIRMA & KÜTÜPHANE", "AI RESEARCH & LIBRARY"))
                    .font(.system(size: 12, weight: .bold))
                    .foregroundColor(.white)
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)

                HStack(spacing: 4) {
                    Text(L.tt("⚡ 7/24 SINIRSIZ", "⚡ 24/7 UNLIMITED"))
                        .font(.system(size: 8, weight: .black))
                        .foregroundColor(.accentYellow)
                        .lineLimit(1)

                    if strictMode {
                        Text(L.tt("STRICT", "STRICT"))
                            .font(.system(size: 6, weight: .bold))
                            .foregroundColor(.accentRed.opacity(0.8))
                            .padding(.horizontal, 3)
                            .padding(.vertical, 1)
                            .background(Color.accentRed.opacity(0.1))
                            .cornerRadius(4)
                    }
                }
            }

            Spacer()

            Button {
                toggleSound()
            } label: {
                Image(systemName: soundEnabled ? "speaker.wave.2.fill" : "speaker.slash.fill")
                    .font(.system(size: 13))
                    .foregroundColor(soundEnabled ? .accentBlue : .dimText)
                    .frame(width: 30, height: 30)
                    .background(Color.surfaceColor)
                    .cornerRadius(8)
            }

            Text(timerDisplay)
                .font(.system(size: 12, weight: .heavy))
                .foregroundColor(.terminalGreen.opacity(0.9))
                .padding(.horizontal, 8)
                .padding(.vertical, 5)
                .background(Color.terminalGreen.opacity(0.1))
                .cornerRadius(8)
                .overlay(
                    RoundedRectangle(cornerRadius: 8)
                        .stroke(Color.terminalGreen.opacity(0.5), lineWidth: 1)
                )
        }
    }

    private var timerDisplay: String {
        if appVM.timerIsPomodoro {
            return appVM.formattedTimer
        } else {
            let elapsed = Int(Date().timeIntervalSince(sessionStartTime))
            let hrs = elapsed / 3600
            let mins = (elapsed % 3600) / 60
            let secs = elapsed % 60
            if hrs > 0 {
                return String(format: "%02d:%02d:%02d", hrs, mins, secs)
            } else {
                return String(format: "%02d:%02d", mins, secs)
            }
        }
    }

    private var subTabs: some View {
        HStack(spacing: 4) {
            ForEach(0..<3) { tab in
                Button {
                    selectedTab = tab
                } label: {
                    Text(subTabLabel(tab))
                        .font(.system(size: 9))
                        .lineLimit(1)
                        .minimumScaleFactor(0.7)
                        .foregroundColor(selectedTab == tab ? .black : .white)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 5)
                        .background(selectedTab == tab ? Color.terminalGreen : Color.white.opacity(0.08))
                        .cornerRadius(6)
                }
            }
        }
    }

    private func subTabLabel(_ tab: Int) -> String {
        switch tab {
        case 0: return L.tt("📚 Kütüphane", "📚 Library")
        case 1: return L.tt("🧠 AI", "🧠 AI")
        case 2: return L.tt("👥 Üyeler", "👥 Members")
        default: return ""
        }
    }

    private var libraryTabContent: some View {
        VStack(spacing: 4) {
            HStack(spacing: 6) {
                HStack {
                    Image(systemName: "magnifyingglass")
                        .font(.system(size: 12))
                        .foregroundColor(.dimText)
                    TextField(L.tt("Kitap ara...", "Search books..."), text: $searchText)
                        .font(.system(size: 12))
                        .foregroundColor(.white)
                }
                .padding(8)
                .background(Color.surfaceColor)
                .cornerRadius(8)

                Button {
                    showImport = true
                } label: {
                    Image(systemName: "square.and.arrow.down")
                        .font(.system(size: 14))
                        .foregroundColor(.terminalGreen)
                        .frame(width: 34, height: 34)
                        .background(Color.surfaceColor)
                        .cornerRadius(8)
                }
            }

            if filteredBooks.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "books.vertical")
                        .font(.system(size: 32))
                        .foregroundColor(.dimText)
                    Text(L.tt("Kitap yok. ↑ ile ekle.", "No books. Add one with ↑."))
                        .font(.system(size: 11))
                        .foregroundColor(.dimText)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 30)
            } else {
                LazyVStack(spacing: 6) {
                    ForEach(filteredBooks, id: \.id) { book in
                        Button {
                            selectedBook = book
                        } label: {
                            bookCard(book)
                        }
                        .contextMenu {
                            if let url = book.fileURL {
                                ShareLink(item: url) {
                                    Label(L.tt("Paylaş", "Share"), systemImage: "square.and.arrow.up")
                                }
                            }
                            Button(L.tt("Sil", "Delete"), role: .destructive) {
                                appVM.deleteBook(book)
                            }
                        }
                    }
                }
            }
        }
    }

    private var filteredBooks: [Book] {
        if searchText.isEmpty {
            return appVM.books
        }
        return appVM.books.filter {
            $0.title.localizedCaseInsensitiveContains(searchText) ||
            $0.author.localizedCaseInsensitiveContains(searchText)
        }
    }

    private func bookCard(_ book: Book) -> some View {
        HStack(spacing: 10) {
            ZStack {
                RoundedRectangle(cornerRadius: 5)
                    .fill(Color.surfaceColor)
                    .frame(width: 32, height: 44)
                Image(systemName: book.bookFileType.icon)
                    .font(.system(size: 13))
                    .foregroundColor(.terminalGreen)
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(book.title)
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundColor(.white)
                    .lineLimit(2)
                if !book.author.isEmpty {
                    Text(book.author)
                        .font(.system(size: 10))
                        .foregroundColor(.dimText)
                }
                HStack(spacing: 4) {
                    if book.totalPages > 0 {
                        Text(L.f("S. %d/%d", "p. %d/%d", book.currentPage, book.totalPages))
                            .font(.system(size: 9))
                            .foregroundColor(.terminalGreen)
                    }
                    if !book.summary.isEmpty {
                        Image(systemName: "sparkles")
                            .font(.system(size: 8))
                            .foregroundColor(.accentYellow)
                    }
                }
            }
            Spacer()
            if book.progress > 0 {
                CircularProgressView(progress: book.progress)
                    .frame(width: 22, height: 22)
            }
        }
        .padding(8)
        .background(Color.surfaceColor)
        .cornerRadius(8)
    }

    private var membersTabContent: some View {
        VStack(spacing: 2) {
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 3) {
                    ForEach(libraryPlanets, id: \.id) { planet in
                        let count = appVM.libraryPlanetCounts[planet.id] ?? 0
                        let isSelected = planet.id == currentPlanetId
                        Button {
                            switchPlanet(planet.id)
                        } label: {
                            Text("\(planet.emoji) \(planet.name) \(count)")
                                .font(.system(size: 9))
                                .foregroundColor(isSelected ? .black : .white)
                                .padding(.horizontal, 6)
                                .padding(.vertical, 4)
                                .background(isSelected ? Color.terminalGreen : Color.white.opacity(0.08))
                                .cornerRadius(10)
                        }
                    }
                }
            }

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 3) {
                    ForEach(libraryRooms.filter { $0.planetId == currentPlanetId }, id: \.id) { room in
                        let isSelected = room.id == appVM.currentLibraryRoom
                        Button {
                            appVM.switchLibraryRoom(room.id)
                        } label: {
                            Text("\(room.subRoom)")
                                .font(.system(size: 10, weight: .medium))
                                .foregroundColor(isSelected ? .black : .white)
                                .frame(width: 24, height: 24)
                                .background(isSelected ? Color.terminalGreen : Color.white.opacity(0.08))
                                .clipShape(Circle())
                        }
                    }
                }
            }

            let currentRoom = libraryRooms.first { $0.id == appVM.currentLibraryRoom }
            let planet = libraryPlanets.first { $0.id == currentPlanetId }
            Text(L.f("%@ %@ %d · %d üye", "%@ %@ %d · %d members", planet?.emoji ?? "🌍", planet?.name ?? L.tt("Dünya", "Earth"), currentRoom?.subRoom ?? 1, appVM.libraryRoomMembers.count))
                .font(.system(size: 9))
                .foregroundColor(.dimText)

            if appVM.libraryRoomMembers.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "person.3.sequence")
                        .font(.system(size: 28))
                        .foregroundColor(.dimText)
                    Text(L.tt("Çevrimdışı modda", "In offline mode"))
                        .font(.system(size: 11))
                        .foregroundColor(.dimText)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 30)
            } else {
                LazyVStack(spacing: 6) {
                    ForEach(appVM.libraryRoomMembers) { member in
                        memberRow(member)
                    }
                }
            }
        }
    }

    private var currentPlanetId: String {
        let parts = appVM.currentLibraryRoom.split(separator: "_")
        return parts.first.map { String($0) } ?? "dunya"
    }

    private func switchPlanet(_ planetId: String) {
        let parts = appVM.currentLibraryRoom.split(separator: "_")
        let subRoom = parts.count > 1 ? (Int(parts[1]) ?? 1) : 1
        let clamped = min(max(subRoom, 1), roomsPerPlanet)
        appVM.switchLibraryRoom("\(planetId)_\(clamped)")
    }

    private func memberRow(_ member: LibraryRoomMember) -> some View {
        HStack(spacing: 8) {
            ZStack {
                Circle()
                    .fill(Color.terminalGreen.opacity(0.15))
                    .frame(width: 26, height: 26)
                Image(systemName: "person.circle.fill")
                    .font(.system(size: 13))
                    .foregroundColor(.terminalGreen)
            }
            VStack(alignment: .leading, spacing: 1) {
                HStack(spacing: 3) {
                    Text(member.name)
                        .font(.system(size: 12, weight: .medium))
                        .foregroundColor(.white)
                    if member.isMe {
                        Text(L.tt("(Sen)", "(You)"))
                            .font(.system(size: 9))
                            .foregroundColor(.terminalGreen)
                    }
                }
                if member.isFocusing {
                    Text(L.tt("Odaklanıyor...", "Focusing..."))
                        .font(.system(size: 10))
                        .foregroundColor(.terminalGreen)
                } else {
                    Text(L.tt("Boşta", "Idle"))
                        .font(.system(size: 10))
                        .foregroundColor(.dimText)
                }
                if let title = member.readingTitle, !title.isEmpty {
                    Text("📖 \(title)")
                        .font(.system(size: 9))
                        .foregroundColor(.dimText)
                        .lineLimit(1)
                }
            }
            Spacer()
            if member.isFocusing {
                Circle()
                    .fill(Color.terminalGreen)
                    .frame(width: 5, height: 5)
            }
        }
        .padding(8)
        .background(Color.surfaceColor)
        .cornerRadius(8)
    }

    private var leaveButton: some View {
        Button {
            appVM.leaveLibraryRoom()
            appVM.stopTimer()
            AudioService.shared.stop()
            appVM.selectedFocusSound = savedFocusSound
            dismiss()
        } label: {
            HStack(spacing: 6) {
                Image(systemName: "rectangle.portrait.and.arrow.right")
                    .font(.system(size: 12))
                Text(L.tt("AYRIL", "LEAVE"))
                    .font(.system(size: 13, weight: .bold))
            }
            .foregroundColor(.white)
            .frame(maxWidth: .infinity)
            .frame(height: 38)
            .background(Color.accentRed)
            .cornerRadius(10)
        }
    }

    private func toggleSound() {
        if soundEnabled {
            AudioService.shared.stop()
            soundEnabled = false
            appVM.selectedFocusSound = "none"
        } else {
            appVM.selectedFocusSound = "rain"
            if appVM.timerIsRunning {
                appVM.setFocusSound("rain")
            }
            soundEnabled = true
        }
    }

    private func importBook(from url: URL) {
        let securityScope = url.startAccessingSecurityScopedResource()
        defer {
            if securityScope {
                url.stopAccessingSecurityScopedResource()
            }
        }

        guard let localURL = LibraryService.shared.importLocalFile(url) else { return }

        let title = localURL.deletingPathExtension().lastPathComponent
        let ext = localURL.pathExtension.lowercased()
        let fileType: BookFileType
        switch ext {
        case "pdf": fileType = .pdf
        case "epub": fileType = .epub
        case "txt": fileType = .txt
        default: fileType = .unknown
        }

        let attributes = (try? FileManager.default.attributesOfItem(atPath: localURL.path)) ?? [:]
        let fileSize = (attributes[.size] as? Int64) ?? 0

        var textContent = ""
        if fileType == .txt {
            textContent = LibraryService.shared.extractTextFromTXT(at: localURL) ?? ""
        } else if fileType == .pdf {
            textContent = LibraryService.shared.extractTextFromPDF(at: localURL) ?? ""
        }

        let book = Book(
            title: title,
            author: "",
            filePath: localURL.path,
            fileType: fileType,
            fileSize: fileSize,
            textContent: textContent
        )

        if fileType == .pdf {
            if let pdfDoc = PDFDocument(url: localURL) {
                book.totalPages = pdfDoc.pageCount
            }
        }

        appVM.addBook(book)
    }
}
