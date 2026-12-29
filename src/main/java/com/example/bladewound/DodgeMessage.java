package com.example.bladewound;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** The player has dashed aside; the server takes the stamina and grants the moment of safety. */
public final class DodgeMessage {
    void encode(PacketBuffer buffer) {
    }

    static DodgeMessage decode(PacketBuffer buffer) {
        return new DodgeMessage();
    }

    void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player != null && player.isAlive() && !player.isSpectator()) {
                Combat.dodge(player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
