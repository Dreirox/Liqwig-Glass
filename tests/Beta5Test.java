import dev.dreirox.glass.GlassState;
import dev.dreirox.glass.GlassPrefs;
import bml.preferences.*;
import java.util.*;
import java.util.function.*;
import java.nio.file.*;

public final class Beta5Test {
 static int n;
 static void check(boolean b){n++;if(!b)throw new AssertionError("Beta5 case "+n);}
 static void eq(double a,double b){check(a==b);}
 static final String DEV="com.bitwig.flt.widget.core.device.";
 static final String MAIN="mods", ADV="bitwig_liquid_glass_advanced";
 // Verify against the actual API interfaces, using a local recording implementation.
 static final class RecordingPreferences implements Preferences {
  final Map<String,Page> pages=new LinkedHashMap<>();
  final Map<String,Section> sections=new LinkedHashMap<>();
  final Map<String,Control> controls=new LinkedHashMap<>();
  public Page page(String id,String label){check(!pages.containsKey(id));Page p=Page.of(id);pages.put(id,p);return p;}
  public Section section(Page p,String id,String label){check(pages.containsKey(p.id()));Section s=Section.of(p.id()+"/"+id);check(sections.put(s.id(),s)==null);return s;}
  final class Control implements Checkbox,Choice,NumberField {
   final String id,label;final String[] options;final double min,max;
   Section section;BooleanSupplier bg;Consumer<Boolean> bs;IntSupplier ig;IntConsumer is;DoubleSupplier dg;DoubleConsumer ds;
   Control(String id,String label,String[] options,double min,double max){this.id=id;this.label=label;this.options=options;this.min=min;this.max=max;check(controls.put(id,this)==null);}
   public Control in(Section s){check(sections.containsKey(s.id()));section=s;return this;}
   public Control value(BooleanSupplier g,Consumer<Boolean> s){bg=g;bs=s;return this;}
   public Control value(IntSupplier g,IntConsumer s){ig=g;is=s;return this;}
   public Control value(DoubleSupplier g,DoubleConsumer s){dg=g;ds=s;return this;}
   public Control wholeNumbers(){return this;}
   public Control decibels(){return this;}
  }
  public Checkbox checkbox(String id,String label){return new Control(id,label,null,0,1);}
  public Choice choice(String id,String label,String... options){return new Control(id,label,options,0,options.length-1);}
  public Choice dropdown(String id,String label,String... options){return choice(id,label,options);}
  public NumberField number(String id,String label,double min,double max){return new Control(id,label,null,min,max);}
  public NumberField slider(String id,String label,double min,double max){return number(id,label,min,max);}
 }
 static final String[] opacityIds={"glass_opacity","glass_inspector_opacity","glass_device_opacity","glass_arranger_opacity","glass_mixer_opacity","glass_editor_opacity_v42","glass_chrome_opacity_v49","glass_chrome_display_opacity_v50","glass_dialog_opacity_v93"};
 static final double[] manual={41,33,23,37,29,39,45,57,71};
 static final double[][] profiles={{30,25,20,28,30,25,33,38,45},{43,35,30,38,40,35,45,55,65},{72,65,62,70,65,65,70,78,85}};
 static void verifyOpacity(double[] expected){
  for(int i=1;i<=7;i++)eq(GlassState.panelOpacity(i),expected[i-1]);
  eq(GlassState.opacity(),expected[0]);eq(GlassState.inspectorOpacity(),expected[1]);eq(GlassState.deviceOpacity(),expected[2]);
  eq(GlassState.arrangerOpacity(),expected[3]);eq(GlassState.mixerOpacity(),expected[4]);eq(GlassState.editorOpacity(),expected[5]);
  eq(GlassState.chromeOpacity(),expected[6]);eq(GlassState.chromeDisplayOpacity(),expected[7]);eq(GlassState.dialogOpacity(),expected[8]);
 }
 public static void main(String[] args)throws Exception{
  RecordingPreferences p=new RecordingPreferences();new GlassPrefs().declare(p);
  check(p.pages.size()==2);check(p.controls.size()==118);
  int main=0,adv=0;
  for(var c:p.controls.values()){
   check(c.section!=null);
   if(c.bg!=null){check(c.bs!=null);c.bg.getAsBoolean();}
   else if(c.ig!=null){check(c.is!=null);int selected=c.ig.getAsInt();check(selected>=0&&selected<c.options.length);}
   else{check(c.dg!=null&&c.ds!=null);double v=c.dg.getAsDouble();check(v>=c.min&&v<=c.max);}
   if(c.section.page().id().equals(MAIN))main++;else if(c.section.page().id().equals(ADV))adv++;else throw new AssertionError(c.id);
  }
  check(main<41&&main>=15);check(adv>70);
  for(String id:opacityIds)check(p.controls.get(id).section.page().id().equals(ADV));
  for(String id:new String[]{"glass_arranger_enabled","glass_browser_enabled","glass_device_enabled","glass_editor_enabled_v42","glass_inspector_enabled","glass_mixer_enabled","glass_dialog_v93"})check(p.controls.get(id).section.page().id().equals(MAIN));
  for(String id:new String[]{"glass_material_v2","glass_tint","glass_red","glass_green","glass_blue"})check(!p.controls.containsKey(id));
  check(p.controls.get("glass_arranger_outline_beta5").section.page().id().equals(ADV));
  check(java.util.Arrays.equals(p.controls.get("glass_backdrop").options,new String[]{"Clear / no blur","Acrylic","Hyperglass","Mica","Mica Alt","Glass"}));
  check(p.controls.get("glass_backdrop").label.equals("Windows backdrop"));check(p.controls.get("glass_look_contrast_rc12").label.equals("Contrast"));
  for(String option:p.controls.get("glass_backdrop").options)check(!option.contains("restart"));
  check(p.controls.get("glass_backdrop").options[0].contains("no blur"));
  check(Math.abs(GlassProbe.selectedTrackAlpha(.35f)-.5775f)<.00001);
  check(GlassProbe.selectedTrackAlpha(0f)==.35f&&GlassProbe.selectedTrackAlpha(1f)==1f);
  String[] armGroup="dWx dVp dVD dVD dmM btx dWI dVD dng btK aXY".split(" ");
  check(GlassProbe.arrangerStripGroupPath(75,17,armGroup));
  check(!GlassProbe.arrangerStripGroupPath(75,33,armGroup));
  check(!GlassProbe.arrangerStripGroupPath(75,17,"dWx","dVp","dVD","dVD","dmM","btx","aXN"));
  check(!GlassProbe.arrangerStripGroupPath(75,17,"dWx","bDF","aXY"));

  check(p.controls.get("glass_scan_v89").section.page().id().equals(ADV));
  check(!p.controls.containsKey("glass_control_theme_beta1_dev9"));check(p.controls.containsKey("glass_notification_tone_beta8"));check(p.controls.get("glass_notification_tone_beta8").options.length==3);
  for(String id:new String[]{"glass_toolbar_accent_beta2","glass_toolbar_red_beta2","glass_toolbar_green_beta2","glass_toolbar_blue_beta2","glass_integrated_theme_beta1_dev11","glass_divider_brightness_beta1_dev11"})check(p.controls.containsKey(id));
  check(p.controls.get("glass_toolbar_accent_beta2").options.length==13);
  check(p.controls.get("glass_inspector_chain_rows_beta4").section.page().id().equals(ADV));
  var profile=p.controls.get("glass_opacity_profile_beta4");var palette=p.controls.get("glass_tint_palette_beta4");
  if(args.length==0){
   check(profile.ig.getAsInt()==0&&palette.ig.getAsInt()==GlassState.tintIndex(4)&&palette.options.length==18&&GlassState.inspectorChainRows());
   verifyOpacity(new double[]{30,25,20,28,30,25,33,38,45});
   // Simulate real preference setter callbacks from the main page.
   for(int i=0;i<opacityIds.length;i++)p.controls.get(opacityIds[i]).ds.accept(manual[i]);
   verifyOpacity(manual);
   for(int i=1;i<=3;i++){
    profile.is.accept(i);verifyOpacity(profiles[i-1]);
    for(int j=0;j<opacityIds.length;j++)eq(p.controls.get(opacityIds[j]).dg.getAsDouble(),manual[j]);
   }
   // While on a preset, editing a custom slider changes only that saved custom value.
   var field=p.controls.get("glass_device_opacity");field.ds.accept(19);
   eq(field.dg.getAsDouble(),19);eq(GlassState.deviceOpacity(),62);
   field.ds.accept(manual[2]);profile.is.accept(-5);verifyOpacity(manual);
   profile.is.accept(9);check(profile.ig.getAsInt()==3);verifyOpacity(profiles[2]);
   GlassState.tint(2);GlassState.red(101);GlassState.green(24);GlassState.blue(122);
   GlassState.toolbarAccent(1);GlassState.hierarchyStrength(57);
   GlassState.tintIntensity(0); // original palette values
  for(int i=1;i<=3;i++){
    palette.is.accept(GlassState.tintIndex(i));check(palette.ig.getAsInt()==GlassState.tintIndex(i)&&GlassState.tintPalette()==i);check(GlassState.effectiveTint()==2);
    eq(GlassState.red(),101);eq(GlassState.green(),24);eq(GlassState.blue(),122);
    double[][] expected={{24,38,56},{53,39,31},{48,34,61}};
    eq(GlassState.effectiveRed(),expected[i-1][0]);eq(GlassState.effectiveGreen(),expected[i-1][1]);eq(GlassState.effectiveBlue(),expected[i-1][2]);
   }
   GlassState.tintPalette(0);eq(GlassState.effectiveRed(),101);eq(GlassState.effectiveGreen(),24);eq(GlassState.effectiveBlue(),122);
   GlassState.tint(0);check(GlassState.effectiveTint()==0);GlassState.tint(2);
   palette.is.accept(GlassState.tintIndex(4));check(GlassState.effectiveTint()==0);
   GlassState.tintPalette(99);check(palette.ig.getAsInt()==GlassState.tintIndex(5)&&GlassState.effectiveTint()==1);
   palette.is.accept(GlassState.tintIndex(3));
   eq(GlassState.arrangerOutline(),18);
   p.controls.get("glass_arranger_outline_beta5").ds.accept(24);
   p.controls.get("glass_backdrop").is.accept(2);
   check(GlassState.backdrop()==2);
   p.controls.get("glass_inspector_chain_rows_beta4").bs.accept(false);
   check(!GlassState.inspectorChainRows());
  }
  check(profile.ig.getAsInt()==3);verifyOpacity(profiles[2]);
  eq(GlassState.arrangerOutline(),24);check(GlassState.backdrop()==2);
  for(int i=0;i<opacityIds.length;i++)eq(p.controls.get(opacityIds[i]).dg.getAsDouble(),manual[i]);
  check(palette.ig.getAsInt()==GlassState.tintIndex(3));check(GlassState.tint()==2);
  eq(GlassState.effectiveRed(),48);eq(GlassState.effectiveGreen(),34);eq(GlassState.effectiveBlue(),61);
  eq(GlassState.toolbarAccent(),1);eq(GlassState.hierarchyStrength(),57);check(!GlassState.inspectorChainRows());
  if(args.length>0){
   profile.is.accept(0);verifyOpacity(manual);
   GlassState.tintPalette(0);eq(GlassState.effectiveRed(),101);eq(GlassState.effectiveGreen(),24);eq(GlassState.effectiveBlue(),122);
  }
  System.out.println(n+" preference checks passed");
 }
}
