# AshLib

AshLib provides shared Starsector tools for interactive system maps, colony menus, ship and weapon previews, custom AI core skills and campaign events. Ashes of the Domain uses these tools in its construction and research screens.

## Installation

1. Install [LazyLib](https://github.com/LazyWizard/lazylib/releases) 3.0 or newer.
2. Extract the AshLib release archive into Starsector's `mods` directory. The AshLib folder should contain `mod_info.json` and `jars/ashlib.jar`.
3. Enable both libraries and the mods that use them in the launcher.

## System maps

AshLib reuses the points that trace planetary orbits across maps and zoom levels. With [xCORE](https://github.com/mordzerat/xCORE) 1.1.0 enabled, a background worker prepares these points when you open a surveyed system map. The game draws each orbit at its current position and scale.

xCORE is optional. If the worker is unavailable or the map needs a shape immediately, AshLib calculates that shape locally and caches it.

## Command and Intel

Command can open without building every hidden mod tab. Tabs that opt in load on first selection and stay available until Command closes. Direct links from Intel still open the saved tab and section. While a screen is open, the AI core skill handler checks each panel class once for skill controls and uses the current panels each frame.

## Development

Use JDK 17 with the project's Starsector, Kotlin, LazyLib and Vaults of Knowledge libraries. Add xCORE's `jars/xCORE.jar` as a compile-only library. Keep xCORE classes out of the AshLib JAR.

To defer a Command tab, return `true` from `CommandTabListener.deferInitialization()`. Move work required on every Command open into `performRecalculations`. AshLib calls `init` and `clearUI` only for constructed plugins. Launches with custom arguments still initialize all plugins immediately.

The standalone geometry check runs with or without xCORE at runtime. Set `XCORE_JAR` to the path of the xCORE JAR and run these commands from the project root in a POSIX shell.

```sh
javac --release 17 -cp "$XCORE_JAR" -d out/test \
  src/ashlib/data/plugins/ui/models/resizable/map/OrbitGeometry.java tests/OrbitGeometryTest.java
java -cp out/test ashlib.data.plugins.ui.models.resizable.map.OrbitGeometryTest
java -cp "out/test:$XCORE_JAR" ashlib.data.plugins.ui.models.resizable.map.OrbitGeometryTest
```

To check tab switching, saved selections and Intel dialog detection, set `ASHLIB_CP` to the built AshLib JAR, Starsector core libraries and Kotlin runtime joined with your platform's classpath separator.

```sh
javac --release 17 -cp "$ASHLIB_CP" -d out/test tests/CommandScreensTest.java
java -ea -cp "out/test:$ASHLIB_CP" ashlib.data.plugins.coreui.CommandScreensTest
```
