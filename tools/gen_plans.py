# Blueprints: the Java table, items, textures, recipes and texts. Run by gen_extra.py.
# slot: 0 head, 1 grip, 2 counterweight (for shields: face, straps, rim)
SLOTS = [('Боевая часть', 'Head'), ('Рукоять', 'Grip'), ('Противовес', 'Counterweight')]
SHIELD_SLOTS = [('Лицо щита', 'Face'), ('Ремни', 'Straps'), ('Кромка', 'Rim')]
CLASSES = {'sword': ('мечи', 'swords'), 'dagger': ('кинжалы', 'daggers'), 'axe': ('топоры', 'axes'),
           'blunt': ('дробящее', 'blunt'), 'pole': ('древковое', 'pole arms'), 'shield': ('щиты', 'shields')}
FX = ['dmg', 'spd', 'reach', 'stam', 'block', 'bleed', 'fract', 'crack', 'pierce', 'knock', 'counter', 'heal',
      'duel', 'crowd', 'execute', 'back', 'hook', 'cost', 'parry', 'bash']
POLE = {'halberd', 'glaive', 'poleaxe', 'polehammer', 'spear', 'goedendag', 'quarterstaff', 'short_spear',
        'dane_axe', 'executioners_axe'}
def weapon_class(wid, kind):
    if wid in POLE: return 'pole'
    if wid in TINY: return 'dagger'
    if wid in SWORDS: return 'sword'
    return 'axe' if kind == 'CHOP' else 'blunt'

ALL_W = 'sword dagger axe blunt pole'
PLANS = []
def plan(pid, slot, classes, ru, en, item, **fx):
    for key in ('dmg', 'duel', 'crowd'):
        if key in fx: fx[key] = round(fx[key] / 8, 2)
    PLANS.append((pid, slot, classes.split(), ru, en, item, fx))
