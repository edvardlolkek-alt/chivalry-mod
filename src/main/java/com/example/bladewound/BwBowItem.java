package com.example.bladewound;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;

import java.util.List;
import java.util.function.Predicate;

/** The war bow, and the heavy bow that draws half as fast again and hits half as hard again. */
public final class BwBowItem extends BowItem {
    /** How many times longer than a vanilla bow it takes to draw. */
    public final float draw;
    private final double damage;

    BwBowItem(Properties properties, float draw, double damage) {
        super(properties);
        this.draw = draw;
        this.damage = damage;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return stack -> stack.getItem() instanceof BwArrowItem && !((BwArrowItem) stack.getItem()).bolt;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        if (!ClassMessage.allowed(player, "archer")) {
            ClassMessage.refuse(player);
            return ActionResult.fail(player.getItemInHand(hand));
        }
        return super.use(world, player, hand);
    }

    @Override
    public void releaseUsing(ItemStack stack, World world, LivingEntity entity, int left) {
        int held = getUseDuration(stack) - left;
        super.releaseUsing(stack, world, entity, getUseDuration(stack) - Math.round(held / draw));
    }

    @Override
    public AbstractArrowEntity customArrow(AbstractArrowEntity arrow) {
        arrow.setBaseDamage(damage);
        return arrow;
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        ClassMessage.describe(lines, "archer");
    }
}
