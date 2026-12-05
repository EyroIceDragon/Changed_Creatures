package net.hhdsj.changed_creatures.entity.dragon.boss.ai;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.entity.dragon.boss.AbyssNightmareDragonBeastBossEntity;
import net.hhdsj.changed_creatures.entity.dragon.boss.NightmareCrystalEntity;
import net.hhdsj.changed_creatures.entity.projectile.AbyssNightmareProjectile;
import net.hhdsj.changed_creatures.init.ChangedCreatureModDamageTypes;
import net.hhdsj.changed_creatures.init.ChangedCreatureModEntities;
import net.hhdsj.changed_creatures.init.ChangedCreatureModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

public final class AbyssNightmareCombatAI {
    private static final UUID VULNERABLE_ARMOR_MODIFIER =
            UUID.fromString("fe72016b-e264-4a56-8969-9653e17b5b13");
    private static final AttributeModifier VULNERABLE_ARMOR =
            new AttributeModifier(VULNERABLE_ARMOR_MODIFIER, "Abyss Nightmare recovery", -0.5D,
                    AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final String CRYSTAL_HIT_TAG = "ChangedCreaturesAbyssCrystalHit";
    private static final int PHASE_TWO_FLIGHT_TICKS = 20 * 30;
    private static final int PHASE_TWO_REST_TICKS = 20 * 2;

    private AbyssNightmarePhaseAI.Phase phase = AbyssNightmarePhaseAI.Phase.DRAGON_BEAST;
    private int breathCooldown = 20 * 8;
    private int chargeCooldown = 80;
    private int wingCooldown;
    private int recoveryTicks;
    private int phaseTwoFlightTicks;
    private int phaseTwoRestTicks;
    private int chargeTicks;
    private UUID chargeTarget;
    private int infectionCooldown = 200;
    private int shadowCooldown = 160;
    private int shadowStrikeTicks;
    private UUID shadowTarget;
    private int crystalCooldown = 240;
    private int crystalBurstRemaining;
    private int crystalBurstTicks;
    private int crystalBurstIndex;
    private int nextPhaseThreeMeleeTick;
    private boolean finalAttackActive;
    private int finalAttackTick;
    private int finalHitCount;
    private boolean fightStarted;
    private boolean initialized;

    public void tick(AbyssNightmareDragonBeastBossEntity boss) {
        if (boss.level().isClientSide() || !boss.isMain()) return;

        AbyssNightmarePhaseAI.Phase currentPhase = AbyssNightmarePhaseAI.getPhase(boss);
        if (!this.initialized) {
            setDamage(boss, currentPhase == AbyssNightmarePhaseAI.Phase.ABYSS_NIGHTMARE ? 15.0D : 12.0D);
            this.initialized = true;
        }
        if (currentPhase != this.phase) {
            this.phase = currentPhase;
            this.breathCooldown = 20 * 8;
            this.chargeCooldown = 40;
            this.phaseTwoFlightTicks = 0;
            this.phaseTwoRestTicks = 0;
            this.infectionCooldown = 100;
            this.shadowCooldown = 100;
            boss.setInvisible(false);
            setDamage(boss, currentPhase == AbyssNightmarePhaseAI.Phase.ABYSS_NIGHTMARE ? 15.0D : 12.0D);
        }

        if (!this.fightStarted && boss.getTarget() != null) {
            this.fightStarted = true;
            for (ServerPlayer player : ((ServerLevel) boss.level()).players()) {
                if (player.distanceToSqr(boss) <= 128.0D * 128.0D) {
                    player.getPersistentData().remove(CRYSTAL_HIT_TAG);
                }
            }
        }

        tickCooldowns();
        tickRecovery(boss);
        tickPhaseTwoFlight(boss);
        boss.setPhaseTwoResting(this.isPhaseTwoResting());
        tickShadowStrike(boss);
        boss.setShadowStrikeActive(this.shadowStrikeTicks > 0);
        tickFinalAttack(boss);
        boss.setFinalAttackActive(this.finalAttackActive);

        if (boss.getTarget() == null || this.finalAttackActive || this.shadowStrikeTicks > 0) return;
        switch (this.phase) {
            case DRAGON_BEAST -> tickDragonBeast(boss);
            case NIGHTMARE_DESCENT -> tickNightmareDescent(boss);
            case ABYSS_NIGHTMARE -> tickAbyssNightmare(boss);
        }
    }

    public boolean isPhaseTwoResting() {
        return this.phase == AbyssNightmarePhaseAI.Phase.NIGHTMARE_DESCENT && this.phaseTwoRestTicks > 0;
    }

    public boolean isFinalAttackActive() {
        return this.finalAttackActive;
    }

    public boolean isShadowStrikeActive() {
        return this.shadowStrikeTicks > 0;
    }

    public static void markCrystalHit(Player player) {
        player.getPersistentData().putBoolean(CRYSTAL_HIT_TAG, true);
    }

    public void onBossMeleeHit(AbyssNightmareDragonBeastBossEntity boss, Entity target, boolean hit) {
        if (!hit || this.phase != AbyssNightmarePhaseAI.Phase.DRAGON_BEAST) return;
        this.recoveryTicks = 30;
    }

    public boolean canBossMeleeHit(AbyssNightmareDragonBeastBossEntity boss) {
        if (this.phase != AbyssNightmarePhaseAI.Phase.ABYSS_NIGHTMARE) return true;
        if (boss.tickCount < this.nextPhaseThreeMeleeTick) return false;
        this.nextPhaseThreeMeleeTick = boss.tickCount + 10;
        return true;
    }

    public void onBossDeath(AbyssNightmareDragonBeastBossEntity boss, DamageSource source) {
        if (!(boss.level() instanceof ServerLevel level)) return;
        ResourceLocation firstKill = ChangedCreature.CCRL("abyss_nightmare_killer");
        ResourceLocation unhitKill = ChangedCreature.CCRL("dream_awake");
        ResourceLocation bladeKill = ChangedCreature.CCRL("abyss_nightmare_ender");
        Entity killer = source.getEntity();

        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(boss) > 128.0D * 128.0D) continue;
            award(level, player, firstKill, "killed_boss");
            if (!player.getPersistentData().getBoolean(CRYSTAL_HIT_TAG)) {
                award(level, player, unhitKill, "no_crystal_hit");
            }
            if (killer == player && holdsAbyssBlade(player)) {
                award(level, player, bladeKill, "final_hit_with_blade");
            }
        }
    }

    private static void award(ServerLevel level, ServerPlayer player, ResourceLocation id, String criterion) {
        Advancement advancement = level.getServer().getAdvancements().getAdvancement(id);
        if (advancement != null) {
            player.getAdvancements().award(advancement, criterion);
        }
    }

    private static boolean holdsAbyssBlade(Player player) {
        return player.getMainHandItem().is(ChangedCreatureModItems.ABYSS_BLADE.get())
                || player.getOffhandItem().is(ChangedCreatureModItems.ABYSS_BLADE.get());
    }

    private void tickCooldowns() {
        if (this.breathCooldown > 0) this.breathCooldown--;
        if (this.chargeCooldown > 0) this.chargeCooldown--;
        if (this.wingCooldown > 0) this.wingCooldown--;
        if (this.infectionCooldown > 0) this.infectionCooldown--;
        if (this.shadowCooldown > 0) this.shadowCooldown--;
        if (this.crystalCooldown > 0) this.crystalCooldown--;
    }

    private void tickRecovery(AbyssNightmareDragonBeastBossEntity boss) {
        AttributeInstance armor = boss.getAttribute(Attributes.ARMOR);
        if (this.recoveryTicks > 0) {
            this.recoveryTicks--;
            if (armor != null && armor.getModifier(VULNERABLE_ARMOR_MODIFIER) == null) {
                armor.addTransientModifier(VULNERABLE_ARMOR);
            }
        } else if (armor != null && armor.getModifier(VULNERABLE_ARMOR_MODIFIER) != null) {
            armor.removeModifier(VULNERABLE_ARMOR_MODIFIER);
        }
    }

    private void tickPhaseTwoFlight(AbyssNightmareDragonBeastBossEntity boss) {
        if (this.phase != AbyssNightmarePhaseAI.Phase.NIGHTMARE_DESCENT) return;
        if (this.phaseTwoRestTicks > 0) {
            if (boss.onGround()) this.phaseTwoRestTicks--;
            return;
        }
        if (++this.phaseTwoFlightTicks >= PHASE_TWO_FLIGHT_TICKS) {
            this.phaseTwoFlightTicks = 0;
            this.phaseTwoRestTicks = PHASE_TWO_REST_TICKS;
        }
    }

    private void tickDragonBeast(AbyssNightmareDragonBeastBossEntity boss) {
        LivingEntity target = boss.getTarget();
        tickCharge(boss);
        double distanceSqr = boss.distanceToSqr(target);
        if (this.breathCooldown <= 0 && this.chargeTicks <= 0) {
            boss.level().addFreshEntity(new AbyssNightmareProjectile(boss.level(), boss, target, true));
            this.breathCooldown = 20 * 8;
            this.recoveryTicks = 30;
        }

        if (this.chargeCooldown <= 0 && this.chargeTicks <= 0
                && distanceSqr > 20.0D && distanceSqr < 26.0D * 26.0D) {
            this.chargeTarget = target.getUUID();
            this.chargeTicks = 12;
            this.chargeCooldown = 100;
            boss.getNavigation().stop();
        }

        if (distanceSqr <= 3.0D * 3.0D && this.wingCooldown <= 0) {
            wingStrike(boss);
            this.wingCooldown = 100;
        }
    }

    private void tickCharge(AbyssNightmareDragonBeastBossEntity boss) {
        if (this.chargeTicks <= 0) return;
        LivingEntity target = findEntity(boss, this.chargeTarget);
        if (target == null || !target.isAlive()) {
            this.chargeTicks = 0;
            this.chargeTarget = null;
            return;
        }

        Vec3 direction = target.position().subtract(boss.position())
                .multiply(1.0D, 0.0D, 1.0D).normalize();
        boss.setDeltaMovement(direction.scale(1.55D).add(0.0D, 0.12D, 0.0D));
        if (boss.distanceToSqr(target) <= 3.0D * 3.0D || boss.horizontalCollision) {
            chargeHit(boss, target);
            this.chargeTicks = 0;
            this.chargeTarget = null;
            return;
        }
        if (--this.chargeTicks == 0) this.chargeTarget = null;
    }

    private void chargeHit(AbyssNightmareDragonBeastBossEntity boss, LivingEntity target) {
        if (target.hurt(boss.damageSources().mobAttack(boss), 15.0F)) {
            Vec3 push = target.position().subtract(boss.position()).multiply(1.0D, 0.0D, 1.0D).normalize();
            target.push(push.x * 1.4D, 0.45D, push.z * 1.4D);
            target.hurtMarked = true;
        }
        this.recoveryTicks = 30;
    }

    private void wingStrike(AbyssNightmareDragonBeastBossEntity boss) {
        Vec3 forward = boss.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize();
        for (LivingEntity entity : boss.level().getEntitiesOfClass(
                LivingEntity.class, boss.getBoundingBox().inflate(3.0D),
                candidate -> candidate != boss && candidate.isAlive()
                        && candidate.distanceToSqr(boss) <= 9.0D)) {
            Vec3 toEntity = entity.position().subtract(boss.position()).multiply(1.0D, 0.0D, 1.0D).normalize();
            if (forward.dot(toEntity) < 0.15D) continue;
            entity.push(toEntity.x * 1.45D, 0.55D, toEntity.z * 1.45D);
            entity.hurtMarked = true;
        }
        boss.level().playSound(null, boss.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP,
                SoundSource.HOSTILE, 1.8F, 0.7F);
        this.recoveryTicks = 30;
    }

    private void tickNightmareDescent(AbyssNightmareDragonBeastBossEntity boss) {
        if (this.infectionCooldown <= 0) {
            List<Player> candidates = activePlayers(boss, 32.0D);
            if (!candidates.isEmpty()) {
                Player target = candidates.get(boss.getRandom().nextInt(candidates.size()));
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.BLINDNESS, 60, 2));
                target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.CONFUSION, 60, 0));
                spawnShades(boss, target);
            }
            this.infectionCooldown = 240;
        }

        if (this.shadowCooldown <= 0 && boss.getTarget() != null
                && boss.distanceToSqr(boss.getTarget()) > 16.0D) {
            this.shadowTarget = boss.getTarget().getUUID();
            this.shadowStrikeTicks = 60;
            this.shadowCooldown = 260;
            boss.setShadowStrikeActive(true);
            boss.setInvisible(true);
            boss.getNavigation().stop();
            boss.setDeltaMovement(Vec3.ZERO);
        }
    }

    private void spawnShades(AbyssNightmareDragonBeastBossEntity boss, Player target) {
//        for (int i = 0; i < 2; i++) {
//            NightmareShadeEntity shade = ChangedCreatureModEntities.NIGHTMARE_SHADE.get().create(boss.level());
//            if (shade == null) continue;
//            double angle = boss.getRandom().nextDouble() * Math.PI * 2.0D;
//            shade.moveTo(target.getX() + Math.cos(angle) * 2.5D,
//                    target.getY() + 1.0D, target.getZ() + Math.sin(angle) * 2.5D,
//                    boss.getRandom().nextFloat() * 360.0F, 0.0F);
//            shade.setTarget(target);
//            if (boss.level().addFreshEntity(shade)) boss.registerSummonedEntity(shade);
//        }
    }

    private void tickShadowStrike(AbyssNightmareDragonBeastBossEntity boss) {
        if (this.shadowStrikeTicks <= 0) return;
        if (--this.shadowStrikeTicks > 0) return;

        boss.setInvisible(false);
        LivingEntity target = findEntity(boss, this.shadowTarget);
        this.shadowTarget = null;
        if (target == null || !target.isAlive()) return;

        Vec3 behind = target.position().subtract(target.getLookAngle().multiply(2.2D, 0.0D, 2.2D));
        AABB destination = boss.getBoundingBox().move(behind.subtract(boss.position()));
        if (boss.level().noCollision(boss, destination)) {
            boss.teleportTo(behind.x, behind.y, behind.z);
        }
        if (boss.distanceToSqr(target) <= 9.0D) {
            target.hurt(boss.damageSources().mobAttack(boss), 30.0F);
            Vec3 knockback = target.position().subtract(boss.position()).normalize().scale(1.0D);
            target.push(knockback.x, 0.35D, knockback.z);
            target.hurtMarked = true;
        }
    }

    private void tickAbyssNightmare(AbyssNightmareDragonBeastBossEntity boss) {
        LivingEntity target = boss.getTarget();
        if (target != null && boss.distanceToSqr(target) <= 3.5D * 3.5D
                && boss.tickCount >= this.nextPhaseThreeMeleeTick) {
            boss.doHurtTarget(target);
        }

        if (this.crystalBurstRemaining > 0) {
            if (this.crystalBurstTicks > 0) {
                this.crystalBurstTicks--;
            } else {
                spawnNightmareCrystal(boss, this.crystalBurstIndex++);
                this.crystalBurstRemaining--;
                this.crystalBurstTicks = 20;
            }
        }

        if (boss.tickCount % 20 == 0) {
            for (Player player : activePlayers(boss, 15.0D)) {
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.DARKNESS, 40, 0, true, false));
            }
        }

        if (this.crystalCooldown <= 0) {
            this.crystalBurstRemaining = 4;
            this.crystalBurstTicks = 0;
            this.crystalCooldown = 300;
        }

        if (boss.getHealth() / boss.getMaxHealth() <= 0.10F && !this.finalAttackActive) {
            this.finalAttackActive = true;
            boss.setFinalAttackActive(true);
            this.finalAttackTick = 0;
            this.finalHitCount = 0;
            boss.setNoGravity(true);
            boss.getNavigation().stop();
            boss.setDeltaMovement(0.0D, 0.45D, 0.0D);
            boss.level().playSound(null, boss.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL,
                    SoundSource.HOSTILE, 3.0F, 0.65F);
        }
    }

    private void spawnNightmareCrystal(AbyssNightmareDragonBeastBossEntity boss, int index) {
        NightmareCrystalEntity crystal =
                ChangedCreatureModEntities.NIGHTMARE_CRYSTAL.get().create(boss.level());
        if (crystal == null) return;
        double angle = Math.PI * 2.0D * index / 4.0D;
        crystal.moveTo(boss.getX() + Math.cos(angle) * 4.0D,
                boss.getY() + 3.0D, boss.getZ() + Math.sin(angle) * 4.0D,
                0.0F, 0.0F);
        if (boss.level().addFreshEntity(crystal)) boss.registerSummonedEntity(crystal);
    }

    private void tickFinalAttack(AbyssNightmareDragonBeastBossEntity boss) {
        if (!this.finalAttackActive) return;
        this.finalAttackTick++;

        if (this.finalAttackTick % 30 != 0) {
            if (boss.getY() < groundY(boss) + 20.0D) {
                boss.setDeltaMovement(0.0D, 0.35D, 0.0D);
            }
            return;
        }

        if (boss.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH,
                    boss.getX(), boss.getY(), boss.getZ(), 80, 1.0D, 1.0D, 1.0D, 0.15D);

            DamageSource abyssSource = new DamageSource(
                    boss.level().registryAccess()
                            .registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(ChangedCreatureModDamageTypes.ABYSS_SHADOW),
                    null, boss, null);

            final double maxDistanceSq = 160.0D * 160.0D;

            for (ServerPlayer player : serverLevel.players()) {
                if (player.distanceToSqr(boss) > maxDistanceSq) continue;
                if (isSheltered(boss, player)) continue;
                player.hurt(abyssSource, 10.0F);
            }
        }

        this.finalHitCount++;
        if (this.finalHitCount >= 3) {
            this.finalAttackActive = false;
            boss.setFinalAttackActive(false);
            boss.setNoGravity(false);
            boss.setDeltaMovement(Vec3.ZERO);
        }
    }

    private static boolean isSheltered(AbyssNightmareDragonBeastBossEntity boss, Player player) {
        Vec3 start = boss.position().add(0.0D, boss.getBbHeight() * 0.5D, 0.0D);
        Vec3 end = player.getEyePosition();
        BlockHitResult hit = boss.level().clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, boss));
        if (hit.getType() == HitResult.Type.MISS) return false;
        return boss.level().getBlockState(hit.getBlockPos())
                .isCollisionShapeFullBlock(boss.level(), hit.getBlockPos());
    }

    private static double groundY(AbyssNightmareDragonBeastBossEntity boss) {
        return boss.level().getHeightmapPos(
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                boss.blockPosition()).getY();
    }

    private static List<Player> activePlayers(AbyssNightmareDragonBeastBossEntity boss, double range) {
        return boss.level().getEntitiesOfClass(Player.class, boss.getBoundingBox().inflate(range),
                player -> !player.isCreative() && !player.isSpectator() && player.isAlive()
                        && player.distanceToSqr(boss) <= range * range);
    }

    private static LivingEntity findEntity(AbyssNightmareDragonBeastBossEntity boss, UUID uuid) {
        if (uuid == null) return null;
        return boss.level().getEntitiesOfClass(LivingEntity.class, boss.getBoundingBox().inflate(128.0D),
                living -> uuid.equals(living.getUUID())).stream().findFirst().orElse(null);
    }

    private static void setDamage(AbyssNightmareDragonBeastBossEntity boss, double damage) {
        AttributeInstance attack = boss.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) attack.setBaseValue(damage);
    }
}
