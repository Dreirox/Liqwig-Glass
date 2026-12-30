#include <windows.h>
#include "liquid_backdrop.h"
#include <cstdio>
#include <cstdlib>
#define CHECK(x) do{++checks;if(!(x)){std::printf("FAILED line %d: %s\n",__LINE__,#x);return 1;}}while(0)
int main(){
    int checks=0;using namespace liquid;
    for(float size:{1.f,.7f,.3f}){
        const float width=rim*size,depth=reach*size;float lastOut=0,lastIn=bend(0,width,depth);
        for(int i=0;i<slices;++i){
            const Slice s=slice(i,width,depth);
            CHECK(std::fabs(s.out0-lastOut)<.001f&&std::fabs(s.in0-lastIn)<.35f); // no gap and no jump between the slices
            CHECK(std::fabs(s.in0*s.scale+s.shift-s.out0)<.01f&&std::fabs(s.in1*s.scale+s.shift-s.out1)<.01f);
            CHECK(std::min(s.in0,s.in1)>=0&&std::max(s.in0,s.in1)<=width+depth);
            // the opposite edge is the mirror image
            const float full=700,shift=full-s.shift-full*s.scale;CHECK(std::fabs((full-s.in0)*s.scale+shift-(full-s.out0))<.05f);
            lastOut=s.out1;lastIn=s.in1;
        }
        CHECK(std::fabs(lastOut-width)<.001f&&std::fabs(lastIn-width)<.4f); // flows into the plain background
    }
    CHECK(fit({0,0,1900,1000})==1.f&&fit({0,0,1900,100})<.5f&&fit({0,0,100,100})*(rim+reach)<50.f);
    Layout a;a.width=1920;a.height=1080;a.count=2;a.panels[0]={1,2,300,400};a.panels[1]={310,2,900,400};
    CHECK(store(a)&&!store(a));a.panels[1].x=320;CHECK(store(a)&&find(1920,1080).panels[1].x==320&&find(1920,1080).count==2);
    CHECK(find(800,600).count==0&&find(800,600).version==0&&find(800,600).width==800);
    for(int i=0;i<20;++i){Layout b;b.width=100+i;b.height=100;b.count=1;b.panels[0]={0,0,50,50};CHECK(store(b));CHECK(find(100+i,100).count==1);}
    CHECK(find(119,100).count==1&&find(118,100).count==1&&find(1920,1080).count==0); // only the newest sizes are kept
    {Layout menu;menu.width=333;menu.height=222;CHECK(!store(menu)&&find(119,100).count==1);Layout closed;closed.width=119;closed.height=100;CHECK(store(closed)&&find(119,100).count==0);}
    HWND h=reinterpret_cast<HWND>(static_cast<INT_PTR>(0x1234));disable(h);CHECK(!refused(h));
    // no composition here (or no window): it has to be refused, never hang or crash
    if(enable(h,nullptr)){for(int i=0;i<60&&!refused(h);++i)Sleep(50);std::printf("refused=%d\n",refused(h));}
    {Layout l;l.width=640;l.height=480;l.count=1;l.panels[0]={1,1,300,200};CHECK(store(l)&&!store(l));l.light=true;CHECK(store(l));l.panels[0].dense=true;CHECK(store(l)&&!store(l));}
    for(int i=0;i<fewSlices;++i){const Slice s=slice(i,rim,reach,fewSlices);CHECK(s.out1>s.out0);}
    CHECK(veilDense>veilGaps&&veilGaps>veilPanel);CHECK(veil(veilDense,usualDim)==veilDense&&veil(veilPanel,0)==0&&veil(veilDense,100)==210&&veil(veilDense,900)==210);setDim(70);CHECK(shared.dim==70);setDim(usualDim);
    std::printf("liquid backdrop checks passed: %d\n",checks);std::fflush(stdout);ExitProcess(0);
}
