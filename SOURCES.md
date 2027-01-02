# What the lessons rest on
Read December 30, 2026. The lesson texts are our own words.
- US instructors (PSIA-AASI fundamentals and performance guide, regional certification guides): balance over the whole foot, weight to the outside ski, tip with legs, turn legs under a calm upper body. Used in lessons 1, 4, 5, 7, 8, 9, 10, 12.
- Canadian instructors (CSIA skills sheets): stance, shins touch the boots without pressing, back and shins at a similar angle, hands ahead. Lessons 1, 7, 8.
- British instructors (BASI central theme, UK snowsport manual): gliding wedge, wedge turns, stretch the new outside leg, wedge to parallel. Lessons 2, 3, 6.
- Czech instructors (APUL blue progression 2023, Ski Fanatic manual 2021, Charles University FTVS textbook): wedge turns by weight, soften the inside leg, swap weight like pedals. Lessons 2, 3, 5, 6.
- FIS rules of conduct: Rules of the slope.
# Where the sources disagree
1. Weight on the whole foot (PSIA, BASI, Ski Fanatic) or on the front of the foot (FTVS). The app teaches the whole foot.
2. Rise to start a turn (FTVS, older teaching) or swap weight like pedals with little rise (PSIA, APUL, Ski Fanatic). The app teaches the swap.
3. Press the shins into the boots or only keep them touching (CSIA). The app teaches touching.
# Špindlerův Mlýn (version 1.2)
Figures as checked December 30, 2026. tools/spindl_data.py turns the downloads into assets/spindl.bin; tools/cuzk.py fetches the heights from ags.cuzk.gov.cz.
- Measured: ground (laser survey 2009 to 2013, 2 m), forest edges, tree heights and house heights (surface model from recent aerial photos), run lines, lifts, houses, roads and water (OpenStreetMap). Run widths are read from the cleared strip in the surface model.
- Our own: the last part of Lesní (15) and Přehradní (1), set in the middle of the cleared strip and graded because the survey is older than these runs; the look and width of the two bridges; single trees; the look of houses, stations, restaurants and lifts (modelled by hand to resemble the real ones, nothing copied from photos); gates; sun and weather.
- Snow surface: every run is smoothed along its line, as a snow groomer would, so road crossings can be skied.
- Compared with the resort's table (Nov 21, 2026), length and drop, ours / resort: 14 Červená 2284/488 vs 2300/488; 12 Černá 1123/294 vs 1000/280; 13 Tréninková 1042/203 vs 1100/203; 15 Lesní 1833/262 vs 1900/250; 16 Mísečky Turistická 1452/245 vs 1350/240; 18 Vrcholová 2112/194 vs 2100/255; 19 Vodovodní cesta 2674/295 vs 2700/245; 1 Přehradní 1599/343 vs 1750/355; 2 Hromovka I 1447/337 vs 1540/340; 3 Hromovka II 1562/329 vs 1500/340; 4 Turistická 2728/440 vs 2700/450; 5 Červená FIS 1845/438 vs 1950/450; 6 FIS World Cup 1543/425 vs 1375/450; 6a Hřiště 755/191 vs 690/190; 7 Stoh 1106/388 vs 1122/407; 20 Labská 1523/323 vs 1770/310; 21 Davidovky 1349/204 vs 1500/200.
- Not included: 5a, 6b, 9, 10, 11, 17.
- Link Medvědín to Hromovka: opened December 12, 2026, one way this winter. Leg 1 Červená and Lesní over the road bridge to terminal P1, the Přehradní chairlift (1,420 m, 701 to 1,037 m), leg 2 from Hromovka down to Svatý Petr.
- ČÚZK terms page (stored copy of Dec 28, 2026): open data under CC BY 4.0, credit as "ČÚZK, [year]" with a note on changes. The page does not name the DMR 5G and DMP sets one by one.
# Sounds (version 1.7)
Field recordings from freesound.org, each marked Creative Commons 0 on its own page when read on December 30, 2026 (the birds since 1.20 have their own licences). Cut from the public previews by tools/sounds.py: high-passed, evened out, brought to one loudness, the motor hum taken out of the lift, never sped up or slowed down.
- Gliding, carving and skidding on snow: "Snowboard_Sequence_Mono.wav" by Nox_Sound, https://freesound.org/s/667729/, CC0 1.0
- Wind: "Wind during snow storm #1.m4a" by guyburns, https://freesound.org/s/473815/, CC0 1.0
- Chairlift: "Chairlift_1.wav" by nome_diva, https://freesound.org/s/585385/, CC0 1.0
- Chair passing a tower: "Passing Chairlift Tower" by andriiperevodchyk, https://freesound.org/s/519459/, CC0 1.0
- People at the stations: "outdoor community festival crowd ... calm murmur.wav" by kyles, https://freesound.org/s/405308/, CC0 1.0
- Birds: replaced in version 1.20, see "Birds" below
- Landings and falls: "Hard Impact on Snow" by Elements-Library, https://freesound.org/s/683789/, CC0 1.0
- Poles, gates and buttons: "Footsteps in Snow" by papimre, https://freesound.org/s/842972/, CC0 1.0
- Only measured, not in the app: the balance of deep and bright sound of skis going past, used to tint the snowboard recording: "Ski passby" by cribbler, https://freesound.org/s/592379/, CC0 1.0; "skyiing.wav" by 13FPanska_Marval_Lukas, https://freesound.org/s/379331/, CC0 1.0; "skiing and snowboarding" by Selector, https://freesound.org/s/680075/, CC0 1.0.
# Buildings at the tops and bottoms of the runs (version 1.8)
Modelled by hand after looking at public photos in Google Maps (Street View and satellite view) on December 30, 2026. No picture, texture or 3D model from there is in the app or in this project. Outlines come from OpenStreetMap, heights from the surface model above.
- Medvědín summit restaurant and lift station: view near 50.7412, 15.5830 (2016) and a place photo of April 2026. The front follows the newer look with larch slats and slate-grey roof edges.
- Medvědín valley station and igloo bar: views near 50.7332, 15.6069 (2014) and 50.7343, 15.6069 (2022).
- Hromovka lift, gates and shop: view near 50.7242, 15.6003 (2014).
- Svatý Petr: rebuilt in version 1.15 after our own photos and videos, which are not in this project. They show the lift station, the hall, the ski shop, the terrace, restaurant Stadion, the service hut and the lower station of the lift Svatý Petr - černá. Positions were found by matching the views with the outlines in OpenStreetMap. Company names on the signs are left out or replaced with plain words.
- Woods, fog and snow at Svatý Petr (version 1.16): after the same photos. Spruces now reach up to 24 m where the survey shows tall trees. A cloud on the tops, fog in the valley, bare or white boughs and slush by the lifts follow the weather answer for the two heights; where exactly the cloud begins, and how fast boughs lose their snow, is our own guess.
- Na Pláni: view near 50.7080, 15.6163 (2014).
- The back of the lift station and of the hall in Svatý Petr (version 1.17): looked at in Google Street View from the road above (May 2024 and July 2025) and in Google's aerial view, and at the lift page of skiresort.com for the steelwork in front of the station. From the road one sees a wall of grey sheets with a red banner, the rounded end of the station and the steelwork over its roof. The chairs now run low under the station, as they do there.
- The back of restaurant Stadion (version 1.17): the hipped end of its roof follows Google's aerial view, which is older than the front as it stands now. The row of windows follows a picture taken inside in 2018. The colour and boards of that wall are our own guess, because trees hide it from the road.
- Roads, car parks and parked cars at the bottoms (version 1.18): the lines and outlines come from OpenStreetMap through Overture Maps, in `assets/lots.bin`, made by `tools/lots.py`. Which way the rows of cars stand was looked at in Google's aerial view. The cars are our own plain shapes, with no brands and no plates.
- Piste signs (version 1.18): the Czech standard ČSN 01 8027 (2009) sets the round signs with the number in the run's colour, blue up to 25 %, red up to 40 % and black above, and asks for direction boards in time before a split. How the boards and banners look in Špindlerův Mlýn was looked at in the 2022 test report of skiresort.com. The boards in the game are drawn by our own code, without company logos. Where they stand is worked out from the lines of the runs (`src/core/ski/Ways.java`), so a board can stand some metres from its real place.
- Side slopes (version 1.19): where a run crosses a hillside, the snow is dug level to 17 % at most from side to side, as groomers do. The survey shows up to 52 % on Vrcholová along the line we use. How much is really dug there is our own guess.
- No good photo found, so our own guess: the backs of the other stations and the side wings of the igloo.
# The town (versions 1.9 and 1.10)
Every house stands on its OpenStreetMap outline. `tools/town_data.py` splits each outline into wings and reads the kind of roof, the eaves and the ridge from the surface model above: 1,136 houses with 1,731 wings. About 9,000 free-standing trees among the houses come from the same model; the wide, flat ones are drawn as bare broad-leaved trees. The looks were set after looking at public photos on December 30, 2026. No picture, texture or 3D model from there is in the app or in this project.
- Whole town from the slopes: photo page of Špindlerův Mlýn at https://www.skiresort.com/en/ski-resort/spindleruv-mlyn/photos/ ("View from Hromovka over the town", "View of the accommodations", "View from Medvědín to the slopes at Pláň and Hromovka", "View from Pláň to Medvědín").
- Roof colours and which building is which: Google Maps satellite view.
- Street View, one by one: Hotel Savoy 50.7268, 15.6058 (June 2024); Hotel Harmony 50.7296, 15.6013 (November 2017); Hotel Montana 50.7276, 15.6045 (July 2024); the long hotel in Bedřichov 50.7282, 15.6017 (May 2024); Palace Club and the church 50.7281, 15.6101 (May 2024); the tower blocks 50.7266, 15.5943 (May 2024); the green block 50.7261, 15.5961 (May 2024); the centre with Hotel Central and the ochre house 50.7253, 15.6073 (July 2024); the timbered house by the bridge 50.7252, 15.6048 (June 2024); garages at Hromovka 50.7249, 15.5993 (July 2024).
- No good photo found, so our own guess from the outline, height and roof colour: the stepped row of blocks at the west edge, Horal, Lesana, the houses in Labská and Svatý Petr, and every house not named here. They get the usual local looks: dark timber, white plaster with a timber top, plastered hotels with balconies.

