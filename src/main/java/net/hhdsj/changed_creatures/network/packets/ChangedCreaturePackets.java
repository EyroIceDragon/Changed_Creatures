package net.hhdsj.changed_creatures.network.packets;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.util.LogicalSidedProvider;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class ChangedCreaturePackets {

    private static final String PROTOCOL_VERSION = "1";

    private final SimpleChannel packetHandler;
    private int messageID = 0;

    public ChangedCreaturePackets() {
        this.packetHandler = NetworkRegistry.newSimpleChannel(
                ResourceLocation.fromNamespaceAndPath(ChangedCreature.MODID, ChangedCreature.MODID),
                () -> PROTOCOL_VERSION,
                PROTOCOL_VERSION::equals,
                PROTOCOL_VERSION::equals);
    }

    public SimpleChannel getPacketHandler() {
        return packetHandler;
    }

    public void registerPackets() {
        addNetworkMessage(HypnotizeMarkPacket.class, HypnotizeMarkPacket::new);
        addNetworkMessage(SyncCrystalRingPacket.class, SyncCrystalRingPacket::new);
        addNetworkMessage(KeyMessage.class, KeyMessage::new);
        addNetworkMessage(CCGuiButtonMessage.class, CCGuiButtonMessage::new);
        addNetworkMessage(AbilitiesMessage.class, AbilitiesMessage::new);
        addNetworkMessage(AbilitySyncPacket.class, AbilitySyncPacket::new);
        addNetworkMessage(GlobalExpSyncPacket.class, GlobalExpSyncPacket::new);
        addNetworkMessage(RequestAbilitySyncPacket.class, RequestAbilitySyncPacket::new);
        addNetworkMessage(VariantAbilitySyncPacket.class, VariantAbilitySyncPacket::new);
        addNetworkMessage(PlayerVariablesSyncMessage.class, PlayerVariablesSyncMessage::new);
            addNetworkMessage(AppearanceSettingsMessage.class, AppearanceSettingsMessage::new);
    }

    private <T> BiConsumer<T, FriendlyByteBuf> wrapEncoder(
            Class<T> messageType, BiConsumer<T, FriendlyByteBuf> encoder) {
        return (packet, buffer) -> {
            try {
                encoder.accept(packet, buffer);
            } catch (Exception e) {
                throw new RuntimeException("Exception while encoding "
                        + messageType.getSimpleName() + ": " + e, e);
            }
        };
    }

    private <T> Function<FriendlyByteBuf, T> wrapDecoder(
            Class<T> messageType, Function<FriendlyByteBuf, T> decoder) {
        return (buffer) -> {
            try {
                return decoder.apply(buffer);
            } catch (Exception e) {
                throw new RuntimeException("Exception while decoding "
                        + messageType.getSimpleName() + ": " + e, e);
            }
        };
    }

    private <T extends ChangedPacket> BiConsumer<T, Supplier<NetworkEvent.Context>> wrapHandler(
            Class<T> messageType, ChangedPacket.Handler<T> handler) {
        return (packet, contextSupplier) -> {
            NetworkEvent.Context context = contextSupplier.get();
            BlockableEventLoop<? super TickTask> executor = LogicalSidedProvider.WORKQUEUE.get(
                    context.getDirection().getReceptionSide());

            CompletableFuture<Level> levelFuture = CompletableFuture.supplyAsync(() -> {
                if (context.getSender() != null) {
                    return context.getSender().serverLevel();
                }
                return DistExecutor.unsafeCallWhenOn(Dist.CLIENT,
                        () -> () -> Minecraft.getInstance().level);
            }, executor);

            CompletableFuture<Void> future = handler
                    .accept(packet, context, levelFuture, executor)
                    .exceptionally(error -> {
                        ChangedCreature.LOGGER.error("Exception while handling {}: {}",
                                messageType.getSimpleName(), error);
                        return null;
                    });

            if (future.isDone()) {
                levelFuture.cancel(false);
            }
        };
    }

    private <T extends ChangedPacket> void addNetworkMessage(
            Class<T> messageType, Function<FriendlyByteBuf, T> ctor) {
        packetHandler.registerMessage(
                messageID++,
                messageType,
                wrapEncoder(messageType, ChangedPacket::write),
                wrapDecoder(messageType, ctor),
                wrapHandler(messageType, ChangedPacket::handle)
        );
    }
}
