import bml.api.Bml;
import dev.dreirox.glass.GlassState;
import dev.dreirox.glass.GlassPalette;
import java.io.*;
import java.nio.file.*;
import java.lang.ref.WeakReference;
import java.util.*;

/** Named-theme bridge. No widget-specific accent or knob renderer replacements. */
final class GlassThemeRuntime {
    private static final GlassPalette PALETTE=load();
    private static final boolean ACTIVE=PALETTE!=null;
    private static volatile Map<String,Ieo> colors;
    private record Entry(String name,WeakReference<eeC> slot){}
    private static final ArrayList<Entry> slots=new ArrayList<>();
    static {
        if(ACTIVE){
            GlassState.onAccentChanged(()->refresh(false));
            GlassState.onNotificationChanged(()->refresh(true));
            GlassState.onControlTintChanged(()->refresh(true));
        }
    }
    private GlassThemeRuntime(){}
    private static GlassPalette load(){
        if(!GlassState.integratedTheme()){GlassState.log("Integrated theme disabled for this launch");return null;}
        try{
            String config=System.getenv("BML_MOD_CONFIG");
            if(config!=null&&!config.isBlank()){
                Properties p=new Properties();
                try(InputStream in=Files.newInputStream(Path.of(config))){p.load(in);}
                if(GlassPalette.externalThemeSelected(p)){GlassState.log("Integrated theme bypassed: external BTE selected");return null;}
            }
            Path resource=null;
            try{resource=Bml.mod("bitwig-liquid-glass").resource("theme");}
            catch(RuntimeException|LinkageError ignored){}
            GlassPalette palette=GlassPalette.load(resource!=null&&Files.isRegularFile(resource)
                ?Files.newInputStream(resource):GlassThemeRuntime.class.getResourceAsStream("/liquid-glass/theme.bte"));
            GlassState.log("Integrated theme enabled; "+palette.roles().size()+" named colors");
            return palette;
        }catch(Exception|LinkageError failure){GlassState.log("Integrated theme unavailable; stock fallback: "+failure);return null;}
    }
    static boolean flat(){return ACTIVE&&PALETTE.flat();}
    private static Map<String,Ieo> build(){
        Map<String,Ieo> map=new HashMap<>();
        Map<String,Integer> accent=PALETTE.resolve(GlassState.toolbarAccent(),(int)GlassState.toolbarRed(),(int)GlassState.toolbarGreen(),(int)GlassState.toolbarBlue());
        Map<String,Integer> controls=PALETTE.resolveControls(accent,GlassState.effectiveTint(),
            (int)GlassState.effectiveRed(),(int)GlassState.effectiveGreen(),(int)GlassState.effectiveBlue());
        Map<String,Integer> progress=PALETTE.resolveProgress(controls,GlassState.effectiveTint(),(int)GlassState.effectiveRed(),(int)GlassState.effectiveGreen(),(int)GlassState.effectiveBlue());
        Map<String,Integer> browser=PALETTE.resolveBrowserSelection(progress,GlassState.toolbarAccent(),(int)GlassState.toolbarRed(),(int)GlassState.toolbarGreen(),(int)GlassState.toolbarBlue());
        PALETTE.resolveNotifications(browser,GlassState.notificationTone(),GlassState.effectiveTint(),
            (int)GlassState.effectiveRed(),(int)GlassState.effectiveGreen(),(int)GlassState.effectiveBlue()).forEach((name,rgba)->{
            map.put(name,new Ieo((rgba>>>24)/255f,((rgba>>>16)&255)/255f,((rgba>>>8)&255)/255f,(rgba&255)/255f));
        });
        return Map.copyOf(map);
    }
    private static Map<String,Ieo> current(){
        Map<String,Ieo> map=colors;
        if(map==null)synchronized(GlassThemeRuntime.class){if(colors==null)colors=build();map=colors;}
        return map;
    }
    static eeC registered(eeC original){
        if(!ACTIVE||original==null)return original;
        try{
            String name=original.IFc();
            if(name==null||!PALETTE.roles().containsKey(name)||GlassPalette.BROWSER_SELECTIONS.contains(name)||original.zeN()!=eeG.v33)return original;
            synchronized(GlassThemeRuntime.class){
                slots.removeIf(e->e.slot().get()==null);
                boolean known=false;
                for(Entry e:slots)if(e.slot().get()==original){known=true;break;}
                if(!known&&slots.size()<256)slots.add(new Entry(name,new WeakReference<>(original)));
            }
            apply(original,current().get(name));
        }catch(RuntimeException|AssertionError|LinkageError failure){warn("register",failure);}
        return original;
    }
    static Ieo resolve(Ieo original,eeC color){
        if(!ACTIVE||color==null||original==null)return original;
        try{
            String name=color.IFc();
            if(name==null||!PALETTE.roles().containsKey(name)||GlassPalette.BROWSER_SELECTIONS.contains(name))return original;
            Ieo replacement=current().get(name);
            return replacement!=null?replacement:original;
        }catch(RuntimeException|AssertionError|LinkageError failure){warn("resolve",failure);return original;}
    }
    static Ieo browserSelection(Ieo original,eeC color,duh widget){
        if(!ACTIVE||original==null||color==null||widget==null)return original;
        try{
            String name=color.IFc();
            if(name==null||!GlassPalette.BROWSER_SELECTIONS.contains(name)||!GlassProbe.browserSelectionWidget(widget))return original;
            Ieo value=current().get(name);
            return value==null?original:value;
        }catch(RuntimeException|AssertionError|LinkageError failure){warn("browser-selection",failure);return original;}
    }
    private static void apply(eeC color,Ieo value){
        if(value!=null&&color.zeN()==eeG.v33)color.TUp(value);
    }
    private static void refresh(boolean notification){
        if(!ACTIVE)return;
        try{
            List<Entry> snapshot;
            synchronized(GlassThemeRuntime.class){
                colors=build();
                slots.removeIf(e->e.slot().get()==null);
                snapshot=List.copyOf(slots);
            }
            // The new immutable palette is immediately available to resolve calls.
            // Best-effort notification through Bitwig's existing absolute color setter.
            for(Entry e:snapshot){
                eeC slot=e.slot().get();
                if(slot==null||!(notification?(GlassPalette.NOTIFICATION_BACKINGS.contains(e.name())||GlassPalette.CONTROL_BACKINGS.contains(e.name())||GlassPalette.PROGRESS_BACKINGS.contains(e.name())):GlassPalette.ACCENTS.contains(e.name())))continue;
                try{apply(slot,colors.get(e.name()));}
                catch(RuntimeException|AssertionError|LinkageError failure){warn("refresh-slot",failure);}
            }
        }catch(RuntimeException|AssertionError|LinkageError failure){warn("refresh",failure);}
    }
    private static void warn(String where,Throwable failure){
        if(GlassState.claimLog("integrated-theme:"+where))GlassState.log("Integrated theme "+where+" fallback: "+failure);
    }
}
