import com.bitwig.graphics.SYo;
import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.util.*;
public class Beta2T3Test {
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Beta 2 Test 3 "+s);n++;}
 static class Probe extends dnF{static iok[] in,out;static List<iok> seen;Probe(){super();}
  @Override public void Hnt(SYo g){for(iok c:in)g.Hnt(c);}
  @Override public iok YxM(){return new iok(40/255f,46/255f,50/255f,1f);}}
 static String show(iok c){return Math.round(c.FzB()*255)+","+Math.round(c.IwV()*255)+","+Math.round(c.UNj()*255);}
 public static void main(String[] a)throws Exception{
  Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);sun.misc.Unsafe u=(sun.misc.Unsafe)f.get(null);
  List<iok> seen=new ArrayList<>();
  SYo canvas=(SYo)Proxy.newProxyInstance(Beta2T3Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,x)->{
   if(m.getName().equals("cfM")&&x!=null&&x.length==4&&m.getParameterTypes()[0]==double.class&&m.getReturnType()==void.class)seen.add(new iok((float)(double)x[0],(float)(double)x[1],(float)(double)x[2],(float)(double)x[3]));
   Class<?> r=m.getReturnType();if(r==boolean.class)return false;if(r==int.class)return 0;if(r==long.class)return 0L;if(r==double.class)return 1d;if(r==float.class)return 1f;return null;});
  iok face=new iok(58/255f,42/255f,34/255f,.6f),field=new iok(14/255f,14/255f,14/255f,1f),text=new iok(1f,.08f,.08f,1f),accent=new iok(250/255f,185/255f,139/255f,1f);
  Probe w=(Probe)u.allocateInstance(Probe.class);
  // One disabled element, painted through Bitwig's own filter classes.
  Probe.in=new iok[]{face,field,text,accent};GlassProbe.enterDisabled(w,canvas);GlassProbe.paintDisabled(w,canvas);
  check(seen.size()==4,"painted "+seen.size());System.out.println("face "+show(seen.get(0))+" field "+show(seen.get(1))+" text "+show(seen.get(2))+" selected "+show(seen.get(3)));
  check(show(seen.get(0)).equals(show(face))&&show(seen.get(1)).equals(show(field)),"surfaces keep their color");
  check(!show(seen.get(2)).equals(show(text))&&seen.get(2).FzB()>=.49f&&seen.get(3).FzB()>=.49f,"content is dimmed but readable");
  // The same inside a switched-off device: both filters at once.
  seen.clear();SYo off=new com_WzZ(canvas,GlassProbe.switchedOff(new cNQ(new cNR(.75),new dCQ(new iok(40/255f,46/255f,50/255f,1f),.5)),null)).g;
  GlassProbe.enterDisabled(w,off);GlassProbe.paintDisabled(w,off);System.out.println("twice: face "+show(seen.get(0))+" text "+show(seen.get(2))+" selected "+show(seen.get(3)));
  check(show(seen.get(0)).equals(show(face)),"face twice");check(seen.get(2).FzB()>=.44f&&seen.get(3).FzB()>=.44f,"readable twice");
  // without the entry hook the stock filter is used
  seen.clear();GlassProbe.paintDisabled(w,Wrap.of(canvas,new cNQ()));check(show(seen.get(0)).equals(show(face)),"falls back to the given canvas");
  check(GlassProbe.dimFace(110,85,70,1f)&&GlassProbe.dimFace(250,185,139,.4f)&&!GlassProbe.dimFace(250,185,139,1f)&&!GlassProbe.dimFace(10,10,10,0f),"dim faces");
  check(GlassProbe.chainCounterPath(100,12,"aoQ","dmM","aWf","dWn",D+"Ozp","aYi")&&!GlassProbe.chainCounterPath(100,12,"aoQ","dmM","xyz",D+"Ozp","aYi"),"pad squares");
  System.out.println("Beta 2 Test 3 checks passed: "+n);
 }
 static final String D="com.bitwig.flt.widget.core.device.";
 static class com_WzZ{final SYo g;com_WzZ(SYo raw,cNP c){g=Wrap.of(raw,c);}}
}
class Wrap{static SYo of(SYo raw,cNP c){try{return (SYo)Class.forName("com.bitwig.graphics.WzZ").getConstructor(SYo.class,cNP.class).newInstance(raw,c);}catch(Exception e){throw new Error(e);}}}
