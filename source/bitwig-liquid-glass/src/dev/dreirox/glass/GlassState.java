package dev.dreirox.glass;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public final class GlassState {
    private GlassState() {}
    private static final Path ROOT = Path.of(System.getenv("LOCALAPPDATA") != null ? System.getenv("LOCALAPPDATA") : System.getProperty("user.home"), "Bitwig Studio");
    // beta7 opens the backdrop and caption policy itself, before the Java helper.
    public static Path bundledNative(){
        try{
            Path p=bml.api.Bml.mod("bitwig-liquid-glass").resource("windows-backdrop");
            if(p!=null&&p.endsWith("liqwig-glass.dll")&&Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))return p;
        }catch(RuntimeException|LinkageError ignored){}
        return null;
    }
    private static final boolean GROUP_NATIVE=bundledNative()!=null||Files.isRegularFile(ROOT.resolve("LiquidGlassNativeProbe/grouped-settings-v1"),LinkOption.NOFOLLOW_LINKS);
    private static final Path DIR=prepareStorage(ROOT);
    static Path prepareStorage(Path root){
        Path target=root.resolve("Liquid Glass");
        try{
            Files.createDirectories(target);
            if(Files.isSymbolicLink(target)||!Files.isWritable(target))return root;
            try(DirectoryStream<Path> old=Files.newDirectoryStream(root,"dreirox-liquid-glass-*")){
                for(Path f:old){
                    String name=f.getFileName().toString();
                    if(!GROUP_NATIVE&&(name.equals("dreirox-liquid-glass-backdrop.txt")||name.equals("dreirox-liquid-glass-caption-policy-v53.txt")
                        ||name.contains("-native-"))||!Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)
                        ||!name.matches("dreirox-liquid-glass-[a-zA-Z0-9._-]+[.](txt|properties|tsv|log)"))continue;
                    Path dest=target.resolve(name);
                    if(!Files.exists(dest,LinkOption.NOFOLLOW_LINKS)){
                        try{Files.move(f,dest);}catch(java.io.IOException|SecurityException ignored){}
                    }
                }
            }catch(java.io.IOException|SecurityException ignored){}
            return target;
        }catch(java.io.IOException|SecurityException ignored){return root;}
    }
    private static final Path LOG=DIR.resolve("dreirox-liquid-glass.log"), CFG=DIR.resolve("dreirox-liquid-glass-v02.properties");
    private static final Set<String> SEEN=ConcurrentHashMap.newKeySet();
    private static volatile int mode=read();
    private static final Path OPACITY=DIR.resolve("dreirox-liquid-glass-opacity.txt"), TINT=DIR.resolve("dreirox-liquid-glass-tint.txt"), BACKDROP=(GROUP_NATIVE?DIR:ROOT).resolve("dreirox-liquid-glass-backdrop.txt");
    private static volatile int opacity=readInt(OPACITY,30,0,100), tint=readInt(TINT,0,0,2), backdrop=readInt(BACKDROP,1,0,5);
    private static final Path RED=DIR.resolve("dreirox-liquid-glass-red.txt"), GREEN=DIR.resolve("dreirox-liquid-glass-green.txt"), BLUE=DIR.resolve("dreirox-liquid-glass-blue.txt");
    private static volatile int red=readInt(RED,20,0,255), green=readInt(GREEN,20,0,255), blue=readInt(BLUE,23,0,255);
    private static final Path BROWSER=DIR.resolve("dreirox-liquid-glass-browser-enabled.txt"), INSPECTOR=DIR.resolve("dreirox-liquid-glass-inspector-enabled.txt"), DEVICE=DIR.resolve("dreirox-liquid-glass-device-enabled.txt");
    private static final Path INSPECTOR_OPACITY=DIR.resolve("dreirox-liquid-glass-inspector-opacity.txt"), DEVICE_OPACITY=DIR.resolve("dreirox-liquid-glass-device-opacity.txt");
    private static volatile boolean browserEnabled=readInt(BROWSER,1,0,1)==1, inspectorEnabled=readInt(INSPECTOR,1,0,1)==1, deviceEnabled=readInt(DEVICE,1,0,1)==1;
    private static volatile int inspectorOpacity=readInt(INSPECTOR_OPACITY,25,0,100), deviceOpacity=readInt(DEVICE_OPACITY,20,0,100);
    private static final Path INSPECTOR_SECTIONS=DIR.resolve("dreirox-liquid-glass-inspector-sections-v37.txt");
    private static volatile boolean inspectorSections=readInt(INSPECTOR_SECTIONS,1,0,1)==1;
    private static final Path INSPECTOR_FADERS=DIR.resolve("dreirox-liquid-glass-inspector-faders-v40.txt");
    private static volatile boolean inspectorFaders=readInt(INSPECTOR_FADERS,1,0,1)==1;
    private static final Path INSPECTOR_HOST=DIR.resolve("dreirox-liquid-glass-inspector-host-v60.txt");
    private static volatile boolean inspectorHost=readInt(INSPECTOR_HOST,1,0,1)==1;
    public static boolean inspectorHost(){return inspectorHost;}
    public static void inspectorHost(boolean n){inspectorHost=n;writeInt(INSPECTOR_HOST,n?1:0);log("Inspector host backing setting="+n);}
    public static boolean inspectorFaders(){return inspectorFaders;}
    public static void inspectorFaders(boolean n){inspectorFaders=n;writeInt(INSPECTOR_FADERS,n?1:0);log("Inspector fader backing setting="+n);}
    public static boolean inspectorSections(){return inspectorSections;}
    public static void inspectorSections(boolean n){inspectorSections=n;writeInt(INSPECTOR_SECTIONS,n?1:0);log("Inspector section glass setting="+n);}
    private static final Path DEVICE_HEADERS=DIR.resolve("dreirox-liquid-glass-device-headers-v41.txt"), DEVICE_SHELLS=DIR.resolve("dreirox-liquid-glass-device-shells-v41.txt");
    private static volatile boolean deviceHeaders=readInt(DEVICE_HEADERS,1,0,1)==1, deviceShells=readInt(DEVICE_SHELLS,1,0,1)==1;
    public static boolean deviceHeaders(){return deviceHeaders;}
    public static void deviceHeaders(boolean n){deviceHeaders=n;writeInt(DEVICE_HEADERS,n?1:0);log("Device header glass setting="+n);}
    public static boolean deviceShells(){return deviceShells;}
    public static void deviceShells(boolean n){deviceShells=n;writeInt(DEVICE_SHELLS,n?1:0);log("Device shell glass setting="+n);}
    private static final Path DEVICE_FACES=DIR.resolve("dreirox-liquid-glass-device-faces-v84.txt");
    private static volatile boolean deviceFaces=readInt(DEVICE_FACES,1,0,1)==1;
    public static boolean deviceFaces(){return deviceFaces;}
    public static void deviceFaces(boolean n){deviceFaces=n;writeInt(DEVICE_FACES,n?1:0);log("Device control face glass setting="+n);}
    private static final Path GRIDCANVAS=DIR.resolve("dreirox-liquid-glass-gridCanvas-v86.txt");
    private static volatile boolean gridCanvas=readInt(GRIDCANVAS,1,0,1)==1;
    public static boolean gridCanvas(){return gridCanvas;}
    public static void gridCanvas(boolean n){gridCanvas=n;writeInt(GRIDCANVAS,n?1:0);log("Expanded Grid canvas glass setting="+n);}
    private static final Path DEVICEDISPLAYS=DIR.resolve("dreirox-liquid-glass-deviceDisplays-v86.txt");
    private static volatile boolean deviceDisplays=readInt(DEVICEDISPLAYS,1,0,1)==1;
    public static boolean deviceDisplays(){return deviceDisplays;}
    public static void deviceDisplays(boolean n){deviceDisplays=n;writeInt(DEVICEDISPLAYS,n?1:0);log("Device display backing glass setting="+n);}
    private static final Path DEVICEMETERS=DIR.resolve("dreirox-liquid-glass-deviceMeters-v86.txt");
    private static volatile boolean deviceMeters=readInt(DEVICEMETERS,1,0,1)==1;
    public static boolean deviceMeters(){return deviceMeters;}
    public static void deviceMeters(boolean n){deviceMeters=n;writeInt(DEVICEMETERS,n?1:0);log("Device meter backing glass setting="+n);}
    private static final Path DEVICELISTS=DIR.resolve("dreirox-liquid-glass-deviceLists-v86.txt");
    private static volatile boolean deviceLists=readInt(DEVICELISTS,1,0,1)==1;
    public static boolean deviceLists(){return deviceLists;}
    public static void deviceLists(boolean n){deviceLists=n;writeInt(DEVICELISTS,n?1:0);log("Device nested list backing glass setting="+n);}
    private static final Path BROWSERTABS=DIR.resolve("dreirox-liquid-glass-browserTabs-v88.txt");
    private static volatile boolean browserTabs=readInt(BROWSERTABS,1,0,1)==1;
    public static boolean browserTabs(){return browserTabs;}
    public static void browserTabs(boolean n){browserTabs=n;writeInt(BROWSERTABS,n?1:0);log("Browser filter tabs glass setting="+n);}
    private static final Path REMOTEPANELS=DIR.resolve("dreirox-liquid-glass-remotePanels-v88.txt");
    private static volatile boolean remotePanels=readInt(REMOTEPANELS,1,0,1)==1;
    public static boolean remotePanels(){return remotePanels;}
    public static void remotePanels(boolean n){remotePanels=n;writeInt(REMOTEPANELS,n?1:0);log("Remote control headers and knobs glass setting="+n);}
    private static final Path DEVICEEDGES=DIR.resolve("dreirox-liquid-glass-deviceEdges-v88.txt");
    private static volatile boolean deviceEdges=readInt(DEVICEEDGES,1,0,1)==1;
    public static boolean deviceEdges(){return deviceEdges;}
    public static void deviceEdges(boolean n){deviceEdges=n;writeInt(DEVICEEDGES,n?1:0);log("Device corners and idle MIDI squares glass setting="+n);}
    private static final Path EQBANDS=DIR.resolve("dreirox-liquid-glass-eqBands-v88.txt");
    private static volatile boolean eqBands=readInt(EQBANDS,1,0,1)==1;
    public static boolean eqBands(){return eqBands;}
    public static void eqBands(boolean n){eqBands=n;writeInt(EQBANDS,n?1:0);log("EQ band button backgrounds glass setting="+n);}
    private static final Path MIXERROWS=DIR.resolve("dreirox-liquid-glass-mixerRows-v88.txt");
    private static volatile boolean mixerRows=readInt(MIXERROWS,1,0,1)==1;
    public static boolean mixerRows(){return mixerRows;}
    public static void mixerRows(boolean n){mixerRows=n;writeInt(MIXERROWS,n?1:0);log("Mixer device chain rows glass setting="+n);}
    private static final Path STRIPFRAMES=DIR.resolve("dreirox-liquid-glass-stripFrames-v88.txt");
    private static volatile boolean stripFrames=readInt(STRIPFRAMES,1,0,1)==1;
    public static boolean stripFrames(){return stripFrames;}
    public static void stripFrames(boolean n){stripFrames=n;writeInt(STRIPFRAMES,n?1:0);log("Mixer and Inspector volume frames and pan glass setting="+n);}
    private static final Path TIMEVALUES=DIR.resolve("dreirox-liquid-glass-timeValues-v88.txt");
    private static volatile boolean timeValues=readInt(TIMEVALUES,1,0,1)==1;
    public static boolean timeValues(){return timeValues;}
    public static void timeValues(boolean n){timeValues=n;writeInt(TIMEVALUES,n?1:0);log("Inspector Time Range values glass setting="+n);}
    private static final Path GRIDUPPER=DIR.resolve("dreirox-liquid-glass-gridUpper-v87.txt");
    private static volatile boolean gridUpper=readInt(GRIDUPPER,1,0,1)==1;
    public static boolean gridUpper(){return gridUpper;}
    public static void gridUpper(boolean n){gridUpper=n;writeInt(GRIDUPPER,n?1:0);log("Expanded Grid upper panel glass setting="+n);}
    private static final Path DEVICEVALUES=DIR.resolve("dreirox-liquid-glass-deviceValues-v87.txt");
    private static volatile boolean deviceValues=readInt(DEVICEVALUES,1,0,1)==1;
    public static boolean deviceValues(){return deviceValues;}
    public static void deviceValues(boolean n){deviceValues=n;writeInt(DEVICEVALUES,n?1:0);log("Device number field backgrounds glass setting="+n);}
    private static final Path DEVICESLOTS=DIR.resolve("dreirox-liquid-glass-deviceSlots-v87.txt");
    private static volatile boolean deviceSlots=readInt(DEVICESLOTS,1,0,1)==1;
    public static boolean deviceSlots(){return deviceSlots;}
    public static void deviceSlots(boolean n){deviceSlots=n;writeInt(DEVICESLOTS,n?1:0);log("Compact Polymer module slot backgrounds glass setting="+n);}
    private static final Path DEVICEINSPECTOR=DIR.resolve("dreirox-liquid-glass-deviceInspector-v87.txt");
    private static volatile boolean deviceInspector=readInt(DEVICEINSPECTOR,1,0,1)==1;
    public static boolean deviceInspector(){return deviceInspector;}
    public static void deviceInspector(boolean n){deviceInspector=n;writeInt(DEVICEINSPECTOR,n?1:0);log("Device and module Inspector backing glass setting="+n);}
    private static final Path BROWSER_INFO=DIR.resolve("dreirox-liquid-glass-browser-info-v61.txt");
    private static volatile boolean browserInfo=readInt(BROWSER_INFO,1,0,1)==1;
    public static boolean browserInfo(){return browserInfo;}
    public static void browserInfo(boolean n){browserInfo=n;writeInt(BROWSER_INFO,n?1:0);log("Browser information backing setting="+n);}
    public static boolean browserEnabled(){return browserEnabled;}
    public static boolean inspectorEnabled(){return inspectorEnabled;}
    public static boolean deviceEnabled(){return deviceEnabled;}
    public static void browserEnabled(boolean n){browserEnabled=n;writeInt(BROWSER,n?1:0);}
    public static void inspectorEnabled(boolean n){inspectorEnabled=n;writeInt(INSPECTOR,n?1:0);}
    public static void deviceEnabled(boolean n){deviceEnabled=n;writeInt(DEVICE,n?1:0);}
    public static double customInspectorOpacity(){return inspectorOpacity;}
    public static double inspectorOpacity(){return profileOpacity(2,inspectorOpacity);}
    public static double customDeviceOpacity(){return deviceOpacity;}
    public static double deviceOpacity(){return profileOpacity(3,deviceOpacity);}
    private static int percent(double n){return (int)Math.round(Math.max(0,Math.min(100,n)));}
    public static void inspectorOpacity(double n){if(Double.isFinite(n)){inspectorOpacity=percent(n);writeInt(INSPECTOR_OPACITY,inspectorOpacity);}}
    public static void deviceOpacity(double n){if(Double.isFinite(n)){deviceOpacity=percent(n);writeInt(DEVICE_OPACITY,deviceOpacity);}}
    private static final Path ARRANGER=DIR.resolve("dreirox-liquid-glass-arranger-enabled.txt"), ARRANGER_OPACITY=DIR.resolve("dreirox-liquid-glass-arranger-opacity.txt");
    private static volatile boolean arrangerEnabled=readInt(ARRANGER,1,0,1)==1;
    private static volatile int arrangerOpacity=readInt(ARRANGER_OPACITY,28,0,100);
    public static boolean arrangerEnabled(){return arrangerEnabled;}
    public static void arrangerEnabled(boolean n){arrangerEnabled=n;writeInt(ARRANGER,n?1:0);}
    public static double customArrangerOpacity(){return arrangerOpacity;}
    public static double arrangerOpacity(){return profileOpacity(4,arrangerOpacity);}
    public static void arrangerOpacity(double n){if(Double.isFinite(n)){arrangerOpacity=percent(n);writeInt(ARRANGER_OPACITY,arrangerOpacity);}}
    // New independent settings deliberately do not inherit the old combined toggle.
    private static final Path ARRANGER_HEADER=DIR.resolve("dreirox-liquid-glass-arranger-header-only.txt"), ARRANGER_RULER=DIR.resolve("dreirox-liquid-glass-arranger-ruler-layer.txt");
    private static volatile boolean arrangerHeader=readInt(ARRANGER_HEADER,1,0,1)==1;
    private static volatile int arrangerRuler=readInt(ARRANGER_RULER,5,0,5)==0?0:5;
    private static final Path ARRANGER_ROWS=DIR.resolve("dreirox-liquid-glass-arranger-rows-v47.txt"), ARRANGER_AUTOMATION_HEADERS=DIR.resolve("dreirox-liquid-glass-arranger-automation-headers-v47.txt");
    private static volatile boolean arrangerRows=readInt(ARRANGER_ROWS,1,0,1)==1, arrangerAutomationHeaders=readInt(ARRANGER_AUTOMATION_HEADERS,1,0,1)==1;
    public static boolean arrangerRows(){return arrangerRows;}
    public static void arrangerRows(boolean n){arrangerRows=n;writeInt(ARRANGER_ROWS,n?1:0);log("Arranger track row glass setting="+n);}
    public static boolean arrangerAutomationHeaders(){return arrangerAutomationHeaders;}
    public static void arrangerAutomationHeaders(boolean n){arrangerAutomationHeaders=n;writeInt(ARRANGER_AUTOMATION_HEADERS,n?1:0);log("Arranger automation header glass setting="+n);}
    public static boolean arrangerHeader(){return arrangerHeader;}
    public static void arrangerHeader(boolean n){arrangerHeader=n;writeInt(ARRANGER_HEADER,n?1:0);}
    public static int arrangerRuler(){return arrangerRuler;}
    public static void arrangerRuler(int n){arrangerRuler=Math.max(0,Math.min(5,n));writeInt(ARRANGER_RULER,arrangerRuler);}
    private static final Path ARRANGER_POLISH=DIR.resolve("dreirox-liquid-glass-arranger-polish-v58.txt");
    private static volatile boolean arrangerPolish=readInt(ARRANGER_POLISH,1,0,1)==1;
    public static boolean arrangerPolish(){return arrangerPolish;}
    public static void arrangerPolish(boolean n){arrangerPolish=n;writeInt(ARRANGER_POLISH,n?1:0);log("Arranger polish setting="+n);}
    private static final Path ARRANGER_LANES=DIR.resolve("dreirox-liquid-glass-arranger-lanes.txt");
    private static volatile boolean arrangerLanes=readInt(ARRANGER_LANES,1,0,1)==1;
    public static boolean arrangerLanes(){return arrangerLanes;}
    public static void arrangerLanes(boolean n){arrangerLanes=n;writeInt(ARRANGER_LANES,n?1:0);}
    public static boolean rulerEnabled(){return arrangerRuler!=0;}
    public static void rulerEnabled(boolean enabled){arrangerRuler(enabled?5:0);}
    private static final Path MIXER=DIR.resolve("dreirox-liquid-glass-mixer-enabled.txt"), MIXER_OPACITY=DIR.resolve("dreirox-liquid-glass-mixer-opacity.txt");
    private static volatile boolean mixerEnabled=readInt(MIXER,1,0,1)==1;
    private static volatile int mixerOpacity=readInt(MIXER_OPACITY,30,0,100);
    public static boolean mixerEnabled(){return mixerEnabled;}
    public static void mixerEnabled(boolean n){mixerEnabled=n;writeInt(MIXER,n?1:0);}
    public static double customMixerOpacity(){return mixerOpacity;}
    public static double mixerOpacity(){return profileOpacity(5,mixerOpacity);}
    public static void mixerOpacity(double n){if(Double.isFinite(n)){mixerOpacity=percent(n);writeInt(MIXER_OPACITY,mixerOpacity);}}
    private static final Path MIXER_LAUNCHER=DIR.resolve("dreirox-liquid-glass-mixer-launcher-v62.txt");
    private static volatile boolean mixerLauncher=readInt(MIXER_LAUNCHER,1,0,1)==1;
    public static boolean mixerLauncher(){return mixerLauncher;}
    public static void mixerLauncher(boolean n){mixerLauncher=n;writeInt(MIXER_LAUNCHER,n?1:0);log("Mixer launcher setting="+n);}
    private static final Path MIXER_SCENES=DIR.resolve("dreirox-liquid-glass-mixer-scenes-v63.txt"), MIXER_STOP=DIR.resolve("dreirox-liquid-glass-mixer-stop-v63.txt");
    private static volatile boolean mixerLauncherScenes=readInt(MIXER_SCENES,1,0,1)==1, mixerLauncherStop=readInt(MIXER_STOP,1,0,1)==1;
    public static boolean mixerLauncherScenes(){return mixerLauncherScenes;}
    public static void mixerLauncherScenes(boolean n){mixerLauncherScenes=n;writeInt(MIXER_SCENES,n?1:0);log("Mixer launcher scenes setting="+n);}
    public static boolean mixerLauncherStop(){return mixerLauncherStop;}
    public static void mixerLauncherStop(boolean n){mixerLauncherStop=n;writeInt(MIXER_STOP,n?1:0);log("Mixer launcher stop setting="+n);}
    // Use a new opt-in key so the old experimental state cannot carry over.
    private static final Path MIXER_FADERS=DIR.resolve("dreirox-liquid-glass-mixer-faders-v35.txt");
    private static volatile boolean mixerFaders=readInt(MIXER_FADERS,1,0,1)==1;
    public static boolean mixerFaders(){return mixerFaders;}
    public static void mixerFaders(boolean n){mixerFaders=n;writeInt(MIXER_FADERS,n?1:0);log("Mixer fader backing setting="+n);}
    private static final Path ADAPTIVE_MIXER_FADERS=DIR.resolve("dreirox-liquid-glass-adaptive-mixer-faders-v95.txt");
    private static volatile boolean adaptiveMixerFaders=readInt(ADAPTIVE_MIXER_FADERS,1,0,1)==1;
    public static boolean adaptiveMixerFaders(){return adaptiveMixerFaders;}
    public static void adaptiveMixerFaders(boolean n){adaptiveMixerFaders=n;writeInt(ADAPTIVE_MIXER_FADERS,n?1:0);log("Adaptive mixer fader width="+n);}
    private static final Path MIXER_METERS=DIR.resolve("dreirox-liquid-glass-mixer-large-meters-v36.txt");
    private static volatile boolean mixerMeters=readInt(MIXER_METERS,1,0,1)==1;
    public static boolean mixerMeters(){return mixerMeters;}
    public static void mixerMeters(boolean n){mixerMeters=n;writeInt(MIXER_METERS,n?1:0);log("Mixer large meter setting="+n);}
    private static final Path EDITOR=DIR.resolve("dreirox-liquid-glass-editor-v42.txt"), EDITOR_LANES=DIR.resolve("dreirox-liquid-glass-editor-lanes-v42.txt"), EDITOR_OPACITY=DIR.resolve("dreirox-liquid-glass-editor-opacity-v42.txt");
    private static volatile boolean editorEnabled=readInt(EDITOR,1,0,1)==1, editorLanes=readInt(EDITOR_LANES,1,0,1)==1;
    private static volatile int editorOpacity=readInt(EDITOR_OPACITY,25,0,100);
    private static final Path EDITOR_CACHE=DIR.resolve("dreirox-liquid-glass-editor-cache-bypass-v43.txt");
    private static volatile boolean editorCacheBypass=readInt(EDITOR_CACHE,1,0,1)==1;
    public static boolean editorCacheBypass(){return editorCacheBypass;}
    public static void editorCacheBypass(boolean n){editorCacheBypass=n;writeInt(EDITOR_CACHE,n?1:0);log("Detail Editor cache bypass setting="+n);}
    private static final Path EDITOR_RULER=DIR.resolve("dreirox-liquid-glass-editor-ruler-v44.txt");
    private static volatile boolean editorRuler=readInt(EDITOR_RULER,1,0,1)==1;
    private static final Path EDITOR_TOOLS=DIR.resolve("dreirox-liquid-glass-editor-tools-v54.txt"), EDITOR_OVERVIEW=DIR.resolve("dreirox-liquid-glass-editor-overview-v54.txt");
    private static volatile boolean editorTools=readInt(EDITOR_TOOLS,1,0,1)==1, editorOverview=readInt(EDITOR_OVERVIEW,1,0,1)==1;
    public static boolean editorTools(){return editorTools;}
    public static void editorTools(boolean n){editorTools=n;writeInt(EDITOR_TOOLS,n?1:0);log("Detail Editor polish tools setting="+n);}
    public static boolean editorOverview(){return editorOverview;}
    public static void editorOverview(boolean n){editorOverview=n;writeInt(EDITOR_OVERVIEW,n?1:0);log("Detail Editor polish overview setting="+n);}
    public static boolean editorRuler(){return editorRuler;}
    public static void editorRuler(boolean n){editorRuler=n;writeInt(EDITOR_RULER,n?1:0);log("Detail Editor ruler setting="+n);}
    public static boolean editorEnabled(){return editorEnabled;}
    public static boolean editorLanes(){return editorLanes;}
    public static double customEditorOpacity(){return editorOpacity;}
    public static double editorOpacity(){return profileOpacity(6,editorOpacity);}
    public static void editorEnabled(boolean n){editorEnabled=n;writeInt(EDITOR,n?1:0);log("Detail Editor backing setting="+n);}
    public static void editorLanes(boolean n){editorLanes=n;writeInt(EDITOR_LANES,n?1:0);log("Detail Editor lane setting="+n);}
    public static void editorOpacity(double n){if(Double.isFinite(n)){editorOpacity=percent(n);writeInt(EDITOR_OPACITY,editorOpacity);}}
    private static final Path CHROME_TITLE=DIR.resolve("dreirox-liquid-glass-chrome-title-v49.txt"), CHROME_TRANSPORT=DIR.resolve("dreirox-liquid-glass-chrome-transport-v49.txt"), CHROME_STATUS=DIR.resolve("dreirox-liquid-glass-chrome-status-v49.txt"), CHROME_OPACITY=DIR.resolve("dreirox-liquid-glass-chrome-opacity-v49.txt");
    private static volatile boolean chromeTitle=readInt(CHROME_TITLE,1,0,1)==1, chromeTransport=readInt(CHROME_TRANSPORT,1,0,1)==1, chromeStatus=readInt(CHROME_STATUS,1,0,1)==1;
    private static volatile int chromeOpacity=readInt(CHROME_OPACITY,33,0,100);
    private static final Path CHROME_DISPLAY=DIR.resolve("dreirox-liquid-glass-chrome-display-v50.txt"), CHROME_DISPLAY_OPACITY=DIR.resolve("dreirox-liquid-glass-chrome-display-opacity-v50.txt");
    private static volatile boolean chromeDisplay=readInt(CHROME_DISPLAY,1,0,1)==1;
    private static volatile int chromeDisplayOpacity=readInt(CHROME_DISPLAY_OPACITY,38,0,100);
    public static boolean chromeDisplay(){return chromeDisplay;}
    public static void chromeDisplay(boolean n){chromeDisplay=n;writeInt(CHROME_DISPLAY,n?1:0);log("Interface chrome transport display setting="+n);}
    public static double customChromeDisplayOpacity(){return chromeDisplayOpacity;}
    public static double chromeDisplayOpacity(){return profileOpacity(8,chromeDisplayOpacity);}
    public static void chromeDisplayOpacity(double n){if(Double.isFinite(n)){chromeDisplayOpacity=percent(n);writeInt(CHROME_DISPLAY_OPACITY,chromeDisplayOpacity);}}
    private static final Path CHROME_CAPTION_GUARD=DIR.resolve("dreirox-liquid-glass-chrome-caption-guard-v53.txt");
    private static volatile boolean chromeCaptionGuard=readInt(CHROME_CAPTION_GUARD,0,0,1)==1;
    public static boolean chromeCaptionGuard(){return chromeCaptionGuard;}
    public static void chromeCaptionGuard(boolean n){chromeCaptionGuard=n;writeInt(CHROME_CAPTION_GUARD,n?1:0);log("Interface chrome caption guard setting="+n);}
    public static boolean chromeTitle(){return chromeTitle;}
    public static boolean chromeTransport(){return chromeTransport;}
    public static boolean chromeStatus(){return chromeStatus;}
    public static boolean chromeEnabled(){return chromeTitle || chromeTransport || chromeStatus || chromeDisplay || toolbarMeters;}
    public static void chromeTitle(boolean n){chromeTitle=n;writeInt(CHROME_TITLE,n?1:0);log("Interface chrome title setting="+n);}
    public static void chromeTransport(boolean n){chromeTransport=n;writeInt(CHROME_TRANSPORT,n?1:0);log("Interface chrome transport setting="+n);}
    public static void chromeStatus(boolean n){chromeStatus=n;writeInt(CHROME_STATUS,n?1:0);log("Interface chrome status setting="+n);}
    public static double customChromeOpacity(){return chromeOpacity;}
    public static double chromeOpacity(){return profileOpacity(7,chromeOpacity);}
    public static void chromeOpacity(double n){if(Double.isFinite(n)){chromeOpacity=percent(n);writeInt(CHROME_OPACITY,chromeOpacity);}}
    public static double panelOpacity(int panel){return switch(panel){case 2->inspectorOpacity();case 3->deviceOpacity();case 4->arrangerOpacity();case 5->mixerOpacity();case 6->editorOpacity();case 7->chromeOpacity();default->opacity();};}
    public static double red(){return red;}
    public static double green(){return green;}
    public static double blue(){return blue;}
    private static int channel(double n){return (int)Math.round(Math.max(0,Math.min(255,n)));}
    public static void red(double n){if(Double.isFinite(n)){int value=channel(n);if(value!=red){red=value;writeInt(RED,red);if(tintPalette==0&&tint==2)tintChanged();}}}
    public static void green(double n){if(Double.isFinite(n)){int value=channel(n);if(value!=green){green=value;writeInt(GREEN,green);if(tintPalette==0&&tint==2)tintChanged();}}}
    public static void blue(double n){if(Double.isFinite(n)){int value=channel(n);if(value!=blue){blue=value;writeInt(BLUE,blue);if(tintPalette==0&&tint==2)tintChanged();}}}
    private static int readInt(Path p,int fallback,int low,int high){try{return Math.max(low,Math.min(high,Integer.parseInt(Files.readString(Files.notExists(p)?ROOT.resolve(p.getFileName()):p).trim())));}catch(Exception e){return fallback;}}
    /** Goes up with every changed setting, so finished pictures know when they are out of date. */
    private static final java.util.concurrent.atomic.AtomicInteger epoch=new java.util.concurrent.atomic.AtomicInteger();
    public static int epoch(){return epoch.get();}
    private static void writeInt(Path p,int value){epoch.incrementAndGet();try{Files.createDirectories(DIR);Path tmp=Files.createTempFile(p.getParent(),"glass-",".tmp");
        try{Files.writeString(tmp,Integer.toString(value));
            try{Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException unsupported){Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(tmp);}}catch(Exception e){once("config-error:"+p,e.toString());}}
    public static double customOpacity(){return opacity;}
    public static double opacity(){return profileOpacity(1,opacity);}
    public static void opacity(double n){if(Double.isFinite(n)){opacity=(int)Math.round(Math.max(0,Math.min(100,n)));writeInt(OPACITY,opacity);}}
    public static int tint(){return tint;}
    public static void tint(int n){int value=Math.max(0,Math.min(2,n));if(value!=tint){tint=value;writeInt(TINT,tint);if(tintPalette==0)tintChanged();}}
    public static int backdrop(){return backdrop;}
    public static boolean liquidBackdrop(){return backdrop==5;}
    // Reported once by the native component: bits 40-61 Windows build, bit 62 Transparency effects off.
    // 0 means unknown (older DLL, or not loaded), which never shows a warning.
    private static volatile int windowsBuild;
    private static volatile boolean transparencyOff;
    public static void windowsInfo(long snapshot){
        windowsBuild=(int)(snapshot>>>40)&0x3fffff;transparencyOff=(snapshot>>>62&1)==1;
        if(windowsBuild==0)return;
        once("windows-info","Windows build="+windowsBuild+" transparencyEffects="+!transparencyOff+" backdrop="+backdrop);
        if(!systemBackdrops())once("windows-old","Acrylic, Mica and Mica Alt need Windows 11 22H2 (build 22621) or newer. Hyperglass is used instead.");
        if(transparencyOff)once("windows-transparency","Transparency effects are off in Windows (Settings > Personalization > Colors). Backdrops may look solid.");
    }
    /** False only when Windows is known to predate the system backdrop materials. */
    public static boolean systemBackdrops(){return windowsBuild==0||windowsBuild>=22621;}
    /** Order and count are the saved setting's values. */
    public static String[] backdropOptions(){
        return systemBackdrops()?new String[]{"Clear / no blur","Acrylic","Hyperglass","Mica","Mica Alt","Glass"}
            :new String[]{"Clear / no blur","Acrylic (Windows 11 only, uses Hyperglass)","Hyperglass","Mica (Windows 11 only, uses Hyperglass)","Mica Alt (Windows 11 only, uses Hyperglass)","Glass (Windows 11 only, uses Hyperglass)"};
    }
    private static final boolean VULKAN=readsVulkan();
    /** Bitwig keeps a graphics engine other than its default in a small file. */
    private static boolean readsVulkan(){
        try{
            String local=System.getenv("LOCALAPPDATA");if(local==null)return false;
            Path file=Path.of(local,"Bitwig Studio","graphics-backend");
            return Files.isRegularFile(file)&&Files.size(file)<200&&Files.readString(file).toLowerCase(java.util.Locale.ROOT).contains("vulkan");
        }catch(Exception failure){return false;}
    }
    /** The window can only be made see-through on the Direct3D output. Tried with Vulkan on an NVIDIA card: it stays solid. */
    public static boolean vulkan(){return VULKAN;}
    public static String backdropLabel(){
        if(VULKAN)return "Windows backdrop (needs Direct3D, Bitwig is set to Vulkan)";
        return transparencyOff?"Windows backdrop (Transparency effects are off in Windows)":"Windows backdrop";
    }
    public static void backdrop(int n){
        int next=Math.max(0,Math.min(5,n)),before=backdrop;
        if(next!=before)rememberLook(before);
        backdrop=next;writeInt(BACKDROP,backdrop);
        if(next!=before)recallLook(next);
    }
    // Each backdrop keeps its own opacity profile, contrast, brightness, color intensity and hierarchy. One that is new starts with the current values.
    private static Path lookFile(int of){return DIR.resolve("dreirox-liquid-glass-look-of-backdrop-"+of+"-exp26.txt");}
    private static void rememberLook(int of){
        try{Files.createDirectories(DIR);Files.writeString(lookFile(of),opacityProfile+" "+look.contrast()+" "+look.brightness()+" "+look.intensity()+" "+hierarchyStrength);}
        catch(Exception failure){once("backdrop-look","Look of a backdrop fallback: "+failure);}
    }
    private static void recallLook(int of){
        try{
            Path file=lookFile(of);if(Files.notExists(file))return;
            String[] v=Files.readString(file).trim().split(" ");if(v.length!=5)return;
            int[] n=new int[5];for(int i=0;i<5;i++)n[i]=Integer.parseInt(v[i]);
            opacityProfile(n[0]);contrast(n[1]);brightness(n[2]);intensity(n[3]);hierarchyStrength(n[4]);
        }catch(Exception failure){once("backdrop-look","Look of a backdrop fallback: "+failure);}
    }
    private static final Path GLASS_DIMMING=DIR.resolve("dreirox-liquid-glass-dimming-exp26.txt");
    private static volatile int glassDimming=readInt(GLASS_DIMMING,40,0,100);
    /** How dark the veil on the "Glass" backdrop is. */
    public static double glassDimming(){return glassDimming;}
    public static void glassDimming(double n){if(Double.isFinite(n)){glassDimming=percent(n);writeInt(GLASS_DIMMING,glassDimming);Runnable callback=lookChange;if(callback!=null)callback.run();}}

    private static int read(){return 9;} // Retire unusable cyan material; keep saved tint and other settings.
    // Session-only, read-only inspector. Never enable automatically after restart.
    private static final Path DISCOVERED_POLISH=DIR.resolve("dreirox-liquid-glass-discovered-polish-v76.txt");
    private static volatile boolean discoveredPolish=readInt(DISCOVERED_POLISH,0,0,1)==1;
    public static boolean discoveredPolish(){return discoveredPolish;}
    public static void discoveredPolish(boolean n){discoveredPolish=n;writeInt(DISCOVERED_POLISH,n?1:0);log("Discovery polish setting="+n);}
    private static final Path ARRANGER_LAUNCHER=DIR.resolve("dreirox-liquid-glass-arranger-launcher-v77.txt");
    private static volatile boolean arrangerLauncher=readInt(ARRANGER_LAUNCHER,1,0,1)==1;
    public static boolean arrangerLauncher(){return arrangerLauncher;}
    public static void arrangerLauncher(boolean n){arrangerLauncher=n;writeInt(ARRANGER_LAUNCHER,n?1:0);log("Arranger launcher setting="+n);}
    private static final Path ARRANGER_LAUNCHER_BACKING=DIR.resolve("dreirox-liquid-glass-arranger-launcher-backing-v78.txt");
    private static volatile boolean arrangerLauncherBacking=readInt(ARRANGER_LAUNCHER_BACKING,1,0,1)==1;
    public static boolean arrangerLauncherBacking(){return arrangerLauncherBacking;}
    public static void arrangerLauncherBacking(boolean n){arrangerLauncherBacking=n;writeInt(ARRANGER_LAUNCHER_BACKING,n?1:0);log("Arranger launcher backing setting="+n);}
    private static final Path MIXER_STOPPED_STATUS=DIR.resolve("dreirox-liquid-glass-mixer-stopped-status-v78.txt");
    private static volatile boolean mixerStoppedStatus=readInt(MIXER_STOPPED_STATUS,1,0,1)==1;
    public static boolean mixerStoppedStatus(){return mixerStoppedStatus;}
    public static void mixerStoppedStatus(boolean n){mixerStoppedStatus=n;writeInt(MIXER_STOPPED_STATUS,n?1:0);log("Mixer launcher status setting="+n);}
    private static final Path PANEL_DIVIDERS=DIR.resolve("dreirox-liquid-glass-panel-dividers-v80.txt");
    private static volatile boolean panelDividers=readInt(PANEL_DIVIDERS,1,0,1)==1;
    public static boolean panelDividers(){return panelDividers;}
    public static void panelDividers(boolean n){panelDividers=n;writeInt(PANEL_DIVIDERS,n?1:0);log("Panel divider setting="+n);}
    private static final Path ARRANGERMETERS=DIR.resolve("dreirox-liquid-glass-arranger-meters-v81.txt");
    private static volatile boolean arrangerMeters=readInt(ARRANGERMETERS,1,0,1)==1;
    public static boolean arrangerMeters(){return arrangerMeters;}
    public static void arrangerMeters(boolean n){arrangerMeters=n;writeInt(ARRANGERMETERS,n?1:0);log("Arranger compact meter glass setting="+n);}
    private static final Path TOOLBARMETERS=DIR.resolve("dreirox-liquid-glass-toolbar-meters-v81.txt");
    private static volatile boolean toolbarMeters=readInt(TOOLBARMETERS,1,0,1)==1;
    public static boolean toolbarMeters(){return toolbarMeters;}
    public static void toolbarMeters(boolean n){toolbarMeters=n;writeInt(TOOLBARMETERS,n?1:0);log("Transport meter glass setting="+n);}
    private static final Path TRACKVOLUME=DIR.resolve("dreirox-liquid-glass-track-volume-v81.txt");
    private static volatile boolean trackVolume=readInt(TRACKVOLUME,1,0,1)==1;
    public static boolean trackVolume(){return trackVolume;}
    public static void trackVolume(boolean n){trackVolume=n;writeInt(TRACKVOLUME,n?1:0);log("Track header volume slider glass setting="+n);}
    private static final Path TRACKPAN=DIR.resolve("dreirox-liquid-glass-track-pan-v82.txt");
    private static volatile boolean trackPan=readInt(TRACKPAN,1,0,1)==1;
    public static boolean trackPan(){return trackPan;}
    public static void trackPan(boolean n){trackPan=n;writeInt(TRACKPAN,n?1:0);log("Track header pan slider glass setting="+n);}
    private static final Path TRANSPORT_BUTTONS=DIR.resolve("dreirox-liquid-glass-transport-buttons.txt"),
        PILL_CONTROLS=DIR.resolve("dreirox-liquid-glass-pill-controls.txt"),
        CONTROL_ROUNDNESS=DIR.resolve("dreirox-liquid-glass-control-roundness.txt");
    private static volatile boolean transportButtons=readInt(TRANSPORT_BUTTONS,1,0,1)==1,
        pillControls=readInt(PILL_CONTROLS,1,0,1)==1;
    private static volatile int controlRoundness=readInt(CONTROL_ROUNDNESS,100,0,100);
    private static final Path WHITE_ACTIVE_ICONS=DIR.resolve("dreirox-liquid-glass-white-active-icons.txt");
    private static volatile boolean whiteActiveIcons=readInt(WHITE_ACTIVE_ICONS,1,0,1)==1;
    public static boolean whiteActiveIcons(){return whiteActiveIcons;}
    public static void whiteActiveIcons(boolean n){whiteActiveIcons=n;writeInt(WHITE_ACTIVE_ICONS,n?1:0);}
    public static boolean transportButtons(){return transportButtons;}
    public static void transportButtons(boolean n){transportButtons=n;writeInt(TRANSPORT_BUTTONS,n?1:0);}
    public static boolean pillControls(){return pillControls;}
    public static void pillControls(boolean n){boolean changed=n!=pillControls;pillControls=n;writeInt(PILL_CONTROLS,n?1:0);Runnable callback=lookChange;if(changed&&callback!=null)callback.run();}
    public static double customControlRoundness(){return controlRoundness;}
    public static double controlRoundness(){return Math.max(1,squarer()?Math.min(SQUARE_ROUNDNESS,controlRoundness):controlRoundness);} // never 0, which would bring back the black frames
    public static void controlRoundness(double n){if(Double.isFinite(n)){controlRoundness=percent(n);writeInt(CONTROL_ROUNDNESS,controlRoundness);}}
    private static final Path BUTTON_RADIUS=DIR.resolve("dreirox-liquid-glass-button-radius.txt"),
        CONTROL_POLISH=DIR.resolve("dreirox-liquid-glass-control-polish.txt");
    private static volatile int buttonRadius=readInt(BUTTON_RADIUS,12,0,32);
    private static volatile boolean controlPolish=readInt(CONTROL_POLISH,1,0,1)==1;
    public static double customButtonRadius(){return buttonRadius;}
    public static double buttonRadius(){return Math.max(.5,squarer()?Math.min(SQUARE_RADIUS,buttonRadius):buttonRadius);}
    public static void buttonRadius(double n){if(Double.isFinite(n)){buttonRadius=(int)Math.round(Math.max(0,Math.min(32,n)));writeInt(BUTTON_RADIUS,buttonRadius);}}
    private static final Path CONTROL_THEME=DIR.resolve("dreirox-liquid-glass-control-theme-beta1.txt");
    private static volatile boolean controlTheme=readInt(CONTROL_THEME,1,0,1)==1;
    public static boolean controlTheme(){return controlTheme;}
    public static void controlTheme(boolean n){controlTheme=n;writeInt(CONTROL_THEME,n?1:0);}
    public static boolean controlPolish(){return controlPolish;}
    public static void controlPolish(boolean n){controlPolish=n;writeInt(CONTROL_POLISH,n?1:0);}
    private static volatile boolean opacityScan, scanOverlay;
    private static volatile int scanEpoch;
    private static volatile Runnable scanChange;
    private static long lastScanToggle;
    public static boolean opacityScan(){return opacityScan;}
    public static boolean scanOverlay(){return scanOverlay;}
    public static int scanEpoch(){return scanEpoch;}
    private static final Path ICON_ONLY_TOPBAR=DIR.resolve("dreirox-liquid-glass-icon-only-topbar-v96.txt");
    private static volatile boolean iconOnlyTopbar=readInt(ICON_ONLY_TOPBAR,1,0,1)==1;
    public static boolean iconOnlyTopbar(){return iconOnlyTopbar;}
    public static void iconOnlyTopbar(boolean n){iconOnlyTopbar=n;writeInt(ICON_ONLY_TOPBAR,n?1:0);}
    // Beta 2 appearance settings. Independent from the glass tint, persisted
    // under new keys, and stock foreground color remains the default.
    private static final Path TOOLBAR_ACCENT=DIR.resolve("dreirox-liquid-glass-toolbar-accent-beta2.txt"),
        TOOLBAR_RED=DIR.resolve("dreirox-liquid-glass-toolbar-red-beta2.txt"),
        TOOLBAR_GREEN=DIR.resolve("dreirox-liquid-glass-toolbar-green-beta2.txt"),
        TOOLBAR_BLUE=DIR.resolve("dreirox-liquid-glass-toolbar-blue-beta2.txt"),
        INSPECTOR_ALT=DIR.resolve("dreirox-liquid-glass-inspector-alt-beta2.txt"),
        SAMPLER_GLASS=DIR.resolve("dreirox-liquid-glass-sampler-beta2.txt"),
        VOLUME_POLISH=DIR.resolve("dreirox-liquid-glass-volume-polish-beta2.txt");
    public static final int MAX_ACCENT=13, TINT_ACCENT=12, STOCK_ACCENT=13, AERO_PALETTE=14, CLASSIC_PALETTE=15, CARMINE_PALETTE=16, FOREST_PALETTE=17, SILVER_PALETTE=18, MAX_PALETTE=SILVER_PALETTE;
    private static final Path INTEGRATED_THEME=DIR.resolve("dreirox-liquid-glass-integrated-theme-beta1-dev11.txt"),
        DIVIDER_BRIGHTNESS=DIR.resolve("dreirox-liquid-glass-divider-brightness-beta1-dev11.txt");
    private static volatile boolean integratedTheme=readInt(INTEGRATED_THEME,1,0,1)==1;
    private static volatile int dividerBrightness=readInt(DIVIDER_BRIGHTNESS,28,0,100);
    private static volatile Runnable accentChange;
    public static boolean integratedTheme(){return integratedTheme;}
    public static void integratedTheme(boolean n){integratedTheme=n;writeInt(INTEGRATED_THEME,n?1:0);}
    public static double dividerBrightness(){return dividerBrightness;}
    public static void dividerBrightness(double n){if(Double.isFinite(n)){dividerBrightness=Math.max(0,Math.min(100,(int)Math.round(n)));writeInt(DIVIDER_BRIGHTNESS,dividerBrightness);}}
    public static void onAccentChanged(Runnable callback){accentChange=callback;}
    private static void accentChanged(){Runnable callback=accentChange;if(callback!=null)callback.run();}
    private static volatile int toolbarAccent=storedAccent(readInt(TOOLBAR_ACCENT,TINT_ACCENT,0,MAX_ACCENT)),
        toolbarRed=readInt(TOOLBAR_RED,255,0,255),toolbarGreen=readInt(TOOLBAR_GREEN,255,0,255),toolbarBlue=readInt(TOOLBAR_BLUE,255,0,255);
    private static volatile boolean inspectorAlternate=readInt(INSPECTOR_ALT,1,0,1)==1,
        samplerGlass=readInt(SAMPLER_GLASS,1,0,1)==1, arrangerVolumePolish=readInt(VOLUME_POLISH,1,0,1)==1;
    /** "Theme default" is gone from the list: without a tint, "Tints Default" is the same. */
    static int storedAccent(int saved){return saved==0?TINT_ACCENT:saved;}
    private static final int[] ACCENT_ORDER={TINT_ACCENT,STOCK_ACCENT,1,2,4,5,6,7,8,9,10,11,3};
    public static String[] accentNames(){return new String[]{"Tints Default","Bitwig stock","White","Soft white","Orange","Rose","Violet","Blue","Cyan","Mint","Green","Gold","Custom RGB"};}
    public static int accentIndex(){for(int i=0;i<ACCENT_ORDER.length;i++)if(ACCENT_ORDER[i]==toolbarAccent)return i;return 0;}
    public static void accentIndex(int i){toolbarAccent(ACCENT_ORDER[Math.max(0,Math.min(ACCENT_ORDER.length-1,i))]);}
    public static int toolbarAccent(){return toolbarAccent;}
    public static void toolbarAccent(int n){int value=Math.max(0,Math.min(MAX_ACCENT,n));if(value!=toolbarAccent){toolbarAccent=value;writeInt(TOOLBAR_ACCENT,value);accentChanged();}}
    public static double toolbarRed(){return toolbarRed;}
    public static double toolbarGreen(){return toolbarGreen;}
    public static double toolbarBlue(){return toolbarBlue;}
    public static void toolbarRed(double n){if(Double.isFinite(n)){int value=channel(n);if(value!=toolbarRed){toolbarRed=value;writeInt(TOOLBAR_RED,value);if(toolbarAccent==3)accentChanged();}}}
    public static void toolbarGreen(double n){if(Double.isFinite(n)){int value=channel(n);if(value!=toolbarGreen){toolbarGreen=value;writeInt(TOOLBAR_GREEN,value);if(toolbarAccent==3)accentChanged();}}}
    public static void toolbarBlue(double n){if(Double.isFinite(n)){int value=channel(n);if(value!=toolbarBlue){toolbarBlue=value;writeInt(TOOLBAR_BLUE,value);if(toolbarAccent==3)accentChanged();}}}
    public static boolean inspectorAlternate(){return inspectorAlternate;}
    public static void inspectorAlternate(boolean n){inspectorAlternate=n;writeInt(INSPECTOR_ALT,n?1:0);}
    public static boolean samplerGlass(){return samplerGlass;}
    public static void samplerGlass(boolean n){samplerGlass=n;writeInt(SAMPLER_GLASS,n?1:0);}
    public static boolean arrangerVolumePolish(){return arrangerVolumePolish;}
    public static void arrangerVolumePolish(boolean n){arrangerVolumePolish=n;writeInt(VOLUME_POLISH,n?1:0);}
    private static final Path ARRANGER_OUTLINE=DIR.resolve("dreirox-liquid-glass-arranger-outline-beta5.txt");
    private static volatile int arrangerOutline=readInt(ARRANGER_OUTLINE,18,0,100);
    public static double arrangerOutline(){return arrangerOutline;}
    public static void arrangerOutline(double n){if(Double.isFinite(n)){arrangerOutline=percent(n);writeInt(ARRANGER_OUTLINE,arrangerOutline);}}
    private static final Path BETA3_DETAILS=DIR.resolve("dreirox-liquid-glass-details-beta3.txt"), EDGE_SHADE=DIR.resolve("dreirox-liquid-glass-edge-shade-beta3.txt");
    private static volatile boolean beta3Details=readInt(BETA3_DETAILS,1,0,1)==1,edgeShadeRemoval=readInt(EDGE_SHADE,1,0,1)==1;
    public static boolean beta3Details(){return beta3Details;}
    public static void beta3Details(boolean n){beta3Details=n;writeInt(BETA3_DETAILS,n?1:0);}
    public static boolean edgeShadeRemoval(){return edgeShadeRemoval;}
    public static void edgeShadeRemoval(boolean n){edgeShadeRemoval=n;writeInt(EDGE_SHADE,n?1:0);}
    // Profiles are non-destructive overlays. Custom settings remain the original
    // stored values, and are restored immediately on choosing Custom.
    private static final Path OPACITY_PROFILE=DIR.resolve("dreirox-liquid-glass-opacity-profile-beta4.txt"),
        TINT_PALETTE=DIR.resolve("dreirox-liquid-glass-tint-palette-beta4.txt"),
        INSPECTOR_CHAIN_ROWS=DIR.resolve("dreirox-liquid-glass-inspector-chain-rows-beta4.txt");
    private static volatile int opacityProfile=readInt(OPACITY_PROFILE,0,0,3),
        tintPalette=readInt(TINT_PALETTE,4,0,MAX_PALETTE);
    private static volatile boolean inspectorChainRows=readInt(INSPECTOR_CHAIN_ROWS,1,0,1)==1;
    // Browser, Inspector, Device chain, Arranger, Mixer, Detail Editor,
    // Window/transport, central transport display, popup/dashboard.
    private static final int[][] PROFILE_OPACITY={
        {30,25,20,28,30,25,33,38,45},
        {43,35,30,38,40,35,45,55,65},
        {72,65,62,70,65,65,70,78,85}
    };
    public static int opacityProfile(){return opacityProfile;}
    public static void opacityProfile(int n){opacityProfile=Math.max(0,Math.min(3,n));writeInt(OPACITY_PROFILE,opacityProfile);}
    private static double profileOpacity(int panel,int custom){
        int selected=opacityProfile;
        return selected==0||panel<1||panel>9?custom:PROFILE_OPACITY[selected-1][panel-1];
    }
    private static final int[][] PALETTES={{24,38,56},{53,39,31},{48,34,61},{10,36,26},{15,43,43},{22,32,58},{41,31,53},{54,29,39},{52,38,27},{34,40,46},{17,20,25},{36,122,170},{62,62,62},{54,12,20},{15,32,19},{50,51,54}};
    static{if(tintPalette==0)tintPalette=fromSavedTint(tint,red,green,blue);}
    /** The tint settings from before the palettes are gone from the list. Who still used them gets the entry that looks most like them. */
    static int fromSavedTint(int mode,int r,int g,int b){
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));
        if(mode!=2)return mode==1?5:4;
        if(max-min<8)return 5;
        int best=5;double nearest=Double.MAX_VALUE;
        for(int i=0;i<PALETTES.length;i++){
            int[] c=PALETTES[i];int top=Math.max(c[0],Math.max(c[1],c[2])),low=Math.min(c[0],Math.min(c[1],c[2]));
            if(top-low<8||i==AERO_PALETTE-3)continue;
            double dr=(double)r/max-(double)c[0]/top,dg=(double)g/max-(double)c[1]/top,db=(double)b/max-(double)c[2]/top,d=dr*dr+dg*dg+db*db;
            if(d<nearest){nearest=d;best=i<3?i+1:i+3;}
        }
        return best;
    }
    /** The list in the settings starts with palette 1. */
    private static final String[] TINTS={"Cool slate","Warm smoke","Violet dusk","Theme background","Neutral dark","Black Pine","Deep Lagoon","Midnight Fjord","Velvet Orchid",
        "Black Cherry","Burnished Copper","Storm Glass","Obsidian","Frutiger Aero","Classic","Carmine Red","Deep Forest","Silver Ember"}; // saved numbers, from 1
    private static final Integer[] TINT_ORDER=java.util.stream.IntStream.rangeClosed(1,TINTS.length).boxed().sorted(java.util.Comparator.comparing(p->TINTS[p-1],String.CASE_INSENSITIVE_ORDER)).toArray(Integer[]::new);
    /** Alphabetical, while the saved numbers stay as they are. */
    public static String[] tintNames(){return java.util.Arrays.stream(TINT_ORDER).map(p->TINTS[p-1]).toArray(String[]::new);}
    public static int tintIndex(int palette){for(int i=0;i<TINT_ORDER.length;i++)if(TINT_ORDER[i]==palette)return i;return 0;}
    public static int tintChoice(){return tintIndex(Math.max(1,tintPalette));}
    public static void tintChoice(int n){tintPalette(TINT_ORDER[Math.max(0,Math.min(TINT_ORDER.length-1,n))]);}
    public static int tintPalette(){return tintPalette;}
    public static void tintPalette(int n){int value=n>MAX_PALETTE?5:Math.max(0,n);if(value!=tintPalette){
        boolean before=classicAccent();tintPalette=value;writeInt(TINT_PALETTE,tintPalette);
        if(before!=classicAccent()&&toolbarAccent!=TINT_ACCENT)accentChanged();
        tintChanged();}}
    public static int effectiveTint(){return tintPalette==0?tint:tintPalette==4?0:tintPalette==5?1:2;}
    private static final int OBSIDIAN=10;
    private static final Path MENU_BLUR=DIR.resolve("dreirox-liquid-glass-menu-blur-exp23.txt"),LIGHT_EFFECTS=DIR.resolve("dreirox-liquid-glass-light-effects-exp23.txt");
    private static volatile boolean menuBlur=readInt(MENU_BLUR,1,0,1)==1,lightEffects=readInt(LIGHT_EFFECTS,0,0,1)==1;
    public static boolean menuBlur(){return menuBlur;}
    public static void menuBlur(boolean n){menuBlur=n;writeInt(MENU_BLUR,n?1:0);}
    /** For slow computers: no reflections and shaded icons, fewer slices in the "Glass" backdrop, no blur behind menus. */
    public static boolean lightEffects(){return lightEffects;}
    public static void lightEffects(boolean n){if(n!=lightEffects){lightEffects=n;writeInt(LIGHT_EFFECTS,n?1:0);Runnable callback=lookChange;if(callback!=null)callback.run();}}
    private static final Path GLASS_STYLE=DIR.resolve("dreirox-liquid-glass-style-exp19.txt");
    private static volatile int glassStyle=readInt(GLASS_STYLE,1,0,1);
    /** 0 = soft, 1 = Liquid Glass. */
    public static int glassStyle(){return glassStyle;}
    public static boolean liquid(){return glassStyle==1&&!lightEffects;}
    public static void glassStyle(int value){int n=value==0?0:1;if(n!=glassStyle){glassStyle=n;writeInt(GLASS_STYLE,n);Runnable callback=lookChange;if(callback!=null)callback.run();}}
    private static final Path BROWSER_ICONS=DIR.resolve("dreirox-liquid-glass-browser-icons-exp12.txt");
    private static volatile int browserIcons=readInt(BROWSER_ICONS,1,0,2);
    /** 0 = Bitwig's own, 1 = match the tint, 2 = color by type. */
    public static int browserIcons(){return browserIcons;}
    public static void browserIcons(int value){int n=value<0||value>2?1:value;if(n!=browserIcons){browserIcons=n;writeInt(BROWSER_ICONS,n);Runnable callback=lookChange;if(callback!=null)callback.run();}}
    private static final Path TINT_INTENSITY=DIR.resolve("dreirox-liquid-glass-tint-intensity-rc13.txt");
    private static volatile int tintIntensity=readInt(TINT_INTENSITY,100,0,100);
    private static volatile int[][] shown=shownPalettes(tintIntensity);
    // Frutiger Aero is already bright and Obsidian is meant to stay near black.
    private static int[][] shownPalettes(int intensity){
        int[][] result=new int[PALETTES.length][];
        for(int i=0;i<result.length;i++)result[i]=i==OBSIDIAN||i==AERO_PALETTE-3||i==CLASSIC_PALETTE-3?PALETTES[i]:blend(PALETTES[i],fullColor(i),intensity/100d);
        return result;
    }
    public static double tintIntensity(){return tintIntensity;}
    // Hues that end up next to each other at full brightness get a color of their own: Cool slate, Warm smoke, Violet dusk, Velvet Orchid, Burnished Copper.
    // Carmine Red is the pigment's own red; Deep Forest stays a dark green next to the brighter Black Pine.
    private static int[] fullColor(int i){
        return switch(i){case 0->new int[]{72,114,150};case 1->new int[]{128,106,94};case 2->new int[]{116,96,176};case 6->new int[]{150,80,166};case 8->new int[]{172,92,48};case CARMINE_PALETTE-3->new int[]{150,8,28};case FOREST_PALETTE-3->new int[]{26,74,38};case SILVER_PALETTE-3->new int[]{112,114,118};default->GlassPalette.vividTint(PALETTES[i],1);};
    }
    private static int[] blend(int[] a,int[] b,double t){int[] c=new int[3];for(int k=0;k<3;k++)c[k]=(int)Math.round(a[k]+(b[k]-a[k])*t);return c;}
    public static void tintIntensity(double n){if(Double.isFinite(n)){int v=percent(n);if(v!=tintIntensity){shown=shownPalettes(v);tintIntensity=v;writeInt(TINT_INTENSITY,v);tintChanged();}}}
    private static int paletteIndex(){int p=tintPalette;return p>=6?p-3:p>=1&&p<=3?p-1:-1;}
    /** The tint is bright enough that neutral surfaces would look like holes in it, so they take its color too. */
    public static boolean vivid(){int i=paletteIndex();return i>=0&&i!=OBSIDIAN&&!classic()&&(aero()||tintIntensity>=25);}
    private static double paletteChannel(int channel,int custom){int i=paletteIndex();return i<0?custom:shown[i][channel];}
    public static double effectiveRed(){return paletteChannel(0,red);}
    public static double effectiveGreen(){return paletteChannel(1,green);}
    public static double effectiveBlue(){return paletteChannel(2,blue);}
    /** Its transport display is light, with black print. Weak tints are too dark for that. */
    public static boolean litDisplay(){return silver()&&vivid();}
    /** Meant as a light theme. */
    public static boolean silver(){return tintPalette==SILVER_PALETTE;}
    public static boolean aero(){return tintPalette==AERO_PALETTE;}
    /** Close to Bitwig 5: plain grey glass with Bitwig's own accent colors unless another accent was chosen. */
    public static boolean classic(){return tintPalette==CLASSIC_PALETTE;}
    static final int CLASSIC_ORANGE=0xFF8713,SQUARE_ROUNDNESS=24,SQUARE_RADIUS=3;
    /** "Rounded buttons, fields and sliders" is off: small corners like Bitwig's own, but still glass. */
    public static boolean squarer(){return !pillControls;}
    private static boolean classicAccent(){return classic()&&(toolbarAccent==0||toolbarAccent==TINT_ACCENT);}
    /** Accent matching the current tint, or -1 when no tint color is in use. */
    public static int tintAccentRgb(){
        return effectiveTint()!=2?-1:classic()?CLASSIC_ORANGE:aero()?0x5FE0F2:tintPalette==CARMINE_PALETTE?0xFF8791:tintPalette==FOREST_PALETTE?0x93D69B:tintPalette==SILVER_PALETTE?0xFF7350:GlassPalette.tintAccentRgb((int)effectiveRed(),(int)effectiveGreen(),(int)effectiveBlue());
    }
    // "Tints Default" resolves to a custom color taken from the tint, or to the theme's own accent without one.
    public static int accentChoice(){return classicAccent()?STOCK_ACCENT:toolbarAccent!=TINT_ACCENT?toolbarAccent:tintAccentRgb()<0?0:3;}
    private static int accentChannel(int shift,int custom){int rgb=toolbarAccent==TINT_ACCENT||classicAccent()?tintAccentRgb():-1;return rgb<0?custom:(rgb>>>shift)&255;}
    public static int accentRed(){return accentChannel(16,toolbarRed);}
    public static int accentGreen(){return accentChannel(8,toolbarGreen);}
    public static int accentBlue(){return accentChannel(0,toolbarBlue);}
    private static final Path METER_COLORS=DIR.resolve("dreirox-liquid-glass-meter-colors-rc10.txt"),
        DIALOG_TINT=DIR.resolve("dreirox-liquid-glass-dialog-tint-rc10.txt"),
        TOOLBAR_GROUPS=DIR.resolve("dreirox-liquid-glass-toolbar-groups-rc10.txt");
    private static volatile int meterColors=readInt(METER_COLORS,1,0,2);
    private static volatile boolean dialogTint=readInt(DIALOG_TINT,1,0,1)==1,toolbarGroups=readInt(TOOLBAR_GROUPS,1,0,1)==1;
    private static final Path LOOK_CONTRAST=DIR.resolve("dreirox-liquid-glass-look-contrast-rc12.txt"),
        LOOK_BRIGHTNESS=DIR.resolve("dreirox-liquid-glass-look-brightness-rc12.txt"),
        LOOK_INTENSITY=DIR.resolve("dreirox-liquid-glass-look-intensity-rc12.txt");
    /** One immutable snapshot, so a color is never adjusted with half-updated settings. table==null means unchanged. */
    private record Look(int contrast,int brightness,int intensity,int[] table){
        static Look of(int c,int b,int i){return new Look(c,b,i,c==100&&b==100&&i==100?null:GlassPalette.lookTable(c,b));}
    }
    private static volatile Look look=Look.of(readInt(LOOK_CONTRAST,100,0,200),readInt(LOOK_BRIGHTNESS,100,0,200),readInt(LOOK_INTENSITY,100,0,200));
    private static volatile Runnable lookChange;
    public static void onLookChanged(Runnable callback){lookChange=callback;}
    public static int look(int argb){Look now=look;return now.table()==null?argb:GlassPalette.look(argb,now.table(),now.intensity());}
    public static double contrast(){return look.contrast();}
    public static double brightness(){return look.brightness();}
    public static double intensity(){return look.intensity();}
    private static int lookValue(double n){return (int)Math.round(Math.max(0,Math.min(200,n)));}
    public static void contrast(double n){if(Double.isFinite(n)){int v=lookValue(n);setLook(Look.of(v,look.brightness(),look.intensity()));writeInt(LOOK_CONTRAST,v);}}
    public static void brightness(double n){if(Double.isFinite(n)){int v=lookValue(n);setLook(Look.of(look.contrast(),v,look.intensity()));writeInt(LOOK_BRIGHTNESS,v);}}
    public static void intensity(double n){if(Double.isFinite(n)){int v=lookValue(n);setLook(Look.of(look.contrast(),look.brightness(),v));writeInt(LOOK_INTENSITY,v);}}
    private static void setLook(Look next){look=next;Runnable callback=lookChange;if(callback!=null)callback.run();}
    /** 0 Bitwig colors, 1 white to tint, 2 white to accent. */
    public static int meterColors(){return meterColors;}
    public static void meterColors(int n){meterColors=Math.max(0,Math.min(2,n));writeInt(METER_COLORS,meterColors);}
    /** -1 only for "Bitwig default". A grey tint with a grey accent, as in "Theme background", has no color to offer: Bitwig's orange then. */
    public static int meterTopRgb(){
        int top=GlassPalette.meterTopRgb(meterColors,tintAccentRgb(),GlassPalette.accentRgb(accentChoice(),accentRed(),accentGreen(),accentBlue()));
        return top<0&&meterColors>0?CLASSIC_ORANGE:top;
    }
    public static boolean dialogTint(){return dialogTint;}
    public static void dialogTint(boolean n){dialogTint=n;writeInt(DIALOG_TINT,n?1:0);}
    public static boolean toolbarGroups(){return toolbarGroups;}
    public static void toolbarGroups(boolean n){toolbarGroups=n;writeInt(TOOLBAR_GROUPS,n?1:0);}
    public static boolean inspectorChainRows(){return inspectorChainRows;}
    public static void inspectorChainRows(boolean n){inspectorChainRows=n;writeInt(INSPECTOR_CHAIN_ROWS,n?1:0);}
    private static final Path HIERARCHY_STRENGTH=DIR.resolve("dreirox-liquid-glass-hierarchy-strength-v96.txt");
    private static volatile int hierarchyStrength=readInt(HIERARCHY_STRENGTH,45,0,100);
    public static double hierarchyStrength(){return hierarchyStrength;}
    public static void hierarchyStrength(double n){if(Double.isFinite(n)){hierarchyStrength=percent(n);writeInt(HIERARCHY_STRENGTH,hierarchyStrength);}}
    private static final Path DIALOG_GLASS=DIR.resolve("dreirox-liquid-glass-dialogGlass-v93.txt");
    private static volatile boolean dialogGlass=readInt(DIALOG_GLASS,1,0,1)==1;
    public static boolean dialogGlass(){return dialogGlass;}
    public static void dialogGlass(boolean n){dialogGlass=n;writeInt(DIALOG_GLASS,n?1:0);}
    private static final Path DIALOG_OPACITY=DIR.resolve("dreirox-liquid-glass-dialogOpacity-v93.txt");
    private static volatile int dialogOpacity=readInt(DIALOG_OPACITY,45,0,100);
    public static double customDialogOpacity(){return dialogOpacity;}
    public static double dialogOpacity(){return profileOpacity(9,dialogOpacity);}
    private static final Path NOTIFICATION_TONE=DIR.resolve("dreirox-liquid-glass-notificationTone-beta8.txt");
    private static volatile int notificationTone=readInt(NOTIFICATION_TONE,1,0,2);
    private static volatile Runnable notificationChange,controlTintChange;
    public static void onControlTintChanged(Runnable callback){controlTintChange=callback;}
    private static void tintChanged(){
        if(toolbarAccent==TINT_ACCENT)accentChanged();
        Runnable repaint=lookChange;if(repaint!=null)repaint.run();
        if(notificationTone==1)notificationChanged();
        else {Runnable callback=controlTintChange;if(callback!=null)callback.run();}
    }
    /** 0 neutral graphite, 1 follow tint palette (default if not saved), 2 lighter frosted. */
    public static int notificationTone(){return notificationTone;}
    public static void notificationTone(int n){int value=Math.max(0,Math.min(2,n));if(value!=notificationTone){notificationTone=value;writeInt(NOTIFICATION_TONE,value);notificationChanged();}}
    public static void onNotificationChanged(Runnable callback){notificationChange=callback;}
    private static void notificationChanged(){Runnable callback=notificationChange;if(callback!=null)callback.run();}
    public static void dialogOpacity(double n){if(Double.isFinite(n)){dialogOpacity=(int)Math.round(Math.max(0,Math.min(100,n)));writeInt(DIALOG_OPACITY,dialogOpacity);}}
    private static final Path GRID_POLISH=DIR.resolve("dreirox-liquid-glass-gridLinePolish-v93.txt");
    private static volatile boolean gridLinePolish=readInt(GRID_POLISH,1,0,1)==1;
    public static boolean gridLinePolish(){return gridLinePolish;}
    public static void gridLinePolish(boolean n){gridLinePolish=n;writeInt(GRID_POLISH,n?1:0);}
    private static final Path GRID_STROKE_OPACITY=DIR.resolve("dreirox-liquid-glass-gridStrokeOpacity-v93.txt");
    private static volatile int gridStrokeOpacity=readInt(GRID_STROKE_OPACITY,16,0,100);
    public static double gridStrokeOpacity(){return gridStrokeOpacity;}
    public static void gridStrokeOpacity(double n){if(Double.isFinite(n)){gridStrokeOpacity=(int)Math.round(Math.max(0,Math.min(100,n)));writeInt(GRID_STROKE_OPACITY,gridStrokeOpacity);}}
    private static final Path DRUM_GLASS=DIR.resolve("dreirox-liquid-glass-drumGlass-v93.txt");
    private static volatile boolean drumGlass=readInt(DRUM_GLASS,1,0,1)==1;
    public static boolean drumGlass(){return drumGlass;}
    public static void drumGlass(boolean n){drumGlass=n;writeInt(DRUM_GLASS,n?1:0);}
    private static final Path MOD_GLASS=DIR.resolve("dreirox-liquid-glass-modulatorGlass-v93.txt");
    private static volatile boolean modulatorGlass=readInt(MOD_GLASS,1,0,1)==1;
    public static boolean modulatorGlass(){return modulatorGlass;}
    public static void modulatorGlass(boolean n){modulatorGlass=n;writeInt(MOD_GLASS,n?1:0);}
    public static Path scanPath(){return DIR.resolve("dreirox-liquid-glass-opacity-scan-beta1.tsv");}
    public static void registerScanChange(Runnable change){scanChange=change;}
    public static void opacityScan(boolean value){
        synchronized(GlassState.class){
            if(opacityScan==value)return;
            if(value)scanEpoch++;
            opacityScan=value;
        }
        Runnable change=scanChange;
        if(change!=null)change.run();
        log("Opacity scanner enabled="+value+" epoch="+scanEpoch);
    }
    public static void toggleOpacityScan(){
        long now=System.nanoTime();
        if(lastScanToggle!=0&&now-lastScanToggle<300000000L)return;
        lastScanToggle=now;
        opacityScan(!opacityScan);
    }
    public static void scanOverlay(boolean value){
        if(scanOverlay==value)return;
        scanOverlay=value;
        Runnable change=scanChange;
        if(opacityScan&&change!=null)change.run();
    }
    private static volatile boolean widgetInspector=false;
    private static volatile int widgetInspectorEpoch=0;
    private static volatile Runnable inspectorIndicatorRefresh;
    private static volatile java.util.function.Consumer<String> inspectorMaterialActions;
    public static void registerInspectorMaterialActions(java.util.function.Consumer<String> handler){inspectorMaterialActions=handler;}
    public static void inspectorMaterialAction(String action){var handler=inspectorMaterialActions;if(widgetInspector&&handler!=null)handler.accept(action);}
    public static void registerInspectorIndicatorRefresh(Runnable refresh){inspectorIndicatorRefresh=refresh;}
    private static void refreshInspectorIndicator(){
        Runnable refresh=inspectorIndicatorRefresh;
        if(refresh!=null)try{refresh.run();}catch(RuntimeException|AssertionError|LinkageError e){once("widget-inspector-indicator-refresh", "Widget inspector indicator refresh failed: "+e);}
    }
    public static boolean widgetInspector(){return widgetInspector;}
    public static int widgetInspectorEpoch(){return widgetInspectorEpoch;}
    public static synchronized void widgetInspector(boolean n){
        if(n==widgetInspector)return;
        widgetInspectorEpoch++;
        widgetInspector=n;
        refreshInspectorIndicator();
        log("Widget inspector enabled="+n+" epoch="+widgetInspectorEpoch);
        if(n)widgetInspectorReport("Liqwig Glass Beta 3.1 | Widget Inspector\nTime: "+Instant.now()+"\nEpoch: "+widgetInspectorEpoch+"\nCapture enabled; waiting for a pointer event in the project window.\n");
    }
    // A held shortcut can produce action events every 30 ms. Re-arm only
    // after a quiet interval; direct preference changes remain immediate.
    private static long lastInspectorAction=0;
    private static final long INSPECTOR_ACTION_QUIET_NS=750_000_000L;
    public static synchronized void toggleWidgetInspector(){
        long now=System.nanoTime();
        long previous=lastInspectorAction;
        lastInspectorAction=now;
        if(previous!=0 && now-previous<INSPECTOR_ACTION_QUIET_NS){
            once("widget-inspector-repeat", "Widget inspector repeated action suppressed (750 ms quiet interval)");
            return;
        }
        log("Widget inspector action invoked: bitwig_liquid_glass_toggle_widget_inspector");
        widgetInspector(!widgetInspector);
    }
    // Capture publication is serialized with toggling. A stale pointer event
    // from a previous epoch must not replace a frozen report.
    public static synchronized void widgetInspectorCapture(String report,int epoch,boolean recognizedPanel){
        if(!widgetInspector || widgetInspectorEpoch!=epoch)return;
        widgetInspectorReport(report);
        if(recognizedPanel)writeInspectorReport("dreirox-liquid-glass-widget-inspector-last-panel",report);
    }
    public static synchronized void widgetInspectorReport(String report){
        writeInspectorReport("dreirox-liquid-glass-widget-inspector",report);
    }
    public static synchronized void materialPreviewReport(String report){writeInspectorReport("dreirox-liquid-glass-material-preview",report);}
    // Deduplicate by semantic signature, not timestamp, bounds, or repaint count.
    // Histories persist; keys are bounded and live only for this process.
    private static final Set<String> discoveryKeys=new HashSet<>(), blockedKeys=new HashSet<>(), attemptKeys=new HashSet<>();
    public static synchronized void materialAttemptReport(String key,String report){
        appendMaterialRecord("dreirox-liquid-glass-material-attempts","dreirox-liquid-glass-material-last-attempt",attemptKeys,key,report);
    }
    public static synchronized void materialDiscoveryReport(String key,String report){
        appendMaterialRecord("dreirox-liquid-glass-material-discoveries","dreirox-liquid-glass-material-last-discovery",discoveryKeys,key,report);
    }
    public static synchronized boolean materialBlockedReport(String key,String report){
        return appendMaterialRecord("dreirox-liquid-glass-material-blocked-targets","dreirox-liquid-glass-material-last-blocked",blockedKeys,key,report);
    }
    private static boolean appendMaterialRecord(String history,String latest,Set<String> keys,String key,String report){
        try{
            Files.createDirectories(DIR);
            if(!keys.contains(key)){
                if(keys.size()>=4096){once("material-history-limit:"+history,"Material history key limit reached; latest report still updated");}
                else{
                    Files.writeString(DIR.resolve(history+".txt"),report+"\n---\n\n",StandardOpenOption.CREATE,StandardOpenOption.APPEND);
                    keys.add(key);
                }
            }
            writeInspectorReport(latest,report);
            return true;
        }catch(Exception e){once("material-history-io:"+history,"Material history failed: "+e);return false;}
    }
    private static void writeInspectorReport(String basename,String report){
        try{
            Files.createDirectories(DIR);
            Path out=DIR.resolve(basename+".txt");
            Path temp=DIR.resolve(basename+".tmp");
            Files.writeString(temp,report);
            try{Files.move(temp,out,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException e){Files.move(temp,out,StandardCopyOption.REPLACE_EXISTING);}
        }catch(Exception e){once("widget-inspector-io:"+basename,"Widget inspector report failed: "+e);}
    }
    // Session-only diagnostics: never restore the debug palette after a restart.
    private static final int debugPanel=0;
    public static int debugPanel(){return debugPanel;}
    private static volatile int mixerMapEpoch=0;
    public static int mixerMapEpoch(){return mixerMapEpoch;}
    private static volatile int browserMapEpoch=0;
    public static int browserMapEpoch(){return browserMapEpoch;}
    private static volatile int inspectorMapEpoch=0;
    public static int inspectorMapEpoch(){return inspectorMapEpoch;}
    private static volatile int editorMapEpoch=0;
    public static int editorMapEpoch(){return editorMapEpoch;}
    public static int get(){return mode;}
    public static int material(){return mode==8?0:1;}
    public static void material(int n){set(n==0?8:9);}
    private static void set(int n){mode=n==8?8:9; try{Files.createDirectories(DIR);Files.writeString(CFG,Integer.toString(mode));}catch(Exception e){once("config-error",e.toString());}}
    /** Claim a bounded one-time log slot before constructing expensive paint diagnostics. */
    public static boolean claimLog(String key){return SEEN.size()<500 && SEEN.add(key);}
    public static boolean detailedPaintDiagnostics(){return opacityScan()||widgetInspector()||debugPanel()!=0;}
    public static void once(String key,String message){if(claimLog(key))log(message);}
    private static final Path LEFTOVERS=DIR.resolve("dreirox-liquid-glass-soften-leftovers.txt");
    private static final Path FAST_TIMELINE=DIR.resolve("dreirox-liquid-glass-exp-fast-timeline.txt");
    private static volatile boolean fastTimeline=readInt(FAST_TIMELINE,1,0,1)==1;
    /** Keep the arranger's tracks as a finished picture, as Bitwig does without the mod, instead of redrawing every clip. */
    public static boolean fastTimeline(){return fastTimeline;}
    public static void fastTimeline(boolean n){fastTimeline=n;writeInt(FAST_TIMELINE,n?1:0);Runnable repaint=lookChange;if(repaint!=null)repaint.run();}
    private static final Path SURFACES=DIR.resolve("dreirox-liquid-glass-exp-surfaces.txt"),ALL_SETTINGS=DIR.resolve("dreirox-liquid-glass-exp-all-settings.txt");
    private static volatile boolean surfaces=readInt(SURFACES,1,0,1)==1,allSettings=readInt(ALL_SETTINGS,0,0,1)==1;
    /** All panels are glass by default instead of by a list of known parts. */
    public static boolean surfaces(){return surfaces;}
    public static void surfaces(boolean n){surfaces=n;writeInt(SURFACES,n?1:0);}
    public static boolean allSettings(){return allSettings;}
    public static void allSettings(boolean n){allSettings=n;writeInt(ALL_SETTINGS,n?1:0);}
    private static volatile boolean softenLeftovers=readInt(LEFTOVERS,1,0,1)==1;
    public static boolean softenLeftovers(){return softenLeftovers;}
    public static void softenLeftovers(boolean n){softenLeftovers=n;writeInt(LEFTOVERS,n?1:0);}
    private static final Path DETAILED_LOG=DIR.resolve("dreirox-liquid-glass-detailed-log.txt");
    private static volatile boolean detailedLog=readInt(DETAILED_LOG,0,0,1)==1;
    public static boolean detailedLog(){return detailedLog;}
    /** Also read by the native component when Bitwig starts. */
    public static void detailedLog(boolean n){detailedLog=n;writeInt(DETAILED_LOG,n?1:0);}
    private static final java.util.regex.Pattern PROBLEM=java.util.regex.Pattern.compile("fail|error|fallback|unavailable|missing|exception",java.util.regex.Pattern.CASE_INSENSITIVE);
    public static boolean isProblem(String message){return message!=null&&PROBLEM.matcher(message).find();}
    /** Writes problems only, unless the detailed log is on. The file starts over at 2 MB. */
    public static synchronized void log(String message){
        if(!detailedLog&&!isProblem(message))return;
        String s="[liqwig-glass Beta 3.1] "+Instant.now()+" "+message;
        System.err.println(s);
        try{
            Files.createDirectories(DIR);
            if(Files.exists(LOG)&&Files.size(LOG)>2_000_000)Files.delete(LOG);
            Files.writeString(LOG,s+System.lineSeparator(),StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        }catch(Exception ignored){}
    }
}
