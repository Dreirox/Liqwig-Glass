import dev.dreirox.glass.*;
public class Exp4Test {
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 4 "+s);n++;}
 public static void main(String[] a){
  check(GlassProbe.greyedActive(4,130,125,118,1f)&&!GlassProbe.greyedActive(4,80,72,66,1f)&&!GlassProbe.greyedActive(5,130,125,118,1f)&&!GlassProbe.greyedActive(4,130,125,118,.3f),"greyed mute");
  String[] lane={"dmM","dVD","buT","dVP","bsZ","dXc","bsW","dWW","dVD","dng","btK","dVD","bsT","btH","aXY"};
  check(GlassProbe.automationFramePath(4,15,32,lane)&&!GlassProbe.automationFramePath(4,180,32,lane)&&!GlassProbe.automationFramePath(3,15,32,lane),"slider frame");
  check(!GlassProbe.automationFramePath(4,15,32,"dmM","dVD","btx","aXY"),"not on normal tracks");
  check(GlassProbe.arrangerSeparatorPath(4,true,"dVP","bsZ","dXc","bsW","btH","aXY")&&!GlassProbe.arrangerSeparatorPath(4,false,"dVP","bsZ","dXc","bsW","btH","aXY")&&!GlassProbe.arrangerSeparatorPath(4,true,"dVP","btx","aXY"),"lines between lanes");
  Beta5Test.RecordingPreferences p=new Beta5Test.RecordingPreferences();new GlassPrefs().declare(p);
  for(String id:new String[]{"glass_look_contrast_rc12","glass_look_brightness_rc12"})check(!p.controls.get(id).label.contains("unchanged"),id);
  System.out.println("Experimental 4 checks passed: "+n);
 }
}
