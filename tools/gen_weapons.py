"""Single source of the weapon list: writes the Java table, item models, textures and names."""
import json, math, os
from PIL import Image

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


# reach (blocks), attacks per second, damage (HP), windup slash/stab/overhead (Chivalry 2, seconds),
# max targets, armour ignored, knockback, traits
STATS = {
 'longsword':(3.6,1.4,8.0,.225,.275,.200,3,0,0,()),
 'greatsword':(4.2,1.0,10.0,.325,.350,.325,4,0,.5,()),
 'messer':(3.7,1.2,9.0,.325,.300,.325,5,0,0,()),
 'highland_sword':(4.4,0.7,12.0,.425,.400,.475,8,0,0,('SLOW_HOLDER',)),
 'dane_axe':(3.4,1.3,9.0,.275,.300,.250,9,0,0,()),
 'battle_axe':(3.1,1.0,11.0,.326,.350,.350,9,0,0,()),
 'war_axe':(3.5,1.0,10.0,.326,.350,.325,9,.30,0,()),
 'executioners_axe':(3.9,0.9,11.0,.326,.350,.325,12,0,0,()),
 'halberd':(4.6,1.0,9.5,.350,.400,.350,9,0,0,()),
 'glaive':(4.5,1.4,7.5,.200,.400,.200,6,0,0,()),
 'poleaxe':(3.9,1.1,9.0,.300,.300,.325,4,.25,0,()),
 'polehammer':(4.1,1.0,9.0,.300,.300,.350,1,.40,0,()),
 'spear':(5.0,1.1,7.5,.350,.350,.250,1,0,0,('STAB_ONLY',)),
 'goedendag':(3.8,1.0,8.5,.325,.300,.350,1,.35,0,('PIERCE_ON_STAB',)),
 'maul':(3.0,0.75,14.0,.375,.350,.450,1,.60,0,()),
 'heavy_mace':(3.2,1.2,9.0,.250,.300,.300,1,0,0,('CRUSH_BLOCK',)),
 'two_handed_hammer':(3.3,1.1,9.5,.275,.300,.325,1,.50,0,()),
 'war_club':(3.6,1.7,6.5,.200,.300,.200,1,0,0,()),
 'quarterstaff':(3.8,1.6,6.5,.250,.275,.250,1,0,.6,()),
 'sledgehammer':(2.9,1.3,7.0,.275,.300,.275,1,0,0,('BREAKS_BLOCKS',)),
 'shovel':(2.9,1.3,7.0,.225,.250,.225,1,0,0,('DIGS',)),
 'arming_sword':(3.0,1.6,7.0,.200,.225,.200,3,0,0,()),
 'short_sword':(2.5,2.0,5.5,.175,.225,.175,3,0,0,()),
 'falchion':(2.9,1.5,7.5,.225,.250,.225,3,0,0,()),
 'cavalry_sword':(3.3,1.5,7.5,.250,.250,.250,3,0,0,('MOUNTED',)),
 'rapier':(3.2,2.0,5.5,.200,.225,.200,1,0,0,()),
 'dagger':(2.1,2.3,4.5,.175,.200,.175,3,0,0,('BACKSTAB',)),
 'knife':(2.0,2.4,4.5,.150,.175,.150,3,0,0,()),
 'katar':(2.0,2.5,4.5,.175,.175,.175,3,0,0,('THROUGH_BLOCK',)),
 'hand_axe':(2.7,1.4,8.0,.225,.250,.225,9,0,0,()),
 'hatchet':(2.0,2.4,4.5,.200,.225,.200,9,0,0,()),
 'war_pick':(2.4,1.4,6.5,.225,.250,.225,9,.35,0,('MINES',)),
 'mace':(2.6,1.6,6.5,.200,.250,.225,1,.45,0,()),
 'morning_star':(2.6,1.6,6.5,.200,.250,.225,1,.45,0,()),
 'warhammer':(2.5,1.5,7.0,.225,.250,.225,1,.55,0,()),
 'cudgel':(2.3,2.1,5.0,.175,.225,.175,1,0,0,('STUN',)),
 'short_spear':(4.5,1.4,6.5,.250,.240,.250,1,0,0,()),
}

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

def display(third, first):
    def t(s): return {"rotation": [0, -90, 55], "translation": [0, round(4 + 6.96*(s-.85), 2), round(.5 - 1.23*(s-.85), 2)], "scale": [s]*3}
    def f(s): return {"rotation": [0, -90, 25], "translation": [1.13, round(3.2 + 6.64*(s-.68), 2), round(1.13 + 2.42*(s-.68), 2)], "scale": [s]*3}
    r = t(third); l = dict(r, rotation=[0, 90, -55]); fr = f(first); fl = dict(fr, rotation=[0, 90, -25])
    return {"parent": "item/handheld", "display": {"thirdperson_righthand": r, "thirdperson_lefthand": l,
            "firstperson_righthand": fr, "firstperson_lefthand": fl}}

