#!/usr/bin/env bash
# setup-environment.sh - prepare a machine to build and run the Distco backend.
#
# Reads distco-domain/src/main/resources/application.properties (your real values; the file is never copied or printed)
# and then:
#   1. checks the tools (JDK 17+, Maven, MySQL client/server, Tomcat 10.1+) and the settings (no CHANGE_ME left)
#   2. creates the MySQL database and application user named in that file (idempotent, never drops anything)
#   3. creates the data folders (application.dataDir, plus lucene/ and export/ inside it)
#   4. checks the outside services the app talks to (SMS gateway, LDAP) - warnings only
#   5. optionally builds: techducat-common, then `mvn package`
#
# Usage:  tools/setup-environment.sh [options]
#   --install-mysql          install mysql-server with apt if no MySQL server is present (Ubuntu/Debian)
#   --datadir DIR            set application.dataDir to DIR in application.properties (backup kept in ~/.distco-backup)
#   --techducat-util DIR     build/install techducat-common from this checkout first (runs prepare-techducat-common.sh)
#   --build                  run `mvn package` at the end and report the WAR
#   --install-tomcat         download the newest Tomcat 11 into ~/tomcat11 (checksum verified), HTTP port 8081 (--tomcat-port N)
#                            next to any existing Tomcat 9 (which the API cannot run on: it needs Jakarta, Tomcat 10.1+)
#   --inspect                after the app has started once: write the generated user/role table definitions to ~/distco-schema.txt
#   --skip-db                skip step 2 (database)
#   --properties FILE        use another properties file
#
# Database admin access, tried in this order: MYSQL_ADMIN_USER/MYSQL_ADMIN_PASSWORD from the environment,
# `sudo mysql` (socket login, the Ubuntu default), `mysql -uroot` without password, then a password prompt.
# Passwords are passed to mysql through the MYSQL_PWD environment variable, never on a command line.

set -uo pipefail

REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROPS="$REPO/distco-domain/src/main/resources/application.properties"
INSTALL_MYSQL=0; NEW_DATADIR=""; TDU=""; BUILD=0; INSPECT=0; SKIP_DB=0; INSTALL_TOMCAT=0; TPORT=8081
OK=0; WARN=0; FAIL=0

while [ $# -gt 0 ]; do
  case "$1" in
    --install-mysql) INSTALL_MYSQL=1 ;;
    --datadir) NEW_DATADIR="${2:?--datadir needs a folder}"; shift ;;
    --techducat-util) TDU="${2:?--techducat-util needs a folder}"; shift ;;
    --build) BUILD=1 ;;
    --inspect) INSPECT=1 ;;
    --skip-db) SKIP_DB=1 ;;
    --install-tomcat) INSTALL_TOMCAT=1 ;;
    --tomcat-port) TPORT="${2:?--tomcat-port needs a number}"; shift ;;
    --properties) PROPS="${2:?--properties needs a file}"; shift ;;
    -h|--help) sed -n '2,32p' "${BASH_SOURCE[0]}" | sed 's/^# \{0,1\}//'; exit 0 ;;
    *) echo "unknown option: $1 (see --help)" >&2; exit 2 ;;
  esac
  shift
done

ok()   { OK=$((OK+1));     printf '  \033[32mOK\033[0m    %s\n' "$*"; }
warn() { WARN=$((WARN+1)); printf '  \033[33mWARN\033[0m  %s\n' "$*"; }
fail() { FAIL=$((FAIL+1)); printf '  \033[31mFAIL\033[0m  %s\n' "$*"; }
step() { printf '\n== %s\n' "$*"; }
have() { command -v "$1" >/dev/null 2>&1; }
SUDO=""; [ "$(id -u)" -ne 0 ] && SUDO="sudo"

[ -f "$PROPS" ] || { echo "ERROR: properties file not found: $PROPS" >&2; exit 1; }

prop() { local k="${1//./\\.}"; sed -n "s/^${k}=//p" "$PROPS" | tail -1 | tr -d '\r'; }