# swords
plan('razor_edge', 0, 'sword', 'Бритвенная заточка', 'Razor Edge', 'flint', bleed=.15, dmg=-.5)
plan('heavy_blade', 0, 'sword', 'Утяжелённый клинок', 'Heavy Blade', 'iron_block', dmg=1.5, spd=-.10)
plan('long_blade', 0, 'sword', 'Удлинённый клинок', 'Long Blade', 'iron_ingot', reach=.3, stam=.15)
plan('fullered_blade', 0, 'sword', 'Клинок с долами', 'Fullered Blade', 'stick', spd=.10, stam=-.08, dmg=-1)
# daggers
plan('needle_point', 0, 'dagger', 'Игольное остриё', 'Needle Point', 'iron_nugget', pierce=.35, dmg=-.5)
plan('serrated_blade', 0, 'dagger', 'Зазубренный клинок', 'Serrated Blade', 'shears', bleed=.2, spd=-.08)
plan('assassin_blade', 0, 'dagger', 'Клинок убийцы', "Assassin's Blade", 'ender_pearl', back=.6, dmg=-.5)
plan('stiletto', 0, 'dagger', 'Стилет', 'Stiletto', 'blaze_rod', reach=.3, pierce=.15, block=-.10)
# axes
plan('bearded_blade', 0, 'axe', 'Бородовидное лезвие', 'Bearded Blade', 'iron_axe', crack=.15, spd=-.08)
plan('broad_blade', 0, 'axe', 'Широкое лезвие', 'Broad Blade', 'anvil', dmg=1.5, stam=.2)
plan('beard_hook', 0, 'axe', 'Крюк на бороде', 'Beard Hook', 'tripwire_hook', hook=.25, dmg=-.5)
plan('thin_blade', 0, 'axe', 'Тонкое лезвие', 'Thin Blade', 'feather', spd=.12, bleed=.08, dmg=-1)
# blunt
plan('flanges', 0, 'blunt', 'Перья булавы', 'Flanges', 'iron_bars', pierce=.3, dmg=-.5)
plan('head_spikes', 0, 'blunt', 'Шипы на бойке', 'Head Spikes', 'cactus', bleed=.15, spd=-.06)
plan('cast_head', 0, 'blunt', 'Литой боёк', 'Cast Head', 'obsidian', dmg=1.5, knock=.2, spd=-.12)
plan('knobbed_head', 0, 'blunt', 'Шишковатый боёк', 'Knobbed Head', 'bone_block', fract=.12, dmg=-.5)
# pole arms
plan('wing_lugs', 0, 'pole', 'Крылья-упоры', 'Wing Lugs', 'iron_door', block=.10, dmg=-.5)
plan('leaf_point', 0, 'pole', 'Листовидный наконечник', 'Leaf Point', 'oak_sapling', bleed=.15, reach=-.2)
plan('bodkin_point', 0, 'pole', 'Гранёный наконечник', 'Bodkin Point', 'arrow', pierce=.3, spd=-.06)
plan('pole_hook', 0, 'pole', 'Боевой крюк', 'War Hook', 'fishing_rod', hook=.25, spd=-.06)
# grips
plan('leather_wrap', 1, ALL_W, 'Кожаная обмотка', 'Leather Wrap', 'leather', stam=-.15, dmg=-.5)
plan('light_grip', 1, ALL_W, 'Облегчённая рукоять', 'Light Grip', 'bamboo', spd=.12, block=-.10)
plan('wide_guard', 1, 'sword dagger', 'Широкая гарда', 'Wide Guard', 'gold_ingot', block=.12, spd=-.06)
plan('basket_hilt', 1, 'sword dagger', 'Корзинчатая гарда', 'Basket Hilt', 'chain', counter=.12, stam=.10)
plan('long_haft', 1, 'axe blunt pole', 'Длинное древко', 'Long Haft', 'oak_log', reach=.4, spd=-.10)
plan('banded_haft', 1, 'axe blunt pole', 'Окованное древко', 'Banded Haft', 'iron_trapdoor', block=.12, stam=.10)
plan('short_haft', 1, 'axe blunt pole', 'Укороченное древко', 'Short Haft', 'oak_slab', spd=.10, reach=-.3)
# counterweights
plan('balanced_pommel', 2, ALL_W, 'Балансир', 'Balanced Pommel', 'clock', spd=.08, dmg=-.5)
plan('heavy_pommel', 2, ALL_W, 'Тяжёлое навершие', 'Heavy Pommel', 'gold_block', dmg=1, stam=.15)
plan('duelist_ring', 2, 'sword dagger', 'Кольцо дуэлянта', "Duelist's Ring", 'emerald', duel=1.5, stam=.08)
plan('reaper_weight', 2, 'sword axe pole', 'Груз жнеца', "Reaper's Weight", 'wheat', crowd=2, spd=-.05)
plan('butt_spike', 2, 'axe blunt pole', 'Подток', 'Butt Spike', 'pointed_dripstone' if False else 'prismarine_shard', knock=.4, spd=-.05)
plan('headsman_mark', 2, 'sword axe blunt', 'Клеймо палача', "Headsman's Mark", 'redstone_block', execute=.3, dmg=-.5)
plan('blood_groove', 2, 'sword dagger axe', 'Кровосток', 'Blood Groove', 'ghast_tear', heal=.10, spd=-.06)
plan('war_tassel', 2, ALL_W, 'Боевой темляк', 'War Tassel', 'string', counter=.10, dmg=-.5)
# shields
plan('sharp_boss', 0, 'shield', 'Острый умбон', 'Sharp Boss', 'iron_sword', bash=2, cost=.10)
plan('layered_face', 0, 'shield', 'Двойная обшивка', 'Layered Face', 'oak_planks', block=.08, cost=.15)
plan('quick_straps', 1, 'shield', 'Быстрые ремни', 'Quick Straps', 'rabbit_hide', parry=3, cost=.12)
plan('padded_straps', 1, 'shield', 'Мягкие ремни', 'Padded Straps', 'white_wool', cost=-.2, parry=-1)
plan('iron_rim', 2, 'shield', 'Железная кромка', 'Iron Rim', 'iron_chestplate', cost=-.12, block=.05, parry=-1)
plan('catching_rim', 2, 'shield', 'Ловящая кромка', 'Catching Rim', 'lead', counter=.15, block=-.05)

