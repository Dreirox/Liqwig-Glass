import com.bitwig.graphics.KGE;
import com.bitwig.graphics.rxJ;
import com.bitwig.graphics.Zj3;
import com.bitwig.base.geom.bgM;
import dev.dreirox.glass.GlassPalette;
import dev.dreirox.glass.GlassState;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Own icons for the browser, drawn on Bitwig's 23 x 23 field so that every edge of the 19 pixel tile lies on a pixel.
 * A filled tile is a device, a dark tile with a colored frame is a sound or a clip, folders are glass and stars have no tile.
 * Tiles are softly shaded from top to bottom with a thin light edge, and symbols are a dark shade of the tint.
 * Colors come either from the tint palette alone or from the type of the entry, moved a little towards the tint.
 */
final class BrowserIcons {
    enum Tile { FILLED, FRAME, CLIP, NONE }
    enum Family { INSTRUMENT, DRUMS, AUDIO, NOTE, MODULATOR, CLIP, LIGHT, STAR, FOLDER, NEUTRAL, COLLECTION }

    // R x y w h r = rounded box, O x y r = disc, K x y r w = ring, A x y r from to w = arc in degrees, B x y w h r line = frame,
    // S w path = line with round ends, P path = filled path. Before it: C symbol color (default), D dark, E strong, T tile, 1 2 3 instrument, audio, note, W light. After it: @opacity.
    // Folders are a pane of glass: a thin fill inside an outline. Closed, open and empty ones look the same.
    private static final String FOLDER_PATH="M 3 7.5 C 3 6.67 3.67 6 4.5 6 L 8 6 L 10 8.4 L 18.5 8.4 C 19.33 8.4 20 9.07 20 9.9 L 20 16.5 C 20 17.33 19.33 18 18.5 18 L 4.5 18 C 3.67 18 3 17.33 3 16.5 Z";
    private static final String FOLDER="P "+FOLDER_PATH+"@.3;S 2 "+FOLDER_PATH;
    private static final String FRONT_PATH="M 3 11 C 3 10.34 3.54 9.8 4.2 9.8 L 7.6 9.8 L 9.3 11.8 L 18.8 11.8 C 19.46 11.8 20 12.34 20 13 L 20 17.8 C 20 18.46 19.46 19 18.8 19 L 4.2 19 C 3.54 19 3 18.46 3 17.8 Z";
    private static final String FOLDERS="R 6 3 11 1.5 .7@.45;R 4 5.6 15 1.6 .7@.7;P "+FRONT_PATH+"@.3;S 2 "+FRONT_PATH;
    private static final String PLUG=";R 8.6 10.9 4.2 4.8 1.4;R 12.6 11.6 2.6 1.1 .4;R 12.6 13.9 2.6 1.1 .4;R 6 12.7 3 1.1 .4";
    private static final String BADGE=";D O 17 17 5;W O 17 17 4.2;D S 1.3 M 15.9 19.3 L 15.9 14.9 L 17.2 14.9 C 19.2 14.9 19.2 17.5 17.2 17.5 L 15.9 17.5";
    private static final String SMALL_FOLDER="P M 6 7.6 L 10 7.6 L 11.4 9.4 L 17 9.4 L 17 16 L 6 16 Z",RAYS="S 2.2 M 11.5 6.2 L 11.5 16.8 M 16.1 8.85 L 6.9 14.15 M 6.9 8.85 L 16.1 14.15";
    private static final String RACK="R 6 7 11 4 1;R 6 12 11 4 1;D O 8 9 1;D R 11 8.5 4.5 1 .4;D O 8 14 1;D R 11 13.5 4.5 1 .4",PLUG_BIG="R 8 7.5 5 8 1.8;R 12.8 9 4.2 1.5 .5;R 12.8 12.5 4.2 1.5 .5;R 5.8 10.75 2.5 1.5 0";
    private static final String SHEET="P M 4 4 C 4 2.9 4.9 2 6 2 L 13 2 L 19 8 L 19 19 C 19 20.1 18.1 21 17 21 L 6 21 C 4.9 21 4 20.1 4 19 Z;D P M 13 2 L 13 8 L 19 8 Z@.45";
    private static final String PERSON="O 11.5 8.6 3.1;P M 5.6 17.6 C 5.6 11.4 17.4 11.4 17.4 17.6 Z",DISC="O 11.5 11.5 9.2;D K 11.5 11.5 6 1@.5;D O 11.5 11.5 3.4;O 11.5 11.5 1.2";
    enum Shape {
        BASS(Tile.FILLED,"S 2.1 M 7 9.4 C 7 4.4 14.2 4.4 14.2 9.6 C 14.2 13.4 10.6 16.2 7 17.6;O 8.1 9.5 1.8;O 17 7.6 1.2;O 17 11.6 1.2"),
        KEYBOARD(Tile.FILLED,"R 4 7 15 9.5 1.3;T R 5.4 11 2.3 4.1 .3;T R 8.7 11 2.3 4.1 .3;T R 12 11 2.3 4.1 .3;T R 15.3 11 2.3 4.1 .3"),
        SYNTH(Tile.FILLED,"R 4 4.8 15 13.4 1.4;T O 6.9 7.9 1.25;T O 11.5 7.9 1.25;T O 16.1 7.9 1.25;T R 5.4 11.6 2.3 5.2 .3;T R 8.7 11.6 2.3 5.2 .3;T R 12 11.6 2.3 5.2 .3;T R 15.3 11.6 2.3 5.2 .3"),
        XYLOPHONE(Tile.FILLED,"R 4.6 5 2.6 13 .8;R 8.3 6.5 2.6 10 .8;R 12 8 2.6 7 .8;R 15.7 9.5 2.6 4 .8"),
        TRUMPET(Tile.FILLED,"S 2 M 4.8 12 L 14 12;P M 13 12 L 18.6 6.4 L 18.6 17.6 Z;R 7 7.6 1.6 4.4 .5;R 10 7.6 1.6 4.4 .5"),
        PERSON_TILE(Tile.FILLED,PERSON),
        PERSON_RING(Tile.NONE,"K 11.5 11.5 8.6 1.8;O 11.5 9 2.6;P M 6.6 16.8 C 6.6 11.8 16.4 11.8 16.4 16.8 Z"),
        RECORD(Tile.NONE,DISC),
        WRENCH(Tile.FILLED,"S 2.8 M 6.6 16.4 L 12 11;K 14.4 8.6 2.9 2.2;T S 2 M 15.4 7.6 L 18 5"),
        LOOP(Tile.FRAME,"S 1.8 M 13 7.7 L 10 7.7 C 5 7.7 5 15.5 10 15.5 L 13.2 15.5 C 16.6 15.5 17.2 12.6 16.3 10.4;S 1.8 M 11 5.6 L 13.4 7.7 L 11 9.8"),
        SLICED(Tile.FRAME,"R 5 9 1.9 5 .8;R 7.8 7 1.9 9 .8;R 11 5.4 1 12.2 .3@.55;R 13.3 7.6 1.9 7.8 .8;R 16.1 9.6 1.9 3.8 .8"),
        ONE_SHOT(Tile.FRAME,"R 6 6 2.4 11 .8;R 9.4 8.3 2.1 6.4 .8;R 12.5 9.8 1.9 3.4 .8;R 15.4 10.7 1.5 1.6 .6"),
        FLASH(Tile.FRAME,"P M 13.2 5.2 L 6.8 12.6 L 11 12.6 L 9.8 17.8 L 16.2 10.4 L 12 10.4 Z"),
        STAIRS(Tile.FRAME,"S 1.9 M 6.2 16.2 L 9.2 16.2 L 9.2 12.9 L 12.6 12.9 L 12.6 9.6 L 16 9.6 L 16 6.6"),
        BUILDING(Tile.NONE,"R 3 2 10 19 1.2;D R 5 5 2 2 .3;D R 9 5 2 2 .3;D R 5 9 2 2 .3;D R 9 9 2 2 .3;D R 5 13 2 2 .3;D R 9 13 2 2 .3;D R 7 17 2 4 0;R 14 8 7 13 1.2@.7;D R 16.5 11 2 2 .3;D R 16.5 15 2 2 .3"),
        TAG(Tile.NONE,"P M 12 3 L 19 3 C 19.6 3 20 3.4 20 4 L 20 11 L 11 20 C 10.4 20.6 9.6 20.6 9 20 L 3 14 C 2.4 13.4 2.4 12.6 3 12 Z;D O 16.4 6.6 1.5"),
        HASH(Tile.NONE,"K 11.5 11.5 8.6 1.8;S 1.6 M 10.2 7 L 9 16 M 14 7 L 12.8 16 M 7.4 9.8 L 16 9.8 M 7 13.2 L 15.6 13.2"),
        GRID(Tile.FRAME,"R 6 6 5 5 1.2;R 12 6 5 5 1.2@.55;R 6 12 5 5 1.2@.55;O 14.5 14.5 2.6"),
        FILTER(Tile.FRAME,"P M 6 6.6 L 17 6.6 L 13 11.4 L 13 17 L 10 15.2 L 10 11.4 Z"),
        STAR_FRAME(Tile.FRAME,"P "+star(5.9,2.7,12)),
        MIDI_FILE(Tile.FRAME,"R 6 7 5 2 .6;R 12 10.5 5 2 .6;R 7 14 6 2 .6"),
        PROJECT(Tile.NONE,SHEET+";D R 6.5 10.4 6 2 .6;D R 10.5 13.6 6 2 .6;D R 6.5 16.8 4 2 .6"),
        TEMPLATE(Tile.NONE,SHEET+";D R 7.5 10.5 8 2.2 .6;D R 10.4 11.5 2.2 7.5 .6"),
        ROBOT(Tile.FILLED,"R 11 4.4 1 4 0;O 11.5 4.8 1.4;B 5.6 8.4 11.8 9.4 2.4 1.7;O 9 11.9 1.3;O 14 11.9 1.3;R 8.5 14.4 6 1.4 .5"),
        CLOCK(Tile.FILLED,"K 11.5 11.5 5.8 1.9;S 1.8 M 11.5 8.4 L 11.5 11.8 L 14 13.2"),
        PATCH(Tile.FRAME,"K 8.2 8.4 1.8 1.4;K 14.8 14.6 1.8 1.4;S 1.5 M 8.2 11 C 8.2 14.6 9.6 14.6 12.2 14.6"),
        ONE_VOICE(Tile.FILLED,"O 7 11.5 2.4;S 2 M 8 11.5 L 16.6 11.5 M 13.4 8.2 L 16.8 11.5 L 13.4 14.8"),
        MANY_VOICES(Tile.FILLED,"O 6.8 6.4 1.7;O 6.8 11.5 1.7;O 6.8 16.6 1.7;S 2 M 10.4 11.5 L 16.6 11.5 M 13.4 8.2 L 16.8 11.5 L 13.4 14.8"),
        MACRO(Tile.FILLED,"K 11.5 11.5 6 1.5;O 11.5 11.5 3;T R 11 8.4 1 3 .3"),
        MATH(Tile.FILLED,"R 5 7 6 2 .5;R 7 5 2 6 .5;R 12.5 14.4 6 2 .5;S 1.5 M 15.6 6.4 L 7.4 16.6"),
        MAGNIFIER(Tile.FILLED,"K 10.2 10.2 4.4 2;S 2.4 M 13.8 13.8 L 17 17"),
        BANDS(Tile.FILLED,"R 5 5 2 13 .6;R 8 8 2 10 .6;R 11 6.5 2 11.5 .6;R 14 11 2 7 .6;R 17 14 1.6 4 .6"),
        PLAY_CLIP(Tile.CLIP,"P M 9.4 9 L 15.4 12.9 L 9.4 16.8 Z"),
        LINE_CLIP(Tile.CLIP,"S 1.7 M 6.6 16 L 10 11 L 13 13.6 L 16.4 9.8"),
        KEYS(Tile.FILLED,"R 5 6 3 11 .6;R 5 12 4 5 .8;R 11 6 1 7 0;R 10 12 3 5 .8;R 15 6 3 11 .6;R 14 12 4 5 .8"),
        PEDAL(Tile.FILLED,"B 5.5 3.5 12 16 2 1;O 11.5 8.5 3;T S 1.4 M 11.5 8.5 L 13.2 6.6;R 6 13 11 1 0;O 11.5 16.5 1.5"),
        NOTES_UP(Tile.FILLED,"R 5 14 5 3 .8;R 9 10 5 3 .8;R 13 6 5 3 .8"),
        PADS(Tile.FILLED,"R 5 5 3 3 .6;E R 10 5 3 3 .6;R 15 5 3 3 .6;E R 5 10 3 3 .6;R 10 10 3 3 .6;E R 15 10 3 3 .6;R 5 15 3 3 .6;E R 10 15 3 3 .6;R 15 15 3 3 .6"),
        DRUM(Tile.FILLED,"S 1.8 M 17.5 8.5 C 17.5 9.94 14.81 11.1 11.5 11.1 C 8.19 11.1 5.5 9.94 5.5 8.5 C 5.5 7.06 8.19 5.9 11.5 5.9 C 14.81 5.9 17.5 7.06 17.5 8.5;S 1.8 M 5.5 8.5 L 5.5 14.6 C 5.5 18.2 17.5 18.2 17.5 14.6 L 17.5 8.5"),
        LAYERS(Tile.FILLED,"P M 11.5 4.6 L 18.2 8.4 L 11.5 12.2 L 4.8 8.4 Z;S 1.7 M 5.6 11.8 L 11.5 15.1 L 17.4 11.8;S 1.7 M 5.6 15 L 11.5 18.2 L 17.4 15"),
        IN_OUT(Tile.FILLED,"S 1.9 M 6 9 L 16.6 9 M 13.6 6 L 16.8 9 L 13.6 12;S 1.9 M 17 14.6 L 6.4 14.6 M 9.4 11.9 L 6.2 14.6 L 9.4 17.4"),
        LFO(Tile.FILLED,"S 2 M 5.2 11.8 C 7.2 4.2 9.6 4.2 11.5 11.5 C 13.4 18.8 15.8 18.8 17.8 11.2"),
        ENVELOPE(Tile.FILLED,"S 2 M 5.4 16.6 L 8.4 6.8 L 11.2 11 L 14.4 11 L 17.6 16.6"),
        STEPS(Tile.FILLED,"R 5 12 3 5 .6;R 10 6 3 11 .6;R 15 9 3 8 .6"),
        RANDOM(Tile.FILLED,"O 7 7 1.8;O 16 7 1.8;O 11.5 11.5 1.8;O 7 16 1.8;O 16 16 1.8"),
        FOLLOWER(Tile.FILLED,"R 5 10 1.6 3 .8;R 8 7 1.6 9 .8;R 11 5 1.6 13 .8;R 14 8 1.6 7 .8;R 17 10 1.6 3 .8"),
        SIDECHAIN(Tile.FILLED,"S 2 M 11.5 5.2 L 11.5 12.4 M 8.2 9.4 L 11.5 12.7 L 14.8 9.4;R 5 15 13 2 .8"),
        MIDI(Tile.FILLED,"K 11.5 11.5 6 1.7;O 14.8 11.8 1;O 13.83 9.47 1;O 11.5 8.5 1;O 9.17 9.47 1;O 8.2 11.8 1"),
        SAMPLE(Tile.FRAME,"R 6 9 2 5 1;R 9 6 2 11 1;R 12 8 2 7 1;R 15 10 2 3 1"),
        MULTISAMPLE(Tile.FRAME,"R 6 6 2 11 0;R 6 12 3 5 .6;R 11 6 1 7 0;R 10 12 3 5 .6;R 15 6 2 11 0;R 14 12 3 5 .6"),
        WAVETABLE(Tile.FRAME,"S 1.7 M 6 9.6 C 7.8 5.6 9.7 5.6 11.5 9.2 C 13.3 12.8 15.2 12.8 17 8.8;S 1.7 M 6 14.8 C 7.8 10.8 9.7 10.8 11.5 14.4 C 13.3 18 15.2 18 17 14"),
        IMPULSE(Tile.FRAME,"R 6 6 1 11 0;R 8 9 1 8 0;R 10 11 1 6 0;R 12 13 1 4 0;R 14 14 1 3 0;R 16 16 1 1 0"),
        CURVE(Tile.FRAME,"S 2 M 6.6 16 C 12.4 16 10.6 7 16.4 7;O 6.8 16 1.7;O 16.2 7 1.7"),
        SLIDERS(Tile.FRAME,"R 7 6 1 11 0@.6;R 11 6 1 11 0@.6;R 15 6 1 11 0@.6;R 6 12 3 3 .8;R 10 7 3 3 .8;R 14 11 3 3 .8"),
        AUDIO_CLIP(Tile.CLIP,"R 6 12 2 3 1;R 9 10 2 7 1;R 12 11 2 5 1;R 15 12 2 3 1"),
        NOTE_CLIP(Tile.CLIP,"R 6 9 5 2 .6;R 12 12 5 2 .6;R 8 15 4 2 .6"),
        FOLDER_CLOSED(Tile.NONE,FOLDER),
        FOLDER_STAR(Tile.NONE,FOLDER+";P "+star(3.5,1.6,13.4)),
        FOLDER_PERSON(Tile.NONE,FOLDER+";O 11.5 11.4 1.5;P M 8.4 16.4 C 8.4 13.2 14.6 13.2 14.6 16.4 Z"),
        PACKAGE(Tile.NONE,"P M 11.5 2.6 L 20 6.8 L 11.5 11 L 3 6.8 Z;P M 3 8.4 L 10.8 12.2 L 10.8 20.6 L 3 16.6 Z@.72;P M 20 8.4 L 12.2 12.2 L 12.2 20.6 L 20 16.6 Z@.45"),
        COMPUTER(Tile.NONE,"R 2 4 19 12 2;D R 4 6 15 8 .6;R 10 16 3 2 0;R 7 18 9 2 .8"),
        STAR(Tile.NONE,"P "+star(9,4.1,12.1)),
        STAR_OFF(Tile.NONE,"S 1.4 "+star(7.9,3.6,12.1)+"@.7"),
        FOLDER_SOUND(Tile.NONE,FOLDER+";R 6 12 2 3 1;R 9 10.5 2 6 1;R 12 11.5 2 4 1;R 15 12 2 3 1"),
        FOLDER_DISC(Tile.NONE,FOLDER+";K 11.5 13.2 2.5 1.3;O 11.5 13.2 .8"),
        FOLDER_PLUG(Tile.NONE,FOLDER+PLUG),
        FOLDER_DOT(Tile.NONE,FOLDER+";O 11.5 13.2 2.3"),
        FOLDER_FILTER(Tile.NONE,FOLDER+";P M 7.8 10.4 L 15.2 10.4 L 12.6 13.4 L 12.6 16.6 L 10.4 15.3 L 10.4 13.4 Z"),
        FOLDER_TILE(Tile.FILLED,SMALL_FOLDER),
        FOLDER_RING(Tile.NONE,"K 11.5 11.5 8.6 1.8;"+SMALL_FOLDER),
        FOLDERS_PLAIN(Tile.NONE,FOLDERS),
        FOLDERS_DISC(Tile.NONE,FOLDERS+";K 11.5 15.4 1.6 1.2"),
        FOLDERS_PLUG(Tile.NONE,FOLDERS+";R 9 13.6 3.6 3.6 1.1;R 12.4 14 2.3 .9 .3;R 12.4 15.9 2.3 .9 .3;R 6.8 14.95 2.6 .9 .3"),
        HOME(Tile.NONE,"P M 11.5 2.6 L 21 11 L 18.6 11 L 18.6 20 L 13.6 20 L 13.6 14 L 9.4 14 L 9.4 20 L 4.4 20 L 4.4 11 L 2 11 Z"),
        DISK(Tile.NONE,"P M 6 6 L 17 6 L 20.6 11.6 L 2.4 11.6 Z@.6;R 2 12.4 19 5.6 1.2;D R 5 14.6 4 1.2 .6;E O 17.6 15.2 1.1"),
        SHELF(Tile.NONE,"R 4 4 4 13 .8;R 9 4 4 13 .8@.7;P M 14.2 5 L 17.6 4.2 L 20 16.2 L 16.6 17 Z;R 3 18 17 1.6 .6"),
        RACK_TILE(Tile.FRAME,RACK),
        RACK_PRESET(Tile.FRAME,RACK+BADGE),
        PLUG_TILE(Tile.FRAME,PLUG_BIG),
        PLUG_PRESET(Tile.FRAME,PLUG_BIG+BADGE),
        DEVICES(Tile.NONE,"2 R 9 2 11 11 2.5;D R 1 5 13 13 3.2;3 R 2 6 11 11 2.5;D R 4.5 9 6 1.6 .5;D R 4.5 12 4 1.6 .5;D R 8 9 13.4 13.4 3.2;1 R 9 10 12 12 2.5;D R 11.4 12.5 1.6 7 .4;D R 14.2 12.5 1.6 7 .4;D R 17 12.5 1.6 7 .4"),
        OTHER(Tile.NONE,RAYS),
        OTHER_TILE(Tile.FILLED,RAYS),
        OTHER_FRAME(Tile.FRAME,RAYS),
        ALL_RING(Tile.NONE,"K 11.5 11.5 5 2.6"),
        PAGE(Tile.FILLED,"P M 7 4.6 L 12.8 4.6 L 16.6 8.4 L 16.6 18.4 L 7 18.4 Z;T R 12 4.6 1 4.4 0;T R 12 8.4 4.6 1 0;T O 9.2 14 .95;T O 11.8 14 .95;T O 14.4 14 .95"),
        QUESTION(Tile.FILLED,"S 2 M 8.6 9 C 8.6 5.2 14.4 5.2 14.4 9 C 14.4 11.2 11.5 11 11.5 13.4;O 11.5 16.7 1.25"),
        DOT(Tile.NONE,"O 11.5 11.5 6.6"),
        DOT_OFF(Tile.NONE,"K 11.5 11.5 5.8 1.5@.75"),
        DOT_MINI(Tile.NONE,"O 11.5 11.5 8"),
        DOTS(Tile.NONE,"O 3.2 4.5 2.7;O 8.6 4.5 2.7@.75;O 14 4.5 2.7@.5");
        final Tile tile;final Part[] parts;
        Shape(Tile tile,String data){this.tile=tile;parts=Part.parse(data);}
    }
    /** @param own a fixed color, such as the one chosen for a collection, or -1 */
    record Icon(Shape shape,Family family,int field,int own){
        Icon(Shape shape,Family family,int field){this(shape,family,field,-1);}
        Icon(Shape shape,Family family){this(shape,family,23,-1);}
    }

