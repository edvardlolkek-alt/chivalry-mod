# The crusader knight's 3D armour: boxes, a 512 x 512 painted sheet, the Java model and the item icons.
# Run by gen_weapons.py. Units are skin pixels, y points down, -z is the front (as in the game's models).
import math, random
from PIL import Image

RES, SHEET = 4, 128                      # texture pixels per unit, sheet size in units
rnd = random.Random(7)

def clamp(c): return tuple(max(0, min(255, int(v))) for v in c)
def lerp(a, b, t): return clamp(tuple(a[i] + (b[i] - a[i]) * max(0, min(1, t)) for i in range(3)))

STEEL_HI, STEEL, STEEL_LO, INK = (236, 240, 248), (160, 168, 184), (78, 84, 102), (22, 20, 28)
GOLD_HI, GOLD, GOLD_LO = (255, 232, 150), (212, 164, 62), (124, 84, 28)
RED_HI, RED, RED_LO = (218, 60, 52), (166, 28, 34), (96, 12, 24)
CLOTH_HI, CLOTH, CLOTH_LO = (248, 244, 232), (222, 214, 196), (160, 150, 136)
LEATHER, LEATHER_HI, LEATHER_LO = (96, 60, 38), (142, 94, 58), (52, 30, 20)

# x, y = pixel in the face; w, h = face size in pixels; face = front back left right top bottom
def plate(x, y, w, h, face, rivets=True):
    t = y / max(1, h - 1)
    c = lerp((206, 212, 224), (116, 124, 144), t)
    c = lerp(c, STEEL_HI, max(0, 1 - abs(x / max(1, w) - 0.3) * 5) * 0.55)      # a vertical glint
    c = lerp(c, STEEL_LO, max(0, (x / max(1, w) - 0.72) * 2.2))
    if x < 2 or y < 2: c = STEEL_HI if y < 2 else lerp(c, STEEL_HI, 0.6)
    if x >= w - 2 or y >= h - 2: c = STEEL_LO
    if x == 0 or y == 0 or x == w - 1 or y == h - 1: c = lerp(c, INK, 0.45)
    if rivets and w >= 12 and h >= 8:
        for rx in (4, w - 5):
            for ry in (4, h - 5):
                d = (x - rx) ** 2 + (y - ry) ** 2
                if d <= 2: c = STEEL_HI if x <= rx and y <= ry else STEEL_LO
    if rnd.random() < 0.03: c = lerp(c, INK, 0.18)
    return c

