import SwiftUI
import Charts

struct MonotaskingView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    var body: some View {
        ZStack {
            Color.darkBackground.ignoresSafeArea()

            if let task = appVM.monotaskTask {
                VStack(spacing: 32) {
                    Spacer()

                    Text(L.tt("TEK GÖREV MODU", "SINGLE TASK MODE"))
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundColor(.terminalGreen)
                        .tracking(2)

                    VStack(spacing: 8) {
                        Text(task.title)
                            .font(.system(size: 22, weight: .bold))
                            .foregroundColor(.white)
                            .multilineTextAlignment(.center)
                        if !task.notes.isEmpty {
                            Text(task.notes)
                                .font(.system(size: 14))
                                .foregroundColor(.dimText)
                                .multilineTextAlignment(.center)
                        }
                    }
                    .frame(maxWidth: .infinity)
                    .padding(24)
                    .background(Color.surfaceColor)
                    .cornerRadius(12)
                    .overlay(
                        RoundedRectangle(cornerRadius: 12)
                            .strokeBorder(Color.terminalGreen, lineWidth: 2)
                    )

                    Spacer()

                    Button {
                        appVM.toggleTask(task)
                        appVM.monotaskTask = nil
                        dismiss()
                    } label: {
                        HStack(spacing: 8) {
                            Image(systemName: "checkmark")
                            Text(L.tt("GÖREVİ TAMAMLA", "COMPLETE TASK"))
                                .font(.system(size: 16, weight: .bold))
                        }
                        .foregroundColor(.black)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 16)
                        .background(task.isCompleted ? Color.dimText : Color.terminalGreen)
                        .cornerRadius(12)
                    }
                    .disabled(task.isCompleted)

                    Button {
                        appVM.monotaskTask = nil
                        dismiss()
                    } label: {
                        Text(L.tt("ÇIK", "EXIT"))
                            .font(.system(size: 14))
                            .foregroundColor(.dimText)
                            .padding(.vertical, 8)
                    }

                    Spacer().frame(height: 30)
                }
                .padding(32)
            }
        }
    }
}

