import dev.dreirox.glass.*;
public class Beta2T2Test {
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Beta 2 Test 2 "+s);n++;}
 static int[] px(double[] c){return new int[]{(int)Math.round(c[0]*255),(int)Math.round(c[1]*255),(int)Math.round(c[2]*255)};}
 public static void main(String[] a){
  // Bitwig's real filter classes with a cool theme grey.
  cNP stock=new cNQ(new cNR(.75),new dCQ(new iok(40/255f,46/255f,50/255f,1f),.5));
  cNP off=GlassProbe.switchedOff(stock,null);
  check(GlassProbe.switchedOff(null,null)==null,"no filter stays none");
  boolean glass=GlassProbe.darkTest()&&GlassState.deviceEnabled()&&GlassState.deviceOpacity()<100;
  System.out.println("glass="+glass);
  double[][] surfaces={{51/255d,44/255d,39/255d,.62},{75/255d,65/255d,60/255d,.45},{14/255d,14/255d,14/255d,1},{45/255d,38/255d,34/255d,1},{GlassState.effectiveRed()/255,GlassState.effectiveGreen()/255,GlassState.effectiveBlue()/255,.3}};
  for(double[] s:surfaces){double[] o=off.transform(s[0],s[1],s[2],s[3]);
   if(glass)check(java.util.Arrays.equals(px(o),px(s))&&Math.abs(o[3]-s[3])<1e-6,"surface keeps color "+java.util.Arrays.toString(px(o)));}
  double[][] content={{1,60/255d,2/255d,1},{250/255d,185/255d,139/255d,1},{250/255d,185/255d,139/255d,.3},{1,1,1,1},{92/255d,168/255d,238/255d,1}};
  for(double[] s:content){double[] o=off.transform(s[0],s[1],s[2],s[3]);int[] c=px(o),k=px(stock.transform(s[0],s[1],s[2],s[3]));int d=c[0]-k[0];
   check(d>=-3&&Math.abs(c[1]-k[1]-d)<=7&&Math.abs(c[2]-k[2]-d)<=7,"greyed as in stock, only lifted "+d);if(s[3]>=.5&&glass)check(Math.max(c[0],Math.max(c[1],c[2]))>=126,"readable");}
  double last=2;for(int i=0;i<=255;i++){double v=SwitchedOff.surface(i/255d,i/255d,i/255d,1,9,9,9);check(v<=last+1e-9&&last-v<.05||i==0,"no visible step "+i);last=v;}
  check(GlassProbe.digitFieldPath("Display Background",57,21,"dMN","aov","aOZ")==glass,"ratio field");
  check(!GlassProbe.digitFieldPath("Display Background",57,21,"dMY","aoz")&&!GlassProbe.digitFieldPath("Dark Text",57,21,"dMN")&&!GlassProbe.digitFieldPath("Grey 0",600,21,"dMN"),"only ratio fields");
  System.out.println("Beta 2 Test 2 checks passed: "+n);
 }
}
