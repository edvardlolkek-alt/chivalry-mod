package com.example.chivalry.network;

import com.example.chivalry.client.combat.ClientCombatState;
import com.example.chivalry.combat.AttackDirection;
import com.example.chivalry.combat.CombatMachine;
import com.example.chivalry.combat.CombatState;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** Server to client: the player's own state, for the HUD. */
public final class StateMessage {
    private final int state;
    private final int direction;
    private final int elapsed;
    private final int duration;
    private final float stamina;
    private final float maxStamina;
    private final boolean riposte;

    public StateMessage(CombatMachine machine) {
        this(machine.getState().ordinal(), machine.getDirection().ordinal(), machine.getElapsed(),
                machine.getDuration(), machine.getStamina(),
                com.example.chivalry.config.CommonConfig.MAX_STAMINA.get().floatValue(), machine.hasRiposte());
    }

    private StateMessage(int state, int direction, int elapsed, int duration,
                         float stamina, float maxStamina, boolean riposte) {
        this.state = state;
        this.direction = direction;
        this.elapsed = elapsed;
        this.duration = duration;
        this.stamina = stamina;
        this.maxStamina = maxStamina;
        this.riposte = riposte;
    }

    public void encode(PacketBuffer buffer) {
        buffer.writeByte(state);
        buffer.writeByte(direction);
        buffer.writeVarInt(elapsed);
        buffer.writeVarInt(duration);
        buffer.writeFloat(stamina);
        buffer.writeFloat(maxStamina);
        buffer.writeBoolean(riposte);
    }

    public static StateMessage decode(PacketBuffer buffer) {
        return new StateMessage(buffer.readByte(), buffer.readByte(), buffer.readVarInt(), buffer.readVarInt(),
                buffer.readFloat(), buffer.readFloat(), buffer.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientCombatState.apply(CombatState.values()[state], AttackDirection.values()[direction],
                        elapsed, duration, stamina, maxStamina, riposte)));
        context.setPacketHandled(true);
    }
}
