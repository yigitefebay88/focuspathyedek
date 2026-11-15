import SwiftUI

struct LanguagePickerMenu: View {
    @EnvironmentObject var lang: LanguageManager

    var body: some View {
        Menu {
            ForEach(LanguageManager.supported, id: \.self) { code in
                Button {
                    lang.code = code
                } label: {
                    if code == lang.code {
                        Label("\(LanguageManager.flags[code] ?? "") \(LanguageManager.names[code] ?? code)", systemImage: "checkmark")
                    } else {
                        Text("\(LanguageManager.flags[code] ?? "") \(LanguageManager.names[code] ?? code)")
                    }
                }
            }
        } label: {
            HStack(spacing: 6) {
                Text(lang.flag)
                Text(lang.displayName)
                    .font(.system(size: 13, weight: .semibold))
                Image(systemName: "chevron.down")
                    .font(.system(size: 10, weight: .bold))
            }
            .foregroundColor(.terminalGreen)
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .background(Capsule().fill(Color.terminalGreen.opacity(0.12)))
            .overlay(Capsule().stroke(Color.terminalGreen.opacity(0.4), lineWidth: 1))
        }
    }
}
