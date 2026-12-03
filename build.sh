#!/bin/bash
# Builds Patchbay Xtended into build/:
#   build/launcher.jar                              the app itself (Java 21, Swing)
#   build/Patchbay-Xtended-<xtended>-launcher-<version>-macos.zip     Patchbay Xtended.app
#   build/Patchbay-Xtended-<xtended>-launcher-<version>-linux.tar.gz  patchbay-xtended script + app/launcher.jar
#   build/Patchbay-Xtended-<xtended>-launcher-<version>-windows.zip   Patchbay Xtended.exe + app/launcher.jar
#                                                   (only when MinGW-w64 is installed)
# The nicer macOS disk image is made on a Mac with macos/build-dmg.command, after this script.
set -euo pipefail
cd "$(dirname "$0")"

VERSION=$(sed -n 's/.*String VERSION = "\(.*\)";.*/\1/p' src/PatchbayLauncher.java)
XTENDED=$(sed -n 's/.*String XTENDED = "\(.*\)";.*/\1/p' src/PatchbayLauncher.java)
NAME="Patchbay-Xtended-$XTENDED-launcher-$VERSION"
OUT=build
rm -rf "$OUT"
mkdir -p "$OUT/classes"

echo "Patchbay Xtended $XTENDED (launcher $VERSION)"

# 1. launcher.jar
javac --release 21 -d "$OUT/classes" src/*.java
cp res/icon-128.png res/icon-256.png "$OUT/classes/"
for f in discord.png github.png; do [ -f "res/$f" ] && cp "res/$f" "$OUT/classes/"; done
mkdir -p "$OUT/classes/fonts" && cp res/fonts/* "$OUT/classes/fonts/"
mkdir -p "$OUT/classes/icons" && cp res/icons/*.png "$OUT/classes/icons/"
mkdir -p "$OUT/classes/guide" && cp res/guide/*.md "$OUT/classes/guide/"
cp CHANGELOG.md res/themes.json LICENSE LICENSE-CLASSIC-LOOK "$OUT/classes/"
jar cfm "$OUT/launcher.jar" manifest.txt -C "$OUT/classes" .
echo "  launcher.jar"

# 2. macOS app
APP="$OUT/mac/Patchbay Xtended.app"
mkdir -p "$OUT/mac"
cp -R "macos/app/Patchbay Xtended.app" "$OUT/mac/"
cp "$OUT/launcher.jar" "$APP/Contents/Resources/launcher.jar"
chmod +x "$APP/Contents/MacOS/patchbay-xtended"
(cd "$OUT/mac" && zip -qry -X "../$NAME-macos.zip" "Patchbay Xtended.app")
echo "  $NAME-macos.zip"

# 3. Linux: a folder with the start script, packed as .tar.gz (keeps the script runnable)
LIN="$OUT/linux/Patchbay-Xtended"
mkdir -p "$LIN/app"
cp linux/patchbay-xtended linux/README.txt "$LIN/"
cp res/icon-256.png "$LIN/patchbay-xtended.png"
cp "$OUT/launcher.jar" "$LIN/app/launcher.jar"
chmod 755 "$LIN/patchbay-xtended"
tar -C "$OUT/linux" --owner=0 --group=0 -czf "$OUT/$NAME-linux.tar.gz" Patchbay-Xtended 2>/dev/null \
  || tar -C "$OUT/linux" -czf "$OUT/$NAME-linux.tar.gz" Patchbay-Xtended
echo "  $NAME-linux.tar.gz"

# 4. Windows .exe (cross-compiled with MinGW-w64)
if command -v x86_64-w64-mingw32-gcc >/dev/null 2>&1; then
  WIN="$OUT/win/Patchbay Xtended"
  mkdir -p "$WIN/app"
  (cd windows && x86_64-w64-mingw32-windres resources.rc -O coff -o "../$OUT/win/resources.o")
  x86_64-w64-mingw32-gcc -municode -mwindows -O2 -s windows/launcher.c "$OUT/win/resources.o" -o "$WIN/Patchbay Xtended.exe"
  cp "$OUT/launcher.jar" "$WIN/app/launcher.jar"
  cp windows/README.txt windows/PRZECZYTAJ.txt "$WIN/"
  (cd "$OUT/win" && zip -qr -X "../$NAME-windows.zip" "Patchbay Xtended")
  echo "  $NAME-windows.zip"
else
  echo "  (Windows skipped: x86_64-w64-mingw32-gcc not found)"
fi
