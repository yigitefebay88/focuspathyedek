# focuspath.com — yayınlanacak sayfalar

App Store, gizlilik politikası ve destek URL'sinin **açılır durumda** olmasını şart koşuyor.
`focuspath.com` şu an yanıt vermiyor:

```
http://focuspath.com   → 436
https://focuspath.com  → bağlantı sıfırlanıyor (curl 56)
```

Bu klasördeki üç sayfa o adresin yerine geçecek biçimde hazırlandı.

| Dosya | Adres | İçerik |
|---|---|---|
| `index.html` | `/` | Tanıtım ve bağlantılar |
| `privacy.html` | `/privacy.html` | Gizlilik politikası (KVKK + GDPR) |
| `support.html` | `/support.html` | Destek ve SSS |
| `CNAME` | — | GitHub Pages özel alan adı |

Uygulama içindeki bağlantı `SettingsView.swift:314` → `https://focuspath.com/privacy`.
Alan adı korunduğu sürece **yeni build gerekmez**.

## Yerel doğrulama

```bash
cd web && python3 -m http.server 8931
curl -s -o /dev/null -w "%{http_code}\n" http://127.0.0.1:8931/privacy.html
```

Üç sayfa da `200` dönüyor.

## GitHub Pages ile yayınlama

1. GitHub'da `focuspath-web` adında **public** bir depo aç.
2. Bu klasörün içeriğini depoya yükle (`index.html`, `privacy.html`, `support.html`, `CNAME`).
3. Depo → **Settings → Pages** → Source: **Deploy from a branch** → Branch: `main` / `/ (root)` → **Save**.
4. **Custom domain** alanına `focuspath.com` yaz → **Save** → **Enforce HTTPS** işaretle.
5. Alan adı sağlayıcında DNS kayıtlarını değiştir:

| Tür | Ad | Değer |
|---|---|---|
| A | `@` | `185.199.108.153` |
| A | `@` | `185.199.109.153` |
| A | `@` | `185.199.110.153` |
| A | `@` | `185.199.111.153` |
| CNAME | `www` | `<kullanici>.github.io` |

6. DNS yayılması 10 dakika – 24 saat sürer. Kontrol:

```bash
dig +short focuspath.com
curl -s -o /dev/null -w "%{http_code}\n" https://focuspath.com/privacy
```

`200` dönene kadar App Store Connect alanlarını değiştirme.

## Alternatif: mevcut hosting'i düzeltmek

Alan adı şu an `64.190.63.222` adresine bakıyor; 80 ve 443 portları açık ama HTTP `436`
dönüyor, HTTPS el sıkışmayı tamamlıyor. Bu genelde park edilmiş ya da süresi dolmuş bir
hosting paketidir. Panelde site kökünü bu üç dosyaya yönlendirmek de yeterli.

## App Store Connect alanları

| Alan | Değer |
|---|---|
| Privacy Policy URL | `https://focuspath.com/privacy.html` |
| Support URL | `https://focuspath.com/support.html` |

`/privacy` (uzantısız) adresi uygulamada sabit kodlu. Sunucuda uzantısız yola yönlendirme
eklenirse uygulama tarafı hiç değişmeden çalışır. GitHub Pages bunu desteklemez; bu yüzden
ya yönlendirme yapan bir katman gerekir ya da uygulamadaki bağlantı bir sonraki build'de
`/privacy.html` olarak güncellenir.
