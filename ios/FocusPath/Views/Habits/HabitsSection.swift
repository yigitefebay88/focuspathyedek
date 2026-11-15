import SwiftUI

struct HabitsSection: View {
    @EnvironmentObject var appVM: AppViewModel
    @State private var showAddHabit = false

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Text(L.tt("🔥 ALIŞKANLIK ZİNCİRİ", "🔥 HABIT CHAIN"))
                    .font(.system(size: 12, weight: .black))
                    .foregroundColor(.accentRed)
                    .padding(.leading, 4)
                Spacer()
                Button {
                    showAddHabit = true
                } label: {
                    Image(systemName: "plus.circle.fill")
                        .font(.system(size: 20))
                        .foregroundColor(.accentRed)
                }
            }

            if appVM.habits.isEmpty {
                Text(L.tt("Zinciri kırma! İlk alışkanlığını ekle.", "Don't break the chain! Add your first habit."))
                    .font(.system(size: 13))
                    .foregroundColor(.dimText)
                    .frame(maxWidth: .infinity)
                    .padding(16)
                    .background(Color.cardBackground)
                    .cornerRadius(12)
                    .overlay(
                        RoundedRectangle(cornerRadius: 12)
                            .strokeBorder(Color.gray.opacity(0.15))
                    )
            } else {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 12) {
                        ForEach(appVM.habits) { habit in
                            HabitCard(habit: habit)
                        }
                    }
                    .padding(.vertical, 8)
                }
            }
        }
        .sheet(isPresented: $showAddHabit) {
            AddHabitView()
        }
    }
}

struct HabitCard: View {
    @EnvironmentObject var appVM: AppViewModel
    let habit: Habit

    private var isDoneToday: Bool {
        habit.lastCompletedDate == FocusHistory.todayDateString()
    }

    var body: some View {
        Button {
            appVM.toggleHabit(habit)
        } label: {
            VStack(spacing: 8) {
                ZStack {
                    Circle()
                        .stroke(
                            isDoneToday ? Color.terminalGreen : Color.gray.opacity(0.15),
                            lineWidth: 2
                        )
                        .frame(width: 40, height: 40)
                    Image(systemName: isDoneToday ? "checkmark.circle.fill" : "circle")
                        .font(.system(size: 24))
                        .foregroundColor(isDoneToday ? .terminalGreen : .gray)
                }
                Text(habit.title)
                    .font(.system(size: 12, weight: .bold))
                    .foregroundColor(.white)
                    .lineLimit(1)
                Text("\(habit.streak) 🔥")
                    .font(.system(size: 10, weight: .black))
                    .foregroundColor(.accentRed)
            }
            .frame(width: 120)
            .padding(12)
            .background(isDoneToday ? Color.terminalGreen.opacity(0.15) : Color.black.opacity(0.4))
            .cornerRadius(12)
            .overlay(
                RoundedRectangle(cornerRadius: 12)
                    .strokeBorder(isDoneToday ? Color.terminalGreen.opacity(0.5) : Color.gray.opacity(0.2))
            )
        }
        .buttonStyle(.plain)
        .contextMenu {
            Button(L.tt("Sil", "Delete"), role: .destructive) {
                appVM.deleteHabit(habit)
            }
        }
    }
}

struct AddHabitView: View {
    @EnvironmentObject var appVM: AppViewModel
    @Environment(\.dismiss) var dismiss
    @State private var name = ""

    var body: some View {
        NavigationStack {
            ZStack {
                Color.darkBackground.ignoresSafeArea()

                VStack(spacing: 16) {
                    TextField(L.tt("örn. Kitap Oku", "e.g. Read a Book"), text: $name)
                        .textInputStyle()

                    Button {
                        let trimmed = name.trimmingCharacters(in: .whitespacesAndNewlines)
                        guard !trimmed.isEmpty else { return }
                        appVM.addHabit(title: trimmed)
                        dismiss()
                    } label: {
                        Text(L.tt("Ekle", "Add"))
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(.black)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 14)
                            .background(Color.terminalGreen)
                            .cornerRadius(12)
                    }

                    Spacer()
                }
                .padding()
            }
            .navigationTitle(L.tt("Alışkanlık Ekle", "Add Habit"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(L.tt("İptal", "Cancel")) { dismiss() }
                        .foregroundColor(.terminalGreen)
                }
            }
        }
    }
}
