#!/bin/bash
# FocusPath — uygulamaya ozel sifreyi keychain'e kaydeder ve formatini dogrular.
#
# Kullanim:
#   ./ios/AppStore/set-password.sh
#
# Sifre once panoya kopyalanir (Apple ID > Uygulamaya Ozel Sifreler > Olustur),
# sonra bu betik calistirilir. Sifre ekrana yazilmaz, gecmise dusmez.

set -uo pipefail

APPLE_ID="yigittusem2008@gmail.com"
ITEM="AC_PASSWORD"

PW="$(pbpaste)"

# yapistirilan degerde bosluk/satir sonu varsa temizle
PW="$(printf '%s' "$PW" | tr -d '[:space:]')"

echo "Panodan okunan deger: ${#PW} karakter"

if [ "${#PW}" -ne 19 ]; then
  echo
  echo "HATA: uzunluk ${#PW}, beklenen 19." >&2
  echo "Apple'in verdigi sifre su bicimde olmali: abcd-efgh-ijkl-mnop" >&2
  echo "  - 16 harf/rakam + 3 tire = 19 karakter" >&2
  echo
  echo "Panodaki deger bu degil. Su adimlari kontrol et:" >&2
  echo "  1) https://appleid.apple.com > Oturum Acma ve Guvenlik" >&2
  echo "  2) Uygulamaya Ozel Sifreler > + > etiket: FocusPath > Olustur" >&2
  echo "  3) Ekranda cikan 16 haneli degeri TIRELERLE kopyala" >&2
  echo "  4) Bu betigi tekrar calistir" >&2
  exit 1
fi

if ! printf '%s' "$PW" | grep -qE '^[a-z0-9]{4}-[a-z0-9]{4}-[a-z0-9]{4}-[a-z0-9]{4}$'; then
  echo "HATA: bicim 4-4-4-4 olmali (abcd-efgh-ijkl-mnop)." >&2
  echo "Girilen: $PW" | sed 's/[a-z0-9]/x/g' >&2
  echo "Gruplar: $(printf '%s' "$PW" | awk -F- '{for(i=1;i<=NF;i++) printf "%d ", length($i)}')" >&2
  exit 1
fi

security delete-generic-password -a "$APPLE_ID" -s "$ITEM" >/dev/null 2>&1
security add-generic-password -a "$APPLE_ID" -s "$ITEM" -w "$PW"

echo "Keychain'e kaydedildi."
echo
echo "Dogrulama:"
xcrun altool --list-providers -u "$APPLE_ID" -p "@keychain:$ITEM" 2>&1 | tail -4
