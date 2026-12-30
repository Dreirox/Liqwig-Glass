import dev.dreirox.glass.GlassState;
import java.nio.file.*;
// The existing JNI export uses this class name. Keep it stable for beta7 and 7.1.
public final class LiquidGlassNativeProbe {
    private LiquidGlassNativeProbe(){}
    private static native long snapshot();
    /** One panel of the list for windows of this size; the last one completes it. True if the list is new. */
    private static native boolean panel(int width,int height,int index,int count,long box);
    /** Removes the square Windows shadow of the menu window of this size, and blurs what is behind it. True if it is blurred. */
    private static native boolean menu(int width,int height,boolean blur);
    private static java.lang.ref.WeakReference<duh> menu;private static boolean menuBlurred;private static int menuTries;
    static synchronized boolean blurredMenu(duh root){
        if(!loaded)return false;
        if(menu==null||menu.get()!=root){menu=new java.lang.ref.WeakReference<>(root);menuBlurred=false;menuTries=0;}
        if(menuBlurred||menuTries>=4)return menuBlurred;
        try{menuTries++;return menuBlurred=menu((int)root.SLz(),(int)root.skO(),GlassState.menuBlur()&&!GlassState.lightEffects()&&!GlassState.vulkan());}
        catch(LinkageError missing){menuTries=4;GlassState.once("menu-window","Menu window fallback: "+missing);return false;}
    }
    private static native void dim(int percent);
    private static int dimmed=40; // as in the native part
    /** The dark veil on the "Glass" backdrop. */
    static synchronized void dimming(int percent){
        if(!loaded||percent==dimmed)return;
        dimmed=percent;try{dim(percent);}catch(LinkageError missing){GlassState.once("glass-dimming","Glass dimming fallback: "+missing);}
    }
    /** For the "Glass" backdrop. True if something changed. */
    static synchronized boolean panels(int width,int height,java.util.List<LiquidPanels.Box> boxes){
        if(!loaded)return false;
        try{
            boolean changed=false;
            if(boxes.isEmpty())return panel(width,height,0,0,0);
            for(int i=0;i<boxes.size();i++)changed=panel(width,height,i,boxes.size(),boxes.get(i).packed());
            return changed;
        }catch(LinkageError missing){GlassState.once("liquid-panels","Liquid panels fallback: "+missing);return false;}
    }
    private static boolean attempted,loaded,reported;
    public static synchronized void stage(){
        try{
            if(!attempted){
                attempted=true;
                String app=System.getenv("LOCALAPPDATA");
                if(app==null||!System.getProperty("os.name","").startsWith("Windows"))return;
                Path dll=GlassState.bundledNative();
                if(dll==null)dll=Path.of(app,"Bitwig Studio","LiquidGlassNativeProbe","liquid-glass-native-probe.dll");
                if(!Files.isRegularFile(dll,LinkOption.NOFOLLOW_LINKS)){
                    GlassState.once("no-dll","Windows backdrop DLL missing. Using Java styling only.");
                    return;
                }
                System.load(dll.toAbsolutePath().toString());
                loaded=true;
            }
            if(loaded){long info=snapshot();if(!reported){reported=true;GlassState.windowsInfo(info);}}
        }catch(RuntimeException|LinkageError e){
            loaded=false;
            GlassState.once("native-load","Windows backdrop unavailable. "+e);
        }
    }
}
