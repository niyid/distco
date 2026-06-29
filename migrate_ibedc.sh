#!/usr/bin/env bash
# =============================================================================
# migrate_ibedc.sh
# Backs up the current ibedc-app workspace and installs the migrated projects.
#
# Usage: bash migrate_ibedc.sh
# Run from: ~/git/ibedc-app/
# =============================================================================
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
DOWNLOADS="${HOME}/Downloads/files"
TIMESTAMP="$(date +%Y%m%d_%H%M%S)"
BACKUP_DIR="${REPO_ROOT}/backup_before_springboot_${TIMESTAMP}"

SPRINGBOOT_ZIP="${DOWNLOADS}/ibedc-springboot.zip"
ANDROID_ZIP="${DOWNLOADS}/ibedc-android.zip"

# ── Colour helpers ─────────────────────────────────────────────────────────────
GREEN='\033[0;32m'; YELLOW='\033[1;33m'; RED='\033[0;31m'; NC='\033[0m'
info()    { echo -e "${GREEN}[INFO]${NC}  $*"; }
warn()    { echo -e "${YELLOW}[WARN]${NC}  $*"; }
err()     { echo -e "${RED}[ERROR]${NC} $*" >&2; exit 1; }

# ── Preflight checks ───────────────────────────────────────────────────────────
info "Checking prerequisites …"
[[ -f "${SPRINGBOOT_ZIP}" ]] || err "Not found: ${SPRINGBOOT_ZIP}"
[[ -f "${ANDROID_ZIP}"    ]] || err "Not found: ${ANDROID_ZIP}"
command -v unzip >/dev/null  || err "'unzip' not installed. Run: sudo apt install unzip"

# ── Step 1 – create timestamped backup ────────────────────────────────────────
info "Creating backup → ${BACKUP_DIR}"
mkdir -p "${BACKUP_DIR}"

# Legacy modules to back up
LEGACY_MODULES=(
    ibedc
    ibedc-common
    ibedc-domain
    ibedc-ear
    ibedc-network-latency
    ibedc-street-mapper
    ibedc-web-admin
    ibedc-web-cbt
    ibedc-web-mobile
    techducat-common-web.struts
    techducat-tags
    pom.xml
    pom.xml.bak
)

for item in "${LEGACY_MODULES[@]}"; do
    if [[ -e "${REPO_ROOT}/${item}" ]]; then
        cp -a "${REPO_ROOT}/${item}" "${BACKUP_DIR}/"
        info "  backed up: ${item}"
    else
        warn "  not found (skipping backup): ${item}"
    fi
done

# Also back up the helper scripts (non-destructive, but good hygiene)
for script in *.sh; do
    [[ -f "${script}" ]] && cp "${script}" "${BACKUP_DIR}/" 2>/dev/null || true
done

info "Backup complete → ${BACKUP_DIR}"

# ── Step 2 – remove legacy source modules ─────────────────────────────────────
info "Removing legacy Java EE modules …"
for module in \
    ibedc \
    ibedc-common \
    ibedc-domain \
    ibedc-ear \
    ibedc-web-admin \
    ibedc-web-cbt \
    ibedc-web-mobile \
    techducat-common-web.struts \
    techducat-tags; do
    if [[ -d "${REPO_ROOT}/${module}" ]]; then
        rm -rf "${REPO_ROOT}/${module}"
        info "  removed: ${module}"
    fi
done

# Remove obsolete root pom (multi-module EAR pom no longer needed)
for f in pom.xml pom.xml.bak; do
    [[ -f "${REPO_ROOT}/${f}" ]] && rm -f "${REPO_ROOT}/${f}" && info "  removed: ${f}"
done

# ── Step 3 – remove legacy Android apps ───────────────────────────────────────
info "Removing legacy Android modules …"
for module in ibedc-network-latency ibedc-street-mapper; do
    if [[ -d "${REPO_ROOT}/${module}" ]]; then
        rm -rf "${REPO_ROOT}/${module}"
        info "  removed: ${module}"
    fi
done

# ── Step 4 – install Spring Boot backend ──────────────────────────────────────
info "Installing Spring Boot backend …"
unzip -q "${SPRINGBOOT_ZIP}" -d "${REPO_ROOT}"
info "  extracted: ibedc-springboot/"

# ── Step 5 – install migrated Android app ─────────────────────────────────────
info "Installing migrated Android app …"
unzip -q "${ANDROID_ZIP}" -d "${REPO_ROOT}"
info "  extracted: ibedc-android/"

# ── Step 6 – copy migration guide into repo ────────────────────────────────────
cp "${DOWNLOADS}/IBEDC_Migration_Guide.md" "${REPO_ROOT}/IBEDC_Migration_Guide.md"
info "Migration guide copied → IBEDC_Migration_Guide.md"

# ── Step 7 – verify final layout ──────────────────────────────────────────────
info "Final workspace layout:"
ls -lh "${REPO_ROOT}"

echo ""
echo -e "${GREEN}═══════════════════════════════════════════════════════════${NC}"
echo -e "${GREEN}  Migration complete.${NC}"
echo -e "${GREEN}  Backup : ${BACKUP_DIR}${NC}"
echo -e "${GREEN}  Backend: ${REPO_ROOT}/ibedc-springboot/${NC}"
echo -e "${GREEN}  Android: ${REPO_ROOT}/ibedc-android/${NC}"
echo -e "${GREEN}═══════════════════════════════════════════════════════════${NC}"
echo ""
echo "Next steps:"
echo "  1. cd ibedc-springboot && mvn verify"
echo "  2. cd ../ibedc-android && ./gradlew assembleDebug"
echo "  3. Read IBEDC_Migration_Guide.md for the BCrypt password-reset step."
