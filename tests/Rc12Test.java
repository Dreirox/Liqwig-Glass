import dev.dreirox.glass.*;
public class Rc12Test {
 static int n;
 static void check(boolean ok){if(!ok)throw new AssertionError("RC12 case "+n); n++;}
 static double lum(int c){return GlassProbe.luminance((c>>>16)&255,(c>>>8)&255,c&255);}
 static int spread(int c){int r=(c>>>16)&255,g=(c>>>8)&255,b=c&255;return Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));}
 public static void main(String[] args){
  int[] samples={0xFF000000,0xFFFFFFFF,0x80FF8713,0x2A24262B,0xFF3EBAFF,0x00123456,0xFF6A9C24};
  for(int c:samples)check(GlassState.look(c)==c); // 100% is exactly unchanged
  int[] repaints={0};GlassState.onLookChanged(()->repaints[0]++);
  GlassState.intensity(0);check(repaints[0]==1);
  for(int c:samples){check(spread(GlassState.look(c))==0);check((GlassState.look(c)>>>24)==(c>>>24));}
  GlassState.intensity(160);check(spread(GlassState.look(0xFF6A7C64))>spread(0xFF6A7C64));GlassState.intensity(100);
  for(int c:samples)check(GlassState.look(c)==c);
  GlassState.brightness(150);check(lum(GlassState.look(0xFF404040))>lum(0xFF404040));check(GlassState.look(0xFF000000)==0xFF000000&&GlassState.look(0xFFFFFFFF)==0xFFFFFFFF);
  GlassState.brightness(50);check(lum(GlassState.look(0xFF404040))<lum(0xFF404040));GlassState.brightness(100);
  GlassState.contrast(150);check(lum(GlassState.look(0xFF303030))<lum(0xFF303030)&&lum(GlassState.look(0xFFC0C0C0))>lum(0xFFC0C0C0));
  GlassState.contrast(999);check(GlassState.contrast()==200);GlassState.contrast(Double.NaN);check(GlassState.contrast()==200);
  for(int c=0;c<=200;c+=25)for(int b=0;b<=200;b+=25){int[] t=GlassPalette.lookTable(c,b);boolean ok=true;for(int i=1;i<256;i++)ok&=t[i]>=t[i-1];check(ok);
   check(GlassProbe.contrast(lum(GlassPalette.look(0xFFFFFFFF,t,100)),lum(GlassPalette.look(0xFF2A2A2A,t,100)))>=2.5);}
  GlassState.contrast(100);
  // icons: dark on white, soft white, gold, cyan; white on blue, violet and record red
  check(GlassProbe.brightFace(255,255,255)&&GlassProbe.brightFace(245,245,245)&&GlassProbe.brightFace(0xE9,0xCB,0x78)&&GlassProbe.brightFace(0x72,0xD8,0xE9)&&GlassProbe.brightFace(0x5F,0xE0,0xF2));
  check(!GlassProbe.brightFace(0x78,0xAB,0xF4)&&!GlassProbe.brightFace(0xAB,0x9A,0xF2)&&!GlassProbe.brightFace(237,20,20));
  check(GlassProbe.brightFaceInk(new Ieo(1f,1f,1f,1f)).AxB()!=new Ieo(1f,1f,1f,1f).AxB());
  Ieo dark=new Ieo(.1f,.1f,.1f,1f);check(GlassProbe.brightFaceInk(dark)==dark);
  // Aero: neutral surfaces become blue and keep white text readable; colors and tints stay
  for(int v=0;v<=115;v+=5){int c=GlassPalette.toneRgb(v*0x10101,36,122,170);check((c&255)>((c>>>16)&255)+10);check(GlassProbe.contrast(1,lum(c))>=4.5);}
  for(int v=120;v<=175;v+=5)check(GlassProbe.contrast(1,lum(GlassPalette.vividFaceRgb(v*0x10101,36,122,170)))>=4.5);
  check(GlassProbe.toneable(14,14,15)&&GlassProbe.toneable(200,200,200)&&!GlassProbe.toneable(36,122,170)&&!GlassProbe.toneable(237,20,20));
  check(GlassProbe.hierarchyEdgeAlpha(20,0)==0&&GlassProbe.hierarchyEdgeAlpha(100,45)==0&&GlassProbe.hierarchyEdgeAlpha(20,45)>.1f&&GlassProbe.hierarchyEdgeAlpha(20,100)<=.35f);
  System.out.println("RC12 checks passed: "+n);
 }
}
