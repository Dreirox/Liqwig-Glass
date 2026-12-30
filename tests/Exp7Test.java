import com.bitwig.base.geom.DlD;
import com.bitwig.graphics.SYo;
import com.bitwig.graphics.bev;
import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.util.*;
public class Exp7Test {
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 7 "+s);n++;}
 static sun.misc.Unsafe U;
 static void set(Object o,Class<?> c,String name,Object v)throws Exception{Field f=c.getDeclaredField(name);long at=U.objectFieldOffset(f);if(v instanceof Long l)U.putLong(o,at,l);else U.putObject(o,at,v);}
 static dve widget(Class<?> c,dve parent,long w,long h)throws Exception{dve d=(dve)U.allocateInstance(c);set(d,dve.class,"NC",w);set(d,dve.class,"BNq",h);if(parent!=null)set(d,dvW.class,"cfM",parent);return d;}
 static iok c(int v){return new iok(v/255f,v/255f,v/255f,1f);}
 static List<iok> fills=new ArrayList<>(),hatch=new ArrayList<>();static iok last;
 static SYo canvas(){return (SYo)Proxy.newProxyInstance(Exp7Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,a)->{
  if(m.getName().equals("equals"))return p==a[0];if(m.getName().equals("hashCode"))return 1;
  if(m.getName().equals("nw_"))return new DlD(0L,0L,85L,48L);
  if(a!=null&&a.length==8&&a[4] instanceof iok){hatch.add((iok)a[4]);hatch.add((iok)a[5]);}
  if(a!=null&&a.length==1&&a[0] instanceof iok x)last=x;if(m.getName().equals("wGc"))fills.add(last);
  Class<?> r=m.getReturnType();if(r==boolean.class)return false;if(r==int.class)return 0;if(r==long.class)return 0L;if(r==double.class)return 1d;if(r==float.class)return 1f;return null;});}
 static dve root(String type)throws Exception{return widget(Class.forName(type),null,1400,700);}
 public static void main(String[] a)throws Exception{
  Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(sun.misc.Unsafe)f.get(null);
  GlassState.tintPalette(2);GlassState.tintIntensity(71);GlassState.opacityProfile(3);
  // glass by default in every panel, and off again with the switch or the panel's own setting
  Object[][] roots={{4,"aYp"},{1,"cFV"},{6,"aZv"},{5,"aYO"},{2,"aYf"}};
  eeY grey=eeY.cfM("Grey 1",c(48)),track=eeY.cfM("Track Color",c(48));
  for(Object[] r:roots){dve part=widget(dnF.class,root((String)r[1]),300,40);
   check(Surfaces.ruledPanel(part)==(Integer)r[0],"panel "+r[0]+" is "+Surfaces.ruledPanel(part));
   check(Surfaces.gapSurface(grey,grey.cfM(part),part),"surface in panel "+r[0]);
   check(!Surfaces.gapSurface(track,track.cfM(part),widget(dnF.class,root((String)r[1]),300,40)),"track colors stay in panel "+r[0]);
   check(Surfaces.opacity(GlassState.panelOpacity((Integer)r[0]),GlassState.hierarchyStrength(),Surfaces.Kind.FRAME)<100,"see-through");
   GlassState.surfaces(false);check(!Surfaces.gapSurface(grey,grey.cfM(part),part),"switch");GlassState.surfaces(true);}
  GlassState.arrangerEnabled(false);check(Surfaces.ruledPanel(widget(dnF.class,root("aYp"),300,40))==0,"arranger glass off");GlassState.arrangerEnabled(true);
  check(Surfaces.ruledPanel(widget(dnF.class,null,300,40))==0,"windows outside the panels stay");
  // inactive tracks
  GlassState.tintPalette(2);
  cNP stock=new cNQ(new cNR(.66),new dCQ(iok.cfM(90),.35f)),off=new SwitchedOff(stock,false);
  double tr=GlassState.effectiveRed()/255,tg=GlassState.effectiveGreen()/255,tb=GlassState.effectiveBlue()/255;
  double[] s=off.transform(tr,tg,tb,.3),t=stock.transform(tr,tg,tb,.3);
  check(Math.abs(s[0]-tr)+Math.abs(s[1]-tg)+Math.abs(s[2]-tb)<.01,"glass of an inactive track keeps its color");
  check(Math.max(t[0],Math.max(t[1],t[2]))-Math.min(t[0],Math.min(t[1],t[2]))<.6*(Math.max(tr,Math.max(tg,tb))-Math.min(tr,Math.min(tg,tb))),"the stock filter greyed it");
  double[] pink=off.transform(.94,.13,.79,1);check(Math.max(pink[0],Math.max(pink[1],pink[2]))-Math.min(pink[0],Math.min(pink[1],pink[2]))<.6,"contents still turn grey");
  // empty scenes
  SYo g=canvas();
  for(Object[] r:new Object[][]{{4,"aYp"},{5,"aYO"}}){fills.clear();hatch.clear();dve scene=widget(bds.class,root((String)r[1]),85,48);
   GlassProbe.enterEmptyScene(scene,g);GlassProbe.paintEmptyScene(g,0,23,85,25,c(43),c(37),0,3);
   check(fills.size()==1&&fills.get(0).hUR()<.98f&&hatch.size()==2&&hatch.get(0).hUR()<.2f&&hatch.get(1).hUR()<.2f,"empty scene "+r[0]);}
  fills.clear();hatch.clear();GlassProbe.paintEmptyScene(g,0,23,85,25,c(43),c(37),0,3);check(fills.isEmpty()&&hatch.get(0).hUR()>.98f,"stock hatch without a scene");
  // spectrum and value bars
  dve any=widget(dnF.class,root("aYO"),40,18);
  check(GlassProbe.spectrumColor(eeY.cfM("x",c(43)),any).hUR()<.5f&&GlassProbe.spectrumColor(eeY.cfM("y",c(200)),any).hUR()>.98f,"fill soft, curve stays");
  check(GlassProbe.valueBarColor(eeY.cfM("x",c(48)),any).hUR()<.35f&&GlassProbe.valueBarColor(eeY.cfM("y",new iok(1f,.5f,0f,1f)),any).hUR()>.98f,"value bar");
  // small reduction meter
  String dev="com.bitwig.flt.widget.core.device.";
  check(GlassProbe.faderMeterPath(5,4,11,"aEz","dmM","dVD","dVN",dev+"DXq","dVP")&&GlassProbe.faderMeterPath(2,4,11,"aEz","dmM","dVD","dVN",dev+"AWy"),"reduction meter in a device row");
  check(!GlassProbe.faderMeterPath(4,4,11,"aEz","dmM","dVD",dev+"DXq")&&!GlassProbe.faderMeterPath(5,4,11,"aEz","dmM","dVD","btx"),"only there");
  // device meters
  List<iok> stops=new ArrayList<>();
  Class<?> bt=bev.class;bev brush=bt.isInterface()?(bev)Proxy.newProxyInstance(bt.getClassLoader(),new Class<?>[]{bt},(p,m,x)->{if(x!=null&&x.length==2&&x[1] instanceof iok k)stops.add(k);return null;}):null;
  GlassState.meterColors(1);
  if(brush!=null){GlassProbe.paintDeviceLevel(null,brush,false,false);
   check(stops.size()==4,"device meter gradient");int top=GlassState.meterTopRgb();iok loud=stops.get(0),quiet=stops.get(3);
   check(Math.abs(loud.FzB()*255-((top>>16)&255))<2&&Math.min(quiet.FzB(),Math.min(quiet.IwV(),quiet.UNj()))>.98f,"white to tint");}
  // every palette follows the meter setting
  for(int accent:new int[]{0,1,2,12})for(int p=1;p<=15;p++){GlassState.toolbarAccent(accent);GlassState.tintPalette(p);
   for(int mode=1;mode<=2;mode++){GlassState.meterColors(mode);int top=GlassState.meterTopRgb();check(mode==2&&(accent==1||accent==2)&&top==0x5C5F66||top>=0&&Math.max((top>>16)&255,Math.max((top>>8)&255,top&255))-Math.min((top>>16)&255,Math.min((top>>8)&255,top&255))>=25,"palette "+p+" mode "+mode);}
   GlassState.meterColors(0);check(GlassState.meterTopRgb()==-1,"Bitwig default");}
  // Classic: own look, saved settings untouched
  GlassState.toolbarAccent(0);GlassState.controlRoundness(80);GlassState.buttonRadius(12);GlassState.tintPalette(2);
  int[] calls={0};GlassState.onAccentChanged(()->calls[0]++);
  GlassState.tintPalette(15);
  check(GlassState.tintPalette()==15&&GlassState.classic()&&!GlassState.vivid()&&!GlassState.aero()&&calls[0]>=1,"Classic selected, accent refreshed");
  check(GlassState.effectiveRed()==GlassState.effectiveGreen()&&GlassState.effectiveGreen()==GlassState.effectiveBlue(),"grey");
  check(GlassState.accentChoice()==13&&GlassState.tintAccentRgb()==0xFF8713,"orange");
  GlassState.pillControls(false);check(GlassState.controlRoundness()<=24&&GlassState.buttonRadius()<=3&&GlassState.customControlRoundness()==80&&GlassState.customButtonRadius()==12,"squarer, slider values kept");
  GlassState.pillControls(true);check(GlassState.controlRoundness()==80,"Classic keeps the shape");GlassState.toolbarAccent(7);check(GlassState.accentChoice()==7,"a chosen accent wins");GlassState.toolbarAccent(0);
  int before=calls[0];GlassState.tintPalette(2);
  check(calls[0]==before+1&&GlassState.accentChoice()==0&&GlassState.controlRoundness()==80&&GlassState.buttonRadius()==12,"back as before");
  System.out.println("Experimental 7 checks passed: "+n+(brush==null?" (no meter brush)":""));
 }
}
