package com.example.bladewound;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** The attack button was pressed with a ranged weapon. */
public final class RangedMessage {
    void encode(PacketBuffer buffer) {
    }

    static RangedMessage decode(PacketBuffer buffer) {
        return new RangedMessage();
    }

    void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player != null && player.isAlive() && !player.isSpectator()) {
                Combat.ranged(player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