struct TomorrowPlanningView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var newTaskTitle = ""

    private var targetDate: Date {
        appVM.tomorrowPlanningDate
    }

    private var targetTasks: [TaskItem] {
        let calendar = Calendar.current
        return appVM.tasks.filter { task in
            guard let due = task.dueDate else { return false }
            return calendar.isDate(due, inSameDayAs: targetDate)
        }
    }

    private var dateFormatter: DateFormatter {
        let formatter = DateFormatter()
        formatter.locale = LanguageManager.shared.locale
        formatter.dateFormat = "dd MMMM"
        return formatter
    }

    private var dayFormatter: DateFormatter {
        let formatter = DateFormatter()
        formatter.locale = LanguageManager.shared.locale
        formatter.dateFormat = "EEEE"
        return formatter
    }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(alignment: .leading, spacing: 20) {
                        VStack(alignment: .leading, spacing: 4) {
                            HStack(spacing: 8) {
                                Image(systemName: "calendar")
                                    .font(.system(size: 13))
                                    .foregroundColor(.terminalGreen)
                                Text(L.tt("GÜNLÜK PLAN", "DAILY PLAN"))
                                    .font(.system(size: 12, weight: .black))
                                    .foregroundColor(.terminalGreen)
                                    .tracking(1.5)
                            }
                            Text(dateFormatter.string(from: targetDate).uppercased())
                                .font(.system(size: 22, weight: .heavy))
                                .foregroundColor(.white)
                            Text(dayFormatter.string(from: targetDate).uppercased())
                                .font(.system(size: 12))
                                .foregroundColor(.dimText)
                        }

                        VStack(spacing: 10) {
                            if targetTasks.isEmpty {
                                VStack(spacing: 8) {
                                    Image(systemName: "tray")
                                        .font(.system(size: 32))
                                        .foregroundColor(.gray.opacity(0.3))
                                    Text(L.tt("Henüz bir plan yok.", "No plan yet."))
                                        .font(.system(size: 13))
                                        .foregroundColor(.dimText)
                                }
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 24)
                            } else {
                                ForEach(targetTasks) { task in
                                    HStack(spacing: 12) {
                                        Image(systemName: task.isCompleted ? "checkmark.circle.fill" : "circle")
                                            .font(.system(size: 18))
                                            .foregroundColor(task.isCompleted ? .terminalGreen : .terminalGreen.opacity(0.6))
                                        Text(task.title)
                                            .font(.system(size: 14))
                                            .foregroundColor(task.isCompleted ? .gray : .white)
                                            .strikethrough(task.isCompleted)
                                        Spacer()
                                        Button {
                                            appVM.deleteTask(task)
                                        } label: {
                                            Image(systemName: "trash")
                                                .font(.system(size: 13))
                                                .foregroundColor(.accentRed.opacity(0.5))
                                        }
                                    }
                                    .padding(12)
                                    .background(task.isCompleted ? Color.gray.opacity(0.05) : Color.surfaceColor)
                                    .cornerRadius(12)
                                    .overlay(
                                        RoundedRectangle(cornerRadius: 12)
                                            .strokeBorder(task.isCompleted ? Color.clear : Color.gray.opacity(0.2))
                                    )
                                }
                            }
                        }

                        VStack(alignment: .leading, spacing: 8) {
                            HStack {
                                Text(L.tt("HIZLI EKLE", "QUICK ADD"))
                                    .font(.system(size: 11, weight: .black))
                                    .foregroundColor(.terminalGreen)
                                    .tracking(1)
                                Spacer()
                                Text(L.tt("KOMUT", "COMMAND"))
                                    .font(.system(size: 8))
                                    .foregroundColor(.dimText)
                            }

                            HStack(spacing: 0) {
                                Text(">")
                                    .font(.system(size: 16, weight: .bold))
                                    .foregroundColor(.terminalGreen)
                                    .padding(.leading, 12)
                                TextField(L.tt("Ne yapılması gerekiyor?", "What needs to be done?"), text: $newTaskTitle)
                                    .foregroundColor(.white)
                                    .font(.system(size: 14))
                                    .padding(12)
                                    .autocorrectionDisabled()
                                if !newTaskTitle.isEmpty {
                                    Button {
                                        addTask()
                                    } label: {
                                        Image(systemName: "plus.circle.fill")
                                            .font(.system(size: 26))
                                            .foregroundColor(.terminalGreen)
                                            .padding(.trailing, 8)
                                    }
                                }
                            }
                            .background(Color.surfaceColor)
                            .cornerRadius(14)
                            .overlay(
                                RoundedRectangle(cornerRadius: 14)
                                    .strokeBorder(!newTaskTitle.isEmpty ? Color.terminalGreen : Color.gray.opacity(0.3))
                            )
                        }

                        Button {
                            dismiss()
                        } label: {
                            Text(L.tt("TAMAM", "OK"))
                                .font(.system(size: 16, weight: .black))
                                .foregroundColor(.black)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 16)
                                .background(Color.terminalGreen)
                                .cornerRadius(16)
                                .tracking(1)
                        }

                        Spacer().frame(height: 20)
                    }
                    .padding()
                }
            }
            .navigationTitle("")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button {
                        dismiss()
                    } label: {
                        Image(systemName: "xmark")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(.gray)
                            .padding(8)
                            .background(Color.gray.opacity(0.15))
                            .clipShape(Circle())
                    }
                }
            }
            .onSubmit {
                addTask()
            }
        }
    }

    private func addTask() {
        let trimmed = newTaskTitle.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return }
        appVM.addTask(title: trimmed, category: .genel, priority: 1, dueDate: targetDate)
        newTaskTitle = ""
    }
}

struct TaskSlicerView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 16) {
                    if appVM.isSlicingTask {
                        VStack(spacing: 12) {
                            ProgressView()
                                .tint(.terminalGreen)
                                .scaleEffect(1.2)
                            Text(L.tt("DEHB dostu adımlara bölünüyor...", "Breaking into ADHD-friendly steps..."))
                                .font(.system(size: 11))
                                .foregroundColor(.dimText)
                        }
                        .padding(.top, 40)
                    } else {
                        ScrollView {
                            VStack(spacing: 10) {
                                ForEach(appVM.slicedSteps, id: \.self) { step in
                                    HStack(spacing: 10) {
                                        Image(systemName: "arrow.turn.down.right")
                                            .font(.system(size: 13))
                                            .foregroundColor(.dimText)
                                        Text(step)
                                            .font(.system(size: 13))
                                            .foregroundColor(.white)
                                            .frame(maxWidth: .infinity, alignment: .leading)
                                    }
                                    .padding(12)
                                    .background(Color.surfaceColor)
                                    .cornerRadius(10)
                                }
                            }
                            .padding()
                        }
                    }

