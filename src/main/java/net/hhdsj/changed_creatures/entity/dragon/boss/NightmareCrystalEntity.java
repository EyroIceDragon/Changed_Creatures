package net.hhdsj.changed_creatures.entity.dragon.boss;

import net.hhdsj.changed_creatures.entity.projectile.AbyssNightmareProjectile;
import net.hhdsj.changed_creatures.init.ChangedCreatureModEntities;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class NightmareCrystalEntity extends Mob {
    private static final int LIFETIME_TICKS = 20 * 30;
    private static final int SHOOT_INTERVAL_TICKS = 40;
    @Nullable
    private Player target;

    public NightmareCrystalEntity(EntityType<? extends NightmareCrystalEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) return;
        if (this.tickCount >= LIFETIME_TICKS) {
            this.discard();
            return;
        }

        if (this.target == null || !this.target.isAlive()
                || this.target.distanceToSqr(this) > 32.0D * 32.0D) {
            this.target = this.level().getNearestPlayer(this, 32.0D);
            if (this.target != null && (this.target.isCreative() || this.target.isSpectator())) {
                this.target = null;
            }
        }

        if (this.target != null && this.tickCount % SHOOT_INTERVAL_TICKS == 0) {
            AbyssNightmareProjectile projectile =
                    ChangedCreatureModEntities.ABYSS_NIGHTMARE_PROJECTILE.get().create(this.level());
            if (projectile != null) {
                projectile.setOwner(this);
                projectile.setPos(this.getX(), this.getY() + 0.2D, this.getZ());
                projectile.setHomingTarget(this.target);
                projectile.shoot(
                        this.target.getX() - this.getX(),
                        this.target.getEyeY() - this.getY(),
                        this.target.getZ() - this.getZ(),
                        0.8F,
                        0.0F
                );
                this.level().addFreshEntity(projectile);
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
