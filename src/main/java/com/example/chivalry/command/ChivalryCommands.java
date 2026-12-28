package com.example.chivalry.command;

import com.example.chivalry.ChivalryMod;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/** /chivalry team red|blue|leave for everyone, /chivalry kit ... for operators. */
public final class ChivalryCommands {
    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSource> team = Commands.literal("team")
                .then(Commands.literal("red").executes(c -> join(c.getSource(), "chiv_red", TextFormatting.RED)))
                .then(Commands.literal("blue").executes(c -> join(c.getSource(), "chiv_blue", TextFormatting.BLUE)))
                .then(Commands.literal("leave").executes(c -> leave(c.getSource())));

        LiteralArgumentBuilder<CommandSource> kit = Commands.literal("kit")
                .requires(source -> source.hasPermission(2))
                .then(kit("knight", "longsword", "mace"))
                .then(kit("spearman", "spear", "short_sword"))
                .then(kit("brute", "maul", "hand_axe"))
                .then(kit("duelist", "rapier", "dagger"))
                .then(kit("axeman", "dane_axe", "hatchet"));

        event.getDispatcher().register(Commands.literal("chivalry").then(team).then(kit));
    }

    private static LiteralArgumentBuilder<CommandSource> kit(String name, String main, String backup) {
        return Commands.literal(name).executes(c -> giveKit(c.getSource(), main, backup));
    }

    private static int join(CommandSource source, String name, TextFormatting colour) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
        ServerScoreboard scoreboard = source.getServer().getScoreboard();
        ScorePlayerTeam team = scoreboard.getPlayerTeam(name);
        if (team == null) {
            team = scoreboard.addPlayerTeam(name);
            team.setColor(colour);
            team.setAllowFriendlyFire(false);
        }
        scoreboard.addPlayerToTeam(player.getScoreboardName(), team);
        source.sendSuccess(new TranslationTextComponent("chivalry.team." + name), false);
        return 1;
    }

    private static int leave(CommandSource source) throws CommandSyntaxException {
        source.getServer().getScoreboard().removePlayerFromTeam(source.getPlayerOrException().getScoreboardName());
        source.sendSuccess(new TranslationTextComponent("chivalry.team.left"), false);
        return 1;
    }

    private static int giveKit(CommandSource source, String main, String backup) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrException();
        player.inventory.add(weapon(main));
        player.inventory.add(weapon(backup));
        player.inventory.add(new ItemStack(Items.COOKED_BEEF, 16));
        // Armour already worn is never replaced.
        wear(player, EquipmentSlotType.HEAD, Items.IRON_HELMET);
        wear(player, EquipmentSlotType.CHEST, Items.IRON_CHESTPLATE);
        wear(player, EquipmentSlotType.LEGS, Items.IRON_LEGGINGS);
        wear(player, EquipmentSlotType.FEET, Items.IRON_BOOTS);
        source.sendSuccess(new TranslationTextComponent("chivalry.kit.given"), false);
        return 1;
    }

    private static ItemStack weapon(String id) {
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(ChivalryMod.MOD_ID, id));
        return new ItemStack(item);
    }

    private static void wear(ServerPlayerEntity player, EquipmentSlotType slot, Item item) {
        if (player.getItemBySlot(slot).isEmpty()) {
            player.setItemSlot(slot, new ItemStack(item));
        }
    }
}
