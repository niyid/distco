#!/bin/bash
set -e

ROOTS=(
  "$HOME/git/ibedc-app"
  "$HOME/git/techducat-util"
)

MODERN_JAVA_VERSION="17"
MODERN_SERVLET_VERSION="6.0.0"
MODERN_STRUTS_VERSION="6.3.0"

update_pom() {
  local pom="$1"
  echo "🔄 Modernizing: $pom"

  cp "$pom" "$pom.bak"

  # Replace common obsolete dependencies with modern ones
  sed -i 's#javax.servlet#jakarta.servlet#g' "$pom"
  sed -i 's#servlet-api#jakarta.servlet-api#g' "$pom"
  sed -i 's#<version>2\.5</version>#<version>6.0.0</version>#g' "$pom"
  sed -i 's#<version>1\.3\.[0-9]*</version>#<version>6.3.0</version>#g' "$pom"
  sed -i 's#commons-lang#org.apache.commons:commons-lang3:3.14.0#g' "$pom"
  sed -i 's#commons-logging#org.slf4j:slf4j-api:2.0.16#g' "$pom"

  # Add compiler properties if missing
  if ! grep -q "<maven.compiler.source>" "$pom"; then
    sed -i "/<properties>/a \        <maven.compiler.source>${MODERN_JAVA_VERSION}</maven.compiler.source>\n        <maven.compiler.target>${MODERN_JAVA_VERSION}</maven.compiler.target>" "$pom"
  fi

  # Replace deprecated logging
  if grep -q "log4j" "$pom"; then
    echo "  ⚠️ Replacing Log4J with SLF4J + Logback"
    sed -i '/log4j/d' "$pom"
    sed -i '/<\/dependencies>/i \
        <dependency>\n\
            <groupId>org.slf4j</groupId>\n\
            <artifactId>slf4j-api</artifactId>\n\
            <version>2.0.16</version>\n\
        </dependency>\n\
        <dependency>\n\
            <groupId>ch.qos.logback</groupId>\n\
            <artifactId>logback-classic</artifactId>\n\
            <version>1.5.6</version>\n\
        </dependency>' "$pom"
  fi

  # Ensure UTF-8 encoding
  if ! grep -q "<project.build.sourceEncoding>" "$pom"; then
    sed -i "/<properties>/a \        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>" "$pom"
  fi
}

for base in "${ROOTS[@]}"; do
  echo "🔍 Searching for Maven projects in $base..."
  find "$base" -name "pom.xml" | while read -r pom; do
    update_pom "$pom"
  done
done

echo "✅ All Maven POMs modernized across ibedc-app and techducat-util."

