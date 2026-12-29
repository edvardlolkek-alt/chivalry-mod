package com.example.bladewound.client;

import com.example.bladewound.Blueprint;
import com.example.bladewound.BwShieldItem;
import com.example.bladewound.Forging;
import com.example.bladewound.InstallMessage;
import com.example.bladewound.Network;
import com.example.bladewound.Plans;
import com.example.bladewound.WeaponItem;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.ArrayList;
import java.util.List;

/** Three slots of the held item on top, the fitting blueprints you carry below. */
public final class ForgeScreen extends Screen {
    private static final int PER_PAGE = 6;

    private final BlockPos pos;
    private final List<Button> offers = new ArrayList<>();
    private final List<Blueprint> offered = new ArrayList<>();
    private int page;
    private int found;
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

    private boolean usable() {
        return held().getItem() instanceof WeaponItem || held().getItem() instanceof BwShieldItem;
    }

    @Override
    protected void init() {
        offers.clear();
        offered.clear();
        ItemStack stack = held();
        drawn = state();
        if (!usable()) {
            found = 0;
            return;
        }
        int left = width / 2 - 140;
        for (int i = 0; i < Plans.SLOTS; i++) {
            int slot = i;
            Blueprint plan = Plans.installed(stack, slot);
            ITextComponent label = new TranslationTextComponent(Plans.slotKey(stack, slot)).append(": ")
                    .append(new TranslationTextComponent(plan == null ? "bladewound.forge.empty"
                            : "bladewound.plan." + plan.id));
            if (plan != null) {
                label = label.copy().append("  [").append(new TranslationTextComponent("bladewound.forge.remove"))
                        .append("]");
            }
            Button button = addButton(new Button(left, 36 + i * 20, 280, 18, label,
                    pressed -> Network.sendToServer(new InstallMessage(pos, slot, -1))));
            button.active = plan != null;
            if (plan != null) {
                offers.add(button);
                offered.add(plan);
            }
        }
        List<Integer> fitting = new ArrayList<>();
        for (int i = 0; i < Blueprint.ALL.size(); i++) {
            Blueprint plan = Blueprint.ALL.get(i);
            if (Plans.fits(plan, stack) && Forging.carries(minecraft.player, plan)) {
                fitting.add(i);
            }
        }
        found = fitting.size();
        page = Math.max(0, Math.min(page, (found - 1) / PER_PAGE));
        for (int n = page * PER_PAGE; n < Math.min(found, (page + 1) * PER_PAGE); n++) {
            int index = fitting.get(n);
            Blueprint plan = Blueprint.ALL.get(index);
            ITextComponent label = new TranslationTextComponent("bladewound.plan." + plan.id).append("  (")
                    .append(new TranslationTextComponent(Plans.slotKey(stack, plan.slot))).append(")");
            Button button = addButton(new Button(left, 112 + (n % PER_PAGE) * 20, 280, 18, label,
                    pressed -> Network.sendToServer(new InstallMessage(pos, plan.slot, index))));
            button.active = Plans.installed(stack, plan.slot) != plan && Forging.affordable(minecraft.player);
            offers.add(button);
            offered.add(plan);
        }
        if (found > PER_PAGE) {
            addButton(new Button(left - 22, 112, 20, 18, new StringTextComponent("<"), pressed -> turn(-1)));
            addButton(new Button(left + 282, 112, 20, 18, new StringTextComponent(">"), pressed -> turn(1)));
        }
    }

    private void turn(int by) {
        page += by;
        rebuild();
    }

    private void rebuild() {
        buttons.clear();
        children.clear();
        init();
    }

    /** Changes when the server has answered, so the buttons get rebuilt. */
    private String state() {
        return held().getItem() + " " + held().getTag() + " " + Forging.affordable(minecraft.player);
    }

    @Override
    public void tick() {
        if (!state().equals(drawn)) {
            rebuild();
        }
    }

    @Override
    public void render(MatrixStack matrix, int mouseX, int mouseY, float partialTicks) {
        renderBackground(matrix);
        drawCenteredString(matrix, font, title, width / 2, 8, 0xFFD040);
        drawCenteredString(matrix, font, usable() ? held().getHoverName()
                : new TranslationTextComponent("bladewound.forge.hold"), width / 2, 22, 0xFFFFFF);
        if (usable()) {
            drawCenteredString(matrix, font, new TranslationTextComponent(
                    found > 0 ? "bladewound.forge.yours" : "bladewound.forge.none"), width / 2, 99, 0xC0C0C0);
            drawCenteredString(matrix, font, new TranslationTextComponent("bladewound.forge.cost"),
                    width / 2, height - 14, 0x909090);
        }
        super.render(matrix, mouseX, mouseY, partialTicks);
        for (int i = 0; i < offers.size(); i++) {
            if (offers.get(i).isHovered()) {
                renderComponentTooltip(matrix, Plans.effects(offered.get(i)), mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
