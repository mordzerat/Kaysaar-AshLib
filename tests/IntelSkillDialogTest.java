import com.fs.starfarer.api.ui.UIComponentAPI;
import java.lang.reflect.Proxy;
import java.net.URLClassLoader;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;

/** Run with the game API, runtime and LazyLib on the classpath, passing the AshLib JAR as argument. */
public final class IntelSkillDialogTest {
    public interface Skills { int getNumSkills(); }
    public interface NonSkill { String getNumSkills(); }

    private static Object panel(Class<?>... interfaces) {
        return Proxy.newProxyInstance(IntelSkillDialogTest.class.getClassLoader(), interfaces,
                (proxy, method, args) -> { throw new AssertionError("Panel method called: " + method); });
    }

    public static void main(String[] args) throws Exception {
        // Model the RC10 script restriction without starting the campaign engine.
        var scripts = new ClassLoader(IntelSkillDialogTest.class.getClassLoader()) {
            @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if (name.startsWith("java.lang.reflect.")) throw new SecurityException(name);
                return super.loadClass(name, resolve);
            }
        };
        var location = Path.of(args[0]).toUri().toURL();
        try (var mod = new URLClassLoader(new URL[]{location}, scripts)) {
            Class<?> type = mod.loadClass("ashlib.data.scripts.AshReplaceAISkills");
            if (type.getClassLoader() != mod) throw new AssertionError("Keep AshLib off the test classpath");
            var script = type.getConstructor().newInstance();
            var scan = type.getDeclaredMethod("findSkillDialog", List.class);
            scan.setAccessible(true);
            var intel = panel(UIComponentAPI.class);
            var other = panel(UIComponentAPI.class, NonSkill.class);
            var first = panel(UIComponentAPI.class, Skills.class);
            var second = panel(UIComponentAPI.class, Skills.class);
            assert scan.invoke(script, List.of(intel)) == null;
            assert scan.invoke(script, List.of(other, first)) == first;
            assert scan.invoke(script, List.of(intel, second)) == second;
            assert scan.invoke(script, List.of()) == null;
            System.out.println("PASS Intel and skill panel detection with reflection classes blocked");
        }
    }
}
