package com.example.bladewound;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import java.util.List;

/** A bandage stops bleeding, the plantain tincture sets bones. Being hit interrupts either. */
public final class MedicineItem extends Item {
    private final boolean tincture;

    public MedicineItem(boolean tincture, Properties properties) {
        super(properties);
        this.tincture = tincture;
    }

    public boolean isTincture() {
        return tincture;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        player.startUsingItem(hand);
        return ActionResult.consume(player.getItemInHand(hand));
    }

    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return tincture ? UseAction.DRINK : UseAction.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return tincture ? 32 : 40;
    }

    @Override
    public void onUseTick(World world, LivingEntity entity, ItemStack stack, int left) {
        if (!tincture && !world.isClientSide && left % 10 == 0) {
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
        if (!player.hasEffect(tincture ? Wounds.FRACTURE.get() : Wounds.BLEEDING.get())) {
            return stack;
        }
        if (tincture) {
            player.removeEffect(Wounds.FRACTURE.get());
            Body body = Body.of(player);
            body.set("bones", 0);
            for (int i = 0; i < Body.PARTS; i++) {
                body.damage(i, -40);
            }
        } else {
            player.removeEffect(Wounds.BLEEDING.get());
        }
        player.getCooldowns().addCooldown(this, 20);
        player.displayClientMessage(new TranslationTextComponent(
                tincture ? "bladewound.set_bones" : "bladewound.bandaged"), true);
        if (!player.isCreative()) {
            stack.shrink(1);
            if (tincture) {
                ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
                if (stack.isEmpty()) {
                    return bottle;
                }
                if (!player.inventory.add(bottle)) {
                    player.drop(bottle, false);
                }
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent(tincture ? "bladewound.tincture.about" : "bladewound.bandage.about")
                .withStyle(TextFormatting.GRAY));
        lines.add(new TranslationTextComponent("bladewound.bandage.offhand").withStyle(TextFormatting.AQUA));
    }
}
