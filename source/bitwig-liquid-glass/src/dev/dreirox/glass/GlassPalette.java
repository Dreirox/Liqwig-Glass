package dev.dreirox.glass;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Original bundled theme; color integers in RRGGBBAA order. No Bitwig dependencies. */
public record GlassPalette(Map<String,Integer> roles, boolean flat) {
    public static final List<String> ACCENTS=List.of("Accent (default)","Accent (hitech)","Implicit On (subtle)","Number field bar background","Knob Value Color","Meter Hitech");
    public static final List<String> NOTIFICATION_BACKINGS=List.of("Notification Background","Popup Notification Background");
    public static final List<String> CONTROL_BACKINGS=List.of("Knob Body","Knob Body Lighter","Knob Body Lightest","Knob Body Darkest","Knob Stroke","Knob Value Background","Knob Value Background (dark)");
    public static final List<String> BROWSER_SELECTIONS=List.of("Dark tree background (selected)","Dark tree background (standby selected)","Dark tree selection frame");
    public static final List<String> PROGRESS_BACKINGS=List.of("Progress bar","Progress background");
    private static final Set<String> ALLOWED=Set.of(
        "Dark tree background (selected)","Dark tree background (standby selected)","Dark tree selection frame","Progress bar","Progress background",
        "Accent (default)","Accent (hitech)","Implicit On (subtle)","Number field bar background","Knob Value Color","Meter Hitech",
        "Knob Body","Knob Body Lighter","Knob Body Lightest","Knob Body Darkest","Knob Stroke","Knob Emboss Highlight","Knob Emboss Shadow","Knob Value Background","Knob Value Background (dark)",
        "Notification Background","Notification Normal","Notification Error","Popup Notification Background");
    public GlassPalette { roles=Map.copyOf(roles); }
    public static GlassPalette load(InputStream in) throws IOException {
        if(in==null)throw new IOException("Bundled theme missing");
        Map<String,Integer> colors=new LinkedHashMap<>();
        boolean flat=false, hasGradient=false;
        try(BufferedReader r=new BufferedReader(new InputStreamReader(in,StandardCharsets.UTF_8))) {
            for(String line;(line=r.readLine())!=null;){
                line=line.strip();
                if(line.isEmpty()||line.startsWith("//"))continue;
                int split=line.indexOf(':');
                if(split<1)throw new IOException("Invalid palette entry");
                String key=line.substring(0,split).strip(),value=line.substring(split+1).strip();
                if(key.equals("Gradient")){
                    if(!value.equals("true")&&!value.equals("false")||hasGradient)throw new IOException("Invalid gradient option");
                    flat=value.equals("false");hasGradient=true;continue;
                }
                if(!ALLOWED.contains(key)||colors.containsKey(key)||!value.matches("#[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?"))throw new IOException("Invalid theme role: "+key);
                String hex=value.substring(1);if(hex.length()==6)hex+="FF";
                colors.put(key,(int)Long.parseLong(hex,16));
            }
        }
        if(!hasGradient||!colors.keySet().equals(ALLOWED))throw new IOException("Incomplete theme");
        return new GlassPalette(colors,flat);
    }
    public static boolean externalThemeSelected(Properties properties){
        String key="component.bte-theme-loader.group.themes.selected.0.id";
        return !properties.getProperty(key,"").isBlank();
    }
    static final int STOCK=13;
    /** Bitwig's own values, RGBA. Its accent is more than one color: values are orange, the "hitech" parts and the browser selection blue. */
    private static final Map<String,Integer> STOCK_ACCENTS=Map.of("Accent (default)",0xFF8713FF,"Accent (hitech)",0x3EBAFFFF,"Implicit On (subtle)",0xE47611FF,
        "Number field bar background",0xE57E0EFF,"Knob Value Color",0xFF7D0FFF,"Meter Hitech",0x3EBAFFFF,
        "Dark tree background (selected)",0x387097FF,"Dark tree background (standby selected)",0x2C3B45FF,"Dark tree selection frame",0x629BC2FF);
    private static Map<String,Integer> stock(Map<String,Integer> palette,List<String> names){
        Map<String,Integer> result=new LinkedHashMap<>(palette);for(String role:names)result.put(role,STOCK_ACCENTS.get(role));return Map.copyOf(result);
    }
    public static int accentRgb(int choice,int r,int g,int b) {
        return switch(choice) {
            case 1 -> 0xFFFFFF; case 2 -> 0xF5F5F5;
            case 3 -> (clamp(r)<<16)|(clamp(g)<<8)|clamp(b);
            case 4 -> 0xFFA459; case 5 -> 0xED8DA6; case 6 -> 0xAB9AF2;
            case 7 -> 0x78ABF4; case 8 -> 0x72D8E9; case 9 -> 0x80DFBC;
            case 10 -> 0xA8D47A; case 11 -> 0xE9CB78; case STOCK -> 0xFF8713;
            default -> -1;
        };
    }
    /** A bright accent in the tint's own hue. Greys stay neutral instead of picking up a random color. */
    public static int tintAccentRgb(int r,int g,int b){
        r=clamp(r);g=clamp(g);b=clamp(b);
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));
        if(max==0)return 0xEBEBEB;
        double saturation=(max-min)/(double)max,target=saturation<.08?saturation:Math.max(.38,Math.min(.56,saturation*.85));
        double scale=max==min?0:target/saturation;
        return (vivid(r,max,scale)<<16)|(vivid(g,max,scale)<<8)|vivid(b,max,scale);
    }
    private static int vivid(int c,int max,double scale){return clamp((int)Math.round(235*(1-(max-c)/(double)max*scale)));}
    /** Loud end of the volume meters; -1 keeps Bitwig's own colors. Colorless choices fall back to the other source. */
    public static int meterTopRgb(int mode,int tintAccent,int accent){
        if(mode<=0)return -1;
        if(mode==2&&white(accent))return METER_GREY; // from white to grey
        int first=mode==2?accent:tintAccent,second=mode==2?tintAccent:accent;
        return colorful(first)?first:colorful(second)?second:-1;
    }
    static final int METER_GREY=0x5C5F66;
    private static boolean white(int rgb){return rgb>=0&&!colorful(rgb)&&(rgb&255)>=200;}
    private static boolean colorful(int rgb){
        if(rgb<0)return false;
        int r=(rgb>>>16)&255,g=(rgb>>>8)&255,b=rgb&255;
        return Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>=25;
    }
    /** The selected row of a list on the dashboard: its surface with some of the accent. */
    public static int selectedRowRgb(int surface,int accent){
        int c=0;for(int shift=16;shift>=0;shift-=8){int a=(surface>>>shift)&255,b=(accent>>>shift)&255;c|=(int)Math.round(a+(b-a)*.24)<<shift;}
        return c;
    }
    /** Menu and dashboard surfaces: the tint's hue, dark enough for white text, keeping darker fields darker. */
    public static int shellTintRgb(int rgb,int r,int g,int b){
        r=clamp(r);g=clamp(g);b=clamp(b);
        int sr=(rgb>>>16)&255,sg=(rgb>>>8)&255,sb=rgb&255,max=Math.max(r,Math.max(g,b)),base=Math.max(sr,Math.max(sg,sb));
        if(max==0||base>115)return rgb;
        double scale=Math.max(44,Math.min(112,max))/(double)max*(.60+.40*Math.min(1,base/63d));
        return (mix(sr,r*scale,.8)<<16)|(mix(sg,g*scale,.8)<<8)|mix(sb,b*scale,.8);
    }
    /**
     * The palette's hue at the brightness that makes Frutiger Aero read as colored glass: as bright as white text allows.
     * strength 0 returns the original dark tint, 1 the full color.
     */
    public static int[] vividTint(int[] rgb,double strength){
        int max=Math.max(rgb[0],Math.max(rgb[1],rgb[2])),min=Math.min(rgb[0],Math.min(rgb[1],rgb[2]));
        double s=max==0?0:(max-min)/(double)max,target=s<.08?s:Math.max(.32,Math.min(.72,s*1.05)),k=max==min?0:target/s;
        int[] best=rgb.clone();
        for(int top=max;top<=178;top++){
            int[] c=new int[3];
            for(int i=0;i<3;i++)c[i]=max==0?top:clamp((int)Math.round(top*(1-(max-rgb[i])/(double)max*k)));
            if(luminance(c)>.155)break;
            best=c;
        }
        double t=Math.max(0,Math.min(1,strength));
        for(int i=0;i<3;i++)best[i]=mix(rgb[i],best[i],t);
        return best;
    }
    private static double luminance(int[] c){
        double[] w={.2126,.7152,.0722};double l=0;
        for(int i=0;i<3;i++){double v=c[i]/255d;l+=w[i]*(v<=.03928?v/12.92:Math.pow((v+.055)/1.055,2.4));}
        return l;
    }
    /** Neutral glass under a vivid tint: close to the panel color, dark stock surfaces a little deeper, light ones pale. */
    public static int toneRgb(int rgb,int r,int g,int b){
        int max=Math.max((rgb>>>16)&255,Math.max((rgb>>>8)&255,rgb&255));
        if(max<=115){double k=.70+.18*Math.min(1,max/63d);return (clamp((int)Math.round(r*k))<<16)|(clamp((int)Math.round(g*k))<<8)|clamp((int)Math.round(b*k));}
        double k=max/255d;
        return (mix((rgb>>>16)&255,(r+(255-r)*.55)*k,.6)<<16)|(mix((rgb>>>8)&255,(g+(255-g)*.55)*k,.6)<<8)|mix(rgb&255,(b+(255-b)*.55)*k,.6);
    }
    /** A light display: bright silver, laid thinly over the bar, so the glass shows through and black print stays readable. */
    public static int litDisplayRgb(int r,int g,int b){
        int max=Math.max(1,Math.max(r,Math.max(g,b)));double k=250d/max;
        return (clamp((int)Math.round(r*k))<<16)|(clamp((int)Math.round(g*k))<<8)|clamp((int)Math.round(b*k));
    }
    /** Thin, but nearly white: as bright as a thick grey sheet, with much more of the desktop in it. */
    public static final float LIT_ALPHA=.36f;
    public static final int PRINT=0x0D0E10,PRINT_RED=0x82040A;
    /**
     * What is drawn on a light display, as print: accents black, light greys (switched-off icons) a weaker black, red a dark red.
     * Dark greys such as the dividers stay. Returns 0xAARRGGBB, or -1 for "leave it".
     */
    public static long litPrint(int r,int g,int b,float a){
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));if(a<=0)return -1;
        double strength;int rgb=PRINT;
        if(max-min<=24){if(max<=90)return -1;strength=.25+.45*max/255d;}
        else{strength=a>=.5f?1/a:1;if(r>=150&&g<=60&&b<=60)rgb=PRINT_RED;}
        return ((long)Math.round(255*Math.min(1,a*strength))<<24)|rgb;
    }
    /** Displays: nearly black, with a hint of the tint. */
    public static int displayRgb(int r,int g,int b){
        double k=26d/Math.max(26,Math.max(r,Math.max(g,b)));
        return (clamp((int)Math.round(r*k))<<16)|(clamp((int)Math.round(g*k))<<8)|clamp((int)Math.round(b*k));
    }
    /** Overall look: contrast, brightness and color intensity in percent, 100 = unchanged. Alpha is never touched. */
    public static int[] lookTable(int contrast,int brightness){
        double gamma=Math.pow(2,(100-Math.max(0,Math.min(200,brightness)))/100d*.9),slope=.5+Math.max(0,Math.min(200,contrast))/200d;
        int[] table=new int[256];
        // More contrast darkens dark grays, but never crushes them to pure black: shades keep at least 70 % of their value.
        for(int i=0;i<256;i++){
            double v=Math.pow(i/255d,gamma),out=.4+(v-.4)*slope;
            table[i]=clamp((int)Math.round(255*(slope>1?Math.max(out,v*.7):out)));
        }
        return table;
    }
    public static int look(int argb,int[] table,int intensity){
        int r=table[(argb>>>16)&255],g=table[(argb>>>8)&255],b=table[argb&255];
        if(intensity!=100){
            double k=intensity/100d,l=.2126*r+.7152*g+.0722*b;
            r=mix(l,r,k);g=mix(l,g,k);b=mix(l,b,k);
        }
        return (argb&0xFF000000)|(r<<16)|(g<<8)|b;
    }
    /** Button faces under a vivid tint: clearly colored, never brighter than white text can stand. */
    public static int vividFaceRgb(int rgb,int r,int g,int b){
        int max=Math.max((rgb>>>16)&255,Math.max((rgb>>>8)&255,rgb&255));
        double k=.62+.23*Math.min(1,max/115d),lift=max>115?.92:1;
        return (mix((rgb>>>16)&255,r*lift,k)<<16)|(mix((rgb>>>8)&255,g*lift,k)<<8)|mix(rgb&255,b*lift,k);
    }
    private static int mix(double from,double to,double k){return clamp((int)Math.round(from+(to-from)*k));}
    private static int clamp(int x){return Math.max(0,Math.min(255,x));}
    public Map<String,Integer> resolve(int choice,int r,int g,int b){
        if(choice==STOCK)return stock(roles,ACCENTS);
        int rgb=accentRgb(choice,r,g,b);
        if(rgb<0)return roles;
        Map<String,Integer> result=new LinkedHashMap<>(roles);
        for(String role:ACCENTS){
            int base=roles.get(role), ref=base>>>24;
            // Keep the relative soft/strong hierarchy and the source alpha.
            float scale=Math.min(1f,ref/245f);
            int derived=(Math.round(((rgb>>>16)&255)*scale)<<16)|(Math.round(((rgb>>>8)&255)*scale)<<8)|Math.round((rgb&255)*scale);
            result.put(role,(derived<<8)|(base&255));
        }
        return Map.copyOf(result);
    }
    /** Tint neutral surfaces by the palette's chroma while keeping the base control's
     * brightness hierarchy. Bound the color shift so saturated custom tints cannot
     * make the control face unreadable. Alpha and semantic color roles are untouched. */
    public static int controlTintRgb(int rgb,int r,int g,int b){
        r=clamp(r);g=clamp(g);b=clamp(b);
        int sr=(rgb>>>16)&255,sg=(rgb>>>8)&255,sb=rgb&255;
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));
        if(max==min||Math.max(sr,Math.max(sg,sb))-Math.min(sr,Math.min(sg,sb))>14)return rgb;
        double luma=.2126*r+.7152*g+.0722*b;
        double base=.2126*sr+.7152*sg+.0722*sb;
        double strength=Math.min(48,base*.67)/Math.max(32,max);
        return (clamp((int)Math.round(sr+(r-luma)*strength))<<16)
            |(clamp((int)Math.round(sg+(g-luma)*strength))<<8)
            |clamp((int)Math.round(sb+(b-luma)*strength));
    }
    public Map<String,Integer> resolveControls(Map<String,Integer> palette,int tint,int r,int g,int b){
        if(tint!=2)return palette;
        Map<String,Integer> result=new LinkedHashMap<>(palette);
        for(String role:CONTROL_BACKINGS){
            int rgba=palette.get(role);
            result.put(role,(controlTintRgb(rgba>>>8,r,g,b)<<8)|(rgba&255));
        }
        return Map.copyOf(result);
    }

    // Scope these roles to browser widgets at resolution time. A subdued
    // accent shade maintains white text contrast even with a bright custom RGB.
    public Map<String,Integer> resolveBrowserSelection(Map<String,Integer> palette,int choice,int r,int g,int b){
        if(choice==STOCK)return stock(palette,BROWSER_SELECTIONS);
        int rgb=accentRgb(choice,r,g,b);
        if(rgb<0)return palette;
        int red=(rgb>>>16)&255,green=(rgb>>>8)&255,blue=rgb&255;
        int max=Math.max(red,Math.max(green,blue));
        if(max==0)return palette;
        Map<String,Integer> result=new LinkedHashMap<>(palette);
        for(String role:BROWSER_SELECTIONS){
            int base=palette.get(role),target=base>>>24;
            int rr=(int)Math.round(target*(.18+.82*red/max));
            int gg=(int)Math.round(target*(.18+.82*green/max));
            int bb=(int)Math.round(target*(.18+.82*blue/max));
            result.put(role,(rr<<24)|(gg<<16)|(bb<<8)|(base&255));
        }
        return Map.copyOf(result);
    }
    public Map<String,Integer> resolveProgress(Map<String,Integer> palette,int tint,int r,int g,int b){
        if(tint!=2)return palette;
        Map<String,Integer> result=new LinkedHashMap<>(palette);
        for(String role:PROGRESS_BACKINGS){
            int rgba=palette.get(role);
            result.put(role,(controlTintRgb(rgba>>>8,r,g,b)<<8)|(rgba&255));
        }
        return Map.copyOf(result);
    }

    /** Apply only notification backing colors. Preserve the theme's text and alpha roles.
     *  Non-custom tint modes use the bundled neutral palette. Very bright custom tint
     *  colors are proportionally darkened to retain readability of normal/error text. */
    public Map<String,Integer> resolveNotifications(Map<String,Integer> palette,int tone,int effectiveTint,int r,int g,int b){
        final int rgb;
        if(tone==2)rgb=0x484848;
        else if(tone==1&&effectiveTint==2)rgb=notificationTintRgb(r,g,b);
        else return palette;
        Map<String,Integer> result=new LinkedHashMap<>(palette);
        for(String role:NOTIFICATION_BACKINGS)result.put(role,(rgb<<8)|(palette.get(role)&255));
        return Map.copyOf(result);
    }
    public static int notificationTintRgb(int r,int g,int b){
        r=clamp(r);g=clamp(g);b=clamp(b);
        int max=Math.max(r,Math.max(g,b));
        float scale=max>72?72f/max:1f;
        return (Math.round(r*scale)<<16)|(Math.round(g*scale)<<8)|Math.round(b*scale);
    }

}
