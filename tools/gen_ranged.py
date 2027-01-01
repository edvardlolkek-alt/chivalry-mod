# Throwing weapons, bows, crossbows, arrows and bolts. Run by gen_weapons.py after gen_classes.py.
import math, os
from PIL import Image, ImageDraw

# material: (light, base, dark)
MAT = {'wood': ((188, 138, 84), (140, 94, 52), (92, 58, 32)), 'yew': ((196, 128, 66), (146, 84, 40), (94, 50, 26)),
       'dwood': ((142, 100, 66), (100, 66, 42), (62, 40, 28)), 'steel': ((240, 244, 250), (170, 180, 196), (100, 108, 126)),
       'iron': ((180, 186, 200), (122, 128, 144), (74, 78, 94)), 'leather': ((154, 98, 62), (102, 60, 38), (60, 34, 24)),
       'cloth': ((224, 88, 72), (178, 44, 40), (112, 24, 30)), 'rope': ((244, 238, 218), (214, 206, 182), (166, 156, 134)),
       'feather': ((250, 250, 250), (214, 212, 208), (150, 146, 146))}
FLAT = ('rope',)          # too thin to shade or outline

def paint(draw):
    cells = {}
    def put(mask, material):
        for x in range(32):
            for y in range(32):
                if mask.getpixel((x, y)): cells[(x, y)] = material
    def line(points, material, width=2):
        mask = Image.new('1', (32, 32)); ImageDraw.Draw(mask).line(points, fill=1, width=width); put(mask, material)
    def poly(points, material):
        mask = Image.new('1', (32, 32)); ImageDraw.Draw(mask).polygon(points, fill=1, outline=1); put(mask, material)
    draw(line, poly)
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    for (x, y), m in cells.items():
        light, base, dark = MAT[m]
        c = base
        if m not in FLAT:
            if cells.get((x - 1, y)) != m or cells.get((x, y - 1)) != m: c = light
            elif cells.get((x + 1, y)) != m or cells.get((x, y + 1)) != m: c = dark
            if m in ('wood', 'dwood', 'yew') and c == base and (x * 7 + y * 3) % 11 < 2: c = dark
            if m == 'leather' and (x - y) % 3 == 0: c = dark
        img.putpixel((x, y), c + (255,))
    solid = {k for k, m in cells.items() if m not in FLAT}
    for x in range(32):
        for y in range(32):
            if (x, y) not in cells and any((x + i, y + j) in solid for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                img.putpixel((x, y), (26, 18, 18, 255))
    return img

# ---- real sizes: a block is a metre
def _turn(rotation):
    def one(axis, deg):
        c, n = math.cos(math.radians(deg)), math.sin(math.radians(deg))
        m = [[1, 0, 0], [0, 1, 0], [0, 0, 1]]
        i, j = {0: (1, 2), 1: (2, 0), 2: (0, 1)}[axis]
        m[i][i] = c; m[j][j] = c; m[i][j] = -n; m[j][i] = n
        return m
    def times(a, b): return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    return times(times(one(0, rotation[0]), one(1, rotation[1])), one(2, rotation[2]))

def _at(px, py):
    """A pixel of a 32x32 picture in model units from the middle."""
    return (px / 2 - 8, 8 - py / 2, 0)

def _fit(rotation, translation, base, factor, hand, grip):
    """Scales a vanilla transform so that our grip lands where the vanilla grip `hand` was."""
    m = _turn(rotation); s = min(4.0, base * factor)
    t = [round(translation[i] + sum(m[i][j] * (base * hand[j] - s * grip[j]) for j in range(3)), 3) for i in range(3)]
    return {"rotation": rotation, "translation": t, "scale": [round(s, 3)] * 3}

def held(img, grip, length):
    """Swords' pose, for a picture drawn from lower left to upper right."""
    across = [x - y for x in range(32) for y in range(32) if img.getpixel((x, y))[3]]
    drawn = (max(across) - min(across)) / 32.0
    third = length * 1.07 * math.sqrt(2) / drawn
    first = 0.68 * min(2.1, 1.35 * length ** 0.6)
    vanilla = _at(7, 25)
    d = {"thirdperson_righthand": _fit([0, -90, 55], [0, 4, .5], 1.0, third, vanilla, _at(*grip)),
         "firstperson_righthand": _fit([0, -90, 25], [1.13, 3.2, 1.13], 1.0, first, vanilla, _at(*grip))}
    d["thirdperson_righthand"] = _fit([0, -90, 55], [0, 4, .5], .85, third / .85, vanilla, _at(*grip))
    d["firstperson_righthand"] = _fit([0, -90, 25], [1.13, 3.2, 1.13], .68, first / .68, vanilla, _at(*grip))
    for side in ('thirdperson', 'firstperson'):
        right = d[side + '_righthand']; r = right['rotation']
        d[side + '_lefthand'] = dict(right, rotation=[r[0], -r[1], -r[2]])
    return d

def save(name, img, model):
    img.save(f'{A}/textures/item/{name}.png')
    dump(f'{A}/models/item/{name}.json', model)

def thing(name, draw, grip, length):
    img = paint(draw)
    save(name, img, {"parent": "minecraft:item/handheld", "textures": {"layer0": f"bladewound:item/{name}"},
                     "display": held(img, grip, length)})

def javelin(line, poly):
    line([(1, 30), (24, 7)], 'wood', 2)
    poly([(30, 1), (28, 8), (24, 9), (22, 7), (23, 3)], 'steel')
    line([(22, 9), (24, 7)], 'iron', 3)
    line([(11, 20), (15, 16)], 'leather', 3)
    line([(1, 30), (3, 28)], 'iron', 2)

def axe(line, poly):
    line([(4, 29), (23, 10)], 'wood', 3)
    poly([(16, 7), (20, 2), (24, 3), (23, 8), (20, 11)], 'iron')
    poly([(22, 9), (26, 6), (30, 12), (28, 20), (23, 18), (22, 14), (19, 12)], 'steel')
    line([(5, 28), (10, 23)], 'leather', 3)

def knife(line, poly):
    poly([(14, 15), (24, 5), (30, 1), (28, 8), (18, 19)], 'steel')
    line([(16, 16), (25, 7)], 'iron', 1)
    line([(6, 25), (14, 17)], 'leather', 4)
    line([(12, 13), (20, 21)], 'iron', 2)
    poly([(3, 28), (4, 24), (7, 24), (8, 27), (5, 29)], 'iron')

def mallet(line, poly):
    line([(5, 29), (20, 13)], 'wood', 3)
    poly([(12, 8), (20, 1), (31, 13), (24, 20)], 'dwood')
    line([(15, 6), (26, 18)], 'iron', 2)
    line([(6, 28), (11, 23)], 'leather', 3)

def arrow(line, poly):
    line([(4, 27), (25, 6)], 'wood', 2)
    poly([(30, 1), (29, 9), (25, 6), (22, 3)], 'steel')
    poly([(3, 20), (9, 19), (12, 22), (6, 26)], 'feather')
    poly([(11, 28), (12, 22), (9, 19), (5, 25)], 'cloth')

def bolt(line, poly):
    line([(8, 23), (22, 9)], 'dwood', 3)
    poly([(30, 1), (28, 12), (23, 9), (19, 4)], 'iron')
    poly([(4, 21), (10, 19), (12, 22), (8, 25)], 'leather')
    poly([(10, 27), (12, 22), (9, 20), (6, 24)], 'leather')

thing('javelin', javelin, (13, 18), 1.8)
thing('throwing_axe', axe, (8, 25), 0.55)
thing('throwing_knife', knife, (9, 22), 0.32)
thing('mallet', mallet, (8, 26), 0.5)
thing('war_arrow', arrow, (14, 17), 0.8)
thing('bolt', bolt, (13, 18), 0.42)

def bow(pull, heavy):
    def draw(line, poly):
        wood = 'yew' if heavy else 'wood'
        tips = ((30, 3), (2, 30)) if heavy else ((27, 5), (5, 27))
        limb = ([tips[0], (24, 3), (18, 3), (12, 6), (7, 11), (4, 17), (3, 23), tips[1]] if heavy else
                [tips[0], (20, 4), (14, 6), (9, 9), (6, 14), (4, 20), tips[1]])
        line(limb, wood, 3)
        line(limb[2:-2], wood, 4 if heavy else 3)
        nock = (16 + max(pull, 0) * 3, 16 + max(pull, 0) * 3) if pull >= 0 else None
        line([tips[0], nock, tips[1]] if nock else list(tips), 'rope', 1)
        line([(7, 12), (12, 7)] if heavy else [(8, 11), (11, 8)], 'leather', 4)
        for end in tips: line([end, end], 'iron', 2)
        if nock:
            head = (nock[0] - 17, nock[1] - 17)
            line([nock, head], 'wood', 1)
            poly([(head[0] - 3, head[1] - 3), (head[0] + 3, head[1] - 1), (head[0] - 1, head[1] + 3)], 'steel')
            poly([(nock[0] - 1, nock[1] - 5), (nock[0] + 2, nock[1] - 2), (nock[0] - 1, nock[1] - 1)], 'cloth')
            poly([(nock[0] - 5, nock[1] - 1), (nock[0] - 2, nock[1] + 2), (nock[0] - 1, nock[1] - 1)], 'feather')
    return draw

def posed(parent, grip, vanilla, factor_third, factor_first, poses):
    d = {}
    for where, (rotation, translation, base) in poses.items():
        factor = factor_third if where.startswith('third') else factor_first
        d[where] = _fit(rotation, translation, base, factor, _at(*vanilla), _at(*grip))
    return d

BOW_POSES = {"thirdperson_righthand": ([-80, 260, -40], [-1, -2, 2.5], .9),
             "thirdperson_lefthand": ([-80, -280, 40], [-1, -2, 2.5], .9),
             "firstperson_righthand": ([0, -90, 25], [1.13, 3.2, 1.13], .68),
             "firstperson_lefthand": ([0, 90, -25], [1.13, 3.2, 1.13], .68)}
XBOW_POSES = {"thirdperson_righthand": ([-90, 0, -60], [2, .1, -3], .9),
              "thirdperson_lefthand": ([-90, 0, 30], [2, .1, -3], .9),
              "firstperson_righthand": ([-90, 0, -55], [1.13, 3.2, 1.13], .68),
              "firstperson_lefthand": ([-90, 0, 35], [1.13, 3.2, 1.13], .68)}

# war bow about 1.5 m, heavy bow a 1.85 m longbow
for name, heavy, third, first in (('war_bow', False, 1.6, 1.2), ('heavy_bow', True, 1.9, 1.35)):
    shown = posed('bow', (10, 9), (10, 9), third, first, BOW_POSES)
    for i in range(3):
        save(f'{name}_{i}', paint(bow(i, heavy)), {"parent": "minecraft:item/bow",
             "textures": {"layer0": f"bladewound:item/{name}_{i}"}, "display": shown})
    over = lambda i, pull: {"predicate": dict({"pulling": 1}, **({"pull": pull} if pull else {})), "model": f"bladewound:item/{name}_{i}"}
    save(name, paint(bow(-1, heavy)), {"parent": "minecraft:item/bow", "textures": {"layer0": f"bladewound:item/{name}"},
         "display": shown, "overrides": [over(0, 0), over(1, .65), over(2, .9)]})

def crossbow(pull, heavy, loaded=False):
    def draw(line, poly):
        wood = 'dwood' if heavy else 'wood'
        line([(5, 28), (24, 9)], wood, 5 if heavy else 3)
        poly([(2, 27), (6, 23), (10, 27), (6, 31)], wood)                    # butt
        limb = [(9, 1), (17, 3), (23, 8), (28, 14), (31, 22)] if heavy else [(12, 3), (19, 5), (24, 9), (27, 13), (29, 20)]
        line(limb, 'iron' if heavy else 'yew', 3 if heavy else 2)
        nock = (20 - pull * 3, 12 + pull * 3)
        line([limb[0], nock, limb[-1]], 'rope', 1)
        if loaded:
            line([nock, (27, 5)], 'wood', 2); poly([(31, 1), (29, 8), (24, 3)], 'steel')
        line([(12, 23), (15, 26), (17, 24)], 'iron', 1)                      # trigger
        line([(21, 8), (25, 12)], 'iron', 2)
        if heavy: line([(26, 2), (31, 7)], 'iron', 2)                        # stirrup
    return draw

# a light crossbow about 0.85 m long, the heavy one about 1.05 m
for name, heavy, third in (('war_crossbow', False, 0.8), ('heavy_crossbow', True, 1.0)):
    shown = posed('crossbow', (11, 22), (11, 22), third, 1.15 if heavy else 1.0, XBOW_POSES)
    def model(texture_name, **extra):
        return dict({"parent": "minecraft:item/crossbow", "textures": {"layer0": f"bladewound:item/{texture_name}"},
                     "display": shown}, **extra)
    for key, (pull, loaded) in {'0': (0, False), '1': (1, False), '2': (2, False), 'loaded': (2, True)}.items():
        save(f'{name}_{key}', paint(crossbow(pull, heavy, loaded)), model(f'{name}_{key}'))
    ref = lambda key, **p: {"predicate": p, "model": f"bladewound:item/{name}_{key}"}
    save(name, paint(crossbow(0, heavy)), model(name, overrides=[ref('0', pulling=1), ref('1', pulling=1, pull=.58),
         ref('2', pulling=1, pull=1.0), ref('loaded', charged=1)]))

if os.environ.get('PREVIEW'):
    names = ['javelin', 'throwing_axe', 'throwing_knife', 'mallet', 'war_arrow', 'bolt', 'war_bow', 'war_bow_2',
             'heavy_bow', 'heavy_bow_2', 'war_crossbow', 'heavy_crossbow_loaded']
    sheet = Image.new('RGBA', (6 * 200, 2 * 200), (139, 139, 139, 255))
    for i, n in enumerate(names):
        tile = Image.open(f'{A}/textures/item/{n}.png').resize((192, 192), Image.NEAREST)
        sheet.alpha_composite(tile, (i % 6 * 200 + 4, i // 6 * 200 + 4))
    sheet.save('/tmp/ranged.png')

FE, ST_, FEA, S_, FL_ = 'minecraft:iron_ingot', 'minecraft:stick', 'minecraft:feather', 'minecraft:string', 'minecraft:flint'
recipe('javelin', ['  I', ' S ', 'S  '], I=FE, S=ST_)
recipe('throwing_axe', ['II', 'IS', ' S'], I=FE, S=ST_)
recipe('throwing_knife', [' I', 'S '], I=FE, S=ST_)
recipe('mallet', ['III', ' S '], I=FE, S=ST_)
recipe('war_arrow', ['F', 'S', 'E'], F=FL_, S=ST_, E=FEA)
recipe('bolt', ['I', 'S', 'E'], I=FE, S=ST_, E=FEA)
recipe('war_bow', [' ST', 'S T', ' ST'], S=ST_, T=S_)
recipe('heavy_bow', [' LT', 'I T', ' LT'], L='#minecraft:logs', I=FE, T=S_)
recipe('war_crossbow', ['SIS', 'TST', ' S '], S=ST_, I=FE, T=S_)
recipe('heavy_crossbow', ['IBI', 'TST', ' S '], S=ST_, I=FE, T=S_, B='minecraft:iron_block')

for name in ('war_arrow', 'bolt'):   # four at a time, as in vanilla
    path = f'{R}/data/bladewound/recipes/{name}.json'
    made = json.load(open(path))
    made['result']['count'] = 4
    dump(path, made)

TEXT = {'item.bladewound.javelin': ('Дротик', 'Javelin'), 'item.bladewound.throwing_axe': ('Метательный топор', 'Throwing Axe'),
        'item.bladewound.throwing_knife': ('Метательный нож', 'Throwing Knife'), 'item.bladewound.mallet': ('Метательный молоток', 'Mallet'),
        'item.bladewound.war_arrow': ('Боевая стрела', 'War Arrow'), 'item.bladewound.bolt': ('Болт', 'Bolt'),
        'item.bladewound.war_bow': ('Боевой лук', 'War Bow'), 'item.bladewound.heavy_bow': ('Тяжёлый лук', 'Heavy Bow'),
        'item.bladewound.war_crossbow': ('Арбалет', 'Crossbow'), 'item.bladewound.heavy_crossbow': ('Тяжёлый арбалет', 'Heavy Crossbow'),
        'entity.bladewound.arrow': ('Стрела', 'Arrow'), 'entity.bladewound.javelin': ('Дротик', 'Javelin'),
        'bladewound.stat.thrown': ('Урон броска: %s', 'Thrown damage: %s'),
        'bladewound.throw_hint': ('ПКМ или G: бросить (G — и из левой руки)', 'Right click or G: throw (G also from the off hand)'),
        'bladewound.class.only': ('Класс: %s', 'Class: %s'),
        'bladewound.class.wrong': ('Не для вашего класса (M — выбрать)', 'Not for your class (M to choose)')}
for lang, i in (('ru_ru', 0), ('en_us', 1)):
    path = f'{A}/lang/{lang}.json'
    j = json.load(open(path))
    for key, pair in TEXT.items():
        j[key] = pair[i]
    dump(path, j)
print('ranged done')
