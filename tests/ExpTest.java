import dev.dreirox.glass.*;
import java.util.*;
public class ExpTest {
 static int n; static void check(boolean ok,String s){if(!ok)throw new AssertionError("Experimental "+s);n++;}
 static final String D="com.bitwig.flt.widget.core.device.";
 // Real chains from the user's log.
 static final String[] BODY={"dVS","dng",D+"cHc","aPV","dVS","dmM","dmM","dWW","dVD","dng","dVD",D+"S1I","dVD","dmM",D+"VqW",D+"Ozp","dVD","aYi"};
 static String[] in(String... first){List<String> l=new ArrayList<>(List.of(first));l.addAll(List.of(BODY));return l.toArray(new String[0]);}
 public static void main(String[] a){
  check(GlassState.surfaces(),"engine on by default");
  Object[][] want={
   {"PANEL","Grey 3",129L,49L,"",in("aOZ")},{"PANEL","Grey 4",129L,49L,"",in("aOZ","aNY","aOZ")},{"PANEL","Grey 5",65L,61L,"",in("aOZ","aOZ","aOZ")},
   {"DISPLAY","Display Background",121L,101L,"",in("aOH","aOZ")},{"DISPLAY","Grey 0",169L,213L,"",in("dmM","dSl",D+"fH1","dmP","awS","dmM","aOZ")},
   {"DISPLAY","The Grid (background)",257L,141L,"",in(D+"Zwl","dmM","aOZ")},
   {"FIELD","Display Background",57L,21L,"",in("dMN","aov","aOZ","aNY","aOZ")},{"FIELD","Display Background",57L,17L,"",in("dMY","aoz","aOZ","aNY","aOZ")},
   {"LINE","Grey 0",2L,213L,"",in("dVJ","dVD")},{"SHELL","Grey 5",400L,213L,"shell",new String[]{"dmM",D+"VqW",D+"Ozp","aYi"}},
   {"HEADER","Device Header",24L,213L,"header",new String[]{"dmM","dVD","dmM",D+"VqW",D+"Ozp","aYi"}},{"FRAME","Grey 2",1800L,240L,"",new String[]{"dmM","dSl",D+"Ozp","aYi"}},
   {"RAISED","Grey 6",167L,27L,"",in(D+"KdV","dVP","dVD")},
   {"PANEL","A role no rule has ever heard of",200L,90L,"",in("xyz","abc")}};
  for(Object[] w:want){Surfaces.Kind k=Surfaces.classify((String)w[1],(Long)w[2],(Long)w[3],(String)w[4],(String[])w[5]);check(k!=null&&k.name().equals(w[0]),w[1]+" "+((String[])w[5])[0]+" is "+k+", expected "+w[0]);}
  check(Surfaces.classify("Grey 3",300,200,"","dmM",D+"hPR","aYi")==null,"exception");
  for(Surfaces.Kind k:Surfaces.Kind.values())for(int p=0;p<100;p+=5)for(int h=0;h<=100;h+=20){double o=Surfaces.opacity(p,h,k);check(o>=0&&o<100,"never solid: "+k+" "+p+" "+h+" "+o);}
  double panel=Surfaces.opacity(23,60,Surfaces.Kind.PANEL);
  check(panel==23&&Surfaces.opacity(23,60,Surfaces.Kind.DISPLAY)>panel&&Surfaces.opacity(23,60,Surfaces.Kind.SHELL)<panel&&Surfaces.opacity(90,60,Surfaces.Kind.LINE)<=36,"order");
  Beta5Test.RecordingPreferences small=new Beta5Test.RecordingPreferences(),full=new Beta5Test.RecordingPreferences();
  GlassState.allSettings(false);new GlassPrefs().declare(small);GlassState.allSettings(true);new GlassPrefs().declare(full);GlassState.allSettings(false);
  check(small.controls.size()==18&&full.controls.containsKey("glass_exp_surfaces")&&full.controls.containsKey("glass_exp_fast_timeline")&&small.pages.size()==1,"short page "+small.controls.size());
  check(full.controls.size()==118&&full.controls.keySet().containsAll(small.controls.keySet()),"full page "+full.controls.size());
  GlassState.surfaces(false);check(!Surfaces.active(),"can be switched off");GlassState.surfaces(true);
  System.out.println("Experimental checks passed: "+n);
 }
}
