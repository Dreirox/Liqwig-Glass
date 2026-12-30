import com.bitwig.base.geom.bgM;
import com.bitwig.graphics.KGE;
import com.bitwig.graphics.Zj3;
import com.bitwig.graphics.rxJ;
import java.util.EnumSet;

/** Bitwig's progress bar as a slim glass capsule. While it only waits, a soft light glides through instead of stripes. */
final class ProgressBar {
    private ProgressBar(){}
    static final double PERIOD=1.7; // seconds for the light to pass once
    @SuppressWarnings("rawtypes") private static final EnumSet ALL=EnumSet.allOf(bgM.class);

    /** Slim, but never higher than the space, on whole pixels. */
    static double thickness(double height,double scale){return Math.max(2,Math.min(height,2*Math.round(4*Math.max(1,scale))));}
    /** Slow at both ends, quick in the middle. */
    static double glide(double phase){double p=phase-Math.floor(phase);return p*p*(3-2*p);}

    static void paint(rxJ g,double width,double height,double scale,double progress,boolean waiting,double seconds,int rgb){
        double h=thickness(height,scale),y=Math.floor((height-h)/2),r=h/2;if(width<h)return;
        g.AxB();try{
            g.v33(KGE.valueOf("OVER"));
            fill(g,0,y,width,h,r,new Ieo(0f,0f,0f,.34f));
            fill(g,0,y,width,h,r,new Ieo(1f,1f,1f,.07f));
            if(waiting)light(g,y,width,h,r,seconds,rgb);
            else if(progress>0)filled(g,y,width,h,r,Math.min(1,progress),rgb);
            LiquidEdge.groove(g,0,y,width,h,r,ALL); // over the light, as if it were inside the glass
        }finally{g.LHs();}
    }
    private static void fill(rxJ g,double x,double y,double w,double h,double r,Ieo color){g.YLV(color);g.NKN();g.v33(x,y,w,h,r,ALL);g.FSQ();}

    private static void filled(rxJ g,double y,double width,double h,double r,double progress,int rgb){
        double w=Math.max(h,width*progress); // never shorter than its own round ends
        Zj3 brush=g.YLV(0d,y,0d,y+h);
        try{
            brush.v33(0d,color(mix(rgb,0xFFFFFF,.34),1));brush.v33(.5d,color(rgb,1));brush.v33(1d,color(mix(rgb,0,.16),1));
            g.v33(brush);g.NKN();g.v33(0,y,w,h,r,ALL);g.FSQ();
        }finally{brush.ix_();}
        double glow=Math.min(w,5*h);if(glow<=h)return; // the front end is a little brighter
        brush=g.YLV(w-glow,0d,w,0d);
        try{
            brush.v33(0d,color(0xFFFFFF,0));brush.v33(1d,color(0xFFFFFF,.38));
            g.v33(brush);g.NKN();g.v33(w-glow,y,glow,h,r,ALL);g.FSQ();
        }finally{brush.ix_();}
    }
    private static void light(rxJ g,double y,double width,double h,double r,double seconds,int rgb){
        double span=Math.max(6*h,width*.42),from=-span+(width+span)*glide(seconds/PERIOD),left=Math.max(0,from),right=Math.min(width,from+span);
        if(right-left<h)return;
        Zj3 brush=g.YLV(from,0d,from+span,0d);
        try{
            brush.v33(0d,color(rgb,0));brush.v33(.55d,color(rgb,.85));brush.v33(.78d,color(mix(rgb,0xFFFFFF,.45),1));brush.v33(1d,color(rgb,0));
            g.v33(brush);g.NKN();g.v33(left,y,right-left,h,r,ALL);g.FSQ();
        }finally{brush.ix_();}
    }
    private static int mix(int a,int b,double t){
        int c=0;for(int s=16;s>=0;s-=8){double x=(a>>s)&255,z=(b>>s)&255;c|=(int)Math.round(x+(z-x)*t)<<s;}return c;
    }
    private static Ieo color(int rgb,double alpha){return new Ieo(((rgb>>16)&255)/255f,((rgb>>8)&255)/255f,(rgb&255)/255f,(float)alpha);}
}
