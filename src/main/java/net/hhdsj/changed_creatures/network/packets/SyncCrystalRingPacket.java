package net.hhdsj.changed_creatures.network.packets;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.event.CrystalRingHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class SyncCrystalRingPacket implements ChangedPacket {

    private final boolean active;

    public SyncCrystalRingPacket(boolean active) {
        this.active = active;
    }

    public SyncCrystalRingPacket(FriendlyByteBuf buf) {
        this.active = buf.readBoolean();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(active);
    }

    @Override
    public CompletableFuture<Void> handle(NetworkEvent.Context context,
                                          CompletableFuture<Level> levelFuture,
                                          Executor sidedExecutor) {
        LogicalSide side = context.getDirection().getReceptionSide();
        if (side != LogicalSide.CLIENT) {
            return CompletableFuture.failedFuture(
                    makeIllegalSideException(side, LogicalSide.CLIENT));
        }

        context.setPacketHandled(true);

        return levelFuture.thenAcceptAsync(level ->
                        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                            LocalPlayer player = Minecraft.getInstance().player;
                            if (player != null) {
                                player.getCapability(CrystalRingHandler.CAPABILITY)
                                        .ifPresent(ring -> ring.setActive(active));
                            }
                        }),
                sidedExecutor);
    }

    public static void syncTo(ServerPlayer player, boolean active) {
        ChangedCreature.PACKETS.getPacketHandler().send(
                PacketDistributor.PLAYER.with(() -> player),
                new SyncCrystalRingPacket(active)
        );
    }
}