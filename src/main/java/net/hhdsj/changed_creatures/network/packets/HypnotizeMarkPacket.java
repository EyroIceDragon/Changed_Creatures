package net.hhdsj.changed_creatures.network.packets;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.network.data.ClientHypnotizeData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class HypnotizeMarkPacket implements ChangedPacket {

    private final UUID attackerUUID;
    private final int level;

    public HypnotizeMarkPacket(UUID attackerUUID, int level) {
        this.attackerUUID = attackerUUID;
        this.level = level;
    }

    public HypnotizeMarkPacket(FriendlyByteBuf buf) {
        this.attackerUUID = buf.readUUID();
        this.level = buf.readInt();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(attackerUUID);
        buffer.writeInt(level);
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
                        ClientHypnotizeData.setMarked(attackerUUID, this.level),
                sidedExecutor);
    }

    public static void sendTo(ServerPlayer target, UUID attackerUUID, int level) {
        ChangedCreature.PACKETS.getPacketHandler().send(
                PacketDistributor.PLAYER.with(() -> target),
                new HypnotizeMarkPacket(attackerUUID, level)
        );
    }
}