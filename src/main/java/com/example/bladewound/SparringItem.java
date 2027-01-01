package com.example.bladewound;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import java.util.List;

/** Sets up a sparring partner, armed like your off hand. */
public final class SparringItem extends Item {
    public SparringItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        World world = context.getLevel();
        PlayerEntity player = context.getPlayer();
        if (!world.isClientSide && player != null) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            SparringEntity bot = Army.SPARRING.get().create(world);
            bot.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, context.getRotation() + 180.0F, 0);
            ItemStack off = player.getOffhandItem();
            bot.train(player, off.getItem() instanceof WeaponItem ? off.copy()
                    : new ItemStack(Army.item("arming_sword")));
            world.addFreshEntity(bot);
            if (!player.isCreative()) {
                context.getItemInHand().shrink(1);
            }
        }
        return ActionResultType.sidedSuccess(world.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        for (int i = 0; i < 3; i++) {
            lines.add(new TranslationTextComponent("bladewound.spar.about." + i).withStyle(TextFormatting.GRAY));
        }
    }
}