# The practice slope (version 1.12)
The lessons, the drills and the menus use one even slope on the hillside of Hromovka, about where runs 3 and 4 start. The hills, the town, the forest around it and the lifts are the real ones from the same data as the runs. The slope itself is ours: 11 degrees all the way and 68 m wide, smoothed into the real ground by up to about 9 m, with some trees taken out. A steady slope keeps each lesson the same from top to bottom.

# Ski tracks, spray and skis (version 1.13)
How carved and skidded tracks look was taken from the photos in "Skidded or carved ski turns: how to read your tracks" (https://www.iloveski.org/en/2026/12/16/skidded-or-carved-ski-turns-how-to-read-your-tracks/, looked at on December 31, 2026; no picture is copied). A carved ski leaves a narrow groove with a small rim and crumbs beside it. A skidding ski scrapes the ribs off in a wide band and piles loose snow on the outside. Depths, widths and the amount of spray are our own estimates, tied to edge angle, sideways slip, speed and load.

# How the skiing works (version 1.14)
Read on December 31, 2026. Each source and what it set in the game (`src/core/ski/Sim.java`, `Wx.java`):

| Source | What it says | What it changed |
|---|---|---|
| Jentschura and Fahrbach, "Physics of skiing: the ideal-carving equation" (https://arxiv.org/pdf/physics/0310086), Reid and others 2020 (https://pmc.ncbi.nlm.nih.gov/articles/PMC7739813/) | A carved turn has the radius of the ski's sidecut times the cosine of the edge angle. Below about 45 degrees the real radius is larger | Skis on edge turn by their own shape, with a 16 m sidecut. A tighter turn has to be pushed round, and then the skis skid |
| Komissarov, "Balanced carving turns in alpine skiing" (https://arxiv.org/abs/1812.02539) | The lean balances speed and radius. Above a speed set by the sidecut a clean carve is not possible. The best athletes reach about 3 times their weight | The skier can lean only as far as speed and radius balance. Fast full turns skid. The force stays below 2 body weights |
| Edge angle in ski racing (https://skiracing.com/edge-angle-a-crucial-concept-for-fast-ski-racing/), Moessner's thesis (http://sport1.uibk.ac.at/mm/publ/Moessner_Thesis.pdf) | An edge holds while the push meets the ski base at a right angle or steeper. Soft snow gives way sooner | The groomed snow holds up to a lean of 60 degrees, then the skis slip |
| Glide friction from GPS runs at Davos (https://www.frontiersin.org/journals/mechanical-engineering/articles/10.3389/fmech.2021.728722/pdf) | About .042 to .059 on winter snow by temperature, .079 while it snows, up to .138 on very wet new snow. It is high at the start, lowest at 3 to 8 m/s and rises again | .044 on groomed snow. With live weather on, temperature, new snow and rain set it |
| Air drag in the wind tunnel (https://www.mdpi.com/2076-3417/12/2/902) | Drag area .63 to .66 m2 standing tall, .51 to .55 in the middle, .23 to .24 in a racing tuck | .64 standing, .54 on edge, .30 in the tuck (loose clothes) |
| Komissarov, stopping distances (https://doi.org/10.1007/s12283-021-00357-y), Swiss braking tests (https://www.srf.ch/wissen/gesundheit/wintersport-richtig-bremsen-bringt-mehr-als-gut-aufwaermen) | From 36 km/h on 15 degrees: 7.0 m at a lean of 45 degrees, 3.5 m at 60. Tests: about 9 m of braking from 30 to 45 km/h | The skis go fully across and scrape the same in every direction |
| Wedge stops (https://doi.org/10.5103/kjsb.2016.26.4.361) | 2 to 4 m from 12.6 km/h on 10 degrees | Checked, not changed |
| Forces in turns (https://pmc.ncbi.nlm.nih.gov/articles/PMC8000885/), speeds on real runs (https://pmc.ncbi.nlm.nih.gov/articles/PMC12980607/) | Peak on the outside foot 1.06 to 1.45 body weights. Average speeds: beginners 20, intermediate 32, advanced 45 km/h | Used to check the result |
| The makers of Grand Mountain Adventure (https://80.lv/articles/developing-a-ski-open-world-game-for-mobile) | Full realism felt random to players, so they chose a middle way | The skis are true to the figures, the balance is forgiving |

Measured in the game on an even slope of 15 degrees (`./run.sh T20`):

| | 1.13.1 | 1.14 | Real figure |
|---|---|---|---|
| Full turn at about 40 km/h: radius | 5.8 m | 10.9 m | about 11 m is what a lean of 49 degrees balances at this speed |
| Sideways slip in that turn | 16 degrees | 0 | 0 in a clean carve |
| Highest force in full turns | 2.9 body weights | 1.9 | up to about 2 |
| Braking from 36 km/h | 9.7 m | 6.7 m | 7.0 m |
| Braking from 36 km/h on 25 degrees | 16.8 m | 8.4 m | no figure found |
| Straight down, standing tall | 83 km/h | 74 km/h | follows from friction and drag |
| Straight down, in a tuck | 125 km/h | 105 km/h | follows from friction and drag |
| Wedge stop from 12.6 km/h, 10 degrees | 2.9 m | 2.8 m | 2 to 4 m |
| Linked round turns, one side every 2.2 s | 16 km/h | 37 km/h | 32 to 45 km/h |

Made easier than real skiing on purpose: when you let go, the skis drift back down the run by themselves, and balance is never lost only because of a turn.

# Birds (version 1.20)
Until 1.19 the birds came from one Swiss forest recording that names no species. Now the game plays only species with a source for the Krkonoše, by month, height, place, time of day and weather (`src/core/ski/Birds.java`, `./run.sh T37` prints the table). Sources and recording pages were read on December 31, 2026 and January 1, 2027.

| Bird | Where and when it plays | Why |
|---|---|---|
| Crossbill (křivka obecná) | Spruce forest from about 750 m, all season, by day | KRNAP forest booklet [1]: lives in spruce forest and nests in winter, when there are most spruce seeds. KPN booklet [2]: common in the Krkonoše in years with many cones |
| Crested tit (sýkora parukářka) | Spruce forest, all season, by day | [2]: conifer forest at 1,000 to 1,250 m. Šumava park [3]: does not migrate, call "gyrrrr". Birdforum: the trill is the commonest call, joins winter tit flocks |
| Goldcrest (králíček obecný) | Spruce forest, all season, by day. Only the thin call, not the song, which belongs to spring | [2]: conifer forest at 1,000 to 1,250 m. Šumava park [4]: call "sí si si". Oiseaux.net: resident or partly migratory. No Czech source found that says it calls in winter |
| Coal tit (sýkora uhelníček) | Song in spruce forest from February on, by day | Doležal, Lesnická práce 9/2014: here all year, up to about 1,400 m in the Krkonoše, sings mainly from February to July |
| Bullfinch (hýl obecný) | Forest and forest edges, all season, by day | [2]: up to the treeline, soft flute-like whistle. Birds from the north and east come in winter |
| Great spotted woodpecker (strakapoud velký) | Call in forest all season. Drumming from the end of February on fine days | [1], [2]: at many heights. Lesnická práce 11/2011: stays all year, drums from late February in good weather |
| Wren (střízlík obecný) | By the river below 820 m, on bright days | [1]: one of the few songbirds that sings in winter too. The Šumava park says its wrens leave the high forest, so ours stay in the valley |
| Raven (krkavec velký) | Above about 900 m, also over open slopes, by day | KRNAP's bird bulletin Prunella 2016 [5]: five at Liščí hora on February 12, 2015. Prunella 2011 [6]: flocks in January at the foot of the mountains |
| Boreal owl (sýc rousný) | Forest at night | KPN: spruce and mixed forest with clearings, males call most in winter and spring. [6]: one calling on March 20, 2010 at 780 m |

All are silent while it snows or rains and in strong wind. At night only the owl calls. Without live weather the game shows a fine day, and only the month comes from the device. From May to November the birds of mid January play, because the game still has snow.

Our own choices, not from a source: how often each bird calls, the exact heights where it fades out, and how loud it is.
Left out: nutcracker (lives here, no recording with a fitting licence found), dipper and siskin (winter singing or presence not settled, or no recording). Not reachable for us: the sighting maps of the Czech Society for Ornithology and xeno-canto.org.

[1] https://www.krnap.cz/media/mvin1e4q/krnap-03-les-v03-final_w.pdf · [2] https://kpnmab.pl/img/files/Wydawnictwa6/Ptaki_Karkonoszy_2020_CZ_prev.pdf · [3] https://www.npsumava.cz/wp-content/uploads/2020/11/sykora-parukarka-nahled.pdf · [4] https://www.npsumava.cz/wp-content/uploads/2020/11/kralicek-obecny-nahled.pdf · [5] https://www.krnap.cz/media/2vejhs2i/prunella_2016_web.pdf · [6] https://www.krnap.cz/media/2vfjtit1/prunella_2011.pdf

Recordings, each naming the species on its page. Changes: single calls cut out, sound below and above the bird taken away, brought to one loudness. Never sped up, slowed down or tuned.

| Bird | Recording | Licence |
|---|---|---|
| Crossbill | "Loxia curvirostra.mp3" by goran1709, https://freesound.org/s/240249/ | CC BY 3.0 |
| Crested tit | "Herrerillo capuchino :: Crested tit" by aldeainvisible, https://freesound.org/s/256497/ (Spain, July) | CC BY 4.0 |
| Goldcrest | "GoldCrest.wav" by acclivity, https://freesound.org/s/21686/ | CC BY-NC 4.0 |
| Coal tit | "110422-001_coal_tit.wav" by reinsamba, https://freesound.org/s/120830/ (Black Forest) | CC BY 4.0 |
| Bullfinch | "Punatulkku, parvi viheltelee, kevät" by YleArkisto, https://freesound.org/s/265061/ (Finland, March) | CC BY 4.0 |
| Woodpecker, call | "call Great Spotted Woodpecker 200529_0181.wav" by klankbeeld, https://freesound.org/s/623012/ (Netherlands, May) | CC BY 4.0 |
| Woodpecker, drumming | "Great Spotted woodpecker 1244 PM 250304_1053" by klankbeeld, https://freesound.org/s/791972/ (Netherlands, March) | CC BY 4.0 |
| Wren | "Eurasian Wren close 1124AM 220124_0326.mp3" by klankbeeld, https://freesound.org/s/626295/ (Netherlands, January). These are its calls, not the song | CC BY 4.0 |
| Raven | "Common Raven (Corvus corax) flyby" by Walking.With.Microphones, https://freesound.org/s/556234/ | CC BY 4.0 |
| Raven | "Ravens calling in rural Estonia (Kurgja)" by inspire153, https://freesound.org/s/849152/ (March) | CC0 1.0 |
| Boreal owl | "Helmipöllö, soidinhuuto, pöllö" by YleArkisto, https://freesound.org/s/338716/ (Finland, April) | CC BY 4.0 |

The other recordings were checked for birds in the background: wind and voices show none, and a thin chirp near 6.6 kHz behind the lift is cut out.

# Flat parts, names of the mountains, hiking signs (version 1.20)
- Poling and skating: both poles push together, about once every 1.15 to 1.45 seconds, and the legs skate from about 15 km/h. Pushing rate after "Effects of speed and incline on double-poling biomechanics" (https://research.chalmers.se/en/publication/553157), movement after the double-pole lessons of the US instructors' association PSIA-AASI.
- Names of mountains and places in view, and the yellow hiking signposts near the runs: positions and heights from OpenStreetMap. A name shows only when no ground or forest stands in between. The words and arrows on the signposts are set by us so that they point the true way.

# Skiing behind the coach, lines on the snow (version 1.21)
Following an instructor's line is ordinary teaching. The US instructors' association (PSIA-AASI) describes leader and follower turns, and calls copying another skier's movements a best practice in teaching and learning: https://thesnowpros.org/2026/07/using-movement-mirroring-to-better-understand-your-students/. The size of the coach's turns here is our own choice: about 32 m long on gentle slopes and 42 m on steep ones, rounder the steeper it gets, straight on the flats, and never tighter than a radius of about 10 m. Where the run itself bends hard, the coach just skis the bend.

The blue line copies race courses, where crews spray blue dye on the snow so that racers keep their bearings in changing light. The Hahnenkamm race in Kitzbühel describes how it is mixed and sprayed: https://hahnenkamm.com/en/news/it-all-boils-down-to-the-mix/. The yellow marks for changing sides are our own.

A turn counts as skied with the coach when you stay within 3.1 m of the line on average and change sides no more than 0.95 s late or 1.3 s early. These limits are our own too, set so that a careful player passes and a late one hears about it.

The skier you chase before you have raced a run is a recording of the game's own test skier. It is played back at the average of your other best times, measured against each run's par time. Before your first race it makes the gold time.

# How it feels to ski (since version 1.22)
**The one thing to master.** Hold a side through the turn, let go a little after its middle, and the ski throws you into the next one. This is real technique. Paul Lorenz teaches to build pressure before and through the middle of the turn and to release it soon after, as the skis begin to point across the hill. He describes how that carries the skier over to the other side, and how holding on only slows them down. The US instructors (PSIA-AASI) and the US Ski Team's manuals describe the same rebound from a bent ski.

**What we exaggerate, and by how much.** The order of things is true: early gives nothing, late brakes, and the right moment is the one the coach teaches. What is bigger than real is the size of the answer, so that you can see, hear and feel it at once.

| In the game | On real snow |
|---|---|
| A good release gives up to about 1.4 m/s (5 km/h), and up to about twice that after many good moves in a row. The gift shrinks from 50 km/h on, and above 83 km/h there is none | About half a metre per second from the ski itself, so 3 to 6 times less |
| With the pull of the hill, the speed swings by about 5 to 12 km/h within one good turn | The swing is real (measured giant slalom turns are fastest at the change of sides and slowest near the gate, [Kröll and others 2016](https://pmc.ncbi.nlm.nih.gov/articles/PMC4717412)), but smaller |
| A good landing gives up to about 1 m/s, and a soaked-up bump about half of that | They only save speed that a bad one would lose |
| Ice holds about a fifth of what good snow holds | Sharp edges hold better than that |
| Skis flutter from about 65 km/h when they run flat, and it brakes | On good skis later, and it hardly brakes |
| A skating push in an even beat gives about 1 m/s | About the same at low speed, and it tires you |
| Each bump has two flags, and the next brush has an arrow over it | Only the brushes and flags themselves |

What the game does not hide: going straight down is faster than turning, as it is on snow. Hromovka I takes 86 seconds straight down and 104 with good turns, Turistická 178 and 196, Černá 66 and 79. It gives no row, no brushes and no good words, and the skis flutter. Small hops, quick wiggles and holding on all the time are slower than good turns, which `./run.sh T42` and a hopping test player showed. Holding on is also the real way to slow down, so above about 65 km/h the game does not count it as a mistake.

**How fast it gets.** In version 1.22 the gifts were twice as big, and players found it too fast. The usual speed of a good test skier on Hromovka I was 48 km/h in version 1.21.1, 71 in 1.22 and is 58 since 1.22.1. The fastest tenth of the run was 55, then 83, now 66. On Stoh, a steep black run, the usual speed was 55, then 81, now 64. Measured on real pistes, skiers average about 35 to 48 km/h and the quickest pass 90.

**Brushes.** Sets of 3 to 8 short brushes stand at the insides of the turns, red to your left and blue to your right. Ski teams use brushes and stubbies to teach the shape of a turn, rhythm and looking ahead ([drill book of Alpine Canada](https://ltad.alpinecanada.org/uploads/documents/Drills_Exercises_Handbook_en.pdf)), and ski areas have set courses of little red and blue brushes for their guests ([Reliable Racing](https://reliableracing.com/downloads/CarvingCoursesnoweastmag.pdf)). On the real runs in Špindlerův Mlýn there are none for everybody. Ours are about 25 to 33 m apart, so that a turn let go at the right moment fits between them at about 60 km/h. With the coach they stand where the coach turns.

**When to let go.** On a wide run at about 37 to 45 degrees across the way down, more on steep snow. On a narrow run sooner, down to 13 degrees, because there is no room for more. With the coach the right moment follows the coach's own line and lasts a little longer, up to the yellow mark. So the coach and the arc never say different things.

**Bumps, ice and flutter.** Groomed pistes have rolls and icy patches, but the ones here are not measured. Rolls are 13 m long and up to about 0.6 m high, on even and wide parts of a run, with blue flags at both ends, and there is always a way round. Ice lies on the steep parts and holds about a fifth of what good snow holds. Bending the legs before a landing and over a bump is ordinary teaching (absorbing). On the flat a push to each side in an even beat is skating. Skis that run flat and straight at high speed do flutter. In the game it starts at about 65 km/h, sooner than on good skis, and brakes you until you set an edge.

**What other games do.** We looked at them on 1 January 2027, and copied nothing. YouTube did not play videos for us, so these are the videos on the games' own Steam pages.
- **Riders Republic** (Ubisoft): the live broadcast on its [Steam page](https://store.steampowered.com/app/2290180/Riders_Republic/), which showed snowboards, skates and small bikes on snow but hardly any skis, and reviews by PC Gamer, TheGamer, Rappler, Well-Played and GameSpot. The camera sits low and close and swings with the turn, everything near it blurs, clods fly at the viewer, the rider sinks deep before a jump, and landings are graded at once. Reviewers liked setting up a jump and landing it by hand, and disliked bumps that cannot be seen. That is why ours have flags.
- **Grand Mountain Adventure 2** (Toppluva): its trailer on [Steam](https://store.steampowered.com/app/3605330/Grand_Mountain_Adventure_2/), and articles by 80.lv, Gamezebo and MobileSyrup. Gates about a second or two apart, machines, fences and people to steer around, much bigger jumps than ours. One thumb on each side, a light rhythm is fastest.
- **Lonely Mountains: Snow Riders** (Megagon): two trailers on [Steam](https://store.steampowered.com/app/2545360/Lonely_Mountains_Snow_Riders/). Far camera, and a rock, a tree or a drop comes every second or two.
- **CarveMania** (https://carvemania.com/how-to-play): a full, clean arc gives a kick of speed into the next turn, and a quick wiggle gives nothing.
- **Steep, Shredders, 1080 Snowboarding, Ski Challenge, Alto's Adventure, Tiny Wings**: read about only.

Side by side, ours was flatter in three places. There was little to aim at between two bumps, so the brushes came in. A tip told you to slow down in the middle of a good row, so it keeps quiet then. Jumps are still smaller and rarer than in those games, because our bumps are those of a groomed piste.

**Vibration.** Small ticks grow as the ski bends, one clear click says now, a strong one comes with a good release, and the phone rattles when the skis slip. Android's guide to haptics asks for few, clear strengths and short pulses. Nobody has felt ours on a phone yet when this is written.

# Carve and skid (version 1.23)
**What instructors say.** All of these were read on 1 and 2 January 2027.
- **Canada**, CSIA, [The 5 Skills Framework](https://csia.snowpro.com/ServicesServlet/telechargement/document/The5SkillsFramework.pdf): turns run from carved over steered to skidded. In a carve the tail follows the tip and cuts a clear arc. In a skid the tails slip further out than the tips. A ski that is tipped less than the body leans slips, one that is tipped as much or more holds. A skidded turn needs the legs to keep turning all the way round, or it gets long and fast. Good skiers choose between slipping, steering and carving.
- **New Zealand**, NZSIA, [Carving vs skidding](https://www.nzsia.org/2015/03/carving-vs-skidding/): skis that are turned across the travel scrape and slow you, skis on a high edge keep their speed. "Good skiers do both when needed."
- **Czechia**, Metodický dopis 2017 ([slides with videos](https://www.ski-arnika.cz/img/alpske-discipliny_s_videi_final.pdf)): the skidded turn (smýkaný oblouk) is there to control speed and line by a guided slide, on red and then black slopes, with a pole touch and a rise at the start, sinking as it goes round. The carved turn (řezaný oblouk) starts with the knees moving into the turn, on wide and gentle groomed slopes, without a pole touch.
- **US**, PSIA-AASI Central, [Basic parallel](https://psia-c.org/education/alpine/alpine-resources/basic-parallel/) and [Dynamic parallel](https://psia-c.org/education/alpine/alpine-resources/dynamic-parallel/): the first is a controlled skidded turn, the second leaves two carved tracks.
- **Carv**, Laurie Todd (CSIA level 4), [Ski turns](https://getcarv.com/blog/ski-turns-an-expert-guide-to-ski-turn-types-and-techniques): twisting slows you quickly, tipping takes you across the hill quickly. Skidded turns are the usual choice on ice, and most turns are a blend.

**With the thumbs.** Three ways to ask for a skid were compared with a model of 20,000 turns by wandering thumbs, for an adult and for a child. The model is a guess at how hands behave. Nobody has tested it with real hands yet.

| Way | Right turn, adult | Right turn, child | Delay |
|---|---|---|---|
| Hold, and pull the thumb down (taken) | 100% | 97% | 0.2 s |
| Tap, then hold the same side | 97% | 88% | 0.2 to 0.3 s |
| Hold high for a carve, low for a skid | 87% | 79% | none |

Pulling down also lets you skid a little or a lot and change your mind in the middle of a turn. A tap before the hold would mix with letting go too early. The pull is measured in millimetres from where the thumb landed: the first 5 do nothing, 14 are a full skid. With tilt steering, one thumb on the glass asks for a skid.

**What the skis do.** In a carve the skis point 2 or 3 degrees away from the way you travel, in a full skid about 22, with the edge about 30 degrees flatter. Linked skids settle at about 16 to 29 km/h on the runs, carves at 57 to 66. One skidded turn takes about 30 km/h off a speed of 54, a carve held just as long about 10. A hard carve above 45 km/h costs more speed than on real snow, so that the game stays as fast as 1.22.1. Below about 25 km/h no turn on these skis is a clean carve, as on snow.

**Where the game asks for which.** A skid on snow steeper than about 19 degrees, on runs narrower than 13 m, on ice and above 72 km/h. A carve where it is flatter than about 14 degrees, wider than 18 m and slower than 54 km/h. Anywhere else both are fine. These limits are ours. The sources only say steep, narrow, icy and fast.

# Falls (version 1.24)
**How skiers really fall.** Read and looked at on 2 January 2027.
- **Most falls happen in a turn.** In [Posch and others 2021](https://pmc.ncbi.nlm.nih.gov/articles/PMC9165279/), 392 recreational skiers told how they fell: turning was the usual moment, and catching an edge the usual cause of a fall to the front (67 to 75%).
- **Leaning in.** [Spörri, Müller and Kröll 2021](https://pmc.ncbi.nlm.nih.gov/articles/PMC8847912/) show a racer picture by picture: balance goes to the inside, the outside ski gets light, the hip comes down and they slide for metres on their side, one arm up, the outside leg in the air. The skis end up below the body.
- **An edge that lets go and bites again.** [Bere and others 2011](https://bjsm.bmj.com/content/45/16/1294) looked at 20 falls of World Cup racers on film. Most began with a mistake in technique or line, and in half of them the outside ski lost its grip and caught again.
- **Sitting back.** [Vermont Ski Safety](https://vermontskisafety.com/research/tips/): hips below the knees, uphill arm back, uphill ski light. What brings it back: arms forward, feet together, hands over the skis. And when you are down, stay down until you have stopped.

**How the game does it.** Balance goes for a reason, and you see and feel it going for about a second before you fall. What saves it is what saves it on snow.

| What you do | What happens | What saves it |
|---|---|---|
| Hold a hard turn on past gold above about 40 km/h, or hold an edge on ice | You lean into the hill and the outside ski lifts off | Let go, or pull your thumb down and skid |
| Land roughly and turn at once | You sit back and the tips get light | Press both sides: bend and come forward. Doing nothing helps too, only slower |
| Let a skid go all at once, or slide off ice onto grippy snow | An edge bites and throws you to the outside | Let go until the skis point where you travel |
| Run straight and very fast | The skis flutter (since 1.22) | Press a side |

A fall is a slide on the hip, a seat in the snow or a roll, by cause and speed. In a roll above about 25 km/h one ski comes off, above about 45 km/h both. Slides end after 2 to 4 seconds and up to about 30 m. Real slides on steep, hard snow can go on much longer. Skis come back to your feet by themselves, which they don't on a real slope. For seven seconds after a fall balance is easier to keep. Time runs a little slower while you wobble, so there is time to do something. Nobody gets hurt in this game.

**Who falls.** Test players on nine runs, three times each: one who skids every turn never lost balance. An average one wobbled two or three times a run, and never fell from it when they let go within a third of a second. The same player without any correction fell about every second run. On the easiest two runs nobody fell this way, and neither did a player who changes sides where the coach does.

**While you slide (version 1.24.1).** In the picture series of Spörri, Müller and Kröll nobody lies still: the arm that was thrown up comes down, the upper leg lifts and drops, and the body folds and opens again before it stops. So every part of the skier here hangs on a spring of its own and answers the bumps in the snow, harder when you are fast and the run is steep. How the arms, the legs and the head go differs from fall to fall. The size and number of the bumps are our choice. To get up, both hands push on the snow beside the hip, as ski schools teach it.

# The party in Svatý Petr (version 1.25)
**The real one.** The town's event calendar lists parties with a live DJ on the terrace above the six-seat chairlift in Svatý Petr, from 11 in the morning to 4 in the afternoon, on days through the winter (read on 2 January 2027). Pictures of the terrace were only looked at: string lamps with big bulbs, yellow chairs, parasols, a bar, people in hats, headbands and sunglasses. In the game it has no name, and nobody there is a real person.

**When it is on.** Every day, which is more often than in real life. With live weather from 11 to 18 o'clock in Špindlerův Mlýn, and not at night, in heavy snowfall, rain or storm. With the weather set to always clear it is always on.

**The music.** Our own track, written note by note in `tools/party.py` and made there from plain waves and noise: uplifting trance, 138 beats a minute, F minor, 64 bars that join up with their own beginning. It holds no sample, no preset and no melody of anyone else's. It has the licence of the rest of our work. `assets/party.bin` adds about 1.8 MB.

**How you hear it.** It gets louder and clearer as you come closer, and comes from the side where the terrace is. From a few hundred metres up only the bass gets through, as from any open-air party. Snow, wind and your skis stay louder while you ski. Small speakers can't play the lowest notes, so their overtones are added.

**The dancers.** They follow the bars of the track: calm in the quiet part, hands up where it builds, jumping where the beat comes back. The moves are ours, kept to what works in ski boots.

# The challenge "Turn shape is your brake" (version 1.26)

**What it teaches.** Instructors call it controlling speed by turn shape: skis that point down the hill speed up, skis that point across it slow down, so a round, finished turn ends slower than it was in the middle. The lesson "A parallel turn, step by step" teaches the same, from the teaching sources listed above.

**How it works here.** Ten turns on the steepest wide part of a run. The brake and the pulled skid do nothing there. A turn counts when you let go at the asked speed, with the skis turned at least 48 degrees across the hill. Letting go sooner counts as too fast, unless the edge of the piste is near. There is no ice in it, and letting go gives no extra speed.

**What is exaggerated.** From about 46 degrees across the hill a held turn here takes off up to 2.6 m/s² more than gliding and air would. On snow the skis are pressed hardest there and slip a little, which slows a skier too, but we have no measurement for how much. The figure is our choice, so that you feel the turn slow you within a second or two.

**Who wins.** On each of the 16 runs, test players who read the arc held 8 to 10 of 10 turns at 45, 40 and 35 km/h. Players who let go at 30 or 45 degrees, went straight or never changed sides came nowhere near a medal. Two runs are too gentle for it (18 Vrcholová and 19 Vodovodní cesta), and two made-up ones are too narrow.

# The challenge "Stand on the outside ski" (version 1.27)

**What it teaches.** In a turn the push from the snow acts on the outside ski, so that is where a skier stands: on the right ski to turn left, on the left ski to turn right. The change comes between two turns, before the skis point straight down the hill. The lessons "First turns" and "When to shift weight" teach the same, from the teaching sources listed above. Skiing a turn with the inside ski lifted is a common exercise to check it.

**How it works here.** The left thumb is the left foot, the right thumb the right foot. The ski you stand on carries you along the coach's line, so the weight is the only thing to get right. Standing on the other ski takes you off the line. What counts is the average share of your weight on the outside ski, from a third of a second after the yellow mark to the end of the turn. With more than 90 percent there for half a second the inside ski lifts about 13 cm.

**What is simplified.** A real ski does not follow a painted line by itself, and real skiers keep some weight on the inside ski in most turns. The percentages for the medals are our choice: in our tests, players who changed feet 0.15, 0.4 and 0.6 seconds after the mark reached about 95, 90 and 83 percent, and players with both feet down half of the time 55 to 72 percent.

# The challenges "Read the snow", "Soft legs over the bumps" and "Share the slope" (version 1.28)

**Read the snow.** Ten rows lie across the run, 40 m apart. In six of them heaps of soft, heavy snow leave one gap, and four are ice from side to side. Ice: [Carv's guide to skiing on ice](https://getcarv.com/blog/skiing-on-ice) says to let yourself slide over a slick patch until the grip comes back on the far side, to make no sudden moves, and to watch the surface ahead for the better line. So a turn on the ice counts as wrong here, and a quiet glide as right. Carv also puts the weight on the outside ski on such a patch, and the game leaves that out. How much the heaps brake, how wide the gaps are (9.5, 8 and 6.5 m) and where the rows lie are our choices. Real runs have no such rows.

**Soft legs over the bumps.** The US instructors' association (PSIA-AASI) [names bending and stretching the legs](https://thesnowpros.org/?p=21017) as one of the best ways to handle bumpy snow, and points to ski cross racers, whose upper bodies stay calm while the legs take up the ground. So the game compares how far the legs are bent with the height of the bump under the skis, from 8.5 m before its top to 8.5 m behind it. Ten bumps, 13 m long and about 0.7 m high, lie on the run only while the challenge lasts. The skier steers alone here, so that only the legs are left to get right. In our tests, players who pressed at the right moment reached about 92 percent, a tenth of a second off about 89, a sixth of a second late 56 to 78, and those who never pressed 10. The medals at 45, 62 and 78 percent are our choice.

**Share the slope.** The ten places follow the [FIS rules of conduct](https://assets.fis-ski.com/f/252177/49280306c8/fis-code-of-conduct-for-skiers-and-snowboarders-en.pdf): room when overtaking (rules 3 and 4), a speed that fits the crowd (rule 2), no stop in the way of others (rule 6) and a look up the hill before starting again (rule 5). FIS gives no figures. The 3, 4 and 5 m of room and the 30, 26 and 22 km/h are our choice, and so is the blue box: real slopes have no marked places to stop.
