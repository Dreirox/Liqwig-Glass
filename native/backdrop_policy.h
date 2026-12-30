#pragma once
// Stable on-disk settings shared with GlassState; DWM_SYSTEMBACKDROP_TYPE values.
// Numeric values preserve compatibility with Windows SDKs predating the enum.
#include <cstring>
#include <initializer_list>
namespace glassBackdrop {
constexpr int fromSetting(char first) noexcept {
    return first>='0'&&first<='5'?first-'0':1;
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
// DWMWA_SYSTEMBACKDROP_TYPE exists from Windows 11 22H2. Informational only:
// what DWM accepts decides the behaviour, not this number.
constexpr unsigned systemMaterialBuild=22621;
// "Liquid Glass" draws the background itself (liquid_backdrop.h) and needs Windows 11.
constexpr bool liquid(int mode) noexcept { return mode==5; }
constexpr bool usesSystemMaterial(int mode) noexcept { return mode==1||mode==3||mode==4; }
// Acrylic, Mica and Mica Alt become Hyperglass when DWM rejects the material.
constexpr int withoutSystemMaterial(int mode) noexcept { return usesSystemMaterial(mode)?2:mode; }
// If the Hyperglass accent is refused as well: Acrylic where DWM has it, else clear.
constexpr int withoutHyperglass(bool materialAccepted) noexcept { return materialAccepted?1:0; }
// Without redirection alpha (attribute 39) the window's own opaque surface stays
// behind the composition visual. Hyperglass enables blur-behind itself.
constexpr bool needsLegacyAlpha(int mode,bool alphaAccepted) noexcept { return mode==0&&!alphaAccepted; }
// Windows stops drawing system Acrylic behind a window that covers the entire monitor and
// flickers while deciding. Bitwig's fullscreen mode, and a window maximized over an auto-hiding
// taskbar, therefore leave one row free (see maximizedHeight). Hyperglass is only the fallback
// for a window that covers the monitor anyway.
struct Bounds { long left,top,right,bottom; };
constexpr bool covers(const Bounds& window,const Bounds& monitor) noexcept {
    return monitor.right>monitor.left&&monitor.bottom>monitor.top&&window.left<=monitor.left&&window.top<=monitor.top
        &&window.right>=monitor.right&&window.bottom>=monitor.bottom;
}
// Height for a maximized window that would otherwise cover its monitor. Maximized windows hang
// over the monitor edges, so taking one row off the height is not enough: the bottom edge has to
// end one row above the monitor's. Windows beside a visible taskbar already end higher.
constexpr long maximizedHeight(long y,long height,const Bounds& monitor) noexcept {
    return y<=monitor.top&&y+height>=monitor.bottom&&monitor.bottom-1>y?monitor.bottom-1-y:height;
}
// The placement maximizedHeight produces. Its client area has to reach the window's bottom edge,
// because there is no overhang left there to cut off.
constexpr bool hasGap(long top,long bottom,const Bounds& monitor) noexcept {
    return top<=monitor.top&&bottom==monitor.bottom-1;
}
constexpr int whileCovering(int mode,bool covering) noexcept { return mode==1&&covering?2:mode; }
// Without the detailed log only these lines are written. Failed Windows calls carry an 0x8... result.
inline bool isProblem(const char* line) noexcept {
    for(const char* mark:{"Liquid backdrop","fail","ERROR","unavailable","missing","not installed","still covering","needs Windows","result=0x8","hr=0x8","set=0x8"})
        if(std::strstr(line,mark))return true;
    return false;
}
constexpr const char* name(int mode) noexcept {
    switch(mode){
        case 0:return "Clear / no blur";
        case 1:return "Acrylic";
        case 2:return "Hyperglass";
        case 3:return "Mica";
        case 4:return "Mica Alt";
        case 5:return "Glass";
        default:return "Unknown";
    }
}
}
