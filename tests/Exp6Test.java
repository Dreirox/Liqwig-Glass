import com.bitwig.base.geom.DlD;
import com.bitwig.graphics.SYo;
import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.util.*;
public class Exp6Test {
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 6 "+s);n++;}
 static sun.misc.Unsafe U;
 static void set(Object o,Class<?> c,String name,Object v)throws Exception{Field f=c.getDeclaredField(name);long at=U.objectFieldOffset(f);if(v instanceof Long l)U.putLong(o,at,l);else U.putObject(o,at,v);}
 static dve widget(Class<?> c,dve parent,long w,long h)throws Exception{dve d=(dve)U.allocateInstance(c);set(d,dve.class,"NC",w);set(d,dve.class,"BNq",h);if(parent!=null)set(d,dvW.class,"cfM",parent);return d;}
 static iok c(int v){return new iok(v/255f,v/255f,v/255f,1f);}
 static List<iok> fills=new ArrayList<>();static iok last;
 static SYo canvas(){return (SYo)Proxy.newProxyInstance(Exp6Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,a)->{
  if(m.getName().equals("equals"))return p==a[0];if(m.getName().equals("hashCode"))return 1;
  if(m.getName().equals("nw_"))return new DlD(0L,0L,9L,110L);
  if(a!=null&&a.length==1&&a[0] instanceof iok x)last=x;if(m.getName().equals("wGc"))fills.add(last);
  Class<?> r=m.getReturnType();if(r==boolean.class)return false;if(r==int.class)return 0;if(r==long.class)return 0L;if(r==double.class)return 1d;if(r==float.class)return 1f;return null;});}
 public static void main(String[] a)throws Exception{
  Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(sun.misc.Unsafe)f.get(null);
  GlassState.tintPalette(2);GlassState.tintIntensity(71);GlassState.opacityProfile(3);
  Object[][] want={{"FRAME","Grey 5",21L,22L},{"LINE","Grey 5",37L,1L},{"LINE","Grey 1",1404L,2L},{"FRAME","Grey 1",687L,63L},{"FRAME","Grey 3",85L,6L},{"FIELD","Display Background",79L,21L},{"DISPLAY","Display Background",85L,115L},{"WIDE","Grey 5",700L,400L},{"RAISED","Grey 6",85L,32L}};
  for(Object[] w:want){Surfaces.Kind k=Surfaces.classifyPanel((String)w[1],(Long)w[2],(Long)w[3],"dmM","dWI","aYw");check(k!=null&&k.name().equals(w[0]),w[1]+" "+w[2]+"x"+w[3]+" is "+k);}
  check(Surfaces.classifyPanel("Track Color",85,58,"dmM","aYw")==null,"track colors stay");
  for(int o=0;o<100;o+=5)check(Surfaces.opacity(o,60,Surfaces.Kind.WIDE)<100,"see-through");
  String[] meter={"aEz","dVD","dmM","dmM","dVD","ave","aqm","aqj","dmM","bDF","bzw","aYw"};
  check(GlassProbe.faderMeterPath(5,9,110,meter)&&GlassProbe.faderMeterPath(2,9,110,"aEz","ave","aqm","bDF","aXN")&&GlassProbe.faderMeterPath(2,9,110,"aEz","ave","bxm","aXN"),"fader meters");
  check(!GlassProbe.faderMeterPath(4,9,110,meter)&&!GlassProbe.faderMeterPath(5,25,103,"aEz","ave","bwU","aYw"),"other meters keep their rules");
  // real elements
  Class<?> mixer=Class.forName(NAME_MIXER),fader=Class.forName(NAME_FADER),ave=Class.forName(NAME_AVE),aez=Class.forName(NAME_METER);
  dve root=widget(mixer,null,1400,700),strip=widget(dnF.class,root,85,2),bar=widget(aez,widget(ave,widget(fader,root,84,168),20,120),9,110);
  eeY grey=eeY.cfM("Grey 1",c(48));check(Surfaces.gapSurface(grey,grey.cfM(strip),strip)&&Surfaces.claim(grey,grey.cfM(strip),strip)==null,"line in the mixer");
  Method enter=GlassProbe.class.getMethod("enterLargeMeter",aez,SYo.class),slot=GlassProbe.class.getDeclaredMethod("paintFaderMeterSlot",aez,SYo.class,iok.class);slot.setAccessible(true);
  SYo g=canvas();enter.invoke(null,bar,g);fills.clear();check((Boolean)slot.invoke(null,bar,g,c(28)),"painted");
  check(fills.size()==2&&fills.get(0).hUR()<.98f&&Math.abs(fills.get(1).hUR()-GlassProbe.METER_SHADE)<.01&&fills.get(1).FzB()==0f,"glass, then a light shade");
  check(!(Boolean)slot.invoke(null,bar,g,new iok(1f,0f,0f,1f)),"a red background stays");
  fills.clear();check(!(Boolean)slot.invoke(null,bar,g,c(28).cfM(iok.UNj,.3f))&&fills.isEmpty(),"the clip warning stays");
  check((Boolean)slot.invoke(null,bar,g,c(28).cfM(iok.MRY,.1f)),"hover is still soft");
  check(Surfaces.gapButton(widget(dBX.class,strip,87,21),true)==5&&Surfaces.gapButton(widget(dnF.class,strip,15,15),false)==0,"buttons, not swatches");
  dve note=widget(dBX.class,widget(aYf.class,null,161,900),87,21);check(Surfaces.gapButton(note,true)==2,"channel selector");
  System.out.println("Experimental 6 checks passed: "+n);
 }
 static final String NAME_MIXER="aYO",NAME_FADER="bDJ",NAME_AVE="avo",NAME_METER="aEJ";
}
