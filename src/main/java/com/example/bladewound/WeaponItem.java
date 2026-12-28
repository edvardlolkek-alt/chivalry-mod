package com.example.bladewound;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTier;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.thread.EffectiveSide;

import java.util.List;
import java.util.Locale;

/** A vanilla sword with its own numbers; real swords can also block. */
public final class WeaponItem extends SwordItem {
    public final WeaponTable.Stats stats;

    public WeaponItem(WeaponTable.Stats stats, Properties properties) {
        // Damage = 1 (hand) + 2 (iron) + bonus. Speed = 4 (hand) + modifier.
        super(ItemTier.IRON, Math.round(stats.damage) - 3, stats.attacksPerSecond - 4.0F, properties);
        this.stats = stats;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // A real shield in the other hand takes priority.
        if (!stats.blocks || hand != Hand.MAIN_HAND || player.getOffhandItem().getItem() == Items.SHIELD) {
            return ActionResult.pass(stack);
        }
        player.startUsingItem(hand);
        return ActionResult.consume(stack);
    }

    /**
     * The client is told this is a block, which gives the vanilla blocking arm pose. The server is not:
     * vanilla would then stop all damage, and a sword must only stop part of it.
     */
    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return stats.blocks && EffectiveSide.get().isClient() ? UseAction.BLOCK : UseAction.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return stats.blocks ? 72000 : 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("bladewound.kind." + stats.kind.name().toLowerCase(Locale.ROOT))
                .withStyle(TextFormatting.GOLD));
        if (stats.blocks) {
            lines.add(new TranslationTextComponent("bladewound.block").withStyle(TextFormatting.AQUA));
        }
    }
}