A = 'src/main/resources/assets/chivalry'
for d in ('textures/item', 'models/item'): os.makedirs(f'{A}/{d}', exist_ok=True)
models = {'n': (0.85, 0.68), 'b': (1.25, 0.85), 'p': (1.7, 0.95)}
for size, (a, b) in models.items():
    json.dump(display(a, b), open(f'{A}/models/item/base_{size}.json', 'w'), indent=1)
rows = []
for wid, en, ru, kind, hands, size, reach, speed, dmg, stab, over, shape, p in W:
    texture(shape, p).save(f'{A}/textures/item/{wid}.png')
    json.dump({"parent": f"chivalry:item/base_{size}", "textures": {"layer0": f"chivalry:item/{wid}"}},
              open(f'{A}/models/item/{wid}.json', 'w'))
    r_, aps, dm, ws, wt, wo, targets, pierce, knock, traits = STATS[wid]
    tr = ''.join(f', Trait.{t}' for t in traits)
    rows.append(f'        add("{wid}", DamageType.{kind}, {"true" if hands == 2 else "false"}, {r_}D, {aps}F, {dm}F, {ws}F, {wt}F, {wo}F,\n                {stab}F, {over}F, {targets}, {pierce}F, {knock}F{tr});')
for lang, col, extra in (('en_us', 1, ['Chivalry weapons', 'Cutting: passes through enemies', 'Chopping: cleaves crowds, bonus against armour', 'Blunt: stops on hit, next attack comes sooner', 'Two-handed', 'One-handed']),
                         ('ru_ru', 2, ['Оружие Chivalry', 'Рубящее: проходит сквозь врагов', 'Топорное: прорубает толпу, сильнее по броне', 'Дробящее: застревает в цели, следующий удар быстрее', 'Двуручное', 'Одноручное'])):
    path = f'{A}/lang/{lang}.json'
    j = json.load(open(path))
    for row in W: j['item.chivalry.' + row[0]] = row[col]
    j.update(zip(['itemGroup.chivalry', 'chivalry.type.cut', 'chivalry.type.chop', 'chivalry.type.blunt', 'chivalry.hands.two', 'chivalry.hands.one'], extra))
    json.dump(j, open(path, 'w'), ensure_ascii=False, indent=2)

open('src/main/java/com/example/chivalry/weapon/WeaponTable.java', 'w').write('''package com.example.chivalry.weapon;

import com.example.chivalry.combat.DamageType;
import com.example.chivalry.combat.Trait;
import com.example.chivalry.combat.WeaponProfile;

import java.util.LinkedHashMap;
import java.util.Map;

/** Generated by tools/gen_weapons.py. Edit the numbers there. */
public final class WeaponTable {
    public static final Map<String, WeaponProfile> ALL = new LinkedHashMap<>();

    static {
''' + '\n'.join(rows) + '''
    }

    private WeaponTable() {
    }

    private static void add(String id, DamageType type, boolean twoHanded, double reach, float speed,
                            float damage, float slashWindup, float stabWindup, float overheadWindup,
                            float stab, float overhead, int targets, float pierce, float knockback,
                            Trait... traits) {
        ALL.put(id, new WeaponProfile(id, type, twoHanded, reach, speed, damage, slashWindup, stabWindup,
                overheadWindup, stab, overhead, targets, pierce, knockback, traits));
    }
}
''')

for lang, names in (('ru_ru', ['Дальность: %s', 'Урон: %s', 'Только колющий удар', 'Пробитие брони только уколом', 'Двойной урон в спину', 'Бьёт сквозь блок', '+4 урона верхом', 'Замедляет в руке', 'Замедляет цель', 'Сильно выбивает блок', 'Ломает дерево и камень', 'Копает землю', 'Добывает руду', 'Пробивает %s%% брони', 'Отбрасывает']),
                    ('en_us', ['Reach: %s', 'Damage: %s', 'Stab only', 'Pierces armour on stab only', 'Double damage from behind', 'Hits through blocks', '+4 damage mounted', 'Slows the holder', 'Slows the target', 'Crushes blocks', 'Breaks wood and stone', 'Digs soil', 'Mines ore', 'Ignores %s%% armour', 'Knocks back'])):
    path = f'{A}/lang/{lang}.json'
    j = json.load(open(path))
    keys = ['reach', 'damage'] + ['trait.' + t for t in ('stab_only', 'pierce_on_stab', 'backstab', 'through_block', 'mounted', 'slow_holder', 'stun', 'crush_block', 'breaks_blocks', 'digs', 'mines')] + ['pierce', 'knockback']
    j.update(zip(['chivalry.' + k for k in keys], names))
    json.dump(j, open(path, 'w'), ensure_ascii=False, indent=2)

sheet = Image.new('RGBA', (8 * 136, 5 * 136), (90, 96, 104, 255))
for i, row in enumerate(W):
    im = Image.open(f'{A}/textures/item/{row[0]}.png').resize((128, 128), Image.NEAREST)
    sheet.alpha_composite(im, ((i % 8) * 136 + 4, (i // 8) * 136 + 4))
sheet.save('/tmp/weapons_sheet.png')
print(len(W), 'weapons')
