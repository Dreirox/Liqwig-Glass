import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.util.*;
class Spy24c extends dWb{public boolean ERO(dve d){throw new IllegalStateException("closed panel was asked for its layout");}}
public class Exp24cTest{
 static int n;static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 24 "+s);n++;}
 static sun.misc.Unsafe unsafe;
 static Object raw(Class<?> c)throws Exception{return unsafe.allocateInstance(c);}
 static double lum(int c){double[] v=new double[3];for(int i=0;i<3;i++){double x=((c>>(16-8*i))&255)/255d;v[i]=x<=.03928?x/12.92:Math.pow((x+.055)/1.055,2.4);}return .2126*v[0]+.7152*v[1]+.0722*v[2];}
 static int over(int back,int top,double a){int c=0;for(int s=16;s>=0;s-=8)c|=(int)Math.round(((back>>s)&255)*(1-a)+((top>>s)&255)*a)<<s;return c;}
 public static void main(String[] a)throws Exception{
  Field u=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");u.setAccessible(true);unsafe=(sun.misc.Unsafe)u.get(null);
  // the crash: a panel whose window is gone must not be asked for its layout
  Class<?> W=Class.forName("dve"),row=Class.forName("dWk"),label=Class.forName("dNN");
  Method place=LiquidPanels.class.getDeclaredMethod("place",W,W);place.setAccessible(true);
  Method up=null;for(Method m:W.getDeclaredMethods())if(m.getParameterCount()==0&&m.getReturnType()==W)up=up==null?m:up;
  Object root=raw(Class.forName("dWe")),gone=raw(Class.forName("Spy24c")),child=raw(label);
  int links=0;for(Class<?> q=W;q!=Object.class;q=q.getSuperclass())for(Field f:q.getDeclaredFields())if(!Modifier.isStatic(f.getModifiers())&&f.getType().isAssignableFrom(Class.forName("dWb"))&&f.getType()!=Object.class){unsafe.putObject(child,unsafe.objectFieldOffset(f),gone);links++;}
  Method parent=W.getMethod("RbC");check(links>0&&parent.invoke(child)==gone,"child hangs in a closed window "+links);
  check(place.invoke(null,child,root)==null,"closed panel is skipped without an error");
  check(place.invoke(null,child,gone)==null,"window without a screen is skipped");
  Method win=LiquidPanels.class.getDeclaredMethod("window",W);win.setAccessible(true);GlassState.backdrop(5);win.invoke(null,root);check(true,"window without a screen");
  // the display is clearly darker than the bar, on every palette
  Method face=GlassProbe.class.getDeclaredMethod("displayFace");face.setAccessible(true);Method tone=GlassProbe.class.getDeclaredMethod("glassTone",face.getReturnType());tone.setAccessible(true);
  double worst=9;
  for(int p=1;p<=18;p++)for(int strength:new int[]{25,60,100}){GlassState.tintPalette(p);GlassState.tintIntensity(strength);if(!GlassState.vivid())continue;
   Object c=face.invoke(null),t=tone.invoke(null,c);check(c==t||c.equals(t),"display is not lightened "+p);
   int[] v=new int[3];int k=0;for(Method m:c.getClass().getMethods())if(m.getParameterCount()==0&&m.getReturnType()==int.class&&!m.getName().equals("hashCode")&&k<3)v[k++]=(Integer)m.invoke(c);
   int bar=((int)GlassState.effectiveRed()<<16)|((int)GlassState.effectiveGreen()<<8)|(int)GlassState.effectiveBlue();
   if(p==18)continue;int ink=GlassPalette.displayRgb((int)GlassState.effectiveRed(),(int)GlassState.effectiveGreen(),(int)GlassState.effectiveBlue());
   double alpha=GlassState.chromeDisplayOpacity()/100;alpha+=(1-alpha)*.12;double now=(lum(bar)+.05)/(lum(over(bar,ink,alpha))+.05),before=(lum(bar)+.05)/(lum(over(bar,GlassPalette.toneRgb(0x0E0E0F,(int)GlassState.effectiveRed(),(int)GlassState.effectiveGreen(),(int)GlassState.effectiveBlue()),GlassState.chromeDisplayOpacity()/100))+.05);
   if(strength==60)System.out.printf("palette %d: display contrast %.2f -> %.2f%n",p,before,now);check(now>before,"more contrast "+p);worst=Math.min(worst,now);}
  System.out.println("lowest "+worst);
  // accents
  String[] names=GlassState.accentNames();check(names.length==13&&!Arrays.asList(names).contains("Theme default"),"one default");
  Set<Integer> all=new HashSet<>();for(int i=0;i<names.length;i++){GlassState.accentIndex(i);check(GlassState.accentIndex()==i&&all.add(GlassState.toolbarAccent()),"accent "+i);}
  GlassState.accentIndex(0);check(GlassState.toolbarAccent()==12,"tint first");GlassState.accentIndex(4);check(GlassPalette.accentRgb(GlassState.toolbarAccent(),0,0,0)==0xFFA459,"orange");
  System.out.println("Experimental 24 "+n+" checks passed");
 }
}
