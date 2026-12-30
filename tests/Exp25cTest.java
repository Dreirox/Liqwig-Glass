import dev.dreirox.glass.*;
import java.lang.reflect.*;
public class Exp25cTest{
 static int n;static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 25 "+s);n++;}
 static double lum(int c){double[] v=new double[3];for(int i=0;i<3;i++){double x=((c>>(16-8*i))&255)/255d;v[i]=x<=.03928?x/12.92:Math.pow((x+.055)/1.055,2.4);}return .2126*v[0]+.7152*v[1]+.0722*v[2];}
 static double contrast(int a,int b){double x=lum(a)+.05,y=lum(b)+.05;return Math.max(x,y)/Math.min(x,y);}
 static int over(int back,long top,double extra){double a=((top>>>24)&255)/255d*extra;int c=0;for(int s=16;s>=0;s-=8)c|=(int)Math.round(((back>>s)&255)*(1-a)+((top>>s)&255)*a)<<s;return c;}
 public static void main(String[] args)throws Exception{
  Method face=GlassProbe.class.getDeclaredMethod("displayFace"),tone=GlassProbe.class.getDeclaredMethod("glassTone",face.getReturnType());face.setAccessible(true);tone.setAccessible(true);
  GlassState.tintPalette(18);
  for(int strength:new int[]{25,26,60,100}){GlassState.tintIntensity(strength);check(GlassState.litDisplay(),"lit at "+strength);
   int r=(int)GlassState.effectiveRed(),g=(int)GlassState.effectiveGreen(),b=(int)GlassState.effectiveBlue(),bar=(r<<16)|(g<<8)|b;int paper=GlassPalette.litDisplayRgb(r,g,b);
   Object c=face.invoke(null);check(tone.invoke(null,c).equals(c),"not toned again");
   double alpha=GlassPalette.LIT_ALPHA;long sheet=((long)Math.round(255*alpha)<<24)|paper;int shown=over(0x1C1C1E,sheet,1),usual=over(0x505050,sheet,1); // it lies on the desktop itself: a dark one, an ordinary one
   check(alpha<.4,"see-through "+alpha);
   double text=contrast(shown,over(shown,GlassPalette.litPrint(255,115,80,1f),1)),off=contrast(shown,over(shown,GlassPalette.litPrint(160,160,160,1f),1)),red=contrast(shown,over(shown,GlassPalette.litPrint(255,16,16,1f),1));
   System.out.printf("silver %d%%: bar #%06X display #%06X, text %.1f, off icon %.1f, red %.1f, next to bar %.2f%n",strength,bar,paper,text,off,red,contrast(usual,over(0x505050,(100L<<24)|bar,1)));
   check(text>=3.4&&contrast(usual,over(usual,GlassPalette.litPrint(255,115,80,1f),1))>=4.5&&off>=1.7&&red>=1.7&&text>off*1.4&&lum(paper)>lum(bar),"readable at "+strength);}
  GlassState.tintIntensity(10);check(!GlassState.litDisplay(),"weak tint keeps the dark display");GlassState.tintIntensity(60);
  for(int p=1;p<18;p++){GlassState.tintPalette(p);check(!GlassState.litDisplay(),"only Silver Ember "+p);}
  check(GlassPalette.litPrint(40,40,42,1f)==-1&&GlassPalette.litPrint(255,255,255,0f)==-1,"dividers and nothing stay");
  check((GlassPalette.litPrint(255,0,0,1f)&0xFFFFFF)==GlassPalette.PRINT_RED&&(GlassPalette.litPrint(62,186,255,1f)&0xFFFFFF)==GlassPalette.PRINT,"red stays red, other accents become print");
  // only inside the display
  GlassState.tintPalette(18);Field printing=GlassProbe.class.getDeclaredField("printing");printing.setAccessible(true);Class<?> C=face.getReturnType();Object orange=C.getConstructor(float.class,float.class,float.class,float.class).newInstance(1f,.45f,.31f,1f);
  Method look=GlassProbe.class.getMethod("lookColor",C);int plain=(Integer)look.invoke(null,orange);printing.set(null,Thread.currentThread());int inside=(Integer)look.invoke(null,orange);
  int[] other=new int[1];Thread t=new Thread(()->{try{other[0]=(Integer)look.invoke(null,orange);}catch(Exception e){throw new RuntimeException(e);}});t.start();t.join();printing.set(null,null);
  check(plain!=inside&&other[0]==plain&&(Integer)look.invoke(null,orange)==plain,"colors change inside only");
  System.out.println("Experimental 25 "+n+" checks passed");
 }
}
