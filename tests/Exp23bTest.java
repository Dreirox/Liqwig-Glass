import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.util.*;
import java.nio.file.*;
public class Exp23bTest{
 static int n;static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 23 "+s);n++;}
 static Object call(Class<?> c,String name,Object... a)throws Exception{for(Method m:c.getDeclaredMethods())if(m.getName().equals(name)&&m.getParameterCount()==a.length){m.setAccessible(true);return m.invoke(null,a);}throw new AssertionError(name);}
 static boolean note(long w,long h,String... p)throws Exception{Method m=GlassProbe.class.getDeclaredMethod("pluginNotePath",long.class,long.class,String[].class);m.setAccessible(true);return (Boolean)m.invoke(null,w,h,p);}
 public static void main(String[] a)throws Exception{
  // meters
  check(GlassPalette.meterTopRgb(2,0xFF7350,0xFFFFFF)==0x5C5F66&&GlassPalette.meterTopRgb(2,0x7090C0,0xE6E6E6)==0x5C5F66,"white accent gives grey");
  check(GlassPalette.meterTopRgb(2,0x7090C0,0xFF8713)==0xFF8713&&GlassPalette.meterTopRgb(1,0x7090C0,0xFFFFFF)==0x7090C0&&GlassPalette.meterTopRgb(0,1,0xFFFFFF)==-1,"other meters stay");
  // selected project
  int row=GlassPalette.selectedRowRgb(0x303030,0xFF7350);check((row>>16&255)>(row&255)&&(row>>16&255)<140,"row has the accent, white text stays readable: "+Integer.toHexString(row));
  // names, options
  check(Arrays.asList(GlassState.backdropOptions()).stream().noneMatch(s->s.contains("Liquid"))&&Arrays.asList(GlassState.backdropOptions()).stream().anyMatch(s->s.startsWith("Glass")),"backdrop name");
  // plug-in note
  String d="com.bitwig.flt.widget.core.device.";int hits=0;
  Map<String,String> map=new HashMap<>();for(String l:Files.readAllLines(Path.of("/home/claude/lg/map.tsv"))){String[] f=l.split("\t");if(f[0].equals("C"))map.put(f[2],f[1]);}
  check(map.get("dmM").equals("dnF"),"map");
  check(note(300,150,"dmM","dVS",d+"q3x","x")&&note(300,150,"dmM","dVS","doz","dVD",d+"q3x"),"note in a plug-in panel");
  check(!note(300,150,"dmM","dUY","dua",d+"q3x"),"other places are left alone");check(!note(40,10,"dmM",d+"q3x"),"too small");
  // silver tint: black displays, silver panels
  Class<?> kind=Class.forName("Surfaces$Kind");Method color=null;for(Method m:Class.forName("Surfaces").getDeclaredMethods())if(m.getName().equals("color")&&m.getParameterCount()==4)color=m;color.setAccessible(true);
  Class<?> C=color.getParameterTypes()[0];Object grey=C.getConstructor(float.class,float.class,float.class,float.class).newInstance(.2f,.2f,.2f,1f);
  for(int p:new int[]{18,10}){GlassState.tintPalette(p);GlassState.tintIntensity(100);
   for(Object k:kind.getEnumConstants()){if(k.toString().equals("HEADER"))continue;Object c=color.invoke(null,grey,k,null,3);
    float r=0,al=0;List<Float> f=new ArrayList<>();for(Method m:C.getMethods())if(m.getParameterCount()==0&&m.getReturnType()==float.class&&!Modifier.isStatic(m.getModifiers()))f.add((Float)m.invoke(c));
    boolean black=f.stream().filter(v->Math.abs(v-14/255f)<.006f).count()>=2;boolean dark=k.toString().equals("DISPLAY");
    check(black==(p==18&&dark),p+" "+k+" "+f);}}
  // light effects
  GlassState.glassStyle(1);check(GlassState.liquid(),"style on");boolean[] redraw={false};GlassState.onLookChanged(()->redraw[0]=true);GlassState.lightEffects(true);check(!GlassState.liquid()&&redraw[0],"light effects switch it off at once");GlassState.lightEffects(false);check(GlassState.liquid(),"and back");
  check(GlassState.menuBlur(),"menu blur is on at first");
  // packed boxes
  Class<?> box=null;for(Class<?> q:LiquidPanels.class.getDeclaredClasses())if(q.getSimpleName().equals("Box"))box=q;
  Constructor<?> make=box.getDeclaredConstructor(int.class,int.class,int.class,int.class,boolean.class);make.setAccessible(true);Method pack=null;for(Method m:box.getDeclaredMethods())if(m.getReturnType()==long.class)pack=m;pack.setAccessible(true);
  long bits=(Long)pack.invoke(make.newInstance(3,700,1900,300,true));check((bits>>>48)==3&&((bits>>>32)&0xffff)==700&&((bits>>>16)&0x7fff)==1900&&(bits&0x7fff)==300&&((bits>>>31)&1)==1&&((bits>>>15)&1)==0,"dense box");
  GlassState.lightEffects(true);bits=(Long)pack.invoke(make.newInstance(3,700,1900,300,false));check(((bits>>>31)&1)==0&&((bits>>>15)&1)==1&&(bits&0x7fff)==300,"light box");GlassState.lightEffects(false);
  // without the native part a menu stays as it was
  check(!(Boolean)call(LiquidGlassNativeProbe.class,"blurredMenu",new Object[]{null}),"no blur without the DLL");
  System.out.println("Experimental 23 "+n+" checks passed");
 }
}