# ---------------------------------------------------------------------------------------------------------------
step "Settings in $(basename "$PROPS")"
if [ -n "$NEW_DATADIR" ]; then
  mkdir -p "$HOME/.distco-backup" && chmod 700 "$HOME/.distco-backup"
  b="$HOME/.distco-backup/application.properties.$(date +%Y%m%d-%H%M%S)"
  cp -p "$PROPS" "$b" && chmod 600 "$b"
  esc="${NEW_DATADIR//\\/\\\\}"; esc="${esc//|/\\|}"; esc="${esc//&/\\&}"
  sed -i "s|^application\.dataDir=.*|application.dataDir=${esc}|" "$PROPS"
  ok "application.dataDir set to $NEW_DATADIR (backup of the old file: $b)"
fi

placeholders=$(grep -E '^database\.(url|username|password)=.*CHANGE_ME' "$PROPS" | sed 's/=.*//' | tr '\n' ' ')
otherph=$(grep -E 'CHANGE_ME' "$PROPS" | grep -vE '^database\.(url|username|password)=' | sed -E 's/=.*//' | tr '\n' ' ')
if [ -n "$placeholders" ]; then fail "database settings still hold CHANGE_ME: $placeholders"; else ok "database settings have real values"; fi
if [ -n "$otherph" ]; then warn "other settings still hold CHANGE_ME (the features that use them will not work): $otherph"; fi

URL="$(prop database.url)"; DBUSER="$(prop database.username)"; DBPASS="$(prop database.password)"
DATADIR="$(prop application.dataDir)"
case "$URL" in
  jdbc:mysql://*) ;;
  *) fail "database.url is not a jdbc:mysql:// URL"; URL="" ;;
esac
DBHOST="localhost"; DBPORT=3306; DB=""
if [ -n "$URL" ]; then
  rest="${URL#jdbc:mysql://}"; hostport="${rest%%/*}"; dbpart="${rest#*/}"; DB="${dbpart%%\?*}"
  DBHOST="${hostport%%:*}"; [[ "$hostport" == *:* ]] && DBPORT="${hostport##*:}"
  [[ "$DB" =~ ^[A-Za-z0-9_]+$ ]] || { fail "database name '$DB' has characters this script will not quote safely"; DB=""; }
  [[ "$DBUSER" =~ ^[A-Za-z0-9_.-]+$ ]] || { fail "database.username has characters this script will not quote safely"; DBUSER=""; }
  [ -n "$DBPASS" ] || { fail "database.password is empty"; }
  [ -n "$DB" ] && ok "database '$DB' on $DBHOST:$DBPORT, user '$DBUSER'"
fi
[ -n "$DATADIR" ] && ok "application.dataDir = $DATADIR" || fail "application.dataDir is not set"

# ---------------------------------------------------------------------------------------------------------------
step "Tools"
if have java; then
  jv="$(java -version 2>&1 | head -1 | sed -E 's/.*"([0-9]+)(\.([0-9]+))?.*/\1 \3/')"; jmaj="${jv%% *}"; [ "$jmaj" = "1" ] && jmaj="${jv##* }"
  if [ "${jmaj:-0}" -ge 17 ] 2>/dev/null; then ok "Java $jmaj"; else fail "Java $jmaj found, 17 or newer is required"; fi
else fail "java not found (sudo apt install openjdk-21-jdk-headless)"; fi
if have mvn; then
  mv_="$(mvn -v 2>/dev/null | head -1 | sed -E 's/.*Maven ([0-9.]+).*/\1/')"
  if [ "$(printf '%s\n3.6.3\n' "$mv_" | sort -V | head -1)" = "3.6.3" ]; then ok "Maven $mv_"; else warn "Maven $mv_ is old; 3.9+ recommended"; fi
else fail "mvn not found (sudo apt install maven, or install Maven 3.9+)"; fi
have git && ok "git" || warn "git not found"
have mysql && ok "mysql client" || warn "mysql client not found"

if [ -d "$REPO/.git" ] && have git; then
  rel="${PROPS#"$REPO"/}"
  if git -C "$REPO" ls-files -v -- "$rel" 2>/dev/null | grep -q '^S'; then ok "application.properties is marked skip-worktree (credentials stay out of git)"
  elif git -C "$REPO" ls-files --error-unmatch -- "$rel" >/dev/null 2>&1; then
    warn "application.properties is tracked by git and not marked skip-worktree: run  git update-index --skip-worktree $rel"
  fi
