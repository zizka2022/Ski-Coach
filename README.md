# Ski Coach

An Android game you can ski down a mountain in, and a coach that shows you how to ski.

![Skiing down Medvědín](docs/medvedin.jpg)

- **One path through the game:** the start screen shows your next step. A map shows all seven, from the first turns to the big trip with the party, and each step opens the next. Free skiing and all lessons are one tap away at any time.
- **Ski:** 17 real runs of Špindlerův Mlýn, built from survey heights, plus three made-up ones. Race through gates, ski freely or follow the coach. One trip follows the link that opened in December 2026: from Medvědín to the reservoir, up the Přehradní chairlift and down from Hromovka to Svatý Petr.
- **Feel every turn:** hold a side and the ski bends. Let go when the arc turns gold, and it throws you into the next turn, faster than before. Let go too soon and nothing comes back. Hold on too long and the skis slide away and brake. Good moves in a row make each one stronger, and you feel it in the picture, in the sound and in your hands.
- **Carve or skid:** keep your thumb still and the skis cut two thin lines, quiet and fast. Pull it down while you hold and your legs push the tails round: the skis brush a wide band, spray and slow you. Both are right, each in its place. A bar shows how much of each turn was cut and how much was brushed.
- **Ski round the brushes:** short red and blue brushes stand at the insides of the turns on every run, as in a ski club's training. Dots show how many of a set you have rounded, and the game keeps your best for each run.
- **A hill that answers:** jump from the bumps between the blue flags or soak them up, land with soft legs, glide over the ice, skate left and right on the flat.
- **Wobble, save it or fall:** hold a hard turn too long or land badly and you lose balance. You see it coming, and the right move saves you. If not, you slide, sit down or roll over, a ski may come off, and you get up again in seconds. The game tells you why you fell and shows it again after the run.
- **Challenge, turn shape is your brake:** ten turns on a steep part of a run, with no brake. Hold each turn until the skis point across the hill and you are slow again, then let go. Bronze, silver and gold ask for 45, 40 and 35 km/h. Afterwards you see the speed you ended each turn with. It works on 16 runs.
- **Challenge, stand on the outside ski:** your thumbs are your feet. To turn left you stand on the right ski, and you follow the coach's blue line. Get nearly all your weight there and the inside ski comes off the snow. Bronze, silver and gold ask for 75, 83 and 90 percent. You get the best medal your turns were good enough for, and a medal in one challenge opens the next.
- **Challenge, read the snow:** rows of soft, heavy snow leave one gap, and some rows are ice from side to side. Look ahead, ski through the gap, and let go to glide over the ice. For silver and gold the labels go away and the gaps get smaller.
- **Challenge, soft legs over the bumps:** you see your skier from the side. Press when a bump lifts the skis and the knees fold, let go behind it and they stretch. The skis go up and down, and the helmet stays on its line.
- **Challenge, share the slope:** leave room for the skier ahead and for people who stand there, go slow in the crowd, stop at the side, and look up the hill before you go on. The ten slope rules are one tap away.
- **With coach:** the coach skis ahead of you down any run, carves where it is wide and skids where it is steep, narrow or icy, and says which. A blue line shows the turns, thin for a carve and wide for a skid, and a yellow mark shows each place to change sides.
- **Watch your turns:** after a run you see your own fall, one of your carves and one of your skids again, slowly and from any side, with the same arrows as in the lessons.
- **Someone to chase:** in a race you ski against your own best run, or against your usual pace on a run you have not raced yet.
- **Live weather:** the Špindlerův Mlýn runs show the sun, clouds, snowfall, fog and wind there now, and the time of day. One tap on **Pick a run** gives you a clear sky instead.
- **A party on the roof:** in the afternoons a DJ plays on the terrace in Svatý Petr and people dance in their ski boots. You hear the bass from up the slope and the tune when you get down. After a run that ends there, go up and dance with them. One switch in Settings turns the music off.
- **Real winter birds:** you hear only birds that live in the Krkonoše, each in its own forest, month and weather. [SOURCES.md](SOURCES.md) lists them with their sources.
- **Real physics:** turns, edge grip, glide, air drag and stopping follow published measurements. [SOURCES.md](SOURCES.md) shows the figures.
- **Learn:** twelve lessons with a 3D skier. You see how to stand, where the weight goes and when to shift it, next to the usual mistakes. After five of them you try it yourself: in four your thumbs become your feet, and in one the coach calls a carve or a skid.

