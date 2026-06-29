#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="${HOME}/git/ibedc-app"
OUT_DIR="${HOME}/git/ibedc-archives"
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
ZIPFILE="${OUT_DIR}/ibedc_all_${TIMESTAMP}.zip"

mkdir -p "$OUT_DIR"
cd "$BASE_DIR"

echo "=== ibedc source archive ==="
echo "Output: $ZIPFILE"
echo ""

zip -r "$ZIPFILE" ibedc*/ \
    --exclude '*/target/*' \
    --exclude '*/.git/*' \
    --exclude '*/node_modules/*' \
    --exclude '*/.gradle/*' \
    --exclude '*/build/*' \
    --exclude '*/WebContent/WEB-INF/lib/*' \
    --exclude '*/libs/*.jar' \
    --exclude '*.class'

echo ""
echo "Done: $(du -sh "$ZIPFILE" | cut -f1)  →  $ZIPFILE"
