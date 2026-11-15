import SwiftUI

struct MonthCalendarView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var displayedMonth = Date()
    @State private var selectedDate = Date()

    private var calendar: Calendar {
        var cal = Calendar(identifier: .gregorian)
        cal.firstWeekday = 2
        cal.locale = LanguageManager.shared.locale
        return cal
    }

    private var monthFormatter: DateFormatter {
        let formatter = DateFormatter()
        formatter.locale = LanguageManager.shared.locale
        formatter.dateFormat = "MMMM yyyy"
        return formatter
    }

    private var dayFormatter: DateFormatter {
        let formatter = DateFormatter()
        formatter.locale = LanguageManager.shared.locale
        formatter.dateFormat = "EEE"
        return formatter
    }

    private var weekdayLabels: [String] {
        [
            L.tt("PZT", "MON"), L.tt("SAL", "TUE"), L.tt("ÇAR", "WED"), L.tt("PER", "THU"),
            L.tt("CUM", "FRI"), L.tt("CMT", "SAT"), L.tt("PAZ", "SUN")
        ]
    }

    private var currentMonthStart: Date {
        calendar.date(from: calendar.dateComponents([.year, .month], from: displayedMonth)) ?? displayedMonth
    }

    private var daysInMonth: Int {
        calendar.range(of: .day, in: .month, for: currentMonthStart)?.count ?? 30
    }

    private var leadingEmptyCells: Int {
        let weekday = calendar.component(.weekday, from: currentMonthStart)
        return (weekday - calendar.firstWeekday + 7) % 7
    }

    private var monthDays: [Date] {
        (0..<daysInMonth).compactMap { day in
            calendar.date(byAdding: .day, value: day, to: currentMonthStart)
        }
    }

    private var tasksForSelectedDay: [TaskItem] {
        appVM.tasks.filter { task in
            guard let due = task.dueDate else { return false }
            return calendar.isDate(due, inSameDayAs: selectedDate)
        }
    }

    private var taskDates: Set<String> {
        Set(appVM.tasks.compactMap { task in
            guard let due = task.dueDate else { return nil }
            return key(for: due)
        })
    }

    var body: some View {
        VStack(spacing: 12) {
            header
            weekdayRow
            dayGrid
            selectedDayTasks
        }
        .padding()
        .background(Color.surfaceColor)
        .cornerRadius(14)
    }

    private var header: some View {
        HStack {
            Button {
                displayedMonth = calendar.date(byAdding: .month, value: -1, to: currentMonthStart) ?? displayedMonth
            } label: {
                Image(systemName: "chevron.left")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(.terminalGreen)
                    .frame(width: 32, height: 32)
                    .background(Color.terminalGreen.opacity(0.1))
                    .cornerRadius(8)
            }

            Spacer()

            Text(monthFormatter.string(from: currentMonthStart).uppercased())
                .font(.system(size: 15, weight: .bold))
                .foregroundColor(.terminalGreen)

            Spacer()

            Button {
                displayedMonth = calendar.date(byAdding: .month, value: 1, to: currentMonthStart) ?? displayedMonth
            } label: {
                Image(systemName: "chevron.right")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(.terminalGreen)
                    .frame(width: 32, height: 32)
                    .background(Color.terminalGreen.opacity(0.1))
                    .cornerRadius(8)
            }
        }
    }

    private var weekdayRow: some View {
        HStack {
            ForEach(weekdayLabels, id: \.self) { day in
                Text(day)
                    .font(.system(size: 10, weight: .bold))
                    .foregroundColor(.dimText)
                    .frame(maxWidth: .infinity)
            }
        }
    }

    private var dayGrid: some View {
        LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 4), count: 7), spacing: 4) {
            ForEach(0..<leadingEmptyCells, id: \.self) { _ in
                Color.clear
                    .frame(height: 38)
            }

            ForEach(monthDays, id: \.self) { day in
                dayCell(day)
            }
        }
    }

    private func dayCell(_ day: Date) -> some View {
        let isToday = calendar.isDateInToday(day)
        let isSelected = calendar.isDate(day, inSameDayAs: selectedDate)
        let hasTasks = taskDates.contains(key(for: day))

        return Button {
            withAnimation(.easeInOut(duration: 0.15)) {
                selectedDate = day
            }
        } label: {
            VStack(spacing: 3) {
                Text("\(calendar.component(.day, from: day))")
                    .font(.system(size: 14, weight: isSelected || isToday ? .bold : .regular))
                    .foregroundColor(isSelected ? .black : (isToday ? .terminalGreen : .white))
                    .frame(width: 30, height: 30)
                    .background(isSelected ? Color.terminalGreen : Color.clear)
                    .clipShape(Circle())
                    .overlay(
                        Circle()
                            .strokeBorder(isToday ? Color.terminalGreen : Color.clear, lineWidth: 1.5)
                    )
                Circle()
                    .fill(hasTasks ? Color.accentYellow : Color.clear)
                    .frame(width: 4, height: 4)
            }
            .frame(height: 38)
            .frame(maxWidth: .infinity)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }

    private func key(for date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: date)
    }

    private var selectedDayTasks: some View {
        VStack(spacing: 8) {
            HStack {
                Text(dayFormatter.string(from: selectedDate).uppercased())
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundColor(.terminalGreen)
                Spacer()
                Button {
                    appVM.openTomorrowPlanning(for: selectedDate)
                } label: {
                    HStack(spacing: 4) {
                        Image(systemName: "calendar.badge.plus")
                        Text(L.tt("Yarını Planla", "Plan Tomorrow"))
                    }
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundColor(.black)
                    .padding(.horizontal, 10)
                    .padding(.vertical, 6)
                    .background(Color.terminalGreen)
                    .cornerRadius(8)
                }
            }

            if tasksForSelectedDay.isEmpty {
                Text(L.tt("Bu gün için görev yok.", "No tasks for this day."))
                    .font(.system(size: 12))
                    .foregroundColor(.dimText)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 10)
                    .background(Color.cardBackground)
                    .cornerRadius(8)
            } else {
                ForEach(tasksForSelectedDay) { task in
                    HStack(spacing: 10) {
                        Button {
                            appVM.toggleTask(task)
                        } label: {
                            Image(systemName: task.isCompleted ? "checkmark.circle.fill" : "circle")
                                .font(.system(size: 18))
                                .foregroundColor(task.isCompleted ? .terminalGreen : .dimText)
                        }
                        Text(task.title)
                            .font(.system(size: 13))
                            .foregroundColor(task.isCompleted ? .dimText : .white)
                            .strikethrough(task.isCompleted)
                        Spacer()
                        Image(systemName: task.taskCategory.icon)
                            .font(.system(size: 11))
                            .foregroundColor(AppTheme.categoryColor(task.taskCategory))
                    }
                    .padding(10)
                    .background(Color.cardBackground)
                    .cornerRadius(8)
                }
            }
        }
        .padding(.top, 4)
    }
}
