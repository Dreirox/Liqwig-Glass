import com.bitwig.graphics.SYo;
import com.bitwig.base.geom.hgq;
import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.util.*;
import java.nio.file.*;
public class Beta202Test {
 static int n;static void check(boolean ok,String s){if(!ok)throw new AssertionError("Beta 2.0.2 "+s);n++;}
 static double lum(int c){return GlassProbe.luminance((c>>>16)&255,(c>>>8)&255,c&255);}
 static int tint(){return ((int)GlassState.effectiveRed()<<16)|((int)GlassState.effectiveGreen()<<8)|(int)GlassState.effectiveBlue();}
 static String hex(int c){return String.format("#%06X",c&0xFFFFFF);}

 static sun.misc.Unsafe U;
 static void set(Object o,Class<?> c,String name,Object v)throws Exception{Field f=c.getDeclaredField(name);long at=U.objectFieldOffset(f);if(v instanceof Long l)U.putLong(o,at,l);else U.putObject(o,at,v);}
 static dve widget(String c,dve parent,long w,long h)throws Exception{dve d=(dve)U.allocateInstance(Class.forName(c));set(d,dve.class,"NC",w);set(d,dve.class,"BNq",h);if(parent!=null)set(d,dvW.class,"cfM",parent);return d;}
 static List<String> calls=new ArrayList<>();static iok last;
 static SYo canvas(){return (SYo)Proxy.newProxyInstance(Beta202Test.class.getClassLoader(),new Class<?>[]{SYo.class},(p,m,x)->{if(m.getName().equals("equals"))return p==x[0];
  if(x!=null&&x.length==1&&x[0] instanceof iok c){last=c;calls.add("color");}else if(x!=null&&x.length==1&&x[0] instanceof Enum<?> e)calls.add(String.valueOf(e.name()));else if(x!=null&&x.length>=5)calls.add("shape"+x.length);
  Class<?> r=m.getReturnType();return r==double.class?(Object)1d:r==boolean.class?(Object)false:r==int.class?(Object)1:null;});}
 static String show(iok c){return Math.round(c.FzB()*255)+","+Math.round(c.IwV()*255)+","+Math.round(c.UNj()*255)+"@"+Math.round(c.hUR()*100);}
 static iok frame(String role,int grey,dve w)throws Exception{
  eeY t=eeY.cfM(role,new iok(grey/255f,grey/255f,grey/255f,1f));calls.clear();last=null;SYo g=canvas();
  iok c=GlassProbe.frameLineColor(t,w);g.Hnt(c);calls.clear();last=null;
  GlassProbe.pillLineBorder(g,0,0,w.Sxo(),w.yiX(),3,EnumSet.noneOf(hgq.class),2);
  return last==null?c:last;}
 static void frames(boolean patched)throws Exception{
  Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(sun.misc.Unsafe)f.get(null);
  dve split=widget("aCU",null,1900,900),panel=widget("dnF",split,1700,900),inspector=widget("aYf",split,160,900),box=widget("dnF",inspector,160,97);
  dve dialog=widget("dnF",null,900,600);
  GlassState.toolbarAccent(12);
  for(int profile=1;profile<=3;profile++){GlassState.opacityProfile(profile);
   for(int p=1;p<=17;p++){GlassState.tintPalette(p);GlassState.tintIntensity(100);
    iok plain=frame("Grey 5",73,panel);check(calls.contains("SOURCE")&&calls.indexOf("SOURCE")<calls.indexOf("color")&&plain.hUR()<.98f,"panel frame is glass "+p+" "+show(plain)+calls);
    iok focus=frame("Panel Stroke (focused)",104,panel);check(focus.hUR()<.99f&&focus.hUR()>plain.hUR()&&focus.FzB()+focus.IwV()+focus.UNj()>plain.FzB()+plain.IwV()+plain.UNj(),"focus still visible "+p+" "+show(focus));
    iok in=frame("Grey 5",73,box);check(calls.contains("SOURCE")&&in.hUR()<.98f,"inspector frame is glass "+p+" "+show(in));
    if(p>=16)for(iok c:new iok[]{plain,focus,in})check(p==16?c.FzB()>1.4*c.IwV():c.IwV()>1.4*c.FzB(),"frame in the tint "+show(c));
    iok d=frame("Grey 5",73,dialog);check(d.hUR()>.99f&&!calls.contains("SOURCE"),"dialog frame stays solid "+show(d));
    iok other=frame("Button stroke",20,panel);check(show(other).equals("20,20,20@100")&&!calls.contains("SOURCE"),"other lines untouched "+show(other));
    if(profile==3&&(p==2||p>=15))System.out.println("palette "+p+": panel "+show(plain)+" focus "+show(focus)+" inspector "+show(in)+" dialog "+show(d));}}
  // through Bitwig's own frame class
  GlassState.tintPalette(16);
  eeY t=eeY.cfM("Panel Stroke (focused)",new iok(104/255f,104/255f,104/255f,1f));
  dyL shape=dyS.cfM(4,t,2);
  calls.clear();shape.MRY(canvas(),panel,0,0,1700,900,EnumSet.noneOf(hgq.class));
  System.out.println("Bitwig's frame class: "+calls+" "+show(last));
  if(patched)check(calls.contains("SOURCE")&&last.hUR()<.99f,"patched frame class");
  // corners
  calls.clear();GlassProbe.paintFrameCorners(shape,canvas(),panel,0,0,1700,900,EnumSet.noneOf(hgq.class));
  check(calls.contains("SOURCE")&&last!=null&&show(last).equals(show(frame("Grey 5",73,panel))),"corners match the frame "+calls);
  calls.clear();last=null;GlassProbe.paintFrameCorners(dyS.cfM(2.5,t,1),canvas(),panel,0,0,1700,900,EnumSet.noneOf(hgq.class));check(!calls.contains("SOURCE"),"other shapes keep their corners");
  GlassState.opacityProfile(0);GlassState.surfaces(false);iok off=frame("Grey 5",73,panel);check(show(off).equals("73,73,73@100"),"off = Bitwig's own "+show(off));GlassState.surfaces(true);
 }
 public static void main(String[] a)throws Exception{
  GlassState.glassStyle(0);
  frames(a.length>0);
  GlassState.toolbarAccent(12);
  StringBuilder rows=new StringBuilder();
  for(int p=1;p<=17;p++){GlassState.tintPalette(p);check(GlassState.tintPalette()==p,"selectable "+p);
   if(p==4||p==5)continue;
   for(int i:new int[]{0,50,100}){GlassState.tintIntensity(i);int c=tint(),r=(c>>>16)&255,g=(c>>>8)&255,b=c&255,acc=GlassState.tintAccentRgb();
    rows.append(p+" "+i+" "+hex(c)+" "+hex(GlassPalette.toneRgb(0x262626,r,g,b))+" "+hex(GlassPalette.vividFaceRgb(0x4A4A4A,r,g,b))+" "+hex(GlassPalette.shellTintRgb(0x3A3A3A,r,g,b))+" "+hex(acc)+"\n");
    if(p>=16){
     check(GlassState.effectiveTint()==2&&!GlassState.classic()&&!GlassState.aero()&&!GlassState.squarer(),"plain tint");
     check(GlassState.vivid()==(i>=25),"vivid");
     check(p==16?r>2*g&&r>2*b:g>1.4*r&&g>1.4*b,"hue "+hex(c));
     check(GlassProbe.contrast(1,lum(c))>=4.5,"white text "+hex(c));
     check(GlassProbe.contrast(lum(acc),lum(c))>=3,"accent stands out "+hex(acc)+" on "+hex(c)+" "+GlassProbe.contrast(lum(acc),lum(c)));
     for(int v=0;v<=175;v+=5){int f=GlassPalette.vividFaceRgb(v*0x10101,r,g,b),t=GlassPalette.toneRgb(Math.min(v,115)*0x10101,r,g,b);
      check(GlassProbe.contrast(1,lum(f))>=4.5&&GlassProbe.contrast(1,lum(t))>=4.5,"text on button "+hex(f));
      if(i==100)check(!GlassProbe.toneable((t>>>16)&255,(t>>>8)&255,t&255),"not tinted twice "+hex(t));}
     for(int v=0;v<=63;v+=7)check(GlassProbe.contrast(1,lum(GlassPalette.shellTintRgb(v*0x10101,r,g,b)))>=4.5,"menu text");
     for(int mode=1;mode<=2;mode++){GlassState.meterColors(mode);check(GlassState.meterTopRgb()>=0,"meter");}
    }}
   GlassState.tintIntensity(100);}
  GlassState.tintPalette(15);check(tint()==0x3E3E3E&&GlassState.classic(),"Classic unchanged");
  GlassState.tintPalette(14);check(tint()==0x247AAA&&GlassState.aero(),"Frutiger Aero unchanged");
  GlassState.tintPalette(19);check(GlassState.tintPalette()==5,"unknown value is neutral");
  // the saved number survives a restart
  GlassState.tintPalette(17);Path f=null;try(var w=Files.walk(Path.of(System.getenv("LOCALAPPDATA")))){f=w.filter(x->x.getFileName().toString().equals("dreirox-liquid-glass-tint-palette-beta4.txt")).findFirst().orElse(null);}
  check(f!=null&&Files.readString(f).trim().equals("17"),"saved "+f);
  Files.writeString(Path.of("/home/claude/lg/swatch202.txt"),rows.toString());
  System.out.println("Beta 2.0.2 checks passed: "+n);
 }
}
