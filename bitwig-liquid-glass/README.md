# Liqwig Glass

**Beta 1 · Release Candidate 4** by dreirox

Windows x64 appearance mod for Bitwig Studio 6.1 and Patchbay. Adds glass panels, rounded controls, independent accents and tint palettes. Backdrop choices include Clear, Acrylic, Hyperglass, Mica and Mica Alt. Windows can substitute a solid background depending on the graphics setup and accessibility options.

## Install

1. Close Bitwig. Back up your existing settings and mod before upgrading.
2. Install or enable preferences-composition-framework 1.0.0 and action-menu-composition-framework 0.9.0-dev.4.
3. Import the Liqwig Glass ZIP in Patchbay. For a manual install, extract the bitwig-liquid-glass folder under the Patchbay mods directory. Keep the folder name unchanged.
4. Enable Liqwig Glass, launch Bitwig and open Settings > Mods. Use Commander to open Advanced settings for per-panel controls. Changing the Windows backdrop requires a full restart.

The **windows-x64** package includes the native component. No editor or compiler is required. The **existing-native** test package uses an already installed beta7 or beta7.1 DLL in %LOCALAPPDATA%\Bitwig Studio\LiquidGlassNativeProbe. Without that DLL the test package only provides Java styling.

## Upgrading from development builds

Disable the separate Liquid Glass Native Bridge Probe before launching Bitwig. RC4 includes the bridge.

Your existing settings stay in %LOCALAPPDATA%\Bitwig Studio\Liquid Glass. The standalone build groups native settings there too. Legacy files move into that folder on startup when no grouped copy exists. The live opacity scanner and widget inspector are off by default. Background theme identification has been retired.

The graphics component runs inside Bitwig. Start with a test project. If startup fails, disable Liqwig Glass in Patchbay. To roll back, restore the previous package, prior settings and its matching native bridge. Avoid running two native bridges at once.

## RC4 checks

Check startup, saved settings and backdrop after restart. Right-click a clip, inspect grayscale and colored swatches, and check a submenu and the Play menu. Compare the playback strip beside grouped tracks and Master at two divider brightness levels. Confirm active clip indicators, the native Advanced page and window resizing.
