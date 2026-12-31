package com.example.bladewound;

import net.minecraft.client.util.ITooltipFlag;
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

/** Places a warrior of one army with a weapon of one class. */
public final class RecruitItem extends Item {
    private final boolean crusader;
    private final int weaponClass;

    public RecruitItem(boolean crusader, int weaponClass, Properties properties) {
        super(properties);
        this.crusader = crusader;
        this.weaponClass = weaponClass;
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        World world = context.getLevel();
        if (!world.isClientSide) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            WarriorEntity warrior = (crusader ? Army.CRUSADER : Army.SARACEN).get().create(world);
            warrior.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, context.getRotation() + 180.0F, 0);
            warrior.equip(weaponClass);
            world.addFreshEntity(warrior);
            if (context.getPlayer() == null || !context.getPlayer().isCreative()) {
                context.getItemInHand().shrink(1);
            }
        }
        return ActionResultType.sidedSuccess(world.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("bladewound.recruit.about").withStyle(TextFormatting.GRAY));
    }
}
