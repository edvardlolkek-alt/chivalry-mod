# Plate, brigandine and gambeson, and the class pictures. Run by gen_weapons.py after gen_army.py.
from PIL import ImageDraw

# --- three armours ---------------------------------------------------------------------------
PLATE, PLATE2, EDGE = (196, 202, 214), (150, 156, 170), (78, 82, 96)
BRIG, BRIG2, RIVET = (122, 40, 46), (92, 28, 36), (206, 196, 160)
PAD, PAD2, STITCH = (196, 170, 120), (172, 146, 100), (112, 90, 60)

def full(colour):
    def helm(f, x, y, w, h):
        if f == 'bottom': return None
        if f == 'front' and y == 3 and 1 <= x <= 6: return BLACK
        return colour('helm', f, x, y)
    def body(f, x, y, w, h): return colour('body', f, x, y)
    def arm(f, x, y, w, h): return None if f == 'bottom' else colour('arm', f, x, y)
    def boots(f, x, y, w, h): return None if f == 'top' or y < 7 and f != 'bottom' else colour('boots', f, x, y)
    def legs(f, x, y, w, h): return None if f == 'bottom' or y > 9 else colour('legs', f, x, y)
    return helm, body, arm, boots, legs

def plate_c(part, f, x, y):
    if part == 'helm' and f == 'front' and x in (3, 4) and y > 3: return EDGE
    if y in (3, 7) and part != 'helm' or part == 'helm' and y == 7: return EDGE     # joints between plates
    return PLATE if (x + 1) % 4 else PLATE2

def brig_c(part, f, x, y):
    if part == 'helm': return PLATE2 if y < 4 or f == 'top' else mail(x, y)
    if part == 'boots': return LEATHER
    if part == 'arm' and y >= 8: return EDGE
    if x % 3 == 1 and y % 3 == 1: return RIVET
    return BRIG if y % 3 else BRIG2

def pad_c(part, f, x, y):
    if part == 'helm': return PAD2 if y < 5 or f == 'top' else STITCH
    if part == 'boots': return STITCH if y == 7 else LEATHER
    if x % 3 == 0: return STITCH                                                   # quilting
    return PAD if y % 4 else PAD2

NEW = {'plate': (plate_c, (PLATE, EDGE), 'minecraft:iron_block'),
       'brigandine': (brig_c, (BRIG, RIVET), 'minecraft:leather'),
       'gambeson': (pad_c, (PAD, STITCH), 'minecraft:string')}
for side, (colour, (a, b), extra_item) in NEW.items():
    helm, body, arm, boots, legs = full(colour)
    sheet(f'{M}/{side}_layer_1.png', [(HEAD, helm), (BODY, body), (ARM, arm), (LEG, boots)])
    sheet(f'{M}/{side}_layer_2.png', [(LEG, legs), (BODY, waist(LEATHER, GOLD))])
    for piece in ICONS:
        picture(f'{A}/textures/item/{side}_{piece}.png', ICONS[piece], {'o': (30, 24, 28), 'a': a, 'b': b})
        dump(f'{A}/models/item/{side}_{piece}.json', {"parent": "minecraft:item/generated",
             "textures": {"layer0": f"bladewound:item/{side}_{piece}"}})
    for piece, pattern in (('helmet', ['IXI', 'I I']), ('chestplate', ['I I', 'IXI', 'III']),
                           ('leggings', ['IXI', 'I I', 'I I']), ('boots', ['X X', 'I I'])):
        if side == 'gambeson':   # cloth, not iron
            recipe(f'{side}_{piece}', pattern, I='minecraft:white_wool', X=extra_item)
        else:
            recipe(f'{side}_{piece}', pattern, I='minecraft:iron_ingot', X=extra_item)

# --- class pictures, 64 x 96 -------------------------------------------------------------------
SKIN, WOOD, INK = (214, 166, 128), (130, 88, 48), (26, 20, 24)

def portrait(name, sky, draw):
    img = Image.new('RGBA', (64, 96), (0, 0, 0, 255))
    d = ImageDraw.Draw(img)
    for y in range(96):
        d.line([(0, y), (63, y)], fill=mix(sky, (14, 12, 18), y / 96) + (255,))
    d.ellipse([10, 84, 54, 93], fill=(18, 14, 18, 255))

    def box(x0, y0, x1, y1, c):
        d.rectangle([x0, y0, x1, y1], fill=c + (255,), outline=INK + (255,))

    def line(points, c, width=2):
        d.line(points, fill=c + (255,), width=width)

    def poly(points, c):
        d.polygon(points, fill=c + (255,), outline=INK + (255,))
    draw(box, line, poly)
    img.save(f'{A}/textures/gui/class_{name}.png')

def man(box, legs, torso, arms, boots):
    box(23, 62, 30, 84, legs); box(33, 62, 40, 84, legs)
    box(22, 80, 30, 88, boots); box(33, 80, 41, 88, boots)
    box(15, 36, 21, 58, arms); box(42, 36, 48, 58, arms)
    box(21, 34, 42, 64, torso)
    box(25, 18, 38, 33, SKIN)
    box(28, 25, 29, 26, INK); box(34, 25, 35, 26, INK)

