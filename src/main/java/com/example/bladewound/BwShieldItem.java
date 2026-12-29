package com.example.bladewound;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.thread.EffectiveSide;

import java.util.List;

public final class BwShieldItem extends Item {
    public final ShieldKind kind;

    public BwShieldItem(ShieldKind kind, Properties properties) {
        super(properties.durability(kind.durability));
        this.kind = kind;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (WeaponItem.holdsTwoHanded(player)) {
            return ActionResult.pass(stack);
        }
        player.startUsingItem(hand);
        return ActionResult.consume(stack);
    }

    /** A block for the client only, so the server never applies vanilla's full immunity. */
    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return EffectiveSide.get().isClient() ? UseAction.BLOCK : UseAction.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public int getEnchantmentValue() {
        return 0;
    }

    @Override
    public boolean isValidRepairItem(ItemStack shield, ItemStack material) {
        return material.getItem() == Items.IRON_INGOT;
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("bladewound.shield." + kind.id).withStyle(TextFormatting.GOLD));
        lines.add(new TranslationTextComponent("bladewound.stat.block", Math.round(Plans.block(stack) * 100))
                .withStyle(TextFormatting.GRAY));
        lines.add(new TranslationTextComponent("bladewound.bash").withStyle(TextFormatting.AQUA));
        Plans.describe(stack, lines);
    }
}
