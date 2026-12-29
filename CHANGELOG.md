# Changelog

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
