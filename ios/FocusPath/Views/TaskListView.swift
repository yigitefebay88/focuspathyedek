import SwiftUI
import SwiftData

struct TaskListView: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var showAddTask = false
    @State private var searchText = ""
    @State private var selectedCategory: TaskCategory? = nil
    @State private var showCompleted = false
    @State private var editingTask: TaskItem? = nil

    var filteredTasks: [TaskItem] {
        var result = appVM.tasks
        if !searchText.isEmpty {
            result = result.filter { $0.title.localizedCaseInsensitiveContains(searchText) }
        }
        if let cat = selectedCategory {
            result = result.filter { $0.category == cat.rawValue }
        }
        if !showCompleted {
            result = result.filter { !$0.isCompleted }
        }
        return result.sorted { $0.priority > $1.priority }
    }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 0) {
                    searchBar
                    categoryFilter
                    taskList
                }
            }
            .navigationTitle("")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    if !appVM.pendingTasks.isEmpty {
                        Button { appVM.showDecisionSpinner = true } label: {
                            Image(systemName: "dice.fill")
                                .font(.system(size: 20))
                                .foregroundColor(.accentYellow)
                        }
                    }
                }
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button { showAddTask = true } label: {
                        Image(systemName: "plus.circle.fill")
                            .font(.system(size: 22))
                    }
                }
            }
            .sheet(isPresented: $showAddTask) {
                EditTaskView(task: nil)
            }
            .sheet(item: $editingTask) { task in
                EditTaskView(task: task)
            }
        }
    }

    private var searchBar: some View {
        HStack {
            Image(systemName: "magnifyingglass")
                .foregroundColor(.dimText)
            TextField(L.tt("Görev ara...", "Search tasks..."), text: $searchText)
                .foregroundColor(.white)
        }
        .padding(12)
        .background(Color.surfaceColor)
        .cornerRadius(12)
        .padding(.horizontal)
        .padding(.top, 8)
    }

    private var categoryFilter: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                categoryChip(title: L.tt("Tümü", "All"), category: nil)
                ForEach(TaskCategory.allCases, id: \.self) { cat in
                    categoryChip(title: taskCategoryDisplayName(cat), category: cat)
                }
                Toggle(L.tt("Tamamlanan", "Completed"), isOn: $showCompleted)
                    .tint(.terminalGreen)
                    .font(.system(size: 13))
                    .foregroundColor(.white)
                    .padding(.horizontal, 10)
                    .padding(.vertical, 6)
                    .background(Color.surfaceColor)
                    .cornerRadius(20)
            }
            .padding(.horizontal)
            .padding(.vertical, 8)
        }
    }

    private func categoryChip(title: String, category: TaskCategory?) -> some View {
        Button {
            withAnimation { selectedCategory = category }
        } label: {
            Text(title)
                .font(.system(size: 13, weight: .medium))
                .foregroundColor(selectedCategory == category ? .black : .white)
                .padding(.horizontal, 14)
                .padding(.vertical, 8)
                .background(selectedCategory == category ? Color.terminalGreen : Color.surfaceColor)
                .cornerRadius(20)
        }
    }

    private var taskList: some View {
        ScrollView {
            LazyVStack(spacing: 8) {
                HabitsSection()
                    .padding(.bottom, 8)

                if filteredTasks.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "checkmark.circle")
                            .font(.system(size: 48))
                            .foregroundColor(.terminalGreen.opacity(0.3))
                        Text(L.tt("Görev yok", "No tasks"))
                            .font(.system(size: 16))
                            .foregroundColor(.dimText)
                        Text(L.tt("Yeni görev eklemek için + butonuna dokun", "Tap the + button to add a new task"))
                            .font(.system(size: 13))
                            .foregroundColor(.dimText)
                    }
                    .padding(.top, 60)
                } else {
                    ForEach(filteredTasks) { task in
                        TaskRowView(task: task)
                            .onTapGesture { editingTask = task }
                            .contextMenu {
                                Button(L.tt("Düzenle", "Edit")) { editingTask = task }
                                Button(L.tt("Tek Görev Modu", "Single Task Mode")) {
                                    appVM.startMonotasking(task)
                                }
                                Button(L.tt("AI ile Böl", "Split with AI")) {
                                    appVM.sliceTaskWithAIShowing(task)
                                }
                                Button(L.tt("Sil", "Delete"), role: .destructive) {
                                    appVM.deleteTask(task)
                                }
                            }
                    }
                }
            }
            .padding()
            .padding(.bottom, 20)
        }
    }
}

