# FocusPath — App Store ekran görüntüleri

## Hazır dosyalar

| Dosya | Boyut | Ekran | Mod |
|---|---|---|---|
| `AppStore-6.9-1320x2868.png` | 1320 × 2868 | 6.9" (iPhone 17 Pro Max) | RGB, alfa yok |
| `AppStore-6.5-1242x2688.png` | 1242 × 2688 | 6.5" (iPhone 11 Pro Max) | RGB, alfa yok |

İkisi de Top Bulmacası oyun ekranını gösteriyor.

## Nasıl üretildi

Kaynak: `.abacusai/temp/Ekran Resmi 2026-11-18 21.59.56.png` (630 × 1328, alfa kanallı).

```bash
python3 ios/AppStore/screens/make_balls_shot.py
```

Script üç iş yapıyor:

1. **Alt kenar kırpma** — kaynağın son 16 px'i simülatör penceresinin yuvarlatılmış
   kenarı, atılıyor.
2. **Köşe temizliği** — y ≈ 1200'in altında kalan siyah/gri köşe pikselleri ekranın
   kendi zemin rengine (`#07120E`) boyanıyor. Böylece büyütmede siyah şerit kalmıyor.
3. **Ölçekleme + dolgu** — hedef genişliğe LANCZOS ile büyütülüp, eksik yükseklik
   aynı zemin rengiyle dolduruluyor. Dikiş yeri görünmüyor (doğrulandı: seam
   altında zemin dışı koyu piksel sayısı 0).

## App Store kuralları

- 6.9" için 1320 × 2868 veya 1290 × 2796 kabul edilir.
- 6.5" için 1242 × 2688 veya 1284 × 2778 kabul edilir.
- Alfa kanalı olamaz — dosyalar 3 kanal RGB.
- En az 1, en fazla 10 ekran görüntüsü.

## Not

Kaynak 630 px genişliğinde olduğu için 1320 px'e büyütmede yazılar bir miktar
yumuşuyor. Daha keskin bir görsel gerekirse simülatörden doğal çözünürlükte
(1206 × 2622) ekran görüntüsü alınıp aynı script ile ölçeklenebilir.