    private static String star(double outer,double inner,double middle){
        StringBuilder path=new StringBuilder();
        for(int i=0;i<10;i++){
            double r=(i&1)==0?outer:inner,a=-Math.PI/2+i*Math.PI/5;
            path.append(i==0?"M ":"L ").append(11.5+r*Math.cos(a)).append(' ').append(middle+r*Math.sin(a)).append(' ');
        }
        return path+"Z";
    }
    /** One element of a symbol, read once from the text above. */
    record Part(char color,char kind,double[] n,char[] ops,double alpha){
        static Part[] parse(String data){
            List<Part> all=new ArrayList<>();
            for(String text:data.split(";")){
                double alpha=1;int at=text.indexOf('@');if(at>=0){alpha=Double.parseDouble(text.substring(at+1));text=text.substring(0,at);}
                String[] t=text.trim().split("\\s+");int i=0;char color='C';
                if("DET123W".indexOf(t[0].charAt(0))>=0)color=t[i++].charAt(0);
                char kind=t[i++].charAt(0);StringBuilder ops=new StringBuilder();List<Double> n=new ArrayList<>();
                for(;i<t.length;i++)if("MLCZ".indexOf(t[i].charAt(0))>=0)ops.append(t[i].charAt(0));else n.add(Double.parseDouble(t[i]));
                all.add(new Part(color,kind,n.stream().mapToDouble(Double::doubleValue).toArray(),ops.toString().toCharArray(),alpha));
            }
            return all.toArray(Part[]::new);
        }
    }

