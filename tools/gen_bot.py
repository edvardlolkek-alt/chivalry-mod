# The sparring bot: skin, item, recipe and texts. Run by gen_weapons.py after gen_ranged.py.
skin('sparring', (196, 158, 110), (168, 136, 80), (150, 120, 80), (96, 80, 60))
picture(f'{A}/textures/item/sparring_bot.png',
        ['....hhhh....', '....hhhh....', '....hhhh....', 'wwwwwrrwwwww', '...hhrrhh...', '...hhrrhh...',
         '...hhhhhh...', '.....ww.....', '.....ww.....', '....wwww....'],
        {'h': (214, 184, 100), 'w': (120, 82, 44), 'r': (178, 40, 36)})
dump(f'{A}/models/item/sparring_bot.json', {"parent": "minecraft:item/generated",
     "textures": {"layer0": "bladewound:item/sparring_bot"}})
recipe('sparring_bot', [' H ', 'SIS', ' S '], H='minecraft:hay_block', I='minecraft:iron_ingot', S='minecraft:stick')

TEXT = {'item.bladewound.sparring_bot': ('Тренировочный бот', 'Sparring Bot'),
        'entity.bladewound.sparring': ('Тренировочный бот', 'Sparring Bot'),
        'bladewound.headshot': ('В голову!', 'Headshot!'),
        'bladewound.spar.name': ('Спарринг: %s', 'Sparring: %s'),
        'bladewound.spar.level.0': ('Новобранец', 'Recruit'), 'bladewound.spar.level.1': ('Боец', 'Fighter'),
        'bladewound.spar.level.2': ('Ветеран', 'Veteran'), 'bladewound.spar.level.3': ('Мастер', 'Master'),
        'bladewound.spar.broken': ('Защита бота пробита!', 'Guard broken!'),
        'bladewound.spar.won': ('Раунд за вами! Счёт %s:%s', 'You win the round! Score %s:%s'),
        'bladewound.spar.lost': ('Раунд за ботом. Счёт %s:%s', 'The bot wins the round. Score %s:%s'),
        'bladewound.spar.stats': ('Попаданий: %s, пропущено: %s, бот заблокировал: %s', 'Hits: %s, taken: %s, blocked by the bot: %s'),
        'bladewound.spar.about.0': ('ПКМ по земле: поставить. Оружие бота = из вашей левой руки', 'Right click the ground. It takes your off-hand weapon'),
        'bladewound.spar.about.1': ('ПКМ оружием по боту: сменить оружие', 'Right click it with a weapon: change its weapon'),
        'bladewound.spar.about.2': ('ПКМ пустой рукой: сложность. С Shift: убрать', 'Empty hand: difficulty. Sneaking: remove')}
for lang, i in (('ru_ru', 0), ('en_us', 1)):
    path = f'{A}/lang/{lang}.json'
    j = json.load(open(path))
    for key, pair in TEXT.items():
        j[key] = pair[i]
    dump(path, j)
print('bot done')
