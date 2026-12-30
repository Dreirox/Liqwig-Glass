package dev.dreirox.glass;

import bml.actions.ActionProvider;
import bml.actions.Actions;

/** Registers a real project-window action through BML, not a raw key hook. */
public final class GlassActions implements ActionProvider {
    public GlassActions() {}
    @Override public void declare(Actions actions) {
        actions.category("bitwig_liquid_glass", "Liqwig Glass");
        actions.action("bitwig_liquid_glass_toggle_opacity_scan", "Toggle Opacity Scanner")
               .category("bitwig_liquid_glass")
               .onRun(context -> GlassState.toggleOpacityScan());
        actions.action("bitwig_liquid_glass_toggle_widget_inspector", "Toggle Widget Inspector")
               .category("bitwig_liquid_glass")
               .onRun(context -> GlassState.toggleWidgetInspector());
        actions.action("bitwig_liquid_glass_material_pin", "Pin Inspector Material")
               .category("bitwig_liquid_glass")
               .onRun(context -> GlassState.inspectorMaterialAction("pin"));
        actions.action("bitwig_liquid_glass_material_less", "Decrease Inspector Material Opacity")
               .category("bitwig_liquid_glass")
               .onRun(context -> GlassState.inspectorMaterialAction("less"));
        actions.action("bitwig_liquid_glass_material_more", "Increase Inspector Material Opacity")
               .category("bitwig_liquid_glass")
               .onRun(context -> GlassState.inspectorMaterialAction("more"));
        actions.action("bitwig_liquid_glass_material_reset", "Reset Inspector Material")
               .category("bitwig_liquid_glass")
               .onRun(context -> GlassState.inspectorMaterialAction("reset"));
        GlassState.log("Widget inspector action declared: bitwig_liquid_glass_toggle_widget_inspector");
    }
}