def gold(x, y, w, h, face):
    t = y / max(1, h - 1)
    c = lerp(GOLD_HI, GOLD_LO, t)
    if (x // 2) % 3 == 0: c = lerp(c, GOLD, 0.6)
    if x == 0 or x == w - 1: c = GOLD_LO
    return c

def mail(x, y, w, h, face):
    px, py = (x + (2 if (y // 3) % 2 else 0)) % 4, y % 3
    c = (150, 156, 170) if py == 0 and px in (1, 2) else (108, 114, 130) if px in (0, 3) and py == 1 else \
        (52, 54, 68) if py == 2 or px in (1, 2) else (92, 98, 114)
    return lerp(c, INK, 0.25 * y / max(1, h))

def leather(x, y, w, h, face):
    c = lerp(LEATHER_HI, LEATHER_LO, y / max(1, h - 1))
    if y in (1, h - 2) and x % 4 < 2: c = (198, 166, 112)                     # stitching
    if rnd.random() < 0.12: c = lerp(c, LEATHER_LO, 0.4)
    return c

def cloth(x, y, w, h, face):
    fold = math.sin(x * 0.42 + math.sin(y * 0.09) * 1.7)
    c = lerp(CLOTH, CLOTH_HI if fold > 0 else CLOTH_LO, abs(fold) * 0.75)
    c = lerp(c, CLOTH_LO, max(0, y / max(1, h) - 0.7) * 1.4)
    if rnd.random() < 0.06: c = lerp(c, CLOTH_LO, 0.35)
    return c

def cross(x, y, w, h, cx, cy, arm, half_w, half_h):
    """A cross pattee with a gold edge, or None."""
    dx, dy = abs(x - cx), y - cy
    wide_v = arm + max(0, abs(dy) - half_h * 0.45) * 0.28
    wide_h = arm + max(0, dx - half_w * 0.45) * 0.30
    v = dx <= wide_v and abs(dy) <= half_h * (1.0 if dy < 0 else 1.5)
    hz = abs(dy) <= wide_h and dx <= half_w
    if not (v or hz): return None
    edge = (v and not hz and dx > wide_v - 1.6) or (hz and not v and abs(dy) > wide_h - 1.6) or \
           (hz and dx > half_w - 2) or (v and not hz and abs(dy) > half_h * (1.0 if dy < 0 else 1.5) - 2)
    if edge: return GOLD if (x + y) % 5 else GOLD_HI
    return lerp(RED_HI, RED_LO, (dy + half_h) / (2.6 * half_h) + (0.12 if math.sin(x * 0.42 + math.sin(y * 0.09) * 1.7) < 0 else 0))

def surcoat(x, y, w, h, face):
    if face in ('left', 'right'): return mail(x, y, w, h, face)
    if face in ('top', 'bottom'): return cloth(x, y, w, h, face)
    c = cross(x, y, w, h, (w - 1) / 2, h * 0.38, 2.6, w * 0.38, h * 0.22)
    if c: return c
    if x < 3 or x >= w - 3: return RED if x in (1, w - 2) else GOLD_LO
    return cloth(x, y, w, h, face)

def tabard(x, y, w, h, face):
    if face not in ('front', 'back'): return CLOTH_LO
    if y >= h - 2 - (2 if (x // 4) % 2 else 0): return None if y >= h - (2 if (x // 4) % 2 else 0) else GOLD
    if x < 3 or x >= w - 3: return RED if x in (1, w - 2) else GOLD_LO
    c = cross(x, y, w, h, (w - 1) / 2, h * 0.45, 1.8, w * 0.26, h * 0.2)
    return c or cloth(x, y, w, h, face)

def cape(x, y, w, h, face):
    ragged = int(3 + 2.5 * math.sin(x * 0.7) + 1.5 * math.sin(x * 1.9))
    if face in ('front', 'back'):
        if y >= h - ragged: return None
        if y >= h - ragged - 2: return GOLD
        if face == 'back':                                   # what others see
            c = cross(x, y, w, h, (w - 1) / 2, h * 0.38, 3.5, w * 0.33, h * 0.17)
            if c: return c
            return cloth(x, y, w, h, face)
        return lerp(RED, RED_LO, 0.5 + 0.5 * math.sin(x * 0.42))          # red lining
    return GOLD_LO if face == 'top' else None

def helm(x, y, w, h, face):
    u = RES
    if face == 'bottom': return None
    c = plate(x, y, w, h, face, rivets=False)
    if face == 'top':
        if abs(x - w / 2 + .5) < 3 or abs(y - h / 2 + .5) < 3: return gold(x, y, w, h, face)
        return c
    if face == 'front':
        if abs(x - w / 2 + .5) < 3.2 and y >= 2: c = gold(x, y, w, h, face)              # the cross on the face
        if 3 * u - 1 <= y < 4 * u + 2:
            c = GOLD if y in (3 * u - 1, 4 * u + 1) else c
            if 3 * u <= y < 4 * u + 1 and 3 <= x < w - 3 and abs(x - w / 2 + .5) >= 3.2: c = INK      # eye slits
        if 5 * u <= y < h - 4 and y % 4 < 2 and x % 4 < 2 and abs(x - w / 2 + .5) > 5: c = INK          # breaths
    if face in ('left', 'right'):
        if 3 * u - 1 <= y < 3 * u + 1: c = GOLD
        if 5 * u <= y < h - 4 and y % 5 < 2 and 8 < x < w - 8 and x % 5 < 2: c = INK
    if y >= h - 3: c = GOLD if y == h - 3 else GOLD_LO
    return c

def trimmed(x, y, w, h, face):
    """Plate with a gold border along the lower edge."""
    if face not in ('top', 'bottom') and h - 4 <= y < h - 1: return gold(x, y - (h - 4), w, 3, face)
    return plate(x, y, w, h, face)

def emblem(x, y, w, h, face):
    if face == 'front':
        c = cross(x, y, w, h, (w - 1) / 2, h * 0.42, 1.2, w * 0.36, h * 0.28)
        if c: return c
    return trimmed(x, y, w, h, face)

def belt(x, y, w, h, face):
    if face == 'front' and abs(x - w / 2 + .5) < 5:
        return GOLD_LO if abs(x - w / 2 + .5) > 3.5 or y in (0, h - 1) else RED if abs(x - w / 2 + .5) < 1.5 and 2 < y < h - 3 else GOLD_HI
    if x % 7 == 3 and 2 < y < h - 3: return GOLD
    return leather(x, y, w, h, face)

def plume(x, y, w, h, face):
    s = math.sin(x * 1.9 + y * 0.35) + math.sin(x * 0.8 - y * 0.6)
    c = lerp(RED, RED_HI if s > 0 else RED_LO, abs(s) * 0.7)
    if face not in ('top', 'bottom') and y >= h - 3 and (x * 7) % 5 < 2: return None
    return c

# name: slot, part of the body, corner, size, inflation, painter, how it moves
BOXES = []
def box(slot, part, x, y, z, w, h, d, grow, paint, sway=None, mirror_x=False):
    BOXES.append(dict(slot=slot, part=part, pos=(x, y, z), size=(w, h, d), grow=grow, paint=paint, sway=sway))

# great helm with a crest of red feathers
box('head', 'head', -4, -8, -4, 8, 8, 8, 0.85, helm)
box('head', 'head', -1, -10, -2, 2, 1, 4, 0.2, gold)
box('head', 'head', -1, -13, -3, 2, 3, 6, 0.15, plume)
box('head', 'head', -1, -12, 3, 2, 3, 3, 0.05, plume)
box('head', 'head', -1, -10, 5, 2, 6, 2, -0.05, plume)
# surcoat over mail, gorget, belt, tabard and cape
box('chest', 'body', -4, 0, -2, 8, 12, 4, 0.55, surcoat)
box('chest', 'body', -4, -1, -2, 8, 2, 4, 0.9, trimmed)
box('chest', 'body', -4, 9, -2, 8, 2, 4, 0.85, belt)
box('chest', 'body', -3, 10, -4, 6, 10, 1, 0.05, tabard, sway='front')
box('chest', 'body', -3, 11, 2, 6, 8, 1, 0.05, tabard, sway='back')
box('chest', 'body', -5, 0, 3, 10, 19, 1, -0.1, cape, sway='cape')
for part, x, outer in (('rightArm', -3, -4), ('leftArm', -1, 0)):
    box('chest', part, x, -2, -2, 4, 12, 4, 0.3, mail)
    box('chest', part, outer, -3, -3, 5, 3, 6, 0.25, trimmed)       # pauldron, two lames
    box('chest', part, outer, 0, -3, 5, 2, 6, -0.05, plate)
    box('chest', part, x, 3, -2, 4, 2, 4, 0.55, plate)               # couter
    box('chest', part, x, 6, -2, 4, 2, 4, 0.75, trimmed)             # gauntlet cuff
    box('chest', part, x, 8, -2, 4, 2, 4, 0.45, plate)               # gauntlet
# mail chausses with plates on the thighs and knees
for part in ('rightLeg', 'leftLeg'):
    box('legs', part, -2, 0, -2, 4, 10, 4, 0.3, mail)
    box('legs', part, -2, 1, -3, 4, 4, 1, 0.1, plate)
    box('legs', part, -2, 5, -3, 4, 2, 1, 0.45, emblem)
    box('feet', part, -2, 7, -2, 4, 5, 4, 0.55, plate)
    box('feet', part, -2, 10, -4, 4, 2, 2, 0.3, plate)
    box('feet', part, -2, 7, -2, 4, 1, 4, 0.75, trimmed)
box('legs', 'body', -4, 9, -2, 8, 3, 4, 0.4, leather)


# ---- the caliphate warrior -------------------------------------------------------------------
GREEN_HI, GREEN, GREEN_LO = (62, 146, 92), (32, 104, 66), (14, 58, 40)
TURBAN = (238, 232, 214)

def fabric(x, y, w, h, face):
    fold = math.sin(x * 0.42 + math.sin(y * 0.09) * 1.7)
    c = lerp(GREEN, GREEN_HI if fold > 0 else GREEN_LO, abs(fold) * 0.75)
    if (x % 12, y % 12) in ((5, 5), (6, 5), (5, 6), (6, 6)): c = GOLD_LO      # woven dots
    return c

def star(x, y, cx, cy, r):
    """An eight pointed star with a red heart, or None."""
    dx, dy = abs(x - cx), abs(y - cy)
    square, diamond = max(dx, dy), (dx + dy) / 1.414
    if square <= r * 0.72 or diamond <= r * 0.72:
        d = math.hypot(dx, dy)
        if d < r * 0.28: return RED_HI if y < cy else RED_LO
        if d < r * 0.42: return GOLD_LO
        return lerp(GOLD_HI, GOLD_LO, (y - cy + r) / (2 * r))
    return None

def scales(x, y, w, h, face):
    """Gilded lamellar: rows of rounded plates."""
    row = y // 6
    px, py = (x + (3 if row % 2 else 0)) % 6, y % 6
    c = lerp(GOLD_HI, GOLD_LO, py / 5)
    if px == 0 or py == 5 or (py == 4 and px in (1, 5)): c = (62, 40, 18)
    if row % 3 == 2: c = lerp(c, STEEL, 0.7)
    return c

def cuirass(x, y, w, h, face):
    if face in ('top', 'bottom'): return fabric(x, y, w, h, face)
    if face in ('front', 'back'):
        c = star(x, y, (w - 1) / 2, h * 0.3, w * 0.24) if face == 'front' else None
        if c: return c
        if y < h * 0.72: return scales(x, y, w, h, face) if 2 < x < w - 3 else GOLD_LO
    return fabric(x, y, w, h, face)

def sash(x, y, w, h, face):
    c = lerp(RED_HI, RED_LO, y / max(1, h - 1) + 0.25 * math.sin(x * 0.7))
    if y in (0, h - 1): c = GOLD
    return c

def skirt(x, y, w, h, face):
    if face not in ('front', 'back'): return GREEN_LO
    if x < 3 or x >= w - 3 or y >= h - 4: return GOLD if (x + y) % 4 else GOLD_LO
    c = star(x, y, (w - 1) / 2, h * 0.6, w * 0.2)
    return c or fabric(x, y, w, h, face)

def mantle(x, y, w, h, face):
    point = abs(x - (w - 1) / 2) * 0.55                          # cut to a point
    if face in ('front', 'back'):
        if y >= h - point: return None
        if y >= h - point - 3 or x < 2 or x >= w - 2: return GOLD
        if face == 'back': return star(x, y, (w - 1) / 2, h * 0.36, w * 0.28) or fabric(x, y, w, h, face)
        return lerp(RED, RED_LO, 0.5 + 0.5 * math.sin(x * 0.42))
    return GOLD_LO if face == 'top' else None

def turban(x, y, w, h, face):
    band = math.sin((y + x * 0.35) * 0.85) if face != 'top' else math.sin(math.hypot(x - w / 2, y - h / 2) * 0.8)
    c = lerp(TURBAN, (170, 158, 134), max(0, -band))
    if face == 'front' and abs(x - w / 2 + .5) < 4 and abs(y - h / 2) < 4:
        d = abs(x - w / 2 + .5) + abs(y - h / 2)
        if d < 2.5: return RED_HI if y < h / 2 else RED_LO
        if d < 5: return GOLD_HI
    return c

def dome(x, y, w, h, face):
    c = lerp(GOLD_HI, GOLD_LO, y / max(1, h - 1))
    if face != 'top' and x % 5 == 0: c = lerp(c, (70, 44, 14), 0.6)      # fluting
    if x in (1, 2): c = lerp(c, (255, 252, 220), 0.5)
    return c

def veil(x, y, w, h, face):
    """Mail around the head, open over the eyes."""
    if face in ('top', 'bottom'): return None
    if face == 'front' and 2 * RES <= y < 5 * RES and 3 < x < w - 4:
        if abs(x - w / 2 + .5) < 2.2: return lerp(STEEL_HI, STEEL_LO, y / h)     # nose guard
        return None
    if y >= h - 2: return GOLD
    return mail(x, y, w, h, face)

def gilt(x, y, w, h, face):
    """Steel with an inlaid gold rim."""
    if x < 2 or y < 2 or x >= w - 2 or y >= h - 2:
        return lerp(GOLD_HI, GOLD_LO, y / max(1, h - 1))
    return plate(x, y, w, h, face, rivets=False)

def boss(x, y, w, h, face):
    if face in ('front', 'top', 'left', 'right'):
        c = star(x, y, (w - 1) / 2, (h - 1) / 2, min(w, h) * 0.42)
        if c: return c
    return gilt(x, y, w, h, face)

def bracer(x, y, w, h, face):
    if y % 7 == 3: return GOLD
    return leather(x, y, w, h, face)

SARACEN_BOXES = []
def sbox(slot, part, x, y, z, w, h, d, grow, paint, sway=None):
    SARACEN_BOXES.append(dict(slot=slot, part=part, pos=(x, y, z), size=(w, h, d), grow=grow, paint=paint, sway=sway))

sbox('head', 'head', -4, -8, -4, 8, 8, 8, 0.7, veil)
sbox('head', 'head', -4, -10, -4, 8, 3, 8, 1.15, turban)
sbox('head', 'head', -3, -12, -3, 6, 2, 6, 0.35, dome)
sbox('head', 'head', -2, -14, -2, 4, 2, 4, 0.1, dome)
sbox('head', 'head', -1, -16, -1, 2, 2, 2, 0.0, dome)
sbox('head', 'head', -1, -12, 5, 2, 10, 1, 0.1, sash)
sbox('chest', 'body', -4, 0, -2, 8, 12, 4, 0.55, cuirass)
sbox('chest', 'body', -4, -1, -2, 8, 2, 4, 0.9, gilt)
sbox('chest', 'body', -4, 8, -2, 8, 3, 4, 0.85, sash)
sbox('chest', 'body', -1, 10, -5, 2, 7, 1, 0.05, sash)
sbox('chest', 'body', -4, 10, -4, 8, 10, 1, 0.1, skirt, sway='front')
sbox('chest', 'body', -4, 11, 2, 8, 9, 1, 0.1, skirt, sway='back')
sbox('chest', 'body', -5, 0, 3, 10, 18, 1, -0.1, mantle, sway='cape')
for part, x, outer in (('rightArm', -3, -4), ('leftArm', -1, 0)):
    sbox('chest', part, x, -2, -2, 4, 12, 4, 0.3, fabric)
    sbox('chest', part, outer, -3, -3, 5, 4, 6, 0.25, boss)
    sbox('chest', part, outer, 1, -3, 5, 2, 6, -0.05, scales)
    sbox('chest', part, x, 5, -2, 4, 5, 4, 0.55, bracer)
    sbox('chest', part, x, 9, -2, 4, 1, 4, 0.75, gilt)
for part in ('rightLeg', 'leftLeg'):
    sbox('legs', part, -2, 0, -2, 4, 10, 4, 0.35, fabric)
    sbox('legs', part, -2, 1, -3, 4, 4, 1, 0.1, scales)
    sbox('legs', part, -2, 5, -3, 4, 3, 1, 0.4, boss)
    sbox('feet', part, -2, 7, -2, 4, 5, 4, 0.55, leather)
    sbox('feet', part, -2, 10, -5, 4, 2, 3, 0.15, leather)
    sbox('feet', part, -1, 9, -6, 2, 2, 1, 0.0, gilt)
    sbox('feet', part, -2, 7, -2, 4, 1, 4, 0.75, gilt)
sbox('legs', 'body', -4, 9, -2, 8, 3, 4, 0.4, bracer)
PIVOT = {'head': (0, 0, 0), 'body': (0, 0, 0), 'rightArm': (-5, 2, 0), 'leftArm': (5, 2, 0),
         'rightLeg': (-1.9, 12, 0), 'leftLeg': (1.9, 12, 0)}

def uv_faces(u, v, w, h, d):
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h),
            'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}

def pack(BOXES):
    """Shelves, tallest first; boxes that look alike share their place."""
    places, x, y, row = {}, 0, 0, 0
    for b in sorted(BOXES, key=lambda b: -(b['size'][1] + b['size'][2])):
        key = (b['size'], b['paint'].__name__)
        if key not in places:
            w, h, d = b['size']
            bw, bh = 2 * (w + d), h + d
            if x + bw > SHEET: x, y, row = 0, y + row, 0
            places[key] = (x, y)
            x += bw
            row = max(row, bh)
        b['uv'] = places[key]
    assert y + row <= SHEET, y + row
# --- a small renderer, for the icons and for looking at the result -------------------------------
def quads(b):
    x, y, z = b['pos']; w, h, d = b['size']; g = b['grow']; u, v = b['uv']
    px, py, pz = PIVOT[b['part']]
    x1, y1, z1, x2, y2, z2 = x - g + px, y - g + py, z - g + pz, x + w + g + px, y + h + g + py, z + d + g + pz
    p = [(x2, y1, z1), (x2, y2, z1), (x1, y2, z1), (x1, y1, z2), (x2, y1, z2), (x2, y2, z2), (x1, y2, z2), (x1, y1, z1)]
    v0, v1, v2, v3, v4, v5, v6, v7 = p
    f4, f5, f6, f7, f8, f9 = u, u + d, u + d + w, u + d + 2 * w, u + 2 * d + w, u + 2 * d + 2 * w
    f10, f11, f12 = v, v + d, v + d + h
    out = []
    for verts, (a, c, e, f), light in (([v4, v3, v7, v0], (f5, f10, f6, f11), 1.0), ([v1, v2, v6, v5], (f6, f11, f7, f10), 0.55),
                                       ([v7, v3, v6, v2], (f4, f11, f5, f12), 0.72), ([v0, v7, v2, v1], (f5, f11, f6, f12), 0.94),
                                       ([v4, v0, v1, v5], (f6, f11, f8, f12), 0.72), ([v3, v4, v5, v6], (f8, f11, f9, f12), 0.86)):
        out.append((verts, [(e, c), (a, c), (a, f), (e, f)], light))
    return out

def render(boxes, yaw, pitch, scale, size, centre, texture):
    img = Image.new('RGBA', size, (0, 0, 0, 0))
    depth = [[1e9] * size[1] for _ in range(size[0])]
    cy, sy, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
    def project(q):
        x, y, z = q[0] - centre[0], q[1] - centre[1], q[2] - centre[2]
        x, z = x * cy - z * sy, x * sy + z * cy
        y, z = y * cp + z * sp, -y * sp + z * cp
        return (size[0] / 2 + x * scale, size[1] / 2 + y * scale, z)
    todo = [(q, texture) for b in boxes for q in quads(b)]
    for (verts, uvs, light), tex in todo:
        pts = [project(q) for q in verts]
        for tri in ((0, 1, 2), (0, 2, 3)):
            (x0, y0, z0), (x1, y1, z1), (x2, y2, z2) = (pts[i] for i in tri)
            den = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2)
            if abs(den) < 1e-6: continue
            for px in range(max(0, int(min(x0, x1, x2))), min(size[0], int(max(x0, x1, x2)) + 2)):
                for py in range(max(0, int(min(y0, y1, y2))), min(size[1], int(max(y0, y1, y2)) + 2)):
                    a = ((y1 - y2) * (px + .5 - x2) + (x2 - x1) * (py + .5 - y2)) / den
                    b_ = ((y2 - y0) * (px + .5 - x2) + (x0 - x2) * (py + .5 - y2)) / den
                    c = 1 - a - b_
                    if a < -1e-4 or b_ < -1e-4 or c < -1e-4: continue
                    z = a * z0 + b_ * z1 + c * z2
                    if z >= depth[px][py]: continue
                    tu = (a * uvs[tri[0]][0] + b_ * uvs[tri[1]][0] + c * uvs[tri[2]][0]) * RES
                    tv = (a * uvs[tri[0]][1] + b_ * uvs[tri[1]][1] + c * uvs[tri[2]][1]) * RES
                    col = tex.getpixel((min(tex.width - 1, max(0, int(tu))), min(tex.height - 1, max(0, int(tv)))))
                    if col[3] == 0: continue
                    depth[px][py] = z
                    img.putpixel((px, py), clamp(tuple(col[i] * light for i in range(3))) + (255,))
    return img

def build(BOXES, name, sheet_name, cls):
    pack(BOXES)

    sheet_img = Image.new('RGBA', (SHEET * RES, SHEET * RES), (0, 0, 0, 0))
    done = set()
    for b in BOXES:
        if b['uv'] in done: continue
        done.add(b['uv'])
        for face, (ox, oy, fw, fh) in uv_faces(*b['uv'], *b['size']).items():
            W_, H_ = fw * RES, fh * RES
            for x in range(W_):
                for y in range(H_):
                    c = b['paint'](x, y, W_, H_, face)
                    if c: sheet_img.putpixel((ox * RES + x, oy * RES + y), clamp(c) + (255,))
    sheet_img.save(f'{A}/textures/models/armor/{sheet_name}.png')

    # inventory icons: each piece seen from the front and a little to the side
    for slot, piece in (('head', 'helmet'), ('chest', 'chestplate'), ('legs', 'leggings'), ('feet', 'boots')):
        mine = [b for b in BOXES if b['slot'] == slot and b['sway'] != 'cape']
        pts = [q for b in mine for verts, _, _ in quads(b) for q in verts]
        lo = [min(p[i] for p in pts) for i in range(3)]
        hi = [max(p[i] for p in pts) for i in range(3)]
        scale = 58 / max(hi[0] - lo[0], hi[1] - lo[1])
        render(mine, 0.45, 0.2, scale, (64, 64), [(lo[i] + hi[i]) / 2 for i in range(3)], sheet_img).save(f'{A}/textures/item/{name}_{piece}.png')

    # --- the Java model --------------------------------------------------------------------------
    def f(v): return f'{v:g}F'
    lines = []
    for slot in ('head', 'chest', 'legs', 'feet'):
        lines.append(f'            case {slot.upper()}:')
        for b in (b for b in BOXES if b['slot'] == slot):
            x, y, z = b['pos']; w, h, d = b['size']; u, v = b['uv']
            sway = {'front': 'front', 'back': 'back', 'cape': 'cape', None: None}[b['sway']]
            call = f'box({b["part"]}, {u}, {v}, {f(x)}, {f(y)}, {f(z)}, {w}, {h}, {d}, {f(b["grow"])})'
            if sway:
                # a flap turns about its upper edge
                call = f'{sway} = flap({u}, {v}, {f(x)}, {f(y)}, {f(z)}, {w}, {h}, {d}, {f(b["grow"])})'
            lines.append(f'                {call};')
        lines.append('                break;')
    open('src/main/java/com/example/bladewound/client/' + cls + '.java', 'w').write('''package com.example.bladewound.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.inventory.EquipmentSlotType;

import java.util.EnumMap;
import java.util.Map;

/** Generated by tools/gen_crusader.py: one model for each piece of the ''' + name + ''' armour. */
public final class ''' + cls + ''' extends BipedModel<LivingEntity> {
    private static final Map<EquipmentSlotType, ''' + cls + '''> PIECES = new EnumMap<>(EquipmentSlotType.class);

    private ModelRenderer front;
    private ModelRenderer back;
    private ModelRenderer cape;

    private ''' + cls + '''(EquipmentSlotType slot) {
        super(1.0F);
        head = empty(0, 0, 0);
        hat = empty(0, 0, 0);
        body = empty(0, 0, 0);
        rightArm = empty(-5, 2, 0);
        leftArm = empty(5, 2, 0);
        rightLeg = empty(-1.9F, 12, 0);
        leftLeg = empty(1.9F, 12, 0);
        switch (slot) {
''' + '\n'.join(lines) + '''
            default:
                break;
        }
    }

    public static ''' + cls + ''' of(EquipmentSlotType slot) {
        return PIECES.computeIfAbsent(slot, ''' + cls + '''::new);
    }

    private ModelRenderer empty(float x, float y, float z) {
        ModelRenderer part = new ModelRenderer(''' + f'{SHEET}, {SHEET}' + ''', 0, 0);
        part.setPos(x, y, z);
        return part;
    }

    private void box(ModelRenderer parent, int u, int v, float x, float y, float z, int w, int h, int d, float grow) {
        ModelRenderer part = new ModelRenderer(''' + f'{SHEET}, {SHEET}' + ''', u, v);
        part.addBox(x, y, z, w, h, d, grow);
        parent.addChild(part);
    }

    private ModelRenderer flap(int u, int v, float x, float y, float z, int w, int h, int d, float grow) {
        ModelRenderer part = new ModelRenderer(''' + f'{SHEET}, {SHEET}' + ''', u, v);
        part.setPos(0, y, z);
        part.addBox(x, 0, 0, w, h, d, grow);
        body.addChild(part);
        return part;
    }

    /** Cloth follows the legs: it is posed only now, after the wearer's pose was copied onto this model. */
    @Override
    public void renderToBuffer(MatrixStack matrix, IVertexBuilder buffer, int light, int overlay, float red,
                               float green, float blue, float alpha) {
        float forward = Math.min(0, Math.min(rightLeg.xRot, leftLeg.xRot));
        float behind = Math.max(0, Math.max(rightLeg.xRot, leftLeg.xRot));
        if (front != null) {
            front.xRot = forward - body.xRot;
            back.xRot = behind;
            cape.xRot = 0.08F + behind * 0.8F + (crouching ? 0.2F : 0);
        }
        super.renderToBuffer(matrix, buffer, light, overlay, red, green, blue, alpha);
    }
}
''')

    # a preview on a plain dummy, when asked for
    if os.environ.get('PREVIEW'):
        skin_tex = Image.new('RGBA', sheet_img.size, (150, 118, 96, 255))
        dummy = [dict(part=p, pos=pos, size=size, grow=0, uv=(0, 0)) for p, pos, size in
                 (('head', (-4, -8, -4), (8, 8, 8)), ('body', (-4, 0, -2), (8, 12, 4)), ('rightArm', (-3, -2, -2), (4, 12, 4)),
                  ('leftArm', (-1, -2, -2), (4, 12, 4)), ('rightLeg', (-2, 0, -2), (4, 12, 4)), ('leftLeg', (-2, 0, -2), (4, 12, 4)))]
        out = Image.new('RGBA', (1100, 520), (104, 128, 112, 255))
        for i, yaw in enumerate((0.0, 0.65, math.pi - 0.45)):
            out.alpha_composite(render(BOXES, yaw, 0.12, 13, (360, 500), (0, 5, 0), sheet_img), (i * 370, 10))
        out.save(f'/tmp/{name}.png')
    print(name, 'model done,', len(BOXES), 'boxes')

build(BOXES, 'crusader', 'crusader_knight', 'CrusaderModel')
build(SARACEN_BOXES, 'caliphate', 'caliphate_warrior', 'CaliphateModel')
