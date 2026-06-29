#!/bin/bash
set -e

# === CONFIGURATION ===
TRANSFORMER_VERSION="0.7.5"
TRANSFORMER_URL="https://repo1.maven.org/maven2/org/eclipse/transformer/org.eclipse.transformer.cli/${TRANSFORMER_VERSION}/org.eclipse.transformer.cli-${TRANSFORMER_VERSION}-shaded.jar"
TRANSFORMER_JAR="$HOME/transformer.jar"

echo "🔹 Jakarta Migration Script for GlassFish / Jakarta EE 10+"
echo "----------------------------------------------------------"

# === Step 1: Safety backup ===
BACKUP_DIR="backup_before_jakarta_$(date +%Y%m%d_%H%M%S)"
echo "📦 Creating backup at: $BACKUP_DIR"
mkdir -p "$BACKUP_DIR"
tar czf "$BACKUP_DIR/project_backup.tgz" .

# === Step 2: Download Eclipse Transformer if missing ===
if [ ! -f "$TRANSFORMER_JAR" ]; then
  echo "⬇️  Downloading Eclipse Transformer CLI..."
  wget -q "$TRANSFORMER_URL" -O "$TRANSFORMER_JAR" || {
    echo "❌ Failed to download transformer from Maven Central"
    exit 1
  }
fi

# === Step 3: Convert Java sources (javax → jakarta) ===
echo "🔁 Updating import statements in Java and JSP/XML files..."

find . -type f -name "*.java" -exec sed -i \
  -e 's/import javax\.persistence\./import jakarta.persistence./g' \
  -e 's/import javax\.servlet\./import jakarta.servlet./g' \
  -e 's/import javax\.ejb\./import jakarta.ejb./g' \
  -e 's/import javax\.annotation\./import jakarta.annotation./g' \
  {} +

find . -type f -name "*.jsp" -exec sed -i \
  -e 's/javax\.servlet\./jakarta.servlet./g' \
  -e 's/javax\.jsp\./jakarta.jsp./g' \
  {} +

find . -type f -name "*.xml" -exec sed -i \
  -e 's/javax\.servlet\./jakarta.servlet./g' \
  -e 's/javax\.ejb\./jakarta.ejb./g' \
  {} +

# === Step 4: Update Maven dependencies ===
echo "🔧 Updating Maven POM dependencies..."

find . -type f -name "pom.xml" -exec sed -i \
  -e 's#<groupId>javax\.persistence</groupId>#<groupId>jakarta.persistence</groupId>#g' \
  -e 's#<artifactId>javax\.persistence\-api</artifactId>#<artifactId>jakarta.persistence-api</artifactId>#g' \
  -e 's#<groupId>javax\.servlet</groupId>#<groupId>jakarta.servlet</groupId>#g' \
  -e 's#<artifactId>javax\.servlet\-api</artifactId>#<artifactId>jakarta.servlet-api</artifactId>#g' \
  -e 's#<groupId>javax\.annotation</groupId>#<groupId>jakarta.annotation</groupId>#g' \
  -e 's#<artifactId>javax\.annotation\-api</artifactId>#<artifactId>jakarta.annotation-api</artifactId>#g' \
  {} +

# === Step 5: Rebuild Maven ===
echo "⚙️  Running Maven clean package..."
mvn clean package -DskipTests

# === Step 6: Apply Eclipse Transformer to built artifacts ===
echo "🧩 Transforming built EAR/WAR files for Jakarta compatibility..."
for FILE in $(find target -type f \( -name "*.ear" -o -name "*.war" \)); do
  echo "   - Transforming: $FILE"
  java -jar "$TRANSFORMER_JAR" \
    --source "$FILE" \
    --target "${FILE%.ear}-jakarta.ear" \
    --target "${FILE%.war}-jakarta.war" || echo "⚠️ Transformer failed on $FILE"
done

echo "✅ Migration complete!"
echo "📁 Backup stored in: $BACKUP_DIR"
echo "📦 Transformed artifacts located in: target/*-jakarta.ear or target/*-jakarta.war"

