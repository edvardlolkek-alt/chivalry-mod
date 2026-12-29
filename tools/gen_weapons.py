"""Weapon list: writes the Java table, 3D item models (held exactly like vanilla swords), textures and names."""
import json, math, os
from PIL import Image

A = 'src/main/resources/assets/bladewound'
for d in ('textures/item', 'models/item', 'lang'): os.makedirs(f'{A}/{d}', exist_ok=True)

# id, english, russian, type, hands(1/2), size(n=normal,b=big,p=pole), reach, speed, damage, stab, overhead, shape, params
W = []
def w(*a, **p): W.append(a + (p,))
w('longsword','Longsword','Длинный меч','CUT',2,'b',3.5,0.95,7,1.25,1.0,'blade',length=.72,width=2.2,guard=6)
w('greatsword','Greatsword','Цвайхендер','CUT',2,'b',4.1,1.2,8.5,1.0,1.25,'blade',length=.76,width=2.8,guard=8)
w('messer','Messer','Мессер','CUT',2,'b',3.5,1.05,8,0.9,1.2,'blade',length=.70,width=3.0,guard=4,curve=4,single=True)
w('highland_sword','Highland Sword','Горский меч','CUT',2,'b',4.2,1.3,9,0.9,1.15,'blade',length=.74,width=4.2,guard=9)
w('dane_axe','Dane Axe','Датский топор','CHOP',2,'p',3.8,0.92,8,0.7,1.15,'axe',head=9)
w('battle_axe','Battle Axe','Боевой топор (двуручный)','CHOP',2,'b',3.0,1.05,10,0.7,1.15,'axe',head=8,double=True)
w('war_axe','War Axe','Воинский топор','CHOP',2,'b',3.4,1.1,9.5,0.8,1.15,'axe',head=9,spike=True)
w('executioners_axe',"Executioner's Axe",'Топор палача','CHOP',2,'p',4.0,1.35,11,0.6,1.2,'axe',head=12,round=True)
w('halberd','Halberd','Алебарда','CHOP',2,'p',4.4,1.2,9,1.0,1.15,'axe',head=7,spike=True,tip=True)
w('glaive','Glaive','Глефа','CUT',2,'p',4.1,0.95,7.5,1.0,1.0,'glaive')
w('poleaxe','Poleaxe','Поллэкс','CHOP',2,'p',3.8,1.1,8.5,1.15,1.15,'axe',head=6,tip=True,hammer=True)
w('polehammer','Polehammer','Боевой молот на древке','BLUNT',2,'p',4.0,1.15,8.5,1.0,1.1,'hammer',head=4,tip=True,beak=True)
w('spear','Spear','Двуручное копьё','CUT',2,'p',4.8,1.05,7,1.35,0.7,'spear')
w('goedendag','Goedendag','Годендаг','BLUNT',2,'p',3.7,1.1,8,1.2,1.0,'club',head=4,tip=True)
w('maul','Maul','Кувалда','BLUNT',2,'b',3.4,1.5,13,0.6,1.2,'hammer',head=8)
w('heavy_mace','Heavy Mace','Тяжёлая булава','BLUNT',2,'b',3.3,1.0,8.5,0.7,1.1,'mace',head=5)
w('two_handed_hammer','Two-Handed Hammer','Двуручный боевой молот','BLUNT',2,'b',3.5,1.2,10,0.8,1.15,'hammer',head=5,beak=True)
w('war_club','War Club','Боевая дубина','BLUNT',2,'b',3.6,0.9,7.5,0.8,1.0,'club',head=5,spikes=True)
w('quarterstaff','Quarterstaff','Боевой посох','BLUNT',2,'p',3.8,0.75,5,1.0,1.0,'staff')
w('sledgehammer','Sledgehammer','Кувалда инженера','BLUNT',2,'b',3.1,1.35,11,0.5,1.2,'hammer',head=6,wood=True)
w('shovel','Shovel','Лопата','BLUNT',2,'b',3.1,0.8,5,0.9,1.0,'shovel')
w('arming_sword','Arming Sword','Одноручный меч','CUT',1,'n',3.0,0.9,6,1.0,1.0,'blade',length=.66,width=2.2,guard=5)
w('short_sword','Short Sword','Короткий меч','CUT',1,'n',2.6,0.72,5,1.1,1.0,'blade',length=.48,width=2.4,guard=4)
w('falchion','Falchion','Фальшион','CUT',1,'n',2.9,0.95,7,0.8,1.1,'blade',length=.62,width=2.6,guard=4,widen=2.2,single=True)
w('cavalry_sword','Heavy Cavalry Sword','Кавалерийский палаш','CUT',1,'n',3.4,1.05,7,1.0,1.05,'blade',length=.76,width=2.0,guard=5,basket=True)
w('rapier','Rapier','Рапира','CUT',1,'n',3.3,0.82,5,1.45,0.8,'blade',length=.78,width=1.1,guard=4,basket=True)
w('dagger','Dagger','Кинжал','CUT',1,'n',2.2,0.62,4,1.2,1.0,'blade',length=.40,width=2.0,guard=4)
w('knife','Knife','Нож','CUT',1,'n',1.9,0.55,3,1.2,1.0,'blade',length=.30,width=2.0,guard=2,single=True)
w('katar','Katar','Катар','CUT',1,'n',2.1,0.6,4,1.4,0.9,'katar')
w('hand_axe','Axe','Одноручный боевой топор','CHOP',1,'n',2.8,0.9,7,0.6,1.15,'axe',head=7,short=True)
w('hatchet','Hatchet','Топорик','CHOP',1,'n',2.4,0.7,5,0.6,1.1,'axe',head=5,short=True)
w('war_pick','Pickaxe','Боевая кирка','CHOP',1,'n',2.8,1.0,7,0.8,1.2,'pick')
w('mace','Mace','Булава','BLUNT',1,'n',2.7,0.9,6.5,0.7,1.1,'mace',head=4,short=True)
w('morning_star','Morning Star','Моргенштерн','BLUNT',1,'n',2.8,1.0,7,0.7,1.1,'mace',head=4,short=True,spikes=True)
w('warhammer','Warhammer','Одноручный боевой молот','BLUNT',1,'n',2.7,0.95,6.5,0.8,1.15,'hammer',head=4,short=True,beak=True)
w('cudgel','Cudgel','Дубинка','BLUNT',1,'n',2.4,0.65,4,0.8,1.0,'club',head=3,short=True)
w('short_spear','One-Handed Spear','Одноручное копьё','CUT',1,'b',3.8,0.95,6,1.35,0.7,'spear',short=True)


