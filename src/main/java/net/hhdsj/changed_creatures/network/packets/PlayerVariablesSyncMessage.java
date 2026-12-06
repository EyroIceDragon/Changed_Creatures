package net.hhdsj.changed_creatures.network.packets;

import net.hhdsj.changed_creatures.network.ChangedCreaturesModVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class PlayerVariablesSyncMessage implements ChangedPacket {
    public ChangedCreaturesModVariables.PlayerVariables data;
    public UUID playerUUID;

    public PlayerVariablesSyncMessage(FriendlyByteBuf buffer) {
        this.playerUUID = buffer.readUUID();
        this.data = new ChangedCreaturesModVariables.PlayerVariables();
        this.data.readNBT(buffer.readNbt());
    }

    public PlayerVariablesSyncMessage(ChangedCreaturesModVariables.PlayerVariables data, UUID playerUUID) {
        this.data = data;
        this.playerUUID = playerUUID;
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(playerUUID);
        buffer.writeNbt((CompoundTag) data.writeNBT());
    }

    @Override
    public CompletableFuture<Void> handle(NetworkEvent.Context context,
                                          CompletableFuture<Level> levelFuture,
                                          Executor sidedExecutor) {
        context.setPacketHandled(true);
        if (context.getDirection().getReceptionSide().isServer()) {
            return CompletableFuture.completedFuture(null);
        }

        return levelFuture.thenAcceptAsync(level -> {
            Player targetPlayer = Minecraft.getInstance().level.getPlayerByUUID(playerUUID);
            if (targetPlayer == null) return;

            ChangedCreaturesModVariables.PlayerVariables variables = targetPlayer
                    .getCapability(ChangedCreaturesModVariables.PLAYER_VARIABLES_CAPABILITY, null)
                    .orElse(new ChangedCreaturesModVariables.PlayerVariables());
            variables.Player_Infection_tick = data.Player_Infection_tick;
            variables.Player_Is_Infection = data.Player_Is_Infection;
            variables.Crystal_Jelly_Infection_Progress = data.Crystal_Jelly_Infection_Progress;
            variables.Crystal_Jelly_Infection = data.Crystal_Jelly_Infection;
            variables.Player_Can_Fly = data.Player_Can_Fly;
            variables.Player_Can_Gliding = data.Player_Can_Gliding;
            variables.Player_Is_Fly = data.Player_Is_Fly;
            variables.Latex_Contamination = data.Latex_Contamination;
            variables.Wings_Visible = data.Wings_Visible;
            variables.Wings_Visibility_Customized = data.Wings_Visibility_Customized;
            variables.Wings_Style = data.Wings_Style;
            variables.Wings_Color_Customized = data.Wings_Color_Customized;
            variables.Wings_Red = data.Wings_Red;
            variables.Wings_Green = data.Wings_Green;
            variables.Wings_Blue = data.Wings_Blue;
            variables.Tail_Visible = data.Tail_Visible;
            variables.Tail_Red = data.Tail_Red;
            variables.Tail_Green = data.Tail_Green;
            variables.Tail_Blue = data.Tail_Blue;
            variables.Human_Disguise_Enabled = data.Human_Disguise_Enabled;
            variables.Hide_Player_Name = data.Hide_Player_Name;
            variables.Disguise_Target_UUID = data.Disguise_Target_UUID;
        }, sidedExecutor);
    }
}
