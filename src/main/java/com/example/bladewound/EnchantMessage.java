package com.example.bladewound;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public final class EnchantMessage {
    private final BlockPos pos;
    private final int index;

    public EnchantMessage(BlockPos pos, int index) {
        this.pos = pos;
        this.index = index;
    }

    void encode(PacketBuffer buffer) {
        buffer.writeBlockPos(pos);
        buffer.writeInt(index);
    }

    static EnchantMessage decode(PacketBuffer buffer) {
        return new EnchantMessage(buffer.readBlockPos(), buffer.readInt());
    }

    void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayerEntity player = context.get().getSender();
            if (player != null && player.isAlive()) {
                Forging.apply(player, pos, index);
            }
        });
        context.get().setPacketHandled(true);
    }
}
