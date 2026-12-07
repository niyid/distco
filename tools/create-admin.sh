#!/usr/bin/env bash
# create-admin.sh - create the first Distco admin user directly in MySQL.
#
# How Distco checks a login (from AgentServiceImpl.login):
#   select id from AppUser where userName = :u and password = :p
#   with p = lowercase hex SHA-512 of the plain password (Sha512DigestUtils.shaHex).
# Admin access in the API needs a UserRole row with role ROLE_ADMIN whose
# application equals application.securityId (ibedc).
#
# Nothing secret is stored in this file or in shell history: the MySQL password
# and the new admin password are typed hidden and only live in this process.
#
# Usage:  bash ~/git/distco/tools/create-admin.sh
# Reads database name/user/password and application id from application.properties when it finds one
# (override with PROPS=/path/to/application.properties); otherwise prompts for the MySQL password.
# Optional env: DB_NAME (default ibedc), DB_USER (default distco), DB_HOST (default localhost),
#               APP_ID (default ibedc), UTIL_DIR (default ~/git/techducat-util)

set -euo pipefail

DB_NAME="${DB_NAME:-ibedc}"
DB_USER="${DB_USER:-distco}"
DB_HOST="${DB_HOST:-localhost}"
APP_ID="${APP_ID:-ibedc}"
UTIL_DIR="${UTIL_DIR:-$HOME/git/techducat-util}"

die() { echo "ERROR: $*" >&2; exit 1; }

command -v mysql >/dev/null     || die "mysql client not found"
command -v sha512sum >/dev/null || die "sha512sum not found"
command -v python3 >/dev/null   || die "python3 not found"
[ -d "$UTIL_DIR" ] || die "UTIL_DIR not found: $UTIL_DIR"

# --- find the numeric values Hibernate stores for the two enums (stored as ordinals) ---
enum_ordinal() {  # $1 = enum name, $2 = constant
  python3 - "$UTIL_DIR" "$1" "$2" <<'PY'
import os, re, sys
root, enum, const = sys.argv[1:4]
pat = re.compile(r'enum\s+' + re.escape(enum) + r'\s*\{')
for d, _, files in os.walk(root):
    if '/target' in d or '/.git' in d:
        continue
    for f in files:
        if not f.endswith('.java'):
            continue
        try:
            src = open(os.path.join(d, f), encoding='utf-8', errors='replace').read()
        except OSError:
            continue
        m = pat.search(src)
        if not m:
            continue
        body = src[m.end():]
        body = re.sub(r'/\*.*?\*/', '', body, flags=re.S)
        body = re.sub(r'//[^\n]*', '', body)
        end = len(body)
        for ch in (';', '}'):
            i = body.find(ch)
            if i != -1:
                end = min(end, i)
        names = []
        for part in re.split(r',(?![^(]*\))', body[:end]):
            n = re.match(r'\s*([A-Za-z_][A-Za-z0-9_]*)', part)
            if n:
                names.append(n.group(1))
        if const in names:
            print(names.index(const))
            sys.exit(0)
sys.exit(1)
PY
}

STATUS_ENABLED="$(enum_ordinal UserStatus ENABLED)"           || die "could not find UserStatus.ENABLED under $UTIL_DIR"
AUTH_PASSWORD="$(enum_ordinal AuthenticationType PASSWORD)"   || die "could not find AuthenticationType.PASSWORD under $UTIL_DIR"
echo "Enum values found: UserStatus.ENABLED=$STATUS_ENABLED, AuthenticationType.PASSWORD=$AUTH_PASSWORD"

# --- ask for details ---
read -r -p "New admin username: " ADMIN_USER
[[ "$ADMIN_USER" =~ ^[A-Za-z0-9._@-]{3,50}$ ]] || die "username must be 3-50 chars of letters, digits . _ @ -"
read -r -p "First name [Admin]: " FIRST;  FIRST="${FIRST:-Admin}"
read -r -p "Last name [User]: "  LAST;   LAST="${LAST:-User}"
read -r -p "Email (optional): "  MAIL;   MAIL="${MAIL:-}"
for v in "$FIRST" "$LAST" "$MAIL"; do
  [[ "$v" =~ ^[A-Za-z0-9._@\ -]*$ ]] || die "names/email may only contain letters, digits, space . _ @ -"
