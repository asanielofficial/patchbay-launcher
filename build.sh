#!/bin/bash
# Builds Patchbay Launcher into build/:
#   build/launcher.jar                              the app itself (Java 21, Swing)
#   build/Patchbay-Launcher-<version>-macos.zip     Patchbay Launcher.app
#   build/Patchbay-Launcher-<version>-linux.tar.gz  patchbay-launcher script + app/launcher.jar
#   build/Patchbay-Launcher-<version>-windows.zip   Patchbay Launcher.exe + app/launcher.jar
#                                                   (with MinGW-w64, or clang and lld)
# The nicer macOS disk image is made on a Mac with macos/build-dmg.command, after this script.
set -euo pipefail
cd "$(dirname "$0")"

VERSION=$(sed -n 's/.*VERSION = "\(.*\)";.*/\1/p' src/PatchbayLauncher.java)
OUT=build
rm -rf "$OUT"
mkdir -p "$OUT/classes"

echo "Patchbay Launcher $VERSION"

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
APP="$OUT/mac/Patchbay Launcher.app"
mkdir -p "$OUT/mac"
cp -R "macos/app/Patchbay Launcher.app" "$OUT/mac/"
cp "$OUT/launcher.jar" "$APP/Contents/Resources/launcher.jar"
chmod +x "$APP/Contents/MacOS/patchbay-launcher"
(cd "$OUT/mac" && zip -qry -X "../Patchbay-Launcher-$VERSION-macos.zip" "Patchbay Launcher.app")
echo "  Patchbay-Launcher-$VERSION-macos.zip"

# 3. Linux: a folder with the start script, packed as .tar.gz (keeps the script runnable)
LIN="$OUT/linux/Patchbay-Launcher"
mkdir -p "$LIN/app"
cp linux/patchbay-launcher linux/README.txt "$LIN/"
cp res/icon-256.png "$LIN/patchbay-launcher.png"
cp "$OUT/launcher.jar" "$LIN/app/launcher.jar"
chmod 755 "$LIN/patchbay-launcher"
tar -C "$OUT/linux" --owner=0 --group=0 -czf "$OUT/Patchbay-Launcher-$VERSION-linux.tar.gz" Patchbay-Launcher 2>/dev/null \
  || tar -C "$OUT/linux" -czf "$OUT/Patchbay-Launcher-$VERSION-linux.tar.gz" Patchbay-Launcher
echo "  Patchbay-Launcher-$VERSION-linux.tar.gz"

# 4. Windows .exe: with MinGW-w64, or else with clang and lld and the declarations in windows/nosdk/
WIN="$OUT/win/Patchbay Launcher"
exe=
if command -v x86_64-w64-mingw32-gcc >/dev/null 2>&1; then
  mkdir -p "$WIN/app"
  (cd windows && x86_64-w64-mingw32-windres resources.rc -O coff -o "../$OUT/win/resources.o")
  x86_64-w64-mingw32-gcc -municode -mwindows -O2 -s windows/launcher.c "$OUT/win/resources.o" -o "$WIN/Patchbay Launcher.exe"
  exe=yes
elif command -v clang >/dev/null && command -v lld-link >/dev/null && command -v llvm-dlltool >/dev/null && command -v llvm-rc >/dev/null; then
  mkdir -p "$WIN/app" "$OUT/win/obj"
  OBJ="$PWD/$OUT/win/obj"
  CC="clang --target=x86_64-pc-windows-msvc -nostdlibinc -Iwindows/nosdk"
  for c in windows/launcher.c windows/nosdk/start.c; do
    $CC -O2 -fno-stack-protector -mno-stack-arg-probe -Wall -Werror -c "$c" -o "$OBJ/$(basename "$c" .c).obj"
  done
  for lib in kernel32 user32 msvcrt; do
    llvm-dlltool -m i386:x86-64 -d "windows/nosdk/$lib.def" -l "$OBJ/$lib.lib"
  done
  $CC -E -P -xc -DRC_INVOKED windows/resources.rc -o "$OBJ/resources.rc"
  (cd windows && llvm-rc /no-preprocess /FO "$OBJ/resources.res" "$OBJ/resources.rc")
  # the whole stack is committed up front, so large frames need no stack probe (__chkstk)
  lld-link /nologo /machine:x64 /subsystem:windows /entry:start /nodefaultlib /stack:1048576,1048576 \
    "/out:$WIN/Patchbay Launcher.exe" "$OBJ/launcher.obj" "$OBJ/start.obj" "$OBJ/resources.res" \
    "$OBJ/kernel32.lib" "$OBJ/user32.lib" "$OBJ/msvcrt.lib"
  exe=yes
fi
if [ -n "$exe" ]; then
  cp "$OUT/launcher.jar" "$WIN/app/launcher.jar"
  cp windows/README.txt windows/PRZECZYTAJ.txt LICENSE LICENSE-CLASSIC-LOOK "$WIN/"
  (cd "$OUT/win" && zip -qr -X "../Patchbay-Launcher-$VERSION-windows.zip" "Patchbay Launcher")
  echo "  Patchbay-Launcher-$VERSION-windows.zip"
else
  echo "  (Windows skipped: neither MinGW-w64 nor clang + lld found)"
fi
