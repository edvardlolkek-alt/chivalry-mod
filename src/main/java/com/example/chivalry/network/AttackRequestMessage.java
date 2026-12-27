package com.example.chivalry.network;

import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.combat.ServerCombat;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Client to server: "I want to attack in this direction". */
public final class AttackRequestMessage {
    private final int direction;

    public AttackRequestMessage(AttackDirection direction) {
        this(direction.ordinal());
    }

    private AttackRequestMessage(int direction) {
        this.direction = direction;
    }

    public void encode(PacketBuffer buffer) {
        buffer.writeByte(direction);
    }

    public static AttackRequestMessage decode(PacketBuffer buffer) {
        return new AttackRequestMessage(buffer.readByte());
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayerEntity player = context.getSender();
            AttackDirection[] values = AttackDirection.values();
            if (player != null && direction >= 0 && direction < values.length) {
                ServerCombat.requestAttack(player, values[direction]);
            }
        });
        context.setPacketHandled(true);
    }
}
