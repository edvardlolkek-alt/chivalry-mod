package com.example.chivalry.network;

import com.example.chivalry.client.anim.Animations;
import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.combat.CombatMachine;
import com.example.chivalry.combat.CombatState;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Server to everyone who sees the fighter: what to animate. */
public final class AnimationMessage {
    private final int entityId;
    private final int state;
    private final int direction;
    private final int elapsed;
    private final int duration;

    public AnimationMessage(int entityId, CombatMachine machine) {
        this(entityId, machine.getState().ordinal(), machine.getDirection().ordinal(),
                machine.getElapsed(), machine.getDuration());
    }

    private AnimationMessage(int entityId, int state, int direction, int elapsed, int duration) {
        this.entityId = entityId;
        this.state = state;
        this.direction = direction;
        this.elapsed = elapsed;
        this.duration = duration;
    }

    public void encode(PacketBuffer buffer) {
        buffer.writeVarInt(entityId);
        buffer.writeByte(state);
        buffer.writeByte(direction);
        buffer.writeVarInt(elapsed);
        buffer.writeVarInt(duration);
    }

    public static AnimationMessage decode(PacketBuffer buffer) {
        return new AnimationMessage(buffer.readVarInt(), buffer.readByte(), buffer.readByte(),
                buffer.readVarInt(), buffer.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                Animations.apply(entityId, CombatState.values()[state], AttackDirection.values()[direction],
                        elapsed, duration)));
        context.setPacketHandled(true);
    }
}
