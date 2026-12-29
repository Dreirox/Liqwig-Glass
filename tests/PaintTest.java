import com.bitwig.graphics.SYo;
import com.bitwig.graphics.WzZ;
import com.bitwig.flt.widget.core.device.htp;
import com.bitwig.flt.widget.core.device.L1F;
import com.bitwig.flt.widget.core.device.VBr;
import com.bitwig.flt.widget.core.device.kHn;
import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.util.*;
/** Paints real Bitwig widgets with a recording canvas, switched on and through Bitwig's own "device off" filter. */
public class PaintTest {
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Paint "+s);n++;}
 static final sun.misc.Unsafe U;static{try{Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(sun.misc.Unsafe)f.get(null);}catch(Exception e){throw new Error(e);}}
 static void set(Object o,Class<?> c,String name,Object v)throws Exception{Field f=c.getDeclaredField(name);long at=U.objectFieldOffset(f);if(v instanceof Long l)U.putLong(o,at,l);else U.putObject(o,at,v);}
 static dve widget(Class<?> c,dve parent,long w,long h)throws Exception{dve d=(dve)U.allocateInstance(c);set(d,dve.class,WIDTH,w);set(d,dve.class,HEIGHT,h);if(parent!=null)set(d,PARENT_CLASS,PARENT,parent);return d;}
 static final String WIDTH="NC",HEIGHT="BNq",PARENT="cfM";static final Class<?> PARENT_CLASS=dvW.class;
 static final List<String> calls=new ArrayList<>();static iok last;
 static SYo canvas(){return (SYo)Proxy.newProxyInstance(PaintTest.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,a)->{
  if(m.getName().equals("equals"))return p==a[0];if(m.getName().equals("hashCode"))return 1;if(m.getName().equals("toString"))return "canvas";
  if(a!=null&&a.length==1&&a[0] instanceof iok c){last=c;calls.add("color");}
  else if(a!=null&&a.length==4&&m.getName().equals("cfM")&&m.getParameterTypes()[0]==double.class&&m.getReturnType()==void.class){last=new iok((float)(double)a[0],(float)(double)a[1],(float)(double)a[2],(float)(double)a[3]);calls.add("color");}
  else calls.add(m.getName());
  Class<?> r=m.getReturnType();if(r==boolean.class)return false;if(r==int.class)return 0;if(r==long.class)return 0L;if(r==double.class)return 1d;if(r==float.class)return 1f;return null;});}
 static String show(iok c){return c==null?"none":Math.round(c.FzB()*255)+","+Math.round(c.IwV()*255)+","+Math.round(c.UNj()*255)+" a="+c.hUR();}
 public static void main(String[] a)throws Exception{
  dve root=widget(htp.class,null,1800,240);
  dve frame=widget(L1F.class,root,500,230),body=widget(VBr.class,frame,480,220);
  dve pane=widget(dnF.class,body,130,50),ratio=widget(dND.class,pane,57,21),line=widget(dWb.class,body,2,200);
  dve grid=widget(kHn.class,root,900,600),inGrid=widget(dnF.class,grid,300,40);
  eeY g3=eeY.cfM("Grey 3",new iok(38/255f,38/255f,38/255f,1f)),dark=eeY.cfM("Display Background",new iok(14/255f,14/255f,14/255f,1f)),odd=eeY.cfM("Never seen before",new iok(20/255f,20/255f,20/255f,1f));
  check(Surfaces.claim(g3,g3.cfM(pane),pane)==Surfaces.Kind.PANEL,"pane");check(Surfaces.claim(odd,odd.cfM(pane),pane)==Surfaces.Kind.PANEL,"unknown role is glass");
  check(Surfaces.claim(dark,dark.cfM(ratio),ratio)==Surfaces.Kind.FIELD,"ratio field");check(Surfaces.claim(dark,dark.cfM(line),line)==Surfaces.Kind.LINE,"line");
  check(Surfaces.claim(g3,g3.cfM(root),root)==Surfaces.Kind.FRAME,"chain");check(Surfaces.claim(g3,g3.cfM(inGrid),inGrid)==null,"expanded Grid is an exception");
  check(Surfaces.claim(g3,new iok(255/255f,120/255f,40/255f,1f),pane)==null&&Surfaces.claim(g3,new iok(240/255f,240/255f,240/255f,1f),pane)==null,"colors and light parts are left alone");
  Runnable draw=()->calls.add("shape");
  SYo plain=canvas(),off=new WzZ(plain,GlassProbe.switchedOff(new cNQ(new cNR(.75),new dCQ(new iok(40/255f,46/255f,50/255f,1f),.5)),null));
  for(int palette=0;palette<=15;palette++){GlassState.tintPalette(palette);if(palette>0)GlassState.tintIntensity(100);
  for(Object[] c:new Object[][]{{dark,ratio},{g3,pane},{dark,line}}){
   eeY t=(eeY)c[0];dve w=(dve)c[1];iok stock=t.cfM(w);
   calls.clear();check(Surfaces.beginShape(t,stock,w)&&Surfaces.fillShape(plain,0,0,w.Sxo(),w.yiX(),draw),"painted");iok on=last;
   check(on.hUR()<.98f&&on.hUR()>0,"see-through "+show(on));check(calls.get(calls.size()-2).equals("shape")&&calls.contains("color"),"order "+calls);
   check(Surfaces.beginShape(t,stock,w)&&Surfaces.fillShape(off,0,0,w.Sxo(),w.yiX(),draw),"painted off");
   check(show(on).equals(show(last)),"same surface when switched off: "+show(on)+" / "+show(last));
   if(palette<3)System.out.println("palette "+palette+" "+t+" "+w.getClass().getName()+": stock "+show(stock)+" -> glass "+show(on));
  }
  }GlassState.tintPalette(0);
  for(int pass=0;pass<2;pass++){last=null;GlassProbe.samplerBackgroundColor(dark,pane);GlassProbe.samplerBackgroundFill(plain);check(last!=null&&last.hUR()<.98f,"self-painting display "+show(last));}
  check(GlassProbe.samplerGradientBackground(dark,pane).hUR()==0f,"no second solid fill");
  check(Surfaces.owns(ratio)&&!Surfaces.owns(inGrid),"owns");
  check(!Surfaces.fillShape(plain,0,0,1,1,draw),"nothing left over");
  Surfaces.claim(g3,g3.cfM(pane),pane);iok behind=Surfaces.behind(ratio);check(behind!=null&&behind.hUR()==Surfaces.color(g3.cfM(pane),Surfaces.Kind.PANEL,pane).hUR(),"corner color comes from the parent");
  long t0=System.nanoTime();for(int i=0;i<200000;i++)Surfaces.claim(dark,dark.cfM(ratio),ratio);long hit=System.nanoTime()-t0;
  t0=System.nanoTime();for(int i=0;i<200000;i++)Surfaces.claim((i&1)==0?dark:odd,dark.cfM(ratio),ratio);long miss=System.nanoTime()-t0;
  System.out.println("remembered "+hit/200000+" ns, decided again "+miss/200000+" ns");
  System.out.println("Paint checks passed: "+n);
 }
}
