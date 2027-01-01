# Armour, skins, recruit items, recipes and texts of the two armies. Run by gen_weapons.py.
os.makedirs(f'{A}/textures/models/armor', exist_ok=True)
os.makedirs(f'{A}/textures/entity', exist_ok=True)

def faces(x, y, w, h, d):
    """Rectangles of one box in the classic skin layout."""
    return {'top': (x + d, y, w, d), 'bottom': (x + d + w, y, w, d), 'right': (x, y + d, d, h),
            'front': (x + d, y + d, w, h), 'left': (x + d + w, y + d, d, h), 'back': (x + 2 * d + w, y + d, w, h)}
HEAD, HAT = faces(0, 0, 8, 8, 8), faces(32, 0, 8, 8, 8)
BODY, ARM, LEG = faces(16, 16, 8, 12, 4), faces(40, 16, 4, 12, 4), faces(0, 16, 4, 12, 4)

def fill(img, box, colour):
    """colour(face, x, y, width, height) gives a colour or None."""
    for face, (ox, oy, w, h) in box.items():
        for x in range(w):
            for y in range(h):
                c = colour(face, x, y, w, h)
                if c:
                    shade = 1.0 - .12 * (face in ('right', 'left')) - .08 * (face == 'back') - .25 * (face == 'bottom')
                    k = shade * (1 + (noise(ox + x, oy + y) - .5) * .12)
                    img.putpixel((ox + x, oy + y), tuple(max(0, min(255, int(v * k))) for v in c) + (255,))

STEEL, DARK, MAIL, MAIL2 = (184, 190, 202), (62, 66, 80), (138, 142, 152), (104, 108, 120)
WHITE, CROSS, GOLD = (232, 228, 216), (178, 30, 34), (220, 176, 66)
GREEN, GREEN2, BLACK, LEATHER = (36, 112, 70), (22, 76, 48), (34, 32, 38), (112, 72, 42)
def mail(x, y): return MAIL if (x + y) % 2 else MAIL2

def helm_c(f, x, y, w, h):
    if f == 'bottom': return None
    if f == 'front':
        if y == 3 and 1 <= x <= 6 and x not in (3, 4): return BLACK          # eye slits
        if x in (3, 4) or y == 2: return GOLD                                # the cross on the face
        if y >= 5 and x in (1, 6) and y % 2: return BLACK                    # breaths
    if y == 0 and f != 'top': return (214, 220, 230)
    if f == 'top' and (x in (3, 4) or y in (3, 4)): return GOLD
    return STEEL if y < 6 or f == 'top' else DARK

def body_c(f, x, y, w, h):
    if f in ('front', 'back'):
        if y == 8: return LEATHER if x not in (3, 4) else GOLD                # belt
        if y == 0 and 2 <= x <= 5: return mail(x, y)
        if (x in (3, 4) and 1 <= y <= 7) or (y in (3, 4) and 1 <= x <= 6): return CROSS
        return WHITE
    return WHITE if f == 'top' else mail(x, y)

def arm_c(f, x, y, w, h):
    if f in ('top',) or (y < 3 and f != 'bottom'): return STEEL if y != 2 else DARK
    if f == 'bottom' or y >= 9: return DARK if y == 9 else STEEL            # gauntlet
    return mail(x, y)

def boots_c(f, x, y, w, h):
    if f == 'top' or y < 7 and f != 'bottom': return None
    return GOLD if y == 7 else STEEL if y < 10 else DARK

def legs_c(f, x, y, w, h):
    if f == 'bottom' or y > 9: return None
    if y == 5: return STEEL                                                   # knee
    if f == 'front' and y < 3: return WHITE
    return mail(x, y)

def waist(colour, buckle):
    def c(f, x, y, w, h):
        if f in ('top', 'bottom') or y < 8: return None
        return buckle if f == 'front' and x in (3, 4) and y == 8 else colour
    return c

def helm_s(f, x, y, w, h):
    if f == 'bottom': return None
    if f == 'front' and 3 <= y <= 7 and 1 <= x <= 6:                          # open face with a nose guard
        return STEEL if x in (3, 4) and y <= 4 else None
    if y >= 4 and f != 'top': return mail(x, y)                               # mail veil
    if f == 'top' and x in (3, 4) and y in (3, 4): return GOLD
    return GOLD if y == 3 else STEEL

def turban(f, x, y, w, h):
    if f == 'bottom': return None
    if f == 'top': return WHITE if (x + y) % 3 else (200, 196, 184)
    if y > 2: return None
    if f == 'front' and x in (3, 4) and y == 1: return GREEN
    return WHITE if (x + y * 2) % 5 else (196, 190, 176)

