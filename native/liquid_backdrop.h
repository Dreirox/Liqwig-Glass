#pragma once
// The "Glass" backdrop: the live, blurred desktop behind the window, bent at the edges of Bitwig's panels.
// Windows does not let an effect move its live background. It does allow a second picture of a part of the window, and
// that picture may be stretched and mirrored. Each edge is therefore made of thin slices of the panel's own background.
// Everything runs on a thread of its own; Bitwig's threads only leave messages here and never wait.
#include "composition.h"
#include <hstring.h>
#include <algorithm>
#include <cmath>
#include <iterator>
#include <utility>
namespace liquid {
using namespace composition;
struct Panel { float x,y,w,h;bool dense=false;bool operator==(const Panel& o) const noexcept {return x==o.x&&y==o.y&&w==o.w&&h==o.h&&dense==o.dense;} }; // dense: many small controls
constexpr int maxPanels=12,maxWindows=16,maxLayouts=8,slices=14,fewSlices=5;
constexpr float rim=30,reach=62; // width of the bent edge, and how far it looks into the panel

// The desktop can be bright. A dark veil keeps text readable, and tells panels, dense panels and the space between them apart.
constexpr int veilGaps=66,veilPanel=40,veilDense=84; // of 255
constexpr int usualDim=40; // percent; the strengths above belong to it
inline int veil(int strength,int dim) noexcept { return std::clamp(strength*std::clamp(dim,0,100)/usualDim,0,230); }
/** Where the light at distance t from the edge comes from: the closer to the edge, the further inside. */
inline float bend(float t,float width,float depth) noexcept { const float q=1-t/width;return t+depth*q*q; }
struct Slice { float out0,out1,in0,in1,scale,shift; }; // out = in*scale+shift, measured from the panel's edge
inline Slice slice(int i,float width,float depth,int count=slices) noexcept {
    Slice s{};s.out0=width*i/count;s.out1=width*(i+1)/count;s.in0=bend(s.out0,width,depth);s.in1=bend(s.out1,width,depth);
    float d=s.in1-s.in0;if(std::fabs(d)<.3f){d=d<0?-.3f:.3f;s.in1=s.in0+d;}
    s.scale=(s.out1-s.out0)/d;s.shift=s.out0-s.in0*s.scale;return s;
}
/** Panels too small for the full edge get a narrower one. */
inline float fit(const Panel& p) noexcept { return std::min(1.f,std::min(p.w,p.h)/(2.4f*(rim+reach))); }

template<class T> class Ref {
    T* p=nullptr;
public:
    Ref()=default;Ref(const Ref& o) noexcept:p(o.p){if(p)p->AddRef();}Ref(Ref&& o) noexcept:p(std::exchange(o.p,nullptr)){}
    Ref& operator=(Ref o) noexcept {std::swap(p,o.p);return *this;}~Ref(){reset();}
    void reset() noexcept {if(auto old=std::exchange(p,nullptr))old->Release();}
    T** put() noexcept {reset();return &p;}T* get() const noexcept {return p;}T* operator->() const noexcept {return p;}explicit operator bool() const noexcept {return p!=nullptr;}
    template<class U> Ref<U> as() const noexcept {Ref<U> r;if(p)p->QueryInterface(id<U>,reinterpret_cast<void**>(r.put()));return r;}
};
struct Layout { int width=0,height=0,count=0;unsigned version=0;bool light=false; // fewer slices, for slow computers
    Panel panels[maxPanels]{}; };
using Logger=void(*)(const char*,...) noexcept;

struct Shared { // guarded by lock
    SRWLOCK lock=SRWLOCK_INIT;
    HWND wanted[maxWindows]{},refused[maxWindows]{};
    Layout layouts[maxLayouts]{};unsigned clock=0;
    HANDLE wake=nullptr;bool started=false,broken=false;int dim=usualDim;
};
inline Shared shared;
inline Logger logger=nullptr;
struct Guard { Guard() noexcept {AcquireSRWLockExclusive(&shared.lock);}~Guard(){ReleaseSRWLockExclusive(&shared.lock);} };

/** How dark the veil is, in percent. */
inline void setDim(int percent) noexcept {
    Guard guard;percent=std::clamp(percent,0,100);if(shared.dim==percent)return;
    shared.dim=percent;if(shared.wake)SetEvent(shared.wake);
}
/** A new layout for windows of this size. Returns whether anything changed. */
inline bool store(const Layout& next) noexcept {
    Guard guard;Layout* slot=nullptr;
    for(auto& l:shared.layouts)if(l.version&&l.width==next.width&&l.height==next.height)slot=&l;
    if(slot&&slot->count==next.count&&slot->light==next.light&&std::equal(next.panels,next.panels+next.count,slot->panels))return false;
    if(!slot&&!next.count)return false; // menus and dialogs have no panels
    if(!slot){slot=shared.layouts;for(auto& l:shared.layouts)if(l.version<slot->version)slot=&l;} // the oldest one
    const unsigned version=++shared.clock;*slot=next;slot->version=version;
    if(shared.wake)SetEvent(shared.wake);
    return true;
}
inline Layout find(int width,int height) noexcept {
    Guard guard;for(auto& l:shared.layouts)if(l.version&&l.width==width&&l.height==height)return l;
    Layout none;none.width=width;none.height=height;return none;
}

struct Glass {
    HWND hwnd=nullptr;Ref<ICompositionTarget> target;Ref<IContainerVisual> root;Ref<IVisual> plain,veil,edges;
    int width=0,height=0;unsigned version=~0u;bool ambiguous=false,light=false;
    struct Pane { Panel box{};Ref<IVisual> picture; } panes[maxPanels]; // finished panels, used again as long as they do not change
};
class Painter {
    Ref<IInspectable> object;Ref<ICompositor> compositor;Ref<ICompositor6> six;Ref<ICompositionBrush> desktop,gaps,panelVeil,denseVeil;Glass windows[maxWindows];int dimmed=usualDim;
    bool check(const char* what,HRESULT hr) noexcept { if(logger)logger("Liquid backdrop %s result=0x%08lx",what,static_cast<unsigned long>(hr));return SUCCEEDED(hr); }
    HRESULT backgroundSprite(Ref<IVisual>& out) noexcept { return sprite(desktop,out); }
    HRESULT sprite(const Ref<ICompositionBrush>& brush,Ref<IVisual>& out) noexcept {
        Ref<ISpriteVisual> s;HRESULT hr=compositor->CreateSpriteVisual(s.put());if(FAILED(hr))return hr;
        if(FAILED(hr=s->SetBrush(brush.get())))return hr;
        out=s.as<IVisual>();return out?S_OK:E_NOINTERFACE;
    }
    HRESULT edge(IVisualCollection* to,IVisual* from,const Panel& p,int count) noexcept {
        const float size=fit(p),width=rim*size,depth=reach*size;if(width<4)return S_OK;
        for(int i=0;i<count;++i){
            const Slice s=slice(i,width,depth,count);
            for(int side=0;side<4;++side){
                const bool vertical=side>=2,opposite=(side&1)!=0;const float full=vertical?p.h:p.w,cut=s.out0; // corners meet diagonally
                float low=std::min(s.in0,s.in1),high=std::max(s.in0,s.in1),shift=s.shift;
                if(opposite){const float keep=low;low=full-high;high=full-keep;shift=full-shift-full*s.scale;}
                Ref<IInspectable> copy;HRESULT hr=six->CreateRedirectVisualWithSourceVisual(from,copy.put());if(FAILED(hr))return hr;
                auto v=copy.as<IVisual>();if(!v)return E_NOINTERFACE;
                Ref<IInspectable> clip;
                hr=vertical?compositor->CreateInsetClipWithInsets(cut,low,cut,full-high,clip.put()):compositor->CreateInsetClipWithInsets(low,cut,full-high,cut,clip.put());
                if(FAILED(hr))return hr;
                auto shape=clip.as<ICompositionClip>();
                if(FAILED(hr=v->SetSize({p.w,p.h}))||FAILED(hr=v->SetClip(shape.get()))||FAILED(hr=v->SetScale(vertical?Vector3{1,s.scale,1}:Vector3{s.scale,1,1}))
                    ||FAILED(hr=v->SetOffset(vertical?Vector3{0,shift,0}:Vector3{shift,0,0}))||FAILED(hr=to->InsertAtTop(v.get())))return hr;
            }
        }
        return S_OK;
    }
    /** One panel: its plain background, the bent edges and the veil, in a container that is moved into place. */
    HRESULT pane(const Panel& p,int count,Ref<IVisual>& out) noexcept {
        Ref<IContainerVisual> all;HRESULT hr=compositor->CreateContainerVisual(all.put());if(FAILED(hr))return hr;
        Ref<IVisualCollection> to;Ref<IVisual> plain,veil;auto place=all.as<IVisual>();if(!place)return E_NOINTERFACE;
        if(FAILED(hr=all->Children(to.put()))||FAILED(hr=backgroundSprite(plain))||FAILED(hr=plain->SetSize({p.w,p.h}))||FAILED(hr=to->InsertAtTop(plain.get()))
            ||FAILED(hr=edge(to.get(),plain.get(),p,count))||FAILED(hr=sprite(p.dense?denseVeil:panelVeil,veil))||FAILED(hr=veil->SetSize({p.w,p.h}))
            ||FAILED(hr=to->InsertAtTop(veil.get()))||FAILED(hr=place->SetSize({p.w,p.h}))||FAILED(hr=place->SetOffset({p.x,p.y,0})))return hr;
        out=std::move(place);return S_OK;
    }
    HRESULT build(Glass& g,const Layout& layout) noexcept {
        Ref<IContainerVisual> all;HRESULT hr=compositor->CreateContainerVisual(all.put());if(FAILED(hr))return hr;
        Ref<IVisualCollection> to;if(FAILED(hr=all->Children(to.put())))return hr;
        Glass::Pane next[maxPanels];Ref<IVisualCollection> old;
        if(g.edges){auto before=g.edges.as<IContainerVisual>();if(before)before->Children(old.put());}
        for(int i=0;i<layout.count;++i){
            next[i].box=layout.panels[i];
            if(g.light==layout.light)for(auto& done:g.panes)if(done.picture&&done.box==layout.panels[i]){next[i].picture=done.picture;break;}
            if(next[i].picture){if(old)old->Remove(next[i].picture.get());} // a picture can only be in one place
            else if(FAILED(hr=pane(layout.panels[i],layout.light?fewSlices:slices,next[i].picture)))return hr;
            if(FAILED(hr=to->InsertAtTop(next[i].picture.get())))return hr;
        }
        Ref<IVisualCollection> children;if(FAILED(hr=g.root->Children(children.put())))return hr;
        auto shown=all.as<IVisual>();children->RemoveAll();children->InsertAtTop(g.plain.get());children->InsertAtTop(g.veil.get());
        if(FAILED(hr=children->InsertAtTop(shown.get())))return hr;
        std::move(std::begin(next),std::end(next),std::begin(g.panes));g.light=layout.light;
        g.edges=std::move(shown);return S_OK;
    }
    HRESULT attach(Glass& g,HWND hwnd) noexcept {
        auto interop=object.as<IDesktopInterop>();if(!interop)return E_NOINTERFACE;
        Ref<IInspectable> raw;HRESULT hr=interop->CreateDesktopWindowTarget(hwnd,FALSE,raw.put());if(FAILED(hr))return hr; // below Bitwig's own picture
        g.target=raw.as<ICompositionTarget>();if(!g.target)return E_NOINTERFACE;
        if(FAILED(hr=compositor->CreateContainerVisual(g.root.put()))||FAILED(hr=backgroundSprite(g.plain))||FAILED(hr=sprite(gaps,g.veil)))return hr;
        auto root=g.root.as<IVisual>();auto rootSize=root.as<IVisual2>(),plainSize=g.plain.as<IVisual2>(),veilSize=g.veil.as<IVisual2>();if(!rootSize||!plainSize||!veilSize)return E_NOINTERFACE;
        rootSize->SetRelativeSizeAdjustment({1,1});plainSize->SetRelativeSizeAdjustment({1,1});veilSize->SetRelativeSizeAdjustment({1,1}); // follow the window by themselves
        Ref<IVisualCollection> children;if(FAILED(hr=g.root->Children(children.put()))||FAILED(hr=children->InsertAtTop(g.plain.get())))return hr;
        g.hwnd=hwnd;return g.target->SetRoot(root.get());
    }
    static void drop(Glass& g) noexcept { if(g.target&&IsWindow(g.hwnd))g.target->SetRoot(nullptr);g=Glass{}; }
public:
    bool start() noexcept {
        HMODULE base=LoadLibraryW(L"combase.dll"),core=LoadLibraryW(L"CoreMessaging.dll");if(!base||!core){check("libraries",E_FAIL);return false;}
        const auto get=[](HMODULE m,const char* n){return reinterpret_cast<void*>(GetProcAddress(m,n));};
        const auto init=reinterpret_cast<HRESULT(WINAPI*)(int)>(get(base,"RoInitialize"));
        const auto text=reinterpret_cast<HRESULT(WINAPI*)(const wchar_t*,UINT32,HSTRING*)>(get(base,"WindowsCreateString"));
        const auto freeText=reinterpret_cast<HRESULT(WINAPI*)(HSTRING)>(get(base,"WindowsDeleteString"));
        const auto activate=reinterpret_cast<HRESULT(WINAPI*)(HSTRING,IInspectable**)>(get(base,"RoActivateInstance"));
        struct QueueOptions{DWORD size;int thread,apartment;};
        const auto queue=reinterpret_cast<HRESULT(WINAPI*)(QueueOptions,IUnknown**)>(get(core,"CreateDispatcherQueueController"));
        if(!init||!text||!freeText||!activate||!queue){check("functions",E_NOTIMPL);return false;}
        if(!check("apartment",init(0)))return false;
        static IUnknown* controller=nullptr; // lives as long as the thread
        if(!check("queue",queue({sizeof(QueueOptions),2,0},&controller)))return false;
        const wchar_t name[]=L"Windows.UI.Composition.Compositor";HSTRING s=nullptr;
        if(!check("name",text(name,static_cast<UINT32>(sizeof(name)/sizeof(*name)-1),&s)))return false;
        const HRESULT hr=activate(s,object.put());freeText(s);if(!check("compositor",hr))return false;
        compositor=object.as<ICompositor>();six=object.as<ICompositor6>();auto three=object.as<ICompositor3>();if(!compositor||!six||!three){check("interfaces",E_NOINTERFACE);return false;}
        Ref<IInspectable> brush;if(!check("live background",three->CreateHostBackdropBrush(brush.put())))return false;
        desktop=brush.as<ICompositionBrush>();
        const auto dark=[this](int alpha,Ref<ICompositionBrush>& out){Ref<IInspectable> c;const HRESULT made=compositor->CreateColorBrushWithColor({static_cast<BYTE>(alpha),8,8,10},c.put());out=c.as<ICompositionBrush>();return SUCCEEDED(made)&&out;};
        return desktop&&dark(veilGaps,gaps)&&dark(veilPanel,panelVeil)&&dark(veilDense,denseVeil);
    }
    static void paint(const Ref<ICompositionBrush>& brush,int alpha) noexcept {
        auto color=brush.as<ICompositionColorBrush>();if(color)color->SetColor({static_cast<BYTE>(alpha),8,8,10});
    }
    void update() noexcept {
        int dim;{Guard guard;dim=shared.dim;}
        if(dim!=dimmed){dimmed=dim;paint(gaps,veil(veilGaps,dim));paint(panelVeil,veil(veilPanel,dim));paint(denseVeil,veil(veilDense,dim));}
        HWND wanted[maxWindows];{Guard guard;std::copy(std::begin(shared.wanted),std::end(shared.wanted),wanted);}
        for(auto& g:windows)if(g.hwnd&&(!IsWindow(g.hwnd)||std::find(std::begin(wanted),std::end(wanted),g.hwnd)==std::end(wanted)))drop(g);
        for(HWND hwnd:wanted){
            if(!hwnd||!IsWindow(hwnd))continue;
            Glass* g=nullptr;for(auto& w:windows)if(w.hwnd==hwnd)g=&w;
            HRESULT hr=S_OK;
            if(!g){
                for(auto& w:windows)if(!w.hwnd){g=&w;break;}
                if(!g)continue;
                hr=attach(*g,hwnd);check("attach",hr);
            }
            RECT r{};if(SUCCEEDED(hr)&&GetClientRect(hwnd,&r)&&r.right>0&&r.bottom>0&&!IsIconic(hwnd)){
                Layout layout=find(r.right,r.bottom);
                // Two windows of the same size cannot be told apart: bend only their own edges then.
                bool twin=false;for(HWND other:wanted){RECT o{};if(other&&other!=hwnd&&IsWindowVisible(other)&&GetClientRect(other,&o)&&o.right==r.right&&o.bottom==r.bottom)twin=true;}
                if(twin||!layout.count){layout.count=1;layout.panels[0]={0,0,static_cast<float>(r.right),static_cast<float>(r.bottom)};}
                if(g->width!=r.right||g->height!=r.bottom||g->version!=layout.version||g->ambiguous!=twin){
                    hr=build(*g,layout);g->width=r.right;g->height=r.bottom;g->version=layout.version;g->ambiguous=twin;
                    if(FAILED(hr))check("edges",hr);
                }
            }
            if(FAILED(hr)){
                drop(*g);Guard guard;for(auto& w:shared.wanted)if(w==hwnd)w=nullptr;
                for(auto& w:shared.refused)if(!w){w=hwnd;break;}
            }
        }
    }
};
inline DWORD WINAPI run(void*) {
    static Painter painter;
    if(!painter.start()){Guard guard;shared.broken=true;return 0;}
    for(;;){
        MSG m;while(PeekMessageW(&m,nullptr,0,0,PM_REMOVE)){TranslateMessage(&m);DispatchMessageW(&m);}
        painter.update();
        bool any=false;{Guard guard;for(HWND h:shared.wanted)any=any||h;}
        while(PeekMessageW(&m,nullptr,0,0,PM_REMOVE)){TranslateMessage(&m);DispatchMessageW(&m);} // hand the changes to Windows
        MsgWaitForMultipleObjects(1,&shared.wake,FALSE,any?250:INFINITE,QS_ALLINPUT);
    }
}
/** Puts the glass behind this window. Returns at once; ask refused() later whether Windows accepted it. */
inline bool enable(HWND hwnd,Logger log) noexcept {
    Guard guard;logger=log;if(shared.broken)return false;
    for(auto& w:shared.refused)if(w==hwnd)w=nullptr;
    if(!shared.started){
        shared.wake=CreateEventW(nullptr,FALSE,FALSE,nullptr);if(!shared.wake)return false;
        HANDLE thread=CreateThread(nullptr,0,run,nullptr,0,nullptr);if(!thread)return false;
        CloseHandle(thread);shared.started=true;
    }
    bool known=false;for(HWND w:shared.wanted)known=known||w==hwnd;
    if(!known){HWND* slot=nullptr;for(auto& w:shared.wanted)if(!w||!IsWindow(w)){slot=&w;break;}if(!slot)return false;*slot=hwnd;}
    SetEvent(shared.wake);return true;
}
inline void disable(HWND hwnd) noexcept {
    Guard guard;for(auto& w:shared.wanted)if(w==hwnd)w=nullptr;
    for(auto& w:shared.refused)if(w==hwnd)w=nullptr;
    if(shared.wake)SetEvent(shared.wake);
}
inline bool refused(HWND hwnd) noexcept {
    Guard guard;if(shared.broken)return true;
    for(HWND w:shared.refused)if(w==hwnd)return true;
    return false;
}
}