# damage, attacks per second, reach (blocks), stamina per swing.
# Rules of thumb: damage x speed is about 9 one-handed and 10 two-handed; long reach costs some of it.
STATS = {
 'knife':(4,2.4,2.4,6), 'dagger':(4,2.2,2.6,6), 'katar':(5,2.0,2.5,8), 'cudgel':(5,1.8,2.7,8),
 'hatchet':(5,1.8,2.7,8), 'short_sword':(5,1.8,2.8,8), 'arming_sword':(6,1.6,3.0,10), 'falchion':(7,1.35,3.0,12),
 'cavalry_sword':(6,1.5,3.3,11), 'rapier':(5,1.8,3.4,9), 'hand_axe':(7,1.3,2.9,12), 'war_pick':(7,1.2,2.9,12),
 'mace':(7,1.25,2.9,12), 'morning_star':(8,1.1,2.9,14), 'warhammer':(7,1.25,2.8,13), 'short_spear':(5,1.5,4.0,11),
 'longsword':(8,1.35,3.5,13), 'messer':(9,1.2,3.4,14), 'greatsword':(11,0.95,3.8,18),
 'highland_sword':(13,0.75,4.1,22), 'dane_axe':(9,1.2,3.5,15), 'battle_axe':(11,1.0,3.2,18),
 'war_axe':(10,1.1,3.4,16), 'executioners_axe':(13,0.8,3.6,22), 'halberd':(10,0.95,4.2,18),
 'glaive':(8,1.2,4.0,14), 'poleaxe':(9,1.1,3.7,15), 'polehammer':(9,1.05,3.8,16), 'spear':(7,1.2,4.5,13),
 'goedendag':(9,1.1,3.6,15), 'maul':(15,0.65,3.2,26), 'heavy_mace':(10,1.05,3.3,17),
 'two_handed_hammer':(11,0.95,3.4,18), 'war_club':(8,1.3,3.5,13), 'quarterstaff':(6,1.7,3.6,9),
 'sledgehammer':(12,0.75,3.0,22), 'shovel':(6,1.4,3.0,10),
}
TINY = {'knife', 'dagger', 'katar'}
# light one-handed weapons that can be held in both hands at once
PAIRED = {'knife', 'dagger', 'katar', 'short_sword', 'hatchet', 'hand_axe', 'cudgel', 'arming_sword', 'falchion',
          'cavalry_sword', 'rapier', 'war_pick', 'mace', 'morning_star', 'warhammer'}

STEEL=(196,201,210); LIGHT=(236,240,246); DARK=(112,118,130); WOOD=(132,92,52); WOODD=(96,64,36); GOLD=(200,164,74); LEATHER=(84,52,36)

