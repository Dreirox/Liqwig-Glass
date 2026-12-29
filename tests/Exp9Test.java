import com.bitwig.base.geom.DlD;
import com.bitwig.graphics.SYo;
import com.bitwig.graphics.IOJ;
import com.bitwig.graphics.Jkg;
import com.bitwig.graphics.qc1;
import dev.dreirox.glass.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.util.*;
import java.util.List;
/** Pans a real see-through picture with the mod's own copy routine and compares it with a fresh drawing. */
public class Exp9Test {
 /** Whether drawing a picture obeys the "replace" mode. Bitwig apparently does not; both have to work. */
 static boolean obeys;
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 9 "+s);n++;}
 static sun.misc.Unsafe U;
 static class Pic{BufferedImage px;qc1 image;boolean open;}
 static Map<Object,Pic> all=new IdentityHashMap<>();
 static Pic picture(int w,int h){Pic p=new Pic();p.px=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB_PRE);
  p.image=(qc1)Proxy.newProxyInstance(Exp9Test.class.getClassLoader(),new Class<?>[]{qc1.class},(self,m,a)->{
   String s=m.getName();
   if(s.equals("equals"))return self==a[0];if(s.equals("hashCode"))return System.identityHashCode(self);
   if(s.equals("UNj"))return p.px.getWidth();if(s.equals("IwV"))return p.px.getHeight();
   if(s.equals("cfM")&&(a==null||a.length==0)){check(!p.open,"one drawing at a time");p.open=true;return canvas(p);}
   if(s.equals("cfM")&&a.length==4&&a[0] instanceof SYo){ // drawn into another picture
     Object[] c=canvases.get(a[0]);Pic to=(Pic)c[0];check(to!=p,"never onto itself");Graphics2D g=to.px.createGraphics();
     g.setComposite(obeys&&"SOURCE".equals(c[1])?AlphaComposite.Src:AlphaComposite.SrcOver);g.drawImage(p.px,((Double)a[1]).intValue(),((Double)a[2]).intValue(),null);g.dispose();}
   if(s.equals("cfM")&&a.length==4&&a[0] instanceof Integer){ // Bitwig's own shift: blends
     BufferedImage old=copy(p.px);Graphics2D g=p.px.createGraphics();g.drawImage(old,(Integer)a[0],(Integer)a[1],null);g.dispose();}
   return null;});
  all.put(p.image,p);return p;}
 static Map<Object,Object[]> canvases=new IdentityHashMap<>();
 static SYo canvas(Pic p){Object[] state={p,"OVER",null,null};SYo g=(SYo)Proxy.newProxyInstance(Exp9Test.class.getClassLoader(),new Class<?>[]{SYo.class},(self,m,a)->{
   if(m.getName().equals("equals"))return self==a[0];if(m.getName().equals("hashCode"))return System.identityHashCode(self);
   if(a!=null&&a.length==1&&a[0] instanceof IOJ b)state[1]=b.toString();if(m.getName().equals("iy_"))p.open=false;
   if(a!=null&&a.length==4&&m.getName().equals("cfM")&&a[0] instanceof Double)state[2]=new Color(((Double)a[0]).floatValue(),((Double)a[1]).floatValue(),((Double)a[2]).floatValue(),((Double)a[3]).floatValue());
   if(m.getName().equals("nVd"))state[3]=null;
   if(a!=null&&a.length==1&&a[0] instanceof DlD r)state[3]=new Rectangle((int)r.FzB(),(int)r.IwV(),(int)r.UNj(),(int)r.hUR());
   if(m.getName().equals("wGc")){Graphics2D f=p.px.createGraphics();f.setComposite("SOURCE".equals(state[1])?AlphaComposite.Src:AlphaComposite.SrcOver);f.setColor((Color)state[2]);f.fill((Rectangle)state[3]);f.dispose();}
   Class<?> r=m.getReturnType();if(r==boolean.class)return false;if(r==int.class)return 0;if(r==long.class)return 0L;if(r==double.class)return 1d;if(r==float.class)return 1f;return null;});
  canvases.put(g,state);return g;}
 static BufferedImage copy(BufferedImage b){BufferedImage c=new BufferedImage(b.getWidth(),b.getHeight(),b.getType());Graphics2D g=c.createGraphics();g.setComposite(AlphaComposite.Src);g.drawImage(b,0,0,null);g.dispose();return c;}
 static void tracks(BufferedImage b,int ox,int oy,Rectangle area){Graphics2D g=b.createGraphics();g.setClip(area);g.setComposite(AlphaComposite.Src);g.setColor(new Color(62,62,62,80));g.fillRect(0,0,b.getWidth(),b.getHeight());
  for(int i=0;i<40;i++){g.setColor(new Color((i*67)%256,(i*131)%256,(i*29)%256,140+(i%3)*50));g.fillRect(i*37-ox,(i*23)%90-oy,29,11);}g.dispose();}
 static int worst(BufferedImage a,BufferedImage b){int w=0;for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++){int p=a.getRGB(x,y),q=b.getRGB(x,y);for(int k=0;k<32;k+=8)w=Math.max(w,Math.abs(((p>>>k)&255)-((q>>>k)&255)));}return w;}
 static ThreadLocal<Object> local(String name)throws Exception{Field f=GlassProbe.class.getDeclaredField(name);f.setAccessible(true);@SuppressWarnings("unchecked") ThreadLocal<Object> t=(ThreadLocal<Object>)f.get(null);return t;}
 public static void main(String[] a)throws Exception{
  Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(sun.misc.Unsafe)f.get(null);
  GlassState.tintPalette(15);GlassState.opacityProfile(1);
  int W=300,H=100;Pic pic=picture(W,H),spare=picture(W,H);
  Class<?> rec=Class.forName("GlassProbe$TimelinePicture");Constructor<?> make=rec.getDeclaredConstructors()[0];make.setAccessible(true);
  Object now=make.newInstance(U.allocateInstance(doR.class),null,new iok(.2f,.2f,.2f,.3f));
  int[][] steps={{-7,0},{-7,0},{-30,0},{12,0},{0,-9},{0,14},{-5,6},{40,-11},{-1,0},{-1,0},{-1,0}};
  for(int run=0;run<3;run++){boolean fixed=run>0;obeys=run==2;
   int ox=100,oy=10;tracks(pic.px,ox,oy,new Rectangle(W,H));int worst=0;
   for(int[] s:steps){
    if(fixed){local("timeline").set(now);local("spare").set(spare.image);}else local("timeline").remove();
    GlassProbe.shiftTimelinePicture(pic.image,s[0],s[1],W-s[0],H-s[1]);ox-=s[0];oy-=s[1];
    // Bitwig redraws the strips that came into view
    if(s[0]!=0)tracks(pic.px,ox,oy,s[0]>0?new Rectangle(0,0,s[0],H):new Rectangle(W+s[0],0,-s[0],H));
    if(s[1]!=0)tracks(pic.px,ox,oy,s[1]>0?new Rectangle(0,0,W,s[1]):new Rectangle(0,H+s[1],W,-s[1]));
    BufferedImage fresh=new BufferedImage(W,H,BufferedImage.TYPE_INT_ARGB_PRE);tracks(fresh,ox,oy,new Rectangle(W,H));worst=Math.max(worst,worst(pic.px,fresh));}
   if(fixed)check(worst<=1,"panning equals a fresh drawing, off by "+worst);else check(worst>60,"the old way shows the ghosts, off by "+worst);}
  check(!pic.open&&!spare.open,"drawings are closed");
  // larger arranger: the spare picture is too small, and without a window there is nothing to make a new one with
  Pic big=picture(W*2,H);local("timeline").set(now);local("spare").set(spare.image);
  try{GlassProbe.shiftTimelinePicture(big.image,-5,0,W*2+5,H);}catch(RuntimeException|AssertionError expected){}
  check(!GlassProbe.fastTimelineActive(4),"on trouble the arranger goes back to direct drawing");
  // Classic lines: lane against line, over dark, medium and light backdrops
  for(int[] v:new int[][]{{28},{38},{50},{70}})for(int back:new int[]{20,45,80}){double o=v[0]/100d,lane=133*o+back*(1-o),pane=62*o+back*(1-o),veil=.116*GlassProbe.classicLaneLine(o),line=230*veil+pane*(1-veil);
   check(lane-line>=9,"line visible at "+v[0]+" % over "+back+": lane "+Math.round(lane)+" line "+Math.round(line));}
  System.out.println("Experimental 9 checks passed: "+n);
 }
}
