package com.example.bladewound;

import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** The two armies: their warriors, armour and recruit items. */
public final class Army {
    static final EquipmentSlotType[] ARMOR_SLOTS = {EquipmentSlotType.HEAD, EquipmentSlotType.CHEST,
            EquipmentSlotType.LEGS, EquipmentSlotType.FEET};
    private static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};
    private static final String[] SIDES = {"crusader", "caliphate"};

    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BladeWound.MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, BladeWound.MOD_ID);

    public static final RegistryObject<EntityType<WarriorEntity>> CRUSADER = warrior("crusader");
    public static final RegistryObject<EntityType<WarriorEntity>> SARACEN = warrior("saracen");
    public static final RegistryObject<EntityType<SparringEntity>> SPARRING = ENTITIES.register("sparring",
            () -> EntityType.Builder.<SparringEntity>of(SparringEntity::new, EntityClassification.MISC)
                    .sized(0.6F, 1.95F).clientTrackingRange(10).build("sparring"));

    static {
        for (String side : SIDES) {
            boolean crusader = side.equals("crusader");
            WarArmor material = crusader ? WarArmor.CRUSADER : WarArmor.CALIPHATE;
            for (int i = 0; i < PIECES.length; i++) {
                EquipmentSlotType slot = ARMOR_SLOTS[i];
                ITEMS.register(side + "_" + PIECES[i],
                        () -> crusader
                                ? new CrusaderArmorItem(slot, new Item.Properties().tab(Weapons.GROUP))
                                : new ArmorItem(material, slot, new Item.Properties().tab(Weapons.GROUP)));
            }
            String[] classes = {"sword", "dagger", "axe", "blunt", "pole"};
            for (int i = 0; i < classes.length; i++) {
                int bit = 1 << i;
                ITEMS.register("recruit_" + side + "_" + classes[i],
                        () -> new RecruitItem(crusader, bit, new Item.Properties().tab(Weapons.GROUP)));
            }
        }
    }

    static {
        for (WarArmor material : new WarArmor[]{WarArmor.PLATE, WarArmor.BRIGANDINE, WarArmor.GAMBESON}) {
            for (int i = 0; i < PIECES.length; i++) {
                EquipmentSlotType slot = ARMOR_SLOTS[i];
                ITEMS.register(material.name().toLowerCase(java.util.Locale.ROOT) + "_" + PIECES[i],
                        () -> new ArmorItem(material, slot, new Item.Properties().tab(Weapons.GROUP)));
            }
        }
    }

    static {
        ITEMS.register("sparring_bot",
                () -> new SparringItem(new Item.Properties().tab(Weapons.GROUP).stacksTo(16)));
    }

    private Army() {
    }

    private static RegistryObject<EntityType<WarriorEntity>> warrior(String name) {
        return ENTITIES.register(name, () -> EntityType.Builder
                .<WarriorEntity>of(WarriorEntity::new, EntityClassification.MISC)
                .sized(0.6F, 1.95F).clientTrackingRange(10).build(name));
    }

    static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent event) -> {
            event.put(CRUSADER.get(), WarriorEntity.attributes());
            event.put(SARACEN.get(), WarriorEntity.attributes());
            event.put(SPARRING.get(), SparringEntity.attributes());
        });
    }

    static Item item(String id) {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(BladeWound.MOD_ID, id));
    }

    static Item armour(boolean crusader, EquipmentSlotType slot) {
        for (int i = 0; i < ARMOR_SLOTS.length; i++) {
            if (ARMOR_SLOTS[i] == slot) {
                return item(SIDES[crusader ? 0 : 1] + "_" + PIECES[i]);
            }
        }
        throw new IllegalArgumentException(slot.getName());
    }

    static ItemStack shield(boolean crusader) {
        return new ItemStack(item(crusader ? "kite_shield" : "round_shield"));
    }

    private static boolean wears(PlayerEntity player, WarArmor material, EquipmentSlotType slot) {
        Item worn = player.getItemBySlot(slot).getItem();
        return worn instanceof ArmorItem && ((ArmorItem) worn).getMaterial() == material;
    }

    /** All four pieces of one set. */
    static boolean fullSet(PlayerEntity player, WarArmor material) {
        for (EquipmentSlotType slot : ARMOR_SLOTS) {
            if (!wears(player, material, slot)) {
                return false;
            }
        }
        return true;
    }

    /** A chestplate shows whose side somebody is on. */
    static boolean wearsEnemyArmour(PlayerEntity player, boolean crusader) {
        return wears(player, crusader ? WarArmor.CALIPHATE : WarArmor.CRUSADER, EquipmentSlotType.CHEST);
    }
}
