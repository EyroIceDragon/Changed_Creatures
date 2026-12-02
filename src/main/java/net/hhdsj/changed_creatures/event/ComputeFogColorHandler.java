package net.hhdsj.changed_creatures.event;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.entity.boss.AbyssNightmareDragonBeastBossEntity;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedCreature.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ComputeFogColorHandler {

    private static final float FOG_NEAR = 0.0F;
    private static final float FOG_FAR  = 5.0F;
    private static final double BOSS_RANGE = 64.0D;

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (shouldApplyAbyssFog(event.getCamera().getEntity())) {
            event.setRed(0.0F);
            event.setGreen(0.3F);
            event.setBlue(0.5F);
        }
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;

        if (shouldApplyAbyssFog(event.getCamera().getEntity())) {
            event.setNearPlaneDistance(FOG_NEAR);
            event.setFarPlaneDistance(FOG_FAR);
            event.setCanceled(true);
        }
    }

    private static boolean shouldApplyAbyssFog(Entity cameraEntity) {
        if (!(cameraEntity instanceof Player player)) return false;
        if (player.isSpectator()) return false;

        return !player.level().getEntitiesOfClass(
                AbyssNightmareDragonBeastBossEntity.class,
                player.getBoundingBox().inflate(BOSS_RANGE),
                e -> e.isAlive() && e.isMain()
        ).isEmpty();
    }
}