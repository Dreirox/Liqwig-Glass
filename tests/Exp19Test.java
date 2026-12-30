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
public class Exp19Test{
 static int n;static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 19 "+s);n++;}
 static int saves,open;static final class Brush{double x0,y0,x1,y1;List<Float> at=new ArrayList<>();List<Color> colors=new ArrayList<>();}
 static final Map<Integer,Brush> BRUSH=new HashMap<>();
 static SYo canvas(Graphics2D g){Path2D.Double[] path={new Path2D.Double()};
  return (SYo)Proxy.newProxyInstance(Exp19Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,x)->{
   String name=m.getName();int k=x==null?0:x.length;boolean d=k>0&&x[0] instanceof Double;
   if(name.equals("Hnt")&&k==4&&m.getReturnType()==bev.class){open++;Brush q=new Brush();q.x0=(Double)x[0];q.y0=(Double)x[1];q.x1=(Double)x[2];q.y1=(Double)x[3];
    return Proxy.newProxyInstance(Exp19Test.class.getClassLoader(),new Class<?>[]{bev.class},(o,mm,z)->{if(mm.getName().equals("iy_"))open--;else if(mm.getName().equals("hashCode"))return System.identityHashCode(o);else if(mm.getName().equals("equals"))return o==z[0];else if(z!=null&&z.length==2){iok c=(iok)z[1];check(q.at.isEmpty()||(Double)z[0]>q.at.get(q.at.size()-1),"stops in order");q.at.add(((Double)z[0]).floatValue());q.colors.add(new Color(c.FzB(),c.IwV(),c.UNj(),c.hUR()));}BRUSH.put(System.identityHashCode(o),q);return null;});}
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
 // ---- picture: the edge comes from the mod itself, the scene behind it is made up
 static Color tint,accent;static boolean liquid;
 static Color c(int rgb,double a){return new Color((rgb>>16)&255,(rgb>>8)&255,rgb&255,(int)(a*255));}
 static void box(Graphics2D g,double x,double y,double w,double h,double r,Color f){g.setPaint(f);g.fill(new RoundRectangle2D.Double(x,y,w,h,2*r,2*r));}
 static void line(Graphics2D g,double x,double y,double w,double h,double r,double a){g.setPaint(new Color(212,219,232,(int)(a*255)));g.setStroke(new BasicStroke(1));g.draw(new RoundRectangle2D.Double(x+.5,y+.5,w-1,h-1,2*r-1,2*r-1));}
 static void text(Graphics2D g,String s,double x,double y,int size,boolean bold,double a){g.setPaint(c(0xFFFFFF,a));g.setFont(new Font("DejaVu Sans",bold?Font.BOLD:Font.PLAIN,size));g.drawString(s,(float)x,(float)y);}
 static void button(Graphics2D g,double x,double y,double w,double h,double r,Color face,String s){box(g,x,y,w,h,r,face);if(liquid)LiquidEdge.face(canvas(g),x,y,w,h,r,ALL,1);else line(g,x,y,w,h,r,.18);if(s!=null){FontMetrics m;g.setFont(new Font("DejaVu Sans",Font.BOLD,11));m=g.getFontMetrics();text(g,s,x+(w-m.stringWidth(s))/2,y+h/2+4,11,true,1);}}
 static void panel(Graphics2D g,double x,double y,double w,double h,double r,double a,boolean card){box(g,x,y,w,h,r,new Color(tint.getRed(),tint.getGreen(),tint.getBlue(),(int)(a*255)));if(liquid){if(card)LiquidEdge.card(canvas(g),x,y,w,h,r,ALL);else LiquidEdge.frame(canvas(g),x,y,w,h,r,ALL);}else line(g,x,y,w,h,r,card?.24:.06);}
 static void slider(Graphics2D g,double x,double y,double w,double h,double r,double v){box(g,x,y,w,h,r,c(0x101113,.42));Shape old=g.getClip();g.clip(new RoundRectangle2D.Double(x,y,w,h,2*r,2*r));g.setPaint(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),120));g.fill(new Rectangle2D.Double(x,y,w*v,h));g.setPaint(accent);g.fill(new Rectangle2D.Double(x+w*v-2,y,2,h));g.setClip(old);if(liquid){g.translate(x,y);LiquidEdge.groove(canvas(g),w,h,r,ALL);g.translate(-x,-y);}else line(g,x,y,w,h,r,.14);}
 static BufferedImage scene(BufferedImage back,int palette,boolean lit,boolean round){
  GlassState.tintPalette(palette);GlassState.tintIntensity(60);liquid=lit;tint=new Color((int)GlassState.effectiveRed(),(int)GlassState.effectiveGreen(),(int)GlassState.effectiveBlue());accent=new Color(GlassState.tintAccentRgb());
  BufferedImage b=new BufferedImage(back.getWidth(),back.getHeight(),1);Graphics2D g=smooth(b);g.drawImage(back,0,0,null);g.setPaint(new Color(0,0,0,70));g.fillRect(0,0,b.getWidth(),b.getHeight());
  double r=round?10:3;
  panel(g,10,10,640,46,4,.42,false);
  String[] t={"FILE","EDIT","VIEW"};for(int i=0;i<3;i++)button(g,22+i*62,21,56,24,round?12:3,c(0xFFFFFF,.10),t[i]);
  button(g,230,21,34,24,round?12:3,accent,"\u25B6");button(g,270,21,34,24,round?12:3,c(0xFFFFFF,.10),"\u25A0");button(g,310,21,34,24,round?12:3,new Color(226,40,48),"\u25CF");
  button(g,470,21,168,24,round?12:3,c(0x0C0D0F,.40),"120.00   4/4   17.1.1");
  panel(g,10,64,250,250,4,.42,false);
  String[] names={"Chill Saw Lead","Piano Amb","Sub","White Noise"};int[] col={0x3D4BD9,0x0A9134,0xF31212,0x5B8A00};
  for(int i=0;i<4;i++){double y=76+i*59;box(g,18,y,8,46,3,c(col[i],1));text(g,names[i],34,y+16,12,true,.95);
   button(g,150,y,30,21,round?6:3,i==0?new Color(238,24,32):c(0x14171A,.45),"\u25CF");button(g,184,y,30,21,round?6:3,c(0x14171A,.45),"S");button(g,218,y,30,21,round?6:3,i==2?accent:c(0x14171A,.45),"M");
   slider(g,150,y+26,98,18,round?9:2,new double[]{.62,.75,.52,.7}[i]);}
  panel(g,272,64,378,250,10,.66,true);
  text(g,"SETTINGS",290,92,15,false,.95);
  String[] l={"Tint palette","Windows backdrop","Contrast","Brightness","Roundness"};
  for(int i=0;i<5;i++){double y=108+i*32;text(g,l[i],290,y+16,12,false,.9);if(i<2)button(g,440,y,194,24,round?12:3,c(0x24272A,.55),null);else{slider(g,440,y+1,140,22,round?11:3,new double[]{.5,.49,.42}[i-2]);button(g,588,y+1,46,22,round?11:3,c(0xDADCE0,.92),null);g.setPaint(new Color(40,42,46));g.setFont(new Font("DejaVu Sans",Font.PLAIN,12));g.drawString(new String[]{"104","101","42"}[i-2],600,(float)y+17);}}
  text(g,new String[]{"Silver Ember","Deep Forest","Classic"}[palette==18?0:palette==17?1:2],452,124,12,false,1);text(g,"Acrylic",452,156,12,false,1);
  button(g,440,276,92,26,round?13:3,c(0xFFFFFF,.10),"Cancel");button(g,542,276,92,26,round?13:3,accent,"Submit");
  return b;}
 public static void main(String[] a)throws Exception{
  // Silver Ember
  GlassState.toolbarAccent(12);
  for(int strength=0;strength<=100;strength+=10){GlassState.tintIntensity(strength);GlassState.tintPalette(18);double r=GlassState.effectiveRed(),g=GlassState.effectiveGreen(),b=GlassState.effectiveBlue();
   check(GlassState.tintPalette()==18&&GlassState.effectiveTint()==2&&Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))<=8&&r>=48&&r<=128,"silver is grey "+strength);
   check(GlassProbe.contrast(GlassProbe.luminance((int)r,(int)g,(int)b),1)>=4.5,"white text readable "+strength);}
  for(int strength:new int[]{0,35,50,100}){GlassState.tintIntensity(strength);int r=(int)GlassState.effectiveRed(),g=(int)GlassState.effectiveGreen(),b=(int)GlassState.effectiveBlue();
   for(int v=0;v<=175;v+=5){int f=GlassPalette.vividFaceRgb(v*0x10101,r,g,b),t=GlassPalette.toneRgb(Math.min(v,115)*0x10101,r,g,b);check(white(f)>=4.5&&white(t)>=4.5,"text on silver button "+strength+" "+Integer.toHexString(f)+" "+white(f)+" "+white(t));}
   for(int v=0;v<=63;v+=7)check(white(GlassPalette.shellTintRgb(v*0x10101,r,g,b))>=4.5,"menu text on silver");
   int acc=GlassState.tintAccentRgb();double c=GlassProbe.contrast(GlassProbe.luminance((acc>>16)&255,(acc>>8)&255,acc&255),GlassProbe.luminance(r,g,b));check(c>=(strength<=50?2.8:1.7),"ember on silver "+strength+" "+c);}
  check(GlassState.tintAccentRgb()==0xFF7350&&!GlassState.classic()&&!GlassState.aero()&&GlassState.vivid(),"ember accent");
  GlassState.meterColors(1);check(GlassState.meterTopRgb()==0xFF7350,"meters white to ember");
  // Bitwig's own accent
  GlassPalette theme=GlassPalette.load(Files.newInputStream(Path.of(System.getProperty("glass.src")).getParent().resolve("theme/liquid-glass-theme.bte")));
  for(int p:new int[]{1,10,15,17,18}){GlassState.tintPalette(p);GlassState.toolbarAccent(13);check(GlassState.accentChoice()==13,"stock chosen");
   Map<String,Integer> m=theme.resolveBrowserSelection(theme.resolve(13,1,2,3),13,1,2,3);
   check(m.get("Accent (default)")==0xFF8713FF&&m.get("Accent (hitech)")==0x3EBAFFFF&&m.get("Knob Value Color")==0xFF7D0FFF&&m.get("Dark tree background (selected)")==0x387097FF&&m.size()==theme.roles().size(),"stock values");}
  check(m0(theme).get("Knob Body").equals(theme.roles().get("Knob Body")),"other roles stay");
  GlassState.tintPalette(15);for(int choice:new int[]{0,12}){GlassState.toolbarAccent(choice);check(GlassState.accentChoice()==13,"Classic is stock");}
  GlassState.toolbarAccent(4);check(GlassState.accentChoice()==4,"another accent wins");GlassState.toolbarAccent(12);GlassState.tintPalette(10);check(GlassState.accentChoice()==3,"tint accent elsewhere");
  // corners: never the stock painting again
  GlassState.controlRoundness(100);GlassState.buttonRadius(12);GlassState.pillControls(false);check(GlassState.squarer()&&GlassState.controlRoundness()==24&&GlassState.buttonRadius()==3,"small corners");
  GlassState.controlRoundness(0);GlassState.buttonRadius(0);check(GlassState.controlRoundness()>0&&GlassState.buttonRadius()>0&&GlassState.customControlRoundness()==0,"never zero inside");
  GlassState.pillControls(true);check(GlassState.controlRoundness()>0,"nor when on");GlassState.controlRoundness(100);GlassState.buttonRadius(12);
  String src=Files.readString(Path.of(System.getProperty("glass.src")).resolve("GlassProbe.java"));check(!src.contains("pillControls()"),"painting does not depend on the checkbox");
  // style setting
  int[] calls={0};GlassState.onLookChanged(()->calls[0]++);check(GlassState.liquid(),"on in the test version");GlassState.glassStyle(0);check(!GlassState.liquid()&&calls[0]==1,"soft");GlassState.glassStyle(1);
  // the edge itself
  for(int[] z:new int[][]{{150,24,12},{22,22,6},{30,21,3},{900,500,4},{6,6,3},{40,12,0},{1920,60,4}})for(double strength:new double[]{1,.8}){int w=z[0],h=z[1];
   BufferedImage b=new BufferedImage(w+8,h+8,1);Graphics2D g=smooth(b);g.setColor(new Color(60,60,60));g.fillRect(0,0,w+8,h+8);
   SYo s=canvas(g);LiquidEdge.face(s,4,4,w,h,z[2],ALL,strength);LiquidEdge.frame(s,4,4,w,h,z[2],ALL);LiquidEdge.card(s,4,4,w,h,z[2],ALL);check(saves==0&&open==0,"balanced");
   for(int x=0;x<w+8;x++)for(int y:new int[]{0,3,h+4,h+7})check(v(b,x,y)==60,"nothing outside "+w+"x"+h);
   if(w>=22){check(v(b,4+w/2,4)>v(b,4+w/2,4+h/2)+30,"lit from above "+w+"x"+h);check(v(b,4+w/2,h+3)>v(b,4+w/2,4+h/2)+15,"and below");}}
  LiquidEdge.face(canvas(smooth(new BufferedImage(9,9,1))),0,0,3,2,0,ALL,1);check(saves==0&&open==0,"tiny");
  // a renderer that fails must not reach Bitwig
  SYo broken=(SYo)Proxy.newProxyInstance(Exp19Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,x)->{if(m.getName().equals("qoU"))saves++;if(m.getName().equals("ucQ"))saves--;Class<?> r=m.getReturnType();return r==double.class?(Object)1d:r==boolean.class?(Object)false:r==int.class?(Object)1:null;});
  LiquidEdge.face(broken,0,0,90,24,4,ALL,1);LiquidEdge.frame(broken,0,0,90,90,4,ALL);LiquidEdge.card(broken,0,0,90,90,4,ALL);LiquidEdge.groove(broken,90,20,4,ALL);check(saves==0,"failure stays inside");
  // picture
  BufferedImage back=javax.imageio.ImageIO.read(new File("/tmp/back19.png"));File out=new File("/home/claude/lg/liquid19");out.mkdirs();GlassState.toolbarAccent(12);
  for(int p:new int[]{17,18,15})for(boolean lit:new boolean[]{false,true})for(boolean round:new boolean[]{true,false})javax.imageio.ImageIO.write(scene(back,p,lit,round),"png",new File(out,p+"-"+(lit?"liquid":"soft")+"-"+(round?"round":"square")+".png"));
  System.out.println("Experimental 19 checks passed: "+n);
 }
 static double white(int c){return GlassProbe.contrast(1,GlassProbe.luminance((c>>16)&255,(c>>8)&255,c&255));}
 static Map<String,Integer> m0(GlassPalette t){return t.resolve(13,0,0,0);}
}
