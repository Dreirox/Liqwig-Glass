#include <initializer_list>
// Runs probe.cpp's real backdrop code against a simulated DWM (no window or GPU needed).
#define WIN32_LEAN_AND_MEAN
#define NOMINMAX
#include <windows.h>
#include <dxgi1_4.h>
#include <d3d12.h>
#include <dcomp.h>
#include <dwmapi.h>
#include <wrl/client.h>
#include <cstring>
#include <cstdio>
namespace fake {
bool material,alpha,accent; // which features this simulated Windows has
int live=0;
int set38,last38,blurOn,blurEmpty,accentOn,margin;
void reset(bool m,bool a,bool c){material=m;alpha=a;accent=c;set38=last38=blurOn=blurEmpty=accentOn=margin=0;}
HRESULT WINAPI set(HWND,DWORD id,const void* v,DWORD){
    if(id==38){++set38;if(!material)return E_INVALIDARG;last38=*static_cast<const int*>(v);}
    if(id==39&&!alpha)return E_INVALIDARG;
    if(id==17){if(!material)return E_INVALIDARG;live=*static_cast<const BOOL*>(v);}
    return S_OK;
}
HRESULT WINAPI get(HWND,DWORD id,void* v,DWORD){
    if(id==38){if(!material)return E_INVALIDARG;*static_cast<int*>(v)=last38;return S_OK;}
    *static_cast<BOOL*>(v)=FALSE;return S_OK;
}
HRESULT WINAPI extend(HWND,const MARGINS* m){margin=m->cxLeftWidth;return S_OK;}
HRESULT WINAPI blur(HWND,const DWM_BLURBEHIND* b){
    blurOn=b->fEnable;RECT r{};
    blurEmpty=b->hRgnBlur&&GetRgnBox(b->hRgnBlur,&r)&&r.right<=0&&r.bottom<=0;return S_OK;
}
BOOL WINAPI composition(HWND,void* p){
    struct A{int state;unsigned flags;DWORD tint;int animation;};struct D{int attribute;A* data;SIZE_T bytes;};
    accentOn=accent&&static_cast<D*>(p)->data->state==4;return accent;
}
FARPROC WINAPI proc(HMODULE m,const char* n){
    if(!std::strcmp(n,"SetWindowCompositionAttribute"))return reinterpret_cast<FARPROC>(reinterpret_cast<void*>(&composition));
    return ::GetProcAddress(m,n);
}
}
#define DwmSetWindowAttribute fake::set
#define DwmGetWindowAttribute fake::get
#define DwmExtendFrameIntoClientArea fake::extend
#define DwmEnableBlurBehindWindow fake::blur
#define GetProcAddress fake::proc
#include "probe.cpp"
static int frameStyle=0; // how the fake Bitwig trims a maximized window
static int checks=0,seenInactive=0,seenActive=0,seenDestroy=0;
static LRESULT CALLBACK bitwigProcedure(HWND h,UINT m,WPARAM w,LPARAM l){
    if(m==WM_NCACTIVATE){if(w)++seenActive;else ++seenInactive;return 77;}
    if(m==WM_NCDESTROY)++seenDestroy;
    if(m==WM_NCCALCSIZE&&frameStyle&&IsZoomed(h)){
        RECT* r=reinterpret_cast<RECT*>(l);
        if(frameStyle==1){r->left+=8;r->top+=8;r->right-=8;r->bottom-=8;} // trims the overhang
        if(frameStyle==2){MONITORINFO i{};i.cbSize=sizeof(i);GetMonitorInfoW(MonitorFromWindow(h,MONITOR_DEFAULTTONEAREST),&i);*r=i.rcMonitor;} // always the monitor
        return 0;                                                         // 3: client is the whole window
    }
    return DefWindowProcW(h,m,w,l);
}
#define CHECK(x) do{++checks;if(!(x)){std::printf("FAILED line %d mode=%d: %s\n",__LINE__,mode,#x);return 1;}}while(0)
int main(){
    int mode=-1;
    HWND h=GetDesktopWindow();
    for(mode=0;mode<5;++mode){ // Windows 10, as logged on the test device: 38 and 39 rejected
        fake::reset(false,false,true);
        auto r=applyBackdrop(h,mode,true);
        CHECK(!r.material);CHECK(r.mode==(mode==0?0:2));
        CHECK(fake::blurOn);CHECK(fake::blurEmpty==(mode==0));CHECK(fake::accentOn==(mode!=0));
        CHECK(fake::margin==(mode==0?0:-1));CHECK(fake::set38==1);
        for(int i=0;i<20;++i)refreshBackdrop(h,r.mode,true,r.material);
        CHECK(fake::set38==1); // no retry on resize
    }
    for(mode=0;mode<5;++mode){ // Windows 10 with the accent refused too: transparent, not broken
        fake::reset(false,false,false);
        auto r=applyBackdrop(h,mode,true);
        CHECK(r.mode==0);CHECK(fake::margin==0);CHECK(fake::blurOn&&fake::blurEmpty);
    }
    const int expected[]={1,3,1,2,4};
    for(mode=0;mode<5;++mode){ // current Windows 11: every mode is honoured as requested
        fake::reset(true,true,true);
        auto r=applyBackdrop(h,mode,true);
        CHECK(r.material);CHECK(r.mode==mode);CHECK(fake::last38==expected[mode]);
        CHECK(fake::blurOn==(mode==2));CHECK(fake::accentOn==(mode==2));
        fake::last38=0;refreshBackdrop(h,r.mode,true,r.material);
        CHECK(fake::last38==expected[mode]); // repair still works where supported
    }
    for(int from=0;from<5;++from)for(mode=0;mode<5;++mode){ // changed while running: nothing of the old backdrop is left
        fake::reset(true,true,true);
        applyBackdrop(h,from,true);const auto c=changeBackdrop(h,from,mode,true);
        CHECK(c.mode==mode&&c.material);CHECK(fake::last38==expected[mode]);CHECK(fake::accentOn==(mode==2)&&fake::blurOn==(mode==2));
        CHECK(fake::margin==(mode==0?0:-1));
        fake::reset(false,false,true);
        const int old=applyBackdrop(h,from,true).mode;const auto w=changeBackdrop(h,old,mode,true); // Windows 10
        CHECK(!w.material&&w.mode==(mode==0?0:2));CHECK(fake::accentOn==(mode!=0));CHECK(fake::blurOn&&fake::blurEmpty==(mode==0));
    }
    mode=2;fake::reset(true,true,false);
    auto r=applyBackdrop(h,mode,true);CHECK(r.mode==1);CHECK(fake::last38==3); // Windows 11, accent refused
    // Acrylic on a window covering the monitor: Hyperglass while covered, plain Acrylic afterwards.
    mode=1;fake::reset(true,true,true);
    r=applyBackdrop(h,mode,true);CHECK(r.mode==1);CHECK(fake::last38==3&&!fake::accentOn);
    for(int round=0;round<3;++round){
        CHECK(switchBackdrop(h,1,2)==2);CHECK(fake::last38==1);CHECK(fake::accentOn&&fake::blurOn);
        refreshBackdrop(h,2,true,true);CHECK(fake::last38==1);CHECK(fake::accentOn);
        CHECK(switchBackdrop(h,2,1)==1);CHECK(fake::last38==3);CHECK(!fake::accentOn&&!fake::blurOn);
        refreshBackdrop(h,1,true,true);CHECK(fake::last38==3);CHECK(!fake::accentOn);
    }
    fake::reset(true,true,false);applyBackdrop(h,mode,true); // accent refused: Acrylic stays
    CHECK(switchBackdrop(h,1,2)==1);CHECK(fake::last38==3);
    // A real window: Bitwig's own procedure still sees every message, and the frame stays active.
    WNDCLASSW c{};c.lpfnWndProc=bitwigProcedure;c.lpszClassName=L"glassTest";c.hInstance=GetModuleHandleW(nullptr);RegisterClassW(&c);
    HWND w=CreateWindowExW(0,L"glassTest",L"t",WS_OVERLAPPEDWINDOW|WS_VISIBLE,40,40,400,300,nullptr,nullptr,c.hInstance,nullptr);
    CHECK(w);CHECK(keepMaterialAlive(w,true));CHECK(keepMaterialAlive(w,true)); // second call changes nothing
    seenInactive=seenActive=0;
    CHECK(SendMessageW(w,WM_NCACTIVATE,FALSE,0)==77);CHECK(seenInactive==1&&seenActive==0);
    WINDOWINFO info{};info.cbSize=sizeof(info);CHECK(GetWindowInfo(w,&info));CHECK(info.dwWindowStatus&WS_ACTIVECAPTION);
    CHECK(SendMessageW(w,WM_NCACTIVATE,TRUE,0)==77);CHECK(seenActive==1);
    MONITORINFO m{};m.cbSize=sizeof(m);CHECK(GetMonitorInfoW(MonitorFromWindow(w,MONITOR_DEFAULTTONEAREST),&m));
    const int full=m.rcMonitor.bottom-m.rcMonitor.top;
    WINDOWPOS p{w,nullptr,m.rcMonitor.left,m.rcMonitor.top,m.rcMonitor.right-m.rcMonitor.left,full,0};
    SendMessageW(w,WM_WINDOWPOSCHANGING,0,reinterpret_cast<LPARAM>(&p));CHECK(p.cy==full); // not maximized: untouched
    ShowWindow(w,SW_MAXIMIZE);CHECK(IsZoomed(w));
    p={w,nullptr,m.rcMonitor.left,m.rcMonitor.top,m.rcMonitor.right-m.rcMonitor.left,full,0};
    SendMessageW(w,WM_WINDOWPOSCHANGING,0,reinterpret_cast<LPARAM>(&p));CHECK(p.cy==full-1);
    SendMessageW(w,WM_WINDOWPOSCHANGING,0,reinterpret_cast<LPARAM>(&p));CHECK(p.cy==full-1);
    CHECK(!coversMonitor(w));
    // Every way of trimming the frame, with and without a position: one row free, no larger gap.
    for(frameStyle=1;frameStyle<=3;++frameStyle)for(UINT flags:{0u,static_cast<UINT>(SWP_NOMOVE)}){
        SetWindowPos(w,nullptr,m.rcMonitor.left-8,m.rcMonitor.top-8,600,400,SWP_NOZORDER);
        SetWindowPos(w,nullptr,m.rcMonitor.left-8,m.rcMonitor.top-8,m.rcMonitor.right-m.rcMonitor.left+16,full+16,SWP_NOZORDER|SWP_FRAMECHANGED|flags);
        CHECK(IsZoomed(w));CHECK(!coversMonitor(w));
        RECT o{},c2{};POINT at{};GetWindowRect(w,&o);GetClientRect(w,&c2);ClientToScreen(w,&at);
        CHECK(o.bottom==m.rcMonitor.bottom-1);CHECK(at.y+c2.bottom==m.rcMonitor.bottom-1);
    }
    frameStyle=0;
    ShowWindow(w,SW_RESTORE);RECT r2{};GetWindowRect(w,&r2);CHECK(r2.right-r2.left==400&&r2.bottom-r2.top==300);
    // Bitwig's fullscreen: a popup without caption at exactly the monitor's size.
    const LONG_PTR normal=GetWindowLongPtrW(w,GWL_STYLE);
    CHECK(!fullscreenWithGap(w)&&!borderless(w));
    SetWindowLongPtrW(w,GWL_STYLE,0x96000000);
    SetWindowPos(w,nullptr,m.rcMonitor.left,m.rcMonitor.top,m.rcMonitor.right-m.rcMonitor.left,full,SWP_NOZORDER|SWP_FRAMECHANGED);
    RECT fs{},fc{};GetWindowRect(w,&fs);GetClientRect(w,&fc);
    CHECK(borderless(w)&&fullscreenWithGap(w)&&!coversMonitor(w));CHECK(fs.bottom==m.rcMonitor.bottom-1&&fc.bottom==full-1);
    // Resized first, style changed afterwards: the watcher's request repairs it.
    SetWindowLongPtrW(w,GWL_STYLE,normal);
    SetWindowPos(w,nullptr,m.rcMonitor.left,m.rcMonitor.top,m.rcMonitor.right-m.rcMonitor.left,full,SWP_NOZORDER);
    SetWindowLongPtrW(w,GWL_STYLE,0x96000000);
    requestGap(w);MSG queued{};while(PeekMessageW(&queued,nullptr,0,0,PM_REMOVE))DispatchMessageW(&queued);
    CHECK(fullscreenWithGap(w)&&!coversMonitor(w));
    // Leaving fullscreen gives the exact size back.
    SetWindowLongPtrW(w,GWL_STYLE,normal);SetWindowPos(w,nullptr,40,40,400,300,SWP_NOZORDER|SWP_FRAMECHANGED);
    GetWindowRect(w,&r2);CHECK(r2.right-r2.left==400&&r2.bottom-r2.top==300&&!fullscreenWithGap(w));
    markFullscreenThread(new FullscreenMark{w,TRUE}); // must survive with or without a taskbar
    DestroyWindow(w);CHECK(seenDestroy==1);
    {   // "Liquid Glass"
        HWND h=reinterpret_cast<HWND>(static_cast<INT_PTR>(0x4321));const int mode=5;
        fake::reset(false,false,true);auto r=applyBackdrop(h,mode,true);CHECK(r.mode==2&&fake::accentOn); // Windows 10: Hyperglass
        fake::reset(true,true,true);r=applyBackdrop(h,mode,true);CHECK(r.mode==5&&fake::live&&!fake::accentOn&&fake::last38==1);
        auto c=changeBackdrop(h,5,1,true);CHECK(c.mode==1&&!fake::live&&fake::last38==3);
        c=changeBackdrop(h,1,5,true);CHECK(c.mode==5||liquid::refused(h));
        c=changeBackdrop(h,5,2,true);CHECK(c.mode==2&&!fake::live&&fake::accentOn);
    }
    std::printf("%d simulated backdrop checks passed\n",checks);std::fflush(stdout);ExitProcess(0);
}
