#define WIN32_LEAN_AND_MEAN
#define NOMINMAX
#include <windows.h>
#include <dxgi1_4.h>
#include <d3d12.h>
#include <dcomp.h>
#include <shobjidl.h>
#include <dwmapi.h>
#include <wrl/client.h>
#include <cwchar>
#include <new>
#include <cstdint>
#include <cstdio>
#include <cstdarg>
#include <cstring>
#include "backdrop_policy.h"
#include "liquid_backdrop.h"

namespace {
using Factory1Fn = HRESULT (WINAPI*)(REFIID, void**);
using Factory2Fn = HRESULT (WINAPI*)(UINT, REFIID, void**);
using HwndFn = HRESULT (STDMETHODCALLTYPE*)(IDXGIFactory2*, IUnknown*, HWND, const DXGI_SWAP_CHAIN_DESC1*, const DXGI_SWAP_CHAIN_FULLSCREEN_DESC*, IDXGIOutput*, IDXGISwapChain1**);
Factory1Fn original1 = nullptr;
Factory2Fn original2 = nullptr;
SRWLOCK lock = SRWLOCK_INIT;
struct Hook { void** slot; HwndFn original; };
Hook hooks[32]{};
unsigned hookCount=0;
bool installed=false;

// Written by the "Detailed log" setting; read once per Bitwig start.
bool detailedLog() noexcept {
    static volatile LONG state=0; // 0 unknown, 1 off, 2 on
    if(state)return state==2;
    char value='0';
    wchar_t path[32768];
    DWORD count=GetEnvironmentVariableW(L"LOCALAPPDATA",path,32768);
    const wchar_t suffix[]=L"\\Bitwig Studio\\Liquid Glass\\dreirox-liquid-glass-detailed-log.txt";
    if(count&&count+sizeof(suffix)/sizeof(wchar_t)<=32768){
        std::memcpy(path+count,suffix,sizeof(suffix));
        HANDLE f=CreateFileW(path,GENERIC_READ,FILE_SHARE_READ|FILE_SHARE_WRITE|FILE_SHARE_DELETE,nullptr,OPEN_EXISTING,FILE_ATTRIBUTE_NORMAL,nullptr);
        if(f!=INVALID_HANDLE_VALUE){DWORD got=0;if(!ReadFile(f,&value,1,&got,nullptr)||!got)value='0';CloseHandle(f);}
    }
    InterlockedExchange(&state,value=='1'?2:1);
    return value=='1';
}
void log(const char* fmt, ...) noexcept {
    const bool detailed=detailedLog();
    char line[2048];
    int n=std::snprintf(line,sizeof(line),"Beta3.2 pid=%lu ",static_cast<unsigned long>(GetCurrentProcessId()));
    if(n<0 || n>=static_cast<int>(sizeof(line)-3)) return;
    va_list args; va_start(args,fmt);
    int k=std::vsnprintf(line+n,sizeof(line)-n-2,fmt,args); va_end(args);
    if(k<0||(!detailed&&!glassBackdrop::isProblem(line))) return;
    size_t len=std::strlen(line); line[len++]='\n';
    wchar_t path[32768];
    DWORD count=GetEnvironmentVariableW(L"LOCALAPPDATA",path,32768);
    const wchar_t suffix[]=L"\\Bitwig Studio\\Liquid Glass\\dreirox-liquid-glass-native.log";
    if(!count || count+sizeof(suffix)/sizeof(wchar_t)>32768) return;
    std::memcpy(path+count,suffix,sizeof(suffix));
    WIN32_FILE_ATTRIBUTE_DATA info{};
    if(GetFileAttributesExW(path,GetFileExInfoStandard,&info)&&(info.nFileSizeHigh||info.nFileSizeLow>2000000))DeleteFileW(path);
    HANDLE f=CreateFileW(path,FILE_APPEND_DATA,FILE_SHARE_READ|FILE_SHARE_WRITE|FILE_SHARE_DELETE,nullptr,OPEN_ALWAYS,FILE_ATTRIBUTE_NORMAL,nullptr);
    if(f==INVALID_HANDLE_VALUE) return;
    DWORD written=0; WriteFile(f,line,static_cast<DWORD>(len),&written,nullptr); CloseHandle(f);
}
void desc(const char* label, const DXGI_SWAP_CHAIN_DESC1* d) noexcept {
    if(!d){ log("%s null description",label);return; }
    log("%s size=%ux%u format=%u stereo=%u sample=%u/%u usage=0x%x buffers=%u scaling=%u effect=%u alpha=%u flags=0x%x",label,d->Width,d->Height,static_cast<unsigned>(d->Format),static_cast<unsigned>(d->Stereo),d->SampleDesc.Count,d->SampleDesc.Quality,d->BufferUsage,d->BufferCount,static_cast<unsigned>(d->Scaling),static_cast<unsigned>(d->SwapEffect),static_cast<unsigned>(d->AlphaMode),d->Flags);
}
bool replace(void** slot, void* expected, void* replacement) noexcept {
    DWORD old=0;
    if(!VirtualProtect(slot,sizeof(void*),PAGE_READWRITE,&old)) return false;
    auto prev=InterlockedCompareExchangePointer(reinterpret_cast<PVOID volatile*>(slot),replacement,expected);
    DWORD unused=0; VirtualProtect(slot,sizeof(void*),old,&unused);
    return prev==expected;
}
// Presentation observation only: preserve every original call and argument.
// A separate registry lock avoids coupling presentation to the window watcher.
using PresentFn = HRESULT (STDMETHODCALLTYPE*)(IDXGISwapChain*,UINT,UINT);
using Present1Fn = HRESULT (STDMETHODCALLTYPE*)(IDXGISwapChain1*,UINT,UINT,const DXGI_PRESENT_PARAMETERS*);
struct PresentSlot { void** slot; void* original; };
struct PresentRecord {
    IDXGISwapChain1* chain=nullptr; HWND hwnd=nullptr; void* aliases[5]{};
    Microsoft::WRL::ComPtr<ID3D12CommandQueue> queue;
    ULONGLONG last=0; unsigned samples=0; unsigned plain=0, extended=0, dirty=0, scroll=0, failures=0;
};
SRWLOCK presentLock=SRWLOCK_INIT;
PresentSlot presentSlots[64]{}; unsigned presentSlotCount=0;
PresentRecord presentRecords[32]{};
thread_local unsigned presentDepth=0;
struct PresentSample { bool active=false; HWND hwnd=nullptr; unsigned plain=0,extended=0,dirty=0,scroll=0,failures=0; };
void* originalPresent(void* self,unsigned index) noexcept {
    void** slot=*reinterpret_cast<void***>(self)+index; void* fn=nullptr;
    AcquireSRWLockShared(&presentLock);
    for(unsigned i=0;i<presentSlotCount;++i)if(presentSlots[i].slot==slot){fn=presentSlots[i].original;break;}
    ReleaseSRWLockShared(&presentLock); return fn;
}
PresentRecord* findPresent(void* self) noexcept {
    for(auto& r:presentRecords)if(r.chain)for(auto alias:r.aliases)if(alias==self)return &r;
    return nullptr;
}
PresentSample notePresent(void* self,bool extended,const DXGI_PRESENT_PARAMETERS* p) noexcept {
    PresentSample s{};
    AcquireSRWLockExclusive(&presentLock);
    auto r=findPresent(self);
    if(r){
        if(extended){++r->extended;if(p&&p->DirtyRectsCount)++r->dirty;if(p&&p->pScrollRect&&p->pScrollOffset)++r->scroll;}
        else ++r->plain;
        auto now=GetTickCount64();
        if(!r->last||now-r->last>=1000){
            // A few startup samples per window, then only seconds that contained a failure:
            // this runs on the drawing thread and every line opens and writes the log file.
            if(r->samples<5||r->failures){++r->samples;s={true,r->hwnd,r->plain,r->extended,r->dirty,r->scroll,r->failures};}
            r->last=now;r->plain=r->extended=r->dirty=r->scroll=r->failures=0;
        }
    }
    ReleaseSRWLockExclusive(&presentLock);return s;
}
void noteFailure(void* self,HRESULT hr) noexcept {
    if(SUCCEEDED(hr))return;
    AcquireSRWLockExclusive(&presentLock);
    if(auto r=findPresent(self))++r->failures;
    ReleaseSRWLockExclusive(&presentLock);
}
UINT bufferIndex(IUnknown* self) noexcept {
    IDXGISwapChain3* sc=nullptr;
    if(FAILED(self->QueryInterface(__uuidof(IDXGISwapChain3),reinterpret_cast<void**>(&sc)))||!sc)return UINT(-1);
    UINT n=sc->GetCurrentBackBufferIndex();sc->Release();return n;
}
void reportPresent(const PresentSample& s,const char* method,UINT sync,UINT flags,UINT before,UINT after,HRESULT hr,UINT rects,bool scroll) noexcept {
    if(s.active)log("Present sample hwnd=%p method=%s sync=%u flags=0x%x index=%u->%u hr=0x%08lx rects=%u scroll=%u callsPresent=%u callsPresent1=%u dirtyCalls=%u scrollCalls=%u previousFailures=%u",static_cast<void*>(s.hwnd),method,sync,flags,before,after,static_cast<unsigned long>(hr),rects,scroll?1u:0u,s.plain,s.extended,s.dirty,s.scroll,s.failures);
}

using Microsoft::WRL::ComPtr;

HRESULT STDMETHODCALLTYPE observePresent(IDXGISwapChain* self,UINT sync,UINT flags) {
    auto fn=reinterpret_cast<PresentFn>(originalPresent(self,8));if(!fn)return E_UNEXPECTED;
    bool outer=presentDepth++==0;
    auto sample=outer?notePresent(self,false,nullptr):PresentSample{};
    UINT before=sample.active?bufferIndex(self):UINT(-1);
    HRESULT hr=fn(self,sync,flags);
    if(outer)noteFailure(self,hr);
    if(sample.active)reportPresent(sample,"Present",sync,flags,before,bufferIndex(self),hr,0,false);
    --presentDepth;return hr;
}
HRESULT STDMETHODCALLTYPE observePresent1(IDXGISwapChain1* self,UINT sync,UINT flags,const DXGI_PRESENT_PARAMETERS* p) {
    auto fn=reinterpret_cast<Present1Fn>(originalPresent(self,22));if(!fn)return E_UNEXPECTED;
    bool outer=presentDepth++==0;
    auto sample=outer?notePresent(self,true,p):PresentSample{};
    UINT before=sample.active?bufferIndex(self):UINT(-1);
    UINT rects=sample.active&&p?p->DirtyRectsCount:0;
    bool scroll=sample.active&&p&&p->pScrollRect&&p->pScrollOffset;
    HRESULT hr=fn(self,sync,flags,p);
    if(outer)noteFailure(self,hr);
    if(sample.active)reportPresent(sample,"Present1",sync,flags,before,bufferIndex(self),hr,rects,scroll);
    --presentDepth;return hr;
}
// Caller holds presentLock exclusively. Preserve a mapping for every patched
// vtable slot for process lifetime, even after a particular chain retires.
bool observePresentSlot(void* self,unsigned index,void* replacement) noexcept {
    void** slot=*reinterpret_cast<void***>(self)+index;
    for(unsigned i=0;i<presentSlotCount;++i)if(presentSlots[i].slot==slot)return *slot==replacement;
    if(presentSlotCount>=64||*slot==replacement)return false;
    void* previous=*slot;
    presentSlots[presentSlotCount++]={slot,previous};
    if(replace(slot,previous,replacement))return true;
    --presentSlotCount;return false;
}
void untrackPresentation(IDXGISwapChain1* sc) noexcept {
    if(!sc)return;
    AcquireSRWLockExclusive(&presentLock);
    for(auto& r:presentRecords)if(r.chain==sc){r=PresentRecord{};break;}
    ReleaseSRWLockExclusive(&presentLock);
}
void trackPresentation(IDXGISwapChain1* sc,HWND hwnd,ID3D12CommandQueue* queue) noexcept {
    if(!sc)return;
    // Query before taking the registry lock; interfaces share their COM lifetime.
    Microsoft::WRL::ComPtr<IDXGISwapChain> base;
    Microsoft::WRL::ComPtr<IDXGISwapChain2> sc2;
    Microsoft::WRL::ComPtr<IDXGISwapChain3> sc3;
    sc->QueryInterface(IID_PPV_ARGS(&base));sc->QueryInterface(IID_PPV_ARGS(&sc2));sc->QueryInterface(IID_PPV_ARGS(&sc3));
    void* aliases[5]={sc,base.Get(),sc2.Get(),sc3.Get(),nullptr};
    unsigned p=0,p1=0;bool registered=false;
    AcquireSRWLockExclusive(&presentLock);
    for(auto& r:presentRecords)if(!r.chain){
        r.chain=sc;r.hwnd=hwnd;r.queue=queue;std::memcpy(r.aliases,aliases,sizeof(aliases));registered=true;
        for(unsigned i=0;i<4;++i)if(aliases[i]){
            if(observePresentSlot(aliases[i],8,reinterpret_cast<void*>(&observePresent)))++p;
            if(i!=1 && observePresentSlot(aliases[i],22,reinterpret_cast<void*>(&observePresent1)))++p1;
        }
        break;
    }
    ReleaseSRWLockExclusive(&presentLock);
    log("Present observer hwnd=%p registered=%d interfacesPresent=%u interfacesPresent1=%u",static_cast<void*>(hwnd),registered?1:0,p,p1);
}

// One composition tree per eligible HWND, not one per process.
// All tree registry and composition updates use the separate window lock.
struct CompositionTree {
    HWND hwnd=nullptr;
    DWORD ownerThread=0;
    int backdrop=1; // 0=clear, 1=Acrylic, 2=Hyperglass, 3=Mica, 4=Mica Alt
    bool captionPolicy=true;
    bool material=true; // DWM accepted DWMWA_SYSTEMBACKDROP_TYPE for this window
    int requested=1; // saved setting; differs from backdrop where Windows refused it
    int shown=1; // backdrop currently applied; differs from backdrop only while covering the monitor
    ComPtr<IDCompositionDesktopDevice> device;
    ComPtr<IDCompositionTarget> target;
    ComPtr<IDCompositionVisual2> visual;
    ComPtr<IDXGISwapChain1> chain;
};
SRWLOCK windowLock=SRWLOCK_INIT;
struct WindowGuard {
    WindowGuard() noexcept { AcquireSRWLockExclusive(&windowLock); }
    ~WindowGuard() { ReleaseSRWLockExclusive(&windowLock); }
};
constexpr wchar_t windowKey[]=L"dreirox.LiquidGlass.dev13.Window";
constexpr unsigned maxWindows=16;
CompositionTree* windows[maxWindows]{};
bool liveWindow(const CompositionTree* tree) noexcept {
    DWORD pid=0;
    DWORD tid=GetWindowThreadProcessId(tree->hwnd,&pid);
    return tid==tree->ownerThread && pid==GetCurrentProcessId()
        && IsWindow(tree->hwnd)
        && GetPropW(tree->hwnd,windowKey)==reinterpret_cast<HANDLE>(const_cast<CompositionTree*>(tree));
}
void logWindow(const char* label,HWND h) noexcept {
    log("%s hwnd=%p style=0x%llx exstyle=0x%llx owner=%p visible=%d",label,
        static_cast<void*>(h),static_cast<unsigned long long>(GetWindowLongPtrW(h,GWL_STYLE)),
        static_cast<unsigned long long>(GetWindowLongPtrW(h,GWL_EXSTYLE)),
        static_cast<void*>(GetWindow(h,GW_OWNER)),IsWindowVisible(h));
}
bool step(const char* label,HRESULT hr) noexcept {
    log("%s result=0x%08lx",label,static_cast<unsigned long>(hr));
    return SUCCEEDED(hr);
}
// Use the same DWM calls that worked in the external AlphaAcrylic probe.
// -1: not readable right now, for example while Java replaces the file.
int savedBackdrop() noexcept {
    wchar_t path[32768];
    DWORD n=GetEnvironmentVariableW(L"LOCALAPPDATA",path,32768);
    const wchar_t suffix[]=L"\\Bitwig Studio\\Liquid Glass\\dreirox-liquid-glass-backdrop.txt";
    if(!n||n+sizeof(suffix)/sizeof(wchar_t)>32768)return -1;
    std::memcpy(path+n,suffix,sizeof(suffix));
    HANDLE f=CreateFileW(path,GENERIC_READ,FILE_SHARE_READ|FILE_SHARE_WRITE|FILE_SHARE_DELETE,nullptr,OPEN_EXISTING,FILE_ATTRIBUTE_NORMAL,nullptr);
    // First launch may precede the Java settings migration.
    if(f==INVALID_HANDLE_VALUE && GetLastError()==ERROR_FILE_NOT_FOUND){
        const wchar_t legacy[]=L"\\Bitwig Studio\\dreirox-liquid-glass-backdrop.txt";
        std::memcpy(path+n,legacy,sizeof(legacy));
        f=CreateFileW(path,GENERIC_READ,FILE_SHARE_READ|FILE_SHARE_WRITE|FILE_SHARE_DELETE,nullptr,OPEN_EXISTING,FILE_ATTRIBUTE_NORMAL,nullptr);
    }
    if(f==INVALID_HANDLE_VALUE)return -1;
    char buf[16]{}; DWORD got=0;
    BOOL ok=ReadFile(f,buf,sizeof(buf)-1,&got,nullptr); CloseHandle(f);
    if(!ok||!got)return -1;
    return glassBackdrop::fromSetting(buf[0]);
}
int configuredBackdrop() noexcept { const int saved=savedBackdrop();return saved<0?1:saved; }
// Opt out on the next launch by writing 0 to the caption-policy file.
// This affects only composition-managed Bitwig application HWNDs.
bool captionPolicyEnabled() noexcept {
    wchar_t path[32768];
    DWORD n=GetEnvironmentVariableW(L"LOCALAPPDATA",path,32768);
    const wchar_t suffix[]=L"\\Bitwig Studio\\Liquid Glass\\dreirox-liquid-glass-caption-policy-v53.txt";
    if(!n||n+sizeof(suffix)/sizeof(wchar_t)>32768)return true;
    std::memcpy(path+n,suffix,sizeof(suffix));
    HANDLE f=CreateFileW(path,GENERIC_READ,FILE_SHARE_READ|FILE_SHARE_WRITE|FILE_SHARE_DELETE,nullptr,OPEN_EXISTING,FILE_ATTRIBUTE_NORMAL,nullptr);
    // First launch may precede the Java settings migration.
    if(f==INVALID_HANDLE_VALUE && GetLastError()==ERROR_FILE_NOT_FOUND){
        const wchar_t legacy[]=L"\\Bitwig Studio\\dreirox-liquid-glass-caption-policy-v53.txt";
        std::memcpy(path+n,legacy,sizeof(legacy));
        f=CreateFileW(path,GENERIC_READ,FILE_SHARE_READ|FILE_SHARE_WRITE|FILE_SHARE_DELETE,nullptr,OPEN_EXISTING,FILE_ATTRIBUTE_NORMAL,nullptr);
    }
    if(f==INVALID_HANDLE_VALUE)return true;
    char buf[16]{}; DWORD got=0;
    BOOL ok=ReadFile(f,buf,sizeof(buf)-1,&got,nullptr); CloseHandle(f);
    return !(ok&&got&&buf[0]=='0');
}
void applyCaptionPolicy(HWND hwnd) noexcept {
    const DWMNCRENDERINGPOLICY policy=DWMNCRP_DISABLED;
    HRESULT setHr=DwmSetWindowAttribute(hwnd,DWMWA_NCRENDERING_POLICY,&policy,sizeof(policy));
    BOOL enabled=TRUE;
    HRESULT queryHr=DwmGetWindowAttribute(hwnd,DWMWA_NCRENDERING_ENABLED,&enabled,sizeof(enabled));
    log("caption policy hwnd=%p set=0x%08lx query=0x%08lx enabled=%d confirmed=%d",
        static_cast<void*>(hwnd),static_cast<unsigned long>(setHr),static_cast<unsigned long>(queryHr),
        enabled?1:0,SUCCEEDED(setHr)&&SUCCEEDED(queryHr)&&!enabled?1:0);
}
// Own, Bitwig-window-only variant of the accent acrylic composition path.
    // The attribute is undocumented: resolve at runtime and retain the known
    // system Acrylic path if the Windows build rejects the request.
struct GlassAccentPolicy { int state; unsigned flags; DWORD tint; int animation; };
struct GlassCompositionAttribute { int attribute; void* data; SIZE_T bytes; };
using ApplyCompositionAttribute=BOOL (WINAPI*)(HWND,GlassCompositionAttribute*);
bool applyHyperglass(HWND hwnd) noexcept {
    HMODULE user=GetModuleHandleW(L"user32.dll");
    auto apply=user?reinterpret_cast<ApplyCompositionAttribute>(GetProcAddress(user,"SetWindowCompositionAttribute")):nullptr;
    if(!apply){log("Hyperglass unavailable: composition attribute export missing");return false;}
    // New low-tint recipe (ABGR), deliberately separate from Java panel tint.
    GlassAccentPolicy accent{4,0,0x24202020u,0};
    GlassCompositionAttribute data{19,&accent,sizeof(accent)};
    // A client-sized region follows restored, maximized and fullscreen bounds.
    // Region ownership stays here; DWM does not take ownership of hRgnBlur.
    RECT r{};
    HRGN fullRegion=nullptr;
    if(GetClientRect(hwnd,&r)&&r.right>r.left&&r.bottom>r.top)
        fullRegion=CreateRectRgn(0,0,r.right-r.left,r.bottom-r.top);
    DWM_BLURBEHIND blur{};blur.dwFlags=DWM_BB_ENABLE|DWM_BB_TRANSITIONONMAXIMIZED;blur.fEnable=TRUE;
    blur.fTransitionOnMaximized=FALSE;
    if(fullRegion){blur.dwFlags|=DWM_BB_BLURREGION;blur.hRgnBlur=fullRegion;}
    HRESULT blurHr=DwmEnableBlurBehindWindow(hwnd,&blur);
    log("Hyperglass blur region=%ldx%ld explicit=%d hr=0x%08lx",
        r.right-r.left,r.bottom-r.top,fullRegion?1:0,static_cast<unsigned long>(blurHr));
    if(fullRegion)DeleteObject(fullRegion);
    SetLastError(ERROR_SUCCESS);
    BOOL ok=apply(hwnd,&data);
    DWORD result=GetLastError();
    log("Hyperglass accent result=%d lastError=%lu tint=0x%08lx",ok?1:0,result,static_cast<unsigned long>(accent.tint));
    if(!ok){
        accent.state=0;accent.tint=0;
        apply(hwnd,&data);
        DWM_BLURBEHIND disable{};disable.dwFlags=DWM_BB_ENABLE;disable.fEnable=FALSE;
        DwmEnableBlurBehindWindow(hwnd,&disable);
    }
    return ok!=FALSE;
}
// Before Windows 11 22H2 there is no redirection-alpha attribute, so Clear would
// show the window's opaque surface. Blur-behind with an empty region enables
// per-pixel alpha without blurring anything.
void applyLegacyAlpha(HWND hwnd) noexcept {
    HRGN empty=CreateRectRgn(0,0,-1,-1);
    if(!empty){log("legacy window alpha region failed error=%lu",GetLastError());return;}
    DWM_BLURBEHIND blur{};blur.dwFlags=DWM_BB_ENABLE|DWM_BB_BLURREGION;
    blur.fEnable=TRUE;blur.hRgnBlur=empty;
    step("DWM legacy window alpha",DwmEnableBlurBehindWindow(hwnd,&blur));
    DeleteObject(empty);
}
struct AppliedBackdrop { int mode; bool material; };
AppliedBackdrop applyBackdrop(HWND hwnd,int mode,bool captionPolicy) noexcept {
    // Immersive dark mode requests dark frame colors; the system controls its
    // actual backdrop material. The Java tint handles foreground contrast.
    const int requested=mode;
    BOOL dark=TRUE, alpha=TRUE;
    int backdrop=glassBackdrop::systemMaterial(mode); // Hyperglass uses separate accent
    MARGINS margins{};
    if(mode!=0)margins={-1,-1,-1,-1};
    step("DWM dark frame",DwmSetWindowAttribute(hwnd,20,&dark,sizeof(dark)));
    step("DWM extend frame",DwmExtendFrameIntoClientArea(hwnd,&margins));
    const bool alphaAccepted=step("DWM redirection alpha",DwmSetWindowAttribute(hwnd,39,&alpha,sizeof(alpha)));
    const bool material=step("DWM backdrop",DwmSetWindowAttribute(hwnd,38,&backdrop,sizeof(backdrop)));
    if(!material&&glassBackdrop::usesSystemMaterial(mode)){
        mode=glassBackdrop::withoutSystemMaterial(mode);
        log("%s needs Windows 11 22H2 (build %u) or newer; using %s",
            glassBackdrop::name(requested),glassBackdrop::systemMaterialBuild,glassBackdrop::name(mode));
    }
    if(glassBackdrop::liquid(mode)){
        const BOOL host=TRUE;
        if(!step("DWM live background",DwmSetWindowAttribute(hwnd,17,&host,sizeof(host)))||!liquid::enable(hwnd,&log)){
            mode=2;log("Liquid backdrop not available; using %s",glassBackdrop::name(mode));
        }
    }
    // Apply the caption policy before the experimental accent, so it cannot
    // invalidate the final accent request. Keep the known Acrylic startup order.
    if(captionPolicy)applyCaptionPolicy(hwnd);
    else log("caption policy opted out hwnd=%p",static_cast<void*>(hwnd));
    if(mode==2&&!applyHyperglass(hwnd)){
        mode=glassBackdrop::withoutHyperglass(material);
        log("Hyperglass request failed; using %s",glassBackdrop::name(mode));
        if(material){
            int fallback=glassBackdrop::systemMaterial(mode);
            step("DWM Acrylic fallback",DwmSetWindowAttribute(hwnd,38,&fallback,sizeof(fallback)));
        }else{
            MARGINS clearMargins{};
            step("DWM clear frame fallback",DwmExtendFrameIntoClientArea(hwnd,&clearMargins));
        }
    }
    if(glassBackdrop::needsLegacyAlpha(mode,alphaAccepted))applyLegacyAlpha(hwnd);
    log("backdrop effective hwnd=%p requested=%d effective=%d material=%d alpha=%d",
        static_cast<void*>(hwnd),requested,mode,material?1:0,alphaAccepted?1:0);
    return {mode,material};
}
// On a settled resize, do not reset every DWM attribute or re-extend the
// frame. Keep the existing DirectComposition swap chain untouched. Query
// configuration, not the appearance (which still requires visual testing).
void retainBackdrop(HWND hwnd,int expected) noexcept {
    int current=0;
    HRESULT query=DwmGetWindowAttribute(hwnd,38,&current,sizeof(current));
    log("DWM backdrop query=0x%08lx configured=%d wanted=%d",
        static_cast<unsigned long>(query),current,expected);
    if(SUCCEEDED(query)&&current==expected){log("DWM backdrop retained");return;}
    step("DWM backdrop repair",DwmSetWindowAttribute(hwnd,38,&expected,sizeof(expected)));
}
void retainCaption(HWND hwnd,bool enabled) noexcept {
    if(!enabled)return;
    BOOL nc=TRUE;
    HRESULT query=DwmGetWindowAttribute(hwnd,DWMWA_NCRENDERING_ENABLED,&nc,sizeof(nc));
    if(SUCCEEDED(query)&&!nc){log("caption policy retained");return;}
    applyCaptionPolicy(hwnd);
}
void refreshBackdrop(HWND hwnd,int mode,bool captionPolicy,bool material) noexcept {
    // Never re-request an attribute this Windows version has already rejected.
    if(material)retainBackdrop(hwnd,glassBackdrop::systemMaterial(mode));
    retainCaption(hwnd,captionPolicy);
    // Hyperglass uses the client-size region, and the accent itself is
    // experimental. Re-submit it only after the watcher sees a settled state.
    if(mode==2&&!applyHyperglass(hwnd)){
        log("Hyperglass refresh failed");
        if(material)retainBackdrop(hwnd,3);
    }
}
bool coversMonitor(HWND hwnd) noexcept {
    RECT r{};POINT origin{};MONITORINFO info{};info.cbSize=sizeof(info);
    HMONITOR monitor=MonitorFromWindow(hwnd,MONITOR_DEFAULTTONEAREST);
    if(!monitor||!GetMonitorInfoW(monitor,&info)||!GetClientRect(hwnd,&r)||!ClientToScreen(hwnd,&origin))return false;
    return glassBackdrop::covers({origin.x,origin.y,origin.x+r.right,origin.y+r.bottom},
        {info.rcMonitor.left,info.rcMonitor.top,info.rcMonitor.right,info.rcMonitor.bottom});
}
void removeHyperglass(HWND hwnd) noexcept {
    HMODULE user=GetModuleHandleW(L"user32.dll");
    auto apply=user?reinterpret_cast<ApplyCompositionAttribute>(GetProcAddress(user,"SetWindowCompositionAttribute")):nullptr;
    GlassAccentPolicy accent{0,0,0,0};
    GlassCompositionAttribute data{19,&accent,sizeof(accent)};
    if(apply)apply(hwnd,&data);
    DWM_BLURBEHIND disable{};disable.dwFlags=DWM_BB_ENABLE;disable.fEnable=FALSE;
    DwmEnableBlurBehindWindow(hwnd,&disable);
}
// Swap between Acrylic and Hyperglass. Returns the backdrop that is really in place.
int switchBackdrop(HWND hwnd,int from,int to) noexcept {
    log("backdrop switch hwnd=%p %s -> %s",static_cast<void*>(hwnd),glassBackdrop::name(from),glassBackdrop::name(to));
    if(to==2){
        // The accent goes in first, so there is no moment without any blur.
        if(!applyHyperglass(hwnd))return from;
        int none=glassBackdrop::systemMaterial(2);
        step("DWM backdrop",DwmSetWindowAttribute(hwnd,38,&none,sizeof(none)));
    }else{
        int material=glassBackdrop::systemMaterial(to);
        // Removing the accent also drops the material until the next resize, and DWM ignores a
        // request for the value it already has. So: accent off, material off, material on.
        removeHyperglass(hwnd);
        int none=glassBackdrop::systemMaterial(2);
        DwmSetWindowAttribute(hwnd,38,&none,sizeof(none));
        MARGINS whole{-1,-1,-1,-1};
        DwmExtendFrameIntoClientArea(hwnd,&whole);
        if(!step("DWM backdrop",DwmSetWindowAttribute(hwnd,38,&material,sizeof(material)))){applyHyperglass(hwnd);return from;}
    }
    return to;
}
constexpr wchar_t procedureKey[]=L"dreirox.LiquidGlass.beta1.Procedure";
constexpr wchar_t gapKey[]=L"dreirox.LiquidGlass.beta1.Gap";
// Windows also replaces system materials with a solid color while a window's frame is inactive,
// for example when a plugin window or menu has the focus. Only the frame is told it is active:
// Bitwig itself still receives every activation message unchanged.
// Bitwig's fullscreen mode turns the window into a popup without a caption.
bool borderless(HWND hwnd) noexcept {
    return (GetWindowLongPtrW(hwnd,GWL_STYLE)&(WS_POPUP|WS_CAPTION))==static_cast<LONG_PTR>(WS_POPUP);
}
bool wantsGap(HWND hwnd) noexcept { return GetPropW(hwnd,gapKey)&&(IsZoomed(hwnd)||borderless(hwnd)); }
// With a free row the window no longer looks fullscreen to the taskbar, which would then stay on
// top of it. This is the documented way to tell the taskbar. It needs its own COM apartment.
struct FullscreenMark { HWND hwnd; BOOL on; };
DWORD WINAPI markFullscreenThread(void* ptr) {
    const FullscreenMark mark=*static_cast<FullscreenMark*>(ptr);
    delete static_cast<FullscreenMark*>(ptr);
    HRESULT hr=CoInitializeEx(nullptr,COINIT_APARTMENTTHREADED);
    if(FAILED(hr)){log("taskbar mark COM failed 0x%08lx",static_cast<unsigned long>(hr));return 0;}
    {
        ComPtr<ITaskbarList2> list;
        hr=CoCreateInstance(CLSID_TaskbarList,nullptr,CLSCTX_INPROC_SERVER,IID_PPV_ARGS(&list));
        if(SUCCEEDED(hr))hr=list->HrInit();
        if(SUCCEEDED(hr))hr=list->MarkFullscreenWindow(mark.hwnd,mark.on);
        log("taskbar fullscreen mark hwnd=%p on=%d result=0x%08lx",static_cast<void*>(mark.hwnd),mark.on,static_cast<unsigned long>(hr));
    }
    CoUninitialize();
    return 0;
}
void markFullscreen(HWND hwnd,bool on) noexcept {
    auto* mark=new(std::nothrow) FullscreenMark{hwnd,on?TRUE:FALSE};
    if(!mark)return;
    if(HANDLE thread=CreateThread(nullptr,0,markFullscreenThread,mark,0,nullptr))CloseHandle(thread);
    else delete mark;
}
bool monitorOf(const RECT& rect,glassBackdrop::Bounds& bounds) noexcept {
    MONITORINFO info{};info.cbSize=sizeof(info);
    if(!GetMonitorInfoW(MonitorFromRect(&rect,MONITOR_DEFAULTTONEAREST),&info))return false;
    bounds={info.rcMonitor.left,info.rcMonitor.top,info.rcMonitor.right,info.rcMonitor.bottom};
    return true;
}
LRESULT CALLBACK glassProcedure(HWND hwnd,UINT message,WPARAM w,LPARAM l) {
    const auto original=reinterpret_cast<WNDPROC>(GetPropW(hwnd,procedureKey));
    if(!original)return DefWindowProcW(hwnd,message,w,l);
    if(message==WM_NCDESTROY){
        SetWindowLongPtrW(hwnd,GWLP_WNDPROC,reinterpret_cast<LONG_PTR>(original));
        RemovePropW(hwnd,procedureKey);RemovePropW(hwnd,gapKey);
        return CallWindowProcW(original,hwnd,message,w,l);
    }
    const bool gap=wantsGap(hwnd);
    // WM_NCCALCSIZE starts with the new window rectangle and returns the client rectangle in its place.
    RECT* const area=message==WM_NCCALCSIZE&&gap?reinterpret_cast<RECT*>(l):nullptr;
    const RECT frame=area?*area:RECT{};
    const LRESULT result=CallWindowProcW(original,hwnd,message,w,l);
    glassBackdrop::Bounds monitor{};
    if(area){
        if(monitorOf(frame,monitor)&&glassBackdrop::hasGap(frame.top,frame.bottom,monitor))area->bottom=frame.bottom;
    }else if(message==WM_NCACTIVATE&&!w){
        DefWindowProcW(hwnd,WM_NCACTIVATE,TRUE,-1); // -1: do not repaint the frame
    }else if(message==WM_WINDOWPOSCHANGING&&gap){
        auto* position=reinterpret_cast<WINDOWPOS*>(l);
        if(position&&!(position->flags&SWP_NOSIZE)){
            RECT now{};GetWindowRect(hwnd,&now);
            const int x=position->flags&SWP_NOMOVE?now.left:position->x,y=position->flags&SWP_NOMOVE?now.top:position->y;
            if(monitorOf(RECT{x,y,x+position->cx,y+position->cy},monitor))
                position->cy=static_cast<int>(glassBackdrop::maximizedHeight(y,position->cy,monitor));
        }
    }
    return result;
}
bool keepMaterialAlive(HWND hwnd,bool gap) noexcept {
    if(GetPropW(hwnd,procedureKey)){
        if(gap)SetPropW(hwnd,gapKey,reinterpret_cast<HANDLE>(1));
        return true;
    }
    const LONG_PTR original=GetWindowLongPtrW(hwnd,GWLP_WNDPROC);
    if(!original||!SetPropW(hwnd,procedureKey,reinterpret_cast<HANDLE>(original))){log("material keeper unavailable error=%lu",GetLastError());return false;}
    if(gap)SetPropW(hwnd,gapKey,reinterpret_cast<HANDLE>(1));
    SetLastError(0);
    if(!SetWindowLongPtrW(hwnd,GWLP_WNDPROC,reinterpret_cast<LONG_PTR>(&glassProcedure))&&GetLastError()!=0){
        log("material keeper failed error=%lu",GetLastError());RemovePropW(hwnd,procedureKey);RemovePropW(hwnd,gapKey);return false;
    }
    log("material keeper installed hwnd=%p gap=%d",static_cast<void*>(hwnd),gap?1:0);
    return true;
}
// Already maximized before the keeper existed: ask for the same placement again, now one row shorter.
void requestGap(HWND hwnd) noexcept {
    RECT r{};if(!GetWindowRect(hwnd,&r))return;
    log("covering the whole monitor hwnd=%p rect=%ld,%ld %ldx%ld; leaving one row free",static_cast<void*>(hwnd),
        r.left,r.top,r.right-r.left,r.bottom-r.top);
    SetWindowPos(hwnd,nullptr,r.left,r.top,r.right-r.left,r.bottom-r.top,
        SWP_NOZORDER|SWP_NOACTIVATE|SWP_NOOWNERZORDER|SWP_FRAMECHANGED|SWP_ASYNCWINDOWPOS);
}
bool fullscreenWithGap(HWND hwnd) noexcept {
    RECT r{};glassBackdrop::Bounds monitor{};
    return borderless(hwnd)&&GetPropW(hwnd,gapKey)&&GetWindowRect(hwnd,&r)&&monitorOf(r,monitor)
        &&r.left<=monitor.left&&r.right>=monitor.right&&glassBackdrop::hasGap(r.top,r.bottom,monitor);
}
// The user picked another backdrop. DWM ignores a request for the value it already has and keeps an
// accent until it is removed, so the old one goes away completely before the new one is applied.
AppliedBackdrop changeBackdrop(HWND hwnd,int from,int to,bool captionPolicy) noexcept {
    log("backdrop change hwnd=%p %s -> %s",static_cast<void*>(hwnd),glassBackdrop::name(from),glassBackdrop::name(to));
    removeHyperglass(hwnd);
    if(glassBackdrop::liquid(from)){const BOOL host=FALSE;liquid::disable(hwnd);DwmSetWindowAttribute(hwnd,17,&host,sizeof(host));}
    int none=glassBackdrop::systemMaterial(2);
    DwmSetWindowAttribute(hwnd,38,&none,sizeof(none));
    return applyBackdrop(hwnd,to,captionPolicy);
}
// Only Acrylic needs the free row in fullscreen. Give it back for the others.
void dropGap(HWND hwnd) noexcept {
    if(!GetPropW(hwnd,gapKey))return;
    const bool gap=wantsGap(hwnd);
    RemovePropW(hwnd,gapKey);
    RECT r{};glassBackdrop::Bounds monitor{};
    if(gap&&GetWindowRect(hwnd,&r)&&monitorOf(r,monitor)&&glassBackdrop::hasGap(r.top,r.bottom,monitor))
        SetWindowPos(hwnd,nullptr,r.left,r.top,r.right-r.left,r.bottom-r.top+1,
            SWP_NOZORDER|SWP_NOACTIVATE|SWP_NOOWNERZORDER|SWP_FRAMECHANGED|SWP_ASYNCWINDOWPOS);
}
struct WindowState { LONG width,height; BOOL zoomed, iconic, visible; LONG_PTR style; };
WindowState readState(HWND h) noexcept {
    RECT r{};GetClientRect(h,&r);
    return {r.right-r.left,r.bottom-r.top,IsZoomed(h),IsIconic(h),IsWindowVisible(h),GetWindowLongPtrW(h,GWL_STYLE)};
}
bool sameState(const WindowState& a,const WindowState& b) noexcept {
    return a.width==b.width&&a.height==b.height&&a.zoomed==b.zoomed&&a.iconic==b.iconic&&a.visible==b.visible&&a.style==b.style;
}
void logChain(CompositionTree* t) noexcept {
    ComPtr<IDXGISwapChain3> sc3;
    DXGI_SWAP_CHAIN_DESC1 d{};
    if(t->chain && SUCCEEDED(t->chain->GetDesc1(&d))) {
        if(SUCCEEDED(t->chain.As(&sc3)))
            log("window chain snapshot hwnd=%p bufferIndex=%u buffers=%u effect=%u alpha=%u size=%ux%u",
                static_cast<void*>(t->hwnd),sc3->GetCurrentBackBufferIndex(),d.BufferCount,
                static_cast<unsigned>(d.SwapEffect),static_cast<unsigned>(d.AlphaMode),d.Width,d.Height);
    }
}
DWORD WINAPI watchBackdrop(void* ptr) {
    auto tree=static_cast<CompositionTree*>(ptr);
    HRESULT co=CoInitializeEx(nullptr,COINIT_MULTITHREADED);
    WindowState previous{},applied{}; bool hasPrevious=false,hasApplied=false;
    bool switchFailed=false;
    unsigned coveredTicks=0;
    bool marked=false;
    int picked=-1;
    for(unsigned tick=0;;++tick){
        Sleep(70);
        WindowGuard guard;
        if(!liveWindow(tree)){
            log("DComp window retired hwnd=%p",static_cast<void*>(tree->hwnd));
            for(auto& slot:windows) if(slot==tree){slot=nullptr;break;}
            liquid::disable(tree->hwnd);
            // The old HWND is gone (or its identity marker is gone).
            // Release its COM objects, never edit a possibly recycled HWND.
            untrackPresentation(tree->chain.Get());
            delete tree;
            break;
        }
        // About twice a second. Two equal readings in a row, so scrolling through the list does not apply every entry.
        if(tick%7==3){
            const int saved=savedBackdrop();
            if(saved<0||saved==tree->requested)picked=-1;
            else if(saved!=picked)picked=saved;
            else{
                const AppliedBackdrop now=changeBackdrop(tree->hwnd,tree->shown,saved,tree->captionPolicy);
                tree->requested=saved;tree->backdrop=tree->shown=now.mode;tree->material=now.material;
                if(now.mode!=1)dropGap(tree->hwnd);
                if(now.material&&glassBackdrop::usesSystemMaterial(now.mode))keepMaterialAlive(tree->hwnd,now.mode==1);
                picked=-1;coveredTicks=0;switchFailed=false;hasApplied=false;
            }
        }
        if(glassBackdrop::liquid(tree->shown)&&liquid::refused(tree->hwnd)){ // the setting stays, for the next start
            const AppliedBackdrop now=changeBackdrop(tree->hwnd,tree->shown,2,tree->captionPolicy);
            tree->backdrop=tree->shown=now.mode;tree->material=now.material;hasApplied=false;
            log("Liquid backdrop refused by Windows; using %s",glassBackdrop::name(now.mode));
        }
        // React to maximizing at once; the full refresh below still waits for a settled size.
        if(tree->material&&!switchFailed&&IsWindowVisible(tree->hwnd)&&!IsIconic(tree->hwnd)){
            const bool covering=coversMonitor(tree->hwnd);
            const bool fullscreen=fullscreenWithGap(tree->hwnd);
            if(fullscreen!=marked){marked=fullscreen;markFullscreen(tree->hwnd,marked);}
            coveredTicks=covering?coveredTicks+1:0;
            if(coveredTicks==1&&tree->backdrop==1&&wantsGap(tree->hwnd))requestGap(tree->hwnd);
            if(coveredTicks==5&&tree->backdrop==1){
                RECT w{},c{};GetWindowRect(tree->hwnd,&w);GetClientRect(tree->hwnd,&c);
                log("still covering hwnd=%p maximized=%d keeper=%d window=%ld,%ld-%ld,%ld client=%ldx%ld",static_cast<void*>(tree->hwnd),
                    IsZoomed(tree->hwnd),GetPropW(tree->hwnd,gapKey)?1:0,w.left,w.top,w.right,w.bottom,c.right,c.bottom);
            }
            // Give the gap a moment. What still covers the monitor after that uses Hyperglass.
            const int wanted=glassBackdrop::whileCovering(tree->backdrop,coveredTicks>4);
            if(wanted!=tree->shown){
                tree->shown=switchBackdrop(tree->hwnd,tree->shown,wanted);
                switchFailed=tree->shown!=wanted; // refused once: keep what works instead of retrying forever
            }
        }
        if(tick%5!=4)continue;
        WindowState now=readState(tree->hwnd);
        if(now.iconic||!now.visible||now.width<=0||now.height<=0){hasApplied=false;hasPrevious=false;continue;}
        if(hasPrevious&&sameState(now,previous)&&(!hasApplied||!sameState(now,applied))){
            log("backdrop refresh hwnd=%p size=%ldx%ld maximized=%d style=0x%llx",
                static_cast<void*>(tree->hwnd),now.width,now.height,now.zoomed,static_cast<unsigned long long>(now.style));
            refreshBackdrop(tree->hwnd,tree->shown,tree->captionPolicy,tree->material);logChain(tree);
            applied=now;hasApplied=true;
        }
        previous=now;hasPrevious=true;
    }
    if(SUCCEEDED(co))CoUninitialize();
    return 0;
}
bool tryComposition(IDXGIFactory2* factory,IUnknown* queue,HWND hwnd,
                    const DXGI_SWAP_CHAIN_DESC1* requested,
                    const DXGI_SWAP_CHAIN_FULLSCREEN_DESC* full,IDXGIOutput* output,
                    IDXGISwapChain1** result,const wchar_t* cls) noexcept {
    if(!queue||!requested||!result||!hwnd||full||output||std::wcscmp(cls,L"bitwig")!=0) return false;
    DWORD pid=0; GetWindowThreadProcessId(hwnd,&pid);
    if(pid!=GetCurrentProcessId()||GetAncestor(hwnd,GA_ROOT)!=hwnd) return false;
    const auto style=GetWindowLongPtrW(hwnd,GWL_STYLE);
    const auto exstyle=GetWindowLongPtrW(hwnd,GWL_EXSTYLE);
    // Do not require a title, visible state, or WS_CAPTION at creation:
    // startup and fullscreen project windows can be temporarily undecorated.
    if((style&WS_CHILD)||GetWindow(hwnd,GW_OWNER)||(exstyle&WS_EX_TOOLWINDOW)||
       !(exstyle&WS_EX_APPWINDOW)){
        logWindow("DComp skipped non-app window",hwnd);return false;
    }
    // Match the exact observed configuration; do not redirect unrelated chains.
    if(requested->Format!=DXGI_FORMAT_R8G8B8A8_UNORM || requested->Stereo ||
       requested->SampleDesc.Count!=1 || requested->SampleDesc.Quality!=0 ||
       requested->BufferUsage!=DXGI_USAGE_RENDER_TARGET_OUTPUT || requested->BufferCount!=2 ||
       requested->Scaling!=DXGI_SCALING_NONE || requested->SwapEffect!=DXGI_SWAP_EFFECT_FLIP_DISCARD ||
       requested->AlphaMode!=DXGI_ALPHA_MODE_UNSPECIFIED ||
       requested->Flags!=DXGI_SWAP_CHAIN_FLAG_FRAME_LATENCY_WAITABLE_OBJECT ||
       !requested->Width || !requested->Height) return false;
    ComPtr<ID3D12CommandQueue> directQueue;
    if(FAILED(queue->QueryInterface(IID_PPV_ARGS(&directQueue))) || !directQueue ||
       directQueue->GetDesc().Type!=D3D12_COMMAND_LIST_TYPE_DIRECT) return false;
    WindowGuard guard;
    CompositionTree** freeSlot=nullptr;
    CompositionTree* existing=nullptr;
    for(auto& slot:windows){
        if(!slot){if(!freeSlot)freeSlot=&slot;continue;}
        if(slot->hwnd==hwnd && liveWindow(slot)){existing=slot;break;}
    }
    // A repeat on the same live HWND needs a transactional content replacement,
    // not a second composition target at the same layer.
    if(!existing&&!freeSlot){logWindow("DComp skipped registry full",hwnd);return false;}
    logWindow(existing?"DComp repeat candidate":"DComp candidate",hwnd);
    HRESULT co=CoInitializeEx(nullptr,COINIT_MULTITHREADED);
    if(FAILED(co)&&co!=RPC_E_CHANGED_MODE){step("CoInitializeEx",co);return false;}
    auto tree=existing?existing:new(std::nothrow) CompositionTree;
    ComPtr<IDXGISwapChain1> sc;
    LONG_PTR previousStyle=GetWindowLongPtrW(hwnd,GWL_EXSTYLE);
    bool styleChanged=false,success=false,marked=false,contentChanged=false;
    if(tree) do {
        DXGI_SWAP_CHAIN_DESC1 d=*requested;
        d.AlphaMode=DXGI_ALPHA_MODE_PREMULTIPLIED;
        d.SwapEffect=DXGI_SWAP_EFFECT_FLIP_SEQUENTIAL;
        d.Scaling=DXGI_SCALING_STRETCH;
        desc("composition requested",&d);
        if(!step("CreateSwapChainForComposition",factory->CreateSwapChainForComposition(queue,&d,nullptr,&sc))||!sc)break;
        DXGI_SWAP_CHAIN_DESC1 actual{};
        if(!step("composition GetDesc1",sc->GetDesc1(&actual)))break;
        desc("composition actual",&actual);
        if(actual.AlphaMode!=d.AlphaMode||actual.Flags!=d.Flags)break;
        if(!existing){
            tree->hwnd=hwnd;tree->ownerThread=GetWindowThreadProcessId(hwnd,nullptr);
            tree->backdrop=tree->requested=configuredBackdrop();
            tree->captionPolicy=captionPolicyEnabled();
            if(GetPropW(hwnd,windowKey)||!SetPropW(hwnd,windowKey,reinterpret_cast<HANDLE>(tree))){
                log("DComp identity marker failed hwnd=%p error=%lu",static_cast<void*>(hwnd),GetLastError());break;
            }
            marked=true;
            if(!step("DCompositionCreateDevice2",DCompositionCreateDevice2(nullptr,IID_PPV_ARGS(&tree->device))))break;
            if(!step("CreateTargetForHwnd",tree->device->CreateTargetForHwnd(hwnd,TRUE,&tree->target)))break;
            if(!step("CreateVisual",tree->device->CreateVisual(&tree->visual)))break;
        }
        if(!step("SetContent",tree->visual->SetContent(sc.Get())))break;
        contentChanged=true;
        if(!existing && !step("SetRoot",tree->target->SetRoot(tree->visual.Get())))break;
        if(!(previousStyle&WS_EX_NOREDIRECTIONBITMAP)){
            SetLastError(0);
            LONG_PTR prior=SetWindowLongPtrW(hwnd,GWL_EXSTYLE,previousStyle|WS_EX_NOREDIRECTIONBITMAP);
            if(!prior&&GetLastError()!=0){log("SetWindowLongPtr failed error=%lu",GetLastError());break;}
            styleChanged=true;
        }
        if(!liveWindow(tree))break;
        if(!step("Commit",tree->device->Commit()))break;
        if(!existing){
            // The watcher starts under the registry lock and cannot retire
            // this record until setup has completed and the lock is released.
            HANDLE thread=CreateThread(nullptr,0,watchBackdrop,tree,0,nullptr);
            if(!thread){log("backdrop watcher failed error=%lu",GetLastError());break;}
            CloseHandle(thread);
            *freeSlot=tree;
        }
        untrackPresentation(tree->chain.Get());
        tree->chain=sc;
        trackPresentation(tree->chain.Get(),hwnd,directQueue.Get());
        success=true;
    } while(false);
    if(success){
        *result=sc.Detach();
        log("DComp replacement returned hwnd=%p reusedTarget=%d",static_cast<void*>(hwnd),existing?1:0);
        log("backdrop startup hwnd=%p mode=%d",static_cast<void*>(hwnd),tree->backdrop);
        const AppliedBackdrop applied=applyBackdrop(hwnd,tree->backdrop,tree->captionPolicy);
        tree->backdrop=tree->shown=applied.mode;tree->material=applied.material;
        if(applied.material&&glassBackdrop::usesSystemMaterial(applied.mode))keepMaterialAlive(hwnd,applied.mode==1);
        logChain(tree);
    } else {
        if(styleChanged&&tree&&liveWindow(tree))
            SetWindowLongPtrW(hwnd,GWL_EXSTYLE,previousStyle);
        if(existing){
            if(contentChanged){
                step("restore previous content",tree->visual->SetContent(tree->chain.Get()));
                step("restore previous commit",tree->device->Commit());
            }
            // Do not silently layer an opaque HWND swap chain under the old
            // composition target. Let caller observe failure for this rare path.
            log("DComp repeat failed hwnd=%p; existing target retained",static_cast<void*>(hwnd));
        }else if(tree){
            if(tree->target)tree->target->SetRoot(nullptr);
            if(tree->visual)tree->visual->SetContent(nullptr);
            if(tree->device)tree->device->Commit();
            if(marked&&liveWindow(tree))RemovePropW(hwnd,windowKey);
            delete tree;
        }
        sc.Reset();
        if(!existing)logWindow("DComp setup failed; falling back to original HWND creation",hwnd);
    }
    if(SUCCEEDED(co))CoUninitialize();
    return success;
}

HRESULT STDMETHODCALLTYPE traceHwnd(IDXGIFactory2* self,IUnknown* device,HWND hwnd,const DXGI_SWAP_CHAIN_DESC1* requested,const DXGI_SWAP_CHAIN_FULLSCREEN_DESC* full,IDXGIOutput* output,IDXGISwapChain1** result) {
    void** slot=*reinterpret_cast<void***>(self)+15;
    HwndFn original=nullptr;
    AcquireSRWLockShared(&lock);
    for(unsigned i=0;i<hookCount;++i) if(hooks[i].slot==slot){original=hooks[i].original;break;}
    ReleaseSRWLockShared(&lock);
    if(!original){log("ERROR missing original CreateSwapChainForHwnd");return E_UNEXPECTED;}
    RECT rect{}; GetClientRect(hwnd,&rect);
    wchar_t cls[128]{}; GetClassNameW(hwnd,cls,128);
    log("CreateSwapChainForHwnd hwnd=%p class=%ls client=%ldx%ld exstyle=0x%llx fullscreenDesc=%u",static_cast<void*>(hwnd),cls,rect.right-rect.left,rect.bottom-rect.top,static_cast<unsigned long long>(GetWindowLongPtrW(hwnd,GWL_EXSTYLE)),full?1u:0u);
    desc("requested",requested);
    if(tryComposition(self,device,hwnd,requested,full,output,result,cls))return S_OK;
    {
        WindowGuard guard;
        for(auto* t:windows)if(t&&t->hwnd==hwnd&&liveWindow(t)){
            log("DComp original fallback suppressed on live target hwnd=%p",static_cast<void*>(hwnd));
            if(result)*result=nullptr;
            return DXGI_ERROR_INVALID_CALL;
        }
    }
    HRESULT hr=original(self,device,hwnd,requested,full,output,result);
    log("CreateSwapChainForHwnd result=0x%08lx",static_cast<unsigned long>(hr));
    if(SUCCEEDED(hr)&&result&&*result){ DXGI_SWAP_CHAIN_DESC1 actual{}; HRESULT q=(*result)->GetDesc1(&actual);log("GetDesc1 result=0x%08lx",static_cast<unsigned long>(q));if(SUCCEEDED(q))desc("actual",&actual); }
    return hr;
}
void observeFactory(IUnknown* object) noexcept {
    if(!object)return;
    IDXGIFactory2* f=nullptr;
    HRESULT hr=object->QueryInterface(__uuidof(IDXGIFactory2),reinterpret_cast<void**>(&f));
    if(FAILED(hr)||!f){log("Query IDXGIFactory2 result=0x%08lx",static_cast<unsigned long>(hr));return;}
    void** slot=*reinterpret_cast<void***>(f)+15;
    AcquireSRWLockExclusive(&lock);
    bool known=false;
    for(unsigned i=0;i<hookCount;++i)if(hooks[i].slot==slot)known=true;
    if(!known&&hookCount<32){
        void* previous=*slot;
        if(previous!=reinterpret_cast<void*>(&traceHwnd)){
            hooks[hookCount++]={slot,reinterpret_cast<HwndFn>(previous)};
            if(replace(slot,previous,reinterpret_cast<void*>(&traceHwnd)))log("CreateSwapChainForHwnd observer installed");
            else {--hookCount;log("CreateSwapChainForHwnd observer not installed");}
        }
    }
    ReleaseSRWLockExclusive(&lock);
    f->Release();
}
HRESULT WINAPI traceFactory1(REFIID iid,void** result){HRESULT hr=original1(iid,result);log("CreateDXGIFactory1 result=0x%08lx",static_cast<unsigned long>(hr));if(SUCCEEDED(hr)&&result&&*result)observeFactory(reinterpret_cast<IUnknown*>(*result));return hr;}
HRESULT WINAPI traceFactory2(UINT flags,REFIID iid,void** result){HRESULT hr=original2(flags,iid,result);log("CreateDXGIFactory2 flags=0x%x result=0x%08lx",flags,static_cast<unsigned long>(hr));if(SUCCEEDED(hr)&&result&&*result)observeFactory(reinterpret_cast<IUnknown*>(*result));return hr;}
// GetVersionEx reports a compatibility version; ntdll reports the real one.
DWORD windowsBuild() noexcept {
    using RtlGetVersionFn=LONG (WINAPI*)(OSVERSIONINFOW*);
    HMODULE ntdll=GetModuleHandleW(L"ntdll.dll");
    auto query=ntdll?reinterpret_cast<RtlGetVersionFn>(reinterpret_cast<void*>(GetProcAddress(ntdll,"RtlGetVersion"))):nullptr;
    OSVERSIONINFOW v{};v.dwOSVersionInfoSize=sizeof(v);
    return query&&query(&v)==0?v.dwBuildNumber:0;
}
bool transparencyDisabled() noexcept {
    DWORD value=1,bytes=sizeof(value);
    LSTATUS r=RegGetValueW(HKEY_CURRENT_USER,L"Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize",
        L"EnableTransparency",RRF_RT_REG_DWORD,nullptr,&value,&bytes);
    return r==ERROR_SUCCESS&&value==0;
}
void install(HMODULE module) noexcept {
    if(!module)return;
    AcquireSRWLockExclusive(&lock);
    if(installed){ReleaseSRWLockExclusive(&lock);return;}
    installed=true;
    // Only the verified Bitwig JNI module's normal DXGI imports are considered.
    auto base=reinterpret_cast<unsigned char*>(module);
    auto dos=reinterpret_cast<IMAGE_DOS_HEADER*>(base);
    if(dos->e_magic!=IMAGE_DOS_SIGNATURE){ReleaseSRWLockExclusive(&lock);return;}
    auto nt=reinterpret_cast<IMAGE_NT_HEADERS64*>(base+dos->e_lfanew);
    if(nt->Signature!=IMAGE_NT_SIGNATURE||nt->OptionalHeader.Magic!=IMAGE_NT_OPTIONAL_HDR64_MAGIC){ReleaseSRWLockExclusive(&lock);return;}
    auto dir=nt->OptionalHeader.DataDirectory[IMAGE_DIRECTORY_ENTRY_IMPORT];
    unsigned changed=0;
    if(dir.VirtualAddress&&dir.Size){
        auto imports=reinterpret_cast<IMAGE_IMPORT_DESCRIPTOR*>(base+dir.VirtualAddress);
        for(size_t j=0;j<dir.Size/sizeof(IMAGE_IMPORT_DESCRIPTOR)&&imports[j].Name;++j){
            const auto& d=imports[j];
            if(_stricmp(reinterpret_cast<const char*>(base+d.Name),"dxgi.dll")||!d.OriginalFirstThunk||!d.FirstThunk)continue;
            auto names=reinterpret_cast<IMAGE_THUNK_DATA64*>(base+d.OriginalFirstThunk);
            auto slots=reinterpret_cast<IMAGE_THUNK_DATA64*>(base+d.FirstThunk);
            for(size_t i=0;names[i].u1.AddressOfData;++i){
                if(IMAGE_SNAP_BY_ORDINAL64(names[i].u1.Ordinal))continue;
                auto name=reinterpret_cast<IMAGE_IMPORT_BY_NAME*>(base+names[i].u1.AddressOfData);
                auto slot=reinterpret_cast<void**>(&slots[i].u1.Function);
                auto prev=*slot;
                if(!std::strcmp(reinterpret_cast<const char*>(name->Name),"CreateDXGIFactory1")&&!original1){original1=reinterpret_cast<Factory1Fn>(prev);if(replace(slot,prev,reinterpret_cast<void*>(&traceFactory1)))++changed;}
                else if(!std::strcmp(reinterpret_cast<const char*>(name->Name),"CreateDXGIFactory2")&&!original2){original2=reinterpret_cast<Factory2Fn>(prev);if(replace(slot,prev,reinterpret_cast<void*>(&traceFactory2)))++changed;}
            }
        }
    }
    log("Liqwig Glass Beta 3.2; build=%lu transparencyEffects=%d; backdrops fall back where Windows lacks them",
        static_cast<unsigned long>(windowsBuild()),transparencyDisabled()?0:1);
    log("DXGI import observers installed=%u (expected 2)",changed);
    ReleaseSRWLockExclusive(&lock);
}
struct WindowCounts { DWORD pid; unsigned total=0; unsigned noRedirect=0; };
BOOL CALLBACK countWindow(HWND hwnd,LPARAM p){auto& c=*reinterpret_cast<WindowCounts*>(p);DWORD pid=0;GetWindowThreadProcessId(hwnd,&pid);if(pid==c.pid){++c.total;if(GetWindowLongPtrW(hwnd,GWL_EXSTYLE)&WS_EX_NOREDIRECTIONBITMAP)++c.noRedirect;}return TRUE;}
}
extern "C" __declspec(dllexport) std::int64_t __stdcall Java_LiquidGlassNativeProbe_snapshot(void*,void*) {
    std::uint64_t s=0;auto bw=GetModuleHandleW(L"bitwig-jni.dll");auto dxgi=GetModuleHandleW(L"dxgi.dll");auto d3d=GetModuleHandleW(L"d3d12.dll");
    if(bw)s|=1;if(dxgi)s|=2;if(d3d)s|=4;if(dxgi&&GetProcAddress(dxgi,"CreateDXGIFactory1"))s|=8;if(dxgi&&GetProcAddress(dxgi,"CreateDXGIFactory2"))s|=16;
    if(bw&&dxgi)install(bw);
    WindowCounts c{GetCurrentProcessId()};EnumWindows(countWindow,reinterpret_cast<LPARAM>(&c));s|=(static_cast<std::uint64_t>(c.total)&65535)<<8;s|=(static_cast<std::uint64_t>(c.noRedirect)&65535)<<24;
    // Bits 40-61: Windows build (0 = unknown). Bit 62: Transparency effects are off.
    s|=(static_cast<std::uint64_t>(windowsBuild())&0x3fffff)<<40;if(transparencyDisabled())s|=1ull<<62;
    return static_cast<std::int64_t>(s);
}
// A menu is a small window of its own. Java names its size when it paints one.
namespace {
constexpr wchar_t menuKey[]=L"dreirox.LiquidGlass.beta3.Menu"; // 1 = blurred, 2 = left alone
struct MenuSearch { LONG width,height;HWND found; };
BOOL CALLBACK findMenu(HWND hwnd,LPARAM data) noexcept {
    auto& search=*reinterpret_cast<MenuSearch*>(data);DWORD pid=0;GetWindowThreadProcessId(hwnd,&pid);
    if(pid!=GetCurrentProcessId())return TRUE;
    const LONG_PTR style=GetWindowLongPtrW(hwnd,GWL_STYLE);RECT r{};
    if(!(style&WS_POPUP)||(style&WS_CHILD)||(style&WS_CAPTION)==WS_CAPTION||(GetWindowLongPtrW(hwnd,GWL_EXSTYLE)&WS_EX_APPWINDOW)||GetPropW(hwnd,windowKey))return TRUE;
    if(!GetClientRect(hwnd,&r)||r.right!=search.width||r.bottom!=search.height)return TRUE;
    wchar_t cls[32]{};GetClassNameW(hwnd,cls,31);if(_wcsnicmp(cls,L"bitwig",6)!=0)return TRUE;
    search.found=hwnd;return FALSE;
}
bool blurMenu(HWND hwnd) noexcept {
    HMODULE user=GetModuleHandleW(L"user32.dll");
    auto apply=user?reinterpret_cast<ApplyCompositionAttribute>(GetProcAddress(user,"SetWindowCompositionAttribute")):nullptr;
    if(!apply||windowsBuild()<22000||transparencyDisabled())return false; // before Windows 11 the corners would stay square
    const int round=2;if(FAILED(DwmSetWindowAttribute(hwnd,33,&round,sizeof(round))))return false;
    GlassAccentPolicy accent{4,0,0x10141414u,0};GlassCompositionAttribute data{19,&accent,sizeof(accent)};
    return apply(hwnd,&data)!=FALSE;
}
}
extern "C" __declspec(dllexport) void __stdcall Java_LiquidGlassNativeProbe_dim(void*,void*,std::int32_t percent) { liquid::setDim(percent); }
extern "C" __declspec(dllexport) unsigned char __stdcall Java_LiquidGlassNativeProbe_menu(void*,void*,std::int32_t width,std::int32_t height,unsigned char blur) {
    MenuSearch search{width,height,nullptr};EnumWindows(findMenu,reinterpret_cast<LPARAM>(&search));
    const HWND hwnd=search.found;if(!hwnd)return 0;
    if(const auto done=reinterpret_cast<std::intptr_t>(GetPropW(hwnd,menuKey)))return done==1;
    // Windows' old menu shadow is a square and shows behind the round corner.
    const ULONG_PTR style=GetClassLongPtrW(hwnd,GCL_STYLE);if(style&CS_DROPSHADOW)SetClassLongPtrW(hwnd,GCL_STYLE,static_cast<LONG_PTR>(style&~static_cast<ULONG_PTR>(CS_DROPSHADOW)));
    const bool blurred=blur&&blurMenu(hwnd);SetPropW(hwnd,menuKey,reinterpret_cast<HANDLE>(static_cast<INT_PTR>(blurred?1:2)));
    static bool told=false;if(!told){told=true;log("Liquid backdrop menu %dx%d shadow=%d blur=%d",width,height,style&CS_DROPSHADOW?1:0,blurred?1:0);}
    return blurred;
}
// Java sends the panels of one window one by one: x, y, width and height in 16 bits each. The last one completes the list.
extern "C" __declspec(dllexport) unsigned char __stdcall Java_LiquidGlassNativeProbe_panel(void*,void*,std::int32_t width,std::int32_t height,std::int32_t index,std::int32_t count,std::int64_t box) {
    static liquid::Layout next; // Java calls this under a lock of its own
    if(width<=0||height<=0||count<0||count>liquid::maxPanels||index<0||(count&&index>=count))return 0;
    if(!index){next=liquid::Layout{};next.width=width;next.height=height;next.count=count;}
    if(count){
        const auto bits=static_cast<std::uint64_t>(box);const auto part=[bits](int shift){return static_cast<float>((bits>>shift)&0xffff);};
        next.panels[index]={part(48),part(32),static_cast<float>((bits>>16)&0x7fff),static_cast<float>(bits&0x7fff),((bits>>31)&1)!=0};
        next.light=((bits>>15)&1)!=0;
        if(index<count-1)return 0;
    }
    return liquid::store(next)?1:0;
}
