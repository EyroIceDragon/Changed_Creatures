package net.hhdsj.changed_creatures.network.packets;

import net.hhdsj.changed_creatures.entity.PartiallyTransfurVariant;
import net.hhdsj.changed_creatures.network.ChangedCreaturesModVariables;
import net.hhdsj.changed_creatures.procedures.OpenGuiProcedure;
import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class KeyMessage implements ChangedPacket {
    private final int type;
    private final int pressedms;

    public KeyMessage(int type, int pressedms) {
        this.type = type;
        this.pressedms = pressedms;
    }

    public KeyMessage(FriendlyByteBuf buffer) {
        this.type = buffer.readInt();
        this.pressedms = buffer.readInt();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeInt(type);
        buffer.writeInt(pressedms);
    }

    @Override
    public CompletableFuture<Void> handle(NetworkEvent.Context context,
                                          CompletableFuture<Level> levelFuture,
                                          Executor sidedExecutor) {
        context.setPacketHandled(true);
        return CompletableFuture.runAsync(
                () -> pressAction(context.getSender(), type, pressedms),
                sidedExecutor);
    }

    public static void pressAction(Player entity, int type, int pressedms) {
        Level world = entity.level();
        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        if (!world.hasChunkAt(entity.blockPosition()))
            return;

        switch (type) {
            case 0:
                OpenGuiProcedure.execute(x, y, z, entity);
                break;
            case 1:
                if (!world.isClientSide && entity != null) {
                    PartiallyTransfurVariant.setServerJumpPressed(entity.getUUID());
                }
                break;
            case 2:
                if (!world.isClientSide) {
                    ChangedCreaturesModVariables.PlayerVariables data = PlayerDataGetHelper.get(entity);
                    data.syncPlayerVariables(entity);

                    boolean can_fly = PlayerDataGetHelper.GetPlayerCanFly(entity);
                    boolean currentGlide = PlayerDataGetHelper.GetPlayerCanGliding(entity);
                    if (can_fly) {
                        PlayerDataGetHelper.SetPlayerCanGliding(entity, !currentGlide);
                        PartiallyTransfurVariant.manageGliding(entity);
                    }
                }
                break;
            default:
                break;
        }
    }
}
