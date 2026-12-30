import dev.dreirox.glass.*;
import java.lang.reflect.*;
public class Exp26Test{
 static int n;static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 26 "+s);n++;}
 static String now(){return GlassState.opacityProfile()+" "+(int)GlassState.contrast()+" "+(int)GlassState.brightness()+" "+(int)GlassState.intensity()+" "+(int)GlassState.hierarchyStrength();}
 static void set(int p,int c,int b,int i,int h){GlassState.opacityProfile(p);GlassState.contrast(c);GlassState.brightness(b);GlassState.intensity(i);GlassState.hierarchyStrength(h);}
 public static void main(String[] a)throws Exception{
  GlassState.backdrop(1);set(1,104,105,100,25);
  GlassState.backdrop(5);check(now().equals("1 104 105 100 25"),"a new backdrop starts with the current look");set(3,120,90,80,60);
  GlassState.backdrop(3);check(now().equals("3 120 90 80 60"),"so does the next");set(2,100,100,100,45);
  GlassState.backdrop(1);check(now().equals("1 104 105 100 25"),"Acrylic is as it was");GlassState.backdrop(5);check(now().equals("3 120 90 80 60"),"Glass is as it was");
  GlassState.backdrop(5);check(now().equals("3 120 90 80 60"),"choosing it again changes nothing");GlassState.backdrop(3);check(now().equals("2 100 100 100 45"),"Mica is as it was");
  int[] redraw={0};GlassState.onLookChanged(()->redraw[0]++);check(GlassState.glassDimming()==40,"usual dimming");GlassState.glassDimming(75);check(GlassState.glassDimming()==75&&redraw[0]==1,"applied at once");GlassState.glassDimming(400);check(GlassState.glassDimming()==100,"limit");
  Method dim=LiquidGlassNativeProbe.class.getDeclaredMethod("dimming",int.class);dim.setAccessible(true);dim.invoke(null,10);check(true,"no DLL, no error");
  Method over=null;for(Method m:GlassProbe.class.getDeclaredMethods())if(m.getName().equals("laidOver"))over=m;over.setAccessible(true);Class<?> C=over.getReturnType();Constructor<?> k=C.getConstructor(float.class,float.class,float.class,float.class);
  Object c=over.invoke(null,k.newInstance(1f,1f,1f,.5f),k.newInstance(0f,0f,0f,.5f));java.util.List<Float> f=new java.util.ArrayList<>();for(Method m:C.getMethods())if(m.getParameterCount()==0&&m.getReturnType()==float.class&&!Modifier.isStatic(m.getModifiers()))f.add((Float)m.invoke(c));
  check(f.stream().anyMatch(v->Math.abs(v-.75f)<.01f)&&f.stream().anyMatch(v->Math.abs(v-.667f)<.01f),"two sheets of glass "+f);
  System.out.println("Experimental 26 "+n+" checks passed");
 }
}
