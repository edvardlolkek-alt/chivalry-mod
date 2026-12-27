package com.example.chivalry.network;

import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.combat.ServerCombat;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Client to server: what the player wants to do. The server decides whether it happens. */
public final class ActionMessage {
    public enum Type { ATTACK, BLOCK_PRESS, BLOCK_RELEASE }

    private final int type;
    private final int direction;

    public ActionMessage(Type type, AttackDirection direction) {
        this(type.ordinal(), direction.ordinal());
    }

    private ActionMessage(int type, int direction) {
        this.type = type;
        this.direction = direction;
    }

    public void encode(PacketBuffer buffer) {
        buffer.writeByte(type);
        buffer.writeByte(direction);
    }

    public static ActionMessage decode(PacketBuffer buffer) {
        return new ActionMessage(buffer.readByte(), buffer.readByte());
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayerEntity player = context.getSender();
            Type[] types = Type.values();
            AttackDirection[] directions = AttackDirection.values();
            if (player != null && type >= 0 && type < types.length
                    && direction >= 0 && direction < directions.length) {
                ServerCombat.onAction(player, types[type], directions[direction]);
            }
        });
        context.setPacketHandled(true);
    }
}
