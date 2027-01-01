# Throwing weapons, bows, crossbows, arrows and bolts. Run by gen_weapons.py after gen_classes.py.
from PIL import ImageDraw
OUT, W1, W2, ST, ST2, FL, ROPE = (30, 22, 20), (140, 96, 52), (96, 62, 34), (214, 220, 230), (140, 146, 160), (196, 60, 52), (226, 220, 200)

def sprite(name, draw, model=None):
    img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    def line(points, c, width=2):
        d.line(points, fill=c + (255,), width=width)
    def poly(points, c):
        d.polygon(points, fill=c + (255,), outline=OUT + (255,))
    draw(line, poly)
    img.save(f'{A}/textures/item/{name}.png')
    dump(f'{A}/models/item/{name}.json', model or {"parent": "minecraft:item/handheld",
         "textures": {"layer0": f"bladewound:item/{name}"}})

def javelin(line, poly):
    line([(2, 29), (25, 6)], W1, 2); line([(3, 30), (24, 9)], W2, 1)
    poly([(30, 1), (28, 9), (25, 8), (23, 6), (22, 3)], ST)
    line([(9, 22), (13, 18)], FL, 3)

def axe(line, poly):
    line([(6, 28), (22, 10)], W1, 3)
    poly([(17, 5), (24, 2), (30, 8), (29, 17), (23, 14), (20, 11)], ST)
    line([(7, 27), (10, 24)], FL, 3)

def knife(line, poly):
    line([(8, 24), (13, 19)], W2, 4)
    poly([(12, 16), (25, 5), (27, 5), (26, 9), (16, 20)], ST)
    line([(11, 16), (17, 21)], ST2, 2)

def mallet(line, poly):
    line([(6, 28), (20, 13)], W1, 3)
    poly([(14, 7), (20, 2), (30, 12), (25, 18)], ST2)
    line([(19, 5), (27, 13)], ST, 2)

def arrow(line, poly):
    line([(5, 26), (24, 7)], W1, 1)
    poly([(29, 2), (27, 9), (22, 4)], ST)
    for o in (0, 4):
        line([(3 + o, 24 - o), (8 + o, 24 - o)], FL, 1); line([(8 + o, 24 - o), (8 + o, 29 - o)], ROPE, 1)

def bolt(line, poly):
    line([(9, 23), (22, 10)], W2, 3)
    poly([(29, 3), (26, 13), (19, 6)], ST2)
    line([(6, 23), (11, 23)], ST, 2); line([(9, 21), (9, 27)], ST, 2)

sprite('javelin', javelin); sprite('throwing_axe', axe); sprite('throwing_knife', knife); sprite('mallet', mallet)
sprite('war_arrow', arrow); sprite('bolt', bolt)

def bow(pull, heavy):
    def draw(line, poly):
        wood, width = (W2, 4) if heavy else (W1, 3)
        limb = [(28, 5), (19, 3), (10, 8), (5, 17), (4, 28)]
        line(limb, OUT, width + 2); line(limb, wood, width)
        nock = (16 + pull * 3, 16 + pull * 3)
        line([(28, 5), nock, (4, 28)], ROPE, 1)
        line([(8, 11), (11, 8)], FL if heavy else ST2, 4)
        if pull >= 0:
            line([nock, (nock[0] - 16, nock[1] - 16)], W1, 1)
            poly([(nock[0] - 19, nock[1] - 19), (nock[0] - 13, nock[1] - 17), (nock[0] - 17, nock[1] - 13)], ST)
    return draw

for name, heavy in (('war_bow', False), ('heavy_bow', True)):
    for i in range(3):
        sprite(f'{name}_{i}', bow(i, heavy), {"parent": "minecraft:item/bow", "textures": {"layer0": f"bladewound:item/{name}_{i}"}})
    over = lambda i, pull: {"predicate": dict({"pulling": 1}, **({"pull": pull} if pull else {})), "model": f"bladewound:item/{name}_{i}"}
    sprite(name, bow(-1, heavy), {"parent": "minecraft:item/bow", "textures": {"layer0": f"bladewound:item/{name}"},
                                  "overrides": [over(0, 0), over(1, .65), over(2, .9)]})

def crossbow(pull, heavy, loaded=False):
    def draw(line, poly):
        line([(4, 28), (24, 8)], OUT, 7 if heavy else 5); line([(5, 27), (23, 9)], W2 if heavy else W1, 5 if heavy else 3)
        limb = [(10, 2), (20, 5), (27, 12), (30, 22)]
        line(limb, OUT, 5 if heavy else 4); line(limb, ST2 if heavy else W2, 3 if heavy else 2)
        nock = (20 - pull * 3, 12 + pull * 3)
        line([(10, 2), nock, (30, 22)], ROPE, 1)
        if loaded:
            line([nock, (27, 5)], W1, 2); poly([(31, 1), (29, 8), (24, 3)], ST)
        line([(10, 23), (14, 27)], ST2, 2)
    return draw

for name, heavy in (('war_crossbow', False), ('heavy_crossbow', True)):
    states = {'0': (0, False), '1': (1, False), '2': (2, False), 'loaded': (2, True)}
    for key, (pull, loaded) in states.items():
        sprite(f'{name}_{key}', crossbow(pull, heavy, loaded), {"parent": "minecraft:item/crossbow", "textures": {"layer0": f"bladewound:item/{name}_{key}"}})
    ref = lambda key, **p: {"predicate": p, "model": f"bladewound:item/{name}_{key}"}
    sprite(name, crossbow(0, heavy), {"parent": "minecraft:item/crossbow", "textures": {"layer0": f"bladewound:item/{name}"},
        "overrides": [ref('0', pulling=1), ref('1', pulling=1, pull=.58), ref('2', pulling=1, pull=1.0), ref('loaded', charged=1)]})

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
        'entity.bladewound.arrow': ('Стрела', 'Arrow'),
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
