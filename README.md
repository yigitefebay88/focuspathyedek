# FocusPath

FocusPath, odaklanmayı oyunlaştıran bir üretkenlik uygulaması. Pomodoro tarzı odak seansları, görev takibi, su hatırlatıcısı ve küçük zihin oyunlarını tek yerde toplar. Yime Games tarafından geliştirilir.

## Özellikler

- **Odak seansları:** Zamanlayıcı, seans boyunca büyüyen "Odak Filizi" ve seans bitince tamamlanan "Odak Ağacı". Seans yarıda bırakılırsa filiz solar.
- **Path Bot:** Seansa eşlik eden robot arkadaş.
- **Görevler ve seri:** Günlük görevler, giriş serisi, altın ve XP ödülleri.
- **Ambiyans sesleri:** Yağmur, şömine ve lofi odak müziği. Alarm sesi ve ses seviyesi ayarlanabilir.
- **Su takibi:** Su içme hatırlatıcısı.
- **Oyunlar:** Satranç, top bulmacası ve SOS gibi kısa molalık oyunlar.
- **Günlük hatırlatma:** Varsayılan 19:00. Uygulamayı açmayanlara gider, 4 günden uzun süre girmeyenlere haftada bire düşer.
- **Diller:** Türkçe, İngilizce, İspanyolca.
- **Reklam ve satın alma:** AdMob reklamları ve Google Play Billing.

## Proje yapısı

| Klasör | İçerik |
|---|---|
| `app/` | Android uygulaması (Kotlin, Jetpack Compose) |
| `ios/` | iOS uygulaması (Swift, Xcode) ve App Store metinleri |
| `web/` | focuspath.com sayfaları: tanıtım, gizlilik politikası, destek |
| `shared/`, `core/`, `backend/` | Ortak ve sunucu modülleri |
| `firestore.rules`, `storage.rules` | Firebase güvenlik kuralları |
| `tools/` | Yardımcı betikler |

Android kodu ağırlıklı olarak `app/src/main/java/com/focuspath/app/` altında: `ui/screens` (ekranlar), `ui/viewmodel` (durum yönetimi), `notification`, `billing`, `data`, `widget`.

## Teknoloji

- Kotlin, Jetpack Compose, Hilt, Room, WorkManager
- Firebase (Analytics, Auth, Firestore)
- Google AdMob, Google Play Billing
- Android: minSdk 24, targetSdk 36, sürüm 1.2.5

## Kurulum (Android)

1. Android Studio'nun güncel sürümünü ve JDK 17 veya üzerini kur.
2. Projeyi aç. Gradle senkronizasyonu kendiliğinden çalışır.
3. `app/google-services.json` dosyasını Firebase konsolundan indirip `app/` klasörüne koy. Bu dosya depoya dahil değildir.
4. Release imzası için `keystore.properties` dosyasına kendi anahtar bilgilerini yaz. Anahtar dosyasını ve şifreleri depoya ekleme.

## Derleme

```bash
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

Debug APK `app/build/outputs/apk/debug/app-debug.apk` altında oluşur. Hızlı derleme kontrolü için:

```bash
./gradlew :app:compileDebugKotlin
```

## iOS

`ios/FocusPath.xcodeproj` dosyasını Xcode ile aç. `ios/project.yml` XcodeGen yapılandırmasıdır. Firebase için `GoogleService-Info.plist` gerekir.

## Gizlilik

Gizlilik politikası ve destek sayfaları `web/` klasöründedir ve focuspath.com üzerinden yayınlanır.

## Lisans

Tüm hakları saklıdır. © Yime Games