fi

# ---------------------------------------------------------------------------------------------------------------
ADM_MODE=""; ADM_USER="${MYSQL_ADMIN_USER:-root}"; ADM_PW="${MYSQL_ADMIN_PASSWORD:-}"
adm() {  # run the mysql client as the database administrator
  case "$ADM_MODE" in
    sudo)  $SUDO mysql "$@" ;;
    plain) mysql -uroot "$@" ;;
    pass)  MYSQL_PWD="$ADM_PW" mysql -u"$ADM_USER" --protocol=TCP -h "${DBHOST:-127.0.0.1}" -P "$DBPORT" "$@" ;;
  esac
}
appdb() { MYSQL_PWD="$DBPASS" mysql --protocol=TCP -h "$DBHOST" -P "$DBPORT" -u "$DBUSER" "$@"; }
sq() { local s="${1//\\/\\\\}"; printf '%s' "${s//\'/\\\'}"; }   # escape for a single-quoted SQL literal

server_present() { have mysqld || have mariadbd || [ -x /usr/sbin/mysqld ] || dpkg -s mysql-server >/dev/null 2>&1 || dpkg -s mariadb-server >/dev/null 2>&1; }

find_admin_access() {
  if [ -n "$ADM_PW" ]; then ADM_MODE=pass; adm -e 'SELECT 1' >/dev/null 2>&1 && return 0; fi
  ADM_MODE=sudo;  adm -e 'SELECT 1' >/dev/null 2>&1 && return 0
  ADM_MODE=plain; adm -e 'SELECT 1' >/dev/null 2>&1 && return 0
  if [ -t 0 ]; then
    read -rsp "  MySQL administrator ($ADM_USER) password: " ADM_PW; echo
    ADM_MODE=pass; adm -e 'SELECT 1' >/dev/null 2>&1 && return 0
  fi
  ADM_MODE=""; return 1
}

if [ "$SKIP_DB" -eq 1 ]; then
  step "MySQL database (skipped)"
elif [ -n "$placeholders" ]; then
  step "MySQL database"; fail "skipped: replace the CHANGE_ME database values in application.properties first (a placeholder must never become a real password). Is this the repo copy instead of your edited one?"
elif [ -z "$DB" ] || [ -z "$DBUSER" ] || [ -z "$DBPASS" ]; then
  step "MySQL database"; fail "skipped: fix the database settings above first"
else
  step "MySQL server"
  if ! server_present; then
    if [ "$INSTALL_MYSQL" -eq 1 ]; then
      echo "  installing mysql-server ..."
      $SUDO apt-get update -qq && $SUDO apt-get install -y -qq mysql-server >/dev/null && ok "mysql-server installed" || fail "mysql-server install failed"
    else fail "no MySQL server installed on this machine (re-run with --install-mysql, or point database.url at another host)"; fi
  fi
  if have mysql && ! find_admin_access 2>/dev/null; then
    if have systemctl; then $SUDO systemctl start mysql 2>/dev/null || $SUDO systemctl start mysqld 2>/dev/null || $SUDO systemctl start mariadb 2>/dev/null; sleep 3; fi
    find_admin_access 2>/dev/null || true
  fi
  if [ -z "$ADM_MODE" ]; then
    fail "cannot log in to MySQL as administrator (set MYSQL_ADMIN_USER / MYSQL_ADMIN_PASSWORD, or run in a terminal to be asked)"
  else
    ver="$(adm -N -B -e 'SELECT VERSION()' 2>/dev/null)"
    ok "administrator access ($ADM_MODE login), server $ver"
    if [[ "$ver" == *MariaDB* ]]; then warn "this is MariaDB; the app is built for MySQL 8 (Connector/J 8 + Hibernate MySQLDialect). It often works, but MySQL 8 is the tested target"; fi

    step "Database and user"
    adm -e "CREATE DATABASE IF NOT EXISTS \`$DB\` CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci" 2>/dev/null \
      && ok "database '$DB' exists (created if it was missing)" || fail "could not create database '$DB'"

    if appdb -N -B -e 'SELECT 1' "$DB" >/dev/null 2>&1; then
      ok "'$DBUSER' can already log in with the password in application.properties; user left unchanged"
    else
      pw="$(sq "$DBPASS")"
      SQL="CREATE USER IF NOT EXISTS '$DBUSER'@'localhost' IDENTIFIED BY '$pw';
