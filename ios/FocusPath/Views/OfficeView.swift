import SwiftUI

struct OfficeView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var showHireSheet = false
    @State private var showUpgradeSheet = false
    @State private var showLiveFocusSheet = false

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 16) {
                        officeHeader
                        statsRow
                        weeklyAnalyticsEntry
                        workersSection
                        upgradesSection
                        liveFocusCard
                        Spacer().frame(height: 30)
                    }
                    .padding()
                }
            }
            .navigationTitle("")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button { showHireSheet = true } label: {
                        Image(systemName: "person.badge.plus")
                            .font(.system(size: 20))
                    }
                    .foregroundColor(.terminalGreen)
                }
            }
            .sheet(isPresented: $showHireSheet) {
                HireWorkerView()
            }
            .sheet(isPresented: $showUpgradeSheet) {
                UpgradeOfficeView()
            }
        }
    }

    private var officeHeader: some View {
        VStack(spacing: 16) {
            ZStack {
                Circle()
                    .fill(Color.terminalGreen.opacity(0.08))
                    .frame(width: 80, height: 80)
                Image(systemName: "building.2.fill")
                    .font(.system(size: 36))
                    .foregroundColor(.terminalGreen)
            }

            VStack(spacing: 4) {
                Text("Ofis Seviye \(appVM.userProfile.officeLevel)")
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(.white)
                Text("YİME — Yapay Zeka Merkezi")
                    .font(.system(size: 13))
                    .foregroundColor(.terminalGreen)
            }

            VStack(spacing: 6) {
                HStack {
                    Text("İlerleme")
                        .font(.system(size: 12))
                        .foregroundColor(.dimText)
                    Spacer()
                    Text("\(appVM.userProfile.plantGrowthXp) / \(appVM.userProfile.officeLevel * 500) XP")
                        .font(.system(size: 12, weight: .medium))
                        .foregroundColor(.terminalGreen)
                }
                ProgressView(value: officeProgress)
                    .tint(.terminalGreen)
            }
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var officeProgress: Double {
        let target = appVM.userProfile.officeLevel * 500
        return target > 0 ? min(Double(appVM.userProfile.plantGrowthXp) / Double(target), 1.0) : 0
    }

    private var statsRow: some View {
        HStack {
            officeStatBox(icon: "dollarsign.circle.fill", value: "\(appVM.userProfile.coins)", label: "Jeton", color: .terminalGreen)
            officeStatBox(icon: "person.2.fill", value: "\(appVM.hiredWorkers.count)", label: "Çalışan", color: .accentBlue)
            officeStatBox(icon: "bolt.fill", value: "\(totalXPPerHour)/sa", label: "XP Üretim", color: .accentYellow)
        }
    }

    private func officeStatBox(icon: String, value: String, label: String, color: Color) -> some View {
        VStack(spacing: 6) {
            Image(systemName: icon)
                .font(.system(size: 18))
                .foregroundColor(color)
            Text(value)
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(.white)
            Text(label)
                .font(.system(size: 10))
                .foregroundColor(.dimText)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 12)
        .background(Color.surfaceColor)
        .cornerRadius(12)
    }

    private var weeklyAnalyticsEntry: some View {
        Button {
            appVM.showWeeklyAnalytics = true
        } label: {
            HStack(spacing: 12) {
                Image(systemName: "chart.bar.fill")
                    .font(.system(size: 18))
                    .foregroundColor(.terminalGreen)
                    .frame(width: 36)
                VStack(alignment: .leading, spacing: 2) {
                    Text("Haftalık Karne")
                        .font(.system(size: 14, weight: .semibold))
                        .foregroundColor(.white)
                    Text("7 günlük odak raporun")
                        .font(.system(size: 11))
                        .foregroundColor(.dimText)
                }
                Spacer()
                Image(systemName: "chevron.right")
                    .font(.system(size: 13))
                    .foregroundColor(.dimText)
            }
            .padding()
            .background(Color.surfaceColor)
            .cornerRadius(14)
        }
    }

    private var totalXPPerHour: Int {
        appVM.hiredWorkers.reduce(0) { $0 + $1.xpPerHour }
    }

    private var workersSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Çalışanlarım")
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundColor(.white)
                Spacer()
                Button { showHireSheet = true } label: {
                    Text("+ İşe Al")
                        .font(.system(size: 13, weight: .medium))
                        .foregroundColor(.terminalGreen)
                }
            }

            if appVM.hiredWorkers.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "person.fill.questionmark")
                        .font(.system(size: 32))
                        .foregroundColor(.dimText)
                    Text("Henüz çalışan yok")
                        .font(.system(size: 14))
                        .foregroundColor(.dimText)
                    Text("İlk çalışanın işe al ve XP üretmeye başla!")
                        .font(.system(size: 12))
                        .foregroundColor(.dimText)
                        .multilineTextAlignment(.center)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 24)
                .background(Color.cardBackground)
                .cornerRadius(12)
            } else {
                ForEach(appVM.hiredWorkers) { worker in
                    HStack(spacing: 12) {
                        ZStack {
                            Circle()
                                .fill(worker.color.opacity(0.15))
                                .frame(width: 44, height: 44)
                            Image(systemName: worker.icon)
                                .font(.system(size: 18))
                                .foregroundColor(worker.color)
                        }
                        VStack(alignment: .leading, spacing: 2) {
                            Text(worker.name)
                                .font(.system(size: 14, weight: .semibold))
                                .foregroundColor(.white)
                            Text(worker.role)
                                .font(.system(size: 11))
                                .foregroundColor(.dimText)
                        }
                        Spacer()
                        VStack(alignment: .trailing, spacing: 2) {
                            Text("+\(worker.xpPerHour) XP/sa")
                                .font(.system(size: 13, weight: .bold))
                                .foregroundColor(.terminalGreen)
                            Text("Aktif")
                                .font(.system(size: 10))
                                .foregroundColor(.terminalGreen)
                        }
                    }
                    .padding(12)
                    .background(Color.cardBackground)
                    .cornerRadius(12)
                }
            }
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var upgradesSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Ofis Yükseltmeleri")
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundColor(.white)
                Spacer()
                Button { showUpgradeSheet = true } label: {
                    Text("Tümü")
                        .font(.system(size: 13, weight: .medium))
                        .foregroundColor(.terminalGreen)
                }
            }

            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 10) {
                    ForEach(officeUpgrades.prefix(5)) { upgrade in
                        let isOwned = appVM.ownedUpgrades.contains(upgrade.id)
                        VStack(spacing: 8) {
                            ZStack {
                                Circle()
                                    .fill(isOwned ? Color.terminalGreen.opacity(0.15) : Color.surfaceColor)
                                    .frame(width: 44, height: 44)
                                Image(systemName: upgrade.icon)
                                    .font(.system(size: 18))
                                    .foregroundColor(isOwned ? .terminalGreen : .dimText)
                            }
                            Text(upgrade.name)
                                .font(.system(size: 11, weight: .medium))
                                .foregroundColor(.white)
                                .lineLimit(1)
                            if isOwned {
                                Text("Sahip")
                                    .font(.system(size: 9))
                                    .foregroundColor(.terminalGreen)
                            } else {
                                Text("\(upgrade.cost)")
                                    .font(.system(size: 11, weight: .bold))
                                    .foregroundColor(.accentYellow)
                            }
                        }
                        .frame(width: 90)
                        .padding(.vertical, 10)
                        .background(Color.cardBackground)
                        .cornerRadius(10)
                    }
                }
            }
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var liveFocusCard: some View {
        Button { appVM.showVirtualLibrary = true } label: {
            VStack(alignment: .leading, spacing: 8) {
                HStack {
                    Circle()
                        .fill(Color.terminalGreen)
                        .frame(width: 8, height: 8)
                        .overlay(
                            Circle()
                                .fill(Color.terminalGreen.opacity(0.4))
                                .frame(width: 16, height: 16)
                                .scaleEffect(showLiveFocusSheet ? 1.2 : 1.0)
                                .animation(.easeInOut(duration: 1.5).repeatForever(autoreverses: true), value: showLiveFocusSheet)
                        )
                    Text("Sanal Kütüphane")
                        .font(.system(size: 15, weight: .semibold))
                        .foregroundColor(.white)
                    Spacer()
                    Text("\(appVM.liveFocusUsers.count)")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(.terminalGreen)
                }
                Text("Dünya çapındaki üyelerle odaklan")
                    .font(.system(size: 12))
                    .foregroundColor(.dimText)
            }
            .padding()
            .background(Color.surfaceColor)
            .cornerRadius(14)
        }
        .sheet(isPresented: $showLiveFocusSheet) {
            LiveFocusListView()
        }
    }
}

