#include "backdrop_policy.h"
#include <cassert>
#include <initializer_list>
#include <cstring>
#include <cstdio>
int main(){
    constexpr int expected[]={1,3,1,2,4,1};
    constexpr const char* names[]={"Clear / no blur","Acrylic","Hyperglass","Mica","Mica Alt","Glass"};
    for(int i=0;i<6;++i){
        assert(glassBackdrop::fromSetting(char('0'+i))==i);
        assert(glassBackdrop::systemMaterial(i)==expected[i]);
        assert(glassBackdrop::mica(i)==(i==3||i==4));
        assert(std::strcmp(glassBackdrop::name(i),names[i])==0);
    }
    for(char c: {'6','9','x','\0','-'}) assert(glassBackdrop::fromSetting(c)==1);
    // Windows 10: every system material becomes Hyperglass; Clear and Hyperglass stay.
    constexpr int legacy[]={0,2,2,2,2,5};
    for(int i=0;i<6;++i){
        assert(glassBackdrop::withoutSystemMaterial(i)==legacy[i]);
        assert(glassBackdrop::usesSystemMaterial(i)==(i==1||i==3||i==4));
        assert(glassBackdrop::needsLegacyAlpha(i,false)==(i==0));
        assert(!glassBackdrop::needsLegacyAlpha(i,true));
    }
    assert(glassBackdrop::withoutHyperglass(true)==1);
    assert(glassBackdrop::withoutHyperglass(false)==0);
    constexpr glassBackdrop::Bounds screen{0,0,1920,1080},second{-2560,0,0,1440};
    assert(glassBackdrop::covers({0,0,1920,1080},screen)&&glassBackdrop::covers({-8,-8,1928,1088},screen)&&glassBackdrop::covers({-2560,0,0,1440},second));
    assert(!glassBackdrop::covers({0,0,1920,1032},screen)&&!glassBackdrop::covers({0,1,1920,1081},screen)&&!glassBackdrop::covers({0,0,1920,1080},second)&&!glassBackdrop::covers({0,0,0,0},{0,0,0,0}));
    for(int i=0;i<6;++i){assert(glassBackdrop::whileCovering(i,false)==i);assert(glassBackdrop::whileCovering(i,true)==(i==1?2:i));}
    using glassBackdrop::maximizedHeight;
    assert(maximizedHeight(0,1080,screen)==1079&&maximizedHeight(-8,1096,screen)==1087); // hidden taskbar: both end at row 1079
    assert(maximizedHeight(0,1079,screen)==1079&&maximizedHeight(-8,1087,screen)==1087); // applied only once
    assert(maximizedHeight(0,1032,screen)==1032&&maximizedHeight(-8,1048,screen)==1048); // visible taskbar
    assert(maximizedHeight(100,980,screen)==980&&maximizedHeight(0,1440,second)==1439);
    assert(glassBackdrop::hasGap(-8,1079,screen)&&!glassBackdrop::hasGap(-8,1088,screen)&&!glassBackdrop::hasGap(200,1079,screen));
    assert(!glassBackdrop::covers({0,0,1920,1079},screen));
    using glassBackdrop::isProblem;
    assert(isProblem("DWM backdrop result=0x80070057")&&isProblem("backdrop watcher failed error=8")&&isProblem("still covering hwnd=0"));
    assert(!isProblem("DWM backdrop result=0x00000000")&&!isProblem("backdrop refresh hwnd=0 style=0x84cf0000")&&!isProblem("Present sample hr=0x00000000 previousFailures=0"));
    std::puts("native backdrop policy checks passed");
}
