# Ski Coach

An Android game you can ski down a mountain in, and a coach that shows you how to ski.

![Skiing down Medvědín](docs/medvedin.jpg)

- **Ski:** 17 real runs of Špindlerův Mlýn, built from survey heights, plus three made-up ones. Race through gates or ski freely. One trip follows the link that opened in December 2026: from Medvědín to the reservoir, up the Přehradní chairlift and down from Hromovka to Svatý Petr.
- **Learn:** twelve lessons with a 3D skier. You see how to stand, where the weight goes and when to shift it, next to the usual mistakes. In four of them your thumbs become your feet and you try it yourself.

It needs Android 8 or newer. It works without internet, asks for no permissions and has no ads.

| | |
|---|---|
| ![List of runs](docs/pick-a-run.jpg) | ![Lesson on shifting weight](docs/lesson.jpg) |

## Build the app

The app is plain Java and OpenGL ES 3. It uses no Gradle and no Android Studio, only tools that Ubuntu 24.04 ships:

```
sudo apt install openjdk-21-jdk-headless aapt zipalign apksigner dalvik-exchange libandroid-23-java android-framework-res
KEY=/path/to/key.jks PASSF=/path/to/password.txt ./build_apk.sh
```

The result is `dist/SkiCoach-<version>.apk`.

**The signing key is not in this repo.** Android installs an update only if it is signed with the same key as the version already on the device. Keep the original key and its password file somewhere safe and private. Without `KEY` and `PASSF` the script looks for `skicoach.jks` and `pass.txt` in `signing/` or `../signing/`. To build a copy of your own, make a new key and uninstall the old app first:

```
mkdir -p signing && openssl rand -hex 16 > signing/pass.txt
keytool -genkeypair -keystore signing/skicoach.jks -alias ski -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Ski Coach" -storepass:file signing/pass.txt
```

For a new version, raise `versionCode` and `versionName` in `android/AndroidManifest.xml`.

## Try it on a PC

The same game code runs on Linux without a phone or a screen. This is how the pictures and checks are made.

```
sudo apt install libegl1 libgles2 libgl1-mesa-dri
tools/get_libs.sh          # downloads LWJGL into lib/
mkdir -p out && ./run.sh T6    # taps every button
```

| Check | What it does |
|---|---|
| `T2 10 26` | a test skier skis runs 10 to 26 and reports time, gates, falls and jumps |
| `T3 trip` | saves pictures of the menu and the lift ride to `out/` |
| `T5 1600 738` | start-up, picture sizes and sound |
| `T6` | taps every button in every window |
| `T8` | drawing time on each run |

## What is where

| Folder | Content |
|---|---|
| `src/core` | the game: physics (`Sim`), hills (`Hill`, `World`), drawing (`R`, `Geo`), screens (`App`, `Ui`), lessons (`Lessons`) |
| `src/android` | the Android part: window, touch, tilt, sound |
| `src/desktop` | the PC test bench |
| `assets` | 3D skier, font, shaders and the packed slopes (`spindl.bin`) |
| `geodata` | the downloaded map and height data the slopes are made from |
| `tools` | scripts that make everything in `assets` and the icon |

To make the slopes again, install `python3 -m pip install numpy scipy pillow pyarrow shapely pyproj rasterio` and run `python3 tools/spindl_data.py`. The heights in `geodata` are rounded to a centimetre, so the new file differs from the one here by a few centimetres at most. The skier comes from `tools/skier.py assets/skier.bin 1` and `tools/skier.py assets/skier_lo.bin 2` (needs `scikit-image` too).

## Where the data and the teaching come from

- **Runs, lifts, houses, roads and water:** © OpenStreetMap contributors, through Overture Maps, under the ODbL. `spindl.bin` and the files in `geodata` that come from it are under the same licence.
- **Heights and forest:** © ČÚZK, 2026, under CC BY 4.0, changed as described in [SOURCES.md](SOURCES.md).
- **Far mountains:** Copernicus GLO-30, © DLR and Airbus, provided under COPERNICUS by the European Union and ESA.
- **Lessons:** written in our own words after US, Canadian, British and Czech instructor material.

[SOURCES.md](SOURCES.md) lists the teaching sources, what on the slopes is measured and what is a guess, and how each run compares with the resort's own figures. [LICENSES.txt](LICENSES.txt) has the full credits. The app is not made or approved by the resort, and it does not replace a ski lesson on snow.
