package net.hhdsj.changed_creatures.util;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class GuiUtil {
    public static void drawProcess(GuiGraphics g, int x, int y, int w, int h, float process) {
        g.fill(x, y, x + w, y + h, 0xFF101010);
        if (!Float.isFinite(process)) return;
        float p = Mth.clamp(process, 0f, 1f);
        if (p <= 0f) return;
        int right = Math.min(x + Math.round(w * p), x + w);
        if (right <= x) return;
        g.fill(x, y, right, y + h, 0xFFFFFFFF);
    }
}
