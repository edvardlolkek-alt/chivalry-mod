package com.example.bladewound;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public final class Weapons {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BladeWound.MOD_ID);
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BladeWound.MOD_ID);
    /** Weapons and shields: everything with a blocking pose. */
    public static final List<RegistryObject<Item>> ALL = new ArrayList<>();

    public static final ItemGroup GROUP = new ItemGroup(BladeWound.MOD_ID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ALL.get(0).get());
        }
    };

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, BladeWound.MOD_ID);
    public static final RegistryObject<EntityType<ThrownWeaponEntity>> THROWN = ENTITIES.register("thrown_weapon",
            () -> EntityType.Builder.<ThrownWeaponEntity>of(ThrownWeaponEntity::new, EntityClassification.MISC)
                    .sized(0.4F, 0.4F).clientTrackingRange(4).updateInterval(10).build("thrown_weapon"));
    public static final RegistryObject<EntityType<JavelinEntity>> JAVELIN_FLYING = ENTITIES.register("javelin",
            () -> EntityType.Builder.<JavelinEntity>of(JavelinEntity::new, EntityClassification.MISC)
                    .sized(0.4F, 0.4F).clientTrackingRange(4).updateInterval(20).build("javelin"));
    public static final RegistryObject<Item> JAVELIN = ITEMS.register("javelin",
            () -> new ThrowingItem(new Item.Properties().tab(Weapons.GROUP).stacksTo(5),
                    Kind.CUT, 9, 2.0F, 0.5F, 24, 14, 6, 1.3D, "archer"));
    public static final RegistryObject<Block> FORGE = BLOCKS.register("warrior_forge", ForgeBlock::new);

    public static final RegistryObject<Item> ROPE =
            ITEMS.register("rope", () -> new Item(new Item.Properties().tab(Weapons.GROUP).stacksTo(16)));

    public static final RegistryObject<EntityType<BwArrowEntity>> ARROW = ENTITIES.register("arrow",
            () -> EntityType.Builder.<BwArrowEntity>of(BwArrowEntity::new, EntityClassification.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("arrow"));
    public static final RegistryObject<Item> WAR_ARROW = ITEMS.register("war_arrow",
            () -> new BwArrowItem(new Item.Properties().tab(Weapons.GROUP), false));
    public static final RegistryObject<Item> BOLT = ITEMS.register("bolt",
            () -> new BwArrowItem(new Item.Properties().tab(Weapons.GROUP), true));
    public static final RegistryObject<Item> WAR_BOW = ITEMS.register("war_bow",
            () -> new BwBowItem(new Item.Properties().tab(Weapons.GROUP).durability(384), 1.0F, 2.4D));
    public static final RegistryObject<Item> HEAVY_BOW = ITEMS.register("heavy_bow",
            () -> new BwBowItem(new Item.Properties().tab(Weapons.GROUP).durability(480), 1.6F, 3.5D));
    public static final RegistryObject<Item> CROSSBOW = ITEMS.register("war_crossbow",
            () -> new BwCrossbowItem(new Item.Properties().tab(Weapons.GROUP).durability(326), 1.1F, 2.5D));
    public static final RegistryObject<Item> HEAVY_CROSSBOW = ITEMS.register("heavy_crossbow",
            () -> new BwCrossbowItem(new Item.Properties().tab(Weapons.GROUP).durability(420), 2.2F, 3.8D));

    static {
        // Properties, kind, thrown damage, speed, spread, pause, stamina, melee damage and speed, classes.
        ITEMS.register("throwing_axe", () -> new ThrowingItem(new Item.Properties().tab(GROUP).stacksTo(3),
                Kind.CHOP, 10, 1.4F, 1.0F, 28, 16, 6, 1.2D, "archer", "knight"));
        ITEMS.register("throwing_knife", () -> new ThrowingItem(new Item.Properties().tab(GROUP).stacksTo(8),
                Kind.CUT, 4, 2.0F, 1.2F, 8, 6, 3, 2.2D, "vanguard", "knight"));
        ITEMS.register("mallet", () -> new ThrowingItem(new Item.Properties().tab(GROUP).stacksTo(4),
                Kind.BLUNT, 7, 1.3F, 1.0F, 22, 12, 5, 1.2D, "vanguard"));
        ITEMS.register("war_horn", () -> new HornItem(new Item.Properties().tab(GROUP)));
        ITEMS.register("warrior_forge", () -> new BlockItem(FORGE.get(), new Item.Properties().tab(GROUP)));
        WeaponTable.ALL.forEach((id, stats) -> ALL.add(ITEMS.register(id,
                () -> new WeaponItem(stats, Legends.is(id)
                        ? new Item.Properties().tab(GROUP).stacksTo(1).rarity(Rarity.EPIC).fireResistant()
                        : new Item.Properties().tab(GROUP)))));
        ITEMS.register("bandage", () -> new MedicineItem(false, new Item.Properties().tab(GROUP).stacksTo(16)));
        ITEMS.register("plantain_tincture",
                () -> new MedicineItem(true, new Item.Properties().tab(GROUP).stacksTo(16)));
        ITEMS.register("plantain", () -> new Item(new Item.Properties().tab(GROUP)));
        for (ShieldKind kind : ShieldKind.values()) {
            ALL.add(ITEMS.register(kind.id, () -> new BwShieldItem(kind, new Item.Properties().tab(GROUP))));
        }
        for (Blueprint plan : Blueprint.ALL) {
            ITEMS.register("plan_" + plan.id, () -> new BlueprintItem(plan, new Item.Properties().tab(GROUP)));
        }
    }

    private Weapons() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
    }
}