    /** "browser/file_type.svg" as well as the same behind a longer path. Null: not an icon of the browser. */
    static String key(String name){
        if(name==null)return null;
        String path=name.replace('\\','/');int at=path.lastIndexOf("browser/");
        if(at<0||at>0&&path.charAt(at-1)!='/')return path.equals("file_type")||path.equals("file_type.svg")?"file_type":null;
        path=path.substring(at+8);return path.endsWith(".svg")?path.substring(0,path.length()-4):path;
    }
    /** Null: the icon stays as it is. Plug-in formats keep their logos. */
    static Icon icon(String name){
        String key=key(name);if(key==null)return null;
        return switch(key){
            case "device_instrument"->new Icon(Shape.KEYS,Family.INSTRUMENT);
            case "device_audio"->new Icon(Shape.PEDAL,Family.AUDIO);
            case "device_note"->new Icon(Shape.NOTES_UP,Family.NOTE);
            case "device_drum_machine"->new Icon(Shape.PADS,Family.DRUMS);
            case "device_drum_module"->new Icon(Shape.DRUM,Family.INSTRUMENT);
            case "device_audio_layers"->new Icon(Shape.LAYERS,Family.AUDIO);
            case "device_instrument_layers"->new Icon(Shape.LAYERS,Family.INSTRUMENT);
            case "device_note_layers"->new Icon(Shape.LAYERS,Family.NOTE);
            case "audio_io"->new Icon(Shape.IN_OUT,Family.AUDIO);
            case "instrument_io"->new Icon(Shape.IN_OUT,Family.INSTRUMENT);
            case "modulator_lfo"->new Icon(Shape.LFO,Family.MODULATOR);
            case "modulator_envelope"->new Icon(Shape.ENVELOPE,Family.MODULATOR);
            case "modulator_sequence"->new Icon(Shape.STEPS,Family.MODULATOR);
            case "modulator_chaos"->new Icon(Shape.RANDOM,Family.MODULATOR);
            case "modulator_audio_driven"->new Icon(Shape.FOLLOWER,Family.MODULATOR);
            case "modulator_sidechain"->new Icon(Shape.SIDECHAIN,Family.MODULATOR);
            case "modulator_midi"->new Icon(Shape.MIDI,Family.MODULATOR);
            case "audio_file"->new Icon(Shape.SAMPLE,Family.AUDIO);
            case "multisample"->new Icon(Shape.MULTISAMPLE,Family.INSTRUMENT);
            case "wavetable"->new Icon(Shape.WAVETABLE,Family.INSTRUMENT);
            case "impulse"->new Icon(Shape.IMPULSE,Family.CLIP);
            case "curve"->new Icon(Shape.CURVE,Family.CLIP);
            case "audio_clip"->new Icon(Shape.AUDIO_CLIP,Family.CLIP);
            case "note_clip"->new Icon(Shape.NOTE_CLIP,Family.NOTE);
            case "kind_preset"->new Icon(Shape.SLIDERS,Family.LIGHT);
            case "folder_closed","folder_open","folder_empty"->new Icon(Shape.FOLDER_CLOSED,Family.FOLDER);
            case "favorite_folder_closed"->new Icon(Shape.FOLDER_STAR,Family.FOLDER);
            case "user_library"->new Icon(Shape.FOLDER_PERSON,Family.FOLDER);
            case "packages"->new Icon(Shape.PACKAGE,Family.LIGHT);
            case "computer"->new Icon(Shape.COMPUTER,Family.LIGHT);
            case "favorite"->new Icon(Shape.STAR,Family.STAR);
            case "not_favorite"->new Icon(Shape.STAR_OFF,Family.STAR);
            case "library_content"->new Icon(Shape.FOLDER_SOUND,Family.FOLDER);
            case "library_music"->new Icon(Shape.FOLDER_DISC,Family.FOLDER);
            case "library_plugins"->new Icon(Shape.FOLDER_PLUG,Family.FOLDER);
            case "libraries"->new Icon(Shape.FOLDERS_PLAIN,Family.FOLDER,19);
            case "libraries_music"->new Icon(Shape.FOLDERS_DISC,Family.FOLDER,19);
            case "libraries_plugins"->new Icon(Shape.FOLDERS_PLUG,Family.FOLDER,19);
            case "location"->new Icon(Shape.FOLDER_TILE,Family.NEUTRAL);
            case "device_container"->new Icon(Shape.FOLDER_TILE,Family.NEUTRAL);
            case "category"->new Icon(Shape.FOLDER_RING,Family.FOLDER);
            case "user_collection"->new Icon(Shape.FOLDER_DOT,Family.COLLECTION,19);
            case "smart_collection"->new Icon(Shape.FOLDER_FILTER,Family.COLLECTION,19);
            case "favorites_collection","favorite_mini"->new Icon(Shape.STAR,Family.STAR,19);
            case "in_collection"->new Icon(Shape.DOT,Family.COLLECTION);
            case "in_collection_mini"->new Icon(Shape.DOT_MINI,Family.COLLECTION,19);
            case "not_in_collection"->new Icon(Shape.DOT_OFF,Family.COLLECTION);
            case "many_collections"->new Icon(Shape.DOTS,Family.COLLECTION,9);
            case "home"->new Icon(Shape.HOME,Family.LIGHT,19);
            case "hard_disk"->new Icon(Shape.DISK,Family.LIGHT,19);
            case "factory_library"->new Icon(Shape.SHELF,Family.LIGHT,17);
            case "device_bitwig"->new Icon(Shape.RACK_TILE,Family.LIGHT);
            case "device_preset_bitwig"->new Icon(Shape.RACK_PRESET,Family.LIGHT);
            case "device_plugin"->new Icon(Shape.PLUG_TILE,Family.LIGHT);
            case "device_preset","kind_plugin_preset"->new Icon(Shape.PLUG_PRESET,Family.LIGHT);
            case "kind_device"->new Icon(Shape.DEVICES,Family.LIGHT);
            case "any"->new Icon(Shape.OTHER,Family.LIGHT);
            case "device_generic"->new Icon(Shape.OTHER_TILE,Family.NEUTRAL);
            case "device_type"->new Icon(Shape.OTHER_FRAME,Family.LIGHT);
            case "all"->new Icon(Shape.ALL_RING,Family.LIGHT);
            case "file_type"->new Icon(Shape.PAGE,Family.NEUTRAL);
            case "MIDI_file"->new Icon(Shape.MIDI_FILE,Family.NOTE);
            case "document","project"->new Icon(Shape.PROJECT,Family.LIGHT);
            case "template"->new Icon(Shape.TEMPLATE,Family.LIGHT);
            case "device_vocoder"->new Icon(Shape.ROBOT,Family.AUDIO);
            case "device_legacy"->new Icon(Shape.CLOCK,Family.NEUTRAL);
            case "device_analysis"->new Icon(Shape.MAGNIFIER,Family.AUDIO);
            case "device_spectral"->new Icon(Shape.BANDS,Family.AUDIO);
            case "module"->new Icon(Shape.PATCH,Family.MODULATOR);
            case "modulator_monophonic"->new Icon(Shape.ONE_VOICE,Family.MODULATOR);
            case "modulator_polyphonic"->new Icon(Shape.MANY_VOICES,Family.MODULATOR);
            case "modulator_voice_stacking"->new Icon(Shape.LAYERS,Family.MODULATOR);
            case "modulator_note_driven"->new Icon(Shape.NOTES_UP,Family.MODULATOR);
            case "modulator_interface"->new Icon(Shape.MACRO,Family.MODULATOR);
            case "modulator_modifier"->new Icon(Shape.MATH,Family.MODULATOR);
            case "kind_clip"->new Icon(Shape.PLAY_CLIP,Family.CLIP);
            case "automation_clip"->new Icon(Shape.LINE_CLIP,Family.CLIP);
            case "named_filters"->new Icon(Shape.GRID,Family.LIGHT);
            case "scale"->new Icon(Shape.STAIRS,Family.NOTE);
            case "vendor"->new Icon(Shape.BUILDING,Family.LIGHT);
            case "creator","me"->new Icon(Shape.PERSON_RING,Family.LIGHT);
            case "genre","music"->new Icon(Shape.RECORD,Family.LIGHT);
            case "tag"->new Icon(Shape.TAG,Family.LIGHT);
            case "tags"->new Icon(Shape.HASH,Family.LIGHT);
            case "audio_loop"->new Icon(Shape.LOOP,Family.AUDIO);
            case "sliced_audio"->new Icon(Shape.SLICED,Family.AUDIO);
            case "audio_one_shot"->new Icon(Shape.ONE_SHOT,Family.AUDIO);
            case "audio_sound_fx"->new Icon(Shape.FLASH,Family.AUDIO);
            case "unknown_file"->new Icon(Shape.QUESTION,Family.NEUTRAL,19);
            default->null;
        };
    }

