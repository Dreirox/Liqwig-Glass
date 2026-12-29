import com.bitwig.graphics.SYo;
import com.bitwig.graphics.eD;
import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.util.*;
public class Beta201Test {
 static sun.misc.Unsafe U;static int n=1;static void check(boolean ok,String s){if(!ok)throw new AssertionError("Beta 2.0.1 "+s);n++;}
 static void set(Object o,Class<?> c,String name,Object v)throws Exception{Field f=c.getDeclaredField(name);long at=U.objectFieldOffset(f);if(v instanceof Long l)U.putLong(o,at,l);else U.putObject(o,at,v);}
 static dve widget(String c,dve parent)throws Exception{dve d=(dve)U.allocateInstance(Class.forName(c));set(d,dve.class,"NC",900L);set(d,dve.class,"BNq",400L);if(parent!=null)set(d,dvW.class,"cfM",parent);return d;}
 static iok lane(dve w)throws Exception{iok[] last={null};SYo g=(SYo)Proxy.newProxyInstance(Beta201Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,x)->{if(m.getName().equals("equals"))return p==x[0];if(x!=null&&x[x.length-1] instanceof iok c)last[0]=c;Class<?> r=m.getReturnType();return r==double.class?(Object)1d:r==boolean.class?(Object)false:r==int.class?(Object)0:null;});
  GlassProbe.enterLane(w,g);GlassProbe.paintLaneBase(g,0,0,900,400,new iok(.2f,.2f,.2f,1f));GlassProbe.leaveLane();return last[0];}
 static void piano()throws Exception{
  Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(sun.misc.Unsafe)f.get(null);
  String t="com.bitwig.flt.widget.core.timeline.";
  dve notes=widget(t+"sIt",widget(t+"j2e",widget("aZv",null))),cues=widget(t+"sIt",widget("aZv",null)),arranger=widget(t+"sIt",widget("aYp",null));
  for(int profile=1;profile<=3;profile++){GlassState.opacityProfile(profile);
   GlassState.tintPalette(15);iok a=lane(arranger),p=lane(notes),c=lane(cues);
   check(Math.abs(a.FzB()-p.FzB())<.001&&Math.abs(a.IwV()-p.IwV())<.001&&Math.abs(a.hUR()-p.hUR())<.001&&p.FzB()>.5f&&p.hUR()<.98f,"piano roll equals arranger: "+a+" "+p);
   check(c.FzB()<.3f,"the marker row stays dark");
   GlassState.tintPalette(2);iok o=lane(notes);check(Math.abs(o.hUR()-GlassState.editorOpacity()/100)<.005&&Math.abs(o.FzB()-GlassState.effectiveRed()/255)<.005&&Math.abs(o.UNj()-GlassState.effectiveBlue()/255)<.005,"other palettes unchanged: "+o.FzB()+","+o.IwV()+","+o.UNj()+","+o.hUR()+" wanted "+GlassState.effectiveRed()/255+","+GlassState.effectiveBlue()/255+","+GlassState.editorOpacity()/100);}
 }
 public static void main(String[] a)throws Exception{
  piano();
  List<String> calls=new ArrayList<>();
  SYo inner=(SYo)Proxy.newProxyInstance(Beta201Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,x)->{if(x!=null&&x.length==1&&x[0] instanceof iok)calls.add(m.getName());Class<?> r=m.getReturnType();return r==double.class?(Object)1d:r==boolean.class?(Object)false:r==int.class?(Object)0:null;});
  GlassProbe.exactColor(inner,new iok(.5f,.4f,.3f,.7f));
  if(!calls.equals(List.of("MRY")))throw new AssertionError("exact color stays exact: "+calls);
  if(a.length>0){ // with the class as the loader patches it
   calls.clear();new eD(inner,-2500,0,false).MRY(new iok(.5f,.4f,.3f,.7f));
   System.out.println("Bitwig's helper past 2000 px now calls: "+calls+(calls.equals(List.of("MRY"))?" = exact":" = adjusted"));}
  System.out.println("Beta 2.0.1 checks passed: "+n);
 }
}