# more of them
plan('half_sword', 1, 'sword', 'Хват за клинок', 'Half-Sword Grip', 'quartz', pierce=.25, reach=-.3)
plan('flamberge', 0, 'sword', 'Волнистый клинок', 'Flamberge', 'redstone', bleed=.1, hook=.1, stam=.12)
plan('parry_hilt', 1, 'dagger', 'Гарда-ловушка', 'Sword Breaker', 'brick', block=.15, counter=.1, dmg=-1)
plan('shadow_pommel', 2, 'dagger', 'Глухое навершие', 'Shadow Pommel', 'gunpowder', back=.3, stam=.08)
plan('wedge_blade', 0, 'axe', 'Колун', 'Splitting Wedge', 'granite', pierce=.2, crack=.08, spd=-.08)
plan('rough_haft', 1, 'axe', 'Зазубренное топорище', 'Notched Haft', 'birch_log', hook=.15, block=-.08)
plan('stun_face', 0, 'blunt', 'Оглушающий боёк', 'Stunning Face', 'slime_ball', fract=.08, hook=.15, dmg=-1)
plan('lead_core', 2, 'blunt', 'Свинцовая сердцевина', 'Lead Core', 'andesite', knock=.3, dmg=.5, stam=.18)
plan('crescent', 0, 'pole', 'Полумесяц', 'Crescent Head', 'sugar', crowd=2, spd=-.08)
plan('grip_rings', 1, 'pole', 'Кольца хвата', 'Grip Rings', 'spruce_log', stam=-.12, reach=-.2)
plan('pennant', 2, 'pole', 'Вымпел', 'Pennant', 'glowstone_dust', duel=1.5, stam=.08)
plan('hunter_charm', 2, ALL_W, 'Оберег охотника', "Hunter's Charm", 'bone', execute=.2, stam=.08)
plan('studded_face', 0, 'shield', 'Заклёпки', 'Studded Face', 'iron_boots', bash=1, counter=.08, cost=.08)
plan('curved_face', 0, 'shield', 'Выпуклое лицо', 'Curved Face', 'iron_helmet', parry=2, block=-.05)
plan('bash_grip', 1, 'shield', 'Ударный хват', 'Bashing Grip', 'nether_brick', bash=2, block=-.08)
plan('waxed_rim', 2, 'shield', 'Вощёная кромка', 'Waxed Rim', 'honeycomb', block=.06, cost=-.08, counter=-.1)

# effect -> (ru, en, how to print, is positive good)
FX_TEXT = {
 'dmg': ('урона', 'damage', 'p', 1), 'spd': ('скорости удара', 'attack speed', 'p', 1), 'reach': ('к дальности', 'reach', 'n', 1),
 'stam': ('к расходу стамины', 'stamina cost', 'p', 0), 'block': ('к силе блока', 'block strength', 'p', 1),
 'bleed': ('шанс кровотечения', 'bleed chance', 'p', 1), 'fract': ('шанс перелома', 'fracture chance', 'p', 1),
 'crack': ('шанс расколоть броню', 'armour crack chance', 'p', 1), 'pierce': ('пробития брони', 'armour pierce', 'p', 1),
 'knock': ('отбрасывание', 'knockback', 'n', 1), 'counter': ('шанс контратаки', 'counter chance', 'p', 1),
 'heal': ('урона в лечение', 'of damage healed', 'p', 1), 'duel': ('урона по одинокому врагу', 'damage to a lone enemy', 'p', 1),
 'crowd': ('урона, когда врагов 3+', 'damage with 3+ enemies', 'p', 1), 'execute': ('урона по раненым (<30%)', 'damage below 30% health', 'p', 1),
 'back': ('урона в спину', 'backstab damage', 'p', 1), 'hook': ('шанс сорвать блок', 'chance to break a guard', 'p', 1),
 'cost': ('к расходу стамины на блок', 'blocking stamina cost', 'p', 0), 'parry': ('к окну парирования (тики)', 'parry window (ticks)', 'n', 1),
 'bash': ('урона ударом щита', 'bash damage', 'n', 1),
}

