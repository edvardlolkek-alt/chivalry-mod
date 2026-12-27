package com.example.chivalry.network;

import com.example.chivalry.client.combat.ClientAttackState;
import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.combat.AttackTimings;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Server to client: an accepted attack with its timings. All zero timings mean "cancelled". */
public final class AttackStartedMessage {
    private final int direction;
    private final int windup;
    private final int release;
    private final int recovery;

    public AttackStartedMessage(AttackDirection direction, AttackTimings timings) {
        this(direction.ordinal(), timings.windup, timings.release, timings.recovery);
    }

    private AttackStartedMessage(int direction, int windup, int release, int recovery) {
        this.direction = direction;
        this.windup = windup;
        this.release = release;
        this.recovery = recovery;
    }

    public static AttackStartedMessage cancelled() {
        return new AttackStartedMessage(0, 0, 0, 0);
    }

    public void encode(PacketBuffer buffer) {
        buffer.writeByte(direction);
        buffer.writeVarInt(windup);
        buffer.writeVarInt(release);
        buffer.writeVarInt(recovery);
    }

    public static AttackStartedMessage decode(PacketBuffer buffer) {
        return new AttackStartedMessage(buffer.readByte(), buffer.readVarInt(),
                buffer.readVarInt(), buffer.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientAttackState.start(AttackDirection.values()[direction],
                        new AttackTimings(windup, release, recovery))));
        context.setPacketHandled(true);
    }
}
