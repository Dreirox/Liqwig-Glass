public class Rc9Test {
 static int n;
 static void check(boolean ok){if(!ok)throw new AssertionError("RC9 case "+n); n++;}
 static int fix(int[] t,int[] f){return GlassProbe.buttonTextFix(GlassProbe.luminance(t[0],t[1],t[2]),GlassProbe.luminance(f[0],f[1],f[2]));}
 public static void main(String[] args){
  int[] light={228,231,235},white={255,255,255},black={0,0,0};
  check(fix(light,white)==1);                          // the bug report: themed light text on a white accent
  check(fix(white,new int[]{245,245,245})==1);         // bundled default accent
  check(fix(black,white)==0);                          // stock Bitwig (Windows 10 device) is untouched
  check(fix(light,new int[]{93,152,217})==0);          // light text on the earlier blue accent is untouched
  check(fix(black,new int[]{255,135,19})==0);          // stock orange accent
  check(fix(black,new int[]{30,10,60})==2);            // black text on a very dark custom accent
  int[][] presets={{255,255,255},{245,245,245},{255,164,89},{237,141,166},{171,154,242},{120,171,244},{114,216,233},{128,223,188},{168,212,122},{233,203,120}};
  for(int[] p:presets)for(int[] t:new int[][]{light,black}){  // every built-in accent ends up readable
   int k=fix(t,p);int[] shown=k==1?new int[]{15,18,23}:k==2?new int[]{245,247,250}:t;
   check(GlassProbe.contrast(GlassProbe.luminance(shown[0],shown[1],shown[2]),GlassProbe.luminance(p[0],p[1],p[2]))>=2);
  }
  check(GlassProbe.buttonTextRole("Dark Text")&&!GlassProbe.buttonTextRole("Error Text")&&!GlassProbe.buttonTextRole(null));
  System.out.println(n+" RC9 checks passed");
 }
}
