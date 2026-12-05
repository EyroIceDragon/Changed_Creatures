package net.hhdsj.changed_creatures.entity.projectile;

import net.hhdsj.changed_creatures.entity.dragon.boss.NightmareCrystalEntity;
import net.hhdsj.changed_creatures.entity.dragon.boss.ai.AbyssNightmareCombatAI;
import net.hhdsj.changed_creatures.init.ChangedCreatureModEntities;
import net.hhdsj.changed_creatures.init.ChangedCreatureModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

public class AbyssNightmareProjectile extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Boolean> DATA_BREATH =
            SynchedEntityData.defineId(AbyssNightmareProjectile.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_HOMING_TARGET =
            SynchedEntityData.defineId(AbyssNightmareProjectile.class, EntityDataSerializers.INT);

    public AbyssNightmareProjectile(EntityType<? extends AbyssNightmareProjectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public AbyssNightmareProjectile(Level level, LivingEntity owner, LivingEntity target, boolean breath) {
        this(ChangedCreatureModEntities.ABYSS_NIGHTMARE_PROJECTILE.get(), level);
        this.setOwner(owner);
        this.setBreathAttack(breath);
        this.setHomingTarget(target);
        this.setPos(owner.getX(), owner.getEyeY() - 0.2D, owner.getZ());
        Vec3 aim = target.getEyePosition().subtract(this.position());
        this.shoot(aim.x, aim.y, aim.z, breath ? 1.15F : 0.8F, breath ? 0.5F : 0.0F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_BREATH, false);
        this.entityData.define(DATA_HOMING_TARGET, -1);
    }

    public void setBreathAttack(boolean breath) {
        this.entityData.set(DATA_BREATH, breath);
    }

    public void setHomingTarget(@NotNull LivingEntity target) {
        this.entityData.set(DATA_HOMING_TARGET, target.getId());
    }

    @Override
    protected Item getDefaultItem() {
        return ChangedCreatureModItems.ABYSS_CRYSTAL.get();
    }

    @Override
    public void tick() {
        super.tick();
        int targetId = this.entityData.get(DATA_HOMING_TARGET);
        Entity entity = targetId < 0 ? null : this.level().getEntity(targetId);
        if (!this.level().isClientSide() && entity instanceof LivingEntity target && target.isAlive()) {
            Vec3 desired = target.getEyePosition().subtract(this.position()).normalize()
                    .scale(this.getDeltaMovement().length());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.88D).add(desired.scale(0.12D)));
        }
        if (this.tickCount > 100) this.discard();
        if (this.level().isClientSide() && this.tickCount % 2 == 0) {
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                    this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
            this.level().addParticle(ParticleTypes.END_ROD,
                    this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide()) return;
        Entity hit = result.getEntity();
        if (!(hit instanceof LivingEntity target) || hit == this.getOwner()) return;

        Entity sourceEntity = this.getOwner();
        if (sourceEntity instanceof NightmareCrystalEntity && target instanceof Player player) {
            AbyssNightmareCombatAI.markCrystalHit(player);
        }
        DamageSource source = sourceEntity instanceof LivingEntity owner
                ? this.damageSources().mobAttack(owner)
                : this.damageSources().magic();
        float damage = this.entityData.get(DATA_BREATH) ? 8.0F : 6.0F;
        if (target.hurt(source, damage) && this.entityData.get(DATA_BREATH)) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
            target.setSecondsOnFire(5);
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    this.getX(), this.getY(), this.getZ(), 12, 0.35D, 0.35D, 0.35D, 0.02D);
        }
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (this.level().isClientSide() || !this.entityData.get(DATA_BREATH)) return;

        Vec3 location = result.getLocation();
        AreaEffectCloud fire = new AreaEffectCloud(this.level(), location.x, location.y, location.z);
        fire.setOwner(this.getOwner() instanceof LivingEntity living ? living : null);
        fire.setRadius(1.2F);
        fire.setRadiusOnUse(-0.02F);
        fire.setWaitTime(0);
        fire.setDuration(100);
        fire.setRadiusPerTick(-0.012F);
        fire.setParticle(ParticleTypes.SOUL_FIRE_FLAME);
        fire.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 0));
        this.level().addFreshEntity(fire);
        this.discard();
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
