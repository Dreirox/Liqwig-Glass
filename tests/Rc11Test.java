public class Rc11Test {
 static int n;
 static void check(boolean ok){if(!ok)throw new AssertionError("RC11 case "+n); n++;}
 public static void main(String[] args){
  String t="com.bitwig.flt.widget.core.timeline.";
  check(GlassProbe.pianoPitchCanvasPath(1600,880,t+"gzM",t+"QmE","dVD","aIA",t+"XWp","aZa"));
  check(!GlassProbe.pianoPitchCanvasPath(1600,880,t+"gzM",t+"QmE","aCe"));
  Ieo line=GlassProbe.pitchSeparatorTint(new Ieo(.09f,.09f,.1f,1f),28);
  check(line.FHv()>.05f&&line.FHv()<.2f&&line.YEn()>200);
  check(GlassProbe.menuTriangle("dropdown_bottom_right.svg")&&!GlassProbe.menuTriangle("transport_play.svg")&&!GlassProbe.menuTriangle(null));
  // the mark's outer corner lies inside the rounded corner for every radius and display scale
  for(double scale:new double[]{1,1.25,1.5,2})for(double r=0;r<=32*scale;r+=.5){
   double i=GlassProbe.triangleInset(r,scale);check(i>=2*scale&&(i>=r||Math.hypot(r-i,r-i)<r));
  }
  System.out.println("RC11 checks passed: "+n);
 }
}
