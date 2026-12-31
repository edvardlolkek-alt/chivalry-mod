package com.example.bladewound;

import com.example.bladewound.client.ClientState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * The class of a player: sent by the menu to the server, and back to show what is chosen.
 * It is only remembered for now; plugins and later features read the tag "bladewound_class".
 */
public final class ClassMessage {
    public static final String[] CLASSES = {"archer", "vanguard", "footman", "knight"};
    private static final String TAG = "bladewound_class";

    /** Index in CLASSES, or -1 for none. */
    private final int chosen;

    public ClassMessage(int chosen) {
        this.chosen = chosen;
    }

    void encode(PacketBuffer buffer) {
        buffer.writeByte(chosen);
    }

    static ClassMessage decode(PacketBuffer buffer) {
        return new ClassMessage(buffer.readByte());
    }

    void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            if (context.get().getDirection() == NetworkDirection.PLAY_TO_SERVER) {
                ServerPlayerEntity player = context.get().getSender();
                if (player != null && chosen >= 0 && chosen < CLASSES.length) {
                    // Kept through death.
                    CompoundNBT kept = player.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
                    kept.putString(TAG, CLASSES[chosen]);
                    player.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, kept);
                    Network.sendTo(player, new ClassMessage(chosen));
                }
            } else {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientState.playerClass = chosen);
            }
        });
        context.get().setPacketHandled(true);
    }

    /** Tells a player who joins what he had chosen before. */
    public static final class Login {
        @SubscribeEvent
        public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getPlayer() instanceof ServerPlayerEntity) {
                String kept = event.getPlayer().getPersistentData()
                        .getCompound(PlayerEntity.PERSISTED_NBT_TAG).getString(TAG);
                int index = java.util.Arrays.asList(CLASSES).indexOf(kept);
                Network.sendTo((ServerPlayerEntity) event.getPlayer(), new ClassMessage(index));
            }
        }
    }
}