![The path: seven steps from the first turns to the big trip](docs/path.jpg)

![Soft legs: the skis follow the bump, the helmet stays on the line](docs/soft-legs.jpg)

![The challenge: the turn is the brake, and the report shows how slow each one ended](docs/challenge.jpg)

![Dancing on the terrace in Svatý Petr](docs/party.jpg)

![The lesson on carving and skidding](docs/carve-and-skid.jpg)

You may use, change and share Ski Coach for free, but not commercially: see [Licence](#licence).

## Install it on a Samsung tablet or phone

**[Download the newest version](https://github.com/zizka2022/Ski-Coach/raw/main/download/SkiCoach.apk)** (version 1.28, about 13 MB, for Android 8 or newer)

1. Open this page on the tablet and tap the link above. If the browser warns about the file type, tap **Download anyway**.
2. Open the downloaded file. Find it in **My Files > Downloads** if it does not open by itself.
3. If Android asks, allow your browser or My Files to install apps, then go back and tap **Install**.
4. Open **Ski Coach** and hold the tablet sideways.

If the tablet refuses to install it:

- **Auto Blocker:** newer Samsung tablets block apps from outside the shops. Turn it off in **Settings > Security and privacy > Auto Blocker**, install the app, then turn it on again.
- **A child's account:** Family Link can block these installs. A parent allows it in the Family Link app.
- **Play Protect** may say it does not know the app. Choose to install it anyway if you trust this page.

To update, download the newest version again and install it over the old one. Best times and settings stay.

The app works without internet and has no ads. It never asks you for a permission. It can make the phone vibrate, and a switch in **Settings** turns that off. It goes online for one thing only: to read the weather in Špindlerův Mlýn. If a tablet is slow, the app makes the picture simpler by itself.

| | |
|---|---|
| ![List of runs](docs/pick-a-run.jpg) | ![Lesson on parallel turns](docs/lesson.jpg) |
| ![Following the coach down Hromovka](docs/with-coach.jpg) | ![Watching your own turn again](docs/watch.jpg) |
| ![Start screen with Špindlerův Mlýn in the valley](docs/start.jpg) | ![Riding the Přehradní chairlift](docs/chairlift.jpg) |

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

For a new version, raise `versionCode` and `versionName` in `android/AndroidManifest.xml`, then copy the result to `download/SkiCoach.apk`.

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
| `T9` | the weather feed, with refusals and no connection. Add a file with a saved answer to test that too |
| `T29 10 free 10 out` | a test player skis run 14 by touch, freely (or `race`, or `coach`), and reports quiet stretches, crashes and close skiers |
| `T38` | records the line in `assets/pace.bin` that you chase in a race |
| `T39 18 coach out` | skis run 2 with the coach, then saves pictures of the report and of every step of Watch your turns. `race` and `free` work too |
| `T41` | measures the lines of the coach and of the skier you chase on every run: no zigzags, no turns too tight, no jerks, clear of lift towers |
| `T42 18` | five kinds of player ski run 2: good, average, sloppy, straight down and hands off. Shows how much a good turn is worth |
| `T43` | goes round the brushes on every run and counts them |
| `T44` | changes sides where the coach does on every run, and checks that the game calls it the right moment |
| `T45` | skiers rush at buildings, walls, fences and cars at both ends of every run: nobody gets in, nobody gets stuck, and the way stays open |
| `T47` | lets seven kinds of players lose balance, save it and fall, and watches every kind of fall: it stops, the skier gets up, the body never jumps or sinks into the snow |
| `T48` | the party: when it is on, nobody jerks or stands in the floor, and the dancers keep to the beat of the music |
| `T49 18 18` | the challenge on run 2, or on every run without numbers: players who finish their turns win medals, those who let go early, go straight or never change sides don't |
| `T50 20 20 show` | the challenge on the outside ski, on run 4 or on every run without numbers: quick, slow and late players, both feet down, the wrong foot and no foot |
| `T51 24 24 show` | reading the snow, on run 7 or on every run without numbers: players who look far ahead, late or not at all, and one who turns on the ice |
| `T53 13 13 show` | soft legs, on run 15 or on every run without numbers: bending at the right moment, too early, too late, always and never. Checks that the slope is exactly as before afterwards |
| `T54 19 19 show` | sharing the slope, on run 3 or on every run without numbers: considerate players, and ones who pass too close, go too fast or start without looking |
| `T52` | goes the whole path with taps, from the first start to the trip, and checks that times and medals from earlier versions count |
| `T46` | skis the same slopes with carves, steered turns and skids, and checks that speed, slide and edge tell them apart and that the thumb is read right on phones and tablets |
| `T37` | which birds may call where, when and in what weather. `T37 slopes` goes along every run |
| `T20` | turn radius, forces, glide and stopping on an even slope. `T20 crowd` checks the other skiers |

Three settings help: `SIZE=1920x1200` tries another screen, `WXFILE=answer.json` uses a saved answer of the weather service, and `WX=75,100,900,-4,30,1@1798714800` sets the weather (code, cloud, visibility, temperature, wind, daylight, time).

## What is where

| Folder | Content |
|---|---|
| `src/core` | the game: physics (`Sim`), hills (`Hill`, `World`), drawing (`R`, `Geo`), screens (`App`, `Ui`), lessons (`Lessons`), the coach who skis ahead (`Lead`), the one you chase (`Pace`), your own turns again (`Review`), how a move feels (`Feel`), the thumb that carves or skids (`Pull`), the practice for both (`Both`), the brushes (`Brush`), the challenges (`Quest`, `QShape`, `QOuter`, `QSnow`, `QSoft`, `QRules`), the path through the game (`Path`), what nobody can ski through (`Solid`) |
| `src/android` | the Android part: window, touch, tilt, sound |
| `src/desktop` | the PC test bench |
| `assets` | 3D skier, font, shaders, sounds, the dance track (`party.bin`) and the packed slopes (`spindl.bin`) |
| `geodata` | the downloaded map and height data the slopes are made from |
| `download` | the newest app, ready to install |
| `tools` | scripts that make everything in `assets` and the icon |

To make the slopes again, install `python3 -m pip install numpy scipy pillow pyarrow shapely pyproj rasterio` and run `python3 tools/spindl_data.py` for the ground, runs and forest, then `python3 tools/town_data.py` for the houses. The heights in `geodata` are rounded to a centimetre, so the new file differs from the one here by a few centimetres at most. The skier comes from `tools/skier.py assets/skier.bin 1` and `tools/skier.py assets/skier_lo.bin 2` (needs `scikit-image` too).

## Where the data and the teaching come from

[SOURCES.md](SOURCES.md) lists the teaching sources, what on the slopes is measured and what is a guess, and how each run compares with the resort's own figures. The lessons are in our own words, after US, Canadian, British and Czech instructor material. The app is not made or approved by the resort, and it does not replace a ski lesson on snow.

## Licence

**You may not use Ski Coach commercially.** Our own work, which is the code, 3D models, lesson texts and pictures, is under the [PolyForm Noncommercial License 1.0.0](LICENSE.md). You may use it, change it and share it for any noncommercial purpose.

These parts come from others and keep their own licences instead:

| Files | From | Licence |
|---|---|---|
| `assets/spindl.bin`, `geodata/*.parquet` | © OpenStreetMap contributors, through Overture Maps, with some houses from Microsoft and Esri | ODbL 1.0 (three Esri houses: CC BY 4.0) |
| `geodata/heights.npz` | © ČÚZK, 2026, changed as described in LICENSES.txt | CC BY 4.0 |
| `geodata/glo_wide.npz` | Copernicus WorldDEM-30, © DLR e.V. and © Airbus Defence and Space GmbH, provided under COPERNICUS by the European Union and ESA | Copernicus DEM licence |
| Weather shown in the app | [Open-Meteo.com](https://open-meteo.com), loaded while you play | CC BY 4.0, free for noncommercial use |
| `assets/sound.bin` | Field recordings from freesound.org by Nox_Sound, guyburns, nome_diva, andriiperevodchyk, kyles, Elements-Library, papimre, listed in SOURCES.md | CC0 1.0 |
| Bird calls in `assets/sound.bin` | Recordings from freesound.org by goran1709, aldeainvisible, acclivity, reinsamba, YleArkisto, klankbeeld, Walking.With.Microphones, inspire153, cut as described in SOURCES.md | CC BY 3.0 and 4.0, CC0 1.0. The goldcrest: CC BY-NC 4.0, noncommercial only |
| `assets/font.bin` | Inter font, © The Inter Project Authors | SIL OFL 1.1 |

[LICENSES.txt](LICENSES.txt) has the full credits and is also inside the app.
