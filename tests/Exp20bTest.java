import dev.dreirox.glass.*;
import java.lang.reflect.*;
public class Exp20bTest{
 static int n;static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental 20 "+s);n++;}
 public static void main(String[] a)throws Exception{
  check(GlassState.tintPalette()==4&&GlassState.effectiveTint()==0&&GlassState.tintNames()[GlassState.tintChoice()].equals("Theme background"),"new users: untinted as before");
  Method m=GlassState.class.getDeclaredMethod("fromSavedTint",int.class,int.class,int.class,int.class);m.setAccessible(true);
  int[][] c={{0,9,9,9,4},{1,9,9,9,5},{2,40,40,42,5},{2,54,12,20,16},{2,20,45,25,17},{2,24,38,56,1},{2,54,29,39,10}};
  for(int[] x:c){int got=(Integer)m.invoke(null,x[0],x[1],x[2],x[3]);check(got==x[4],"saved tint "+java.util.Arrays.toString(x)+" -> "+got);}
  for(int r=0;r<=255;r+=15)for(int g=0;g<=255;g+=15)for(int b=0;b<=255;b+=15){int got=(Integer)m.invoke(null,2,r,g,b);check(got>=1&&got<=18&&got!=14&&got!=4,"valid "+got);}
  String[] names=GlassState.tintNames();String[] sorted=names.clone();java.util.Arrays.sort(sorted,String.CASE_INSENSITIVE_ORDER);check(java.util.Arrays.equals(names,sorted)&&names.length==18,"sorted");java.util.Set<Integer> all=new java.util.HashSet<>();for(int i=0;i<18;i++){GlassState.tintChoice(i);check(GlassState.tintChoice()==i&&all.add(GlassState.tintPalette()),"choice "+i);}GlassState.tintPalette(18);check(names[GlassState.tintChoice()].equals("Silver Ember")&&GlassState.silver(),"silver");GlassState.tintPalette(10);check(names[GlassState.tintChoice()].equals("Black Cherry"),"cherry");
  GlassState.tintChoice(-3);check(GlassState.tintChoice()==0,"low");GlassState.tintChoice(99);check(GlassState.tintChoice()==17,"high");
  for(int mode=1;mode<=2;mode++){GlassState.browserIcons(mode);Class<?> k=Class.forName("BrowserIcons");Method p=k.getDeclaredMethod("picture",String.class),q=k.getDeclaredMethod("icon",String.class);p.setAccessible(true);q.setAccessible(true);
   check(p.invoke(null,"sliced_audio")!=null&&q.invoke(null,"browser/sliced_audio.svg")!=null&&p.invoke(null,"something_new")==null,"sliced audio");}
  System.out.println("Experimental 20 checks passed: "+n);
 }}
