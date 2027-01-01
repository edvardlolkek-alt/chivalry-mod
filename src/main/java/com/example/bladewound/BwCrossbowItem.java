package com.example.bladewound;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;

import java.util.List;
import java.util.function.Predicate;

/** Loads bolts. The heavy one takes twice as long to span. */
public final class BwCrossbowItem extends CrossbowItem {
    public final float draw;
    final double damage;

    BwCrossbowItem(Properties properties, float draw, double damage) {
        super(properties);
        this.draw = draw;
        this.damage = damage;
    }

    private static boolean bolt(ItemStack stack) {
        return stack.getItem() instanceof BwArrowItem && ((BwArrowItem) stack.getItem()).bolt;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return BwCrossbowItem::bolt;
    }

    @Override
    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return BwCrossbowItem::bolt;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        if (!ClassMessage.allowed(player, "archer")) {
            ClassMessage.refuse(player);
            return ActionResult.fail(player.getItemInHand(hand));
        }
        if (isCharged(player.getItemInHand(hand))) {
            player.startUsingItem(hand);
            return ActionResult.consume(player.getItemInHand(hand));
        }
        return super.use(world, player, hand);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return isCharged(stack) ? 72000 : Math.round(getChargeDuration(stack) * draw) + 3;
    }

    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return isCharged(stack) ? UseAction.NONE : UseAction.CROSSBOW;
    }

    @Override
    public void onUseTick(World world, LivingEntity entity, ItemStack stack, int left) {
        if (!isCharged(stack)) {
            super.onUseTick(world, entity, stack, left);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, World world, LivingEntity entity, int left) {
        if (isCharged(stack)) {
            return;
        }
        int held = getUseDuration(stack) - left;
        super.releaseUsing(stack, world, entity, getUseDuration(stack) - Math.round(held / draw));
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        super.appendHoverText(stack, world, lines, flag);
        ClassMessage.describe(lines, "archer");
    }
}