    /** The collections are not icons but pictures, one for each color: ".../library/collection-green.webp". */
    static String pictureKey(String address){
        if(address==null||address.startsWith("pack-resources:")||!address.endsWith(".webp"))return null;
        int at=address.lastIndexOf("/library/");return at<0?null:address.substring(at+9,address.length()-5);
    }
    /** Null: the picture stays. A collection keeps the color it was given. */
    static Icon picture(String key){
        if(key==null)return null;
        if(key.equals("everything"))return new Icon(Shape.OTHER_FRAME,Family.LIGHT);
        if(key.equals("favorites"))return new Icon(Shape.STAR_FRAME,Family.STAR);
        Icon group=switch(key){ // the overview and the pop-up browser
            case "instruments"->icon("browser/device_instrument.svg");case "audio_fx"->icon("browser/device_audio.svg");case "note_fx"->icon("browser/device_note.svg");
            case "drums"->icon("browser/device_drum_machine.svg");case "drum_hit"->icon("browser/device_drum_module.svg");
            case "bass"->new Icon(Shape.BASS,Family.INSTRUMENT);case "keys"->new Icon(Shape.KEYBOARD,Family.INSTRUMENT);case "synths"->new Icon(Shape.SYNTH,Family.INSTRUMENT);
            case "winds_strings"->new Icon(Shape.TRUMPET,Family.INSTRUMENT);case "other_instruments"->new Icon(Shape.XYLOPHONE,Family.INSTRUMENT);
            case "my_library"->new Icon(Shape.PERSON_TILE,Family.FOLDER);case "utilities"->new Icon(Shape.WRENCH,Family.CLIP);
            case "bitwig_devices"->icon("browser/device_bitwig.svg");case "bitwig_presets"->icon("browser/device_preset_bitwig.svg");
            case "plugins"->icon("browser/device_plugin.svg");case "plugin_presets"->icon("browser/device_preset.svg");
            case "devices"->icon("browser/kind_device.svg");case "presets"->icon("browser/kind_preset.svg");
            case "modulators"->icon("browser/modulator_lfo.svg");case "modules"->icon("browser/module.svg");
            case "sliced_audio"->icon("browser/sliced_audio.svg");case "samples"->icon("browser/audio_file.svg");case "loops"->icon("browser/audio_loop.svg");case "one_shots"->icon("browser/audio_one_shot.svg");case "sound_fx"->icon("browser/audio_sound_fx.svg");
            case "multisamples"->icon("browser/multisample.svg");case "wavetables"->icon("browser/wavetable.svg");case "impulses"->icon("browser/impulse.svg");case "curves"->icon("browser/curve.svg");
            case "clips"->icon("browser/kind_clip.svg");case "audio_clips"->icon("browser/audio_clip.svg");case "note_clips"->icon("browser/note_clip.svg");
            case "templates"->icon("browser/template.svg");case "file_browser"->icon("browser/computer.svg");
            case "content_location"->icon("browser/library_content.svg");case "music_location"->icon("browser/library_music.svg");case "music"->icon("browser/music.svg");
            default->null;
        };
        if(group!=null)return group;
        boolean smart=key.startsWith("smart-collection");if(!smart&&!key.startsWith("collection"))return null;
        Shape shape=smart?Shape.FILTER:Shape.GRID;
        int color=switch(key.substring(key.lastIndexOf('-')+1)){
            case "blue"->0x8BC1FB;case "green"->0x9CF77D;case "lime"->0xCCF77D;case "mint"->0x7DF7B6;case "orange"->0xFCAF62;
            case "purple"->0xC084E8;case "red"->0xF55F5F;case "turquoise"->0x7CE1EC;case "yellow"->0xECEC7C;default->0xF4F4F6; // white is a chosen color too
        };
        return new Icon(shape,Family.COLLECTION,23,color);
    }

