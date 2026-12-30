import com.bitwig.graphics.rxJ;
import com.bitwig.graphics.KGE;
import dev.dreirox.glass.GlassState;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** A tiny status-only, non-interactive badge drawn after stock window painting. */
final class InspectorIndicator {
    private InspectorIndicator() {}
    private static final long WIDTH=184, HEIGHT=24, MARGIN=12, Y=80;
    private static final Map<aCe,Boolean> ROOTS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final Ieo BACK=new Ieo(0.055f,0.25f,0.14f,1f);
    private static final Ieo GREEN=new Ieo(0.39f,0.94f,0.56f,1f);
    private static final Ieo WHITE=new Ieo(0.92f,1f,0.94f,1f);
    private static final String LABEL="INSPECTOR ACTIVE";
    // 5x7 vector glyphs represented as row masks. No font lookup or new resources.
    private static final int[][] LETTERS={
        {14,4,4,4,4,4,14}, // I
        {17,25,25,21,19,19,17}, // N
        {15,16,16,14,1,1,30}, // S
        {30,17,17,30,16,16,16}, // P
        {31,16,16,30,16,16,31}, // E
        {14,17,16,16,16,17,14}, // C
        {31,4,4,4,4,4,4}, // T
        {14,17,17,17,17,17,14}, // O
        {30,17,17,30,20,18,17}, // R
        {14,17,17,31,17,17,17}, // A
        {17,17,17,17,17,10,4} // V
    };
    private static final String ALPHABET="INSPECTORAV";
    private static long x(long width){return width-MARGIN-WIDTH;}
    private static boolean fits(long width,long height){return width>=WIDTH+2*MARGIN && height>=Y+HEIGHT+MARGIN;}
    private static void refresh(){
        MaterialPreview.clear();
        InspectorOverlay.clear();
        ArrayList<aCe> roots;
        synchronized(ROOTS){roots=new ArrayList<>(ROOTS.keySet());}
        for(aCe root:roots){
            if(root==null)continue;
            try{
                if(fits(root.SLz(),root.skO()))root.TUp(x(root.SLz())-2,Y-2,WIDTH+4,HEIGHT+4);
            }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("indicator-invalidation", "Widget inspector indicator invalidation failed: "+e);}
        }
    }
    private static void scanChange(){
        OpacityScanner.changed();
        ArrayList<aCe> roots;
        synchronized(ROOTS){roots=new ArrayList<>(ROOTS.keySet());}
        for(aCe r:roots)try{
            if(r!=null)r.TUp(0L,0L,r.SLz(),r.skO());
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("scan-refresh","Scan refresh failed "+e);}
    }
    static void paint(aCe root,rxJ g){
        try{
            if(root==null)return;
            ROOTS.put(root,Boolean.TRUE);
            GlassState.registerScanChange(InspectorIndicator::scanChange);
            if(GlassState.opacityScan())OpacityScanner.paint(root,g);
            GlassState.registerInspectorIndicatorRefresh(InspectorIndicator::refresh);
            GlassState.registerInspectorMaterialActions(MaterialPreview::action);
            if(!GlassState.widgetInspector() || !fits(root.SLz(),root.skO()))return;
            InspectorOverlay.paint(root,g);
            paintBadge(g,x(root.SLz()),Y);
            GlassState.once("inspector-indicator-painted", "Widget inspector indicator painted (active)");
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("indicator-paint-error","Widget inspector indicator paint failed: "+e);}
    }
    static void paintBadge(rxJ g,double x,double y){
        g.AxB();
        try{
            g.v33(KGE.valueOf("OVER"));
            g.v33(x,y,WIDTH,HEIGHT,BACK);
            g.v33(x,y,3,HEIGHT,GREEN);
            g.v33(x+9,y+8,8,8,GREEN);
            double scale=1.5, tx=x+24, ty=y+7;
            g.TUp(WHITE);g.NKN();
            for(int i=0;i<LABEL.length();i++){
                int k=ALPHABET.indexOf(LABEL.charAt(i));
                if(k<0)continue;
                for(int r=0;r<7;r++)for(int c=0;c<5;c++){
                    if((LETTERS[k][r] & (1<<(4-c)))!=0)g.TUp(tx+i*6*scale+c*scale,ty+r*scale,scale,scale);
                }
            }
            g.FSQ();
        }finally{g.LHs();}
    }
}
