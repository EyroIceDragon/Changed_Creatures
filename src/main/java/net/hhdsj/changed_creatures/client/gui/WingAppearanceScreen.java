package net.hhdsj.changed_creatures.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.client.appearance.AppearancePreview;
import net.hhdsj.changed_creatures.network.packets.AppearanceSettingsMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class WingAppearanceScreen extends Screen {
    private static final ResourceLocation BACKGROUND =
            ChangedCreature.CCRL("textures/gui/ability/background_latex.png");
    private static final int BACKGROUND_WIDTH = 340;
    private static final int BACKGROUND_HEIGHT = 226;
    private static final int PANEL_WIDTH = 460;
    private static final int PANEL_HEIGHT = 240;
    private static final String KEY = "gui.changed_creatures.appearance.";

    private final EditBox[][] colorFields = new EditBox[2][3];
    private AppearancePreview.Settings settings;
    private boolean wingsVisible;
    private boolean tailVisible;
    private boolean humanDisguiseEnabled;
    private boolean hidePlayerName;
    private int wingsStyle;
    private List<AbstractClientPlayer> disguiseTargets = List.of();
    private int disguiseTargetIndex;
    private int panelX;
    private int panelY;

    public WingAppearanceScreen() {
        super(Component.translatable(KEY + "title"));
    }

    @Override
    protected void init() {
        clearWidgets();
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            onClose();
            return;
        }

        if (settings == null) settings = AppearancePreview.getCommitted(Minecraft.getInstance().player);
        wingsVisible = settings.wingsVisible();
        tailVisible = settings.tailVisible();
        humanDisguiseEnabled = settings.humanDisguiseEnabled();
        hidePlayerName = settings.hidePlayerName();
        wingsStyle = settings.wingsStyle();
        populateDisguiseTargets(player, settings.disguiseTargetUUID());
        panelX = Math.max(8, (this.width - PANEL_WIDTH) / 2);
        panelY = Math.max(0, (this.height - PANEL_HEIGHT) / 2);

        this.addRenderableWidget(CycleButton.onOffBuilder(wingsVisible)
                .create(panelX + 14, panelY + 24, 150, 20,
                        Component.translatable(KEY + "wings_visible"),
                        (button, value) -> {
                            wingsVisible = value;
                            updateDraft();
                        }));
                this.addRenderableWidget(CycleButton.onOffBuilder(tailVisible)
                    .create(panelX + 190, panelY + 24, 150, 20,
                        Component.translatable(KEY + "tail_visible"),
                        (button, value) -> {
                            tailVisible = value;
                            updateDraft();
                        }));

                this.addRenderableWidget(CycleButton.onOffBuilder(humanDisguiseEnabled)
                    .create(panelX + 14, panelY + 72, 150, 20,
                        Component.translatable(KEY + "human_disguise"),
                        (button, value) -> {
                            humanDisguiseEnabled = value;
                            updateDraft();
                        }));
                this.addRenderableWidget(CycleButton.onOffBuilder(hidePlayerName)
                    .create(panelX + 180, panelY + 72, 160, 20,
                        Component.translatable(KEY + "hide_name"),
                        (button, value) -> {
                            hidePlayerName = value;
                            updateDraft();
                        }));
                this.addRenderableWidget(Button.builder(Component.literal("<"), button -> changeDisguiseTarget(-1))
                    .bounds(panelX + 14, panelY + 96, 22, 20).build());
                this.addRenderableWidget(Button.builder(Component.literal(">"), button -> changeDisguiseTarget(1))
                    .bounds(panelX + 41, panelY + 96, 22, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("<"), button -> changeStyle(-1))
                .bounds(panelX + 137, panelY + 48, 22, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), button -> changeStyle(1))
                .bounds(panelX + 164, panelY + 48, 22, 20).build());

        addColorFields(0, panelX + 14, panelY + 148,
                settings.wingsRed(), settings.wingsGreen(), settings.wingsBlue());
        addColorFields(1, panelX + 14, panelY + 199,
                settings.tailRed(), settings.tailGreen(), settings.tailBlue());

        this.addRenderableWidget(Button.builder(Component.translatable(KEY + "apply"), button -> applySettings())
                .bounds(panelX + 14, panelY + 219, 82, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable(KEY + "cancel"), button -> onClose())
                .bounds(panelX + 103, panelY + 219, 82, 20).build());

        updateDraft();
    }

    private void addColorFields(int group, int x, int y, int red, int green, int blue) {
        int[] values = {red, green, blue};
        for (int channel = 0; channel < 3; channel++) {
            EditBox field = new EditBox(this.font, x + channel * 54, y, 46, 18, Component.empty());
            field.setMaxLength(3);
            field.setFilter(value -> value.isEmpty() || value.matches("\\d{1,3}"));
            field.setValue(Integer.toString(values[channel]));
            field.setResponder(value -> updateDraft());
            colorFields[group][channel] = this.addRenderableWidget(field);
        }
    }

    private void changeStyle(int direction) {
        wingsStyle = Math.floorMod(wingsStyle + direction, 2);
        updateDraft();
    }

    private void populateDisguiseTargets(Player localPlayer, UUID selectedUUID) {
        List<AbstractClientPlayer> targets = new ArrayList<>();
        if (localPlayer instanceof AbstractClientPlayer clientPlayer) targets.add(clientPlayer);
        if (Minecraft.getInstance().level != null) {
            for (Player player : Minecraft.getInstance().level.players()) {
                if (player instanceof AbstractClientPlayer clientPlayer
                        && !clientPlayer.getUUID().equals(localPlayer.getUUID())) {
                    targets.add(clientPlayer);
                }
            }
        }
        disguiseTargets = List.copyOf(targets);
        disguiseTargetIndex = 0;
        if (selectedUUID != null) {
            for (int i = 0; i < disguiseTargets.size(); i++) {
                if (disguiseTargets.get(i).getUUID().equals(selectedUUID)) {
                    disguiseTargetIndex = i;
                    break;
                }
            }
        }
    }

    private void changeDisguiseTarget(int direction) {
        if (disguiseTargets.isEmpty()) return;
        disguiseTargetIndex = Math.floorMod(disguiseTargetIndex + direction, disguiseTargets.size());
        updateDraft();
    }

    private UUID getSelectedDisguiseTarget() {
        return disguiseTargets.isEmpty() ? null : disguiseTargets.get(disguiseTargetIndex).getUUID();
    }

    private void updateDraft() {
        if (settings == null) return;
        settings = new AppearancePreview.Settings(
                wingsVisible,
                wingsStyle,
                readColor(0, 0, settings.wingsRed()),
                readColor(0, 1, settings.wingsGreen()),
                readColor(0, 2, settings.wingsBlue()),
                tailVisible,
                readColor(1, 0, settings.tailRed()),
                readColor(1, 1, settings.tailGreen()),
                readColor(1, 2, settings.tailBlue()),
                humanDisguiseEnabled, hidePlayerName, getSelectedDisguiseTarget());
        AppearancePreview.setDraft(settings);
    }

    private int readColor(int group, int channel, int fallback) {
        EditBox field = colorFields[group][channel];
        if (field == null || field.getValue().isEmpty()) return fallback;
        try {
            return Mth.clamp(Integer.parseInt(field.getValue()), 0, 255);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private void applySettings() {
        updateDraft();
        ChangedCreature.PACKETS.getPacketHandler().sendToServer(new AppearanceSettingsMessage(
            settings.wingsVisible(), settings.tailVisible(), settings.wingsStyle(),
                settings.wingsRed(), settings.wingsGreen(), settings.wingsBlue(),
                settings.tailRed(), settings.tailGreen(), settings.tailBlue(),
                settings.humanDisguiseEnabled(), settings.hidePlayerName(), settings.disguiseTargetUUID()));
        AppearancePreview.clearDraft();
        this.onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        updateDraft();
        super.renderBackground(graphics);
        renderGelBackground(graphics);
        graphics.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + PANEL_HEIGHT, 0x30000000);

        graphics.drawCenteredString(this.font, this.title, panelX + PANEL_WIDTH / 2, panelY + 10, 0xFFFFFF);
        graphics.drawString(this.font, Component.translatable(KEY + "style", wingsStyle + 1),
                panelX + 14, panelY + 53, 0xFFFFFF, false);
        graphics.drawString(this.font, Component.translatable(KEY + "wings_color"),
                panelX + 14, panelY + 122, 0xFFFFFF, false);
        graphics.drawString(this.font, Component.translatable(KEY + "tail_color"),
                panelX + 14, panelY + 173, 0xFFFFFF, false);

        AbstractClientPlayer target = disguiseTargets.isEmpty() ? null : disguiseTargets.get(disguiseTargetIndex);
        String targetName = target == null ? "-" : target.getGameProfile().getName();
        graphics.drawString(this.font, Component.translatable(KEY + "disguise_target", targetName),
            panelX + 72, panelY + 99, 0xFFFFFF, false);
        drawChannelLabels(graphics, panelX + 14, panelY + 136);
        drawChannelLabels(graphics, panelX + 14, panelY + 187);

        Player player = Minecraft.getInstance().player;
        if (player != null) {
            int previewX = this.width / 2 + 82;
            int previewY = this.height / 2 + 70;
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, previewX, previewY, 58,
                    previewX - mouseX, previewY - 50 - mouseY, player);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderGelBackground(GuiGraphics graphics) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.5F);
        int scrollY = (int) ((System.currentTimeMillis() % 15000L) / 15000.0 * BACKGROUND_HEIGHT);
        graphics.enableScissor(0, 0, this.width, this.height);
        for (int x = -BACKGROUND_WIDTH; x < this.width + BACKGROUND_WIDTH; x += BACKGROUND_WIDTH) {
            for (int y = scrollY - BACKGROUND_HEIGHT; y < this.height + BACKGROUND_HEIGHT; y += BACKGROUND_HEIGHT) {
                graphics.blit(BACKGROUND, x, y, 0, 0,
                        BACKGROUND_WIDTH, BACKGROUND_HEIGHT, BACKGROUND_WIDTH, BACKGROUND_HEIGHT);
            }
        }
        graphics.disableScissor();
        graphics.fill(0, 0, this.width, this.height, 0x1A000000);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void drawChannelLabels(GuiGraphics graphics, int x, int y) {
        graphics.drawString(this.font, "R", x + 17, y, 0xFF7777, false);
        graphics.drawString(this.font, "G", x + 71, y, 0x77FF77, false);
        graphics.drawString(this.font, "B", x + 125, y, 0x7777FF, false);
    }

    @Override
    public void onClose() {
        AppearancePreview.clearDraft();
        super.onClose();
    }

    @Override
    public void removed() {
        AppearancePreview.clearDraft();
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}