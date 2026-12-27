package com.example.chivalry.network;

import com.example.chivalry.ChivalryMod;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

public final class CombatNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ChivalryMod.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private CombatNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, AttackRequestMessage.class, AttackRequestMessage::encode,
                AttackRequestMessage::decode, AttackRequestMessage::handle);
        CHANNEL.registerMessage(1, AttackStartedMessage.class, AttackStartedMessage::encode,
                AttackStartedMessage::decode, AttackStartedMessage::handle);
    }

    public static void sendToServer(AttackRequestMessage message) {
        CHANNEL.sendToServer(message);
    }

    public static void sendTo(ServerPlayerEntity player, AttackStartedMessage message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
