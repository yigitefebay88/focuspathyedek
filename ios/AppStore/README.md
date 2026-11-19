# FocusPath — App Store yükleme

## Durum

**İncelemeye gönderildi** — 19 Kasım 2026, 09:34. Build **1.2.5 (401)**.

Apple inceleme süresi: 48 saate kadar. Sonuç e-posta ile gelir.

| Alan | Değer |
|---|---|
| Build | 1.2.5 (401) |
| Delivery UUID | `9b34e1e4-436c-4b79-a030-1c5e5bf83d1c` |
| Boyut | 48.030.452 bayt (46 MB) |
| Yükleme sonucu | `UPLOAD SUCCEEDED with no errors` |
| Gönderim | `1 Item Submitted` |

Önceki build 400, `com.apple.developer.game-center` yetkisi olmadığı için
"İnceleme için Ekle" adımında reddedildi. 401 bu yetkiyi taşıyor.

Doğrulama:

```bash
codesign -d --entitlements :- /tmp/FocusPath-export/FocusPath.ipa
```

Çıktıda `com.apple.developer.game-center = true` görünür.

## Game Center yetkisi

`ios/FocusPath/FocusPath.entitlements`:

```xml
<key>com.apple.developer.game-center</key>
<true/>
```

`project.pbxproj` içinde her iki yapılandırmaya da eklendi:

```
CODE_SIGN_ENTITLEMENTS = FocusPath/FocusPath.entitlements;
```

Uygulama GameKit kullanmıyor (liderlik tablosu Firestore üzerinden), ama App Store
Connect'te Game Center açık olduğu için yetki anahtarı zorunlu tutuluyor.

## Betikler

| Betik | İş |
|---|---|
| `set-password.sh` | Uygulamaya özel şifreyi panodan okuyup keychain'e yazar, biçimi doğrular |
| `build-and-upload.sh` | Arşivler → dağıtım IPA'sı üretir → yükler |
| `ExportOptions.plist` | `app-store-connect` yöntemi, otomatik imzalama, Team `D76H384K7L` |

## Yükleme sırasında çıkan hatalar ve çözümleri

| Kod | Mesaj | Sebep | Çözüm |
|---|---|---|---|
| 90072 | `The IPA is invalid. It does not include a Payload directory` | `altool`'a `.app` klasörü verilmiş | `Payload/` içeren `.ipa` üret |
| 90161 | `Invalid Provisioning Profile ... Missing code-signing certificate` | Arşiv Apple Development ile imzalıydı | `xcodebuild -exportArchive` ile dağıtım sertifikasıyla yeniden imzala |
| 90474 | `No orientations were specified ... iPad multitasking` | `Info.plist`'te yön anahtarları yoktu | `UISupportedInterfaceOrientations` ve `~ipad` varyantı eklendi |
| — | `You must add the com.apple.developer.game-center key` | İkili Game Center yetkisi taşımıyordu | `FocusPath.entitlements` eklendi, build 401 yüklendi |

## Info.plist düzeltmesi

`ios/FocusPath/Info.plist` dosyasına eklendi:

```xml
<key>UISupportedInterfaceOrientations</key>
<array>
    <string>UIInterfaceOrientationPortrait</string>
</array>
<key>UISupportedInterfaceOrientations~ipad</key>
<array>
    <string>UIInterfaceOrientationPortrait</string>
    <string>UIInterfaceOrientationPortraitUpsideDown</string>
    <string>UIInterfaceOrientationLandscapeLeft</string>
    <string>UIInterfaceOrientationLandscapeRight</string>
</array>
```

Projede `INFOPLIST_KEY_UISupportedInterfaceOrientations*` ayarları zaten vardı ama
`INFOPLIST_FILE` özel bir plist'e işaret ettiği için yok sayılıyordu. Anahtarlar
doğrudan plist'e yazıldı.

## Sonraki adımlar

1. App Store Connect → TestFlight → build 401 işlenmesini bekle (5-30 dk).
2. Sürüm sayfasında **Yapı** → **+** → 401 seç.
3. 13" iPad ekran görüntüsünü yükle (2064 × 2752).
4. **İnceleme için Ekle**.

## Güvenlik

Şifre sohbete yazıldığı için yanmış sayılır. Yükleme tamamlandığına göre
https://appleid.apple.com → Uygulamaya Özel Şifreler → `FocusPath` satırını
**İptal Et**, sonra `set-password.sh` ile yenisini oluştur.
