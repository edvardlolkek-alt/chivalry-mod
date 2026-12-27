package com.example.chivalry.network;

import com.example.chivalry.ChivalryMod;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public final class CombatNetwork {
    private static final String PROTOCOL = "3";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ChivalryMod.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private CombatNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, ActionMessage.class, ActionMessage::encode,
                ActionMessage::decode, ActionMessage::handle);
        CHANNEL.registerMessage(1, StateMessage.class, StateMessage::encode,
                StateMessage::decode, StateMessage::handle);
        CHANNEL.registerMessage(2, AnimationMessage.class, AnimationMessage::encode,
                AnimationMessage::decode, AnimationMessage::handle);
    }

    public static void sendToServer(ActionMessage message) {
        CHANNEL.sendToServer(message);
    }

    public static void sendToWatchers(ServerPlayerEntity fighter, AnimationMessage message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> fighter), message);
    }

    public static void sendTo(ServerPlayerEntity player, AnimationMessage message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendTo(ServerPlayerEntity player, StateMessage message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
