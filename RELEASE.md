# Liqwig Glass Beta 2

**Updated to 2.0.2:** adds two tint palettes, Carmine Red and Deep Forest, and turns the last solid grey frames around panels and inspector boxes into glass.

**2.0.1:** fixes lighter and darker stripes in the arranger when zooming or panning, and gives the piano roll in Classic the same lighter grey as the arranger.

## New in Beta 2

- **Glass everywhere by default.** Arranger, mixer, browser, inspector, detail editor and device panel no longer depend on a list of known parts, so far fewer solid blocks are left.
- **Faster.** The arranger and the detail editor keep a finished picture instead of redrawing every clip and note each time. The difference is largest in big projects.
- **New tint palette "Classic":** grey and orange with squarer controls, close to Bitwig 5.
- **The backdrop changes while Bitwig is running.** No restart needed.
- **Short settings page.** "Show all settings" brings the full list back.
- **Volume meters:** soft slots instead of black bars. "Volume meter colors" now also covers the level meters inside devices and works with every palette.
- **Inactive tracks and switched-off devices** keep the color of the glass; only their contents turn grey, and their values stay readable.
- Fixed many solid or grey parts, for example displays that draw their own background, the area under spectrum curves, empty group scenes, the channel selector of notes and square buttons on inactive tracks.

Glass look for Bitwig Studio 6.1.4 and Patchbay on Windows x64: see-through panels, rounded controls and a blurred desktop behind the window.

## What you can change

- **Backdrop:** Acrylic, Hyperglass, Mica, Mica Alt or Clear. It changes while Bitwig is running.
- **Tint palettes** with adjustable intensity, including Carmine Red, Deep Forest, Frutiger Aero and Classic, a grey and orange look close to Bitwig 5.
- **Accent color**, separate from the tint, and matching volume meters.
- **Contrast and brightness** of the whole interface.
- Roundness, opacity and visual hierarchy.

"Show all settings" adds color intensity, switches for single panels and the troubleshooting options after a restart.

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
