import java.lang.reflect.*;import java.util.*;import dev.dreirox.glass.*;
public class Exp21Test{
 static int n;static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 21 "+s);n++;}
 static sun.misc.Unsafe U;static void set(Object o,Class<?> c,String name,Object v)throws Exception{Field f=c.getDeclaredField(name);long at=U.objectFieldOffset(f);if(v instanceof Long l)U.putLong(o,at,l);else U.putObject(o,at,v);}
 static LiquidPanels.Box b(int x,int y,int w,int h){return new LiquidPanels.Box(x,y,w,h);}
 public static void main(String[] a)throws Exception{
  List<LiquidPanels.Box> in=new ArrayList<>(List.of(b(200,80,1500,600),b(0,80,190,900),b(200,690,1500,290),b(210,90,500,300),b(5,100,150,97),b(1710,80,400,900),b(300,20,60,20)));
  List<LiquidPanels.Box> out=LiquidPanels.outer(in,1920,1000);
  check(out.equals(List.of(b(0,80,190,900),b(200,80,1500,600),b(1710,80,210,900),b(200,690,1500,290))),"outer panels only, cut to the window "+out);
  check(LiquidPanels.outer(List.of(),1920,1000).isEmpty(),"none");
  List<LiquidPanels.Box> many=new ArrayList<>();for(int i=0;i<30;i++)many.add(b((i%6)*200,(i/6)*150,190,140));check(LiquidPanels.outer(many,1920,1000).size()==LiquidPanels.MOST,"limit");
  long p=b(65,1023,1919,1079).packed();check((p>>>48)==65&&((p>>>32)&0xFFFF)==1023&&((p>>>16)&0xFFFF)==1919&&(p&0xFFFF)==1079,"packed");
  check(b(40000,3,5,6).packed()>>>48==40000,"large numbers stay positive");
  GlassState.backdrop(5);check(GlassState.backdrop()==5&&GlassState.liquidBackdrop(),"selected");GlassState.backdrop(9);check(GlassState.backdrop()==5,"limit");
  GlassState.backdrop(2);check(!GlassState.liquidBackdrop(),"others");LiquidPanels.seen(null);
  check(!LiquidGlassNativeProbe.panels(100,100,List.of()),"without the DLL");
  System.out.println("Experimental 21 checks passed: "+n);
 }}
