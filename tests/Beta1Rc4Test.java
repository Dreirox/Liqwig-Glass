import dev.dreirox.glass.*;
public class Beta1Rc4Test{
 static int n;
 static void check(boolean b){if(!b)throw new AssertionError(n);n++;}
 public static void main(String[] args)throws Exception{
  var p=new Beta5Test.RecordingPreferences();new GlassPrefs().declare(p);
  check(!p.controls.containsKey("glass_theme_map_v39")&&p.controls.size()==109);
  check(GlassProbe.menuSwatchPath("dmM","cGd","dVD","dKd","dmP","dXc","drP"));
  check(!GlassProbe.menuSwatchPath("dmM","cGd","aXN"));
  check(!GlassProbe.menuSwatchPath("dyz","dJS","dmP","dXc","drP"));
  for(String start:new String[]{"dVD","dVD/dVD","dVD/dVD/bAY/dTa/dVD/dVD","dVD/bto/bts/dVD/dVD/bAY/dTa/dVD/dVD","dVD/dng/btK/bfa/dVD/bAY/dTa/dVD/dVD"}){
   String[] path=(start+"/aET/dWW/dVD/dWW/dVa/dXc/dVD/aXY").split("/");
   check(GlassProbe.sceneDividerPath(4,path));check(!GlassProbe.sceneDividerPath(5,path));
  }
  check(GlassProbe.sceneDividerPath(4,"dVD","dWW","dVa","dXc","dVD","aXY"));
  check(!GlassProbe.sceneDividerPath(4,"dVD","btx","aET","dVa","aXY"));
  check(GlassState.bundledNative()==null);
  GlassProbe.afterNativeLoad();GlassProbe.beforeSkia();GlassProbe.beforeWindow();
  System.out.println(n+" checks passed");
 }
}
