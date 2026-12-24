#include "backdrop_policy.h"
#include <cassert>
#include <initializer_list>
#include <cstring>
#include <cstdio>
int main(){
    constexpr int expected[]={1,3,1,2,4};
    constexpr const char* names[]={"Clear / no blur","Acrylic","Hyperglass","Mica","Mica Alt"};
    for(int i=0;i<5;++i){
        assert(glassBackdrop::fromSetting(char('0'+i))==i);
        assert(glassBackdrop::systemMaterial(i)==expected[i]);
        assert(glassBackdrop::mica(i)==(i==3||i==4));
        assert(std::strcmp(glassBackdrop::name(i),names[i])==0);
    }
    for(char c: {'5','9','x','\0','-'}) assert(glassBackdrop::fromSetting(c)==1);
    std::puts("25 native backdrop policy checks passed");
}
