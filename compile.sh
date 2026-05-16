#!/bin/bash
# ─────────────────────────────────────────────────────────────────
#  compile.sh — Compile et lance le Lecteur de Coran v2.0 (JavaFX)
#  Usage: chmod +x compile.sh && ./compile.sh
# ─────────────────────────────────────────────────────────────────

set -e

SRC="src"
OUT="out"
RES="resources"

# ── Detect JavaFX ──────────────────────────────────────────────
if [ -z "$JAVAFX_HOME" ]; then
    # Try common locations
    for d in \
        "$HOME/.local/lib/javafx-sdk-21/lib" \
        "/usr/local/lib/javafx-sdk-21/lib" \
        "/opt/javafx-sdk-21/lib" \
        "lib"; do
        if [ -f "$d/javafx.controls.jar" ]; then
            JAVAFX_LIB="$d"
            break
        fi
    done
else
    JAVAFX_LIB="$JAVAFX_HOME/lib"
fi

if [ -z "$JAVAFX_LIB" ]; then
    echo "❌  JavaFX non trouvé. Placez le SDK JavaFX dans lib/ ou définissez JAVAFX_HOME."
    echo "    Téléchargez sur : https://gluonhq.com/products/javafx/"
    exit 1
fi

MODULE_PATH="$JAVAFX_LIB"
ADDS="--add-modules javafx.controls,javafx.fxml"

echo "🔨  Compilation des sources..."
mkdir -p "$OUT"

# Compile Java files
javac $ADDS \
      --module-path "$MODULE_PATH" \
      -d "$OUT" \
      $(find "$SRC" -name "*.java")

echo "✅  Compilation réussie !"

# Copy resources
echo "📦  Copie des ressources..."
cp -r "$RES"/* "$OUT"/ 2>/dev/null || true
# Also copy FXML and CSS into out/
find "$SRC" -name "*.fxml" -exec cp {} "$OUT/quran/" \; 2>/dev/null || true
find "$SRC" -name "*.css"  -exec bash -c 'mkdir -p "$1/quran/style" && cp "$2" "$1/quran/style/"' _ "$OUT" {} \; 2>/dev/null || true

echo ""
echo "▶️   Lancement de Lecteur de Coran v2.0..."
echo ""

java $ADDS \
     --module-path "$MODULE_PATH" \
     -cp "$OUT" \
     quran.MainApp