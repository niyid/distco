#!/bin/bash
# convert_and_build.sh
# Converts projects to Jakarta EE and builds all modules

set -e

# Correct transformer JAR path
TRANSFORMER_JAR="$HOME/transformer-src/org.eclipse.transformer.cli/target/org.eclipse.transformer.cli-1.1.0-SNAPSHOT-shaded.jar"

# List of modules (use folder names only, no spaces)
MODULES=("ibedc-common" "ibedc-domain" "ibedc-web-admin" "ibedc-web-cbt" "ibedc-web-mobile")

for MODULE in "${MODULES[@]}"; do
    if [ ! -d "$MODULE/src/main/java" ]; then
        echo "Maven structure missing in $MODULE. Running universal_maven_fix.sh..."
        ./universal_maven_fix.sh "$MODULE"
    fi
done

echo "Converting ibedc-common to Jakarta EE..."

if [ ! -f "$TRANSFORMER_JAR" ]; then
    echo "Error: Transformer JAR not found at $TRANSFORMER_JAR"
    exit 1
fi

java -jar "$TRANSFORMER_JAR" \
    ibedc-common/src/main/java \
    ibedc-common/target/jakarta \
    -tr "$HOME/transformer-src/org.eclipse.transformer.jakarta/src/main/resources/org/eclipse/transformer/jakarta/jakarta-renames.properties"

echo "✅ Conversion complete. Building EAR..."

# Build all modules
mvn clean install

