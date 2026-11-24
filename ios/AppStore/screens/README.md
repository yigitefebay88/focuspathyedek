# FocusPath — App Store ekran görüntüleri

## Hazır dosyalar

### iPhone 6.9" (1320 × 2868)

| Dosya | Ekran |
|---|---|
| `AppStore-6.9-01-home.png` | Ana Sayfa — XP, jeton, seri, liderlik tablosu |
| `AppStore-6.9-02-tasks.png` | Görevler — görev listesi |
| `AppStore-6.9-03-games.png` | Oyunlar — mini oyun kataloğu |
| `AppStore-6.9-04-timer.png` | Takvim ve Zamanlayıcı |
| `AppStore-6.9-05-office.png` | Sanal Ofis |
| `AppStore-6.9-06-water.png` | Su Hatırlatıcı |

### iPhone 6.5" (1242 × 2688)

Aynı altı ekran, `AppStore-6.5-*.png` adıyla.

### iPad 13" (2064 × 2752)

| Dosya | Ekran |
|---|---|
| `AppStore-13-iPad-01-home.png` | Ana Sayfa |
| `AppStore-13-iPad-02-tasks.png` | Görevler |
| `AppStore-13-iPad-03-games.png` | Oyunlar |
| `AppStore-13-iPad-04-timer.png` | Takvim ve Zamanlayıcı |
| `AppStore-13-iPad-05-office.png` | Sanal Ofis |
| `AppStore-13-iPad-06-water.png` | Su Hatırlatıcı |

## Nasıl üretildi

Ekran görüntüleri gerçek uygulamadan, iOS Simulator'da alındı — mockup değil.

```bash
# 1. Simülatör derlemesi
cd ios
xcodebuild -project FocusPath.xcodeproj -scheme FocusPath \
  -configuration Debug -sdk iphonesimulator \
  -destination 'platform=iOS Simulator,id=482E84EA-F13B-4CC1-95E9-3E3680B983D7' build

# 2. Kur, çalıştır, ekranları gez ve kaydet (device MCP araçları)

# 3. Boyutlandır
python3 ios/AppStore/screens/make_screens.py
```

`make_screens.py` kaynak PNG'leri (`/tmp/fp_shots/`) hedef genişliğe LANCZOS ile
ölçekleyip, eksik yüksekliği uygulamanın zemin rengiyle (`#07120E`) doldurur.

iPad görüntüsü simülatörden doğrudan 2064 × 2752 olarak geldiği için yeniden
boyutlandırma gerekmedi.

## App Store kuralları

- Alfa kanalı yok (RGB).
- 6.9" ve 6.5" iPhone ile 13" iPad boyutları Apple'ın istediği piksel ölçülerinde.
- Görseller uygulamanın gerçek arayüzünü gösteriyor; hiçbiri tek bir oyun ekranına indirgenmiş değil.
- Durum çubuğu tam pil ve saat gösteriyor; kişisel veri yok.
