package net.hhdsj.changed_creatures.network.packets;

import net.hhdsj.changed_creatures.network.ChangedCreaturesModVariables;
import net.hhdsj.changed_creatures.util.SetPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.UUID;

public class AppearanceSettingsMessage implements ChangedPacket {
    private final boolean wingsVisible;
    private final boolean tailVisible;
    private final int wingsStyle;
    private final int wingsRed;
    private final int wingsGreen;
    private final int wingsBlue;
    private final int tailRed;
    private final int tailGreen;
    private final int tailBlue;
    private final boolean humanDisguiseEnabled;
    private final boolean hidePlayerName;
    private final UUID disguiseTargetUUID;

    public AppearanceSettingsMessage(boolean wingsVisible, boolean tailVisible, int wingsStyle,
                                     int wingsRed, int wingsGreen, int wingsBlue,
                                     int tailRed, int tailGreen, int tailBlue,
                                     boolean humanDisguiseEnabled, boolean hidePlayerName,
                                     UUID disguiseTargetUUID) {
        this.wingsVisible = wingsVisible;
        this.tailVisible = tailVisible;
        this.wingsStyle = wingsStyle;
        this.wingsRed = wingsRed;
        this.wingsGreen = wingsGreen;
        this.wingsBlue = wingsBlue;
        this.tailRed = tailRed;
        this.tailGreen = tailGreen;
        this.tailBlue = tailBlue;
        this.humanDisguiseEnabled = humanDisguiseEnabled;
        this.hidePlayerName = hidePlayerName;
        this.disguiseTargetUUID = disguiseTargetUUID;
    }

    public AppearanceSettingsMessage(FriendlyByteBuf buffer) {
        this.wingsVisible = buffer.readBoolean();
        this.tailVisible = buffer.readBoolean();
        this.wingsStyle = buffer.readVarInt();
        this.wingsRed = buffer.readVarInt();
        this.wingsGreen = buffer.readVarInt();
        this.wingsBlue = buffer.readVarInt();
        this.tailRed = buffer.readVarInt();
        this.tailGreen = buffer.readVarInt();
        this.tailBlue = buffer.readVarInt();
        this.humanDisguiseEnabled = buffer.readBoolean();
        this.hidePlayerName = buffer.readBoolean();
        this.disguiseTargetUUID = buffer.readBoolean() ? buffer.readUUID() : null;
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(wingsVisible);
        buffer.writeBoolean(tailVisible);
        buffer.writeVarInt(wingsStyle);
        buffer.writeVarInt(wingsRed);
        buffer.writeVarInt(wingsGreen);
        buffer.writeVarInt(wingsBlue);
        buffer.writeVarInt(tailRed);
        buffer.writeVarInt(tailGreen);
        buffer.writeVarInt(tailBlue);
        buffer.writeBoolean(humanDisguiseEnabled);
        buffer.writeBoolean(hidePlayerName);
        buffer.writeBoolean(disguiseTargetUUID != null);
        if (disguiseTargetUUID != null) buffer.writeUUID(disguiseTargetUUID);
    }

    @Override
    public CompletableFuture<Void> handle(NetworkEvent.Context context,
                                          CompletableFuture<Level> levelFuture,
                                          Executor sidedExecutor) {
        context.setPacketHandled(true);
        return CompletableFuture.runAsync(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !player.isAlive() || player.isSpectator()) return;
            if (wingsStyle < 0 || wingsStyle > 1 || !validColor(wingsRed)
                    || !validColor(wingsGreen) || !validColor(wingsBlue)
                    || !validColor(tailRed) || !validColor(tailGreen) || !validColor(tailBlue)) {
                return;
            }
            if (disguiseTargetUUID != null
                    && Objects.requireNonNull(player.getServer()).getPlayerList().getPlayer(disguiseTargetUUID) == null) return;

            ChangedCreaturesModVariables.PlayerVariables data = player
                    .getCapability(ChangedCreaturesModVariables.PLAYER_VARIABLES_CAPABILITY, null)
                    .orElse(null);

            data.Wings_Visible = wingsVisible;
            data.Wings_Visibility_Customized = true;
            data.Wings_Style = wingsStyle;
            data.Wings_Color_Customized = true;
            data.Wings_Red = wingsRed;
            data.Wings_Green = wingsGreen;
            data.Wings_Blue = wingsBlue;
            data.Tail_Visible = tailVisible;
            data.Tail_Red = tailRed;
            data.Tail_Green = tailGreen;
            data.Tail_Blue = tailBlue;
            data.Human_Disguise_Enabled = humanDisguiseEnabled;
            data.Hide_Player_Name = hidePlayerName;
            data.Disguise_Target_UUID = disguiseTargetUUID;
            SetPlayer.toggleDisguise(player,humanDisguiseEnabled);
            data.syncPlayerVariables(player);
        }, sidedExecutor);
    }

    private static boolean validColor(int value) {
        return value >= 0 && value <= 255;
    }
}