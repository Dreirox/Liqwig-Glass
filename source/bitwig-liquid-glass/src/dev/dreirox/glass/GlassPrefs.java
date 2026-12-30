package dev.dreirox.glass;
import bml.preferences.*;
public final class GlassPrefs implements PreferenceProvider {
 public void declare(Preferences p){if(GlassState.allSettings())full(p);else small(p);}
 /** Everything else keeps the value that was saved for it. */
 private static void small(Preferences p){
  Page page=p.page("mods","Mods");
  Section main=p.section(page,"bitwig_liquid_glass_probe","Liqwig Glass");
  p.checkbox("glass_exp_all_settings","Show all settings (restart Bitwig)").in(main).value(GlassState::allSettings,GlassState::allSettings);
  p.dropdown("glass_opacity_profile_beta4","Opacity profile","Manual (Advanced)","Clear glass","Balanced glass","Frosted glass").in(main).value(GlassState::opacityProfile,GlassState::opacityProfile);
  p.dropdown("glass_tint_palette_beta4","Tint palette",GlassState.tintNames()).in(main).value(GlassState::tintChoice,GlassState::tintChoice);
  p.slider("glass_tint_intensity_rc13","Tint palette intensity (%)",0,100).wholeNumbers().in(main).value(GlassState::tintIntensity,GlassState::tintIntensity);
  p.dropdown("glass_backdrop",GlassState.backdropLabel(),GlassState.backdropOptions()).in(main).value(GlassState::backdrop,GlassState::backdrop);
  p.slider("glass_dimming_exp26","Dim what is behind the Glass backdrop (%)",0,100).wholeNumbers().in(main).value(GlassState::glassDimming,GlassState::glassDimming);
  p.slider("glass_look_contrast_rc12","Contrast",0,200).wholeNumbers().in(main).value(GlassState::contrast,GlassState::contrast);
  p.slider("glass_look_brightness_rc12","Brightness",0,200).wholeNumbers().in(main).value(GlassState::brightness,GlassState::brightness);
  p.slider("glass_hierarchy_strength_v96","Visual hierarchy strength (%)",0,100).wholeNumbers().in(main).value(GlassState::hierarchyStrength,GlassState::hierarchyStrength);
  p.dropdown("glass_toolbar_accent_beta2","Accent color",GlassState.accentNames()).in(main).value(GlassState::accentIndex,GlassState::accentIndex);
  p.dropdown("glass_style_exp19","Glass style","Soft","Lens").in(main).value(GlassState::glassStyle,GlassState::glassStyle);
  p.checkbox("glass_menu_blur_exp23","Blur behind menus (Windows 11)").in(main).value(GlassState::menuBlur,GlassState::menuBlur);
  p.checkbox("glass_light_effects_exp23","Lighter effects for slow computers").in(main).value(GlassState::lightEffects,GlassState::lightEffects);
  p.dropdown("glass_browser_icons_exp12","Browser icons","Bitwig's own","Match the tint","Color by type").in(main).value(GlassState::browserIcons,GlassState::browserIcons);
  p.dropdown("glass_meter_colors_rc10","Volume meter colors","Bitwig default","White to tint","White to accent").in(main).value(GlassState::meterColors,GlassState::meterColors);
  p.checkbox("glass_pill_controls_v90","Rounded buttons, fields and sliders").in(main).value(GlassState::pillControls,GlassState::pillControls);
  p.slider("glass_control_roundness_v90","Control roundness (%)",0,100).wholeNumbers().in(main).value(GlassState::customControlRoundness,GlassState::controlRoundness);
  p.checkbox("glass_integrated_theme_beta1_dev11","Integrated Liqwig Glass theme (restart required)").in(main).value(GlassState::integratedTheme,GlassState::integratedTheme);
 }
 private static void full(Preferences p){
  Page page=p.page("mods","Mods");
  Page advanced=p.page("bitwig_liquid_glass_advanced","Liqwig Glass - Advanced");
  Section appearance=p.section(page,"bitwig_liquid_glass_probe","Liqwig Glass - Appearance");
  p.checkbox("glass_exp_all_settings","Show all settings (restart Bitwig)").in(appearance).value(GlassState::allSettings,GlassState::allSettings);
  p.dropdown("glass_opacity_profile_beta4","Opacity profile","Manual (Advanced)","Clear glass","Balanced glass","Frosted glass").in(appearance).value(GlassState::opacityProfile,GlassState::opacityProfile);
  p.dropdown("glass_tint_palette_beta4","Tint palette",GlassState.tintNames()).in(appearance).value(GlassState::tintChoice,GlassState::tintChoice);
  p.slider("glass_tint_intensity_rc13","Tint palette intensity (%)",0,100).wholeNumbers().in(appearance).value(GlassState::tintIntensity,GlassState::tintIntensity);
  p.dropdown("glass_backdrop",GlassState.backdropLabel(),GlassState.backdropOptions()).in(appearance).value(GlassState::backdrop,GlassState::backdrop);
  p.slider("glass_dimming_exp26","Dim what is behind the Glass backdrop (%)",0,100).wholeNumbers().in(appearance).value(GlassState::glassDimming,GlassState::glassDimming);
  p.slider("glass_look_contrast_rc12","Contrast",0,200).wholeNumbers().in(appearance).value(GlassState::contrast,GlassState::contrast);
  p.slider("glass_look_brightness_rc12","Brightness",0,200).wholeNumbers().in(appearance).value(GlassState::brightness,GlassState::brightness);
  p.slider("glass_look_intensity_rc12","Color intensity",0,200).wholeNumbers().in(appearance).value(GlassState::intensity,GlassState::intensity);
  p.slider("glass_hierarchy_strength_v96","Visual hierarchy strength (%)",0,100).wholeNumbers().in(appearance).value(GlassState::hierarchyStrength,GlassState::hierarchyStrength);
  p.checkbox("glass_panel_dividers_v80","Panel divider glass").in(appearance).value(GlassState::panelDividers,GlassState::panelDividers);
  p.slider("glass_divider_brightness_beta1_dev11","Panel divider brightness (%)",0,100).wholeNumbers().in(appearance).value(GlassState::dividerBrightness,GlassState::dividerBrightness);
  p.checkbox("glass_integrated_theme_beta1_dev11","Integrated Liqwig Glass theme (restart required)").in(appearance).value(GlassState::integratedTheme,GlassState::integratedTheme);
  p.dropdown("glass_style_exp19","Glass style","Soft","Lens").in(appearance).value(GlassState::glassStyle,GlassState::glassStyle);
  p.checkbox("glass_menu_blur_exp23","Blur behind menus (Windows 11)").in(appearance).value(GlassState::menuBlur,GlassState::menuBlur);
  p.checkbox("glass_light_effects_exp23","Lighter effects for slow computers").in(appearance).value(GlassState::lightEffects,GlassState::lightEffects);
  p.dropdown("glass_browser_icons_exp12","Browser icons","Bitwig's own","Match the tint","Color by type").in(appearance).value(GlassState::browserIcons,GlassState::browserIcons);
  p.dropdown("glass_toolbar_accent_beta2","Accent color",GlassState.accentNames()).in(appearance).value(GlassState::accentIndex,GlassState::accentIndex);



  Section panels=p.section(page,"bitwig_liquid_glass_main_arranger_beta5","Liqwig Glass - Panel glass");
  p.checkbox("glass_arranger_enabled","Arranger glass").in(panels).value(GlassState::arrangerEnabled,GlassState::arrangerEnabled);
  p.checkbox("glass_browser_enabled","Browser glass").in(panels).value(GlassState::browserEnabled,GlassState::browserEnabled);
  p.checkbox("glass_device_enabled","Device chain glass").in(panels).value(GlassState::deviceEnabled,GlassState::deviceEnabled);
  p.checkbox("glass_editor_enabled_v42","Detail Editor glass").in(panels).value(GlassState::editorEnabled,GlassState::editorEnabled);
  p.checkbox("glass_inspector_enabled","Inspector glass").in(panels).value(GlassState::inspectorEnabled,GlassState::inspectorEnabled);
  p.checkbox("glass_mixer_enabled","Mixer glass").in(panels).value(GlassState::mixerEnabled,GlassState::mixerEnabled);
  Section maindialogs=p.section(page,"bitwig_liquid_glass_main_dialogs_beta5","Liqwig Glass - Dashboard, browser popup and notifications");
  p.checkbox("glass_dialog_v93","Dashboard and popup browser glass").in(maindialogs).value(GlassState::dialogGlass,GlassState::dialogGlass);
  p.checkbox("glass_dialog_tint_rc10","Menus and dashboard follow the tint palette").in(maindialogs).value(GlassState::dialogTint,GlassState::dialogTint);
  p.dropdown("glass_notification_tone_beta8","Notification appearance (integrated theme)","Neutral graphite","Follow tint palette","Lighter frosted").in(maindialogs).value(GlassState::notificationTone,GlassState::notificationTone);

  Section arranger=p.section(advanced,"bitwig_liquid_glass_arranger_beta4","Liqwig Glass · Arranger");
  p.slider("glass_arranger_opacity","Custom Arranger opacity (%)",0,100).wholeNumbers().in(arranger).value(GlassState::customArrangerOpacity,GlassState::arrangerOpacity);
  p.checkbox("glass_arranger_header_only","Track header glass").in(arranger).value(GlassState::arrangerHeader,GlassState::arrangerHeader);
  p.checkbox("glass_arranger_rows_v47","Track row glass").in(arranger).value(GlassState::arrangerRows,GlassState::arrangerRows);
  p.checkbox("glass_arranger_automation_headers_v47","Automation header glass").in(arranger).value(GlassState::arrangerAutomationHeaders,GlassState::arrangerAutomationHeaders);
  p.checkbox("glass_arranger_lane_enabled","Lane glass").in(arranger).value(GlassState::arrangerLanes,GlassState::arrangerLanes);
  p.checkbox("glass_arranger_ruler_enabled","Ruler glass").in(arranger).value(GlassState::rulerEnabled,GlassState::rulerEnabled);
  p.checkbox("glass_arranger_polish_v58","Overview and toolbar glass").in(arranger).value(GlassState::arrangerPolish,GlassState::arrangerPolish);
  p.checkbox("glass_arranger_launcher_v77","Clip Launcher glass").in(arranger).value(GlassState::arrangerLauncher,GlassState::arrangerLauncher);
  p.checkbox("glass_arranger_launcher_backing_v78","Launcher backgrounds, scene headers and selection").in(arranger).value(GlassState::arrangerLauncherBacking,GlassState::arrangerLauncherBacking);
  p.checkbox("glass_arranger_compact_meters_v81","Compact meter glass").in(arranger).value(GlassState::arrangerMeters,GlassState::arrangerMeters);
  p.checkbox("glass_track_volume_v81","Track volume slider glass").in(arranger).value(GlassState::trackVolume,GlassState::trackVolume);
  p.checkbox("glass_track_pan_v82","Track pan slider glass").in(arranger).value(GlassState::trackPan,GlassState::trackPan);
  p.slider("glass_arranger_outline_beta5","Track meter outline strength (%)",0,100).wholeNumbers().in(arranger).value(GlassState::arrangerOutline,GlassState::arrangerOutline);
  p.checkbox("glass_arranger_volume_polish_beta2","Volume fields and slider surrounds").in(arranger).value(GlassState::arrangerVolumePolish,GlassState::arrangerVolumePolish);

  Section browser=p.section(advanced,"bitwig_liquid_glass_browser_beta4","Liqwig Glass · Browser");
  p.slider("glass_opacity","Custom Browser opacity (%)",0,100).wholeNumbers().in(browser).value(GlassState::customOpacity,GlassState::opacity);
  p.checkbox("glass_browser_info_v61","Information pane glass").in(browser).value(GlassState::browserInfo,GlassState::browserInfo);
  p.checkbox("glass_browserTabs_v88","Filter tab glass").in(browser).value(GlassState::browserTabs,GlassState::browserTabs);
  p.checkbox("glass_edge_shade_beta3","Remove browser, device chain and settings edge shading").in(browser).value(GlassState::edgeShadeRemoval,GlassState::edgeShadeRemoval);

  Section style=p.section(page,"bitwig_liquid_glass_style","Liqwig Glass - Control styling");
  p.checkbox("glass_pill_controls_v90","Rounded buttons, fields and sliders").in(style).value(GlassState::pillControls,GlassState::pillControls);
  p.slider("glass_control_roundness_v90","Control roundness (%)",0,100).wholeNumbers().in(style).value(GlassState::customControlRoundness,GlassState::controlRoundness);
  p.slider("glass_button_radius_v91","Button radius (logical px)",0,32).wholeNumbers().in(style).value(GlassState::customButtonRadius,GlassState::buttonRadius);
  p.checkbox("glass_control_polish_v91","Soft control edges and backgrounds").in(style).value(GlassState::controlPolish,GlassState::controlPolish);


  p.dropdown("glass_meter_colors_rc10","Volume meter colors","Bitwig default","White to tint","White to accent").in(style).value(GlassState::meterColors,GlassState::meterColors);

  Section controlDetails=p.section(advanced,"bitwig_liquid_glass_beta_coverage","Liqwig Glass · Control details");
  p.checkbox("glass_stripFrames_v88","Mixer and Inspector volume frames and pan glass").in(controlDetails).value(GlassState::stripFrames,GlassState::stripFrames);
  p.checkbox("glass_details_beta3","Group volume, meters and device chains").in(controlDetails).value(GlassState::beta3Details,GlassState::beta3Details);

  Section device=p.section(advanced,"bitwig_liquid_glass_device_beta4","Liqwig Glass · Device chain");
  p.slider("glass_device_opacity","Custom device chain opacity (%)",0,100).wholeNumbers().in(device).value(GlassState::customDeviceOpacity,GlassState::deviceOpacity);
  p.checkbox("glass_device_headers_v41","Device headers").in(device).value(GlassState::deviceHeaders,GlassState::deviceHeaders);
  p.checkbox("glass_device_shells_v41","Device shells").in(device).value(GlassState::deviceShells,GlassState::deviceShells);
  p.checkbox("glass_device_faces_v84","Control face glass").in(device).value(GlassState::deviceFaces,GlassState::deviceFaces);
  p.checkbox("glass_deviceDisplays_v86","Display and miniature Grid backgrounds").in(device).value(GlassState::deviceDisplays,GlassState::deviceDisplays);
  p.checkbox("glass_deviceMeters_v86","Meter backgrounds").in(device).value(GlassState::deviceMeters,GlassState::deviceMeters);
  p.checkbox("glass_deviceLists_v86","Nested device lists").in(device).value(GlassState::deviceLists,GlassState::deviceLists);
  p.checkbox("glass_remotePanels_v88","Remote control panels").in(device).value(GlassState::remotePanels,GlassState::remotePanels);
  p.checkbox("glass_deviceEdges_v88","Outer corners and idle MIDI squares").in(device).value(GlassState::deviceEdges,GlassState::deviceEdges);
  p.checkbox("glass_eqBands_v88","EQ band button backgrounds").in(device).value(GlassState::eqBands,GlassState::eqBands);
  p.checkbox("glass_deviceValues_v87","Numeric field backgrounds").in(device).value(GlassState::deviceValues,GlassState::deviceValues);
  p.checkbox("glass_deviceSlots_v87","Compact Polymer slots").in(device).value(GlassState::deviceSlots,GlassState::deviceSlots);
  p.checkbox("glass_sampler_beta2","Sampler waveform canvas").in(device).value(GlassState::samplerGlass,GlassState::samplerGlass);
  p.checkbox("glass_drum_v93","Drum Machine backings").in(device).value(GlassState::drumGlass,GlassState::drumGlass);
  p.checkbox("glass_modulator_v93","Modulator slots").in(device).value(GlassState::modulatorGlass,GlassState::modulatorGlass);

  Section editor=p.section(advanced,"bitwig_liquid_glass_editor_beta4","Liqwig Glass · Detail Editor");
  p.slider("glass_editor_opacity_v42","Custom Detail Editor opacity (%)",0,100).wholeNumbers().in(editor).value(GlassState::customEditorOpacity,GlassState::editorOpacity);
  p.checkbox("glass_editor_lanes_v42","Lane base glass").in(editor).value(GlassState::editorLanes,GlassState::editorLanes);
  p.checkbox("glass_editor_ruler_v44","Ruler glass").in(editor).value(GlassState::editorRuler,GlassState::editorRuler);
  p.checkbox("glass_editor_tools_v54","Toolbar and label backing glass").in(editor).value(GlassState::editorTools,GlassState::editorTools);
  p.checkbox("glass_editor_overview_v54","Overview and navigation glass").in(editor).value(GlassState::editorOverview,GlassState::editorOverview);

  Section grid=p.section(advanced,"bitwig_liquid_glass_grid_beta4","Liqwig Glass · Grid");
  p.checkbox("glass_gridCanvas_v86","Canvas glass (background only)").in(grid).value(GlassState::gridCanvas,GlassState::gridCanvas);
  p.checkbox("glass_gridUpper_v87","Upper panel glass").in(grid).value(GlassState::gridUpper,GlassState::gridUpper);
  p.checkbox("glass_grid_lines_v93","Hide miniature grid and soften grid lines").in(grid).value(GlassState::gridLinePolish,GlassState::gridLinePolish);
  p.slider("glass_grid_stroke_v93","Line opacity (%)",0,100).wholeNumbers().in(grid).value(GlassState::gridStrokeOpacity,GlassState::gridStrokeOpacity);

  Section inspector=p.section(advanced,"bitwig_liquid_glass_inspector_beta4","Liqwig Glass · Inspector");
  p.slider("glass_inspector_opacity","Custom Inspector opacity (%)",0,100).wholeNumbers().in(inspector).value(GlassState::customInspectorOpacity,GlassState::inspectorOpacity);
  p.checkbox("glass_inspector_sections_v37","Section backings").in(inspector).value(GlassState::inspectorSections,GlassState::inspectorSections);
  p.checkbox("glass_inspector_host_v60","Outer panel backing").in(inspector).value(GlassState::inspectorHost,GlassState::inspectorHost);
  p.checkbox("glass_inspector_faders_v40","Fader backings").in(inspector).value(GlassState::inspectorFaders,GlassState::inspectorFaders);
  p.checkbox("glass_deviceInspector_v87","Device, module and scene details").in(inspector).value(GlassState::deviceInspector,GlassState::deviceInspector);
  p.checkbox("glass_timeValues_v88","Time Range values").in(inspector).value(GlassState::timeValues,GlassState::timeValues);
  p.checkbox("glass_inspector_alt_beta2","Multiple selections and mapping tabs").in(inspector).value(GlassState::inspectorAlternate,GlassState::inspectorAlternate);
  p.checkbox("glass_inspector_chain_rows_beta4","Device-chain list rows").in(inspector).value(GlassState::inspectorChainRows,GlassState::inspectorChainRows);

  Section mixer=p.section(advanced,"bitwig_liquid_glass_mixer_beta4","Liqwig Glass · Mixer");
  p.slider("glass_mixer_opacity","Custom Mixer opacity (%)",0,100).wholeNumbers().in(mixer).value(GlassState::customMixerOpacity,GlassState::mixerOpacity);
  p.checkbox("glass_adaptive_mixer_faders_v95","Adaptive fader width (resize to refresh)").in(mixer).value(GlassState::adaptiveMixerFaders,GlassState::adaptiveMixerFaders);
  p.checkbox("glass_mixer_faders_v35","Fader backing glass").in(mixer).value(GlassState::mixerFaders,GlassState::mixerFaders);
  p.checkbox("glass_mixer_large_meters_v36","Large meter background glass").in(mixer).value(GlassState::mixerMeters,GlassState::mixerMeters);
  p.checkbox("glass_mixerRows_v88","Device chain rows glass").in(mixer).value(GlassState::mixerRows,GlassState::mixerRows);
  p.checkbox("glass_mixer_launcher_v62","Launcher empty-slot and project header glass").in(mixer).value(GlassState::mixerLauncher,GlassState::mixerLauncher);
  p.checkbox("glass_mixer_scenes_v63","Launcher scene and group backing glass").in(mixer).value(GlassState::mixerLauncherScenes,GlassState::mixerLauncherScenes);
  p.checkbox("glass_mixer_stop_v63","Launcher idle stop and status backing glass").in(mixer).value(GlassState::mixerLauncherStop,GlassState::mixerLauncherStop);
  p.checkbox("glass_mixer_stopped_status_v78","Track stop/status backing glass").in(mixer).value(GlassState::mixerStoppedStatus,GlassState::mixerStoppedStatus);

  Section transport=p.section(page,"bitwig_liquid_glass_accent","Liqwig Glass - Transport and window");
  p.checkbox("glass_chrome_title_v49","Project tabs and title bar glass").in(transport).value(GlassState::chromeTitle,GlassState::chromeTitle);
  p.checkbox("glass_chrome_transport_v49","Top toolbar glass").in(transport).value(GlassState::chromeTransport,GlassState::chromeTransport);
  p.checkbox("glass_chrome_status_v49","Bottom toolbar glass").in(transport).value(GlassState::chromeStatus,GlassState::chromeStatus);
  p.checkbox("glass_icon_only_topbar_v96","Icon-only toolbar (preserve active colors)").in(transport).value(GlassState::iconOnlyTopbar,GlassState::iconOnlyTopbar);
  p.checkbox("glass_toolbar_groups_rc10","Grouped toolbar buttons").in(transport).value(GlassState::toolbarGroups,GlassState::toolbarGroups);
  p.checkbox("glass_transport_buttons_v90","Transparent transport buttons").in(transport).value(GlassState::transportButtons,GlassState::transportButtons);

  p.checkbox("glass_white_active_icons_dev26","White active Play and Record icons").in(transport).value(GlassState::whiteActiveIcons,GlassState::whiteActiveIcons);

  Section theme=p.section(advanced,"bitwig_liquid_glass_theme_beta1_dev11","Liqwig Glass · Integrated theme – custom accent");
  p.slider("glass_toolbar_red_beta2","Custom accent red",0,255).wholeNumbers().in(theme).value(GlassState::toolbarRed,GlassState::toolbarRed);
  p.slider("glass_toolbar_green_beta2","Custom accent green",0,255).wholeNumbers().in(theme).value(GlassState::toolbarGreen,GlassState::toolbarGreen);
  p.slider("glass_toolbar_blue_beta2","Custom accent blue",0,255).wholeNumbers().in(theme).value(GlassState::toolbarBlue,GlassState::toolbarBlue);

  Section advancedTransport=p.section(advanced,"bitwig_liquid_glass_transport_beta5","Liqwig Glass · Transport and window");
  p.slider("glass_chrome_opacity_v49","Custom toolbar opacity (%)",0,100).wholeNumbers().in(advancedTransport).value(GlassState::customChromeOpacity,GlassState::chromeOpacity);
  p.checkbox("glass_chrome_display_v50","Transport display glass").in(advancedTransport).value(GlassState::chromeDisplay,GlassState::chromeDisplay);
  p.slider("glass_chrome_display_opacity_v50","Transport readout opacity (%)",0,100).wholeNumbers().in(advancedTransport).value(GlassState::customChromeDisplayOpacity,GlassState::chromeDisplayOpacity);
  p.checkbox("glass_transport_meters_v81","Transport meter glass").in(advancedTransport).value(GlassState::toolbarMeters,GlassState::toolbarMeters);

  Section dialogs=p.section(advanced,"bitwig_liquid_glass_dialogs_beta5","Liqwig Glass · Dashboard and popup browser");
  p.slider("glass_dialog_opacity_v93","Custom dialog opacity (%)",0,100).wholeNumbers().in(dialogs).value(GlassState::customDialogOpacity,GlassState::dialogOpacity);

  Section debug=p.section(advanced,"bitwig_liquid_glass_diagnostic","Liqwig Glass · Troubleshooting (advanced)");
  p.checkbox("glass_exp_fast_timeline","Fast arranger and editor drawing").in(debug).value(GlassState::fastTimeline,GlassState::fastTimeline);
  p.checkbox("glass_exp_surfaces","Glass by default (off: only the parts known to Beta 1)").in(debug).value(GlassState::surfaces,GlassState::surfaces);
  p.checkbox("glass_soften_leftovers","Soften remaining solid black parts").in(debug).value(GlassState::softenLeftovers,GlassState::softenLeftovers);
  p.checkbox("glass_detailed_log_rc18","Detailed log for bug reports (restart Bitwig after changing)").in(debug).value(GlassState::detailedLog,GlassState::detailedLog);
  p.checkbox("glass_chrome_caption_guard_v53","Caption compatibility guard (opaque fallback)").in(debug).value(GlassState::chromeCaptionGuard,GlassState::chromeCaptionGuard);
  p.checkbox("glass_editor_cache_v43","Detail Editor cache bypass").in(debug).value(GlassState::editorCacheBypass,GlassState::editorCacheBypass);
  p.checkbox("glass_discovered_polish_v76","Experimental structural backings").in(debug).value(GlassState::discoveredPolish,GlassState::discoveredPolish);
  p.checkbox("glass_scan_v89","Automatic opacity scanner (session only)").in(debug).value(GlassState::opacityScan,GlassState::opacityScan);
  p.checkbox("glass_scan_overlay_v89","Opacity scan outlines (session only)").in(debug).value(GlassState::scanOverlay,GlassState::scanOverlay);
  p.checkbox("glass_widget_inspector_v64","Widget inspector - live capture (session only)").in(debug).value(GlassState::widgetInspector,GlassState::widgetInspector);

 }
}
