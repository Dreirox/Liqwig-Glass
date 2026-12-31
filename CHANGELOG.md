# Changelog

## Beta 3.2 (0.6.5)

- **Works with Patchbay 1.0.0 again.** Bitwig did not start when Liqwig Glass was turned on together with "Framework: Themes" or "Framework: Interface", because both changed the same places in Bitwig. Liqwig Glass now uses places of its own. Nothing changes in how it looks.

## Beta 3.1 (0.6.4)

- If Bitwig is set to the Vulkan graphics engine, the backdrop setting now says that it needs Direct3D. The see-through window relies on the Direct3D output, which does not exist with Vulkan.
- With Vulkan, menus are no longer darker than they should be.
- In the mod list the name is now "Interface: Liqwig Glass" instead of "Appearance: Interface: Liqwig Glass".

## Beta 3 (0.6.3)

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

## Beta 2.0.2 (0.6.0-beta.2.0.2)

- New tint palettes: Carmine Red and Deep Forest, a dark green. Both are at the end of the "Tint palette" list and follow "Tint palette intensity".
- The frames around panels and inspector boxes are glass instead of solid grey lines. The panel with keyboard focus keeps a soft line in the palette's accent.
- Fixed: small black dots outside the rounded corners of panels.

## Beta 2.0.1 (0.6.0-beta.2.0.1)

- Fixed: lighter and darker stripes in the arranger when zooming or panning. Glass had a slightly different tone more than 2000 pixels into a scrolled area.
- Classic: the piano roll has the same lighter grey as the arranger.

## Beta 2 (0.6.0-beta.2)

- **Glass everywhere by default.** Arranger, mixer, browser, inspector, detail editor and device panel no longer depend on a list of known parts, so far fewer solid blocks are left.
- **Faster.** The arranger and the detail editor keep a finished picture instead of redrawing every clip and note each time. The difference is largest in big projects.
- **New tint palette "Classic":** grey and orange with squarer controls, close to Bitwig 5.
- **The backdrop changes while Bitwig is running.** No restart needed.
- **Short settings page.** "Show all settings" brings the full list back.
- **Volume meters:** soft slots instead of black bars. "Volume meter colors" now also covers the level meters inside devices and works with every palette.
- **Inactive tracks and switched-off devices** keep the color of the glass; only their contents turn grey, and their values stay readable.
- Fixed many solid or grey parts, for example displays that draw their own background, the area under spectrum curves, empty group scenes, the channel selector of notes and square buttons on inactive tracks.

The entries below are the history of the test versions. "Experimental" was the test name of this version.

## Experimental 10

- Panning the arranger clears each picture before drawing into it, so no ghosts of clips are left.
- The detail editor keeps its notes and clips as a finished picture too.
- Less work per element when drawing: notes are reused, the panel of an element is found once, and log texts are only built for the detailed log.

## Experimental 9

- Fast arranger drawing: no more ghosts of clips while panning.
- Classic: the lines between the arranger lanes are visible on clear glass too.

## Experimental 8

- Fast arranger drawing: Bitwig keeps the tracks as a finished picture again instead of drawing every clip each time. It can be turned off to compare.
- Elements without a dark background are skipped much earlier.
- Classic: lighter arranger lanes and square volume sliders in the track headers.
- Classic: the dashboard, menus and popups keep the saved roundness.

## Experimental 7

- Glass by default in all panels: arranger, browser and detail editor join the device panel, inspector and mixer.
- New tint palette "Classic": plain grey glass, orange accent and squarer controls, close to Bitwig 5.
- Level meters inside devices follow "Volume meter colors". Gain reduction keeps its own color.
- "Volume meter colors" also works with palettes that have no color of their own, such as "Theme background".
- Inactive tracks keep the glass color; only their contents turn grey.
- Empty scenes of group tracks, the area under spectrum curves, small gain reduction meters and value bars are no longer solid.

## Experimental 6

