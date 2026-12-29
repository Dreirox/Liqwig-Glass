import dev.dreirox.glass.*;
public class Rc13Test {
 static int n;
 static void check(boolean ok){if(!ok)throw new AssertionError("RC13 case "+n); n++;}
 static double lum(int c){return GlassProbe.luminance((c>>>16)&255,(c>>>8)&255,c&255);}
 static int tint(){return ((int)GlassState.effectiveRed()<<16)|((int)GlassState.effectiveGreen()<<8)|(int)GlassState.effectiveBlue();}
 static int order(int c){int r=(c>>>16)&255,g=(c>>>8)&255,b=c&255;return (r>=g?1:0)|(g>=b?2:0)|(r>=b?4:0);}
 public static void main(String[] args){
  lum(0);int[] repaints={0};GlassState.onLookChanged(()->repaints[0]++);
  double aero=0;GlassState.tintPalette(14);aero=lum(tint());int aeroColor=tint();
  for(int p=1;p<=14;p++){
   if(p==4||p==5){GlassState.tintPalette(p);check(!GlassState.vivid());continue;}
   GlassState.tintIntensity(0);GlassState.tintPalette(p);int dark=tint();
   int before=repaints[0];GlassState.tintIntensity(100);check(repaints[0]==before+1);int full=tint();
   if(p==13){check(full==dark&&!GlassState.vivid());continue;} // Obsidian
   check(GlassState.vivid());
   if(p==14){check(full==aeroColor&&dark==aeroColor);}
   else{
    check(lum(full)>=.55*aero&&lum(full)>=3*lum(dark));check(order(full)==order(dark));
    GlassState.tintIntensity(0);check(tint()==dark&&!GlassState.vivid());
    GlassState.tintIntensity(50);check(lum(tint())>lum(dark)&&lum(tint())<lum(full)&&GlassState.vivid());GlassState.tintIntensity(100);
   }
   int r=(full>>>16)&255,g=(full>>>8)&255,b=full&255;
   check(GlassProbe.contrast(1,lum(full))>=4.5);
   for(int v=0;v<=115;v+=5){int c=GlassPalette.toneRgb(v*0x10101,r,g,b);check(GlassProbe.contrast(1,lum(c))>=4.5);check(!GlassProbe.toneable((c>>>16)&255,(c>>>8)&255,c&255));check(lum(c)>=.35*lum(full));}
   for(int v=0;v<=175;v+=5)check(GlassProbe.contrast(1,lum(GlassPalette.vividFaceRgb(v*0x10101,r,g,b)))>=4.2);
   for(int v=0;v<=63;v+=7)check(GlassProbe.contrast(1,lum(GlassPalette.shellTintRgb(v*0x10101,r,g,b)))>=4.5);
  }
  GlassState.tintPalette(0);check(!GlassState.vivid());
  System.out.println("RC13 checks passed: "+n);
 }
}
