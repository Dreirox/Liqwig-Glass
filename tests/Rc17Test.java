import dev.dreirox.glass.*;
import java.lang.classfile.*;
import java.lang.constant.*;
import java.lang.reflect.*;
/** A button whose face uses one of the theme's text colors, with the mod's hook on every color lookup. */
public class Rc17Test {
 static int n,lookups;
 static void check(boolean ok){if(!ok)throw new AssertionError("RC17 case "+n); n++;}
 static class Color extends eeY {
  final String name;final iok value;
  Color(String name,iok value){this.name=name;this.value=value;}
  @Override public String uva(){return name;}
  @Override public iok cfM(dve widget){if(++lookups>200)throw new StackOverflowError("endless color lookup");return GlassProbe.themeBrowserSelection(value,this,widget);}
 }
 static class Style extends eeM {
  eeY face;
  @Override public eeY iHb(){return face;}
 }
 static Object unsafe(Class<?> c)throws Exception{Field f=Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");f.setAccessible(true);return ((sun.misc.Unsafe)f.get(null)).allocateInstance(c);}
 public static Style style;
 static dve button()throws Exception{
  ClassDesc self=ClassDesc.of("Rc17Button"),styleType=ClassDesc.of("Rc17Test$Style"),result=ClassDesc.of("eeM");
  byte[] bytes=ClassFile.of().build(self,b->b.withSuperclass(ClassDesc.of("dzg")).withFlags(ClassFile.ACC_PUBLIC)
   .withMethodBody("pYg",MethodTypeDesc.of(result),ClassFile.ACC_PUBLIC,c->c.getstatic(ClassDesc.of("Rc17Test"),"style",styleType).areturn()));
  return (dve)unsafe(java.lang.invoke.MethodHandles.lookup().defineClass(bytes));
 }
 static iok read(eeY color,dve widget){lookups=0;return color.cfM(widget);}
 public static void main(String[] args)throws Exception{
  style=(Style)unsafe(Style.class);dve button=button();
  iok white=new iok(1f,1f,1f,1f),black=new iok(.05f,.05f,.05f,1f),red=new iok(.9f,.1f,.1f,1f);
  check(GlassState.integratedTheme());
  String[] roles={"Dark Text","Light Text","Medium Light Text"};
  for(String role:roles)for(iok value:new iok[]{white,black,red}){
   Color face=new Color(role,value);style.face=face;
   check(read(face,button)==value);          // painting the face itself: never recolored
   for(String text:roles){
    Color label=new Color(text,white);
    iok shown=read(label,button);check(shown!=null&&lookups<10);
    if(value==white)check(GlassProbe.contrast(l(shown),l(value))>=2); // still repairs unreadable text
   }
  }
  // Two text roles referring to each other through nested buttons, and an ordinary accent face.
  style.face=new Color("Accent",white);check(l(read(new Color("Light Text",white),button))<.1);
  style.face=new Color("Accent",red);check(read(new Color("Light Text",white),button)==white);
  // A face derived from another text color looks that one up for the same button.
  Color base=new Color("Dark Text",black);
  style.face=new Color("Light Text",white){@Override public iok cfM(dve w){base.cfM(w);return super.cfM(w);}};
  check(read(style.face,button)==white);check(read(new Color("Medium Light Text",white),button)!=null&&lookups<20);
  // The guard is released again: a normal repair still works afterwards.
  style.face=new Color("Accent",white);check(l(read(new Color("Light Text",white),button))<.1);
  System.out.println("RC17 checks passed: "+n);
 }
 static double l(iok c){int v=c.qoU();return GlassProbe.luminance((v>>>16)&255,(v>>>8)&255,v&255);}
}