                    Spacer()

                    Button {
                        dismiss()
                    } label: {
                        Text(L.tt("OK", "OK"))
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(.terminalGreen)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 14)
                            .background(Color.terminalGreen.opacity(0.1))
                            .cornerRadius(12)
                    }
                    .padding(.horizontal, 24)
                    .padding(.bottom, 20)
                }
            }
            .navigationTitle(L.tt("AI Görev Parçalayıcı", "AI Task Slicer"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.tt("Kapat", "Close")) { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
        }
    }
}

struct WeeklyDayData: Identifiable {
    let id = UUID()
    let date: Date
    let label: String
    let minutes: Int
    let tasks: Int
}

struct WeeklyAnalyticsView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss

    private var weeklyData: [WeeklyDayData] {
        let calendar = Calendar.current
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        let dayFormatter = DateFormatter()
        dayFormatter.locale = LanguageManager.shared.locale
        dayFormatter.dateFormat = "E"

        return (-6...0).compactMap { offset in
            guard let day = calendar.date(byAdding: .day, value: offset, to: Date()) else { return nil }
            let entry = appVM.focusHistory.first { $0.date == formatter.string(from: day) }
            return WeeklyDayData(
                date: day,
                label: dayFormatter.string(from: day).uppercased(),
                minutes: entry?.totalFocusMinutes ?? 0,
                tasks: entry?.tasksCompleted ?? 0
            )
        }
    }

    private var totalMinutes: Int {
        weeklyData.reduce(0) { $0 + $1.minutes }
    }

    private var totalTasks: Int {
        weeklyData.reduce(0) { $0 + $1.tasks }
    }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 16) {
                        if appVM.focusHistory.isEmpty {
                            VStack(spacing: 10) {
                                Image(systemName: "chart.bar")
                                    .font(.system(size: 36))
                                    .foregroundColor(.dimText)
                                Text(L.tt("Bu hafta için henüz veri yok. Odaklanmaya başla!", "No data for this week yet. Start focusing!"))
                                    .font(.system(size: 14))
                                    .foregroundColor(.dimText)
                                    .multilineTextAlignment(.center)
                            }
                            .padding(.top, 80)
                        } else {
                            HStack(spacing: 10) {
                                statCard(value: "\(totalMinutes)m", label: L.tt("Odak", "Focus"))
                                statCard(value: "\(totalTasks)", label: L.tt("Görev", "Tasks"))
                            }

                            chartCard

                            Text(L.tt("💡 Tavsiye: Odaklanma alışkanlığı için süreklilik en önemli kuraldır.", "💡 Tip: Consistency is the most important rule for a focusing habit."))
                                .font(.system(size: 11, weight: .medium))
                                .italic()
                                .foregroundColor(.terminalGreen.opacity(0.7))
                                .multilineTextAlignment(.center)
                                .padding(.horizontal, 8)
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle(L.tt("HAFTALIK KARNE", "WEEKLY REPORT"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L.tt("ANLADIM", "GOT IT")) { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
        }
    }

    private var chartCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L.tt("7 Günlük Odak (dk)", "7-Day Focus (min)"))
                .font(.system(size: 12, weight: .semibold))
                .foregroundColor(.terminalGreen)

            Chart(weeklyData) { day in
                BarMark(
                    x: .value(L.tt("Gün", "Day"), day.label),
                    y: .value(L.tt("Dakika", "Minutes"), day.minutes)
                )
                .foregroundStyle(
                    LinearGradient(
                        colors: [.terminalGreen, .terminalGreen.opacity(0.3)],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )
                .cornerRadius(4)
            }
            .chartYAxis {
                AxisMarks(position: .leading)
            }
            .frame(height: 180)
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private func statCard(value: String, label: String) -> some View {
        VStack(spacing: 4) {
            Text(value)
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(.white)
            Text(label)
                .font(.system(size: 11))
                .foregroundColor(.dimText)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 14)
        .background(Color.surfaceColor)
        .cornerRadius(12)
    }
}