- Mixer: parts no rule recognizes are glass by default, such as thin lines and small status boxes.
- The volume meters beside the faders are a soft slot instead of a black bar, in the mixer and in the inspector.
- Plain buttons and dropdowns no rule knows are glass, for example the channel selector of a note.

## Experimental 5

- Inspector: parts no rule recognizes are glass by default, for example with several tracks selected. Known parts keep their exact look.
- Slate buttons in the inspector take the palette color.

## Experimental 4

- The Windows backdrop changes while Bitwig is running.
- Record, solo and mute stay round on inactive tracks.
- Automation rows: soft frame around the slider and soft lines between the rows.
- Gain reduction display of Dynamics: Experimental 3 changed the Oscilloscope device instead; this one has its own painter.
- Shorter names for Contrast, Brightness and Color intensity.

## Experimental 3

- Buttons and fields of switched-off devices take the palette color instead of slate grey.
- Dim values in number fields are brighter, also when they are greyed twice.
- The moving gain reduction display of Dynamics is glass.
- Frames of muted drum pads are softened like the others.

## Experimental 2

- Based on Beta 2 Test 3, so all of its fixes are included.
- Displays that paint their own background, such as the gain reduction in Dynamics, are glass too.
- Idle MIDI squares are glass everywhere in the device panel.

## Experimental 1

- Separate mod, based on Beta 2 Test 2.
- Device panel: glass by default with a short exceptions list, one color step, a few surface types, and each decision is remembered per element.
- Rounded corners take the color of the surface that is really behind them.
- Short settings page with an option to show all settings.

## Beta 2 Test 3

- Single elements that are disabled keep the color of their glass too, for example inactive EQ bands and the fields of switched-off devices. Labels on them stay readable.
- Selected but disabled buttons (Pre/Post, Retrigger, Note Priority) have a readable label.
- Drum Machine: pad frames, the pad overview and the device squares are no longer solid black. The curve display of Dynamics is see-through.

## Beta 2 Test 2

- Switched-off devices keep the color of their glass. Bitwig's own grey no longer turns some parts blue-grey; text, knobs and accents still turn grey.
- The black ratio fields of FM-4 are glass like the fields below them.

## Beta 2 Test 1

- The thick black lines between device sections, black tiles in the small Grid preview and the black Seed field are see-through now.
- New safety net: near-black parts of the device panel and inspector that the mod does not know become a light shade instead of staying solid. "Soften remaining solid black parts" in the troubleshooting settings turns it off.
- Lines between mixer tracks are softer.
- Values of inactive parameters are readable.
- A high Contrast setting no longer crushes dark grays to pure black.

## Beta 1 (0.6.0-beta.1)

The same as release candidate 18, with final names. The entries below are the history of the release candidates.

## RC18 changes

- The mod only logs problems now. "Detailed log for bug reports" in the troubleshooting settings turns the full log back on. Each log starts over at 2 MB, and the file names no longer change with every version.
- Shorter README with known issues. The history moved to this file.

## RC17 changes

- Fixed a crash of Bitwig itself. The check that keeps button text readable looped endlessly on buttons whose face uses one of the theme's text colors, so Bitwig closed and showed the crash message.

## RC16 changes

- Acrylic stays real Acrylic in Bitwig's fullscreen mode. RC14 and RC15 only looked for maximized windows, but fullscreen is a separate window state. The window leaves one row of pixels free at the bottom, and the taskbar is told that Bitwig is fullscreen.

## RC15 changes

- RC14's Acrylic fix did not take effect: maximized windows hang over the screen edge, so removing one row still left Bitwig covering the screen and the mod fell back to Hyperglass. The window now really ends one row above the edge.
- Changing back from Hyperglass to Acrylic no longer leaves the desktop visible without any blur.

## RC14 changes