struct TaskRowView: View {
    @EnvironmentObject var appVM: AppViewModel
    let task: TaskItem

    var body: some View {
        HStack(spacing: 12) {
            Button {
                appVM.toggleTask(task)
            } label: {
                Image(systemName: task.isCompleted ? "checkmark.circle.fill" : "circle")
                    .font(.system(size: 22))
                    .foregroundColor(task.isCompleted ? .terminalGreen : .dimText)
            }

            VStack(alignment: .leading, spacing: 4) {
                Text(task.title)
                    .font(.system(size: 15, weight: .medium))
                    .foregroundColor(task.isCompleted ? .dimText : .white)
                    .strikethrough(task.isCompleted)
                HStack(spacing: 8) {
                    Label(taskCategoryDisplayName(task.taskCategory), systemImage: task.taskCategory.icon)
                        .font(.system(size: 11))
                        .foregroundColor(AppTheme.categoryColor(task.taskCategory))

                    if task.dueDate != nil {
                        Label(task.formattedDueDate, systemImage: "clock")
                            .font(.system(size: 11))
                            .foregroundColor(task.isOverdue ? .accentRed : .dimText)
                    }

                    if task.rewardCoins > 0 {
                        Label("\(task.rewardCoins)", systemImage: "dollarsign.circle.fill")
                            .font(.system(size: 11))
                            .foregroundColor(.accentYellow)
                    }
                }
            }

            Spacer()

            ForEach(0..<task.priority, id: \.self) { _ in
                Image(systemName: "flag.fill")
                    .font(.system(size: 10))
                    .foregroundColor(AppTheme.priorityColor(task.priority))
            }
        }
        .padding(14)
        .background(Color.surfaceColor)
        .cornerRadius(12)
    }
}

