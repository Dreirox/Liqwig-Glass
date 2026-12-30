# Liqwig Glass

**Beta 3.1 (0.6.4)** by Dreirox

Glass/Transparent look for Bitwig Studio 6.1.4 and Patchbay on Windows x64: see-through panels, rounded controls and a blurred desktop behind the window.

![Bitwig arranger, mixer and devices with the Frutiger Aero palette](screenshots/frutiger-aero.png)

## What you can change

- **Backdrop:** Acrylic, Hyperglass, Glass, Mica, Mica Alt or Clear. It changes while Bitwig is running.
- **Tint palettes** with adjustable intensity, including Carmine Red, Deep Forest, Frutiger Aero, the light Silver Ember and Classic, a grey and orange look close to Bitwig 5.
- **Accent color**, separate from the tint, and matching volume meters.
- **Browser icons** that match the tint or have a color for each type, or Bitwig's own.
- **Glass style:** soft, or "Lens" with lit edges and short reflections.
- **Contrast and brightness** of the whole interface.
- Roundness, opacity and visual hierarchy.

"Show all settings" adds color intensity, switches for single panels and the troubleshooting options after a restart.

## Download
Link: https://github.com/Dreirox/Liqwig-Glass/releases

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
- Bitwig's Direct3D graphics engine, which is the default. With Vulkan the window stays solid; everything else works.
- Other theme mods turned off, such as "Theme: Minimal Dark". Liqwig Glass brings its own theme. "Framework: Themes" can stay on.

Acrylic, Glass, Mica and Mica Alt need Windows 11 22H2 or newer. On older versions the mod uses Hyperglass instead.

Each backdrop keeps its own opacity profile, contrast, brightness, color intensity and visual hierarchy, so you can tune Mica and Glass separately. If text is hard to read on Glass, raise "Dim what is behind the Glass backdrop".

### Backdrops and performance

The backdrop is drawn by Windows on the graphics card, not by Bitwig's audio engine. It costs the most when something moves behind the window, such as a video, and on laptops with integrated graphics.

| Backdrop | Load | Why |
| --- | --- | --- |
| Clear | lowest | No blur at all. |
| Mica, Mica Alt | very low | Windows takes a picture of the wallpaper once and reuses it. |
| Acrylic | medium | Blurs what is behind the window all the time. |
| Hyperglass | medium | Also a live blur. Moving or resizing the window can feel slow on some Windows 10 versions. |
| Glass | highest | A live blur that is also bent at the edges of every panel. |

If Bitwig feels slow, first try Mica Alt, then turn on "Lighter effects for slow computers". It drops the reflections, the shading of the icons and the blur behind menus, and it simplifies the edges of the Glass backdrop.

## Install

**With the Patchbay Launcher:** open Sources > Mods > + Add, enter `Dreirox/Liqwig-Glass` and install Liqwig Glass from the list. The two frameworks it needs are installed with it.

**By hand:**

1. Close Bitwig.
2. Import the ZIP in Patchbay, replacing any older copy of Liqwig Glass.
3. Enable Liqwig Glass and the two frameworks, then start Bitwig.
4. Open Settings > Mods to adjust the look.

## Known issues

- Some Grid module tiles, such as "Gate In", stay gray.
- In fullscreen with Acrylic, one row of pixels at the bottom of the screen stays free. Without it Windows replaces Acrylic with a solid color.
- The background can turn solid for a moment while the window changes size.
- After switching the backdrop, sliders in the open settings page can show the old values until you reopen it.
- Battery saver, contrast themes and remote sessions can make the backdrop solid.
- On some Windows 10 versions, moving or resizing the window with Hyperglass can feel slow. Clear avoids that.

## If something goes wrong

This is a beta, so save your work and try it with a test project first. If Bitwig does not start, disable Liqwig Glass in Patchbay.

- **Colors look wrong or mixed:** turn off other theme mods and restart Bitwig.
- **Nothing shows through:** Bitwig may be set to Vulkan. Switch back to Direct3D, or close Bitwig and delete the file graphics-backend in %LOCALAPPDATA%\Bitwig Studio.
- **It feels slow:** try Mica Alt or Clear as the backdrop, and turn on "Lighter effects for slow computers". Glass costs the most, then Hyperglass and Acrylic.
- **Clips or notes leave traces:** turn off "Fast arranger and editor drawing" in the troubleshooting settings and please report it.

For a bug report, turn on "Detailed log for bug reports" in the advanced troubleshooting settings, restart Bitwig and repeat the problem. Then attach these files from %LOCALAPPDATA%\Bitwig Studio\Liquid Glass:

- dreirox-liquid-glass.log
- dreirox-liquid-glass-native.log

If Bitwig showed a crash message, also attach the crash-report folder from %LOCALAPPDATA%\Bitwig Studio. Look through the files first, because they can contain your user name, project names and plugin list.