rows = []
for index, (pid, slot, classes, ru, en, item, fx) in enumerate(PLANS):
    values = ', '.join(f'{fx.get(k, 0)}F' for k in FX)
    mask = ' | '.join(f'Blueprint.{c.upper()}' for c in classes)
    rows.append(f'        add("{pid}", {slot}, {mask}, {values});')
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for x in range(2, 14):
        for y in range(1, 15):
            c = (52, 92, 168) if not (x % 3 == 0 or y % 3 == 0) else (84, 128, 204)
            if x in (2, 13) or y in (1, 14): c = (222, 214, 190)
            img.putpixel((x, y), c + (255,))
    mark = {0: [(8, y) for y in range(3, 11)] + [(7, y) for y in range(4, 10)] + [(x, 10) for x in range(5, 11)] + [(7, 11), (8, 11), (7, 12), (8, 12)],
            1: [(x, y) for x in (6, 7, 8, 9) for y in range(4, 12) if (x + y) % 3],
            2: [(x, y) for x in range(4, 12) for y in range(4, 12) if 6 < (x - 7.5) ** 2 + (y - 7.5) ** 2 < 15]}[slot]
    hue = [(255, 255, 255), (255, 214, 120), (255, 150, 130), (170, 240, 170), (210, 180, 255), (150, 240, 250)]
    colour = hue[list(CLASSES).index(classes[0]) if len(classes) == 1 else 0]
    for point in mark: img.putpixel(point, colour + (255,))
    img.save(f'{A}/textures/item/plan_{pid}.png')
    dump(f'{A}/models/item/plan_{pid}.json', {"parent": "minecraft:item/generated",
                                              "textures": {"layer0": f"bladewound:item/plan_{pid}"}})
    dump(f'{R}/data/bladewound/recipes/plan_{pid}.json', {"type": "minecraft:crafting_shapeless",
         "ingredients": [{"item": "minecraft:paper"}, {"item": "minecraft:lapis_lazuli"}, {"item": "minecraft:" + item}],
         "result": {"item": "bladewound:plan_" + pid}})

weapons = ''.join(f'        CLASS.put("{w[0]}", Blueprint.{weapon_class(w[0], w[3]).upper()});\n' for w in W)
params = ', '.join('float ' + k for k in FX)
open('src/main/java/com/example/bladewound/Blueprint.java', 'w').write('''package com.example.bladewound;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Generated by tools/gen_plans.py. Edit the blueprints there. */
public final class Blueprint {
    public static final int SWORD = 1, DAGGER = 2, AXE = 4, BLUNT = 8, POLE = 16, SHIELD = 32;
    public static final String[] FX = {''' + ', '.join(f'"{k}"' for k in FX) + '''};

    public static final List<Blueprint> ALL = new ArrayList<>();
    /** Which class every weapon belongs to. */
    static final Map<String, Integer> CLASS = new HashMap<>();

    public final String id;
    public final int slot;
    public final int fits;
    private final float[] values;

    private Blueprint(String id, int slot, int fits, float[] values) {
        this.id = id;
        this.slot = slot;
        this.fits = fits;
        this.values = values;
    }

    public float value(int effect) {
        return values[effect];
    }

    static {
''' + '\n'.join(rows) + '\n' + weapons + '''    }

    private static void add(String id, int slot, int fits, float... values) {
        ALL.add(new Blueprint(id, slot, fits, values));
    }
}
''')

FORMATS = {k: (v[2], v[3]) for k, v in FX_TEXT.items()}
for lang, i in (('ru_ru', 0), ('en_us', 1)):
    path = f'{A}/lang/{lang}.json'
    j = json.load(open(path))
    for pid, slot, classes, ru, en, item, fx in PLANS:
        j['item.bladewound.plan_' + pid] = ('Чертёж: ', 'Blueprint: ')[i] + (ru, en)[i]
        j['bladewound.plan.' + pid] = (ru, en)[i]
    for k, v in FX_TEXT.items(): j['bladewound.fx.' + k] = '%s ' + v[i]
    for n in range(3):
        j[f'bladewound.slot.{n}'] = SLOTS[n][i]; j[f'bladewound.shield_slot.{n}'] = SHIELD_SLOTS[n][i]
    for k, v in CLASSES.items(): j['bladewound.class.' + k] = v[i]
    j['bladewound.plan.fits'] = ('Подходит: %s', 'Fits: %s')[i]
    dump(path, j)
print(len(PLANS), 'blueprints')
