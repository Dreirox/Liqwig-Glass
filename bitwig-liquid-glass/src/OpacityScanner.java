import com.bitwig.graphics.rxJ;
import com.bitwig.graphics.KGE;
import com.bitwig.base.geom.Q1;
import dev.dreirox.glass.GlassState;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.time.Instant;

/** Session-scoped measurements. Widget references remain on the UI side.
 * Sampling is triggered by normal window paints. Only immutable data goes to disk. */
final class OpacityScanner {
    private OpacityScanner(){}
    static final int MAX_NODES=18000,MAX_GROUPS=6000,MAX_SEEN=20000;
    record Paint(String theme,String rgb,float original,boolean neutral,String route,String applied,float alpha){}
    record Key(String status,String region,String type,String owner,Paint paint,String path){}
    record Row(Key key,long area,InspectorOverlay.Box box,int copies,int samples){}
    record Mark(String state,InspectorOverlay.Box box){}
    record Frame(long when,List<Mark> marks){}
    record Report(int epoch,int frames,int skipped,String reason,String details,List<Row> rows){}
    private static final WeakHashMap<duh,Paint> seen=new WeakHashMap<>();
    private static final WeakHashMap<aCe,Frame> windows=new WeakHashMap<>();
    private static final Map<Key,Row> history=new HashMap<>();
    private static final Set<String> gaps=new LinkedHashSet<>();
    // Direct native render observations are collected independently of the
    // widget tree traversal/group cap; no final pixel alpha claim.
    private static final Set<String> focused=new LinkedHashSet<>();
    private static final int[] levels=new int[5];
    private static int epoch=-1,frames,skipped;
    private static long checkpoint;
    static final Paint UNKNOWN=new Paint("-","-",Float.NaN,false,"unobserved","-",Float.NaN);
    private static final ThreadPoolExecutor writer=new ThreadPoolExecutor(1,1,5,TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(1),r->{Thread t=new Thread(r,"Liqwig Glass scan export");t.setDaemon(true);return t;},
        new ThreadPoolExecutor.DiscardOldestPolicy());
    static {writer.allowCoreThreadTimeOut(true);}
    private static void clear(){
        seen.clear();windows.clear();history.clear();gaps.clear();focused.clear();Arrays.fill(levels,0);
        frames=skipped=0;checkpoint=0;
    }
    private static boolean active(){
        if(!GlassState.opacityScan())return false;
        int n=GlassState.scanEpoch();
        if(n!=epoch){clear();epoch=n;}
        return true;
    }
    static synchronized void changed(){
        if(!active()){
            if(frames>0)save("stopped");
            clear();
        }else windows.clear();
    }
    private static Paint raw(String theme,Ieo c,String route){
        if(c==null)return new Paint(theme,"-",Float.NaN,false,route,"-",Float.NaN);
        int r=c.YEn(),g=c.d3J(),b=c.mQv(),max=Math.max(r,Math.max(g,b));
        return new Paint(theme,r+","+g+","+b,c.FHv(),max<=112&&max-Math.min(r,Math.min(g,b))<=9,route,"-",Float.NaN);
    }
    private static void remember(duh w,Paint p){
        if(seen.size()<MAX_SEEN||seen.containsKey(w))seen.put(w,p);else skipped++;
    }
    static synchronized void observe(duh w,eeC t,Ieo c,String route){
        if(active())remember(w,raw(t==null?"-":String.valueOf(t.IFc()),c,route));
    }
    static synchronized void applied(duh w,String route,Ieo c){
        if(!active()||c==null)return;
        Paint p=seen.getOrDefault(w,UNKNOWN);
        remember(w,new Paint(p.theme,p.rgb,p.original,p.neutral,p.route,route,c.FHv()));
    }
    static synchronized void midi(duh w,double level,Ieo stock){
        if(!active())return;
        int state=level<=1.0/255?0:level<.1?1:2;
        levels[state]++;
        remember(w,raw("MIDI",stock,switch(state){case 0->"idle";case 1->"fade";default->"active";}));
    }
    static synchronized void midiApplied(double level){if(active())levels[level<=1.0/255?3:4]++;}
    static synchronized void viewport(boolean valid,boolean selected,long bottom,long height,long top){
        if(active()&&gaps.size()<36)gaps.add("valid="+valid+" selected="+selected+" contentBottom="+bottom+" height="+height+" gapStart="+top);
    }
    static synchronized void focus(duh w,String route){
        if(!active()||w==null||focused.size()>=256)return;
        try{
            StringBuilder p=new StringBuilder();
            for(duh q=w;q!=null&&p.length()<460;q=q.xxo()){
                if(p.length()>0)p.append(" <- ");
                p.append(q.getClass().getName());
            }
            Q1 pos=w.LTf();
            duh root=w;for(int i=0;i<64&&root.xxo()!=null;i++)root=root.xxo();
            Q1 origin=root.LTf();
            focused.add(route+" "+w.SLz()+"x"+w.skO()+" at "+(pos.jaQ()-origin.jaQ())+","+(pos.FHv()-origin.FHv())+" "+p);
        }catch(RuntimeException|AssertionError|LinkageError ignored){}
    }
    static String classify(Paint p,boolean custom,boolean control){
        if(Float.isFinite(p.alpha)&&p.alpha<.995f)return "TRANSLUCENT";
        if(control||Float.isFinite(p.original)&&!p.neutral)return "PROTECTED";
        if(p.neutral&&p.alpha>=.995f)return "OPAQUE_SUBMISSION";
        if(p.neutral&&p.original>=.995f)return "OPAQUE_CANDIDATE";
        if(Float.isFinite(p.original)&&p.original<.995f)return "TRANSLUCENT_LOOKUP";
        return custom?"CUSTOM":"UNKNOWN";
    }
    static Row merge(Row prev,Row next,boolean sameFrame){
        if(prev==null)return next;
        return new Row(next.key,Math.max(prev.area,next.area),next.area>=prev.area?next.box:prev.box,
            sameFrame?prev.copies+next.copies:Math.max(prev.copies,next.copies),sameFrame?1:prev.samples+next.samples);
    }
    private static final class Walk {
        final Q1 origin;
        final Map<Key,Row> rows=new HashMap<>();
        int count;
        Walk(Q1 p){origin=p;}
        void visit(duh w,InspectorOverlay.Box parent,int depth,String chain){
            if(w==null)return;
            if(++count>MAX_NODES||depth>64){skipped++;return;}
            try{
                if(!w.zNG())return;
                Q1 p=w.LTf();
                long x=p.jaQ()-origin.jaQ(),y=p.FHv()-origin.FHv(),width=w.SLz(),height=w.skO(),limit=1L<<48;
                if(width<=0||height<=0||width>limit||height>limit||x< -limit||x>limit||y< -limit||y>limit)return;
                InspectorOverlay.Box b=parent.intersect(new InspectorOverlay.Box(x,y,width,height));
                if(b==null)return;
                String type=w.getClass().getName();
                String path=type+" <- "+chain;
                if(path.length()>1400)path=path.substring(0,1397)+"...";
                Paint paint=seen.getOrDefault(w,UNKNOWN);
                long area=b.w()*b.h();
                int n=w.dez();
                if(paint!=UNKNOWN||area>=256||w instanceof dyz||w instanceof dHv||w instanceof aNT){
                    String owner=WidgetInspector.painterOwner.get(w.getClass());
                    boolean custom=!(owner.equals("duh.a_")||owner.equals("unknown"))||w instanceof aNT||w instanceof dyz;
                    boolean control=w instanceof aEz||w instanceof dHv&&paint.route.equals("active")||
                        w instanceof dyz&&!paint.neutral||path.contains("com.bitwig.flt.widget.core.device.hPR");
                    String region=GlassProbe.inspectRegion(w);
                    if(region.startsWith("Window")&&paint!=UNKNOWN){
                        String chrome=GlassProbe.inspectChromeRegion(w);
                        if(!chrome.isEmpty())region=chrome;
                    }
                    Key k=new Key(classify(paint,custom,control),region,type,owner,paint,path);
                    Row sample=new Row(k,area,b,1,1);
                    if(rows.size()<MAX_GROUPS||rows.containsKey(k))rows.merge(k,sample,(a,c)->merge(a,c,true));
                    else skipped++;
                }
                for(int i=0;i<n;i++){
                    if(count>=MAX_NODES){skipped++;break;}
                    visit(w.n_(i),b,depth+1,path);
                }
            }catch(RuntimeException|LinkageError|AssertionError ex){skipped++;}
        }
    }
    static int rank(String s){
        return switch(s){case "OPAQUE_SUBMISSION","OPAQUE_CANDIDATE"->0;case "CUSTOM"->1;case "UNKNOWN"->2;
            case "TRANSLUCENT"->3;case "TRANSLUCENT_LOOKUP"->4;default->5;};
    }
    private static final Comparator<Row> ORDER=Comparator.<Row>comparingInt(r->rank(r.key.status))
        .thenComparing(Comparator.comparingLong(Row::area).reversed()).thenComparing(r->r.key.path);
    private static List<Mark> outlines(Collection<Row> rows){
        List<Row> sorted=new ArrayList<>(rows);
        sorted.sort(ORDER);
        int[] used=new int[6];
        Set<InspectorOverlay.Box> drawn=new HashSet<>();
        List<Mark> marks=new ArrayList<>();
        for(Row row:sorted){
            int i=rank(row.key.status);
            if(used[i]>=(i==0?10:3)||row.box.w()<5||row.box.h()<5||!drawn.add(row.box))continue;
            used[i]++;
            marks.add(new Mark(row.key.status,row.box));
        }
        return List.copyOf(marks);
    }
    static synchronized void paint(aCe root,rxJ g){
        try{
            if(!active()||root.SLz()<16||root.skO()<16||root.SLz()>32768||root.skO()>32768)return;
            long now=System.nanoTime();
            Frame old=windows.get(root),frame=old;
            if(old==null||now-old.when>=1000000000L){
                Walk walk=new Walk(root.LTf());
                InspectorOverlay.Box viewport=new InspectorOverlay.Box(0,0,root.SLz(),root.skO());
                for(int i=0;i<root.dez()&&walk.count<MAX_NODES;i++)walk.visit(root.n_(i),viewport,1,root.getClass().getName());
                if(!GlassState.opacityScan())return;
                for(Row r:walk.rows.values()){
                    if(history.size()<MAX_GROUPS||history.containsKey(r.key))history.merge(r.key,r,(a,b)->merge(a,b,false));
                    else skipped++;
                }
                frames++;
                frame=new Frame(now,GlassState.scanOverlay()?outlines(walk.rows.values()):List.of());
                windows.put(root,frame);
                if(checkpoint==0||now-checkpoint>10000000000L){checkpoint=now;save("checkpoint");}
                if(old!=null&&!old.marks.equals(frame.marks))root.TUp(0L,0L,root.SLz(),root.skO());
            }
            draw(g,frame,root.SLz());
        }catch(RuntimeException|LinkageError|AssertionError ex){GlassState.once("scan-error","Opacity scan error "+ex);}
    }
    private static final Ieo[] colors={new Ieo(1f,.27f,.25f,1f),new Ieo(1f,.84f,.22f,1f),
        new Ieo(.8f,.42f,1f,1f),new Ieo(.26f,1f,.49f,1f),new Ieo(.45f,.85f,.62f,1f),new Ieo(.29f,.65f,1f,1f)};
    private static final Ieo bg=new Ieo(.07f,.1f,.13f,1f);
    private static void draw(rxJ g,Frame frame,long width){
        g.AxB();
        try{
            g.v33(KGE.valueOf("OVER"));
            for(Mark m:frame.marks){
                InspectorOverlay.Box b=m.box;
                Ieo c=colors[rank(m.state)];
                double x=b.x(),y=b.y(),w=b.w(),h=b.h();
                g.v33(x,y,w,1,c);g.v33(x,y+h-1,w,1,c);g.v33(x,y,1,h,c);g.v33(x+w-1,y,1,h,c);
            }
            if(width>=220){
                double x=width-208;
                g.v33(x,53,196,20,bg);
                InspectorOverlay.draw(g,x+6,58,"OPACITY SCAN ACTIVE",colors[1],24);
            }
        }finally{g.LHs();}
    }
    private static void save(String reason){
        String details="mode="+GlassState.get()+" inspector="+GlassState.inspectorEnabled()+" deviceInspector="+GlassState.deviceInspector()+
            " devices="+GlassState.deviceEnabled()+" deviceLists="+GlassState.deviceLists()+" deviceDisplays="+GlassState.deviceDisplays()+" controlPolish="+GlassState.controlPolish()+" samplerGlass="+GlassState.samplerGlass()+" eqBands="+GlassState.eqBands()+" deviceEdges="+GlassState.deviceEdges()+" panel_percent="+
            java.util.stream.IntStream.rangeClosed(1,7).mapToObj(i->i+"="+GlassState.panelOpacity(i)).toList()+
            "\n# MIDI paint counts [idle,fade,active,idle_glass,fade_glass]="+Arrays.toString(levels)+
            "\n# Inspector viewport samples "+gaps+
            "\n# Focused native renderer routes (not final pixel opacity, independent of walk cap) "+focused.size()+
            (focused.isEmpty()?"":"\n# "+String.join("\n# ",focused));
        Report report=new Report(epoch,frames,skipped,reason,details,List.copyOf(history.values()));
        writer.execute(()->{
            try{write(GlassState.scanPath(),report);}
            catch(Exception e){GlassState.log("Scan export failed "+e);}
        });
    }
    static String clean(String field){
        String s=field.replace('\t',' ').replace('\r',' ').replace('\n',' ');
        return !s.isEmpty()&&"=+@-".indexOf(s.charAt(0))>=0&&s.length()>1?"'"+s:s;
    }
    static String alpha(float f){return Float.isFinite(f)?Float.toString(f):"-";}
    static void write(Path path,Report report)throws java.io.IOException{
        List<Row> rows=new ArrayList<>(report.rows);
        rows.sort(ORDER);
        Files.createDirectories(path.getParent());
        Path tmp=Files.createTempFile(path.getParent(),"glass-scan-",".tmp");
        try{
            try(var out=Files.newBufferedWriter(tmp)){
                out.write("# Liqwig Glass Beta 2.0.2 RC 6 "+Instant.now()+" "+report.reason+" session="+report.epoch+" samples="+report.frames+" skipped_or_capped="+report.skipped+"\n");
                out.write("# "+report.details+"\n# Latest observed paint per sampled widget. Lookups and submissions do not establish final screen opacity. Area is largest clipped widget bounds. Counts are per signature.\n");
                out.write("status\tpanel\twidget\tbackground_owner\ttheme\toriginal_rgb\toriginal_alpha\tsubmitted_alpha\tlookup\tsubmission\tmax_area\tx\ty\tw\th\tmax_instances\tsamples\thierarchy\n");
                for(Row r:rows){
                    Key k=r.key;Paint p=k.paint;InspectorOverlay.Box b=r.box;
                    out.write(String.join("\t",k.status,k.region,k.type,k.owner,clean(p.theme),p.rgb,alpha(p.original),alpha(p.alpha),
                        clean(p.route),clean(p.applied),""+r.area,""+b.x(),""+b.y(),""+b.w(),""+b.h(),""+r.copies,""+r.samples,k.path)+"\n");
                }
            }
            try{Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(tmp);}
    }
}
