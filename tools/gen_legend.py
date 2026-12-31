# Hand drawn pictures and texts of the legendary weapons. Run by gen_weapons.py.
# u runs along the weapon from the pommel (0) to the tip (36), v across it (negative: upper left).
INK = (20, 14, 22)
BLACKIRON, BRONZE, BGOLD, RUBY, EMBER = (70, 68, 82), (170, 112, 56), (238, 190, 72), (214, 32, 58), (255, 138, 32)
STONE, STONE2, AZURE, ICE = (150, 148, 140), (112, 110, 106), (64, 224, 214), (156, 228, 255)
BLUESTEEL, SAPPH, DAMASK, CRIMSON = (112, 134, 176), (44, 92, 220), (92, 94, 112), (190, 28, 40)
BLADE, EMERALD, HAFT, HAFT2, GRIPL, RIBBON = (206, 214, 228), (28, 172, 100), (92, 58, 38), (66, 40, 30), (58, 34, 30), (170, 30, 34)
GLOW = {EMBER, AZURE, ICE, CRIMSON, RUBY, SAPPH, EMERALD}

def haft(u, v, top, grip_from, grip_to, ring):
    if 0.3 <= u < 2.2 and abs(v) <= 2.2: return ring
    if 0.3 <= u <= top and abs(v) <= 1.35:
        if grip_from <= u <= grip_to: return GRIPL if int(u * 1.5 + v) % 3 else HAFT2
        if int(u) in (int(grip_to) + 1, int(grip_from) - 1, 20): return ring
        return HAFT if v < .3 else HAFT2
    return None

def naugladur(u, v):
    a = abs(v)
    if 20 <= u <= 31.5 and a <= 9 - (.0 if 22 <= u <= 29.5 else 1.5):
        if abs(u - 25.7) + a <= 2.6: return RUBY
        if abs(u - 25.7) + a <= 3.8: return BGOLD
        if a >= 7.2: return BGOLD if a < 8.2 else BLACKIRON
        if u >= 30 or u <= 21.2: return BGOLD
        if 4.2 <= a <= 5.8 and int(u * 1.3 + (v > 0)) % 3 == 0 and 22.5 <= u <= 29: return EMBER   # runes
        return BLACKIRON
    if 31.5 < u <= 36 and a <= (36 - u) * .5: return BGOLD
    return haft(u, v, 20, 5, 12, BGOLD)

def turin(u, v):
    if 20.5 <= u <= 31 and -9 <= v <= 6.5:
        if v < -7.5 and (u > 29 or u < 22.5): return None
        if 23 <= u <= 24 or 28 <= u <= 29: return BLACKIRON if v > -6 else STONE2           # iron straps
        crack = abs((u - 26) - 1.6 * math.sin(v * 1.1)) < .55 and -7 < v < 5
        if crack: return AZURE
        return STONE if (int(u / 3.3) + int((v + 20) / 3.7)) % 2 else STONE2
    if 6.5 < v <= 11 and abs(u - 25.7) <= (11 - v) * .75: return BLACKIRON                  # chisel back
    if 31 < u <= 33 and abs(v) <= 2: return BLACKIRON
    return haft(u, v, 20.5, 5, 12, BLACKIRON)

def magni(u, v):
    a = abs(v)
    if abs(u - 25) + a <= 2.3: return SAPPH
    if abs(u - 25) + a <= 3.6: return BGOLD
    if 1.2 < a <= 11:
        half = 2.2 + (a - 1.2) * .72                        # crescent blades flaring outwards
        bend = 25 + (a / 11) ** 2 * 1.2
        if abs(u - bend) <= half:
            if a > 9.2 or abs(u - bend) > half - 1 and a > 6: return ICE
            if a < 3.4: return BGOLD
            if 5 <= a <= 6.6 and abs(u - bend) < 2.6: return BGOLD if int(u) % 2 else BLUESTEEL
            return BLUESTEEL
    if 29 < u <= 36 and a <= min(1.8, (36 - u) * .45): return ICE
    if 20 <= u <= 29 and a <= 1.8: return BGOLD if int(u) % 4 == 0 else BLACKIRON
    return haft(u, v, 20, 5, 12, BGOLD)

def gladius(u, v):
    a = abs(v)
    if 6.5 <= u < 9.5 and (u - 8) ** 2 + v * v <= 5.5: return BRONZE                        # ball pommel
    if 9.5 <= u < 16 and a <= 1.35: return HAFT if int(u * 1.4) % 2 else HAFT2
    if 4 <= u < 7 and -2 + (u - 4) * .4 <= v <= -.6 + (u - 4) * .4: return RIBBON
    if 16 <= u < 19 and a <= 4.3 - abs(u - 17.4) * .9: return BGOLD if a < 1.2 else BRONZE
    if 19 <= u <= 36:
        t = (u - 19) / 17
        half = 2.4 + .9 * math.sin(t * 3.6 - 1.2) if t < .78 else 3.0 * (1 - t) / .22
        if a <= half:
            if a < .55: return (250, 252, 255)
            if 20 <= u <= 24 and 1 < a < 2 and int(u) % 2: return BGOLD                     # engraving
            return BLADE
    return None

