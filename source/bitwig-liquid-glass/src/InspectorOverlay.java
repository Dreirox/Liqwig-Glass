import com.bitwig.graphics.rxJ;
import com.bitwig.graphics.KGE;
import com.bitwig.base.geom.Q1;
import dev.dreirox.glass.GlassState;
import java.lang.ref.WeakReference;
import java.util.List;

/** Read-only diagnostic overlay; no widgets, input handlers, or native changes. */
final class InspectorOverlay {
    private InspectorOverlay() {}
    record Box(long x,long y,long w,long h) {
        Box intersect(Box b) {
            long l=Math.max(x,b.x), t=Math.max(y,b.y);
            long r=Math.min(x+w,b.x+b.w), d=Math.min(y+h,b.y+b.h);
            return r>l && d>t?new Box(l,t,r-l,d-t):null;
        }
    }
    private record Frame(WeakReference<aCe> root,int epoch,Box outline,Box card,List<String> lines) {}
    private static volatile Frame current;
    private static final Ieo GREEN=new Ieo(.39f,.94f,.56f,1f), BG=new Ieo(.075f,.10f,.095f,1f), WHITE=new Ieo(.92f,1f,.94f,1f);
    // Absolute layout positions, clipped to every ancestor. Virtual timeline widths may exceed 2^32.
    static Box bounds(aCe root,List<duh> path) {
        long rw=root.SLz(),rh=root.skO();
        if(rw<1||rh<1||rw>32768||rh>32768)return null;
        Box b=new Box(0,0,rw,rh);
        Q1 origin=root.LTf();
        for(duh w:path){
            Q1 p=w.LTf();long x=p.jaQ()-origin.jaQ(),y=p.FHv()-origin.FHv();
            long width=w.SLz(),height=w.skO();
            if(width<=0||height<=0||x<-(1L<<48)||x>(1L<<48)||y<-(1L<<48)||y>(1L<<48)||width>(1L<<48)||height>(1L<<48))return null;
            b=b.intersect(new Box(x,y,width,height));if(b==null)return null;
        }
        return b;
    }
    static void update(aCe root,int epoch,List<duh> path,boolean classified,String region,String widget,String paint,String theme){
        if(!GlassState.widgetInspector()||epoch!=GlassState.widgetInspectorEpoch())return;
        long rw=root.SLz(),rh=root.skO();
        if(rw<220||rh<200||rw>32768||rh>32768){clear();return;}
        long cw=Math.min(440,rw-24);
        Box card=new Box(rw-12-cw,110,cw,99);
        Box target=MaterialPreview.candidateBounds(root,epoch);
        Box outline=target!=null?target:classified?bounds(root,path):null;
        List<String> lines=List.of(region, "Widget: "+widget, theme, paint,
            outline==null?"No classified visible bounds":(target!=null?"Target bounds: ":"Geometry: ")+outline.w+" x "+outline.h,MaterialPreview.hoverStatus(),MaterialPreview.status());
        Frame old=current;
        if(old!=null && old.root.get()==root && old.epoch==epoch && java.util.Objects.equals(old.outline,outline) && old.card.equals(card) && old.lines.equals(lines))return;
        Frame next=new Frame(new WeakReference<>(root),epoch,outline,card,lines);
        current=next;
        // If a concurrent toggle raced with the mouse callback, discard the stale overlay.
        if(!GlassState.widgetInspector()||epoch!=GlassState.widgetInspectorEpoch()){if(current==next)current=null;invalidate(old);invalidate(next);return;}
        invalidate(old);invalidate(next);
    }
    static void refreshMaterialStatus(){invalidate(current);}
    static void clear(){Frame old=current;current=null;invalidate(old);}
    private static void dirty(aCe root,Box b){
        if(b==null)return;
        Box clipped=b.intersect(new Box(0,0,root.SLz(),root.skO()));
        if(clipped!=null)root.TUp(clipped.x,clipped.y,clipped.w,clipped.h);
    }
    private static void invalidate(Frame f){
        if(f==null)return;
        aCe root=f.root.get();if(root==null)return;
        try{
            Box b=f.outline;
            if(b!=null){
                dirty(root,new Box(b.x-2,b.y-2,b.w+4,6));
                dirty(root,new Box(b.x-2,b.y+b.h-4,b.w+4,6));
                dirty(root,new Box(b.x-2,b.y-2,6,b.h+4));
                dirty(root,new Box(b.x+b.w-4,b.y-2,6,b.h+4));
            }
            Box c=f.card;dirty(root,new Box(c.x-2,c.y-2,c.w+4,c.h+4));
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("inspector-overlay-dirty","Widget inspector overlay invalidation failed: "+e);}
    }
    static void paint(aCe root,rxJ g){
        Frame f=current;
        if(f==null||f.root.get()!=root||f.epoch!=GlassState.widgetInspectorEpoch()||!GlassState.widgetInspector())return;
        g.AxB();
        try{
            g.v33(KGE.valueOf("OVER"));
            Box b=f.outline;
            if(b!=null){
                long t=Math.min(2,Math.min(b.w,b.h));
                g.v33((double)b.x,b.y,b.w,t,GREEN);g.v33((double)b.x,b.y+b.h-t,b.w,t,GREEN);
                g.v33((double)b.x,b.y,t,b.h,GREEN);g.v33((double)(b.x+b.w-t),b.y,t,b.h,GREEN);
            }
            Box c=f.card;
            g.v33((double)c.x,c.y,c.w,c.h,BG);g.v33((double)c.x,c.y,3,c.h,GREEN);
            for(int i=0;i<f.lines.size()-2;i++)draw(g,c.x+10,c.y+7+i*13,f.lines.get(i),i==0?GREEN:WHITE,(int)((c.w-20)/7.5));
            draw(g,c.x+10,c.y+7+5*13,MaterialPreview.hoverStatus(),WHITE,(int)((c.w-20)/7.5));
            draw(g,c.x+10,c.y+7+6*13,MaterialPreview.status(),GREEN,(int)((c.w-20)/7.5));
            GlassState.once("inspector-overlay-painted","Widget inspector overlay painted (active)");
        }finally{g.LHs();}
    }
    // Compact original 5x7 glyphs; case preserved because obfuscated class names are case-sensitive.
    private static final String CHARS="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789:.-_/()%?=,+";
    private static final String[] GLYPHS={
      "0E11111F111111","1E11111E11111E","0E11101010110E","1E11111111111E","1F10101E10101F","1F10101E101010","0E11101711110F","1111111F111111","0E04040404040E","0702020212120C","11121418141211","1010101010101F","111B1515111111","11191915131311","0E11111111110E","1E11111E101010","0E11111115120D","1E11111E141211","0F10100E01011E","1F040404040404","1111111111110E","11111111110A04","11111115151B11","11110A040A1111","11110A04040404","1F01020408101F",
      "00000E010F110F","10101E1111111E","00000E1110110E","01010F1111110F","00000E111F100E","0609081C080808","00000F11110F0E","10101E11111111","04000C0404040E","0200060202120C","10101214181412","0C04040404040E","00001A15151515","00001E11111111","00000E1111110E","00001E11111E10","00000F11110F01","00001619101010","00000F100E011E","08081E08080906","0000111111130D","00001111110A04","0000111115150A","0000110A040A11","00001111110F01","00001F0204081F",
      "0E11131519110E","040C040404040E","0E11010204081F","1E01010601111E","02060A121F0202","1F10101E01011E","0608101E11110E","1F010204080808","0E11110E11110E","0E11110F01020C",
      "00040400040400","00000000000C0C","0000001F000000","0000000000001F","01020404081010","02040808080402","08040202020408","19190204081313","0E110102040004","00001F001F0000","00000000000408","0004041F040400"};
    private static final int[][] MASKS=decode();
    private static int[][] decode(){int[][] masks=new int[GLYPHS.length][7];for(int i=0;i<GLYPHS.length;i++)for(int r=0;r<7;r++)masks[i][r]=Integer.parseInt(GLYPHS[i].substring(r*2,r*2+2),16);return masks;}
    static void draw(rxJ g,double x,double y,String text,Ieo color,int max){
        double scale=1.25, advance=6*scale;
        if(text.length()>max)text=text.substring(0,Math.max(0,max-3))+"...";
        g.TUp(color);g.NKN();
        for(int i=0;i<text.length();i++){
            char ch=text.charAt(i);if(ch==' ')continue;
            int k=CHARS.indexOf(ch);if(k<0)k=CHARS.indexOf('?');
            for(int r=0;r<7;r++){int mask=MASKS[k][r];for(int col=0;col<5;col++)if((mask&(1<<(4-col)))!=0)g.TUp(x+i*advance+col*scale,y+r*scale,scale,scale);}
        }
        g.FSQ();
    }
}