    // ---- colors
    private record Key(int back,int accent,int mode,boolean vivid){}
    private record Colors(Key key,int[] family,int dark,int strong){}
    private static volatile Colors cached;
    private static int rgb(double r,double g,double b){return (clip(r)<<16)|(clip(g)<<8)|clip(b);}
    private static int clip(double v){return (int)Math.max(0,Math.min(255,Math.round(v)));}
    static int mix(int a,int b,double t){return rgb(r(a)+(r(b)-r(a))*t,g(a)+(g(b)-g(a))*t,b(a)+(b(b)-b(a))*t);}
    private static int r(int c){return (c>>>16)&255;}
    private static int g(int c){return (c>>>8)&255;}
    private static int b(int c){return c&255;}
    static double contrast(int a,int b){return GlassProbe.contrast(GlassProbe.luminance(r(a),g(a),b(a)),GlassProbe.luminance(r(b),g(b),b(b)));}
    /** An accent close to a bright palette, such as blue on blue, gets lighter until it stands out. */
    static int readable(int rgb,int back){
        for(int i=0;i<12&&contrast(rgb,back)<3;i++)rgb=mix(rgb,0xFFFFFF,.125);
        return rgb;
    }
    private static int hsv(float[] c){return java.awt.Color.HSBtoRGB(c[0],Math.min(1,c[1]),Math.min(1,c[2]))&0xFFFFFF;}
    /** The accent with more color, as far as it still stands out. Bright greens would look neon and lose light instead. */
    static int strong(int accent,int back){
        float[] c=java.awt.Color.RGBtoHSB(r(accent),g(accent),b(accent),null);float start=c[1];int best=accent;
        for(float s=start;s<=.64f;s+=.02f){int next=hsv(new float[]{c[0],s,Math.max(c[2],.93f)});if(contrast(next,back)<2.6)break;best=next;}
        for(int i=0;i<40&&start<.7f&&contrast(best,back)>4.6;i++)best=mix(best,0,.02);
        return best;
    }
    private static Colors colors(){
        int full=rgb(GlassState.effectiveRed(),GlassState.effectiveGreen(),GlassState.effectiveBlue()),accent=GlassState.tintAccentRgb();
        if(accent<0)accent=GlassPalette.accentRgb(GlassState.accentChoice(),GlassState.accentRed(),GlassState.accentGreen(),GlassState.accentBlue());
        if(accent<0)accent=0xFF8713;
        Key key=new Key(full,accent&0xFFFFFF,GlassState.browserIcons(),GlassState.vivid());
        Colors now=cached;if(now!=null&&now.key.equals(key))return now;
        return cached=colors(key);
    }
    private static Colors colors(Key key){
        int back=mix(0,key.back,.85),accent=readable(key.accent,back),white=0xFFFFFF;int[] f=new int[Family.values().length];
        int strong=strong(accent,back),pad;
        if(key.mode==2){
            set(f,Family.INSTRUMENT,mix(0xFAD45C,accent,.22));set(f,Family.AUDIO,mix(0xFF7A54,accent,.22));set(f,Family.NOTE,mix(0x7C96FF,accent,.22));
            set(f,Family.MODULATOR,mix(0x609EF0,accent,.22));set(f,Family.CLIP,mix(0xC478FA,accent,.22));set(f,Family.LIGHT,mix(0xECEEF2,accent,.12));set(f,Family.STAR,mix(0xFAD45C,accent,.22));
            set(f,Family.NEUTRAL,mix(0xB4BAC6,accent,.22));set(f,Family.COLLECTION,mix(0x8FE07C,accent,.22));
            set(f,Family.DRUMS,f[Family.INSTRUMENT.ordinal()]);pad=mix(f[Family.INSTRUMENT.ordinal()],0xEB6E14,.55);
        }else{
            int deep=mix(accent,key.back,.34);
            set(f,Family.INSTRUMENT,mix(accent,white,.36));set(f,Family.AUDIO,accent);set(f,Family.NEUTRAL,mix(deep,white,.18));set(f,Family.COLLECTION,strong);set(f,Family.NOTE,deep);set(f,Family.MODULATOR,deep);
            set(f,Family.CLIP,accent);set(f,Family.LIGHT,mix(accent,white,.84));set(f,Family.STAR,accent);set(f,Family.DRUMS,f[Family.INSTRUMENT.ordinal()]);pad=strong;
        }
        set(f,Family.FOLDER,key.mode==2?readable(mix(0xC6CAD3,accent,.14),back):strong);
        float[] p=java.awt.Color.RGBtoHSB(r(pad),g(pad),b(pad),null);
        return new Colors(key,f,symbol(key.back,f),hsv(new float[]{p[0],p[1]+.12f,Math.min(p[2],.86f)}));
    }
    /** The color of symbols: a dark shade of the tint, as deep as the darkest tile needs to stay readable. */
    static int symbol(int back,int[] tiles){
        int dark=mix(0,back,.52);dark=rgb(Math.max(r(dark),18),Math.max(g(dark),19),Math.max(b(dark),22));
        for(int i=0;i<30;i++){
            boolean clear=true;for(int tile:tiles)if(contrast(dark,tile)<3.6)clear=false;
            if(clear)break;
            dark=mix(dark,0,.06);
        }
        return dark;
    }
    private static void set(int[] f,Family family,int rgb){f[family.ordinal()]=rgb;}
    private static Ieo color(int rgb,double alpha){return new Ieo(r(rgb)/255f,g(rgb)/255f,b(rgb)/255f,(float)alpha);}

