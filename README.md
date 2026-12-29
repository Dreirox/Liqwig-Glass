# Liqwig Glass

**Beta 1** by Dreirox

Glass look for Bitwig Studio 6.1.4 and Patchbay on Windows x64: see-through panels, rounded controls and a blurred desktop behind the window.

![Bitwig arranger, mixer and devices with the Frutiger Aero palette](screenshots/frutiger-aero.png)

## What you can change

- **Backdrop:** Acrylic, Hyperglass, Mica, Mica Alt or Clear.
- **Tint palettes**, including Frutiger Aero, with adjustable intensity.
- **Accent color**, separate from the tint.
- **Contrast, brightness and color intensity** of the whole interface.
- Roundness, opacity and visual hierarchy, plus switches for single panels.

## Screenshots

Click a picture to see it in full size.

**Frutiger Aero mixer**

![Bitwig mixer with the Frutiger Aero palette](screenshots/frutiger-aero-mixer.png)

**Blue tint**

![Bitwig arranger and devices with a blue tint](screenshots/blue-arranger.png)

**Dark**

![Bitwig arranger, mixer and devices with a dark tint](screenshots/dark-mixer.png)

**Rose tint with the piano roll**

![Bitwig piano roll with a rose tint](screenshots/rose-piano-roll.png)

## Requirements

- Windows 10 or 11, x64.
- Bitwig Studio 6.1.4. Other versions are not supported by this package.
- Patchbay with preferences-composition-framework 1.0.0 and action-menu-composition-framework 0.9.0-dev.4.
- Windows Settings > Personalization > Colors > Transparency effects turned on.

Acrylic, Mica and Mica Alt need Windows 11 22H2 or newer. On older versions the mod uses Hyperglass instead.

## Install

1. Close Bitwig.
2. Import the ZIP in Patchbay, replacing any older copy of Liqwig Glass.
3. Enable Liqwig Glass and the two frameworks, then start Bitwig.
4. Open Settings > Mods to adjust the look. Changing the backdrop needs a restart.

If you used the separate Liquid Glass Native Bridge Probe from a development build, disable it first. Your settings are kept.

## Known issues

- Some Grid module tiles, such as "Gate In", stay gray.
- In fullscreen with Acrylic, one row of pixels at the bottom of the screen stays free. Without it Windows replaces Acrylic with a solid color.
- The background can turn solid for a moment while the window changes size.
- Battery saver, contrast themes and remote sessions can make the backdrop solid.
- On some Windows 10 versions, moving or resizing the window with Hyperglass can feel slow. Clear avoids that.

## If something goes wrong

This is a beta, so save your work and try it with a test project first. If Bitwig does not start, disable Liqwig Glass in Patchbay.

For a bug report, turn on "Detailed log for bug reports" in the advanced troubleshooting settings, restart Bitwig and repeat the problem. Then attach these files from %LOCALAPPDATA%\Bitwig Studio\Liquid Glass:

- dreirox-liquid-glass.log
- dreirox-liquid-glass-native.log

If Bitwig showed a crash message, also attach the crash-report folder from %LOCALAPPDATA%\Bitwig Studio. Look through the files first, because they can contain your user name, project names and plugin list.
