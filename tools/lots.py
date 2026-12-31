#!/usr/bin/env python3
"""Makes assets/lots.bin: roads, car parks and parked cars around the ends of the runs.
Roads and car parks: OpenStreetMap by way of Overture Maps (geodata/segment.parquet, infrastructure.parquet, building.parquet).
Rows of cars: laid out by hand after aerial pictures, which were only looked at. Run from the repo's root: python3 tools/lots.py"""
import struct, sys, math, random
import numpy as np, pandas as pd, shapely, shapely.affinity, shapely.wkb
from shapely.geometry import LineString, Point, Polygon
from pyproj import Transformer
X0, Z0, NEAR = 542300, 5619200, 430
T = Transformer.from_crs(4326, 32633, always_xy=True)
def local(b):
    def f(c):
        x, y = T.transform(c[:, 0], c[:, 1]); return np.c_[x - X0, Z0 - y]
    return shapely.transform(shapely.wkb.loads(b), f)
ENDS = [(511, -1209), (98, -152), (960, 300), (-480, -10), (-1292, 932), (67, -3819), (2339, -240)]
near = lambda g: any(g.distance(Point(e)) < NEAR for e in ENDS)
WIDTH = {'secondary': 7.4, 'tertiary': 6.6, 'residential': 5.2, 'unclassified': 5.2, 'living_street': 5, 'service': 4.6}
roads = []; CLS = 'kind_'
for r in pd.read_parquet('geodata/segment.parquet').rename(columns={'class': CLS}).itertuples():
    k = getattr(r, CLS)
    if k not in WIDTH: continue
    g = local(r.geometry)
    if g.geom_type != 'LineString' or not near(g): continue
    if k == 'service' and g.distance(Point(937, 224)) < 2: continue  # the lane over the level place by the ski shop is part of that place
    name = (r.names or {}).get('primary') if isinstance(r.names, dict) else None
    w = 6.4 if name in ('Svatopetrská', 'Špindlerovská', 'Harrachova') else WIDTH[k]
    kind = 0 if k == 'secondary' else 1 if k != 'service' else 2 if r.subclass != 'parking_aisle' else 3
    roads.append((kind, w, g))
lots = []
park = pd.read_parquet('geodata/infrastructure.parquet'); park = park[park['class'] == 'parking']
for r in park.itertuples():
    g = local(r.geometry)
    if g.geom_type != 'Polygon' or not near(g) or g.distance(Point(1045, 293)) < 5: continue  # the yard by Stadion is part of the piste in winter
    lots.append(g)
houses = [g for g in (local(b) for b in pd.read_parquet('geodata/building.parquet').geometry) if near(g)]
tree = shapely.STRtree(houses)
# by hand, after the aerial picture: the level place in front of the ski shop in Svaty Petr and the lower yard beside it
SHOP = Polygon([(913.5, 190.5), (920.5, 192.2), (928, 202), (936.5, 211.5), (944, 216), (957, 219), (961, 226.5), (948, 228), (925.2, 230), (921.3, 212.5), (917.2, 201)])
LOW = Polygon([(911.5, 213), (920.6, 212.6), (924.6, 230), (926, 243), (914, 245.5), (911.5, 228)])
lots += [SHOP, LOW]
def grid(lat, lon, m):  # a picture of 1440 x 813 with its middle at lat, lon and m metres to a pixel
    x, y = T.transform(lon, lat); return lambda px, py: (x - X0 + (px - 720) * m, Z0 - y + (py - 406) * m)
S, M, H, J = grid(50.7213, 15.6123, .189), grid(50.7338, 15.6074, .378), grid(50.72465, 15.60165, .378), grid(50.72325, 15.5926, .378)
# rows: from, to, share of places taken
rows = [(M(790, 405), M(905, 393), .9), (M(786, 440), M(905, 424), .95), (M(792, 470), M(905, 458), .9), (M(794, 498), M(908, 486), .95), (M(796, 512), M(908, 500), .85), (M(800, 540), M(908, 528), .8), (M(806, 572), M(906, 556), .45),
        (M(765, 285), M(756, 360), .7), (M(790, 312), M(842, 318), .5), (M(800, 190), M(895, 184), .8), (M(806, 212), M(895, 206), .6), (M(1040, 378), M(1040, 420), .5), (M(1066, 380), M(1062, 425), .6),
        (J(566, 352), J(642, 322), .8), (J(588, 404), J(704, 362), .75), (J(664, 310), J(706, 306), .7), (J(604, 452), J(716, 412), .6), (J(612, 484), J(724, 446), .4)]
