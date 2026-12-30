import com.bitwig.graphics.KGE;
import com.bitwig.graphics.rxJ;
import com.bitwig.base.geom.ERB;
import dev.dreirox.glass.GlassState;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * The look of all panels, decided the other way round: every dark neutral surface is glass,
 * and only the exceptions are listed. Each surface has one of a few kinds; a kind has one look.
 */
final class Surfaces {
    private static final String DEV="com.bitwig.flt.widget.core.device.";
    /** tier: how much denser (+) or clearer (-) than the panel. frame: carries the plain tint, like the box around a device. */
    enum Kind {
        SHELL(-.47,true),HEADER(.80,true),FRAME(0,true),RAISED(.45,true),PANEL(0,false),DISPLAY(.25,false),FIELD(.20,false),LINE(-.50,false),
        BODY(.48,true),BAND(.50,false),WIDE(-.26,true);
        final double tier;final boolean frame;
        Kind(double tier,boolean frame){this.tier=tier;this.frame=frame;}
    }
    /** What stays as Bitwig or the older rules draw it. */
    static boolean exception(String... path){
        for(String type:path)if(type.equals(DEV+"hPR"))return true; // the expanded Grid editor has its own rules
        return false;
    }
    /** Inside a device, as opposed to the box and the chain around it. */
    static boolean insideDevice(String... path){
        for(String type:path){
            if(type.equals(DEV+"S1I"))return true;
            if(type.equals(DEV+"Ozp")||type.equals("aYi"))return false;
        }
        return false;
    }
    /** The one place that decides. role: "shell", "header" or "". Null means exception. */
    static Kind classify(String theme,long width,long height,String role,String... path){
        if(exception(path))return null;
        if(role.equals("shell"))return Kind.SHELL;
        if(role.equals("header"))return Kind.HEADER;
        if(Math.min(width,height)<=4)return Kind.LINE;
        String type=path.length==0?"":path[0];
        if(type.equals("dMY")||type.equals("dMN"))return Kind.FIELD;
        if(theme.equals("Grey 6")||theme.equals("Grey 7")||theme.equals("Grey 8"))return Kind.RAISED;
        if(!insideDevice(path))return Kind.FRAME;
        return switch(theme){
            case "Display Background","Field background","Grey Display Background","Grey 0","The Grid (background)"->Kind.DISPLAY;
            default->Kind.PANEL;
        };
    }
    /**
     * The inspector. Its known parts are already glass; this covers what no rule recognizes, with the same strengths.
     * Only the theme's own surface roles: a dark color swatch is a value, not a surface.
     */
    static Kind classifyInspector(String theme,long width,long height,String... path){
        if(exception(path)||!GlassProbe.detailColor(theme)&&!theme.equals("Grey 6"))return null;
        if(Math.min(width,height)<=4)return Kind.LINE;
        String type=path.length==0?"":path[0];
        boolean display=!theme.startsWith("Grey ")||theme.equals("Grey 0")||theme.equals("Grey Display Background");
        if(type.equals("dMY")||type.equals("dMN")||type.equals("dBc")||display&&height<=48)return Kind.FIELD;
        if(theme.equals("Grey 6"))return Kind.RAISED;
        if(display||height<48||type.equals("dXo"))return Kind.BAND;
        return width>=120&&height>=120?Kind.BODY:Kind.FRAME;
    }
    /** Browser, arranger, mixer and detail editor, in the same way: strips and boxes blend into the panel, readouts are a little denser. */
    static Kind classifyPanel(String theme,long width,long height,String... path){
        if(exception(path)||!GlassProbe.detailColor(theme)&&!theme.equals("Grey 6"))return null;
        if(Math.min(width,height)<=4)return Kind.LINE;
        if(!theme.startsWith("Grey ")||theme.equals("Grey 0")||theme.equals("Grey Display Background"))return height<=48?Kind.FIELD:Kind.DISPLAY;
        if(theme.equals("Grey 6"))return Kind.RAISED;
        return width>=120&&height>=120?Kind.WIDE:Kind.FRAME;
    }
    static double opacity(double panel,double hierarchy,Kind kind){
        double percent=GlassProbe.hierarchyOpacity(panel,hierarchy,kind.tier);
        return kind==Kind.LINE?Math.min(36,percent):percent;
    }

