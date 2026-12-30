package com.example.bladewound;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public final class ThrowMessage {
    void encode(PacketBuffer buffer) {
    }

    static ThrowMessage decode(PacketBuffer buffer) {
        return new ThrowMessage();
    }

    void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player != null && player.isAlive() && !player.isSpectator()) {
                Combat.toss(player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
