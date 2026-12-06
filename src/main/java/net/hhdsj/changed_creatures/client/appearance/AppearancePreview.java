package net.hhdsj.changed_creatures.client.appearance;

import net.hhdsj.changed_creatures.network.ChangedCreaturesModVariables;
import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.ltxprogrammer.changed.entity.BasicPlayerInfo;
import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

import java.util.UUID;

public final class AppearancePreview {
    private static Settings draft;

    private AppearancePreview() {
    }

    public static Settings get(AbstractClientPlayer player) {
        if (draft != null && Minecraft.getInstance().player == player) return draft;
        return getCommitted(player);
    }

    public static Settings getCommitted(AbstractClientPlayer player) {
        ChangedCreaturesModVariables.PlayerVariables data = PlayerDataGetHelper.get(player);
        int[] wingColor = data.Wings_Color_Customized
                ? new int[]{data.Wings_Red, data.Wings_Green, data.Wings_Blue}
                : getHairColor(player);
        boolean wingsVisible = data.Wings_Visibility_Customized ? data.Wings_Visible : data.Player_Can_Fly;
        return new Settings(wingsVisible, data.Wings_Style,
                wingColor[0], wingColor[1], wingColor[2],
            data.Tail_Visible,
                data.Tail_Red, data.Tail_Green, data.Tail_Blue,
                data.Human_Disguise_Enabled, data.Hide_Player_Name, data.Disguise_Target_UUID);
    }

    public static void begin(AbstractClientPlayer player) {
        draft = getCommitted(player);
    }

    public static void setDraft(Settings settings) {
        draft = settings;
    }

    public static void clearDraft() {
        draft = null;
    }

    private static int[] getHairColor(AbstractClientPlayer player) {
        if (player instanceof PlayerDataExtension extension) {
            BasicPlayerInfo info = extension.getBasicPlayerInfo();
            if (info != null) {
                Color3 color = info.getHairColor();
                if (color != null) {
                    return new int[]{toChannel(color.red()), toChannel(color.green()), toChannel(color.blue())};
                }
            }
        }
        return new int[]{255, 255, 255};
    }

    private static int toChannel(float value) {
        return Math.max(0, Math.min(255, Math.round(value * 255.0F)));
    }

    public record Settings(boolean wingsVisible, int wingsStyle,
                           int wingsRed, int wingsGreen, int wingsBlue,
                           boolean tailVisible,
                           int tailRed, int tailGreen, int tailBlue,
                           boolean humanDisguiseEnabled, boolean hidePlayerName,
                           UUID disguiseTargetUUID) {
    }
}