def tarim(u, v):
    if u < 3.2 and (u - 1.8) ** 2 + v * v <= 4.4: return EMERALD if (u - 1.8) ** 2 + v * v <= 1.3 else BGOLD
    if 3 <= u < 8.2 and abs(v) <= 1.3: return GRIPL if int(u * 1.5 + v) % 3 else CRIMSON
    a = abs(v)
    if 7 <= u <= 12.5 and a <= 7:                                                            # crescent guard
        centre = 8.6 + (a / 7) ** 2 * 3
        if abs(u - centre) <= 1.2 - a * .07: return BGOLD
        if a < 1.8 and u < 10.5: return RUBY if a < .8 else BGOLD
    if 9.5 <= u <= 36:
        t = (u - 9.5) / 26.5
        curve = 4.2 * t * t - 1.2 * t
        d = v + curve                                                                       # sweeps to the upper left
        low, high = -2.1 - 1.4 * max(0, 1 - abs(t - .72) / .2), 2.1
        if t > .8: low, high = low * (1 - t) / .2, high * (1 - t) / .2
        if low <= d <= high:
            if abs(d - .2 - .35 * math.sin(u * .9)) < .42 and .06 < t < .78: return CRIMSON
            if d < low + 1.0: return (232, 236, 246)                                        # honed edge
            if d > high - .8 and int(u) % 3 == 0 and t < .6: return BGOLD                   # script on the spine
            return DAMASK if math.sin(u * 1.4 + d * 2.3) > 0 else (116, 118, 138)
    return None

def paint_legend(colour):
    cells = {}
    for x in range(64):
        for y in range(64):
            dx, dy = (x + .5) / 2 - 4, 28 - (y + .5) / 2
            c = colour((dx + dy) / math.sqrt(2) * 1.08, (dx - dy) / math.sqrt(2) * 1.08)
            if c: cells[(x, y)] = c
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    for (x, y), c in cells.items():
        out = c
        if c in GLOW:
            if cells.get((x - 1, y - 1)) != c: out = mix(c, (255, 255, 255), .55)
        else:
            if cells.get((x - 1, y - 1)) != c or cells.get((x - 2, y - 2)) != c: out = mix(c, (255, 255, 255), .32)
            elif cells.get((x + 1, y + 1)) != c or cells.get((x + 2, y + 2)) != c: out = mix(c, INK, .4)
            out = mix(out, INK, max(0, noise(x, y) - .7) * .5)
        img.putpixel((x, y), out + (255,))
    for x in range(64):
        for y in range(64):
            if (x, y) in cells: continue
            near = [cells.get(p) for p in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1))]
            near = [c for c in near if c]
            if not near: continue
            glow = [c for c in near if c in GLOW]
            img.putpixel((x, y), (mix(glow[0], INK, .25) + (210,)) if glow else INK + (255,))
    return img

LEGENDS = {
 'naugladur_hammer': (naugladur, 'Молот владыки гномов. Его удар сотрясает строй', "A dwarf lord's hammer. Its blow shakes a line"),
 'turin_hammer': (turin, 'Камень и сталь уступают ему одинаково', 'Stone and steel give way to it alike'),
 'magni_axe': (magni, 'Секира горного короля, холодная как вершины', "The mountain king's axe, cold as the peaks"),
 'maximus_gladius': (gladius, 'Клинок того, кто не склонился перед толпой', 'The blade of one who never bowed to the crowd'),
 'tarim_sword': (tarim, 'Клинок хана степей и песков. Пьёт кровь', 'The khan of steppe and sand carried it. It drinks blood'),
}
for wid, (colour, ru, en) in LEGENDS.items():
    paint_legend(colour).save(f'{A}/textures/item/{wid}.png')
for lang, i in (('ru_ru', 0), ('en_us', 1)):
    path = f'{A}/lang/{lang}.json'
    j = json.load(open(path))
    for wid, (_, ru, en) in LEGENDS.items():
        j['bladewound.lore.' + wid] = (ru, en)[i]
    j['bladewound.legendary'] = ('Легендарное оружие Владык прошлого', 'Legendary weapon of the Lords of old')[i]
    dump(path, j)
print(len(LEGENDS), 'legends')
