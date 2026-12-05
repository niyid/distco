#!/usr/bin/env bash
# redeploy.sh - build the WAR, redeploy it to Tomcat 11 (default ~/tomcat11), wait for the API and show the first errors.
#
# Usage:  tools/redeploy.sh [--no-build]
#   CATALINA_HOME=/path/to/tomcat   use another Tomcat (default: ~/tomcat11)
# Do not press Ctrl+C while it builds: a cancelled build leaves no WAR (the first build takes a few minutes).
set -uo pipefail
REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TC="${CATALINA_HOME:-$HOME/tomcat11}"
WAR="$REPO/distco-api/target/distcow.war"
LOG="$TC/logs/catalina.out"
[ -x "$TC/bin/startup.sh" ] || { echo "ERROR: no Tomcat at $TC (run tools/setup-environment.sh --install-tomcat, or set CATALINA_HOME)" >&2; exit 1; }
PORT="$(sed -n 's/.*<Connector port="\([0-9]*\)" protocol="HTTP.*/\1/p' "$TC/conf/server.xml" | head -1)"; PORT="${PORT:-8081}"
export CATALINA_HOME="$TC" CATALINA_BASE="$TC"

if [ "${1:-}" != "--no-build" ]; then
  echo "== Building (about 1-5 minutes; do not press Ctrl+C) ..."
  ( cd "$REPO" && mvn -B -ntp package 2>&1 | tee /tmp/distco-build.log | grep -E "Building |BUILD|ERROR" ) 
  if ! grep -q "BUILD SUCCESS" /tmp/distco-build.log; then
    echo "BUILD FAILED: full output in /tmp/distco-build.log. Send me the lines from the first ERROR onward:"; grep -n "ERROR" /tmp/distco-build.log | head -25; exit 1
  fi
fi
[ -f "$WAR" ] || { echo "ERROR: $WAR does not exist; build first" >&2; exit 1; }

echo "== Stopping Tomcat ($TC, port $PORT) ..."
"$TC/bin/shutdown.sh" >/dev/null 2>&1
for _ in $(seq 1 30); do timeout 1 bash -c "exec 3<>/dev/tcp/127.0.0.1/$PORT" 2>/dev/null || break; sleep 1; done
rm -rf "$TC/webapps/distcow" "$TC/webapps/distcow.war"
: > "$LOG"
cp "$WAR" "$TC/webapps/distcow.war"
echo "== Starting Tomcat ..."
"$TC/bin/startup.sh" >/dev/null 2>&1

echo "== Waiting for http://localhost:$PORT/distcow/api/v1/ping (up to 3 minutes) ..."
up=0
for _ in $(seq 1 90); do
  r="$(curl -s -m 3 "http://localhost:$PORT/distcow/api/v1/ping" 2>/dev/null)"
  if echo "$r" | grep -q '"ok"'; then up=1; break; fi
  grep -q "startup failed due to previous errors" "$LOG" 2>/dev/null && break
  sleep 2
done
if [ "$up" -eq 1 ]; then
  echo "UP: $r"
else
  echo "NOT UP. Last reply: $(echo "$r" | head -c 160)"
fi
echo "== First errors in $LOG:"
grep -nE "SEVERE|ERROR|Exception|Caused by" "$LOG" | head -40
[ "$up" -eq 1 ]
