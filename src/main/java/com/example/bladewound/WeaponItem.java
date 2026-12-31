package com.example.bladewound;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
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

/** A vanilla sword with its own numbers. Every weapon can block. */
public final class WeaponItem extends SwordItem {
    public final WeaponTable.Stats stats;

    public WeaponItem(WeaponTable.Stats stats, Properties properties) {
        // Damage = 1 (hand) + 2 (iron) + bonus. Speed = 4 (hand) + modifier.
        super(ItemTier.IRON, stats.damage - 3, stats.speed - 4.0F, properties);
        this.stats = stats;
    }

    public static boolean holdsTwoHanded(LivingEntity entity) {
        ItemStack main = entity.getMainHandItem();
        return main.getItem() instanceof WeaponItem && ((WeaponItem) main.getItem()).stats.twoHanded;
    }

    /** The same light weapon in both hands. */
    public static boolean paired(LivingEntity entity) {
        ItemStack main = entity.getMainHandItem();
        return main.getItem() instanceof WeaponItem && ((WeaponItem) main.getItem()).stats.paired
                && entity.getOffhandItem().getItem() == main.getItem();
    }

    /** Damage and speed follow the installed blueprints. */
    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlotType slot, ItemStack stack) {
        if (slot != EquipmentSlotType.MAINHAND) {
            return ImmutableMultimap.of();
        }
        // The player's own damage is 1 and speed is 4.
        return ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier",
                        Plans.damage(stack) - 1.0D, AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier",
                        Plans.speed(stack) - 4.0D, AttributeModifier.Operation.ADDITION));
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // A shield in the other hand takes priority.
        boolean shield = player.getOffhandItem().getItem() instanceof BwShieldItem
                || player.getOffhandItem().getItem() == Items.SHIELD;
        // Sneaking lets a bandage in the other hand be used instead.
        boolean bandage = player.isShiftKeyDown() && player.getOffhandItem().getItem() instanceof MedicineItem;
        if (hand != Hand.MAIN_HAND || bandage || shield && !stats.twoHanded) {
            return ActionResult.pass(stack);
        }
        player.startUsingItem(hand);
        return ActionResult.consume(stack);
    }

    /**
     * The client is told this is a block, which gives the vanilla blocking arm pose. The server is not:
     * vanilla would then stop all damage, and a weapon must only stop part of it.
     */
    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return EffectiveSide.get().isClient() ? UseAction.BLOCK : UseAction.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("bladewound.kind." + stats.kind.name().toLowerCase(Locale.ROOT))
                .withStyle(TextFormatting.GOLD));
        stat(lines, "damage", round(Plans.damage(stack)));
        stat(lines, "speed", round(Plans.speed(stack)));
        stat(lines, "reach", round(Plans.reach(stack)));
        stat(lines, "stamina", Math.round(Plans.stamina(stack)));
        stat(lines, "block", Math.round(Plans.block(stack) * 100));
        lines.add(new TranslationTextComponent(stats.twoHanded ? "bladewound.two_handed" : "bladewound.one_handed")
                .withStyle(TextFormatting.AQUA));
        if (stats.paired) {
            lines.add(new TranslationTextComponent("bladewound.paired").withStyle(TextFormatting.LIGHT_PURPLE));
        }
        String id = getRegistryName().getPath();
        if (Legends.is(id)) {
            lines.add(new TranslationTextComponent("bladewound.legendary").withStyle(TextFormatting.GOLD));
            lines.add(new TranslationTextComponent("bladewound.lore." + id)
                    .withStyle(TextFormatting.GRAY, TextFormatting.ITALIC));
            lines.addAll(Plans.lines(effect -> Legends.value(id, effect)));
        }
        Plans.describe(stack, lines);
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0D;
    }

    private static void stat(List<ITextComponent> lines, String name, Object value) {
        lines.add(new TranslationTextComponent("bladewound.stat." + name, String.valueOf(value))
                .withStyle(TextFormatting.GRAY));
    }
}