    // One decision per element, kept until its size, role or parent changes. The parent is held weakly:
    // it owns the element, so a strong reference would keep closed devices in memory.
    private record Decision(int panel,Kind kind,long width,long height,String theme,WeakReference<duh> parent,Ieo original){
        boolean fits(duh w,String role){return width==w.SLz()&&height==w.skO()&&parent.get()==w.xxo()&&theme.equals(role);}
    }
    private static final ThreadLocal<WeakHashMap<duh,Decision>> memory=ThreadLocal.withInitial(WeakHashMap::new);

    static boolean active(){return active(3);}
    static boolean active(int panel){
        if(!GlassState.surfaces()||!GlassProbe.darkTest())return false;
        return switch(panel){
            case 3->GlassState.deviceEnabled()&&GlassState.deviceOpacity()<100;
            case 2->GlassState.inspectorEnabled()&&GlassState.inspectorOpacity()<100;
            case 5->GlassState.mixerEnabled()&&GlassState.mixerOpacity()<100;
            case 1->GlassState.browserEnabled()&&GlassState.opacity()<100;
            case 4->GlassState.arrangerEnabled()&&GlassState.arrangerOpacity()<100;
            case 6->GlassState.editorEnabled()&&GlassState.editorOpacity()<100;
            default->false;
        };
    }
    /** Any element of the device panel that is not an exception. */
    static boolean owns(duh widget){
        if(!active())return false;
        GlassProbe.Region region=GlassProbe.region(widget);
        return region!=null&&region.panel()==3&&!exception(GlassProbe.compactPath(widget));
    }
    /** Every panel but the device panel: the older rules come first there and this only fills the gaps. 0 otherwise. */
    static int ruledPanel(duh widget){
        if(!GlassState.surfaces())return 0;
        GlassProbe.Region region=GlassProbe.region(widget);
        int panel=region==null?0:region.panel();
        return panel!=0&&panel!=3&&active(panel)&&!exception(GlassProbe.compactPath(widget))?panel:0;
    }
    /** Most elements have no dark solid background at all. That is cheap to see; finding the panel is not. */
    private static boolean dark(Ieo c){return GlassProbe.neutralLauncherColor(c)||coolSurface(c);}
    static boolean gapSurface(eeC theme,Ieo original,duh widget){if(!dark(original))return false;int panel=ruledPanel(widget);return panel!=0&&claim(theme,original,widget,panel)!=null;}
    static boolean gapFace(eeC theme,duh widget,rxJ graphics){int panel=ruledPanel(widget);return panel!=0&&beginFace(theme,widget,graphics,panel);}
    static boolean gapShape(eeC theme,Ieo original,duh widget){if(!dark(original))return false;int panel=ruledPanel(widget);return panel!=0&&beginShape(theme,original,widget,panel);}
    /** A plain button or dropdown no rule knows. Very small ones may be color swatches. */
    static int gapButton(duh widget,boolean dropdown){
        long w=widget.SLz(),h=widget.skO();
        if(w>512||h>48||h<8||!dropdown&&w<24)return 0;
        return owns(widget)?3:ruledPanel(widget);
    }
    /** The kind of this surface, or null when it is not ours. */
    static Kind claim(eeC theme,Ieo original,duh widget){return claim(theme,original,widget,3);}
    static Kind claim(eeC theme,Ieo original,duh widget,int panel){
        if(theme==null||widget==null||!active(panel)||!GlassProbe.neutralLauncherColor(original)&&!coolSurface(original))return null;
        try{
            String role=String.valueOf(theme.IFc());
            WeakHashMap<duh,Decision> known=memory.get();
            Decision d=known.get(widget);
            if(d==null||!d.fits(widget,role)){
                GlassProbe.Region region=GlassProbe.region(widget);
                int own=region==null?0:region.panel();
                Kind kind=own==2?classifyInspector(role,widget.SLz(),widget.skO(),GlassProbe.compactPath(widget))
                    :own!=0&&own!=3?classifyPanel(role,widget.SLz(),widget.skO(),GlassProbe.compactPath(widget)):own!=3?null
                    :classify(role,widget.SLz(),widget.skO(),GlassProbe.deviceGlassRole(widget,role),GlassProbe.compactPath(widget));
                d=new Decision(own,kind,widget.SLz(),widget.skO(),role,new WeakReference<>(widget.xxo()),original);
                known.put(widget,d);
                if(kind!=null&&own==panel&&GlassState.claimLog("surface:"+own+":"+kind+":"+role+":"+widget.getClass().getName()))
                    GlassState.log("Surface "+kind+" role="+role+" size="+widget.SLz()+"x"+widget.skO()+" path="+String.join(" <- ",GlassProbe.compactPath(widget)));
            }else if(d.original()!=original)known.put(widget,new Decision(d.panel(),d.kind(),d.width(),d.height(),d.theme(),d.parent(),original));
            return d.panel()==panel?d.kind():null;
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("surface-claim","Surface decision fallback: "+e);return null;}
    }
    /** The slate greys of the stock theme: a little more blue than a neutral grey, never a real color. */
    static boolean cool(double r,double g,double b){return r<=g&&g<=b&&b<=.61&&b-r<=Math.max(.04,.30*b);}
    private static boolean cool(Ieo c){return cool(c.jaQ(),c.EwU(),c.qKA());}
    private static boolean coolSurface(Ieo c){return c!=null&&!c.cPL()&&c.FHv()>=.98f&&Math.max(c.YEn(),Math.max(c.d3J(),c.mQv()))<=110&&cool(c);}
    private static Ieo grey(Ieo c){float v=.3f*c.jaQ()+.59f*c.EwU()+.11f*c.qKA();return new Ieo(v,v,v,c.FHv());}
    /** Faces that are see-through already, and slate button colors: they keep their strength but take the palette. */
    static Ieo warm(Ieo c,duh widget){
        try{
            if(c==null||c.cPL()||!GlassState.vivid()||!cool(c)||c.qKA()-c.jaQ()<.012f||!owns(widget)&&ruledPanel(widget)==0)return c;
            Ieo plain=grey(c);
            return c.FHv()>=.98f?plain:GlassProbe.glassTone(plain);
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("surface-warm","Surface tone fallback: "+e);return c;}
    }
    /** A field with one of our dark faces: its text can never be meant for a light background. */
    static boolean isField(duh widget){
        Decision d=decided(widget);return d!=null&&d.kind()==Kind.FIELD&&active(d.panel());
    }
    /** Inactive values stay dimmer than active ones, but never sink into the glass. */
    static Ieo label(Ieo c){
        if(c==null||c.cPL())return c;
        float max=Math.max(c.jaQ(),Math.max(c.EwU(),c.qKA())),shown=max*c.FHv();
        if(shown>=.60f)return c;
        if(GlassState.claimLog("dim-label:"+c.YEn()+","+c.d3J()+","+c.mQv()+","+c.FHv()))GlassState.log("Dim label "+c.YEn()+","+c.d3J()+","+c.mQv()+" alpha="+c.FHv());
        float k=max<=.01f?0:.64f/max,rest=max<=.01f?.64f:0;
        // A dark red or blue stays hard to read even at full strength, so mix in some light.
        float r=c.jaQ()*k+rest,g=c.EwU()*k+rest,b=c.qKA()*k+rest;
        return new Ieo(r+(.64f-r)*.4f,g+(.64f-g)*.4f,b+(.64f-b)*.4f,1f); // solid, or the switched-off filter would take it for a surface
    }
    /** The one color step. The caller hands the result to glassTone, which adds the palette. */
    static Ieo color(Ieo original,Kind kind,duh widget){return color(original,kind,widget,3);}
    static Ieo color(Ieo original,Kind kind,duh widget,int panel){
        float alpha=panel==2&&kind==Kind.FIELD?GlassProbe.inspectorFieldAlpha(GlassState.inspectorOpacity())
            :(float)(opacity(GlassState.panelOpacity(panel),GlassState.hierarchyStrength(),kind)/100);
        Ieo c;int tint=GlassState.effectiveTint();
        if(GlassState.silver()&&GlassState.vivid()&&tint==2&&kind==Kind.DISPLAY) // black print on silver
            return new Ieo(14/255f,14/255f,15/255f,alpha+(1-alpha)*.36f);
        if(cool(original))original=grey(original);
        if(tint==0||!kind.frame&&GlassState.vivid())c=new Ieo(original.jaQ(),original.EwU(),original.qKA(),alpha);
        else if(tint==2)c=new Ieo((float)(GlassState.effectiveRed()/255),(float)(GlassState.effectiveGreen()/255),(float)(GlassState.effectiveBlue()/255),alpha);
        else c=new Ieo(.08f,.08f,.09f,alpha);
        if(kind==Kind.HEADER&&GlassProbe.selectedDeviceHeader(widget))
            c=new Ieo(c.jaQ()*.65f+.11f,c.EwU()*.65f+.12f,c.qKA()*.65f+.13f,GlassProbe.selectedHeaderAlpha(alpha));
        return c;
    }
    private static Decision decided(duh widget){return memory.get().get(widget);}
    /** The surface a control sits on, for the space outside its rounded corners. */
    static Ieo behind(duh widget){
        if(!active())return null;
        try{
            duh q=widget.xxo();
            for(int i=0;i<12&&q!=null;i++,q=q.xxo()){
                Decision d=decided(q);
                if(d!=null&&d.kind()!=null&&d.panel()==3)return color(d.original(),d.kind(),q);
            }
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("surface-behind","Surface behind fallback: "+e);}
        return null;
    }

