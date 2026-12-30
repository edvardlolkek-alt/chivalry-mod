package com.example.bladewound;

import com.example.bladewound.client.SwingAnim;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public final class ImpactMessage {
    public static final int LANDED = 0, STOPPED = 1, TAKEN = 2;

    private final int type;
    private final float strength;

    ImpactMessage(int type, float strength) {
        this.type = type;
        this.strength = strength;
    }

    void encode(PacketBuffer buffer) {
        buffer.writeInt(type);
        buffer.writeFloat(strength);
    }

    static ImpactMessage decode(PacketBuffer buffer) {
        return new ImpactMessage(buffer.readInt(), buffer.readFloat());
    }

    void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> SwingAnim.impact(type, strength)));
        context.get().setPacketHandled(true);
    }
}
