#!/bin/bash
# fix_maven_sources.sh
# Recursively fix Eclipse-style source folders to Maven-standard layout

set -e

ROOT_DIR="${1:-$(pwd)}"

echo "Scanning projects under: $ROOT_DIR"

find "$ROOT_DIR" -type d -name src | while read -r SRC_DIR; do
    # Skip if src/main/java already exists
    if [ -d "$SRC_DIR/main/java" ]; then
        echo "Skipping $SRC_DIR (already has src/main/java)"
        continue
    fi

    # Check if src contains any .java files or package directories
    if find "$SRC_DIR" -maxdepth 1 -type d | grep -q '.'; then
        echo "Fixing $SRC_DIR"

        # Create Maven folder structure
        mkdir -p "$SRC_DIR/main/java"

        # Move all directories (packages) into src/main/java
        for PACKAGE_DIR in "$SRC_DIR"/*; do
            # Skip META-INF and the new main directory
            BASENAME=$(basename "$PACKAGE_DIR")
            if [[ "$BASENAME" != "META-INF" && "$BASENAME" != "main" ]]; then
                mv "$PACKAGE_DIR" "$SRC_DIR/main/java/"
                echo "Moved $PACKAGE_DIR -> $SRC_DIR/main/java/$BASENAME"
            fi
        done
    fi
done

echo "Done. All Eclipse-style src folders are now Maven-compliant."

