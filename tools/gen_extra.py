# Shields, the warrior's forge, recipes and their texts. Run by gen_weapons.py.
R = 'src/main/resources'
for d in (f'{A}/blockstates', f'{A}/models/block', f'{A}/textures/block', f'{R}/data/bladewound/recipes',
          f'{R}/data/bladewound/loot_tables/blocks'):
    os.makedirs(d, exist_ok=True)

def dump(path, value):
    json.dump(value, open(path, 'w'), ensure_ascii=False, indent=1)

def cuboid(x0, y0, z0, x1, y1, z1, mat):
    size = lambda a, b: min(16, max(1, round(b - a, 2)))
    dx, dy, dz = size(x0, x1), size(y0, y1), size(z0, z1)
    faces = {'north': (dx, dy), 'south': (dx, dy), 'east': (dz, dy), 'west': (dz, dy), 'up': (dx, dz), 'down': (dx, dz)}
    return {"from": [x0, y0, z0], "to": [x1, y1, z1],
            "faces": {f: {"uv": [0, 0, u, v], "texture": "#" + mat} for f, (u, v) in faces.items()}}

# A shield is a list of rows: (bottom, top, half width). Face towards +z, the grip behind it.
SHIELDS = {
    'buckler': ([(4, 5, 2), (5, 6, 3), (6, 10, 4), (10, 11, 3), (11, 12, 2)], 'steel', 'brass'),
    'round_shield': ([(1, 3, 3), (3, 4, 5), (4, 6, 6), (6, 10, 7), (10, 12, 6), (12, 13, 5), (13, 15, 3)], 'wood', 'steel'),
    'kite_shield': ([(-5, -3, 1), (-3, -1, 2), (-1, 2, 3), (2, 5, 4), (5, 8, 5), (8, 15, 6), (15, 17, 5)], 'red', 'steel'),
    'tower_shield': ([(-5, 20, 7)], 'wood', 'dark'),
    'spiked_shield': ([(2, 4, 4), (4, 6, 5), (6, 10, 6), (10, 12, 5), (12, 14, 4)], 'dark', 'edge'),
}

def shield_boxes(name):
    rows, board, trim = SHIELDS[name]
    out = []
    for y0, y1, h in rows:
        out.append((8 - h, y0, 7.5, 8 + h, y1, 8.7, board))
        out.append((8 - h - .5, y0, 7.4, 8 - h + .5, y1, 9.0, trim))
        out.append((8 + h - .5, y0, 7.4, 8 + h + .5, y1, 9.0, trim))
    for (y0, y1, h), edge in ((rows[0], 0), (rows[-1], 1)):
        y = y1 - 1 if edge else y0
        out.append((8 - h, y, 7.4, 8 + h, y + 1, 9.0, trim))
    out.append((6, 6, 8.7, 10, 10, 10.2, trim if name != 'spiked_shield' else 'steel'))      # boss
    if name == 'tower_shield':
        for y in (0, 14):
            out.append((1, y, 8.7, 15, y + 1.5, 9.2, 'dark'))
    if name == 'kite_shield':
        out += [(7.3, -1, 8.7, 8.7, 15, 9.0, 'brass'), (3, 9.3, 8.7, 13, 10.7, 9.0, 'brass')]
    if name == 'spiked_shield':
        out.append((7.4, 7.4, 10.2, 8.6, 8.6, 13, 'edge'))
        for x, y in ((4, 5), (12, 5), (4, 11), (12, 11)):
            out.append((x - .6, y - .6, 8.7, x + .6, y + .6, 11, 'edge'))
    out += [(6.5, 5.5, 5.8, 7.5, 10.5, 6.6, 'leather'), (6.5, 5.5, 6.6, 7.5, 6.3, 7.5, 'leather'),
            (6.5, 9.7, 6.6, 7.5, 10.5, 7.5, 'leather')]
    return out

red = Image.new('RGBA', (16, 16))
for x in range(16):
    for y in range(16):
        red.putpixel((x, y), mix((142, 42, 38), (0, 0, 0), noise(x, y) * .22) + (255,))
red.save(f'{A}/textures/item/m_red.png')
FLAT = {'steel': (176, 184, 198), 'edge': (222, 228, 238), 'dark': (92, 98, 112), 'wood': (128, 86, 50),
        'leather': (74, 44, 30), 'brass': (188, 148, 66), 'red': (142, 42, 38)}

