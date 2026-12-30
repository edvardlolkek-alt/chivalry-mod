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

# Shields are built in the very space of the vanilla shield (plate 12 x 22 with the grip behind it)
# and use the vanilla display values, so they sit in the hand exactly like it.
VANILLA = {
    False: {"thirdperson_righthand": ([0, 90, 0], [10, 6, -4], 1), "thirdperson_lefthand": ([0, 90, 0], [10, 6, 12], 1),
            "firstperson_righthand": ([0, 180, 5], [-10, 2, -10], 1.25), "firstperson_lefthand": ([0, 180, 5], [10, 0, -10], 1.25),
            "ground": ([0, 0, 0], [4, 4, 2], .25)},
    True: {"thirdperson_righthand": ([45, 135, 0], [3.51, 11, -2], 1), "thirdperson_lefthand": ([45, 135, 0], [13.51, 3, 5], 1),
           "firstperson_righthand": ([0, 180, -5], [-15, 5, -11], 1.25), "firstperson_lefthand": ([0, 180, -5], [5, 5, -11], 1.25),
           "ground": ([0, 0, 0], [4, 4, 2], .25)},
}
# Half width of every pixel row, from the top.
SHAPES = {
    'buckler': [2, 3, 4, 5, 5, 5, 5, 4, 3, 2],
    'round_shield': [3, 5, 6, 6, 7, 7, 7, 7, 7, 7, 7, 6, 6, 5, 3],
    'kite_shield': [4, 6, 6, 6, 6, 6, 6, 6, 6, 5, 5, 5, 4, 4, 4, 3, 3, 3, 2, 2, 1, 1],
    'tower_shield': [6] + [7] * 22 + [6],
    'spiked_shield': [3, 4, 5, 6, 6, 6, 6, 6, 6, 5, 4, 3],
}
WOOD_C, STEEL_C, DARK_C, RED_C, GOLD_C, LIGHT_C = (138, 98, 58), (164, 172, 186), (74, 80, 94), (150, 40, 38), (214, 172, 74), (226, 232, 242)

def rows_of(name):
    half = SHAPES[name]
    top = len(half) // 2
    return [(top - 1 - i, h) for i, h in enumerate(half)]       # (lower edge y, half width)

def paint(name, x, y, rows):
    """Front colour of the pixel whose lower left corner is (x, y)."""
    inside = lambda px, py: py in rows and -rows[py] <= px < rows[py]
    rim = not all(inside(x + i, y + j) for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))
    cx, cy = x + .5, y + .5
    d = math.hypot(cx, cy)
    n = noise(x + 20, y + 20)
    if name == 'buckler':
        c = DARK_C if rim else mix((188, 196, 210), (104, 112, 130), d / 5.5)
        if 2.6 < d < 3.4: c = mix(GOLD_C, (90, 60, 20), max(0, cx - cy) / 8)
    elif name == 'round_shield':
        c = STEEL_C if rim else mix(WOOD_C, (60, 36, 20), .55 if x % 4 == 0 else .25 * n)
        if not rim and abs(d - 5) < .55: c = mix(RED_C, (0, 0, 0), .2 * n)
    elif name == 'kite_shield':
        c = STEEL_C if rim else mix(RED_C, (40, 0, 0), .3 * n + (.18 if cx > 0 else 0))
        if not rim and (-1 <= x < 1 or 2 <= y < 4): c = mix(GOLD_C, (110, 80, 20), .25 * n)
    elif name == 'tower_shield':
        c = DARK_C if rim else mix(WOOD_C, (60, 36, 20), .6 if x % 5 == 0 else .3 * n)
        if y in (7, 6, -8, -7) and not rim:
            c = DARK_C if x % 4 else LIGHT_C
    else:
        c = LIGHT_C if rim else mix(DARK_C, (20, 22, 30), .35 * n)
        if not rim and (abs(cx) < 1 or abs(cy) < 1): c = STEEL_C
    if rim: return mix(c, (255, 255, 255), .22) if cy - cx > 5 else mix(c, (0, 0, 0), .25) if cx - cy > 5 else c
    return c

