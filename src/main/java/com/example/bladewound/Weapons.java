package com.example.bladewound;

import net.minecraft.item.Item;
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
    public static final List<RegistryObject<Item>> ALL = new ArrayList<>();

    public static final ItemGroup GROUP = new ItemGroup(BladeWound.MOD_ID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(ALL.get(0).get());
        }
    };

    static {
        WeaponTable.ALL.forEach((id, stats) -> ALL.add(ITEMS.register(id,
                () -> new WeaponItem(stats, new Item.Properties().tab(GROUP)))));
    }

    private Weapons() {
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
