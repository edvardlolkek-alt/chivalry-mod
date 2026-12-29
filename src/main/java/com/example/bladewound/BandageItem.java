package com.example.bladewound;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import java.util.List;

/** Hold the use button for two seconds; being hit interrupts it. */
public final class BandageItem extends Item {
    private static final int TICKS = 40;

    public BandageItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        player.startUsingItem(hand);
        return ActionResult.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return TICKS;
    }

    @Override
    public void onUseTick(World world, LivingEntity entity, ItemStack stack, int left) {
        if (!world.isClientSide && left % 10 == 0) {
            world.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER,
                    SoundCategory.PLAYERS, 0.8F, 1.2F);
        }
    }

    /** Nothing is used up when there is nothing to treat. */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, World world, LivingEntity entity) {
        if (world.isClientSide || !(entity instanceof PlayerEntity)) {
            return stack;
        }
        PlayerEntity player = (PlayerEntity) entity;
        Body body = Body.of(player);
        boolean needed = player.getHealth() < player.getMaxHealth() || body.get("bleed") > 0;
        for (int i = 0; i < Body.PARTS; i++) {
            needed |= body.broken(i) || body.health(i) < 100;
        }
        if (!needed) {
            return stack;
        }
        body.set("bleed", 0);
        for (int i = 0; i < Body.PARTS; i++) {
            body.set("fracture" + i, 0);
            body.damage(i, -40);
        }
        player.heal(4.0F);
        player.getCooldowns().addCooldown(this, 20);
        player.displayClientMessage(new TranslationTextComponent("bladewound.bandaged"), true);
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("bladewound.bandage.about").withStyle(TextFormatting.GRAY));
        lines.add(new TranslationTextComponent("bladewound.bandage.offhand").withStyle(TextFormatting.AQUA));
    }
}
