import dev.dreirox.glass.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
public class Rc18Test {
 static int n;
 static void check(boolean ok,String what){if(!ok)throw new AssertionError("RC18 "+what); n++;}
 public static void main(String[] a)throws Exception{
  Path dir=Path.of(System.getenv("LOCALAPPDATA"),"Bitwig Studio","Liquid Glass"),log=dir.resolve("dreirox-liquid-glass.log");
  Files.deleteIfExists(log);
  check(!GlassState.detailedLog(),"quiet by default");
  GlassState.log("Interface chrome status candidate: theme=Grey 3");GlassState.once("k1","Device face trace");
  check(!Files.exists(log),"no file without a problem");
  GlassState.log("Glass path fill failed: x");GlassState.once("k2","Button text fallback: java.lang.RuntimeException");GlassState.once("k2","Button text fallback: again");
  check(Files.readAllLines(log).size()==2,"problems are kept once");
  GlassState.detailedLog(true);GlassState.log("Interface chrome status candidate: theme=Grey 3");
  check(Files.readString(log).contains("chrome status")&&Files.readString(dir.resolve("dreirox-liquid-glass-detailed-log.txt")).trim().equals("1"),"detailed on");
  GlassState.detailedLog(false);long size=Files.size(log);GlassState.log("Another trace");check(Files.size(log)==size,"detailed off");
  Files.write(log,new byte[3_000_000]);GlassState.log("Something failed");check(Files.size(log)<1000,"size limit");
  // Every message written from a catch block has to count as a problem.
  String src=System.getProperty("glass.src");int seen=0;
  try(var files=Files.walk(Path.of(src))){for(Path f:files.filter(p->p.toString().endsWith(".java")).toList()){
   for(String line:Files.readAllLines(f))for(int at=line.indexOf("catch(");at>=0;at=line.indexOf("catch(",at+1)){
    int next=line.indexOf("catch(",at+1);
    Matcher m=Pattern.compile("\\b(once|log)\\((.*)").matcher(next<0?line.substring(at):line.substring(at,next));
    if(m.find()){seen++;check(GlassState.isProblem(m.group(2).replace("e.toString()","java.lang.RuntimeException")),f.getFileName()+": "+m.group(2));}
   }
  }}
  check(seen>=75,"catch blocks found "+seen);
  System.out.println("RC18 checks passed: "+n);
 }
}
