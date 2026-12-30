package com.example.bladewound;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import java.util.List;

/** A commander's signal: allies around are inspired and run faster for a moment. */
public final class HornItem extends Item {
    public HornItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayerEntity) {
            world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.RAID_HORN,
                    SoundCategory.PLAYERS, 6.0F, 1.0F);
            War.inspire((ServerPlayerEntity) player, 32.0D, 300);
            for (PlayerEntity other : world.getEntitiesOfClass(PlayerEntity.class,
                    player.getBoundingBox().inflate(32.0D),
                    other -> other == player || War.friends(player, other))) {
                other.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 160, 0));
            }
            player.getCooldowns().addCooldown(this, 1800);
        }
        return ActionResult.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("bladewound.horn.about").withStyle(TextFormatting.GRAY));
    }
}