def body_s(f, x, y, w, h):
    if f in ('front', 'back'):
        if y in (7, 8): return CROSS if y == 7 else GOLD                      # sash
        if y < 4 and 2 <= x <= 5: return (170, 150, 96) if (x + y) % 2 else (128, 110, 66)   # scales
        if x in (0, 7) or y == 11 or (f == 'front' and x in (3, 4) and y > 8): return GOLD
        if f == 'back' and 2 <= x <= 5 and 2 <= y <= 5 and abs((x - 3.5) ** 2 + (y - 3.5) ** 2 - 3) < 2.2: return GOLD
        return GREEN
    return GREEN if f == 'top' else GREEN2

def arm_s(f, x, y, w, h):
    if f == 'top' or (y < 2 and f != 'bottom'): return GOLD if y == 1 else STEEL
    if f == 'bottom': return LEATHER
    if y >= 7: return GOLD if y in (7, 10) else LEATHER                       # bracer
    return GREEN if y < 6 else GREEN2

def boots_s(f, x, y, w, h):
    if f == 'top' or y < 7 and f != 'bottom': return None
    return GOLD if y in (7, 11) else LEATHER

def legs_s(f, x, y, w, h):
    if f == 'bottom' or y > 9: return None
    if y < 4: return GREEN2 if not (f == 'front' and x == 1) else GOLD
    return BLACK if y != 6 else GOLD

def sheet(path, parts):
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    for box, colour in parts: fill(img, box, colour)
    img.save(path)

M = f'{A}/textures/models/armor'
sheet(f'{M}/crusader_layer_1.png', [(HEAD, helm_c), (BODY, body_c), (ARM, arm_c), (LEG, boots_c)])
sheet(f'{M}/crusader_layer_2.png', [(LEG, legs_c), (BODY, waist(LEATHER, GOLD))])
sheet(f'{M}/caliphate_layer_1.png', [(HEAD, helm_s), (HAT, turban), (BODY, body_s), (ARM, arm_s), (LEG, boots_s)])
sheet(f'{M}/caliphate_layer_2.png', [(LEG, legs_s), (BODY, waist(CROSS, GOLD))])

# skins under the armour
def skin(name, flesh, beard, shirt, trousers):
    def head(f, x, y, w, h):
        if f == 'top' or y < 2 and f != 'bottom': return beard
        if f == 'front':
            if y == 4 and x in (1, 6): return (240, 240, 240)
            if y == 4 and x in (2, 5): return (60, 40, 30)
            if y >= 6 or (y == 5 and x in (2, 3, 4, 5)): return beard if not (y == 6 and x in (3, 4)) else (150, 80, 70)
        return flesh
    sheet(f'{A}/textures/entity/{name}.png', [
        (HEAD, head), (BODY, lambda f, x, y, w, h: shirt),
        (ARM, lambda f, x, y, w, h: flesh if y > 9 else shirt), (LEG, lambda f, x, y, w, h: LEATHER if y > 8 else trousers)])
skin('crusader', (206, 158, 122), (128, 90, 50), (150, 140, 122), (92, 84, 76))
skin('saracen', (172, 120, 82), (36, 28, 24), (196, 182, 150), (60, 54, 66))

# inventory icons
ICONS = {
 'helmet': ['...oooooo...', '..oaaaaaao..', '.oaaaaaaaao.', '.obbbbbbbbo.', '.oaaabbaaao.', '.oooabbaooo.', '.oaaabbaaao.',
            '.oaaaaaaaao.', '..oooooooo..'],
 'chestplate': ['.ooo....ooo.', 'oaaao..oaaao', 'oaaaaooaaaao', 'ooaaabbaaaoo', '.oabbbbbbao.', '.oaaabbaaao.',
                '.oaaabbaaao.', '.obbbbbbbbo.', '.oaaaaaaaao.', '.oooooooooo.'],
 'leggings': ['.oooooooooo.', '.obbbbbbbbo.', '.oaaaaaaaao.', '.oaaaooaaao.', '.oaaao.oaaao', '.obbbo.obbbo',
              '.oaaao.oaaao', '.oaaao.oaaao', '.ooooo.ooooo'],
 'boots': ['.oooo..oooo.', '.obbo..obbo.', '.oaao..oaao.', '.oaao..oaao.', 'ooaao..oaaoo', 'oaaao..oaaao',
           'ooooo..ooooo'],
}
LOOK = {'crusader': {'helmet': (STEEL, GOLD), 'chestplate': (WHITE, CROSS), 'leggings': (MAIL, STEEL), 'boots': (STEEL, GOLD)},
        'caliphate': {'helmet': (STEEL, WHITE), 'chestplate': (GREEN, GOLD), 'leggings': (BLACK, GOLD), 'boots': (LEATHER, GOLD)}}
