#!/bin/bash
# FocusPath — arsivle, dagitim IPA'si uret, App Store Connect'e yukle.
#
# Kullanim:
#   ./ios/AppStore/build-and-upload.sh
#
# Onkosul: uygulamaya ozel sifre keychain'de AC_PASSWORD olarak kayitli olmali.
#   ./ios/AppStore/set-password.sh

set -euo pipefail

APPLE_ID="yigittusem2008@gmail.com"
ITEM="AC_PASSWORD"
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
ARCHIVE="/tmp/FocusPath.xcarchive"
EXPORT_DIR="/tmp/FocusPath-export"

if ! security find-generic-password -a "$APPLE_ID" -s "$ITEM" >/dev/null 2>&1; then
  echo "HATA: keychain'de '$ITEM' yok. Once ./ios/AppStore/set-password.sh calistir." >&2
  exit 1
fi

echo "== 1/3 Arsivleniyor"
rm -rf "$ARCHIVE"
xcodebuild -project "$ROOT/ios/FocusPath.xcodeproj" \
  -scheme FocusPath \
  -configuration Release \
  -destination 'generic/platform=iOS' \
  -archivePath "$ARCHIVE" \
  archive -allowProvisioningUpdates | tail -3

echo "== 2/3 Dagitim IPA'si uretiliyor"
rm -rf "$EXPORT_DIR"
xcodebuild -exportArchive \
  -archivePath "$ARCHIVE" \
  -exportPath "$EXPORT_DIR" \
  -exportOptionsPlist "$ROOT/ios/AppStore/ExportOptions.plist" \
  -allowProvisioningUpdates | tail -3

echo "== 3/3 Yukleniyor"
xcrun altool --upload-app \
  --type ios \
  --file "$EXPORT_DIR/FocusPath.ipa" \
  --username "$APPLE_ID" \
  --password "@keychain:$ITEM" 2>&1 | tail -8
