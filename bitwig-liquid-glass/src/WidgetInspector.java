import dev.dreirox.glass.GlassState;
import com.bitwig.graphics.rxJ;
import com.bitwig.base.geom.Q1;
import java.time.Instant;
import java.util.ArrayList;
import java.util.WeakHashMap;
import java.util.List;

/** Dev-only read-only hover inspector. No event consumption; the separate status badge has its own paint hook. */
final class WidgetInspector {
    private WidgetInspector() {}
    private record Observation(String theme,String rgb,String route,String applied,long observedAt) {}
    private static final WeakHashMap<duh,Observation> observed=new WeakHashMap<>();
    private static int epoch=-1;
    private static long lastPoll=0;
    private static boolean pointerSeen=false, badRootSeen=false, badBoundsSeen=false;
    private static String lastSignature="";
    private record HitSnapshot(int epoch,String key,String report) {}
    private static HitSnapshot lastHit;
    static synchronized boolean recordBlockedPin(){
        HitSnapshot h=lastHit;
        if(h==null||!GlassState.widgetInspector()||h.epoch()!=GlassState.widgetInspectorEpoch())return false;
        return GlassState.materialBlockedReport(h.key(),"Liqwig Glass Beta 2.0.2 | Blocked material pin\nAttempt time: "+Instant.now()+"\nReason: no eligible observed stock fill in the selected path. No new preview applied.\n\n"+h.report());
    }
    private static final long INTERVAL=250_000_000L;
    static final ClassValue<String> painterOwner=new ClassValue<>(){
        @Override protected String computeValue(Class<?> type){
            for(Class<?> c=type;c!=null;c=c.getSuperclass()){
                try{c.getDeclaredMethod("a_",rxJ.class);return c.getName()+".a_";}
                catch(NoSuchMethodException ignored){}
                catch(RuntimeException|LinkageError e){return "unknown";}
            }
            return "unknown";
        }
    };
    private static void resetIfNeeded(){
        int e=GlassState.widgetInspectorEpoch();
        if(epoch!=e){observed.clear();lastSignature="";lastHit=null;lastPoll=0;pointerSeen=false;badRootSeen=false;badBoundsSeen=false;epoch=e;}
    }
    private static String color(Ieo c){return c==null?"not observed":c.YEn()+","+c.d3J()+","+c.mQv()+" alpha="+c.FHv();}
    static synchronized void observe(duh w,eeC theme,Ieo c,String route){
        try{
            if(GlassState.opacityScan()&&w!=null)OpacityScanner.observe(w,theme,c,route);
            if(!GlassState.widgetInspector() || w==null)return;
            resetIfNeeded();
            if(observed.size()>=4096 && !observed.containsKey(w))return;
            observed.put(w,new Observation(theme==null?"not identified":String.valueOf(theme.IFc()),color(c),route,"none observed for latest lookup",System.nanoTime()));
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("widget-inspector-observe-error","Widget inspector observation failed: "+e);}
    }
    static synchronized void applied(duh w,String route,Ieo c){
        try{
            if(GlassState.opacityScan()&&w!=null)OpacityScanner.applied(w,route,c);
            if(!GlassState.widgetInspector() || w==null)return;
            resetIfNeeded();
            Observation old=observed.get(w);
            if(old==null && observed.size()>=4096)return;
            observed.put(w,new Observation(old==null?"not identified":old.theme(),old==null?"not observed":old.rgb(),old==null?"custom painter":old.route(),route+" rgba="+color(c),System.nanoTime()));
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("widget-inspector-applied-error","Widget inspector fill observation failed: "+e);}
    }
    // Keep Bitwig's top hit separately. Diagnostic search can look behind overlays;
    // it never changes the event target or widget tree.
    private static boolean panelHit(duh w){
        String region=GlassProbe.inspectRegion(w);
        return !region.equals("Unclassified") && !region.startsWith("Window /");
    }
    private static final class Search {
        int remaining=12000;
        boolean limited;
        List<duh> found, chrome;
        void visit(duh w,double x,double y,List<duh> path){
            if(found!=null)return;
            if(remaining--<=0 || path.size()>=64){limited=true;return;}
            if(w==null || path.contains(w))return;
            if(!w.zNG() || !w.ncc(x,y) || !w.g_(x,y))return;
            path.add(w);
            // Same reverse child order as duh.a_(DDI), but inspect siblings too.
            for(int i=w.dez()-1;i>=0 && found==null;i--){
                if(remaining<=0){limited=true;break;}
                duh child=w.n_(i);
                if(child!=null)visit(child,x-child.TZp(),y-child.U2F(),path);
            }
            if(found==null && panelHit(w))found=new ArrayList<>(path);
            else if(chrome==null && !GlassProbe.inspectChromeRegion(w).isEmpty())chrome=new ArrayList<>(path);
            path.remove(path.size()-1);
        }
    }
    static synchronized void inspect(dtF root,double x,double y){
        try{
            if(!GlassState.widgetInspector())return;
            resetIfNeeded();
            if(!pointerSeen){pointerSeen=true;GlassState.log("Widget inspector pointer dispatch reached: root="+(root==null?"null":root.getClass().getName())+" point="+Math.round(x)+","+Math.round(y));}
            if(!(root instanceof aCe)){
                if(!badRootSeen){badRootSeen=true;GlassState.log("Widget inspector skipped non-main root: "+(root==null?"null":root.getClass().getName()));}return;
            }
            long now=System.nanoTime();
            if(lastPoll!=0 && now-lastPoll<INTERVAL)return;
            lastPoll=now;
            if(!Double.isFinite(x)||!Double.isFinite(y)||!root.ncc(x,y)||!root.g_(x,y)){
                if(!badBoundsSeen){badBoundsSeen=true;GlassState.log("Widget inspector root hit rejected: point="+x+","+y+" size="+root.SLz()+"x"+root.skO());}return;
            }
            // Follow Bitwig's own immediate-child geometry hit test, which returns
            // one child at a time; include every ancestor, not just the input target.
            List<duh> path=new ArrayList<>();
            duh w=root;double lx=x,ly=y;
            for(int i=0;i<64 && w!=null;i++){
                path.add(w);
                if(!w.ncc(lx,ly)||!w.g_(lx,ly))break;
                duh child=w.cSc(lx,ly);
                if(child==null||child==w||path.contains(child))break;
                lx-=child.TZp();ly-=child.U2F();w=child;
            }
            duh nativeLeaf=path.get(path.size()-1);
            Search search=null;
            if(!panelHit(nativeLeaf)){
                search=new Search();
                search.visit(root,x,y,new ArrayList<>());
                if(search.found!=null)path=search.found;
                else if(!GlassProbe.inspectChromeRegion(nativeLeaf).isEmpty()){} // keep native chrome hit
                else if(search.chrome!=null)path=search.chrome;
            }
            duh leaf=path.get(path.size()-1);
            boolean recognizedPanel=panelHit(leaf);
            String chrome=recognizedPanel?"":GlassProbe.inspectChromeRegion(leaf);
            String region=chrome.isEmpty()?GlassProbe.inspectRegion(leaf):chrome;
            StringBuilder details=new StringBuilder();
            details.append("Top geometry hit: ").append(nativeLeaf.getClass().getName()).append('\n');
            details.append("Selection route: ").append(leaf==nativeLeaf?"original top hit":recognizedPanel?"overlapping panel geometry candidate (not actual input target)":"overlapping chrome geometry candidate (not actual input target)").append('\n');
            if(search!=null)details.append("Alternative search: checked ").append(12000-Math.max(0,search.remaining)).append(" nodes; limit reached=").append(search.limited).append('\n');
            details.append("Panel: ").append(region).append('\n');
            if(!recognizedPanel && chrome.isEmpty()){
                String band=y<128?"top edge":y>=root.skO()-96?"bottom edge":"interior";
                details.append("Unclassified location: ").append(band).append(" (coordinate hint only)\n");
            }
            details.append("Last-panel report: ").append(recognizedPanel?"updated by this capture":"preserved from last recognized panel").append('\n');
            details.append("Selected geometry hit: ").append(leaf.getClass().getName()).append('\n');
            details.append("Hierarchy (leaf to root):\n");
            for(int i=path.size()-1;i>=0;i--){
                duh q=path.get(i);Q1 offset=q.LTf();
                details.append("\n[").append(path.size()-1-i).append("] ").append(q.getClass().getName())
                    .append(" @").append(offset.jaQ()).append(',').append(offset.FHv())
                    .append(" size=").append(q.SLz()).append('x').append(q.skO()).append('\n');
                details.append("  background method owner: ").append(painterOwner.get(q.getClass())).append('\n');
                // Declared theme isn't proof that a custom painter uses it.
                try{
                    eeC declared=q.SCN();if(declared==null)declared=q.HIc();
                    Ieo declaredColor=declared==null?null:declared.v33(q);
                    details.append("  declared theme: ").append(declared==null?"none":declared.IFc()).append("; RGB: ").append(color(declaredColor)).append('\n');
                    details.append("  standard glass rule: ").append(GlassProbe.inspectRule(q,declared,declaredColor)).append('\n');
                }catch(RuntimeException|AssertionError|LinkageError ignored){details.append("  declared theme: unavailable\n");}
                Observation o=observed.get(q);
                if(o==null)details.append("  observed paint: not captured since enabling inspector\n");
                else details.append("  observed theme: ").append(o.theme()).append("; RGB: ").append(o.rgb()).append('\n')
                    .append("  observed route: ").append(o.route()).append('\n')
                    .append("  observed fill: ").append(o.applied()).append('\n');
            }
            // Prefer the nearest ancestor with a SOURCE observation; otherwise use the nearest lookup.
            String compactTheme="Theme: not observed", compactPaint="Paint: not observed";
            duh paintWidget=null;Observation paintObservation=null;
            for(int i=path.size()-1;i>=0;i--){
                duh q=path.get(i);Observation o=observed.get(q);
                if(o==null)continue;
                if(paintObservation==null || o.applied().contains("SOURCE")){paintWidget=q;paintObservation=o;}
                if(o.applied().contains("SOURCE"))break;
            }
            if(paintObservation!=null){
                String name=paintWidget.getClass().getSimpleName();
                compactTheme="Theme: "+paintObservation.theme()+" ("+name+")";
                String applied=paintObservation.applied();
                if(applied.contains("SOURCE")){
                    compactPaint="SOURCE: "+name;
                    int a=applied.lastIndexOf("alpha=");
                    if(a>=0)try{compactPaint+=" "+String.format(java.util.Locale.ROOT,"%.1f%%",100*Float.parseFloat(applied.substring(a+6)));}catch(NumberFormatException ignored){}
                }else compactPaint="Paint: "+(applied.startsWith("none")?"lookup only":applied);
            }
            MaterialPreview.hover((aCe)root,path,epoch);
            details.append("Material candidate: ").append(MaterialPreview.hoverStatus()).append('\n');
            details.append("Material preview: ").append(MaterialPreview.status()).append('\n');
            InspectorOverlay.update((aCe)root,epoch,path,recognizedPanel||!chrome.isEmpty(),region,leaf.getClass().getSimpleName(),compactPaint,compactTheme);
            String signature=System.identityHashCode(root)+":"+System.identityHashCode(leaf)+":"+details;
            String report="Liqwig Glass Beta 2.0.2 | Widget Inspector\nTime: "+Instant.now()+"\nEpoch: "+epoch+"\nCapture mode: live (Bitwig action or preference)"+"\nPointer (window-local): "+Math.round(x)+","+Math.round(y)+"\n\n"+details+
                "\nNotes: geometry hit, not a pixel-compositing trace. Paint observations are last seen in this session and may be stale until repaint. SOURCE means a fill was submitted, not verified onscreen. Custom drawing outside instrumented calls is not captured.\n";
            StringBuilder hitKey=new StringBuilder(region);
            for(int i=path.size()-1;i>=0;i--)hitKey.append(" <- ").append(path.get(i).getClass().getName());
            lastHit=new HitSnapshot(epoch,hitKey.toString(),report);
            if(signature.equals(lastSignature))return;
            lastSignature=signature;
            GlassState.widgetInspectorCapture(report,epoch,recognizedPanel);
            GlassState.log("Widget inspector hit: panel="+region+" widget="+leaf.getClass().getName()+" top="+nativeLeaf.getClass().getName()+" point="+Math.round(x)+","+Math.round(y)+" size="+leaf.SLz()+"x"+leaf.skO()+" painter="+painterOwner.get(leaf.getClass()));
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("widget-inspector-hit-error","Widget inspector hit failed: "+e);}
    }
}
