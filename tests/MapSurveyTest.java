package ashlib.data.plugins.ui.models.resizable.map;

import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.ui.*;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.function.Function;
import org.lwjgl.util.vector.Vector2f;

/** Build two Command system maps without rendering or retaining campaign data between opens. */
public final class MapSurveyTest {
    private static <T> T mock(Class<T> type, Function<String, Object> result) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (self, method, args) -> result.apply(method.getName())));
    }

    public static void main(String[] args) {
        PositionAPI position = mock(PositionAPI.class, name -> switch (name) {
            case "getWidth", "getHeight" -> 500f;
            case "getCenterX", "getCenterY" -> 250f;
            case "getX", "getY" -> 0f;
            default -> null;
        });
        var panel = mock(CustomPanelAPI.class, name -> switch (name) {
            case "getPosition", "addComponent" -> position;
            case "createUIElement" -> mock(TooltipMakerAPI.class, method -> null);
            default -> null;
        });
        Global.setSettings(mock(SettingsAPI.class, name -> switch (name) {
            case "createCustom" -> panel;
            case "getBoolean" -> false;
            case "getColor" -> java.awt.Color.WHITE;
            case "getFloat" -> 1f;
            case "getInt" -> 1;
            case "getModManager" -> mock(ModManagerAPI.class, method -> false);
            default -> null;
        }));
        var faction = mock(FactionAPI.class, method -> java.awt.Color.WHITE);
        Global.setSector(mock(SectorAPI.class, method -> faction));
        var level = new MarketAPI.SurveyLevel[]{MarketAPI.SurveyLevel.NONE};
        var market = mock(MarketAPI.class, name -> level[0]);
        var planets = Collections.nCopies(12, mock(PlanetAPI.class, name -> switch (name) {
            case "getMarket" -> market;
            case "getLocation" -> new Vector2f();
            case "getRadius" -> 10f;
            case "isStar", "isBlackHole" -> false;
            default -> null;
        }));
        int[] scans = {0};
        var system = mock(StarSystemAPI.class, name -> switch (name) {
            case "getPlanets" -> { scans[0]++; yield planets; }
            case "getAllEntities" -> planets;
            case "isEnteredByPlayer" -> false;
            default -> List.of();
        });
        for (boolean surveyed : new boolean[]{false, true}) {
            if (surveyed) level[0] = MarketAPI.SurveyLevel.FULL;
            var map = new MapMainComponent(500, 500, system);
            var entities = map.getMapZoom().getAllEntitiesComponents();
            assert entities.size() == planets.size();
            for (var entity : entities) assert ((PlanetRenderResizableComponent) entity).discovered == surveyed;
        }
        assert scans[0] == 2 : "survey once per map, got " + scans[0];
        System.out.println("MapSurveyTest passed");
    }
}
