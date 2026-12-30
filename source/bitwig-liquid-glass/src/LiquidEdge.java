import com.bitwig.graphics.RK;
import com.bitwig.graphics.Zj3;
import com.bitwig.graphics.rxJ;
import dev.dreirox.glass.GlassState;
import java.util.EnumSet;

/** The "Lens" style: a lit rim, short reflections on it and a soft sheen, as if every control were a small lens. */
final class LiquidEdge {
    private LiquidEdge(){}
    /** The edge is decoration: if it fails, the control is still there without it. */
    private static void failed(Throwable failure){GlassState.once("liquid-edge","Liquid Glass edge fallback: "+failure);}
    private static Ieo white(double alpha){return new Ieo(1f,1f,1f,(float)Math.max(0,Math.min(1,alpha)));}

    /** Buttons and fields: sheen, rim and reflections. */
    @SuppressWarnings("rawtypes")
    static void face(rxJ g,double x,double y,double w,double h,double radius,EnumSet corners,double strength){
        if(w<6||h<6)return;
        g.AxB();try{
            sheen(g,x,y,w,h,radius,corners,.09*strength,.05*strength);
            rim(g,x,y,w,h,radius,corners,.68*strength,.17*strength,.42*strength);
            if(w>=30){glint(g,x,y,w,h,radius,.30,.42,.55*strength,true);glint(g,x,y,w,h,radius,.68,.38,.38*strength,false);}
        }catch(RuntimeException|AssertionError|LinkageError failure){failed(failure);}
        finally{g.LHs();}
    }
    /** Panels: only the edge, because their content is already there. */
    @SuppressWarnings("rawtypes")
    static void frame(rxJ g,double x,double y,double w,double h,double radius,EnumSet corners){
        if(w<12||h<12)return;
        g.AxB();try{
            rim(g,x,y,w,h,radius,corners,.40,.13,.24);
            if(w>=80){glint(g,x,y,w,h,radius,.26,.34,.75,true);glint(g,x,y,w,h,radius,.72,.30,.50,false);}
        }catch(RuntimeException|AssertionError|LinkageError failure){failed(failure);}
        finally{g.LHs();}
    }
    /** Menus and dialogs: a sheen at the top, then the edge of a panel. */
    @SuppressWarnings("rawtypes")
    static void card(rxJ g,double x,double y,double w,double h,double radius,EnumSet corners){
        g.AxB();try{sheen(g,x,y,w,h,radius,corners,.06,.03);}
        catch(RuntimeException|AssertionError|LinkageError failure){failed(failure);}
        finally{g.LHs();}
        frame(g,x,y,w,h,radius,corners);
    }

    @SuppressWarnings("rawtypes")
    private static void sheen(rxJ g,double x,double y,double w,double h,double radius,EnumSet corners,double top,double bottom){
        Zj3 brush=g.YLV(0d,y,0d,y+h);
        try{
            brush.v33(0d,white(top));brush.v33(.45d,white(top*.3));brush.v33(.62d,white(0));brush.v33(1d,white(bottom));
            g.v33(brush);g.NKN();g.v33(x,y,w,h,radius,corners);g.FSQ();
        }finally{brush.ix_();}
    }
    /** The rim alone, for sliders. */
    @SuppressWarnings("rawtypes")
    static void groove(rxJ g,double w,double h,double radius,EnumSet corners){groove(g,0,0,w,h,radius,corners);}
    @SuppressWarnings("rawtypes")
    static void groove(rxJ g,double x,double y,double w,double h,double radius,EnumSet corners){
        try{rim(g,x,y,w,h,radius,corners,.10,.14,.45);}catch(RuntimeException|AssertionError|LinkageError failure){failed(failure);}
    }
    /** One pixel wide and filled, not stroked: the area between the shape and the same shape one pixel smaller. */
    @SuppressWarnings("rawtypes")
    private static void rim(rxJ g,double x,double y,double w,double h,double radius,EnumSet corners,double top,double side,double bottom){
        if(w<4||h<4)return;
        Zj3 brush=g.YLV(0d,y,0d,y+h);
        g.AxB();try{
            brush.v33(0d,white(top));brush.v33(.35d,white(side));brush.v33(.70d,white(side));brush.v33(1d,white(bottom));
            g.v33(brush);g.NKN();g.v33(x,y,w,h,radius,corners);g.v33(x+1,y+1,w-2,h-2,Math.max(0,radius-1),corners);
            g.v33(RK.TUp);g.FSQ();
        }finally{g.LHs();brush.ix_();}
    }
    /** A short reflection on the straight part of the upper or lower edge. */
    private static void glint(rxJ g,double x,double y,double w,double h,double radius,double center,double share,double light,boolean upper){
        double from=x+Math.max(1,radius*.7),to=x+w-Math.max(1,radius*.7);
        double middle=x+w*center,half=Math.min(w*share/2,160),left=Math.max(from,middle-half),right=Math.min(to,middle+half);
        if(right-left<6)return;
        Zj3 brush=g.YLV(left,0d,right,0d);
        try{
            brush.v33(0d,white(0));brush.v33(.5d,white(light));brush.v33(1d,white(0));
            g.v33(brush);g.NKN();g.TUp(left,upper?y:y+h-1,right-left,1d);g.FSQ();
        }finally{brush.ix_();}
        if(h<40)return;
        brush=g.YLV(left,0d,right,0d); // a faint glow inside the glass, only where there is room for it
        try{
            brush.v33(.15d,white(0));brush.v33(.5d,white(light*.16));brush.v33(.85d,white(0));
            g.v33(brush);g.NKN();g.TUp(left,upper?y+1:y+h-3,right-left,2d);g.FSQ();
        }finally{brush.ix_();}
    }
}
