#pragma once
// Stable on-disk settings shared with GlassState; DWM_SYSTEMBACKDROP_TYPE values.
// Numeric values preserve compatibility with Windows SDKs predating the enum.
namespace glassBackdrop {
constexpr int fromSetting(char first) noexcept {
    return first>='0'&&first<='4'?first-'0':1;
}
constexpr bool mica(int mode) noexcept { return mode==3||mode==4; }
constexpr int systemMaterial(int mode) noexcept {
    switch(mode){
        case 1:return 3; // DWMSBT_TRANSIENTWINDOW
        case 3:return 2; // DWMSBT_MAINWINDOW
        case 4:return 4; // DWMSBT_TABBEDWINDOW
        default:return 1; // DWMSBT_NONE (including separate Hyperglass path)
    }
}
constexpr const char* name(int mode) noexcept {
    switch(mode){
        case 0:return "Clear / no blur";
        case 1:return "Acrylic";
        case 2:return "Hyperglass";
        case 3:return "Mica";
        case 4:return "Mica Alt";
        default:return "Unknown";
    }
}
}
