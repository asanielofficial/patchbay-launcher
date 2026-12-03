Patchbay Xtended 1.0.0 (launcher 0.9.10) for Linux (beta)
========================================

Installs, updates and starts Patchbay (the mod loader for Bitwig Studio) and
downloads mods and devices. Unofficial: not made by Bitwig GmbH or Patchbay's authors.

Linux support is new: Patchbay's own Linux build is a pre-release for testers
too. Please report what works and what doesn't (see Support below).

Requirements
- Linux x64
- Bitwig Studio (6.0 – 6.1.4, what Patchbay for Linux supports) installed from bitwig.com (.deb, in /opt/bitwig-studio).
  The launcher and Patchbay run on the Java that comes with it.
- Bitwig from Flathub keeps its Java inside the Flatpak, where the launcher can't
  reach it. Then install a Java 21 runtime with desktop support (for example
  openjdk-21-jre, not "headless"), or set PATCHBAY_LAUNCHER_JAVA to one.

Install
1. Unpack the archive anywhere, for example into your home folder:
     tar -xzf Patchbay-Xtended-1.0.0-launcher-0.9.10-linux.tar.gz
2. Start it: double-click "patchbay-xtended" in the folder (choose "Run" if
   asked), or in a terminal:
     ./Patchbay-Xtended/patchbay-xtended
3. The first time, the launcher offers to add itself to the applications menu.
4. In the Patchbay section pick a version and click "Install".

Where things are
- Patchbay, mods and devices: ~/.local/share/PatchbayLauncher
- The launcher's log: ~/.local/share/PatchbayLauncher/logs/launcher.log
- Patchbay's own settings: ~/.config/bml
- Menu entry: ~/.local/share/applications/patchbay-xtended.desktop

Uninstall
- Delete the Patchbay-Xtended folder, ~/.local/share/PatchbayLauncher and the
  menu entry above.

Good to know
- Mods only work when Bitwig is started from the Patchbay window with Load.
  Bitwig opened the usual way starts without mods.
- Mods and devices are code that runs inside Bitwig. Only add sources you trust.

Support
- Patchbay Xtended is an unofficial fork of Patchbay Launcher by Marius R,
  separate from Patchbay. Please report problems at
  https://github.com/asanielofficial/patchbay-launcher/issues
  (or "Report a problem" in the app), not to Marius R or Patchbay's authors.
