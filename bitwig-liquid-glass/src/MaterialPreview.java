import dev.dreirox.glass.GlassState;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.WeakHashMap;

/** Session-only preview of a verified standard fill, including untouched stock backgrounds. */
final class MaterialPreview {
    private MaterialPreview() {}
    static final int STOCK_ROLE=100, DEVICE_FACE_ROLE=101, DEVICE_FACE_PERMANENT_ROLE=102;
    record Sample(int panel,int role,int rgb,float alpha,String theme) {
        Sample(int panel,int role,int rgb,float alpha){this(panel,role,rgb,alpha,"");}
        boolean stock(){return role==STOCK_ROLE||role==DEVICE_FACE_ROLE;}
        boolean matches(int p,int r,int color){return panel==p&&role==r&&rgb==color;}
    }
    private record Target(WeakReference<duh> widget,WeakReference<aCe> root,InspectorOverlay.Box bounds,Sample sample,int epoch,String name) {}
    private record Preview(Target target,float alpha) {}
    private static final WeakHashMap<duh,Sample> samples=new WeakHashMap<>();
    private static int sampleEpoch=-1;
    private static volatile Target candidate;
    private static volatile Preview preview;
    private static volatile Preview lastSubmitted;
    private static String lastAction="";
    private static long lastActionTime;
    private static volatile String blockedStatus="";
    static boolean allowed(int mode,int debug,int panel,int role){return mode==9&&debug==0&&panel>=1&&panel<=7&&!(panel==4&&role==-3)&&!(panel==7&&role==1);}
    static boolean pinEligible(Sample sample){return sample!=null&&sample.stock();}
    static float step(float a,int direction){return Math.max(0f,Math.min(1f,(Math.round(a*100f)+10*direction)/100f));}
    private static int rgb(Ieo c){return (c.YEn()<<16)|(c.d3J()<<8)|c.mQv();}
    static boolean active(){return GlassState.widgetInspector()&&GlassState.get()==9&&GlassState.debugPanel()==0;}
    static boolean stockEligible(int mode,int debug,int panel,String theme,int red,int green,int blue,float alpha){
        int max=Math.max(red,Math.max(green,blue)),min=Math.min(red,Math.min(green,blue));
        return mode==9&&debug==0&&theme!=null&&((panel>=1&&panel<=6&&theme.matches("Grey [0-5]"))||((panel==2||panel==3||panel==4||panel==5||panel==7)&&theme.equals("Display Background")))&&alpha>=.999f&&alpha<=1f&&min>=0&&max<=110&&(max-min<=12||GlassProbe.coolBacking(red,green,blue));
    }
    private static void remember(duh w,Sample sample){
        synchronized(samples){
            int epoch=GlassState.widgetInspectorEpoch();
            if(sampleEpoch!=epoch){samples.clear();sampleEpoch=epoch;}
            if(samples.size()<4096||samples.containsKey(w))samples.put(w,sample);
        }
    }
    static void observedStock(duh w,int panel,String theme,Ieo original){
        if(!active()||w==null||original==null||!stockEligible(GlassState.get(),GlassState.debugPanel(),panel,theme,original.YEn(),original.d3J(),original.mQv(),original.FHv())||!GlassProbe.stockPreviewPath(w,panel,theme))return;
        remember(w,new Sample(panel,STOCK_ROLE,rgb(original),original.FHv(),theme));
    }
    private static boolean matchesStock(Preview p,duh w,int panel,String theme,Ieo original){
        return p!=null&&w!=null&&original!=null&&active()&&p.target.epoch==GlassState.widgetInspectorEpoch()&&p.target.widget.get()==w&&p.target.sample.stock()&&p.target.sample.theme.equals(theme)&&p.target.sample.matches(panel,STOCK_ROLE,rgb(original))&&stockEligible(GlassState.get(),GlassState.debugPanel(),panel,theme,original.YEn(),original.d3J(),original.mQv(),original.FHv())&&GlassProbe.stockPreviewPath(w,panel,theme);
    }
    static void stockSubmitted(duh w,int panel,String theme,Ieo original){
        Preview p=preview;
        if(p==lastSubmitted||!matchesStock(p,w,panel,theme,original)||p.alpha<1f)return;
        lastSubmitted=p;export(p,"stock rectangle submitted at original opacity");
    }
    static Ieo stockOverride(duh w,int panel,String theme,Ieo original){
        Preview p=preview;
        if(!matchesStock(p,w,panel,theme,original)||p.alpha>=1f)return null;
        return new Ieo(original.jaQ(),original.EwU(),original.qKA(),p.alpha);
    }
    static boolean customDeviceEligible(String theme,Ieo original){
        return original!=null&&theme!=null&&(theme.matches("Grey [0-5]")||theme.equals("Display Background"))&&stockEligible(GlassState.get(),GlassState.debugPanel(),3,theme,original.YEn(),original.d3J(),original.mQv(),original.FHv());
    }
    static void observedCustomDevice(duh w,String theme,Ieo original){
        if(active()&&w!=null&&customDeviceEligible(theme,original))remember(w,new Sample(3,DEVICE_FACE_ROLE,rgb(original),original.FHv(),theme));
    }
    private static boolean matchesCustom(Preview p,duh w,String theme,Ieo original){
        return p!=null&&active()&&p.target.epoch==GlassState.widgetInspectorEpoch()&&p.target.widget.get()==w&&p.target.sample.theme.equals(theme)&&customDeviceEligible(theme,original)&&p.target.sample.matches(3,DEVICE_FACE_ROLE,rgb(original));
    }
    static Float customDeviceRequestedAlpha(duh w,String theme,Ieo original){
        Preview p=preview;
        return matchesCustom(p,w,theme,original)?p.alpha:null;
    }
    static void customDeviceSubmitted(duh w,String theme,Ieo original){
        Preview p=preview;
        if(p!=lastSubmitted&&matchesCustom(p,w,theme,original)&&p.alpha>=1f){lastSubmitted=p;export(p,"stock custom face submitted at original opacity");}
    }
    static void observed(duh w,int panel,int role,Ieo original,Ieo baseline){
        if(!active()||w==null||original==null||!allowed(GlassState.get(),GlassState.debugPanel(),panel,role))return;
        remember(w,new Sample(panel,role,rgb(original),baseline.FHv()));
    }
    static void hover(aCe root,List<duh> path,int epoch){
        candidate=null;blockedStatus="";if(!active()||epoch!=GlassState.widgetInspectorEpoch())return;
        synchronized(samples){
            if(sampleEpoch!=epoch)return;
            for(int i=path.size()-1;i>=0;i--){
                duh w=path.get(i);Sample s=samples.get(w);if(!pinEligible(s))continue;
                InspectorOverlay.Box b=InspectorOverlay.bounds(root,path.subList(0,i+1));if(b==null)continue;
                Target t=new Target(new WeakReference<>(w),new WeakReference<>(root),b,s,epoch,w.getClass().getSimpleName());
                // Discovery mode: never silently pin an already-glass ancestor.
                candidate=t;return;
            }
        }
    }
    // The existing authorized glass route only changes the alpha of a matching,
    // already selected standard paint, after all existing geometry/state checks.
    static Ieo apply(duh widget,int panel,int role,Ieo original,Ieo baseline){
        Preview p=preview;
        if(p==null||!active()||p.target.epoch!=GlassState.widgetInspectorEpoch()||p.target.widget.get()!=widget||original==null||!allowed(GlassState.get(),GlassState.debugPanel(),panel,role)||!p.target.sample.matches(panel,role,rgb(original)))return baseline;
        return new Ieo(baseline.jaQ(),baseline.EwU(),baseline.qKA(),p.alpha);
    }
    // Bitwig stores color alpha in 8-bit channels; compare to the same
    // quantized representation as the paint color, not the requested float.
    static boolean matchesSubmittedAlpha(float requested,float actual){
        if(!Float.isFinite(requested)||!Float.isFinite(actual)||requested<0f||requested>1f||actual<0f||actual>1f)return false;
        return Math.abs(new Ieo(0f,0f,0f,requested).FHv()-actual)<0.000001f;
    }
    static void submitted(duh widget,int panel,int role,Ieo original,Ieo applied){
        Preview p=preview;if(p==null||p==lastSubmitted||!active()||p.target.epoch!=GlassState.widgetInspectorEpoch()||p.target.widget.get()!=widget||original==null||!allowed(GlassState.get(),GlassState.debugPanel(),panel,role)||!p.target.sample.matches(panel,role,rgb(original))||applied==null||!matchesSubmittedAlpha(p.alpha,applied.FHv()))return;
        lastSubmitted=p;GlassState.log("Material preview PATH SOURCE: widget="+p.target.name+" panel="+panel+" alpha="+applied.FHv()+" route="+(p.target.sample.stock()?"experimental stock":"existing glass"));
        export(p,"SOURCE submitted (not pixel verified); actual alpha="+applied.FHv(),p.target.sample.stock()&&p.alpha<1f);
    }
    private static void export(Preview p,String result){export(p,result,false);}
    private static void export(Preview p,String result,boolean discovery){export(p,result,discovery,false);}
    private static void export(Preview p,String result,boolean discovery,boolean attempt){
        if(p==null)return;Target t=p.target;Sample s=t.sample;duh w=t.widget.get();
        StringBuilder chain=new StringBuilder();
        for(int i=0;w!=null&&i<64;i++,w=w.xxo()){
            if(i>0)chain.append(" <- ");chain.append(w.getClass().getName());
        }
        String report="Liqwig Glass Beta 2.0.1 | Material experiment\nTime: "+java.time.Instant.now()+"\nEpoch: "+t.epoch+"\nPanel: "+s.panel+"\nRoute: "+(s.role==DEVICE_FACE_ROLE?"previously stock custom device face":s.stock()?"previously stock standard background":"existing glass")+"\nTheme: "+s.theme+"\nOriginal RGB: "+((s.rgb>>16)&255)+","+((s.rgb>>8)&255)+","+(s.rgb&255)+"\nBaseline alpha: "+s.alpha+"\nRequested alpha: "+p.alpha+"\nResult: "+result+"\nVisible bounds at pin: "+t.bounds+"\nHierarchy: "+chain+"\nSession-only experiment; no permanent rule saved.\n";
        GlassState.materialPreviewReport(report);
        if(attempt)GlassState.materialAttemptReport(s.panel+":"+s.role+":"+s.theme+":"+s.rgb+":"+p.alpha+":"+chain,report);
        if(discovery)GlassState.materialDiscoveryReport(s.panel+":"+s.theme+":"+s.rgb+":"+p.alpha+":"+chain,report);
    }
    private static void dirty(Target t){
        if(t==null)return;aCe root=t.root.get();if(root==null)return;
        try{
            // Recompute current bounds in case the layout changed after pinning.
            duh w=t.widget.get();java.util.ArrayList<duh> path=new java.util.ArrayList<>();
            for(duh q=w;q!=null&&path.size()<64;q=q.xxo()){path.add(q);if(q==root)break;}
            InspectorOverlay.Box now=path.contains(root)?InspectorOverlay.bounds(root,path):null;
            InspectorOverlay.Box old=t.bounds.intersect(new InspectorOverlay.Box(0,0,root.SLz(),root.skO()));
            if(old!=null)root.TUp(old.x(),old.y(),old.w(),old.h());
            if(now!=null&&!now.equals(old))root.TUp(now.x(),now.y(),now.w(),now.h());
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("material-dirty","Material preview repaint failed: "+e);}
    }
    static void clear(){Preview old=preview;preview=null;lastSubmitted=null;candidate=null;blockedStatus="";if(old!=null)dirty(old.target);synchronized(samples){samples.clear();sampleEpoch=-1;}}
    static String hoverStatus(){
        Target t=candidate;
        return t==null?(blockedStatus.isEmpty()?"Target: no observed eligible stock fill":blockedStatus):"Target: "+t.name+" P"+t.sample.panel+" "+t.sample.theme+" (pin)";
    }
    static String status(){
        Preview p=preview;
        if(p==null)return "Pinned: none";
        return "Pinned: "+p.target.name+" P"+p.target.sample.panel+" "+Math.round(p.alpha*100)+"% "+(p==lastSubmitted?(p.alpha>=1f?"STOCK":"SOURCE"):"pending");
    }
    static InspectorOverlay.Box candidateBounds(aCe root,int epoch){
        Target t=candidate;return t!=null&&t.root.get()==root&&t.epoch==epoch?t.bounds:null;
    }
    static void action(String action){
        try{
            if(!active())return;
            long now=System.nanoTime();boolean repeated=action.equals(lastAction)&&now-lastActionTime<350_000_000L;lastAction=action;lastActionTime=now;if(repeated)return;
            Preview old=preview;
            switch(action){
                case "pin" -> {
                    Target t=candidate;
                    if(t==null||!pinEligible(t.sample)||t.epoch!=GlassState.widgetInspectorEpoch()||t.widget.get()==null){
                        boolean recorded=WidgetInspector.recordBlockedPin();
                        blockedStatus=recorded?"Target: blocked (report saved)":"Target: blocked (no fresh hit)";
                        InspectorOverlay.refreshMaterialStatus();
                        GlassState.log("Material preview: no observed eligible stock fill to pin; prior preview unchanged; blocked report="+recorded);return;
                    }
                    if(old!=null&&old.target.epoch==t.epoch&&old.target.widget.get()==t.widget.get()&&old.target.sample.equals(t.sample))return;
                    blockedStatus="";
                    preview=new Preview(t,(float)Math.max(0,Math.min(1,(t.sample.panel==7?GlassState.chromeDisplayOpacity():GlassState.panelOpacity(t.sample.panel))/100.0)));
                }
                case "less","more" -> {if(old==null)return;float next=step(old.alpha,action.equals("more")?1:-1);if(next==old.alpha)return;preview=new Preview(old.target,next);}
                case "reset" -> preview=null;
                default -> {return;}
            }
            Preview p=preview;if(p!=null)export(p,"requested; awaiting matching paint",false,true);if(old!=null)dirty(old.target);if(p!=null&&(old==null||p.target!=old.target))dirty(p.target);
            InspectorOverlay.refreshMaterialStatus();GlassState.log("Material preview action="+action+" "+status());
        }catch(RuntimeException|AssertionError|LinkageError e){GlassState.once("material-action-error","Material preview action failed: "+e);}
    }
}
