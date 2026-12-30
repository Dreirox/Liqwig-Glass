#pragma once
// The parts of Windows.UI.Composition that liquid_backdrop.h uses. The interface numbers and the order of their methods
// come from Microsoft's "windows" package; methods that are not used only keep their place in the table.
#include <windows.h>
#include <inspectable.h>
namespace composition {
struct Vector2{float x,y;};struct Color{BYTE a,r,g,b;};struct Vector3{float x,y,z;};
struct ICompositor;struct ICompositor3;struct ICompositor6;struct ICompositionTarget;struct IContainerVisual;struct IVisualCollection;struct ISpriteVisual;struct IVisual;struct IVisual2;struct ICompositionBrush;struct ICompositionColorBrush;struct ICompositionClip;
struct ICompositor:IInspectable{
    virtual void STDMETHODCALLTYPE unused0()=0;
    virtual void STDMETHODCALLTYPE unused1()=0;
    virtual HRESULT STDMETHODCALLTYPE CreateColorBrushWithColor(Color,IInspectable**)=0;
    virtual HRESULT STDMETHODCALLTYPE CreateContainerVisual(IContainerVisual**)=0;
    virtual void STDMETHODCALLTYPE unused4()=0;
    virtual void STDMETHODCALLTYPE unused5()=0;
    virtual void STDMETHODCALLTYPE unused6()=0;
    virtual void STDMETHODCALLTYPE unused7()=0;
    virtual void STDMETHODCALLTYPE unused8()=0;
    virtual void STDMETHODCALLTYPE unused9()=0;
    virtual HRESULT STDMETHODCALLTYPE CreateInsetClipWithInsets(float,float,float,float,IInspectable**)=0;
    virtual void STDMETHODCALLTYPE unused11()=0;
    virtual void STDMETHODCALLTYPE unused12()=0;
    virtual void STDMETHODCALLTYPE unused13()=0;
    virtual void STDMETHODCALLTYPE unused14()=0;
    virtual void STDMETHODCALLTYPE unused15()=0;
    virtual HRESULT STDMETHODCALLTYPE CreateSpriteVisual(ISpriteVisual**)=0;
    virtual void STDMETHODCALLTYPE unused17()=0;
    virtual void STDMETHODCALLTYPE unused18()=0;
    virtual void STDMETHODCALLTYPE unused19()=0;
    virtual void STDMETHODCALLTYPE unused20()=0;
    virtual void STDMETHODCALLTYPE unused21()=0;
    virtual void STDMETHODCALLTYPE unused22()=0;
    virtual void STDMETHODCALLTYPE unused23()=0;
};
struct ICompositor3:IInspectable{
    virtual HRESULT STDMETHODCALLTYPE CreateHostBackdropBrush(IInspectable**)=0;
};
struct ICompositor6:IInspectable{
    virtual void STDMETHODCALLTYPE unused0()=0;
    virtual void STDMETHODCALLTYPE unused1()=0;
    virtual void STDMETHODCALLTYPE unused2()=0;
    virtual HRESULT STDMETHODCALLTYPE CreateRedirectVisualWithSourceVisual(IInspectable*,IInspectable**)=0;
    virtual void STDMETHODCALLTYPE unused4()=0;
};
struct ICompositionTarget:IInspectable{
    virtual void STDMETHODCALLTYPE unused0()=0;
    virtual HRESULT STDMETHODCALLTYPE SetRoot(IInspectable*)=0;
};
struct IContainerVisual:IInspectable{
    virtual HRESULT STDMETHODCALLTYPE Children(IVisualCollection**)=0;
};
struct IVisualCollection:IInspectable{
    virtual void STDMETHODCALLTYPE unused0()=0;
    virtual void STDMETHODCALLTYPE unused1()=0;
    virtual void STDMETHODCALLTYPE unused2()=0;
    virtual HRESULT STDMETHODCALLTYPE InsertAtTop(IInspectable*)=0;
    virtual void STDMETHODCALLTYPE unused4()=0;
    virtual HRESULT STDMETHODCALLTYPE Remove(IInspectable*)=0;
    virtual HRESULT STDMETHODCALLTYPE RemoveAll()=0;
};
struct ISpriteVisual:IInspectable{
    virtual void STDMETHODCALLTYPE unused0()=0;
    virtual HRESULT STDMETHODCALLTYPE SetBrush(IInspectable*)=0;
};
struct IVisual:IInspectable{
    virtual void STDMETHODCALLTYPE unused0()=0;
    virtual void STDMETHODCALLTYPE unused1()=0;
    virtual void STDMETHODCALLTYPE unused2()=0;
    virtual void STDMETHODCALLTYPE unused3()=0;
    virtual void STDMETHODCALLTYPE unused4()=0;
    virtual void STDMETHODCALLTYPE unused5()=0;
    virtual void STDMETHODCALLTYPE unused6()=0;
    virtual void STDMETHODCALLTYPE unused7()=0;
    virtual void STDMETHODCALLTYPE unused8()=0;
    virtual HRESULT STDMETHODCALLTYPE SetClip(IInspectable*)=0;
    virtual void STDMETHODCALLTYPE unused10()=0;
    virtual void STDMETHODCALLTYPE unused11()=0;
    virtual void STDMETHODCALLTYPE unused12()=0;
    virtual void STDMETHODCALLTYPE unused13()=0;
    virtual void STDMETHODCALLTYPE unused14()=0;
    virtual HRESULT STDMETHODCALLTYPE SetOffset(Vector3)=0;
    virtual void STDMETHODCALLTYPE unused16()=0;
    virtual void STDMETHODCALLTYPE unused17()=0;
    virtual void STDMETHODCALLTYPE unused18()=0;
    virtual void STDMETHODCALLTYPE unused19()=0;
    virtual void STDMETHODCALLTYPE unused20()=0;
    virtual void STDMETHODCALLTYPE unused21()=0;
    virtual void STDMETHODCALLTYPE unused22()=0;
    virtual void STDMETHODCALLTYPE unused23()=0;
    virtual void STDMETHODCALLTYPE unused24()=0;
    virtual void STDMETHODCALLTYPE unused25()=0;
    virtual void STDMETHODCALLTYPE unused26()=0;
    virtual void STDMETHODCALLTYPE unused27()=0;
    virtual HRESULT STDMETHODCALLTYPE SetScale(Vector3)=0;
    virtual void STDMETHODCALLTYPE unused29()=0;
    virtual HRESULT STDMETHODCALLTYPE SetSize(Vector2)=0;
    virtual void STDMETHODCALLTYPE unused31()=0;
    virtual void STDMETHODCALLTYPE unused32()=0;
};
struct IVisual2:IInspectable{
    virtual void STDMETHODCALLTYPE unused0()=0;
    virtual void STDMETHODCALLTYPE unused1()=0;
    virtual void STDMETHODCALLTYPE unused2()=0;
    virtual void STDMETHODCALLTYPE unused3()=0;
    virtual void STDMETHODCALLTYPE unused4()=0;
    virtual HRESULT STDMETHODCALLTYPE SetRelativeSizeAdjustment(Vector2)=0;
};
struct ICompositionBrush:IInspectable{
};
struct ICompositionColorBrush:IInspectable{
    virtual void STDMETHODCALLTYPE unused0()=0;
    virtual HRESULT STDMETHODCALLTYPE SetColor(Color)=0;
};
struct ICompositionClip:IInspectable{
};
template<class T> inline const GUID id{};
template<> inline const GUID id<ICompositor> ={0xb403ca50,0x7f8c,0x4e83,{0x98,0x5f,0xcc,0x45,0x06,0x00,0x36,0xd8}};
template<> inline const GUID id<ICompositor3> ={0xc9dd8ef0,0x6eb1,0x4e3c,{0xa6,0x58,0x67,0x5d,0x9c,0x64,0xd4,0xab}};
template<> inline const GUID id<ICompositor6> ={0x7a38b2bd,0xcec8,0x4eeb,{0x83,0x0f,0xd8,0xd0,0x7a,0xed,0xeb,0xc3}};
template<> inline const GUID id<ICompositionTarget> ={0xa1bea8ba,0xd726,0x4663,{0x81,0x29,0x6b,0x5e,0x79,0x27,0xff,0xa6}};
template<> inline const GUID id<IContainerVisual> ={0x02f6bc74,0xed20,0x4773,{0xaf,0xe6,0xd4,0x9b,0x4a,0x93,0xdb,0x32}};
template<> inline const GUID id<IVisualCollection> ={0x8b745505,0xfd3e,0x4a98,{0x84,0xa8,0xe9,0x49,0x46,0x8c,0x6b,0xcb}};
template<> inline const GUID id<ISpriteVisual> ={0x08e05581,0x1ad1,0x4f97,{0x97,0x57,0x40,0x2d,0x76,0xe4,0x23,0x3b}};
template<> inline const GUID id<IVisual> ={0x117e202d,0xa859,0x4c89,{0x87,0x3b,0xc2,0xaa,0x56,0x67,0x88,0xe3}};
template<> inline const GUID id<IVisual2> ={0x3052b611,0x56c3,0x4c3e,{0x8b,0xf3,0xf6,0xe1,0xad,0x47,0x3f,0x06}};
template<> inline const GUID id<ICompositionBrush> ={0xab0d7608,0x30c0,0x40e9,{0xb5,0x68,0xb6,0x0a,0x6b,0xd1,0xfb,0x46}};
template<> inline const GUID id<ICompositionColorBrush> ={0x2b264c5e,0xbf35,0x4831,{0x86,0x42,0xcf,0x70,0xc2,0x0f,0xff,0x2f}};
template<> inline const GUID id<ICompositionClip> ={0x1ccd2a52,0xcfc7,0x4ace,{0x99,0x83,0x14,0x6b,0xb8,0xeb,0x6a,0x3c}};
struct IDesktopInterop:IUnknown{
    virtual HRESULT STDMETHODCALLTYPE CreateDesktopWindowTarget(HWND,BOOL,IInspectable**)=0;
    virtual HRESULT STDMETHODCALLTYPE EnsureOnThread(DWORD)=0;
};
template<> inline const GUID id<IDesktopInterop> ={0x29e691fa,0x4567,0x4dca,{0xb3,0x19,0xd0,0xf2,0x07,0xeb,0x68,0x07}};
}
