package net.hhdsj.changed_creatures.entity.dragon.boss;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

public class NightmareShadeEntity extends FlyingMob {
    private static final int LIFETIME_TICKS = 20 * 20;
    private int attackCooldown;

    public NightmareShadeEntity(EntityType<? extends NightmareShadeEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return FlyingMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.FLYING_SPEED, 0.65D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FlyingPathNavigation(this, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;

        if (this.tickCount >= LIFETIME_TICKS) {
            this.discard();
            return;
        }
        if (this.attackCooldown > 0) this.attackCooldown--;

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            Player nearest = this.level().getNearestPlayer(this, 32.0D);
            if (nearest == null || nearest.isCreative() || nearest.isSpectator()) return;
            this.setTarget(nearest);
            target = nearest;
        }
        if (target == null) return;

        Vec3 towardTarget = target.getEyePosition().subtract(this.position()).normalize();
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9D).add(towardTarget.scale(0.08D)));
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (this.distanceToSqr(target) <= 2.25D && this.attackCooldown == 0) {
            if (target.hurt(this.damageSources().mobAttack(this), 5.0F)) {
                this.attackCooldown = 20;
            }
        }
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
