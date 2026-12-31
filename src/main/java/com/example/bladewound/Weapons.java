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
    public static final RegistryObject<Block> FORGE = BLOCKS.register("warrior_forge", ForgeBlock::new);

    public static final RegistryObject<Item> ROPE =
            ITEMS.register("rope", () -> new Item(new Item.Properties().tab(Weapons.GROUP).stacksTo(16)));

    static {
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
