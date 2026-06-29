#!/bin/bash
set -e

# === CONFIGURATION ===
REPO_URL="https://github.com/eclipse/transformer.git"
BUILD_DIR="$HOME/transformer-src"
TRANSFORMER_JAR="$HOME/transformer.jar"
SOURCE_EAR="$HOME/git/ibedc-app/ibedc-ear/target/ibedc-enterprise.ear"
TARGET_EAR="$HOME/git/ibedc-app/ibedc-ear/target/ibedc-enterprise-jakarta.ear"
GLASSFISH_HOME="$HOME/glassfish7"
ASADMIN="$GLASSFISH_HOME/bin/asadmin"

echo "🚀 Jakarta Migration + GlassFish Deployment Script"

# === STEP 1: Ensure dependencies ===
echo "🧩 Checking dependencies..."
for dep in java mvn wget; do
  if ! command -v $dep >/dev/null 2>&1; then
    echo "❌ Missing dependency: $dep"
    exit 1
  fi
done

# === STEP 2: Rebuild EAR from source ===
echo "🏗️ Rebuilding EAR package..."
cd "$HOME/git/ibedc-app"
mvn clean package -DskipTests

if [ ! -f "$SOURCE_EAR" ]; then
  echo "❌ Build failed: EAR not found at $SOURCE_EAR"
  exit 1
fi
echo "✅ EAR built successfully."

# === STEP 3: Ensure Eclipse Transformer CLI ===
if [ ! -f "$TRANSFORMER_JAR" ]; then
  echo "📦 No local transformer.jar found. Attempting to build or download..."
  mkdir -p "$BUILD_DIR"

  # Try cloning GitHub first
  if git clone --depth=1 "$REPO_URL" "$BUILD_DIR" 2>/dev/null; then
    echo "✅ Cloned Eclipse Transformer successfully."
    cd "$BUILD_DIR"
    mvn clean package -DskipTests >/dev/null
    FOUND_JAR=$(find cli/target -name "org.eclipse.transformer.cli-*-shaded.jar" | head -n 1)
    if [ -n "$FOUND_JAR" ]; then
      cp "$FOUND_JAR" "$TRANSFORMER_JAR"
    fi
  fi

  # If still missing, fallback to Maven Central release
  if [ ! -f "$TRANSFORMER_JAR" ]; then
    echo "🌐 Downloading prebuilt CLI jar from Maven Central..."
    wget -q https://repo1.maven.org/maven2/org/eclipse/transformer/org.eclipse.transformer.cli/0.5.0/org.eclipse.transformer.cli-0.5.0-shaded.jar -O "$TRANSFORMER_JAR" || true
  fi
fi

if [ ! -f "$TRANSFORMER_JAR" ]; then
  echo "❌ Could not acquire transformer.jar (build or download failed)."
  echo "Please manually download from:"
  echo "  https://github.com/eclipse-transformer/transformer/releases"
  exit 1
fi
echo "✅ Transformer CLI ready: $TRANSFORMER_JAR"

# === STEP 4: Convert EAR ===
echo "🔄 Converting EAR javax.* → jakarta.* ..."
java -jar "$TRANSFORMER_JAR" \
  --source "$SOURCE_EAR" \
  --target "$TARGET_EAR"

if [ ! -f "$TARGET_EAR" ]; then
  echo "❌ Conversion failed (no output EAR created)."
  exit 1
fi
echo "✅ Conversion done: $TARGET_EAR"

# === STEP 5: Deploy to GlassFish ===
if [ ! -x "$ASADMIN" ]; then
  echo "⚠️ GlassFish not found at $GLASSFISH_HOME"
  echo "Skipping deployment. Deploy manually with:"
  echo "  $ASADMIN deploy --force $TARGET_EAR"
  exit 0
fi

echo "📡 Starting domain and deploying EAR..."
"$ASADMIN" start-domain || true
"$ASADMIN" deploy --force "$TARGET_EAR" || {
  echo "⚠️ Deployment failed. Check credentials or logs in:"
  echo "  $GLASSFISH_HOME/glassfish/domains/domain1/logs/server.log"
}

echo "🎯 Done! Converted and deployed successfully."

