#!/bin/bash
set -e

APP_NAME="ibedc-enterprise"
EAR_DIR="ibedc-ear"
EAR_FILE="$EAR_DIR/target/${APP_NAME}.ear"
OUTPUT_DIR="$EAR_DIR/target/${APP_NAME}-jakarta"
TRANSFORMER_JAR="$HOME/transformer-src/org.eclipse.transformer.cli/target/org.eclipse.transformer.cli-1.1.0-SNAPSHOT-distribution.jar"
GLASSFISH_HOME="$HOME/glassfish7"
DOMAIN="domain1"

echo "📦 Using Transformer JAR: $TRANSFORMER_JAR"

# === Build EAR ===
echo "🔨 Building EAR..."
mvn clean install -DskipTests

# === Convert javax.* → jakarta.* ===
echo "🔄 Converting EAR from javax.* to jakarta.*..."
mkdir -p "$OUTPUT_DIR"

# Call TransformerCLI explicitly (not java -jar)
java -cp "$TRANSFORMER_JAR" org.eclipse.transformer.cli.TransformerCLI \
  --jakarta \
  "$EAR_FILE" \
  "$OUTPUT_DIR"

if [ $? -ne 0 ]; then
    echo "❌ Jakarta transformation failed."
    exit 1
fi

# === Locate converted EAR ===
CONVERTED_EAR=$(find "$OUTPUT_DIR" -type f -name "*.ear" | head -n 1)
if [ -z "$CONVERTED_EAR" ]; then
    CONVERTED_EAR="${OUTPUT_DIR}/${APP_NAME}-jakarta.ear"
    cd "$OUTPUT_DIR"
    zip -r "$CONVERTED_EAR" . >/dev/null
    cd - >/dev/null
fi

echo "✅ Converted EAR ready at: $CONVERTED_EAR"

# === Deploy to GlassFish ===
if [ ! -d "$GLASSFISH_HOME" ]; then
    echo "⚠️ GlassFish 7 not found at $GLASSFISH_HOME, skipping deployment."
    exit 0
fi

echo "🚀 Deploying to GlassFish 7..."
"$GLASSFISH_HOME/bin/asadmin" start-domain "$DOMAIN" || true
"$GLASSFISH_HOME/bin/asadmin" undeploy "$APP_NAME" || true
"$GLASSFISH_HOME/bin/asadmin" deploy --force=true "$CONVERTED_EAR"

echo "🎉 Deployment completed successfully."

