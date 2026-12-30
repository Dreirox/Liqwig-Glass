import dev.dreirox.glass.GlassState;
/**
 * The look of a switched-off device. Text, knobs and accents turn grey as Bitwig does it, but stay readable.
 * Surfaces keep their color: the stock grey is made for solid panels and showed up as blue-grey blocks on tinted glass.
 */
final class SwitchedOff implements cNp {
    private final cNp stock;private final boolean device;
    /** device: the whole device is off. Otherwise a single element that has no function right now. */
    SwitchedOff(cNp stock,boolean device){this.stock=stock;this.device=device;}
    private static double ramp(double from,double to,double v){double t=Math.max(0,Math.min(1,(v-from)/(to-from)));return t*t*(3-2*t);}
    /** 1 = a surface, keep its color. 0 = content, grey it out. In between there is no visible step. */
    static double surface(double r,double g,double b,double a,double tr,double tg,double tb){
        double max=Math.max(r,Math.max(g,b));
        if(a>=.98)return 1-ramp(.24,.42,max);
        if(Math.max(Math.abs(r-tr),Math.max(Math.abs(g-tg),Math.abs(b-tb)))<.03)return 1; // the tint itself
        return 1-ramp(.50,.72,max);
    }
    static boolean neutral(double r,double g,double b){return GlassProbe.toneable((int)Math.round(r*255),(int)Math.round(g*255),(int)Math.round(b*255))||Surfaces.cool(r,g,b);}
    static final double FLOOR=.56;
    static double floor(double r,double g,double b,double a){return a<.5?0:ramp(.35,.50,Math.max(r,Math.max(g,b)));}
    public double[] transform(double r,double g,double b,double a){
        double[] off=stock.transform(r,g,b,a);
        if(!GlassProbe.darkTest()||device&&(!GlassState.deviceEnabled()||GlassState.deviceOpacity()>=100))return off;
        double keep=surface(r,g,b,a,GlassState.effectiveRed()/255,GlassState.effectiveGreen()/255,GlassState.effectiveBlue()/255);
        if(keep>=1)return new double[]{r,g,b,off[3]};
        double[] c={off[0]+(r-off[0])*keep,off[1]+(g-off[1])*keep,off[2]+(b-off[2])*keep,off[3]};
        // Bitwig also sends button colors through here before they are painted. A grey has to stay a plain grey,
        // otherwise it no longer counts as neutral afterwards and misses the palette.
        if(neutral(r,g,b)){double grey=.3*c[0]+.59*c[1]+.11*c[2];c[0]=c[1]=c[2]=grey;}
        // Both filters can hit the same label, which then sinks into the glass. Keep a readable rest.
        double lift=(FLOOR*floor(r,g,b,a)-Math.max(c[0],Math.max(c[1],c[2])))*(1-keep);
        if(lift>0)for(int i=0;i<3;i++)c[i]=Math.min(1,c[i]+lift);
        return c;
    }
}