struct HireWorkerView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 12) {
                        ForEach(WorkerType.allWorkers) { worker in
                            workerCard(worker)
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle("İşe Al")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Kapat") { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
        }
    }

    private func workerCard(_ worker: WorkerType) -> some View {
        let isHired = appVM.hiredWorkers.contains { $0.id == worker.id }
        let cost = worker.baseCost * (isHired ? 2 : 1)

        return VStack(spacing: 12) {
            HStack(spacing: 14) {
                ZStack {
                    Circle()
                        .fill(worker.color.opacity(0.15))
                        .frame(width: 52, height: 52)
                    Image(systemName: worker.icon)
                        .font(.system(size: 22))
                        .foregroundColor(worker.color)
                }

                VStack(alignment: .leading, spacing: 4) {
                    Text(worker.name)
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(.white)
                    Text(worker.role)
                        .font(.system(size: 12))
                        .foregroundColor(.terminalGreen)
                    Text(worker.description)
                        .font(.system(size: 12))
                        .foregroundColor(.dimText)
                }

                Spacer()

                VStack(alignment: .trailing, spacing: 4) {
                    Text("+\(worker.xpPerHour) XP/sa")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(.terminalGreen)
                    Text("\(cost) jeton")
                        .font(.system(size: 12))
                        .foregroundColor(.accentYellow)
                }
            }

            Button {
                appVM.hireWorker(worker)
            } label: {
                Text(isHired ? "Yükselt (\(cost) jeton)" : "İşe Al (\(cost) jeton)")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(.black)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 12)
                    .background(appVM.userProfile.coins >= cost ? Color.terminalGreen : Color.dimText)
                    .cornerRadius(10)
            }
            .disabled(appVM.userProfile.coins < cost)
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }
}

