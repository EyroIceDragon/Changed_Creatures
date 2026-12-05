package net.hhdsj.changed_creatures.event;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.entity.dragon.boss.AbyssNightmareDragonBeastBossEntity;
import net.hhdsj.changed_creatures.entity.dragon.boss.ai.AbyssNightmarePhaseAI;
import net.hhdsj.changed_creatures.init.ChangedCreatureModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedCreature.MODID, value = Dist.CLIENT)
public final class AbyssNightmareVignetteHandler {
    private static final double BOSS_RANGE = 64.0D;

    private AbyssNightmareVignetteHandler() {
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.VIGNETTE.type()) return;
        Player player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()
                || player.getItemBySlot(EquipmentSlot.HEAD)
                .is(ChangedCreatureModItems.NIGHTMARE_HORN_HELMET.get())
                || !hasNearbyPhaseTwoBoss(player)) return;

        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        var graphics = event.getGuiGraphics();
        graphics.fill(0, 0, width, 22, 0x30030a12);
        graphics.fill(0, height - 22, width, height, 0x30030a12);
        graphics.fill(0, 0, 18, height, 0x30030a12);
        graphics.fill(width - 18, 0, width, height, 0x30030a12);
        graphics.fill(0, 0, width, 7, 0x20000000);
        graphics.fill(0, height - 7, width, height, 0x20000000);
    }

    private static boolean hasNearbyPhaseTwoBoss(Player player) {
        return !player.level().getEntitiesOfClass(
                AbyssNightmareDragonBeastBossEntity.class,
                player.getBoundingBox().inflate(BOSS_RANGE),
                boss -> boss.isAlive()
                        && boss.isMain()
                        && boss.distanceToSqr(player) <= BOSS_RANGE * BOSS_RANGE
                        && AbyssNightmarePhaseAI.getPhase(boss)
                        == AbyssNightmarePhaseAI.Phase.NIGHTMARE_DESCENT
        ).isEmpty();
    }
}
