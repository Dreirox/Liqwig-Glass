import com.bitwig.graphics.SYo;
import com.bitwig.graphics.WzZ;
import com.bitwig.flt.widget.core.device.htp;
import com.bitwig.flt.widget.core.device.L1F;
import com.bitwig.flt.widget.core.device.VBr;
import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.util.*;
public class Exp3Test {
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 3 "+s);n++;}
 static sun.misc.Unsafe U;
 static void set(Object o,Class<?> c,String name,Object v)throws Exception{Field f=c.getDeclaredField(name);long at=U.objectFieldOffset(f);if(v instanceof Long l)U.putLong(o,at,l);else U.putObject(o,at,v);}
 static dve widget(Class<?> c,dve parent,long w,long h)throws Exception{dve d=(dve)U.allocateInstance(c);set(d,dve.class,"NC",w);set(d,dve.class,"BNq",h);if(parent!=null)set(d,dvW.class,"cfM",parent);return d;}
 static iok last;static int solid;
 static SYo canvas(){return (SYo)Proxy.newProxyInstance(Exp3Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,a)->{
  if(m.getName().equals("equals"))return p==a[0];if(m.getName().equals("hashCode"))return 1;
  if(m.getName().equals("cfM")&&m.getReturnType()==iok.class&&a.length==1)return a[0];
  if(a!=null&&a.length==1&&a[0] instanceof iok c)last=c;
  if(m.getName().equals("cfM")&&a!=null&&a.length==4&&m.getParameterTypes()[0]==double.class&&m.getReturnType()==void.class)last=new iok((float)(double)a[0],(float)(double)a[1],(float)(double)a[2],(float)(double)a[3]);
  if(m.getName().equals("wGc")&&last!=null&&last.hUR()>=.98f)solid++;
  Class<?> r=m.getReturnType();if(r==boolean.class)return false;if(r==int.class)return 0;if(r==long.class)return 0L;if(r==double.class)return 1d;if(r==float.class)return 1f;return null;});}
 static iok c(int r,int g,int b,float a){return new iok(r/255f,g/255f,b/255f,a);}
 static int[] v(iok c){return new int[]{Math.round(c.FzB()*255),Math.round(c.IwV()*255),Math.round(c.UNj()*255)};}
 static String s(iok c){return Arrays.toString(v(c))+" a="+Math.round(c.hUR()*100);}
 static boolean warm(iok c){int[] x=v(c);return x[0]>=x[1]&&x[1]>=x[2]&&x[0]>x[2];}
 public static void main(String[] a)throws Exception{
  Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(sun.misc.Unsafe)f.get(null);
  GlassState.tintPalette(2);GlassState.tintIntensity(71);GlassState.opacityProfile(3); // the user's look
  dve root=widget(htp.class,null,1800,240),frame=widget(L1F.class,root,500,230),body=widget(VBr.class,frame,480,220),pane=widget(dnF.class,body,130,50),ratio=widget(dND.class,pane,57,21),number=widget(dNN.class,pane,57,17);
  cNP device=GlassProbe.switchedOff(new cNQ(new cNR(.75),new dCQ(c(40,46,50,1f),.5)),null);
  SYo plain=canvas(),off=new WzZ(plain,device);
  // A button color goes through the filter once before painting.
  for(int g:new int[]{40,58,68,80,95,110}){iok pre=off.cfM(c(g,g,g,1f));check(GlassProbe.toneable(v(pre)[0],v(pre)[1],v(pre)[2]),"stays neutral "+g+" "+s(pre));}
  iok slate=off.cfM(c(64,69,82,1f));check(GlassProbe.toneable(v(slate)[0],v(slate)[1],v(slate)[2]),"slate becomes neutral "+s(slate));
  iok old=new WzZ(plain,new cNQ(new cNR(.75),new dCQ(c(40,46,50,1f),.5))).cfM(c(95,95,95,1f));System.out.println("button 95: stock filter "+s(old)+", now "+s(off.cfM(c(95,95,95,1f))));
  iok w=Surfaces.warm(c(50,58,66,.6f),pane);check(warm(w)&&w.hUR()==.6f,"see-through slate face takes the palette "+s(w));
  iok red=c(255,30,40,1f);check(Surfaces.warm(red,pane)==red&&Surfaces.warm(c(0,0,0,.5f),pane).UNj()==0f,"colors and plain shadows stay");
  // Slate field background
  eeY field=eeY.cfM("Field background",c(50,58,70,1f));check(Surfaces.claim(field,field.cfM(number),number)==Surfaces.Kind.FIELD,"slate field is a surface");
  Surfaces.beginShape(field,field.cfM(number),number);Surfaces.fillShape(off,0,0,57,17,()->{});check(last.hUR()<.98f&&warm(GlassProbe.glassTone(last)),"field "+s(last));System.out.println("slate field -> "+s(last));
  // Labels
  Surfaces.claim(field,field.cfM(ratio),ratio);check(Surfaces.isField(ratio)&&!Surfaces.isField(pane),"field widgets");
  for(iok t:new iok[]{c(72,20,20,1f),c(72,72,112,1f),c(60,60,60,1f),c(255,20,30,.3f),c(255,20,30,1f)}){iok l=Surfaces.label(t);off.Hnt(l);iok shown=last;check(Math.max(shown.FzB(),Math.max(shown.IwV(),shown.UNj()))>=.55f&&shown.hUR()>=.9f,"label "+s(t)+" -> "+s(shown));System.out.println("label "+s(t)+" -> switched off "+s(shown));}
  iok bright=c(255,60,2,1f);check(Surfaces.label(bright)==bright,"active values stay");
  // Moving display
  for(int i=0;i<2;i++){solid=0;last=null;GlassProbe.enterScope(pane,plain);GlassProbe.scopeColor(plain,c(28,28,28,1f));GlassProbe.scopeFill(plain);check(solid==0&&last.hUR()<.98f,"moving display "+s(last));}
  solid=0;GlassProbe.enterScope(widget(dnF.class,null,100,50),plain);GlassProbe.scopeColor(plain,c(28,28,28,1f));GlassProbe.scopeFill(plain);check(solid==1,"outside the device panel it stays as it is");
  System.out.println("Experimental 3 checks passed: "+n);
 }
}
