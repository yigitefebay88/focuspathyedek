import SwiftUI

/// Profil fotoğrafını gösterir. Hem uzak URL hem de Firestore'da saklanan
/// base64 ("data:image/jpeg;base64,...") biçimini destekler.
struct ProfileAvatarView: View {
    let photo: String?
    let initial: String
    var size: CGFloat = 30
    var initialFontSize: CGFloat = 14
    var initialColor: Color = .terminalGreen
    var initialBackground: Color = Color.terminalGreen.opacity(0.2)

    var body: some View {
        content
            .frame(width: size, height: size)
            .clipShape(Circle())
    }

    @ViewBuilder
    private var content: some View {
        if let image = Self.decode(photo) {
            Image(uiImage: image)
                .resizable()
                .scaledToFill()
        } else if let url = Self.remoteURL(photo) {
            AsyncImage(url: url) { phase in
                if let image = phase.image {
                    image.resizable().scaledToFill()
                } else {
                    placeholder
                }
            }
        } else {
            placeholder
        }
    }

    private var placeholder: some View {
        ZStack {
            Circle().fill(initialBackground)
            Text(String(initial.prefix(1)).uppercased())
                .font(.system(size: initialFontSize, weight: .bold))
                .foregroundColor(initialColor)
        }
    }

    /// Firestore'da base64 olarak saklanan fotoğrafı çözer.
    static func decode(_ photo: String?) -> UIImage? {
        guard let photo, photo.hasPrefix("data:image"),
              let comma = photo.firstIndex(of: ",") else { return nil }
        let base64 = String(photo[photo.index(after: comma)...])
        guard let data = Data(base64Encoded: base64) else { return nil }
        return UIImage(data: data)
    }

    /// Base64 olmayan, gerçek bir uzak adresi döndürür.
    static func remoteURL(_ photo: String?) -> URL? {
        guard let photo, !photo.isEmpty, !photo.hasPrefix("data:") else { return nil }
        return URL(string: photo)
    }
}
