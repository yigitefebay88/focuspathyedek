import SwiftUI

struct ContentView: View {
    @EnvironmentObject var appVM: AppViewModel
    @EnvironmentObject var lang: LanguageManager

    var body: some View {
        VStack(spacing: 0) {
            AppHeaderView()

            TabView(selection: $appVM.selectedTabIndex) {
                HomeView().tag(0)
                TaskListView().tag(1)
                GamesView().tag(2)
                TimerView().tag(3)
                OfficeView().tag(4)
                WaterView().tag(5)
            }
            .tabViewStyle(.page(indexDisplayMode: .never))
            .frame(maxWidth: .infinity, maxHeight: .infinity)

            AdBannerSlot()

            AppTabBar(selection: $appVM.selectedTabIndex, taskBadge: appVM.pendingTasks.count)
        }
        .id("\(appVM.themeColorIndex)-\(lang.code)")
        .tint(.terminalGreen)
        .background(Color.darkBackground)
        .preferredColorScheme(appVM.isDarkMode ? .dark : .light)
        .sheet(isPresented: $appVM.showAIChat) {
            AIChatView()
        }
        .sheet(isPresented: $appVM.showLofiFocus) {
            LofiFocusView()
        }
        .sheet(isPresented: $appVM.showZenMode) {
            ZenModeView()
        }
        .sheet(isPresented: $appVM.showLibrary) {
            LibraryView().bannerAdFooter()
        }
        .sheet(isPresented: $appVM.showFriends) {
            FriendsView().bannerAdFooter()
        }
        .sheet(isPresented: $appVM.showMysteryBox) {
            MysteryBoxView().bannerAdFooter()
        }
        .sheet(isPresented: $appVM.showDecisionSpinner) {
            DecisionSpinnerView().bannerAdFooter()
        }
        .sheet(isPresented: $appVM.showDailyBriefing) {
            DailyBriefingView().bannerAdFooter()
        }
        .sheet(isPresented: $appVM.showSettings) {
            SettingsView().bannerAdFooter()
        }
        .sheet(isPresented: $appVM.showAuth) {
            AuthView()
                .presentationDetents([.large])
                .presentationBackground(Color.darkBackground)
        }
        .sheet(isPresented: $appVM.showQuest) {
            DailyQuestView().bannerAdFooter()
        }
        .sheet(isPresented: $appVM.showIncomingTasks) {
            IncomingTasksView().bannerAdFooter()
        }
        .sheet(isPresented: $appVM.showAchievements) {
            AchievementsView().bannerAdFooter()
        }
        .sheet(isPresented: $appVM.showNotes) {
            NotesView()
        }
        .fullScreenCover(isPresented: $appVM.showMonotasking) {
            MonotaskingView()
        }
        .sheet(isPresented: $appVM.showTomorrowPlanning) {
            TomorrowPlanningView()
        }
        .sheet(isPresented: $appVM.showTaskSlicer) {
            TaskSlicerView()
        }
        .sheet(isPresented: $appVM.showWeeklyAnalytics) {
            WeeklyAnalyticsView().bannerAdFooter()
        }
        .fullScreenCover(isPresented: $appVM.showResearch) {
            ResearchCenterView()
        }
        .fullScreenCover(isPresented: $appVM.showVirtualLibrary) {
            VirtualLibraryView()
                .environmentObject(appVM)
        }
        .alert(L.tt("Mola Vakti!", "Break Time!"), isPresented: $appVM.showCoffeeBreak) {
            Button(L.tt("ÇALIŞMAYA DÖN", "BACK TO WORK")) { }
        } message: {
            Text(L.tt("☕\nKahve molasının tadını çıkar!\nBugün çok iyi çalıştın.", "☕\nEnjoy your coffee break!\nYou worked really well today."))
        }
        .alert(L.tt("Günlük Ödül!", "Daily Reward!"), isPresented: $appVM.showDailyReward) {
            Button(L.tt("Topla", "Collect"), role: .destructive) {
                appVM.claimDailyReward()
            }
        } message: {
            Text(appVM.dailyRewardMessage)
        }
        .alert(L.tt("Sistem Güncellemesi", "System Update"), isPresented: $appVM.showUpdateDialog) {
            Button(L.tt("Anladım", "Got it")) {
                appVM.markUpdateSeen()
            }
        } message: {
            Text(updateMessage)
        }
        .overlay(alignment: .top) {
            if !appVM.welcomeBanner.isEmpty {
                Text(appVM.welcomeBanner)
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundColor(.black)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 10)
                    .background(Color.terminalGreen)
                    .cornerRadius(12)
                    .shadow(color: .black.opacity(0.4), radius: 6)
                    .padding(.top, 8)
                    .transition(.move(edge: .top).combined(with: .opacity))
            }
        }
        .animation(.easeInOut(duration: 0.25), value: appVM.welcomeBanner)
    }

    private var updateMessage: String {
        let version = appVM.updateInfo?.versionName ?? ""
        let notes = appVM.updateInfo?.notes ?? ""
        var text = version.isEmpty
            ? L.tt("Yeni sürüm yayında!", "A new version is available!")
            : L.f("Yeni sürüm %@ yayında!", "New version %@ is available!", version)
        if !notes.isEmpty {
            text += "\n\n" + notes
        }
        return text
    }
}

struct AppTabBar: View {
    @Binding var selection: Int
    let taskBadge: Int

    private var items: [(String, String)] {
        [
            ("house.fill", L.tt("Ana Sayfa", "Home")),
            ("checkmark.circle.fill", L.tt("Görevler", "Tasks")),
            ("gamecontroller.fill", L.tt("Oyunlar", "Games")),
            ("calendar", L.tt("Takvim", "Calendar")),
            ("building.2.fill", L.tt("Ofis", "Office")),
            ("drop.fill", L.tt("Su", "Water"))
        ]
    }

    var body: some View {
        HStack(spacing: 0) {
            ForEach(items.indices, id: \.self) { index in
                let isSelected = selection == index
                Button {
                    withAnimation(.spring(response: 0.3, dampingFraction: 0.6)) { selection = index }
                } label: {
                    VStack(spacing: 4) {
                        ZStack(alignment: .topTrailing) {
                            Image(systemName: items[index].0)
                                .font(.system(size: 20))
                                .scaleEffect(isSelected ? 1.2 : 1.0)
                            if index == 1 && taskBadge > 0 {
                                Text("\(taskBadge)")
                                    .font(.system(size: 10, weight: .bold))
                                    .foregroundColor(.white)
                                    .padding(.horizontal, 5)
                                    .padding(.vertical, 1)
                                    .background(Capsule().fill(Color.accentRed))
                                    .offset(x: 12, y: -8)
                            }
                        }
                        .frame(height: 26)
                        Text(items[index].1)
                            .font(.system(size: 10, weight: isSelected ? .bold : .regular))
                            .lineLimit(1)
                    }
                    .foregroundColor(isSelected ? .terminalGreen : .dimText)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 8)
                    .background(
                        RoundedRectangle(cornerRadius: 14)
                            .fill(isSelected ? Color.terminalGreen.opacity(0.12) : .clear)
                            .padding(.horizontal, 4)
                    )
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 6)
        .padding(.top, 6)
        .background(Color.darkBackground.ignoresSafeArea(edges: .bottom))
    }
}
