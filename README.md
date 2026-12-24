# Liqwig Glass

A glass appearance mod for Bitwig Studio on Windows, by **dreirox**.

**Beta 1 RC4 · Windows x64 · Bitwig Studio 6.1 · Patchbay**

Liqwig Glass brings translucent panels to the Arranger, Mixer, Detail Editor, Browser, Inspector and device chain. Tune the opacity of each panel, keep accents independent from the tint, and choose a Windows backdrop. Black Pine, Deep Lagoon and Midnight Fjord are among the available tints.

## Installation

1. Download the **windows-x64 ZIP** from [Releases](https://github.com/Dreirox/Liqwig-Glass/releases). It includes the Windows component. No compiler or code editor is needed.
2. Close Bitwig. In Patchbay, enable the Preferences Composition Framework and Action Menu Composition Framework.
3. Import the ZIP in Patchbay, enable Liqwig Glass and launch Bitwig. Open **Settings → Mods** to customize the appearance.

Designed for Bitwig Studio 6.1 on Windows 11 x64. Other versions and appearance mods are unverified. See the [installation guide](bitwig-liquid-glass/README.md) for framework versions and troubleshooting.

### Upgrading from development builds

Disable the separate Liquid Glass Native Bridge Probe before launching Bitwig. Your existing settings carry over.

## How it works

The Java helper adjusts widget rendering. The Windows DLL runs in Bitwig, changes the graphics presentation path and uses Windows composition for backdrops. Test on a copy of a project before using the mod in a live session. Backdrops can vary by Windows build and GPU. To disable the changes, close Bitwig, disable the mod in Patchbay and relaunch.

## Development

- [Build and verification](BUILD.md)
- [RC4 release notes](RELEASE.md)
- [Patchbay SDK](https://github.com/shaboogen-dev/Patchbay/blob/main/docs/sdk/README.md)

This is an independent community project. It is not affiliated with or endorsed by Bitwig.
