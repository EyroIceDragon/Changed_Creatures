package net.hhdsj.changed_creatures.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.util.GuiUtil;
import net.hhdsj.changed_creatures.world.inventory.DNAWorkbenchMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class DNAWorkbenchScreen extends AbstractContainerScreen<DNAWorkbenchMenu> {
    private static final ResourceLocation TEXTURE =
            ChangedCreature.CCRL("textures/gui/dna_workbench.png");

    // 进度条在 GUI 面板内的相对坐标
    private static final int BAR_X = 40;
    private static final int BAR_Y = 80;
    private static final int BAR_W = 100;
    private static final int BAR_H = 8;

    private final Level world;
    private final int x, y, z;
    private final Player entity;

    public DNAWorkbenchScreen(DNAWorkbenchMenu container, Inventory inventory, Component text) {
        super(container, inventory, text);
        this.world = container.world;
        this.x = container.x;
        this.y = container.y;
        this.z = container.z;
        this.entity = container.entity;
        this.imageWidth = 263;
        this.imageHeight = 161;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int gx, int gy) {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        guiGraphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);

        GuiUtil.drawProcess(guiGraphics,
                this.leftPos + BAR_X, this.topPos + BAR_Y,
                BAR_W, BAR_H,
                this.menu.getProgress());

        RenderSystem.disableBlend();
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {}

    @Override
    public boolean keyPressed(int key, int b, int c) {
        if (key == 256) {
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.closeContainer();
            }
            return true;
        }
        return super.keyPressed(key, b, c);
    }

    @Override
    public void containerTick() {
        super.containerTick();
    }

    @Override
    public void init() {
        super.init();
    }
}