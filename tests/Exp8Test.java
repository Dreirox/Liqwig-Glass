import com.bitwig.base.geom.DlD;
import com.bitwig.graphics.SYo;
import com.bitwig.graphics.IOJ;
import com.bitwig.graphics.pYi;
import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.util.*;
public class Exp8Test {
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 8 "+s);n++;}
 static sun.misc.Unsafe U;
 static void set(Object o,Class<?> c,String name,Object v)throws Exception{Field f=c.getDeclaredField(name);long at=U.objectFieldOffset(f);if(v instanceof Long l)U.putLong(o,at,l);else U.putObject(o,at,v);}
 static Object get(Object o,Class<?> c,String name)throws Exception{Field f=c.getDeclaredField(name);return U.getObject(o,U.objectFieldOffset(f));}
 static dve widget(Class<?> c,dve parent,long w,long h)throws Exception{dve d=(dve)U.allocateInstance(c);set(d,dve.class,"NC",w);set(d,dve.class,"BNq",h);if(parent!=null)set(d,dvW.class,"cfM",parent);return d;}
 static iok c(int v){return new iok(v/255f,v/255f,v/255f,1f);}
 static List<Object> log=new ArrayList<>();
 static SYo canvas(){return (SYo)Proxy.newProxyInstance(Exp8Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,a)->{
  if(m.getName().equals("equals"))return p==a[0];if(m.getName().equals("hashCode"))return 1;
  if(a!=null&&a.length==1&&(a[0] instanceof iok||a[0] instanceof IOJ))log.add(a[0]);
  if(a!=null&&a.length==4&&m.getName().equals("cfM")&&a[0] instanceof Double)log.add(List.of(a));
  if(a!=null&&a.length==5&&a[4] instanceof iok)log.add(a[4]);
  Class<?> r=m.getReturnType();if(r==boolean.class)return false;if(r==int.class)return 0;if(r==long.class)return 0L;if(r==double.class)return 1d;if(r==float.class)return 1f;return null;});}
 static boolean same(iok a,iok b){return Math.abs(a.FzB()-b.FzB())+Math.abs(a.IwV()-b.IwV())+Math.abs(a.UNj()-b.UNj())+Math.abs(a.hUR()-b.hUR())<.001;}
 static void scope(Integer v)throws Exception{Field f=GlassProbe.class.getDeclaredField("bypassTimelineCacheScope");f.setAccessible(true);@SuppressWarnings("unchecked") ThreadLocal<Integer> t=(ThreadLocal<Integer>)f.get(null);if(v==null)t.remove();else t.set(v);}
 static boolean cached()throws Exception{return GlassProbe.useTimelineCache((AQw)Proxy.newProxyInstance(Exp8Test.class.getClassLoader(),new Class<?>[]{AQw.class},(p,m,a)->m.getReturnType()==boolean.class?(Object)true:null));}
 public static void main(String[] a)throws Exception{
  Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(sun.misc.Unsafe)f.get(null);
  GlassState.tintPalette(2);GlassState.tintIntensity(71);GlassState.opacityProfile(3);
  SYo g=canvas();
  // window: arranger root with a glass background, inside it the picture of the tracks
  eeY grey=eeY.cfM("Grey 1",c(48));
  dve root=widget(Class.forName("aYp"),null,1400,700),pane=widget(dnF.class,root,1200,600);set(pane,dvW.class,"LXW",grey);
  doR picture=(doR)widget(doR.class,widget(dWb.class,pane,1200,600),1200,600);set(picture,doR.class,"TMF",new dts());
  scope(4);
  GlassProbe.enterTimelinePicture(picture,g);
  check(GlassProbe.paneBehind(picture)!=null,"solid pane is known before glass was painted");
  // the pane is painted first in every frame
  iok marker=GlassProbe.background(grey,pane);GlassProbe.paintBackground(g,new DlD(0L,0L,1200L,600L),marker);
  iok glass=GlassProbe.paneBehind(picture);check(glass!=null&&glass.hUR()<.98f&&glass.hUR()>.05f,"glass pane remembered: "+glass);
  GlassProbe.enterTimelinePicture(picture,g);check(cached(),"the picture is used");
  log.clear();
  // clearing starts from exactly that glass, then the picture replaces the window
  dts damage=new dts();damage.cfM(new DlD(0L,0L,100L,50L));
  pYi target=(pYi)Proxy.newProxyInstance(Exp8Test.class.getClassLoader(),new Class<?>[]{pYi.class},(p,m,x)->m.getReturnType()==SYo.class?g:null);
  Field clearing=GlassProbe.class.getDeclaredField("clearing");clearing.setAccessible(true);
  GlassProbe.clearTimelinePicture(damage,target);
  check(((ThreadLocal<?>)clearing.get(null)).get()==null,"clear color does not leak");
  @SuppressWarnings("unchecked") ThreadLocal<iok> t=(ThreadLocal<iok>)clearing.get(null);
  log.clear();t.set(glass);GlassProbe.timelineClearColor(g,0,0,0,0);t.remove();check(log.size()==1&&log.get(0) instanceof iok k&&same(k,glass),"starts with the glass behind");
  log.clear();GlassProbe.timelineClearColor(g,0,0,0,0);check(log.size()==1&&log.get(0) instanceof List,"other pictures are cleared as before");
  log.clear();GlassProbe.timelineBlend(g,IOJ.valueOf("OVER"));check(log.indexOf(IOJ.valueOf("SOURCE"))>=0&&log.indexOf(IOJ.valueOf("SOURCE"))<log.lastIndexOf(IOJ.valueOf("OVER"))&&log.get(0) instanceof List,"clears, then draws: "+log);
  log.clear();GlassProbe.timelineBlend(g,IOJ.valueOf("OVER"));check(log.get(0)==IOJ.valueOf("OVER"),"other pictures blend as before");
  check(!cached(),"no picture without a known pane");
  // settings make old pictures invalid
  Field states=GlassProbe.class.getDeclaredField("pictures");states.setAccessible(true);
  Object before=((Map<?,?>)((ThreadLocal<?>)states.get(null)).get()).get(picture);
  GlassProbe.enterTimelinePicture(picture,g);check(before.equals(((Map<?,?>)((ThreadLocal<?>)states.get(null)).get()).get(picture)),"unchanged settings keep the picture");
  GlassState.contrast(130);GlassProbe.enterTimelinePicture(picture,g);check(!before.equals(((Map<?,?>)((ThreadLocal<?>)states.get(null)).get()).get(picture)),"changed settings redraw it");GlassState.contrast(100);
  // off switches
  GlassState.fastTimeline(false);GlassProbe.enterTimelinePicture(picture,g);check(!cached(),"setting off: direct drawing");GlassState.fastTimeline(true);
  GlassState.editorEnabled(false);scope(6);GlassProbe.enterTimelinePicture(picture,g);Field tl=GlassProbe.class.getDeclaredField("timeline");tl.setAccessible(true);check(((ThreadLocal<?>)tl.get(null)).get()==null,"detail editor off when its glass is off");
  GlassState.editorEnabled(true);GlassProbe.enterTimelinePicture(picture,g);check(cached(),"detail editor uses its picture");
  scope(null);GlassProbe.enterTimelinePicture(picture,g);check(((ThreadLocal<?>)tl.get(null)).get()==null&&cached(),"other timelines keep Bitwig's picture");
  // damage of a single element
  dts one=new dts();GlassProbe.damageTimelinePicture(one,widget(dnF.class,picture,50,20),new DlD(5L,5L,50L,20L));
  check(((List<?>)get(one,dts.class,"MRY")).size()==1&&((Map<?,?>)get(one,dts.class,"Hnt")).isEmpty(),"arranger: area is cleared and redrawn");
  one=new dts();GlassProbe.damageTimelinePicture(one,widget(dnF.class,widget(Class.forName("aZv"),null,900,400),50,20),new DlD(5L,5L,50L,20L));
  check(((List<?>)get(one,dts.class,"MRY")).size()==1,"editor: the same");one=new dts();GlassProbe.damageTimelinePicture(one,widget(dnF.class,widget(Class.forName("aYO"),null,900,400),50,20),new DlD(5L,5L,50L,20L));check(((Map<?,?>)get(one,dts.class,"Hnt")).size()==1,"elsewhere: as before");
  // Classic
  GlassState.tintPalette(2);GlassState.controlRoundness(80);GlassState.buttonRadius(12);double round=GlassProbe.arrangerVolumeRadius(150,30);
  GlassState.tintPalette(15);
  check(GlassState.controlRoundness()<=24&&GlassProbe.arrangerVolumeRadius(150,30)<=2&&round==15,"square in the main window");
  boolean was=GlassState.dialogScope(true);check(GlassState.controlRoundness()==80&&GlassState.buttonRadius()==12,"dashboard keeps the saved roundness");GlassState.dialogScope(was);
  check(GlassState.controlRoundness()<=24,"and only the dashboard");
  check(GlassProbe.dialogControlPath("dMY","dVD","aAY","dXc","dnw","aCe")&&!GlassProbe.dialogControlPath("dMY","dVD","aXN","dmP","aCe"),"dashboard is recognized");
  check(GlassProbe.CLASSIC_LANE>GlassState.effectiveRed()/255*1.8,"lanes clearly lighter");
  System.out.println("Experimental 8 checks passed: "+n);
 }
}
