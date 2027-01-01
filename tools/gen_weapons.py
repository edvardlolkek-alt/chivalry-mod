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


# Legendary weapons of the lords of old; their pictures are drawn in gen_legend.py
w('naugladur_hammer','Hammer of Naugladur','Молот Наугладура','BLUNT',2,'b',0,0,0,0,0,'hammer',head=8)
w('turin_hammer','Hammer of Turin the Stonecutter','Молот Турина Камнетеса','BLUNT',2,'b',0,0,0,0,0,'hammer',head=7)
w('magni_axe','Axe of Magni','Секира Магни','CHOP',2,'b',0,0,0,0,0,'axe',head=10,double=True)
w('maximus_gladius','Gladius of Maximus','Гладиус Максимуса','CUT',1,'n',0,0,0,0,0,'blade',length=.50,width=2.8,guard=4)
w('tarim_sword','Sword of Khal-Tarim','Меч Кхал-Тарима','CUT',2,'b',0,0,0,0,0,'blade',length=.76,width=3.2,guard=7)

# damage, attacks per second, reach (blocks), stamina per swing.
# Rules of thumb: damage x speed is about 9 one-handed (they may carry a shield) and 11 two-handed;
# a very long reach costs some of it; quick weapons are poor against armour, heavy ones against duellists.
STATS = {
 'knife':(4,2.4,2.1,6), 'dagger':(4,2.3,2.3,6), 'katar':(5,1.9,2.3,8), 'cudgel':(5,1.8,2.6,8),
 'hatchet':(5,1.8,2.6,8), 'short_sword':(5,1.9,2.7,8), 'arming_sword':(6,1.55,3.2,10), 'falchion':(7,1.3,3.1,12),
 'cavalry_sword':(6,1.45,3.6,11), 'rapier':(5,1.7,3.7,10), 'hand_axe':(7,1.3,2.9,12), 'war_pick':(7,1.25,3.0,12),
 'mace':(7,1.25,3.0,12), 'morning_star':(8,1.1,3.1,14), 'warhammer':(7,1.25,2.9,12), 'short_spear':(6,1.35,4.2,11),
 'longsword':(8,1.4,3.8,13), 'messer':(9,1.25,3.7,14), 'greatsword':(11,1.0,4.4,18),
 'highland_sword':(13,0.82,4.8,22), 'dane_axe':(10,1.1,4.2,16), 'battle_axe':(11,1.0,3.6,18),
 'war_axe':(10,1.1,3.8,16), 'executioners_axe':(13,0.82,4.0,22), 'halberd':(10,1.0,4.8,18),
 'glaive':(8,1.25,4.7,14), 'poleaxe':(9,1.2,4.3,15), 'polehammer':(9,1.15,4.4,16), 'spear':(7,1.3,5.2,13),
 'goedendag':(9,1.2,4.1,15), 'maul':(13,0.75,3.5,24), 'heavy_mace':(10,1.05,3.6,17),
 'two_handed_hammer':(11,0.95,3.8,18), 'war_club':(8,1.35,3.9,13), 'quarterstaff':(6,1.7,4.2,9),
 'sledgehammer':(11,0.85,3.3,21), 'shovel':(7,1.3,3.3,11),
 'naugladur_hammer':(13,0.9,3.9,21), 'turin_hammer':(12,0.95,4.0,20), 'magni_axe':(12,0.95,4.1,20),
 'maximus_gladius':(7,1.65,2.9,9), 'tarim_sword':(12,0.95,4.6,18),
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
        if hi - 12 <= u <= hi and a <= 3.4 * min((u - (hi - 12)) / 4, (hi - u) / 8) + .35: return steel
        if lo <= u < hi - 11 and a <= 1.2: return wood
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

def texture(shape, p, size=64, size_of='n'):
    k = size / 32.0
    r = math.sqrt(2)
    cells = {}
    for x in range(size):
        for y in range(size):
            dx, dy = (x + .5) / k - 4, 28 - (y + .5) / k
            u = (dx + dy) / r * 1.08
            v = (dx - dy) / r * 1.08
            if shape in ('axe', 'glaive') or p.get('single'):
                v = -v          # the edge must face the upper left, like a vanilla axe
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
    # fittings: a ring below the head, langets along the haft, a shod butt, and a red wrap on pole arms
    if hafted and shape != 'staff':
        low = 6 if p.get('short') else 0
        high = (30 if p.get('short') else 36) - (5 if p.get('tip') else 1)
        for key, (material, u, v) in list(cells.items()):
            if material != 'wood': continue
            if u < low + 2.2: cells[key] = ('steel', u, v)
            elif high - 13 < u <= high - 11.6 or 12 <= u < 13.2: cells[key] = ('brass', u, v)
            elif high - 11 < u and abs(v) < 0.45: cells[key] = ('steel', u, v)
            elif not p.get('short') and size_of == 'p' and high - 16 < u <= high - 13: cells[key] = ('cloth', u, v)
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
                c = mix(c, (52, 60, 84), 0.75)           # fuller, with runes cut into it
                if 0.9 < u % 3.4 < 1.7: c = (214, 176, 92)
            # two facets either side of a ridge, and a framed face on heavy heads
            if shape == 'blade' and lit > 2 and shade > 2:
                c = mix(c, (255, 255, 255), 0.22) if v < -0.5 else mix(c, (70, 78, 102), 0.22) if v > 0.5 else c
            elif shape != 'blade' and (lit == 4 or shade == 4): c = mix(c, (58, 64, 86), 0.5)
            elif shape != 'blade' and lit == 3: c = mix(c, (255, 255, 255), 0.35)
            c = mix(c, (96, 104, 120), 0.35 if n > 0.93 else 0)
        elif material == 'wood':
            grain = math.sin(v * 4.2 + math.sin(u * 0.7) * 2.2)
            c = mix((104, 68, 38), (156, 112, 66), 0.5 + 0.5 * grain)
            if lit <= 2: c = mix(c, (202, 160, 102), 0.6)
            elif shade <= 2: c = mix(c, (52, 32, 20), 0.6)
            if n > 0.9: c = mix(c, (70, 44, 26), 0.6)
        elif material == 'cloth':
            c = mix((190, 40, 40), (104, 14, 28), 0.5 + 0.5 * math.sin(u * 2.4 + v))
        elif material == 'leather':
            c = (92, 52, 34) if (u + v * 0.9) % 2.2 > 0.7 else (46, 26, 20)
            if lit <= 1: c = mix(c, (160, 104, 66), 0.5)
            elif shade <= 2: c = mix(c, (28, 16, 14), 0.5)
        else:
            c = mix((150, 112, 42), (224, 186, 92), 0.5 + 0.35 * math.sin(u * 1.3 + v))
            if lit <= 2: c = mix(c, (255, 240, 180), 0.75)
            elif shade <= 2: c = mix(c, (92, 62, 24), 0.7)
        img.putpixel((x, y), c + (255,))
    # a red stone where the guard crosses the grip and in the pommel
    if shape == 'blade' and p['width'] >= 1.9:
        start = 36 - p['length'] * 36
        for at in (start - 1.0, start - 10.5):
            for (x, y), (material, u, v) in cells.items():
                d = math.hypot(u - at, v)
                if d < 1.25 and material == 'brass':
                    img.putpixel((x, y), ((255, 150, 140) if d < 0.55 and v < 0 else (176, 24, 40)) + (255,))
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

SWORDS = {'longsword', 'greatsword', 'messer', 'highland_sword', 'arming_sword', 'short_sword', 'falchion',
          'cavalry_sword', 'rapier', 'maximus_gladius', 'tarim_sword'}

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

GRIP = (-4.5, -4.5, 0)   # where the hand is on a vanilla sword sprite
# real overall length in metres; a block is a metre
LENGTH = dict(knife=.32, dagger=.45, katar=.48, cudgel=.65, hatchet=.6, short_sword=.75, maximus_gladius=.75,
    arming_sword=1.0, hand_axe=.8, mace=.75, warhammer=.75, war_pick=.85, morning_star=.8, falchion=.95,
    cavalry_sword=1.1, rapier=1.2, shovel=1.2, longsword=1.3, messer=1.15, sledgehammer=1.05, battle_axe=1.35,
    maul=1.25, heavy_mace=1.15, two_handed_hammer=1.35, war_axe=1.4, short_spear=1.9, war_club=1.3, goedendag=1.5,
    dane_axe=1.65, naugladur_hammer=1.4, turin_hammer=1.45, magni_axe=1.5, greatsword=1.7, tarim_sword=1.55,
    highland_sword=1.85, executioners_axe=1.6, poleaxe=1.85, polehammer=1.9, quarterstaff=2.0, glaive=2.3,
    halberd=2.3, spear=2.6)
DRAWN = {}                       # the length of each picture, corner to corner, filled as they are painted

def extent(img):
    px = [x - y for x in range(img.width) for y in range(img.height) if img.getpixel((x, y))[3]]
    return (max(px) - min(px)) / img.width

def factors(wid):
    """How much to scale the model. Third person: the picture's diagonal comes out at the real length (the
    player is drawn a little shrunk). First person: bigger than vanilla, long weapons less than in full."""
    third = LENGTH[wid] * 1.07 * math.sqrt(2) / DRAWN[wid] / .85
    first = min(2.1, 1.35 * LENGTH[wid] ** 0.6)
    return min(4.6, third), first

def grip(wid, shape, p):
    """Where this sprite's handle is, in 16 pixel units from its middle."""
    if shape == 'blade':
        u = 36 - p['length'] * 36 - 5.5
    elif shape == 'katar':
        u = 9.5
    else:
        u = 10 if p.get('short') else 8
    return (2 + u * .3273 - 8, 2 + u * .3273 - 8, 0)

def place(rotation, translation, scale, factor, g):
    """The vanilla values, adjusted so that our handle lands where the vanilla one does."""
    m = rot(*rotation)
    s = scale * factor
    t = [round(translation[i] + sum(m[i][j] * (scale * GRIP[j] - s * g[j]) for j in range(3)), 3) for i in range(3)]
    return {"rotation": list(rotation), "translation": t, "scale": [round(s, 3)] * 3}

def display(wid, shape, p, size, blocking):
    k3, k1 = factors(wid)
    g = grip(wid, shape, p)
    third = place((0, -90, 55), (0, 4, .5), .85, k3, g)
    first = place((0, -90, 25), (1.13, 3.2, 1.13), .68, k1, g)
    left = lambda d: dict(d, rotation=[d['rotation'][0], -d['rotation'][1], -d['rotation'][2]])
    d = {"thirdperson_righthand": third, "thirdperson_lefthand": left(third),
         "firstperson_righthand": first, "firstperson_lefthand": left(first)}
    if blocking:   # the blade across the view, like the old sword block
        m = rot(0, 15, 107)
        s = .68 * min(k1, 1.35)          # a long blade must not hide the whole view
        t = [round((-3.5, 3.2, -0.5)[i] - s * sum(m[i][j] * g[j] for j in range(3)), 3) for i in range(3)]
        d["firstperson_righthand"] = {"rotation": [0, 15, 107], "translation": t, "scale": [round(s, 3)] * 3}
        d["firstperson_lefthand"] = d["firstperson_righthand"]     # mirrored by the game: a pair crosses
    return d

def model(wid, shape, p, size, blocking=False):
    out = {"parent": "minecraft:item/handheld", "textures": {"layer0": f"bladewound:item/{wid}"},
           "display": display(wid, shape, p, size, blocking)}
    if not blocking:
        out["overrides"] = [{"predicate": {"bladewound:blocking": 1}, "model": f"bladewound:item/{wid}_blocking"}]
    return out

mats = materials()
for wid, en, ru, kind, hands, size, reach, speed, dmg, stab, over, shape, p in W:
    DRAWN[wid] = extent(texture(shape, p, size_of=size))
rows = []
names = {'ru_ru': {}, 'en_us': {}}
for wid, en, ru, kind, hands, size, reach, speed, dmg, stab, over, shape, p in W:
    texture(shape, p, size_of=size).save(f'{A}/textures/item/{wid}.png')
    json.dump(model(wid, shape, p, size), open(f'{A}/models/item/{wid}.json', 'w'))
    if True:
        json.dump(model(wid, shape, p, size, True), open(f'{A}/models/item/{wid}_blocking.json', 'w'))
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
exec(open('tools/gen_army.py').read())
exec(open('tools/gen_classes.py').read())
exec(open('tools/gen_ranged.py').read(), dict(globals()))   # its own names
exec(open('tools/gen_bot.py').read())
exec(open('tools/gen_crusader.py').read())
exec(open('tools/gen_legend.py').read())
