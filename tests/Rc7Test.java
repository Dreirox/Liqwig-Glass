import dev.dreirox.glass.GlassState;
public class Rc7Test {
 static int n;
 static void check(boolean ok){if(!ok)throw new AssertionError("RC7 case "+n); n++;}
 static long info(long build,boolean off){return build<<40|(off?1L<<62:0)|0xffffff1fL;}
 public static void main(String[] args){
  String[] normal={"Clear / no blur","Acrylic","Hyperglass","Mica","Mica Alt"};
  check(java.util.Arrays.equals(GlassState.backdropOptions(),normal));
  int saved=GlassState.backdrop();
  for(int build:new int[]{0,22621,26200}){
   GlassState.windowsInfo(info(build,false));
   check(GlassState.systemBackdrops()&&java.util.Arrays.equals(GlassState.backdropOptions(),normal));
  }
  for(int build:new int[]{17763,19045,22000}){
   GlassState.windowsInfo(info(build,false));
   String[] o=GlassState.backdropOptions();
   check(!GlassState.systemBackdrops()&&o.length==5);
   for(int i=0;i<5;i++){check(o[i].startsWith(normal[i]));check(o[i].contains("Windows 11")==(i==1||i>2));}
  }
  check(!GlassState.backdropLabel().contains("Transparency"));
  GlassState.windowsInfo(info(19045,true));
  check(GlassState.backdropLabel().contains("Transparency")&&GlassState.backdropLabel().contains("restart required"));
  check(GlassState.backdrop()==saved);
  System.out.println(n+" RC7 checks passed");
 }
}
