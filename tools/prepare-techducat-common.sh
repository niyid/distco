#!/usr/bin/env bash
# prepare-techducat-common.sh - make your techducat-util checkout buildable on the modern stack and install it into ~/.m2,
# so that `mvn package` in the Distco repo can resolve com.techducat:techducat-common:1.0-SNAPSHOT.
#
# Usage:  tools/prepare-techducat-common.sh /path/to/techducat-util
#
# What it changes (in techducat-common only, nothing is committed): javax.persistence -> jakarta.persistence in
# src/main/java and src/test/java. A scan of the sources found no other javax.* packages that need changing:
# the javax.naming and javax.xml.transform imports are part of the JDK itself.
# techducat-common's own pom already pins Spring 6.1, Hibernate 6.2 and Hibernate Search 6.2.
# Needs: JDK 17+, Maven 3.9+, internet access to Maven Central.
set -euo pipefail
ROOT="${1:?usage: $0 /path/to/techducat-util}"
MOD="$ROOT/techducat-common"
[ -f "$MOD/pom.xml" ] || { echo "ERROR: $MOD/pom.xml not found" >&2; exit 1; }

echo "== files still importing javax.persistence:"
mapfile -t FILES < <(grep -rl 'javax\.persistence' "$MOD/src" --include=*.java || true)
echo "   ${#FILES[@]} files"
if [ "${#FILES[@]}" -gt 0 ]; then
  sed -i 's/javax\.persistence/jakarta.persistence/g' "${FILES[@]}"
  echo "   migrated to jakarta.persistence"
fi
left=$(grep -rn 'import javax\.' "$MOD/src" --include=*.java | grep -vE 'javax\.(naming|xml\.transform)' || true)
[ -z "$left" ] || { echo "== other javax imports still present (review):"; echo "$left" | head -20; }

echo "== building and installing techducat-common (from the module folder, so the repo-root pom, whose artifactId is '.', is not involved)"
cd "$MOD"
mvn -q -DskipTests clean install
echo "OK: com.techducat:techducat-common:1.0-SNAPSHOT installed in ~/.m2"
echo "If the compile fails, the errors are Hibernate 5->6 / Hibernate Search 6 API differences in techducat-common itself;"
echo "send me the first ~40 lines of the output."
