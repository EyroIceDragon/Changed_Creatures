package net.hhdsj.changed_creatures.network.packets;

import net.hhdsj.changed_creatures.ability.data.PlayerAbilities;
import net.hhdsj.changed_creatures.ability.data.PlayerAbilitiesCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class GlobalExpSyncPacket implements ChangedPacket {
    private final int playerExp;

    public GlobalExpSyncPacket(int playerExp) {
        this.playerExp = playerExp;
    }

    public GlobalExpSyncPacket(FriendlyByteBuf buf) {
        this.playerExp = buf.readInt();
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeInt(playerExp);
    }

    @Override
    public CompletableFuture<Void> handle(NetworkEvent.Context context,
                                          CompletableFuture<Level> levelFuture,
                                          Executor sidedExecutor) {
        context.setPacketHandled(true);
        if (context.getDirection().getReceptionSide().isServer()) {
            return CompletableFuture.completedFuture(null);
        }

        return levelFuture.thenAcceptAsync(level ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientHandler.handle(playerExp)),
                sidedExecutor);
    }

    public static void send(ServerPlayer player) {
        PlayerAbilities abilities = PlayerAbilitiesCapability.get(player);
        net.hhdsj.changed_creatures.ChangedCreature.PACKETS.getPacketHandler().send(
                PacketDistributor.PLAYER.with(() -> player),
                new GlobalExpSyncPacket(abilities.getPlayerExp()));
    }

    private static class ClientHandler {
        static void handle(int playerExp) {
            Player player = Minecraft.getInstance().player;
            if (player == null) return;

            PlayerAbilities abilities = PlayerAbilitiesCapability.get(player);
            abilities.setPlayerExp(playerExp);
        }
    }
}
