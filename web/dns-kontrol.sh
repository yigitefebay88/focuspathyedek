#!/usr/bin/env bash
# focuspath.com DNS + app-ads.txt doğrulaması
# Kullanım: bash web/dns-kontrol.sh [domain]
# Çıkış kodu 0 = hepsi geçti, 1 = eksik var

set -u

DOMAIN="${1:-focuspath.com}"
FAIL=0

# GitHub Pages yayın IP'leri
PAGES_A=(
  185.199.108.153
  185.199.109.153
  185.199.110.153
  185.199.111.153
)
PAGES_AAAA=(
  2606:50c0:8000::153
  2606:50c0:8001::153
  2606:50c0:8002::153
  2606:50c0:8003::153
)

echo "Domain : $DOMAIN"
echo "Tarih  : $(date '+%Y-%m-%d %H:%M:%S')"
echo

# 0) Platform algılama — nameserver'a göre beklenen IP seti değişir
PLATFORM="bilinmiyor"
NS_RAW=$(dig +short "$DOMAIN" NS | tr 'A-Z' 'a-z')
if echo "$NS_RAW" | grep -qi "vercel-dns"; then
  PLATFORM="vercel"
elif echo "$NS_RAW" | grep -qi "github"; then
  PLATFORM="github-pages"
fi
echo "== 0) Platform =="
echo "  $PLATFORM"
echo

# 1) Nameserver kontrolü — Sedo/park servisinde mi?
echo "== 1) Nameserver =="
NS=$(dig +short "$DOMAIN" NS | tr -d '.' | tr 'A-Z' 'a-z' | sort)
if [ -z "$NS" ]; then
  echo "  NS kaydı okunamadı"
  FAIL=1
else
  echo "$NS" | sed 's/^/  /'
  if echo "$NS" | grep -qi "sedoparking\|parkingcrew\|dan.com\|afternic"; then
    echo "  <- BAŞARISIZ: alan adı park servisinde, DNS yönetimi registrar'a taşınmalı"
    FAIL=1
  else
    echo "  OK"
  fi
fi
echo

# 2) A kayıtları beklenen platforma mı gidiyor?
echo "== 2) A kayıtları =="
A_REC=$(dig +short "$DOMAIN" A | sort)
if [ -z "$A_REC" ]; then
  echo "  A kaydı yok"
  FAIL=1
elif [ "$PLATFORM" = "vercel" ]; then
  echo "$A_REC" | sed 's/^/  /'
  # Vercel anycast IP'leri değişebilir; yalnızca erişilebilirlik ve HTTPS kontrol edilir
  echo "  OK (Vercel anycast — sabit IP beklenmiyor)"
elif [ "$PLATFORM" = "github-pages" ]; then
  echo "$A_REC" | sed 's/^/  /'
  MISSING=0
  for ip in "${PAGES_A[@]}"; do
    echo "$A_REC" | grep -qx "$ip" || MISSING=$((MISSING + 1))
  done
  if [ "$MISSING" -gt 0 ]; then
    echo "  <- BAŞARISIZ: $MISSING GitHub Pages A kaydı eksik"
    FAIL=1
  else
    echo "  OK (4/4)"
  fi
else
  echo "$A_REC" | sed 's/^/  /'
  echo "  <- BAŞARISIZ: platform algılanamadı, beklenen IP seti bilinmiyor"
  FAIL=1
fi
echo

# 3) www CNAME
echo "== 3) www CNAME =="
WWW=$(dig +short "www.$DOMAIN" CNAME | tr -d '.')
if [ -z "$WWW" ]; then
  echo "  CNAME yok (A kaydı kullanılıyor olabilir)"
  WWW_A=$(dig +short "www.$DOMAIN" A | sort | tr '\n' ' ')
  echo "  www A: ${WWW_A:-yok}"
  if [ "$PLATFORM" = "vercel" ] && [ -n "$WWW_A" ]; then
    echo "  OK (Vercel www A kaydıyla bağlanmış)"
  else
    FAIL=1
  fi
else
  echo "  $WWW"
  if echo "$WWW" | grep -qi "github.io"; then
    echo "  OK"
  elif [ "$PLATFORM" = "vercel" ] && echo "$WWW" | grep -qi "vercel"; then
    echo "  OK"
  else
    echo "  <- BAŞARISIZ: beklenen hedefe işaret etmiyor"
    FAIL=1
  fi
fi
echo

# 4) HTTPS + app-ads.txt
echo "== 4) Yayın =="
for host in "$DOMAIN" "www.$DOMAIN"; do
  url="https://$host/app-ads.txt"
  code=$(curl -s -o /tmp/_ads_body -w "%{http_code}" -L --max-time 20 "$url" 2>/dev/null)
  bytes=$(wc -c < /tmp/_ads_body 2>/dev/null | tr -d ' ')
  printf "  %-34s %-4s %s bayt" "$url" "$code" "${bytes:-0}"
  if [ "$code" != "200" ]; then
    echo "  <- BAŞARISIZ"
    FAIL=1
  elif ! grep -q "pub-7737712979922293" /tmp/_ads_body; then
    echo "  <- BAŞARISIZ: publisher ID yok"
    FAIL=1
  else
    echo "  OK"
  fi
done
echo

if [ "$FAIL" -eq 0 ]; then
  echo "SONUÇ: hepsi geçti"
else
  echo "SONUÇ: eksikler var (yukarıdaki BAŞARISIZ satırları)"
fi
exit "$FAIL"