- Acrylic stays real Acrylic when Bitwig is maximized over an auto-hiding taskbar. The window leaves one row of pixels free, so Windows no longer treats it as fullscreen. RC13 switched to Hyperglass there; only true fullscreen still does.
- Acrylic, Mica and Mica Alt no longer turn solid when a plugin window, a menu or another program has the focus.

## RC13 changes

- Tint palettes are now as intense as Frutiger Aero: panels, devices, buttons and menus take the palette's color. The new slider "Tint palette intensity" goes from the old subtle look (0) to the full color (100). Obsidian stays dark on purpose.
- Device boxes, the expanded Grid, lists and record/solo/mute buttons are brighter, so they no longer look like dark holes in Frutiger Aero.
- Fixed: Acrylic flickered or turned solid gray when Bitwig covered the whole screen, for example maximized with an auto-hiding taskbar. Windows does not draw Acrylic there, so the mod shows Hyperglass until the window is smaller again.

## RC12 changes

- New sliders under Appearance: Contrast, Brightness and Color intensity. They change all interface colors together; 100% is unchanged. The blurred desktop behind the window and plugin windows are not affected.
- Fixed: the active Play icon was white on white with a white accent. Icons on white, gold, cyan and other bright buttons are now dark.
- Device boxes and Inspector sections have a thin rounded edge. "Visual hierarchy strength" controls it; 0 turns it off.
- Frutiger Aero: devices, the center display, selected tracks, mixer device rows, sliders, value fields and record/solo/mute buttons follow the blue theme. Solid dark areas, such as the title bar of the expanded Grid, turn deep blue.

## RC11 changes

- Fixed: black lines behind the playhead in the piano roll. The lines between B/C and E/F are now colored where Bitwig draws them, so small repaints look the same as full ones. The old drawing wrapper around the note editor is gone.
- Grouped toolbar buttons: undo, redo and other shortcuts share the capsule of their menu, and the small menu triangles sit inside the round buttons.

## RC10 changes

- Fixed: checkbox labels in Settings were dark after RC9.
- Volume meters run from white at the bottom to the tint color at the top. Control styling has a choice between Bitwig's colors, the tint and the accent. A muted or clipped meter keeps Bitwig's colors, so clipping still turns red.
- Accent color has a new "Tints Default" entry: the accent follows the tint palette. With "Theme background" or "Neutral dark" there is no tint color, so the theme's own accent is used.
- New tint palette "Frutiger Aero": sky blue glass, aqua accent, glossy buttons, menus and toolbar groups.
- Menus, dashboard, popup browser and settings fields take the color of the tint palette. This can be turned off.
- Grouped toolbar buttons: neighbouring buttons share one rounded capsule, and the active button is highlighted inside it. This can be turned off under Transport and window.
- Softer hover and press on repainted buttons; menus, notification cards and dialogs share one corner radius.

## RC9 changes

RC9 fixes one readability problem: with some themes, active buttons showed light text on a white accent. The mod now checks the real button color and switches the label to dark (or light) text when it would be nearly unreadable. Themes that are already readable are not changed. This needs the integrated Liqwig Glass theme option, which is on by default.

The native DLL is unchanged from RC8, so its log is still dreirox-liquid-glass-native-rc8.log.

## RC8 changes

RC8 fixes display problems found with themed Bitwig colors and on Windows 10.

- Menus get their glass background with any dark theme. Before, only a few exact greys were recognized, so some themes kept a flat menu while its buttons showed the project behind them.
- Menu buttons blend with the menu instead of cutting through it.
- Blue-grey panels are recognized by color family, so more themes get the same glass panels.
- Settings sliders are a single rounded shape with no box behind them. They follow Control roundness and Button radius, whichever is rounder.
- Secondary notification text is readable on dark cards, and less of the project shows through.
- Less repeated work while drawing. The native component no longer writes to its log every second.

Backdrops are unchanged from RC7: Acrylic, Mica and Mica Alt need Windows 11 22H2 and use Hyperglass on older versions. If a menu stays flat, the Java log says "Floating shell kept stock" with its color.
