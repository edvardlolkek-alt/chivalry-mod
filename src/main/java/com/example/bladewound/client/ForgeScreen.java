package com.example.bladewound.client;

import com.example.bladewound.EnchantMessage;
import com.example.bladewound.Enchants;
import com.example.bladewound.Forging;
import com.example.bladewound.Network;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/** A list of the enchantments that fit the held item, with their price. */
public final class ForgeScreen extends Screen {
    private final BlockPos pos;
    private final List<Button> offers = new ArrayList<>();
    private final List<Integer> indexes = new ArrayList<>();
    private String drawn = "";

    private ForgeScreen(BlockPos pos) {
        super(new TranslationTextComponent("block.bladewound.warrior_forge"));
        this.pos = pos;
    }

    public static void open(BlockPos pos) {
        Minecraft.getInstance().setScreen(new ForgeScreen(pos));
    }

    private ItemStack held() {
        return minecraft.player.getMainHandItem();
    }

    @Override
    protected void init() {
        offers.clear();
        indexes.clear();
        ItemStack stack = held();
        long used = Enchants.ALL.stream()
                .filter(entry -> Enchants.level(entry, stack) > 0).count();
        int y = 40;
        for (int i = 0; i < Enchants.ALL.size(); i++) {
            RegistryObject<Enchantment> entry = Enchants.ALL.get(i);
            Enchantment enchantment = entry.get();
            if (!enchantment.canEnchant(stack)) {
                continue;
            }
            int level = Enchants.level(entry, stack);
            int index = i;
            boolean maxed = level >= Enchants.MAX_LEVEL;
            ITextComponent label = maxed
                    ? enchantment.getFullname(level).copy().append(" - ")
                    .append(new TranslationTextComponent("bladewound.forge.max"))
                    : enchantment.getFullname(level + 1).copy().append("  (")
                    .append(price(level + 1)).append(")");
            Button button = addButton(new Button(width / 2 - 140, y, 280, 18, label,
                    pressed -> Network.sendToServer(new EnchantMessage(pos, index))));
            button.active = !maxed && Forging.affordable(minecraft.player, level + 1)
                    && (level > 0 || used < Enchants.PER_ITEM) && !Enchants.clashes(enchantment, stack);
            offers.add(button);
            indexes.add(i);
            y += 20;
        }
        if (used > 0) {
            addButton(new Button(width / 2 - 70, y + 6, 140, 18,
                    new TranslationTextComponent("bladewound.forge.clear"),
                    pressed -> Network.sendToServer(new EnchantMessage(pos, -1))));
        }
        drawn = state();
    }

    private static ITextComponent price(int level) {
        return new TranslationTextComponent("bladewound.forge.cost", Forging.levels(level), Forging.amount(level),
                new TranslationTextComponent(Forging.material(level).getDescriptionId()));
    }

    /** Changes when the server has answered, so the buttons get rebuilt. */
    private String state() {
        return held().getItem() + " " + held().getTag() + " " + minecraft.player.experienceLevel;
    }

    @Override
    public void tick() {
        if (!state().equals(drawn)) {
            buttons.clear();
            children.clear();
            init();
        }
    }

    @Override
    public void render(MatrixStack matrix, int mouseX, int mouseY, float partialTicks) {
        renderBackground(matrix);
        drawCenteredString(matrix, font, title, width / 2, 10, 0xFFD040);
        ITextComponent line = offers.isEmpty() ? new TranslationTextComponent("bladewound.forge.hold")
                : held().getHoverName().copy().append(new StringTextComponent("  -  "))
                .append(new TranslationTextComponent("bladewound.forge.limit"));
        drawCenteredString(matrix, font, line, width / 2, 24, 0xC0C0C0);
        super.render(matrix, mouseX, mouseY, partialTicks);
        for (int i = 0; i < offers.size(); i++) {
            if (offers.get(i).isHovered()) {
                renderTooltip(matrix, new TranslationTextComponent(
                        "bladewound.ench." + Enchants.ALL.get(indexes.get(i)).getId().getPath()), mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
