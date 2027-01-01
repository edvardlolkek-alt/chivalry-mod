package com.example.bladewound;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import java.util.List;

/** Made to be thrown: right click in the hand, or G from either hand. Also hits in close combat. */
public final class ThrowingItem extends Item {
    public final Kind kind;
    final float thrown;
    final float velocity;
    final float spread;
    final int pause;
    final int stamina;
    private final double melee;
    private final double swing;
    private final String[] classes;

    ThrowingItem(Properties properties, Kind kind, float thrown, float velocity, float spread, int pause,
                 int stamina, double melee, double swing, String... classes) {
        super(properties);
        this.kind = kind;
        this.thrown = thrown;
        this.velocity = velocity;
        this.spread = spread;
        this.pause = pause;
        this.stamina = stamina;
        this.melee = melee;
        this.swing = swing;
        this.classes = classes;
    }

    boolean usableBy(PlayerEntity player) {
        return ClassMessage.allowed(player, classes);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlotType slot, ItemStack stack) {
        if (slot != EquipmentSlotType.MAINHAND) {
            return ImmutableMultimap.of();
        }
        return ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier",
                        melee - 1.0D, AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier",
                        swing - 4.0D, AttributeModifier.Operation.ADDITION));
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayerEntity) {
            Combat.hurl((ServerPlayerEntity) player, stack);
        }
        return ActionResult.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, World world, List<ITextComponent> lines, ITooltipFlag flag) {
        lines.add(new TranslationTextComponent("bladewound.stat.thrown", String.valueOf(Math.round(thrown)))
                .withStyle(TextFormatting.GRAY));
        lines.add(new TranslationTextComponent("bladewound.throw_hint").withStyle(TextFormatting.AQUA));
        ClassMessage.describe(lines, classes);
    }
}
