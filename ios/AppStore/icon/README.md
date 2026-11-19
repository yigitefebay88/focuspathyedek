# FocusPath — iOS görselleri

## 1) Uygulama ikonu

`AppIcon-1024.png` — App Store Connect'te **uygulama ikonu** alanına ve Xcode
asset catalog'a giden tek dosya.

| Kontrol | Değer | App Store kuralı |
|---|---|---|
| Boyut | 1024 × 1024 px | 1024 × 1024 zorunlu |
| Renk uzayı | RGB | RGB / sRGB |
| Alfa kanalı | Yok (3 kanal, 8 bit) | Alfa kanalı olamaz |
| Köşe yuvarlatma | Dosyada yok, köşeler lacivert dolgu | Apple kendi maskesini uygular |
| Dosya boyutu | ~1,2 MB | Sınırın çok altında |

Aynı dosya: `ios/FocusPath/Assets.xcassets/AppIcon.appiconset/AppIcon-1024.png`

## 2) Başlık (header) görseli

App Store Connect > **Başlık** sekmesindeki sürükle-bırak alanı ikon değil,
**yatay bir kapak görseli** ister. Desteklenen iki boyut:

- `AppStore-Header-5244x2950.png` — 5244 × 2950 px (16:9)
- `AppStore-Header-3840x1646.png` — 3840 × 1646 px (2.33:1)

İkisi de RGB, alfa kanalı yok. Yeniden üretmek için:

```bash
python3 ios/AppStore/icon/make_header.py
```

## 3) "Dosya boyutları geçersiz" hatası

Sebep dosya değil, **yanlış alan**. 1024 × 1024 ikon, Başlık sekmesindeki
5244 × 2950 / 3840 × 1646 isteyen alana bırakılınca App Store Connect
`AppIcon-1024.png — Dosya boyutları geçersiz` diyor.

Doğru yerleşim:

| Görsel | Nereye |
|---|---|
| `AppIcon-1024.png` | Uygulama ikonu alanı (sol kenar çubuğu / App Store sekmesi) |
| `AppStore-Header-5244x2950.png` | Başlık sekmesindeki sürükle-bırak alanı |

## 4) Neden ikon değiştirildi

Eski `AppIcon-1024.png` dosyasında yuvarlatılmış çerçevenin dışı **beyazdı**.
Apple maskesi köşeleri kestiğinde beyaz şeritler görünüyordu. Yeni dosyada bu
alanlar ikonun lacivert zeminine (`#0B1C2F`) boyandı.

## 5) Alternatif ikonlar

`alternatif/` klasöründekiler yayına hazır ama varsayılan değil:

- `AppIcon-1024-fullbleed.png` — çerçeve kırpılmış, devre deseni kenara kadar gidiyor.
- `AppIcon-1024-soft.png` — çerçeve kırpılmış, köşeler bulanık zeminle doldurulmuş.

## 6) Doğrulama

```bash
xcrun actool --compile /tmp/iconout --platform iphoneos \
  --minimum-deployment-target 15.0 --app-icon AppIcon \
  --output-partial-info-plist /tmp/partial.plist \
  ios/FocusPath/Assets.xcassets
```

Uyarısız derleniyor; 120 px ve 152 px çıktıları da üretiliyor.
