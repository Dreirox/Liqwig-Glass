import com.bitwig.graphics.SYo;
import com.bitwig.base.geom.DlD;
import com.bitwig.flt.widget.core.device.htp;
import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.util.*;
/** Real chains from the log of the inspector with several tracks selected, which used to stay solid. */
public class Exp5Test {
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 5 "+s);n++;}
 static sun.misc.Unsafe U;
 static void set(Object o,Class<?> c,String name,Object v)throws Exception{Field f=c.getDeclaredField(name);long at=U.objectFieldOffset(f);if(v instanceof Long l)U.putLong(o,at,l);else U.putObject(o,at,v);}
 static dve widget(Class<?> c,dve parent,long w,long h)throws Exception{dve d=(dve)U.allocateInstance(c);set(d,dve.class,"NC",w);set(d,dve.class,"BNq",h);if(parent!=null)set(d,dvW.class,"cfM",parent);return d;}
 static iok c(int v){return new iok(v/255f,v/255f,v/255f,1f);}
 static iok last;
 static SYo canvas(){return (SYo)Proxy.newProxyInstance(Exp5Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,a)->{
  if(m.getName().equals("equals"))return p==a[0];if(m.getName().equals("hashCode"))return 1;
  if(a!=null&&a.length==1&&a[0] instanceof iok x)last=x;
  Class<?> r=m.getReturnType();if(r==boolean.class)return false;if(r==int.class)return 0;if(r==long.class)return 0L;if(r==double.class)return 1d;if(r==float.class)return 1f;return null;});}
 public static void main(String[] a)throws Exception{
  Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(sun.misc.Unsafe)f.get(null);
  GlassState.tintPalette(2);GlassState.tintIntensity(71);GlassState.opacityProfile(3);
  String[] tail={"dVD","dmM","dVD","aJh","dmP","dVD","aXN"};
  Object[][] want={{"FIELD","Display Background",157L,21L,"dmM","ecx"},{"BAND","Display Background",157L,53L,"dmM","cGd"},{"BAND","Grey 3",157L,27L,"dmM"},{"FIELD","Display Background",78L,21L,"dmM","dVD"},
   {"LINE","Grey 5",76L,1L,"dWO"},{"BODY","Grey 5",161L,672L,"dmM"},{"FRAME","Grey 5",84L,208L,"bxm"},{"BAND","Grey 3",157L,135L,"dXo","dWx"},{"FIELD","Field background",74L,21L,"dMY"},{"RAISED","Grey 6",151L,17L,"dmM"}};
  for(Object[] w:want){List<String> p=new ArrayList<>();for(int i=4;i<w.length;i++)p.add((String)w[i]);p.addAll(List.of(tail));Surfaces.Kind k=Surfaces.classifyInspector((String)w[1],(Long)w[2],(Long)w[3],p.toArray(new String[0]));check(k!=null&&k.name().equals(w[0]),w[1]+" "+w[4]+" is "+k);}
  check(Surfaces.classifyInspector("Track Color",12,12,"dmM","aXN")==null&&Surfaces.classifyInspector("Dark Text",60,20,"dmM","aXN")==null,"swatches and text stay");
  dve root=widget(aYf.class,null,161,900),box=widget(dnF.class,root,157,53),name=widget(dnF.class,root,157,21),number=widget(dNN.class,box,74,21),device=widget(dnF.class,widget(htp.class,null,900,240),100,40);
  eeY disp=eeY.cfM("Display Background",c(28)),grey=eeY.cfM("Grey 3",c(38));SYo g=canvas();
  check(Surfaces.claim(disp,disp.cfM(name),name,2)==Surfaces.Kind.FIELD&&Surfaces.claim(disp,disp.cfM(name),name)==null,"inspector only");
  check(Surfaces.claim(grey,grey.cfM(device),device)!=null&&Surfaces.claim(grey,grey.cfM(device),device,2)==null,"device panel only");
  iok field=Surfaces.color(disp.cfM(name),Surfaces.Kind.FIELD,name,2);
  check(Math.abs(field.hUR()-GlassProbe.inspectorFieldAlpha(GlassState.inspectorOpacity()))<.01,"field strength as in the known inspector "+field.hUR());
  GlassProbe.background(disp,name);last=null;GlassProbe.paintBackground(g,Rect.of(),GlassProbe.background(disp,name));check(last!=null&&last.hUR()<.98f,"background glass");
  GlassProbe.numberFieldColor(disp,number);check(Surfaces.shapeReady(),"number field");Surfaces.cancelShape();
  System.out.println("inspector opacity "+GlassState.inspectorOpacity()+", field "+Math.round(field.hUR()*100)+"%, painted "+Math.round(last.hUR()*100)+"%");
  GlassState.surfaces(false);check(Surfaces.claim(disp,disp.cfM(name),name,2)==null,"can be compared");GlassState.surfaces(true);
  System.out.println("Experimental 5 checks passed: "+n);
 }
}
class Rect{static DlD of(){return new DlD(0L,0L,157L,21L);}}
