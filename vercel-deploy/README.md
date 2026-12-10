# focuspath.app — Vercel deploy adımları

Amaç: `https://focuspath.app/app-ads.txt` adresini 200 döndürüp AdMob doğrulamasını geçirmek.
DNS, nameserver, Cloudflare gerekmiyor.

Hazır dosyalar: `vercel-deploy/public/`
- `app-ads.txt` — 59 bayt, `google.com, pub-7737712979922293, DIRECT, f08c47fec0942fa0`
- `privacy.html` — gizlilik politikası
- `support.html` — destek sayfası

Yerel doğrulama yapıldı: üçü de 200, `app-ads.txt` → `text/plain`.

---

## Yol A — Vercel panelinden (kod bilgisi gerekmez)

1. Vercel → **focuspath.app** projesine gir
2. **Settings** → **Git** → bağlı repoyu not al
3. O repoda `public/` klasörünü aç (Next.js projesi)
4. `vercel-deploy/public/` içindeki üç dosyayı oraya yükle
   - GitHub arayüzünden: **Add file** → **Upload files** → sürükle-bırak → **Commit changes**
5. Vercel otomatik deploy başlatır (**Deployments** sekmesinde izle)
6. Deploy bitince doğrula:
   ```bash
   curl -s -o /dev/null -w "%{http_code}\n" https://focuspath.app/app-ads.txt
   ```
   `200` görmelisin.

## Yol B — Vercel CLI ile (terminal)

```bash
npm i -g vercel
cd /Users/yigitefe/Downloads/focuspathyedek-main/vercel-deploy
vercel login
vercel --prod
```

Not: Bu yeni bir proje oluşturur. Mevcut Next.js projesine eklemek için dosyaları o projenin
`public/` klasörüne kopyalayıp normal deploy akışını kullan.

## Yol C — Ayrı statik proje (en hızlı, mevcut projeye dokunmaz)

1. Vercel → **Add New** → **Project**
2. `vercel-deploy` klasörünü ayrı bir repoya koy veya **Deploy** ekranında klasörü yükle
3. Framework Preset: **Other**
4. Root Directory: `public`
5. **Deploy**
6. **Settings** → **Domains** → `focuspath.app` ekle
   - Vercel DNS kullanıyorsan otomatik bağlanır
   - Dış DNS kullanıyorsan verdiği CNAME/A kayıtlarını gir

---

## Deploy sonrası — App Store Connect

1. App Store Connect → **focuspath Pro** → **App Information**
2. **Marketing URL** → `https://focuspath.app`
   - Şu an: `https://play.google.com/store/apps/details?id=com.focuspath.app&hl=en`
   - AdMob bu alanı tarıyor, bu yüzden doğrulanmıyor
3. **Privacy Policy URL** → `https://focuspath.app/privacy.html`
   - Şu an: `https://focuspath.com/privacy.html` → 436 (Sedo park, kırık)
4. **Save**

## Deploy sonrası — AdMob

1. AdMob → **app-ads.txt**
2. **Güncellemeleri kontrol edin** / **Check for updates**
3. Doğrulama genelde 24 saat içinde tamamlanır

Yeni build gerekmez — tamamen sunucu tarafı doğrulama.

---

## Kontrol listesi

- [ ] `https://focuspath.app/app-ads.txt` → 200, `text/plain`
- [ ] `https://focuspath.app/privacy.html` → 200
- [ ] `https://focuspath.app/support.html` → 200
- [ ] App Store Connect Marketing URL güncellendi
- [ ] App Store Connect Privacy Policy URL güncellendi
- [ ] AdMob doğrulaması tetiklendi

## Not

app-ads.txt doğrulansa bile iOS reklamları gösterilmez: AdMob'da iOS uygulama girdisi yok,
kod Android'in kimliklerini kullanıyor (`~2914958394`, `/2161775154`). Ayrı iş.
