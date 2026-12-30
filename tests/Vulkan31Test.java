import dev.dreirox.glass.*;
import java.lang.reflect.*;
import java.nio.file.*;
public class Vulkan31Test{
 static void check(boolean ok,String s){if(!ok)throw new AssertionError("Beta 3.1 "+s);}
 public static void main(String[] a)throws Exception{
  Path f=Path.of(System.getenv("LOCALAPPDATA"),"Bitwig Studio","graphics-backend");Files.createDirectories(f.getParent());Files.writeString(f,"skia-vulkan\n");
  check(GlassState.vulkan()&&GlassState.backdropLabel().contains("needs Direct3D"),"Vulkan is explained");
  Method m=GlassState.class.getDeclaredMethod("readsVulkan");m.setAccessible(true);
  Files.writeString(f,"skia-direct3d");check(!(Boolean)m.invoke(null),"Direct3D");Files.delete(f);check(!(Boolean)m.invoke(null),"Bitwig's default");
  System.out.println("Beta 3.1 checks passed: 3");
 }
}
