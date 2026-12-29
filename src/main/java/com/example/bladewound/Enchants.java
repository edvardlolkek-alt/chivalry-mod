package com.example.bladewound;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentType;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/** Warrior enchantments. They come only from the warrior's forge. */
public final class Enchants {
    private static final DeferredRegister<Enchantment> REGISTER =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, BladeWound.MOD_ID);
    public static final List<RegistryObject<Enchantment>> ALL = new ArrayList<>();
    public static final int PER_ITEM = 2;
    public static final int MAX_LEVEL = 3;

    public static final RegistryObject<Enchantment> BLOODLUST = add("bloodlust", null, false);
    public static final RegistryObject<Enchantment> DEEP_WOUNDS = add("deep_wounds", Kind.CUT, false);
    public static final RegistryObject<Enchantment> BONEBREAKER = add("bonebreaker", Kind.BLUNT, false);
    public static final RegistryObject<Enchantment> SUNDER = add("sunder", Kind.CHOP, false);
    public static final RegistryObject<Enchantment> ENDURANCE = add("endurance", null, false);
    public static final RegistryObject<Enchantment> GUARD = add("guard", null, true);
    public static final RegistryObject<Enchantment> DUELIST = add("duelist", null, false);
    public static final RegistryObject<Enchantment> REAPER = add("reaper", null, false);
    public static final RegistryObject<Enchantment> EXECUTIONER = add("executioner", null, false);
    public static final RegistryObject<Enchantment> RIPOSTE = add("riposte", null, false);

    private Enchants() {
    }

    public static final class Warrior extends Enchantment {
        private final Kind kind;
        private final boolean shields;

        private Warrior(Kind kind, boolean shields) {
            super(Rarity.VERY_RARE, EnchantmentType.BREAKABLE,
                    new EquipmentSlotType[]{EquipmentSlotType.MAINHAND, EquipmentSlotType.OFFHAND});
            this.kind = kind;
            this.shields = shields;
        }

        @Override
        public int getMaxLevel() {
            return MAX_LEVEL;
        }

        @Override
        public boolean canEnchant(ItemStack stack) {
            if (stack.getItem() instanceof BwShieldItem) {
                return shields;
            }
            return stack.getItem() instanceof WeaponItem
                    && (kind == null || ((WeaponItem) stack.getItem()).stats.kind == kind);
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            return false;
        }

        @Override
        public boolean isAllowedOnBooks() {
            return false;
        }

        @Override
        public boolean isTradeable() {
            return false;
        }

        @Override
        public boolean isDiscoverable() {
            return false;
        }
    }

    private static RegistryObject<Enchantment> add(String id, Kind kind, boolean shields) {
        RegistryObject<Enchantment> entry = REGISTER.register(id, () -> new Warrior(kind, shields));
        ALL.add(entry);
        return entry;
    }

    static void register(IEventBus modBus) {
        REGISTER.register(modBus);
    }

    public static int level(RegistryObject<Enchantment> enchantment, ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(enchantment.get(), stack);
    }

    /** Duelist and reaper pull in opposite directions, so an item takes only one of them. */
    public static boolean clashes(Enchantment wanted, ItemStack stack) {
        return wanted == DUELIST.get() && level(REAPER, stack) > 0
                || wanted == REAPER.get() && level(DUELIST, stack) > 0;
    }

    static void describe(ItemStack stack, List<ITextComponent> lines) {
        for (RegistryObject<Enchantment> entry : ALL) {
            if (level(entry, stack) > 0) {
                lines.add(new TranslationTextComponent("bladewound.ench." + entry.getId().getPath())
                        .withStyle(TextFormatting.DARK_AQUA));
            }
        }
    }
}
