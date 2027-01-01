# AshLib

**Unofficial fork** maintained by [mordzerat](https://github.com/mordzerat/Kaysaar-AshLib). Original mod by [Kaysaar](https://github.com/Kaysaar/Kaysaar-AshLib).

Shared Starsector tools for system maps, campaign tabs, colony menus, ship previews and AI core skills.

[Download 2.3.4](https://github.com/mordzerat/Kaysaar-AshLib/releases/tag/v2.3.4) · [SHA-256](https://github.com/mordzerat/Kaysaar-AshLib/releases/download/v2.3.4/SHA256SUMS.txt) · Starsector 0.98.5a-RC10

## Installation

1. Close Starsector and move any previous copy of AshLib out of `mods`.
2. Extract [Ashlib_.zip](https://github.com/mordzerat/Kaysaar-AshLib/releases/download/v2.3.4/Ashlib_.zip) into `mods`. Check that `mod_info.json` and `jars/ashlib.jar` are inside the same mod folder.
3. Install [LazyLib 3.0+](https://github.com/LazyWizard/lazylib/releases). Enable the mod and its dependencies in the launcher.

To use additional CPU cores, enable [xCORE](https://github.com/mordzerat/xCORE/releases/latest) 2.2.6 or newer (requires Java 28). Calculations run locally when xCORE is unavailable.

## Features

### Command and Intel

Opening Intel with the AI core skill handler enabled no longer triggers the script reflection error from 2.3.2.

Command reuses button lookups and loads supported tabs on first selection. Direct links from Intel still open the saved tab and section. The AI core skill handler reuses panel checks until the screen changes.

### System maps

AshLib checks survey status once per system map and reuses orbit points across maps and zoom levels. With xCORE enabled, a worker prepares those points for surveyed systems. The game draws each orbit at its current position and scale.

## Verification

Run `python tools/verify.py` with Python 3.9 or later to check the manifest, version links and runtime JAR. To check a release, download the ZIP and `SHA256SUMS.txt` into the same folder and pass the ZIP path as the final argument.

## Development

The release was compiled with Mikohime’s JDK 28 beta, build 29, targeting Java 17.

Add Starsector, the mod dependencies and `xCORE.jar` to the compile classpath. Keep xCORE classes out of the mod JAR. The Kotlin sources use Kotlin 2.1.21 with JVM target 1.8.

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

Work on `main` in [this fork](https://github.com/mordzerat/Kaysaar-AshLib). Keep upstream read-only. Never submit pull requests to the original AoTD repositories or companion libraries.
