import com.bitwig.graphics.SYo;
import com.bitwig.graphics.BrJ;
import com.bitwig.graphics.bev;
import dev.dreirox.glass.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.File;
import java.lang.reflect.*;
import java.util.*;
public class Beta22Test {
 static int n;static void check(boolean ok,String s){if(!ok)throw new AssertionError("Beta 2.1 "+s);n++;}
 static sun.misc.Unsafe U;
 static void set(Object o,Class<?> c,String name,Object v)throws Exception{Field f=c.getDeclaredField(name);long at=U.objectFieldOffset(f);if(v instanceof Double l)U.putDouble(o,at,l);else if(v instanceof Long l)U.putLong(o,at,l);else U.putObject(o,at,v);}
 static final String[] NAMES={"device_instrument","device_audio","device_note","device_drum_machine","device_drum_module","device_audio_layers","device_instrument_layers","device_note_layers","audio_io","instrument_io","modulator_lfo","modulator_envelope","modulator_sequence","modulator_chaos","modulator_audio_driven","modulator_sidechain","modulator_midi","audio_file","multisample","wavetable","impulse","curve","audio_clip","note_clip","kind_preset","folder_closed","folder_empty","folder_open","favorite_folder_closed","user_library","packages","computer","favorite","not_favorite","location","device_container","category","library_content","library_music","library_plugins","libraries","libraries_music","libraries_plugins","user_collection","smart_collection","favorites_collection","home","hard_disk","factory_library","device_bitwig","device_preset_bitwig","device_plugin","device_preset","kind_plugin_preset","kind_device","any","all","device_type","device_generic","unknown_file","file_type","MIDI_file","document","project","template","device_vocoder","device_legacy","device_analysis","device_spectral","module","modulator_monophonic","modulator_polyphonic","modulator_voice_stacking","modulator_note_driven","modulator_interface","modulator_modifier","kind_clip","automation_clip","scale","vendor","creator","me","genre","music","tag","tags","audio_loop","sliced_audio","audio_one_shot","audio_sound_fx","named_filters","in_collection","not_in_collection","many_collections","in_collection_mini","favorite_mini"};
 static final Set<String> SAME=Set.of("folder_empty","folder_open","device_container","kind_plugin_preset","favorites_collection","favorite_mini","in_collection_mini","many_collections","project","me","music","modulator_note_driven","modulator_voice_stacking");
 static final class Brush{double y0,y1;java.util.List<Float> at=new ArrayList<>();java.util.List<Color> colors=new ArrayList<>();}static final Map<Integer,Brush> BRUSH=new HashMap<>();static int open;
 static double scale=1;static int saves;static boolean stock;static java.util.List<Color> used=new ArrayList<>();
 /** Bitwig's drawing commands, played on a normal picture. */
 static SYo canvas(Graphics2D g){
  Path2D[] path={new Path2D.Double()};double[] width={1};
  return (SYo)Proxy.newProxyInstance(Beta22Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,x)->{
   String name=m.getName();int k=x==null?0:x.length;boolean d=k>0&&x[0] instanceof Double;
   if(name.equals("equals"))return p==x[0];if(name.equals("hashCode"))return 1;
   if(k==1&&x[0] instanceof iok c){Color v=new Color(Math.min(1,c.FzB()),Math.min(1,c.IwV()),Math.min(1,c.UNj()),Math.min(1,c.hUR()));g.setColor(v);used.add(v);return null;}
   if(name.equals("Hnt")&&k==0)return scale;
   if(name.equals("Hnt")&&k==4&&m.getReturnType()==bev.class){open++;Brush brush=new Brush();brush.y0=(Double)x[1];brush.y1=(Double)x[3];
    return Proxy.newProxyInstance(Beta22Test.class.getClassLoader(),new Class<?>[]{bev.class},(q,mm,z)->{if(mm.getName().equals("iy_"))open--;else if(mm.getName().equals("toString"))return "brush";else if(mm.getName().equals("hashCode"))return System.identityHashCode(q);else if(mm.getName().equals("equals"))return q==z[0];else if(z!=null&&z.length==2){iok c=(iok)z[1];brush.at.add(((Double)z[0]).floatValue());brush.colors.add(new Color(Math.min(1,c.FzB()),Math.min(1,c.IwV()),Math.min(1,c.UNj()),Math.min(1,c.hUR())));}BRUSH.put(System.identityHashCode(q),brush);return null;});}
   if(k==1&&x[0] instanceof bev b){Brush q=BRUSH.get(System.identityHashCode(b));float[] at=new float[q.at.size()];for(int i=0;i<at.length;i++)at[i]=q.at.get(i);g.setPaint(new LinearGradientPaint(0f,(float)q.y0,0f,(float)q.y1,at,q.colors.toArray(new Color[0])));used.add(q.colors.get(1));return null;}
   if(name.equals("qoU"))saves++;if(name.equals("ucQ"))saves--;
   if(name.equals("nVd"))path[0]=new Path2D.Double();
   else if(name.equals("MRY")&&k==2&&d)path[0].moveTo((Double)x[0],(Double)x[1]);
   else if(name.equals("cfM")&&k==2&&d&&x[1] instanceof Double)path[0].lineTo((Double)x[0],(Double)x[1]);
   else if(name.equals("cfM")&&k==6&&d&&x[5] instanceof Double)path[0].curveTo((Double)x[0],(Double)x[1],(Double)x[2],(Double)x[3],(Double)x[4],(Double)x[5]);
   else if(name.equals("cfM")&&k==5&&d){double r=(Double)x[2],a=(Double)x[3],b=(Double)x[4];path[0].append(new Arc2D.Double((Double)x[0]-r,(Double)x[1]-r,2*r,2*r,-Math.toDegrees(a),-Math.toDegrees(b-a),Arc2D.OPEN),false);}
   else if(name.equals("cfM")&&k==6&&d){double r=2*(Double)x[4];path[0].append(new RoundRectangle2D.Double((Double)x[0],(Double)x[1],(Double)x[2],(Double)x[3],r,r),false);}
   else if(name.equals("E3"))path[0].closePath();
   else if(name.equals("IwV")&&k==1)width[0]=(Double)x[0];
   else if(name.equals("wGc")){check(path[0].getCurrentPoint()!=null,"something to fill");g.fill(path[0]);}
   else if(name.equals("hbP")){g.setStroke(new BasicStroke((float)width[0],BasicStroke.CAP_BUTT,BasicStroke.JOIN_ROUND));g.draw(path[0]);}
   Class<?> r=m.getReturnType();return r==double.class?(Object)1d:r==boolean.class?(Object)false:r==int.class?(Object)1:null;});}
 static double l(Color c){return GlassProbe.luminance(c.getRed(),c.getGreen(),c.getBlue());}
 static dqT icon(String name,int size,iok color)throws Exception{
  dqT w=(dqT)U.allocateInstance(dqT.class);set(w,dqU.class,"Hnt",name);set(w,dqU.class,"UNj",color);set(w,dqU.class,"TMF",1d);
  BrJ image=(BrJ)Proxy.newProxyInstance(Beta22Test.class.getClassLoader(),new Class<?>[]{BrJ.class},(p,m,x)->{if(m.getReturnType()==int.class)return size;if(x!=null&&x.length>=3){stock=true;}return null;});
  set(w,dqT.class,"E3",image);set(w,dve.class,"NC",(long)size);set(w,dve.class,"BNq",(long)size);
  for(Class<?> c=dve.class;c!=Object.class;c=c.getSuperclass())for(Field f:c.getDeclaredFields())if(!Modifier.isStatic(f.getModifiers())){if(f.getType()==double.class)U.putDouble(w,U.objectFieldOffset(f),1d);else if(f.getType()==float.class)U.putFloat(w,U.objectFieldOffset(f),1f);}
  return w;}
 static BufferedImage card(String address,int size,Color back)throws Exception{
  dol loader=(dol)U.allocateInstance(dol.class);set(loader,doo.class,"Hnt",address);
  dqW w=(dqW)U.allocateInstance(dqW.class);set(w,dqW.class,"wGc",Proxy.newProxyInstance(Beta22Test.class.getClassLoader(),new Class<?>[]{BrJ.class},(p,m,x)->{if(m.getReturnType()==int.class)return 256;if(x!=null&&x.length>=3)stock=true;return null;}));
  set(w,dve.class,"NC",(long)size);set(w,dve.class,"BNq",(long)size);set(w,dvW.class,"cfM",loader);
  for(Class<?> c=dve.class;c!=Object.class;c=c.getSuperclass())for(Field f:c.getDeclaredFields())if(!Modifier.isStatic(f.getModifiers())){if(f.getType()==double.class)U.putDouble(w,U.objectFieldOffset(f),1d);else if(f.getType()==float.class)U.putFloat(w,U.objectFieldOffset(f),1f);}
  BufferedImage b=picture(size,size,back);Graphics2D g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
  scale=1;stock=false;saves=0;used.clear();GlassProbe.paintControlForeground(w,canvas(g));check(saves==0&&open==0,"balanced picture");return b;}
 static BufferedImage picture(int w,int h,Color back){BufferedImage b=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);Graphics2D g=b.createGraphics();g.setColor(back);g.fillRect(0,0,w,h);return b;}
 static Color tone(){double k=.85;return new Color((int)(GlassState.effectiveRed()*k),(int)(GlassState.effectiveGreen()*k),(int)(GlassState.effectiveBlue()*k));}
 static BufferedImage one(String name,int size,double s,iok color,Color back)throws Exception{
  BufferedImage b=picture(size,size,back);Graphics2D g=b.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
  scale=s;stock=false;saves=0;used.clear();GlassProbe.paintControlForeground(icon("browser/"+name+".svg",size,color),canvas(g));check(saves==0&&open==0,"balanced "+name);return b;}
 static int changed(BufferedImage b,Color back){int c=0;for(int y=0;y<b.getHeight();y++)for(int x=0;x<b.getWidth();x++)if((b.getRGB(x,y)&0xFFFFFF)!=(back.getRGB()&0xFFFFFF))c++;return c;}
 public static void main(String[] a)throws Exception{
  Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(sun.misc.Unsafe)f.get(null);
  iok none=new iok(0f,0f,0f,0f);GlassState.toolbarAccent(12);File out=new File("/home/claude/lg/icons21");out.mkdirs();StringBuilder info=new StringBuilder();
  for(int mode=1;mode<=2;mode++){GlassState.browserIcons(mode);
   for(int p=1;p<=17;p++)for(int strength:new int[]{100,10}){GlassState.tintPalette(p);GlassState.tintIntensity(strength);Color back=tone();Set<Integer> seen=new HashSet<>();
    for(String s:NAMES)for(int size:new int[]{16,23,46}){
     BufferedImage b=one(s,size,1,none,back);check(!stock,"own icon "+s);int c=changed(b,back);check(c>size*size*.05&&c<size*size*(s.equals("unknown_file")?1.01:.95),"visible "+s+" "+size+" "+c);
     if(size==23&&!SAME.contains(s)){seen.add(Arrays.hashCode(b.getRGB(0,0,size,size,null,0,size)));
      if((s.startsWith("device_")&&!s.contains("preset")||s.startsWith("mod"))){Color tile=new Color(b.getRGB(3,11)),dark=used.get(used.size()-1);
       check(GlassProbe.contrast(l(tile),l(back))>=1.9,"tile stands out: "+s+" palette "+p+" "+strength+" "+tile+back+" "+GlassProbe.contrast(l(tile),l(back)));}}}
    check(seen.size()==NAMES.length-SAME.size(),"all different in palette "+p+" "+seen.size());
    if(strength==100&&(p==16||p==17||p==8||p==15||p==10||p==14)){info.append(p+" "+(int)GlassState.effectiveRed()+" "+(int)GlassState.effectiveGreen()+" "+(int)GlassState.effectiveBlue()+" "+GlassState.tintAccentRgb()+" "+GlassState.vivid()+"\n");
     for(String s:NAMES)for(int size:new int[]{23,115})javax.imageio.ImageIO.write(one(s,size,1,none,back),"png",new File(out,p+"-"+mode+"-"+s+"-"+size+".png"));}}}
  java.nio.file.Files.writeString(new File(out,"info.txt").toPath(),info);
  GlassState.browserIcons(1);
  // Bitwig's states: a color it asks for is used, transparency stays; other icons stay as they are
  BufferedImage mono=one("device_note",23,1,new iok(.2f,.9f,.3f,1f),Color.BLACK);check(!stock&&new Color(mono.getRGB(3,11)).getGreen()>200&&new Color(mono.getRGB(3,11)).getRed()<70,"asked color");
  one("device_audio",23,1,new iok(.5f,.5f,.5f,.4f),Color.BLACK);check(used.stream().allMatch(c->c.getAlpha()<=103),"inactive stays dim "+used);
  for(String s:new String[]{"vst3","clap","device_vst3","device_clap","package","overlay_preset","vst2"}){one(s,23,1,none,Color.BLACK);check(stock,"stock "+s);}
  BufferedImage closed=one("folder_closed",23,1,none,Color.BLACK);for(String s:new String[]{"folder_open","folder_empty"}){BufferedImage b=one(s,23,1,none,Color.BLACK);for(int y=0;y<23;y++)for(int x=0;x<23;x++)check(b.getRGB(x,y)==closed.getRGB(x,y),"same folder "+s);}
  for(String s:new String[]{"browser/file_type.svg","browser/file_type","/icons/browser/file_type.svg","icons\\browser\\file_type.svg","file_type"})check("file_type".equals(BrowserIcons.key(s)),"name "+s);
  for(String s:new String[]{null,"","transport_play.svg","webbrowser/file_type.svg","device/note-1.svg"})check(BrowserIcons.key(s)==null,"other name "+s);
  GlassState.browserIcons(2);for(int p=1;p<=17;p++)for(int strength:new int[]{100,10}){GlassState.tintPalette(p);GlassState.tintIntensity(strength);Color back=tone(),c=new Color(one("folder_closed",115,1,none,back).getRGB(57,87));
   check(Math.max(c.getRed(),Math.max(c.getGreen(),c.getBlue()))-Math.min(c.getRed(),Math.min(c.getGreen(),c.getBlue()))<=40,"folder is neutral in palette "+p+" "+c);check(GlassProbe.contrast(l(c),l(back))>=2.6,"folder visible in palette "+p+" "+c+back);}
  // the pop-up browser shows them at 32 pixels: the edge of a tile must be sharp there as well
  GlassState.tintPalette(16);for(int size:new int[]{23,32,46,48}){Color back=Color.BLACK;BufferedImage b=card("file:/x/library/instruments.webp",size,back);int first=0;while((b.getRGB(first,size/2)&0xFFFFFF)==0)first++;
   check(b.getRGB(first,size/2)==b.getRGB(first+1,size/2),"sharp edge at "+size);int last=size-1;while((b.getRGB(last,size/2)&0xFFFFFF)==0)last--;check(last==size-1-first&&b.getRGB(last,size/2)==b.getRGB(last-1,size/2),"sharp right edge at "+size);}
  // pictures of the collections
  String at="file:/C:/Program%20Files/Bitwig%20Studio/6.1/resources/images/library/";String[] pics={"everything","favorites","collection","collection-white","collection-green","collection-blue","collection-red","smart-collection-white","smart-collection-green","smart-collection-orange","audio_fx","bass","bitwig_devices","drums","instruments","keys","my_library","note_fx","other_instruments","plugins","synths","winds_strings","drum_hit","utilities","bitwig_presets","plugin_presets","devices","presets","modulators","modules","samples","loops","one_shots","sound_fx","multisamples","wavetables","impulses","curves","clips","audio_clips","note_clips","templates","file_browser","content_location","music_location","music"};
  for(int mode=1;mode<=2;mode++){GlassState.browserIcons(mode);for(int p:new int[]{16,17,8,15,10}){GlassState.tintPalette(p);GlassState.tintIntensity(100);for(String s:pics)for(int size:new int[]{23,32,115}){
   BufferedImage b=card(at+s+".webp",size,tone());check(!stock,"own picture "+s);if(s.equals("collection-white")||s.equals("smart-collection-white")){Color c=new Color(b.getRGB(size*3/23,size/2));check(c.getRed()>235&&c.getGreen()>235&&c.getBlue()>235,"white stays white "+c);}
   if(s.equals("collection-green")){Color c=new Color(b.getRGB(size*3/23,size/2));check(c.getGreen()>230&&c.getRed()<170&&c.getBlue()<140,"collection keeps its color "+c);}
   javax.imageio.ImageIO.write(b,"png",new File(out,p+"-"+mode+"-"+s+"-"+size+".png"));}}}
  for(String s:new String[]{"pack-resources:/library/collection-green.webp",at+"something_new.webp","https://example.com/cover.png",""}){card(s,23,Color.BLACK);check(stock,"other picture stays "+s);}
  GlassState.browserIcons(0);card(at+"favorites.webp",23,Color.BLACK);check(stock,"picture: Bitwig's own");GlassState.browserIcons(1);
  GlassState.browserIcons(0);one("device_audio",23,1,none,Color.BLACK);check(stock,"Bitwig's own");
  GlassState.browserIcons(9);check(GlassState.browserIcons()==1,"unknown value");
  System.out.println("Beta 2.1 checks passed: "+n);
 }
}
