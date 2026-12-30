import com.bitwig.flt.widget.core.timeline.qFm;
import dev.dreirox.glass.GlassState;
import java.lang.ref.WeakReference;
import java.util.ArrayList;

/** Tells the "Glass" backdrop where the main panels are, so that the background can be bent at their edges. */
final class LiquidPanels {
    private LiquidPanels(){}
    static final int MOST=12;
    record Box(int x,int y,int w,int h,boolean dense){
        Box(int x,int y,int w,int h){this(x,y,w,h,false);}
        boolean holds(Box o){return o.x>=x&&o.y>=y&&o.x+o.w<=x+w&&o.y+o.h<=y+h;}
        long packed(){return ((long)x&0xFFFF)<<48|((long)y&0xFFFF)<<32|((long)w&0x7FFF|(dense?0x8000:0))<<16|(h&0x7FFF|(GlassState.lightEffects()?0x8000:0));}
    }
    private static final ArrayList<WeakReference<duh>> known=new ArrayList<>();
    private static int logged;

    /** Called while the frame of a panel is painted: it is on screen, and may have moved. */
    static synchronized void seen(duh panel){
        if(!GlassState.liquidBackdrop()||panel==null)return;
        try{
            add(panel);
            duh root=panel;for(int i=0;i<64&&root.xxo()!=null;i++)root=root.xxo();
            publish(root);
        }catch(RuntimeException|AssertionError|LinkageError failure){failed(failure);}
    }
    /** Called when a window is painted: a panel may have been closed. */
    static synchronized void window(duh root){
        if(!GlassState.liquidBackdrop())return;
        try{
            if(root.kH_()==null)return; // not on a screen
            LiquidGlassNativeProbe.dimming((int)GlassState.glassDimming());
            long now=System.nanoTime();
            if(now-searched>400_000_000L&&root.SLz()>=600){searched=now;budget=900;search(root,0);}
            if(!known.isEmpty())publish(root);
        }catch(RuntimeException|AssertionError|LinkageError failure){failed(failure);}
    }
    private static long searched=System.nanoTime()-1_000_000_000L;
    private static int budget;
    /** Browser, device chain, mixer and detail editor have no frame of their own that would lead here. */
    private static void search(duh w,int depth){
        if(depth>28||--budget<0)return;
        if(panel(w)){add(w);return;}
        for(int i=0,n=Math.min(48,w.dez());i<n;i++){duh child=w.n_(i);if(child!=null&&child.SLz()>=90&&child.skO()>=60&&shown(w,child))search(child,depth+1);}
    }
    static boolean panel(duh w){return w instanceof cFv||w instanceof aLF||w instanceof aXN||w instanceof aYi||w instanceof aXY||w instanceof aYw||w instanceof aYE||w instanceof aZa||w instanceof qFm;}
    private static void add(duh panel){
        for(WeakReference<duh> k:known)if(k.get()==panel)return;
        known.removeIf(k->k.get()==null);if(known.size()<64)known.add(new WeakReference<>(panel));
    }

    private static void publish(duh root){
        long width=root.SLz(),height=root.skO();if(width<200||height<200||width>32000||height>32000)return;
        ArrayList<Box> all=new ArrayList<>();
        for(WeakReference<duh> k:known){Box b=k.get()==null?null:place(k.get(),root);if(b!=null)all.add(b);}
        java.util.List<Box> boxes=outer(all,(int)width,(int)height);
        if(!LiquidGlassNativeProbe.panels((int)width,(int)height,boxes))return;
        if(logged++<40)GlassState.log("Liquid panels, not a fallback: window "+width+"x"+height+" "+boxes);
    }
    /** Where a panel is in its window, or null when it is not shown there. */
    static Box place(duh w,duh root){
        // First find out whether it still belongs to this window. Asking a closed panel whether it is shown lays it out, which fails without a window.
        duh[] path=new duh[64];int n=0;
        for(duh q=w;q!=null;q=q.xxo()){if(n==path.length)return null;path[n++]=q;}
        if(n==0||path[n-1]!=root||root.kH_()==null)return null;
        long x=0,y=0;
        for(int i=n-1;i>0;i--){ // from the window down, and no further than the first hidden part
            duh parent=path[i],q=path[i-1];
            if(!shown(parent,q))return null;
            x+=q.TZp();y+=q.U2F();
        }
        return new Box((int)x,(int)y,(int)w.SLz(),(int)w.skO(),w instanceof aYi);
    }
    private static boolean shown(duh parent,duh q){return !q.OBW()&&q.SLz()>0&&q.skO()>0&&parent.SRI(q);}
    private static void failed(Throwable failure){known.clear();GlassState.once("liquid-panels","Glass panels fallback: "+failure);}
    /** Only whole panels: no small boxes, nothing inside another panel, everything cut to the window. */
    static java.util.List<Box> outer(java.util.List<Box> all,int width,int height){
        ArrayList<Box> cut=new ArrayList<>();
        for(Box b:all){
            int x=Math.max(0,b.x),y=Math.max(0,b.y),r=Math.min(width,b.x+b.w),e=Math.min(height,b.y+b.h);
            if(r-x>=90&&e-y>=60)cut.add(new Box(x,y,r-x,e-y,b.dense));
        }
        cut.sort((a,b)->Long.compare((long)b.w*b.h,(long)a.w*a.h));
        ArrayList<Box> result=new ArrayList<>();
        for(Box b:cut)if(result.size()<MOST&&result.stream().noneMatch(o->o.holds(b)))result.add(b);
        result.sort((a,b)->a.y!=b.y?a.y-b.y:a.x-b.x);
        return result;
    }
}
