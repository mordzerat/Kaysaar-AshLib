# AshLib

AshLib provides shared Starsector tools for interactive system maps, colony menus, ship and weapon previews, custom AI core skills and campaign events. Ashes of the Domain uses these tools in its construction and research screens.

## Installation

This update requires **AshLib 2.3.1** for Starsector 0.98.5a-RC10. It replaces `jars/ashlib.jar` and keeps your existing assets and settings.

1. Close Starsector. If needed, install [the full mod by Kaysaar](https://github.com/Kaysaar/Kaysaar-AshLib/releases/tag/2.3.1) and its dependencies, [LazyLib 3.0+](https://github.com/LazyWizard/lazylib/releases).
2. Back up `jars/ashlib.jar` outside the mod folder.
3. Extract [Kaysaar-AshLib-2.3.1-xcore.1.zip](https://github.com/mordzerat/Kaysaar-AshLib/releases/download/v2.3.1-xcore.1/Kaysaar-AshLib-2.3.1-xcore.1.zip) into the folder containing this mod’s `mod_info.json`. Allow the existing JAR to be replaced.
4. Enable the mod and its dependencies in the launcher. Enable [xCORE 1.1.0](https://github.com/mordzerat/xCORE/releases/tag/v1.1.0) for background work.

If xCORE is disabled or busy, calculations run locally. To undo the update, close Starsector and put the original JAR back.

## Command and Intel

Command loads supported tabs when you select them and keeps them available until you close the screen. Direct links from Intel still open the saved tab and section. While a screen is open, the AI core skill handler checks each panel class once for skill controls.

## System maps

AshLib reuses the points that trace orbits across maps and zoom levels. With xCORE enabled, a worker prepares these points when you open a surveyed system map. The game draws each orbit at its current position and scale.

## Development

The [release source](https://github.com/mordzerat/Kaysaar-AshLib/tree/v2.3.1-xcore.1) targets Java 17. The update was built and tested with Mikohime’s JDK 28 beta, build 29. Add `xCORE.jar` to the compile classpath alongside Starsector and the mod dependencies. Keep xCORE classes out of `ashlib.jar`. The Kotlin change was compiled with Kotlin 2.1.21 for JVM 1.8.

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
