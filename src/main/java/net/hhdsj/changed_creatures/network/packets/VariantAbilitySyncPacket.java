package net.hhdsj.changed_creatures.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class VariantAbilitySyncPacket implements ChangedPacket {
    private final List<ResourceLocation> abilityIds;

    public VariantAbilitySyncPacket(List<ResourceLocation> abilityIds) {
        this.abilityIds = List.copyOf(abilityIds);
    }

    public VariantAbilitySyncPacket(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<ResourceLocation> ids = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            ids.add(buf.readResourceLocation());
        }
        this.abilityIds = List.copyOf(ids);
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(abilityIds.size());
        for (ResourceLocation abilityId : abilityIds) {
            buf.writeResourceLocation(abilityId);
        }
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
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                        net.hhdsj.changed_creatures.client.gui.AbilityScreen
                                .setSyncedVariantAbilities(abilityIds)),
                sidedExecutor);
    }

    public static void send(ServerPlayer player, List<ResourceLocation> abilityIds) {
        net.hhdsj.changed_creatures.ChangedCreature.PACKETS.getPacketHandler().send(
                PacketDistributor.PLAYER.with(() -> player),
                new VariantAbilitySyncPacket(abilityIds));
    }
}