def archer(box, line, poly):
    for i in range(3):   # arrows over the shoulder
        line([(40 - i * 3, 36), (50 - i * 3, 14)], WOOD, 1)
        poly([(49 - i * 3, 16), (52 - i * 3, 10), (52 - i * 3, 17)], (220, 220, 214))
    man(box, (86, 70, 48), (62, 108, 60), (78, 128, 72), (92, 60, 36))
    poly([(22, 30), (24, 15), (32, 9), (40, 15), (42, 30), (38, 32), (38, 20), (25, 20), (25, 32)], (48, 88, 48))
    box(21, 52, 42, 55, LEATHER)
    line([(12, 14), (6, 32), (6, 58), (12, 78)], WOOD, 3)
    line([(12, 14), (12, 78)], (224, 220, 200), 1)
    box(9, 45, 17, 51, SKIN)

def vanguard(box, line, poly):
    line([(14, 66), (55, 8)], INK, 8)           # great sword on the shoulder
    line([(20, 58), (54, 10)], PLATE, 5)
    line([(22, 55), (52, 13)], (236, 240, 248), 1)
    man(box, (58, 52, 58), (168, 44, 40), (140, 36, 34), (48, 36, 32))
    poly([(23, 24), (24, 15), (32, 10), (39, 15), (40, 24), (36, 21), (27, 21)], PLATE2)
    box(27, 30, 36, 34, (120, 76, 44))
    box(12, 33, 23, 41, PLATE2); box(40, 33, 51, 41, PLATE2)
    line([(14, 59), (24, 67)], EDGE, 3); box(13, 58, 20, 65, SKIN)

def footman(box, line, poly):
    line([(50, 4), (50, 88)], WOOD, 3)
    poly([(50, 1), (46, 13), (50, 17), (54, 13)], PLATE)
    man(box, (70, 76, 96), (64, 90, 150), (130, 136, 148), (80, 56, 36))
    box(24, 14, 39, 20, PLATE2); box(19, 19, 44, 22, PLATE)     # kettle hat
    box(46, 46, 53, 53, SKIN)
    d_box = [(5, 40), (27, 40), (27, 56), (16, 70), (5, 56)]
    poly(d_box, (64, 90, 150))
    line([(16, 42), (16, 66)], GOLD, 3); line([(7, 50), (25, 50)], GOLD, 3)

def knight(box, line, poly):
    poly([(32, 12), (40, 2), (52, 4), (44, 8), (46, 14), (36, 12)], (184, 34, 38))
    man(box, PLATE2, PLATE, PLATE2, EDGE)
    box(23, 12, 40, 33, PLATE); box(25, 23, 38, 25, INK); line([(31, 14), (31, 33)], GOLD, 2)
    box(12, 33, 23, 41, PLATE); box(40, 33, 51, 41, PLATE)
    box(27, 36, 36, 62, WHITE); line([(31, 38), (31, 60)], CROSS, 3); line([(28, 45), (35, 45)], CROSS, 3)
    line([(52, 8), (52, 52)], INK, 6); line([(52, 9), (52, 50)], (232, 236, 246), 3)
    line([(45, 52), (59, 52)], GOLD, 3); box(48, 54, 55, 61, EDGE)
    poly([(3, 38), (24, 38), (22, 60), (13, 74), (5, 60)], WHITE)
    line([(13, 40), (13, 70)], CROSS, 4); line([(5, 49), (22, 49)], CROSS, 4)

portrait('archer', (86, 140, 110), archer)
portrait('vanguard', (170, 84, 62), vanguard)
portrait('footman', (92, 120, 180), footman)
portrait('knight', (176, 146, 86), knight)

TEXT = {'bladewound.classes': ('Выбор класса', 'Choose your class'),
        'bladewound.class.chosen': ('Выбран', 'Chosen'),
        'bladewound.class.archer': ('Лучник', 'Archer'), 'bladewound.class.vanguard': ('Авангард', 'Vanguard'),
        'bladewound.class.footman': ('Пехотинец', 'Footman'), 'bladewound.class.knight': ('Рыцарь', 'Knight'),
        'key.bladewound.classes': ('Меню классов', 'Class menu'),
        'bladewound.armor.plate': ('Латы: крепки против режущих, слабы против дробящих', 'Plate: strong against cutting, weak to blunt'),
        'bladewound.armor.brigandine': ('Бригантина: держит рубящие удары', 'Brigandine: stops chopping blows'),
        'bladewound.armor.gambeson': ('Стёганка: гасит дробящие, слаба против режущих', 'Gambeson: soaks up blunt, weak to cutting'),
        'bladewound.armor.part': ('Защищает ту часть тела, на которую надета', 'Guards the part of the body it covers'),
        'bladewound.armor.plate.set': ('Полный комплект: скорость -8%', 'Full set: speed -8%'),
        'bladewound.armor.gambeson.set': ('Полный комплект: стамина +25%', 'Full set: stamina +25%')}
for lang, i in (('ru_ru', 0), ('en_us', 1)):
    path = f'{A}/lang/{lang}.json'
    j = json.load(open(path))
    for key, pair in TEXT.items():
        j[key] = pair[i]
    for side, ru, en in (('plate', ('Латный шлем', 'Латный нагрудник', 'Латные поножи', 'Латные сапоги'), 'Plate'),
                         ('brigandine', ('Шлем с бармицей', 'Бригантина', 'Бригантные поножи', 'Бригантные сапоги'), 'Brigandine'),
                         ('gambeson', ('Стёганый чепец', 'Стёганка', 'Стёганые штаны', 'Мягкие сапоги'), 'Gambeson')):
        for piece, pru, pen in zip(('helmet', 'chestplate', 'leggings', 'boots'), ru, ('helmet', 'chestplate', 'leggings', 'boots')):
            j[f'item.bladewound.{side}_{piece}'] = (pru, f'{en} {pen}')[i]
    dump(path, j)
print('classes done')
