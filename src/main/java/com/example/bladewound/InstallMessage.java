package com.example.bladewound;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public final class InstallMessage {
    private final BlockPos pos;
    private final int slot;
    private final int plan;

    public InstallMessage(BlockPos pos, int slot, int plan) {
        this.pos = pos;
        this.slot = slot;
        this.plan = plan;
    }

    void encode(PacketBuffer buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeInt(slot);
        buffer.writeInt(plan);
    }

    static InstallMessage decode(PacketBuffer buffer) {
        return new InstallMessage(buffer.readBlockPos(), buffer.readInt(), buffer.readInt());
    }

    void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player != null && player.isAlive()) {
                Forging.apply(player, pos, slot, plan);
            }
        });
        context.get().setPacketHandled(true);
    }
}