def colour(shape, p, u, v):
    """u: pixels along the weapon from the grip end (0..36), v: signed pixels across it."""
    L = 36.0; a = abs(v)
    steel = LIGHT if v < -0.6 else STEEL if v < 0.9 else DARK
    wood = WOOD if v < 0.3 else WOODD
    if shape == 'blade':
        start = L - p['length'] * L
        if start <= u <= L:
            t = (u - start) / (L - start)
            half = (p['width'] + p.get('widen', 0) * t) 
            if t > 0.85: half *= max(0.15, (1 - t) / 0.15)
            c = v - p.get('curve', 0) * t * t
            if p.get('single'):
                if -half <= c <= half * 0.6: return LIGHT if c < -half * 0.4 else DARK if c > 0.1 else STEEL
            elif abs(c) <= half:
                return LIGHT if c < -0.4 else DARK if c > 0.9 else STEEL
        if start - 2 <= u < start and a <= p['guard']: return GOLD
        if p.get('basket') and start - 7 <= u < start and 2.2 <= a <= 3.8: return GOLD
        if start - 9 <= u < start - 2 and a <= 1.2: return LEATHER
        if start - 12 <= u < start - 9 and a <= 2: return GOLD
        return None
    if shape == 'katar':
        if 8 <= u <= 11 and a <= 6: return LEATHER
        if 0 <= u <= 11 and 4.5 <= a <= 6: return DARK
        if 11 < u <= 30 and a <= 4.2 * (30 - u) / 19 + 0.4: return steel
        return None
    short = p.get('short', False)
    lo, hi = (6, 30) if short else (0, 36)
    head = p.get('head', 5)
    top = hi - (5 if p.get('tip') else 1)
    if shape == 'spear':
        if hi - 9 <= u <= hi and a <= 3.6 * min((u - (hi - 9)) / 3, (hi - u) / 6): return steel
        if lo <= u < hi - 8 and a <= 1.2: return wood
        return None
    if shape == 'glaive':
        if 22 <= u <= 36:
            t = (u - 22) / 14
            if -2 <= v <= 5 * (1 - t * t): return LIGHT if v > 2 else STEEL if v > 0 else DARK
        if 20 <= u < 22 and a <= 3: return GOLD
        return wood if u < 20 and a <= 1.2 else None
    if shape == 'staff':
        if a <= 1.5 and 0 <= u <= 36: return steel if (u < 4 or u > 32) else wood
        return None
    if shape == 'shovel':
        if 25 <= u <= 36 and a <= (5 if u < 33 else 5 - (u - 33)): return steel
        if 0 <= u < 25 and a <= 1.2: return wood
        if u < 2 and a <= 3.5: return wood
        return None
    if shape == 'pick':
        c = top - 3 - (v * v) / 16
        if a <= 11 and c - 1.6 <= u <= c + 1.6: return steel
        return wood if lo <= u <= top and a <= 1.3 else None
    if shape == 'axe':
        y = top - head * 0.55
        du = u - y
        reach = head * 1.15
        def blade(s):
            x = v * s
            if not 1 <= x <= reach: return False
            spread = head * (0.25 + 0.55 * (x / reach))
            if p.get('round'): return (du / (head * 0.75)) ** 2 + ((x - 2) / reach) ** 2 <= 1
            return -spread <= du <= spread * 0.75
        if blade(1) or (p.get('double') and blade(-1)): return LIGHT if a > reach - 2 else STEEL
        if p.get('hammer') and -head * 0.9 <= v < -1 and abs(du) <= 2.2: return DARK
        if p.get('spike') and not p.get('double') and -head <= v < -1 and abs(du) <= 1.6 * (1 + v / head): return steel
        if p.get('tip') and top < u <= hi and a <= 1.8 * (hi - u) / 5 + 0.3: return steel
        return wood if lo <= u <= top and a <= 1.3 else None
    if shape == 'hammer':
        y = top - head * 0.6
        du = u - y
        metal = DARK if p.get('wood') and a > head - 1 else steel
        if abs(du) <= head * 0.6:
            if p.get('beak'):
                if -1 <= v <= head * 0.9: return metal
                if -head * 1.9 <= v < -1 and abs(du + (v + 1) * 0.15) <= 2.2 * (1 + v / (head * 1.9)): return metal
            elif a <= head: return metal
        if p.get('tip') and top < u <= hi and a <= 1.8 * (hi - u) / 5 + 0.3: return steel
        return wood if lo <= u <= top and a <= 1.3 else None
    if shape == 'mace':
        cu = top - head
        d = math.hypot(u - cu, v)
        if d <= head: return LIGHT if v < -head * 0.3 else STEEL if v < head * 0.4 else DARK
        if d <= head + 3:
            ang = math.atan2(v, u - cu)
            n = 8 if p.get('spikes') else 4
            if abs(math.sin(ang * n / 2)) < 0.3 and (p.get('spikes') or d <= head + 1.6): return steel
        return wood if lo <= u <= cu and a <= 1.3 else None
    if shape == 'club':
        start = lo + 8
        if start <= u <= top:
            half = 1.3 + (head - 1.3) * (u - start) / (top - start)
            if a <= half:
                if u >= top - 3: return steel
                return wood
            if p.get('spikes') and u > top - 10 and a <= half + 2 and int(u) % 4 == 0: return STEEL
        if p.get('tip') and top < u <= hi and a <= 1.6 * (hi - u) / 5 + 0.3: return steel
        return wood if lo <= u < start and a <= 1.3 else None

