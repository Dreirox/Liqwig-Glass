import dev.dreirox.glass.*;
public class Beta2Test {
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Beta 2 "+s);n++;}
 public static void main(String[] a){
  check(GlassState.softenLeftovers(),"on by default");
  for(int v:new int[]{0,11,15,26,28,38,50,60})check(GlassProbe.nearBlack(v,v,v,1f),"near black "+v);
  check(!GlassProbe.nearBlack(61,61,61,1f)&&!GlassProbe.nearBlack(15,15,15,.5f)&&!GlassProbe.nearBlack(60,10,10,1f),"light, see-through and colored parts are left alone");
  check(GlassProbe.leftoverRole("Grey 0")&&GlassProbe.leftoverRole("Display Background")&&!GlassProbe.leftoverRole("Grey 5")&&!GlassProbe.leftoverRole("Dark Text"),"roles");
  // Inactive values as measured on screen, on both backgrounds.
  int fixed=GlassProbe.readableRgb(72,72,112,1f);check(fixed>=0,"inactive value is lifted");
  double text=GlassProbe.luminance(fixed>>16&255,fixed>>8&255,fixed&255);
  check(GlassProbe.contrast(text,GlassProbe.luminance(60,52,57))>=2.4&&GlassProbe.contrast(text,GlassProbe.luminance(15,31,40))>=2.4,"readable");
  check(GlassProbe.readableRgb(0,0,0,1f)<0&&GlassProbe.readableRgb(30,30,30,1f)<0&&GlassProbe.readableRgb(90,90,90,1f)<0,"dark text on white fields stays");
  check(GlassProbe.readableRgb(255,60,2,1f)<0&&GlassProbe.readableRgb(92,168,238,1f)<0,"active values stay");
  int[] stock=GlassPalette.lookTable(100,100),yours=GlassPalette.lookTable(131,98),max=GlassPalette.lookTable(200,100);
  for(int i=0;i<256;i++)check(stock[i]==i,"100 % is exactly unchanged");
  check(yours[28]>=19&&yours[14]>=9&&max[40]>=27,"dark grays keep detail: "+yours[28]+" "+yours[14]+" "+max[40]);
  check(yours[60]<60&&yours[200]>200,"still more contrast");
  System.out.println("Beta 2 checks passed: "+n);
 }
}
