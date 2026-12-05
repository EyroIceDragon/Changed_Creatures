package net.hhdsj.changed_creatures.network.packets;

import net.hhdsj.changed_creatures.ability.data.AbilityEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class RequestAbilitySyncPacket implements ChangedPacket {

    public RequestAbilitySyncPacket() {}

    public RequestAbilitySyncPacket(FriendlyByteBuf buf) {}

    @Override
    public void write(FriendlyByteBuf buf) {}

    @Override
    public CompletableFuture<Void> handle(NetworkEvent.Context context,
                                          CompletableFuture<Level> levelFuture,
                                          Executor sidedExecutor) {
        context.setPacketHandled(true);
        return CompletableFuture.runAsync(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            AbilityEvents.sendPlayerAbilityData(player);
        }, sidedExecutor);
    }
}
