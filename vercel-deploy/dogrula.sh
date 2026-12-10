#!/usr/bin/env bash
# focuspath.app yayın doğrulaması
# Kullanım: bash vercel-deploy/dogrula.sh
# Çıkış kodu 0 = hepsi geçti, 1 = eksik var

set -u

HOST="${1:-www.focuspath.app}"
FAIL=0

echo "Hedef: https://$HOST"
echo "Tarih: $(date '+%Y-%m-%d %H:%M:%S')"
echo

check() {
  local path="$1" expect_type="$2"
  local url="https://$HOST/$path"
  local code ctype bytes

  code=$(curl -s -o /tmp/_verify_body -w "%{http_code}" -L --max-time 20 "$url")
  ctype=$(curl -s -o /dev/null -D - -L --max-time 20 "$url" | grep -i "^content-type" | tail -1 | tr -d '\r' | cut -d' ' -f2-)
  bytes=$(wc -c < /tmp/_verify_body | tr -d ' ')

  printf "%-18s %-4s %-28s %s bayt" "/$path" "$code" "$ctype" "$bytes"

  if [ "$code" != "200" ]; then
    echo "  <- BAŞARISIZ (200 bekleniyordu)"
    FAIL=1
    return
  fi
  if [ -n "$expect_type" ] && ! echo "$ctype" | grep -qi "$expect_type"; then
    echo "  <- BAŞARISIZ ($expect_type bekleniyordu)"
    FAIL=1
    return
  fi
  echo "  OK"
}

check "app-ads.txt"   "text/plain"
check "privacy.html"  "text/html"
check "support.html"  "text/html"

echo
echo "--- app-ads.txt içerik kontrolü ---"
BODY=$(curl -s -L --max-time 20 "https://$HOST/app-ads.txt")
EXPECTED="google.com, pub-7737712979922293, DIRECT, f08c47fec0942fa0"

if [ "$BODY" = "$EXPECTED" ]; then
  echo "OK  içerik birebir doğru"
else
  echo "BAŞARISIZ  beklenen: $EXPECTED"
  echo "           gelen:    $(echo "$BODY" | head -c 80)..."
  FAIL=1
fi

echo
echo "--- yönlendirme kontrolü ---"
REDIR=$(curl -s -o /dev/null -D - --max-time 20 "https://focuspath.app/app-ads.txt" | grep -i "^location" | tr -d '\r')
if [ -n "$REDIR" ]; then
  echo "focuspath.app -> $REDIR"
else
  echo "focuspath.app doğrudan yanıt veriyor (yönlendirme yok)"
fi

echo
if [ "$FAIL" -eq 0 ]; then
  echo "SONUÇ: TÜM KONTROLLER GEÇTİ"
  exit 0
else
  echo "SONUÇ: EKSİK VAR — deploy tamamlanmamış veya dosyalar public/ içinde değil"
  exit 1
fi