struct UpgradeOfficeView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 12) {
                        ForEach(officeUpgrades) { upgrade in
                            upgradeCard(upgrade)
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle("Yükseltmeler")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Kapat") { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
        }
    }

    private func upgradeCard(_ upgrade: OfficeUpgrade) -> some View {
        let isOwned = appVM.ownedUpgrades.contains(upgrade.id)

        return HStack(spacing: 14) {
            ZStack {
                Circle()
                    .fill(isOwned ? Color.terminalGreen.opacity(0.15) : Color.accentYellow.opacity(0.1))
                    .frame(width: 48, height: 48)
                Image(systemName: upgrade.icon)
                    .font(.system(size: 20))
                    .foregroundColor(isOwned ? .terminalGreen : .accentYellow)
            }

            VStack(alignment: .leading, spacing: 4) {
                Text(upgrade.name)
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundColor(.white)
                Text(upgrade.description)
                    .font(.system(size: 12))
                    .foregroundColor(.dimText)
                Text(upgrade.effect)
                    .font(.system(size: 11, weight: .medium))
                    .foregroundColor(.terminalGreen)
            }

            Spacer()

            if isOwned {
                Image(systemName: "checkmark.circle.fill")
                    .font(.system(size: 24))
                    .foregroundColor(.terminalGreen)
            } else {
                Button {
                    appVM.purchaseUpgrade(upgrade)
                } label: {
                    Text("\(upgrade.cost)")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(.black)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 8)
                        .background(appVM.userProfile.coins >= upgrade.cost ? Color.terminalGreen : Color.dimText)
                        .cornerRadius(8)
                }
                .disabled(appVM.userProfile.coins < upgrade.cost)
            }
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }
}

struct LiveFocusListView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 8) {
                        if appVM.liveFocusUsers.isEmpty {
                            VStack(spacing: 12) {
                                Image(systemName: "person.3.sequence.fill")
                                    .font(.system(size: 40))
                                    .foregroundColor(.dimText)
                                Text("Şu an odakta kimse yok")
                                    .font(.system(size: 15))
                                    .foregroundColor(.dimText)
                            }
                            .padding(.top, 60)
                        } else {
                            ForEach(appVM.liveFocusUsers) { user in
                                HStack(spacing: 12) {
                                    ZStack {
                                        Circle()
                                            .fill(Color.terminalGreen.opacity(0.15))
                                            .frame(width: 40, height: 40)
                                        Image(systemName: "person.circle.fill")
                                            .foregroundColor(.terminalGreen)
                                    }
                                    VStack(alignment: .leading, spacing: 2) {
                                        Text(user.email.components(separatedBy: "@").first ?? user.email)
                                            .font(.system(size: 14, weight: .medium))
                                            .foregroundColor(.white)
                                        Text(user.taskTitle.isEmpty ? "Odaklanıyor..." : user.taskTitle)
                                            .font(.system(size: 12))
                                            .foregroundColor(.dimText)
                                    }
                                    Spacer()
                                    Circle()
                                        .fill(Color.terminalGreen)
                                        .frame(width: 8, height: 8)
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
            .navigationTitle("Canlı Odak")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Kapat") { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
        }
    }
}
