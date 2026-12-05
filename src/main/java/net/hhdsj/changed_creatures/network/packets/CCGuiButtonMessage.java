package net.hhdsj.changed_creatures.network.packets;

import net.hhdsj.changed_creatures.init.ChangedCreatureModTags;
import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.hhdsj.changed_creatures.world.inventory.FINDGUIMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class CCGuiButtonMessage implements ChangedPacket {
    private final int buttonID;
    private final int x;
    private final int y;
    private final int z;

    public CCGuiButtonMessage(FriendlyByteBuf buffer) {
        this.buttonID = buffer.readInt();
        this.x = buffer.readInt();
        this.y = buffer.readInt();
        this.z = buffer.readInt();
    }

    public CCGuiButtonMessage(int buttonID, int x, int y, int z) {
        this.buttonID = buttonID;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeInt(buttonID);
        buffer.writeInt(x);
        buffer.writeInt(y);
        buffer.writeInt(z);
    }

    @Override
    public CompletableFuture<Void> handle(NetworkEvent.Context context,
                                          CompletableFuture<Level> levelFuture,
                                          Executor sidedExecutor) {
        context.setPacketHandled(true);
        return CompletableFuture.runAsync(
                () -> handleButtonAction(context.getSender(), buttonID, x, y, z),
                sidedExecutor);
    }

    public static void handleButtonAction(Player entity, int buttonID, int x, int y, int z) {
        Level world = entity.level();

        if (world.isClientSide()) return;

        HashMap<String, Object> guistate = FINDGUIMenu.guistate;
        if (!world.hasChunkAt(new BlockPos(x, y, z)))
            return;
        if (buttonID == 0) {
            System.out.println(ChangedCreatureModTags.slowInfectionVariants().location());
            PlayerDataGetHelper.SetPlayerCanFly(entity, !PlayerDataGetHelper.GetPlayerCanFly(entity));
            System.out.println(PlayerDataGetHelper.GetPlayerCanFly(entity));
        }
    }
}
