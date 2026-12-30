# Liqwig Glass

**Beta 2.0.2** by Dreirox

Glass/Transparent look for Bitwig Studio 6.1.4 and Patchbay on Windows x64: see-through panels, rounded controls and a blurred desktop behind the window.

![Bitwig arranger, mixer and devices with the Frutiger Aero palette](screenshots/frutiger-aero.png)

## What you can change

- **Backdrop:** Acrylic, Hyperglass, Mica, Mica Alt or Clear. It changes while Bitwig is running.
- **Tint palettes** with adjustable intensity, including Carmine Red, Deep Forest, Frutiger Aero and Classic, a grey and orange look close to Bitwig 5.
- **Accent color**, separate from the tint, and matching volume meters.
- **Contrast and brightness** of the whole interface.
- Roundness, opacity and visual hierarchy.

"Show all settings" adds color intensity, switches for single panels and the troubleshooting options after a restart.

## Screenshots

**Classic**

![Bitwig arranger and browser with the Classic palette](screenshots/classic-arranger.png)

![Bitwig arranger and mixer with the Classic palette](screenshots/classic-mixer.png)

**Frutiger Aero mixer**

![Bitwig mixer with the Frutiger Aero palette](screenshots/frutiger-aero-mixer.png)

**Midnight Fjord**

![Bitwig arranger and devices with a blue tint](screenshots/blue-arranger.png)

**Obsidian**

![Bitwig arranger, mixer and devices with a dark tint](screenshots/dark-mixer.png)

**Black Cherry with the piano roll**

![Bitwig piano roll with a rose tint](screenshots/rose-piano-roll.png)

## Requirements

- Windows 10 or 11, x64.
- Bitwig Studio 6.1.4. Other versions are not supported by this package.
- Patchbay with preferences-composition-framework 1.0.0 and action-menu-composition-framework 0.9.0-dev.4.
- Windows Settings > Personalization > Colors > Transparency effects turned on.

Acrylic, Mica and Mica Alt need Windows 11 22H2 or newer. On older versions the mod uses Hyperglass instead.

## Download
Link: https://github.com/Dreirox/Liqwig-Glass/releases/tag/v0.6.0-beta.2

## Install

1. Close Bitwig.
2. Import the ZIP in Patchbay, replacing any older copy of Liqwig Glass.
3. Enable Liqwig Glass and the two frameworks, then start Bitwig.
4. Open Settings > Mods to adjust the look.

If you used a test version called "Liqwig Glass Experimental" or the separate Liquid Glass Native Bridge Probe, disable it first. Your settings are kept.

## Known issues

- Some Grid module tiles, such as "Gate In", stay gray.
- In fullscreen with Acrylic, one row of pixels at the bottom of the screen stays free. Without it Windows replaces Acrylic with a solid color.
- The background can turn solid for a moment while the window changes size.
- Battery saver, contrast themes and remote sessions can make the backdrop solid.
- On some Windows 10 versions, moving or resizing the window with Hyperglass can feel slow. Clear avoids that.

## If something goes wrong

This is a beta, so save your work and try it with a test project first. If Bitwig does not start, disable Liqwig Glass in Patchbay.

- **It feels slow:** try Mica Alt or Clear as the backdrop. Hyperglass and Acrylic cost the most.
- **Clips or notes leave traces:** turn off "Fast arranger and editor drawing" in the troubleshooting settings and please report it.

For a bug report, turn on "Detailed log for bug reports" in the advanced troubleshooting settings, restart Bitwig and repeat the problem. Then attach these files from %LOCALAPPDATA%\Bitwig Studio\Liquid Glass:

- dreirox-liquid-glass.log
- dreirox-liquid-glass-native.log

If Bitwig showed a crash message, also attach the crash-report folder from %LOCALAPPDATA%\Bitwig Studio. Look through the files first, because they can contain your user name, project names and plugin list.
