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
Field recordings from freesound.org, each marked Creative Commons 0 on its own page when read on December 30, 2026. Cut from the public previews by tools/sounds.py: high-passed, evened out, brought to one loudness, the motor hum taken out of the lift, never sped up or slowed down.
- Gliding, carving and skidding on snow: "Snowboard_Sequence_Mono.wav" by Nox_Sound, https://freesound.org/s/667729/, CC0 1.0
- Wind: "Wind during snow storm #1.m4a" by guyburns, https://freesound.org/s/473815/, CC0 1.0
- Chairlift: "Chairlift_1.wav" by nome_diva, https://freesound.org/s/585385/, CC0 1.0
- Chair passing a tower: "Passing Chairlift Tower" by andriiperevodchyk, https://freesound.org/s/519459/, CC0 1.0
- People at the stations: "outdoor community festival crowd ... calm murmur.wav" by kyles, https://freesound.org/s/405308/, CC0 1.0
- Winter birds: "Forest snow falling and birds" by xkeril, https://freesound.org/s/673266/, CC0 1.0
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