done

# Use the database settings the app itself uses, so nothing has to be typed or guessed.
PROPS="${PROPS:-}"
if [ -z "$PROPS" ]; then
  for f in "$HOME/git/distco/distco-domain/src/main/resources/application.properties" \
           "$HOME"/tomcat*/webapps/*/WEB-INF/classes/application.properties; do
    [ -f "$f" ] && grep -q '^database.url=jdbc:mysql' "$f" && ! grep -q '^database.password=CHANGE_ME' "$f" && { PROPS="$f"; break; }
  done
fi
if [ -n "$PROPS" ] && [ -f "$PROPS" ]; then
  prop() { grep -E "^$1=" "$PROPS" | head -1 | cut -d= -f2-; }
  url="$(prop database.url)"; rest="${url#jdbc:mysql://}"; dbpart="${rest#*/}"
  DB_NAME="${dbpart%%\?*}"; DB_USER="$(prop database.username)"; MYSQL_PWD="$(prop database.password)"
  APP_ID="$(prop application.securityId)"; APP_ID="${APP_ID:-ibedc}"
  echo "Using database '$DB_NAME', user '$DB_USER', application '$APP_ID' from $PROPS"
else
  read -r -s -p "MySQL password for $DB_USER: " MYSQL_PWD; echo
fi
export MYSQL_PWD
read -r -s -p "New admin password: " P1; echo
read -r -s -p "Repeat admin password: " P2; echo
[ "$P1" = "$P2" ] || die "passwords do not match"
[ "${#P1}" -ge 8 ] || die "use at least 8 characters"

HASH="$(printf '%s' "$P1" | sha512sum | cut -d' ' -f1)"
unset P1 P2
[[ "$HASH" =~ ^[0-9a-f]{128}$ ]] || die "hash failed"

M=(mysql -h "$DB_HOST" -u "$DB_USER" "$DB_NAME")

"${M[@]}" -N -B -e "SELECT 1" >/dev/null 2>&1 || die "cannot connect to MySQL as $DB_USER on $DB_NAME (wrong password?)"
for t in AppUser UserRole AppUser_SEQ UserRole_SEQ; do
  "${M[@]}" -N -B -e "SHOW TABLES LIKE '$t'" | grep -qx "$t" || die "table $t not found: start Distco once so Hibernate creates the tables"
done
EXISTS="$("${M[@]}" -N -B -e "SELECT COUNT(*) FROM AppUser WHERE username='$ADMIN_USER'")"
[ "$EXISTS" = "0" ] || die "user '$ADMIN_USER' already exists"

# Hibernate hands out ids in blocks from the *_SEQ tables. Take the current next_val as our id
# and move next_val forward by 100 so Hibernate never reuses it.
"${M[@]}" <<SQL
START TRANSACTION;
INSERT INTO AppUser_SEQ (next_val) SELECT 1 WHERE NOT EXISTS (SELECT 1 FROM AppUser_SEQ);
INSERT INTO UserRole_SEQ (next_val) SELECT 1 WHERE NOT EXISTS (SELECT 1 FROM UserRole_SEQ);
SELECT next_val INTO @uid FROM AppUser_SEQ LIMIT 1 FOR UPDATE;
SELECT next_val INTO @rid FROM UserRole_SEQ LIMIT 1 FOR UPDATE;
UPDATE AppUser_SEQ  SET next_val = @uid + 100;
UPDATE UserRole_SEQ SET next_val = @rid + 100;
INSERT INTO AppUser
  (id, authenticationType, department, displayName, firstName, lastName, mail, password, status, username, visitable)
VALUES
  (@uid, $AUTH_PASSWORD, 'Administration', '$FIRST $LAST', '$FIRST', '$LAST', NULLIF('$MAIL',''), '$HASH', $STATUS_ENABLED, '$ADMIN_USER', b'1');
INSERT INTO UserRole (ID, application, role, userId) VALUES (@rid, '$APP_ID', 'ROLE_ADMIN', @uid);
COMMIT;
SQL

unset MYSQL_PWD HASH
echo
echo "Created admin '$ADMIN_USER' (application '$APP_ID', role ROLE_ADMIN)."
echo "Now log in through the API (POST /auth/login) with this username and password."