    /** @param ink a color Bitwig asks for, such as in a single-colored menu, or null for the icon's own colors */
    static void paint(rxJ g,Icon icon,double width,double height,Ieo ink,double alpha){
        // Bitwig's icons have a field of 23, 19, 17 or 9 pixels. The smaller ones show the middle of ours, so that edges stay on pixels.
        double side=Math.min(width,height),unit=side/icon.field,edge=icon.field==9?0:(23-icon.field)/2*unit;Colors c=colors();
        if(icon.field==23&&side>=16){ // at sizes such as 32 the tile would end between two pixels
            double margin=Math.round(side*2/23);unit=(side-2*margin)/19;edge=2*unit-margin;
        }
        int tile=icon.own>=0?icon.own:c.family[icon.family.ordinal()],dark=c.dark,strong=c.strong;
        if(ink!=null){
            tile=rgb(ink.jaQ()*255,ink.EwU()*255,ink.qKA()*255);alpha*=ink.FHv();
            dark=contrast(tile,0x0E0F11)>=contrast(tile,0xF4F4F4)?0x0E0F11:0xF4F4F4;strong=mix(dark,tile,.45);
        }
        g.AxB();
        try{
            g.v33(KGE.valueOf("OVER"));
            new Pen(g,icon.field==9?0:(width-side)/2-edge,(height-side)/2-edge,unit,c,color(tile,1),color(dark,1),color(strong,1),(float)alpha,ink==null&&alpha>=.99&&!GlassState.lightEffects(),new ArrayList<>()).draw(icon.shape);
        }finally{g.LHs();}
    }

