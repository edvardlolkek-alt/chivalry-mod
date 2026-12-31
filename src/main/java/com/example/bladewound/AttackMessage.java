package com.example.bladewound;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** A swing of our weapon at an entity (-1: at nothing), or a shield bash. The server checks everything. */
public final class AttackMessage {
    private final int target;
    private final boolean bash;

    /** The body part under the attacker's crosshair, see Body. */
    private final int part;

    public AttackMessage(int target, boolean bash, int part) {
        this.part = part;
        this.target = target;
        this.bash = bash;
    }

    void encode(PacketBuffer buffer) {
        buffer.writeInt(target);
        buffer.writeBoolean(bash);
        buffer.writeByte(part);
    }

    static AttackMessage decode(PacketBuffer buffer) {
        return new AttackMessage(buffer.readInt(), buffer.readBoolean(), buffer.readByte());
    }

    void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player != null && player.isAlive() && !player.isSpectator()) {
                if (bash) {
                    Combat.bash(player);
                } else {
                    Combat.swing(player, target, part);
                }
            }
        });
        context.get().setPacketHandled(true);
    }
}