# Where a shield should be: centre and the direction its face and top point, per view.
def norm(v): return [x / math.sqrt(sum(c * c for c in v)) for x in v]
def cross(a, b): return [a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]]
def basis(normal, up):
    n = norm(normal)
    u = norm([up[i] - n[i] * sum(up[j] * n[j] for j in range(3)) for i in range(3)])
    r = cross(u, n)
    return [[r[i], u[i], n[i]] for i in range(3)]
def transpose(m): return [list(r) for r in zip(*m)]
def apply(m, v): return [sum(m[i][j] * v[j] for j in range(3)) for i in range(3)]
def euler(m):
    y = math.asin(max(-1, min(1, m[0][2])))
    return [math.atan2(-m[1][2], m[2][2]), y, math.atan2(-m[0][1], m[0][0])]

def third(arm, normal, centre, scale):
    """Left arm: arm = (pitch, yaw) of the vanilla pose. Normal and centre in body space (y down, front -z)."""
    pitch, yaw = arm
    a = mul(rot(0, yaw, 0), rot(pitch, 0, 0))
    hand = mul(a, mul(rot(-90, 0, 0), rot(0, 180, 0)))
    base = apply(a, [1 if i == 0 else 0 for i in range(3)])
    pivot = [5, 2, 0]
    offset = apply(hand, [-1, 2, -10])
    origin = [pivot[i] + offset[i] for i in range(3)]
    local = mul(transpose(hand), basis(normal, (0, -1, 0)))
    t = apply(transpose(hand), [centre[i] - origin[i] for i in range(3)])
    return pack(local, t, scale)

def first(normal, centre, scale):
    """Camera space in blocks: x right, y up, -z ahead."""
    base = (-0.56, -0.52, -0.72)
    return pack(basis(normal, (0, 1, 0)), [(centre[i] - base[i]) * 16 for i in range(3)], scale)

def pack(m, t, scale):
    # the game mirrors left hand values: it negates the y and z angles and the x shift
    x, y, z = (math.degrees(a) for a in euler(m))
    return {"rotation": [round(x, 2), round(-y, 2), round(-z, 2)],
            "translation": [round(-t[0], 2), round(t[1], 2), round(t[2], 2)], "scale": [scale] * 3}

def mirrored(d):
    r, t = d['rotation'], d['translation']
    return {"rotation": [r[0], -r[1], -r[2]], "translation": [-t[0], t[1], t[2]], "scale": d['scale']}

for name in SHIELDS:
    big = name in ('kite_shield', 'tower_shield')
    k = {'buckler': .9, 'tower_shield': .9}.get(name, .95)
    for blocking in (False, True):
        if blocking:
            tp = third((-54, -30), (0, 0, -1), (2.5, 6 if big else 4, -8), k)
            fp = first((0.2, 0, -1), (-0.3, -0.42 if big else -0.3, -0.9), .62 if big else .7)
        else:
            tp = third((-18, 0), (1, 0, -0.45), (9.5, 10, -1), k)
            fp = first((0.75, 0, -0.65), (-0.78, -0.62 if big else -0.5, -0.95), .6 if big else .65)
        display = {"thirdperson_lefthand": tp, "firstperson_lefthand": fp,
                   "thirdperson_righthand": mirrored(tp), "firstperson_righthand": mirrored(fp),
                   "ground": {"translation": [0, 2, 0], "scale": [.6] * 3}}
        base = {"textures": dict({m: f"bladewound:item/m_{m}" for m in FLAT}, particle="bladewound:item/m_wood"),
                "elements": [cuboid(*b) for b in shield_boxes(name)], "display": display}
        icon = {"loader": "forge:item-layers", "textures": {"layer0": f"bladewound:item/{name}"}}
        model_json = {"loader": "forge:separate-perspective", "gui_light": "front",
                      "textures": {"particle": "bladewound:item/m_wood"},
                      "base": base, "perspectives": {"gui": icon, "fixed": icon}}
        if not blocking:
            model_json["overrides"] = [{"predicate": {"bladewound:blocking": 1},
                                        "model": f"bladewound:item/{name}_blocking"}]
        dump(f'{A}/models/item/{name}{"_blocking" if blocking else ""}.json', model_json)
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    bx = shield_boxes(name)
    lo = min(b[1] for b in bx); hi = max(b[4] for b in bx)
    s = min(60 / (hi - lo), 60 / 16)
    for b in sorted(bx, key=lambda b: b[5]):
        if b[5] < 8: continue
        for x in range(int(32 + (b[0] - 8) * s), int(32 + (b[3] - 8) * s)):
            for y in range(int(32 - (b[4] - (lo + hi) / 2) * s), int(32 - (b[1] - (lo + hi) / 2) * s)):
                if 0 <= x < 64 and 0 <= y < 64:
                    img.putpixel((x, y), mix(FLAT[b[6]], (0, 0, 0), noise(x, y) * .2) + (255,))
    img.save(f'{A}/textures/item/{name}.png')

