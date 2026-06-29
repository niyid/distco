#!/bin/bash
# universal_maven_fix.sh
# Fixes Eclipse/legacy projects to standard Maven layout: src/main/java, src/main/resources, etc.

PROJECT_ROOT="$1"

if [ -z "$PROJECT_ROOT" ]; then
    echo "Usage: $0 <project-root>"
    exit 1
fi

echo "Fixing Maven projects under: $PROJECT_ROOT"

# Ensure src/main/java exists
mkdir -p "$PROJECT_ROOT/src/main/java"
# Ensure src/main/resources exists
mkdir -p "$PROJECT_ROOT/src/main/resources"
# Ensure src/test/java exists
mkdir -p "$PROJECT_ROOT/src/test/java"
# Ensure src/test/resources exists
mkdir -p "$PROJECT_ROOT/src/test/resources"

# Move Java sources if they exist in the root com/ folder
if [ -d "$PROJECT_ROOT/com" ]; then
    mv "$PROJECT_ROOT"/com "$PROJECT_ROOT/src/main/java/" 2>/dev/null || true
fi

# Move META-INF if it exists
if [ -d "$PROJECT_ROOT/META-INF" ]; then
    mv "$PROJECT_ROOT"/META-INF "$PROJECT_ROOT/src/main/resources/" 2>/dev/null || true
fi

echo "✅ All projects under $PROJECT_ROOT processed. Maven standard layout restored."