def shield_model(name):
    rows = dict(rows_of(name))
    front = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    for y, h in rows.items():
        for x in range(-h, h):
            front.putpixel((x + 8, 11 - y), paint(name, x, y, rows) + (255,))        # front, top left
            edge = not (-h < x < h - 1) or (y + 1) not in rows or (y - 1) not in rows
            back = DARK_C if edge else mix((112, 78, 46), (50, 30, 18), .55 if x % 4 == 0 else .3 * noise(x, y))
            front.putpixel((32 + 7 - x, 11 - y), back + (255,))                     # back, mirrored
    side = mix(paint(name, -rows[0], 0, rows), (0, 0, 0), .3)
    for x in range(8):
        for y in range(56, 64):
            front.putpixel((x, y), side + (255,))                                    # edge colour
            front.putpixel((8 + x, y), mix((74, 44, 30), (0, 0, 0), .3 * noise(x, y)) + (255,))   # leather
            front.putpixel((16 + x, y), mix(LIGHT_C, (80, 90, 110), x / 9) + (255,))  # boss and spikes
    front.save(f'{A}/textures/item/s_{name}.png')

    def patch(u): return {"uv": [u, 14, u + 2, 16], "texture": "#s"}
    def solid(x0, y0, z0, x1, y1, z1, u):
        return {"from": [x0, y0, z0], "to": [x1, y1, z1],
                "faces": {f: patch(u) for f in ('north', 'south', 'east', 'west', 'up', 'down')}}
    elements = []
    for y, h in rows_of(name):
        v0, v1 = (11 - y) / 4, (12 - y) / 4
        faces = {f: patch(0) for f in ('east', 'west', 'up', 'down')}
        faces['south'] = {"uv": [(8 - h) / 4, v0, (8 + h) / 4, v1], "texture": "#s"}
        faces['north'] = {"uv": [8 + (8 - h) / 4, v0, 8 + (8 + h) / 4, v1], "texture": "#s"}
        elements.append({"from": [-h, y, 1], "to": [h, y + 1, 2], "faces": faces})
    # the grip, where vanilla has it
    elements.append(solid(-1, -3, -5, 1, 3, -3.5, 2))
    elements.append(solid(-1, 2, -3.5, 1, 3, 1, 2))
    elements.append(solid(-1, -3, -3.5, 1, -2, 1, 2))
    if name in ('buckler', 'round_shield', 'spiked_shield', 'tower_shield'):
        elements.append(solid(-2, -2, 2, 2, 2, 3, 4))
        elements.append(solid(-1, -1, 3, 1, 1, 3.8, 4))
    if name == 'spiked_shield':
        elements.append(solid(-.5, -.5, 3.8, .5, .5, 6.5, 4))
        for x, y in ((-3, -3), (3, -3), (-3, 3), (3, 3)):
            elements.append(solid(x - .7, y - .7, 2, x + .7, y + .7, 3.2, 4))
            elements.append(solid(x - .3, y - .3, 3.2, x + .3, y + .3, 4.8, 4))
    # inventory picture
    bottom, top = min(rows), max(rows) + 1
    plate = front.crop((0, 11 - (top - 1), 16, 11 - bottom + 1))
    icon = Image.new('RGBA', (24, 24), (0, 0, 0, 0))
    icon.paste(plate, (4, (24 - plate.height) // 2))
    if name != 'kite_shield':
        for x in range(10, 14):
            for y in range(10, 14):
                icon.putpixel((x, y), mix(LIGHT_C, (70, 80, 100), (x + y - 20) / 7) + (255,))
    icon.resize((48, 48), Image.NEAREST).save(f'{A}/textures/item/{name}.png')
    return elements

# Pose helpers: centre of a model and the direction its face and top point, per view.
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

def third(arm, normal, centre, scale, up=(0, -1, 0)):
    """Left arm: arm = (pitch, yaw) of the vanilla pose. Normal and centre in body space (y down, front -z)."""
    pitch, yaw = arm
    a = mul(rot(0, yaw, 0), rot(pitch, 0, 0))
    hand = mul(a, mul(rot(-90, 0, 0), rot(0, 180, 0)))
    base = apply(a, [1 if i == 0 else 0 for i in range(3)])
    pivot = [5, 2, 0]
    offset = apply(hand, [-1, 2, -10])
    origin = [pivot[i] + offset[i] for i in range(3)]
    local = mul(transpose(hand), basis(normal, up))
    t = apply(transpose(hand), [centre[i] - origin[i] for i in range(3)])
    return pack(local, t, scale)

def first(normal, centre, scale, up=(0, 1, 0)):
    """Camera space in blocks: x right, y up, -z ahead."""
    base = (-0.56, -0.52, -0.72)
    return pack(basis(normal, up), [(centre[i] - base[i]) * 16 for i in range(3)], scale)

def pack(m, t, scale):
    # the game mirrors left hand values: it negates the y and z angles and the x shift
    x, y, z = (math.degrees(a) for a in euler(m))
    return {"rotation": [round(x, 2), round(-y, 2), round(-z, 2)],
            "translation": [round(-t[0], 2), round(t[1], 2), round(t[2], 2)], "scale": [scale] * 3}

def mirrored(d):
    r, t = d['rotation'], d['translation']
    return {"rotation": [r[0], -r[1], -r[2]], "translation": [-t[0], t[1], t[2]], "scale": d['scale']}

for name in SHAPES:
    elements = shield_model(name)
    for blocking in (False, True):
        display = {k: {"rotation": r, "translation": t, "scale": [sc] * 3} for k, (r, t, sc) in VANILLA[blocking].items()}
        # A small shield would sink below the screen in first person: raise that view only.
        lift = max(0, 11 - max(y for y, h in rows_of(name))) * 1.25
        for k, v in display.items():
            if k.startswith('firstperson'):
                v['translation'] = [v['translation'][0], v['translation'][1] + lift, v['translation'][2]]
        base = {"textures": {"s": f"bladewound:item/s_{name}", "particle": "bladewound:item/m_wood"},
                "elements": elements, "display": display}
        icon = {"loader": "forge:item-layers", "textures": {"layer0": f"bladewound:item/{name}"}}
        model_json = {"loader": "forge:separate-perspective", "gui_light": "front",
                      "textures": {"particle": "bladewound:item/m_wood"},
                      "base": base, "perspectives": {"gui": icon, "fixed": icon}}
        if not blocking:
            model_json["overrides"] = [{"predicate": {"bladewound:blocking": 1},
                                        "model": f"bladewound:item/{name}_blocking"}]
        dump(f'{A}/models/item/{name}{"_blocking" if blocking else ""}.json', model_json)

# ---- katars point forward, to stab, not up like a sword
for blocking in (False, True):
    path = f'{A}/models/item/katar{"_blocking" if blocking else ""}.json'
    j = json.load(open(path))
    k3, k1 = .85 * UNIT, .68 * UNIT * .95
    if blocking:    # both blades raised across the body
        tp = third((-54, 30), (0, 0, -1), (1.5, 6, -8), k3, up=(-.55, -.83, 0))
        fp = first((0, 0, 1), (-.22, -.32, -.8), k1, up=(.62, .72, -.2))
    else:
        tp = third((-18, 0), (1, 0, 0), (6, 11, -3.5), k3, up=(0, -.12, -1))
        fp = first((-.55, 1, .25), (-.46, -.34, -.85), k1, up=(.16, .24, -1))
    j['base']['display'].update({"thirdperson_lefthand": tp, "firstperson_lefthand": fp,
                                 "thirdperson_righthand": mirrored(tp), "firstperson_righthand": mirrored(fp)})
    dump(path, j)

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

# ---- bandage
img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for x in range(16):
    for y in range(16):
        d = math.hypot(x - 6.5, y - 8.5)
        if d <= 5.5:
            c = (236, 230, 214) if int(d) % 2 else (210, 202, 182)
            if d > 4.6: c = (150, 140, 122)
            img.putpixel((x, y), c + (255,))
        if 7 <= x <= 14 and 11 <= y <= 13: img.putpixel((x, y), ((236, 230, 214) if y < 13 else (150, 140, 122)) + (255,))
        if (5 <= x <= 8 and y in (8, 9)) or (x in (6, 7) and 7 <= y <= 10): img.putpixel((x, y), (196, 46, 40, 255))
img.save(f'{A}/textures/item/bandage.png')
dump(f'{A}/models/item/bandage.json', {"parent": "minecraft:item/generated", "textures": {"layer0": "bladewound:item/bandage"}})
dump(f'{R}/data/bladewound/recipes/bandage.json', {"type": "minecraft:crafting_shapeless",
     "ingredients": [{"tag": "minecraft:wool"}, {"item": "minecraft:string"}],
     "result": {"item": "bladewound:bandage", "count": 3}})

# ---- plantain, its tincture and the two effect icons
def picture(path, rows, colours, size=16):
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    ox, oy = (size - len(rows[0])) // 2, (size - len(rows)) // 2
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.': img.putpixel((ox + x, oy + y), colours[ch] + (255,))
    img.save(path)
O = (24, 30, 18)
os.makedirs(f'{A}/textures/mob_effect', exist_ok=True)
picture(f'{A}/textures/item/plantain.png',
        ['......ooo...', '....ooggo...', '...oglglo...', '..oggglggo..', '.ogglglggo..', '.oglggglgo..', '.oggglggo...',
         '..ogglggo...', '...oglgo....', '...oloo.....', '..olo.......', '..oo........'],
        {'o': O, 'g': (86, 148, 56), 'l': (166, 212, 104)})
picture(f'{A}/textures/item/plantain_tincture.png',
        ['....ooo.....', '....occo....', '....ooo.....', '....owwo....', '...owwwwo...', '..owggggwo..', '.owgglgggwo.',
         '.ogglllgggo.', '.ogggglgggo.', '.oggggggggo.', '..oggggggo..', '...oooooo...'],
        {'o': O, 'c': (150, 100, 56), 'w': (206, 230, 238), 'g': (90, 164, 66), 'l': (180, 230, 126)})
picture(f'{A}/textures/mob_effect/bleeding.png',
        ['.......oo.......', '......oaao......', '......oaao......', '.....oaaaao.....', '....oaaaaaao....',
         '....oawaaaao....', '...oawaaaaaao...', '...oawaaaaaao...', '...oaaaaaaaao...', '....oaaaaaao....',
         '.....oooooo.....'], {'o': (40, 6, 6), 'a': (206, 34, 34), 'w': (255, 150, 140)}, 18)
picture(f'{A}/textures/mob_effect/fracture.png',
        ['.oo.............', 'owwo............', 'owwwo...........', '.oowwo..........', '...owwo..r......',
         '....oo..r.......', '.......r.oo.....', '......r..owwo...', '..........owwoo.', '...........owwwo',
         '............owwo', '.............oo.'], {'o': (36, 30, 24), 'w': (238, 232, 212), 'r': (230, 80, 60)}, 18)
dump(f'{A}/models/item/plantain.json', {"parent": "minecraft:item/generated", "textures": {"layer0": "bladewound:item/plantain"}})
dump(f'{A}/models/item/plantain_tincture.json', {"parent": "minecraft:item/generated", "textures": {"layer0": "bladewound:item/plantain_tincture"}})
dump(f'{R}/data/bladewound/recipes/plantain_tincture.json', {"type": "minecraft:crafting_shapeless",
     "ingredients": [{"item": "minecraft:glass_bottle"}, {"item": "bladewound:plantain"}, {"item": "bladewound:plantain"}],
     "result": {"item": "bladewound:plantain_tincture"}})

# ---- rope, horn and the inspired icon
picture(f'{A}/textures/item/rope.png',
        ['....oooo....', '..ooyyyyoo..', '.oyyooooyyo.', '.oyo....oyo.', 'oyyooooooyyo', 'oyoyyyyyyoyo', 'oyyooooooyyo',
         '.oyo....oyo.', '.oyyooooyyo.', '..ooyyyyoo..', '....ooyo....', '......oyo...'],
        {'o': (60, 42, 20), 'y': (196, 162, 100)})
picture(f'{A}/textures/item/war_horn.png',
        ['..........ooo.', '.........owwwo', '........owwwwo', '.......oggwwo.', '......owwggo..', '.....owwwwo...',
         '....owwwwo....', '.o.oggwwo.....', 'olooowggo.....', 'olllwwwo......', '.ooooooo......'],
        {'o': (50, 32, 18), 'w': (226, 206, 160), 'g': (222, 176, 62), 'l': (150, 104, 60)})
picture(f'{A}/textures/mob_effect/inspired.png',
        ['...o............', '..oyoooooooo....', '..oyorrrrrrrooo.', '..oyorrryrrrrro.', '..oyorryyyrrro..', '..oyorrryrrro...',
         '..oyorrrrrrrro..', '..oyooooooooooo.', '..oyo...........', '..oyo...........', '..oyo...........', '..ooo...........'],
        {'o': (40, 14, 10), 'y': (250, 206, 80), 'r': (184, 46, 40)}, 18)
for n in ('rope', 'war_horn'):
    dump(f'{A}/models/item/{n}.json', {"parent": "minecraft:item/generated", "textures": {"layer0": f"bladewound:item/{n}"}})
dump(f'{R}/data/bladewound/recipes/rope.json', {"type": "minecraft:crafting_shaped", "pattern": ["SS", "SS"],
     "key": {"S": {"item": "minecraft:string"}}, "result": {"item": "bladewound:rope"}})
recipe('war_horn', ['  G', ' BG', 'LB '], G='minecraft:gold_ingot', B='minecraft:bone', L='minecraft:leather')

# ---- texts
SHIELD_TEXT = {  # name: (ru, en, ru rule, en rule)
 'buckler': ('Баклер', 'Buckler', 'Широкое окно парирования, удар щитом быстрее', 'Wide parry window, faster bash'),
 'round_shield': ('Круглый щит', 'Round Shield', 'Ровный во всём', 'Good at everything'),
 'kite_shield': ('Каплевидный щит', 'Kite Shield', 'Бережёт ноги от травм, держит стрелы', 'Protects the legs, stops arrows'),
 'tower_shield': ('Башенный щит', 'Tower Shield', 'Полный блок и широкий угол, но вы медленны', 'Full block, wide angle, but slow'),
 'spiked_shield': ('Шипастый щит', 'Spiked Shield', 'Ранит того, кто по нему бьёт; сильный удар щитом', 'Hurts attackers; strong bash'),
}
common = {
 'block.bladewound.warrior_forge': ('Стол воина', "Warrior's Table"),
 'bladewound.stat.damage': ('Урон: %s', 'Damage: %s'),
 'bladewound.stat.speed': ('Скорость: %s уд/с', 'Speed: %s per second'),
 'bladewound.stat.reach': ('Дальность: %s бл.', 'Reach: %s blocks'),
 'bladewound.stat.stamina': ('Стамина за удар: %s', 'Stamina per swing: %s'),
 'bladewound.stat.block': ('Блок: %s%%', 'Block: %s%%'),
 'bladewound.two_handed': ('Двуручное: щит нельзя', 'Two-handed: no shield'),
 'bladewound.one_handed': ('Одноручное: можно со щитом', 'One-handed: shield allowed'),
 'bladewound.bash': ('ЛКМ при поднятом щите: удар щитом', 'Attack while raised: shield bash'),
 'bladewound.parry': ('Парирование!', 'Parry!'),
 'item.bladewound.bandage': ('Бинт', 'Bandage'),
 'bladewound.bandage.about': ('Держите ПКМ: останавливает кровотечение', 'Hold right click: stops bleeding'),
 'bladewound.tincture.about': ('Выпейте: срастит переломы', 'Drink it: sets broken bones'),
 'bladewound.bandage.offhand': ('С оружием в руке: в левую руку и Shift+ПКМ', 'With a weapon: in the off hand, sneak + right click'),
 'bladewound.need_bandage': ('Нужен бинт!', 'Bandage needed!'),
 'bladewound.need_tincture': ('Нужна настойка!', 'Tincture needed!'),
 'bladewound.bandaged': ('Кровь остановлена', 'Bleeding stopped'),
 'bladewound.set_bones': ('Кости срослись', 'Bones set'),
 'bladewound.tired': ('Нет сил', 'Out of breath'),
 'bladewound.combo': ('Серия! +30%', 'Combo! +30%'),
 'item.bladewound.plantain': ('Подорожник', 'Plantain'),
 'item.bladewound.plantain_tincture': ('Настойка на подорожнике', 'Plantain Tincture'),
 'effect.bladewound.bleeding': ('Кровотечение', 'Bleeding'),
 'effect.bladewound.fracture': ('Перелом', 'Fracture'),
 'key.bladewound.dodge': ('Уклонение', 'Dodge'),
 'key.bladewound.throw': ('Метнуть оружие', 'Throw weapon'),
 'item.bladewound.rope': ('Путы', 'Rope'),
 'item.bladewound.war_horn': ('Боевой рог', 'War Horn'),
 'entity.bladewound.thrown_weapon': ('Брошенное оружие', 'Thrown weapon'),
 'effect.bladewound.inspired': ('Воодушевление', 'Inspired'),
 'bladewound.horn.about': ('Союзникам рядом: скорость и быстрая стамина. Перезарядка 90 сек', 'Allies nearby: speed and faster stamina. 90 s cooldown'),
 'bladewound.war.down': ('Вы тяжело ранены: %s', 'You are badly wounded: %s'),
 'bladewound.war.wait': ('Союзник поднимет вас, если присядет рядом', 'An ally can lift you by sneaking next to you'),
 'bladewound.war.surrender': ('Держите Shift 3 секунды, чтобы сдаться', 'Hold Shift for 3 seconds to give up'),
 'bladewound.war.reviving': ('Поднимаете союзника: %s%%', 'Lifting your ally: %s%%'),
 'bladewound.war.prisoner': ('Вы в плену: %s', 'You are a prisoner: %s'),
 'bladewound.war.captured': ('Вас взял в плен %s', '%s took you prisoner'),
 'bladewound.war.took': ('Вы взяли в плен: %s', 'You took prisoner: %s'),
 'bladewound.war.freed': ('Вы свободны', 'You are free'),
 'death.attack.bladewound.bledout': ('%s умер от ран', '%s died of wounds'),
 'bladewound.paired': ('Парное: такой же в левую руку (F), бьют и блокируют вдвоём', 'Pairs: the same one in the off hand (F) strikes and guards together'),
 'bladewound.guard_break': ('Блок пробит!', 'Guard broken!'),
 'bladewound.stamina': ('Стамина', 'Stamina'),
 'bladewound.forge.hold': ('Возьмите оружие или щит в руку', 'Hold a weapon or a shield'),
 'bladewound.forge.cost': ('Установка: 4 железных слитка', 'Installing costs 4 iron ingots'),
 'bladewound.forge.empty': ('пусто', 'empty'),
 'bladewound.forge.remove': ('снять', 'remove'),
 'bladewound.forge.yours': ('Подходящие чертежи из инвентаря', 'Fitting blueprints you carry'),
 'bladewound.forge.none': ('Подходящих чертежей нет', 'No fitting blueprints'),
 'bladewound.no_shield': ('С двуручным оружием щит не взять', 'No shield with a two-handed weapon'),
}
for lang, i in (('ru_ru', 0), ('en_us', 1)):
    path = f'{A}/lang/{lang}.json'
    j = json.load(open(path))
    for k, v in common.items(): j[k] = v[i]
    for k in list(j):
        if k.startswith(('enchantment.', 'bladewound.ench.')): del j[k]
    for k, v in SHIELD_TEXT.items():
        j['item.bladewound.' + k] = v[i]; j['bladewound.shield.' + k] = v[2 + i]
    j['bladewound.subtitle.clash'] = ('Скрещение клинков', 'Blades clash')[i]
    dump(path, j)
print(len(SHAPES), 'shields')

exec(open('tools/gen_plans.py').read())
