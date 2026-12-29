package com.example.bladewound;

import com.example.bladewound.client.ForgeScreen;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public final class OpenForgeMessage {
    private final BlockPos pos;

    public OpenForgeMessage(BlockPos pos) {
        this.pos = pos;
    }

    void encode(PacketBuffer buffer) {
        buffer.writeBlockPos(pos);
    }

    static OpenForgeMessage decode(PacketBuffer buffer) {
        return new OpenForgeMessage(buffer.readBlockPos());
    }

    void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ForgeScreen.open(pos)));
        context.get().setPacketHandled(true);
    }
}
