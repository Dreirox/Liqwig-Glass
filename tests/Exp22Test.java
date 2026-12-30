import com.bitwig.base.geom.hgq;
import com.bitwig.graphics.LWw;
import com.bitwig.graphics.SYo;
import com.bitwig.graphics.bev;
import dev.dreirox.glass.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.File;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
public class Exp22Test{
 static int n;static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 22 "+s);n++;}
 static int saves,open;static final class Brush{double x0,y0,x1,y1;List<Float> at=new ArrayList<>();List<Color> colors=new ArrayList<>();}
 static final Map<Integer,Brush> BRUSH=new HashMap<>();
 static SYo canvas(Graphics2D g){Path2D.Double[] path={new Path2D.Double()};
  return (SYo)Proxy.newProxyInstance(Exp22Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,x)->{
   String name=m.getName();int k=x==null?0:x.length;boolean d=k>0&&x[0] instanceof Double;
   if(name.equals("Hnt")&&k==4&&m.getReturnType()==bev.class){open++;Brush q=new Brush();q.x0=(Double)x[0];q.y0=(Double)x[1];q.x1=(Double)x[2];q.y1=(Double)x[3];
    return Proxy.newProxyInstance(Exp22Test.class.getClassLoader(),new Class<?>[]{bev.class},(o,mm,z)->{if(mm.getName().equals("iy_"))open--;else if(mm.getName().equals("hashCode"))return System.identityHashCode(o);else if(mm.getName().equals("equals"))return o==z[0];else if(z!=null&&z.length==2){iok c=(iok)z[1];check(q.at.isEmpty()||(Double)z[0]>q.at.get(q.at.size()-1),"stops in order");q.at.add(((Double)z[0]).floatValue());q.colors.add(new Color(c.FzB(),c.IwV(),c.UNj(),c.hUR()));}BRUSH.put(System.identityHashCode(o),q);return null;});}
   if(k==1&&x[0] instanceof bev b){Brush q=BRUSH.get(System.identityHashCode(b));float[] at=new float[q.at.size()];for(int i=0;i<at.length;i++)at[i]=q.at.get(i);g.setPaint(new LinearGradientPaint((float)q.x0,(float)q.y0,(float)q.x1,(float)q.y1,at,q.colors.toArray(new Color[0])));return null;}
   if(k==1&&x[0] instanceof LWw rule){path[0].setWindingRule(rule==LWw.MRY?Path2D.WIND_EVEN_ODD:Path2D.WIND_NON_ZERO);return null;}
   if(name.equals("qoU"))saves++;if(name.equals("ucQ"))saves--;
   if(name.equals("nVd"))path[0]=new Path2D.Double();
   else if(name.equals("MRY")&&k==4&&d)path[0].append(new Rectangle2D.Double((Double)x[0],(Double)x[1],(Double)x[2],(Double)x[3]),false);
   else if(name.equals("cfM")&&k==6&&d){double r=2*(Double)x[4];path[0].append(new RoundRectangle2D.Double((Double)x[0],(Double)x[1],(Double)x[2],(Double)x[3],r,r),false);}
   else if(name.equals("wGc")){check(path[0].getCurrentPoint()!=null,"something to fill");g.fill(path[0]);}
   Class<?> r=m.getReturnType();return r==double.class?(Object)1d:r==boolean.class?(Object)false:r==int.class?(Object)1:null;});}
 static final EnumSet ALL=EnumSet.allOf(hgq.class);
 static Graphics2D smooth(BufferedImage b){Graphics2D g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);return g;}
 static int v(BufferedImage b,int x,int y){int c=b.getRGB(x,y);return Math.max((c>>16)&255,Math.max((c>>8)&255,c&255));}
 static BufferedImage shot(int w,int h,double s,double p,boolean wait,double t,int rgb,Color back){BufferedImage b=new BufferedImage(w,h,1);Graphics2D g=smooth(b);g.setColor(back);g.fillRect(0,0,w,h);
  ProgressBar.paint(canvas(g),w,h,s,p,wait,t,rgb);check(saves==0&&open==0,"balanced");return b;}
 public static void main(String[] a)throws Exception{
  Color back=new Color(40,38,40);int rgb=0xFF8713;
  check(ProgressBar.thickness(21,1)==8&&ProgressBar.thickness(42,2)==16&&ProgressBar.thickness(6,1)==6,"slim");
  double last=-1;for(int i=0;i<=100;i++){double v=ProgressBar.glide(Math.min(.99999,i/100d));check(v>=last&&v>=0&&v<=1,"glide");last=v;}
  int prev=-1;for(int p=0;p<=100;p+=5){BufferedImage b=shot(270,21,1,p/100d,false,0,rgb,back);int lit=0;for(int x=0;x<270;x++){Color c=new Color(b.getRGB(x,10));if(c.getRed()>200&&c.getBlue()<200)lit++;}
   check(lit>=prev,"grows");check(Math.abs(lit-Math.max(p==0?0:6,270*p/100d))<=8,"length matches "+p+" "+lit);prev=lit;
   for(int x=0;x<270;x++)check(b.getRGB(x,2)==back.getRGB()&&b.getRGB(x,18)==back.getRGB(),"slim capsule only");check((b.getRGB(0,6)&0xFFFFFF)!=rgb,"round ends");}
  int moved=0;double at=-1;for(int i=1;i<20;i++){BufferedImage b=shot(270,21,1,0,true,i*ProgressBar.PERIOD/20,rgb,back);double m=0,q=0;for(int x=0;x<270;x++){int v=new Color(b.getRGB(x,10)).getRed()-60;if(v>0){m+=v*x;q+=v;}}if(q>0){double c=m/q;if(c>at)moved++;at=c;}}
  check(moved>=15,"light glides to the right "+moved);
  for(int w:new int[]{3,24,40,2000})for(int h:new int[]{4,21,96})for(double s:new double[]{1,1.5,2})for(boolean wait:new boolean[]{false,true})shot(w,h,s,.5,wait,3.3,rgb,back);
  SYo broken=(SYo)Proxy.newProxyInstance(Exp22Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,x)->{if(m.getName().equals("qoU"))saves++;if(m.getName().equals("ucQ"))saves--;Class<?> r=m.getReturnType();return r==double.class?(Object)1d:r==boolean.class?(Object)false:r==int.class?(Object)1:null;});
  try{ProgressBar.paint(broken,270,21,1,.5,false,0,rgb);}catch(RuntimeException expected){}check(saves==0,"failure keeps the canvas in order");
  // picture: the notification of the video, with the old and the new bar
  File out=new File("/home/claude/lg/progress22");out.mkdirs();int[] colors={0xFF8713,0xFF7350,0x93D69B,0xFF8791};
  for(int c=0;c<4;c++){for(int p:new int[]{25,65,100})javax.imageio.ImageIO.write(shot(270,21,1,p/100d,false,0,colors[c],new Color(36,34,36)),"png",new File(out,c+"-"+p+".png"));
   for(int i=0;i<4;i++)javax.imageio.ImageIO.write(shot(270,21,1,0,true,ProgressBar.PERIOD*(.3+.13*i),colors[c],new Color(36,34,36)),"png",new File(out,c+"-wait"+i+".png"));}
  System.out.println("Experimental 22 checks passed: "+n);
 }}