struct EditTaskView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @Environment(\.modelContext) var modelContext

    let task: TaskItem?

    @State private var title = ""
    @State private var notes = ""
    @State private var category: TaskCategory = .genel
    @State private var priority = 0
    @State private var hasDueDate = false
    @State private var dueDate = Date()
    @State private var estimatedMinutes = 25
    @State private var rewardCoins = 5

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                ScrollView {
                    VStack(spacing: 16) {
                        VStack(alignment: .leading, spacing: 8) {
                            Text(L.tt("Görev Başlığı", "Task Title"))
                                .font(.system(size: 14, weight: .medium))
                                .foregroundColor(.dimText)
                            TextField(L.tt("Görev başlığı...", "Task title..."), text: $title)
                                .textInputStyle()
                        }

                        VStack(alignment: .leading, spacing: 8) {
                            Text(L.tt("Notlar", "Notes"))
                                .font(.system(size: 14, weight: .medium))
                                .foregroundColor(.dimText)
                            TextField(L.tt("Notlar (opsiyonel)...", "Notes (optional)..."), text: $notes, axis: .vertical)
                                .textInputStyle()
                                .lineLimit(3...6)
                        }

                        VStack(alignment: .leading, spacing: 8) {
                            Text(L.tt("Kategori", "Category"))
                                .font(.system(size: 14, weight: .medium))
                                .foregroundColor(.dimText)
                            ScrollView(.horizontal, showsIndicators: false) {
                                HStack(spacing: 8) {
                                    ForEach(TaskCategory.allCases, id: \.self) { cat in
                                        Button {
                                            category = cat
                                        } label: {
                                            HStack(spacing: 6) {
                                                Image(systemName: cat.icon)
                                                Text(taskCategoryDisplayName(cat))
                                            }
                                            .font(.system(size: 13, weight: .medium))
                                            .foregroundColor(category == cat ? .black : .white)
                                            .padding(.horizontal, 14)
                                            .padding(.vertical, 8)
                                            .background(category == cat ? AppTheme.categoryColor(cat) : Color.surfaceColor)
                                            .cornerRadius(20)
                                        }
                                    }
                                }
                            }
                        }

                        VStack(alignment: .leading, spacing: 8) {
                            Text(L.tt("Öncelik", "Priority"))
                                .font(.system(size: 14, weight: .medium))
                                .foregroundColor(.dimText)
                            HStack(spacing: 8) {
                                ForEach(0..<3, id: \.self) { level in
                                    Button {
                                        priority = level
                                    } label: {
                                        HStack(spacing: 4) {
                                            ForEach(0...level, id: \.self) { _ in
                                                Image(systemName: "flag.fill")
                                            }
                                        }
                                        .font(.system(size: 14))
                                        .foregroundColor(priority == level ? AppTheme.priorityColor(level) : .dimText)
                                        .padding(.horizontal, 16)
                                        .padding(.vertical, 10)
                                        .background(priority == level ? Color.surfaceColor : Color.surfaceColor.opacity(0.5))
                                        .cornerRadius(12)
                                    }
                                }
                            }
                        }

                        Toggle(L.tt("Son Tarih Belirle", "Set Due Date"), isOn: $hasDueDate)
                            .tint(.terminalGreen)
                            .foregroundColor(.white)

                        if hasDueDate {
                            DatePicker(L.tt("Tarih", "Date"), selection: $dueDate)
                                .tint(.terminalGreen)
                                .foregroundColor(.white)
                        }

                        HStack {
                            VStack(alignment: .leading, spacing: 8) {
                                Text(L.tt("Tahmini Süre (dk)", "Estimated Time (min)"))
                                    .font(.system(size: 14, weight: .medium))
                                    .foregroundColor(.dimText)
                                Stepper(L.f("%d dk", "%d min", estimatedMinutes), value: $estimatedMinutes, in: 5...180, step: 5)
                                    .tint(.terminalGreen)
                                    .foregroundColor(.white)
                            }
                            Spacer()
                            VStack(alignment: .leading, spacing: 8) {
                                Text(L.tt("Jeton Ödülü", "Token Reward"))
                                    .font(.system(size: 14, weight: .medium))
                                    .foregroundColor(.dimText)
                                Stepper("\(rewardCoins)", value: $rewardCoins, in: 0...100, step: 5)
                                    .tint(.terminalGreen)
                                    .foregroundColor(.white)
                            }
                        }

                        Button {
                            saveTask()
                        } label: {
                            Text(task == nil ? L.tt("Görev Ekle", "Add Task") : L.tt("Güncelle", "Update"))
                                .font(.system(size: 17, weight: .bold))
                                .foregroundColor(.black)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 16)
                                .background(Color.terminalGreen)
                                .cornerRadius(14)
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle(task == nil ? L.tt("Yeni Görev", "New Task") : L.tt("Görevi Düzenle", "Edit Task"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(L.tt("İptal", "Cancel")) { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
            .onAppear {
                if let task = task {
                    title = task.title
                    notes = task.notes
                    category = task.taskCategory
                    priority = task.priority
                    hasDueDate = task.dueDate != nil
                    dueDate = task.dueDate ?? Date()
                    estimatedMinutes = task.estimatedMinutes
                    rewardCoins = task.rewardCoins
                }
            }
        }
    }

    private func saveTask() {
        guard !title.trimmingCharacters(in: .whitespaces).isEmpty else { return }

        if let task = task {
            task.title = title
            task.notes = notes
            task.category = category.rawValue
            task.priority = priority
            task.dueDate = hasDueDate ? dueDate : nil
            task.estimatedMinutes = estimatedMinutes
            task.rewardCoins = rewardCoins
            appVM.updateTask(task)
        } else {
            appVM.addTask(
                title: title,
                notes: notes,
                category: category,
                priority: priority,
                dueDate: hasDueDate ? dueDate : nil,
                estimatedMinutes: estimatedMinutes
            )
        }
        dismiss()
    }
}

private func taskCategoryDisplayName(_ category: TaskCategory) -> String {
    switch category {
    case .genel: return L.tt("Genel", "General")
    case .work: return L.tt("İş", "Work")
    case .ders: return L.tt("Ders", "Study")
    case .saglik: return L.tt("Sağlık", "Health")
    }
}