    @SuppressWarnings("rawtypes") private static final EnumSet ALL=EnumSet.allOf(bgM.class);
    private record Shade(int color,Zj3 brush){}
    private record Pen(rxJ g,double x,double y,double u,Colors colors,Ieo tile,Ieo dark,Ieo strong,float alpha,boolean soft,List<Shade> shades){
        private void start(Ieo c,double opacity){g.TUp(new Ieo(c.jaQ(),c.EwU(),c.qKA(),(float)(alpha*opacity)));g.NKN();}
        /** As start, but lighter at the top of the icon and deeper at the bottom. */
        private void shaded(Ieo c,double opacity){
            if(!soft||opacity<.99){start(c,opacity);return;}
            int rgb=rgb(c.jaQ()*255,c.EwU()*255,c.qKA()*255),deep=rgb(dark.jaQ()*255,dark.EwU()*255,dark.qKA()*255);Zj3 brush=null;
            for(Shade s:shades)if(s.color==rgb)brush=s.brush;
            if(brush==null){
                brush=g.YLV(0,y+2*u,0,y+21*u);shades.add(new Shade(rgb,brush));
                brush.v33(0,color(mix(rgb,0xFFFFFF,.13),1));brush.v33(.45,c);brush.v33(1,color(mix(rgb,deep,.15),1));
            }
            g.v33(brush);g.NKN();
        }
        private void box(double bx,double by,double w,double h,double r){g.v33(x+bx*u,y+by*u,w*u,h*u,r*u,ALL);}
        private void disc(double cx,double cy,double r){g.v33(x+cx*u,y+cy*u,r*u,0,Math.PI*2);}
        private void stroke(double w){g.EwU(w*u);g.YEn();}
        /** The whole tile with a thin light edge along its top. */
        private void plate(){
            if(!soft){start(tile,1);box(2,2,19,19,4);g.FSQ();return;}
            start(color(mix(rgb(tile.jaQ()*255,tile.EwU()*255,tile.qKA()*255),0xFFFFFF,.5),1),1);box(2,2,19,19,4);g.FSQ();
            shaded(tile,1);box(2,2.5,19,18.5,4);g.FSQ();
        }
        void draw(Shape shape){try{parts(shape);}finally{for(Shade s:shades)s.brush.ix_();shades.clear();}}
        private void parts(Shape shape){
            boolean filled=shape.tile==Tile.FILLED;
            switch(shape.tile){
                case FILLED -> plate();
                case FRAME -> {
                    if(soft){plate();start(dark,1);box(4,4,15,15,2.2);g.FSQ();}
                    else{start(dark,1);box(4,4,15,15,2);g.FSQ();start(tile,1);box(3,3,17,17,3);stroke(2);}
                }
                case CLIP -> {
                    if(soft){plate();start(dark,1);box(4,7,15,12,2.2);g.FSQ();start(dark,1);box(4,7,15,3,0);g.FSQ();}
                    else{start(dark,1);box(4,6,15,13,2);g.FSQ();start(tile,1);box(3,3,17,17,3);stroke(2);start(tile,1);box(4,4,15,3,0);g.FSQ();}
                }
                case NONE -> {}
            }
            for(Part p:shape.parts){
                Ieo c=switch(p.color){case 'D'->dark;case 'E'->strong;case 'T'->tile;
                    case '1'->color(colors.family[Family.INSTRUMENT.ordinal()],1);case '2'->color(colors.family[Family.AUDIO.ordinal()],1);case '3'->color(colors.family[Family.NOTE.ordinal()],1);case 'W'->color(colors.family[Family.LIGHT.ordinal()],1);
                    default->filled?dark:tile;};
                double[] n=p.n;boolean plain=p.color=='D'||p.color=='E'||p.color=='C'&&filled;
                switch(p.kind){
                    case 'R' -> {begin(c,p.alpha,plain);box(n[0],n[1],n[2],n[3],n[4]);g.FSQ();}
                    case 'O' -> {begin(c,p.alpha,plain);disc(n[0],n[1],n[2]);g.FSQ();}
                    case 'K' -> {begin(c,p.alpha,plain);disc(n[0],n[1],n[2]);stroke(n[3]);}
                    case 'B' -> {begin(c,p.alpha,plain);box(n[0],n[1],n[2],n[3],n[4]);stroke(n[5]);}
                    case 'P' -> {begin(c,p.alpha,plain);path(p,0);g.FSQ();}
                    case 'S' -> {begin(c,p.alpha,plain);path(p,1);stroke(n[0]);ends(p,c,plain);}
                    default -> throw new IllegalStateException("Unknown part "+p.kind);
                }
            }
        }
        private void begin(Ieo c,double opacity,boolean plain){if(plain)start(c,opacity);else shaded(c,opacity);}
        private void path(Part p,int i){
            double[] n=p.n;
            for(char op:p.ops)switch(op){
                case 'M' -> {g.TUp(x+n[i]*u,y+n[i+1]*u);i+=2;}
                case 'L' -> {g.v33(x+n[i]*u,y+n[i+1]*u);i+=2;}
                case 'C' -> {g.v33(x+n[i]*u,y+n[i+1]*u,x+n[i+2]*u,y+n[i+3]*u,x+n[i+4]*u,y+n[i+5]*u);i+=6;}
                default -> g.zeN();
            }
        }
        /** Round ends and corners as discs: Bitwig's own setting for line ends could stay on for whatever it draws next. */
        private void ends(Part p,Ieo c,boolean plain){
            if(alpha*p.alpha<.99)return; // see-through shapes would show where they overlap
            double[] n=p.n;int i=1;
            for(char op:p.ops){
                if(op=='Z')break;
                i+=op=='C'?6:2;begin(c,p.alpha,plain);disc(n[i-2],n[i-1],n[0]/2);g.FSQ();
            }
        }
    }
}
