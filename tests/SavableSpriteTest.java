import ashlib.shmo.api.general.SavableSprite;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.SettingsAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/** Simulate losing the transient sprite on a campaign save and reload. */
public final class SavableSpriteTest {
    public static void main(String[] args) throws Exception {
        var loader = Global.class.getClassLoader();
        Map<String, Object> sprite = new HashMap<>();
        Global.setSettings((SettingsAPI) Proxy.newProxyInstance(loader, new Class<?>[]{SettingsAPI.class},
                (proxy, method, values) -> {
                    if (!method.getName().equals("getSprite")) throw new AssertionError(method);
                    sprite.clear();
                    sprite.put("Texture", values[0]);
                    return Proxy.newProxyInstance(loader, new Class<?>[]{SpriteAPI.class},
                            (texture, op, p) -> {
                                if (op.getName().startsWith("set")) sprite.put(op.getName().substring(3), p[0]);
                                if (op.getReturnType() == float.class) return 1f;
                                if (op.getReturnType() == boolean.class) return false;
                                return null;
                            });
                }));
        SpriteAPI wrapped = SavableSprite.create();
        wrapped.setTexture("base");
        wrapped.setTexture("replacement");
        wrapped.setTexClamp(true);
        wrapped.setAngle(30f);
        assert sprite.get("Texture").equals("replacement") && sprite.get("TexClamp").equals(true);
        var cached = SavableSprite.class.getDeclaredField("cachedSprite");
        cached.setAccessible(true);
        cached.set(wrapped, null);
        sprite.clear();
        wrapped.bindTexture();
        assert sprite.get("Texture").equals("replacement") && sprite.get("TexClamp").equals(true);
        assert wrapped.isTexClamp() && sprite.get("Angle").equals(30f);
        ((SavableSprite) wrapped).changeSprite("fresh");
        assert !wrapped.isTexClamp() && sprite.get("Texture").equals("fresh");
        System.out.println("SavableSpriteTest passed");
    }
}