for k, w, g in roads:  # P2 below Hromovka: a file on either side of every lane
    c = list(g.coords)
    if k != 3 or g.distance(Point(174, -168)) > 95: continue
    (ax, az), (bx, bz) = c[0][:2], c[-1][:2]
    if az > bz: ax, az, bx, bz = bx, bz, ax, az
    L = math.dist((ax, az), (bx, bz)); ux, uz = (bx - ax) / L, (bz - az) / L; west = ax < 150
    for s in (-5.3, 5.3): rows.append(((ax - uz * s, az + ux * s), (bx - uz * s + ux * 6, bz + ux * s + uz * 6), .42 if west else .84))
rnd = random.Random(26); cars = []
def fits(x, z, a):
    c = shapely.box(-1, -2.4, 1, 2.4); c = shapely.affinity.translate(shapely.affinity.rotate(c, -a, origin=(0, 0), use_radians=True), x, z)
    if len(tree.query(c.buffer(.8), predicate='intersects')): return False
    if any(g.distance(c) < w * (.5 if k < 3 else .4) for k, w, g in roads if g.distance(Point(x, z)) < 12): return False
    return all(math.hypot(x - q[0], z - q[1]) > 5.2 or not c.buffer(.22).intersects(q[3]) for q in cars) and c
def put(x, z, a):
    a += (rnd.random() < .4) * math.pi + rnd.gauss(0, .025); c = fits(x, z, a)
    if c is not False: cars.append((x, z, a, c))
for a, b, p in rows:
    L = math.dist(a, b); ux, uz = (b[0] - a[0]) / L, (b[1] - a[1]) / L; t = 1.3
    while t < L - 1.2:
        if rnd.random() < p:
            o = rnd.gauss(0, .18); put(a[0] + ux * t - uz * o, a[1] + uz * t + ux * o, math.atan2(-uz, ux))
        t += 2.62
for (px, py), deg in (((711, 456), 0), ((729, 478), 0), ((748, 501), 0), ((783, 540), 0), ((893, 590), 4)):  # by the ski shop
    x, z = S(px, py); put(x, z, 2.35 if deg == 0 else 1.75)
for g in lots:  # small ones along the street: one row beside the kerb
    if g.area > 480 or g in (SHOP, LOW): continue
    q = list(g.minimum_rotated_rectangle.exterior.coords); a, b, c = q[0], q[1], q[2]
    if math.dist(a, b) < math.dist(b, c): a, b, c = b, c, q[3]
    L, W = math.dist(a, b), math.dist(b, c); ux, uz = (b[0] - a[0]) / L, (b[1] - a[1]) / L; mx, mz = (c[0] - b[0]) / 2, (c[1] - b[1]) / 2; st = 2.7 if W > 4 else 5.6; t = st / 2
    while t < L - st / 2:
        if rnd.random() < .7: put(a[0] + ux * t + mx, a[1] + uz * t + mz, math.atan2(-uz, ux) if W > 4 else math.atan2(ux, uz))
        t += st
# cars may only stand on ground that is laid out for them
hard = shapely.unary_union([g.buffer(1.5) for g in lots])
extra = [Polygon([M(730, 268), M(860, 268), M(858, 352), M(735, 366)]), Polygon([M(1005, 352), M(1080, 352), M(1080, 440), M(1005, 440)])]
lots += extra; hard = hard.union(shapely.unary_union(extra))
P1 = Polygon([J(560, 345), J(710, 305), J(748, 540), J(640, 562), J(600, 500), J(552, 372)]); lots.append(P1); hard = hard.union(P1)
cars = [c for c in cars if hard.contains(Point(c[0], c[1]))]
out = bytearray(struct.pack('<i', len(roads)))
for k, w, g in roads:
    c = list(g.simplify(.15).coords); out += struct.pack('<bfh', k, w, len(c)) + b''.join(struct.pack('<ff', *p[:2]) for p in c)
out += struct.pack('<i', len(lots))
for g in lots:
    c = list(g.simplify(.15).exterior.coords)[:-1]; out += struct.pack('<h', len(c)) + b''.join(struct.pack('<ff', *p[:2]) for p in c)
out += struct.pack('<i', len(cars)) + b''.join(struct.pack('<fff', *c[:3]) for c in cars)
open('assets/lots.bin', 'wb').write(out)
print(len(roads), 'roads', len(lots), 'car parks', len(cars), 'cars', len(out), 'bytes')
for e in ENDS: print(e, sum(math.dist(e, c[:2]) < 300 for c in cars), 'cars')