# ---- the warrior's forge
def tile(name, colour, speckle):
    img = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            c = mix(colour, (0, 0, 0), noise(x * 5, y * 3) * speckle)
            if x in (0, 15) or y in (0, 15): c = mix(c, (0, 0, 0), .35)
            img.putpixel((x, y), c + (255,))
    img.save(f'{A}/textures/block/{name}.png')
tile('forge_stone', (112, 108, 104), .35); tile('forge_iron', (150, 156, 170), .2); tile('forge_ember', (235, 120, 30), .5)
block = {"parent": "block/block",
         "textures": {"stone": "bladewound:block/forge_stone", "iron": "bladewound:block/forge_iron",
                      "ember": "bladewound:block/forge_ember", "particle": "bladewound:block/forge_stone"},
         "elements": [cuboid(1, 0, 1, 15, 5, 15, 'stone'), cuboid(3, 5, 3, 13, 9, 13, 'stone'),
                      cuboid(4, 5.5, 2.8, 12, 8, 3, 'ember'), cuboid(5, 9, 5, 11, 11, 11, 'iron'),
                      cuboid(0, 11, 3, 16, 14, 13, 'iron'), cuboid(7, 14, 4, 9, 15, 12, 'ember')]}
dump(f'{A}/models/block/warrior_forge.json', block)
dump(f'{A}/models/item/warrior_forge.json', {"parent": "bladewound:block/warrior_forge"})
dump(f'{A}/blockstates/warrior_forge.json', {"variants": {"": {"model": "bladewound:block/warrior_forge"}}})
dump(f'{R}/data/bladewound/loot_tables/blocks/warrior_forge.json', {"type": "minecraft:block", "pools": [
    {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "bladewound:warrior_forge"}],
     "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

def recipe(name, pattern, **key):
    keys = {k: ({"tag": v[1:]} if v.startswith('#') else {"item": v}) for k, v in key.items()}
    dump(f'{R}/data/bladewound/recipes/{name}.json', {"type": "minecraft:crafting_shaped", "pattern": pattern,
         "key": keys, "result": {"item": "bladewound:" + name}})
I, P_, L = 'minecraft:iron_ingot', '#minecraft:planks', 'minecraft:leather'
recipe('warrior_forge', ['III', ' S ', 'SSS'], I=I, S='minecraft:smooth_stone')
recipe('buckler', [' I ', 'ILI', ' I '], I=I, L=L)
recipe('round_shield', ['PPP', 'PIP', ' P '], I=I, P=P_)
recipe('kite_shield', ['PIP', 'PLP', ' P '], I=I, P=P_, L=L)
recipe('tower_shield', ['PIP', 'PIP', 'PIP'], I=I, P=P_)
recipe('spiked_shield', ['NIN', 'IPI', ' I '], I=I, P=P_, N='minecraft:iron_nugget')

# ---- texts
ENCH = {  # id: (ru, en, ru description, en description)
 'bloodlust': ('Жажда крови', 'Bloodlust', 'Лечит 8/12/16% урона, не чаще раза в 2 с', 'Heals 8/12/16% of damage, once in 2 s'),
 'deep_wounds': ('Глубокие раны', 'Deep Wounds', 'Режущее: +10/20/30% к кровотечению', 'Cutting: +10/20/30% bleed chance'),
 'bonebreaker': ('Костолом', 'Bonebreaker', 'Дробящее: +8/16/24% к перелому', 'Blunt: +8/16/24% fracture chance'),
 'sunder': ('Раскол', 'Sunder', 'Рубящее: +8/16/24% к расколу брони', 'Chopping: +8/16/24% armour crack chance'),
 'endurance': ('Выдержка', 'Endurance', 'Удары тратят на 10/18/25% меньше стамины', 'Swings cost 10/18/25% less stamina'),
 'guard': ('Страж', 'Guard', 'Блок тратит на 15/25/35% меньше стамины', 'Blocking costs 15/25/35% less stamina'),
 'duelist': ('Дуэлянт', 'Duelist', '+1/1,5/2 урона, когда враг рядом один', '+1/1.5/2 damage against a lone enemy'),
 'reaper': ('Жнец толпы', 'Reaper', '+1/1,5/2 урона, когда врагов рядом 3 и больше', '+1/1.5/2 damage with 3+ enemies near'),
 'executioner': ('Палач', 'Executioner', '+15/25/35% урона по раненым ниже 30%', '+15/25/35% damage below 30% health'),
 'riposte': ('Ответный удар', 'Riposte', 'Контратака чаще (+10/15/20%) и сильнее (+1)', 'Counter more often (+10/15/20%) and +1'),
}
SHIELD_TEXT = {  # name: (ru, en, ru rule, en rule)
 'buckler': ('Баклер', 'Buckler', 'Широкое окно парирования, удар щитом быстрее', 'Wide parry window, faster bash'),
 'round_shield': ('Круглый щит', 'Round Shield', 'Ровный во всём', 'Good at everything'),
 'kite_shield': ('Каплевидный щит', 'Kite Shield', 'Бережёт ноги от травм, держит стрелы', 'Protects the legs, stops arrows'),
 'tower_shield': ('Башенный щит', 'Tower Shield', 'Полный блок и широкий угол, но вы медленны', 'Full block, wide angle, but slow'),
 'spiked_shield': ('Шипастый щит', 'Spiked Shield', 'Ранит того, кто по нему бьёт; сильный удар щитом', 'Hurts attackers; strong bash'),
}
common = {
 'block.bladewound.warrior_forge': ('Кузница воина', "Warrior's Forge"),
 'bladewound.stat.damage': ('Урон: %s', 'Damage: %s'),
 'bladewound.stat.speed': ('Скорость: %s уд/с', 'Speed: %s per second'),
 'bladewound.stat.reach': ('Дальность: %s бл.', 'Reach: %s blocks'),
 'bladewound.stat.stamina': ('Стамина за удар: %s', 'Stamina per swing: %s'),
 'bladewound.stat.block': ('Блок: %s%%', 'Block: %s%%'),
 'bladewound.two_handed': ('Двуручное: щит нельзя', 'Two-handed: no shield'),
 'bladewound.one_handed': ('Одноручное: можно со щитом', 'One-handed: shield allowed'),
 'bladewound.bash': ('ЛКМ при поднятом щите: удар щитом', 'Attack while raised: shield bash'),
 'bladewound.parry': ('Парирование!', 'Parry!'),
 'bladewound.guard_break': ('Блок пробит!', 'Guard broken!'),
 'bladewound.stamina': ('Стамина', 'Stamina'),
 'bladewound.forge.hold': ('Возьмите оружие или щит в руку', 'Hold a weapon or a shield'),
 'bladewound.forge.limit': ('Не больше двух чар на предмет', 'Two enchantments per item at most'),
 'bladewound.forge.clear': ('Стереть все чары', 'Remove all'),
 'bladewound.forge.cost': ('%s ур. + %s x %s', '%s lvl + %s x %s'),
 'bladewound.forge.max': ('макс.', 'max'),
 'bladewound.forge.poor': ('Не хватает опыта или материалов', 'Not enough levels or materials'),
}
for lang, i in (('ru_ru', 0), ('en_us', 1)):
    path = f'{A}/lang/{lang}.json'
    j = json.load(open(path))
    for k, v in common.items(): j[k] = v[i]
    for k, v in ENCH.items():
        j['enchantment.bladewound.' + k] = v[i]; j['bladewound.ench.' + k] = v[2 + i]
    for k, v in SHIELD_TEXT.items():
        j['item.bladewound.' + k] = v[i]; j['bladewound.shield.' + k] = v[2 + i]
    j['bladewound.subtitle.clash'] = ('Скрещение клинков', 'Blades clash')[i]
    dump(path, j)
print(len(SHIELDS), 'shields')
