# Liqwig Glass Beta 3.2

| Mod | Download |
| --- | --- |
| Interface: Liqwig Glass 0.6.5 | `bitwig-liquid-glass-0.6.5.zip` |

## New in Beta 3.2

- **Works with Patchbay 1.0.0 again.** Bitwig did not start when Liqwig Glass was turned on together with "Framework: Themes" or "Framework: Interface", because both changed the same places in Bitwig. Liqwig Glass now uses places of its own. Nothing changes in how it looks.

## New in Beta 3.1

- If Bitwig is set to the Vulkan graphics engine, the backdrop setting now says that it needs Direct3D. The see-through window relies on the Direct3D output, which does not exist with Vulkan.
- With Vulkan, menus are no longer darker than they should be.
- In the mod list the name is now "Interface: Liqwig Glass" instead of "Appearance: Interface: Liqwig Glass".

## New in Beta 3

- **New browser icons.** The browser and the pop-up browser have their own set of about 90 icons, drawn for Liqwig Glass. "Browser icons" in the settings offers three looks:
  - Match the tint (default)
  - Color by type: instruments, effects, notes and clips each have their own color
  - Bitwig's own
- Folders are glass, and collections keep the color you gave them.
- **New glass style "Lens":** buttons, fields, menus and panels get a lit edge with short reflections, as if they were lenses. "Glass style" switches between it and the soft look.
- **New backdrop "Glass"** (Windows 11): the live desktop behind the window bends at the edges of the panels, like in thick glass. A dark veil keeps small text readable; a slider sets how dark it is.
- Each backdrop remembers its own opacity profile, contrast, brightness, color intensity and visual hierarchy.
- The progress bar in notifications is a slim glass capsule in the accent color. While Bitwig is only waiting, a light glides through it instead of stripes.
- **Menus** blur what is behind them on Windows 11, and the square shadow behind their round corners is gone.
- **"Lighter effects for slow computers"** leaves out the expensive parts.
- New tint palette "Silver Ember": neutral silver glass with a light transport display with black print, black device displays and a red-orange accent. The palettes are sorted by name.
- New accent color "Bitwig stock": Bitwig's own orange and blue instead of a single color. Classic uses it by default.
- Classic keeps the shape you chose for the controls. For squarer ones turn off "Rounded buttons, fields and sliders".
- "Saved tint (legacy)" is gone from the tint palettes. If it was selected, the most similar palette takes its place.
- With a white accent, "White to accent" meters run from white to grey.
- "Activate Audio Engine" and the notes in plug-in devices sit on the same glass as other buttons. The CPU meters are see-through, and the selected project follows the colors.
- "Theme default" and "Tints Default" were almost the same accent. "Tints Default" stays and is now the first entry.
- The transport display is a sheet of glass on the bar: it keeps the color of the tint and still stands out on strong tints.
- Fixed: black frames and solid grey fields when "Rounded buttons, fields and sliders" is off or the roundness is 0.

## Since the first Beta 2

**2.0.2:** adds two tint palettes, Carmine Red and Deep Forest, and turns the last solid grey frames around panels and inspector boxes into glass.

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

- **Backdrop:** Acrylic, Hyperglass, Glass, Mica, Mica Alt or Clear. It changes while Bitwig is running.
- **Tint palettes** with adjustable intensity, including Carmine Red, Deep Forest, Frutiger Aero, the light Silver Ember and Classic, a grey and orange look close to Bitwig 5.
- **Accent color**, separate from the tint, and matching volume meters.
- **Browser icons** that match the tint or have a color for each type, or Bitwig's own.
- **Glass style:** soft, or "Lens" with lit edges and short reflections.
- **Contrast and brightness** of the whole interface.
- Roundness, opacity and visual hierarchy.

"Show all settings" adds color intensity, switches for single panels and the troubleshooting options after a restart.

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

If you used a test version called "Liqwig Glass Experimental" or the separate Liquid Glass Native Bridge Probe, disable it first. Your settings are kept.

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
