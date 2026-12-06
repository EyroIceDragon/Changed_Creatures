package net.hhdsj.changed_creatures.event;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.entity.dragon.boss.AbyssNightmareDragonBeastBossEntity;
import net.hhdsj.changed_creatures.entity.dragon.boss.ai.AbyssNightmarePhaseAI;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedCreature.MODID)
public final class AbyssNightmareBattleHandler {
    private static final double ABYSS_FIELD_RADIUS = 15.0D;

    private AbyssNightmareBattleHandler() {
    }

    @SubscribeEvent
    public static void onEnderPearlUse(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();
        if (!event.getItemStack().is(Items.ENDER_PEARL) || !isInsideAbyssField(player, player)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
    }

    @SubscribeEvent
    public static void onEnderPearlImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof ThrownEnderpearl pearl)
                || !(pearl.getOwner() instanceof Player player)
                || !isInsideAbyssField(player, pearl)) {
            return;
        }

        event.setImpactResult(ProjectileImpactEvent.ImpactResult.DEFAULT);
        pearl.discard();
    }

    private static boolean isInsideAbyssField(Player player, Entity location) {
        return !player.level().getEntitiesOfClass(
                AbyssNightmareDragonBeastBossEntity.class,
                location.getBoundingBox().inflate(ABYSS_FIELD_RADIUS),
                boss -> boss.isAlive()
                        && boss.isMain()
                        && AbyssNightmarePhaseAI.getPhase(boss)
                        == AbyssNightmarePhaseAI.Phase.ABYSS_NIGHTMARE
                        && boss.distanceToSqr(location) <= ABYSS_FIELD_RADIUS * ABYSS_FIELD_RADIUS
        ).isEmpty();
    }
}
