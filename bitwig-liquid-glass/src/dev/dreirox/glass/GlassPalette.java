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
    public static int accentRgb(int choice,int r,int g,int b) {
        return switch(choice) {
            case 1 -> 0xFFFFFF; case 2 -> 0xF5F5F5;
            case 3 -> (clamp(r)<<16)|(clamp(g)<<8)|clamp(b);
            case 4 -> 0xFFA459; case 5 -> 0xED8DA6; case 6 -> 0xAB9AF2;
            case 7 -> 0x78ABF4; case 8 -> 0x72D8E9; case 9 -> 0x80DFBC;
            case 10 -> 0xA8D47A; case 11 -> 0xE9CB78;
            default -> -1;
        };
    }
    private static int clamp(int x){return Math.max(0,Math.min(255,x));}
    public Map<String,Integer> resolve(int choice,int r,int g,int b){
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
