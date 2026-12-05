package net.hhdsj.changed_creatures.network.packets;

import net.hhdsj.changed_creatures.ability.data.AbilityData;
import net.hhdsj.changed_creatures.ability.data.PlayerAbilities;
import net.hhdsj.changed_creatures.ability.data.PlayerAbilitiesCapability;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class AbilitySyncPacket implements ChangedPacket {
    private final ResourceLocation abilityId;
    private final int level;
    private final int exp;
    private final long cooldown;
    private final int playerExp;

    public AbilitySyncPacket(ResourceLocation abilityId, AbilityData data, int playerExp) {
        this.abilityId = abilityId;
        this.level = data.level;
        this.exp = data.exp;
        this.cooldown = data.cooldown;
        this.playerExp = playerExp;
    }

    public AbilitySyncPacket(FriendlyByteBuf buf) {
        this.abilityId = buf.readResourceLocation();
        this.level = buf.readInt();
        this.exp = buf.readInt();
        this.cooldown = buf.readLong();
        this.playerExp = buf.readInt();
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeResourceLocation(abilityId);
        buf.writeInt(level);
        buf.writeInt(exp);
        buf.writeLong(cooldown);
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
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHandler.handle(this)),
                sidedExecutor);
    }

    public static void SendAllAbilitiesPack(Player player) {
        if (!(player instanceof ServerPlayer sp)) return;
        PlayerAbilities abilities = PlayerAbilitiesCapability.get(sp);
        int exp = abilities.getPlayerExp();
        for (var entry : abilities.getAll().entrySet()) {
            net.hhdsj.changed_creatures.ChangedCreature.PACKETS.getPacketHandler().send(
                    PacketDistributor.PLAYER.with(() -> sp),
                    new AbilitySyncPacket(entry.getKey(), entry.getValue(), exp));
        }
    }

    private static class ClientHandler {
        static void handle(AbilitySyncPacket packet) {
            Player player = net.minecraft.client.Minecraft.getInstance().player;
            if (player == null) return;

            PlayerAbilities abilities = PlayerAbilitiesCapability.get(player);
            AbilityData data = abilities.get(packet.abilityId);
            data.level = packet.level;
            data.exp = packet.exp;
            data.cooldown = packet.cooldown;
            abilities.setPlayerExp(packet.playerExp);
        }
    }
}
