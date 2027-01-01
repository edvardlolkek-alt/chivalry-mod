package com.example.bladewound;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;


public final class Network {
    private static final String PROTOCOL = "10";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BladeWound.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private Network() {
    }

    static void register() {
        CHANNEL.registerMessage(0, DollMessage.class, DollMessage::encode, DollMessage::decode,
                DollMessage::handle);
        CHANNEL.registerMessage(1, AttackMessage.class, AttackMessage::encode, AttackMessage::decode,
                AttackMessage::handle);
        CHANNEL.registerMessage(2, OpenForgeMessage.class, OpenForgeMessage::encode, OpenForgeMessage::decode,
                OpenForgeMessage::handle);
        CHANNEL.registerMessage(3, InstallMessage.class, InstallMessage::encode, InstallMessage::decode,
                InstallMessage::handle);
        CHANNEL.registerMessage(4, DodgeMessage.class, DodgeMessage::encode, DodgeMessage::decode,
                DodgeMessage::handle);
        CHANNEL.registerMessage(5, ThrowMessage.class, ThrowMessage::encode, ThrowMessage::decode,
                ThrowMessage::handle);
        CHANNEL.registerMessage(6, ImpactMessage.class, ImpactMessage::encode, ImpactMessage::decode,
                ImpactMessage::handle);
        CHANNEL.registerMessage(7, ClassMessage.class, ClassMessage::encode, ClassMessage::decode,
                ClassMessage::handle);
        CHANNEL.registerMessage(8, RangedMessage.class, RangedMessage::encode, RangedMessage::decode,
                RangedMessage::handle);
    }

    static void sendTo(ServerPlayerEntity player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }
}