def noise(x, y):
    return ((x * 73856093) ^ (y * 19349663)) % 97 / 97.0

def mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))

def texture(shape, p, size=64):
    k = size / 32.0
    r = math.sqrt(2)
    cells = {}
    for x in range(size):
        for y in range(size):
            dx, dy = (x + .5) / k - 3, 29 - (y + .5) / k
            u = (dx + dy) / r
            v = (dx - dy) / r
            c = colour(shape, p, u, v)
            if c is None: continue
            material = ('brass' if c == GOLD else 'leather' if c == LEATHER else
                        'wood' if c in (WOOD, WOODD) else 'steel')
            cells[(x, y)] = (material, u, v)
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    def depth(x, y, sx, sy, material):
        for i in range(1, 5):
            other = cells.get((x + sx * i, y + sy * i))
            if other is None or other[0] != material: return i
        return 5
    # hafted weapons get a leather grip where the hand is
    hafted = sum(1 for m, _, _ in cells.values() if m == 'leather') == 0
    for key, (material, u, v) in list(cells.items()):
        if hafted and material == 'wood' and 5 < u < 12 and abs(v) < 2.2:
            cells[key] = ('leather', u, v)
    for (x, y), (material, u, v) in cells.items():
        lit = depth(x, y, -1, -1, material)      # distance to the edge facing the light
        shade = depth(x, y, 1, 1, material)
        n = noise(x, y)
        if material == 'steel':
            c = mix((108, 118, 138), (204, 212, 224), 0.25 + u / 48 + 0.12 * math.sin(u * 0.45 - v * 0.6))
            if lit <= 2: c = mix(c, (255, 255, 255), 0.85 - 0.3 * (lit - 1))
            elif shade <= 2: c = mix(c, (62, 68, 88), 0.75 - 0.3 * (shade - 1))
            if shape == 'blade' and abs(v - p.get('curve', 0) * max(0, (u - 14) / 22) ** 2) < 0.45 \
                    and 36 - p['length'] * 36 + 1 < u < 36 - 7 and p['width'] >= 2:
                c = mix(c, (84, 92, 112), 0.65)          # fuller
            c = mix(c, (96, 104, 120), 0.35 if n > 0.93 else 0)
        elif material == 'wood':
            grain = math.sin(v * 4.2 + math.sin(u * 0.7) * 2.2)
            c = mix((104, 68, 38), (156, 112, 66), 0.5 + 0.5 * grain)
            if lit <= 2: c = mix(c, (202, 160, 102), 0.6)
            elif shade <= 2: c = mix(c, (52, 32, 20), 0.6)
            if n > 0.9: c = mix(c, (70, 44, 26), 0.6)
        elif material == 'leather':
            c = (92, 52, 34) if (u + v * 0.9) % 2.2 > 0.7 else (46, 26, 20)
            if lit <= 1: c = mix(c, (160, 104, 66), 0.5)
            elif shade <= 2: c = mix(c, (28, 16, 14), 0.5)
        else:
            c = mix((150, 112, 42), (224, 186, 92), 0.5 + 0.35 * math.sin(u * 1.3 + v))
            if lit <= 2: c = mix(c, (255, 240, 180), 0.75)
            elif shade <= 2: c = mix(c, (92, 62, 24), 0.7)
        img.putpixel((x, y), c + (255,))
    # outline tinted by the material next to it
    src = img.copy()
    for x in range(size):
        for y in range(size):
            if src.getpixel((x, y))[3]: continue
            near = [src.getpixel((x+i, y+j)) for i, j in ((1,0),(-1,0),(0,1),(0,-1))
                    if 0 <= x+i < size and 0 <= y+j < size]
            near = [c for c in near if c[3]]
            if near:
                img.putpixel((x, y), mix(near[0][:3], (16, 12, 18), 0.82) + (255,))
    return img

# ---- 3D models: real boxes instead of an extruded sprite. Units are skin pixels, y along the weapon,
# 0 = the right hand, x = towards the cutting edge, z = thickness.
UNIT = 1.6   # model units are shrunk by this and scaled back up by the display transform

