import dev.dreirox.glass.GlassPalette;
import com.bitwig.flt.document.core.iface.GgB;
import com.bitwig.graphics.dhk;
import com.bitwig.base.geom.bgM;
import com.bitwig.flt.widget.core.device.DXq;
import com.bitwig.flt.widget.core.device.AWy;
import com.bitwig.graphics.bf;
import com.bitwig.graphics.oJn;
import com.bitwig.graphics.Tl3;
import com.bitwig.graphics.rxJ;
import com.bitwig.graphics.nj2;
import com.bitwig.graphics.H3Y;
import com.bitwig.graphics.Zj3;
import com.bitwig.flt.widget.core.timeline.qFm;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import com.bitwig.base.geom.ERB;
import com.bitwig.base.geom.RK;
import com.bitwig.graphics.KGE;
import dev.dreirox.glass.GlassState;
import com.bitwig.flt.widget.core.device.Ozp;
import com.bitwig.flt.widget.core.device.x1Q;
import com.bitwig.flt.widget.core.device.Msg;
import com.bitwig.flt.widget.core.device.Xjk;
public final class GlassProbe {
    private GlassProbe(){}
    public static void afterNativeLoad(){LiquidGlassNativeProbe.stage();}
    public static void beforeSkia(){LiquidGlassNativeProbe.stage();}
    public static void beforeWindow(){LiquidGlassNativeProbe.stage();}

    // Patchbay registers custom pages after the native Advanced row. Keep the
    // native visibility binding, and put our sections in the same scroll view.
    private static final class AdvancedBuild {
        java.lang.ref.WeakReference<cGK> owner;
        java.lang.ref.WeakReference<dVD> host;
        int mode;
    }
    private static final ThreadLocal<AdvancedBuild> advancedBuild=ThreadLocal.withInitial(AdvancedBuild::new);
    static int advancedMode(String id,boolean nativeContent,boolean sameDashboard){
        if("advanced".equals(id)&&nativeContent)return 1;
        return sameDashboard&&"Liqwig Glass - Advanced".equals(id)?2:0;
    }
    public static void settingsPage(cGK owner,String id,duh content){
        AdvancedBuild b=advancedBuild.get();
        b.mode=advancedMode(id,content instanceof cGo,b.owner!=null&&b.owner.get()==owner&&b.host!=null&&b.host.get()!=null);
        if(b.mode==1){b.owner=new java.lang.ref.WeakReference<>(owner);b.host=null;}
    }
    public static dmM settingsWrap(duh content,int l,int t,int r,int bottom){
        AdvancedBuild b=advancedBuild.get();
        if(b.mode==1&&content instanceof cGo){
            dVD column=dVD.qKA(12);
            column.ATl(content);
            b.host=new java.lang.ref.WeakReference<>(column);
            content=column;
        }else if(b.mode==2){
            dVD column=b.host==null?null:b.host.get();
            if(column!=null&&content instanceof dVD){
                column.ATl(content);
                content=dVD.vKa();
                b.mode=3;
            }else b.mode=0;
        }
        return dmM.v33(content,l,t,r,bottom);
    }
    public static dXi settingsRow(dXo tabs,duh row,duh body){
        AdvancedBuild b=advancedBuild.get();
        if(b.mode==3){
            advancedBuild.remove();
            GlassState.once("native-advanced","Liqwig Glass sections added to Bitwig Advanced");
            return null; // cGK discards this result immediately.
        }
        b.mode=0;
        return tabs.v33(row,body);
    }

    public static eeC themeRegistered(eeC color){return GlassThemeRuntime.registered(color);}
    public static Ieo themeResolve(Ieo original,eeC color){return GlassThemeRuntime.resolve(original,color);}
    /** The selected project follows the tint and accent, and so does the shade at the end of a list. */
    private static Ieo dashboardList(Ieo original,eeC color,duh widget){
        if(original==null||color==null||widget==null||GlassState.effectiveTint()!=2||!GlassState.dialogTint())return original;
        try{
            String name=color.IFc();
            if("Selected Dashboard Tree".equals(name)&&darkTest()){
                int accent=GlassPalette.accentRgb(GlassState.accentChoice(),GlassState.accentRed(),GlassState.accentGreen(),GlassState.accentBlue());
                Ieo surface=shellTint(new Ieo(.22f,.22f,.22f,1f));
                int c=GlassPalette.selectedRowRgb((surface.YEn()<<16)|(surface.d3J()<<8)|surface.mQv(),accent<0?0xE0E0E0:accent);
                return new Ieo((c>>16&255)/255f,(c>>8&255)/255f,(c&255)/255f,original.FHv());
            }
            if("Grey 3".equals(name)&&widget.getClass()==dSl.class&&darkTest()&&containsPath(compactPath(widget),"aAY"))return shellTint(original);
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("dashboard-list","Dashboard list fallback: "+failure);}
        return original;
    }
    public static Ieo themeBrowserSelection(Ieo original,eeC color,duh widget){
        original=dashboardList(original,color,widget);
        return buttonText(notificationText(GlassThemeRuntime.browserSelection(original,color,widget),color,widget),color,widget);
    }
    static boolean buttonTextRole(String name){return "Dark Text".equals(name)||"Light Text".equals(name)||"Medium Light Text".equals(name);}
    private static double linear(int c){double v=Math.max(0,Math.min(255,c))/255d;return v<=.03928?v/12.92:Math.pow((v+.055)/1.055,2.4);}
    static double luminance(int r,int g,int b){return .2126*linear(r)+.7152*linear(g)+.0722*linear(b);}
    static double contrast(double a,double b){return (Math.max(a,b)+.05)/(Math.min(a,b)+.05);}
    /** 0 keep the theme's text, 1 use dark text, 2 use light text. Acts only when the text is nearly unreadable. */
    static int buttonTextFix(double text,double face){
        if(contrast(text,face)>=2)return 0;
        return contrast(face,luminance(15,18,23))>=contrast(face,luminance(245,247,250))?1:2;
    }
    // Bitwig draws active labels in the theme's "Dark Text". A theme may make that light to suit
    // its own accent, which then disappears on a white accent chosen here. Check the actual face.
    // Reading a face is itself a color lookup and comes back here. Some buttons use a text color as
    // their face, which looped until Bitwig crashed. While a face is being read, change nothing.
    private static final ThreadLocal<Boolean> readingFace=new Slot<>();
    private static Ieo buttonText(Ieo original,eeC color,duh widget){
        if(original==null||color==null||widget==null||original.cPL())return original;
        try{
            if(!buttonTextRole(color.IFc())||original.FHv()<.3f||!GlassState.integratedTheme())return original;
            duh q=widget;
            for(int i=0;q!=null&&i<4;i++,q=q.xxo())if(q instanceof dyn button){
                // A checkbox paints only its small box; the label beside it sits on the page.
                if(faceBesideLabel(button)||readingFace.get()!=null)return original;
                eep style=button.BAT();
                if(style!=null&&style.XOR()==color)return original; // this is the face, not its text
                Ieo face=solidFace(button);
                if(dimFace(button,face)&&luminance(original.YEn(),original.d3J(),original.mQv())<.05)return new Ieo(.96f,.97f,.98f,original.FHv());
                if(face==null)return original;
                int fix=buttonTextFix(luminance(original.YEn(),original.d3J(),original.mQv()),luminance(face.YEn(),face.d3J(),face.mQv()));
                return fix==0?original:fix==1?new Ieo(.06f,.07f,.09f,original.FHv()):new Ieo(.96f,.97f,.98f,original.FHv());
            }
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("rc9-button-text","Button text fallback: "+failure);}
        return original;
    }
    static boolean dimFace(int r,int g,int b,float a){return a>0&&Math.max(r,Math.max(g,b))*a<130;}
    /** A face that is dark in its current state, also when it is see-through or grey. */
    private static boolean dimFace(dyn button,Ieo solid){
        Ieo face=solid;
        if(face==null){
            eep style=button.BAT();eeC role=style==null?null:style.XOR();if(role==null)return false;
            Boolean outer=readingFace.get();readingFace.set(true);
            try{face=role.v33(button);}finally{if(outer==null)readingFace.remove();}
        }
        return face!=null&&!face.cPL()&&dimFace(face.YEn(),face.d3J(),face.mQv(),face.FHv());
    }
    /** The button's solid colored or white face in its current state, or null. */
    private static Ieo solidFace(dyn button){
        eep style=button.BAT();eeC role=style==null?null:style.XOR();Ieo face=null;
        if(role!=null){
            Boolean outer=readingFace.get();readingFace.set(true);
            try{face=role.v33(button);}finally{if(outer==null)readingFace.remove();}
        }
        // Grey faces are repainted as dark glass, so their stock color says nothing about readability.
        return face==null||face.cPL()||face.FHv()<.9f||neutralTransport(face.YEn(),face.d3J(),face.mQv(),face.FHv())?null:face;
    }
    /** White icons vanish on a white, gold or cyan face; on blue, red and other deeper faces they stay white. */
    static boolean brightFace(int r,int g,int b){return contrast(1,luminance(r,g,b))<1.8;}
    static boolean faceBesideLabel(Object button){return button instanceof dyD;}
    static boolean notificationTextRole(String name){return "Subtle Dark Text".equals(name)||"Dark Text".equals(name)||"Subtle Light Text".equals(name);}
    /** Text that is too dim to read on a dark card; brightness includes the text's own alpha. */
    static boolean dimText(int r,int g,int b,float a){return Math.max(r,Math.max(g,b))*a<150;}
    // Stock notification text assumes a light card. Brighten it only inside a dark notification.
    private static Ieo notificationText(Ieo original,eeC color,duh widget){
        if(original==null||color==null||widget==null)return original;
        try{
            if(!notificationTextRole(color.IFc())||!darkTest()||!dimText(original.YEn(),original.d3J(),original.mQv(),original.FHv()))return original;
            duh q=widget;
            for(int i=0;q!=null&&i<14;i++,q=q.xxo()){
                eeC theme=q.SCN();
                if(theme!=null&&"Notification Background".equals(theme.IFc()))
                    return shellColor(theme.v33(q))?new Ieo(.78f,.81f,.86f,1f):original;
            }
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("rc8-notification-text","Notification text fallback: "+failure);}
        return original;
    }
    public static Ieo themeGradient(Ieo original,Ieo base){return base!=null&&GlassThemeRuntime.flat()?base:original;}

    /** Decided by Surfaces, not by the rules in this file. */
    private static final int SURFACE=90;
    private record Pending(Ieo original,int panel,duh widget,int chrome) {}
    private static final ThreadLocal<Pending> originalForGlass =new Slot<>();
    private record ScanLookup(duh widget,Ieo original,int epoch){}
    private static final ThreadLocal<ScanLookup> scanLookup=new Slot<>();
    private record StockPending(duh widget,int panel,String theme,Ieo original,int epoch) {}
    private static final ThreadLocal<StockPending> stockForPreview=new Slot<>();
    static boolean safeStockRect(double x,double y,double w,double h,double ww,double wh){
        return safeArrangerRect(x,y,w,h)&&x>=-1&&y>=-1&&x+w<=ww+1&&y+h<=wh+1;
    }
    private static void paintStockBackground(rxJ g,ERB rect,Ieo color){
        StockPending p=stockForPreview.get();
        if(!MaterialPreview.active()||p==null||p.epoch()!=GlassState.widgetInspectorEpoch()||p.original()!=color){g.v33(rect,color);return;}
        boolean saved=false,success=false;
        try{
            double x=rect.cSc(),y=rect.cPL(),w=rect.FSQ(),h=rect.zeN();
            if(safeStockRect(x,y,w,h,p.widget().SLz(),p.widget().skO())){
                Ieo preview=MaterialPreview.stockOverride(p.widget(),p.panel(),p.theme(),color);
                if(preview!=null){
                    g.AxB();saved=true;
                    fillGlassPath(g,x,y,w,h,preview,p.panel()==4);success=true;
                    WidgetInspector.applied(p.widget(),"experimental stock PATH SOURCE",preview);
                    MaterialPreview.observedStock(p.widget(),p.panel(),p.theme(),color);
                    MaterialPreview.submitted(p.widget(),p.panel(),MaterialPreview.STOCK_ROLE,color,preview);
                }
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("material-stock-paint-error"))GlassState.log("Material preview stock fill fallback: "+e);}}
        finally{if(saved)g.LHs();}
        if(!success){
            g.v33(rect,color);
            try{
                if(safeStockRect(rect.cSc(),rect.cPL(),rect.FSQ(),rect.zeN(),p.widget().SLz(),p.widget().skO())){
                    WidgetInspector.applied(p.widget(),"stock standard rectangle",color);
                    MaterialPreview.observedStock(p.widget(),p.panel(),p.theme(),color);
                    MaterialPreview.stockSubmitted(p.widget(),p.panel(),p.theme(),color);
                }
            }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("material-stock-observe-error"))GlassState.log("Material preview stock observation failed: "+e);}}
        }
    }
    private static final Ieo MARKER = new Ieo(1f,0.125f,0.875f,1f);
    public static void paintBackground(rxJ g, ERB rect, Ieo color){
        int mode = GlassState.get();
        if((color!=MARKER && (color==null || color.YEn()!=MARKER.YEn() || color.d3J()!=MARKER.d3J() || color.mQv()!=MARKER.mQv()))){
            if(MaterialPreview.active())paintStockBackground(g,rect,color);
            else{
                g.v33(rect,color);
                if(GlassState.opacityScan()){
                    ScanLookup q=scanLookup.get();
                    if(q!=null&&q.original()==color&&q.epoch()==GlassState.scanEpoch())
                        WidgetInspector.applied(q.widget(),"stock standard rectangle",color);
                }
            }
            return;
        }
        // A single widget background may be filled through multiple clipped child rectangles.
        Pending pending=originalForGlass.get();
        if(pending==null){g.v33(rect,color);return;}
        Ieo original=pending.original();
        if(pending.chrome()==SURFACE){lastGlass.remove();if(!Surfaces.fill(g,rect,original,pending.widget()))g.v33(rect,original);else rememberPane(pending.widget());return;}
        int panel=pending.panel();
        boolean saved=false, success=false;
        try {
            if(panel==4 || panel==5 || panel==6 || panel==7 || (panel==2 && pending.chrome()==20) || (panel==1 && pending.chrome()==21)){
                // duh.a_ passes the current clipped paint bounds; its child-fill
                // path passes a subrectangle translated into the same coordinates.
                double x=rect.cSc(),y=rect.cPL(),width=rect.FSQ(),height=rect.zeN();
                if(!safeArrangerRect(x,y,width,height)){
                    {if(GlassState.claimLog("panel-unsafe-rect:"+panel))GlassState.log("Panel clipped fill fallback: x="+x+" y="+y+" width="+width+" height="+height);}
                    g.v33(rect,original);return;
                }
            }

            if(panel==2 && pending.chrome()==20 && (rect.cSc() < -1 || rect.cPL() < -1 || rect.cSc()+rect.FSQ()>pending.widget().SLz()+1 || rect.cPL()+rect.zeN()>pending.widget().skO()+1)){
                {if(GlassState.claimLog("inspector-host-unsafe:"+widgetType(pending.widget())))GlassState.log("Inspector host clipped fill fallback: rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN());}
                g.v33(rect,original);return;
            }
            if(panel==1 && pending.chrome()==21 && (rect.cSc() < -1 || rect.cPL() < -1 || rect.cSc()+rect.FSQ()>pending.widget().SLz()+1 || rect.cPL()+rect.zeN()>pending.widget().skO()+1)){
                {if(GlassState.claimLog("browser-info-unsafe"))GlassState.log("Browser information backing clipped fill fallback: rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN());}
                g.v33(rect,original);return;
            }
            // Chrome fills must stay within the short backing widget. Do not clear the root.
            if(panel==7 && (rect.cSc() < -1 || rect.cPL() < -1 || rect.cSc()+rect.FSQ()>pending.widget().SLz()+1 || rect.cPL()+rect.zeN()>pending.widget().skO()+1)){
                {if(GlassState.claimLog("chrome-unsafe:"+pending.chrome()))GlassState.log("Interface chrome clipped fill fallback: rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN());}
                g.v33(rect,original);return;
            }
            if(pending.chrome()==71&&(!darkTest()||!GlassState.browserEnabled()||GlassState.opacity()>=100||
                !safeStockRect(rect.cSc(),rect.cPL(),rect.FSQ(),rect.zeN(),pending.widget().SLz(),pending.widget().skO()))){
                g.v33(rect,original);return;
            }
            if(pending.chrome()==66){
                rect=rect.jaQ(0,0,pending.widget().SLz(),pending.widget().skO());
                if(!safeStockRect(rect.cSc(),rect.cPL(),rect.FSQ(),rect.zeN(),pending.widget().SLz(),pending.widget().skO()))return;
            }
            if((pending.chrome()>=31&&pending.chrome()<=70||rcDashboardRole(pending.chrome())) && !safeStockRect(rect.cSc(),rect.cPL(),rect.FSQ(),rect.zeN(),pending.widget().SLz(),pending.widget().skO())){
                if(pending.chrome()==38 || pending.chrome()==39 || pending.chrome()==42){if(GlassState.claimLog("arranger-launcher-backing-unsafe:"+widgetType(pending.widget())))GlassState.log("Arranger launcher backing clipped fill fallback: widget="+widgetType(pending.widget())+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN());}
                g.v33(rect,original);return;
            }
            if(pending.chrome()==44&&(!deviceFacesEnabled()||GlassState.deviceOpacity()>=100d)){g.v33(rect,original);return;}
            if((pending.chrome()>=45&&pending.chrome()<=70||rcDashboardRole(pending.chrome()))&&!extraBackingEnabled(pending.chrome())){g.v33(rect,original);return;}
            g.AxB(); saved=true;
            // Preserve the verified general-path SOURCE rendering for both materials.
            float opacity=(float)(GlassState.panelOpacity(panel)/100.0);
            int tint=GlassState.effectiveTint();
            Ieo test = mode==8 ? new Ieo(0f,0.8f,1f,0.25f) :
                (tint==2 ? new Ieo((float)(GlassState.effectiveRed()/255.0),(float)(GlassState.effectiveGreen()/255.0),(float)(GlassState.effectiveBlue()/255.0),opacity) :
                (tint==0 && original!=null ? new Ieo(original.jaQ(),original.EwU(),original.qKA(),opacity) : new Ieo(0.08f,0.08f,0.09f,opacity)));
            // Keep selection visibly distinct even with a custom common tint.
            // Selected rows retain their stock theme RGB and a stronger backing.
            if(panel==4 && pending.chrome()==-3){
                float base=mode==8?0.25f:opacity;
                test=new Ieo(original.jaQ(),original.EwU(),original.qKA(),selectedTrackAlpha(base));
            }
            // The central transport display retains a neutral near-black tint,
            // independent of the global tint and the surrounding chrome opacity.
            if(panel==7&&pending.chrome()==6){
                Ieo outside=surfaceTint(pending.widget(),7);if(outside!=null)test=outside;
            }
            if(panel==7 && pending.chrome()==4){
                test=displayFace();
            }
            if((panel==3&&pending.chrome()==44)||(pending.chrome()>=45&&pending.chrome()<=70)||rcDashboardRole(pending.chrome()))test=roleTint(original,panel,pending.chrome());
            if(pending.chrome()==66)test=popupTint(original,pending.widget());
            if(panel==3&&GlassState.deviceHeaders()&&GlassState.deviceOpacity()<100
                &&selectedDeviceHeader(pending.widget())){
                // Preserve the selection indicator, but do not paint the solid
                // stock Grey 6-like header over the name.
                float emphasis=selectedHeaderAlpha(test.FHv());
                test=new Ieo(test.jaQ()*.65f+.11f,test.EwU()*.65f+.12f,test.qKA()*.65f+.13f,emphasis);
            }
            if(panel==3&&beta3DeviceDetails()&&GlassState.deviceLists()&&layerRowPath(3,"Grey 6",pending.widget().SLz(),pending.widget().skO(),compactPath(pending.widget()))
                &&pending.widget().SCN()!=null&&"Grey 6".equals(String.valueOf(pending.widget().SCN().IFc())))
                test=new Ieo(test.jaQ(),test.EwU(),test.qKA(),test.FHv()+(1-test.FHv())*.22f);
            if(pending.chrome()==71)test=new Ieo(test.jaQ(),test.EwU(),test.qKA(),previewContrastAlpha(test.FHv()));
            else test=hierarchySurface(pending,test);
            if(panel==3&&pending.chrome()==48){
                duh widget=pending.widget();String[] path=compactPath(widget);
                if(nestedFxMeterBackingPath(3,"Grey 0",widget.SLz(),widget.skO(),path)||nestedFxMeterBackingPath(3,"Display Background",widget.SLz(),widget.skO(),path))
                    test=deviceControlSurround(widget,original);
            }
            if(panel==4&&pending.chrome()==40&&GlassState.beta3Details()){
                Ieo outside=arrangerVolumeSurround(pending.widget());if(outside!=null)test=outside;
            }
            Ieo baseline=test;
            test=MaterialPreview.apply(pending.widget(),panel,pending.chrome(),original,baseline);
            if(panel==7 && pending.chrome()==1 && GlassState.chromeCaptionGuard()){
                // The translucent title strip exposes a second caption-icon layer.
                // Keep the right caption area opaque without touching foreground
                // icons, hit testing, window styles or native composition.
                double width=pending.widget().SLz();
                // Keep the glyph-bearing end fully opaque; soften only its left edge.
                double titleHeight=pending.widget().skO();
                double guard=Math.min(width,Math.ceil(Math.max(135.0,5.0*titleHeight)));
                double split=width-guard;
                double fade=Math.min(split,Math.ceil(Math.max(24.0,titleHeight)));
                double fadeStart=split-fade;
                double x=rect.cSc(), y=rect.cPL(), end=x+rect.FSQ(), h=rect.zeN();
                double glassEnd=Math.min(end,fadeStart);
                if(glassEnd>x)fillGlassPath(g,x,y,glassEnd-x,h,test,false);
                // Integer-aligned non-overlapping strips avoid alpha accumulation.
                int strips=9;
                for(int i=0;i<strips && fade>0;i++){
                    double left=fadeStart+Math.floor(fade*i/strips);
                    double right=fadeStart+Math.floor(fade*(i+1)/strips);
                    double lo=Math.max(x,left),hi=Math.min(end,right);
                    if(hi<=lo)continue;
                    float t=(i+0.5f)/strips;
                    t=t*t*(3f-2f*t);
                    Ieo blend=new Ieo(test.jaQ()+(original.jaQ()-test.jaQ())*t,
                        test.EwU()+(original.EwU()-test.EwU())*t,
                        test.qKA()+(original.qKA()-test.qKA())*t,
                        test.FHv()+(1f-test.FHv())*t);
                    fillGlassPath(g,lo,y,hi-lo,h,blend,false);
                }
                double opaqueStart=Math.max(x,split);
                if(end>opaqueStart){
                    Ieo backing=new Ieo(original.jaQ(),original.EwU(),original.qKA(),1f);
                    fillGlassPath(g,opaqueStart,y,end-opaqueStart,h,backing,false);
                    {if(GlassState.detailedLog()&&GlassState.claimLog("chrome-caption-guard:"+width+":"+guard))GlassState.log("Interface chrome caption guard PATH SOURCE: width="+guard+" fade="+fade+" split="+split+" titleWidth="+width+" opacity=100");}
                }
            }else if(panel==7&&pending.chrome()==4&&paintTransportDisplayCapsule(pending.widget(),g,rect,test)){
                // The exact display shell now owns its corners in the standard fill itself.
            }else if(pending.chrome()==64&&GlassState.controlRoundness()>0
                &&paintInspectorFieldRect(pending.widget(),g,rect,test)){
                // rounded field already submitted
            }else{
                fillGlassPath(g,rect.cSc(),rect.cPL(),rect.FSQ(),rect.zeN(),test,panel==4);
                rememberPane(pending.widget());
            }
            success=true;
            if(pending.chrome()==71){
                if(GlassState.detailedLog()&&GlassState.claimLog("dev18-preview:"+widgetType(pending.widget())))GlassState.log("Browser audition confirmed stock PATH SOURCE: "+widgetType(pending.widget())+" alpha="+test.FHv());
                if(GlassState.opacityScan())OpacityScanner.focus(pending.widget(),"Browser audition stock PATH SOURCE alpha="+test.FHv());
            }
            if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.applied(pending.widget(),pending.chrome()==71?"Browser audition stock PATH SOURCE":"standard PATH SOURCE",test);
            if(GlassState.widgetInspector()){
                MaterialPreview.observed(pending.widget(),panel,pending.chrome(),original,baseline);
                MaterialPreview.submitted(pending.widget(),panel,pending.chrome(),original,test);
            }
            if(pending.chrome()>=45&&pending.chrome()<=70){if(GlassState.detailedLog()&&GlassState.claimLog("dev88-extra-fill:"+pending.chrome()+":"+widgetType(pending.widget())))GlassState.log(extraBackingName(pending.chrome())+" PATH SOURCE: widget="+widgetType(pending.widget())+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+test.FHv()*100f);}
            if(panel==4 && pending.chrome()==37){if(GlassState.detailedLog()&&GlassState.claimLog("arranger-launcher-structural:"+widgetType(pending.widget())))GlassState.log("Arranger launcher structural PATH SOURCE: widget="+widgetType(pending.widget())+" opacity="+test.FHv()*100f);}
            if(panel==4 && pending.chrome()==38){if(GlassState.detailedLog()&&GlassState.claimLog("arranger-launcher-backing-fill:"+widgetType(pending.widget())+":"+widgetType(pending.widget().xxo())))GlassState.log("Arranger launcher backing PATH SOURCE: widget="+widgetType(pending.widget())+" parent="+widgetType(pending.widget().xxo())+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+test.FHv()*100f);}
            if(panel==4 && pending.chrome()==39){if(GlassState.detailedLog()&&GlassState.claimLog("arranger-launcher-filler-fill:"+widgetType(pending.widget())+":"+widgetType(pending.widget().xxo())))GlassState.log("Arranger launcher filler PATH SOURCE: widget="+widgetType(pending.widget())+" parent="+widgetType(pending.widget().xxo())+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+test.FHv()*100f);}
            if(panel==4 && pending.chrome()==42){if(GlassState.detailedLog()&&GlassState.claimLog("arranger-launcher-scene-area-fill:"+widgetType(pending.widget().xxo())))GlassState.log("Arranger launcher scene-area backing PATH SOURCE: widget="+widgetType(pending.widget())+" parent="+widgetType(pending.widget().xxo())+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+test.FHv()*100f);}
            if(panel==3 && pending.chrome()==44){if(GlassState.detailedLog()&&GlassState.claimLog("device-parameter-list-source"))GlassState.log("Device parameter-list backing PATH SOURCE: widget="+widgetType(pending.widget())+" opacity="+test.FHv()*100f);}
            if(panel==4 && pending.chrome()==43){if(GlassState.detailedLog()&&GlassState.claimLog("track-pan-wrapper-fill:"+widgetType(pending.widget().xxo())))GlassState.log("Track header pan slider wrapper PATH SOURCE: widget="+widgetType(pending.widget())+" opacity="+test.FHv()*100f);}
            if(panel==4 && (pending.chrome()==40||pending.chrome()==41)){if(GlassState.detailedLog()&&GlassState.claimLog("compact-backing-fill:"+pending.chrome()+":"+widgetType(pending.widget().xxo())))GlassState.log((pending.chrome()==40?"Arranger compact meter":"Track header volume slider")+" wrapper PATH SOURCE: widget="+widgetType(pending.widget())+" opacity="+test.FHv()*100f);}
            if(pending.chrome()>=31&&pending.chrome()<=36){if(GlassState.detailedLog()&&GlassState.claimLog("discovered-polish-fill:"+pending.chrome()))GlassState.log("Discovery polish PATH SOURCE: role="+discoveredPolishName(pending.chrome())+" widget="+widgetType(pending.widget())+" opacity="+test.FHv()*100f);}
            if(panel==1 && pending.chrome()==21){if(GlassState.detailedLog()&&GlassState.claimLog("browser-info-fill"))GlassState.log("Browser information backing PATH SOURCE: widget="+widgetType(pending.widget())+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(test.FHv()*100f));}
            if(panel==7){if(GlassState.detailedLog()&&GlassState.claimLog("chrome-fill:"+pending.chrome()))GlassState.log("Interface chrome "+windowChromeName(pending.chrome())+" PATH SOURCE: widget="+widgetType(pending.widget())+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(test.FHv()*100f));}
            if(panel==4 && pending.chrome()>=10 && pending.chrome()<=15){
                String role=arrangerPolishName(pending.chrome());
                {if(GlassState.detailedLog()&&GlassState.claimLog("arranger-polish-fill:"+role))GlassState.log("Arranger polish "+role+" PATH SOURCE: widget="+widgetType(pending.widget())+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(test.FHv()*100f));}
            }
            if(panel==4 && pending.chrome()<=-2 && pending.chrome()>=-4){
                duh widget=pending.widget();
                String role=trackRowName(pending.chrome());
                {if(GlassState.detailedLog()&&GlassState.claimLog("arranger-row-fill:"+role+":"+widgetType(widget)))GlassState.log("Arranger "+role+" PATH SOURCE: widget="+widgetType(widget)+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(test.FHv()*100f));}
            }
            if(panel==2 && pending.chrome()==20){if(GlassState.detailedLog()&&GlassState.claimLog("inspector-host-fill:"+widgetType(pending.widget())))GlassState.log("Inspector host PATH SOURCE: widget="+widgetType(pending.widget())+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(test.FHv()*100f));}
            if(panel==2 && inspectorCommentBacking(pending.widget())){
                {if(inspectorLogAllowed("comment-fill"))GlassState.log("Inspector comment PATH SOURCE: rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(mode==8?25:GlassState.panelOpacity(2)));}
            }
            if(panel==2 && widgetType(pending.widget()).equals("bDF")){
                {if(inspectorLogAllowed("fader-host-fill"))GlassState.log("Inspector fader host PATH SOURCE: rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(mode==8?25:GlassState.panelOpacity(2)));}
            }
            if(panel==3){
                duh widget=pending.widget();
                String role=deviceGlassRole(widget,"Device Header");
                if(role.isEmpty())role=deviceGlassRole(widget,"Grey 5");
                if(!role.isEmpty()){if(GlassState.detailedLog()&&GlassState.claimLog("device-fill:"+role+":"+widgetType(widget)+":"+widgetType(widget.xxo())))GlassState.log("Device "+role+" PATH SOURCE: widget="+widgetType(widget)+" parent="+widgetType(widget.xxo())+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(mode==8?25:GlassState.panelOpacity(3)));}
            }
            if(panel==6&&GlassState.detailedPaintDiagnostics()){
                duh widget=pending.widget();
                if(editorRulerBacking(widget,"Grey 3") || editorRulerBacking(widget,"Grey 4")){
                    {if(GlassState.detailedLog()&&GlassState.claimLog("editor-ruler-fill:"+widgetType(widget)+":"+editorLayout(widget)))GlassState.log("Detail Editor ruler PATH SOURCE: layout="+editorLayout(widget)+" widget="+widgetType(widget)+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(mode==8?25:GlassState.panelOpacity(6)));}
                }
                String chromeRole=editorChromeRole(widget,"Grey 3");
                if(chromeRole.isEmpty())chromeRole=editorChromeRole(widget,"Grey 1");
                if(chromeRole.isEmpty())chromeRole=editorChromeRole(widget,"Grey 2");
                if(chromeRole.isEmpty())chromeRole=editorChromeRole(widget,"Grey 5");
                if(!chromeRole.isEmpty()){if(GlassState.detailedLog()&&GlassState.claimLog("editor-chrome-fill:"+chromeRole+":"+editorLayout(widget)))GlassState.log("Detail Editor polish "+chromeRole+" PATH SOURCE: layout="+editorLayout(widget)+" widget="+widgetType(widget)+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(test.FHv()*100f));}
                {if(GlassState.detailedLog()&&GlassState.claimLog("editor-backing:"+widgetType(widget)))GlassState.log("Detail Editor backing PATH SOURCE: widget="+widgetType(widget)+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(mode==8?25:GlassState.panelOpacity(6)));}
            }
            if(panel==5){
                String target=widgetType(pending.widget()), parent=widgetType(pending.widget().xxo());
                {if(GlassState.detailedLog()&&GlassState.claimLog("mixer-fill:"+target+":"+parent))GlassState.log("Mixer PATH SOURCE submitted: widget="+target+" parent="+parent+" rect="+rect.cSc()+","+rect.cPL()+","+rect.FSQ()+","+rect.zeN()+" opacity="+(mode==8?25:GlassState.panelOpacity(5)));}
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("glass-error"))GlassState.log("Glass path fill failed: "+e);}}
        finally {if(saved)g.LHs();}
        if(!success)g.v33(rect,original!=null?original:new Ieo(0.12f,0.12f,0.12f,1f));
    }
    // lwq.v33 paints the base grid color explicitly, bypassing duh.a_.
    // Capture only the current invocation; its one rectangle call is replaced below.
    private record LaneContext(rxJ graphics,String type,int panel,boolean diagnostic,boolean content) {}
    private static final ThreadLocal<LaneContext> laneContext =new Slot<>();
    public static void enterLane(duh widget,rxJ graphics){
        laneContext.remove();
        if(!(GlassState.arrangerEnabled() && GlassState.arrangerLanes()) && !GlassState.editorLanes() && GlassState.debugPanel()!=6)return;
        try {
            Region r=region(widget);
            if(r!=null && r.panel()==4 && GlassState.arrangerEnabled() && GlassState.arrangerLanes()){
                String type=widget.getClass().getName();
                if(inRuler(widget))return;
                laneContext.set(new LaneContext(graphics,type,4,false,true));
            }else if(r!=null && r.panel()==6 && (GlassState.editorLanes() || GlassState.debugPanel()==6)){
                String type=widgetType(widget);
                laneContext.set(new LaneContext(graphics,type,6,GlassState.debugPanel()==6,GlassState.classic()&&containsPath(compactPath(widget),TL+"QmE")));
                {if(GlassState.detailedLog()&&GlassState.claimLog("editor-lane-entry:"+type))GlassState.log("Detail Editor lane reached: size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));}
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("lane-entry-error"))GlassState.log("Arranger lane entry failed: "+e);}}
    }
    public static void leaveLane(){laneContext.remove();}
    public static void paintLaneBase(rxJ g,double x,double y,double width,double height,Ieo original){
        LaneContext ctx=laneContext.get();
        laneContext.remove();
        if(ctx==null || ctx.graphics()!=g || original==null){g.v33(x,y,width,height,original);return;}
        if(ctx.panel()==6){
            if(ctx.diagnostic() && GlassState.debugPanel()==6){
                {if(GlassState.detailedLog()&&GlassState.claimLog("editor-lane-map:"+ctx.type()))GlassState.log("Detail Editor lane map: widget="+ctx.type()+" actualRGB="+original.YEn()+","+original.d3J()+","+original.mQv()+" alpha="+original.FHv()+" debug=#F58B38");}
                g.v33(x,y,width,height,new Ieo(245/255f,139/255f,56/255f,original.FHv()));return;
            }
            if(!GlassState.editorLanes() || GlassState.debugPanel()==6){g.v33(x,y,width,height,original);return;}
        }else if(!GlassState.arrangerEnabled() || !GlassState.arrangerLanes()){g.v33(x,y,width,height,original);return;}
        if(!safeArrangerRect(x,y,width,height)){
            {if(GlassState.claimLog("lane-unsafe:"+ctx.type()))GlassState.log("Arranger lane base bounds fallback: "+ctx.type()+" x="+x+" y="+y+" width="+width+" height="+height);}
            g.v33(x,y,width,height,original);return;
        }
        boolean saved=false,success=false;
        try {
            // Preserve the actual lane base color in theme mode. Track hue overlays,
            // selection shading, grid, clip previews and playhead remain stock.
            float opacity=(float)(GlassState.panelOpacity(ctx.panel())/100.0);
            int tint=GlassState.effectiveTint();
            Ieo color=GlassState.get()==8 ? new Ieo(0f,0.8f,1f,0.25f) :
                GlassState.classic()&&ctx.content() ? new Ieo(CLASSIC_LANE,CLASSIC_LANE,CLASSIC_LANE,classicLaneAlpha(opacity)) :
                tint==2 ? new Ieo((float)(GlassState.effectiveRed()/255.0),(float)(GlassState.effectiveGreen()/255.0),(float)(GlassState.effectiveBlue()/255.0),opacity) :
                tint==0 ? new Ieo(original.jaQ(),original.EwU(),original.qKA(),opacity) : new Ieo(0.08f,0.08f,0.09f,opacity);

            g.AxB(); saved=true;
            fillGlassPath(g,x,y,width,height,color,true);
            success=true;
            if(ctx.panel()==6){if(GlassState.detailedLog()&&GlassState.claimLog("editor-lane-fill:"+ctx.type()))GlassState.log("Detail Editor lane PATH SOURCE: widget="+ctx.type()+" rect="+x+","+y+","+width+","+height+" opacity="+(GlassState.get()==8?25:GlassState.panelOpacity(6)));}
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("lane-paint-error"))GlassState.log("Arranger lane path fill failed: "+e);}}
        finally {if(saved)g.LHs();}
        if(!success)g.v33(x,y,width,height,original);
    }
    static final float CLASSIC_LANE=.52f;
    /** Arranger and piano roll have the same grey in Bitwig 5, so they share one strength too. */
    private static float classicLaneAlpha(float own){return GlassState.arrangerEnabled()&&GlassState.arrangerOpacity()<100?(float)(GlassState.arrangerOpacity()/100):own;}
    /**
     * The lines between the lanes are gaps with a light veil. Classic lanes are light themselves, and on clear glass
     * veil and lane ended up equally bright. The clearer the glass, the less veil: the gap then reads as a dark line, as in Bitwig 5.
     */
    static float classicLaneLine(double opacity){return (float)Math.max(0,Math.min(1,(opacity-.35)/.35));}
    // ---- The arranger's tracks as a finished picture.
    // Bitwig draws them once and shows the picture until something changes. The stock picture has no transparency, so
    // earlier versions switched it off and drew every clip again each time. Bitwig's picture can hold transparency;
    // it starts with the glass that lies behind the tracks and replaces that part of the window, so both ways look the same.
    private record TimelinePicture(dnV widget,rxJ graphics,Ieo behind){}
    private static final ThreadLocal<TimelinePicture> timeline=new Slot<>();
    private static final ThreadLocal<Ieo> clearing=new Slot<>(),lastGlass=new Slot<>();
    private static final ThreadLocal<WeakHashMap<duh,Ieo>> panes=ThreadLocal.withInitial(WeakHashMap::new);
    private record PictureState(int epoch,int behind){}
    private static final ThreadLocal<WeakHashMap<duh,PictureState>> pictures=ThreadLocal.withInitial(WeakHashMap::new);
    private static void rememberPane(duh widget){
        Ieo color=lastGlass.get();lastGlass.remove();
        if(color!=null&&widget!=null&&widget.SLz()>=200&&widget.skO()>=48)panes.get().put(widget,color);
    }
    /** What the window shows behind this element, or null when that is unknown. */
    static Ieo paneBehind(duh widget){
        WeakHashMap<duh,Ieo> known=panes.get();
        duh q=widget.xxo();
        for(int i=0;i<64&&q!=null;i++,q=q.xxo()){
            eeC theme=q.SCN();if(theme==null)theme=q.HIc(); // the same order as Bitwig's own background
            if(theme==null)continue;
            Ieo stock=theme.v33(q);
            if(stock==null||stock.cPL()||stock.FHv()<=0)continue;
            Ieo glass=known.get(q);
            return glass!=null?glass:stock.FHv()>=.98f?stock:null;
        }
        return null;
    }
    static boolean fastTimelineActive(int panel){
        return !shiftFailed&&GlassState.fastTimeline()&&darkTest()&&(panel==4?GlassState.arrangerEnabled()&&GlassState.arrangerOpacity()<100
            :panel==6&&GlassState.editorEnabled()&&GlassState.editorOpacity()<100);
    }
    public static dnV createTimelinePicture(duh contents,boolean transparent){return dnV.v33(contents,true);}
    public static void enterTimelinePicture(dnV widget,rxJ g){
        timeline.remove();
        try{
            Integer scope=bypassTimelineCacheScope.get();
            if(scope==null||!fastTimelineActive(scope))return;
            Ieo behind=paneBehind(widget);if(behind==null){GlassState.once("timeline-behind","Arranger drawing: no pane found, using direct drawing");return;}
            PictureState now=new PictureState(GlassState.epoch(),behind.AxB());
            if(!now.equals(pictures.get().put(widget,now)))widget.tQg(); // settings changed: draw a new picture
            timeline.set(new TimelinePicture(widget,g,behind));
        }catch(RuntimeException|AssertionError|LinkageError failure){timeline.remove();GlassState.once("timeline-picture","Arranger drawing fallback: "+failure);}
    }
    public static void clearTimelinePicture(dss damage,bf target){
        TimelinePicture now=timeline.get();
        if(now!=null)clearing.set(now.behind());
        try{damage.v33(target);}finally{clearing.remove();}
    }
    public static void timelineClearColor(rxJ g,double r,double green,double b,double a){
        Ieo behind=clearing.get();
        if(behind!=null)g.TUp(behind);else g.v33(r,green,b,a);
    }
    public static void timelineBlend(rxJ g,KGE mode){
        TimelinePicture now=timeline.get();timeline.remove();
        if(now==null||now.graphics()!=g){g.v33(mode);return;}
        // The picture holds the glass behind the tracks as well, so it has to replace this part of the window.
        try{clear(g,now.widget().QS());}
        catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("timeline-blend","Arranger drawing fallback: "+failure);g.v33(KGE.valueOf("SOURCE"));}
    }
    // One spare picture, only as large as the largest arranger so far.
    private static final ThreadLocal<oJn> spare=new Slot<>();
    private static void clear(rxJ g,ERB area){
        g.v33(0d,0d,0d,0d);g.v33(KGE.valueOf("SOURCE"));g.NKN();g.v33(area);g.FSQ();g.v33(KGE.valueOf("OVER"));
    }
    private static void copyPicture(oJn from,oJn to,double x,double y){
        rxJ g=to.v33();
        try{clear(g,new ERB(0L,0L,to.qKA(),to.EwU()));from.v33(g,x,y,null);}finally{g.ix_();}
    }
    /**
     * Panning moves the finished picture and draws only the new strip. Bitwig copies the picture onto itself, which blends:
     * with transparency every step stays visible as a ghost. Going through a spare picture replaces the pixels instead.
     */
    public static void shiftTimelinePicture(oJn picture,int dx,int dy,int width,int height){
        TimelinePicture now=timeline.get();
        if(now==null){picture.v33(dx,dy,width,height);return;}
        try{
            int w=picture.qKA(),h=picture.EwU();oJn other=spare.get();
            if(other==null||other.qKA()<w||other.EwU()<h){
                if(other!=null){w=Math.max(w,other.qKA());h=Math.max(h,other.EwU());spare.remove();other.ix_();}
                other=now.widget().kH_().FHv().v33(w,h,Tl3.valueOf("ARGB32"));spare.set(other);
            }
            copyPicture(picture,other,0,0);
            copyPicture(other,picture,dx,dy);
        }catch(RuntimeException|AssertionError|LinkageError failure){
            // Better a slower arranger than a wrong one.
            spare.remove();GlassState.once("timeline-shift","Arranger panning fallback, using direct drawing: "+failure);
            shiftFailed=true;picture.v33(dx,dy,width,height);
            duh w=now.widget();w.TUp(0L,0L,w.SLz(),w.skO());
        }
    }
    private static volatile boolean shiftFailed;
    /** Glass has to start from a cleared area. Redrawing a single element over its old picture would add up. */
    public static void damageTimelinePicture(dss damage,duh child,ERB area){
        boolean whole=false;
        try{
            if(GlassState.fastTimeline()){Region r=region(child);whole=r!=null&&fastTimelineActive(r.panel());}
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("timeline-damage","Arranger damage fallback: "+failure);}
        if(whole)damage.v33(area);else damage.v33(child,area);
    }
    static void fillGlassPath(rxJ g,double x,double y,double w,double h,Ieo color,boolean arranger){
        g.v33(KGE.valueOf("SOURCE"));
        color=glassTone(color);lastGlass.set(color);
        g.TUp(color);g.NKN();g.TUp(x,y,w,h);g.FSQ();
    }
    /** The color of the transport display. The tint used to lighten it up to the color of the bar around it. */
    static Ieo displayFace(){
        float alpha=(float)(GlassState.chromeDisplayOpacity()/100);
        if(!GlassState.vivid())return new Ieo(.055f,.055f,.06f,alpha);
        if(alpha>.02f)alpha=GlassState.litDisplay()?GlassPalette.LIT_ALPHA:alpha+(1-alpha)*.12f; // laid over the tinted bar
        return rgb(inkRgb(),alpha);
    }
    private static int inkRgb(){return GlassState.litDisplay()?GlassPalette.litDisplayRgb(tintRed(),tintGreen(),tintBlue()):GlassPalette.displayRgb(tintRed(),tintGreen(),tintBlue());}
    private static boolean displayInk(Ieo color){int c=(color.YEn()<<16)|(color.d3J()<<8)|color.mQv();return c==inkRgb()||c==0x0E0E0F&&GlassState.silver();}
    // The light display: whatever is painted inside it goes through litColor.
    private static volatile java.lang.ref.WeakReference<duh> litDisplay;
    private static volatile Thread printing;
    private static Ieo litColor(Ieo color){
        long c=GlassPalette.litPrint(color.YEn(),color.d3J(),color.mQv(),color.FHv());
        return c<0?color:rgb((int)(c&0xFFFFFF),((c>>>24)&255)/255f);
    }
    private static boolean litContents(duh w){
        java.lang.ref.WeakReference<duh> display=litDisplay;
        if(display==null||display.get()!=w)return false;
        try{return GlassState.litDisplay()&&roundedTransportSurround(w)!=null;}
        catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("lit-display","Light display fallback: "+failure);return false;}
    }
    static boolean toneable(int r,int g,int b){return Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))<=9||coolBacking(r,g,b);}
    private static int tintRed(){return (int)GlassState.effectiveRed();}
    private static int tintGreen(){return (int)GlassState.effectiveGreen();}
    private static int tintBlue(){return (int)GlassState.effectiveBlue();}
    /** Neutral glass lets the wallpaper show through as a dull hole. Under a vivid palette it takes the palette's color. */
    static Ieo glassTone(Ieo color){
        if(color==null||!GlassState.vivid()||color.cPL()||displayInk(color))return color;
        int r=color.YEn(),g=color.d3J(),b=color.mQv();
        if(!toneable(r,g,b)||r==tintRed()&&g==tintGreen()&&b==tintBlue())return color;
        int source=(r<<16)|(g<<8)|b;
        // Solid surfaces have no glass to lighten them up; a full-strength tint would be glaring there.
        int tone=color.FHv()>=.98f&&Math.max(r,Math.max(g,b))<=115?GlassPalette.shellTintRgb(source,tintRed(),tintGreen(),tintBlue())
            :GlassPalette.toneRgb(source,tintRed(),tintGreen(),tintBlue());
        return rgb(tone,color.FHv());
    }
    /** Dark opaque surfaces the mod leaves solid, such as the expanded Grid's title bar, stay solid but take the tone. */
    private static Ieo stockTone(Ieo color){return GlassState.vivid()&&darkTest()&&neutralLauncherColor(color)?glassTone(color):color;}
    // Safety net. Every rule above recognizes one known part of the interface; what none of them knows used to stay
    // solid and showed up as a black block on glass. Near-black parts of the device panel and inspector become a light shade instead.
    /** Bitwig greys out a switched-off device by mixing one cool grey of the stock theme into every color. */
    public static cNp switchedOff(cNp stock,duh device){return stock==null?null:new SwitchedOff(stock,true);}
    // Next to that, Bitwig greys every single element that has no function right now, halfway into the stock background.
    private record Unfiltered(duh widget,rxJ graphics){}
    private static final ThreadLocal<Unfiltered> unfiltered=new Slot<>();
    public static void enterDisabled(duh widget,rxJ g){unfiltered.set(new Unfiltered(widget,g));}
    /** An element without a function right now. The display has its own way of greying out, see paintDisabledDisplay. */
    public static void paintDisabledChild(duh widget,rxJ g){
        if(widget instanceof aOH||!darkTest()){widget.c_(g);return;}
        rxJ grey;
        try{grey=greyedOut(widget,g);}
        catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("disabled-paint","Disabled element fallback: "+failure);widget.c_(g);return;}
        widget.YLV(grey);
    }
    private static rxJ greyedOut(duh widget,rxJ g){
        Ieo behind=widget.Tlk();
        cNp stock=widget instanceof aOH?new dBQ(behind,.75):new cNq(new cNp[]{new cNs(.25),new dBQ(behind,.5)});
        return new nj2(g,new SwitchedOff(stock,false));
    }
    public static void paintDisabled(duh widget,rxJ filtered){
        Unfiltered raw=unfiltered.get();unfiltered.remove();
        rxJ g=filtered;
        if(raw!=null&&raw.widget()==widget&&darkTest())try{
            g=greyedOut(widget,raw.graphics());
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("disabled-paint","Disabled element fallback: "+failure);}
        widget.YLV(g);
    }
    /** The same for a whole inactive track, muted chains and similar: contents turn grey, the glass behind them does not. */
    public static dng switchedOffGroup(duh contents,cNp stock){
        return dng.v33(contents,stock==null||stock instanceof SwitchedOff||!GlassState.surfaces()?stock:new SwitchedOff(stock,false));
    }
    // Empty scenes of a group track: Bitwig hatches them in two solid dark greys.
    private static final ThreadLocal<duh> emptyScene=new Slot<>();
    public static void enterEmptyScene(duh widget,rxJ g){emptyScene.set(widget);}
    public static void paintEmptyScene(rxJ g,long x,long y,int w,int h,Ieo a,Ieo b,long phase,int size){
        duh widget=emptyScene.get();emptyScene.remove();
        boolean saved=false,done=false;
        try{
            Region r=widget==null?null:region(widget);
            if(r!=null&&(r.panel()==4||r.panel()==5)&&Surfaces.active(r.panel())&&w>0&&h>0){
                g.AxB();saved=true;
                fillGlassPath(g,x,y,w,h,Surfaces.color(a,Surfaces.Kind.FIELD,widget,r.panel()),false);
                done=true;
            }
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("empty-scene","Empty scene fallback: "+failure);}
        finally{if(saved)g.LHs();}
        if(done)g.v33(x,y,w,h,HATCH_DARK,HATCH_LIGHT,phase,size);else g.v33(x,y,w,h,a,b,phase,size);
    }
    private static final Ieo HATCH_DARK=new Ieo(0f,0f,0f,.12f),HATCH_LIGHT=new Ieo(1f,1f,1f,.045f);
    /** The area under a spectrum curve, solid in the stock theme. The curve itself is bright and stays. */
    public static Ieo spectrumColor(eeC theme,duh widget){
        Ieo c=theme.v33(widget);
        try{
            if(darkTest()&&GlassState.surfaces()&&GlassState.deviceEnabled()&&GlassState.deviceOpacity()<100&&neutralLauncherColor(c))
                return glassTone(new Ieo(c.jaQ(),c.EwU(),c.qKA(),SPECTRUM_FILL));
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("spectrum","Spectrum fill fallback: "+failure);}
        return c;
    }
    static final float SPECTRUM_FILL=.45f;
    /** The empty part of the thin value bar in a number field. */
    public static Ieo valueBarColor(eeC theme,duh widget){
        Ieo c=theme.v33(widget);
        try{
            Region r;
            if(darkTest()&&neutralLauncherColor(c)&&(r=region(widget))!=null&&Surfaces.active(r.panel()))return new Ieo(0f,0f,0f,METER_SHADE);
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("value-bar","Value bar fallback: "+failure);}
        return c;
    }
    /** Digits of the ratio fields. */
    public static Ieo digitColor(eeC theme,duh widget){Ieo c=theme.v33(widget);return Surfaces.isField(widget)?Surfaces.label(c):c;}
    // The moving gain reduction display gets its background from the device, not from the theme.
    private static final ThreadLocal<Ieo> scope=new Slot<>();
    private static final ThreadLocal<duh> scopeWidget=new Slot<>();
    public static void enterScope(duh widget,rxJ g){scope.remove();scopeWidget.set(widget);}
    public static void scopeColor(rxJ g,Ieo color){
        duh widget=scopeWidget.get();scopeWidget.remove();
        try{if(widget!=null&&neutralLauncherColor(color)&&Surfaces.owns(widget))scope.set(glassTone(Surfaces.color(color,Surfaces.Kind.DISPLAY,widget)));}
        catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("scope","Moving display fallback: "+failure);}
        g.YLV(color);
    }
    public static void scopeFill(rxJ g){
        Ieo glass=scope.get();scope.remove();
        if(glass==null){g.FSQ();return;}
        g.AxB();
        try{g.v33(KGE.valueOf("SOURCE"));g.TUp(glass);g.FSQ();}finally{g.LHs();g.NKN();}
    }
    public static void paintDisabledDisplay(aOH widget,rxJ filtered){paintDisabled(widget,filtered);}
    static final float QUIET=.36f;
    static boolean nearBlack(int r,int g,int b,float a){return a>=.98f&&Math.max(r,Math.max(g,b))<=60&&(Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))<=8||coolBacking(r,g,b));}
    static boolean leftoverRole(String theme){return switch(theme){case "Grey 0","Grey 1","Grey 2","Grey 3","Display Background"->true;default->false;};}
    private static Ieo quiet(Ieo c){return new Ieo(c.jaQ(),c.EwU(),c.qKA(),QUIET);}
    private static boolean quietable(Ieo c){return darkTest()&&GlassState.softenLeftovers()&&c!=null&&!c.cPL()&&nearBlack(c.YEn(),c.d3J(),c.mQv(),c.FHv());}
    private static Ieo leftover(Ieo color,eeC theme,duh widget){
        try{
            if(quietable(color)&&theme!=null&&leftoverRole(String.valueOf(theme.IFc()))){
                Region r=region(widget);
                if(r!=null&&(r.panel()==3&&GlassState.deviceEnabled()||r.panel()==2&&GlassState.inspectorEnabled())&&GlassState.panelOpacity(r.panel())<100)return quiet(color);
            }
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("leftover","Leftover backing fallback: "+failure);}
        return stockTone(color);
    }
    /** Line widgets keep one fixed color from the moment they are created, so no theme lookup ever sees them. */
    public static void ruleColor(rxJ g,Ieo color){g.YLV(quietable(color)?quiet(color):color);}
    /** Comment tiles in the small Grid preview, and the empty Seed field. */
    public static Ieo quietDark(eeC theme,duh widget){Ieo color=theme.v33(widget);return quietable(color)?quiet(color):color;}
    /** Values of inactive parameters: still dimmer than active ones, but readable on dark glass. */
    static int readableRgb(int r,int g,int b,float a){
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));
        if(max<40||max*a>=150||max-min<12)return -1; // neutral dark text sits on white fields
        double k=185d/max;
        return (int)Math.round(r*k)<<16|(int)Math.round(g*k)<<8|(int)Math.round(b*k);
    }
    public static Ieo readableValue(Ieo color,dMY field){
        if(Surfaces.isField(field))return Surfaces.label(color);
        if(color==null||!darkTest()||!GlassState.softenLeftovers())return color;
        int fixed=readableRgb(color.YEn(),color.d3J(),color.mQv(),color.FHv());
        return fixed<0?color:rgb(fixed,Math.max(.9f,color.FHv()));
    }
    // Use the stock direct-paint branch in dnV, with panel-local scope only.
    // aLO.TUp constructs the editor's scroll cache around its aMO content.
    private static final ThreadLocal<Integer> bypassTimelineCacheScope=new Slot<>();
    private static boolean editorCacheActive(){
        return GlassState.editorCacheBypass() && (GlassState.editorEnabled() || GlassState.editorLanes()) && GlassState.debugPanel()!=6;
    }
    public static boolean useTimelineCache(ab preference){
        boolean stock=preference.getBoolValue();
        Integer scope=bypassTimelineCacheScope.get();
        if(!stock || scope==null)return stock;
        if(scope==4 && GlassState.arrangerEnabled())return timeline.get()!=null;
        if(scope==6 && editorCacheActive()){
            {if(GlassState.detailedLog()&&GlassState.claimLog("editor-cache-bypass"))GlassState.log("Detail Editor cache bypass: dnV stock direct-paint branch selected");}
            return timeline.get()!=null;
        }
        return stock;
    }
    public static void paintObservedChild(duh child,rxJ graphics,double opacity){
        Integer oldScope=bypassTimelineCacheScope.get();
        int enter=0;
        if(child.getClass().getName().equals(TL+"QmE") && GlassState.arrangerEnabled()){
            Region r=region(child);
            if(r!=null && r.panel()==4)enter=4;
        }else if(child instanceof dnV && editorCacheActive()){
            Region r=region(child);
            if(r!=null && r.panel()==6){
                // Only the cache constructed by an editor model, not an unrelated image cache.
                for(duh w=child.xxo();w!=null;w=w.xxo()){
                    if(w instanceof aLO){
                        enter=6;
                        {if(GlassState.detailedLog()&&GlassState.claimLog("editor-cache-scope:"+widgetType(w)))GlassState.log("Detail Editor cache scope: "+chain(child,r.root()));}
                        break;
                    }
                    if(w==r.root())break;
                }
            }
        }
        if(enter!=0)bypassTimelineCacheScope.set(enter);
        try {child.v33(graphics,opacity);}finally{
            if(enter!=0){if(oldScope==null)bypassTimelineCacheScope.remove();else bypassTimelineCacheScope.set(oldScope);}
        }
    }
    public static void startup(){GlassState.get();} // Initialize saved preferences without startup logging.
    record Region(int panel,duh root) {}
    // Diagnostic-only description. Does not change the actual region/rule selection.
    static String inspectRegion(duh w){
        Region r=region(w);
        if(r==null && inspectorOuterHost(w))return "Inspector (outer host)";
        if(r==null){
            for(duh q=w;q!=null;q=q.xxo()){
                if(q instanceof aZa || q instanceof qFm)return "Detail Editor (root candidate)";
                if(q instanceof aCe)return "Window / interface chrome or unclassified";
            }
            return "Unclassified";
        }
        return switch(r.panel()){case 1->"Browser";case 2->"Inspector";case 3->"Device Chain";case 4->"Arranger";case 5->"Mixer";case 6->"Detail Editor";default->"Unclassified";};
    }
    // Diagnostic-only recognition of observed chrome ancestry, independent of
    // whether the corresponding glass preferences are currently enabled.
    static String inspectChromeRegion(duh w){
        for(int i=0;i<64 && w!=null;i++,w=w.xxo()){
            if(devicePath(w,"dmM","dng","dXc","dmM","dVD","dVt","dmM","aBT","dVS","dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe") && inspectChromeBounds(w,4))return "Interface chrome (transport display)";
            if(devicePath(w,"aBT","dVS","dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe") && inspectChromeBounds(w,2))return "Interface chrome (transport)";
            if(devicePath(w,"dmM","dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe") && inspectChromeBounds(w,3))return "Interface chrome (status backing)";
            if(devicePath(w,"dXD","dJK","dnw","aCe") && inspectChromeBounds(w,1))return "Interface chrome (title)";
        }
        return "";
    }
    private static boolean inspectChromeBounds(duh w,int role){
        long width=w.SLz(),height=w.skO(),x=0,y=0;
        if(width<(role==4?160:320)||width>32768||height<8||height>128)return false;
        duh root=null;
        for(int i=0;i<64 && w!=null;i++,w=w.xxo()){
            if(w instanceof aCe){root=w;break;}
            long dx=w.TZp(),dy=w.U2F();
            if(dx<-65536||dx>65536||dy<-65536||dy>65536)return false;
            x+=dx;y+=dy;
        }
        if(root==null||root.SLz()<320||root.SLz()>32768||root.skO()<240||root.skO()>32768)return false;
        if(role==4)return x>=0&&y>=0&&x+width<=root.SLz()&&y+height<=160&&height>=16&&height<=96;
        if(Math.abs(x)>8||Math.abs(width-root.SLz())>8)return false;
        return switch(role){case 1->Math.abs(y)<=8;case 2->y>=0&&y+height<=160;case 3->y>=root.skO()-128&&Math.abs(y+height-root.skO())<=8;default->false;};
    }
    static String inspectRule(duh w,eeC theme,Ieo c){
        if(theme==null || c==null)return "no declared background";
        if(c.FHv()<0.98f)return "declared color already non-opaque";
        if(Math.max(c.YEn(),Math.max(c.d3J(),c.mQv()))>110)return "not a neutral dark candidate";
        Region r=region(w);
        boolean host=r==null && inspectorOuterHost(w);
        String name=String.valueOf(theme.IFc());
        int extraRole=extraBackingRole(w,r,name,c);
        if(extraRole!=0)return "enabled "+extraBackingName(extraRole)+" candidate";
        if(host)r=new Region(2,w);
        if(r==null)return windowChromeRole(w,name)>0?"enabled chrome candidate":"not a recognized standard surface";
        boolean enabled=switch(r.panel()){case 1->GlassState.browserEnabled();case 2->GlassState.inspectorEnabled();case 3->GlassState.deviceEnabled();case 4->GlassState.arrangerEnabled();case 5->GlassState.mixerEnabled();case 6->GlassState.editorEnabled();default->false;};
        if(!enabled)return "panel glass disabled";
        boolean match=host?GlassState.inspectorHost() && inspectorOuterCandidate(w,name):selected(w,r,widgetType(w),name)||arrangerLauncherBacking(w,r,widgetType(w),name,c)||arrangerLauncherFiller(w,r,widgetType(w),name,c)||arrangerSceneArea(w,r,widgetType(w),name,c);
        if(!match&&r.panel()==4&&GlassState.debugPanel()==0&&neutralLauncherColor(c)){
            match=GlassState.arrangerMeters()&&compactMeterBacking(w,4,name)||trackVolumeBacking(w,name)||trackPanBacking(w,name);
        }
        if(!match&&r.panel()==3)match=deviceParameterListBacking(w,r.panel(),name,c);
        return match?"candidate (only if standard painter uses declared theme)":"no enabled standard rule for declared theme";
    }
    public static void paintInspectorIndicator(aCe root,rxJ graphics){
        InspectorIndicator.paint(root,graphics);
    }
    public static void inspectPointer(dtF root,double x,double y){
        if(GlassState.widgetInspector())WidgetInspector.inspect(root,x,y);
    }
    static Region region(duh w){
        PathMemo memo=pathMemo.get();
        if(w==null||memo.widget!=w)return findRegion(w);
        if(!memo.placed){memo.region=findRegion(w);memo.placed=true;}
        return memo.region;
    }
    private static Region findRegion(duh w){
        duh inspector=null,device=null,arranger=null,mixer=null,editor=null;
        boolean observeEditor=GlassState.editorEnabled() || GlassState.editorLanes() || GlassState.debugPanel()==6;
        for(int i=0;i<64 && w!=null;i++,w=w.xxo()){
            if(w instanceof cFv)return new Region(1,w);
            if(w instanceof aLF || w instanceof aXN)inspector=w;
            if(w instanceof Ozp || w instanceof Msg || DeviceTypes.is(w) || w instanceof aYi)device=w;
            if(w instanceof aXY)arranger=w;
            if(observeEditor && (w instanceof aZa || (editor==null && w instanceof qFm)))editor=w;
            if(w instanceof aYw || (mixer==null && w instanceof aYE))mixer=w;
        }
        if(inspector!=null)return new Region(2,inspector);
        if(device!=null)return new Region(3,device);
        if(editor!=null && arranger==null && mixer==null)return new Region(6,editor);
        if(arranger!=null)return new Region(4,arranger);
        if(mixer!=null)return new Region(5,mixer);
        return null;
    }
    // Inspector outer host is above aXN, so the usual ancestor search misses it.
    // Exact paths from the dev.59 trace and aYt.TUp construction only.
    static boolean alternateInspectorHostPath(long w,long h,String... p){
        if(w<48||w>1024||h<48||h>8192)return false;
        int i=0;
        if(startsPath(p,"doz","dRZ","dVG","aYt"))i=3;
        else if(startsPath(p,"dRZ","dVG","aYt"))i=2;
        else if(startsPath(p,"dVG","aYt"))i=1;
        return startsPathAt(p,i,"aYt","dWW","aCK","aCK","dXc","drg","dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe");
    }
    static boolean inspectorMappingPath(int panel,String theme,long w,long h,String... p){
        if(panel!=2||!"Grey 3".equals(theme)||w<48||w>1024||h<24||h>8192)return false;
        return startsPath(p,"dRZ","drg","dVG","dXo","dWx","dmM","dVD","dmP","dVD","dmM","dVD","aNB","dmP","dVD","aXN")
            ||startsPath(p,"dmM","dVD","dVD","dVD","dmP","dVD","dmM","dVD","aNB","dmP","dVD","aXN");
    }
    private static boolean alternateInspectorEnabled(){
        return darkTest()&&GlassState.inspectorAlternate()&&GlassState.inspectorEnabled()&&GlassState.inspectorOpacity()<100;
    }
    private static boolean inspectorOuterHost(duh w){
        if(w==null || w.SLz()<48 || w.SLz()>1024 || w.skO()<48 || w.skO()>8192)return false;
        return (alternateInspectorEnabled()&&(w instanceof aYt||w instanceof dRZ||w.getClass()==doz.class||w.getClass()==dVG.class)&&alternateInspectorHostPath(w.SLz(),w.skO(),compactPath(w))) || devicePath(w,"aYt","dsu") || devicePath(w,"dVG","aYt","dsu")
            || devicePath(w,"dRZ","dVG","aYt","dsu")
            || devicePath(w,"doz","dRZ","dVG","aYt","dsu");
    }
    private static boolean inspectorOuterCandidate(duh w,String theme){
        return inspectorOuterHost(w) && greyTheme(theme,6);
    }
    private static String chain(duh w,duh root){
        StringBuilder b=new StringBuilder();
        for(int i=0;i<48 && w!=null;i++,w=w.xxo()){
            if(i>0)b.append(" <- ");
            b.append(w.getClass().getName());
            if(w==root)b.append("[root]");
        }
        return b.toString();
    }
    static boolean greyTheme(String theme,int max){
        return theme.length()==6 && theme.startsWith("Grey ") && theme.charAt(5)>='0' && theme.charAt(5)<='0'+max;
    }
    private static boolean layout(String type){
        return switch(type){case "dmM","dmP","dVD","doz","dVG","dVa","dSl","dXo","dWx","drg" -> true;default -> false;};
    }
    static boolean arrangerSurface(String type,String parent){
        return switch(type){
            case "dVa" -> parent.equals("dXc");
            case "com.bitwig.flt.widget.core.timeline.QmE" -> parent.equals("com.bitwig.flt.widget.core.timeline.XWp");
            case "com.bitwig.flt.widget.core.timeline.kid" -> parent.equals("dnV");
            case "btd" -> parent.equals("dVD");
            case "buV" -> parent.equals("dVD");
            case "btH" -> parent.equals("dmM");
            default -> false;
        };
    }
    private static final String TL="com.bitwig.flt.widget.core.timeline.";
    private static boolean inRuler(duh widget){
        for(int i=0;i<64 && widget!=null;i++,widget=widget.xxo()){
            if(widget.getClass().getName().equals(TL+"u3b"))return true;
            if(widget instanceof aXY)return false;
        }
        return false;
    }
    // dev.47: match observed track-header paths and their exact theme names.
    // -2 = normal row, -3 = selected row, -4 = automation header.
    // No generic descendant recoloring and no changes to the timeline content.
    private static int trackRowLayer(duh widget,String theme){
        if(widget.SLz()<48 || widget.SLz()>32768 || widget.skO()<12 || widget.skO()>32768)return 0;
        boolean track=devicePath(widget,"btx","dWI","dVD","dng","btK")
            || devicePath(widget,"btg","dng","dWI","dVD","dVD","dmX");
        if(track){if(theme.equals("Grey 5"))return -2;if(theme.equals("Grey 6"))return -3;}
        if(theme.equals("Grey 4") && (devicePath(widget,"bsW","dWW","dVD","dng","btK")
            || devicePath(widget,"buS","dWI","bsx","dVS","dWW","dVD","bsZ","dXc","bsW")))return -4;
        return 0;
    }
    private static String trackRowName(int layer){return layer==-2?"track row":layer==-3?"selected track row":"automation header";}
    // -1 = header backing, -2..-4 = track row layers, 1..4 = ruler layers, 0 = not chrome.
    static int chromeLayer(duh widget,String theme){
        String type=widget.getClass().getName();
        duh parent=widget.xxo(),grandparent=parent==null?null:parent.xxo();
        String p=parent==null?"":parent.getClass().getName();
        String gp=grandparent==null?"":grandparent.getClass().getName();
        int row=trackRowLayer(widget,theme);
        if(row!=0)return row;
        if(theme.equals("Grey 1") && type.equals("dmM") && (p.equals("btj") || p.equals("dVD") && gp.equals("aFf") || p.equals("dmX") && gp.equals("dmM")))return -1;
        if(!inRuler(widget))return 0;
        if(theme.equals("Grey 3")){
            if(type.equals(TL+"u3b") && p.equals(TL+"XWp"))return 1;
            if(type.equals(TL+"jJ2") && p.equals("dVD") && gp.equals(TL+"u3b"))return 3;
            if(type.equals(TL+"nV3") && p.equals("dVD"))return 4;
        }
        if(theme.equals("Grey 4") && type.equals("dVD") && p.equals(TL+"u3b"))return 2;
        return 0;
    }
    // dev59: exact Arranger chrome paths plus the compact add-track row.
    // Distinct roles >=10 never overlap with the existing row/ruler roles.
    private static int arrangerPolishRole(duh w,String theme){
        long width=w.SLz(), height=w.skO();
        // The add-track row shrinks below the generic 48px threshold when
        // the expanded track list fills the view. Its timeline has virtual width.
        // Match only the observed Grey 1 paths, leaving normal tall fills unchanged.
        if(theme.equals("Grey 1") && height>=8 && height<48){
            if(width>=48 && width<=32768 && devicePath(w,"buV","dVD","btH","dmM","dTa","dVD","dVD","aFf","dWI","dVD","aXY"))return 14;
            if(width>=100 && (width<=32768 || width==4294967296L) &&
                devicePath(w,"btd","dVD","btY","dTa","dVD",TL+"kid","dnV",TL+"QmE",TL+"XWp","dVD","aFb","dVD","dWW","dVa","dXc","dVD","aXY"))return 15;
        }
        if(width<8 || width>32768 || height<8 || height>32768)return 0;
        if(theme.equals("Grey 5") && width>=48 && height<=96 &&
            devicePath(w,TL+"rHT","dVD","dmM","dmX","dmM","dVD","aFf","dWI","dVD","aXY"))return 10;
        if(theme.equals("Grey 3") && width>=48 && height<=96 &&
            devicePath(w,"dmM","dmM","dVD","dVD","aFf","dWI","dVD","aXY"))return 11;
        if(theme.equals("Grey 2") && width>=100 && height<=96 &&
            devicePath(w,TL+"VyS","dVD","dVD","aFb","dVD","dWW","dVa","dXc","dVD","aXY"))return 12;
        if(theme.equals("Grey 3") && width<=96 &&
            devicePath(w,"dmM",TL+"e2E","dVD","aXY"))return 13;
        return 0;
    }
    private static String arrangerPolishName(int role){
        return switch(role){case 10 -> "project header";case 11 -> "bottom navigation";case 12 -> "overview";case 13 -> "right tools";case 14 -> "compact add-track header";case 15 -> "compact add-track timeline";default -> "unknown";};
    }
    static boolean safeArrangerRect(double x,double y,double width,double height){
        // Bound the dirty rectangle, not the virtual widget's long-valued width.
        // Avoid loss of float precision for paths at extreme virtual positions.
        return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(width) && Double.isFinite(height)
            && width>0 && height>0 && width<=32768 && height<=32768
            && Math.abs(x)<=16777216 && Math.abs(y)<=16777216
            && Math.abs(x+width)<=16777216 && Math.abs(y+height)<=16777216;
    }
    private static String widgetType(duh w){return w==null?"":w.getClass().getName();}
    private static boolean mixerAncestor(duh w,Region r,String name){
        for(int i=0;i<64 && w!=null;i++,w=w.xxo()){
            if(widgetType(w).equals(name))return true;
            if(w==r.root())break;
        }
        return false;
    }
    private static boolean mixerProjectHeader(duh w,String theme){
        return theme.equals("Grey 5") && w.SLz()>=24 && w.SLz()<=512 && w.skO()>=12 && w.skO()<=128
            && devicePath(w,"dVD","dmM","dWI","dng","dVD","bvM","bDl","dmM","dVD","dVD","aYw");
    }
    private static boolean mixerInnerSurface(duh w,Region r,String type,String theme){
        duh parent=w.xxo(),grandparent=parent==null?null:parent.xxo();
        String p=widgetType(parent),gp=widgetType(grandparent);
        boolean body=mixerAncestor(w,r,"bCY");
        boolean master=mixerAncestor(w,r,"bDl");
        if(theme.equals("Grey 1")){
            // Empty section fillers in the launcher and channel strips.
            if(body && p.equals("dVD") && (type.equals("bAF") || type.equals("bvp")))return true;
            if(body && type.equals("buV") && p.equals("dVD") && mixerAncestor(w,r,"bzs"))return true;
            if(body && type.equals("bzs") && p.equals("bzl"))return true;
            if(body && type.equals("dmM") && p.equals("bCY"))return true;
            // Neutral channel area behind launcher/strip content, not clip slots.
            if(body && type.equals("dVD") && p.equals("bes") && mixerAncestor(w,r,"bCU"))return true;
            if(body && type.equals("dVP") && p.equals("dVD") && gp.equals("bes") && mixerAncestor(w,r,"bCU"))return true;
            // Separate master-side structural background, with narrow ancestry.
            if(master && type.equals("dmM") && p.equals("dWI") && gp.equals("dng") && mixerAncestor(w,r,"bvM"))return true;
        }
        // dev.31: target the actual neutral section backing seen in dev.30.
        // dsT is a spacer/layout widget. Scope by both section and channel ancestry.
        boolean channel=mixerAncestor(w,r,"bvM");
        if(body && channel && theme.equals("Grey 1") && type.equals("dsT") && p.equals("dWI") && mixerAncestor(w,r,"bwz"))return true;
        if(theme.equals("Grey 2") && (type.equals("dsT") || type.equals("doz")) && p.equals("dXc") && gp.equals("dVD") && channel){
            if(body && mixerAncestor(w,r,"bCU") && mixerAncestor(w,r,"beI"))return true;
            if(master && mixerAncestor(w,r,"bey"))return true;
        }
        // Section backing for routing and control groups, not individual buttons.
        if(body && channel && (theme.equals("Grey 5") || theme.equals("Grey 6"))){
            if(type.equals("bDz") && p.equals("dWI") && mixerAncestor(w,r,"bxF"))return true;
            if(type.equals("bDC") && (p.equals("dWI") || p.equals("dVl")) && mixerAncestor(w,r,"bwI"))return true;
        }
        // Channel and master fader-section backgrounds, not meter or fader drawing.
        if(body && (theme.equals("Grey 5") || theme.equals("Grey 6")) && type.equals("bzw") && mixerAncestor(w,r,"bzz") && mixerAncestor(w,r,"bvM"))return true;
        if(master && theme.equals("Grey 3") && type.equals("dWI") && p.equals("dWI") && gp.equals("dng") && mixerAncestor(w,r,"bvM"))return true;
        // Device-list backing only, retaining explicit device rows and display colors.
        if(body && theme.equals("Grey 2") && type.equals("dRZ") && p.equals("bCR") && mixerAncestor(w,r,"bws"))return true;
        return false;
    }
    // Custom background paint paths. Each lookup and its single fill invocation
    // are in the same stock method; reset pending state on every lookup.
    private static Ieo mixerTint(Ieo original){
        float a=(float)(GlassState.mixerOpacity()/100.0);
        if(GlassState.get()==8)return new Ieo(0f,0.8f,1f,0.25f);
        return switch(GlassState.effectiveTint()){
            case 2 -> new Ieo((float)(GlassState.effectiveRed()/255.0),(float)(GlassState.effectiveGreen()/255.0),(float)(GlassState.effectiveBlue()/255.0),a);
            case 0 -> new Ieo(original.jaQ(),original.EwU(),original.qKA(),a);
            default -> new Ieo(0.08f,0.08f,0.09f,a);
        };
    }
    // Mark only wrappers produced by the actual Inspector Section factory. The
    // weak keys do not retain discarded selection-specific widget trees.
    private static final Set<dmM> inspectorSections=Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap<dmM,Boolean>()));
    private static final Set<String> inspectorTrace=ConcurrentHashMap.newKeySet();
    private static boolean inspectorLogAllowed(String key){
        return inspectorTrace.size()<100 && inspectorTrace.add(key);
    }
    public static dmM createInspectorSection(duh child,int padding){
        dmM section=dmM.YLV(child,padding);
        inspectorSections.add(section);
        return section;
    }
    private static Ieo inspectorTint(Ieo original){
        float a=(float)(GlassState.inspectorOpacity()/100.0);
        if(GlassState.get()==8)return new Ieo(0f,0.8f,1f,0.25f);
        return switch(GlassState.effectiveTint()){
            case 2 -> new Ieo((float)(GlassState.effectiveRed()/255.0),(float)(GlassState.effectiveGreen()/255.0),(float)(GlassState.effectiveBlue()/255.0),a);
            case 0 -> new Ieo(original.jaQ(),original.EwU(),original.qKA(),a);
            default -> new Ieo(0.08f,0.08f,0.09f,a);
        };
    }
    private static void paintInspectorSectionBacking(duh widget,rxJ g){
        if(!GlassState.inspectorEnabled() || !GlassState.inspectorSections() || !(widget instanceof dmM section) || !inspectorSections.contains(section))return;
        boolean saved=false;
        try{
            Region r=region(widget);
            if(r==null || r.panel()!=2)return;
            long width=widget.SLz(),height=widget.skO();
            String key=widgetType(widget.xxo())+":"+widgetType(r.root());
            {if(inspectorLogAllowed("section-reached:"+key))GlassState.log("Inspector section reached: size="+width+"x"+height+" chain="+chain(widget,r.root()));}
            if(width<32 || height<12 || width>2048 || height>8192)return;
            // aLF.TUp uses eeI.oDF (Grey 3) and Inspector Section with no corner flags.
            // Replace the clipped backing before children; dmM's later border paint stays stock.
            Ieo original=widget.puN().oDF().v33(widget);
            if(original==null || original.FHv()<0.98f || Math.max(original.YEn(),Math.max(original.d3J(),original.mQv()))>110)return;
            ERB clip=g.ns_().jaQ(0,0,width,height);
            double x=clip.cSc(),y=clip.cPL(),w=clip.FSQ(),h=clip.zeN();
            if(!safeArrangerRect(x,y,w,h))return;
            g.AxB();saved=true;
            fillGlassPath(g,x,y,w,h,inspectorTint(original),false);
            {if(inspectorLogAllowed("section-fill:"+key))GlassState.log("Inspector section PATH SOURCE: rect="+x+","+y+","+w+","+h+" opacity="+(GlassState.get()==8?25:GlassState.inspectorOpacity()));}
        }catch(RuntimeException|AssertionError|LinkageError e){{if(inspectorLogAllowed("section-error"))GlassState.log("Inspector section backing failed: "+e);}}
        finally{if(saved)g.LHs();}
    }
    // Replace the complete stock background invocation, not an intermediate path.
    // The aqj child is the volume control created by bDF; meter and pan siblings
    // must not be modified. Preserve widget clipping and all later paint calls.
    // beL inherits bdR.a_: its rounded background is painted directly, not via
    // duh.a_. Reproduce only the neutral empty-state background; all content,
    // selection, hover/active states and clip children keep their stock path.
    private static boolean paintEmptyMixerSlot(duh widget,rxJ g){
        boolean diagnostic=GlassState.debugPanel()==5;
        boolean arranger=widget.getClass()==baY.class;
        if(!arranger && widget.getClass()!=beL.class)return false;
        if(arranger){
            diagnostic=GlassState.debugPanel()==4;
            if(!diagnostic && !(GlassState.arrangerEnabled() && GlassState.arrangerLauncher()))return false;
        }else if(!diagnostic && !(GlassState.mixerEnabled() && GlassState.mixerLauncher()))return false;
        boolean saved=false;
        try{
            bdR slot=(bdR)widget;
            Region r=region(slot);
            if(arranger){
                if(!arrangerLauncherScope(slot,r,false))return false;
            }else if(r==null || r.panel()!=5 || !(mixerAncestor(slot,r,"bCY") || mixerAncestor(slot,r,"bDl")))return false;
            Ywh model=slot.tQg();
            boolean empty=model!=null && model.EwU()==null && model.qKA()==null;
            boolean special=slot.BAT() || slot.eak();
            eeC theme=slot.BAT()?slot.puN().tg():slot.eak()?slot.puN().QmM():slot.puN().YXc();
            Ieo original=arranger?slot.jDA():theme.v33(slot);
            long width=slot.SLz(),height=slot.skO();
            String name=String.valueOf(theme.IFc());
            if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.observe(slot,theme,original,"custom empty-slot painter; empty="+empty+" special="+special);
            if(diagnostic){
                String key=(arranger?"arranger:":"mixer:")+"slot:"+name+":"+empty+":"+special+":"+widgetType(slot.xxo());
                if(mixerMapLogAllowed(key))GlassState.log((arranger?"Arranger":"Mixer")+" launcher slot map: epoch="+GlassState.mixerMapEpoch()+" theme="+name+" empty="+empty+" special="+special+" rgb="+(original==null?"none":original.YEn()+","+original.d3J()+","+original.mQv())+" size="+width+"x"+height+" chain="+chain(slot,r.root()));
            }
            if(arranger && !neutralLauncherColor(original))return false;
            if(!slotEligible(empty,special,arranger&&!diagnostic&&sceneDetailsEnabled(),original) || original==null || original.FHv()<0.98f || original.cPL() || Math.max(original.YEn(),Math.max(original.d3J(),original.mQv()))>110)return false;
            if(width<8 || width>2048 || height<8 || height>2048)return false;
            ERB clip=g.ns_().jaQ(0,0,width,height);
            if(!safeArrangerRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN()))return false;
            Ieo color=diagnostic?new Ieo(0.87f,0.40f,0.72f,1f):launcherTint(original,arranger);
            g.AxB();saved=true;
            if(special)color=selectedSlotInk(color);
            // Exactly the same rounded geometry as stock bdR.a_, clipped by the
            // graphics context. SOURCE replaces backing alpha, not foreground.
            if(!diagnostic)g.v33(KGE.valueOf("SOURCE"));
            g.NKN();
            g.v33(0.0,0.0,(double)width,(double)height,(double)g.v33(4L),bqu.v33(false,(fza)null));
            g.YLV(color);g.FSQ();
            if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.applied(slot,diagnostic?"empty slot diagnostic fill":"empty slot PATH SOURCE",color);
            if(!diagnostic&&(GlassState.opacityScan()||GlassState.widgetInspector())){if(GlassState.detailedLog()&&GlassState.claimLog((arranger?"arranger":"mixer")+"-launcher-empty-fill"))GlassState.log((arranger?"Arranger":"Mixer")+" launcher empty slot PATH SOURCE: widget="+widgetType(slot)+" theme="+name+" size="+width+"x"+height+" opacity="+(color.FHv()*100f));}
            return true;
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("mixer-launcher-error"))GlassState.log("Mixer launcher empty slot failed: "+e);}return false;}
        finally{if(saved)g.LHs();}
    }
    // The scene painters call FSQ on a stock path. Scope replacement to the
    // exact concrete scene widgets while the ordinary widget background runs.
    private record ScenePaint(bdD widget,rxJ graphics,Ieo original,boolean diagnostic,boolean arranger) {}
    private static final ThreadLocal<ScenePaint> scenePaint=new Slot<>();
    // Observed Bitwig 6.1 cool greys. Keep the existing neutral thresholds
    // for other palettes, especially saturated state and signal colors.
    // Dark blue-grey surfaces: red <= green <= blue with green near the middle and a
    // small spread. Themes shade this family differently, so never match exact values.
    static boolean coolBacking(int r,int g,int b){
        if(r<0||r>g||g>b||r>64||g>70||b>82)return false;
        int spread=b-r;
        return spread<=10+b/10&&(g-r)*10>=spread*3&&(g-r)*10<=spread*7;
    }
    // The menu structure and theme role already identify a shell: any dark opaque theme color qualifies.
    static boolean shellColor(int r,int g,int b,float a){
        return Float.isFinite(a)&&a>=.98f&&Math.max(r,Math.max(g,b))<=110;
    }
    private static boolean shellColor(Ieo c){return c!=null&&!c.cPL()&&shellColor(c.YEn(),c.d3J(),c.mQv(),c.FHv());}
    static boolean coolButton(int r,int g,int b){
        return coolBacking(r,g,b)||(r==64&&g==69&&b==82)||(r==58&&g==63&&b==73);
    }
    static boolean neutralLauncherColor(Ieo c){
        if(c==null || c.cPL() || c.FHv()<0.98f)return false;
        int max=Math.max(c.YEn(),Math.max(c.d3J(),c.mQv()));
        int min=Math.min(c.YEn(),Math.min(c.d3J(),c.mQv()));
        return max<=110 && (max-min<=8||coolBacking(c.YEn(),c.d3J(),c.mQv()));
    }
    private static boolean safeLauncherBounds(duh w,rxJ g){
        long width=w.SLz(),height=w.skO();
        if(width<8 || width>2048 || height<8 || height>2048)return false;
        ERB clip=g.ns_().jaQ(0,0,width,height);
        return safeArrangerRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN());
    }
    // Distinct Arranger launchers constructed by bbf / bCA and bAY.
    static boolean arrangerLauncherPath(int panel,boolean stop,String... path){
        if(panel!=4)return false;
        boolean host=false,child=false;
        for(String type:path){
            if(type.equals("aXY"))break;
            if(!stop && (type.equals("bbf")||type.equals("bCA")))return true;
            if(stop && type.equals("bAY"))host=true;
            if(stop && (type.equals("bts")||type.equals("bfa")))child=true;
        }
        return stop && host && child;
    }
    private static boolean arrangerLauncherScope(duh w,Region r,boolean stop){
        if(r==null || r.panel()!=4)return false;
        // Match the same ancestors without constructing a list and array for every cell.
        int depth=0;boolean host=false,child=false;
        for(duh q=w;q!=null&&depth++<64;q=q.xxo()){
            String t=widgetType(q);
            if(t.equals("aXY"))break;
            if(!stop&&(t.equals("bbf")||t.equals("bCA")))return true;
            if(stop&&t.equals("bAY"))host=true;
            if(stop&&(t.equals("bts")||t.equals("bfa")))child=true;
            if(q==r.root())break;
        }
        return stop&&host&&child;
    }
    static boolean arrangerLauncherStructuralType(String type,String theme,long width,long height){
        return greyTheme(theme,5) && (type.equals("bbf")||type.equals("bCA")||type.equals("ban")||type.equals("baU"))
            && width>=24 && width<=32768 && height>=12 && height<=32768;
    }
    private static boolean arrangerLauncherStructural(duh w,Region r,String type,String theme){
        return GlassState.arrangerLauncher() && r.panel()==4
            && arrangerLauncherStructuralType(type,theme,w.SLz(),w.skO()) && arrangerLauncherScope(w,r,false);
    }
    // dev78: host, stop-column and layout backings constructed by aEP.
    // The ancestry from the candidate to aEP must contain only known layouts:
    // never descend into clip/scene/track widgets or the separate aET overlay.
    static boolean arrangerLauncherBackingPath(int panel,String theme,long width,long height,boolean scrollbarChild,String... path){
        if(panel!=4 || path.length==0 || width<8 || width>8192 || height<8 || height>8192)return false;
        String type=path[0];
        boolean candidate=switch(type){
            case "aEP" -> "Grey 2".equals(theme);
            case "bAY" -> "Grey 4".equals(theme)||"Grey 2".equals(theme);
            case "dVD" -> "Grey 1".equals(theme);
            case "dTa" -> "Grey 2".equals(theme);
            case "dmM" -> "Grey 2".equals(theme)&&scrollbarChild&&width>=24&&height<=80;
            default -> false;
        };
        if(!candidate)return false;
        int host=-1;
        for(int i=type.equals("aEP")?0:1;i<path.length && i<=12;i++){
            if("aEP".equals(path[i])){host=i;break;}
            if(!switch(path[i]){
                case "dVD","dmM","dVS","dVG","dTa","dRZ","dVt","dVa","dWW","dVP","dXc","drg" -> true;
                default -> false;
            })return false;
        }
        if(host<0)return false;
        for(int i=host+1;i<path.length;i++){
            if("aET".equals(path[i]))return false;
            if("aXY".equals(path[i]))return true;
        }
        return false;
    }
    private static boolean arrangerLauncherBacking(duh w,Region r,String type,String theme,Ieo original){
        if(r==null||r.panel()!=4||!GlassState.arrangerEnabled()||!GlassState.arrangerLauncher()||!GlassState.arrangerLauncherBacking()||GlassState.debugPanel()!=0)return false;
        if(!type.equals("aEP")&&!type.equals("bAY")&&!type.equals("dVD")&&!type.equals("dTa")&&!type.equals("dmM"))return false;
        if(!theme.equals("Grey 1")&&!theme.equals("Grey 2")&&!theme.equals("Grey 4"))return false;
        if(!neutralLauncherColor(original))return false;
        boolean scrollbarChild=false;
        if(type.equals("dmM")){
            if(w.skO()>80 || w.dez()!=1)return false;
            scrollbarChild=widgetType(w.n_(0)).equals("dSc");
            if(!scrollbarChild)return false;
        }
        java.util.ArrayList<String> path=new java.util.ArrayList<>();
        for(duh q=w;q!=null&&path.size()<64;q=q.xxo()){
            path.add(widgetType(q));
            if(q==r.root())break;
        }
        return arrangerLauncherBackingPath(r.panel(),theme,w.SLz(),w.skO(),scrollbarChild,path.toArray(String[]::new));
    }
    // dev82: the top-level bCA (bAM) has separate Grey 1 structural layouts.
    // They extend past the last scene when the launcher fills the whole Arranger.
    // Do not match the layouts inside group cells, clips, or the overlay.
    static boolean arrangerSceneAreaPath(int panel,String theme,long width,long height,String... path){
        if(panel!=4||!"Grey 1".equals(theme)||width<8||height<8||width>8192||height>8192||!startsPath(path,"dVD"))return false;
        int stage=0;
        for(int i=1;i<path.length&&i<=32;i++){
            String type=path[i];
            if("aET".equals(type))return false;
            if(stage==2){if("aXY".equals(type))return true;continue;}
            if(stage==0&&"bCA".equals(type)){stage=1;continue;}
            if(stage==1&&"aEP".equals(type)){stage=2;continue;}
            if(!switch(type){
                case "dVD","dmM","dVS","dVG","dTa","dRZ","dVt","dVa","dWW","dVP","dXc","drg" -> true;
                default -> false;
            })return false;
        }
        return false;
    }
    // dev83: the two separate row backings observed through live pins.
    // Owners are the clip-row and group-scene-row superclass constructors,
    // not every dVD or dsT in the Arranger. Keep the overlay out.
    static boolean arrangerSceneRowPath(int panel,String type,String theme,long width,long height,
            boolean clipRow,boolean groupRow,String... path){
        if(panel!=4||width<8||height<8||width>8192||height>512||path.length<4||!type.equals(path[0]))return false;
        if(!((clipRow&&type.equals("dVD")&&theme.equals("Grey 1"))||
             (groupRow&&type.equals("dsT")&&theme.equals("Grey 2")&&path[1].equals("dXc"))))return false;
        boolean grid=false,host=false;
        for(int i=1;i<path.length&&i<64;i++){
            String q=path[i];
            if(q.equals("aET"))return false;
            if(q.equals("bCA"))grid=true;
            if(q.equals("aEP")&&grid)host=true;
            if(q.equals("aXY"))return grid&&host;
        }
        return false;
    }
    private static boolean arrangerSceneRow(duh w,int panel,String type,String theme){
        if(!type.equals("dVD")&&!type.equals("dsT"))return false;
        duh parent=w.xxo();
        boolean clip=parent instanceof bcu;
        boolean group=false;
        if(type.equals("dsT")&&parent instanceof dXc){
            for(duh q=parent;q!=null;q=q.xxo()){
                if(q instanceof bdH){group=true;break;}
                if(q instanceof bCA||!(q instanceof dXc||q instanceof dVD||q instanceof dTa||q instanceof dmM||q instanceof dVS||q instanceof dVG))break;
            }
        }
        return arrangerSceneRowPath(panel,type,theme,w.SLz(),w.skO(),clip,group,compactPath(w));
    }
    // RC2. The playback column lives under aET, outside the aEP scene grid.
    static boolean rcScenePath(int panel,String theme,long w,long h,String... p){
        if(panel!=4||w<8||w>8192||h<8||h>8192||containsPath(p,"btx")||containsPath(p,"aYi"))return false;
        if("Grey 1".equals(theme)&&w<=1024&&orderedPath(p,"aFf","dWI","aXY"))
            return h<=96&&startsPath(p,"dmM","dVD","dVD","aFf","dWI","dVD","aXY")
                ||startsPath(p,"btH","dWW","dmM","dVD","dVD","bto","dmM","btj");
        if(w<=96&&orderedPath(p,"aET","dVa","aXY"))
            return "Grey 4".equals(theme)&&startsPath(p,"bAY","dTa","dVD","dVD","aET")
                ||"Grey 2".equals(theme)&&startsPath(p,"bAF","dVD","bAY","dTa","dVD","dVD","aET")
                ||"Grey 5".equals(theme)&&startsPath(p,"bbT","dVD","aET");
        return h<=160&&"Grey 2".equals(theme)&&startsAny(p,"doz","dsT")
            &&orderedPath(p,"dXc","dVD","baJ","dTa","aEP","aXY");
    }
    private static boolean arrangerSceneArea(duh w,Region r,String type,String theme,Ieo original){
        if(r==null||r.panel()!=4||!GlassState.arrangerEnabled()||!GlassState.arrangerLauncher()||!GlassState.arrangerLauncherBacking()||GlassState.debugPanel()!=0)return false;
        if(!neutralLauncherColor(original))return false;
        if(darkTest()&&GlassState.arrangerOpacity()<100
            &&(type.equals("btH")||type.equals("dmM")&&"Grey 1".equals(theme)&&w.skO()<=96||type.equals("bAY")||type.equals("bAF")||type.equals("bbT")||type.equals("doz")||type.equals("dsT"))
            &&rcScenePath(4,theme,w.SLz(),w.skO(),compactPath(w)))return true;
        if((type.equals("bbT")&&"Grey 5".equals(theme)||type.equals("dVP")&&"Grey 1".equals(theme)
            ||type.equals("dVD")&&"Grey 1".equals(theme)&&w.xxo() instanceof baA)
            &&darkTest()&&GlassState.arrangerOpacity()<100&&sceneBackingPath(r.panel(),theme,w.SLz(),w.skO(),compactPath(w)))return true;
        if(arrangerSceneRow(w,r.panel(),type,theme))return true;
        if(!"dVD".equals(type)||!"Grey 1".equals(theme))return false;
        return arrangerSceneAreaPath(r.panel(),theme,w.SLz(),w.skO(),compactPath(w));
    }
    // dev79: bAM creates trailing blank-area widgets separately from the launcher host.
    // Only the exact top-level grid filler and its two stop-column fillers qualify.
    static boolean arrangerLauncherFillerPath(int panel,String theme,long width,long height,String... path){
        if(panel!=4 || path.length<5 || width<8 || width>8192 || height<8 || height>8192 || !"dVD".equals(path[1]))return false;
        String owner;
        if("bvp".equals(path[0])&&"Grey 1".equals(theme))owner="bCA";
        else if("bAF".equals(path[0])&&"Grey 2".equals(theme))owner="bAY";
        else return false;
        boolean seenOwner=false,seenHost=false;
        for(int i=1;i<path.length && i<=24;i++){
            String type=path[i];
            if("aET".equals(type))return false;
            if(seenHost){
                if("aXY".equals(type))return true;
                continue;
            }
            if(!seenOwner&&owner.equals(type)){seenOwner=true;continue;}
            if(seenOwner&&"aEP".equals(type)){seenHost=true;continue;}
            if(!switch(type){
                case "dVD","dmM","dVS","dVG","dTa","dRZ","dVt","dVa","dWW","dVP","dXc","drg" -> true;
                default -> false;
            })return false;
        }
        return false;
    }
    private static boolean arrangerLauncherFiller(duh w,Region r,String type,String theme,Ieo original){
        if(r==null||r.panel()!=4||!GlassState.arrangerEnabled()||!GlassState.arrangerLauncher()||!GlassState.arrangerLauncherBacking()||GlassState.debugPanel()!=0)return false;
        if(!"bvp".equals(type)&&!"bAF".equals(type))return false;
        java.util.ArrayList<String> path=new java.util.ArrayList<>();
        for(duh q=w;q!=null&&path.size()<64;q=q.xxo()){
            path.add(widgetType(q));
            if(q==r.root())break;
        }
        if(!path.contains("aEP"))return false;
        boolean eligible=neutralLauncherColor(original)&&arrangerLauncherFillerPath(r.panel(),theme,w.SLz(),w.skO(),path.toArray(String[]::new));
        {if(GlassState.detailedLog()&&GlassState.claimLog("arranger-launcher-filler-candidate:"+type+":"+widgetType(w.xxo())+":"+theme+":"+eligible))GlassState.log("Arranger launcher filler candidate: widget="+type+" theme="+theme+" selected="+eligible+" size="+w.SLz()+"x"+w.skO()+" chain="+String.join(" <- ",path));}
        return eligible;
    }
    private static Ieo launcherTint(Ieo original,boolean arranger){
        if(!arranger)return mixerTint(original);
        if(GlassState.get()==8)return new Ieo(0f,0.8f,1f,0.25f);
        float a=(float)(GlassState.arrangerOpacity()/100.0);
        return switch(GlassState.effectiveTint()){
            case 2 -> new Ieo((float)(GlassState.effectiveRed()/255.0),(float)(GlassState.effectiveGreen()/255.0),(float)(GlassState.effectiveBlue()/255.0),a);
            case 0 -> new Ieo(original.jaQ(),original.EwU(),original.qKA(),a);
            default -> new Ieo(0.08f,0.08f,0.09f,a);
        };
    }
    private static boolean launcherSceneScope(duh w,Region r){
        return r!=null && r.panel()==5 && (mixerAncestor(w,r,"bDl") || mixerAncestor(w,r,"bCY"));
    }
    // Dev 26 scan: top scene cells have their own baJ host outside the bCA grid.
    static boolean sceneHeaderPath(int panel,long width,long height,String... p){
        return panel==4&&width>=8&&width<=8192&&height>=8&&height<=160
            &&startsPath(p,"baE","dVP","dVD","baJ")&&orderedPath(p,"baJ","dTa","aEP","aXY")
            &&!containsPath(p,"aET")&&!containsPath(p,"bCA");
    }
    static boolean sceneBackingPath(int panel,String theme,long width,long height,String... p){
        if(panel!=4||width<8||height<8||width>8192||height>512||containsPath(p,"aET"))return false;
        if("Grey 5".equals(theme))return width<=128&&height<=160&&startsPath(p,"bbT","dVD","dVD","aEP")
            &&orderedPath(p,"aEP","dVa","aXY");
        return "Grey 1".equals(theme)&&(startsPath(p,"dVP","dVD","baA")||startsPath(p,"dVD","baA"))
            &&orderedPath(p,"baA","btK","bbk","bCA","aEP","aXY");
    }
    static Ieo sceneHeaderInk(Ieo stock,Ieo neutral,boolean selected){
        if(stock==null||neutral==null||stock.FHv()<=0)return stock;
        boolean colored=Math.max(stock.YEn(),Math.max(stock.d3J(),stock.mQv()))-
            Math.min(stock.YEn(),Math.min(stock.d3J(),stock.mQv()))>8;
        Ieo rgb=colored||selected?stock:neutral;
        float alpha=neutral.FHv();
        if(colored)alpha+=.20f*(1-alpha);
        if(selected)alpha=selectedTrackAlpha(alpha);
        return new Ieo(rgb.jaQ(),rgb.EwU(),rgb.qKA(),Math.min(stock.FHv(),alpha));
    }
    static boolean slotEligible(boolean empty,boolean special,boolean enabled,Ieo original){
        return empty&&(!special||(enabled&&neutralLauncherColor(original)));
    }
    static Ieo selectedSlotInk(Ieo base){
        float a=base.FHv();
        return new Ieo(base.jaQ(),base.EwU(),base.qKA(),a+.22f*(1-a));
    }
    static Ieo sceneButtonInk(Ieo stock,Ieo base,boolean selected,double strength){
        Ieo ink=sceneHeaderInk(stock,base,selected);
        if(ink==null||strength<=0||!neutralLauncherColor(stock)||ink.FHv()>=1)return ink;
        float lift=(float)(.12*Math.min(1,strength/100));
        return new Ieo(ink.jaQ()+(1-ink.jaQ())*lift,ink.EwU()+(1-ink.EwU())*lift,
            ink.qKA()+(1-ink.qKA())*lift,ink.FHv());
    }
    static boolean sceneDividerPath(int panel,String... p){
        if(panel==4&&startsPath(p,"dVD")&&orderedPath(p,"aET","dVa","aXY")
            &&!containsPath(p,"btx")&&!containsPath(p,"aYi")
            &&(startsPath(p,"dVD","aET")||startsPath(p,"dVD","dVD","aET")
            ||startsPath(p,"dVD","dVD","bAY")||startsPath(p,"dVD","bAY","dWW")
            ||startsPath(p,"dVD","bto","bts")||startsPath(p,"dVD","dng","btK","bfa")
            ||startsPath(p,"dVD","bAY","dTa")||startsPath(p,"dVD","dTa","dVD","dVD","aET")))return true;
        if(panel==4&&orderedPath(p,"dVa","aXY")&&!containsPath(p,"aET")&&!containsPath(p,"aEP")
            &&startsPath(p,"dVD","dWW","dVa","dXc","dVD","aXY"))return true;
        if(panel==4&&orderedPath(p,"aET","dVa","aXY")&&!containsPath(p,"btx")
            &&(startsPath(p,"dVD","bAY","dTa","dVD","dVD","aET")
                ||startsPath(p,"dVD","bAF","dVD","bAY","dTa","dVD","dVD","aET")))return true;
        if(panel!=4||!startsPath(p,"dVD")||!orderedPath(p,"aEP","aXY")
            ||containsPath(p,"aET")||containsPath(p,"btx")||containsPath(p,"aYi"))return false;
        return startsPath(p,"dVD","aEP")||startsPath(p,"dVD","dVD","aEP")
            ||startsPath(p,"dVD","baJ")||startsPath(p,"dVD","baU")||startsPath(p,"dVD","baA")
            ||startsPath(p,"dVD","bCA")||startsPath(p,"dVD","dVD","bCA")
            ||startsPath(p,"dVD","dTa","dVD","dVD","aEP")
            ||startsPath(p,"dVD","bAY")||startsPath(p,"dVD","dVD","bAY")||startsPath(p,"dVD","bAF","dVD","bAY")
            ||startsPath(p,"dVD","bto","bbf")||startsPath(p,"dVD","dVD","bto","bbf")
            ||startsPath(p,"dVD","bto","bts")||startsPath(p,"dVD","dng","btK","bfa")
            ||startsPath(p,"dVD","dng","btK","dng","bbk")||startsPath(p,"dVD","dWI","dVD","dng","btK")
            ||startsPath(p,"dVD","dng","dWI","dVD","dVD","bto","bbf");
    }
    static Ieo sceneDividerInk(double brightness){
        float alpha=(float)(.06+.20*Math.max(0,Math.min(100,brightness))/100);
        return new Ieo(.90f,.90f,.90f,alpha);
    }
    // dVD resolves one ink before its rectangle loop. Only our own cached brush
    // uses SOURCE. Every nonempty draw sets its brush before the first fill.
    private record SceneBrush(double strength,Ieo ink){}
    private static volatile SceneBrush dividerCache;
    private static final ThreadLocal<Boolean> useSceneSource=new Slot<>();
    static Ieo sceneBrush(double strength){
        SceneBrush brush=dividerCache;
        if(brush==null||brush.strength()!=strength)
            dividerCache=brush=new SceneBrush(strength,sceneDividerInk(strength));
        return brush.ink();
    }
    public static void dividerBrush(rxJ g,Ieo ink){
        SceneBrush brush=dividerCache;
        useSceneSource.set(brush!=null&&ink==brush.ink());
        g.YLV(ink);
    }
    public static void dividerFill(rxJ g){
        if(!Boolean.TRUE.equals(useSceneSource.get())){g.FSQ();return;}
        g.AxB();
        try{g.v33(KGE.valueOf("SOURCE"));g.FSQ();}finally{g.LHs();}
    }
    private static boolean sceneDetailsEnabled(){
        return darkTest()&&GlassState.arrangerEnabled()&&GlassState.arrangerLauncher()
            &&GlassState.arrangerLauncherBacking()&&GlassState.arrangerOpacity()<100&&GlassState.debugPanel()==0;
    }
    // bdu.a_ draws a second, one-pixel rectangle only in taller group rows.
    public static void paintSceneSeparator(rxJ g){
        ScenePaint ctx=scenePaint.get();
        if(ctx==null||ctx.graphics()!=g||!ctx.arranger()||ctx.diagnostic()||!(ctx.widget() instanceof baQ)
            ||!sceneDetailsEnabled()){g.FSQ();return;}
        g.AxB();
        try{
            g.v33(KGE.valueOf("SOURCE"));g.YLV(sceneBrush(GlassState.dividerBrightness()));
            g.FSQ();
        }finally{g.LHs();}
    }
    private static ScenePaint prepareScenePaint(duh widget,rxJ g){
        boolean diagnostic=GlassState.debugPanel()==5;
        boolean header=widget.getClass()==baE.class;
        boolean arranger=header||widget.getClass()==baQ.class;
        if(header&&(!darkTest()||!GlassState.arrangerLauncherBacking()||GlassState.arrangerOpacity()>=100))return null;
        if(!arranger && widget.getClass()!=bev.class && widget.getClass()!=beF.class)return null;
        if(arranger){
            diagnostic=GlassState.debugPanel()==4;
            if(!diagnostic && !(GlassState.arrangerEnabled() && GlassState.arrangerLauncher()))return null;
        }else if(!diagnostic && !(GlassState.mixerEnabled() && GlassState.mixerLauncherScenes()))return null;
        try{
            bdD scene=(bdD)widget;
            Region r=region(scene);
            if(header){
                if(r==null||!sceneHeaderPath(r.panel(),scene.SLz(),scene.skO(),compactPath(scene)))return null;
            }else if(arranger ? !arrangerLauncherScope(scene,r,false) : !launcherSceneScope(scene,r))return null;
            Ieo color=scene.BAT();
            boolean selected=scene.eak() || scene.VRc();
            String type=widgetType(scene);
            if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.observe(scene,null,color,"custom scene painter; selected="+selected);
            if(diagnostic && mixerMapLogAllowed((arranger?"arranger:":"mixer:")+"scene:"+type+":"+selected+":"+(color==null?"null":color.YEn()+","+color.d3J()+","+color.mQv())))
                GlassState.log((arranger?"Arranger":"Mixer")+" launcher scene map: epoch="+GlassState.mixerMapEpoch()+" widget="+type+" selected="+selected+" rgb="+(color==null?"none":color.YEn()+","+color.d3J()+","+color.mQv())+" size="+scene.SLz()+"x"+scene.skO()+" chain="+chain(scene,r.root()));
            if(!safeLauncherBounds(scene,g))return null;
            if(header||(arranger&&sceneDetailsEnabled())){
                if(color==null||color.FHv()<.98f||color.cPL())return null;
                if(GlassState.opacityScan())OpacityScanner.focus(scene,"Dev29 scene cell");
            }else if(selected||!neutralLauncherColor(color))return null;
            return new ScenePaint(scene,g,color,diagnostic,arranger);
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("scene-scope-error"))GlassState.log("Mixer launcher scene scope failed: "+e);}return null;}
    }
    // The first fill is the background. Keep foreground symbols and geometry stock.
    public static void paintSceneFill(rxJ g){
        ScenePaint ctx=scenePaint.get();
        if(ctx==null || ctx.graphics()!=g){g.FSQ();return;}
        boolean saved=false,filled=false;
        try{
            Ieo color=ctx.diagnostic()?new Ieo(0.20f,0.82f,0.62f,1f):launcherTint(ctx.original(),ctx.arranger());
            if(ctx.arranger()&&!ctx.diagnostic()&&sceneDetailsEnabled())color=sceneButtonInk(ctx.original(),color,ctx.widget().eak()||ctx.widget().VRc(),GlassState.hierarchyStrength());
            g.AxB();saved=true;
            if(!ctx.diagnostic())g.v33(KGE.valueOf("SOURCE"));
            g.YLV(color);g.FSQ();filled=true;
            if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.applied(ctx.widget(),ctx.diagnostic()?"scene diagnostic fill":"scene PATH SOURCE",color);
            if(!ctx.diagnostic()&&(GlassState.opacityScan()||GlassState.widgetInspector())){if(GlassState.detailedLog()&&GlassState.claimLog((ctx.arranger()?"arranger":"mixer")+"-scene-fill:"+widgetType(ctx.widget())))GlassState.log((ctx.arranger()?"Arranger":"Mixer")+" launcher scene PATH SOURCE: widget="+widgetType(ctx.widget())+" opacity="+(color.FHv()*100f));}
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("mixer-scene-fill-error"))GlassState.log("Mixer launcher scene fill failed: "+e);}}
        finally{if(saved)g.LHs();}
        if(!filled){g.YLV(ctx.original());g.FSQ();}
    }
    // Replace only the explicit launcher-button backing call in bbT/bbP;
    // their foreground icons, active states and actions are still stock.
    public static void paintProjectStopBacking(bbT button,rxJ g,boolean active,fj state){
        if(!paintIdleLauncherButton(button,g,active,state))button.v33(g,active,state);
    }
    public static void paintTrackStopBacking(bbP button,rxJ g,boolean active,fj state){
        if(!paintIdleLauncherButton(button,g,active,state))button.v33(g,active,state);
    }
    static boolean launcherStatusCandidate(boolean enabled,boolean trackButton,boolean projectIdle,boolean supportedKind,fj state){
        return enabled && supportedKind && (trackButton ? (state==fj.v33 || state==fj.TUp) : projectIdle && state==null);
    }
    static boolean stoppedStatusBrighter(bbG kind,boolean stopUnavailable,boolean returnUnavailable){
        return kind==bbG.v33 ? !stopUnavailable : (kind==bbG.TUp||kind==bbG.YLV)&&!returnUnavailable;
    }
    static boolean sceneOverlayPath(long w,long h,String... p){
        return w>=8&&w<=96&&h>=8&&h<=2048&&startsPath(p,"bbP")
            &&orderedPath(p,"btK","bfa","bAY","aET","aXY");
    }
    private static boolean paintIdleLauncherButton(bbH button,rxJ g,boolean active,fj state){
        boolean diagnostic=GlassState.debugPanel()==5;
        boolean mixerStatusEnabled=GlassState.mixerEnabled()&&GlassState.mixerStoppedStatus()&&GlassState.debugPanel()==0;
        boolean arrangerStatusEnabled=GlassState.arrangerEnabled()&&GlassState.arrangerLauncher()&&GlassState.arrangerLauncherBacking()&&GlassState.debugPanel()==0;
        if(!diagnostic && GlassState.debugPanel()!=4 && !(GlassState.mixerEnabled() && GlassState.mixerLauncherStop()) && !(GlassState.arrangerEnabled() && GlassState.arrangerLauncher()) && !mixerStatusEnabled)return false;
        if(button.getClass()!=bbT.class && button.getClass()!=bbP.class)return false;
        boolean saved=false;
        try{
            Region r=region(button);
            boolean arranger=r!=null && r.panel()==4;
            if(arranger){
                diagnostic=GlassState.debugPanel()==4;
                if(!diagnostic && !(GlassState.arrangerEnabled() && GlassState.arrangerLauncher()))return false;
                if(!arrangerLauncherScope(button,r,true))return false;
            }else{
                if(!diagnostic && !(GlassState.mixerEnabled() && GlassState.mixerLauncherStop()) && !mixerStatusEnabled)return false;
                if(!launcherSceneScope(button,r) || !(mixerAncestor(button,r,"bxJ") || mixerAncestor(button,r,"bDl"))){
                    if(mixerStatusEnabled&&r!=null&&r.panel()==5&&button.getClass()==bbP.class)
                        {if(GlassState.detailedLog()&&GlassState.claimLog("mixer-status-scope:"+widgetType(button.xxo())))GlassState.log("Mixer launcher status skipped: scope mismatch chain="+chain(button,r.root()));}
                    return false;
                }
            }
            bbG kind=button.YLV;
            // Existing idle path remains independently switchable. The exact stock
            // neutral background call does not use playback state; leave launcher
            // playing/recording foreground and backing paths unmodified.
            boolean projectIdle=button.getClass()==bbT.class && state==null && ((bbT)button).oSF().fVT()<=0;
            boolean idle=(button instanceof bbT ? projectIdle : !active && state==fj.v33)
                && !button.GaO() && !button.ZZs() && !button.Wmn();
            boolean overlay=arranger&&arrangerStatusEnabled&&button.getClass()==bbP.class&&kind==bbG.EwU
                &&sceneOverlayPath(button.SLz(),button.skO(),compactPath(button));
            boolean eligible=overlay||kind==bbG.v33 || kind==bbG.TUp || kind==bbG.YLV || kind==bbG.jaQ;
            boolean statusEnabled=arranger?arrangerStatusEnabled:mixerStatusEnabled;
            boolean projectStatusOnly=!arranger&&button.getClass()==bbT.class&&kind==bbG.jaQ&&mixerAncestor(button,r,"bDl");
            boolean stoppedStatus=overlay||launcherStatusCandidate(statusEnabled,button.getClass()==bbP.class,projectIdle||projectStatusOnly,eligible,state);
            boolean oldRuleAllowed=arranger||diagnostic||GlassState.mixerLauncherStop();
            String panel=arranger?"Arranger":"Mixer";
            if(statusEnabled)
                {if(GlassState.detailedLog()&&GlassState.claimLog(panel+"-status-candidate:"+widgetType(button)+":"+kind+":"+active+":"+state+":"+stoppedStatus))GlassState.log(panel+" launcher status candidate: widget="+widgetType(button)+" kind="+kind+" active="+active+" state="+state+" selected="+stoppedStatus+" size="+button.SLz()+"x"+button.skO()+" chain="+chain(button,r.root()));}
            if(diagnostic && mixerMapLogAllowed((arranger?"arranger:":"mixer:")+"stop:"+widgetType(button)+":"+kind+":"+idle+":"+state))
                GlassState.log((arranger?"Arranger":"Mixer")+" launcher stop map: epoch="+GlassState.mixerMapEpoch()+" widget="+widgetType(button)+" kind="+kind+" idle="+idle+" state="+state+" size="+button.SLz()+"x"+button.skO()+" chain="+chain(button,r.root()));
            if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.observe(button,null,null,"custom stop painter; kind="+kind+" idle="+idle+" active="+active+" state="+state+" eligible="+eligible+" stoppedStatus="+stoppedStatus);
            if(!eligible || !(stoppedStatus||(idle&&oldRuleAllowed)))return false;
            if(!safeLauncherBounds(button,g)){
                if(stoppedStatus){if(GlassState.claimLog(panel+"-status-bounds:"+kind))GlassState.log(panel+" launcher status skipped: unsafe bounds kind="+kind+" size="+button.SLz()+"x"+button.skO());}
                return false;
            }
            // Stock bbH chooses Grey 5 for available stop/return controls and
            // Grey 3 for the alternate/disabled and status-only background.
            boolean brighter=stoppedStatus?stoppedStatusBrighter(kind,button.ZZs(),button.Wmn()):kind==bbG.v33 || kind==bbG.TUp || kind==bbG.YLV;
            eeC stopTheme=overlay?button.puN().NC3():brighter?button.puN().XOR():button.puN().qpF();
            Ieo original=stopTheme.v33(button);
            if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.observe(button,stopTheme,original,"custom stop painter; kind="+kind+" idle="+idle+" active="+active+" state="+state);
            if(!neutralLauncherColor(original)){
                if(stoppedStatus){if(GlassState.detailedLog()&&GlassState.claimLog(panel+"-status-color:"+kind))GlassState.log(panel+" launcher status skipped: non-neutral or non-opaque stock theme kind="+kind);}
                return false;
            }
            Ieo color=diagnostic?new Ieo(0.26f,0.70f,0.95f,1f):launcherTint(original,arranger);
            g.AxB();saved=true;
            if(!diagnostic)g.v33(KGE.valueOf("SOURCE"));
            g.NKN();g.v33(0L,0L,button.SLz(),button.skO());g.YLV(color);g.FSQ();
            if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.applied(button,diagnostic?"stop diagnostic fill":"stop PATH SOURCE",color);
            if(!diagnostic && stoppedStatus){if(GlassState.detailedLog()&&GlassState.claimLog(panel+"-status-fill:"+widgetType(button)+":"+kind+":"+active+":"+state))GlassState.log(panel+" launcher status PATH SOURCE: widget="+widgetType(button)+" kind="+kind+" active="+active+" state="+state+" opacity="+(color.FHv()*100f));}
            else if(!diagnostic){if(GlassState.detailedLog()&&GlassState.claimLog((arranger?"arranger":"mixer")+"-stop-fill:"+widgetType(button)+":"+kind))GlassState.log((arranger?"Arranger":"Mixer")+" launcher stop PATH SOURCE: widget="+widgetType(button)+" kind="+kind+" opacity="+(color.FHv()*100f));}
            return true;
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("mixer-stop-fill-error"))GlassState.log("Mixer launcher stop backing failed: "+e);}return false;}
        finally{if(saved)g.LHs();}
    }
    private static final Set<String> launcherFillerEntries=ConcurrentHashMap.newKeySet();
    private static void traceLauncherFillerEntry(duh widget){
        if(!GlassState.arrangerEnabled()||!GlassState.arrangerLauncher()||!GlassState.arrangerLauncherBacking()||GlassState.debugPanel()!=0)return;
        if(widget.getClass()!=bAF.class&&widget.getClass()!=bvp.class)return;
        if(launcherFillerEntries.size()>=32)return;
        try{
            Region r=region(widget);
            if(r==null||r.panel()!=4||!mixerAncestor(widget,r,"aEP"))return;
            eeC theme=widget.SCN();if(theme==null)theme=widget.HIc();
            String name=theme==null?"none":String.valueOf(theme.IFc());
            String ancestry=chain(widget,r.root());
            String key=ancestry+":"+name;
            if(launcherFillerEntries.size()<32&&launcherFillerEntries.add(key))
                GlassState.log("Arranger launcher filler paint entry: widget="+widgetType(widget)+" declared="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+ancestry);
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("launcher-filler-trace-error"))GlassState.log("Arranger launcher filler trace failed: "+e);}}
    }
    // Only the toolbar's layout container and outer main-panel splitters.
    // The full path deliberately excludes nested editor/device layout splitters.
    static int dividerRole(String... path){
        if(startsPath(path,"dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe"))return 1;
        int n=0;while(n<path.length && "aCK".equals(path[n]))n++;
        if(n>0 && startsPathAt(path,n,"dXc","drg","dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe"))return 2;
        return 0;
    }
    private static boolean validDividerBox(long[] box,long width,long height){
        return box!=null && box.length==4 && width>0 && width<=32768 && height>0 && height<=32768
            && box[0]>=0 && box[0]<=width && box[1]>=0 && box[1]<=height
            && box[2]>0 && box[2]<=width-box[0] && box[3]>0 && box[3]<=height-box[1];
    }
    static long[] dividerGap(boolean vertical,long width,long height,long[] a,long[] b){
        if(!validDividerBox(a,width,height)||!validDividerBox(b,width,height))return null;
        int along=vertical?0:1,cross=1-along;
        if(a[along]>b[along]){long[] swap=a;a=b;b=swap;}
        long firstEnd=a[along]+a[along+2], gap=b[along]-firstEnd;
        long lo=Math.max(a[cross],b[cross]), hi=Math.min(a[cross]+a[cross+2],b[cross]+b[cross+2]);
        if(gap<1||gap>16||hi-lo<128)return null;
        return vertical?new long[]{firstEnd,lo,gap,hi-lo}:new long[]{lo,firstEnd,hi-lo,gap};
    }
    private static long[] dividerBox(duh child){
        return new long[]{child.TZp(),child.U2F(),child.SLz(),child.skO()};
    }
    private static boolean visibleDividerChild(duh parent,duh child){
        return child!=null && child.xxo()==parent && parent.SRI(child) && !child.OBW();
    }
    private static boolean overlapsDivider(long[] a,long[] b){
        return a[2]>0 && a[3]>0 && a[0]<b[0]+b[2] && b[0]<a[0]+a[2]
            && a[1]<b[1]+b[3] && b[1]<a[1]+a[3];
    }
    private static void paintPanelDividers(duh w,rxJ g){
        if(!GlassState.panelDividers()||GlassState.debugPanel()!=0)return;
        if(w.getClass()!=aCK.class && w.getClass()!=dVD.class)return;
        if(w.getClass()==dVD.class && !devicePath(w,"dVD","aZT","aBI"))return;
        if(w.getClass()==aCK.class && !(w.xxo() instanceof aCK) && !devicePath(w,"aCK","dXc","drg"))return;
        boolean saved=false;
        try{
            String[] path=compactPath(w);
            int role=dividerRole(path);if(role==0)return;
            duh a=null,b=null;
            if(role==1){
                for(int i=0;i<w.dez();i++){
                    duh c=w.n_(i);if(!visibleDividerChild(w,c))continue;
                    if(c.getClass()==dVS.class){if(a!=null)return;a=c;}
                    else if(c.getClass()==drg.class){if(b!=null)return;b=c;}
                }
            }else{
                dVd split=(aCK)w;a=split.EwU;b=split.qKA;
            }
            if(!visibleDividerChild(w,a)||!visibleDividerChild(w,b))return;
            long[] ra=dividerBox(a),rb=dividerBox(b);
            long[] gap=dividerGap(role==2,w.SLz(),w.skO(),ra,rb);
            boolean vertical=role==2 && gap!=null;
            if(role==2 && gap==null)gap=dividerGap(false,w.SLz(),w.skO(),ra,rb);
            String name=role==1?"toolbar-content":vertical?"outer vertical split":"outer horizontal split";
            String key=name+":"+widgetType(a)+":"+widgetType(b);
            {if(GlassState.detailedLog()&&GlassState.claimLog("panel-divider-candidate:"+key+":"+(gap!=null)))GlassState.log("Panel divider candidate: role="+name+" children="+widgetType(a)+"/"+widgetType(b)+" a="+java.util.Arrays.toString(ra)+" b="+java.util.Arrays.toString(rb)+" gap="+java.util.Arrays.toString(gap)+" chain="+String.join(" <- ",path));}
            if(gap==null)return;
            // Do not fill over any third visible child; blank spacers are OK.
            for(int i=0;i<w.dez();i++){
                duh c=w.n_(i);if(c!=a&&c!=b&&visibleDividerChild(w,c)&&overlapsDivider(dividerBox(c),gap))return;
            }
            ERB clip=g.ns_().jaQ(gap[0],gap[1],gap[2],gap[3]);
            if(!safeArrangerRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN()))return;
            float alpha=(float)(GlassState.chromeOpacity()/100.0);
            Ieo color=GlassState.get()==8?new Ieo(0f,0.8f,1f,0.25f):new Ieo(0.055f,0.055f,0.06f,alpha);
            g.AxB();saved=true;
            fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),color,false);
            if(darkTest()&&GlassState.chromeOpacity()<100&&GlassState.dividerBrightness()>0){
                ERB edge=g.ns_().jaQ(gap[0],gap[1],vertical?Math.min(1,gap[2]):gap[2],vertical?gap[3]:Math.min(1,gap[3]));
                if(safeArrangerRect(edge.cSc(),edge.cPL(),edge.FSQ(),edge.zeN())){
                    g.v33(KGE.valueOf("OVER"));g.TUp(new Ieo(.90f,.90f,.90f,(float)(GlassState.dividerBrightness()/100)));
                    g.NKN();g.TUp(edge.cSc(),edge.cPL(),edge.FSQ(),edge.zeN());g.FSQ();
                }
            }
            {if(GlassState.detailedLog()&&GlassState.claimLog("panel-divider-fill:"+key))GlassState.log("Panel divider PATH SOURCE: role="+name+" children="+widgetType(a)+"/"+widgetType(b)+" rect="+clip.cSc()+","+clip.cPL()+","+clip.FSQ()+","+clip.zeN()+" opacity="+color.FHv()*100f);}
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("panel-divider-error"))GlassState.log("Panel divider paint failed: "+e);}}
        finally{if(saved)g.LHs();}
    }
    // Exact aNT full-face fill. Record the actual resolved color rather than
    // the declared fallback theme. Gradient and outline branches stay stock.
    private record DeviceFace(duh widget,rxJ graphics,String theme,Ieo original,boolean flat,boolean permanent,boolean display,boolean slot,boolean modulator,int panel) {}
    private record DeviceScope(duh widget,rxJ graphics) {}
    private static final ThreadLocal<DeviceScope> deviceScope=new Slot<>();
    private static final ThreadLocal<DeviceFace> deviceFace=new Slot<>();
    private static final ThreadLocal<DeviceScope> nativeFaceScope=new Slot<>();
    private static final ThreadLocal<duh> targetedFaceSubmitted=new Slot<>();
    public static void enterDeviceFace(aNT w,rxJ g){
        deviceFace.remove();targetedFaceSubmitted.remove();
        if(darkTest()&&(deviceFacesEnabled()||deviceDisplaysEnabled()||deviceSlotsEnabled()||extraBackingEnabled(62)||extraBackingEnabled(68)||MaterialPreview.active()))
            nativeFaceScope.set(new DeviceScope(w,g));
        else nativeFaceScope.remove();
    }
    public static void leaveDeviceFace(aNT w){
        DeviceScope scope=nativeFaceScope.get();
        if(scope!=null&&scope.widget()==w){
            try{
                // Gradient fills used an independent paint pattern in Dev96.
                // Re-submit the exact neutral backing after that native fill,
                // before any of the device's child controls are painted.
                if(Surfaces.endFace(w))return;
                if(w.GaO()!=null&&(w.GaO().zeN()||w.GaO().Iz2())&&(w instanceof aOZ||w instanceof aOH||w instanceof aNY))
                    targetedFaceSubmitted.remove();
                repairTargetedDeviceBacking(w,scope.graphics());
            }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("dev98-native-face-exit"))GlassState.log("Native device face exit fallback: "+e);}}
            finally{nativeFaceScope.remove();deviceFace.remove();}
        }
    }
    static boolean deviceFacePath(int panel,long width,long height,String... path){
        if(panel!=3||width<8||height<8||width>2048||height>2048||containsPath(path,DEV+"hPR"))return false;
        boolean body=false,container=false;
        for(String q:path){
            if(q.equals("com.bitwig.flt.widget.core.device.S1I"))body=true;
            if(body&&q.equals("com.bitwig.flt.widget.core.device.Ozp"))container=true;
            if(q.equals("aYi"))return container;
        }
        return false;
    }
    // Promote only the confirmed aOZ control face, not every aNT subclass.
    // The verified device builder sits between the face and the device shell.
    static boolean permanentDeviceFacePath(int panel,String theme,long width,long height,String... path){
        if("Grey 3".equals(theme)&&startsPath(path,"aNY","aNY","dVS","dng",DEV+"cHc","aPV")
            &&deviceFacePath(panel,width,height,path))return true;
        if((!"Grey 3".equals(theme)&&!"Grey 4".equals(theme))||!startsPath(path,"aOZ")||!deviceFacePath(panel,width,height,path))return false;
        for(String q:path){
            if(q.equals("com.bitwig.flt.widget.core.device.cHc"))return true;
            if(q.equals("com.bitwig.flt.widget.core.device.S1I"))return false;
        }
        return false;
    }
    // Exact previously stock parameter-list path confirmed by dev84 live preview.
    static boolean deviceParameterListPath(int panel,String theme,long width,long height,String... path){
        return "Grey 3".equals(theme)&&width>=16&&height>=16&&deviceFacePath(panel,width,height,path)
            &&startsPath(path,"dSl","dVD","dVS","dVD","dVS","dmM","com.bitwig.flt.widget.core.device.q3x","dVS","dmM","dmM","dWW","dVD","dng","dVD","com.bitwig.flt.widget.core.device.S1I","dVD","dmM","com.bitwig.flt.widget.core.device.VqW","com.bitwig.flt.widget.core.device.Ozp");
    }
    private static boolean deviceParameterListBacking(duh w,int panel,String theme,Ieo original){
        return panel==3&&"dSl".equals(widgetType(w))&&"Grey 3".equals(theme)&&deviceFacesEnabled()&&GlassState.deviceOpacity()<100d
            &&neutralLauncherColor(original)&&MaterialPreview.customDeviceEligible(theme,original)
            &&deviceParameterListPath(panel,theme,w.SLz(),w.skO(),compactPath(w));
    }
    static boolean deviceFacesEnabled(int mode,int debug,boolean chainEnabled,boolean facesEnabled){
        return mode==9&&debug==0&&chainEnabled&&facesEnabled;
    }
    private static boolean deviceFacesEnabled(){
        return deviceFacesEnabled(GlassState.get(),GlassState.debugPanel(),GlassState.deviceEnabled(),GlassState.deviceFaces());
    }
    // A pin takes precedence, including an explicit 100% stock comparison.
    // Reset removes the pin and restores the permanent setting (or stock).
    static float deviceFaceAlpha(Float pin,boolean permanent,double panelOpacity){
        if(pin!=null)return Math.max(0f,Math.min(1f,pin));
        return permanent?(float)Math.max(0d,Math.min(1d,panelOpacity/100d)):1f;
    }
    public static Ieo deviceFaceColor(eeC theme,duh widget){
        deviceFace.remove();
        if(Surfaces.beginFace(theme,widget,nativeFaceScope.get()!=null?nativeFaceScope.get().graphics():deviceScope.get()!=null?deviceScope.get().graphics():null))return theme.v33(widget);
        Ieo color=deviceFaceColorNow(theme,widget);
        if(deviceFace.get()!=null)return color;
        if(nativeFaceScope.get()!=null&&Surfaces.gapFace(theme,widget,nativeFaceScope.get().graphics()))return color;
        return leftover(color,theme,widget);
    }
    private static Ieo deviceFaceColorNow(eeC theme,duh widget){
        Ieo original=theme.v33(widget);
        if(GlassState.opacityScan())WidgetInspector.observe(widget,theme,original,"device face lookup");
        DeviceScope scope=nativeFaceScope.get();
        if(scope==null||scope.widget()!=widget)scope=deviceScope.get();
        if(scope==null||scope.widget()!=widget||(!MaterialPreview.active()&&!deviceFacesEnabled()&&!deviceDisplaysEnabled()&&!deviceSlotsEnabled()&&!extraBackingEnabled(62)&&!extraBackingEnabled(68)))return original;
        deviceFace.remove();
        try{
            Region r=region(widget);
            String[] path=compactPath(widget);
            String themeName=String.valueOf(theme.IFc());
            boolean expanded=deviceDisplaysEnabled()&&(expandedGraphPath(themeName,widget.SLz(),widget.skO(),path)
                ||expandedEqFacePath(themeName,widget.SLz(),widget.skO(),path)
                ||expandedBuiltInFacePath(themeName,widget.SLz(),widget.skO(),path));
            boolean knob=deviceDisplaysEnabled()&&r!=null&&(knobFacePath(r.panel(),themeName,widget.SLz(),widget.skO(),path)
                ||compactKnobDisplayPath(r.panel(),themeName,widget.SLz(),widget.skO(),path)&&hasLargeKnob(widget,3));
            boolean compressor=deviceDisplaysEnabled()&&r!=null&&(compressorFacePath(r.panel(),themeName,widget.SLz(),widget.skO(),path)
                ||nestedDarkDisplayPath(r.panel(),themeName,widget.SLz(),widget.skO(),path));
            if(expanded)r=new Region(3,widget);
            if(r==null)return original;
            boolean modulator=extraBackingEnabled(68)&&modulatorFacePath(r.panel(),String.valueOf(theme.IFc()),widget.SLz(),widget.skO(),path);
            boolean device=deviceFacePath(r.panel(),widget.SLz(),widget.skO(),path);
            boolean mixer=r.panel()==5&&deviceDisplaysEnabled()&&GlassState.mixerEnabled()&&mixerDisplayScope(widget.SLz(),widget.skO(),path);
            boolean inspector=extraBackingEnabled(62)&&(inspectorBandPath(r.panel(),themeName,widget.SLz(),widget.skO(),path)
                ||inspectorAnalyzerPath(r.panel(),themeName,widget.SLz(),widget.skO(),path)||inspectorDeviceDisplayPath(r.panel(),themeName,widget.SLz(),widget.skO(),path));
            if(!device&&!mixer&&!inspector&&!expanded&&!modulator)return original;
            rkq model=((aNT)widget).GaO();
            boolean flat=model.FHv()==feZ.TUp&&!model.zeN()&&!model.Iz2();

            String name=String.valueOf(theme.IFc());
            WidgetInspector.observe(widget,theme,original,"custom device face lookup; flat="+flat+" kind="+model.FHv()+" gradient="+(model.zeN()||model.Iz2())+" native scope="+(nativeFaceScope.get()!=null)+" targeted="+(inspector||knob||compressor));
            boolean display=deviceDisplaysEnabled()&&(expanded||knob||compressor||customDisplayPath(r.panel(),name,widget.SLz(),widget.skO(),path)||(mixer&&graphDisplayTheme(name,path)));
            boolean slot=deviceSlotsEnabled()&&compactSlotPath(r.panel(),name,widget.SLz(),widget.skO(),path)&&model.FHv()==feZ.TUp;
            boolean permanent=modulator||inspector||(deviceFacesEnabled()&&permanentDeviceFacePath(r.panel(),name,widget.SLz(),widget.skO(),path))||display||slot;
            if((flat||slot||((inspector||expanded||knob||compressor)&&model.FHv()==feZ.TUp))&&(permanent||(device&&MaterialPreview.active()))&&(inspector?neutralLauncherColor(original):MaterialPreview.customDeviceEligible(name,original))&&(expanded?safeExpandedFaceBounds(widget,scope.graphics()):safeLauncherBounds(widget,scope.graphics()))){
                deviceFace.set(new DeviceFace(widget,scope.graphics(),name,original,true,permanent,display,slot,modulator,r.panel()));
                if(permanent){if(GlassState.detailedLog()&&GlassState.claimLog("device-face-candidate:"+widgetType(widget)+":"+name))GlassState.log((slot?"Compact module slot candidate: widget=":display?"Device display face candidate: widget=":"Device control face candidate: widget=")+widgetType(widget)+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));}
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("device-face-resolve-error"))GlassState.log("Device face lookup diagnostic failed: "+e);}}
        return original;
    }
    public static void compactDeviceGradient(rxJ g,dhk brush){
        if(Surfaces.flattenGradient(g))return;
        DeviceFace face=deviceFace.get();
        try{if(face!=null&&face.graphics()==g&&face.panel()==3&&face.permanent()&&deviceDisplaysEnabled()
            &&GlassState.deviceOpacity()<100&&directGradientDisplayPath(3,face.theme(),face.widget().SLz(),face.widget().skO(),compactPath(face.widget()))){
            Float pin=MaterialPreview.customDeviceRequestedAlpha(face.widget(),face.theme(),face.original());
            float alpha=deviceFaceAlpha(pin,true,GlassState.deviceOpacity());
            if(alpha<1){Ieo c=face.original();g.TUp(glassTone(new Ieo(c.jaQ(),c.EwU(),c.qKA(),alpha)));return;}
        }}catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("dev98-gradient-brush-error"))GlassState.log("Compact gradient brush fallback: "+e);}}
        g.v33(brush);
    }
    public static void paintDeviceFaceFill(rxJ g){
        if(Surfaces.fillFace(g))return;
        DeviceFace face=deviceFace.get();
        if(face==null||face.graphics()!=g||!face.flat()||(!MaterialPreview.active()&&!deviceFacesEnabled()&&!deviceDisplaysEnabled()&&!deviceSlotsEnabled()&&!extraBackingEnabled(62)&&!extraBackingEnabled(68))){g.FSQ();return;}
        boolean saved=false,filled=false;
        Ieo color=face.original();
        boolean permanent=face.permanent()&&(face.modulator()?extraBackingEnabled(68):face.panel()==2?extraBackingEnabled(62):face.slot()?deviceSlotsEnabled():face.display()?deviceDisplaysEnabled()&&(face.panel()!=5||GlassState.mixerEnabled()):deviceFacesEnabled());
        Float pin=face.panel()==3?MaterialPreview.customDeviceRequestedAlpha(face.widget(),face.theme(),color):null;
        double opacity=Math.min(100,GlassState.panelOpacity(face.panel())+(face.modulator()?12:0));
        if(permanent&&pin==null&&face.panel()==3&&face.modulator())
            opacity=hierarchyOpacity(opacity,GlassState.hierarchyStrength(),.40);
        float alpha=deviceFaceAlpha(pin,permanent,opacity);
        try{
            if(alpha<1f){
                Ieo applied=glassTone(new Ieo(color.jaQ(),color.EwU(),color.qKA(),alpha));
                // Use the exact validated stock path and leave foreground paint unchanged.
                g.AxB();saved=true;g.v33(KGE.valueOf("SOURCE"));
                String[] path=compactPath(face.widget());
                boolean targeted=face.panel()==2&&(inspectorAnalyzerPath(face.panel(),face.theme(),face.widget().SLz(),face.widget().skO(),path)||inspectorDeviceDisplayPath(face.panel(),face.theme(),face.widget().SLz(),face.widget().skO(),path))
                    ||face.panel()==3&&(compressorFacePath(3,face.theme(),face.widget().SLz(),face.widget().skO(),path)
                        ||knobFacePath(3,face.theme(),face.widget().SLz(),face.widget().skO(),path)
                        ||nestedDarkDisplayPath(3,face.theme(),face.widget().SLz(),face.widget().skO(),path));
                if(targeted)g.TUp(applied);else g.YLV(applied);
                g.FSQ();filled=true;
                if(targeted&&deviceScope.get()!=null&&deviceScope.get().widget()==face.widget())targetedFaceSubmitted.set(face.widget());
                WidgetInspector.applied(face.widget(),pin!=null?"custom device face preview PATH SOURCE":face.slot()?"compact module slot PATH SOURCE":face.display()?"device display face PATH SOURCE":"device control face PATH SOURCE",applied);
                if(pin!=null)MaterialPreview.submitted(face.widget(),3,MaterialPreview.DEVICE_FACE_ROLE,color,applied);
                else if(permanent){if(GlassState.detailedLog()&&GlassState.claimLog("device-face-source:"+widgetType(face.widget())+":"+face.theme()))GlassState.log((face.panel()==2?"Device Inspector band PATH SOURCE: widget=":face.slot()?"Compact module slot PATH SOURCE: widget=":face.display()?"Device display face PATH SOURCE: widget=":"Device control face PATH SOURCE: widget=")+widgetType(face.widget())+" theme="+face.theme()+" opacity="+applied.FHv()*100f);}
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("device-face-fill-error"))GlassState.log("Device face preview fallback: "+e);}}
        finally{if(saved)g.LHs();}
        if(!filled){
            g.FSQ();
            if(pin!=null&&pin>=1f)MaterialPreview.customDeviceSubmitted(face.widget(),face.theme(),color);
            WidgetInspector.applied(face.widget(),"stock custom device face fill",color);
        }
        // Already automatic surfaces aren't offered as new discovery targets.
        // An existing pin remains effective until reset (including comparison at 100%).
        if(permanent&&opacity<100d&&face.panel()!=2)
            MaterialPreview.observed(face.widget(),face.panel(),MaterialPreview.DEVICE_FACE_PERMANENT_ROLE,color,new Ieo(color.jaQ(),color.EwU(),color.qKA(),deviceFaceAlpha(null,true,opacity)));
        else if(face.panel()==3)MaterialPreview.observedCustomDevice(face.widget(),face.theme(),color);
    }
    private static void repairTargetedDeviceBacking(duh w,rxJ g){
        if(!darkTest()||!(w instanceof aNT target)||(!(w instanceof aOZ)&&!(w instanceof aNY)&&!(w instanceof aOH))
            ||(!extraBackingEnabled(62)&&!deviceDisplaysEnabled()))return;
        if(targetedFaceSubmitted.get()==w)return;
        try{
            Region r=region(w);if(r==null||r.panel()!=2&&r.panel()!=3)return;
            rkq model=target.GaO();
            if(model==null||model.FHv()!=feZ.TUp)return; // never replace a pure outline
            // Same actual background resolver as aNT.a_, not SCN's declared fallback.
            eeC theme=(eeC)aQq.v33(w.puN()).apply(model.XQF());
            if(theme==null)return;
            String name=String.valueOf(theme.IFc());String[] path=compactPath(w);
            boolean analyzer=extraBackingEnabled(62)&&(inspectorAnalyzerPath(r.panel(),name,w.SLz(),w.skO(),path)||inspectorDeviceDisplayPath(r.panel(),name,w.SLz(),w.skO(),path));
            boolean face=deviceDisplaysEnabled()&&(compressorFacePath(r.panel(),name,w.SLz(),w.skO(),path)
                ||knobFacePath(r.panel(),name,w.SLz(),w.skO(),path)
                ||nestedDarkDisplayPath(r.panel(),name,w.SLz(),w.skO(),path)
                ||compactKnobDisplayPath(r.panel(),name,w.SLz(),w.skO(),path)&&hasLargeKnob(w,4));
            if(!analyzer&&!face||GlassState.panelOpacity(r.panel())>=100)return;
            Ieo original=theme.v33(w);
            if(!neutralLauncherColor(original))return;
            Float pin=r.panel()==3?MaterialPreview.customDeviceRequestedAlpha(w,name,original):null;
            float alpha=deviceFaceAlpha(pin,true,GlassState.panelOpacity(r.panel()));
            if(alpha>=1)return;
            ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
            if(!safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO()))return;
            Ieo c=glassTone(new Ieo(original.jaQ(),original.EwU(),original.qKA(),alpha));
            // Stock aNT builds this same path. Retain the rounded geometry and
            // use SOURCE rather than stacking a second translucent OVER fill.
            double radius=Math.max(3,4*model.tGW())*g.YLV();
            g.AxB();try{
                g.NKN();g.TUp(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN());g.Iz2();
                if(face&&(model.zeN()||model.Iz2())&&nestedDarkDisplayPath(r.panel(),name,w.SLz(),w.skO(),path)){
                    fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),c,false);
                }else{
                    g.v33(KGE.valueOf("SOURCE"));g.TUp(c);g.NKN();
                    if(radius>0)g.YLV(0,0,w.SLz(),w.skO(),radius);else g.TUp(0,0,w.SLz(),w.skO());
                    g.FSQ();
                }
            }finally{g.LHs();}
            targetedFaceSubmitted.set(w);
            detailApplied(w,analyzer?"Spectrum Analyzer exact backing":"Compact device exact backing",c);
            if(face&&GlassState.opacityScan())OpacityScanner.focus(w,"Native targeted backing "+name+" alpha="+alpha);
            if(face){if(GlassState.detailedLog()&&GlassState.claimLog("dev98-device-backing:"+widgetType(w)+":"+name+":"+w.SLz()+"x"+w.skO()))GlassState.log("Dev97 native device backing: "+widgetType(w)+" "+name+" "+w.SLz()+"x"+w.skO()+" gradient="+(model.zeN()||model.Iz2())+" chain="+chain(w,r.root()));}
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("dev98-targeted-face-fallback"))GlassState.log("Targeted device backing fallback: "+e);}}
    }
    static boolean directGradientDisplayPath(int panel,String theme,long w,long h,String... p){
        return panel==3&&w>=40&&h>=40&&nestedDarkDisplayPath(panel,theme,w,h,p);
    }
    private static boolean paintDirectGradientDeviceBacking(duh w,rxJ g){
        if(!deviceDisplaysEnabled()||GlassState.deviceOpacity()>=100||!(w instanceof aNT target))return false;
        try{
            Region r=region(w);
            rkq model=target.GaO();
            if(model==null||model.FHv()!=feZ.TUp||!(model.zeN()||model.Iz2()))return false;
            eeC theme=(eeC)aQq.v33(w.puN()).apply(model.XQF());if(theme==null)return false;
            String name=String.valueOf(theme.IFc());
            String[] path=compactPath(w);
            boolean expanded=expandedBuiltInFacePath(name,w.SLz(),w.skO(),path);
            boolean compact=r!=null&&r.panel()==3&&(w instanceof aOZ||w instanceof aOH||w instanceof aNY)
                &&directGradientDisplayPath(3,name,w.SLz(),w.skO(),path);
            if(!expanded&&!compact||!(expanded?safeExpandedFaceBounds(w,g):safeLauncherBounds(w,g)))return false;
            Ieo original=theme.v33(w);if(!neutralLauncherColor(original))return false;
            Float pin=MaterialPreview.customDeviceRequestedAlpha(w,name,original);
            float alpha=deviceFaceAlpha(pin,true,GlassState.deviceOpacity());if(alpha>=1)return false;
            Ieo color=glassTone(new Ieo(original.jaQ(),original.EwU(),original.qKA(),alpha));
            // aNT's full-face gradient branch ONLY paints the background.
            // Avoid constructing or submitting the stock gradient at all.
            g.AxB();try{
                g.v33(KGE.valueOf("SOURCE"));g.TUp(color);g.NKN();
                double radius=Math.max(3,4*model.tGW())*g.YLV();
                g.YLV(0,0,w.SLz(),w.skO(),Math.min(radius,Math.min(w.SLz(),w.skO())/2.0));
                g.FSQ();
            }finally{g.LHs();}
            targetedFaceSubmitted.set(w);
            if(GlassState.opacityScan()){
                WidgetInspector.observe(w,theme,original,"Dev98 native gradient bypass, full-face paint");
                OpacityScanner.focus(w,"Direct gradient backing "+name+" alpha="+alpha);
            }
            detailApplied(w,"Direct gradient device backing",color);
            if(pin!=null)MaterialPreview.submitted(w,3,MaterialPreview.DEVICE_FACE_ROLE,original,color);
            {if(GlassState.detailedLog()&&GlassState.claimLog("dev98-direct-face:"+name+":"+w.SLz()+"x"+w.skO()))GlassState.log("Dev98 direct gradient backing: "+widgetType(w)+" "+name+" "+w.SLz()+"x"+w.skO()+" clip="+g.ns_()+" chain="+chain(w,r==null?null:r.root()));}
            return true;
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("dev98-direct-face-error"))GlassState.log("Direct gradient backing stock fallback: "+e);}return false;}
    }
    // dMD renders a cached transparent texture OR an existing vector branch
    // when FHv returns null. Only large compact builder knobs use the latter.
    static boolean vectorDeviceKnobPath(int panel,long w,long h,String... p){
        return panel==3&&w>=48&&w<=160&&h>=48&&h<=160&&startsPath(p,"dMD","aor","aOZ")
            &&deviceFacePath(panel,w,h,p)&&orderedPath(p,"dVS","dng",DEV+"cHc","aPV")&&!containsPath(p,"auw");
    }
    static boolean minimalDeviceKnobPath(int panel,long w,long h,String... path){
        return panel==3&&w>=16&&w<=160&&h>=16&&h<=160&&startsPath(path,"dMD")
            &&(startsPath(path,"dMD","aor")||startsPath(path,"dMD","apG"))
            &&orderedPath(path,DEV+"Ozp","aYi")&&!containsPath(path,DEV+"hPR")&&!containsPath(path,"auw")
            &&(orderedPath(path,"dVS","dng",DEV+"cHc","aPV")||containsPath(path,DEV+"HDN")
                ||orderedPath(path,DEV+"aec",DEV+"uRC")||containsPath(path,DEV+"S1I"));
    }
    static boolean nativeDeviceGradientPath(int panel,long w,long h,String... p){
        return w>=24&&w<=600&&h>=24&&h<=350&&startsPath(p,"dpz","aOZ")
            &&deviceFacePath(panel,w,h,p)&&orderedPath(p,"dVS","dng",DEV+"cHc","aPV")
            &&!containsPath(p,"auw")&&!containsPath(p,DEV+"aec");
    }
    static boolean neutralGradientStop(int r,int g,int b,float a){
        int hi=Math.max(r,Math.max(g,b)),lo=Math.min(r,Math.min(g,b));
        return Float.isFinite(a)&&a>=0&&a<=1&&(a<=.02f||hi<=115&&(hi-lo<=12||coolBacking(r,g,b)));
    }
    static float nativeGradientAlpha(float original,double opacity){
        return Math.max(0,Math.min(original,(float)(opacity/100)));
    }
    // Resolve only the two confirmed fields lazily, after verifying the widget
    // name and exact device ancestry. No dpz/dpA bytecode links at class load.
    private static java.util.Optional<java.lang.reflect.Field> gradientField(Class<?> type,String field){
        try{
            java.lang.reflect.Field f=type.getDeclaredField(field);
            return f.trySetAccessible()?java.util.Optional.of(f):java.util.Optional.empty();
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){return java.util.Optional.empty();}
    }
    private static final ClassValue<java.util.Optional<java.lang.reflect.Field>> nativeGradientStops=
        new ClassValue<>(){protected java.util.Optional<java.lang.reflect.Field> computeValue(Class<?> c){return gradientField(c,"qKA");}};
    private static final ClassValue<java.util.Optional<java.lang.reflect.Field>> nativeGradientStopColor=
        new ClassValue<>(){protected java.util.Optional<java.lang.reflect.Field> computeValue(Class<?> c){return gradientField(c,"TUp");}};
    private static boolean paintNativeDeviceGradient(duh w,rxJ g){
        if(!deviceDisplaysEnabled()||GlassState.deviceOpacity()>=100)return false;
        try{
            if(!"dpz".equals(widgetType(w)))return false;
            Region r=region(w);
            if(r==null||!nativeDeviceGradientPath(r.panel(),w.SLz(),w.skO(),compactPath(w))||!safeLauncherBounds(w,g))return false;
            java.lang.reflect.Field list=nativeGradientStops.get(w.getClass()).orElse(null);
            if(list==null||!(list.get(w) instanceof java.util.List<?> stops)||stops.isEmpty()||stops.size()>64){
                if(GlassState.opacityScan())OpacityScanner.focus(w,"Native gradient protected (unavailable stops)");
                return false;
            }
            float red=0,green=0,blue=0,weight=0,maximum=0;
            for(Object item:stops){
                if(item==null||!"dpA".equals(item.getClass().getName()))return false;
                java.lang.reflect.Field color=nativeGradientStopColor.get(item.getClass()).orElse(null);
                if(color==null||!(color.get(item) instanceof Ieo c))return false;
                if(!neutralGradientStop(c.YEn(),c.d3J(),c.mQv(),c.FHv())){
                    if(GlassState.opacityScan())OpacityScanner.focus(w,"Native gradient protected (non-neutral stop)");
                    return false;
                }
                float alpha=c.FHv();red+=c.jaQ()*alpha;green+=c.EwU()*alpha;blue+=c.qKA()*alpha;weight+=alpha;maximum=Math.max(maximum,alpha);
            }
            if(weight<=0||maximum<=0)return false;
            float alpha=nativeGradientAlpha(maximum,GlassState.deviceOpacity());
            if(alpha>=maximum)return false;
            Ieo original=new Ieo(red/weight,green/weight,blue/weight,maximum);
            Ieo face=new Ieo(original.jaQ(),original.EwU(),original.qKA(),alpha);
            ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
            if(!safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO()))return false;
            g.AxB();try{fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),face,false);}finally{g.LHs();}
            if(GlassState.opacityScan()){
                WidgetInspector.observe(w,null,original,"dpz native neutral gradient (explicit stops)");
                OpacityScanner.focus(w,"Native neutral gradient SOURCE "+stops.size()+" stops alpha="+alpha);
            }
            detailApplied(w,"Native device gradient",face);
            return true;
        }catch(ReflectiveOperationException|RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("dev100-native-gradient"))GlassState.log("Native gradient fallback: "+e);}return false;}
    }
    private static boolean notificationGlass(){return darkTest()&&GlassState.dialogGlass()&&GlassState.controlPolish();}
    static float notificationOpacity(double opacity){return (float)Math.max(.97,Math.min(1,opacity/100));}
    private static boolean notificationBacking(duh w){
        if(!notificationGlass()||w.getClass()!=dmM.class||w.SLz()<60||w.SLz()>1600||w.skO()<20||w.skO()>1000)return false;
        eeC theme=w.SCN();
        return theme!=null&&"Notification Background".equals(String.valueOf(theme.IFc()));
    }
    private static boolean paintNotificationBacking(duh w,rxJ g){
        try{
            if(!notificationBacking(w)||!safeLauncherBounds(w,g))return false;
            double width=w.SLz(),height=w.skO(),radius=cardRadius(width,height,g.YLV());
            Ieo stock=w.SCN().v33(w);
            if(stock==null)return false;
            Ieo face=new Ieo(stock.jaQ(),stock.EwU(),stock.qKA(),Math.min(stock.FHv(),notificationOpacity(GlassState.dialogOpacity())));
            g.AxB();try{
                g.v33(KGE.valueOf("SOURCE"));g.YLV(face);g.NKN();g.v33(0,0,width,height,radius,java.util.EnumSet.allOf(bgM.class));g.FSQ();
                g.v33(KGE.valueOf("OVER"));
                if(GlassState.liquid())LiquidEdge.card(g,0,0,width,height,radius,java.util.EnumSet.allOf(bgM.class));
                else{g.YLV(new Ieo(.90f,.90f,.90f,.22f));g.v33(.5,.5,width-1,height-1,Math.max(0,radius-.5),java.util.EnumSet.allOf(bgM.class),1);}
            }finally{g.LHs();}
            detailApplied(w,"Rounded notification glass",face);return true;
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("beta7-notification-paint","Notification backing fallback: "+e);return false;}
    }
    static boolean expandedRootPath(long w,long h,String... p){
        return w>=300&&h>=150&&w<=8192&&h<=8192
            &&startsPath(p,"aPx","dVD","drg","dVG","aYf","aCK","dVG","aCE","bml.panels.MainPart")
            &&!containsPath(p,"aYi")&&!containsPath(p,DEV+"hPR");
    }
    private static void paintExpandedRootBacking(duh widget,rxJ g){
        if(widget.getClass()!=aPx.class||!deviceDisplaysEnabled()||GlassState.deviceOpacity()>=100)return;
        try{
            if(!expandedRootPath(widget.SLz(),widget.skO(),compactPath(widget))||!safeExpandedFaceBounds(widget,g))return;
            ERB clip=g.ns_().jaQ(0,0,widget.SLz(),widget.skO());
            Ieo original=widget.puN().CDr().v33(widget);
            if(original==null||!neutralLauncherColor(original))return;
            Ieo tint=deviceControlSurround(widget,original);
            // aPx constructs the native expanded aPV/S1I and dpv siblings. Its
            // stock backing is transparent: explicitly replace the inherited
            // parent backing before those graph children paint.
            g.AxB();try{
                g.v33(KGE.valueOf("SOURCE"));g.YLV(tint);g.NKN();g.v33(clip);g.FSQ();
            }finally{g.LHs();g.NKN();}
            detailApplied(widget,"Expanded native root canvas",tint);
            if(GlassState.opacityScan())OpacityScanner.focus(widget,"Expanded root canvas SOURCE "+tint.FHv()+" clip="+clip);
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("dev15-expanded-root","Expanded root fallback: "+e);}
    }
    // Restrict SOURCE clearing to the native browser audition preview, not
    // the editor's shared timeline widgets or the device Sampler canvas.
    static boolean browserPreviewPath(long w,long h,String... p){
        if(w<24||w>8192||h<6||h>256||!orderedPath(p,"aWI","cDb","cCU","cFv")||containsPath(p,"aYi")||containsPath(p,DEV+"hPR"))return false;
        return startsPath(p,"aWR")||startsPath(p,"aWL")
            ||startsPath(p,"bcb",TL+"QmE","aWR")||startsPath(p,"bcF",TL+"QmE","aWR")
            ||startsPath(p,TL+"QmE","aWR")||startsPath(p,"dsT","aWL");
    }
    static boolean browserPreviewStockPath(String theme,long w,long h,String... p){
        return "Grey 0".equals(theme)&&w>=24&&w<=8192&&h>=6&&h<=256
            &&(startsPath(p,"bcb",TL+"QmE","aWR")||startsPath(p,"bcF",TL+"QmE","aWR"))
            &&orderedPath(p,"aWR","aWI","cDb","cFv")&&!containsPath(p,"aYi")&&!containsPath(p,DEV+"hPR");
    }
    static float previewContrastAlpha(float base){return base+(1-base)*.22f;}
    static boolean auditionGridPath(String... p){
        return (startsPath(p,"bcb",TL+"QmE","aWR")||startsPath(p,"bcF",TL+"QmE","aWR"))
            &&orderedPath(p,"aWR","aWI","cDb","cFv")&&!containsPath(p,"aYi");
    }
    static float auditionGridAlpha(float alpha){return Math.max(0,Math.min(.38f,alpha*.62f));}
    public static Ieo auditionGridColor(Ieo stock,bpA painter){
        if(stock==null||painter==null||!darkTest()||!GlassState.browserEnabled()||GlassState.opacity()>=100)return stock;
        try{
            duh w=painter.TUp();
            if(w!=null&&auditionGridPath(compactPath(w))&&neutralChainCounter(stock.YEn(),stock.d3J(),stock.mQv(),stock.FHv())){
                Ieo light=new Ieo(.93f,.93f,.93f,auditionGridAlpha(stock.FHv()));
                if(GlassState.opacityScan())OpacityScanner.focus(w,"Dev19 audition beat grid");
                return light;
            }
        }catch(RuntimeException|AssertionError|LinkageError ignored){}
        return stock;
    }
    static boolean browserSelectionPath(String... p){
        return containsPath(p,"cFv")&&!containsPath(p,"aYi")&&!containsPath(p,DEV+"hPR");
    }
    static boolean browserSelectionWidget(duh widget){return widget!=null&&browserSelectionPath(compactPath(widget));}
    private static void paintBrowserPreviewBacking(duh w,rxJ g){
        if(!darkTest()||!GlassState.browserEnabled()||GlassState.opacity()>=100)return;
        String t=widgetType(w);
        if(!t.equals("aWL")&&!t.equals("dsT"))return;
        try{
            if(!browserPreviewPath(w.SLz(),w.skO(),compactPath(w))||!safeExpandedFaceBounds(w,g))return;
            Ieo stock=w.puN().UMc().v33(w);
            if(!neutralLauncherColor(stock))return;
            float a=previewContrastAlpha((float)(GlassState.opacity()/100d));
            Ieo tint=GlassState.effectiveTint()==2?new Ieo((float)(GlassState.effectiveRed()/255),(float)(GlassState.effectiveGreen()/255),(float)(GlassState.effectiveBlue()/255),a):
                GlassState.effectiveTint()==0?new Ieo(stock.jaQ(),stock.EwU(),stock.qKA(),a):new Ieo(.08f,.08f,.09f,a);
            ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
            g.AxB();try{
                g.v33(KGE.valueOf("SOURCE"));g.YLV(tint);g.NKN();g.v33(clip);g.FSQ();
            }finally{g.LHs();g.NKN();}
            detailApplied(w,"Browser audition canvas",tint);
            if(GlassState.opacityScan())OpacityScanner.focus(w,"Browser audition canvas SOURCE "+tint.FHv()+" clip="+clip);
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("dev17-audition","Browser audition backing fallback: "+failure);}
    }
    private static void traceExpandedForeground(duh w,rxJ g){
        if(!GlassState.opacityScan())return;
        String t=widgetType(w);
        if(!t.equals("aRG")&&!t.equals("aRZ")&&!t.equals("aSZ")&&!t.equals("aSj")&&!t.equals("aSm")&&!t.equals("aTp")&&!t.equals("dpv"))return;
        try{
            String[] path=compactPath(w);
            if(w.SLz()>=300&&w.skO()>=150&&containsPath(path,"aPx")&&!containsPath(path,"aYi"))
                OpacityScanner.focus(w,"Expanded graph custom foreground "+t+" clip="+g.ns_()+" backend="+g.getClass().getName());
        }catch(RuntimeException|AssertionError|LinkageError ignored){}
    }
    static int floatingShellPath(long w,long h,String... p){
        if(w<80||h<36||w>1800||h>1400)return 0;
        int offset=startsPath(p,"drg")?0:startsPath(p,"dmM","drg")?1:-1;
        if(offset<0)return 0;
        if(startsPathAt(p,offset,"drg","dmM","dWI","drz","dpv"))return 1;
        if(startsPathAt(p,offset,"drg","dmM","dWI","drH","dpv"))return 2;
        return 0;
    }
    static final float BLURRED_MENU=.66f;
    private static duh windowOf(duh w){duh q=w;for(int i=0;i<64&&q.xxo()!=null;i++)q=q.xxo();return q;}
    /** Whether a menu fills a window that was opened just for it. */
    private static boolean ownWindow(duh w){duh q=windowOf(w);return Math.abs(q.SLz()-w.SLz())<=2&&Math.abs(q.skO()-w.skO())<=2;}
    static float floatingShellAlpha(double opacity,boolean modal){
        return (float)Math.min(1,Math.max(modal?.89:.84,opacity/100));
    }
    static boolean floatingShellTheme(String name){
        return detailColor(name)||"Grey 6".equals(name)||"Menu background".equals(name);
    }
    static boolean toolbarMenuAnchorPath(String... p){
        return orderedPath(p,"aBT","aZT","aBI","aCe")||transportPath(p);
    }
    static boolean menuSwatchPath(String... p){
        return containsPath(p,"cGd")&&anchoredMenuPath(p);
    }
    static boolean anchoredMenuPath(String... p){
        return orderedPath(p,"dmP","dXc","drP")&&!containsPath(p,"cEr")&&!containsPath(p,"aAY");
    }
    private static boolean toolbarMenu(duh w){
        if(!(w instanceof dKd menu))return false;
        duh anchor=menu.jaQ();
        return anchoredMenuPath(compactPath(w))||anchor!=null&&toolbarMenuAnchorPath(compactPath(anchor));
    }
    private static boolean containsToolbarMenu(duh w,int depth){
        if(w==null||depth<0)return false;
        if(toolbarMenu(w))return true;
        for(int i=0;i<Math.min(16,w.dez());i++)if(containsToolbarMenu(w.n_(i),depth-1))return true;
        return false;
    }
    private static boolean toolbarMenuShell(duh w){
        if(w==null||w.SLz()<80||w.skO()<36||w.SLz()>1800||w.skO()>1400)return false;
        if(toolbarMenu(w))return true;
        if(w instanceof drg)return containsToolbarMenu(w,5);
        if(w.getClass()==dmM.class&&w.xxo() instanceof drg root&&root.dez()==1
            &&root.SLz()==w.SLz()&&root.skO()==w.skO())return containsToolbarMenu(w,5);
        return false;
    }
    private static boolean toolbarMenuSkin(duh w,rxJ g){
        if(!darkTest()||!GlassState.dialogGlass()||!GlassState.controlPolish()||GlassState.dialogOpacity()>=100
            ||!toolbarMenuShell(w)||!safeExpandedFaceBounds(w,g)||containsPopupBrowser(w,7))return false;
        eeC theme=w.SCN();if(theme==null)theme=w.HIc();
        return theme!=null&&floatingShellTheme(String.valueOf(theme.IFc()))&&shellColor(theme.v33(w));
    }
    private static boolean paintFloatingShellBacking(duh w,rxJ g){
        if(w.getClass()!=drg.class&&w.getClass()!=dmM.class&&!(w instanceof dKd))return false;
        if(w.SLz()<80||w.skO()<36||w.SLz()>1800||w.skO()>1400)return false;
        try{
            String[] path=compactPath(w);
            boolean toolbar=toolbarMenuShell(w);
            int kind=toolbar?1:floatingShellPath(w.SLz(),w.skO(),path);
            if(kind==0)return false;
            duh root=w.getClass()==drg.class||w instanceof dKd?w:w.xxo();
            // The drw constructor inserts exactly one same-size, zero-inset
            // Popup insert (inner) wrapper. Do not skin nested control panels.
            if(root!=w&&(root==null||root.dez()!=1||root.SLz()!=w.SLz()||root.skO()!=w.skO()))return false;
            if(containsPopupBrowser(root,7))return false;
            eeC theme=w.SCN();if(theme==null)theme=w.HIc();
            String name=theme==null?"-":String.valueOf(theme.IFc());
            if(GlassState.opacityScan())OpacityScanner.focus(w,"Floating "+(kind==1?"menu":"modal")+" shell theme="+name);
            if(!darkTest()||!GlassState.dialogGlass()||!GlassState.controlPolish()||GlassState.dialogOpacity()>=100
                ||theme==null||!floatingShellTheme(name)||!safeExpandedFaceBounds(w,g))return false;
            Ieo stock=theme.v33(w);
            if(!shellColor(stock)){
                if(GlassState.detailedLog()&&GlassState.claimLog("rc8-shell-skip:"+name))GlassState.log("Floating shell kept stock: "+name+" rgb="+(stock==null?"-":stock.YEn()+","+stock.d3J()+","+stock.mQv()));
                return false;
            }
            if(GlassState.opacityScan())OpacityScanner.observe(w,theme,stock,"native floating shell");
            boolean blurred=kind==1&&ownWindow(w)&&LiquidGlassNativeProbe.blurredMenu(windowOf(w));
            Ieo face=shellTint(new Ieo(stock.jaQ(),stock.EwU(),stock.qKA(),blurred?BLURRED_MENU:floatingShellAlpha(GlassState.dialogOpacity(),kind==2)));
            double width=w.SLz(),height=w.skO(),radius=blurred?Math.min(8*Math.max(1,g.YLV()),Math.min(width,height)/2):cardRadius(width,height,g.YLV()); // Windows rounds its blur by 8
            g.AxB();try{
                // Round the native shell only. The dimming overlay and shadow
                // belong to the outer host and are left unchanged.
                g.v33(KGE.valueOf("SOURCE"));g.YLV(face);g.NKN();g.v33(0,0,width,height,radius,java.util.EnumSet.allOf(bgM.class));g.FSQ();
                g.v33(KGE.valueOf("OVER"));
                if(GlassState.liquid())LiquidEdge.card(g,0,0,width,height,radius,java.util.EnumSet.allOf(bgM.class));
                else{g.YLV(new Ieo(.84f,.86f,.89f,.24f));g.v33(.5,.5,width-1,height-1,Math.max(0,radius-.5),java.util.EnumSet.allOf(bgM.class),1);}
            }finally{g.LHs();g.NKN();}
            detailApplied(w,kind==1?"Rounded anchored menu shell":"Rounded modal shell",face);
            if(GlassState.detailedLog()&&GlassState.claimLog("dev18-floating:"+kind+":"+widgetType(w)))GlassState.log("Floating shell painted: "+name+" "+width+"x"+height+" "+chain(w,null));
            return true;
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("dev18-floating-shell","Floating shell fallback: "+failure);return false;}
    }
    /** Every color of the interface is packed here on its way to the renderer. */
    /**
     * Bitwig can set a color exactly or let the renderer adjust it. Everything see-through here is set exactly. More than
     * 2000 pixels into a scrolled area Bitwig draws through a helper that turns "exact" into "adjusted", so the same glass
     * came out darker there; zooming and panning across that point left stripes in the arranger.
     */
    public static void exactColor(rxJ g,Ieo color){if(darkTest())g.TUp(color);else g.YLV(color);}
    public static int lookColor(Ieo color){
        if(printing!=null&&printing==Thread.currentThread()&&!color.cPL())color=litColor(color);
        return GlassState.look(color.AxB());
    }
    private static final Set<duh> lookRoots=Collections.newSetFromMap(new WeakHashMap<>());
    static{GlassState.onLookChanged(GlassProbe::repaintAll);}
    private static void rememberRoot(duh root){synchronized(lookRoots){lookRoots.add(root);}}
    private static void repaintAll(){
        java.util.List<duh> roots;synchronized(lookRoots){roots=new java.util.ArrayList<>(lookRoots);}
        for(duh root:roots)try{if(root.xxo()==null&&root.SLz()>0&&root.skO()>0)root.TUp(0L,0L,root.SLz(),root.skO());}
        catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("rc12-repaint","Look repaint fallback: "+failure);}
    }
    public static void paintWidgetBacking(duh widget,rxJ g){
        if(widget.xxo()==null){rememberRoot(widget);LiquidPanels.window(widget);}
        PathMemo memo=pathMemo.get(),prior=memo.save();
        memo.start(widget);
        try{paintWidgetBackingNow(widget,g);}finally{memo.keep();memo.restore(prior);}
    }
    private static void paintWidgetBackingNow(duh widget,rxJ g){
        if(paintNotificationBacking(widget,g)||paintSettingsSliderRail(widget,g)||paintFloatingShellBacking(widget,g)||paintCompactRoutingOrIndex(widget,g))return;
        targetedFaceSubmitted.remove();
        traceLauncherFillerEntry(widget);
        traceInspectorPaint(widget,g);
        if(!paintEmptyMixerSlot(widget,g)){
            ScenePaint previous=scenePaint.get();
            ScenePaint next=prepareScenePaint(widget,g);
            if(next!=previous)scenePaint.set(next);
            DeviceScope priorScope=deviceScope.get();DeviceFace priorFace=deviceFace.get();
            if((MaterialPreview.active()||deviceFacesEnabled()||deviceDisplaysEnabled()||deviceSlotsEnabled()||extraBackingEnabled(62)||extraBackingEnabled(68))&&widget instanceof aNT)deviceScope.set(new DeviceScope(widget,g));else deviceScope.remove();
            deviceFace.remove();
            boolean scanning=GlassState.opacityScan();
            ScanLookup previousScan=scanning?scanLookup.get():null;
            if(scanning)scanLookup.remove();
            try{if(!paintDirectGradientDeviceBacking(widget,g))widget.a_(g);}finally{
                if(scanning){
                    if(previousScan==null)scanLookup.remove();else scanLookup.set(previousScan);
                }
                if(next!=previous)scenePaint.set(previous);
                if(priorScope!=null)deviceScope.set(priorScope);else deviceScope.remove();
                if(priorFace!=null)deviceFace.set(priorFace);else deviceFace.remove();
            }
        }
        try{repairTargetedDeviceBacking(widget,g);}finally{targetedFaceSubmitted.remove();}
        paintExpandedRootBacking(widget,g);
        paintBrowserPreviewBacking(widget,g);
        paintPopupListBacking(widget,g);
        paintDetailBacking(widget,g);
        paintInspectorSectionBacking(widget,g);
        paintPanelDividers(widget,g);
        paintHorizontalVolumeBacking(widget,g);
        paintToolbarUtilityBacking(widget,g);
        paintToolbarGroups(widget,g);
        paintPluginNote(widget,g);
        paintSelectedDeviceAccent(widget,g);
        paintSettingsFieldBacking(widget,g);
        if(!(widget instanceof aqj))return;
        if(!(GlassState.mixerEnabled() && GlassState.mixerFaders()) && !(GlassState.inspectorEnabled() && GlassState.inspectorFaders()))return;
        boolean saved=false;
        try{
            Region r=region(widget);
            if(r==null || !mixerAncestor(widget,r,"bDF"))return;
            boolean inspector=r.panel()==2;
            if(inspector){
                if(!GlassState.inspectorEnabled() || !GlassState.inspectorFaders() || GlassState.debugPanel()==2)return;
            }else if(r.panel()!=5 || !GlassState.mixerEnabled() || !GlassState.mixerFaders())return;
            String panel=inspector?"Inspector":"Mixer";
            long width=widget.SLz(),height=widget.skO();
            {if(GlassState.detailedLog()&&GlassState.claimLog(panel+":fader-entry:"+widgetType(widget.xxo())))GlassState.log(panel+" fader control reached: size="+width+"x"+height+" chain="+chain(widget,r.root()));}
            if(width<12 || height<24 || width>2048 || height>8192)return;
            ERB clip=g.ns_().jaQ(0,0,width,height);
            double x=clip.cSc(),y=clip.cPL(),w=clip.FSQ(),h=clip.zeN();
            if(!safeArrangerRect(x,y,w,h))return;
            Ieo original=widget.jk_().tv().CDr().v33(widget);
            if(original==null)return;
            g.AxB();saved=true;
            fillGlassPath(g,x,y,w,h,inspector?inspectorTint(original):mixerTint(original),false);
            {if(GlassState.detailedLog()&&GlassState.claimLog(panel+":fader-backing:"+widgetType(widget.xxo())))GlassState.log(panel+" fader control PATH SOURCE: rect="+x+","+y+","+w+","+h+" opacity="+(GlassState.get()==8?25:GlassState.panelOpacity(r.panel()))+" backend="+g.getClass().getName());}
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("fader-backing-error"))GlassState.log("Fader control backing failed: "+e);}}
        finally{if(saved)g.LHs();}
    }
    // aEz's first stock background lookup precedes construction of the path.
    // Never intercept FSQ or change an already constructed meter path.
    // Compact meter scope is based on the stock btx and aBT constructors.
    // No changes to signal/peak drawing, input handling, or meter models.
    private static boolean containsPath(String[] path,String name){
        for(String element:path)if(name.equals(element))return true;
        return false;
    }
    private static boolean headerPath(String[] path){
        return containsPath(path,"btx") && containsPath(path,"aXY");
    }
    private static boolean transportPath(String[] path){
        for(int i=0;i<path.length;i++){
            if("aBT".equals(path[i]))return startsPathAt(path,i,
                "aBT","dVS","dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe");
        }
        return false;
    }
    private static final class PathMemo{duh widget;String[] path;Region region;boolean placed;
        PathMemo save(){if(widget==null)return null;PathMemo m=new PathMemo();m.restore(this);return m;}
        void start(duh w){widget=w;path=null;region=null;placed=false;}
        void restore(PathMemo m){if(m==null)start(null);else{widget=m.widget;path=m.path;region=m.region;placed=m.placed;}}
        // Bitwig draws the background and right after it the foreground of the same element.
        private duh lastWidget;private String[] lastPath;private Region lastRegion;private boolean lastPlaced;
        void keep(){lastWidget=widget;lastPath=path;lastRegion=region;lastPlaced=placed;}
        void resume(duh w){start(w);if(lastWidget==w){path=lastPath;region=lastRegion;placed=lastPlaced;}lastWidget=null;lastPath=null;lastRegion=null;}
    }
    private static final ThreadLocal<PathMemo> pathMemo=ThreadLocal.withInitial(PathMemo::new);
    // Valid only inside the two paint entry points, where a widget's parents cannot change.
    static String[] compactPath(duh widget){
        PathMemo memo=pathMemo.get();
        if(widget==null||memo.widget!=widget)return walkPath(widget);
        if(memo.path==null)memo.path=walkPath(widget);
        return memo.path;
    }
    private static String[] walkPath(duh widget){
        String[] path=new String[16];int n=0;
        for(duh q=widget;q!=null&&n<64;q=q.xxo()){
            if(n==path.length)path=java.util.Arrays.copyOf(path,n*2);
            path[n++]=widgetType(q);
        }
        return n==path.length?path:java.util.Arrays.copyOf(path,n);
    }
    static int compactMeterRole(int panel,String style,long width,long height,String... path){
        if(!startsPath(path,"aEz")||width<1||height<2||width>128||height>2048)return 0;
        boolean ave=containsPath(path,"ave");
        boolean normal="aEE".equals(style)||"aEF".equals(style);
        if(panel==4 && width<=64 && ave && normal && headerPath(path))return 2;
        if(panel!=7 || height>96 || !transportPath(path))return 0;
        return (ave&&normal)||"aBX".equals(style)||"aBY".equals(style)||"aBZ".equals(style)||"aCb".equals(style)?3:0;
    }
    static boolean compactBackingPath(int panel,String theme,long width,long height,boolean directMeter,String... path){
        if(!startsPath(path,"dmM")||width<1||height<2||width>128||height>2048)return false;
        if(!"Display Background".equals(theme)&&!greyTheme(theme,3))return false;
        if(GlassState.beta3Details()&&arrangerMeterShellPath(panel,theme,width,height,path))return true;
        if(!directMeter&&!containsPath(path,"ave"))return false;
        return panel==4&&width<=64&&headerPath(path) || panel==7&&height<=96&&transportPath(path);
    }
    private static boolean compactMeterBacking(duh w,int panel,String theme){
        if(w.getClass()!=dmM.class||w.SLz()>128||w.skO()>2048||(!theme.equals("Display Background")&&!greyTheme(theme,3)))return false;
        boolean direct=false;
        for(int i=0;i<w.dez();i++)if(w.n_(i)!=null&&w.n_(i).getClass()==ave.class){direct=true;break;}
        return compactBackingPath(panel,theme,w.SLz(),w.skO(),direct,compactPath(w));
    }
    static boolean horizontalVolumePath(long width,long height,boolean volumeModel,String... path){
        return volumeModel && width>=24 && width<=512 && height>=8 && height<=48
            && startsPath(path,"dMn","aoD") && headerPath(path);
    }
    private static boolean trackVolumeBacking(duh w,String theme){
        if(!GlassState.trackVolume()||w.getClass()!=dmM.class||!theme.equals("Grey 2"))return false;
        if(w.SLz()<24||w.SLz()>514||w.skO()<8||w.skO()>50)return false;
        if(!headerPath(compactPath(w)))return false;
        for(int i=0;i<w.dez();i++){
            if(w.n_(i) instanceof aoD slider && slider.getClass()==aoD.class && slider.yWt() instanceof VUL)return true;
        }
        return false;
    }
    static boolean horizontalPanPath(long width,long height,boolean panModel,String... path){
        // Same painter and geometry as volume; the caller checks the distinct pan model.
        return horizontalVolumePath(width,height,panModel,path);
    }
    private static boolean trackPanBacking(duh w,String theme){
        if(!GlassState.trackPan()||w.getClass()!=dmM.class||!"Grey 3".equals(theme))return false;
        if(w.SLz()<24||w.SLz()>514||w.skO()<8||w.skO()>50||!headerPath(compactPath(w)))return false;
        for(int i=0;i<w.dez();i++){
            if(w.n_(i) instanceof aoD slider && slider.getClass()==aoD.class && slider.yWt() instanceof Yep && slider.Iz2().v33())return true;
        }
        return false;
    }
    private static void paintHorizontalVolumeBacking(duh w,rxJ g){
        if(!GlassState.arrangerEnabled()||(!GlassState.trackVolume()&&!GlassState.trackPan())||GlassState.debugPanel()!=0||w.getClass()!=dMn.class)return;
        boolean saved=false;
        String control="volume";
        try{
            if(!(w.xxo() instanceof aoD slider)||slider.getClass()!=aoD.class||slider.aYK()!=w||!slider.Iz2().v33())return;
            Region r=region(w);
            if(r==null||r.panel()!=4)return;
            boolean volume=slider.yWt() instanceof VUL;
            boolean pan=!volume&&slider.yWt() instanceof Yep;
            if(pan)control="pan";
            if(!(volume&&GlassState.trackVolume()&&horizontalVolumePath(w.SLz(),w.skO(),true,compactPath(w))
                ||pan&&GlassState.trackPan()&&horizontalPanPath(w.SLz(),w.skO(),true,compactPath(w))))return;
            ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
            if(!safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO()))return;
            Ieo color=launcherTint(new Ieo(0.055f,0.055f,0.06f,1f),true);
            if(GlassState.controlPolish()&&horizontalPill(w))
                color=new Ieo(.065f,.067f,.075f,(float)Math.min(1,GlassState.arrangerOpacity()/100+.12));
            g.AxB();saved=true;
            if(horizontalPill(w)){
                Ieo outside=volume?arrangerVolumeSurround(w):null;
                if(outside==null)outside=launcherTint(new Ieo(38/255f,38/255f,38/255f,1),true);
                fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),outside,false);
                g.TUp(glassTone(color));g.NKN();
                g.v33(0,0,w.SLz(),w.skO(),volume&&arrangerVolumePill(w)?arrangerVolumeRadius(w.SLz(),w.skO()):pillRadius(w.SLz(),w.skO(),0,GlassState.controlRoundness(),false),java.util.EnumSet.allOf(bgM.class));
                g.FSQ();
            }else fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),color,false);
            if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.applied(w,"track "+control+" backing PATH SOURCE",color);
            {if(GlassState.detailedLog()&&GlassState.claimLog("track-"+control+"-fill"))GlassState.log("Track header "+control+" slider PATH SOURCE: widget=dMn size="+w.SLz()+"x"+w.skO()+" opacity="+color.FHv()*100f+" chain="+chain(w,r.root()));}
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("track-"+control+"-error"))GlassState.log("Track header "+control+" backing failed: "+e);}}
        finally{if(saved)g.LHs();}
    }
    private record MeterContext(aEz widget,rxJ graphics,int role) {}
    private static final ThreadLocal<MeterContext> meterContext=new Slot<>();
    private static boolean meterEnabled(int role){
        return switch(role){
            case 1->GlassState.mixerEnabled()&&GlassState.mixerMeters();
            case 2->GlassState.arrangerEnabled()&&GlassState.arrangerMeters()&&GlassState.debugPanel()==0;
            case 3->GlassState.toolbarMeters()&&GlassState.debugPanel()==0;
            case 4->deviceMetersEnabled();
            default->false;
        };
    }
    private static String meterName(int role){
        return role==1?"Mixer large meter":role==2?"Arranger compact meter":role==3?"Transport meter":"Device meter";
    }
    /** The meters beside the volume faders, in the mixer and in the inspector. */
    static boolean faderMeterPath(int panel,long w,long h,String... p){
        // the small gain reduction meter in a device row
        if((panel==5||panel==2)&&w>=2&&w<=12&&h>=6&&h<=48&&startsPath(p,"aEz","dmM","dVD")&&(containsPath(p,DEV+"DXq")||containsPath(p,DEV+"AWy")))return true;
        return (panel==5||panel==2)&&w>=2&&w<=128&&h>=24&&h<=8192&&startsPath(p,"aEz")&&containsPath(p,"ave")
            &&(containsPath(p,"bDF")||containsPath(p,"bxm"));
    }
    // The panel's own glass with a light shade on top: the empty part stays visible as a slot, without a black bar.
    static final float METER_SHADE=.30f;
    private static boolean paintFaderMeterSlot(aEz widget,rxJ g,Ieo original){
        if(original==null||original.cPL()||original.FHv()<.98f)return false;
        int max=Math.max(original.YEn(),Math.max(original.d3J(),original.mQv())),min=Math.min(original.YEn(),Math.min(original.d3J(),original.mQv()));
        // A clipped channel gets a dark red background here. That warning has to stay.
        if(max>110||max-min>24)return false;
        boolean saved=false,done=false;
        try{
            Region r=region(widget);if(r==null)return false;
            ERB clip=g.ns_().jaQ(0,0,widget.SLz(),widget.skO());
            double x=clip.cSc(),y=clip.cPL(),w=clip.FSQ(),h=clip.zeN();
            if(!safeStockRect(x,y,w,h,widget.SLz(),widget.skO()))return false;
            g.AxB();saved=true;
            fillGlassPath(g,x,y,w,h,r.panel()==5?mixerTint(original):inspectorTint(original),false);
            g.v33(KGE.valueOf("OVER"));g.TUp(new Ieo(0f,0f,0f,METER_SHADE));g.NKN();g.TUp(x,y,w,h);g.FSQ();
            done=true;
            detailApplied(widget,"Fader meter slot",original);
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("fader-meter","Fader meter fallback: "+failure);}
        finally{if(saved)g.LHs();}
        return done;
    }
    public static void enterLargeMeter(aEz widget,rxJ g){
        meterContext.remove();
        if(!meterEnabled(1)&&!meterEnabled(2)&&!meterEnabled(3)&&!meterEnabled(4)&&!GlassState.surfaces())return;
        try{
            Region r=region(widget);
            int role=0;
            if(r!=null && r.panel()==5 && meterEnabled(1) && mixerAncestor(widget,r,"bwU") && mixerAncestor(widget,r,"ave"))role=1;
            else if(r!=null && r.panel()==4 && meterEnabled(2) && mixerAncestor(widget,r,"ave") && mixerAncestor(widget,r,"btx"))role=2;
            else if(r!=null&&r.panel()==3&&meterEnabled(4)&&(orderedPath(compactPath(widget),"ave",DEV+"Ozp","aYi")||orderedPath(compactPath(widget),"aTe",DEV+"S1I",DEV+"Ozp","aYi")||nestedFxMeterPainterPath(compactPath(widget))||layerControlPath(compactPath(widget))&&containsPath(compactPath(widget),"ave")))role=4;
            else if(r==null && meterEnabled(3) && transportPath(compactPath(widget)))role=3;
            if(role==0&&r!=null&&Surfaces.active(r.panel())&&faderMeterPath(r.panel(),widget.SLz(),widget.skO(),compactPath(widget)))role=5;
            if(role==0)return;
            meterContext.set(new MeterContext(widget,g,role));
            {if(GlassState.detailedLog()&&GlassState.claimLog("meter-entry:"+role))GlassState.log(meterName(role)+" reached: size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r==null?null:r.root()));}
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("large-meter-entry-error"))GlassState.log("Meter entry failed: "+e);}}
    }
    public static Ieo replaceLargeMeterBackground(aED style,aEz widget,boolean hover,boolean state){
        MeterContext ctx=meterContext.get();meterContext.remove();
        Ieo original=style.v33(widget,hover,state);
        if(ctx!=null&&ctx.widget()==widget&&ctx.role()==3&&original!=null&&meterEnabled(3))try{
            if(transportMeterSlot(widget,ctx.graphics(),original))return null;
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("transport-meter","Toolbar meter fallback: "+failure);}
        if(ctx!=null&&ctx.widget()==widget&&ctx.role()==5)return paintFaderMeterSlot(widget,ctx.graphics(),original)?null:original;
        if(ctx==null || ctx.widget()!=widget || original==null || !meterEnabled(ctx.role()))return original;
        int role=ctx.role();
        if(role==1){
            if(original.FHv()<0.98f || Math.max(original.YEn(),Math.max(original.d3J(),original.mQv()))>110)return original;
        }else if(!neutralLauncherColor(original))return original;
        rxJ g=ctx.graphics();boolean saved=false,success=false;
        Ieo color;
        try{
            long width=widget.SLz(),height=widget.skO();
            if(role==1){
                if(width<2 || height<24 || width>2048 || height>8192)return original;
                color=mixerTint(original);
            }else if(role==4){
                String[] path=compactPath(widget);
                if(!deviceMeterPath(width,height,style.getClass().getName(),path))return original;
                color=(nestedFxMeterPainterPath(path)||layerControlPath(path))?deviceControlSurround(widget,original):new Ieo(original.jaQ(),original.EwU(),original.qKA(),(float)(GlassState.deviceOpacity()/100d));
            }else{
                if(compactMeterRole(role==2?4:7,style.getClass().getName(),width,height,compactPath(widget))!=role)return original;
                color=role==2?launcherTint(original,true):GlassState.get()==8?new Ieo(0f,0.8f,1f,0.25f):new Ieo(original.jaQ(),original.EwU(),original.qKA(),(float)(GlassState.chromeOpacity()/100.0));
            }
            if(role==2&&GlassState.beta3Details()){
                Ieo outside=arrangerVolumeSurround(widget);if(outside!=null)color=outside;
            }
            ERB clip=g.ns_().jaQ(0,0,width,height);
            double x=clip.cSc(),y=clip.cPL(),w=clip.FSQ(),h=clip.zeN();
            if(!safeArrangerRect(x,y,w,h)||(role==4&&!safeStockRect(x,y,w,h,width,height)))return original;
            g.AxB();saved=true;
            fillGlassPath(g,x,y,w,h,color,false);
            success=true;
            if(role!=1&&(GlassState.widgetInspector()||GlassState.opacityScan()))WidgetInspector.applied(widget,"compact meter backing PATH SOURCE",color);
            {if(GlassState.detailedLog()&&GlassState.claimLog("meter-fill:"+role+":"+style.getClass().getName()))GlassState.log(meterName(role)+" SOURCE submitted; stock background skipped: style="+style.getClass().getName()+" size="+width+"x"+height+" opacity="+color.FHv()*100f);}
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("meter-fill-error:"+role))GlassState.log(meterName(role)+" backing failed: "+e);}}
        finally{if(saved)g.LHs();}
        // Stock aEz skips only the background on null; gradient and peaks remain stock.
        return success?null:original;
    }
    /** Volume meters run from white to the tint or accent. Muted, clipped and non-volume meters keep Bitwig's colors. */
    public static void paintMeterSignal(aED style,aEz widget,Zj3 brush,double level,boolean muted,boolean clipped){
        int top=-1;
        try{if(darkTest()&&!muted&&!clipped&&volumeMeterStyle(style))top=GlassState.meterTopRgb();}
        catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("rc10-meter","Meter color fallback: "+failure);}
        if(top<0){style.v33(widget,brush,level,muted,clipped);return;}
        for(double[] stop:meterStops(top))brush.v33(stop[0],new Ieo((float)stop[1],(float)stop[2],(float)stop[3],1f));
        if(GlassState.detailedLog()&&GlassState.claimLog("rc10-meter-colors"))GlassState.log("Volume meter gradient: white to #"+String.format("%06X",top));
    }
    /** Level meters inside devices, such as Tool and Compressor+. Gain reduction keeps its own color and never comes here. */
    public static void paintDeviceLevel(aEz widget,Zj3 brush,boolean muted,boolean clipped){
        int top=-1;
        try{if(darkTest()&&!muted&&!clipped)top=GlassState.meterTopRgb();}
        catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("device-meter","Device meter color fallback: "+failure);}
        if(top<0){aEz.v33(widget,brush,muted,clipped);return;}
        for(double[] stop:meterStops(top))brush.v33(stop[0],new Ieo((float)stop[1],(float)stop[2],(float)stop[3],1f));
    }
    static boolean volumeMeterStyle(Object style){return style!=null&&(style.getClass()==aEA.class||style.getClass()==aEF.class||style.getClass()==aEE.class);}
    // Position 0 is the loud end in both orientations.
    static double[][] meterStops(int rgb){
        double r=((rgb>>>16)&255)/255d,g=((rgb>>>8)&255)/255d,b=(rgb&255)/255d;
        double[][] stops=new double[4][];
        double[] at={0,.12,.55,1},white={0,0,.55,1};
        for(int i=0;i<4;i++)stops[i]=new double[]{at[i],r+(1-r)*white[i],g+(1-g)*white[i],b+(1-b)*white[i]};
        return stops;
    }
    // ect is the multiline editor returned by aLF.YLV(GNy). Its SMZ()
    // is the backing wrapper; do not select the editor's text/selection children.
    private static boolean inspectorCommentBacking(duh w){
        if(!(w instanceof dmM))return false;
        for(duh parent=w.xxo();parent!=null;parent=parent.xxo()){
            if(parent instanceof ect editor)return editor.SMZ()==w;
            if(parent instanceof aXN || parent instanceof aLF)return false;
        }
        return false;
    }
    // Exact paths from the dev.40 diagnostic, before the stock device-face exclusion.
    // Match the normal header only: preserve the selected-header accent and all displays.
    private static final String DEV="com.bitwig.flt.widget.core.device.";
    private static boolean devicePath(duh w,String... path){
        for(String name:path){if(w==null || !widgetType(w).equals(name))return false;w=w.xxo();}
        return true;
    }
    static boolean selectedDeviceHeaderPath(String theme,long w,long h,String... p){
        return "Device Header (selected)".equals(theme)&&w>=12&&w<=96&&h>=48&&h<=2048
            &&(startsPath(p,"dmM","dVD","dmM",DEV+"VqW",DEV+"Ozp")
                ||startsPath(p,"dVD","dVD","dmM","dmM","dmM",DEV+"oRo"));
    }
    static boolean selectedDeviceHeader(duh w){
        eeC t=w.SCN();return t!=null&&selectedDeviceHeaderPath(String.valueOf(t.IFc()),w.SLz(),w.skO(),compactPath(w));
    }
    static float selectedHeaderAlpha(float base){return base+(1-base)*.22f;}
    private static void paintSelectedDeviceAccent(duh w,rxJ g){
        if(!darkTest()||!GlassState.deviceEnabled()||!GlassState.deviceHeaders()||GlassState.deviceOpacity()>=100)return;
        try{
            if(!selectedDeviceHeader(w)||!safeLauncherBounds(w,g))return;
            Region r=region(w);if(r==null||r.panel()!=3)return;
            double px=Math.min(w.SLz()/6.0,Math.max(1,1.5*g.YLV()));
            double lg=Math.min(9,w.skO()/8.0);
            g.AxB();try{
                g.v33(KGE.valueOf("OVER"));g.YLV(new Ieo(.73f,.84f,.96f,.55f));
                g.NKN();g.TUp(w.SLz()-px,lg,px,w.skO()-2*lg);g.FSQ();
            }finally{g.LHs();}
            {if(GlassState.detailedLog()&&GlassState.claimLog("dev99-header-accent"))GlassState.log("Selected device header subtle edge highlight active");}
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("dev99-header-accent-error"))GlassState.log("Selected header highlight fallback: "+e);}}
    }
    static String deviceGlassRole(duh w,String theme){
        if(w.SLz()<12 || w.skO()<48)return "";
        if(selectedDeviceHeaderPath(theme,w.SLz(),w.skO(),compactPath(w)))return "header";
        if(theme.equals("Device Header") && (devicePath(w,"dmM","dVD","dmM",DEV+"VqW")
            || devicePath(w,"dVD","dVD","dmM","dmM","dmM",DEV+"oRo")))return "header";
        if(theme.equals("Grey 5") && (devicePath(w,"dmM",DEV+"VqW",DEV+"Ozp")
            || devicePath(w,"dVD","dng","dVD",DEV+"S1I")))return "shell";
        return "";
    }
    // The Detail Editor ruler SAD shares dYY's Grey 4 layout wrapper and
    // its djr/jJ2 child constructors with the Arranger ruler. Only these
    // neutral backings are eligible; cue-marker foreground paint paths stay stock.
    // Diagnostic-only ruler tracing. No new rendering operations or targets.
    // Launcher clips use aJq instead of aFP and a separate bHT ruler.
    static boolean clipEditorHost(String... p){
        return (containsPath(p,"aJq")||containsPath(p,"aFP")||containsPath(p,"aGb"))&&containsPath(p,"aZa");
    }
    static boolean clipRulerPath(String theme,long width,long height,String... p){
        if(width<100||height<10||height>160||!clipEditorHost(p))return false;
        if(p.length>5&&"Grey 1".equals(theme)&&startsPath(p,"dmM","dVD","dVD","dVD","dVD")
            &&("aJq".equals(p[5])||"aFP".equals(p[5])))return true;
        if(!orderedPath(p,TL+"bHT",TL+"XWp","dVS","dmM","aJq","aZa"))return false;
        return "Grey 4".equals(theme)&&startsPath(p,"dVD",TL+"bHT")
            ||"Grey 3".equals(theme)&&(startsPath(p,TL+"bHT")||startsPath(p,TL+"jJ2","dVD",TL+"bHT")
               ||startsPath(p,TL+"ClipCueMarkerTimelineWidget","dVS","dVS","dVD",TL+"bHT"));
    }
    static String clipEditorRole(String theme,long w,long h,String... p){
        if(w<8||h<8||w>32768||h>32768||!clipEditorHost(p)||containsPath(p,TL+"Ntj"))return "";
        if("Grey 2".equals(theme)&&startsPath(p,"dVa")&&orderedPath(p,"dVS","aIA","aZa")
            &&(orderedPath(p,"aIA","dVD","dVD","dWI")||orderedPath(p,"aIA","dnV",TL+"XWp")))return "lane frame";
        if(w<=256&&orderedPath(p,TL+"yFc","dVD","dVD","dWI","aZa")){
            if("Grey 2".equals(theme)&&startsPath(p,"dRZ","dVD",TL+"yFc")
                ||"Grey 1".equals(theme)&&startsPath(p,"dmM","doz","dRZ","dVD",TL+"yFc")
                ||"Grey 5".equals(theme)&&h<=96&&startsPath(p,"dmM","dVD",TL+"yFc")
                ||("Grey 2".equals(theme)||"Grey 3".equals(theme))&&h<=128&&startsPath(p,"dmP",TL+"AMz","dVP","dmM","doz","dRZ"))return "audio rail";
        }
        if(!containsPath(p,"aJq"))return "";
        if("Grey 3".equals(theme)&&w<=96&&(startsPath(p,TL+"EXl","dVD","dVD","dWI")||startsPath(p,"dmM",TL+"jsS","dVD","aJq")))return "launcher tools";
        if("Grey 3".equals(theme)&&w<=320&&h<=128&&startsPath(p,TL+"dDT","dVD","dWI"))return "launcher header";
        if("Grey 5".equals(theme)&&w<=320&&h<=64&&startsPath(p,"dVS")&&orderedPath(p,"dVD","dmM",TL+"dDT","dVD","dWI"))return "launcher header text";
        if(h<=96&&("Grey 2".equals(theme)&&w>=100&&startsPath(p,TL+"MIH","dVD","dVD","dVD","aJq")
            ||w<=320&&("Grey 1".equals(theme)&&startsPath(p,"dmM","dWI","dVD","dVD","dVD","aJq")
            ||"Grey 3".equals(theme)&&startsPath(p,"dmM","dmM","dWI","dVD","dVD","dVD","aJq"))))return "launcher overview";
        return "";
    }
    static boolean clipRulerCandidate(String type,String parent){
        return type.equals("dmM")||type.equals(TL+"bHT")||parent.equals(TL+"bHT")
            ||type.equals(TL+"ClipCueMarkerTimelineWidget")||type.equals(TL+"jJ2");
    }
    static boolean emptyEditorPath(int panel,String theme,long w,long h,String... p){
        return panel==6&&"Grey 2".equals(theme)&&w>=96&&h>=32&&w<=32768&&h<=32768
            &&startsPath(p,"doz","aIx","dVS","dVS","dVS","dVG","aZa");
    }
    private static boolean editorRulerBacking(duh w,String theme){
        if(w.SLz()<100 || w.skO()<10 || w.skO()>160)return false;
        String type=widgetType(w), parent=widgetType(w.xxo());
        if(clipRulerCandidate(type,parent)
            &&clipRulerPath(theme,w.SLz(),w.skO(),compactPath(w)))return true;
        // Track mode uses a separate ruler hierarchy. Match only observed backings;
        // the virtual width is never passed to fillGlassPath (clipped rect guard).
        if(theme.equals("Grey 3") && devicePath(w,TL+"jTJ",TL+"XWp","dmM","dVD","dVD","dVD","dVD","aGb"))return true;
        if(theme.equals("Grey 4") && devicePath(w,"dVD",TL+"jTJ",TL+"XWp","dmM","dVD","dVD","dVD","dVD","aGb"))return true;
        if(theme.equals("Grey 3") && devicePath(w,TL+"jJ2","dVD",TL+"jTJ",TL+"XWp","dmM","dVD","dVD","dVD","dVD","aGb"))return true;
        if(theme.equals("Grey 3") && devicePath(w,TL+"Laq","dVS","dmP","dVS","dVD","dVD",TL+"jTJ",TL+"XWp","dmM","dVD","dVD","dVD","dVD","aGb"))return true;
        if(theme.equals("Grey 3") && type.equals(TL+"SAD"))return true;
        if(theme.equals("Grey 4") && type.equals("dVD") && parent.equals(TL+"SAD"))return true;
        // dev46: the cue-marker widget has no lwq base rectangle (kGQ.CDr() is false).
        // Allow only its observed neutral backing in the Detail Editor ruler.
        if(theme.equals("Grey 3") && devicePath(w,TL+"ClipCueMarkerTimelineWidget","dVS","dVS","dVD",TL+"SAD",TL+"XWp"))return true;
        if(!theme.equals("Grey 3") || !(type.equals(TL+"djr") || type.equals(TL+"jJ2")))return false;
        // Both children are inserted directly into the dYY layout container.
        duh p=w.xxo();
        return parent.equals("dVD") && p!=null && widgetType(p.xxo()).equals(TL+"SAD");
    }
    // dev54: only neutral backgrounds observed in the editor theme map.
    // Match the pitch label backing separately from the piano keys.
    private static String editorLayout(duh w){
        for(int i=0;i<64 && w!=null;i++,w=w.xxo()){
            String type=widgetType(w);
            if(type.equals("aGb"))return "Track";
            if(type.equals("aJq"))return "Launcher Clip";
            if(type.equals("aFP"))return "Clip";
            if(w instanceof aZa)break;
        }
        return "Other";
    }
    static boolean editorNoteRailPath(String theme,long w,long h,String... p){
        if(w<16||w>256||h<8||h>8192||!containsPath(p,"aZa")||!(containsPath(p,"aGb")||containsPath(p,"aFP")||containsPath(p,"aJq")))return false;
        if("Grey 1".equals(theme)&&h>=80&&startsPath(p,"dVD","dWI","dVD","dVD","dVD"))return true;
        if("Grey 4".equals(theme)&&h>=64&&startsPath(p,TL+"vsQ","dVa","dVa","dVS","aIA","dVD","dVD","dWI"))return true;
        if("Grey 3".equals(theme)&&h>=64&&startsPath(p,TL+"W2",TL+"yEJ","dVD","dTa",TL+"vsQ"))return true;
        if(!orderedPath(p,"aIr","aKg","dTa","dVa","dVa","dVS","aIA")||!containsPath(p,"dWI"))return false;
        return ("Grey 1".equals(theme)&&h>=64&&startsPath(p,"dVP","dVD"))
            ||("Grey 3".equals(theme)&&h<=96&&startsPath(p,TL+"ZwF","dVP","dVD"));
    }
    static boolean pianoKeyPath(long w,long h,String... p){
        return w>=16&&w<=128&&h>=64&&h<=8192&&startsPath(p,TL+"Ntj","dVD","dTa",TL+"vsQ")
            &&containsPath(p,"aZa")&&(containsPath(p,"aGb")||containsPath(p,"aFP")||containsPath(p,"aJq"));
    }
    static float pianoKeyAlpha(boolean light,double opacity){
        if(!light)return 1f;
        double floor=.68;
        return (float)(floor+(1-floor)*Math.max(0,Math.min(100,opacity))/100);
    }
    private static final ThreadLocal<duh> pianoKeyScope=new Slot<>();
    /** The white keys are one large area behind everything else. The black ones stay as they are. */
    public static void fillWhiteKeys(rxJ g){
        duh w=pianoKeyScope.get();Brush n=brush.get();
        if(w!=null&&n.on&&n.set){
            Ieo c=n.color();g.YLV(new Ieo(c.jaQ(),c.EwU(),c.qKA(),c.FHv()*pianoKeyAlpha(true,GlassState.editorOpacity())));
            if(GlassState.opacityScan())OpacityScanner.focus(w,"Piano white key fill");
        }
        g.FSQ();
    }
    static boolean editorAutomationLabelPath(String theme,long w,long h,String... p){
        if(w<16||w>256||h<16||h>4096||!containsPath(p,"aIA")||!containsPath(p,"aZa")
            ||!containsPath(p,"aFP")&&!containsPath(p,"aGb")&&!containsPath(p,"aJq"))return false;
        return "Grey 3".equals(theme)&&startsPath(p,"dmM","buL","dVp","buO","dVS","dVa","dVS","aIA")
            ||"Grey 4".equals(theme)&&startsPath(p,"buO","dVS","dVa","dVS","aIA");
    }
    static boolean inspectorFaderDisplayPath(int panel,String theme,long w,long h,String... p){
        return panel==2&&"Display Background".equals(theme)&&w>=16&&w<=192&&h>=20&&h<=512
            &&startsPath(p,"dmM","dVD","dmM","dng","bxm")
            &&orderedPath(p,"bxm","aIG","aXN")&&!containsPath(p,"aYi");
    }
    private static String editorChromeRole(duh w,String theme){
        long width=w.SLz(), height=w.skO();
        if(width<8 || width>32768 || height<8 || height>32768)return "";
        String[] path=compactPath(w);
        String role=clipEditorRole(theme,width,height,path);
        if(!role.isEmpty())return (role.equals("lane frame")?GlassState.editorLanes():
            role.equals("launcher overview")?GlassState.editorOverview():GlassState.editorTools())?role:"";
        if(GlassState.editorTools()){
            if(editorAutomationLabelPath(theme,width,height,path))return "automation lane label";
            if(editorNoteRailPath(theme,width,height,path))return "note rail";
            if(theme.equals("Grey 3") && width<=96 && (devicePath(w,TL+"EXl","dVD","dVD","dWI","dVD","dVD","dVD","aFP") || devicePath(w,TL+"ohI","dVD","dVD","dWI","dVD","dVD","dVD","aGb")))return "left tools";
            if(theme.equals("Grey 3") && width<=96 && (devicePath(w,"dmM",TL+"jsS","dVD","aFP") || devicePath(w,"dmM",TL+"Qo","dVD","aGb")))return "right tools";
            if(theme.equals("Grey 3") && width<=256 && devicePath(w,TL+"NMD","dVP","dVD","dVD","dVP","dVD","aIr","aKg","dTa","dVS","dVa","dVS","aIA"))return "audio label";
            if(theme.equals("Grey 1") && width<=256 && devicePath(w,"dVP","dVD","aIr","aKg","dTa","dVS","dVa","dVS","aIA"))return "audio label wrapper";
            if(theme.equals("Grey 3") && width<=256 && devicePath(w,TL+"FsW","dVS","dVa","dVa","dVS","aIA"))return "expression controls";
            if(theme.equals("Grey 3") && width<=320 && height<=128 && (devicePath(w,TL+"dDT","dVD","dWI","dVD","dVD","dVD","aFP") || devicePath(w,TL+"ftS","dVD","dWI","dVD","dVD","dVD","aGb")))return "editor header";
            // Grey 5 header label containers observed in both diagnostic layouts.
            // Scope to the short label row; leave tab buttons and keyboard stock.
            if(theme.equals("Grey 5") && width<=320 && height<=64){
                if(devicePath(w,"dVS","dVD","dmM",TL+"dDT","dVD","dWI","dVD","dVD","dVD","aFP")
                    || devicePath(w,"dVS","dVD","dmM",TL+"ftS","dVD","dWI","dVD","dVD","dVD","aGb"))return "header label outer";
                if(devicePath(w,"dVS","dVS","dVD","dmM",TL+"dDT","dVD","dWI","dVD","dVD","dVD","aFP")
                    || devicePath(w,"dVS","dVS","dVD","dmM",TL+"ftS","dVD","dWI","dVD","dVD","dVD","aGb"))return "header label inner";
            }
        }
        if(GlassState.editorOverview() && height<=96){
            if(theme.equals("Grey 2") && width>=100 && (devicePath(w,TL+"MIH","dVD","dVD","dVD","aFP") || devicePath(w,TL+"ybS","dVD","dVD","dVD","aGb")))return "overview";
            if(theme.equals("Grey 1") && width<=320 && (devicePath(w,"dmM","dWI","dVD","dVD","dVD","aFP") || devicePath(w,"dmM","dWI","dVD","dVD","dVD","aGb")))return "navigation wrapper";
            if(theme.equals("Grey 3") && width<=320 && (devicePath(w,"dmM","dmM","dWI","dVD","dVD","dVD","aFP") || devicePath(w,"dmM","dmM","dWI","dVD","dVD","dVD","aGb")))return "navigation controls";
        }
        return "";
    }
    // cDb.TUp explicitly assigns eeI.cfn (Grey 3) to the information host.
    // Limit this experiment to that exact class within the side Browser.
    private static boolean browserInfoBacking(duh w,String theme){
        return widgetType(w).equals("cDb") && theme.equals("Grey 3")
            && w.SLz()>=48 && w.SLz()<=8192 && w.skO()>=12 && w.skO()<=4096;
    }
    private static boolean selected(duh w,Region r,String type,String theme){
        if(r.panel()==6){
            if("doz".equals(type)&&emptyEditorPath(6,theme,w.SLz(),w.skO(),compactPath(w)))
                return GlassState.editorEnabled()&&GlassState.editorOpacity()<100;
            if(editorRulerBacking(w,theme))return GlassState.editorEnabled() && GlassState.editorRuler();
            if(!editorChromeRole(w,theme).isEmpty())return GlassState.editorEnabled();
            // qFm explicitly assigns Grey 3 through eeI.qpF. Only the editor roots
            // are eligible, not controls or arbitrary descendants.
            return GlassState.editorEnabled() && greyTheme(theme,6) && w.SLz()>=48 && w.skO()>=24
                && (w==r.root() || w instanceof qFm);
        }
        if(r.panel()==1)return (GlassState.browserInfo() && browserInfoBacking(w,theme)) || type.equals("cFv") || type.equals("dSl") || type.equals("dDi") || type.equals("emk") || type.equals("dmM");
        // Large-meter outer display backing, scoped to the observed wrapper.
        if(r.panel()==5 && GlassState.mixerMeters() && theme.equals("Display Background") && type.equals("dmM")
            && widgetType(w.xxo()).equals("dng") && w.xxo()!=null && widgetType(w.xxo().xxo()).equals("bwU")
            && w.SLz()>=12 && w.skO()>=48)return true;
        // Exception only for the Inspector multiline comment editor's exact backing.
        if(r.panel()==2 && GlassState.inspectorSections() && theme.equals("Display Background")
            && inspectorCommentBacking(w) && w.SLz()>=32 && w.skO()>=12)return true;
        if(r.panel()==3){
            if(beta3DeviceDetails()&&GlassState.deviceLists()&&layerRowPath(r.panel(),theme,w.SLz(),w.skO(),compactPath(w)))return true;
            if(beta3DeviceDetails()&&GlassState.deviceHeaders()&&breadcrumbBackingPath(r.panel(),theme,w.SLz(),w.skO(),compactPath(w)))return true;
            String role=deviceGlassRole(w,theme);
            if(!role.isEmpty())return role.equals("header")?GlassState.deviceHeaders():GlassState.deviceShells();
        }
        if(r.panel()==2&&(type.equals("dRZ")||type.equals("dmM"))&&alternateInspectorEnabled()&&inspectorMappingPath(2,theme,w.SLz(),w.skO(),compactPath(w)))return true;
        // Do not touch display, selection, header or other control-specific colors.
        if(theme.equals("Display Background") || theme.startsWith("Device Header") || theme.equals("The Grid (background)"))return false;
        if(r.panel()==2){
            // Same bDF volume-control host observed in the Inspector and Mixer.
            if(GlassState.inspectorFaders() && type.equals("bDF") && greyTheme(theme,6)
                && w.SLz()>=12 && w.skO()>=24)return true;
            if(w==r.root() || w instanceof aLF)return true;
            // Include the no-selection wrapper, scroll viewport and full-width body.
            if(w.xxo()==r.root() && layout(type))return true;
            boolean bodySize=w.SLz()>=Math.max(1,r.root().SLz()/2) && w.skO()>=48;
            return bodySize && (layout(type) || type.equals("com.bitwig.flt.widget.core.device.jXb"));
        }
        if(r.panel()==4){
            // Exact neutral background widgets observed in the dev.5 runtime trace.
            // The outer Arranger ancestry is mandatory; Browser preview and editor
            // instances of timeline classes must not be changed by this rule.
            int row=trackRowLayer(w,theme);
            if(row!=0)return row==-4?GlassState.arrangerAutomationHeaders():GlassState.arrangerRows();
            if(!greyTheme(theme,5))return false;
            if(arrangerPolishRole(w,theme)!=0)return GlassState.arrangerPolish();
            int chrome=chromeLayer(w,theme);
            if(chrome!=0){
                // Never fall through to generic structural selection when this layer is off.
                boolean enabled=chrome==-1?GlassState.arrangerHeader():GlassState.arrangerRuler()==chrome || GlassState.arrangerRuler()==5;
                if(enabled && w.SLz()>=100 && w.skO()>=10){
                    return true;
                }
                return false;
            }
            // No generic background changes inside the scrolling ruler subtree.
            if(inRuler(w))return false;
            if(w.SLz()<100 || w.skO()<48)return false;
            if(w==r.root() || w instanceof aFf || w instanceof btY)return true;
            String parent=w.xxo()==null?"":w.xxo().getClass().getName();
            if(arrangerSurface(type,parent))return true;
            if(!layout(type))return false;
            for(duh p=w.xxo();p!=null;p=p.xxo()){
                if(p instanceof aFf || p instanceof btY || p==r.root())return true;
                if(!layout(p.getClass().getName()) && !(p instanceof dmX) && !(p instanceof dTa))return false;
            }
            return false;
        }
        if(r.panel()==5){
            // dev.31: only observed Mixer-specific paths, with exact class/parent
            // checks for generic widgets. Preserve all stock foreground painting.
            if(mixerProjectHeader(w,theme))return GlassState.mixerLauncher();
            if(w.SLz()<48 || w.skO()<12)return false;
            if(mixerInnerSurface(w,r,type,theme))return true;
            if(!greyTheme(theme,5) || w.skO()<24)return false;
            if(w==r.root() || w instanceof aYw || w instanceof bCY || w instanceof bDu)return true;
            // Restrict generic layout classes to the outer mixer containers, not channel controls.
            if(!layout(type))return false;
            for(duh q=w.xxo();q!=null;q=q.xxo()){
                if(q instanceof aYw || q instanceof bCY || q==r.root())return true;
                if(q instanceof bDu)return false;
                if(!layout(q.getClass().getName()) && !(q instanceof dTa) && !(q instanceof dWW))return false;
            }
            return false;
        }
        // Individual device widgets (including nested devices) stay opaque.
        for(duh p=w;p!=null;p=p.xxo()){
            if(p instanceof x1Q)return false;
            if(p==r.root())break;
        }
        if(w==r.root() || w instanceof aYi || w instanceof Msg || DeviceTypes.is(w) || w instanceof Ozp)return true;
        // The chain is hosted in a dmM inside a dSl/dVa viewport, outside Ozp.
        return layout(type) && w.skO()>=48 && w.SLz()>=100;
    }
    // Distinguish theme names that have identical RGB values in default.bte.
    // Only the ordinary background lookup is affected, not global theme colors.
    private static final Set<String> themeMapSeen=ConcurrentHashMap.newKeySet();
    private static final Set<String> mixerMapSeen=ConcurrentHashMap.newKeySet();
    private static int mixerMapEpoch=-1;
    private static synchronized boolean mixerMapLogAllowed(String key){
        int epoch=GlassState.mixerMapEpoch();
        if(mixerMapEpoch!=epoch){mixerMapSeen.clear();mixerMapEpoch=epoch;}
        return mixerMapSeen.size()<260 && mixerMapSeen.add(key);
    }
    private static final Set<String> browserMapSeen=ConcurrentHashMap.newKeySet();
    private static int browserMapEpoch=-1;
    private static synchronized boolean browserMapLogAllowed(String key){
        int epoch=GlassState.browserMapEpoch();
        if(browserMapEpoch!=epoch){browserMapSeen.clear();browserMapEpoch=epoch;}
        return browserMapSeen.size()<260 && browserMapSeen.add(key);
    }
    private static final Set<String> editorMapSeen=ConcurrentHashMap.newKeySet();
    private static int editorMapEpoch=-1;
    private static synchronized boolean editorMapLogAllowed(String key){
        int epoch=GlassState.editorMapEpoch();
        if(editorMapEpoch!=epoch){editorMapSeen.clear();editorMapEpoch=epoch;}
        return editorMapSeen.size()<220 && editorMapSeen.add(key);
    }
    private static final Set<String> inspectorMapSeen=ConcurrentHashMap.newKeySet();
    private static int inspectorMapEpoch=-1;
    private static synchronized boolean inspectorMapLogAllowed(String key){
        int epoch=GlassState.inspectorMapEpoch();
        if(inspectorMapEpoch!=epoch){inspectorMapSeen.clear();inspectorMapEpoch=epoch;}
        return inspectorMapSeen.size()<260 && inspectorMapSeen.add(key);
    }
    private static void traceInspectorPaint(duh widget,rxJ g){
        if(GlassState.debugPanel()!=2)return;
        try{
            boolean host=inspectorOuterHost(widget);
            // Selection-body wrappers from the runtime trace; no actual paint modifications.
            boolean body=devicePath(widget,"dmM","dVD","aNB","dmP","dVD","aXN") || devicePath(widget,"dVD","aNB","dmP","dVD","aXN");
            if(!host && !body)return;
            eeC theme=widget.SCN(); if(theme==null)theme=widget.HIc();
            Ieo color=theme==null?null:theme.v33(widget);
            ERB clip=g.ns_();
            String key="paint:"+widgetType(widget)+":"+widgetType(widget.xxo())+":"+widget.SLz()+":"+widget.skO()+":"+(theme==null?"none":theme.IFc());
            if(inspectorMapLogAllowed(key))GlassState.log("Inspector host paint: epoch="+GlassState.inspectorMapEpoch()+" widget="+widgetType(widget)+" theme="+(theme==null?"none":theme.IFc())+" rgba="+(color==null?"none":color.YEn()+","+color.d3J()+","+color.mQv()+","+color.FHv())+" size="+widget.SLz()+"x"+widget.skO()+" clip="+clip.cSc()+","+clip.cPL()+","+clip.FSQ()+","+clip.zeN()+" chain="+chain(widget,null));
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("inspector-host-trace-error"))GlassState.log("Inspector host trace failed: "+e);}}
    }
    private static int themeMapColor(String name){
        return switch(name){
            case "Grey 0" -> 0xE84A5F;
            case "Grey 1" -> 0xF09A35;
            case "Grey 2" -> 0xE5C84A;
            case "Grey 3" -> 0x55C975;
            case "Grey 4" -> 0x42C7D9;
            case "Grey 5" -> 0x527FE8;
            case "Grey 6" -> 0xA968DB;
            case "Display Background" -> 0xE96DA6;
            case "Device Header" -> 0x7C4FBE;
            case "Device Header (selected)" -> 0xB58AF0;
            case "Window background" -> 0xA05B35;
            case "The Grid (background)" -> 0x437D5A;
            case "Dark Panel Sub-frame Fill" -> 0x9B9B41;
            case "Grey Display Background" -> 0x6C9FBC;
            case "Field background" -> 0xAD754D;
            case "Display Background (error)" -> 0xD33A35;
            default -> -1;
        };
    }
    private static Ieo themeMap(duh widget,Region r,String name,Ieo original){
        int rgb=themeMapColor(name);
        boolean browser=r.panel()==1, editor=r.panel()==6, inspector=r.panel()==2, mixer=r.panel()==5;
        if(rgb<0 && !browser && !mixer)return null;
        String ancestry=browser||editor||inspector||mixer?chain(widget,r.root()):null;
        String key=editor?name+":"+editorLayout(widget)+":"+ancestry:inspector||browser||mixer?name+":"+ancestry:r.panel()+":"+name+":"+widgetType(widget)+":"+widgetType(widget.xxo());
        if(browser?browserMapLogAllowed(key):editor?editorMapLogAllowed(key):inspector?inspectorMapLogAllowed(key):mixer?mixerMapLogAllowed(key):(themeMapSeen.size()<220 && themeMapSeen.add(key))){
            GlassState.log("Theme map: panel="+r.panel()+" theme="+name+" debug="+(rgb<0?"unchanged":"#"+String.format("%06X",rgb))+" actualRGB="+original.YEn()+","+original.d3J()+","+original.mQv()+" alpha="+original.FHv()+" size="+widget.SLz()+"x"+widget.skO()+(editor?" layout="+editorLayout(widget)+" epoch="+GlassState.editorMapEpoch():inspector?" epoch="+GlassState.inspectorMapEpoch():browser?" epoch="+GlassState.browserMapEpoch():mixer?" epoch="+GlassState.mixerMapEpoch():"")+" chain="+(browser||editor||inspector||mixer?ancestry:chain(widget,r.root())));
        }
        if(rgb<0)return null;
        return new Ieo(((rgb>>16)&255)/255f,((rgb>>8)&255)/255f,(rgb&255)/255f,original.FHv());
    }
    // dev.48: diagnostics only, never enter the normal glass-selection path.
    // Use bounded widget geometry relative to the main window; known panel roots
    // (including disabled Detail Editor instances) and BML panel hosts are excluded.
    private static final Set<String> chromeMapTopSeen=ConcurrentHashMap.newKeySet();
    private static final Set<String> chromeMapBottomSeen=ConcurrentHashMap.newKeySet();
    private static final Set<String> chromeMapRootSeen=ConcurrentHashMap.newKeySet();
    private static Ieo chromeThemeMap(duh widget,String name,Ieo original){
        long w=widget.SLz(),h=widget.skO();
        if(w<=0 || h<=0 || w>32768 || h>32768)return original;
        long x=0,y=0;
        duh root=null;
        int depth=0;
        for(duh cur=widget;cur!=null && depth<64;cur=cur.xxo(),depth++){
            if(cur instanceof aCe){root=cur;break;}
            if(cur instanceof aZa || cur instanceof qFm || widgetType(cur).equals("bml.panels.ViewPart"))return original;
            long dx=cur.TZp(),dy=cur.U2F();
            if(dx<-65536 || dx>65536 || dy<-65536 || dy>65536)return original;
            x+=dx;y+=dy;
            // Fail closed on unexpected ancestry/geometry.
            if(x<-65536 || x>65536 || y<-65536 || y>65536)return original;
        }
        if(root==null)return original;
        long rw=root.SLz(),rh=root.skO();
        if(rw<320 || rh<240 || rw>32768 || rh>32768)return original;
        boolean full=(widget==root || (w>=rw-8 && h>=rh-8));
        // Logical-pixel bands, deliberately generous for DPI/layout variations.
        String band=full?"window":h<=128 && y>=-8 && y+h<=128?"top":h<=96 && y>=rh-96 && y+h<=rh+8?"bottom":"";
        if(band.isEmpty() || x+w<=0 || x>=rw)return original;
        int rgb=themeMapColor(name);
        // These are actual names from the user's .bte reference. Unknown names
        // are logged but not recolored. Functional accent colors stay stock.
        if(rgb<0)rgb=switch(name){
            case "Button background" -> 0xD18B54;
            case "View button background" -> 0x669B73;
            case "Abstract Button Unselected Background" -> 0x9D75C9;
            case "Menu background" -> 0x547C9B;
            default -> -1;
        };
        boolean mapped=!full && rgb>=0;
        Set<String> seen=full?chromeMapRootSeen:band.equals("top")?chromeMapTopSeen:chromeMapBottomSeen;
        String ancestry=chain(widget,root);
        String key=name+":"+ancestry;
        if(seen.size()<(full?32:180) && seen.add(key)){
            GlassState.log("Theme map: panel=7 band="+band+" theme="+name+" debug="+(mapped?String.format("#%06X",rgb):"unchanged")+" actualRGB="+original.YEn()+","+original.d3J()+","+original.mQv()+" alpha="+original.FHv()+" bounds="+x+","+y+","+w+","+h+" window="+rw+"x"+rh+" chain="+ancestry);
        }
        if(!mapped)return original;
        return new Ieo(((rgb>>16)&255)/255f,((rgb>>8)&255)/255f,(rgb&255)/255f,original.FHv());
    }
    private static String windowChromeName(int role){return switch(role){case 1->"title";case 2->"transport";case 3->"status";case 4->"transport display";case 5->"transport meter backing";case 6->"toolbar utility group";default->"unknown";};}
    static boolean toolbarUtilityBackingPath(String theme,long w,long h,String... p){
        return ("Grey 0".equals(theme)||"Grey 2".equals(theme)||"Grey 3".equals(theme)||"Grey 4".equals(theme)||"Grey 5".equals(theme))
            &&w>=16&&w<=1024&&h>=14&&h<=64&&startsPath(p,"dmM")
            &&orderedPath(p,"dVt","aBT","aZT","aBI","aCe")&&!containsPath(p,"ave")
            &&!startsPath(p,"dmM","dng","dXc","dmM","dVD","dVt");
    }
    static boolean captionBackingPath(String theme,long w,long h,String... p){
        return ("Grey 3".equals(theme)||"Grey 4".equals(theme)||"Grey 5".equals(theme)||"Grey 6".equals(theme))
            &&w>=16&&w<=320&&h>=8&&h<=48&&startsAny(p,"dmM","dVD","dXD","dVS")
            &&selectorBackingPrefix(p,"dXD")&&orderedPath(p,"dXD","dJK","dnw","aCe");
    }
    private static int windowChromeRole(duh w,String theme){
        if(GlassState.toolbarMeters()&&GlassState.debugPanel()==0&&compactMeterBacking(w,7,theme))return 5;
        int role=0;
        if(theme.equals("Grey 5") && GlassState.chromeTitle() && devicePath(w,"dXD","dJK","dnw","aCe"))role=1;
        else if(theme.equals("Grey 5") && GlassState.chromeTransport() && devicePath(w,"dmM","aBT","dVS","dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe"))role=2;
        else if(theme.equals("Grey 3") && GlassState.chromeStatus() && devicePath(w,"dmM","dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe"))role=3;
        // Only the enclosing 457x41 display backing observed in dev.48.
        // Excludes the separate ave meter backing and individual text fields.
        else if(theme.equals("Display Background") && GlassState.chromeDisplay() && devicePath(w,"dmM","dng","dXc","dmM","dVD","dVt","dmM","aBT","dVS","dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe"))role=4;
        if(role==0&&darkTest()&&GlassState.chromeOpacity()<100&&GlassState.iconOnlyTopbar()&&GlassState.chromeTransport()
            &&toolbarUtilityBackingPath(theme,w.SLz(),w.skO(),compactPath(w)))role=6;
        boolean caption=role==0&&darkTest()&&GlassState.chromeTitle()&&!GlassState.chromeCaptionGuard()&&GlassState.chromeOpacity()<100
            &&captionBackingPath(theme,w.SLz(),w.skO(),compactPath(w));
        if(caption)role=6;
        if(role==0)return 0;
        // Validate bounded geometry, allowing scaling/layout differences.
        long width=w.SLz(),height=w.skO(),x=0,y=0;
        if(width<(role==6?16:role==4?160:320) || width>32768 || height<8 || height>128)return 0;
        duh root=null;
        for(duh cur=w;cur!=null;cur=cur.xxo()){
            if(cur instanceof aCe){root=cur;break;}
            long dx=cur.TZp(),dy=cur.U2F();
            if(Math.abs(dx)>65536 || Math.abs(dy)>65536)return 0;
            x+=dx;y+=dy;
        }
        if(root==null || root.SLz()<320 || root.SLz()>32768 || root.skO()<240 || root.skO()>32768)return 0;
        if(role==6)return x>=0&&y>=0&&x+width<=root.SLz()&&y+height<=(caption?64:160)&&height<=96
            &&(!caption||x>=root.SLz()-320)?role:0;
        if(role==4){
            // Non-full-width display must be entirely within the top window band.
            if(x<0 || y<0 || x+width>root.SLz() || y+height>160 || height<16 || height>96)return 0;
            return role;
        }
        if(Math.abs(x)>8 || Math.abs(width-root.SLz())>8)return 0;
        if(role==1 && Math.abs(y)>8)return 0;
        if(role==2 && (y<0 || y+height>160))return 0;
        if(role==3 && (y<root.skO()-128 || Math.abs(y+height-root.skO())>8))return 0;
        return role;
    }
    // dev77: opt-in, exact observed discovery paths; no wildcard recoloring.
    static int discoveredPolishRole(int panel,String theme,long width,long height,String... path){
        if(panel==4&&"Grey 2".equals(theme)&&width>=16&&width<=512&&height>=8&&height<=64&&startsPath(path,"dmM","dVp","dVD","dVD","dmM","btx","dWI","dVD","dng","btK","dVD","bsT","dVD","dVD","btH","dWW","dmM","dVD","dVD","bto","dmM","btj","dVD","dVD","btH","dmM","dTa","dVD","dVD","aFf","dWI","dVD","aXY"))return 31;
        if(panel==3&&"Grey 4".equals(theme)&&width>=32&&width<=2048&&height>=8&&height<=96&&startsPath(path,"dmM","dVD","dVS","dVD","dVS","dmM","com.bitwig.flt.widget.core.device.q3x","dVS","dmM","dmM","dWW","dVD","dng","dVD","com.bitwig.flt.widget.core.device.S1I","dVD","dmM","com.bitwig.flt.widget.core.device.VqW","com.bitwig.flt.widget.core.device.Ozp"))return 32;
        if(panel==2&&"Grey 3".equals(theme)&&width>=16&&width<=512&&height>=8&&height<=64&&startsPath(path,"dmM","dXv","dVD","dXj","dWx","dmM","dVD","dmP","dVD","dmM","dVD","aIJ","dmP","dVD","aXN"))return 33;
        if(panel==6&&"Grey 3".equals(theme)&&width>=16&&width<=96&&height>=16&&height<=8192&&startsPath(path,"com.bitwig.flt.widget.core.timeline.W2","com.bitwig.flt.widget.core.timeline.yEJ","dVD","dTa","com.bitwig.flt.widget.core.timeline.vsQ","dVa","dVa","dVS","aIA","dVD","dVD","dWI","dVD","dVD","dVD","aFP","dVS","dVS","dVS","dVG","aZa"))return 34;
        if(panel==2&&"Display Background".equals(theme)&&width>=32&&width<=1024&&height>=8&&height<=96&&startsPath(path,"dmM","ecx","dVD","dmM","dVD","aNB","dmP","dVD","aXN"))return 35;
        if(panel==3&&"Grey 4".equals(theme)&&width>=12&&width<=256&&height>=48&&height<=8192&&startsPath(path,"dmM","com.bitwig.flt.widget.core.device.oRo","dVD","dVS","bBN","dTa","dmM","dSl","dVa","com.bitwig.flt.widget.core.device.Msg","com.bitwig.flt.widget.core.device.H3Y","dVG","aYi"))return 36;
        return 0;
    }
    private static int discoveredPolishRole(duh w,int panel,String theme){
        if(!GlassState.discoveredPolish())return 0;
        // Cheap filter avoids collecting ancestry for unrelated controls.
        String type=widgetType(w);
        if(!type.equals("dmM")&&!type.equals(TL+"W2"))return 0;
        if(panel!=2&&panel!=3&&panel!=4&&panel!=6)return 0;
        return discoveredPolishRole(panel,theme,w.SLz(),w.skO(),compactPath(w));
    }
    private static String discoveredPolishName(int role){
        return switch(role){
            case 31 -> "Arranger track-header inner backing";
            case 32 -> "Device Chain inner backing";
            case 33 -> "Inspector inner backing";
            case 34 -> "Detail Editor pitch names";
            case 35 -> "Inspector display backing";
            case 36 -> "Device Chain side backing";
            default -> "unknown";
        };
    }
    // Dev86: only the stock Grid canvas backing, never the FVQ/mQ foreground
    // or the module face widgets. The dTa is built by XFF.SRI for hPR.
    static boolean orderedPath(String[] path,String... expected){
        int next=0;
        for(String q:path)if(next<expected.length&&expected[next].equals(q))next++;
        return next==expected.length;
    }
    static boolean gridCanvasPath(String theme,long width,long height,String... path){
        return "The Grid (background)".equals(theme)&&width>=64&&height>=64&&width<=32768&&height<=32768
            &&startsPath(path,"dTa")&&orderedPath(path,"dTa","dsu",DEV+"hPR")
            &&!containsPath(path,"aYi");
    }
    static boolean deviceDisplayPath(int panel,String theme,long width,long height,String... path){
        if(!deviceFacePath(panel,width,height,path))return false;
        if("The Grid (background)".equals(theme))return startsPath(path,DEV+"Zwl");
        if(!"Display Background".equals(theme))return false;
        return startsPath(path,"dmM")||startsPath(path,"dVD");
    }
    // A flat aNT face with the actual Display Background theme; not generic
    // Grey 5 and not graph strokes or knob colours. Full Grid is excluded.
    static boolean customDisplayPath(int panel,String theme,long width,long height,String... path){
        return ("Display Background".equals(theme)||graphDisplayTheme(theme,path))&&deviceFacePath(panel,width,height,path);
    }
    static boolean graphDisplayTheme(String theme,String... path){
        return (startsPath(path,"aQy")||startsPath(path,"aSV"))&&("Display Background".equals(theme)||"Grey 0".equals(theme));
    }
    static boolean mixerDisplayScope(long width,long height,String... path){
        return width>=8&&width<=512&&height>=8&&height<=2048&&(startsPath(path,"aQy")||startsPath(path,"aSV"))
            &&orderedPath(path,DEV+"HaL","dRZ","bCR","bws","aYw");
    }
    // LQt.YXc constructs a separate Display Background list wrapper with
    // fixed structural ancestry. Row text, controls and selection stay stock.
    static boolean nestedListPath(int panel,String theme,long width,long height,String... path){
        return "Display Background".equals(theme)&&width>=16&&height>=16&&deviceFacePath(panel,width,height,path)
            &&startsPath(path,"dmM","dmM","dVD","dmM","dVD",DEV+"LQt");
    }
    static boolean deviceMeterPath(long width,long height,String style,String... path){
        if(!startsPath(path,"aEz")||width<1||height<2||width>128||height>2048)return false;
        return (("aEE".equals(style)||"aEF".equals(style))&&(orderedPath(path,"ave",DEV+"Ozp","aYi")||(width<=48&&height<=128&&(nestedFxMeterPainterPath(path)||layerControlPath(path)&&containsPath(path,"ave")))))
            ||("aTe".equals(style)&&orderedPath(path,"aTe",DEV+"S1I",DEV+"Ozp","aYi"));
    }
    static boolean compactDeviceMeterRail(int panel,String theme,long width,long height,String... path){
        return panel==3&&"Display Background".equals(theme)&&width>=3&&width<=32&&height>=48&&height<=256
            &&startsPath(path,"dmM","aTe","aOZ","aOH")&&deviceFacePath(3,Math.max(8,width),height,path)
            &&orderedPath(path,"dVS","dng",DEV+"cHc","aPV")&&!containsPath(path,"auw");
    }
    static boolean deviceMeterBackingPath(String theme,long width,long height,boolean direct,String... path){
        return "Display Background".equals(theme)&&startsPath(path,"dmM")&&width>=1&&width<=128&&height>=2&&height<=2048
            &&(direct||containsPath(path,"ave"))&&orderedPath(path,DEV+"Ozp","aYi");
    }
    static boolean inspectorFillerPath(int panel,String theme,long width,long height,String... path){
        return panel==2&&"Grey 3".equals(theme)&&width>=64&&width<=1024&&height>=32&&height<=8192
            &&(startsPath(path,"dRZ","dVG","aYt","dsu")||orderedPath(path,"dRZ","aNB","aXN"));
    }
    // Dev87: exact upper palette wrappers, not the module tiles inside them.
    static boolean structuralPrefixTo(String[] path,String... owner){
        for(String t:path){
            for(String target:owner)if(t.equals(target))return true;
            if(!t.equals("dmM")&&!t.equals("dVD")&&!t.equals("dRZ")&&!t.equals("doz")&&!t.equals("dTa")&&!t.equals("dVG")&&!t.equals("dVS")&&!t.equals("dSl"))return false;
        }
        return false;
    }
    static boolean gridUpperPath(String theme,long width,long height,String... path){
        return "The Grid (background)".equals(theme)&&width>=16&&width<=32768&&height>=12&&height<=512
            &&containsPath(path,DEV+"hPR")&&!containsPath(path,"aYi")
            &&structuralPrefixTo(path,DEV+"jLe",DEV+"qz2")
            &&(orderedPath(path,DEV+"jLe",DEV+"hPR")||orderedPath(path,DEV+"qz2",DEV+"hPR"));
    }
    // Xjk builds dSl.Bip() and explicitly assigns Grey 0 to its backing.
    // Scope to the container's own backing, excluding channel rows/controls.
    static boolean nestedContainerPath(int panel,String theme,long width,long height,String... path){
        return "Grey 0".equals(theme)&&width>=16&&height>=32&&deviceFacePath(panel,width,height,path)
            &&startsPath(path,"dmM")&&(
                nestedOwnerPath(path,DEV+"fH1")||nestedOwnerPath(path,DEV+"VyS")||nestedOwnerPath(path,DEV+"YuS")
                ||nestedOwnerPath(path,DEV+"j3")||nestedOwnerPath(path,DEV+"uKa"));
    }
    static boolean deviceListRoot(String... p){
        return !containsPath(p,DEV+"hPR")&&(orderedPath(p,DEV+"Ozp","aYi")
            ||orderedPath(p,DEV+"Msg",DEV+"H3Y","aYi"));
    }
    static boolean selectorListBackingPath(int panel,String theme,long w,long h,String... p){
        if(panel!=3||w<24||w>2048||h<12||h>2048||!deviceListRoot(p))return false;
        if(!("Grey 0".equals(theme)||"Grey 3".equals(theme)||"Grey 4".equals(theme)||"Grey 5".equals(theme)
            ||"Grey 6".equals(theme)||"Grey 2".equals(theme)||"Display Background".equals(theme)))return false;
        if(("Grey 4".equals(theme)||"Grey 6".equals(theme)||"Grey 5".equals(theme)||"Grey 3".equals(theme)||"Grey 0".equals(theme))
            &&layerRowPath(panel,theme,w,h,p))return true;
        // Actual nested FX-track row backing from the Dev 13 scan.
        if("Grey 5".equals(theme)&&h<=48&&startsPath(p,"dmM","dVD",DEV+"Ajq","dVP","dVD","doz","dRZ",DEV+"hMK")
            &&orderedPath(p,"bBN","dTa","dmM","dSl","dVa",DEV+"Msg",DEV+"H3Y","aYi"))return true;
        if(!startsAny(p,"dmM","dVD","dSl","dTa","dVP"))return false;
        // LQt.YXc constructs a dmM face (CDr / Display Background) and its
        // parent frame separately; allow only layout wrappers leading to LQt.
        if(("Display Background".equals(theme)||"Grey 3".equals(theme)||"Grey 5".equals(theme))
            &&startsPath(p,"dmM")&&selectorBackingPrefix(p,DEV+"LQt"))return true;
        // KdV constructor sets Grey 2 on its direct dVD content strip.
        if("Grey 2".equals(theme))return h<=128&&startsPath(p,"dVD",DEV+"KdV");
        if(startsAny(p,"dVP"))p=java.util.Arrays.copyOfRange(p,1,p.length);
        return selectorBackingPrefix(p,DEV+"Xjk",DEV+"YuS",DEV+"j3",DEV+"fH1",DEV+"VyS",DEV+"uKa",DEV+"LQt")
            ||startsPath(p,"dmM","dVD","dmM","dVD","dmM","dng",DEV+"KdV")&&h<=128
            ||startsPath(p,"dmM","dSl","dVa")&&orderedPath(p,DEV+"Msg",DEV+"H3Y","aYi");
    }
    static boolean selectorBackingPrefix(String[] path,String... owners){
        for(int i=0;i<Math.min(12,path.length);i++){
            String t=path[i];
            for(String owner:owners)if(t.equals(owner))return true;
            switch(t){case "dmM","dVD","dSl","dTa","dVP","dVa","dVS","dVG","dRZ","dng","dmP","doz","dXc","dWW"->{} default->{return false;}}
        }
        return false;
    }
    static boolean selectorScrollBackingPath(String theme,long w,long h,boolean exactBacking,boolean selectorAncestor,boolean grid){
        return exactBacking&&selectorAncestor&&!grid&&"Grey 0".equals(theme)&&w>=24&&w<=8192&&h>=12&&h<=8192;
    }
    private static boolean selectorScrollBacking(duh w,String theme){
        if(!"Grey 0".equals(theme)||w.getClass()!=dmM.class)return false;
        boolean exact=false,selector=false,grid=false;
        int depth=0;
        for(duh q=w.xxo();q!=null&&depth++<64;q=q.xxo()){
            if(q instanceof dSl scroll&&scroll.Bip()==w)exact=true;
            if(exact&&q instanceof Xjk)selector=true;
            if(widgetType(q).equals(DEV+"hPR"))grid=true;
            if(q instanceof aCe)break;
        }
        return selectorScrollBackingPath(theme,w.SLz(),w.skO(),exact,selector,grid);
    }
    // q3x.v33(cby) constructs dmM / dVD / bhl for the actual sidechain selector.
    static boolean sidechainBackingPath(int panel,String theme,long w,long h,String... p){
        return panel==3&&w>=24&&w<=1024&&h>=16&&h<=1024&&detailColor(theme)
            &&orderedPath(p,DEV+"q3x",DEV+"Ozp","aYi")&&!containsPath(p,DEV+"hPR")
            &&(startsPath(p,DEV+"q3x")||startsAny(p,"dmM","dVD","dVS","dSl","doz")&&structuralPrefixTo(p,DEV+"q3x"));
    }
    private static boolean nestedOwnerPath(String[] path,String owner){
        return orderedPath(path,"dmM","dSl",owner)&&structuralPrefixTo(path,owner);
    }
    static boolean deviceInspectorPath(int panel,String theme,long width,long height,String... path){
        if(panel!=2||width<64||width>1024||height<64||height>8192)return false;
        if(!("Grey 0".equals(theme)||"Grey 1".equals(theme)||"Grey 2".equals(theme)||"Grey 3".equals(theme)||"Display Background".equals(theme)))return false;
        if(!(startsPath(path,"dmM")||startsPath(path,"dVD")||startsPath(path,"dRZ")||startsPath(path,"doz")||startsPath(path,"dSl")||startsPath(path,"dmP")||startsPath(path,"dXo")||startsPath(path,"dWx")||startsPath(path,DEV+"jXb")||startsPath(path,DEV+"WQn")))return false;
        if("Display Background".equals(theme)&&!startsAny(path,"dRZ","doz","dSl"))return false;
        int first=0;
        if(startsPath(path,DEV+"jXb")||startsPath(path,DEV+"WQn")||startsPath(path,"dXo")||startsPath(path,"dWx")||startsPath(path,"dmP"))first=1;
        String[] tail=java.util.Arrays.copyOfRange(path,first,path.length);
        return (selectorBackingPrefix(tail,"aIJ","aJK","aJO")||orderedPath(path,DEV+"jXb","aIJ","aXN")||orderedPath(path,DEV+"WQn","aIJ","aXN"))
            &&(orderedPath(path,"aIJ","aXN")||orderedPath(path,"aJK","aXN")||orderedPath(path,"aJO","aXN"));
    }
    // A selected device/module can be wrapped by the aXN selection host.
    // In that case the backing lies above the selected item, not below it.
    private static boolean containsSelectedDeviceInspector(duh w,int depth){
        if(w==null||depth<0)return false;
        String t=widgetType(w);
        if(t.equals("aIJ")||t.equals("aJK")||t.equals("aJO"))return true;
        if(!t.equals("aXN")&&!layout(t)&&!t.equals("dRZ")&&!t.equals("aYt")&&!t.equals("dTa")&&!t.equals("dWW")&&!t.equals("dXc")&&!t.equals("dVS"))return false;
        if(w.dez()>20)return false;
        for(int i=0;i<w.dez();i++)if(containsSelectedDeviceInspector(w.n_(i),depth-1))return true;
        return false;
    }
    static boolean deviceInspectorHostPath(String theme,long width,long height,String... path){
        if(width<64||width>1024||height<64||height>8192)return false;
        if(!("Grey 0".equals(theme)||"Grey 1".equals(theme)||"Grey 2".equals(theme)||"Grey 3".equals(theme)||"Display Background".equals(theme)))return false;
        return startsPath(path,"aXN")||startsPath(path,"dmP","dVD","aXN")||startsPath(path,"dVD","aXN")
            ||startsPath(path,"dRZ","dmP","dVD","aXN")||startsPath(path,"dmM","dmP","dVD","aXN")||startsPath(path,"doz","dmP","dVD","aXN");
    }
    static boolean compactSlotPath(int panel,String theme,long width,long height,String... path){
        // aUXX constructs auw with expanded=false; auw builds an embedded aPV module.
        return width>=32&&width<=512&&height>=32&&height<=512&&deviceFacePath(panel,width,height,path)
            &&("Display Background".equals(theme)||greyTheme(theme,5))
            &&startsPath(path,"aOZ")&&orderedPath(path,"aOZ","aPV","auw",DEV+"S1I",DEV+"Ozp","aYi");
    }
    static boolean deviceValuePath(int panel,String theme,long width,long height,String... path){
        return width>=8&&width<=256&&height>=8&&height<=48&&startsPath(path,"dMY")
            &&("Display Background".equals(theme)||"Grey 0".equals(theme)||"Grey 3".equals(theme))&&deviceFacePath(panel,width,height,path);
    }
    /** Numbers whose digits are dragged one by one, such as the FM-4 ratios, are their own widget with their own painter. */
    static boolean digitFieldPath(String theme,long width,long height,String... path){
        return deviceValuesEnabled()&&width>=8&&width<=256&&height>=8&&height<=64&&startsPath(path,"dMN")&&detailColor(theme)&&!containsPath(path,DEV+"hPR");
    }
    static boolean deviceSlotsEnabled(){return darkTest()&&GlassState.deviceEnabled()&&GlassState.deviceSlots()&&GlassState.deviceOpacity()<100d;}
    static boolean deviceValuesEnabled(){return darkTest()&&GlassState.deviceEnabled()&&GlassState.deviceValues()&&GlassState.deviceOpacity()<100d;}
    static boolean volumeValuePath(int panel,String theme,long width,long height,String... path){
        return (panel==2||panel==5)&&width>=12&&width<=512&&height>=8&&height<=64&&detailColor(theme)
            &&startsPath(path,"dMY","aoz")&&orderedPath(path,"dVD","dmM","dVD","dmM","dmM","bDF");
    }
    static boolean arrangerNumericPath(int panel,String theme,long w,long h,String... p){
        return panel==4&&"Grey 3".equals(theme)&&w>=24&&w<=512&&h>=8&&h<=48
            &&(startsPath(p,"dMY","aoz","dVp","dVD","dVD","dmM","btx","dWI","dVD","dng","btK")
                ||GlassState.beta3Details()&&startsPath(p,"dMY","aoz","dVp","dVD","dVD","dmM","btx","btg","dng","dWI","dVD","dVD","dmX"))&&headerPath(p);
    }
    private static boolean arrangerVolumePolishEnabled(){
        return darkTest()&&GlassState.arrangerVolumePolish()&&GlassState.arrangerEnabled()
            &&GlassState.trackVolume()&&GlassState.controlPolish()&&GlassState.arrangerOpacity()<100;
    }
    private static boolean arrangerNumberWidget(duh w){
        if(w.getClass()!=dMY.class||!arrangerVolumePolishEnabled())return false;
        Region r=region(w);
        return r!=null&&arrangerNumericPath(r.panel(),"Grey 3",w.SLz(),w.skO(),compactPath(w));
    }
    // Match the exact current track-header surface, including its selected or
    // normal hierarchy opacity. No change to the stock volume fill or bounds.
    static float selectedTrackAlpha(float a){return a+(1-a)*.35f;}
    private static Ieo arrangerVolumeSurround(duh w){
        if(!arrangerVolumePolishEnabled()||!GlassState.arrangerRows())return null;
        return arrangerHeaderSurround(w);
    }
    static boolean arrangerStripGroupPath(long width,long height,String... p){
        return width>=24&&width<=256&&height>=10&&height<=32
            &&startsPath(p,"dWx","dVp","dVD","dVD","dmM","btx")&&headerPath(p);
    }
    private static Ieo arrangerHeaderSurround(duh w){
        if(!darkTest()||!GlassState.arrangerEnabled()||!GlassState.arrangerRows()||GlassState.arrangerOpacity()>=100)return null;
        for(duh q=w;q!=null;q=q.xxo()){
            if(q.getClass()!=btx.class&&(!GlassState.beta3Details()||q.getClass()!=btg.class))continue;
            eeC theme=q.SCN();if(theme==null)theme=q.HIc();if(theme==null)continue;
            int role=trackRowLayer(q,String.valueOf(theme.IFc()));if(role!=-2&&role!=-3)continue;
            Ieo stock=theme.v33(q);if(!neutralLauncherColor(stock))return null;
            Ieo c=launcherTint(stock,true);
            if(role==-3){float a=c.FHv();return new Ieo(stock.jaQ(),stock.EwU(),stock.qKA(),selectedTrackAlpha(a));}
            return hierarchySurface(new Pending(stock,4,q,role),c);
        }
        return null;
    }
    private record NumberBacking(duh widget,Ieo original,int panel) {}
    private static final ThreadLocal<NumberBacking> numberBacking=new Slot<>();
    private static final ThreadLocal<duh> arrangerNumericOutline=new Slot<>();
    // dMY.v33: resolve the original background color, then replace only
    // the immediately following dxQ shape fill. Modulation, text, outline
    // and editing remain in the original painter with its original state.
    public static Ieo numberFieldColor(eeC theme,duh widget){
        Ieo color=numberFieldColorByRule(theme,widget);
        if(numberBacking.get()==null&&!Surfaces.shapeReady())Surfaces.gapShape(theme,color,widget);
        return color;
    }
    private static Ieo numberFieldColorByRule(eeC theme,duh widget){
        numberBacking.remove();
        arrangerNumericOutline.remove();
        Ieo original=theme.v33(widget);
        if(GlassState.opacityScan())WidgetInspector.observe(widget,theme,original,"numeric field");
        if(Surfaces.beginShape(theme,original,widget))return original;
        original=Surfaces.warm(original,widget);
        if(darkTest()&&extraBackingEnabled(72)&&neutralLauncherColor(original)&&widget.SLz()>=48&&widget.skO()<=32&&region(widget)==null){
            String[] path=compactPath(widget);
            if(containsPath(path,"cGS")&&dashboardSurface(String.valueOf(theme.IFc()),widget.SLz(),widget.skO(),path)==72){
                numberBacking.set(new NumberBacking(widget,original,1));return original;
            }
        }
        if(!deviceValuesEnabled()&&!GlassState.stripFrames()&&!extraBackingEnabled(64)&&!arrangerVolumePolishEnabled()&&!GlassState.widgetInspector()&&!GlassState.opacityScan())return original;
        try{
            Region r=region(widget);
            if(r==null||!neutralLauncherColor(original))return original;
            int panel=r.panel();
            String name=String.valueOf(theme.IFc());
            if(panel==4&&arrangerVolumePolishEnabled()&&arrangerNumericPath(panel,name,widget.SLz(),widget.skO(),compactPath(widget))){
                numberBacking.set(new NumberBacking(widget,original,panel));return original;
            }
            if(panel==3){
                if(!deviceValuePath(panel,name,widget.SLz(),widget.skO(),compactPath(widget)))return original;
            }else if(panel==2&&extraBackingEnabled(64)&&detailColor(name)&&inspectorCompactPath(panel,widget.SLz(),widget.skO(),compactPath(widget))){
                numberBacking.set(new NumberBacking(widget,original,panel));return original;
            }else if(!GlassState.stripFrames()||!volumeValuePath(panel,name,widget.SLz(),widget.skO(),compactPath(widget)))return original;
            if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.observe(widget,theme,original,panel==3?"device numeric background lookup":"volume header lookup");
            if(panel==3?deviceValuesEnabled():extraBackingEnabled(panel==2?59:60))numberBacking.set(new NumberBacking(widget,original,panel));
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("device-value-color-error"))GlassState.log("Device numeric lookup fallback: "+e);}}
        return original;
    }
    @SuppressWarnings("rawtypes")
    public static void paintNumberBacking(dxQ shape,rxJ g,double x,double y,double w,double h,java.util.EnumSet states){
        NumberBacking p=numberBacking.get();numberBacking.remove();
        if(Surfaces.fillShape(g,x,y,w,h,()->shape.TUp(g,x,y,w,h,states)))return;
        if(p==null||!(p.panel()==1?extraBackingEnabled(72):p.panel()==4?arrangerVolumePolishEnabled():p.panel()==3?deviceValuesEnabled():extraBackingEnabled(p.panel()==2?59:60)||(p.panel()==2&&extraBackingEnabled(64)))){shape.TUp(g,x,y,w,h,states);return;}
        boolean saved=false,filled=false;
        try{
            if(safeStockRect(x,y,w,h,p.widget().SLz(),p.widget().skO())&&safeLauncherBounds(p.widget(),g)){
                Ieo c=p.original();
                Ieo alpha=p.panel()==1?roleTint(c,1,72):p.panel()==4?new Ieo(.065f,.067f,.075f,(float)Math.min(1,GlassState.arrangerOpacity()/100+.12)):detailTint(c,p.panel());
                if(p.panel()==2&&extraBackingEnabled(64)&&inspectorCompactPath(2,p.widget().SLz(),p.widget().skO(),compactPath(p.widget())))
                    alpha=inspectorFieldTint(c);
                g.AxB();saved=true;
                if(p.panel()==4){
                    ERB dirty=g.ns_().jaQ(0,0,p.widget().SLz(),p.widget().skO());
                    Ieo outside=arrangerVolumeSurround(p.widget());
                    if(outside==null)outside=launcherTint(c,true);
                    if(safeStockRect(dirty.cSc(),dirty.cPL(),dirty.FSQ(),dirty.zeN(),p.widget().SLz(),p.widget().skO()))
                        fillGlassPath(g,dirty.cSc(),dirty.cPL(),dirty.FSQ(),dirty.zeN(),outside,false);
                    g.v33(KGE.valueOf("SOURCE"));g.TUp(glassTone(alpha));g.NKN();
                    g.v33(x,y,w,h,arrangerVolumeRadius(w,h),java.util.EnumSet.allOf(bgM.class));g.FSQ();
                    arrangerNumericOutline.set(p.widget());
                }else{g.v33(KGE.valueOf("SOURCE"));g.YLV(glassTone(alpha));shape.TUp(g,x,y,w,h,states);}
                filled=true;
                detailApplied(p.widget(),p.panel()==4?"Arranger volume numeric backing":p.panel()==3?"Device numeric backing":p.panel()==2?"Inspector numeric backing":"Strip volume readout",alpha);
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("device-value-fill-error"))GlassState.log("Device numeric background fallback: "+e);}}
        finally{if(saved)g.LHs();}
        if(!filled)shape.TUp(g,x,y,w,h,states);
    }
    @SuppressWarnings("rawtypes")
    public static void paintArrangerNumericOutline(dxQ shape,rxJ g,duh widget,double x,double y,double w,double h,java.util.EnumSet states){
        duh painted=arrangerNumericOutline.get();arrangerNumericOutline.remove();
        try{
            if(painted==widget&&arrangerNumberWidget(widget)&&safeStockRect(x,y,w,h,widget.SLz(),widget.skO()))return;
        }catch(RuntimeException|AssertionError|LinkageError ignored){}
        shape.TUp(g,widget,x,y,w,h,states);
    }
    // Dev.88. These are control backgrounds, never the glyph, value or signal.
    static boolean detailColor(String s){
        return switch(s){
            case "Display Background","Field background","Grey Display Background","Grey 0","Grey 1","Grey 2","Grey 3","Grey 4","Grey 5"->true;
            default->false;
        };
    }
    static boolean remotePath(int panel,String theme,long w,long h,String... p){
        if(panel!=3||w<60||w>1024||h<16||h>512||!startsPath(p,"dmM")||containsPath(p,DEV+"hPR")
            ||!orderedPath(p,DEV+"HDN",DEV+"VqW",DEV+"Ozp","aYi"))return false;
        return ("Grey 4".equals(theme)&&orderedPath(p,"dmM",DEV+"cHc",DEV+"HDN"))
            ||("Grey 3".equals(theme)&&startsPath(p,"dmM",DEV+"XFM"));
    }
    static boolean browserTabsPath(int panel,String theme,long w,long h,boolean hasTabs,String... p){
        if(panel!=1||w<24||w>8192||h<10||h>8192||!containsPath(p,"cFv"))return false;
        return (hasTabs&&startsPath(p,"dVD")&&"Grey 3".equals(theme))
            ||(h<=128&&startsPath(p,"dmM")&&containsPath(p,"cBd")&&detailColor(theme));
    }
    private static boolean tabGroup(duh w){
        // cCk builds dVD -> dmM -> dWf -> cBd. Only visit the tab strip.
        for(int i=0;i<Math.min(3,w.dez());i++){
            duh q=w.n_(i);
            if(q instanceof dmM&&q.dez()==1)q=q.n_(0);
            if(q instanceof dWf)return true;
        }
        return false;
    }
    static boolean inspectorChainRowPath(int panel,String theme,long w,long h,String... p){
        return panel==2&&("Grey 5".equals(theme)||"Grey 6".equals(theme))
            &&w>=24&&w<=1024&&h>=9&&h<=64
            &&(startsPath(p,DEV+"AWy","dVP","dVD",DEV+"HaL","dRZ","bCR")
                ||startsPath(p,DEV+"DXq","dVP","dVD",DEV+"HaL","dRZ","bCR"))
            &&(orderedPath(p,"bCR","aIG","aXN")||orderedPath(p,"bCR","aNB","aXN")||orderedPath(p,"bCR","aIJ","aXN")||orderedPath(p,"bCR","aFS","aXN"))
            &&!containsPath(p,"aYw")&&!containsPath(p,"aYi");
    }
    private static boolean inspectorChainRowsEnabled(){
        return darkTest()&&GlassState.inspectorEnabled()&&GlassState.inspectorChainRows()&&GlassState.inspectorOpacity()<100;
    }
    private static void paintInspectorChainRow(duh w,rxJ g){
        if(!inspectorChainRowsEnabled()||w.SLz()<24||w.SLz()>1024||w.skO()<9||w.skO()>64)return;
        Region r=region(w);
        if(r==null||r.panel()!=2)return;
        eeC theme=w.SCN();if(theme==null)theme=w.HIc();if(theme==null)return;
        String name=String.valueOf(theme.IFc());
        if(!inspectorChainRowPath(2,name,w.SLz(),w.skO(),compactPath(w)))return;
        Ieo original=theme.v33(w);if(!neutralLauncherColor(original))return;
        Ieo tint=inspectorTint(original);
        if("Grey 6".equals(name))tint=new Ieo(tint.jaQ(),tint.EwU(),tint.qKA(),tint.FHv()+(1-tint.FHv())*.20f);
        ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
        if(!safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO()))return;
        g.AxB();try{fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),tint,false);}finally{g.LHs();}
        detailApplied(w,"Inspector device-chain row",tint);
    }
    static boolean mixerRowPath(int panel,String theme,long w,long h,String... p){
        return panel==5&&"Grey 5".equals(theme)&&w>=24&&w<=1024&&h>=9&&h<=64
            &&(startsPath(p,DEV+"AWy")||startsPath(p,DEV+"DXq"))
            &&orderedPath(p,DEV+"HaL","dRZ","bCR","bws","aYw");
    }
    static boolean stripPath(int panel,String theme,long w,long h,String... p){
        return (panel==2||panel==5)&&("Display Background".equals(theme)||"Grey 3".equals(theme))
            &&w>=16&&w<=1024&&h>=8&&h<=8192&&startsPath(p,"dmM","dVD","dmM","dmM","bDF");
    }
    static boolean stripPanPath(int panel,long w,long h,boolean pan,String... p){
        return pan&&(panel==2||panel==5)&&w>=12&&w<=1024&&h>=6&&h<=80
            &&startsPath(p,"dMn","aoD","dmM","dVD")&&containsPath(p,"bDF");
    }
    // Launcher Clip section appears under both the normal and stacked Inspector.
    // Its name has an outer rectangle and an inner text field. The clip icon
    // and palette swatches are children and must retain their own colors.
    static boolean launcherFieldPath(int panel,long w,long h,String... p){
        if(panel!=2||w<24||w>1024||h<8||h>64||containsPath(p,"aYi"))return false;
        int i;
        if(startsPath(p,"dVD","dVD","dmM","dVD"))i=4;
        else if(startsPath(p,"dmM","ecx","dVD","dVD","dmM","dVD"))i=6;
        else if(startsPath(p,"dmM","ecx","dVD","dVD","dVD","dmM","dVD","dmM","dVD"))i=9;
        else if(startsPath(p,"dMY","dVD","dVD","dVD","dmM","dVD","dmM","dVD"))i=8;
        else return false;
        return startsPathAt(p,i,"aJt","dVS","dVD","aMe","dmP","dVD","aXN")
            ||startsPathAt(p,i,"aJt","dVS","dVD","aLB","dmP","dVD","aXN");
    }
    static boolean inspectorCompactPath(int panel,long w,long h,String... p){
        return panel==2&&w>=8&&w<=512&&h>=8&&h<=48&&!containsPath(p,DEV+"hPR")
            &&(launcherFieldPath(panel,w,h,p)||orderedPath(p,"aIJ","aXN")||orderedPath(p,"aJK","aXN")||orderedPath(p,"aJO","aXN")
            ||orderedPath(p,"aNB","aXN")||orderedPath(p,"aFS","aXN")||inspectorEventFieldPath(panel,w,h,p));
    }
    static boolean inspectorEventFieldPath(int panel,long w,long h,String... p){
        return panel==2&&w>=8&&w<=512&&h>=8&&h<=48
            &&orderedPath(p,"aKU","dmP","dVD","aXN")&&!containsPath(p,"aYi")&&!containsPath(p,DEV+"hPR")
            &&(startsAny(p,"dMY","dMN","dBc","aNM")
                ||startsPath(p,"dmM","aKH","dWn")||startsPath(p,"dmM","dWn")
                ||startsPath(p,"dAH","dVP","dAK"));
    }
    static float inspectorFieldAlpha(double percent){
        double a=Math.max(0,Math.min(100,percent))/100;
        return (float)(a+.24*(1-a));
    }
    private static Ieo inspectorFieldTint(Ieo stock){
        return controlTint(new Ieo(stock.jaQ(),stock.EwU(),stock.qKA(),inspectorFieldAlpha(GlassState.inspectorOpacity())));
    }
    // Keep the search/name editor distinct from its surround and the color swatches.
    static int sceneInspectorRole(int panel,String theme,long width,long height,String... path){
        if(panel!=2||width<32||width>2048||height<8||height>192||!orderedPath(path,"aLB","dmP","dVD","aXN"))return 0;
        if("Grey 3".equals(theme)&&height<=96&&startsPath(path,"dmM","dVD","dmM","dVD","aLB"))return 62;
        if(!"Display Background".equals(theme))return 0;
        if(height<=96&&startsPath(path,"dmM","ecx","dVD","dmM","dVD","dmM","dVD","aLB"))return 64;
        if(startsPath(path,"dmM","cGd","dVD","dmM","dVD","aLB"))return 62;
        return 0;
    }
    static boolean inspectorTextBackingPath(int panel,String theme,long w,long h,String... p){
        if(!"Display Background".equals(theme))return false;
        if(startsPath(p,"dmM","ecx")&&(inspectorCompactPath(panel,w,h,p)||sceneInspectorRole(panel,theme,w,h,p)==64))return true;
        if(startsPath(p,"dmM")&&inspectorEventFieldPath(panel,w,h,p))return true;
        return layerInspectorBackingPath(panel,theme,w,h,p);
    }
    static boolean layerInspectorBackingPath(int panel,String theme,long w,long h,String... p){
        return panel==2&&"Display Background".equals(theme)&&w>=32&&w<=512&&h>=12&&h<=96
            &&((orderedPath(p,"aIG","aXN")&&(startsPath(p,"dmM","ecx","dVD","dmM","dVD","aIG")
                ||startsPath(p,"dmM","cGd","dVD","dmM","dVD","aIG")))
            ||(orderedPath(p,"aFS","aXN")&&(startsPath(p,"dVD","dVD","dmM","dVD","aFS")
                ||startsPath(p,"dmM","cGd","dVD","dmM","dVD","aFS")
                ||startsPath(p,"dmM","ecx","dVD","dVD","dmM","dVD","aFS")))
            ||(orderedPath(p,"aNB","aXN")&&startsPath(p,"dmM","cGd","dVD","dmM","dVD","aNB")));
    }
    static boolean stripButtonPath(int panel,long w,long h,String... p){
        if(w<12||w>(panel==4?64:256)||h<10||h>30||!containsPath(p,"dWx"))return false;
        if(!startsPath(p,"dzk")&&!startsPath(p,"dyX"))return false;
        return panel==4&&headerPath(p)&&orderedPath(p,"dWx","dVp","btx")
            ||(panel==2||panel==5)&&orderedPath(p,"dWx","bDF");
    }
    static long adaptiveFaderWidth(long width,long stock){
        if(stock<=0||stock>256||width<1||width>2048)return stock;
        return Math.max(stock,width-2*stock);
    }
    public static long adaptiveMixerFaderScale(aqm w,long logical){
        long stock=w.cSc(logical);
        if(logical!=32||!darkTest()||!GlassState.mixerEnabled()||!GlassState.adaptiveMixerFaders())return stock;
        try{
            Region r=region(w);
            if(r!=null&&r.panel()==5&&adaptiveFaderPath(r.panel(),w.SLz(),w.skO(),compactPath(w))){
                long result=adaptiveFaderWidth(w.SLz(),stock);
                if(result!=stock){if(GlassState.detailedLog()&&GlassState.claimLog("adaptive-mixer-fader"))GlassState.log("Adaptive mixer fader layout active");}
                return result;
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("adaptive-fader-fallback"))GlassState.log("Adaptive mixer fader fallback: "+e);}}
        return stock;
    }
    static boolean adaptiveFaderPath(int panel,long w,long h,String... p){
        return panel==5&&w>=20&&w<=2048&&h>=40&&h<=4096
            &&startsPath(p,"aqm","aqj","dmM","dVD")&&containsPath(p,"bDF")
            &&containsPath(p,"aYw");
    }
    static boolean verticalFaderPath(int panel,long w,long h,String... p){
        return (panel==2||panel==5)&&w>=20&&w<=256&&h>=40&&h<=4096
            &&startsPath(p,"aqm","aqj","dmM","dVD")&&containsPath(p,"bDF");
    }
    static double buttonRadiusFor(double w,double h,double px,double scale){
        if(!Double.isFinite(w)||!Double.isFinite(h)||!Double.isFinite(px)||!Double.isFinite(scale)||w<=0||h<=0||scale<=0)return 0;
        return Math.min(Math.min(w,h)/2,Math.max(0,Math.min(32,px))*scale);
    }
    static boolean timePath(int panel,String theme,long w,long h,String... p){
        if(panel!=2||!detailColor(theme)||w<24||w>1024||h<10||h>64||containsPath(p,"aIJ")||containsPath(p,"aNB"))return false;
        return (startsPath(p,"bfg")||startsPath(p,"dmM","dVD","dVD"))
            &&orderedPath(p,"dVD","dmM","dmP","dVD","aXN");
    }
    static boolean inspectorBandPath(int panel,String theme,long w,long h,String... p){
        return panel==2&&w>=64&&w<=1024&&h>=20&&h<=128&&detailColor(theme)
            &&(startsPath(p,"aOZ")||startsPath(p,"aNY")||startsPath(p,"dmM")||startsPath(p,"dVD"))
            &&(orderedPath(p,"aPV","aIJ","aXN")||startsPath(p,"aOZ")&&orderedPath(p,"aPV","aJK","aXN"))&&!containsPath(p,DEV+"hPR");
    }
    static boolean eqLabel(String text){
        return text!=null&&("Lo".equalsIgnoreCase(text)||"Hi".equalsIgnoreCase(text)
            ||(text.length()==1&&text.charAt(0)>='1'&&text.charAt(0)<='8'));
    }
    static boolean eqButtonPath(int panel,long w,long h,String... p){
        return w>=10&&w<=52&&h>=9&&h<=36&&deviceFacePath(panel,w,h,p)
            &&(startsPath(p,"dyX")||startsPath(p,"dyD"))
            &&containsPath(p,"aPV")&&!containsPath(p,"auw");
    }
    static boolean midiIdlePath(int panel,long w,long h,double value,String... p){
        return panel==3&&value==0.0&&w>=4&&w<=24&&h==w&&startsPath(p,"dHv","asY")
            &&orderedPath(p,DEV+"riT",DEV+"Ozp","aYi")&&!containsPath(p,DEV+"hPR");
    }
    static boolean deviceCornerPath(int panel,long w,long h,String... p){
        return panel==3&&w>=24&&w<=8192&&h>=48&&h<=1024&&startsPath(p,"dmM",DEV+"VqW",DEV+"Ozp")
            &&containsPath(p,"aYi")&&!containsPath(p,DEV+"hPR");
    }
    static boolean viewportPath(long w,long h,String... p){
        if(w<64||w>1024||h<64||h>8192)return false;
        return startsPath(p,"aYt","dsu")||startsPath(p,"dVG","aYt","dsu")||
            startsPath(p,"dRZ","dVG","aYt","dsu")||startsPath(p,"doz","dRZ","dVG","aYt","dsu");
    }
    static int detailPanel(int role){
        return switch(role){case 55,65,66,72,73,74,75->1;case 49,54,58,59,62,64->2;case 51,57,60->5;default->3;};
    }
    static int rcInspectorRole(int panel,String theme,long w,long h,String... p){
        if(panel!=2||w<8||w>1024||h<6||h>384||!containsPath(p,"aXN")
            ||containsPath(p,"aYi")||containsPath(p,DEV+"hPR"))return 0;
        boolean macro=containsPath(p,"aJK")||containsPath(p,"aIJ")||containsPath(p,"aNB");
        boolean clip=containsPath(p,"aMe");
        if(!macro&&!clip)return 0;
        if("Display Background".equals(theme)&&startsPath(p,"dmM")){
            if(clip&&startsPath(p,"dmM","cGd"))return 62;
            if(macro&&h<=64&&(orderedPath(p,"aOZ","aPV","aXN")||startsPath(p,"dmM","dWx")))return 64;
        }

        if(!"Grey 3".equals(theme))return 0;
        if(startsPath(p,"dmM","dVD","dmM","dVD")&&h<=80)return 62;
        if(macro&&(startsPath(p,"dXo","dWx")||startsPath(p,"dVD","drg","dVG","dXo","dWx")
            ||startsPath(p,DEV+"jXb","drg","dVG","dXo","dWx")
            ||startsPath(p,"dmM","dVD","dmP","dVD","dmM")||startsPath(p,"dmM","dVD","dVS","dVD","dmM")
            ||startsPath(p,"dmM","dXv","dVD","dXj","dWx")))return 62;
        return 0;
    }
    private static int detailRole(duh w,int panel,String t,String theme,long width,long height){
        if(panel==2&&width<=1024&&height<=384&&extraBackingEnabled(62)&&detailColor(theme)
            &&(t.equals("dmM")||t.equals("dVD")||t.equals("dXo")||t.equals(DEV+"jXb"))){
            int role=rcInspectorRole(panel,theme,width,height,compactPath(w));
            if(role!=0)return role==64&&!extraBackingEnabled(64)?62:role;
        }
        if(panel==1&&extraBackingEnabled(55)&&(t.equals("dmM")||t.equals("dVD"))
            &&browserTabsPath(panel,theme,width,height,t.equals("dVD")&&tabGroup(w),compactPath(w)))return 55;
        if(panel==3&&t.equals("dmM")&&width>=60&&height>=16&&("Grey 3".equals(theme)||"Grey 4".equals(theme))&&extraBackingEnabled(56)&&remotePath(panel,theme,width,height,compactPath(w)))return 56;
        if(panel==5&&w instanceof DXq&&extraBackingEnabled(57)
            &&mixerRowPath(panel,theme,width,height,compactPath(w)))return 57;
        if(panel==2&&t.equals("dmM")&&height<=64&&extraBackingEnabled(58)&&timePath(panel,theme,width,height,compactPath(w)))return 58;
        if((panel==2||panel==5)&&t.equals("dmM")&&extraBackingEnabled(panel==2?59:60)&&devicePath(w,"dmM","dVD","dmM","dmM","bDF")
            &&stripPath(panel,theme,width,height,compactPath(w)))return panel==2?59:60;
        if(panel==2&&"Display Background".equals(theme)&&(t.equals("dmM")||t.equals("dVD"))
            &&launcherFieldPath(panel,width,height,compactPath(w))){
            if(GlassState.opacityScan())OpacityScanner.focus(w,"Dev31 launcher name or signature");
            return extraBackingEnabled(64)?64:extraBackingEnabled(62)?62:0;
        }
        if(panel==2&&t.equals("dmM")&&extraBackingEnabled(62)&&("Grey 3".equals(theme)||"Display Background".equals(theme))){
            int scene=sceneInspectorRole(panel,theme,width,height,compactPath(w));
            if(scene!=0){
                if(GlassState.opacityScan())OpacityScanner.focus(w,"Dev28 Scene Inspector "+theme+" role="+scene);
                return scene==64&&!extraBackingEnabled(64)?62:scene;
            }
        }
        if(extraBackingEnabled(64)&&inspectorTextBackingPath(panel,theme,width,height,compactPath(w)))return 64;
        if(panel==2&&extraBackingEnabled(62)&&width>=64&&height>=20&&height<=128&&inspectorBandPath(panel,theme,width,height,compactPath(w)))return 62;
        return 0;
    }
    private static Ieo detailTint(Ieo c,int panel){return glassTone(plainDetailTint(c,panel));}
    private static Ieo plainDetailTint(Ieo c,int panel){
        return new Ieo(c.jaQ(),c.EwU(),c.qKA(),(float)(GlassState.panelOpacity(panel)/100.0));
    }
    private static void detailApplied(duh w,String name,Ieo c){
        if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.applied(w,name+" PATH SOURCE",c);
        String key="dev88:"+name+":"+widgetType(w);
        if(detailSeen.add(key)){if(GlassState.detailedLog()&&GlassState.claimLog(key))GlassState.log(name+" PATH SOURCE: size="+w.SLz()+"x"+w.skO()+" opacity="+c.FHv()*100f+" chain="+chain(w,null));}
    }
    private static final Set<String> detailSeen=ConcurrentHashMap.newKeySet();
    private static boolean detailFill(duh w,rxJ g,Ieo c,int panel,String name){
        if(!neutralLauncherColor(c)||GlassState.panelOpacity(panel)>=100)return false;
        ERB b=g.ns_().jaQ(0,0,w.SLz(),w.skO());
        if(!safeStockRect(b.cSc(),b.cPL(),b.FSQ(),b.zeN(),w.SLz(),w.skO()))return false;
        Ieo tint=detailTint(c,panel);
        g.AxB();
        try{fillGlassPath(g,b.cSc(),b.cPL(),b.FSQ(),b.zeN(),tint,false);}
        finally{g.LHs();}
        detailApplied(w,name,tint);
        return true;
    }
    // Called after the stock backing, before children. Some viewport hosts have
    // no color lookup, and DXq adds an opaque gradient after its inherited fill.
    private static void paintDetailBacking(duh w,rxJ g){
        if(!darkTest())return;
        try{
            if(shortcutChip(w)){paintShortcutChip(w,g);return;}
            if(w.getClass()==dmM.class){paintCompactMeterFrame(w,g);paintArrangerMeterOutline(w,g);}
            if(w.getClass()==dWx.class&&GlassState.controlPolish()
                &&arrangerStripGroupPath(w.SLz(),w.skO(),compactPath(w))){
                Ieo outside=arrangerHeaderSurround(w);
                ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
                if(outside!=null&&safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO())){
                    g.AxB();try{fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),outside,false);}finally{g.LHs();}
                    detailApplied(w,"Arranger track controls row-matched group backing",outside);
                }
            }
            if(w instanceof aXN&&extraBackingEnabled(54)&&containsSelectedDeviceInspector(w,6)&&detailSeen.add("selection-host")){
                {if(GlassState.detailedLog()&&GlassState.claimLog("selection-host"))GlassState.log("Selected device Inspector content size="+w.SLz()+"x"+w.skO()+" chain="+chain(w,null));}
            }
            if(alternateInspectorEnabled()&&(w instanceof aYt||w instanceof dRZ||w.getClass()==doz.class||w.getClass()==dVG.class)){
                eeC t=w.SCN();if(t==null)t=w.HIc();
                if(t!=null){
                    String name=String.valueOf(t.IFc());
                    if(alternateInspectorHostPath(w.SLz(),w.skO(),compactPath(w))&&greyTheme(name,6))
                        detailFill(w,g,t.v33(w),2,"Alternate Inspector outer host");
                    else if(inspectorMappingPath(2,name,w.SLz(),w.skO(),compactPath(w)))
                        detailFill(w,g,t.v33(w),2,"Inspector mapping viewport");
                }
            }
            if((w instanceof aYt||w instanceof dRZ||w.getClass()==doz.class||w.getClass()==dVG.class)
                &&extraBackingEnabled(54)&&inspectorOuterHost(w)&&viewportPath(w.SLz(),w.skO(),compactPath(w))){
                boolean selected=containsSelectedDeviceInspector(w,12);
                String key="viewport:"+widgetType(w)+":"+selected;
                if(detailSeen.add(key)){if(GlassState.detailedLog()&&GlassState.claimLog(key))GlassState.log("Inspector viewport "+widgetType(w)+" selected="+selected+" size="+w.SLz()+"x"+w.skO()+" chain="+chain(w,null));}
                if(selected)detailFill(w,g,w.puN().NC3().v33(w),2,"Device Inspector viewport");
                return;
            }
            int panPanel=panWrapperPanel(w);
            if(panPanel!=0){
                Ieo outside=panPanel==4&&w.n_(0) instanceof aoD s&&s.yWt() instanceof VUL?arrangerVolumeSurround(w):null;
                if(outside==null)outside=panPanel==3?deviceControlSurround(w,w.puN().CDr().v33(w)):surfaceTint(w,panPanel);
                ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
                if(outside!=null&&safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO())){
                    g.AxB();try{fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),outside,false);}finally{g.LHs();}
                    detailApplied(w,"Pan wrapper glass",outside);
                }
            }
            if(w instanceof DXq||w instanceof AWy)paintInspectorChainRow(w,g);
            if(w instanceof DXq&&extraBackingEnabled(57)){
                Region r=region(w);
                eeC t=w.SCN();
                if(t!=null&&r!=null&&mixerRowPath(r.panel(),String.valueOf(t.IFc()),w.SLz(),w.skO(),compactPath(w)))
                    detailFill(w,g,t.v33(w),5,"Mixer device row gradient");
                return;
            }
            if(w.getClass()==dMn.class&&beta3DeviceDetails()&&GlassState.deviceLists()
                &&w.xxo() instanceof aoD layerSlider&&(layerSlider.yWt() instanceof Yep||layerSlider.yWt() instanceof VUL)
                &&layerSlider.aYK()==w&&layerSliderPath(w.SLz(),w.skO(),compactPath(w))){
                Ieo stock=w.puN().CDr().v33(w);
                if(neutralLauncherColor(stock)&&GlassState.deviceOpacity()<100){
                    Ieo tint=deviceControlSurround(w,stock);
                    ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
                    if(tint!=null&&safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO())){
                        g.AxB();try{fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),tint,false);}finally{g.LHs();}
                        detailApplied(w,"Layer slider backing",tint);
                    }
                }
            }
            if(w.getClass()==dMn.class&&GlassState.stripFrames()&&w.xxo() instanceof aoD s&&s.aYK()==w&&s.Iz2().v33()&&s.yWt() instanceof Yep){
                Region r=region(w);
                if(r!=null&&stripPanPath(r.panel(),w.SLz(),w.skO(),true,compactPath(w))&&extraBackingEnabled(r.panel()==2?59:60))
                    if(!paintRoundedStripBacking(w,g,r.panel()))detailFill(w,g,w.puN().CDr().v33(w),r.panel(),"Strip pan track");
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("detail-backing-fallback"))GlassState.log("Detail backing fallback "+e);}}
    }
    // dmM uses a separate shape branch for some frames. dMN (including
    // Time Range bfg) uses the same four-coordinate shape, without states.
    private record DetailShape(duh widget,Ieo color,int role){}
    private static final ThreadLocal<DetailShape> detailShape=new Slot<>();
    public static Ieo detailShapeColor(eeC t,duh w){
        Ieo c=detailShapeColorByRule(t,w);
        DetailShape known=detailShape.get();
        // Role 70 also paints the surround of its rounded corners.
        if((known==null||known.role()!=70)&&(w.getClass()==dmM.class||w instanceof dMN||w instanceof drg)&&Surfaces.beginShape(t,c,w))detailShape.remove();
        else if(known!=null||!(w.getClass()==dmM.class||w instanceof dMN||w instanceof drg)||!Surfaces.gapShape(t,c,w)){
            Surfaces.cancelShape();if(known==null)c=Surfaces.warm(c,w);
        }
        return c;
    }
    private static Ieo detailShapeColorByRule(eeC t,duh w){
        detailShape.remove();
        Ieo c=t.v33(w);
        if(GlassState.opacityScan())WidgetInspector.observe(w,t,c,"shape background");
        if(!darkTest()||!neutralLauncherColor(c))return c;
        try{
            if(w.getClass()!=dmM.class&&!(w instanceof dMN)&&!(w instanceof drg))return c;
            Region r=region(w);
            String name=String.valueOf(t.IFc());
            int newRole=extraBackingRole(w,r,name,c);
            if(newRole>=65||newRole==53||newRole==55){
                detailShape.set(new DetailShape(w,c,newRole));return c;
            }
            if(r==null)return c;
            int role=w instanceof bfg?(extraBackingEnabled(58)&&timePath(r.panel(),name,w.SLz(),w.skO(),compactPath(w))?58:0)
                :w instanceof dMN&&r.panel()==3&&digitFieldPath(name,w.SLz(),w.skO(),compactPath(w))?76
                :w instanceof dMN&&extraBackingEnabled(64)&&detailColor(name)&&inspectorCompactPath(r.panel(),w.SLz(),w.skO(),compactPath(w))?64
                :detailRole(w,r.panel(),widgetType(w),name,w.SLz(),w.skO());
            if(role!=0){
                detailShape.set(new DetailShape(w,c,role));
                if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.observe(w,t,c,extraBackingName(role));
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("shape-lookup"))GlassState.log("Shape lookup fallback "+e);}}
        return c;
    }
    public static void paintDetailShape(dxQ shape,rxJ g,double x,double y,double width,double height){
        DetailShape d=detailShape.get();detailShape.remove();
        if(Surfaces.fillShape(g,x,y,width,height,()->shape.TUp(g,x,y,width,height)))return;
        if(d==null||!extraBackingEnabled(d.role())||!safeStockRect(x,y,width,height,d.widget().SLz(),d.widget().skO())){
            shape.TUp(g,x,y,width,height);return;
        }
        Ieo c=d.role()==66?popupTint(d.color(),d.widget()):roleTint(d.color(),detailPanel(d.role()),d.role());
        c=glassTone(c);
        g.AxB();
        try{
            g.v33(KGE.valueOf("SOURCE"));g.YLV(c);
            if(d.role()==70&&GlassState.controlPolish()){
                Ieo outside=deviceControlSurround(d.widget(),d.color());
                fillGlassPath(g,x,y,width,height,outside,false);
                g.TUp(c);
                double radius=buttonRadiusFor(width,height,GlassState.buttonRadius(),Math.max(1,g.YLV()));
                g.NKN();g.v33(x,y,width,height,radius,widgetCorners(d.widget()));g.FSQ();
            }else shape.TUp(g,x,y,width,height);
        }
        finally{g.LHs();}
        detailApplied(d.widget(),extraBackingName(d.role()),c);
    }
    // dmM.FHv runs after children. Its first pass fills the outside of
    // rounded shapes with a parent's *stock* color. Retint that path only.
    static boolean stripPanWrapperPath(int panel,long w,long h,boolean pan,String... p){
        return pan&&(panel==2||panel==5)&&w>=16&&w<=1024&&h>=8&&h<=80
            &&startsPath(p,"dmM","dVD","dmM","dmM","bDF");
    }
    private static int panWrapperPanel(duh w){
        if(!darkTest()||!GlassState.controlPolish()
            ||w.getClass()!=dmM.class||w.dez()!=1)return 0;
        if(!(w.n_(0) instanceof aoD s)||s.getClass()!=aoD.class||!s.Iz2().v33())return 0;
        Region r=region(w);
        if(r!=null&&r.panel()==4&&GlassState.arrangerEnabled()&&headerPath(compactPath(w))
            &&((s.yWt() instanceof VUL&&GlassState.trackVolume())||(s.yWt() instanceof Yep&&GlassState.trackPan()&&GlassState.controlRoundness()>0))
            &&w.SLz()>=24&&w.SLz()<=514&&w.skO()>=8&&w.skO()<=50)return 4;
        if(r!=null&&r.panel()==3&&beta3DeviceDetails()&&GlassState.deviceLists()
            &&w.SLz()>=8&&w.SLz()<=384&&w.skO()>=4&&w.skO()<=64
            &&(s.yWt() instanceof Yep||s.yWt() instanceof VUL)&&layerControlPath(compactPath(w)))return 3;
        if(!(s.yWt() instanceof Yep)||GlassState.controlRoundness()<=0)return 0;
        return r!=null&&stripPanWrapperPath(r.panel(),w.SLz(),w.skO(),true,compactPath(w))
            &&extraBackingEnabled(r.panel()==2?59:60)?r.panel():0;
    }
    private static Ieo deviceControlSurround(duh w,Ieo fallback){
        Ieo behind=Surfaces.behind(w);if(behind!=null)return behind;
        Ieo c=w.Tlk();if(!neutralLauncherColor(c))c=fallback;
        float alpha=(float)(GlassState.deviceOpacity()/100);
        if(GlassState.effectiveTint()==2)return new Ieo((float)(GlassState.effectiveRed()/255),(float)(GlassState.effectiveGreen()/255),(float)(GlassState.effectiveBlue()/255),alpha);
        return GlassState.effectiveTint()==0?new Ieo(c.jaQ(),c.EwU(),c.qKA(),alpha):new Ieo(.08f,.08f,.09f,alpha);
    }
    static int compactRoutingOrIndexPath(String theme,long w,long h,String... p){
        if(w<16||w>384||h<8||h>48||!detailColor(theme)||containsPath(p,DEV+"hPR"))return 0;
        if(startsPath(p,"dmM","dVD","bCF")&&headerPath(p))return 4;
        if(!deviceListRoot(p)||containsPath(p,DEV+"KdV")||containsPath(p,DEV+"lYK")||containsPath(p,DEV+"Ajq"))return 0;
        if(selectorIndexPath(theme,w,h,p))return 3;
        if(!("Display Background".equals(theme)||"Grey 0".equals(theme)||"Grey 1".equals(theme)||"Field background".equals(theme)))return 0;
        if(startsAny(p,"dmM","dMN","dMY","dBc","dHv","dKn","asN")
            &&(containsPath(p,DEV+"VyS")||containsPath(p,DEV+"j3")||containsPath(p,DEV+"YuS")||containsPath(p,DEV+"Xjk")))return 3;
        return 0;
    }
    static boolean selectorIndexPath(String theme,long w,long h,String... p){
        return "Grey 3".equals(theme)&&w>=32&&w<=384&&h>=12&&h<=48
            &&startsPath(p,"dmM","dWx","dVD","aQS","aOZ","dVS","dng",DEV+"cHc","aPV")
            &&deviceListRoot(p);
    }
    private static int compactRoutingOrIndexPanel(duh w){
        if(!darkTest()||!GlassState.controlPolish()||w.SLz()>384||w.skO()>48)return 0;
        if(!(w instanceof dmM||w instanceof dMN||w instanceof dMY||w instanceof dBc||w instanceof dHv||w instanceof dKn||w instanceof asN))return 0;
        eeC theme=w.SCN();if(theme==null)theme=w.HIc();if(theme==null)return 0;
        int panel=compactRoutingOrIndexPath(String.valueOf(theme.IFc()),w.SLz(),w.skO(),compactPath(w));
        return panel==4&&GlassState.arrangerEnabled()&&GlassState.arrangerOpacity()<100||panel==3&&beta3DeviceDetails()&&GlassState.deviceLists()?panel:0;
    }
    private static boolean compactRoutingOrIndexSkin(duh w,rxJ g){
        int panel=compactRoutingOrIndexPanel(w);if(panel==0)return false;
        eeC t=w.SCN();if(t==null)t=w.HIc();
        return t!=null&&neutralLauncherColor(t.v33(w))&&safeExpandedFaceBounds(w,g);
    }
    private static boolean paintCompactRoutingOrIndex(duh w,rxJ g){
        try{
            if(!compactRoutingOrIndexSkin(w,g))return false;
            int panel=compactRoutingOrIndexPanel(w);
            eeC t=w.SCN();if(t==null)t=w.HIc();
            Ieo c=t.v33(w),outside=panel==4?arrangerVolumeSurround(w):deviceControlSurround(w,c);
            if(outside==null)outside=surfaceTint(w,panel);
            if(outside==null)return false;
            double width=w.SLz(),height=w.skO(),radius=Math.min(4,Math.min(width,height)/2);
            boolean index=selectorIndexPath(String.valueOf(t.IFc()),w.SLz(),w.skO(),compactPath(w));
            Ieo face=controlTint(new Ieo(c.jaQ(),c.EwU(),c.qKA(),index?Math.max(.18f,Math.min(.62f,(float)(GlassState.deviceOpacity()/100+.06))):Math.max(.34f,Math.min(.70f,(float)(GlassState.panelOpacity(panel)/100+.13)))));
            g.AxB();try{
                fillGlassPath(g,0,0,width,height,outside,false);
                g.v33(KGE.valueOf("OVER"));g.YLV(face);g.NKN();g.v33(0,0,width,height,radius,java.util.EnumSet.allOf(bgM.class));g.FSQ();
                if(width>3&&height>3){g.YLV(new Ieo(.90f,.90f,.90f,.20f));g.v33(.5,.5,width-1,height-1,Math.max(0,radius-.5),java.util.EnumSet.allOf(bgM.class),1);}
            }finally{g.LHs();}
            detailApplied(w,panel==4?"Track input/output frame":"Selector index face",face);
            return true;
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("dev19-routing-index","Compact routing/index fallback: "+failure);return false;}
    }
    // dRu builds the plus button separately. Only the dmM directly inside
    // dRJ belongs to an assignment, and its children paint label and remove.
    static boolean shortcutChipPath(long w,long h,String... p){
        return w>=8&&w<=1024&&h>=8&&h<=52&&startsPath(p,"dmM","dRJ")
            &&orderedPath(p,"dRB","cHG","cGK","aAY","aCe");
    }
    private static boolean shortcutChip(duh w){
        return w.getClass()==dmM.class&&w.xxo() instanceof dRJ&&darkTest()&&extraBackingEnabled(73)
            &&shortcutChipPath(w.SLz(),w.skO(),compactPath(w));
    }
    private static void paintShortcutChip(duh w,rxJ g){
        if(!safeLauncherBounds(w,g))return;
        double width=w.SLz(),height=w.skO();
        Ieo base=roleTint(new Ieo(.06f,.06f,.06f,1f),1,73);
        float a=dashboardAlpha(GlassState.dialogOpacity(),74);
        Ieo face=new Ieo(.27f+.22f*base.jaQ(),.28f+.22f*base.EwU(),.31f+.22f*base.qKA(),a);
        g.AxB();try{
            fillGlassPath(g,0,0,width,height,base,false);
            g.TUp(face);g.NKN();g.v33(0,0,width,height,Math.min(width,height)*.32,java.util.EnumSet.allOf(bgM.class));g.FSQ();
        }finally{g.LHs();}
        detailApplied(w,"Shortcut assignment",face);
    }
    private static boolean chainButtonFrame(duh w){
        if(w.getClass()!=dmM.class||!extraBackingEnabled(70)||!GlassState.controlPolish())return false;
        eeC t=w.SCN();
        return t!=null&&chainButtonPath(3,String.valueOf(t.IFc()),w.SLz(),w.skO(),compactPath(w))
            &&neutralLauncherColor(t.v33(w));
    }
    private static int framePanel(duh w){
        if(!darkTest()||w.getClass()!=dmM.class)return 0;
        if(extraBackingEnabled(64)){
            Region q=region(w);eeC t=w.SCN();
            if(q!=null&&t!=null&&inspectorTextBackingPath(q.panel(),String.valueOf(t.IFc()),w.SLz(),w.skO(),compactPath(w)))return 2;
        }
        if((extraBackingEnabled(67)||extraBackingEnabled(68)||extraBackingEnabled(70))&&w.xxo()!=null){
            eeC theme=w.SCN();
            if(theme!=null){
                String[] path=compactPath(w);
                String name=String.valueOf(theme.IFc());
                if(extraBackingEnabled(70)&&chainButtonPath(3,name,w.SLz(),w.skO(),path))return 3;
                if(extraBackingEnabled(67)&&drumBackingPath(3,name,w.SLz(),w.skO(),path))return 3;
                if(extraBackingEnabled(68)&&modulatorBackingPath(3,name,w.SLz(),w.skO(),path))return 3;
            }
        }
        if(extraBackingEnabled(61)&&devicePath(w,"dmM",DEV+"VqW",DEV+"Ozp")
            &&deviceCornerPath(3,w.SLz(),w.skO(),compactPath(w)))return 3;
        if(GlassState.stripFrames()&&devicePath(w,"dmM","dVD","dmM","dmM","bDF")){
            Region r=region(w);eeC t=w.SCN();
            if(r!=null&&t!=null&&stripPath(r.panel(),String.valueOf(t.IFc()),w.SLz(),w.skO(),compactPath(w))
                &&extraBackingEnabled(r.panel()==2?59:60))return r.panel();
        }
        return 0;
    }
    public static void paintFrameCorners(dxQ shape,rxJ g,duh w,double x,double y,double width,double height,java.util.EnumSet states){
        try{if((notificationBacking(w)||settingsSliderHost(w))&&safeLauncherBounds(w,g)||toolbarMenuSkin(w,g)||compactRoutingOrIndexSkin(w,g))return;}catch(RuntimeException|AssertionError|LinkageError ignored){}

        try{if(safeStockRect(x,y,width,height,w.SLz(),w.skO())&&(panWrapperPanel(w)!=0||shortcutChip(w)||chainButtonFrame(w)||compactMeterFramePanel(w)!=0||roundedTransportSurround(w)!=null))return;}
        catch(RuntimeException|AssertionError|LinkageError ignored){}
        int panel=0;Ieo color=null;
        try{
            panel=framePanel(w);
            if(panel!=0&&safeStockRect(x,y,width,height,w.SLz(),w.skO())){
                Ieo stock=w.Tlk();
                if(neutralLauncherColor(stock))color=detailTint(stock,panel);
                if(panel==3&&deviceCornerPath(3,w.SLz(),w.skO(),compactPath(w))){Ieo behind=Surfaces.behind(w);if(behind!=null)color=behind;} // exactly the chain it lies on
            }
            if(color==null&&panelFrame(shape,w)){
                Ieo pane=framePane(w);
                if(pane!=null){
                    g.AxB();try{g.v33(KGE.valueOf("SOURCE"));g.TUp(pane);shape.v33(g,w,x,y,width,height,states);}finally{g.LHs();}
                    return;
                }
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("corner-lookup"))GlassState.log("Corner lookup fallback "+e);}}
        if(color==null){shape.v33(g,w,x,y,width,height,states);return;}
        g.AxB();
        try{g.v33(KGE.valueOf("SOURCE"));g.YLV(color);shape.v33(g,w,x,y,width,height,states);}
        finally{g.LHs();}
        detailApplied(w,panel==3?"Device outer corners":"Strip frame corners",color);
    }
    public static void paintStripOutline(dxQ shape,rxJ g,duh w,double x,double y,double width,double height,java.util.EnumSet states){
        try{if((notificationBacking(w)||settingsSliderHost(w))&&safeLauncherBounds(w,g)||toolbarMenuSkin(w,g)||compactRoutingOrIndexSkin(w,g))return;}catch(RuntimeException|AssertionError|LinkageError ignored){}

        try{
            if(automationSliderFrame(w)){paintArrangerControlOutline(w,g,3*Math.max(1,g.YLV()));return;}
            if(safeStockRect(x,y,width,height,w.SLz(),w.skO())){
                if(panWrapperPanel(w)!=0)return;
                if(shortcutChip(w)||chainButtonFrame(w)||compactMeterFramePanel(w)!=0||roundedTransportSurround(w)!=null)return;
            }
            if(GlassState.stripFrames()&&safeStockRect(x,y,width,height,w.SLz(),w.skO())){
                int panel=framePanel(w);
                if((panel==2||panel==5)&&neutralLauncherColor(w.SCN().v33(w))){
                    {if(GlassState.detailedLog()&&GlassState.claimLog("strip-outline:"+panel))GlassState.log("Strip frame outline omitted in panel "+panel);}
                    return;
                }
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("strip-lookup"))GlassState.log("Strip outline fallback "+e);}}
        shape.TUp(g,w,x,y,width,height,states);
    }
    // Use the original style overload with its actual state and gradient.
    // Label, focus and pointer handling remain in the caller.
    // The device factory can bind a text label or a device/ icon resource.
    static boolean bandKey(String label,String icon){
        return eqLabel(label==null?null:label.strip()) ||
            (icon!=null&&icon.startsWith("device/")&&eqLabel(icon.substring(7).strip()));
    }
    static boolean eqDjBandPath(int panel,long width,long height,boolean veryDark,String... path){
        return veryDark&&width>=32&&width<=52&&height>=24&&height<=36
            &&startsPath(path,"dyX","anZ","aOZ","aOZ","dVS","dng",DEV+"cHc")
            &&deviceFacePath(panel,width,height,path)&&!containsPath(path,"auw");
    }
    static boolean compactBand(int panel,long width,long height,boolean labeled,boolean veryDark,String... path){
        if(!deviceFacePath(panel,width,height,path)||containsPath(path,"auw"))return false;
        if(labeled&&(startsPath(path,"dyX")||startsPath(path,"dyD")||startsPath(path,"dzk")))
            return width>=10&&width<=52&&height>=9&&height<=36;
        // Bound icon-only controls to the Display-style footprint and toggle builder.
        return veryDark&&width>=18&&width<=28&&height>=14&&height<=21
            &&startsPath(path,"dyX")&&containsPath(path,"anZ")&&containsPath(path,"aPV");
    }
    static boolean bandNeutral(int r,int g,int b,float alpha){
        int max=Math.max(r,Math.max(g,b));
        return alpha>=.55f&&alpha<=1f&&max<=85&&(max-Math.min(r,Math.min(g,b))<=8||coolButton(r,g,b));
    }
    static boolean displayBand(int panel,long width,long height,String... path){
        return width>=18&&width<=30&&height>=14&&height<=21&&deviceFacePath(panel,width,height,path)
            &&(startsPath(path,"dyX")||startsPath(path,"dyD"))&&containsPath(path,"aPV")&&!containsPath(path,"auw");
    }
    // The toolbar ancestry and dimensions were observed in the Dev.89 runtime report.
    static boolean transportButtonPath(long width,long height,String... path){
        if(width<14||width>320||height<14||height>64||path.length==0)return false;
        if(!orderedPath(path,"dVt","aBT","aZT","aBI","aCe")&&!transportPath(path))return false;
        return !containsPath(path,DEV+"hPR");
    }
    static boolean neutralTransport(int r,int g,int b,float alpha){
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));
        return max<=155&&(max-min<=9||coolButton(r,g,b))&&alpha>=.55f&&alpha<=1;
    }
    // A paint-local context prevents the frame hooks from changing large panels,
    // Grid modules, previews, menus or plugin windows. Hit testing is untouched.
    private record ControlPaint(duh widget,rxJ graphics,boolean toolbar,boolean numeric,boolean pill,boolean dialog){}
    private static final ThreadLocal<ControlPaint> controlPaint=new Slot<>();
    private static final ThreadLocal<Boolean> transportGlassPaint=new Slot<>();
    static boolean roundedControlBounds(long w,long h,boolean toolbar,boolean numeric){
        return w>=8&&w<=1024&&h>=8&&h<=(toolbar?64:48)&&(numeric||toolbar||w<=320);
    }
    static boolean pillPanel(String region,String... path){
        if(containsPath(path,DEV+"hPR")||!containsPath(path,"aCe"))return false;
        return region.equals("Inspector")||region.equals("Device Chain")||region.equals("Arranger")||region.equals("Mixer")||region.equals("Detail Editor")||region.equals("Browser");
    }
    static double pillRadius(double w,double h,double stock,double percent,boolean toolbar){
        if(!Double.isFinite(w)||!Double.isFinite(h)||!Double.isFinite(stock)||!Double.isFinite(percent)
            ||w<=0||h<=0||percent<=0)return stock;
        double max=Math.min(w,h)/2;
        return Math.max(stock,max*Math.min(100,percent)/100*(toolbar?.58:1));
    }
    static boolean settingsSliderPath(long w,long h,String... p){
        return w>=16&&w<=600&&h>=8&&h<=48&&startsPath(p,"dMn","dmM","dVD")
            &&orderedPath(p,"cGK","aAY","aCe");
    }
    private static boolean settingsSlider(duh w){
        return darkTest()&&GlassState.controlPolish()&&w.getClass()==dMn.class
            &&settingsSliderPath(w.SLz(),w.skO(),compactPath(w));
    }
    static boolean settingsStandaloneField(String... p){
        return orderedPath(p,"cGK","aAY","aCe")&&(startsPath(p,"dMY")||startsPath(p,"dMN")||startsPath(p,"dBc"));
    }
    // Follows Control roundness and Button radius, whichever is rounder, like the buttons beside it.
    static double settingsSliderRadius(double w,double h,double roundness,double button,double scale){
        return menuRadius(w,h,Math.max(pillRadius(w,h,0,roundness,false),buttonRadiusFor(w,h,button,scale)),scale);
    }
    private static double settingsSliderRadius(duh w,rxJ g){
        return settingsSliderRadius(w.SLz(),w.skO(),GlassState.controlRoundness(),GlassState.buttonRadius(),Math.max(1,g.YLV()));
    }
    private static boolean settingsSliderHost(duh w){
        if(!darkTest()||!GlassState.controlPolish()||w.getClass()!=dmM.class||w.dez()!=1||!settingsSlider(w.n_(0)))return false;
        eeC theme=w.SCN();
        return theme!=null&&"Display Background".equals(String.valueOf(theme.IFc()))&&shellColor(theme.v33(w));
    }
    /** Replaces the stock rectangle, so only the rounded rail is drawn on the dashboard glass. */
    private static boolean paintSettingsSliderRail(duh w,rxJ g){
        try{
            if(!settingsSliderHost(w)||!safeLauncherBounds(w,g))return false;
            double width=w.SLz(),height=w.skO(),radius=settingsSliderRadius(w,g);
            float alpha=GlassState.dialogGlass()?(float)Math.min(1,GlassState.dialogOpacity()/100+.12):1f;
            Ieo rail=shellTint(new Ieo(.065f,.067f,.075f,alpha));
            g.AxB();try{
                g.v33(KGE.valueOf("SOURCE"));g.YLV(rail);g.NKN();g.v33(0,0,width,height,radius,java.util.EnumSet.allOf(bgM.class));g.FSQ();
                g.v33(KGE.valueOf("OVER"));
                if(GlassState.liquid())LiquidEdge.groove(g,width,height,radius,java.util.EnumSet.allOf(bgM.class));
                else{g.YLV(new Ieo(.83f,.86f,.91f,.12f));g.v33(.5,.5,width-1,height-1,Math.max(0,radius-.5),java.util.EnumSet.allOf(bgM.class),1);}
            }finally{g.LHs();}
            detailApplied(w,"Settings slider rail",rail);return true;
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("rc8-settings-slider","Settings slider rail fallback: "+e);return false;}
    }
    private static void paintSettingsFieldBacking(duh w,rxJ g){
        if(!darkTest()||!GlassState.controlPolish()||!(w instanceof dMY||w instanceof dMN||w instanceof dBc))return;
        try{
            if(!settingsStandaloneField(compactPath(w))||!dialogButtonBounds(w.SLz(),w.skO())||!safeLauncherBounds(w,g))return;
            eeC theme=w.SCN();if(theme==null||!detailColor(String.valueOf(theme.IFc())))return;
            Ieo c=theme.v33(w);
            if(c==null)return;
            boolean brightField="Field background".equals(String.valueOf(theme.IFc()))
                &&Math.max(c.YEn(),Math.max(c.d3J(),c.mQv()))-Math.min(c.YEn(),Math.min(c.d3J(),c.mQv()))<=12;
            if(!neutralLauncherColor(c)&&!brightField)return;
            float a=GlassState.dialogGlass()?(float)(GlassState.dialogOpacity()/100):1f;
            // The corners outside the rounded field repeat the page behind it, not a fixed grey.
            Ieo page=w.Tlk();
            Ieo outside=shellColor(page)?shellTint(new Ieo(page.jaQ(),page.EwU(),page.qKA(),a)):shellTint(new Ieo(.12f,.12f,.13f,a));
            Ieo face=brightField?c:shellTint(new Ieo(c.jaQ(),c.EwU(),c.qKA(),a));
            ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
            if(!safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO()))return;
            g.AxB();try{
                fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),outside,false);
                g.TUp(face);g.NKN();g.v33(0,0,w.SLz(),w.skO(),menuRadius(w.SLz(),w.skO(),pillRadius(w.SLz(),w.skO(),0,GlassState.controlRoundness(),false),Math.max(1,g.YLV())),java.util.EnumSet.allOf(bgM.class));g.FSQ();
            }finally{g.LHs();}
            detailApplied(w,"Settings field rounded backing",face);
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("dev99-settings-field"))GlassState.log("Settings field backing fallback: "+e);}}
    }
    private static ControlPaint styleContext(duh w,rxJ g){
        if(!darkTest())return null;
        if(!(w instanceof dyz)&&!(w instanceof dMY)&&!(w instanceof dBc)&&!(w instanceof dMN))return null;
        final long width=w.SLz(),height=w.skO();
        if(!roundedControlBounds(width,height,true,true))return null;
        String[] path=compactPath(w);
        boolean toolbar=w instanceof dyz&&transportButtonPath(width,height,path);
        boolean numeric=w instanceof dMY||w instanceof dMN||w instanceof dBc;
        if(menuSwatchPath(path))return null;
        boolean dialog=dialogControlPath(path);
        if(!roundedControlBounds(width,height,toolbar,numeric))return null;
        if(!toolbar&&!dialog&&!pillPanel(inspectRegion(w),path))return null;
        return new ControlPaint(w,g,toolbar,numeric,true,dialog);
    }
    private static boolean arrangerVolumePill(duh w){
        if(!darkTest()||!GlassState.controlPolish()||!GlassState.arrangerEnabled()
            ||!GlassState.trackVolume()||w.getClass()!=dMn.class)return false;
        if(!(w.xxo() instanceof aoD s)||s.getClass()!=aoD.class||s.aYK()!=w||!s.Iz2().v33()||!(s.yWt() instanceof VUL))return false;
        Region r=region(w);
        return r!=null&&r.panel()==4&&horizontalVolumePath(w.SLz(),w.skO(),true,compactPath(w));
    }
    static double arrangerVolumeRadius(double width,double height){
        if(GlassState.squarer())return Math.max(0,Math.min(2,Math.min(width,height)/2));
        return Math.max(0,Math.min(width,height)/2);
    }
    private static boolean horizontalPill(duh w){
        if(arrangerVolumePill(w)||settingsSlider(w))return true;
        if(!darkTest()||GlassState.controlRoundness()<=0||w.getClass()!=dMn.class)return false;
        try{
            if(!(w.xxo() instanceof aoD s)||s.getClass()!=aoD.class||s.aYK()!=w||!s.Iz2().v33())return false;
            String[] path=compactPath(w);
            if((s.yWt() instanceof VUL||s.yWt() instanceof Yep)&&horizontalVolumePath(w.SLz(),w.skO(),true,path))return true;
            Region r=region(w);
            return r!=null&&s.yWt() instanceof Yep&&stripPanPath(r.panel(),w.SLz(),w.skO(),true,path);
        }catch(RuntimeException|LinkageError|AssertionError e){return false;}
    }
    private static final ThreadLocal<rxJ> panOutlineScope=new Slot<>();
    private record ArrangerVolumePaint(duh widget,rxJ graphics){}
    private static final ThreadLocal<ArrangerVolumePaint> arrangerVolumeScope=new Slot<>();
    static boolean polishedTrackSlider(int panel,boolean volume,boolean pan,long width,long height,String... path){
        return panel==4&&(volume||pan)&&horizontalVolumePath(width,height,true,path);
    }
    public static void paintTrackVolumeFillRect(rxJ g,double x,double y,double width,double height){
        ArrangerVolumePaint p=arrangerVolumeScope.get();
        if(p!=null&&p.graphics()==g&&width>0&&height>0&&Double.isFinite(x)&&Double.isFinite(width)){
            // The entire volume rail is clipped to the capsule. Extend the
            // stock fill to full rail height; its value endpoint stays flat.
            double start=Math.max(0,x<=2?0:x),end=Math.min(p.widget().SLz(),x+width);
            if(end>start){g.TUp(start,0,end-start,p.widget().skO());return;}
        }
        g.TUp(x,y,width,height);
    }
    // Only the first dMn stroke draws the box. The second draws the position marker.
    public static void paintPanFrame(rxJ g){
        if(panOutlineScope.get()==g){g.NKN();return;}
        g.YEn();
    }
    private static final long SAMPLER_VIRTUAL_WIDTH=1L<<20;
    static boolean samplerCanvasPath(int panel,String theme,long w,long h,String... p){
        return panel==3&&"Display Background".equals(theme)&&w>=96&&w<=SAMPLER_VIRTUAL_WIDTH&&h>=24&&h<=512
            &&(startsPath(p,"atV")||startsPath(p,"auf"))&&orderedPath(p,DEV+"Ozp","aYi")&&!containsPath(p,DEV+"hPR");
    }
    static boolean expandedSamplerCanvasPath(String theme,long w,long h,String... p){
        return "Display Background".equals(theme)&&w>=96&&w<=SAMPLER_VIRTUAL_WIDTH&&h>=24&&h<=8192
            &&startsAny(p,"atV","auf")&&expandedBuiltInRoot(p);
    }
    static boolean safeSamplerClip(double x,double y,double width,double height,long ww,long wh){
        return ww>=96&&ww<=SAMPLER_VIRTUAL_WIDTH&&wh>=24&&wh<=8192
            &&width<=8192&&height<=8192&&safeStockRect(x,y,width,height,ww,wh);
    }
    private static boolean safeSamplerBounds(duh w,rxJ g){
        ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
        return safeSamplerClip(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO());
    }
    private static boolean samplerWidget(duh w){
        if(w==null||!GlassState.samplerGlass()||!deviceDisplaysEnabled()||GlassState.deviceOpacity()>=100)return false;
        if(w.getClass()!=atV.class&&w.getClass()!=auf.class)return false;
        String[] p=compactPath(w);
        Region r=region(w);
        return (r!=null&&samplerCanvasPath(r.panel(),"Display Background",w.SLz(),w.skO(),p))
            ||expandedSamplerCanvasPath("Display Background",w.SLz(),w.skO(),p);
    }
    // atB supplies this color to the second, virtual background paint. atV
    // uses it for native loop-region gradient endpoints independently of FSQ.
    public static Ieo samplerGradientBackground(eeC theme,duh widget){
        Ieo c=theme.v33(widget);
        try{if("Display Background".equals(String.valueOf(theme.IFc()))&&neutralLauncherColor(c)&&(samplerWidget(widget)||Surfaces.claim(theme,c,widget)!=null))
            return new Ieo(c.jaQ(),c.EwU(),c.qKA(),0f);
        }catch(RuntimeException|AssertionError|LinkageError ignored){}
        return c;
    }
    public static Ieo samplerLoopShade(Ieo original,atV widget){
        try{if(original!=null&&samplerWidget(widget)){
            // Preserve the loop-region shade as an overlay rather than writing
            // an opaque second waveform background.
            return new Ieo(original.jaQ(),original.EwU(),original.qKA(),Math.min(original.FHv(),.22f));
        }}catch(RuntimeException|AssertionError|LinkageError ignored){}
        return original;
    }
    public static void samplerWaveDraw(duh widget,rxJ g,int x,int y,int width,int height,long fullWidth,GgB sample,int[] colors,double scale,boolean flag){
        boolean glass=false;
        try{glass=samplerWidget(widget)&&safeSamplerBounds(widget,g)&&width>0&&height>0&&x>=0&&y>=0&&fullWidth>0
                &&x+(long)width<=widget.SLz()&&y+(long)height<=widget.skO();}catch(RuntimeException|AssertionError|LinkageError ignored){}
        if(!glass){bre.v33(widget,g,x,y,width,height,fullWidth,sample,colors,scale,flag);return;}
        g.AxB();
        try{
            g.v33(KGE.valueOf("OVER"));
            bre.v33(widget,g,x,y,width,height,fullWidth,sample,colors,scale,flag);
        }finally{g.LHs();g.NKN();}
        if(GlassState.opacityScan())OpacityScanner.focus(widget,"Sampler wave draw OVER");
    }
    private static final ThreadLocal<NumberBacking> samplerBacking=new Slot<>();
    public static Ieo samplerBackgroundColor(eeC theme,duh widget){
        samplerBacking.remove();Surfaces.cancelShape();
        Ieo original=theme.v33(widget);
        if(GlassState.opacityScan())WidgetInspector.observe(widget,theme,original,"Sampler waveform background lookup");
        if(!GlassState.samplerGlass()||!deviceDisplaysEnabled()||GlassState.deviceOpacity()>=100||!neutralLauncherColor(original))return original;
        try{
            if(widget.getClass()!=atV.class&&widget.getClass()!=auf.class){Surfaces.beginShape(theme,original,widget);return original;}
            Region r=region(widget);
            String[] p=compactPath(widget);
            String name=String.valueOf(theme.IFc());
            if((r!=null&&samplerCanvasPath(r.panel(),name,widget.SLz(),widget.skO(),p))
                ||expandedSamplerCanvasPath(name,widget.SLz(),widget.skO(),p))
                samplerBacking.set(new NumberBacking(widget,original,3));
        }catch(RuntimeException|AssertionError|LinkageError ignored){}
        return original;
    }
    public static void samplerBackgroundFill(rxJ g){
        NumberBacking p=samplerBacking.get();samplerBacking.remove();
        if(Surfaces.fillShape(g,0,0,0,0,()->{g.FSQ();g.NKN();}))return;
        if(p==null||!GlassState.samplerGlass()||!deviceDisplaysEnabled()||GlassState.deviceOpacity()>=100){g.FSQ();return;}
        boolean saved=false,filled=false;
        try{
            if(samplerWidget(p.widget())&&safeSamplerBounds(p.widget(),g)){
                Ieo color=deviceControlSurround(p.widget(),p.original());
                // Both stock calls fill only the clipped sample display. SOURCE
                // is required to replace the opaque prior canvas, not overlay it.
                g.AxB();saved=true;g.v33(KGE.valueOf("SOURCE"));g.YLV(glassTone(color));g.FSQ();filled=true;
                detailApplied(p.widget(),"Sampler waveform background",color);
            }
        }catch(RuntimeException|AssertionError|LinkageError e){if(GlassState.claimLog("beta2-sampler-fallback"))GlassState.log("Sampler canvas fallback: "+e);}
        finally{if(saved){g.LHs();if(filled)g.NKN();}}
        if(!filled)g.FSQ();
    }
    public static void samplerSlicePath(auf widget,rxJ g){
        try{if(samplerWidget(widget)&&safeSamplerBounds(widget,g)){
            // Marker rectangle and flag start a fresh path. A preserved large virtual
            // canvas path must never be resubmitted in the yellow marker color.
            g.NKN();
            if(GlassState.opacityScan())OpacityScanner.focus(widget,"Sampler isolated slice marker path");
        }}catch(RuntimeException|AssertionError|LinkageError ignored){}
    }
    static boolean trackHeaderPlusPath(String icon,long w,long h,String... p){
        return "add.svg".equals(icon)&&w>=6&&w<=48&&h>=6&&h<=48&&startsPath(p,"dpV")
            &&containsPath(p,"dzh")&&containsPath(p,"aXY")
            &&(containsPath(p,"buS")||headerPath(p))&&!containsPath(p,"aZa");
    }
    // Stock bsu (not the unrelated dzh/add.svg tool) is stacked over bsL.
    static boolean trackStripePlusPath(long w,long h,boolean stripe,String... p){
        return stripe&&w>=4&&w<=64&&h>=4&&h<=64&&startsPath(p,"bsu","dXc")
            &&containsPath(p,"aXY")&&(containsPath(p,"aFf")||containsPath(p,"btx"))&&!containsPath(p,"aZa");
    }
    // bsu inherits dBc via bsv/bAo/bAp/bul/bum. The transparent Flat
    // automation button must not receive the numeric field surround.
    static boolean nativePlusClass(Class<?> type){return type==bsu.class;}
    private enum IconInk { STOCK, RED_HOVER, WHITE_ACTIVE, DARK_GLYPH, BRIGHT_FACE }
    private record IconScope(rxJ graphics,IconInk ink){}
    private static final ThreadLocal<IconScope> recordHoverScope=new Slot<>();
    static boolean recordHoverPath(String icon,boolean hover,boolean active,long width,long height,String... path){
        return hover&&!active&&"transport_record.svg".equals(icon)
            &&startsPath(path,"dpV")&&containsPath(path,"dzk")&&transportButtonPath(width,height,path);
    }
    static boolean playOrRecord(String name){
        return "transport_record.svg".equals(name)||"transport_play.svg".equals(name)
            ||"record_arm.svg".equals(name)||"record.svg".equals(name)||"play.svg".equals(name)
            ||"launcher/record.svg".equals(name)||"launcher/play.svg".equals(name);
    }
    static boolean activeWhite(String name,boolean active,boolean enabled){
        return enabled&&active&&playOrRecord(name);
    }
    private static IconInk iconInk(dpV icon){
        if(!darkTest()||!GlassState.integratedTheme())return IconInk.STOCK;
        duh owner=icon.xxo();
        for(int i=0;owner!=null&&i<8&&!(owner instanceof dyz);i++)owner=owner.xxo();
        if(owner instanceof dyn button&&!faceBesideLabel(button)){
            Ieo face=solidFace(button);
            if(face!=null&&brightFace(face.YEn(),face.d3J(),face.mQv()))return IconInk.BRIGHT_FACE;
        }
        duh parent=icon.xxo();
        for(int depth=0;parent!=null&&depth<8;depth++,parent=parent.xxo()){
            if(parent instanceof dyz button){
                String name=button.peG();
                if(!playOrRecord(name))return IconInk.STOCK;
                boolean white=GlassState.whiteActiveIcons();
                if(button instanceof dzJ toggle){
                    boolean active=toggle.uLv();
                    if(activeWhite(name,active,white))return IconInk.WHITE_ACTIVE;
                    if(!active&&button instanceof dzk&&GlassState.chromeTransport()
                        &&button.Fit()==dyl.TUp&&"transport_record.svg".equals(name)
                        &&recordHoverPath(name,true,false,button.SLz(),button.skO(),compactPath(icon)))return IconInk.RED_HOVER;
                }else if(white&&button instanceof dzh&&("launcher/record.svg".equals(name)||"launcher/play.svg".equals(name))){
                    // Action buttons expose no toggle state. Limit this exception to a dark glyph.
                    return IconInk.DARK_GLYPH;
                }
                return IconInk.STOCK;
            }
            if(parent instanceof aBT)break;
        }
        return IconInk.STOCK;
    }
    static Ieo recordHoverColor(Ieo color,boolean hovered){
        if(!hovered||color==null||color.FHv()<=0)return color;
        return new Ieo(1.0f,.20f,.22f,color.FHv());
    }
    static Ieo whiteIconColor(Ieo color,boolean darkOnly){
        if(color==null||color.FHv()<=0)return color;
        if(darkOnly&&Math.max(color.YEn(),Math.max(color.d3J(),color.mQv()))>45)return color;
        return new Ieo(1f,1f,1f,color.FHv());
    }
    static Ieo brightFaceInk(Ieo color){
        return color==null||color.FHv()<=0||!brightFace(color.YEn(),color.d3J(),color.mQv())?color:new Ieo(.06f,.07f,.09f,color.FHv());
    }
    private static Ieo iconBrush(rxJ g,Ieo color){
        IconScope scope=recordHoverScope.get();
        if(scope==null||scope.graphics()!=g)return color;
        return switch(scope.ink()){
            case WHITE_ACTIVE -> whiteIconColor(color,false);
            case DARK_GLYPH -> whiteIconColor(color,true);
            case RED_HOVER -> recordHoverColor(color,true);
            case BRIGHT_FACE -> brightFaceInk(color);
            default -> color;
        };
    }
    /** The last color Bitwig, a theme or another mod asked for, noted only while an element that needs it is drawn. */
    private static final class Brush{boolean on,set;double r,g,b,a;Ieo color(){return new Ieo((float)r,(float)g,(float)b,(float)a);}}
    private static final ThreadLocal<Brush> brush=ThreadLocal.withInitial(Brush::new);
    public static void brushColor(rxJ g,double red,double green,double blue,double alpha){
        Brush n=brush.get();
        if(n.on){n.set=true;n.r=red;n.g=green;n.b=blue;n.a=alpha;}
        g.v33(red,green,blue,alpha);
    }
    private static void paintWithBrush(duh w,rxJ g){
        Brush n=brush.get();boolean before=n.on;n.on=true;n.set=false;
        try{w.v33(g);}finally{n.on=before;n.set=false;}
    }
    public static void drawIcon(H3Y icon,rxJ g,double x,double y){
        Brush n=brush.get();
        if(n.on&&n.set){Ieo color=n.color(),ink=iconBrush(g,color);if(ink!=color)g.YLV(ink);}
        icon.v33(g,x,y);
    }
    static boolean pianoPitchCanvasPath(long w,long h,String... p){
        return w>=128&&h>=16&&startsPath(p,TL+"gzM",TL+"QmE")
            &&orderedPath(p,"aIA",TL+"XWp","aZa");
    }
    static Ieo pitchSeparatorTint(Ieo stock,double strength){
        float opacity=(float)(.06+.20*Math.max(0,Math.min(100,strength))/100);
        return new Ieo(.91f,.91f,.91f,Math.min(stock.FHv(),opacity));
    }
    /** Bitwig draws the line between two light rows (B/C and E/F) in the solid color behind the canvas. On glass that is
     *  a black line. This is the only place that color is read, so it holds for every repaint, however narrow. */
    public static Ieo pianoSeparatorColor(duh widget){
        Ieo stock=widget.Tlk();
        try{
            if(stock==null||stock.cPL()||!darkTest()||!GlassState.editorEnabled()||!GlassState.editorTools()||GlassState.editorOpacity()>=100
                ||!pianoPitchCanvasPath(widget.SLz(),widget.skO(),compactPath(widget)))return stock;
            if(GlassState.classic())return new Ieo(0f,0f,0f,.26f); // a light line would get lost on the lighter lanes
            return pitchSeparatorTint(stock,GlassState.dividerBrightness());
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("rc11-separator","Piano separator fallback: "+failure);return stock;}
    }
    public static void paintControlForeground(duh w,rxJ g){
        PathMemo memo=pathMemo.get(),prior=memo.save();
        memo.resume(w);
        try{paintControlForegroundNow(w,g);}finally{memo.restore(prior);}
    }
    /** Collections, "Everything" and "Favorites" in the browser come as pictures. */
    private static boolean paintBrowserPicture(dpY picture,rxJ g){
        try{
            if(!(picture.xxo() instanceof dnu loader)||!darkTest())return false;
            String key=BrowserIcons.pictureKey(loader.T1L());if(key==null)return false;
            long width=picture.SLz(),height=picture.skO();if(width<6||height<6||width>512||height>512)return false;
            BrowserIcons.Icon own=BrowserIcons.picture(key);
            if(own==null){
                if(GlassState.claimLog("browser-picture-"+key))GlassState.log("Browser picture fallback, no Liqwig version yet: "+key+" "+width+"x"+height);
                return false;
            }
            BrowserIcons.paint(g,own,width,height,null,picture.nCr());
            return true;
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("browser-picture","Browser picture fallback: "+failure);return false;}
    }
    private static boolean paintBrowserIcon(dpV icon,rxJ g,IconInk ink){
        try{
            BrowserIcons.Icon own=darkTest()?BrowserIcons.icon(icon.tlX()):null;if(own==null){
                String unknown=darkTest()?BrowserIcons.key(icon.tlX()):null;
                if(unknown!=null&&GlassState.claimLog("browser-icon-"+unknown))GlassState.log("Browser icon fallback, no Liqwig version yet: "+icon.tlX());
                return false;
            }
            // Bitwig draws at its own size from the top left corner, however large the element is.
            var size=icon.iG_();if(size.jaQ()<6||size.EwU()<6||size.jaQ()>512||size.EwU()>512)return false;
            Ieo color=icon.RJF();
            if(color==null||color.cPL())color=icon.T1L()==null?null:icon.T1L().v33(icon);
            if(color!=null&&(color.cPL()||color.FHv()<=0))color=null; // none asked for: the icon's own colors
            else if(color!=null&&ink==IconInk.BRIGHT_FACE)color=brightFaceInk(color);
            if(GlassState.claimLog("browser-icon-size"))GlassState.log("Browser icon "+icon.tlX()+" "+size.jaQ()+"x"+size.EwU()+" scale "+g.YLV());
            BrowserIcons.paint(g,own,size.jaQ(),size.EwU(),color,icon.nCr());
            return true;
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("browser-icon","Browser icon fallback: "+failure);return false;}
    }
    private static boolean paintProgressBar(dHi bar,rxJ g){
        try{
            long width=bar.SLz(),height=bar.skO();
            if(!darkTest()||!GlassState.controlPolish()||width<24||height<4||height>96)return false;
            int rgb=GlassPalette.accentRgb(GlassState.accentChoice(),GlassState.accentRed(),GlassState.accentGreen(),GlassState.accentBlue());
            ProgressBar.paint(g,width,height,g.YLV(),bar.Mij(),bar.RJF(),System.nanoTime()/1e9,rgb<0?0xEDEDED:rgb);
            return true;
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("progress-bar","Progress bar fallback: "+failure);return false;}
    }
    private static void paintControlForegroundNow(duh w,rxJ g){
        if(nativePlusClass(w.getClass())){w.v33(g);return;}
        if(w instanceof dHi bar&&paintProgressBar(bar,g))return;
        if(w instanceof dpY picture&&GlassState.browserIcons()>0&&paintBrowserPicture(picture,g))return;
        if(w instanceof dpV icon){
            try{if(menuTriangle(icon.tlX())&&toolbarGroupsEnabled()&&inToolbarGroup(w))return;} // drawn inside the capsule instead
            catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("rc11-triangle","Menu triangle fallback: "+failure);}
            IconInk ink=IconInk.STOCK;
            try{ink=iconInk(icon);}
            catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("dev26-ink-fallback","Play/Record icon fallback "+failure);}
            if(GlassState.browserIcons()>0&&paintBrowserIcon(icon,g,ink))return;
            if(ink!=IconInk.STOCK){
                IconScope prior=recordHoverScope.get();
                recordHoverScope.set(new IconScope(g,ink));
                try{paintWithBrush(w,g);}finally{if(prior==null)recordHoverScope.remove();else recordHoverScope.set(prior);}
                return;
            }
        }
        traceExpandedForeground(w,g);
        if(paintNativeDeviceGradient(w,g))return;
        if(widgetType(w).equals(TL+"Ntj")&&darkTest()&&GlassState.editorEnabled()&&GlassState.editorTools()
            &&GlassState.editorOpacity()<100&&pianoKeyPath(w.SLz(),w.skO(),compactPath(w))){
            duh priorKey=pianoKeyScope.get();pianoKeyScope.set(w);
            try{paintWithBrush(w,g);}finally{if(priorKey==null)pianoKeyScope.remove();else pianoKeyScope.set(priorKey);}
            return;
        }
        ControlPaint prior=controlPaint.get(),current=null;
        if(prior==null&&(!darkTest())){w.v33(g);return;}
        boolean slider=false,menuSlider=false;
        if(darkTest())try{
            current=styleContext(w,g);
            menuSlider=settingsSlider(w);
            slider=horizontalPill(w);

        }catch(RuntimeException|LinkageError|AssertionError e){{if(GlassState.claimLog("control-scope"))GlassState.log("Rounded control scope fallback "+e);}}
        rxJ priorPan=panOutlineScope.get();ArrangerVolumePaint priorVolume=arrangerVolumeScope.get();
        boolean stripPan=false,trackSlider=false,trackVolume=false;
        if(slider&&GlassState.controlPolish())try{
            Region r=region(w);
            if(r!=null&&w.xxo() instanceof aoD s){
                boolean volume=s.yWt() instanceof VUL&&GlassState.trackVolume(),pan=s.yWt() instanceof Yep&&GlassState.trackPan();
                trackSlider=GlassState.arrangerEnabled()&&polishedTrackSlider(r.panel(),volume,pan,w.SLz(),w.skO(),compactPath(w));
                trackVolume=trackSlider&&volume;
            }
            stripPan=r!=null&&(r.panel()==2||r.panel()==5)&&extraBackingEnabled(r.panel()==2?59:60)
                &&w.xxo() instanceof aoD s&&s.yWt() instanceof Yep
                &&stripPanPath(r.panel(),w.SLz(),w.skO(),true,compactPath(w));
        }catch(RuntimeException|LinkageError|AssertionError ignored){}
        if(stripPan||trackSlider||menuSlider)panOutlineScope.set(g);else panOutlineScope.remove();
        if(trackVolume)arrangerVolumeScope.set(new ArrangerVolumePaint(w,g));else arrangerVolumeScope.remove();
        if(current==null)controlPaint.remove();else controlPaint.set(current);
        try{
            boolean menuButton=current!=null&&current.dialog()&&w instanceof dyz
                &&(w.SLz()>=36&&orderedPath(compactPath(w),"cGK","aAY","aCe")||anchoredMenuPath(compactPath(w)))&&GlassState.controlPolish();
            boolean fieldClip=current!=null&&current.numeric()&&GlassState.controlPolish()&&(GlassState.controlRoundness()>0||current.dialog())&&!arrangerNumberWidget(w);
            if(!slider&&!fieldClip&&!menuButton){w.v33(g);return;}
            g.AxB();
            try{
                double width=w.SLz(),height=w.skO();
                if(fieldClip){
                    // Clear only the dirty portion of the old field rectangle with
                    // its surrounding panel tint, never any neighbouring control.
                    Region r=region(w);
                    if(r!=null){
                        Ieo outside=fieldOutsideTint(w.xxo()==null?w:w.xxo(),r.panel());
                        if(outside!=null&&GlassState.panelOpacity(r.panel())<100){
                            ERB dirty=g.ns_().jaQ(0,0,w.SLz(),w.skO());
                            if(safeStockRect(dirty.cSc(),dirty.cPL(),dirty.FSQ(),dirty.zeN(),w.SLz(),w.skO()))
                                {g.AxB();try{fillGlassPath(g,dirty.cSc(),dirty.cPL(),dirty.FSQ(),dirty.zeN(),outside,false);}finally{g.LHs();}}
                        }
                    }
                }
                g.NKN();
                g.v33(0,0,width,height,menuSlider?settingsSliderRadius(w,g):trackVolume?arrangerVolumeRadius(width,height):(fieldClip&&current.dialog()||menuButton)?menuRadius(width,height,menuButton?buttonRadiusFor(width,height,GlassState.buttonRadius(),Math.max(1,g.YLV())):pillRadius(width,height,0,GlassState.controlRoundness(),false),Math.max(1,g.YLV())):pillRadius(width,height,0,GlassState.controlRoundness(),false),menuButton?menuControlCorners(w):fieldClip&&!settingsStandaloneField(compactPath(w))?widgetCorners(w):java.util.EnumSet.allOf(bgM.class));
                g.Iz2();
                w.v33(g);
            }finally{g.LHs();}
            // The volume fill already follows the rail clip. Keep the stock value marker.
        }finally{if(prior==null)controlPaint.remove();else controlPaint.set(prior);if(priorPan==null)panOutlineScope.remove();else panOutlineScope.set(priorPan);if(priorVolume==null)arrangerVolumeScope.remove();else arrangerVolumeScope.set(priorVolume);}
    }
    private static boolean pillScope(rxJ g,double x,double y,double w,double h){
        ControlPaint p=controlPaint.get();
        return p!=null&&p.graphics()==g&&p.pill()
            &&safeStockRect(x,y,w,h,p.widget().SLz(),p.widget().skO());
    }
    @SuppressWarnings("rawtypes")
    private static double frameRadius(rxJ g,double x,double y,double w,double h,double radius,java.util.EnumSet corners){
        if(corners==null||corners.isEmpty()||!pillScope(g,x,y,w,h))return radius;
        ControlPaint p=controlPaint.get();
        double result=!p.numeric()?buttonRadiusFor(w,h,GlassState.buttonRadius(),Math.max(1,g.YLV()))
            :pillRadius(w,h,radius,GlassState.controlRoundness(),false);
        return p.dialog()?menuRadius(w,h,result,Math.max(1,g.YLV())):result;
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static java.util.EnumSet menuControlCorners(duh w){
        if(anchoredMenuPath(compactPath(w)))return java.util.EnumSet.allOf(bgM.class);
        java.util.EnumSet corners=widgetCorners(w);
        return corners.isEmpty()?java.util.EnumSet.allOf(bgM.class):corners;
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static java.util.EnumSet widgetCorners(duh w){
        java.util.EnumSet corners=java.util.EnumSet.allOf(bgM.class);
        java.util.EnumSet excluded=w.jE_();
        if(excluded!=null&&!settingsStandaloneField(compactPath(w))&&!anchoredMenuPath(compactPath(w)))corners.removeAll(excluded);
        return corners;
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static java.util.EnumSet squareNumericCorners(rxJ g,double x,double y,double w,double h){
        ControlPaint p=controlPaint.get();
        if(p==null||!pillScope(g,x,y,w,h))return null;
        if(!p.dialog()&&(p.numeric()?GlassState.controlRoundness()<=0:GlassState.buttonRadius()<=0))return null;
        java.util.EnumSet corners=widgetCorners(p.widget());
        return corners.isEmpty()?null:corners;
    }
    @SuppressWarnings("rawtypes")
    private static java.util.EnumSet frameCorners(rxJ g,double x,double y,double w,double h,java.util.EnumSet corners){
        if(corners!=null&&corners.isEmpty()){
            java.util.EnumSet alternate=squareNumericCorners(g,x,y,w,h);
            if(alternate!=null)return alternate;
        }
        return corners;
    }
    // Only the confirmed small border, never a containing panel or signal meter.
    private static Ieo surfaceTint(duh w,int panel){
        // Precisely scope matching the selected row to the arm/solo/mute group.
        if(panel==4&&stripButtonPath(panel,w.SLz(),w.skO(),compactPath(w))){
            Ieo row=arrangerHeaderSurround(w);
            if(row!=null)return row;
        }
        Ieo c=w.Tlk();
        if(panel!=7&&!neutralLauncherColor(c))return null;
        if(panel==4)return launcherTint(c,true);
        if(panel==5)return mixerTint(c);
        if(panel==2)return inspectorTint(c);
        if(panel==7){
            if(centralTransportControlPath(compactPath(w)))return displayFace();
            if(GlassState.transportButtons()){
                for(duh q=w.xxo();q!=null;q=q.xxo()){
                    eeC t=q.SCN();
                    if(t!=null&&"Grey 5".equals(String.valueOf(t.IFc()))&&windowChromeRole(q,"Grey 5")==2){
                        Ieo base=t.v33(q);if(neutralLauncherColor(base))c=base;break;
                    }
                    if(q instanceof aCe)break;
                }
            }
            if(!neutralLauncherColor(c))return null;
            float a=(float)(GlassState.chromeOpacity()/100);
            if(darkTest()&&GlassState.transportButtons())
                a=(float)(hierarchyOpacity(a*100,GlassState.hierarchyStrength(),-.40)/100);
            if(GlassState.effectiveTint()==2)return new Ieo((float)(GlassState.effectiveRed()/255),(float)(GlassState.effectiveGreen()/255),(float)(GlassState.effectiveBlue()/255),a);
            return GlassState.effectiveTint()==0?new Ieo(c.jaQ(),c.EwU(),c.qKA(),a):new Ieo(.08f,.08f,.09f,a);
        }
        return null;
    }
    private static Ieo fieldOutsideTint(duh w,int panel){
        boolean enabled=switch(panel){
            case 1->GlassState.browserEnabled();case 2->GlassState.inspectorEnabled();
            case 3->GlassState.deviceEnabled();case 4->GlassState.arrangerEnabled();
            case 5->GlassState.mixerEnabled();case 6->GlassState.editorEnabled();
            case 7->GlassState.chromeEnabled();default->false;
        };
        if(!enabled)return null;
        return surfaceTint(w,panel);
    }
    private static boolean paintInspectorFieldRect(duh w,rxJ g,ERB clip,Ieo tint){
        Ieo outside=surfaceTint(w,2);
        if(outside==null)return false;
        // Restrict the full-widget path to the exact dirty rectangle.
        g.AxB();
        try{
            g.NKN();g.TUp(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN());g.Iz2();
            fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),outside,false);
            g.YLV(glassTone(tint));g.NKN();g.v33(0,0,w.SLz(),w.skO(),pillRadius(w.SLz(),w.skO(),0,GlassState.controlRoundness(),false),widgetCorners(w));g.FSQ();
        }finally{g.LHs();}
        return true;
    }
    private static boolean paintRoundedStripBacking(duh w,rxJ g,int panel){
        if(!GlassState.controlPolish()||!horizontalPill(w))return false;
        duh host=w.xxo()==null?null:w.xxo().xxo();
        Ieo outside=surfaceTint(host==null?w:host,panel);
        if(outside==null)outside=surfaceTint(w,panel);
        Ieo stock=w.puN().CDr().v33(w);
        if(outside==null||!neutralLauncherColor(stock))return false;
        ERB b=g.ns_().jaQ(0,0,w.SLz(),w.skO());
        if(!safeStockRect(b.cSc(),b.cPL(),b.FSQ(),b.zeN(),w.SLz(),w.skO()))return false;
        Ieo tint=detailTint(stock,panel);
        g.AxB();
        try{
            fillGlassPath(g,b.cSc(),b.cPL(),b.FSQ(),b.zeN(),outside,false);
            g.YLV(glassTone(tint));g.NKN();g.v33(0,0,w.SLz(),w.skO(),pillRadius(w.SLz(),w.skO(),0,GlassState.controlRoundness(),false),java.util.EnumSet.allOf(bgM.class));g.FSQ();
        }finally{g.LHs();}
        detailApplied(w,"Rounded strip pan track",tint);return true;
    }
    @SuppressWarnings("rawtypes")
    /** The frame Bitwig is drawing right now. Its shape comes from calls that no other mod replaces. */
    private static final class FrameBox{rxJ g;double x,y,w,h,stock,radius;java.util.EnumSet excluded,corners;boolean saved,added;}
    private static final ThreadLocal<FrameBox> frameBox=ThreadLocal.withInitial(FrameBox::new);
    public static void enterFrame(rxJ g,double x,double y,double w,double h,java.util.EnumSet excluded){
        FrameBox b=frameBox.get();b.g=g;b.x=x;b.y=y;b.w=w;b.h=h;b.excluded=excluded;b.corners=null;b.stock=b.radius=0;b.saved=b.added=false;
    }
    public static void enterFrameInset(dxP style,rxJ g,double x,double y,double w,double h,java.util.EnumSet excluded){
        double line=style.TUp(g);enterFrame(g,x+line,y+line,w-2*line,h-2*line,excluded);
    }
    /** Bitwig paints what lies outside a rounded control. On glass that has to be the glass behind it. */
    public static void enterFrameCutout(rxJ g,double x,double y,double w,double h,java.util.EnumSet excluded){
        enterFrame(g,x,y,w,h,excluded);
        ControlPaint p=controlPaint.get();
        if(!GlassState.controlPolish()||p==null||!pillScope(g,x,y,w,h))return;
        try{
            Region region=region(p.widget());int panel=p.toolbar()?7:region==null?0:region.panel();
            if((panel==7&&GlassState.transportButtons()&&GlassState.chromeEnabled()&&GlassState.chromeOpacity()<100)
                ||(panel==2&&extraBackingEnabled(64))||(panel==4&&GlassState.arrangerEnabled()&&GlassState.arrangerOpacity()<100)
                ||(panel==5&&GlassState.mixerEnabled()&&GlassState.mixerOpacity()<100)){
                Ieo tint=surfaceTint(p.widget(),panel);
                if(tint!=null){tint=glassTone(tint);g.AxB();frameBox.get().saved=true;g.v33(KGE.valueOf("SOURCE"));g.YLV(tint);}
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("control-cutout"))GlassState.log("Control cutout fallback "+e);}}
    }
    public static void leaveFrame(){
        FrameBox b=frameBox.get();rxJ g=b.g;b.g=null;b.excluded=null;
        if(g==null)return;
        if(b.saved){b.saved=false;g.LHs();}
        Ieo line=frameLine.get();
        if(line==null)return;
        frameLine.remove();
        if(GlassState.liquid()&&b.corners!=null){g.AxB();try{g.v33(KGE.valueOf("OVER"));g.TUp(line);LiquidEdge.frame(g,b.x,b.y,b.w,b.h,b.radius,b.corners);}finally{g.LHs();}}
    }
    @SuppressWarnings("unchecked")
    /** Which corners are round. Bitwig squares some number fields; with rounded controls they get theirs back. */
    public static java.util.EnumSet frameSet(java.util.EnumSet corners){
        FrameBox b=frameBox.get();
        if(b.g==null)return corners;
        java.util.EnumSet wanted=frameCorners(b.g,b.x,b.y,b.w,b.h,corners);
        b.added=wanted!=corners;
        if(b.added)corners.addAll(wanted); // Bitwig made this copy for this one frame
        return b.corners=corners;
    }
    /** The corners as they will be asked for a moment later, only to know whether there are any. */
    private static java.util.EnumSet frameHasCorners(dxP style,FrameBox b,double stock){
        return stock==0||style.v33(b.excluded)?squareNumericCorners(b.g,b.x,b.y,b.w,b.h):ALL_CORNERS;
    }
    private static final java.util.EnumSet ALL_CORNERS=java.util.EnumSet.allOf(bgM.class);
    public static double frameArc(dxP style,rxJ g){
        double stock=style.v33(g);FrameBox b=frameBox.get();b.stock=stock;
        return b.g!=g?stock:frameRadius(g,b.x,b.y,b.w,b.h,stock,frameHasCorners(style,b,stock));
    }
    /** The filled part inside a line, half a pixel smaller. */
    public static double frameArcInner(double zero,double inner){
        FrameBox b=frameBox.get();rxJ g=b.g;
        if(g==null)return Math.max(zero,inner);
        double stock=Math.max(zero,b.stock-.5);long line=Math.round(g.YLV());
        return frameRadius(g,b.x+line,b.y+line,b.w-2*line,b.h-2*line,stock,b.corners);
    }
    /** Bitwig takes half the line off the result. */
    public static double frameArcLine(dxZ style,rxJ g){
        double stock=style.v33(g);FrameBox b=frameBox.get();
        if(b.g!=g)return stock;
        double half=.5*style.FHv(g.jaQ());b.radius=stock-half;
        return frameLine.get()!=null?stock:frameRadius(g,b.x,b.y,b.w,b.h,stock-half,frameHasCorners(style,b,stock))+half;
    }
    private static boolean subduedFrame(){return Boolean.TRUE.equals(transportGlassPaint.get());}
    // Keep the theme's full active-state outlines. Only neutral transparent toolbar buttons receive a subdued specular rim.
    public static Ieo frameShadeUpper(eeC theme,duh w){Ieo stock=theme.v33(w);return subduedFrame()?new Ieo(.91f,.93f,.96f,.32f):stock;}
    public static Ieo frameShadeLower(eeC theme,duh w){Ieo stock=theme.v33(w);return subduedFrame()?new Ieo(.60f,.64f,.69f,.16f):stock;}
    public static Ieo frameShadeLine(eeC theme,duh w){return subduedLine(theme.v33(w));}
    private static Ieo subduedLine(Ieo stock){
        if(!GlassState.controlPolish()||!subduedFrame())return stock;
        frameMode("OVER");return new Ieo(.83f,.86f,.91f,.24f);
    }
    /** A panel frame keeps the corners Bitwig gave it. */
    private static void plainCorners(){FrameBox b=frameBox.get();if(b.g!=null&&b.added)b.corners.clear();}
    /** Holds until Bitwig restores its own state after the line. */
    private static void frameMode(String mode){rxJ g=frameBox.get().g;if(g!=null)g.v33(KGE.valueOf(mode));}
    public static void pillGradientBorder(rxJ g,double x,double y,double w,double h,double r,Ieo a,Ieo b,java.util.EnumSet corners){
        if(corners!=null&&corners.isEmpty()){
            java.util.EnumSet alternate=squareNumericCorners(g,x,y,w,h);
            if(alternate!=null)corners=alternate;
        }
        // Keep the theme's full active-state outlines. Only neutral transparent
        // toolbar buttons receive a subdued specular rim.
        if(Boolean.TRUE.equals(transportGlassPaint.get())){
            a=new Ieo(.91f,.93f,.96f,.32f);
            b=new Ieo(.60f,.64f,.69f,.16f);
        }
        g.v33(x,y,w,h,frameRadius(g,x,y,w,h,r,corners),a,b,corners);
    }
    // The frame around the main panels and the boxes of the inspector. It used to stay solid grey, as did the tiny areas outside its corners.
    private static final ThreadLocal<Ieo> frameLine=new Slot<>();
    static final float FOCUS_LINE=.25f;
    /** The glass a panel frame lies on, or null when it is not one of the panels in the main window. */
    private static Ieo framePane(duh w){
        if(!darkTest()||!GlassState.surfaces())return null;
        String[] path=compactPath(w);
        if(!containsPath(path,"aCK")||containsPath(path,DEV+"hPR"))return null;
        Region r=region(w);
        if(r!=null&&r.panel()==2){
            if(!Surfaces.active(2))return null;
            Ieo behind=w.Tlk();
            return detailTint(neutralLauncherColor(behind)?behind:new Ieo(.1f,.1f,.1f,1f),2);
        }
        if(!GlassState.chromeEnabled()||GlassState.chromeOpacity()>=100)return null;
        return glassTone(new Ieo(.055f,.055f,.06f,(float)(GlassState.chromeOpacity()/100.0))); // as the gaps between the panels
    }
    /** The panel with keyboard focus keeps a soft line in the palette's own accent. */
    static Ieo focusLine(Ieo pane){
        int rgb=GlassState.classic()?-1:GlassState.tintAccentRgb();
        float r=rgb<0?.9f:((rgb>>>16)&255)/255f,g=rgb<0?.9f:((rgb>>>8)&255)/255f,b=rgb<0?.9f:(rgb&255)/255f;
        float a=FOCUS_LINE+(1-FOCUS_LINE)*pane.FHv(),keep=(1-FOCUS_LINE)*pane.FHv();
        return new Ieo((r*FOCUS_LINE+pane.jaQ()*keep)/a,(g*FOCUS_LINE+pane.EwU()*keep)/a,(b*FOCUS_LINE+pane.qKA()*keep)/a,a);
    }
    public static Ieo frameLineColor(eeC theme,duh w){
        frameLine.remove();
        Ieo stock=subduedLine(theme.v33(w));
        try{
            String role=String.valueOf(theme.IFc());boolean focused=role.equals("Panel Stroke (focused)");
            if(!focused&&!role.equals("Grey 5")||!darkTest())return stock;
            Ieo pane=framePane(w);
            if(pane!=null){
                if(GlassState.liquidBackdrop()){Region place=region(w);LiquidPanels.seen(place!=null&&place.panel()==2?place.root():w);}
                Ieo line=focused?focusLine(pane):pane;frameLine.set(line);frameMode("SOURCE");plainCorners();
                detailApplied(w,focused?"Focused panel frame":"Panel frame",line);return line;
            }
            return GlassState.surfaces()&&GlassState.vivid()?shellTint(stock):stock; // dialogs stay solid
        }catch(RuntimeException|AssertionError|LinkageError failure){frameLine.remove();GlassState.once("frame-line","Panel frame fallback: "+failure);return stock;}
    }
    private static boolean panelFrame(dxQ shape,duh w){
        return shape instanceof dxZ round&&Math.abs(round.v33(w)-4*w.bI())<.01;
    }
    @SuppressWarnings("rawtypes")
    public static void pillLineBorder(rxJ g,double x,double y,double w,double h,double r,java.util.EnumSet corners,double stroke){
        Ieo line=frameLine.get();
        if(line!=null){
            frameLine.remove();
            g.AxB();try{g.v33(KGE.valueOf("SOURCE"));g.TUp(line);g.v33(x,y,w,h,r,corners,stroke);
                if(GlassState.liquid()){g.v33(KGE.valueOf("OVER"));LiquidEdge.frame(g,x,y,w,h,r,corners);}}finally{g.LHs();}
            return;
        }
        if(corners!=null&&corners.isEmpty()){
            java.util.EnumSet alternate=squareNumericCorners(g,x,y,w,h);
            if(alternate!=null)corners=alternate;
        }
        double radius=frameRadius(g,x,y,w,h,r,corners);
        if(GlassState.controlPolish()&&Boolean.TRUE.equals(transportGlassPaint.get())){
            g.AxB();try{g.v33(KGE.valueOf("OVER"));g.YLV(new Ieo(.83f,.86f,.91f,.24f));g.v33(x,y,w,h,radius,corners,stroke);}finally{g.LHs();}
        }else g.v33(x,y,w,h,radius,corners,stroke);
    }
    @SuppressWarnings("rawtypes")
    public static void pillSquarePath(rxJ g,double x,double y,double w,double h){
        java.util.EnumSet corners=squareNumericCorners(g,x,y,w,h);
        if(corners==null)g.TUp(x,y,w,h);
        else g.v33(x,y,w,h,frameRadius(g,x,y,w,h,0,corners),corners);
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static Ieo rgb(int c,float alpha){return new Ieo(((c>>>16)&255)/255f,((c>>>8)&255)/255f,(c&255)/255f,alpha);}
    /** Menus and dashboard take the tint's hue instead of only a hint of it. */
    private static Ieo shellTint(Ieo original){
        if(original==null||GlassState.effectiveTint()!=2||!GlassState.dialogTint())return controlTint(original);
        int r=original.YEn(),g=original.d3J(),b=original.mQv();
        if(Math.max(r,Math.max(g,b))>115)return original;
        return rgb(GlassPalette.shellTintRgb((r<<16)|(g<<8)|b,(int)GlassState.effectiveRed(),(int)GlassState.effectiveGreen(),(int)GlassState.effectiveBlue()),original.FHv());
    }
    static double cardRadius(double w,double h,double scale){return Math.min(Math.min(w,h)/2,10*Math.max(1,scale));}
    /** Aero gloss and one gentle hover/press layer, shared by every repainted button. */
    private static void finishFace(rxJ g,duh w,double x,double y,double width,double height,double radius,java.util.EnumSet corners){
        g.v33(KGE.valueOf("OVER"));
        paintGloss(g,x,y,width,height,radius,corners,1f);
        float light=stateLight(buttonState(w));
        if(light!=0){
            g.YLV(light>0?new Ieo(1f,1f,1f,light):new Ieo(0f,0f,0f,-light));
            g.NKN();g.v33(x,y,width,height,radius,corners);g.FSQ();
        }
    }
    /** 0 idle, 1 pointer over, 2 pressed. */
    private static int buttonState(duh w){
        if(!(w instanceof dyz button))return 0;
        dyl state=button.Fit();return state==dyl.TUp?1:state==dyl.YLV?2:0;
    }
    static float stateLight(int state){return state==1?.06f:state==2?-.14f:0f;}
    private static void paintGloss(rxJ g,double x,double y,double width,double height,double radius,java.util.EnumSet corners,float strength){
        if(GlassState.liquid()){LiquidEdge.face(g,x,y,width,height,radius,corners,strength);return;}
        if(!GlassState.aero()||width<4||height<4)return;
        Zj3 brush=g.YLV(0d,y,0d,y+height);
        try{
            brush.v33(0d,new Ieo(1f,1f,1f,.36f*strength));brush.v33(.48d,new Ieo(1f,1f,1f,.12f*strength));
            brush.v33(.52d,new Ieo(1f,1f,1f,.01f));brush.v33(1d,new Ieo(.55f,.95f,1f,.16f*strength));
            g.v33(brush);g.NKN();g.v33(x,y,width,height,radius,corners);g.FSQ();
        }finally{brush.ix_();}
    }
    private static Ieo controlTint(Ieo original){
        if(original==null||!GlassState.integratedTheme()||GlassState.effectiveTint()!=2
            ||!GlassThemeRuntime.flat())return original;
        // Never reinterpret bright/custom accents or dedicated state colors as neutral backs.
        int r=original.YEn(),g=original.d3J(),b=original.mQv();
        if(GlassState.vivid()&&Math.max(r,Math.max(g,b))<=175&&toneable(r,g,b))return rgb(GlassPalette.vividFaceRgb((r<<16)|(g<<8)|b,tintRed(),tintGreen(),tintBlue()),original.FHv());
        if(Math.max(r,Math.max(g,b))>115||(Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>9&&!coolBacking(r,g,b)))return original;
        int rgb=GlassPalette.controlTintRgb((r<<16)|(g<<8)|b,
            (int)GlassState.effectiveRed(),(int)GlassState.effectiveGreen(),(int)GlassState.effectiveBlue());
        return new Ieo((rgb>>>16)/255f,((rgb>>>8)&255)/255f,(rgb&255)/255f,original.FHv());
    }
    /** Mute or solo that is switched on, on an inactive track: greyed, but still clearly lighter than its neighbours. */
    static boolean greyedActive(int panel,int r,int g,int b,float a){return panel==4&&a>=.55f&&Math.min(r,Math.min(g,b))>=106;}
    private static boolean paintPolishedButton(rxJ g,duh w,double x,double y,double width,double height,java.util.EnumSet states,Ieo c,int panel){
        Ieo outside=surfaceTint(w,panel);
        // An inactive track has a row color of its own. Without this its buttons fell back to Bitwig's square ones.
        if(outside==null&&panel==4)outside=launcherTint(new Ieo(.15f,.15f,.15f,1f),true);
        if(outside==null)return false;
        java.util.EnumSet corners=java.util.EnumSet.allOf(bgM.class);
        if(states!=null)corners.removeAll(states);
        double radius=(w instanceof dBc?pillRadius(width,height,0,GlassState.controlRoundness(),false):buttonRadiusFor(width,height,GlassState.buttonRadius(),Math.max(1,g.YLV())));
        boolean greyedOn=greyedActive(panel,c.YEn(),c.d3J(),c.mQv(),c.FHv());
        Ieo tint=!greyedOn&&neutralTransport(c.YEn(),c.d3J(),c.mQv(),c.FHv())?plainDetailTint(c,panel):c;
        if(tint.FHv()>c.FHv())tint=c;
        Ieo plain=tint;if(!greyedOn)tint=controlTint(tint);
        // Record, solo, mute and similar buttons stand out from a colored panel instead of sinking into it.
        if(tint!=plain&&GlassState.vivid()&&tint.FHv()<1)tint=new Ieo(tint.jaQ(),tint.EwU(),tint.qKA(),tint.FHv()+.35f*(1-tint.FHv()));
        g.AxB();
        try{
            // The outside is the same panel tint rather than the old rectangular stock fill.
            fillGlassPath(g,x,y,width,height,outside,false);
            g.YLV(tint);g.NKN();g.v33(x,y,width,height,radius,corners);g.FSQ();
            finishFace(g,w,x,y,width,height,radius,corners);
            // Soft, thin highlight instead of the two stock black border passes.
            if(!GlassState.liquid()&&width>3&&height>3){
                double inset=.5;
                g.v33(KGE.valueOf("OVER"));
                g.YLV(new Ieo(.83f,.86f,.91f,panel==7?.30f:.18f));
                g.v33(x+inset,y+inset,width-2*inset,height-2*inset,Math.max(0,radius-inset),corners,1);
            }
        }finally{g.LHs();}
        detailApplied(w,panel==7?"Soft transport face":panel==2?"Inspector compact button":"Strip button backing",tint);
        return true;
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static boolean paintDialogButton(rxJ g,duh w,double x,double y,double width,double height,java.util.EnumSet states,Ieo c){
        Ieo face=neutralTransport(c.YEn(),c.d3J(),c.mQv(),c.FHv())
            ?new Ieo(c.jaQ(),c.EwU(),c.qKA(),Math.min(c.FHv(),GlassState.dialogGlass()?(float)(GlassState.dialogOpacity()/100):1f)):c;
        face=controlTint(face);
        java.util.EnumSet corners=java.util.EnumSet.allOf(bgM.class);
        if(states!=null&&!settingsStandaloneField(compactPath(w))&&!anchoredMenuPath(compactPath(w)))corners.removeAll(states);
        if(corners.isEmpty()&&settingsStandaloneField(compactPath(w)))corners=java.util.EnumSet.allOf(bgM.class);
        double radius=menuRadius(width,height,(w instanceof dBc?pillRadius(width,height,0,GlassState.controlRoundness(),false):buttonRadiusFor(width,height,GlassState.buttonRadius(),Math.max(1,g.YLV()))),Math.max(1,g.YLV()));
        // A menu is its own window: replacing its pixels would show the project through the button.
        String blend=anchoredMenuPath(compactPath(w))?"OVER":"SOURCE";
        g.AxB();
        try{
            g.v33(KGE.valueOf(blend));g.YLV(face);g.NKN();g.v33(x,y,width,height,radius,corners);g.FSQ();
            finishFace(g,w,x,y,width,height,radius,corners);
            if(!GlassState.liquid()&&width>3&&height>3){g.v33(KGE.valueOf("OVER"));g.YLV(new Ieo(.83f,.86f,.91f,.18f));g.v33(x+.5,y+.5,width-1,height-1,Math.max(0,radius-.5),corners,1);}
        }finally{g.LHs();}
        detailApplied(w,"Dialog button",face);return true;
    }
    // Only the confirmed outer Display Background host. Preserve child readouts,
    // small utility groups, hit testing and the stock title/status geometry.
    static double transportDisplayRadius(double width,double height,double roundness,double scale){
        if(!Double.isFinite(width)||!Double.isFinite(height)||!Double.isFinite(roundness)||!Double.isFinite(scale)||width<=0||height<=0||scale<=0)return 0;
        return Math.min(Math.min(width,height)/2,Math.max(4*scale,height*.5*Math.max(0,Math.min(100,roundness))/100));
    }
    private static Ieo roundedTransportSurround(duh w){
        if(!darkTest()||!GlassState.chromeEnabled()||!GlassState.chromeTransport()||!GlassState.chromeDisplay()
            ||!GlassState.controlPolish()||w.getClass()!=dmM.class||w.SLz()<160||w.skO()>96)return null;
        eeC theme=w.SCN();if(theme==null)theme=w.HIc();
        if(theme==null||windowChromeRole(w,String.valueOf(theme.IFc()))!=4)return null;
        for(duh q=w.xxo();q!=null;q=q.xxo()){
            eeC t=q.SCN();if(t==null)t=q.HIc();
            if(t!=null&&windowChromeRole(q,String.valueOf(t.IFc()))==2){
                Ieo base=t.v33(q);if(!neutralLauncherColor(base))return null;
                Ieo c=GlassState.effectiveTint()==2?new Ieo((float)(GlassState.effectiveRed()/255),(float)(GlassState.effectiveGreen()/255),(float)(GlassState.effectiveBlue()/255),(float)(GlassState.chromeOpacity()/100)):
                    GlassState.effectiveTint()==0?new Ieo(base.jaQ(),base.EwU(),base.qKA(),(float)(GlassState.chromeOpacity()/100)):new Ieo(.08f,.08f,.09f,(float)(GlassState.chromeOpacity()/100));
                return hierarchySurface(new Pending(base,7,q,2),c);
            }
            if(q instanceof aCe)break;
        }
        return null;
    }
    private static volatile Ieo transportFace;
    static Ieo laidOver(Ieo top,Ieo below){
        float a=top.FHv(),b=below.FHv()*(1-a),sum=a+b;if(sum<=0)return top;
        return new Ieo((top.jaQ()*a+below.jaQ()*b)/sum,(top.EwU()*a+below.EwU()*b)/sum,(top.qKA()*a+below.qKA()*b)/sum,sum);
    }
    /** The CPU and disk meters in the toolbar: the display they lie in, a little darker, instead of an opaque bar. */
    private static boolean transportMeterSlot(aEz widget,rxJ g,Ieo original){
        Ieo face=transportFace;
        if(face==null||original.YEn()>Math.max(original.d3J(),original.mQv())+30)return false; // red: overloaded
        ERB clip=g.ns_().jaQ(0,0,widget.SLz(),widget.skO());
        if(!safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),widget.SLz(),widget.skO()))return false;
        boolean lit=printing!=null;float shade=lit?.16f:.30f,a=face.FHv()+(1-face.FHv())*shade,keep=face.FHv()*(1-shade)/a;
        Thread before=printing;g.AxB();try{
            printing=null; // this is paper, not print
            g.v33(KGE.valueOf("SOURCE"));g.TUp(new Ieo(face.jaQ()*keep,face.EwU()*keep,face.qKA()*keep,a)); // no tone: it would be lighter than the display again
            g.NKN();g.TUp(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN());g.FSQ();
        }finally{printing=before;g.LHs();}
        return true;
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static boolean paintTransportDisplayCapsule(duh w,rxJ g,ERB rect,Ieo face){
        try{
            Ieo outside=roundedTransportSurround(w);transportFace=face;if(outside==null)return false;
            boolean lit=GlassState.litDisplay(),over=GlassState.vivid()&&!lit;
            if(over)transportFace=laidOver(glassTone(face),glassTone(outside)); // what the meters in it have to match
            ERB clip=rect.jaQ(0,0,w.SLz(),w.skO());
            if(!safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO()))return false;
            g.AxB();try{
                // SOURCE writes the parent tint into the clipped old corners;
                // intersect the rounded shape with the same dirty rectangle.
                fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),outside,false);
                g.NKN();g.TUp(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN());g.Iz2();
                double width=w.SLz(),height=w.skO(),radius=transportDisplayRadius(w.SLz(),w.skO(),GlassState.controlRoundness(),Math.max(1,g.YLV()));java.util.EnumSet all=java.util.EnumSet.allOf(bgM.class);
                if(over)g.v33(KGE.valueOf("OVER")); // it used to replace the bar, which took all color out of it
                Zj3 light=lit?g.YLV(0d,0d,0d,height):null;
                try{
                    if(light!=null){ // more light at the top, as on a sheet of glass
                        for(double[] stop:new double[][]{{0,1.22},{.45,1},{1,.90}})light.v33(stop[0],new Ieo(face.jaQ(),face.EwU(),face.qKA(),(float)Math.min(1,face.FHv()*stop[1])));
                        g.v33(light);
                    }else g.TUp(glassTone(face));
                    g.NKN();g.v33(0,0,width,height,radius,all);g.FSQ();
                }finally{if(light!=null)light.ix_();}
                if(lit){
                    g.v33(KGE.valueOf("OVER"));paintGloss(g,0,0,width,height,radius,all,.6f);
                    if(!GlassState.liquid()){g.YLV(new Ieo(1f,1f,1f,.26f));g.v33(.5,.5,width-1,height-1,Math.max(0,radius-.5),all,1);}
                }
            }finally{g.LHs();}
            litDisplay=GlassState.litDisplay()?new java.lang.ref.WeakReference<>(w):null;
            detailApplied(w,"Rounded transport display shell (standard fill)",face);
            return true;
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("beta6-transport-shell","Transport rounded shell fallback: "+e);return false;}
    }

    // One light physical-pixel stroke. Foreground meter colors and marker are
    // untouched; do not draw in mixer, Inspector or a device panel.
    static float arrangerOutlineAlpha(double strength){
        return Double.isFinite(strength)?(float)(Math.max(0,Math.min(100,strength))/100):0;
    }
    private static void paintArrangerControlOutline(duh w,rxJ g,double radius){
        float alpha=arrangerOutlineAlpha(GlassState.arrangerOutline());if(alpha<=0||w.SLz()<=3||w.skO()<=3)return;
        if(!safeLauncherBounds(w,g))return;
        g.AxB();try{
            g.v33(KGE.valueOf("OVER"));
            if(GlassState.liquid()){LiquidEdge.groove(g,w.SLz(),w.skO(),radius,java.util.EnumSet.allOf(bgM.class));return;}
            g.YLV(new Ieo(.85f,.88f,.92f,alpha));
            g.v33(.5,.5,w.SLz()-1,w.skO()-1,Math.max(0,radius-.5),java.util.EnumSet.allOf(bgM.class),1);
        }finally{g.LHs();}
    }
    private static void paintArrangerMeterOutline(duh w,rxJ g){
        if(!GlassState.arrangerEnabled()||!GlassState.arrangerMeters()||!GlassState.beta3Details()||GlassState.arrangerOutline()<=0
            ||w.getClass()!=dmM.class||w.SLz()>32||w.skO()>256)return;
        eeC t=w.SCN();if(t==null)return;
        if(!arrangerMeterShellPath(4,String.valueOf(t.IFc()),w.SLz(),w.skO(),compactPath(w)))return;
        Region r=region(w);if(r==null||r.panel()!=4||!neutralLauncherColor(t.v33(w)))return;
        paintArrangerControlOutline(w,g,0);
    }
    private static void paintToolbarUtilityBacking(duh w,rxJ g){
        if(!darkTest()||!GlassState.chromeEnabled()||!GlassState.chromeTransport()
            ||!GlassState.transportButtons()||!GlassState.iconOnlyTopbar()||GlassState.chromeOpacity()>=100||w.getClass()!=dmM.class)return;
        try{
            eeC theme=w.SCN();if(theme==null||windowChromeRole(w,String.valueOf(theme.IFc()))!=6
                ||!neutralLauncherColor(theme.v33(w)))return;
            Ieo tint=surfaceTint(w,7);if(tint==null)return;
            ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
            if(!safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO()))return;
            g.AxB();try{fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),tint,false);}finally{g.LHs();}
            detailApplied(w,"Toolbar utility group matching surface",tint);
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("dev98-toolbar-group"))GlassState.log("Toolbar group fallback: "+e);}}
    }
    // Beta 3.2: restricted structural paths, no global theme or native changes.
    private static boolean beta3DeviceDetails(){
        return darkTest()&&GlassState.beta3Details()&&GlassState.deviceEnabled()&&GlassState.deviceOpacity()<100;
    }
    static boolean layerRowPath(int panel,String theme,long w,long h,String... p){
        return panel==3&&w>=24&&w<=2048&&h>=12&&h<=128
            &&("Grey 3".equals(theme)||"Grey 4".equals(theme)||"Grey 5".equals(theme)||"Grey 6".equals(theme)||"Grey 0".equals(theme))
            &&(startsPath(p,DEV+"KdV","dVP","dVD","dTa","dmM","dSl")
                ||startsPath(p,DEV+"lYK","dVP","dVD","dTa","dmM","dSl",DEV+"VyS"))
            &&deviceListRoot(p);
    }
    // Dev 16: the Dev 13 scan exposed narrow nested FX row backings on
    // Ajq, built by hMK inside the Msg/H3Y device-settings root. Unlike
    // KdV layer meters these have no Ozp ancestor. Preserve send-level
    // fills, meter signals and peak colours; only replace their backings.
    static boolean nestedFxMeterRowPath(String... p){
        if(!deviceListRoot(p)||!orderedPath(p,"bBN","dTa","dmM","dSl","dVa",DEV+"Msg",DEV+"H3Y","aYi"))return false;
        for(int i=0;i<Math.min(p.length,12);i++)
            if(startsPathAt(p,i,DEV+"Ajq","dVP","dVD","doz","dRZ",DEV+"hMK"))return true;
        return false;
    }
    static boolean nestedFxMeterPainterPath(String... p){
        return startsPath(p,"aEz","dVD","ave","dmM","dVD","dmM","dVD",DEV+"Ajq")&&nestedFxMeterRowPath(p);
    }
    static boolean nestedFxMeterBackingPath(int panel,String theme,long w,long h,String... p){
        if(panel!=3||w<2||w>48||h<4||h>128||!nestedFxMeterRowPath(p))return false;
        if("Grey 0".equals(theme))return startsPath(p,"dmM","dmM","dVD","dmM","dVD",DEV+"Ajq");
        return "Display Background".equals(theme)&&(startsPath(p,"dmM","dmM","dVD","ave","dmM","dVD","dmM","dVD",DEV+"Ajq")
            ||startsPath(p,"dmM","dVD","ave","dmM","dVD","dmM","dVD",DEV+"Ajq"));
    }
    static boolean layerControlPath(String... p){
        return deviceListRoot(p)&&(orderedPath(p,DEV+"KdV","dVP","dVD","dTa","dmM","dSl")||
            orderedPath(p,DEV+"lYK","dVP","dVD","dTa","dmM","dSl",DEV+"VyS"));
    }
    static boolean layerSliderPath(long w,long h,String... p){
        return w>=8&&w<=384&&h>=4&&h<=64&&startsPath(p,"dMn","aoD")&&layerControlPath(p);
    }
    static boolean layerMeterBackingPath(int panel,String theme,long w,long h,String... p){
        return panel==3&&"Display Background".equals(theme)&&w>=2&&w<=48&&h>=4&&h<=128
            &&startsPath(p,"dmM")&&layerControlPath(p)
            &&!containsPath(p,DEV+"hPR");
    }
    static boolean breadcrumbBackingPath(int panel,String theme,long w,long h,String... p){
        return panel==3&&"Grey 0".equals(theme)&&w>=12&&w<=2048&&h>=48&&h<=1024
            &&(startsPath(p,"dVD","dVS","bBN","dTa","dmM","dSl","dVa")
                ||startsPath(p,"dmM","dmM","dmM",DEV+"oRo","dVD","dVS","bBN","dTa","dmM","dSl","dVa"))
            &&orderedPath(p,DEV+"Msg",DEV+"H3Y","dVG","aYi")&&!containsPath(p,DEV+"Ozp");
    }
    static boolean arrangerMeterShellPath(int panel,String theme,long w,long h,String... p){
        return panel==4&&"Display Background".equals(theme)&&w>=2&&w<=32&&h>=8&&h<=256
            &&startsPath(p,"dmM","dVD","dmM","btx")&&headerPath(p)
            &&(startsPath(p,"dmM","dVD","dmM","btx","dWI","dVD","dng","btK")
                ||startsPath(p,"dmM","dVD","dmM","btx","btg","dng","dWI","dVD","dVD","dmX"));
    }
    static int compactMeterFramePath(int panel,long w,long h,String... p){
        if(w<2||w>64||h<8||h>256)return 0;
        if(!(startsPath(p,"dmM","dVD","ave")||startsPath(p,"dmM","dmM","dVD","ave")))return 0;
        if(panel==4&&headerPath(p))return 4;
        if(panel==3&&(layerControlPath(p)
            ||nestedFxMeterBackingPath(panel,"Display Background",w,h,p)))return 3;
        if(panel==2&&orderedPath(p,"ave","aqm","aqj","bDF","aXN")&&!containsPath(p,"aYw"))return 2;
        return 0;
    }
    static boolean layerOuterMeterPath(int panel,long w,long h,String... p){
        return panel==3&&w>=2&&w<=48&&h>=8&&h<=128&&layerControlPath(p)
            &&(startsPath(p,"dmM","dVD","dmM","dVD","dmM","dng")||
                startsPath(p,"dmM","dVD","dmM","dng"));
    }
    private static boolean hasMeterDescendant(duh w,int depth){
        if(w==null||depth<0)return false;
        if(w instanceof ave)return true;
        if(depth==0)return false;
        for(int i=0;i<w.dez();i++)if(hasMeterDescendant(w.n_(i),depth-1))return true;
        return false;
    }
    private static int compactMeterFramePanel(duh w){
        if(!darkTest()||!GlassState.beta3Details()||w.getClass()!=dmM.class||w.SLz()>64||w.skO()>256)return 0;
        Region r=region(w);if(r==null||r.panel()==5)return 0;
        String[] p=compactPath(w);
        int role=compactMeterFramePath(r.panel(),w.SLz(),w.skO(),p);
        // The narrow layer wrapper shares its ancestry with volume/pan. Only
        // take over the wrapper when it actually contains an ave meter.
        if(role==0&&layerOuterMeterPath(r.panel(),w.SLz(),w.skO(),p)&&hasMeterDescendant(w,2))role=3;
        return switch(role){
            case 4->arrangerVolumePolishEnabled()&&GlassState.arrangerMeters()?4:0;
            case 3->beta3DeviceDetails()&&extraBackingEnabled(48)?3:0;
            case 2->GlassState.inspectorEnabled()&&GlassState.inspectorFaders()&&GlassState.stripFrames()&&GlassState.inspectorOpacity()<100?2:0;
            default->0;
        };
    }
    private static void paintCompactMeterFrame(duh w,rxJ g){
        int panel=compactMeterFramePanel(w);if(panel==0)return;
        eeC theme=w.SCN();if(theme==null)theme=w.HIc();
        if(theme!=null){Ieo stock=theme.v33(w);if(stock!=null&&!neutralLauncherColor(stock)
            &&!(panel==3&&layerControlPath(compactPath(w))&&stock.FHv()==0))return;}
        Ieo tint=panel==4?arrangerVolumeSurround(w):null;
        if(tint==null)tint=panel==3?deviceControlSurround(w,w.puN().CDr().v33(w)):surfaceTint(w,panel);
        if(tint==null)return;
        ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
        if(!safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO()))return;
        g.AxB();try{fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),tint,false);}finally{g.LHs();}
        detailApplied(w,"Compact meter frame glass",tint);
    }
    static boolean meterDividerPath(int panel,long w,long h,String... p){
        if(panel==3&&w>=2&&w<=64&&h>=8&&h<=256&&layerControlPath(p)
            &&(startsPath(p,"dVD","ave")||startsPath(p,"dVD","dmM","dVD","ave")
                ))return true;
        if(!startsPath(p,"dVD","dmM","dmM","dVD","ave"))return false;
        String[] inner=java.util.Arrays.copyOfRange(p,1,p.length);
        return compactMeterFramePath(panel,w,h,inner)!=0;
    }
    static boolean automationFramePath(int panel,long w,long h,String... p){
        return panel==4&&w>=8&&w<=64&&h>=8&&h<=256&&startsPath(p,"dmM")&&containsPath(p,"bsW")&&containsPath(p,"aXY");
    }
    private static boolean holdsSlider(duh w,int depth){
        if(w instanceof aoD)return true;
        if(w==null||depth<=0)return false;
        for(int i=0;i<Math.min(6,w.dez());i++)if(holdsSlider(w.n_(i),depth-1))return true;
        return false;
    }
    private static boolean automationSliderFrame(duh w){
        if(!darkTest()||!GlassState.arrangerEnabled()||!GlassState.controlPolish()||GlassState.arrangerOpacity()>=100||w.getClass()!=dmM.class)return false;
        Region r=region(w);
        return r!=null&&automationFramePath(r.panel(),w.SLz(),w.skO(),compactPath(w))&&holdsSlider(w,4);
    }
    static boolean arrangerSeparatorPath(int panel,boolean vertical,String... p){
        // The list of automation lanes is a layout type of its own.
        if(panel==4&&vertical&&startsAny(p,"dVD","dVP")&&containsPath(p,"bsW")&&containsPath(p,"aXY")&&!containsPath(p,"aYi"))return true;
        return panel==4&&vertical&&startsPath(p,"dVD")&&containsPath(p,"aXY")
            &&(containsPath(p,"btY")||containsPath(p,"btH")||startsPath(p,"dVD","aXY"))
            &&!containsPath(p,"btx")&&!containsPath(p,"aYi");
    }
    static boolean editorSeparatorPath(int panel,String... p){
        return panel==6&&containsPath(p,"aZa")&&(containsPath(p,"aFP")||containsPath(p,"aGb")||containsPath(p,"aJq"))
            &&(startsPath(p,"dVa","dVS","aIA")||startsPath(p,"dVa","dVa","dVS","aIA")
                ||startsPath(p,"dVa","dVS","dVa","dVS","aIA")
                ||startsPath(p,"dVD","dVD","dWI","dVD","dVD","dVD","aFP")
            ||startsPath(p,"dVD","dVD","dWI","dVD","dVD","dVD","aJq")
                ||startsPath(p,"dVD","dVD","dWI","dVD","dVD","dVD","aGb"))
            &&!containsPath(p,TL+"Ntj");
    }
    private static Ieo editorSeparatorTint(duh widget,Ieo original){
        if(original==null||!darkTest()||!GlassState.editorEnabled()||!GlassState.editorTools()||GlassState.editorOpacity()>=100
            ||!neutralChainCounter(original.YEn(),original.d3J(),original.mQv(),original.FHv()))return original;
        Region r=region(widget);
        if(r==null||!editorSeparatorPath(r.panel(),compactPath(widget)))return original;
        if(GlassState.opacityScan())OpacityScanner.focus(widget,"Dev20 editor lane separator");
        float line=(float)(.06+.20*GlassState.dividerBrightness()/100);
        if(GlassState.classic()&&containsPath(compactPath(widget),"aIA"))line*=classicLaneLine(classicLaneAlpha((float)(GlassState.editorOpacity()/100)));
        return new Ieo(.90f,.90f,.90f,line);
    }
    public static Ieo editorSplitterColor(eeC theme,duh widget){
        Ieo original=theme.v33(widget);
        try{return editorSeparatorTint(widget,original);}catch(RuntimeException|AssertionError|LinkageError ignored){return original;}
    }
    public static Ieo narrowDividerColor(eeC theme,duh widget){
        Ieo original=theme.v33(widget),known=narrowDividerNow(original,widget);
        if(known!=original||!quietable(original))return known;
        Region r=region(widget);
        return r!=null&&(r.panel()==5?GlassState.mixerEnabled():r.panel()==3&&GlassState.deviceEnabled())?quiet(original):original;
    }
    private static Ieo narrowDividerNow(Ieo original,duh widget){
        if(!darkTest()||original==null)return original;
        try{
            if(!neutralChainCounter(original.YEn(),original.d3J(),original.mQv(),original.FHv()))return original;
            Region r=region(widget);if(r==null||r.panel()==5)return original;
            int panel=r.panel();String[] p=compactPath(widget);
            if(panel==4&&sceneDividerPath(panel,p)&&sceneDetailsEnabled()){
                if(GlassState.opacityScan())OpacityScanner.focus(widget,"Dev29 scene layout divider");
                return sceneBrush(GlassState.dividerBrightness());
            }
            if(!GlassState.beta3Details())return original;
            if(GlassState.arrangerEnabled()&&GlassState.arrangerOpacity()<100&&widget instanceof dVD layout
                &&arrangerSeparatorPath(panel,layout.gJp()==RK.TUp,p)){
                if(GlassState.opacityScan())OpacityScanner.focus(widget,"Dev19 arranger separator");
                float line=(float)(.06+.20*GlassState.dividerBrightness()/100);
                if(GlassState.classic()&&containsPath(p,TL+"kid"))line*=classicLaneLine(GlassState.arrangerOpacity()/100);
                return new Ieo(.90f,.90f,.90f,line);
            }
            if(panel==6&&widget instanceof dVD layout&&layout.gJp()==RK.TUp)return editorSeparatorTint(widget,original);
            boolean meter=meterDividerPath(panel,widget.SLz(),widget.skO(),p)
                &&(panel==4?arrangerVolumePolishEnabled()&&GlassState.arrangerMeters():panel==3?beta3DeviceDetails()&&extraBackingEnabled(48):GlassState.inspectorEnabled()&&GlassState.inspectorFaders()&&GlassState.stripFrames()&&GlassState.inspectorOpacity()<100);
            boolean layer=panel==3&&beta3DeviceDetails()&&GlassState.deviceLists()&&widget.SLz()<=2048&&widget.skO()<=128
                &&startsPath(p,"dVD",DEV+"KdV","dVP","dVD","dTa","dmM","dSl")&&orderedPath(p,DEV+"Ozp","aYi");
            if(meter||layer){
                if(GlassState.opacityScan()&&panel==3&&layerControlPath(p))OpacityScanner.focus(widget,"Dev20 layer meter static divider");
                return new Ieo(original.jaQ(),original.EwU(),original.qKA(),original.FHv()*.12f);
            }
        }catch(RuntimeException|AssertionError|LinkageError ignored){}
        return original;
    }
    static boolean chainCounterPath(long w,long h,String... p){
        return w>=4&&w<=128&&h>=4&&h<=64&&(startsPath(p,"aoQ","dXc","dmM","asN")||startsPath(p,"aoQ")&&containsPath(p,"aWf"))
            &&orderedPath(p,DEV+"Ozp","aYi")&&!containsPath(p,DEV+"hPR")&&!containsPath(p,"auw");
    }
    static boolean neutralChainCounter(int r,int g,int b,float a){
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));
        return Float.isFinite(a)&&a>0&&a<=1&&max<=110&&(max-min<=12||coolBacking(r,g,b));
    }
    private static Ieo softenChainCounter(duh w,Ieo c,float scale){
        if(!beta3DeviceDetails()||!GlassState.controlPolish()||!extraBackingEnabled(70)||c==null)return c;
        try{
            if(neutralChainCounter(c.YEn(),c.d3J(),c.mQv(),c.FHv())&&chainCounterPath(w.SLz(),w.skO(),compactPath(w))){
                if(GlassState.detailedLog()&&GlassState.claimLog("beta3-chain-count"))GlassState.log("Chain counter: neutral slots and frame softened");
                if(containsPath(compactPath(w),"aWf"))scale=.45f; // on a drum pad the squares are the only hint of its devices
                return new Ieo(c.jaQ(),c.EwU(),c.qKA(),c.FHv()*scale);
            }
        }catch(RuntimeException|AssertionError|LinkageError ignored){}
        return c;
    }
    public static Ieo chainCounterSlotColor(eeC theme,duh widget){
        return softenChainCounter(widget,theme.v33(widget),.10f);
    }
    public static Ieo chainCounterFrameColor(aoQ widget){
        return softenChainCounter(widget,widget.iE(),.15f);
    }
    static int edgeShadePath(String... p){
        if(startsPath(p,"dTa","dmM","dSl","dVa",DEV+"Msg",DEV+"H3Y","dVG","aYi"))return 3;
        if(startsPath(p,"dTa")&&containsPath(p,"cFv"))return 1;
        if(startsPath(p,"dTa")&&orderedPath(p,"cEy","cEr"))return 9;
        // Exact Dashboard settings scrollbar viewport observed in opacity scan;
        // not packages, help, popup browser or other scrollable views.
        if(startsPath(p,"dTa","dmM","dSl","dmM","drg","dVG","dXo","dmM","dVD","cGK")
            &&orderedPath(p,"cGK","doz","aAY","aCe"))return 8;
        return 0;
    }
    public static Ieo panelEdgeShadeColor(eeC theme,duh widget){
        Ieo original=theme.v33(widget);
        if(!darkTest()||!GlassState.edgeShadeRemoval()||original==null)return original;
        try{
            if(!neutralChainCounter(original.YEn(),original.d3J(),original.mQv(),original.FHv()))return original;
            int panel=edgeShadePath(compactPath(widget));
            if((panel==1&&GlassState.browserEnabled()&&GlassState.panelOpacity(1)<100)||(panel==3&&GlassState.deviceEnabled()&&GlassState.deviceOpacity()<100)||(panel==8&&GlassState.dialogGlass()&&GlassState.dialogOpacity()<100)||(panel==9&&extraBackingEnabled(66))){
                if(GlassState.detailedLog()&&GlassState.claimLog("beta3-edge-shading:"+panel))GlassState.log("Viewport edge shading removed, panel="+panel);
                return new Ieo(original.jaQ(),original.EwU(),original.qKA(),0f);
            }
        }catch(RuntimeException|AssertionError|LinkageError ignored){}
        return original;
    }
    static boolean iconOnlyNeutralButton(boolean enabled,boolean toolbar,int r,int g,int b,float a){
        return enabled&&toolbar&&neutralTransport(r,g,b,a);
    }
    static boolean toolbarAccentPath(long w,long h,String... p){
        return w>=1&&w<=512&&h>=1&&h<=96&&transportPath(p)&&!containsPath(p,"aYi")
            &&(startsPath(p,"dMN")||startsPath(p,"bfg")||startsPath(p,"bfh")||startsPath(p,"dpV")||startsPath(p,"eck")||startsPath(p,"dMY")||startsPath(p,"apZ")||startsPath(p,"aEz"));
    }
    static boolean toolbarAccentEligible(String theme,int r,int g,int b,float a){
        return Float.isFinite(a)&&a>0&&a<=1&&b>=70&&b>=r+24&&g>=r+12
            &&(b>=g-15)&&("Accent (hitech)".equals(theme)||b>=110&&g>=45&&b>=r+50);
    }
    static boolean stockOrangeAccent(int r,int g,int b,float a){
        return Float.isFinite(a)&&a>0&&a<=1&&r>=220&&g>=95&&g<=175&&b<=75&&r>=g+55&&g>=b+45;
    }
    static boolean protectedButtonColor(int r,int g,int b){
        return r>=135&&r>=g+75&&g<85&&b<95;
    }
    static float readableAccentBlend(float r,float g,float b){
        float brightness=.2126f*r+.7152f*g+.0722f*b;
        return brightness>=.58f?0f:Math.min(1f,(.58f-brightness)/(1f-brightness));
    }
    private static boolean startsAny(String[] path,String... leaves){
        if(path.length==0)return false;
        for(String leaf:leaves)if(leaf.equals(path[0]))return true;
        return false;
    }
    static boolean inspectorButtonPath(int panel,long w,long h,String... p){
        if(w<8||w>512||h<8||h>48||containsPath(p,DEV+"hPR")||containsPath(p,"aYi"))return false;
        if(panel==2&&startsPath(p,"aJn")&&orderedPath(p,"aJt","aMe","aXN"))return true;
        if(!startsAny(p,"dzk","dyX","dyD","dzh","dBc","dpV","dMN")&&!inspectorEventFieldPath(panel,w,h,p))return false;
        // Inspector body and the header/tab owner, including the aIG layer inspector.
        return panel==2&&(containsPath(p,"aXN")||containsPath(p,"aLF"));
    }
    static boolean inspectorVolumePath(int panel,long w,long h,String... p){
        return panel==2&&w>=8&&w<=512&&h>=6&&h<=512&&startsPath(p,"dMn","aoD")
            &&orderedPath(p,"bDF","aXN")&&!containsPath(p,"aYi")&&!containsPath(p,DEV+"hPR");
    }
    static boolean editorButtonPath(int panel,long w,long h,String... p){
        if(panel!=6||w<8||w>256||h<8||h>48||!startsAny(p,"dzk","dyz","dzh","dyX","dyD","dBc","dpV","dMN")
            ||containsPath(p,TL+"Ntj")||containsPath(p,"aYi")||!containsPath(p,"aZa"))return false;
        if(!containsPath(p,"aFP")&&!containsPath(p,"aGb")&&!containsPath(p,"aJq"))return false;
        return startsPath(p,"dzk","dWx","dzB","dVD","dmM","dmM","dWI")
            ||startsPath(p,"dzk","dWn","dmM",TL+"xuO",TL+"FsW")
            ||containsPath(p,TL+"ftS")||containsPath(p,TL+"FsW")
            ||containsPath(p,TL+"dDT")||containsPath(p,TL+"EXl")||containsPath(p,TL+"ohI")
            ||containsPath(p,TL+"jsS")||containsPath(p,TL+"Qo")
            ||startsPath(p,"dzk","dVD","dmM","dmM","dWI","dVD","dVD","dVD","aFP")
            ||startsPath(p,"dzk","dVD","dmM","dmM","dWI","dVD","dVD","dVD","aJq")
            ||startsPath(p,"dzk","dVD","dmM","dmM","dWI","dVD","dVD","dVD","aGb");
    }
    static boolean minimalDeviceButtonPath(int panel,long w,long h,String... path){
        return panel==3&&w>=8&&w<=384&&h>=8&&h<=48
            &&(startsAny(path,"dzk","dyX","dzh","dyD","dBc","bhl","dyz","dpV","dMN")
                ||startsPath(path,"dAH","dVP","dAK","apd")||startsPath(path,"dAH","dVY","dAD","apg"))
            &&!containsPath(path,DEV+"hPR")
            &&(deviceFacePath(panel,w,h,path)||containsPath(path,"dWx")&&containsPath(path,"aYi")
                ||orderedPath(path,DEV+"Ozp","aYi")&&(containsPath(path,DEV+"q3x")||orderedPath(path,"dVS","dng",DEV+"cHc","aPV")));
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static boolean paintMinimalDeviceButton(rxJ g,duh w,double x,double y,double width,double height,java.util.EnumSet states,Ieo c,int panel){
        c=controlTint(c);
        float a=Math.min(c.FHv(),Math.max(.24f,Math.min(.60f,(float)(GlassState.panelOpacity(panel)/100f+.10f))));
        if(panel==2&&inspectorEventFieldPath(panel,w.SLz(),w.skO(),compactPath(w)))
            a=Math.min(c.FHv(),Math.max(a,inspectorFieldAlpha(GlassState.inspectorOpacity())));
        Ieo face=new Ieo(c.jaQ(),c.EwU(),c.qKA(),a);
        java.util.EnumSet corners=java.util.EnumSet.allOf(bgM.class);
        if(states!=null)corners.removeAll(states);
        double radius=buttonRadiusFor(width,height,GlassState.buttonRadius(),Math.max(1,g.YLV()));
        g.AxB();try{
            if(panel==6){
                Ieo outside=new Ieo(c.jaQ(),c.EwU(),c.qKA(),(float)(GlassState.editorOpacity()/100));
                fillGlassPath(g,x,y,width,height,outside,false);
            }
            g.v33(KGE.valueOf("OVER"));g.YLV(face);g.NKN();g.v33(x,y,width,height,radius,corners);g.FSQ();
            finishFace(g,w,x,y,width,height,radius,corners);
            if(!GlassState.liquid()&&width>3&&height>3){g.YLV(new Ieo(.83f,.86f,.91f,.13f));g.v33(x+.5,y+.5,width-1,height-1,Math.max(0,radius-.5),corners,1);}
        }finally{g.LHs();}
        detailApplied(w,panel==6?"Dev20 flat editor button":"Flat device button",face);return true;
    }
    static boolean centralTransportControlPath(String... p){
        return orderedPath(p,"dmM","dng","dXc","dmM","dVD","dVt","aBT","aZT","aBI","aCe");
    }
    static boolean idleToolbarBackground(int r,int g,int b,float a){
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));
        return Float.isFinite(a)&&a>=0&&a<=1&&(a==0||max<=155&&(max-min<=9||coolButton(r,g,b)));
    }
    private static boolean paintIconOnlyTopbar(rxJ g,duh w,double x,double y,double width,double height){
        Ieo outside=surfaceTint(w,7);
        if(outside==null)return false;
        boolean central=centralTransportControlPath(compactPath(w));
        g.AxB();try{
            // The numeric transport display already owns this background.
            // Do not stamp the outer toolbar tint into its tiny buttons.
            if(!central)fillGlassPath(g,x,y,width,height,outside,false);

        }finally{g.LHs();}
        if(!central)detailApplied(w,"Icon-only toolbar backing",outside);
        else if(GlassState.opacityScan())OpacityScanner.observe(w,null,null,"Central transport icon-only, underlying display retained");
        return true;
    }
    // Grouped toolbar: one rounded capsule behind each run of neighbouring buttons.
    private static boolean toolbarGroupsEnabled(){
        return darkTest()&&GlassState.toolbarGroups()&&GlassState.transportButtons()&&GlassState.chromeEnabled()
            &&GlassState.chromeTransport()&&GlassState.chromeOpacity()<100;
    }
    static boolean toolbarGroupPath(String... p){
        return p.length>0&&("dWx".equals(p[0])||"dVD".equals(p[0]))&&!containsPath(p,"dng")
            &&(orderedPath(p,"dVt","aBT","aZT","aBI","aCe")||transportPath(p));
    }
    private static boolean toolbarGroupItem(duh w){
        return w!=null&&w.SLz()>=14&&w.skO()>=14&&w.skO()<=64&&(w.SLz()<=160&&containsToolbarButton(w,w.SLz()*3/4,3)||toolbarShortcutStrip(w));
    }
    /** The actions pinned beside a toolbar menu, such as undo and redo next to EDIT. */
    private static boolean toolbarShortcutStrip(duh w){
        if(w.getClass()!=dVP.class||w.SLz()>1024)return false;
        int buttons=0;
        for(int i=0;i<Math.min(64,w.dez());i++){
            duh child=w.n_(i);if(!w.SRI(child)||child.SLz()<=0)continue;
            if(child.SLz()>160||!containsToolbarButton(child,child.SLz()*3/4,3))return false;
            buttons++;
        }
        return buttons>0;
    }
    static boolean menuTriangle(String icon){return "dropdown_bottom_right.svg".equals(icon);}
    private static boolean containsMenuTriangle(duh w,int depth){
        if(w instanceof dpV icon)return menuTriangle(icon.tlX());
        if(depth>0)for(int i=0;i<Math.min(8,w.dez());i++)if(containsMenuTriangle(w.n_(i),depth-1))return true;
        return false;
    }
    /** Distance from both edges at which a corner mark still lies inside a corner of this radius. */
    static double triangleInset(double radius,double scale){return Math.max(2*scale,radius*(1-Math.sqrt(.5))+1.5*scale);}
    private static boolean containsToolbarButton(duh w,long minimum,int depth){
        if(w instanceof dyz)return w.SLz()>=minimum;
        if(depth>0)for(int i=0;i<Math.min(8,w.dez());i++){
            duh child=w.n_(i);if(w.SRI(child)&&containsToolbarButton(child,minimum,depth-1))return true;
        }
        return false;
    }
    private static boolean inToolbarGroup(duh w){
        duh q=w;
        for(int i=0;q!=null&&i<8;i++){
            duh parent=q.xxo();if(parent==null)return false;
            if((parent.getClass()==dWx.class||parent.getClass()==dVD.class)&&toolbarGroupItem(q)&&toolbarGroupPath(compactPath(parent)))return true;
            q=parent;
        }
        return false;
    }
    /** Returns {first,last} index pairs of neighbours. A non-button, a line break or a wide gap ends a run. */
    static java.util.List<int[]> toolbarRuns(long[][] boxes,boolean[] button,double gap){
        java.util.ArrayList<int[]> runs=new java.util.ArrayList<>();
        for(int i=0;i<boxes.length;i++){
            if(!button[i])continue;
            int[] last=runs.isEmpty()?null:runs.get(runs.size()-1);
            if(last!=null&&last[1]==i-1){
                long[] a=boxes[i-1],b=boxes[i];long space=b[0]-(a[0]+a[2]);
                if(space>=-3&&space<=gap&&Math.abs((a[1]+a[3]/2)-(b[1]+b[3]/2))<=3){last[1]=i;continue;}
            }
            runs.add(new int[]{i,i});
        }
        return runs;
    }
    /** The glass behind a group of toolbar buttons. */
    @SuppressWarnings({"rawtypes","unchecked"})
    private static void capsule(rxJ g,double x,double y,double width,double height,double radius,java.util.EnumSet corners){
        g.YLV(GlassState.aero()?new Ieo(.42f,.80f,.95f,.24f):new Ieo(.88f,.91f,.96f,GlassState.vivid()?.14f:.09f));
        g.NKN();g.v33(x,y,width,height,radius,corners);g.FSQ();
        paintGloss(g,x,y,width,height,radius,corners,.8f);
        if(!GlassState.liquid()){
            g.YLV(new Ieo(.88f,.92f,.97f,GlassState.aero()?.42f:.17f));
            g.v33(x+.5,y+.5,width-1,height-1,Math.max(0,radius-.5),corners,1);
        }
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static void paintToolbarCapsule(rxJ g,duh w,double x,double y,double width,double height){
        java.util.EnumSet corners=java.util.EnumSet.allOf(bgM.class);double radius=toolbarGroupRadius(width,height,Math.max(1,g.YLV()));int state=buttonState(w);
        g.AxB();try{
            g.v33(KGE.valueOf("OVER"));capsule(g,x,y,width,height,radius,corners);
            if(state!=0){g.YLV(new Ieo(1f,1f,1f,state==2?.17f:.10f));g.NKN();g.v33(x,y,width,height,radius,corners);g.FSQ();}
        }finally{g.LHs();}
        detailApplied(w,"Single toolbar button",null);
    }
    /** "Project's audio engine is off" and similar notes in the panel of a plug-in device. */
    static boolean pluginNotePath(long w,long h,String... p){
        if(w<80||h<24||w>1200||h>1200||p.length==0||!"dmM".equals(p[0]))return false;
        for(int i=1;i<Math.min(7,p.length);i++){
            if((DEV+"q3x").equals(p[i]))return true;
            if(!"dVS".equals(p[i])&&!"dVD".equals(p[i])&&!"dmM".equals(p[i])&&!"dXc".equals(p[i])&&!"doz".equals(p[i])&&!"dVG".equals(p[i]))return false;
        }
        return false;
    }
    private static void paintPluginNote(duh w,rxJ g){
        if(w.getClass()!=dmM.class||w.dez()!=1||w.n_(0)==null||w.n_(0).getClass()!=dVD.class||!darkTest()||!GlassState.controlPolish())return;
        try{
            duh row=w.n_(0),text=null;
            for(int i=0,n=Math.min(6,row.dez());i<n;i++)if(row.n_(i) instanceof ebP label&&row.SRI(label))text=label;
            if(text==null||!pluginNotePath(w.SLz(),w.skO(),compactPath(w))||!safeLauncherBounds(w,g))return;
            double scale=Math.max(1,g.YLV()),padX=16*scale,padY=9*scale;
            double x=row.TZp()+text.TZp()-padX,y=row.U2F()+text.U2F()-padY,right=x+text.SLz()+2*padX,bottom=y+text.skO()+2*padY;
            x=Math.max(2,x);y=Math.max(2,y);right=Math.min(w.SLz()-2,right);bottom=Math.min(w.skO()-2,bottom);
            double width=right-x,height=bottom-y;if(width<40||height<16)return;
            g.AxB();try{g.v33(KGE.valueOf("OVER"));capsule(g,x,y,width,height,toolbarGroupRadius(width,Math.min(height,28*scale),scale),java.util.EnumSet.allOf(bgM.class));}finally{g.LHs();}
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("plugin-note","Plug-in note fallback: "+failure);}
    }
    private static void paintToolbarGroups(duh w,rxJ g){
        if((w.getClass()!=dWx.class&&w.getClass()!=dVD.class)||w.skO()>96||!toolbarGroupsEnabled())return;
        try{
            if(!toolbarGroupPath(compactPath(w))||inToolbarGroup(w))return;
            java.util.ArrayList<long[]> boxes=new java.util.ArrayList<>();java.util.ArrayList<duh> items=new java.util.ArrayList<>();
            for(int i=0;i<Math.min(64,w.dez());i++){
                duh child=w.n_(i);if(!w.SRI(child)||child.SLz()<=0||child.skO()<=0)continue;
                items.add(child);boxes.add(new long[]{child.TZp(),child.U2F(),child.SLz(),child.skO()});
            }
            boolean[] button=new boolean[items.size()];
            for(int i=0;i<button.length;i++)button[i]=toolbarGroupItem(items.get(i));
            double scale=Math.max(1,g.YLV());
            java.util.List<int[]> runs=toolbarRuns(boxes.toArray(new long[0][]),button,10*scale);
            if(runs.isEmpty())return;
            java.util.EnumSet corners=java.util.EnumSet.allOf(bgM.class);
            g.AxB();try{
                g.v33(KGE.valueOf("OVER"));
                for(int[] run:runs){
                    double left=boxes.get(run[0])[0],right=left,top=boxes.get(run[0])[1],bottom=top;
                    for(int i=run[0];i<=run[1];i++){long[] b=boxes.get(i);right=Math.max(right,b[0]+b[2]);top=Math.min(top,b[1]);bottom=Math.max(bottom,b[1]+b[3]);}
                    double width=right-left,height=bottom-top,radius=toolbarGroupRadius(width,height,scale);
                    capsule(g,left,top,width,height,radius,corners);
                    for(int i=run[0];i<=run[1];i++)if(containsMenuTriangle(items.get(i),7)){
                        long[] b=boxes.get(i);double inset=triangleInset(radius,scale),x=b[0]+b[2]-inset,y=b[1]+b[3]-inset,side=5*scale;
                        g.YLV(new Ieo(.88f,.90f,.94f,.62f));
                        g.NKN();g.TUp(x,y-side);g.v33(x,y);g.v33(x-side,y);g.zeN();g.FSQ();
                    }
                }
            }finally{g.LHs();}
            if(GlassState.detailedLog()&&GlassState.claimLog("rc10-toolbar-groups:"+items.size()+":"+runs.size()))GlassState.log("Toolbar groups: "+runs.size()+" for "+items.size()+" items in "+chain(w,null));
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("rc10-toolbar-groups","Toolbar groups fallback: "+failure);}
    }
    static double toolbarGroupRadius(double w,double h,double scale){
        return Math.max(Math.min(6*scale,Math.min(w,h)/2),buttonRadiusFor(w,h,GlassState.buttonRadius(),scale));
    }
    /** The capsule is the resting look: a button inside it only shows its hover, pressed or active state. */
    private static void paintGroupedButton(rxJ g,duh w,double x,double y,double width,double height,Ieo color){
        boolean idle=idleToolbarBackground(color.YEn(),color.d3J(),color.mQv(),color.FHv());
        int state=buttonState(w);
        if(!idle||state!=0){
            double scale=Math.max(1,g.YLV()),inset=Math.min(2*scale,Math.min(width,height)/8);
            double px=x+inset,py=y+inset,pw=width-2*inset,ph=height-2*inset,radius=Math.max(0,toolbarGroupRadius(width,height,scale)-inset);
            java.util.EnumSet corners=java.util.EnumSet.allOf(bgM.class);
            g.AxB();try{
                g.v33(KGE.valueOf("OVER"));
                if(idle){g.YLV(new Ieo(1f,1f,1f,state==2?.17f:.10f));g.NKN();g.v33(px,py,pw,ph,radius,corners);g.FSQ();}
                else{g.YLV(color);g.NKN();g.v33(px,py,pw,ph,radius,corners);g.FSQ();finishFace(g,w,px,py,pw,ph,radius,corners);}
            }finally{g.LHs();}
        }
        detailApplied(w,"Grouped toolbar button",color);
    }
    public static void paintDetailButton(eep style,rxJ g,duh w,double x,double y,double width,double height,java.util.EnumSet states,Ieo color){
        int panel=0;color=Surfaces.warm(color,w);
        try{
            if(GlassState.opacityScan())WidgetInspector.observe(w,null,color,"button gradient");
            if(darkTest()&&color!=null&&safeStockRect(x,y,width,height,w.SLz(),w.skO())){
                if(toolbarGroupsEnabled()&&w instanceof dyz&&transportButtonPath(w.SLz(),w.skO(),compactPath(w))&&inToolbarGroup(w)){
                    paintGroupedButton(g,w,x,y,width,height,color);return;
                }
                if(GlassState.iconOnlyTopbar()&&GlassState.transportButtons()&&GlassState.chromeTransport()&&GlassState.chromeOpacity()<100
                    &&GlassState.chromeEnabled()&&w instanceof dyz&&transportButtonPath(w.SLz(),w.skO(),compactPath(w))
                    &&idleToolbarBackground(color.YEn(),color.d3J(),color.mQv(),color.FHv())){
                    if(w.getClass()==dzh.class&&width>=72&&height>=14){paintToolbarCapsule(g,w,x,y,width,height);return;} // "Activate Audio Engine" stands alone
                    if(paintIconOnlyTopbar(g,w,x,y,width,height))return;
                }
                if(GlassState.controlPolish()){
                    String[] path=compactPath(w);
                    Region r=region(w);
                    int candidate=r==null?0:r.panel();
                    if(candidate==0&&extraBackingEnabled(55)&&dialogButtonBounds(w.SLz(),w.skO())
                        &&rcSideButton(path)&&neutralTransport(color.YEn(),color.d3J(),color.mQv(),color.FHv())
                        &&paintMinimalDeviceButton(g,w,x,y,width,height,states,color,1))return;
                    boolean flatDevice=GlassState.deviceEnabled()&&GlassState.deviceOpacity()<100&&minimalDeviceButtonPath(candidate,w.SLz(),w.skO(),path);
                    boolean flatInspector=GlassState.inspectorEnabled()&&GlassState.inspectorOpacity()<100&&inspectorButtonPath(candidate,w.SLz(),w.skO(),path);
                    boolean flatEditor=GlassState.editorEnabled()&&GlassState.editorTools()&&GlassState.editorOpacity()<100&&editorButtonPath(candidate,w.SLz(),w.skO(),path);
                    if((flatDevice||flatInspector||flatEditor)&&neutralTransport(color.YEn(),color.d3J(),color.mQv(),color.FHv())){
                        if(paintMinimalDeviceButton(g,w,x,y,width,height,states,color,candidate))return;
                    }
                    boolean toolbar=GlassState.transportButtons()&&GlassState.chromeEnabled()&&GlassState.chromeOpacity()<100
                        &&w instanceof dyz&&transportButtonPath(w.SLz(),w.skO(),path);
                    boolean strip=stripButtonPath(candidate,w.SLz(),w.skO(),path)
                        &&(candidate==4&&GlassState.arrangerEnabled()||candidate==5&&GlassState.mixerEnabled()||candidate==2&&GlassState.inspectorEnabled())
                        &&GlassState.panelOpacity(candidate)<100;
                    boolean inspector=extraBackingEnabled(64)&&inspectorCompactPath(candidate,w.SLz(),w.skO(),path)
                        &&(w instanceof dyz||w instanceof dBc);
                    boolean dialog=!menuSwatchPath(path)&&dialogControlPath(path)
                        &&dialogButtonBounds(w.SLz(),w.skO())&&(w instanceof dyz||w instanceof dBc);
                    if(dialog&&(neutralTransport(color.YEn(),color.d3J(),color.mQv(),color.FHv())||activeButtonColor(color.YEn(),color.d3J(),color.mQv(),color.FHv()))){
                        if(paintDialogButton(g,w,x,y,width,height,states,color))return;
                    }
                    if(toolbar||strip||inspector){
                        int controlPanel=toolbar?7:candidate;
                        if(neutralTransport(color.YEn(),color.d3J(),color.mQv(),color.FHv())
                            ||(GlassState.buttonRadius()>0&&activeButtonColor(color.YEn(),color.d3J(),color.mQv(),color.FHv()))){
                            if(paintPolishedButton(g,w,x,y,width,height,states,color,controlPanel))return;
                        }else if(strip&&controlPanel==4&&GlassState.buttonRadius()>0&&paintPolishedButton(g,w,x,y,width,height,states,color,controlPanel)){
                            return;
                        }else if((toolbar||strip)&&GlassState.buttonRadius()>0){
                            Ieo outside=surfaceTint(w,controlPanel);
                            if(outside!=null){g.AxB();try{fillGlassPath(g,x,y,width,height,outside,false);}finally{g.LHs();}}
                        }
                    }
                }
                if(extraBackingEnabled(63)&&w instanceof dyz button&&width<=52&&height<=36
                    &&bandNeutral(color.YEn(),color.d3J(),color.mQv(),color.FHv())){
                    Region r=region(w);
                    if(r!=null&&r.panel()==3){
                        boolean label=bandKey(button.tg(),button.peG());
                        if(GlassState.opacityScan())WidgetInspector.observe(w,null,color,label?"band key":"small neutral button");
                        String[] path=compactPath(w);
                        if(compactBand(3,w.SLz(),w.skO(),label,color.YEn()<=32,path)||eqDjBandPath(3,w.SLz(),w.skO(),color.YEn()<=32,path))panel=3;
                        else if(color.YEn()<=32&&w instanceof dzk toggle&&displayBand(3,w.SLz(),w.skO(),path)){
                            egz kind=toggle.OGL();
                            if(kind!=null&&(kind==toggle.jk_().oDF().v33("Display")||kind==toggle.jk_().oDF().v33("Inside Display")))panel=3;
                        }
                    }
                }
                if(panel==0&&GlassState.transportButtons()&&GlassState.chromeOpacity()<100
                    &&w instanceof dyz&&transportButtonPath(w.SLz(),w.skO(),compactPath(w))
                    &&neutralTransport(color.YEn(),color.d3J(),color.mQv(),color.FHv()))panel=7;
                if(panel==0&&extraBackingEnabled(55)&&w.getClass()==dzk.class&&height<=80&&neutralLauncherColor(color)){
                    Region r=region(w);
                    if(r!=null&&r.panel()==1&&containsPath(compactPath(w),"cBd"))panel=1;
                }
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("button-lookup"))GlassState.log("Button lookup fallback "+e);}}
        if(panel==0&&darkTest()&&GlassState.controlPolish()&&color!=null&&neutralTransport(color.YEn(),color.d3J(),color.mQv(),color.FHv())
            &&safeStockRect(x,y,width,height,w.SLz(),w.skO())&&!menuSwatchPath(compactPath(w))){
            int gap=Surfaces.gapButton(w,w instanceof dBc);
            if(gap!=0&&paintMinimalDeviceButton(g,w,x,y,width,height,states,color,gap))return;
        }
        if(panel==0){
            style.v33(g,w,x,y,width,height,states,color);
            if(GlassState.opacityScan())WidgetInspector.applied(w,"stock button gradient",color);
            return;
        }
        Ieo tint=detailTint(color,panel);
        if(tint.FHv()>color.FHv())tint=color;
        tint=controlTint(tint);
        g.AxB();
        Boolean oldGlass=transportGlassPaint.get();
        if(panel==7)transportGlassPaint.set(Boolean.TRUE);else transportGlassPaint.remove();
        try{g.v33(KGE.valueOf("SOURCE"));style.v33(g,w,x,y,width,height,states,tint);}
        finally{
            if(oldGlass==null)transportGlassPaint.remove();else transportGlassPaint.set(oldGlass);
            g.LHs();
        }
        detailApplied(w,panel==7?"Transport glass button":panel==1?"Browser tab button":"Compact band button",tint);
    }
    static double midiAlpha(double level,double base){
        if(!Double.isFinite(level)||level>=.10||base>=1)return 1;
        double t=Math.max(0,(level-1.0/255)/(.10-1.0/255));
        return base+(1-base)*t*t*(3-2*t);
    }
    public static void paintMidiSquare(dHd painter,rxJ g,dHc w){
        try{
            if((extraBackingEnabled(61)||GlassState.opacityScan())&&painter instanceof dHh&&w instanceof dHv led){
                double level=led.Mij();
                if(Double.isFinite(level)){
                    Ieo base=w.Tlk();
                    Ieo stock=base.v33(w.puN().OOF().v33(w),(float)Math.max(0,Math.min(1,level)));
                    boolean eligible=extraBackingEnabled(61)&&neutralLauncherColor(base)&&level<.1
                        &&(midiIdlePath(3,w.SLz(),w.skO(),0,compactPath(w))||Surfaces.owns(w));
                    if(GlassState.opacityScan())OpacityScanner.midi(w,level,stock);
                    if(eligible){
                        ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
                        if(safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO())){
                            float alpha=(float)midiAlpha(level,GlassState.deviceOpacity()/100);
                            Ieo tint=new Ieo(stock.jaQ(),stock.EwU(),stock.qKA(),alpha);
                            g.AxB();
                            try{fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),tint,false);}
                            finally{g.LHs();}
                            detailApplied(w,"Device MIDI idle and fade",tint);
                            if(GlassState.opacityScan())OpacityScanner.midiApplied(level);
                            return;
                        }
                    }
                }
            }
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("midi-lookup"))GlassState.log("MIDI square fallback "+e);}}
        painter.v33(g,w);
    }
    static long gapTop(long width,long height,long bottom,boolean selected){
        return selected&&width>=64&&width<=1024&&height>=64&&height<=8192&&bottom>0&&bottom<=height-4?bottom+1:-1;
    }
    private static final class InspectorContent {
        int budget=128;
        boolean selected,valid=true;
        long bottom;
        void visit(duh q,long origin,int depth,boolean inside){
            if(q==null||!q.zNG()||q.skO()<=0||q.SLz()<=0)return;
            if(depth>14||--budget<0){valid=false;return;}
            inside|=q instanceof aXN;
            String name=widgetType(q);
            boolean target=(extraBackingEnabled(54)&&(name.equals("aIJ")||name.equals("aJK")||name.equals("aJO")))||(alternateInspectorEnabled()&&q instanceof aHg);
            if(inside&&(target||!(q instanceof aXN||q instanceof dmP||q instanceof dVD||q instanceof dVG||q instanceof doz||q instanceof dmM)||q.dez()==0)){
                selected|=target;
                long y=q.LTf().FHv()-origin;
                if(Math.abs(y)>32768||q.skO()>32768){valid=false;return;}
                bottom=Math.max(bottom,y+q.skO());
                return;
            }
            if(q.dez()>32){valid=false;return;}
            for(int i=0;i<q.dez()&&valid;i++)visit(q.n_(i),origin,depth+1,inside);
        }
    }
    // dTa finishes after the viewport children, immediately before scrollbars.
    public static void paintInspectorGap(dTa view,rxJ g){
        if(!(view instanceof dRZ)||(!extraBackingEnabled(54)&&!alternateInspectorEnabled()))return;
        try{
            if(!startsPath(compactPath(view),"dRZ","dVG","aYt"))return;
            InspectorContent content=new InspectorContent();
            content.visit(view,view.LTf().FHv(),0,false);
            long top=gapTop(view.SLz(),view.skO(),content.bottom,content.valid&&content.selected);
            if(GlassState.opacityScan())OpacityScanner.viewport(content.valid,content.selected,content.bottom,view.skO(),top);
            if(top<0)return;
            ERB b=g.ns_().jaQ(1,top,view.SLz()-2,view.skO()-top-1);
            if(!safeStockRect(b.cSc(),b.cPL(),b.FSQ(),b.zeN(),view.SLz(),view.skO()))return;
            Ieo tint=detailTint(view.puN().NC3().v33(view),2);
            g.AxB();
            try{fillGlassPath(g,b.cSc(),b.cPL(),b.FSQ(),b.zeN(),tint,false);}
            finally{g.LHs();}
            detailApplied(view,"Selected Inspector lower gap only",tint);
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("gap-fallback"))GlassState.log("Inspector gap fallback "+e);}}
    }
    // Dev93: exact dashboard root observed in the scan, and the popup browser
    // construction cEr -> cEy confirmed in the Windows reference.
    // Settings pages in Bitwig 6.1 use separate list owners but share the
    // Display Background brush. Match the panel only, never its row controls.
    static int dashboardSurface(String theme,long w,long h,String... p){
        if(w<48||w>8192||h<8||h>8192||!orderedPath(p,"aAY","aCe")
            ||containsPath(p,"cEr")||containsPath(p,"aXY")||containsPath(p,"aZa"))return 0;
        boolean display="Display Background".equals(theme);
        if(orderedPath(p,"aAT","aAY")&&startsPath(p,"dmM")&&w>=100&&h<=72
            &&(display||"Field background".equals(theme)||"Grey 0".equals(theme))
            &&(containsPath(p,"ecc")||containsPath(p,"ecx")||display))return 72;
        if(!orderedPath(p,"cGK","aAY"))return 0;
        if(containsPath(p,"cGS")&&startsAny(p,"dmM","dVD","dSl","emk","dMN","dMY","dRZ")
            &&(display||"Field background".equals(theme)||"Grey 0".equals(theme)||"Grey 1".equals(theme)||"Grey Display Background".equals(theme)))
            return h<=32?72:73;
        boolean controller=containsPath(p,"cHa")||containsPath(p,"cHo");
        if(controller&&w>=100&&h>=16&&startsAny(p,"dmM","dVD")){
            if("Grey 4".equals(theme))return 74;
            if("Grey 3".equals(theme))return 75;
        }
        if(!display||!startsPath(p,"dmM")||w<100||h<16)return 0;
        // A single location may be only one row high. The controller's
        // small CC controls remain on the existing settings field path.
        if(containsPath(p,"cHj")||containsPath(p,"cIC")||containsPath(p,"cII")
            ||containsPath(p,"dRB")||containsPath(p,"cHG"))return 73;
        return 0;
    }
    static boolean rcDashboardRole(int role){return role>=72&&role<=75;}
    static float dashboardAlpha(double opacity,int role){
        double k=switch(role){case 72->.78;case 73->.62;case 74->.82;default->.67;};
        double x=Math.max(0,Math.min(100,opacity));
        return (float)(x<=80?x*k/100:.8*k+(x-80)/20*(1-.8*k));
    }
    static boolean dashboardPath(String theme,long w,long h,String... p){
        return w>=180&&h>=64&&w<=8192&&h<=8192&&"Grey 3".equals(theme)
            &&startsPath(p,"dmM","dmM","doz","aAY","dXc","dnw","aCe");
    }
    static boolean popupShellPath(String theme,long w,long h,boolean browser,String... p){
        return browser&&"Grey 4".equals(theme)&&w>=300&&h>=150&&w<=8192&&h<=8192
            &&startsPath(p,"drg","dmM","dWI","drz","dpv","dXc","dnw","aCe");
    }
    private static boolean containsPopupBrowser(duh w,int depth){
        if(w==null||depth<0)return false;
        if(w instanceof cEr)return true;
        for(int i=0;i<Math.min(16,w.dez());i++)if(containsPopupBrowser(w.n_(i),depth-1))return true;
        return false;
    }
    static boolean popupPath(String theme,long w,long h,String... p){
        if(w<16||h<12||w>8192||!detailColor(theme))return false;
        if(!orderedPath(p,"cEy","cEr")&&!startsPath(p,"cEr"))return false;
        if(startsPath(p,"emk","cDO","dVG","cDJ")&&"Grey 0".equals(theme))
            return h<=16777216&&orderedPath(p,"cDJ","dTa","dSl","cEy","cEr");
        boolean virtualList=(startsPath(p,"dDi","cDg")||startsPath(p,"dDi","cDm"))&&orderedPath(p,"dTa","dSl","cEy","cEr");
        if(h>(virtualList?16777216:8192))return false;
        return startsPath(p,"cEy")||startsPath(p,"cEr")||startsPath(p,"dmM")||startsPath(p,"dVD")
            ||(startsPath(p,"dDi")&&("Grey 0".equals(theme)||"Display Background".equals(theme))
                &&(startsPath(p,"dDi","cDg")||startsPath(p,"dDi","cDm")))
            ||(startsPath(p,"dVa")&&"Grey 3".equals(theme)&&orderedPath(p,"dVa","dVG","dVD","cEy","cEr"))
            ||startsPath(p,"dRZ")||startsPath(p,"dSl")||startsPath(p,"doz")||startsPath(p,"dWO");
    }
    static boolean popupListHostPath(String theme,long w,long h,String... p){
        return popupPath(theme,w,h,p)&&(startsPath(p,"emk")||startsPath(p,"dDi","cDg")||startsPath(p,"dDi","cDm")
            ||startsPath(p,"dVa","dVG","dVD","cEy","cEr"));
    }
    private static void paintPopupListBacking(duh w,rxJ g){
        if(!extraBackingEnabled(66)||!(w instanceof dDi||w instanceof dVa||w instanceof dSl||w instanceof emk))return;
        try{
            eeC theme=w.SCN();if(theme==null)theme=w.HIc();
            if(theme==null)return;
            String name=String.valueOf(theme.IFc());
            String[] path=compactPath(w);
            if(w instanceof dDi&&orderedPath(path,"cEy","cEr"))
                {if(GlassState.detailedLog()&&GlassState.claimLog("dev98-popup-observed:"+name+":"+(w.skO()>8192?"virtual":"normal")))GlassState.log("Popup observed list: "+name+" "+w.SLz()+"x"+w.skO()+" clip="+g.ns_());}
            if(!popupListHostPath(name,w.SLz(),w.skO(),path)
                &&!(w instanceof dSl&&popupPath(name,w.SLz(),w.skO(),path)&&"Grey 0".equals(name)))return;
            Ieo original=theme.v33(w);
            if(!neutralLauncherColor(original))return;
            ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
            if(!safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO()))return;
            Ieo c=popupTint(original,w);
            g.AxB();try{fillGlassPath(g,clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),c,false);}finally{g.LHs();}
            detailApplied(w,"Popup exact list backing",c);
            {if(GlassState.detailedLog()&&GlassState.claimLog("dev98-popup:"+widgetType(w)+":"+ (w.skO()>8192?"virtual":"normal")))GlassState.log("Popup list actual bounds="+w.SLz()+"x"+w.skO()+" clip="+clip.cSc()+","+clip.cPL()+","+clip.FSQ()+","+clip.zeN()+" chain="+chain(w,null));}
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("dev98-popup-fallback"))GlassState.log("Popup list fallback: "+e);}}
    }
    static boolean dialogFieldPath(String theme,long w,long h,String... p){
        return detailColor(theme)&&w>=8&&w<=1024&&h>=8&&h<=48&&startsPath(p,"dmM")
            &&(orderedPath(p,"cGK","aAY")||orderedPath(p,"cEy","cEr"));
    }
    static boolean drumBackingPath(int panel,String theme,long w,long h,String... p){
        if(!deviceFacePath(panel,w,h,p)||!startsPath(p,"dmM"))return false;
        // aWf.BAT explicitly assigns Grey 4 to empty pads only.
        if("Grey 4".equals(theme)&&w>=16&&h>=16&&w<=256&&h<=256
            &&startsPath(p,"dmM","aWf","dWn","aWv")&&containsPath(p,"aOP"))return true;
        return ("Grey 3".equals(theme)&&startsPath(p,"dmM","dVD","aOP")&&w>=16&&w<=128&&h>=48)
            ||("Grey 0".equals(theme)&&startsPath(p,"dmM","dVD","dng","aVU")&&containsPath(p,"aOP")&&w>=12&&w<=128&&h>=32)
            ;
    }
    static boolean modulatorBackingPath(int panel,String theme,long w,long h,String... p){
        if(panel==3&&w>=16&&w<=256&&h>=12&&h<=2048&&"Grey 5".equals(theme)
            &&startsPath(p,"dmM","dVD","dmM","dmM","dmM",DEV+"oRo")&&orderedPath(p,"bBN",DEV+"H3Y","aYi"))return true;
        return modulatorArea(panel,w,h,p)&&("Grey 4".equals(theme)&&startsPath(p,"dmM",DEV+"aec")
                ||"Grey 0".equals(theme)&&startsPath(p,"dmM",DEV+"lgd","aOZ"))
            ||panel==3&&w>=12&&w<=256&&h>=8&&h<=64&&"Grey 3".equals(theme)
                &&startsPath(p,"dmM","dmM","aRG","aOH","aOZ")&&orderedPath(p,"aPV",DEV+"S1I",DEV+"Ozp","aYi");
    }
    static boolean modulatorArea(int panel,long w,long h,String... p){
        return panel==3&&w>=12&&h>=12&&w<=512&&h<=512&&!containsPath(p,DEV+"hPR")
            &&orderedPath(p,DEV+"aec",DEV+"uRC",DEV+"tYx")
            &&(orderedPath(p,DEV+"tYx",DEV+"Ozp","aYi")||orderedPath(p,DEV+"tYx",DEV+"oRo","bBN",DEV+"H3Y","aYi"));
    }
    static boolean modulatorFacePath(int panel,String theme,long w,long h,String... p){
        if(panel==3&&w>=24&&w<=512&&h>=12&&h<=96&&"Grey 5".equals(theme)
            &&startsPath(p,"aOZ","aOZ","aOZ","dVS","dng",DEV+"cHc")
            &&orderedPath(p,"aPV",DEV+"S1I",DEV+"Ozp","aYi"))return true;
        return modulatorArea(panel,w,h,p)&&startsPath(p,"aOZ")
            &&orderedPath(p,"aPV",DEV+"yVo",DEV+"aec")
            &&("Grey 3".equals(theme)||"Grey 4".equals(theme)||"Display Background".equals(theme));
    }
    // The full-size EQ+ device body lives under aPx, not the dpv browser/graph path.
    static boolean expandedEqFacePath(String theme,long w,long h,String... p){
        return ("Grey 0".equals(theme)||"Display Background".equals(theme))&&w>=300&&h>=150&&w<=8192&&h<=8192
            &&startsPath(p,"aNY","dVS","dng",DEV+"cHc","aPV",DEV+"S1I","dXc","dmM","aPx")
            &&!containsPath(p,DEV+"hPR")&&!containsPath(p,"aYi");
    }
    static boolean expandedBuiltInRoot(String... p){
        return !containsPath(p,DEV+"hPR")&&!containsPath(p,"aYi")&&!containsPath(p,"auw")
            &&!containsPath(p,"dpv")
            &&orderedPath(p,"aPV",DEV+"S1I","dXc","aPx");
    }
    static boolean expandedBuiltInFacePath(String theme,long w,long h,String... p){
        return w>=150&&h>=80&&w<=8192&&h<=8192&&("Grey 0".equals(theme)||"Display Background".equals(theme)||"Grey 3".equals(theme))
            &&startsAny(p,"aNY","aOZ","aOH","aOE","aOc")&&expandedBuiltInRoot(p);
    }
    static boolean expandedHostBackingPath(String theme,long w,long h,String... p){
        if(w<150||h<80||w>8192||h>8192||!("Grey 0".equals(theme)||"Grey 3".equals(theme)||"Display Background".equals(theme)))return false;
        if(!startsAny(p,"dmM","dVD","dVS","dRZ","dSl")||containsPath(p,"aYi")||containsPath(p,DEV+"hPR")||containsPath(p,"auw")||containsPath(p,"dpv")||containsPath(p,"aPV"))return false;
        return startsPath(p,"dmM","aPx")
            ||structuralPrefixTo(p,DEV+"S1I")&&orderedPath(p,DEV+"S1I","dXc","aPx")
            ||startsPath(p,"dmM","dXc","dmM","aPx");
    }
    static boolean expandedMainBackingPath(String theme,long w,long h,boolean shownExpanded,String... p){
        return shownExpanded&&"Grey 5".equals(theme)&&w>=300&&h>=150&&w<=8192&&h<=8192
            &&startsPath(p,"aYf","aCK","dVG","aCE","bml.panels.MainPart");
    }
    private static boolean visibleExpandedMain(duh w,int step){
        if(w==null||!w.zNG()||w.SLz()<300||w.skO()<150)return false;
        String[] classes={"aYf","dVG","drg","dVD","aPx"};
        if(step>=classes.length||!widgetType(w).equals(classes[step]))return false;
        if(step==classes.length-1)return true;
        if(w.dez()>20)return false;
        for(int i=0;i<w.dez();i++)if(visibleExpandedMain(w.n_(i),step+1))return true;
        return false;
    }
    static boolean expandedStandardBackingPath(String theme,long w,long h,String... p){
        return expandedHostBackingPath(theme,w,h,p)||
            w>=150&&h>=80&&w<=8192&&h<=8192&&("Grey 0".equals(theme)||"Display Background".equals(theme)||"Grey 3".equals(theme))
            &&startsAny(p,"dmM","dVD","dVS","dRZ","dSl")&&expandedBuiltInRoot(p)
            &&(selectorBackingPrefix(p,DEV+"cHc","aPV",DEV+"S1I")
                ||orderedPath(p,"dVS","dng",DEV+"cHc","aPV",DEV+"S1I","dXc","dmM","aPx"));
    }
    private static boolean safeExpandedFaceBounds(duh w,rxJ g){
        ERB clip=g.ns_().jaQ(0,0,w.SLz(),w.skO());
        return safeStockRect(clip.cSc(),clip.cPL(),clip.FSQ(),clip.zeN(),w.SLz(),w.skO());
    }
    // Scan-confirmed compact Display Background in the knob builder; avoid embedded modules.
    static boolean knobFacePath(int panel,String theme,long w,long h,String... p){
        return "Display Background".equals(theme)&&w>=60&&w<=112&&h>=64&&h<=120
            &&deviceFacePath(panel,w,h,p)&&startsPath(p,"aOZ","aOZ","aOZ","dVS","dng",DEV+"cHc","aPV")
            &&!containsPath(p,"auw");
    }
    static boolean inspectorAnalyzerPath(int panel,String theme,long w,long h,String... p){
        if(panel!=2||!("Grey 3".equals(theme)||"Display Background".equals(theme)||"Grey 0".equals(theme))
            ||w<64||w>1024||h<80||h>1024||containsPath(p,DEV+"hPR")||!containsPath(p,"aXN"))return false;
        String[] tail={"aNY","dVS","dng",DEV+"cHc","aPV","dVD","dmP","dVD","dmM","dVD","aIJ"};
        // Dev93's actual 157x185 analyzer subface is an aOZ child of the
        // aNY host. Dev94 also captured the opaque 157x305 parent.
        return startsPath(p,tail)||(startsPath(p,"aOZ")&&startsPathAt(p,1,tail));
    }
    static boolean inspectorDeviceDisplayPath(int panel,String theme,long w,long h,String... p){
        return panel==2&&w>=64&&w<=1024&&h>=80&&h<=1024
            &&("Display Background".equals(theme)||"Grey 0".equals(theme)||"Grey 3".equals(theme))
            &&startsAny(p,"aNY","aOZ","aOH","aOE","aOc")
            &&orderedPath(p,"dVS","dng",DEV+"cHc","aPV","aIJ","aXN")
            &&!containsPath(p,DEV+"hPR")&&!containsPath(p,"aYi")&&!containsPath(p,"auw");
    }
    static boolean compressorFacePath(int panel,String theme,long w,long h,String... p){
        if(!deviceFacePath(panel,w,h,p)||containsPath(p,"auw"))return false;
        // Exact chart and gradient control face from the Dev.94 report.
        return ("Grey 0".equals(theme)&&w>=140&&w<=400&&h>=70&&h<=210
                &&startsPath(p,"aOZ","aOZ","aOZ","dVS","dng",DEV+"cHc","aPV"))
            ||("Display Background".equals(theme)&&w>=260&&w<=480&&h>=140&&h<=300
                &&startsPath(p,"aOZ","aOZ","dVS","dng",DEV+"cHc","aPV"));
    }
    static boolean nestedDarkDisplayPath(int panel,String theme,long w,long h,String... p){
        if(!("Display Background".equals(theme)||"Grey 0".equals(theme))||w<12||w>480||h<12||h>300
            ||!deviceFacePath(panel,w,h,p)||containsPath(p,"auw"))return false;
        // Only the compact built-in device builder, never a plug-in or Grid module.
        if(!(startsPath(p,"aOZ")||startsPath(p,"aOH")||startsPath(p,"aNY")))return false;
        return orderedPath(p,"dVS","dng",DEV+"cHc","aPV")&&containsPath(p,DEV+"S1I");
    }
    static boolean compactKnobDisplayPath(int panel,String theme,long w,long h,String... p){
        return ("Grey 0".equals(theme)||"Display Background".equals(theme))
            &&w>=56&&w<=150&&h>=52&&h<=150&&startsPath(p,"aOZ")
            &&deviceFacePath(panel,w,h,p)&&!containsPath(p,"auw");
    }
    private static boolean hasLargeKnob(duh w,int depth){
        if(w==null||depth<0)return false;
        if(w instanceof aor && w.SLz()>=48&&w.skO()>=40)return true;
        for(int i=0;i<Math.min(16,w.dez());i++)if(hasLargeKnob(w.n_(i),depth-1))return true;
        return false;
    }
    static boolean chainButtonPath(int panel,String theme,long w,long h,String... p){
        return ("Grey 3".equals(theme)||"Display Background".equals(theme))
            &&w>=24&&w<=256&&h>=16&&h<=80&&startsPath(p,"dmM","asN")
            &&deviceFacePath(panel,w,h,p)&&!containsPath(p,"auw");
    }
    static boolean expandedGraphPath(String theme,long w,long h,String... p){
        return w>=300&&h>=150&&w<=8192&&h<=8192&&graphDisplayTheme(theme,p)
            &&containsPath(p,"dpv")&&!containsPath(p,DEV+"hPR")&&!containsPath(p,"aYi");
    }
    static boolean expandedGraphBackingPath(String theme,long w,long h,String... p){
        return "Display Background".equals(theme)&&w>=300&&h>=150&&w<=8192&&h<=8192
            &&(startsPath(p,"dmM","dWI","aQn")||startsPath(p,"dmM","dWI","aOz"))
            &&containsPath(p,"dpv")&&!containsPath(p,DEV+"hPR")&&!containsPath(p,"aYi");
    }
    static double hierarchyOpacity(double percent,double strength,double tier){
        if(!Double.isFinite(percent)||!Double.isFinite(strength)||!Double.isFinite(tier))return percent;
        double base=Math.max(0,Math.min(100,percent))/100;
        return 100*Math.max(0,Math.min(1,base+base*(1-base)*Math.max(0,Math.min(100,strength))/100*Math.max(-1,Math.min(1,tier*1.10))));
    }
    static double hierarchyTier(int panel,int role,boolean largeSurface,boolean deviceHeader){
        if(panel==7&&(role==1||role==2||role==3))return -.40;
        if(panel==4&&(role==-1||role==-2||role==-4||role>=1&&role<=4))return .65;
        if(panel==3&&deviceHeader)return .80;
        if((panel==1||panel==2)&&role==0&&largeSurface)return .48;
        if((panel==4||panel==6)&&role==0&&largeSurface)return -.32;
        return 0;
    }
    static double hierarchyDetailTier(int panel,int role,boolean shell,boolean largeSurface){
        if(panel==3&&shell)return -.47;
        if(panel==3&&(role==44||role==46||role==48||role==50||role==53||role==68))return .58;
        if(panel==3&&role==67)return .35;
        if(panel==5&&role==57)return .60;
        if(panel==5&&role==0&&largeSurface)return -.26;
        if(panel==2&&(role==54||role==62))return .50;
        if(role==65)return .35;
        return 0;
    }
    private static Ieo hierarchySurface(Pending p,Ieo color){
        if(!darkTest()||GlassState.hierarchyStrength()<=0||p.chrome()==-3||!neutralLauncherColor(p.original()))return color;
        duh w=p.widget();
        boolean header=p.panel()==3&&"header".equals(deviceGlassRole(w,"Device Header"));
        boolean large=w.SLz()>=120&&w.skO()>=120;
        boolean shell=p.panel()==3&&"shell".equals(deviceGlassRole(w,"Grey 5"));
        double tier=hierarchyTier(p.panel(),p.chrome(),large,header);
        if(tier==0)tier=hierarchyDetailTier(p.panel(),p.chrome(),shell,large);
        if(tier==0)return color;
        return new Ieo(color.jaQ(),color.EwU(),color.qKA(),(float)(hierarchyOpacity(color.FHv()*100,GlassState.hierarchyStrength(),tier)/100));
    }
    static float hierarchyEdgeAlpha(double opacity,double strength){
        double a=Math.max(0,Math.min(100,opacity))/100,k=Math.max(0,Math.min(100,strength))/100;
        return a>=1||k<=0?0:(float)(.04+.30*k);
    }
    /** The edge follows the contents, so nothing inside a box can cover it. */
    public static void paintWidgetContents(duh w,rxJ g){
        if(litDisplay!=null&&litContents(w)){
            Thread before=printing;printing=Thread.currentThread();
            try{w.b_(g);}finally{printing=before;}
        }else w.b_(g);
        paintWidgetEdge(w,g);
    }
    private static void paintWidgetEdge(duh w,rxJ g){
        if(w.getClass()!=dmM.class&&w.getClass()!=dVD.class||w.skO()<40||w.skO()>1024||w.SLz()<32||w.SLz()>8192
            ||GlassState.hierarchyStrength()<=0||!darkTest())return;
        PathMemo memo=pathMemo.get(),prior=memo.save();
        memo.start(w);
        try{
            boolean section=w instanceof dmM pane&&inspectorSections.contains(pane);
            double opacity=section?GlassState.inspectorOpacity():GlassState.deviceOpacity();
            if(section?!GlassState.inspectorEnabled():!GlassState.deviceEnabled())return;
            if(!section){
                eeC theme=w.SCN();
                if(theme==null||!"Grey 5".equals(String.valueOf(theme.IFc()))||!"shell".equals(deviceGlassRole(w,"Grey 5"))||containsPath(compactPath(w),DEV+"hPR"))return;
            }
            float a=hierarchyEdgeAlpha(opacity,GlassState.hierarchyStrength())*(section?.5f:1f);
            if(a<=0)return;
            double px=Math.max(1,g.YLV()),width=w.SLz(),height=w.skO(),radius=Math.min(6*px,Math.min(width,height)/2);
            java.util.EnumSet all=java.util.EnumSet.allOf(bgM.class);
            g.AxB();try{
                g.v33(KGE.valueOf("OVER"));
                // Dark line outside, light line inside: reads as a raised sheet on light and dark backdrops.
                g.YLV(new Ieo(0f,0f,0f,a*.9f));g.v33(.5*px,.5*px,width-px,height-px,radius,all,px);
                g.YLV(GlassState.aero()?new Ieo(.62f,.90f,1f,a):new Ieo(.86f,.90f,.96f,a));
                g.v33(1.5*px,1.5*px,width-3*px,height-3*px,Math.max(0,radius-px),all,px);
            }finally{g.LHs();}
            if(GlassState.detailedLog()&&GlassState.claimLog("rc12-edge:"+section))GlassState.log((section?"Inspector section":"Device box")+" edge alpha="+a+" size="+w.SLz()+"x"+w.skO());
        }catch(RuntimeException|AssertionError|LinkageError failure){GlassState.once("rc12-edge","Window edge fallback: "+failure);}
        finally{memo.restore(prior);}
    }
    static double popupSurfaceOpacity(double opacity,boolean list){
        double a=Math.max(0,Math.min(100,opacity));
        // Preserve 100% as stock comparison. At the existing default 80%,
        // black list bodies use 45%; the surrounding shell stays denser.
        double at80=list?44.8:65.6;
        return a<=80?a*at80/80:at80+(a-80)*(100-at80)/20;
    }
    private static Ieo popupTint(Ieo original,duh w){
        boolean list=w instanceof emk||w instanceof dDi||w instanceof dSl||w instanceof dVa;
        float a=(float)(popupSurfaceOpacity(GlassState.dialogOpacity(),list)/100);
        if(GlassState.dialogTint())original=shellTint(original);
        return new Ieo(original.jaQ(),original.EwU(),original.qKA(),Math.min(a,original.FHv()));
    }
    private static Ieo roleTint(Ieo original,int panel,int role){
        float a=(float)(GlassState.panelOpacity(panel)/100);
        if(role==58||role==64)return inspectorFieldTint(original);
        if(rcDashboardRole(role)){
            Ieo ink=shellTint(original);
            return new Ieo(ink.jaQ(),ink.EwU(),ink.qKA(),Math.min(original.FHv(),dashboardAlpha(GlassState.dialogOpacity(),role)));
        }
        if(role==65||role==66){a=(float)(GlassState.dialogOpacity()/100);if(GlassState.dialogTint())original=shellTint(original);}
        if(role==67||role==68)a=Math.min(1f,a+.12f);
        return new Ieo(original.jaQ(),original.EwU(),original.qKA(),role>=65?Math.min(a,original.FHv()):a);
    }
    static double menuRadius(double w,double h,double preferred,double scale){
        if(!Double.isFinite(w)||!Double.isFinite(h)||!Double.isFinite(preferred)||!Double.isFinite(scale)||w<=0||h<=0||scale<=0)return 0;
        return Math.min(Math.min(w,h)/2,Math.max(4*scale,preferred));
    }
    static boolean dialogButtonBounds(long w,long h){return w>=8&&w<=1024&&h>=8&&h<=48;}
    static boolean activeButtonColor(int r,int g,int b,float a){
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));
        return a>=.55f&&a<=1&&max>=130&&max-min>=35;
    }
    static boolean dialogControlPath(String... p){
        return anchoredMenuPath(p)||orderedPath(p,"cEy","cEr")||containsPath(p,"aAY")||orderedPath(p,"drg","dmM","dWI","drz","dpv")||orderedPath(p,"drg","dmM","dWI","drH","dpv");
    }
    // Only the two actual grid-line lookup call sites are patched. Not a
    // global theme override: module faces, preview rectangles and cables untouched.
    public static Ieo miniatureGridStroke(eeC theme,duh widget){
        Ieo c=theme.v33(widget);
        if(c!=null&&darkTest()&&GlassState.gridLinePolish()&&deviceDisplaysEnabled()&&"The Grid (stroke)".equals(String.valueOf(theme.IFc()))
            &&widgetType(widget).equals(DEV+"Zwl")&&deviceFacePath(3,widget.SLz(),widget.skO(),compactPath(widget))){
            {if(GlassState.detailedLog()&&GlassState.claimLog("dev93-grid-mini-stroke"))GlassState.log("Miniature Grid line opacity=0%");}
            return new Ieo(c.jaQ(),c.EwU(),c.qKA(),0f);
        }
        return c;
    }
    public static Ieo expandedGridStroke(eeC theme,duh widget){
        Ieo c=theme.v33(widget);
        if(c!=null&&darkTest()&&GlassState.gridLinePolish()&&GlassState.gridCanvas()&&"The Grid (stroke)".equals(String.valueOf(theme.IFc()))){
            String[] path=compactPath(widget);
            if(containsPath(path,DEV+"hPR")&&!containsPath(path,"aYi")){
                {if(GlassState.detailedLog()&&GlassState.claimLog("dev93-grid-expanded-stroke"))GlassState.log("Expanded Grid line polish active");}
                return new Ieo(c.jaQ(),c.EwU(),c.qKA(),(float)(GlassState.gridStrokeOpacity()/100));
            }
        }
        return c;
    }
    static String extraBackingName(int role){
        return switch(role){case 76->"Device digit field";case 45->"Expanded Grid canvas";case 46->"Grid miniature";case 47->"Device display wrapper";case 48->"Device meter wrapper";case 49->"Inspector scroll backing";case 50->"Nested device list";case 51->"Mixer project status backing";case 52->"Expanded Grid upper palette";case 53->"Nested container Grey 0 backing";case 54->"Device Inspector backing";
            case 55->"Browser filter tabs";case 56->"Remote control panel";case 57->"Mixer device row";case 58->"Time Range values";case 59->"Inspector volume and pan frame";case 60->"Mixer volume and pan frame";case 61->"Device corners and MIDI";case 62->"Device Inspector band backing";case 63->"Compact band button";case 64->"Inspector compact field";case 72->"Dashboard project search";case 73->"Settings list";case 74->"Controller header";case 75->"Controller section";case 65->"Dashboard glass";case 66->"Popup browser glass";case 67->"Drum Machine backing";case 68->"Modulator slot backing";case 69->"Expanded graph wrapper";case 70->"Nested chain button";default->"unknown";};
    }
    static boolean darkTest(){return GlassState.get()==9&&GlassState.debugPanel()==0;}
    static boolean deviceDisplaysEnabled(){return darkTest()&&GlassState.deviceEnabled()&&GlassState.deviceDisplays();}
    static boolean deviceMetersEnabled(){return darkTest()&&GlassState.deviceEnabled()&&GlassState.deviceMeters()&&GlassState.deviceOpacity()<100d;}
    static boolean extraBackingEnabled(int role){
        if(!darkTest())return false;
        return switch(role){
            case 45->GlassState.gridCanvas()&&GlassState.deviceOpacity()<100d;
            case 46,47,69->deviceDisplaysEnabled()&&GlassState.deviceOpacity()<100d;
            case 48->deviceMetersEnabled();
            case 49->GlassState.inspectorEnabled()&&GlassState.inspectorHost()&&GlassState.inspectorOpacity()<100d;
            case 50,53,70->GlassState.deviceEnabled()&&GlassState.deviceLists()&&GlassState.deviceOpacity()<100d;
            case 51->GlassState.mixerEnabled()&&GlassState.mixerStoppedStatus()&&GlassState.mixerOpacity()<100d;
            case 52->GlassState.gridUpper()&&GlassState.deviceOpacity()<100d;
            case 55->GlassState.browserEnabled()&&GlassState.browserTabs()&&GlassState.opacity()<100d;
            case 56->GlassState.deviceEnabled()&&GlassState.remotePanels()&&GlassState.deviceOpacity()<100d;
            case 57->GlassState.mixerEnabled()&&GlassState.mixerRows()&&GlassState.mixerOpacity()<100d;
            case 58->GlassState.inspectorEnabled()&&GlassState.timeValues()&&GlassState.inspectorOpacity()<100d;
            case 59->GlassState.inspectorEnabled()&&GlassState.stripFrames()&&GlassState.inspectorOpacity()<100d;
            case 60->GlassState.mixerEnabled()&&GlassState.stripFrames()&&GlassState.mixerOpacity()<100d;
            case 61->GlassState.deviceEnabled()&&GlassState.deviceEdges()&&GlassState.deviceOpacity()<100d;
            case 63->GlassState.deviceEnabled()&&GlassState.eqBands()&&GlassState.deviceOpacity()<100d;
            case 64->GlassState.controlPolish()&&GlassState.inspectorEnabled()&&GlassState.deviceInspector()&&GlassState.inspectorOpacity()<100d;
            case 65,66,72,73,74,75->GlassState.dialogGlass()&&GlassState.dialogOpacity()<100;
            case 76->deviceValuesEnabled();
            case 67->GlassState.deviceEnabled()&&GlassState.drumGlass()&&GlassState.deviceOpacity()<100;
            case 68->GlassState.deviceEnabled()&&GlassState.modulatorGlass()&&GlassState.deviceOpacity()<100;
            case 54,62->GlassState.inspectorEnabled()&&GlassState.deviceInspector()&&GlassState.inspectorOpacity()<100d;
            default->false;
        };
    }
    static boolean rcSideButton(String... p){
        return startsAny(p,"dBc","dzk","dzh")&&(orderedPath(p,"dVG","aYR","bml.panels.ViewPart")
            ||orderedPath(p,"dVG","aYU","bml.panels.ViewPart")||orderedPath(p,"dVG","aZO","bml.panels.ViewPart"));
    }
    static boolean rcSidePath(String theme,long w,long h,String... p){
        if(w<64||h<12||w>8192||h>8192||!containsPath(p,"bml.panels.ViewPart"))return false;
        if("Grey 5".equals(theme))return startsAny(p,"aYR","aYU","aZO");
        if("Grey 3".equals(theme)&&(startsPath(p,"dSl","dVG","aYU")||startsPath(p,"dVD","dVG","aYR")
            ||startsPath(p,"dmM","dVG","aZO")))return true;
        if(!orderedPath(p,"dVG","aYR","bml.panels.ViewPart"))return false;
        return "Display Background".equals(theme)&&startsPath(p,"dmM","dWW")
            ||"Grey 4".equals(theme)&&(startsPath(p,"dmM","dmM","dWW")||startsPath(p,"dmM","dVD","dVD","dVG")
                ||startsPath(p,"doz","dVS","dVD",DEV+"evq"))
            ||"Grey 3".equals(theme)&&startsPath(p,"dmM","dVD",DEV+"evq");
    }
    private static int extraBackingRole(duh w,Region r,String theme,Ieo color){
        if(!darkTest()||!neutralLauncherColor(color))return 0;
        String t=widgetType(w);
        long width=w.SLz(),height=w.skO();
        if(t.equals("dTa")&&extraBackingEnabled(45)&&theme.equals("The Grid (background)")&&gridCanvasPath(theme,width,height,compactPath(w)))return 45;
        if(extraBackingEnabled(52)&&"The Grid (background)".equals(theme)&&gridUpperPath(theme,width,height,compactPath(w)))return 52;
        int panel=r==null?0:r.panel();
        if(panel==0&&width>=64&&height>=12&&extraBackingEnabled(55)&&detailColor(theme)
            &&rcSidePath(theme,width,height,compactPath(w)))return 55;
        if(extraBackingEnabled(53)&&selectorScrollBacking(w,theme))return 53;
        if(extraBackingEnabled(69)&&t.equals("aYf")&&expandedMainBackingPath(theme,width,height,visibleExpandedMain(w,0),compactPath(w)))return 69;
        if(extraBackingEnabled(69)&&((t.equals("dmM")&&"Display Background".equals(theme)&&expandedGraphBackingPath(theme,width,height,compactPath(w)))
            ||expandedStandardBackingPath(theme,width,height,compactPath(w))))return 69;
        if(extraBackingEnabled(66)&&t.equals("drg")&&popupShellPath(theme,width,height,containsPopupBrowser(w,5),compactPath(w)))return 66;
        if((extraBackingEnabled(65)||extraBackingEnabled(66))&&detailColor(theme)
            &&(t.equals("dmM")||t.equals("dVD")||t.equals("dRZ")||t.equals("dSl")||t.equals("doz")||t.equals("cEy")||t.equals("cEr")||t.equals("dWO")||t.equals("dDi")||t.equals("dVa")||t.equals("emk")||t.equals("dMN")||t.equals("dMY"))){
            String[] p=compactPath(w);
            if(extraBackingEnabled(65)){
                if(t.equals("dmM")&&"Display Background".equals(theme)&&width>=32&&height>=12&&menuSwatchPath(p))return 65;
                if(dashboardPath(theme,width,height,p))return 65;
                if((t.equals("dmM")||t.equals("dVD")||containsPath(p,"cGS"))&&containsPath(p,"aAY")){
                    int surface=dashboardSurface(theme,width,height,p);
                    if(GlassState.opacityScan()&&width>=100)
                        OpacityScanner.focus(w,"RC2 Dashboard "+theme+" surface="+surface);
                    if(surface!=0)return surface;
                }
            }
            if(extraBackingEnabled(66)&&popupPath(theme,width,height,p))return 66;
            if(extraBackingEnabled(65)&&dialogFieldPath(theme,width,height,p))return 65;
        }
        if(panel==3&&t.equals("dmM")){
            String[] p=compactPath(w);
            if(extraBackingEnabled(48)&&nestedFxMeterBackingPath(panel,theme,width,height,p))return 48;
            if(beta3DeviceDetails()&&extraBackingEnabled(48)&&layerMeterBackingPath(panel,theme,width,height,p))return 48;
            if(extraBackingEnabled(70)&&chainButtonPath(panel,theme,width,height,p))return 70;
            if(extraBackingEnabled(67)&&drumBackingPath(panel,theme,width,height,p))return 67;
            if(extraBackingEnabled(68)&&modulatorBackingPath(panel,theme,width,height,p))return 68;
        }
        if(extraBackingEnabled(59)&&GlassState.inspectorFaders()&&inspectorFaderDisplayPath(panel,theme,width,height,compactPath(w)))return 59;
        int detail=detailRole(w,panel,t,theme,width,height);
        if(detail!=0)return detail;
        if(panel==2&&extraBackingEnabled(54)){
            String[] path=compactPath(w);
            if(deviceInspectorPath(panel,theme,width,height,path)||(deviceInspectorHostPath(theme,width,height,path)&&containsSelectedDeviceInspector(w,4)))return 54;
        }
        if(panel==3){
            String[] selectorPath=compactPath(w);
            if(extraBackingEnabled(53)&&selectorListBackingPath(panel,theme,width,height,selectorPath))return 53;
            if(extraBackingEnabled(47)&&sidechainBackingPath(panel,theme,width,height,selectorPath))return 47;
            if(t.equals("dmM")&&extraBackingEnabled(53)&&"Grey 0".equals(theme)&&nestedContainerPath(panel,theme,width,height,compactPath(w)))return 53;
            if(t.equals(DEV+"Zwl")&&extraBackingEnabled(46)&&deviceDisplayPath(panel,theme,width,height,compactPath(w)))return 46;
            if(t.equals("dmM")&&"Display Background".equals(theme)){
                String[] path=compactPath(w);
                if(extraBackingEnabled(50)&&nestedListPath(panel,theme,width,height,path))return 50;
                if(extraBackingEnabled(48)){
                    boolean direct=false;
                    for(int i=0;i<w.dez();i++)if(w.n_(i)!=null&&w.n_(i).getClass()==ave.class){direct=true;break;}
                    if(deviceMeterBackingPath(theme,width,height,direct,path)||compactDeviceMeterRail(panel,theme,width,height,path))return 48;
                }
                // Do not change nested containers on the display switch.
                if(containsPath(path,DEV+"LQt"))return 0;
            }
            if(extraBackingEnabled(47)&&"Display Background".equals(theme)&&(t.equals("dmM")||t.equals("dVD"))){
                String[] path=compactPath(w);
                if(!containsPath(path,"ave")&&!containsPath(path,DEV+"LQt")&&deviceDisplayPath(panel,theme,width,height,path))return 47;
            }
        }
        if(panel==5&&extraBackingEnabled(51)&&w.getClass()==bbT.class&&((bbT)w).YLV==bbG.jaQ
            &&"Grey 5".equals(theme)&&width>=8&&width<=128&&height>=8&&height<=64&&orderedPath(compactPath(w),"bbT","bDl","aYw"))return 51;
        if((panel==2||r==null)&&t.equals("dRZ")&&extraBackingEnabled(49)){
            String[] path=compactPath(w);
            if(!inspectorFillerPath(2,theme,width,height,path))return 0;
            if(startsPath(path,"dRZ","dVG","aYt","dsu"))return 49;
            // aNB creates dRZ around a doz in the empty inspector content path.
            for(int i=0;i<w.dez();i++)if(w.n_(i)!=null&&w.n_(i).getClass()==doz.class)return 49;
        }
        return 0;
    }
    // dev77: only the observed Display Background wrappers are eligible outside
    // Inspector. No changes to permanent selection rules or signal painting.
    static boolean stockDisplayPath(int panel,long width,long height,String... path){
        if(width<8||height<8||width>2048||height>2048)return false;
        // dev84: experimentally preview actual device display rectangle backings.
        // Scope to structural wrappers in an individual device, never signal drawing.
        if(panel==3)return (startsPath(path,"dmM")||startsPath(path,"dVD"))&&deviceFacePath(panel,width,height,path);
        if(panel==4)return width<=64&&height<=64&&(startsPath(path,"dmM","dVD","dmM","btx","dWI","dVD","dng","btK")||startsPath(path,"dmM","dVD","dmM","btg","dng","dWI","dVD","dVD","dmX"));
        if(panel==5)return width>=12&&width<=512&&height<=1024&&startsPath(path,"dmM","dVD","dmM","dmM","bDF","bzw");
        if(panel==7)return width<=64&&height<=96&&startsPath(path,"dmM","dmM","dVD","ave","dmM","dVD","dVD","dmM","dng","dXc","dmM","dVD","dVt","dmM","aBT","dVS","dVD","aZT","aBI","dVG","dmP","dXc","dnw","aCe");
        return panel==2;
    }
    private static boolean startsPath(String[] path,String... prefix){
        return startsPathAt(path,0,prefix);
    }
    static boolean startsPathAt(String[] path,int offset,String... prefix){
        if(offset<0||offset>path.length||path.length-offset<prefix.length)return false;
        for(int i=0;i<prefix.length;i++)if(!prefix[i].equals(path[offset+i]))return false;
        return true;
    }
    static boolean stockPreviewPath(duh w,int panel,String theme){
        if(w==null)return false;
        if(!"Display Background".equals(theme)||panel==2)return panel>=1&&panel<=6;
        if(!stockDisplayPath(panel,w.SLz(),w.skO(),compactPath(w)))return false;
        return panel!=7||inspectChromeRegion(w).equals("Interface chrome (transport display)");
    }
    private static void rememberStockPreview(duh widget,int panel,String name,Ieo original){
        if(MaterialPreview.active()&&MaterialPreview.stockEligible(GlassState.get(),GlassState.debugPanel(),panel,name,original.YEn(),original.d3J(),original.mQv(),original.FHv())&&stockPreviewPath(widget,panel,name)){
            stockForPreview.set(new StockPending(widget,panel,name,original,GlassState.widgetInspectorEpoch()));
        }
    }
    /** Replaces ONLY the color lookup in the standard widget background paint method. */
    public static Ieo background(eeC theme,duh widget){
        Ieo color=backgroundNow(theme,widget);
        if(color==MARKER)return color;
        // Outside the device panel the rules above come first. What they do not know is glass as well, not a solid block.
        if(Surfaces.gapSurface(theme,color,widget)){stockForPreview.remove();originalForGlass.set(new Pending(color,2,widget,SURFACE));return MARKER;}
        color=Surfaces.warm(color,widget);
        return color==MARKER?color:leftover(color,theme,widget);
    }
    private static Ieo backgroundNow(eeC theme,duh widget){
        originalForGlass.remove();
        stockForPreview.remove();
        Ieo original=theme.v33(widget);
        if(GlassState.opacityScan())scanLookup.set(new ScanLookup(widget,original,GlassState.scanEpoch()));
        if(GlassState.widgetInspector()||GlassState.opacityScan())WidgetInspector.observe(widget,theme,original,"standard lookup");
        try {
            if(original==null)return original;
            if(Surfaces.claim(theme,original,widget)!=null){originalForGlass.set(new Pending(original,3,widget,SURFACE));return MARKER;}
            if(darkTest()&&GlassState.browserEnabled()&&GlassState.opacity()<100
                &&(widget instanceof bcb||widget instanceof bcF)&&neutralLauncherColor(original)
                &&browserPreviewStockPath(String.valueOf(theme.IFc()),widget.SLz(),widget.skO(),compactPath(widget))){
                originalForGlass.set(new Pending(original,1,widget,71));
                if(GlassState.opacityScan())OpacityScanner.focus(widget,"Dev18 confirmed browser preview stock lookup");
                return MARKER;
            }
            if(GlassState.opacityScan()&&widget.SLz()>=80&&widget.SLz()<=1800&&widget.skO()>=36&&widget.skO()<=1400&&neutralLauncherColor(original)){
                String[] floatingPath=compactPath(widget);
                if(orderedPath(floatingPath,"drz","dpv")||orderedPath(floatingPath,"drH","dpv"))
                    OpacityScanner.focus(widget,"Floating stock backing theme="+theme.IFc()+" rgb="+original.YEn()+","+original.d3J()+","+original.mQv());
            }
            // Avoid extra region lookup in the normal rendering path for non-opaque colors.
            int debug=GlassState.debugPanel();
            if(debug==0 && original.FHv()<0.98f)return original;
            Region r=region(widget);
            int extraRole=extraBackingRole(widget,r,String.valueOf(theme.IFc()),original);
            if(extraRole!=0){
                int extraPanel=detailPanel(extraRole);
                {if(GlassState.detailedLog()&&GlassState.claimLog("dev88-extra-candidate:"+extraRole+":"+widgetType(widget.xxo())))GlassState.log(extraBackingName(extraRole)+" candidate: widget="+widgetType(widget)+" theme="+theme.IFc()+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r==null?null:r.root()));}
                originalForGlass.set(new Pending(original,extraPanel,widget,extraRole));return MARKER;
            }
            boolean outerInspector=r==null && (debug==2 || GlassState.inspectorHost()) && inspectorOuterHost(widget);
            if(outerInspector)r=new Region(2,widget);
            if(r==null){
                if(debug==7)return chromeThemeMap(widget,String.valueOf(theme.IFc()),original);
                if(!GlassState.chromeEnabled() || original.FHv()<0.98f)return original;
                if(Math.max(original.YEn(),Math.max(original.d3J(),original.mQv()))>110)return original;
                int role=windowChromeRole(widget,String.valueOf(theme.IFc()));
                if((role==5||role==6)&&!neutralLauncherColor(original))role=0;
                if(role==0){rememberStockPreview(widget,7,String.valueOf(theme.IFc()),original);return original;}
                {if(GlassState.detailedLog()&&GlassState.claimLog("chrome-candidate:"+role))GlassState.log("Interface chrome "+windowChromeName(role)+" candidate: theme="+theme.IFc()+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,null));}
                originalForGlass.set(new Pending(original,7,widget,role));return MARKER;
            }
            int panel=r.panel();
            if(debug==panel){
                Ieo mapped=themeMap(widget,r,String.valueOf(theme.IFc()),original);
                if(mapped!=null)return mapped;
                if(panel==1 || panel==5)return original;
            }
            if(original.FHv()<0.98f)return original;
            if(panel==6 && !GlassState.editorEnabled())return original;
            if(panel==1&&!GlassState.browserEnabled() || panel==2&&!GlassState.inspectorEnabled() || panel==3&&!GlassState.deviceEnabled() || panel==4&&!GlassState.arrangerEnabled() || panel==5&&!GlassState.mixerEnabled())return original;
            String name=String.valueOf(theme.IFc());
            int red=original.YEn(),green=original.d3J(),blue=original.mQv();
            boolean dark=Math.max(red,Math.max(green,blue))<=110;
            String type=widget.getClass().getName();
            int discoveryRole=dark&&!outerInspector?discoveredPolishRole(widget,panel,name):0;
            if(discoveryRole==0 && dark && !outerInspector && arrangerLauncherStructural(widget,r,type,name))discoveryRole=37;
            if(discoveryRole==0 && dark && !outerInspector && arrangerLauncherBacking(widget,r,type,name,original)){
                discoveryRole=38;
                {if(GlassState.detailedLog()&&GlassState.claimLog("arranger-launcher-backing-candidate:"+type+":"+widgetType(widget.xxo())+":"+name))GlassState.log("Arranger launcher backing candidate: widget="+type+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));}
            }
            if(discoveryRole==0 && !outerInspector && arrangerLauncherFiller(widget,r,type,name,original))discoveryRole=39;
            if(discoveryRole==0&&!outerInspector&&arrangerSceneArea(widget,r,type,name,original)){
                discoveryRole=42;
                {if(GlassState.detailedLog()&&GlassState.claimLog("arranger-launcher-scene-area-candidate:"+widgetType(widget.xxo())))GlassState.log("Arranger launcher scene-area backing candidate: widget="+type+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));}
            }
            if(discoveryRole==0&&panel==4&&debug==0&&neutralLauncherColor(original)){
                if(GlassState.arrangerMeters()&&compactMeterBacking(widget,4,name))discoveryRole=40;
                else if(trackVolumeBacking(widget,name))discoveryRole=41;
                else if(trackPanBacking(widget,name))discoveryRole=43;
            }
            if(discoveryRole==0&&deviceParameterListBacking(widget,panel,name,original)){
                discoveryRole=44;
                {if(GlassState.detailedLog()&&GlassState.claimLog("device-parameter-list-candidate"))GlassState.log("Device parameter-list backing candidate: widget="+type+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));}
            }
            boolean target=dark && (discoveryRole!=0 || (outerInspector ? GlassState.inspectorHost() && inspectorOuterCandidate(widget,name) : selected(widget,r,type,name)));
            boolean info=panel==1 && browserInfoBacking(widget,name);
            if(info && GlassState.browserInfo()){if(GlassState.detailedLog()&&GlassState.claimLog("browser-info-candidate"))GlassState.log("Browser information backing candidate: selected="+target+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));}
            if(outerInspector){if(GlassState.detailedLog()&&GlassState.claimLog("inspector-host-candidate:"+type+":"+name+":"+target))GlassState.log("Inspector host candidate: selected="+target+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));}
            int polishRole=panel==4 && dark?arrangerPolishRole(widget,name):0;
            if(polishRole!=0 && GlassState.arrangerPolish()){
                String role=arrangerPolishName(polishRole);
                {if(GlassState.detailedLog()&&GlassState.claimLog("arranger-polish-candidate:"+role))GlassState.log("Arranger polish "+role+" candidate: selected="+target+" theme="+name+" size="+widget.SLz()+"x"+widget.skO());}
            }
            if(panel==4 && dark && (GlassState.arrangerRows() || GlassState.arrangerAutomationHeaders())){
                int row=trackRowLayer(widget,name);
                if(row!=0){if(GlassState.detailedLog()&&GlassState.claimLog("arranger-row-candidate:"+row+":"+type+":"+target))GlassState.log("Arranger "+trackRowName(row)+" candidate: selected="+target+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));}
            }
            if(panel==2 && dark){
                String key=name+":"+type+":"+widgetType(widget.xxo())+":"+widgetType(r.root())+":"+target;
                {if(inspectorLogAllowed("background:"+key))GlassState.log("Inspector background: selected="+target+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));}
            }
            if(panel==3 && dark){
                String role=deviceGlassRole(widget,name);
                if(!role.isEmpty()){if(GlassState.detailedLog()&&GlassState.claimLog("device-candidate:"+role+":"+type+":"+widgetType(widget.xxo())+":"+target))GlassState.log("Device "+role+" candidate: selected="+target+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));}
            }
            if(panel==6 && dark && GlassState.detailedPaintDiagnostics() && (GlassState.editorTools() || GlassState.editorOverview())){
                String role=editorChromeRole(widget,name);
                if(!role.isEmpty()){if(GlassState.detailedLog()&&GlassState.claimLog("editor-chrome-candidate:"+role+":"+editorLayout(widget)))GlassState.log("Detail Editor polish "+role+" candidate: layout="+editorLayout(widget)+" selected="+target+" theme="+name+" size="+widget.SLz()+"x"+widget.skO());}
            }
            if(panel==6 && dark && GlassState.detailedPaintDiagnostics() && editorRulerBacking(widget,name)){
                {if(GlassState.detailedLog()&&GlassState.claimLog("editor-ruler-candidate:"+type+":"+name+":"+target+":"+editorLayout(widget)))GlassState.log("Detail Editor ruler candidate: selected="+target+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));}
            }
            if(panel==5 && dark){
                if(GlassState.detailedPaintDiagnostics()){
                    String ancestry=chain(widget,r.root());
                    if(GlassState.detailedLog()&&GlassState.claimLog("mixer:"+name+":"+ancestry))GlassState.log("Mixer background: selected="+target+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+ancestry);
                }else if(GlassState.detailedLog()&&GlassState.claimLog("mixer-summary:"+name+":"+type+":"+widgetType(widget.xxo())+":"+target)){
                    GlassState.log("Mixer background: selected="+target+" theme="+name+" size="+widget.SLz()+"x"+widget.skO()+" chain="+chain(widget,r.root()));
                }
            }
            if(target){originalForGlass.set(new Pending(original,panel,widget,discoveryRole!=0?discoveryRole:panel==4?(polishRole!=0?polishRole:chromeLayer(widget,name)):(outerInspector?20:info?21:0)));return MARKER;}
            rememberStockPreview(widget,panel,name,original);
            return original;
        }catch(RuntimeException|AssertionError|LinkageError e){{if(GlassState.claimLog("error:"+e.getClass().getName()))GlassState.log("background probe error: "+e);}return original;}
    }
}
