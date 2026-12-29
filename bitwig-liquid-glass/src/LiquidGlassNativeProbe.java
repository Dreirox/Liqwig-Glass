import dev.dreirox.glass.GlassState;
import java.nio.file.*;
// The existing JNI export uses this class name. Keep it stable for beta7 and 7.1.
public final class LiquidGlassNativeProbe {
    private LiquidGlassNativeProbe(){}
    private static native long snapshot();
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