for side, pieces in LOOK.items():
    for piece, (a, b) in pieces.items():
        if side not in ('crusader', 'caliphate'):
            picture(f'{A}/textures/item/{side}_{piece}.png', ICONS[piece], {'o': (30, 24, 28), 'a': a, 'b': b})
        dump(f'{A}/models/item/{side}_{piece}.json', {"parent": "minecraft:item/generated",
             "textures": {"layer0": f"bladewound:item/{side}_{piece}"}})
    wool = 'minecraft:white_wool' if side == 'crusader' else 'minecraft:green_wool'
    for piece, pattern in (('helmet', ['IWI', 'I I']), ('chestplate', ['I I', 'IWI', 'III']),
                           ('leggings', ['IWI', 'I I', 'I I']), ('boots', ['W W', 'I I'])):
        recipe(f'{side}_{piece}', pattern, I='minecraft:iron_ingot', W=wool)

# recruit items: a banner of the army with the sign of the weapon
SIGNS = {'sword': ['...x...', '...x...', '...x...', '...x...', '.xxxxx.', '...x...', '...x...'],
         'dagger': ['.......', '...x...', '...x...', '..xxx..', '...x...', '...x...', '.......'],
         'axe': ['.xxx...', 'xxxxx..', 'xxxx...', '.xxx...', '...x...', '...x...', '...x...'],
         'blunt': ['.xxxxx.', '.xxxxx.', '.xxxxx.', '...x...', '...x...', '...x...', '...x...'],
         'pole': ['...x...', '..xxx..', '.x.x.x.', '...x...', '...x...', '...x...', '...x...']}
for side, cloth, ink in (('crusader', WHITE, CROSS), ('caliphate', GREEN, GOLD)):
    for kind, sign in SIGNS.items():
        img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        for x in range(2, 14):
            for y in range(1, 15):
                if y > 12 and 6 <= x <= 9: continue
                edge = x in (2, 13) or y == 14 or (y == 12 and 6 <= x <= 9)
                img.putpixel((x, y), ((90, 62, 36) if y < 3 else mix(cloth, (0, 0, 0), .35) if edge else cloth) + (255,))
        for y, row in enumerate(sign):
            for x, ch in enumerate(row):
                if ch == 'x': img.putpixel((x + 4, y + 4), ink + (255,))
        img.save(f'{A}/textures/item/recruit_{side}_{kind}.png')
        dump(f'{A}/models/item/recruit_{side}_{kind}.json', {"parent": "minecraft:item/generated",
             "textures": {"layer0": f"bladewound:item/recruit_{side}_{kind}"}})

for lang, i in (('ru_ru', 0), ('en_us', 1)):
    path = f'{A}/lang/{lang}.json'
    j = json.load(open(path))
    for side, ru, en in (('crusader', 'крестоносца', 'Crusader'), ('caliphate', 'воина халифата', 'Caliphate')):
        for piece, pru, pen in (('helmet', 'Шлем', 'Helmet'), ('chestplate', 'Нагрудник', 'Chestplate'),
                                ('leggings', 'Поножи', 'Leggings'), ('boots', 'Сапоги', 'Boots')):
            j[f'item.bladewound.{side}_{piece}'] = (f'{pru} {ru}', f'{en} {pen}')[i]
        for kind, kru, ken in (('sword', 'с мечом', 'Swordsman'), ('dagger', 'с кинжалом', 'Cutthroat'),
                               ('axe', 'с топором', 'Axeman'), ('blunt', 'с дробящим', 'Maceman'),
                               ('pole', 'с древковым', 'Polearm')):
            name = 'Крестоносец' if side == 'crusader' else 'Воин халифата'
            j[f'item.bladewound.recruit_{side}_{kind}'] = (f'{name} {kru}', f'{en} {ken}')[i]
    j['entity.bladewound.crusader'] = ('Крестоносец', 'Crusader')[i]
    j['entity.bladewound.saracen'] = ('Воин халифата', 'Caliphate Warrior')[i]
    j['bladewound.recruit.about'] = ('ПКМ по земле. Дайте воину оружие, чтобы сменить', 'Right click the ground. Hand him a weapon to change it')[i]
    dump(path, j)
print('armies done')