CREATE USER IF NOT EXISTS '$DBUSER'@'127.0.0.1' IDENTIFIED BY '$pw';
ALTER USER '$DBUSER'@'localhost' IDENTIFIED BY '$pw';
ALTER USER '$DBUSER'@'127.0.0.1' IDENTIFIED BY '$pw';
GRANT ALL PRIVILEGES ON \`$DB\`.* TO '$DBUSER'@'localhost';
GRANT ALL PRIVILEGES ON \`$DB\`.* TO '$DBUSER'@'127.0.0.1';
FLUSH PRIVILEGES;"
      if printf '%s\n' "$SQL" | adm 2>/tmp/.distco-sql.err; then
        ok "user '$DBUSER' created/updated to match application.properties, with all privileges on '$DB' only"
      else
        fail "creating the user failed: $(head -c 300 /tmp/.distco-sql.err | tr '\n' ' ') (a MySQL 8 password policy may reject a weak password)"
      fi
      rm -f /tmp/.distco-sql.err
    fi

    step "Connection test (same way the app connects: TCP, application user)"
    if appdb -N -B -e 'SELECT 1' "$DB" >/dev/null 2>&1; then
      ok "login as '$DBUSER' to '$DB' works"
      n="$(appdb -N -B -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='$DB'" 2>/dev/null)"
      if [ "${n:-0}" -gt 0 ]; then ok "database already holds $n tables: left untouched (hibernate.hbm2ddl=update only adds what is missing)"
      else ok "database is empty: Hibernate creates the tables on the first start (hibernate.hbm2ddl=update)"; fi
      sp="$(appdb -N -B -e "SELECT ST_AsText(ST_GeomFromText('POINT(1 2)'))" 2>/dev/null)"
      [ "$sp" = "POINT(1 2)" ] && ok "spatial functions work (needed by GeoPolygon)" || warn "spatial functions unavailable on this server"
      cs="$(appdb -N -B -e "SELECT default_character_set_name FROM information_schema.schemata WHERE schema_name='$DB'" 2>/dev/null)"
      case "$cs" in utf8mb4|utf8mb3|utf8) ok "database character set: $cs" ;; *) warn "database character set is '$cs'; utf8mb4 recommended" ;; esac
    else fail "login as '$DBUSER' to '$DB' still fails"; fi
  fi
fi

# ---------------------------------------------------------------------------------------------------------------
step "Data folders"
if [ -n "$DATADIR" ]; then
  if mkdir -p "$DATADIR/lucene" "$DATADIR/export" 2>/dev/null && [ -w "$DATADIR" ]; then
    ok "$DATADIR (with lucene/ and export/) exists and is writable by $(id -un)"
    echo "        Tomcat must be able to write there too: if it runs as another user, e.g.  sudo chown -R tomcat: '$DATADIR'"
  else
    fail "cannot create $DATADIR as $(id -un). Re-run with  --datadir \"\$HOME/distco-data\"  (or create the folder with sudo and give Tomcat's user access)"
  fi
fi

# ---------------------------------------------------------------------------------------------------------------
probe() { timeout 2 bash -c "exec 3<>/dev/tcp/$1/$2" 2>/dev/null; }
step "Outside services (warnings only)"
sms="$(prop smssender.url)"; shp="${sms#*://}"; shp="${shp%%/*}"; sh="${shp%%:*}"; sp_="${shp##*:}"; [ "$sh" = "$shp" ] && sp_=80
if [ -n "$sms" ]; then probe "$sh" "$sp_" && ok "SMS gateway reachable at $sh:$sp_" || warn "nothing listening at $sh:$sp_ (SMS gateway from smssender.url): SMS sending will fail until it is up"; fi
ldap="$(prop auth.ldap.uri)"; if [ -n "$ldap" ]; then lhp="${ldap#*://}"; lhp="${lhp%%/*}"; lh="${lhp%%:*}"; lp="${lhp##*:}"
  probe "$lh" "$lp" && ok "LDAP reachable at $lh:$lp" || warn "nothing listening at $lh:$lp (auth.ldap.uri): LDAP login/import will fail; auth.automaticImport=$(prop auth.automaticImport)"; fi

install_tomcat() {
  local base="${TOMCAT_MIRROR:-https://dlcdn.apache.org/tomcat/tomcat-11}" dest="$HOME/tomcat11" tmp idx ver tgz
  if [ -e "$dest" ]; then ok "$dest already exists: not touching it"; return; fi
  have curl || { fail "curl is needed to download Tomcat"; return; }
  [[ "$TPORT" =~ ^[0-9]+$ ]] || { fail "--tomcat-port must be a number"; return; }
  if probe 127.0.0.1 "$TPORT"; then warn "something already listens on port $TPORT; pass --tomcat-port with a free port"; fi
  idx="$(curl -fsS "$base/")" || { fail "cannot reach $base"; return; }
  ver="$(printf '%s' "$idx" | grep -oE 'v11\.[0-9]+\.[0-9]+' | sort -uV | tail -1)"
  [ -n "$ver" ] || { fail "could not find a Tomcat 11 release at $base"; return; }
  tgz="apache-tomcat-${ver#v}.tar.gz"; tmp="$(mktemp -d)"
  echo "  downloading Tomcat ${ver#v} ..."
  if ! curl -fsSL -o "$tmp/$tgz" "$base/$ver/bin/$tgz" || ! curl -fsSL -o "$tmp/$tgz.sha512" "$base/$ver/bin/$tgz.sha512"; then rm -rf "$tmp"; fail "download failed"; return; fi
  if ! (cd "$tmp" && sha512sum -c "$tgz.sha512" >/dev/null 2>&1); then rm -rf "$tmp"; fail "checksum of $tgz does not match: not installing"; return; fi
  ok "checksum verified"
  tar xzf "$tmp/$tgz" -C "$tmp" && mv "$tmp/apache-tomcat-${ver#v}" "$dest" && rm -rf "$tmp" || { fail "unpacking failed"; return; }
  chmod +x "$dest"/bin/*.sh
  sed -i "s/<Server port=\"8005\"/<Server port=\"$((TPORT + 100))\"/; s/<Connector port=\"8080\"/<Connector port=\"$TPORT\"/" "$dest/conf/server.xml"
  grep -q "port=\"$TPORT\"" "$dest/conf/server.xml" && ok "Tomcat ${ver#v} installed in $dest, HTTP port $TPORT, shutdown port $((TPORT + 100))" || fail "installed, but could not set the HTTP port in conf/server.xml"
}
step "Tomcat"
[ "$INSTALL_TOMCAT" -eq 1 ] && install_tomcat
found=0; good=0
for d in "${CATALINA_HOME:-}" /opt/tomcat* /opt/apache-tomcat* /usr/share/tomcat1* /var/lib/tomcat1* "$HOME"/apache-tomcat* "$HOME"/tomcat*; do
  [ -n "$d" ] && [ -f "$d/lib/catalina.jar" ] || continue
  v="$(java -cp "$d/lib/catalina.jar" org.apache.catalina.util.ServerInfo 2>/dev/null | sed -n 's/^Server number: *//p')"
  found=1
  case "$v" in 10.1.*|11.*|1[2-9].*) ok "$d  (Tomcat $v)"; good=1 ;; *) warn "$d  (Tomcat ${v:-?}): too old for the API (needs Tomcat 10.1+, Jakarta). Leave it for javax apps such as Cyclos; use a second Tomcat for Distco" ;; esac
done
[ "$found" -eq 1 ] || warn "no Tomcat found in the usual places; set CATALINA_HOME"
[ "$good" -eq 1 ] || warn "no Tomcat 10.1+ found: re-run with --install-tomcat (installs Tomcat 11 into ~/tomcat11 on port $TPORT)"

# ---------------------------------------------------------------------------------------------------------------
step "Build"
tc_jar="$(ls "$HOME"/.m2/repository/com/techducat/techducat-common/1.0-SNAPSHOT/techducat-common-*.jar 2>/dev/null | head -1)"
tc_failed=0
if [ -n "$TDU" ]; then
  if [ ! -f "$TDU/techducat-common/pom.xml" ]; then
    fail "$TDU/techducat-common/pom.xml not found: pass the real folder of your techducat-util checkout (find ~ -maxdepth 3 -type d -name techducat-util)"; tc_failed=1
  else
    echo "  running prepare-techducat-common.sh on $TDU ..."
    if "$REPO/tools/prepare-techducat-common.sh" "$TDU"; then ok "techducat-common built and installed"; tc_jar="$(ls "$HOME"/.m2/repository/com/techducat/techducat-common/1.0-SNAPSHOT/techducat-common-*.jar 2>/dev/null | head -1)"
    else fail "techducat-common build failed (output above)"; tc_failed=1; fi
  fi
fi
if [ -n "$tc_jar" ] && [ "$tc_failed" -eq 0 ] && have unzip; then   # an old javax-based build in ~/.m2 would break the Distco build
  cls="$(unzip -p "$tc_jar" com/techducat/entity/Personnel.class 2>/dev/null | tr -c '[:print:]' ' ')"
  if [ -n "$cls" ] && echo "$cls" | grep -q 'javax/persistence' && ! echo "$cls" | grep -q 'jakarta/persistence'; then
    fail "the techducat-common in ~/.m2 is an old javax build ($(basename "$tc_jar")): rebuild it with --techducat-util"; tc_failed=1
  fi
fi
if [ -z "$tc_jar" ]; then warn "techducat-common is not in ~/.m2 yet: run  tools/prepare-techducat-common.sh /path/to/techducat-util  (or pass --techducat-util)"
elif [ -z "$TDU" ] && [ "$tc_failed" -eq 0 ]; then ok "techducat-common found in ~/.m2 ($(date -r "$tc_jar" +%F))"; fi
if [ "$BUILD" -eq 1 ]; then
  if [ -z "$tc_jar" ] || [ "$tc_failed" -ne 0 ]; then fail "not building: techducat-common is missing or failed (see above)"
  else
    echo "  mvn package ..."
    if (cd "$REPO" && mvn -q package); then ok "built $REPO/distco-api/target/distcow.war"; else fail "mvn package failed (output above)"; fi
  fi
fi

# ---------------------------------------------------------------------------------------------------------------
if [ "$INSPECT" -eq 1 ]; then
  step "Schema inspection"
  if [ -z "$DB" ]; then fail "no database configured"
  elif ! appdb -N -B -e 'SELECT 1' "$DB" >/dev/null 2>&1; then
    fail "cannot log in as '$DBUSER' to '$DB' with the settings in application.properties (run the script without --skip-db to repair the user)"
  else
    out="$HOME/distco-schema.txt"; : > "$out"; chmod 600 "$out"
    tables="$(appdb -N -B -e "SHOW TABLES" "$DB" 2>/dev/null)"
    if [ -z "$tables" ]; then warn "no tables yet: start the app once so Hibernate creates them, then re-run with --inspect"
    else
      echo "$tables" | wc -l | xargs -I{} echo "  {} tables in $DB"
      for t in $(echo "$tables" | grep -iE 'user|role|supervisor|preference|lookup'); do
        echo "-- $t ($(appdb -N -B -e "SELECT COUNT(*) FROM \`$t\`" "$DB" 2>/dev/null) rows)" >> "$out"
        appdb -N -B -e "SHOW CREATE TABLE \`$t\`\\G" "$DB" 2>/dev/null | sed 's/\\n/\n/g' >> "$out"; echo >> "$out"
      done
      ok "table definitions (no row data) written to $out"
    fi
  fi
fi

# ---------------------------------------------------------------------------------------------------------------
printf '\n== Summary: %d ok, %d warnings, %d failed\n' "$OK" "$WARN" "$FAIL"
if [ "$FAIL" -eq 0 ]; then
  echo "Next:"
  [ "$BUILD" -eq 1 ] || echo "  tools/setup-environment.sh --build     # or: mvn package"
  echo "  copy distco-api/target/distcow.war to Tomcat's webapps/ and start Tomcat"
  echo "  after the first start:  tools/setup-environment.sh --inspect   (shows the generated user/role tables)"
fi
exit $(( FAIL > 0 ))
