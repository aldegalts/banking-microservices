#!/bin/sh
# Maven Wrapper script for Unix/macOS/Git Bash
# Downloads Maven if needed and runs it

set -e

MAVEN_WRAPPER_JAR=".mvn/wrapper/maven-wrapper.jar"
MAVEN_WRAPPER_PROPERTIES=".mvn/wrapper/maven-wrapper.properties"

# Find project base dir
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

if [ -f "$MAVEN_WRAPPER_PROPERTIES" ]; then
    MAVEN_HOME="$HOME/.m2/wrapper/dists"
    DIST_URL=$(grep 'distributionUrl' "$MAVEN_WRAPPER_PROPERTIES" | cut -d'=' -f2-)
    DIST_NAME=$(basename "$DIST_URL" .zip)
    MAVEN_DIR="$MAVEN_HOME/$DIST_NAME"

    if [ ! -d "$MAVEN_DIR" ]; then
        echo "Downloading Maven from $DIST_URL..."
        mkdir -p "$MAVEN_DIR"
        curl -sL "$DIST_URL" -o "$MAVEN_DIR/maven.zip"
        unzip -q "$MAVEN_DIR/maven.zip" -d "$MAVEN_DIR"
        rm "$MAVEN_DIR/maven.zip"
    fi

    MVN_CMD=$(find "$MAVEN_DIR" -name "mvn" -path "*/bin/mvn" | head -1)
    exec "$MVN_CMD" "$@"
else
    echo "Maven wrapper properties not found!"
    exit 1
fi
