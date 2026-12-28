package com.example.chivalry.weapon;

import com.example.chivalry.ChivalryMod;
import com.example.chivalry.combat.DamageType;
import com.example.chivalry.combat.Trait;
import com.example.chivalry.combat.WeaponProfile;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public final class Weapons {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ChivalryMod.MOD_ID);
    private static final List<RegistryObject<Item>> ALL = new ArrayList<>();

    public static final ItemGroup GROUP = new ItemGroup(ChivalryMod.MOD_ID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ALL.get(0).get());
        }
    };

    private static final WeaponProfile VANILLA_AXE = new WeaponProfile("vanilla_axe", DamageType.CHOP, false,
            2.8D, 1.0F, 9, .225F, .25F, .225F, 0.6F, 1.2F, 9, 0, 0);
    private static final WeaponProfile TRIDENT = new WeaponProfile("trident", DamageType.CUT, true,
            4.0D, 1.1F, 9, .35F, .35F, .25F, 1.35F, 0.8F, 1, 0, 0);

    static {
        for (WeaponProfile profile : WeaponTable.ALL.values()) {
            ALL.add(ITEMS.register(profile.id,
                    () -> new WeaponItem(profile, properties(profile))));
        }
    }

    private Weapons() {
    }

    private static Item.Properties properties(WeaponProfile profile) {
        Item.Properties properties = new Item.Properties().tab(GROUP);
        if (profile.has(Trait.MINES) || profile.has(Trait.BREAKS_BLOCKS)) {
            properties.addToolType(ToolType.PICKAXE, 2);
        }
        if (profile.has(Trait.BREAKS_BLOCKS)) {
            properties.addToolType(ToolType.AXE, 2);
        }
        if (profile.has(Trait.DIGS)) {
            properties.addToolType(ToolType.SHOVEL, 2);
        }
        return properties;
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }

    /** The combat profile of an item, or null if it is not a weapon. */
    public static WeaponProfile profile(Item item) {
        if (item instanceof WeaponItem) {
            return ((WeaponItem) item).getProfile();
        }
        if (item instanceof SwordItem) {
            return WeaponProfile.DEFAULT;
        }
        if (item instanceof AxeItem) {
            return VANILLA_AXE;
        }
        return item instanceof TridentItem ? TRIDENT : null;
    }

    public static boolean isWeapon(Item item) {
        return profile(item) != null;
    }
}