    static boolean fill(rxJ g,ERB rect,Ieo original,duh widget){
        Decision d=decided(widget);if(d==null||d.kind()==null)return false;
        boolean saved=false,done=false;
        try{
            Ieo c=color(original,d.kind(),widget,d.panel());
            g.AxB();saved=true;
            GlassProbe.fillGlassPath(g,rect.cSc(),rect.cPL(),rect.FSQ(),rect.zeN(),c,false);done=true;
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("surface-fill","Surface fill fallback: "+e);}
        finally{if(saved)g.LHs();}
        return done;
    }

    // Device faces: Bitwig builds the shape between the color lookup and the fill.
    private record Face(duh widget,rxJ graphics,Ieo color){}
    private static final ThreadLocal<Face> face=new Slot<>();
    private static final ThreadLocal<duh> painted=new Slot<>();
    static boolean beginFace(eeC theme,duh widget,rxJ graphics){return beginFace(theme,widget,graphics,3);}
    static boolean beginFace(eeC theme,duh widget,rxJ graphics,int panel){
        face.remove();painted.remove();
        if(graphics==null||!active(panel)||!(widget instanceof aNT device)||device.GaO()==null||device.GaO().FHv()!=feZ.TUp)return false;
        Ieo original=theme.v33(widget);Kind kind=claim(theme,original,widget,panel);
        if(kind==null)return false;
        face.set(new Face(widget,graphics,GlassProbe.glassTone(color(original,kind,widget,panel))));
        return true;
    }
    static boolean flattenGradient(rxJ g){
        Face f=face.get();if(f==null||f.graphics()!=g)return false;
        g.TUp(f.color());return true;
    }
    static boolean fillFace(rxJ g){
        Face f=face.get();if(f==null||f.graphics()!=g)return false;
        face.remove();
        g.AxB();
        try{g.v33(KGE.valueOf("SOURCE"));g.TUp(f.color());g.FSQ();}finally{g.LHs();}
        painted.set(f.widget());
        return true;
    }
    static boolean endFace(duh widget){
        boolean ours=painted.get()==widget;face.remove();painted.remove();return ours;
    }

    // Number fields and framed boxes: one lookup, then one shape.
    private static final ThreadLocal<Ieo> shape=new Slot<>();
    static void cancelShape(){shape.remove();}
    static boolean shapeReady(){return shape.get()!=null;}
    static boolean beginShape(eeC theme,Ieo original,duh widget){return beginShape(theme,original,widget,3);}
    static boolean beginShape(eeC theme,Ieo original,duh widget,int panel){
        shape.remove();
        Kind kind=claim(theme,original,widget,panel);if(kind==null)return false;
        shape.set(GlassProbe.glassTone(color(original,kind,widget,panel)));return true;
    }
    static boolean fillShape(rxJ g,double x,double y,double w,double h,Runnable draw){
        Ieo c=shape.get();shape.remove();if(c==null)return false;
        g.AxB();
        try{g.v33(KGE.valueOf("SOURCE"));g.TUp(c);draw.run();}finally{g.LHs();}
        return true;
    }
}
