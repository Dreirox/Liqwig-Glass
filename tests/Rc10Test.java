import dev.dreirox.glass.*;
import java.util.*;
public class Rc10Test {
 static int n;
 static void check(boolean ok){if(!ok)throw new AssertionError("RC10 case "+n); n++;}
 static double lum(int c){return GlassProbe.luminance((c>>>16)&255,(c>>>8)&255,c&255);}
 static int spread(int c){int r=(c>>>16)&255,g=(c>>>8)&255,b=c&255;return Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b));}
 static int hueOrder(int r,int g,int b){return (r>=g?1:0)|(g>=b?2:0)|(r>=b?4:0);}
 public static void main(String[] args)throws Exception{
  // checkbox regression: the box/label widget is excluded, a normal button is not
  var ctor=dyD.class.getDeclaredConstructor();
  check(GlassProbe.faceBesideLabel(alloc(dyD.class))); check(!GlassProbe.faceBesideLabel(alloc(dzh.class)));
  double white=1;
  for(int p=1;p<=14;p++){
   GlassState.tintPalette(p); check(GlassState.tintPalette()==p);
   int accent=GlassState.tintAccentRgb();
   GlassState.toolbarAccent(12); check(GlassState.toolbarAccent()==12);
   if(p==4||p==5){check(accent==-1);check(GlassState.accentChoice()==0);continue;}
   int r=(int)GlassState.effectiveRed(),g=(int)GlassState.effectiveGreen(),b=(int)GlassState.effectiveBlue();
   check(GlassState.accentChoice()==3);
   check(((GlassState.accentRed()<<16)|(GlassState.accentGreen()<<8)|GlassState.accentBlue())==accent);
   check(spread(accent)>=60); check(GlassProbe.contrast(lum(accent),GlassProbe.luminance(15,18,23))>=4.5);
   if(p!=14)check(hueOrder((accent>>>16)&255,(accent>>>8)&255,accent&255)==hueOrder(r,g,b));
   check(GlassProbe.contrast(white,GlassProbe.luminance(r,g,b))>=4.5);
   for(int base:new int[]{0x111113,0x2A2A2A,0x3F3F3F,0x40454F}){
    int shell=GlassPalette.shellTintRgb(base,r,g,b); check(GlassProbe.contrast(white,lum(shell))>=4.5);
   }
   check(lum(GlassPalette.shellTintRgb(0x111113,r,g,b))<lum(GlassPalette.shellTintRgb(0x3F3F3F,r,g,b)));
   GlassState.meterColors(1); check(GlassState.meterTopRgb()==accent);
   GlassState.meterColors(2); check(GlassState.meterTopRgb()==accent);
   GlassState.toolbarAccent(4); check(GlassState.meterTopRgb()==0xFFA459);
   GlassState.toolbarAccent(1); check(GlassState.meterTopRgb()==accent); // a white accent would erase the gradient
   GlassState.meterColors(0); check(GlassState.meterTopRgb()==-1);
  }
  GlassState.tintPalette(4);GlassState.toolbarAccent(0);GlassState.meterColors(1);check(GlassState.meterTopRgb()==0xFF8A1F);GlassState.meterColors(0);check(GlassState.meterTopRgb()==-1);GlassState.meterColors(1);
  // the accent refreshes when the tint changes, but only for "Tints Default"
  int[] calls={0};GlassState.onAccentChanged(()->calls[0]++);
  GlassState.tintPalette(6);check(calls[0]==0);GlassState.toolbarAccent(12);check(calls[0]==1);GlassState.tintPalette(7);check(calls[0]==2);
  check(GlassPalette.tintAccentRgb(0,0,0)==0xEBEBEB);check(spread(GlassPalette.tintAccentRgb(40,40,40))==0);
  check(GlassPalette.shellTintRgb(0xFFFFFF,36,122,170)==0xFFFFFF);
  double[][] s=GlassProbe.meterStops(0x5FE0F2);
  check(s[0][0]==0&&s[3][0]==1&&Math.abs(s[0][1]-0x5F/255d)<1e-9&&s[3][1]==1&&s[3][2]==1&&s[3][3]==1);
  for(int i=1;i<4;i++)check(s[i][0]>s[i-1][0]&&s[i][1]>=s[i-1][1]);
  check(GlassProbe.volumeMeterStyle(new aEA())&&GlassProbe.volumeMeterStyle(new aEF())&&GlassProbe.volumeMeterStyle(new aEE()));
  check(!GlassProbe.volumeMeterStyle(null)&&!GlassProbe.volumeMeterStyle("x"));
  check(GlassProbe.stateLight(0)==0&&GlassProbe.stateLight(1)>0&&GlassProbe.stateLight(2)<0);
  check(GlassProbe.cardRadius(200,100,1)==10&&GlassProbe.cardRadius(200,12,1)==6&&GlassProbe.cardRadius(200,100,1.5)==15);
  long[][] row={{0,2,30,24},{29,2,30,24},{58,2,30,24},{96,2,1,24},{110,2,30,24},{160,2,30,24},{190,40,30,24}};
  boolean[] is={true,true,true,false,true,true,true};
  List<int[]> runs=GlassProbe.toolbarRuns(row,is,10);
  check(runs.size()==4);check(runs.get(0)[0]==0&&runs.get(0)[1]==2);check(runs.get(1)[0]==4&&runs.get(1)[1]==4);
  check(runs.get(2)[0]==5&&runs.get(2)[1]==5);check(GlassProbe.toolbarRuns(new long[0][],new boolean[0],10).isEmpty());
  String[] bar={"aBT","dVS","dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe"};
  check(GlassProbe.toolbarGroupPath(join(new String[]{"dWx","dVD","dVG","dVD","dmM"},bar)));
  check(!GlassProbe.toolbarGroupPath(join(new String[]{"dVD","dVD","dmM","dng","dXc","dmM","dVD","dVt","dmM"},bar)));
  check(!GlassProbe.toolbarGroupPath("dVD","dmM","aLF","aCe"));check(!GlassProbe.toolbarGroupPath());
  System.out.println("RC10 checks passed: "+n);
 }
 static Object alloc(Class<?> c)throws Exception{
  var f=Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");f.setAccessible(true);
  return ((sun.misc.Unsafe)f.get(null)).allocateInstance(c);
 }
 static String[] join(String[] a,String[] b){String[] r=Arrays.copyOf(a,a.length+b.length);System.arraycopy(b,0,r,a.length,b.length);return r;}
}
