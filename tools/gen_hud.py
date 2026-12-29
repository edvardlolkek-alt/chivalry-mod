"""The HUD sprite sheet: health doll, bar frames and icons. Run by gen_weapons.py."""
import math
from PIL import Image

hud = Image.new('RGBA', (128, 128), (0, 0, 0, 0))
def put(x, y, c, a=255): hud.putpixel((x, y), tuple(c) + (a,))

# ---- doll parts: grey so the game can tint them; (u, v, width, height, corner)
PARTS = [(0, 0, 12, 12, 3), (14, 0, 16, 22, 2), (32, 0, 7, 22, 2), (41, 0, 7, 22, 2), (50, 0, 7, 24, 2), (59, 0, 7, 24, 2)]
for u, v, w, h, r in PARTS:
    for x in range(w):
        for y in range(h):
            cx = min(x, w - 1 - x); cy = min(y, h - 1 - y)
            if cx + cy < r - 1: continue
            edge = cx == 0 or cy == 0 or cx + cy == r - 1
            light = 235 - int(70 * x / max(1, w - 1)) - int(35 * y / max(1, h - 1))
            if x == 1 or y == 1: light = min(255, light + 30)
            put(u + x, v + y, (70,) * 3 if edge else (light,) * 3)

# ---- bar frame 112 x 13 at (0, 32): iron with gold caps, hollow 100 x 7 at (+6, +3)
for x in range(112):
    for y in range(13):
        cap = x < 5 or x >= 107
        if not cap and (y < 1 or y > 11): continue
        if cap and (x in (0, 111)) and (y in (0, 12)): continue
        if 6 <= x < 106 and 3 <= y < 10: put(x, 32 + y, (14, 14, 20), 215); continue
        base = (196, 156, 74) if cap else (108, 112, 126)
        k = 1.35 if y <= 1 else 0.55 if y >= 11 else 1.0
        if x in (0, 4, 107, 111) or (cap and y in (0, 12)): k = .42
        if not cap and y in (2, 10): k = .35
        put(x, 32 + y, tuple(min(255, int(c * k)) for c in base))
# bar fill 100 x 7 at (0, 48), grey for tinting
for x in range(100):
    for y, light in enumerate((255, 238, 215, 198, 178, 150, 128)):
        put(x, 48 + y, (light if x % 10 != 9 else int(light * .62),) * 3)

# ---- 11 x 11 icons along y = 64
def icon(i, rows, colours):
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.': put(i * 12 + x, 64 + y, colours[ch])
O = (24, 20, 28)
icon(0, ['......ooo..', '.....oaao..', '....oaao...', '...oaao....', '..oaaaaoo..', '..ooooaao..', '.....oao...',
         '....oao....', '....oo.....', '....o......', '...........'], {'o': O, 'a': (120, 214, 255)})   # stamina
icon(1, ['........ooo', '.......owwo', '......owso.', '.....owso..', '.o..owso...', '.oooswo....', '..ogoo.....',
         '..ogggo....', '.olo.ooo...', 'olo........', 'oo.........'],
     {'o': O, 'w': (238, 242, 250), 's': (150, 160, 180), 'g': (224, 182, 80), 'l': (120, 76, 48)})        # cooldown
icon(2, ['.....o.....', '....oao....', '....oao....', '...oaaao...', '..oaaaaao..', '..oawaaao..', '.oawaaaaao.',
         '.oaaaaaaao.', '..oaaaaao..', '...ooooo...', '...........'], {'o': O, 'a': (214, 42, 40), 'w': (255, 160, 150)})  # bleed
icon(3, ['.oo........', 'owwo.......', 'owwwo......', '.oowwo.....', '...owo.....', '....o..o...', '.....owo...',
         '.....owwoo.', '......owwwo', '.......owwo', '........oo.'], {'o': O, 'w': (236, 232, 214)})        # fracture
icon(4, ['ooooooooooo', 'oaaaoaaaaao', 'oaaaoaaaaao', 'oaaoaaaaaao', 'oaaaooaaaao', 'oaaaaaoaaao', '.oaaaoaaao.',
         '.oaaoaaaao.', '..oaoaaao..', '...ooaao...', '.....oo....'], {'o': O, 'a': (232, 150, 60)})       # cracked armour
icon(5, ['...ooooo...', '..owwwwwo..', '.owwwrwwwo.', 'owwwwrwwwwo', 'owwrrrrrwwo', 'owwwwrwwwwo', 'owwwwrwwwwo',
         '.owwwwwwwo.', '..owwwwwooo', '...ooooowwo', '........ooo'], {'o': O, 'w': (238, 232, 216), 'r': (206, 46, 42)})  # bandage
icon(6, ['....ooo....', '....oco....', '...oooo....', '...owwo....', '..owwwwo...', '.owggggwo..', '.ogglgggo..',
         '.oglllggo..', '.ogglgggo..', '..oggggo...', '...oooo....'],
     {'o': O, 'c': (150, 100, 56), 'w': (210, 232, 240), 'g': (96, 170, 70), 'l': (184, 232, 130)})       # tincture
hud.save(f'{A}/textures/gui/hud.png')
