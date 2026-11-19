# FocusPath — App Store metinleri (Türkçe)

## Dosyalar

| Dosya | Alan | Uzunluk | Sınır |
|---|---|---|---|
| `aciklama-tr.txt` | Açıklama | 1.381 | 4.000 |
| `anahtar-kelimeler-tr.txt` | Anahtar Kelimeler | 90 | 100 |
| `yenilikler-tr.txt` | Yenilikler | 156 | 4.000 |

## "This field contains one or more invalid characters" hatası

Sebep emoji. App Store Connect açıklama alanı emojiyi ve emoji bileşenlerini
reddediyor. Özellikle şunlar sorun çıkarıyor:

- Çok baytlı emoji: 🏢 🏆 ⏱ ✅ 📚 💧 🤖 🥇 ⭐ 🔥
- Görünmez variation selector: `U+FE0F` (⏱️ içindeki görünmez karakter)
- Sıfır genişlikli birleştirici: `U+200D`

`aciklama-tr.txt` bu karakterlerin tamamı temizlenmiş halde. Bölüm başlıkları
emoji yerine düz büyük harf, madde işareti yerine `-` kullanıyor.

Doğrulama:

```bash
python3 - <<'PY'
import unicodedata
s = open('ios/AppStore/metinler/aciklama-tr.txt', encoding='utf-8').read()
print('uzunluk:', len(s))
print('emoji:', any(ord(c) > 0xFFFF for c in s))
print('sorunlu:', [hex(ord(c)) for c in s
                   if ord(c) in (0xFE0F, 0xFE0E, 0x200D, 0x200B)])
PY
```

Beklenen çıktı: `emoji: False`, `sorunlu: []`.

## Not

Emoji kullanmak istersen yalnızca tek kod noktalı, variation selector
içermeyen emojileri dene; yine de en güvenli yol bu dosyadaki emojisiz sürüm.