def materials():
    base = {'steel': (176, 184, 198), 'edge': (222, 228, 238), 'dark': (92, 98, 112),
            'wood': (128, 86, 50), 'leather': (74, 44, 30), 'brass': (188, 148, 66)}
    for name, c in base.items():
        img = Image.new('RGBA', (16, 16))
        for x in range(16):
            for y in range(16):
                t = noise(x * 3 + 1, y * 7 + 2)
                col = mix(c, (255, 255, 255) if t > .5 else (0, 0, 0), abs(t - .5) * .22)
                if name == 'wood' and (x * 5 + y // 5) % 7 < 2: col = mix(col, (50, 30, 18), .35)
                if name == 'leather' and (x + y) % 4 == 0: col = mix(col, (170, 115, 75), .4)
                if name in ('steel', 'brass') and (y - x) % 11 == 0: col = mix(col, (255, 255, 255), .25)
                img.putpixel((x, y), col + (255,))
        img.save(f'{A}/textures/item/m_{name}.png')
    return list(base)

# length above the hand, length below, head size -- per weapon
SIZES = {
 'longsword':(22,8), 'greatsword':(27,8), 'messer':(21,8), 'highland_sword':(30,9),
 'dane_axe':(24,8), 'battle_axe':(18,7), 'war_axe':(20,7), 'executioners_axe':(24,8), 'halberd':(27,10),
 'glaive':(27,9), 'poleaxe':(23,9), 'polehammer':(24,9), 'spear':(29,10), 'goedendag':(22,8),
 'maul':(20,7), 'heavy_mace':(17,6), 'two_handed_hammer':(20,7), 'war_club':(20,6), 'quarterstaff':(19,14),
 'sledgehammer':(19,7), 'shovel':(19,8), 'arming_sword':(17,4.2), 'short_sword':(13,4.2), 'falchion':(16,4.2),
 'cavalry_sword':(20,4.2), 'rapier':(21,4.2), 'dagger':(10,3), 'knife':(8,3), 'katar':(10,2), 'hand_axe':(12,4),
 'hatchet':(10,3), 'war_pick':(13,4), 'mace':(12,4), 'morning_star':(12,4), 'warhammer':(12,4),
 'cudgel':(11,3), 'short_spear':(23,9),
}

def boxes(wid, shape, p):
    out = []
    def box(x0, x1, y0, y1, z, mat, rot=None):
        out.append((x0, y0, -z / 2, x1, y1, z / 2, mat, rot))
    top, low = SIZES[wid]
    head = p.get('head', 5)
    def shaft(y1, thick=1.4):
        box(-thick / 2, thick / 2, -low, y1, thick, 'wood')
        box(-thick / 2 - .2, thick / 2 + .2, -2.5, 2.5, thick + .4, 'leather')
        box(-thick / 2 - .15, thick / 2 + .15, -low, -low + 1.2, thick + .3, 'dark')
    def point(y0, y1, half):       # a tapering spike on top
        n = 4
        for i in range(n):
            h = half * (1 - i / n)
            box(-h, h, y0 + (y1 - y0) * i / n, y0 + (y1 - y0) * (i + 1) / n, max(.5, h), 'steel')
    if shape == 'blade':
        w = p['width'] * (.75 if wid != 'rapier' else .55)
        hilt = low - 1.4
        box(-.8, .8, -hilt, 3, 1.6, 'leather')     # the fist is at 0, well under the guard
        box(-1.1, 1.1, -low, -hilt, 1.8, 'brass')
        g = p['guard'] * .72
        box(-g, g, 3, 4.4, 2.2, 'brass')
        if p.get('basket'):
            box(g - .7, g, -2.8, 3, .8, 'brass'); box(.8, g, -3.4, -2.8, .8, 'brass')
        if wid in ('longsword', 'greatsword', 'highland_sword'):
            box(-g - .5, -g + .5, 2.6, 4.8, 2.5, 'brass'); box(g - .5, g + .5, 2.6, 4.8, 2.5, 'brass')
        n = 10
        start, end = 4.4, top - 2
        for i in range(n):
            t = (i + .5) / n
            c = p.get('curve', 0) * .7 * t * t
            half = w + p.get('widen', 0) * .7 * t
            a, b = start + (end - start) * i / n, start + (end - start) * (i + 1) / n
            if p.get('single'):
                box(c - half * .8, c, a, b, 1.3, 'dark')
                box(c, c + half, a, b, .9, 'edge')
            else:
                box(c - half, c - half * .45, a, b, .8, 'edge')
                box(c - half * .45, c + half * .45, a, b, 1.3, 'steel')
                box(c + half * .45, c + half, a, b, .8, 'edge')
                if t < .7 and w > 1.2: box(c - .25, c + .25, a, b, 1.45, 'dark')
        c = p.get('curve', 0) * .7
        half = w + p.get('widen', 0) * .7
        for i, f in enumerate((.82, .55, .28)):
            box(c - half * f, c + half * f, end + i, end + i + 1, .8, 'edge')
    elif shape == 'katar':
        box(-3, -2.2, -3, 4, .9, 'dark'); box(2.2, 3, -3, 4, .9, 'dark')
        box(-2.2, 2.2, -.6, .6, 1.2, 'leather'); box(-3, 3, 3.2, 4.4, 1.1, 'brass')
        for i, h in enumerate((2.2, 1.7, 1.2, .7, .3)):
            box(-h, h, 4.4 + i * 1.3, 4.4 + (i + 1) * 1.3, .7, 'edge')
    elif shape == 'spear':
        shaft(top - 7)
        box(-1, 1, top - 8, top - 6.5, 1.9, 'dark')
        for i, h in enumerate((1.2, 1.9, 1.6, 1.2, .8, .4)):
            box(-h, h, top - 6.5 + i, top - 5.5 + i, .7, 'edge')
    elif shape == 'glaive':
        shaft(top - 12)
        box(-1.2, 1.2, top - 13, top - 11.5, 2, 'brass')
        for i, (a, b) in enumerate(((-.8, 2.0), (-.9, 2.6), (-1, 3.0), (-.8, 3.1), (-.4, 3.0), (.2, 2.7), (.9, 2.3))):
            y = top - 11.5 + i * 1.65
            box(a, b - 1, y, y + 1.65, .9, 'steel'); box(b - 1, b, y, y + 1.65, .45, 'edge')
    elif shape == 'staff':
        box(-.8, .8, -low, top, 1.6, 'wood')
        box(-1, 1, -low, -low + 2.5, 2, 'dark'); box(-1, 1, top - 2.5, top, 2, 'dark')
        box(-1, 1, -2.5, 2.5, 2, 'leather'); box(-1, 1, 7, 11, 2, 'leather')
    elif shape == 'shovel':
        shaft(top - 7)
        box(-2.5, 2.5, -low - 1, -low + .4, 1.2, 'wood')
        box(-1, 1, top - 8, top - 6, 1.8, 'dark')
        box(-3, 3, top - 6, top - 1.5, .7, 'steel'); box(-2.2, 2.2, top - 1.5, top, .6, 'edge')
    elif shape == 'pick':
        shaft(top - 1)
        box(-1.3, 1.3, top - 3, top, 2.2, 'dark')
        for s in (-1, 1):
            for i in range(4):
                a, b = s * (1.3 + i * 1.6), s * (1.3 + (i + 1) * 1.6)
                drop = i * i * .28
                th = 1.6 - i * .35
                box(min(a, b), max(a, b), top - 1.5 - drop - th / 2, top - 1.5 - drop + th / 2, max(.5, th - .2), 'steel')
    elif shape == 'axe':
        tipped = p.get('tip')
        eye = top - (7 if tipped else 2) - head * .3
        shaft(eye + head * .5)
        box(-1.1, 1.1, eye - 1.6, eye + 1.6, 2, 'dark')
        def bit(s):
            steps = 4
            reach = head * .85
            for i in range(steps):
                a, b = s * (1.1 + reach * i / steps), s * (1.1 + reach * (i + 1) / steps)
                f = (i + 1) / steps
                up = head * (.18 + .32 * f); down = head * (.18 + (.62 if not p.get('round') else .42) * f)
                if p.get('round'): up = head * (.3 + .45 * math.sin(f * 2.2)); down = up
                if i == steps - 1: up *= .85; down *= .85
                box(min(a, b), max(a, b), eye - down, eye + up, .9 - .12 * i, 'edge' if i == steps - 1 else 'steel')
        bit(1)
        if p.get('double'): bit(-1)
        elif p.get('hammer'):
            box(-3.2, -1.1, eye - 1, eye + 1, 1.8, 'steel'); box(-4, -3.2, eye - 1.4, eye + 1.4, 2.4, 'dark')
        elif p.get('spike'):
            for i in range(3):
                h = 1.1 - i * .35
                box(-1.1 - (i + 1) * 1.4, -1.1 - i * 1.4, eye - h, eye + h, max(.5, h), 'steel')
        if tipped:
            box(-.9, .9, eye + head * .5, eye + head * .5 + 1.4, 1.8, 'dark')
            point(eye + head * .5 + 1.4, top, 1.1)
    elif shape == 'hammer':
        tipped = p.get('tip')
        y = top - (6 if tipped else 0) - head * .45
        shaft(y)
        wooden = p.get('wood')
        h = head * .42
        front = 'wood' if wooden else 'steel'
        if p.get('beak'):
            box(-1.2, 1.2, y - 1.6, y + 1.6, 2.4, 'dark')
            box(1.2, 3.4, y - 1.3, y + 1.3, 2.2, 'steel'); box(3.4, 4.4, y - 1.8, y + 1.8, 3, 'edge')
            for i in range(4):
                th = 1.8 - i * .4
                box(-1.2 - (i + 1) * 1.3, -1.2 - i * 1.3, y - th / 2 - i * .25, y + th / 2 - i * .25, max(.5, th - .3), 'steel')
        else:
            z = head * .75
            box(-head * .8, head * .8, y - h, y + h, z, front)
            for s in (-1, 1):
                a, b = s * head * .8, s * (head * .8 + 1.1)
                box(min(a, b), max(a, b), y - h - .35, y + h + .35, z + .7, 'dark')
        if tipped:
            box(-.9, .9, y + 1.6, y + 2.8, 1.8, 'dark'); point(y + 2.8, top, 1.1)
    elif shape == 'mace':
        r = head * .55
        y = top - r - 1.5
        shaft(y - r)
        box(-r * .7, r * .7, y - r, y + r, r * 1.4, 'dark')
        if p.get('spikes'):
            box(-r - 2, r + 2, y - .45, y + .45, .9, 'edge'); box(-.45, .45, y - .45, y + .45, (r + 2) * 2, 'edge')
            box(-r - 1.6, r + 1.6, y - .4, y + .4, .8, 'edge', 45); box(-r - 1.6, r + 1.6, y - .4, y + .4, .8, 'edge', -45)
        else:
            for a, b in ((-r - 1.2, -r * .7), (r * .7, r + 1.2)):
                box(a, b, y - r * .75, y + r * .75, .9, 'steel')
            box(-.45, .45, y - r * .75, y + r * .75, (r + 1.2) * 2, 'steel')
        point(y + r, top, .8)
    elif shape == 'club':
        base = -low
        box(-.7, .7, base, 3, 1.4, 'wood'); box(-.9, .9, -2.5, 2.5, 1.8, 'leather')
        end = top - (5 if p.get('tip') else 0)
        for i in range(4):
            half = .8 + (head * .42 - .8) * (i + 1) / 4
            a, b = 3 + (end - 3) * i / 4, 3 + (end - 3) * (i + 1) / 4
            box(-half, half, a, b, half * 2, 'wood')
        h = head * .42
        box(-h - .25, h + .25, end - 3.5, end - 2, h * 2 + .5, 'dark')
        if p.get('spikes'):
            for y in (end - 6.5, end - 1):
                box(-h - 1.3, h + 1.3, y - .4, y + .4, .8, 'edge'); box(-.4, .4, y - .4, y + .4, (h + 1.3) * 2, 'edge')
        if p.get('tip'): point(end, top, 1.1)
    if shape in ('axe', 'glaive') or p.get('single'):   # the cutting edge points the other way
        out = [(-x1, y0, z0, -x0, y1, z1, mat, rot) for x0, y0, z0, x1, y1, z1, mat, rot in out]
    return out

def element(b):
    x0, y0, z0, x1, y1, z1, mat, rot = b
    lo = [round(8 + v / UNIT, 3) for v in (x0, y0, z0)]
    hi = [round(8 + v / UNIT, 3) for v in (x1, y1, z1)]
    dx, dy, dz = [min(16, max(1, round((hi[i] - lo[i]) * UNIT, 2))) for i in range(3)]
    size = {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}
    e = {"from": lo, "to": hi, "faces": {f: {"uv": [0, 0, s[0], s[1]], "texture": "#" + mat} for f, s in size.items()}}
    if rot:
        e["rotation"] = {"origin": [8, round((lo[1] + hi[1]) / 2, 3), 8], "axis": "y" if False else "z", "angle": rot}
    assert all(-16 <= v <= 32 for v in lo + hi), b
    return e

SWORDS = {'longsword', 'greatsword', 'messer', 'highland_sword', 'arming_sword', 'short_sword', 'falchion',
          'cavalry_sword', 'rapier'}

# ---- display: the same transforms as vanilla item/handheld, mapped onto a model that stands upright
def mul(a, b): return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
def rot(x, y, z):
    def r(axis, deg):
        c, sn = math.cos(math.radians(deg)), math.sin(math.radians(deg))
        m = [[1, 0, 0], [0, 1, 0], [0, 0, 1]]
        i, j = {0: (1, 2), 1: (2, 0), 2: (0, 1)}[axis]
        m[i][i] = c; m[j][j] = c; m[i][j] = -sn; m[j][i] = sn
        return m
    return mul(mul(r(0, x), r(1, y)), r(2, z))

GRIP = (-4.5, -4.5, 0)   # where the handle is on a vanilla sword sprite

def held(z, translation, scale, k, left):
    """z, translation, scale: the vanilla values. Our blade points up, the sprite's points diagonally."""
    m = rot(0, -90, z)
    t = [round(translation[i] + scale * sum(m[i][j] * GRIP[j] for j in range(3)), 3) for i in range(3)]
    side = 90 if left else -90
    turn = -(z - 45) if left else z - 45
    return {"rotation": [0, side, turn], "translation": t, "scale": [round(scale * UNIT * k, 3)] * 3}

def display(wid, blocking):
    total = sum(SIZES[wid])
    k3 = min(1.0, max(.82, 34 / total))
    k1 = min(1.0, 25 / total)
    d = {"thirdperson_righthand": held(55, (0, 4, .5), .85, k3, False),
         "thirdperson_lefthand": held(55, (0, 4, .5), .85, k3, True),
         "firstperson_righthand": held(25, (1.13, 3.2, 1.13), .68, k1, False),
         "firstperson_lefthand": held(25, (1.13, 3.2, 1.13), .68, k1, True),
         "ground": {"rotation": [0, 0, 90], "translation": [0, 2, 0], "scale": [.8] * 3}}
    if blocking:   # the blade across the view, like the old sword block
        d["firstperson_righthand"] = {"rotation": [0, 15, 62], "translation": [-3.5, 3.2, -0.5],
                                      "scale": [round(UNIT * .62 * k1, 3)] * 3}
        d["firstperson_lefthand"] = d["firstperson_righthand"]     # mirrored by the game: a pair crosses
    return d

def model(wid, shape, p, mats, blocking=False):
    base = {"textures": dict({m: f"bladewound:item/m_{m}" for m in mats}, particle="bladewound:item/m_steel"),
            "elements": [element(b) for b in boxes(wid, shape, p)], "display": display(wid, blocking)}
    icon = {"loader": "forge:item-layers", "textures": {"layer0": f"bladewound:item/{wid}"}}
    out = {"loader": "forge:separate-perspective", "gui_light": "front",
           "textures": {"particle": "bladewound:item/m_steel"},
           "base": base, "perspectives": {"gui": icon, "fixed": icon}}
    if not blocking:
        out["overrides"] = [{"predicate": {"bladewound:blocking": 1}, "model": f"bladewound:item/{wid}_blocking"}]
    return out

mats = materials()
rows = []
names = {'ru_ru': {}, 'en_us': {}}
for wid, en, ru, kind, hands, size, reach, speed, dmg, stab, over, shape, p in W:
    texture(shape, p).save(f'{A}/textures/item/{wid}.png')
    json.dump(model(wid, shape, p, mats), open(f'{A}/models/item/{wid}.json', 'w'))
    if True:
        json.dump(model(wid, shape, p, mats, True), open(f'{A}/models/item/{wid}_blocking.json', 'w'))
    dm, aps, reach, stamina = STATS[wid]
    block = .7 if hands == 2 else .35 if wid in TINY else .55 if wid in SWORDS else .45
    rows.append(f'        add("{wid}", Kind.{kind}, {dm}, {aps}F, {reach}D, {stamina}, {"true" if hands == 2 else "false"}, {block}F, {"true" if wid in PAIRED else "false"});')
    names['en_us']['item.bladewound.' + wid] = en
    names['ru_ru']['item.bladewound.' + wid] = ru

extra = {
 'en_us': ['Blade & Wound weapons', 'Cutting: may cause bleeding', 'Chopping: may break armour', 'Blunt: may break bones',
           'Right click: block', 'COUNTER +2', 'Ready', '%s was bled dry'],
 'ru_ru': ['Оружие Blade & Wound', 'Режущее: может вызвать кровотечение', 'Рубящее: может расколоть броню',
           'Дробящее: может сломать кости', 'ПКМ: блок', 'КОНТРАТАКА +2', 'Готов', '%s истёк кровью']}
keys = ['itemGroup.bladewound', 'bladewound.kind.cut', 'bladewound.kind.chop', 'bladewound.kind.blunt',
        'bladewound.block', 'bladewound.counter', 'bladewound.ready', 'death.attack.bladewound.bleed']
for lang, table in names.items():
    table.update(zip(keys, extra[lang]))
    json.dump(table, open(f'{A}/lang/{lang}.json', 'w'), ensure_ascii=False, indent=2)

open('src/main/java/com/example/bladewound/WeaponTable.java', 'w').write("""package com.example.bladewound;

import java.util.LinkedHashMap;
import java.util.Map;

/** Generated by tools/gen_weapons.py. Edit the numbers there. */
public final class WeaponTable {
    public static final class Stats {
        public final Kind kind;
        public final int damage;
        public final float speed;
        public final double reach;
        public final int stamina;
        public final boolean twoHanded;
        /** Share of a hit this weapon stops when blocking. */
        public final float block;
        /** Can be held in both hands. */
        public final boolean paired;

        private Stats(Kind kind, int damage, float speed, double reach, int stamina, boolean twoHanded, float block,
                      boolean paired) {
            this.kind = kind;
            this.damage = damage;
            this.speed = speed;
            this.reach = reach;
            this.stamina = stamina;
            this.twoHanded = twoHanded;
            this.block = block;
            this.paired = paired;
        }
    }

    public static final Map<String, Stats> ALL = new LinkedHashMap<>();

    static {
""" + '\n'.join(rows) + """
    }

    private WeaponTable() {
    }

    private static void add(String id, Kind kind, int damage, float speed, double reach, int stamina,
                            boolean twoHanded, float block, boolean paired) {
        ALL.put(id, new Stats(kind, damage, speed, reach, stamina, twoHanded, block, paired));
    }
}
""")
print(len(W), 'weapons')

os.makedirs(f'{A}/textures/gui', exist_ok=True)
exec(open('tools/gen_hud.py').read())
exec(open('tools/gen_extra.py').read())
