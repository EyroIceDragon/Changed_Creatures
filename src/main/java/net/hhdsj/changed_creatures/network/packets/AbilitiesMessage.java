package net.hhdsj.changed_creatures.network.packets;

import net.hhdsj.changed_creatures.ability.data.*;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class AbilitiesMessage implements ChangedPacket {
    private final ResourceLocation abilityId;
    private final int action;

    public AbilitiesMessage(ResourceLocation abilityId, int action) {
        this.abilityId = abilityId;
        this.action = action;
    }

    public AbilitiesMessage(FriendlyByteBuf buffer) {
        this.abilityId = buffer.readResourceLocation();
        this.action = buffer.readInt();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(abilityId);
        buffer.writeInt(action);
    }

    @Override
    public CompletableFuture<Void> handle(NetworkEvent.Context context,
                                          CompletableFuture<Level> levelFuture,
                                          Executor sidedExecutor) {
        context.setPacketHandled(true);
        return CompletableFuture.runAsync(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            Action(player, abilityId, action);
        }, sidedExecutor);
    }

    public static void Action(ServerPlayer player, ResourceLocation abilityId, int action) {
        if (player == null || !player.isAlive() || player.isSpectator()) return;
        if (!player.level().hasChunkAt(player.blockPosition())) return;

        AbstractAbility ability = AbilityRegistry.get(abilityId);
        if (ability == null) return;

        if (!isAbilityAllowedForPlayer(player, abilityId)) return;

        PlayerAbilities abilities = PlayerAbilitiesCapability.get(player);
        if (!abilities.hasAbility(abilityId)) return;

        AbilityData data = abilities.get(abilityId);
        switch (action) {
            case 0 -> {
                if (data.level <= 0) return;
                abilities.ereturnExp(ability, data.level);
                abilities.setLevel(abilityId, data.level - 1);
            }
            case 1 -> {
                if (data.level >= ability.getMaxLevel()) return;
                if (!abilities.enoughExp(ability, data.level)) return;
                abilities.consumeExp(ability, data.level);
                abilities.setLevel(abilityId, data.level + 1);
            }
            default -> {
                return;
            }
        }

        ChangedCreaturePackets packets = net.hhdsj.changed_creatures.ChangedCreature.PACKETS;
        packets.getPacketHandler().send(
                PacketDistributor.PLAYER.with(() -> player),
                new AbilitySyncPacket(abilityId, abilities.get(abilityId), abilities.getPlayerExp())
        );
    }

    private static boolean isAbilityAllowedForPlayer(ServerPlayer player, ResourceLocation abilityId) {
        var instance = ProcessTransfur.getPlayerTransfurVariant(player);
        if (instance == null) return false;
        TransfurVariant<?> variant = instance.getParent();
        if (variant == null) return false;

        ResourceLocation variantId = ChangedRegistry.TRANSFUR_VARIANT.get().getKey(variant);
        if (variantId == null) return false;

        List<ResourceLocation> list = VariantAbilityMap.getFor(variantId);
        return list.contains(abilityId);
    }
}
