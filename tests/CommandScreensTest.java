package ashlib.data.plugins.coreui;

import ashlib.data.scripts.AshReplaceAISkills;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.SettingsAPI;
import com.fs.starfarer.api.SoundPlayerAPI;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.listeners.ListenerManagerAPI;
import com.fs.starfarer.api.ui.*;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.function.BiFunction;

/** Exercise the real paused-frame handlers against small in-memory panels. Run with -ea. */
public final class CommandScreensTest {
    public interface Campaign extends CampaignUIAPI { CoreUIAPI getCore(); }
    public interface Core extends CoreUIAPI {
        UIPanelAPI getCurrentTab();
        List<UIComponentAPI> getChildrenCopy();
    }
    public interface Tab extends UIPanelAPI {
        Map<ButtonAPI, Object> getButtonToTab();
        List<UIComponentAPI> getChildrenCopy();
    }
    public interface Skills extends UIComponentAPI { int getNumSkills(); }

    private static <T> T mock(Class<T> type, BiFunction<String, Object[], Object> body) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (self, method, args) -> switch (method.getName()) {
                    case "equals" -> self == args[0];
                    case "hashCode" -> System.identityHashCode(self);
                    case "toString" -> type.getSimpleName();
                    default -> body.apply(method.getName(), args);
                }));
    }

    private static ButtonAPI button(String text) {
        var position = mock(PositionAPI.class, (method, args) -> method.equals("getWidth") ? 100f : null);
        boolean[] checked = {false};
        return mock(ButtonAPI.class, (method, args) -> switch (method) {
            case "getText" -> text;
            case "getPosition" -> position;
            case "isChecked" -> checked[0];
            case "setChecked" -> { checked[0] = (boolean) args[0]; yield null; }
            case "isHighlighted" -> text.equals("Income");
            case "isEnabled" -> true;
            default -> null;
        });
    }

    static class Listener implements CommandTabListener {
        final String name;
        int initialized, recalculated, refreshed, cleared, sounds;
        Object argument;
        String state;
        Listener(String name) { this.name = name; }
        public String getNameForTab() { return name; }
        public String getButtonToReplace() { return null; }
        public String getButtonToBePlacedNear() { return null; }
        public TooltipMakerAPI.TooltipCreator getTooltipCreatorForButton() { return null; }
        public float getWidthOfButton() { return 100; }
        public int getKeyBind() { return 0; }
        public int getOrder() { return 0; }
        public boolean shouldButtonBeEnabled() { return true; }
        public void performRecalculations(UIComponentAPI panel) { recalculated++; }
        public void performRefresh(ButtonAPI button) { refreshed++; }
        public CommandUIPlugin createPlugin() {
            return new CommandUIPlugin(100, 100) {
                public void init(String tab, Object parent) { initialized++; state = tab; }
                public void init(String tab, Object parent, Object data) { argument = data; init(tab, parent); }
                public void clearUI(boolean music) { cleared++; }
                public boolean doesPlayCustomSoundWhenEnteredEntireTab() { return true; }
                public void playSound(Object data) { sounds++; }
            };
        }
    }

    static final class Deferred extends Listener {
        Deferred(String name) { super(name); }
        public boolean deferInitialization() { return true; }
    }

    private static CoreUITabId screen = CoreUITabId.OUTPOSTS;
    private static int tabCopies, coreCopies;

    public static void main(String[] args) {
        var legacy = new Listener("Legacy");
        var research = new Deferred("Research");
        var domain = new Deferred("Domain");
        var unused = new Deferred("Unused");
        var listeners = List.of(legacy, research, domain, unused);
        var income = button("Income");
        var researchButton = button("Research");
        var domainButton = button("Domain");
        var children = new ArrayList<UIComponentAPI>(List.of(income, researchButton, domainButton,
                button("Legacy"), button("Unused")));
        var vanilla = new HashMap<ButtonAPI, Object>();
        vanilla.put(income, mock(UIPanelAPI.class, (method, values) -> null));
        var tab = mock(Tab.class, (method, values) -> switch (method) {
            case "getButtonToTab" -> vanilla;
            case "getChildrenCopy" -> { tabCopies++; yield new ArrayList<>(children); }
            case "removeComponent" -> { children.remove(values[0]); yield null; }
            case "addComponent" -> { children.add((UIComponentAPI) values[0]); yield null; }
            default -> throw new AssertionError(method);
        });
        var panels = new ArrayList<UIComponentAPI>();
        var core = mock(Core.class, (method, values) -> switch (method) {
            case "getCurrentTab" -> tab;
            case "getChildrenCopy" -> { coreCopies++; yield new ArrayList<>(panels); }
            default -> throw new AssertionError(method);
        });
        var ui = mock(Campaign.class, (method, values) -> switch (method) {
            case "getCurrentCoreTab" -> screen;
            case "getCore" -> core;
            case "getCurrentInteractionDialog" -> null;
            default -> throw new AssertionError(method);
        });
        var manager = mock(ListenerManagerAPI.class, (method, values) -> listeners);
        var data = new HashMap<String, Object>();
        Global.setSector(mock(SectorAPI.class, (method, values) -> switch (method) {
            case "getCampaignUI" -> ui;
            case "getPersistentData" -> data;
            case "getListenerManager" -> manager;
            default -> throw new AssertionError(method);
        }));
        Global.setSoundPlayer(mock(SoundPlayerAPI.class, (method, values) -> null));
        Global.setSettings(mock(SettingsAPI.class, (method, values) -> {
            if (!method.equals("createCustom")) throw new AssertionError(method);
            return mock(CustomPanelAPI.class, (name, params) -> name.equals("getPlugin") ? values[2] : null);
        }));

        var tracker = new CommandTabTracker();
        new CommandTabInterceptor().reportAboutToOpenCoreTab(screen, new CommandCustomData("research", "projects"));
        tracker.advance(0); // Opening signal clears the previous screen before it is replaced.
        assert research.initialized == 0;
        tracker.advance(0);
        assert tracker.currentTab == researchButton && research.initialized == 1 && research.sounds == 1;
        assert research.state.equals("projects") && legacy.initialized == 1;
        assert domain.initialized == 0 && unused.initialized == 0;
        assert listeners.stream().allMatch(l -> l.recalculated == 1 && l.refreshed == 1);
        int initial = tabCopies;
        for (int i = 0; i < 20; i++) tracker.advance(0);
        assert tabCopies == initial + 20 : "one command panel scan per frame";
        for (var target : List.of(domainButton, researchButton, domainButton)) {
            target.setChecked(true);
            tracker.advance(0);
            tracker.advance(0);
            assert tracker.currentTab == target && children.contains(tracker.panelMap.get(target));
        }
        assert domain.initialized == 1 && research.initialized == 1;
        assert listeners.stream().allMatch(l -> l.recalculated == 1 && l.refreshed == 4);

        screen = CoreUITabId.INTEL;
        tracker.advance(0);
        assert research.cleared == 1 && domain.cleared == 1 && legacy.cleared == 1 && unused.cleared == 0;
        var skills = new AshReplaceAISkills();
        for (int i = 0; i < 20; i++) skills.advance(0);
        assert coreCopies == 20 : "one Intel panel scan per frame";
        // Exercise the class cache separately from the game's obfuscated captain picker.
        panels.addAll(Collections.nCopies(32, tab));
        assert skills.findSkillDialog() == null;
        var dialog = mock(Skills.class, (method, values) -> null);
        panels.add(dialog);
        assert skills.findSkillDialog() == dialog;
        panels.remove(dialog);
        assert skills.findSkillDialog() == null;

        screen = CoreUITabId.OUTPOSTS;
        CommandTabTracker.commandUiPluginArgument = new Object();
        tracker.advance(0);
        assert tracker.currentTab == domainButton;
        assert listeners.stream().allMatch(l -> l.argument == CommandTabTracker.commandUiPluginArgument);
        System.out.println("CommandScreensTest passed");
    }
}
