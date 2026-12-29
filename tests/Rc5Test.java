import dev.dreirox.glass.GlassState;
public class Rc5Test {
 static int n;
 static void check(boolean ok){if(!ok)throw new AssertionError("RC5 case "+n); n++;}
 public static void main(String[] args)throws Exception{
  for(int[] rgb:new int[][]{{18,22,28},{23,27,33},{29,34,41},{35,41,48},{43,50,58},{52,59,68},{62,70,80},{38,38,38},{64,69,82},{58,63,73}}){
   int r=rgb[0],g=rgb[1],b=rgb[2];
   check(GlassProbe.idleToolbarBackground(r,g,b,1));
   check(GlassProbe.neutralTransport(r,g,b,1));
   if(g!=69&&g!=63)check(GlassProbe.neutralLauncherColor(new Ieo(r/255f,g/255f,b/255f,1f)));
  }
  for(int[] rgb:new int[][]{{255,0,0},{99,157,218},{0,255,90},{235,134,20},{25,44,84},{52,59,80},{187,187,187}}){
   int r=rgb[0],g=rgb[1],b=rgb[2];
   check(!GlassProbe.idleToolbarBackground(r,g,b,1));
   check(!GlassProbe.neutralTransport(r,g,b,1));
   check(!GlassProbe.neutralLauncherColor(new Ieo(r/255f,g/255f,b/255f,1f)));
  }
  check(!GlassProbe.neutralTransport(64,69,82,.2f));
  check(!GlassProbe.neutralLauncherColor(new Ieo(18/255f,22/255f,28/255f,.5f)));
  check(!GlassState.discoveredPolish()&&!GlassState.opacityScan()&&!GlassState.widgetInspector());
  for(String name:"chromeTransport iconOnlyTopbar pillControls arrangerEnabled toolbarMeters trackVolume trackPan mixerMeters deviceMeters inspectorFaders deviceEnabled editorEnabled rulerEnabled".split(" "))
   check((boolean)GlassState.class.getMethod(name).invoke(null));
  check(GlassState.transportButtons()==(args.length==0));
  check(GlassState.arrangerMeters()==(args.length==0));
  if(args.length==0){GlassState.transportButtons(false); GlassState.arrangerMeters(false);}
  System.out.println(n+" RC5 checks passed");
 }
}
