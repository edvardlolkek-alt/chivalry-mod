package com.example.bladewound;

import com.example.bladewound.client.ClientState;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** The player's own injuries, for the health doll. */
public final class DollMessage {
    public static final int BLEEDING = 1 << 6, CRACKED = 1 << 7, COUNTER = 1 << 8;
    /** Six bits from here: which parts bleed. */
    public static final int CUT_SHIFT = 9;

    private final byte[] health;
    private final int flags;
    private final int stamina;

    private final int down;
    private final int revive;
    private final int captive;

    public DollMessage(byte[] health, int flags, int stamina, int down, int revive, int captive) {
        this.down = down;
        this.revive = revive;
        this.captive = captive;
        this.health = health;
        this.flags = flags;
        this.stamina = stamina;
    }

    void encode(PacketBuffer buffer) {
        buffer.writeBytes(health);
        buffer.writeInt(flags);
        buffer.writeInt(stamina);
        buffer.writeInt(down);
        buffer.writeInt(revive);
        buffer.writeInt(captive);
    }

    static DollMessage decode(PacketBuffer buffer) {
        byte[] health = new byte[Body.PARTS];
        buffer.readBytes(health);
        return new DollMessage(health, buffer.readInt(), buffer.readInt(), buffer.readInt(), buffer.readInt(),
                buffer.readInt());
    }

    void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientState.update(health, flags, stamina, down, revive, captive)));
        context.get().setPacketHandled(true);
    }
}
