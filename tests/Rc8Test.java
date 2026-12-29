import dev.dreirox.glass.GlassState;
public class Rc8Test {
 static int n;
 static void check(boolean ok){if(!ok)throw new AssertionError("RC8 case "+n); n++;}
 public static void main(String[] args){
  // The seven colors RC7 knew, and themed shades it missed (21,26,31 is the menu from the bug report).
  for(int[] c:new int[][]{{18,22,28},{23,27,33},{29,34,41},{35,41,48},{43,50,58},{52,59,68},{62,70,80},{21,26,31},{16,20,25},{26,31,38},{32,38,45},{39,45,53},{48,55,64}})
   check(GlassProbe.coolBacking(c[0],c[1],c[2]));
  // Track colors, accents and other hues must never be treated as grey panels.
  for(int[] c:new int[][]{{25,44,84},{52,59,80},{99,157,218},{40,12,12},{12,40,14},{60,40,20},{20,60,70},{38,30,50},{80,88,99},{31,26,21},{255,0,0},{-1,2,3}})
   check(!GlassProbe.coolBacking(c[0],c[1],c[2]));
  check(GlassProbe.shellColor(21,26,31,1)&&GlassProbe.shellColor(63,63,63,1)&&GlassProbe.shellColor(11,16,36,1));
  check(!GlassProbe.shellColor(200,200,200,1)&&!GlassProbe.shellColor(21,26,31,.5f)&&!GlassProbe.shellColor(21,26,31,Float.NaN));
  // Slider rail: capsule when either setting is fully round, squarer only when both are low, never above half the height.
  check(GlassProbe.settingsSliderRadius(140,21,100,0,1)==10.5);
  check(GlassProbe.settingsSliderRadius(140,21,0,32,1)==10.5);
  check(GlassProbe.settingsSliderRadius(140,21,0,6,1)==6);
  check(GlassProbe.settingsSliderRadius(140,21,50,0,1)==5.25);
  check(GlassProbe.settingsSliderRadius(140,21,0,0,1)==4);
  check(GlassProbe.settingsSliderRadius(280,42,0,6,2)==12);
  // Notification text: dim colors are lifted, readable ones and other roles are left alone.
  check(GlassProbe.dimText(40,40,40,1)&&GlassProbe.dimText(255,255,255,.3f)&&!GlassProbe.dimText(245,245,245,1)&&!GlassProbe.dimText(255,208,208,1));
  check(GlassProbe.notificationTextRole("Subtle Dark Text")&&GlassProbe.notificationTextRole("Dark Text")&&!GlassProbe.notificationTextRole("Notification Error")&&!GlassProbe.notificationTextRole(null));
  for(int[] back:new int[][]{{41,41,41},{20,33,50},{72,72,72}})check(contrast(new double[]{.78,.81,.86},back)>=4.5);
  check(GlassProbe.notificationOpacity(0)>=.97f&&GlassProbe.notificationOpacity(100)==1f);
  check(GlassState.integratedTheme());
  System.out.println(n+" RC8 checks passed");
 }
 static double lin(double c){return c<=.03928?c/12.92:Math.pow((c+.055)/1.055,2.4);}
 static double lum(double r,double g,double b){return .2126*lin(r)+.7152*lin(g)+.0722*lin(b);}
 static double contrast(double[] t,int[] b){return (lum(t[0],t[1],t[2])+.05)/(lum(b[0]/255.,b[1]/255.,b[2]/255.)+.05);}
}
