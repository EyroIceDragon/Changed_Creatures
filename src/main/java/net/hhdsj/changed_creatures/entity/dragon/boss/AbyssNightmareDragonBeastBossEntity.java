package net.hhdsj.changed_creatures.entity.dragon.boss;

import net.hhdsj.changed_creatures.entity.AbyssNightmareCrystal;
import net.hhdsj.changed_creatures.entity.dragon.boss.ai.*;
import net.hhdsj.changed_creatures.init.ChangedCreatureModEntities;
import net.hhdsj.changed_creatures.init.ChangedCreatureModTransfurVariants;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.beast.AbstractFlyingCapableEntity;
import net.ltxprogrammer.changed.entity.beast.WingedEntity;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedAttributes;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class AbyssNightmareDragonBeastBossEntity extends AbstractFlyingCapableEntity implements AbyssNightmareIdleAction, WingedEntity {

    private static final double MINION_FOLLOW_RANGE = 96.0D;
    private static final int MAX_FLIGHT_HEIGHT_ABOVE_TARGET = 16;
    private static final double MIN_HEIGHT_FOR_GROUND_SWITCH = 5.0D;
    private static final int MAX_MINION_COUNT = 3;
    private static final int SPAWN_INTERVAL_TICKS = 20 * 30;

    private static final int DIVE_COOLDOWN_TICKS = 20 * 15;
    private static final double DIVE_MAX_HEIGHT = 25.0D;
    private static final int DIVE_WINDUP_TICKS = 15;
    private static final int DIVE_LANDING_TICKS = 25;
    private static final double DIVE_SPEED = 3.0D;
    private static final int DIVE_MAX_TICKS = 40;

    private static final int GLIDE_MAX_TICKS = 60;
    private static final int MAX_MAGIC = 100;
    private static final int GLIDE_MAGIC_COST = 10;
    private static final int MAGIC_REGEN_INTERVAL = 10;
    private static final int SNOWFALL_RANGE = 128;
    private static final int SNOWFALL_INTERVAL_TICKS = 5;
    private static final int SNOWFLAKES_PER_PLAYER = 8;

    private static final int DECISION_INTERVAL = 10;
    private static final int COMBO_LIMIT = 4;

    private static final String TAG_IS_MAIN = "IsMain";
    private static final String TAG_DAD_UUID = "DadUUID";
    private static final String TAG_MAGIC = "AbyssMagic";

    private static final EntityDataAccessor<Boolean> DATA_IS_MAIN =
            SynchedEntityData.defineId(AbyssNightmareDragonBeastBossEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Byte> DATA_IDLE_ACTION =
            SynchedEntityData.defineId(AbyssNightmareDragonBeastBossEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DATA_PHASE_TWO_RESTING =
            SynchedEntityData.defineId(AbyssNightmareDragonBeastBossEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SHADOW_STRIKE_ACTIVE =
            SynchedEntityData.defineId(AbyssNightmareDragonBeastBossEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_FINAL_ATTACK_ACTIVE =
            SynchedEntityData.defineId(AbyssNightmareDragonBeastBossEntity.class, EntityDataSerializers.BOOLEAN);

    @Override
    public WingDesign getWingDesign() {
        return WingDesign.WEBBED_DARK;
    }

    public enum BossState { IDLE, OBSERVING, ENGAGING, RECOVERING, RAMPAGING, ASSIMILATING }

    private ChangedEntity dadEntity = null;
    private @Nullable UUID pendingDadUUID = null;
    private final List<Entity> otherEntities = new ArrayList<>();
    private final List<Entity> otherCrystalEntities = new ArrayList<>();

    private int time = 0;
    private int buf_time = 0;
    private int obsidianCd = 0;
    private int ignoredPlayerMsgCd = 0;
    private final ServerBossEvent bossEvent;
    private final AbyssNightmareCombatAI combatAI = new AbyssNightmareCombatAI();

    private final PathNavigation groundNavigation;
    private final MoveControl groundMoveControl;
    private boolean flightModeActive = false;
    private boolean pendingGroundMode = false;

    private double maxDist = 3.0D;

    private int diveCooldown = 0;
    private int diveWindup = 0;
    private int diveLanding = 0;
    private int diveTickCounter = 0;
    private boolean isDiving = false;
    private @Nullable Vec3 diveDirection = null;

    private int glidingTimer = 0;
    private boolean isGliding = false;
    private Vec3 glidingDir = Vec3.ZERO;
    private int magic = MAX_MAGIC;
    private int magicRegenTicks = 0;
    private int idleActionTicks;
    private int idleCooldown = 80;

    private BossState state = BossState.IDLE;
    private int decisionCooldown = 0;
    private int observeTicks = 0;
    private int comboCount = 0;
    private int restTicks = 0;
    private int strafeTimer = 0;

    private float aggression = 0.6f;
    private float caution = 0.4f;

    public AbyssNightmareDragonBeastBossEntity(EntityType<? extends ChangedEntity> type, Level level) {
        super(type, level);
        this.groundNavigation = this.navigation;
        this.groundMoveControl = this.moveControl;

        setNoAi(false);
        xpReward = 500;
        this.bossEvent = new ServerBossEvent(
                Component.translatable("entity.changed_creatures.abyss_nightmare"),
                BossEvent.BossBarColor.BLUE,
                BossEvent.BossBarOverlay.NOTCHED_6
        );
        this.bossEvent.setVisible(true);

        this.aggression = 0.4f + this.random.nextFloat() * 0.6f;
        this.caution = 0.2f + this.random.nextFloat() * 0.5f;
    }

    public static AttributeSupplier.Builder createBossAttributes() {
        AttributeSupplier.Builder builder = ChangedEntity.createLatexAttributes();
        builder.add(Attributes.FLYING_SPEED, 0.8D);
        return builder;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_IS_MAIN, true);
        this.entityData.define(DATA_IDLE_ACTION, (byte) IdleAction.NONE.ordinal());
        this.entityData.define(DATA_PHASE_TWO_RESTING, false);
        this.entityData.define(DATA_SHADOW_STRIKE_ACTIVE, false);
        this.entityData.define(DATA_FINAL_ATTACK_ACTIVE, false);
    }

    public boolean isMain() { return this.entityData.get(DATA_IS_MAIN); }
    public void setMain(boolean main) { this.entityData.set(DATA_IS_MAIN, main); }
    public boolean isFlightModeActive() { return flightModeActive; }
    public boolean isPendingGroundMode() { return pendingGroundMode; }
    public boolean isPhaseTwoResting() { return this.entityData.get(DATA_PHASE_TWO_RESTING); }
    public void setPhaseTwoResting(boolean resting) { this.entityData.set(DATA_PHASE_TWO_RESTING, resting); }
    public boolean isShadowStrikeActive() { return this.entityData.get(DATA_SHADOW_STRIKE_ACTIVE); }
    public void setShadowStrikeActive(boolean active) { this.entityData.set(DATA_SHADOW_STRIKE_ACTIVE, active); }
    public boolean isFinalAttackActive() { return this.entityData.get(DATA_FINAL_ATTACK_ACTIVE); }
    public void setFinalAttackActive(boolean active) { this.entityData.set(DATA_FINAL_ATTACK_ACTIVE, active); }
    public void registerSummonedEntity(Entity entity) { this.otherEntities.add(entity); }
    @Override
    public IdleAction getIdleAction() {
        int index = this.entityData.get(DATA_IDLE_ACTION);
        IdleAction[] actions = IdleAction.values();
        return index >= 0 && index < actions.length ? actions[index] : IdleAction.NONE;
    }

    private void setIdleAction(IdleAction action) {
        this.entityData.set(DATA_IDLE_ACTION, (byte) action.ordinal());
    }

    public void applyAssimilationEffects(Player player) {
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1));
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 40, 0));
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(TAG_IS_MAIN, isMain());
        tag.putInt(TAG_MAGIC, this.magic);
        if (this.dadEntity != null) tag.putUUID(TAG_DAD_UUID, this.dadEntity.getUUID());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setMain(!tag.contains(TAG_IS_MAIN) || tag.getBoolean(TAG_IS_MAIN));
        this.magic = tag.contains(TAG_MAGIC) ? Mth.clamp(tag.getInt(TAG_MAGIC), 0, MAX_MAGIC) : MAX_MAGIC;
        this.magicRegenTicks = 0;
        this.pendingDadUUID = tag.hasUUID(TAG_DAD_UUID) ? tag.getUUID(TAG_DAD_UUID) : null;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new WaterAvoidingRandomFlyingGoal(this, 1.0D) {
            @Override public boolean canUse()           { return isMain() && flightModeActive && canAct() && super.canUse(); }
            @Override public boolean canContinueToUse() { return isMain() && flightModeActive && canAct() && super.canContinueToUse(); }
        });
    }

    @Override
    protected @Nullable Goal makeMeleeTransfurGoal() {
        return new MeleeAttackGoal(this, 1.2D, false) {
            @Override public boolean canUse()           { return canAct() && super.canUse(); }
            @Override public boolean canContinueToUse() { return canAct() && super.canContinueToUse(); }
        };
    }

    @Override
    protected @Nullable Goal makeWanderGoal() {
        return new RandomStrollGoal(this, 0.3D, 120, false) {
            @Override public boolean canUse()           { return isMain() && !flightModeActive && canAct() && super.canUse(); }
            @Override public boolean canContinueToUse() { return isMain() && !flightModeActive && canAct() && super.canContinueToUse(); }
        };
    }

    @Override
    protected @Nullable Goal makeLeapAtTargetGoal() { return null; }

    private boolean canAct() {
        return !isDiving && diveWindup == 0 && diveLanding == 0 && !isGliding
                && strafeTimer == 0
                && state != BossState.OBSERVING
                && state != BossState.RECOVERING;
    }

    // ============ 索敌过滤器 ============
    private boolean isValidTarget(LivingEntity target) {
        return AbyssNightmareTargetingAI.canTarget(this, target);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && !AbyssNightmareTargetingAI.canSetTarget(this, target)) {
            if (target instanceof Player player
                    && AbyssNightmareTargetingAI.isSameVariant(player)
                    && this.getTarget() == player) {
                super.setTarget(null);
            }
            return;
        }
        super.setTarget(target);
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        if (!isMain() && target instanceof Player) return false;
        if (isMain() && !combatAI.canBossMeleeHit(this)) return false;
        boolean hit = super.doHurtTarget(target);
        if (isMain()) {
            comboCount++;
            combatAI.onBossMeleeHit(this, target, hit);
            if (hit) doClawsAttackEffect();
        }
        return hit;
    }

    @Override
    protected void setAttributes(AttributeMap attributes) {
        Objects.requireNonNull(attributes.getInstance(Attributes.MAX_HEALTH)).setBaseValue(500.0D);
        Objects.requireNonNull(attributes.getInstance(Attributes.ARMOR)).setBaseValue(20.0D);
        Objects.requireNonNull(attributes.getInstance(Attributes.ARMOR_TOUGHNESS)).setBaseValue(10.0D); // 护甲韧性
        Objects.requireNonNull(attributes.getInstance(Attributes.KNOCKBACK_RESISTANCE)).setBaseValue(1.0D);

        // ==================== 移动与战斗属性 ====================
        Objects.requireNonNull(attributes.getInstance(Attributes.MOVEMENT_SPEED)).setBaseValue(1.05D);
        Objects.requireNonNull(attributes.getInstance(Attributes.FLYING_SPEED)).setBaseValue(0.8D);
        Objects.requireNonNull(attributes.getInstance(Attributes.ATTACK_DAMAGE)).setBaseValue(15.0D); // 近战攻击力
        Objects.requireNonNull(attributes.getInstance(Attributes.FOLLOW_RANGE)).setBaseValue(256.0D);  // 仇恨范围

        // ==================== 模组专属属性 ====================
        Objects.requireNonNull(attributes.getInstance(ChangedAttributes.TRANSFUR_DAMAGE.get())).setBaseValue(8.0D); // 同化伤害
        Objects.requireNonNull(attributes.getInstance(ChangedAttributes.JUMP_STRENGTH.get())).setBaseValue(1.5D);   // 跳跃强度
        Objects.requireNonNull(attributes.getInstance(ChangedAttributes.SPRINT_SPEED.get())).setBaseValue(1.5D);    // 冲刺速度
        Objects.requireNonNull(attributes.getInstance(ChangedAttributes.SNEAK_SPEED.get())).setBaseValue(1.0D);     // 潜行速度
        Objects.requireNonNull(attributes.getInstance(ChangedAttributes.AIR_CAPACITY.get())).setBaseValue(100.0D);  // 肺活量 (水下呼吸时间)
        Objects.requireNonNull(attributes.getInstance(ChangedAttributes.FALL_RESISTANCE.get())).setBaseValue(5.0D); // 摔落抗性

        // ==================== Forge 拓展属性 ====================
        Objects.requireNonNull(attributes.getInstance(ForgeMod.SWIM_SPEED.get())).setBaseValue(2.0D);               // 游泳速度
        Objects.requireNonNull(attributes.getInstance(ForgeMod.STEP_HEIGHT_ADDITION.get())).setBaseValue(1.0D);     // 自动上台阶高度 (可直接爬山)
    }

    @Override
    public TransfurMode getTransfurMode() {
        // 同化状态下，攻击附带同化效果
        if (this.state == BossState.ASSIMILATING || this.getHealth() <= 50) {
            return TransfurMode.REPLICATION;
        }
        return TransfurMode.NONE;
    }

    // ============ 受伤 ============
    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (source.is(DamageTypes.FALL)) return false;
        if (source.is(DamageTypes.IN_FIRE)) return false;
        if (source.is(DamageTypes.HOT_FLOOR)) return false;
        if (source.getDirectEntity() instanceof ThrownPotion || source.getDirectEntity() instanceof AreaEffectCloud) return false;
        if (source.is(DamageTypes.CACTUS)) return false;
        if (source.is(DamageTypes.DROWN)) return false;
        if (source.is(DamageTypes.LIGHTNING_BOLT)) return false;

        Entity attacker = source.getEntity();
        if (attacker instanceof Player player) {
            var variant = ProcessTransfur.getPlayerTransfurVariant(player);
            if (variant != null && variant.getParent() == ChangedCreatureModTransfurVariants.ABYSS_NIGHT_MARE_DRAGON_BEAST.get()) {
                if (this.getTarget() == player) {
                    super.setTarget(null);
                }
                if (!player.level().isClientSide() && ignoredPlayerMsgCd <= 0) {
                    player.sendSystemMessage(Component.literal("§c[深渊梦魇] 别闹了,玩你的去."));
                    ignoredPlayerMsgCd = 60;
                }
                return false;
            }
        }

        if (isMain() && (isDiving || isGliding)) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 0.5F);
            return false;
        }

        if (!isMain()) return super.hurt(source, amount);

        if (state == BossState.OBSERVING) state = BossState.ENGAGING;

        if (this.getTarget() == null || !this.getTarget().isAlive()) {
            if (attacker instanceof LivingEntity livingAttacker && isValidTarget(livingAttacker)) {
                this.setTarget(livingAttacker);
            }
        }

        if (this.buf_time == 0) {
            this.buf_time = 20 * 10;
            spawnAdditionalMinions();
        }

        if (obsidianCd <= 0) {
            obsidianCd = 20;
            CheckobsidianBreak();
        }

        this.time = 0;
        return super.hurt(source, amount);
    }

    public void doClawsAttackEffect() {
        double d0 = -Mth.sin(this.getYRot() * 0.017453292F);
        double d1 = Mth.cos(this.getYRot() * 0.017453292F);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() + d0, this.getY(0.5), this.getZ() + d1, 0, d0, 0, d1, 0);
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() + d0, this.getY(0.6), this.getZ() + d1, 0, d0, 0, d1, 0);
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() + d0, this.getY(0.7), this.getZ() + d1, 0, d0, 0, d1, 0);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1f, 0.75f);
        }
    }

    @Override
    public void startSeenByPlayer(@NotNull ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (isMain()) {
            this.bossEvent.addPlayer(player);
            this.bossEvent.setDarkenScreen(true);
            this.bossEvent.setCreateWorldFog(true);
        }
    }

    @Override
    public void stopSeenByPlayer(@NotNull ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (isMain()) this.bossEvent.removePlayer(player);
    }

    @Override
    public void die(@NotNull DamageSource source) {
        if (isMain()) combatAI.onBossDeath(this, source);
        super.die(source);
        if (isMain()) {
            bossEvent.removeAllPlayers();
            for (Entity e : otherEntities) if (e.isAlive() && !level().isClientSide()) e.remove(Entity.RemovalReason.DISCARDED);
            for (Entity e : otherCrystalEntities) if (e.isAlive() && !level().isClientSide()) e.remove(Entity.RemovalReason.DISCARDED);
            otherCrystalEntities.clear();
            otherEntities.clear();
        } else {
            if (dadEntity instanceof AbyssNightmareDragonBeastBossEntity entity && !level().isClientSide()) {
                Entity created = ChangedCreatureModEntities.ABYSS_NIGHTMARE_CRYSTAL.get().create(this.level());
                if (created != null) {
                    created.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                    created.setNoGravity(true);
                    if (created instanceof AbyssNightmareCrystal entity_c) entity_c.setDad(dadEntity);
                    level().addFreshEntity(created);
                    entity.otherCrystalEntities.add(created);
                }
            }
        }
    }

    @Override
    public @NotNull Pose getPose() {
        if (isGliding) return Pose.FALL_FLYING;
        return super.getPose();
    }

    public TransfurVariant<?> getSelfVariant() {
        return null;
    }

    protected TransfurVariant<?> getTransfurVariant() {
        return ChangedCreatureModTransfurVariants.ABYSS_NIGHT_MARE_DRAGON_BEAST.get();
    }

    @Override
    public void tick() {
        super.tick();
        resolvePendingDad();

        if (isMain()) {
            AbyssNightmarePhaseAI.tickPhaseEffects(this);
            tickMagicRegeneration();
            tickNearbySnowfall();
            if (isFinalAttackActive() || isShadowStrikeActive()) {
                getNavigation().stop();
            } else {
                updateBrain();
            }
            combatAI.tick(this);
            if (!isFinalAttackActive() && !isShadowStrikeActive()) {
                updateDiveAttack();
                updateGliding();
            }
            updateFlightMode();
            clampFlightHeight();

            bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
            otherEntities.removeIf(e -> !e.isAlive() || e.isRemoved());
            otherCrystalEntities.removeIf(e -> !e.isAlive() || e.isRemoved());
            if (this.buf_time > 0) buf_time--;
            if (this.obsidianCd > 0) obsidianCd--;
            if (this.ignoredPlayerMsgCd > 0) ignoredPlayerMsgCd--;
            if (strafeTimer > 0) strafeTimer--;

            if (this.getTarget() != null) {
                time++;
                if (time >= SPAWN_INTERVAL_TICKS) {
                    time = 0;
                    createOtherEntity();
                }
            } else {
                time = 0;
            }

            if (this.getTarget() == null) {
                Player nearestPlayer = level().getNearestPlayer(this, 24);
                if (nearestPlayer != null && !nearestPlayer.isSpectator() && !nearestPlayer.isCreative()) {
                    setTarget(nearestPlayer);
                }
            }
            tickIdleAction();

        } else {
            if (dadEntity == null || !dadEntity.isAlive()) {
                if (pendingDadUUID == null && !level().isClientSide()) this.discard();
                return;
            }
            updateFlightMode();
            clampFlightHeight();
            tickMinionMovement();
        }
    }

    private void tickIdleAction() {
        if (this.level().isClientSide()) return;

        boolean canRest = this.state == BossState.IDLE
                && !this.flightModeActive
                && !this.pendingGroundMode
                && !this.isGliding
                && !this.isDiving
                && this.diveWindup == 0
                && this.diveLanding == 0;
        AbyssNightmareIdleAI.State state = AbyssNightmareIdleAI.tick(
                this, getIdleAction(), this.idleActionTicks, this.idleCooldown, canRest);
        this.setIdleAction(state.action());
        this.idleActionTicks = state.actionTicks();
        this.idleCooldown = state.cooldown();
    }

    private void resolvePendingDad() {
        if (this.pendingDadUUID == null) return;
        if (!(this.level() instanceof ServerLevel sl)) return;
        Entity dad = sl.getEntity(this.pendingDadUUID);
        if (dad instanceof ChangedEntity c && dad.isAlive()) {
            this.dadEntity = c;
            this.pendingDadUUID = null;
        } else if (this.tickCount > 100) {
            this.pendingDadUUID = null;
            if (!isMain() && !level().isClientSide()) this.discard();
        }
    }

    // ============ 智能战术 AI ============
    private void updateBrain() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            if (state != BossState.IDLE) {
                state = BossState.IDLE;
                comboCount = 0;
                restTicks = 0;
                observeTicks = 0;
            }
            return;
        }

        if (state == BossState.IDLE) {
            state = BossState.OBSERVING;
            observeTicks = 30 + random.nextInt(30);
            roar();
            return;
        }

        boolean lowHealthPlayer = AbyssNightmarePhaseAI.shouldAssimilate(target);
        if (AbyssNightmarePhaseAI.shouldEnrage(this)) {
            if (state != BossState.RAMPAGING) {
                state = BossState.RAMPAGING;
                comboCount = 0;
                roar();
            }
            if (lowHealthPlayer) {
                AbyssNightmareAssimilationAI.applyPressure(this, target, distanceTo(target));
            }
        } else if (lowHealthPlayer) {
            if (state != BossState.ASSIMILATING) {
                state = BossState.ASSIMILATING;
                roar();
            }
        } else {
            if (state == BossState.RAMPAGING || state == BossState.ASSIMILATING) {
                state = BossState.ENGAGING;
                comboCount = 0;
            }
        }

        if (decisionCooldown > 0) {
            decisionCooldown--;
            return;
        }
        decisionCooldown = AbyssNightmarePhaseAI.getDecisionInterval(this, DECISION_INTERVAL);

        switch (state) {
            case OBSERVING -> tickObserving(target);
            case ENGAGING -> tickEngaging(target);
            case RECOVERING -> tickRecovering(target);
            case RAMPAGING -> tickRampaging(target);
            case ASSIMILATING -> tickAssimilating(target);
            default -> {}
        }
    }

    private void tickAssimilating(LivingEntity target) {
        getLookControl().setLookAt(target, 30F, 30F);
        double dist = distanceTo(target);
        AbyssNightmareAssimilationAI.applyPressure(this, target, dist);

        if (dist > 10) {
            if (canUseGlide() && random.nextFloat() < 0.4F) {
                startGliding(target);
            } else {
                getNavigation().moveTo(target, 1.5);
            }
        } else if (dist < 2.5) {
            getNavigation().stop();
            // 如果玩家试图逃跑，直接传送到玩家身边强制打断
            if (target instanceof Player player && player.isSprinting() && random.nextFloat() < 0.05F) {
                this.teleportTo(target.getX(), target.getY(), target.getZ());
            }
        } else {
            getNavigation().moveTo(target, 1.0);
        }
    }

    private void tickObserving(LivingEntity target) {
        observeTicks--;
        getLookControl().setLookAt(target, 30F, 30F);
        getNavigation().stop();
        if (flightModeActive) setDeltaMovement(0, 0.05D, 0);

        if (distanceTo(target) < 4.0F || observeTicks <= 0) {
            state = BossState.ENGAGING;
        }
    }

    private void tickEngaging(LivingEntity target) {
        double dist = distanceTo(target);

        if (comboCount >= COMBO_LIMIT) {
            enterRecovering();
            return;
        }

        if (target.isUsingItem() && random.nextFloat() < caution) {
            performStrafe(target);
            return;
        }

        double dy = target.getY() - this.getY();
        if (dy > 4) {
            getNavigation().moveTo(target, 1.3);
            return;
        }

        if (dist > 15 && dist < 40 && canUseGlide() && random.nextFloat() < 0.4F) {
            startGliding(target);
            return;
        }

        if (dist > 12) {
            if (canDiveOn(target) && diveCooldown <= 0 && random.nextFloat() < aggression) {
                startDiveWindup();
            } else {
                getNavigation().moveTo(target, 1.4);
            }
        } else if (dist > 5) {
            if (canDiveOn(target) && diveCooldown <= 0 && random.nextFloat() < aggression * 0.3F) {
                startDiveWindup();
            } else {
                getNavigation().moveTo(target, 1.2);
            }
        } else if (dist < 2.5) {
            performStrafe(target);
        } else {
            getNavigation().moveTo(target, 1.0);
        }
    }

    private void tickRecovering(LivingEntity target) {
        restTicks--;
        getLookControl().setLookAt(target, 30F, 30F);

        Vec3 away = this.position().subtract(target.position());
        if (away.lengthSqr() < 1e-4) away = new Vec3(1, 0, 0);
        away = away.normalize().scale(3);
        Vec3 side = new Vec3(-away.z, 0, away.x).normalize().scale(2);
        Vec3 dest = this.position().add(away).add(side);
        getNavigation().moveTo(dest.x, dest.y, dest.z, 1.0);

        if (restTicks <= 0) {
            state = BossState.ENGAGING;
            comboCount = 0;
        }
    }

    private void tickRampaging(LivingEntity target) {
        getLookControl().setLookAt(target, 30F, 30F);
        double dist = distanceTo(target);

        if (dist > 10 && dist < 40 && canUseGlide() && random.nextFloat() < 0.6F) {
            startGliding(target);
            return;
        }

        if (dist > 5) {
            if (canDiveOn(target) && diveCooldown <= 0 && random.nextFloat() < 0.4F) {
                startDiveWindup();
            } else {
                getNavigation().moveTo(target, 1.6);
            }
        } else {
            getNavigation().moveTo(target, 1.3);
        }

        if (random.nextFloat() < 0.01F) spawnAdditionalMinions();
    }

    private void enterRecovering() {
        state = BossState.RECOVERING;
        restTicks = 30 + random.nextInt(40);
        comboCount = 0;
    }

    private void performStrafe(LivingEntity target) {
        Vec3 toTarget = target.position().subtract(this.position());
        if (toTarget.lengthSqr() < 1e-4) return;
        toTarget = toTarget.normalize();
        Vec3 side = new Vec3(-toTarget.z, 0, toTarget.x).normalize();
        if (random.nextBoolean()) side = side.scale(-1);
        Vec3 push = side.add(toTarget.scale(-0.5)).normalize().scale(0.6);
        this.setDeltaMovement(push.x, this.getDeltaMovement().y, push.z);
        strafeTimer = 6;
    }

    private boolean canDiveOn(LivingEntity target) {
        return AbyssNightmareFlightAI.canDiveOn(this, target);
    }

    private void roar() {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3.0F, 0.5F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SOUL,
                    this.getX(), this.getY() + 1, this.getZ(),
                    20, 1.5, 0.5, 1.5, 0.05);
        }
    }

    // ==================== 滑翔状态逻辑 ====================

    private void startGliding(LivingEntity target) {
        if (!canUseGlide()) return;

        this.magic -= GLIDE_MAGIC_COST;
        this.isGliding = true;
        this.glidingTimer = GLIDE_MAX_TICKS;
        this.navigation.stop();
        this.setNoGravity(false);
        this.setSharedFlag(7, true);

        Vec3 dir = target.position().subtract(this.position()).normalize();
        this.glidingDir = new Vec3(dir.x, 0, dir.z).normalize();
        this.setDeltaMovement(this.getDeltaMovement().add(this.glidingDir.scale(0.15D)));

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 2.0F, 0.8F);
    }

    private void updateGliding() {
        if (!isGliding) return;

        glidingTimer--;
        if (glidingTimer <= 0) {
            endGliding();
            return;
        }

        LivingEntity target = this.getTarget();
        if (target == null) {
            endGliding();
            return;
        }

        Vec3 targetDirection = target.position().subtract(this.position()).normalize();
        Vec3 targetHorizontal = new Vec3(targetDirection.x, 0, targetDirection.z).normalize();
        if (targetHorizontal.lengthSqr() > 0) {
            float targetYaw = (float) (Mth.atan2(targetDirection.z, targetDirection.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.rotLerp(6.0F, this.getYRot(), targetYaw));
        }
        float targetPitch = (float) -Math.toDegrees(Math.asin(Mth.clamp(targetDirection.y, -1.0D, 1.0D)));
        this.setYBodyRot(this.getYRot());
        this.setXRot(Mth.rotLerp(6.0F, this.getXRot(), targetPitch));
        this.glidingDir = targetHorizontal;

        if (this.level() instanceof ServerLevel sl && this.tickCount % 2 == 0) {
            sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    this.getX() - this.glidingDir.x * 1.5, this.getY() + 1.0, this.getZ() - this.glidingDir.z * 1.5,
                    5, 0.2, 0.2, 0.2, 0.05);
            sl.sendParticles(ParticleTypes.END_ROD,
                    this.getX() - this.glidingDir.x * 2.0, this.getY() + 1.0, this.getZ() - this.glidingDir.z * 2.0,
                    3, 0.1, 0.1, 0.1, 0.1);
        }

        if (this.tickCount % 10 == 0) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ELYTRA_FLYING, SoundSource.HOSTILE, 1.0F, 1.0F);
        }

        if (this.distanceTo(target) < 3.0D || this.horizontalCollision || this.verticalCollision) {
            endGliding();
        }
    }

    private void endGliding() {
        this.isGliding = false;
        this.setSharedFlag(7, false);
        this.setNoGravity(this.flightModeActive);
        this.navigation.stop();
    }

    private boolean canUseGlide() {
        return this.flightModeActive && this.magic >= GLIDE_MAGIC_COST;
    }

    private void tickMagicRegeneration() {
        if (this.isGliding || this.magic >= MAX_MAGIC) {
            this.magicRegenTicks = 0;
            return;
        }

        if (++this.magicRegenTicks >= MAGIC_REGEN_INTERVAL) {
            this.magic = Math.min(MAX_MAGIC, this.magic + 1);
            this.magicRegenTicks = 0;
        }
    }

    private void tickNearbySnowfall() {
        if (!(this.level() instanceof ServerLevel serverLevel)
                || this.tickCount % SNOWFALL_INTERVAL_TICKS != 0) {
            return;
        }

        double rangeSqr = SNOWFALL_RANGE * (double) SNOWFALL_RANGE;
        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(this) <= rangeSqr) {
                serverLevel.sendParticles(
                        player,
                        ParticleTypes.SNOWFLAKE,
                        true,
                        player.getX(),
                        player.getY() + 8.0D,
                        player.getZ(),
                        SNOWFLAKES_PER_PLAYER,
                        16.0D,
                        5.0D,
                        16.0D,
                        0.01D
                );
            }
        }
    }

    // ==================== 俯冲攻击逻辑 ====================

    private void updateDiveAttack() {
        if (diveCooldown > 0) diveCooldown--;

        if (diveLanding > 0) {
            diveLanding--;
            this.getNavigation().stop();
            this.setDeltaMovement(0, Math.min(this.getDeltaMovement().y, 0), 0);
            return;
        }

        if (diveWindup > 0) {
            diveWindup--;
            LivingEntity target = this.getTarget();
            if (target != null) {
                this.getNavigation().stop();
                Vec3 targetPos = new Vec3(target.getX(), target.getY() + DIVE_MAX_HEIGHT, target.getZ());
                Vec3 dir = targetPos.subtract(this.position()).scale(0.15D);
                this.setDeltaMovement(dir);
            }
            if (this.level() instanceof ServerLevel sl && this.tickCount % 2 == 0) {
                sl.sendParticles(ParticleTypes.END_ROD,
                        this.getX(), this.getY() - 0.5, this.getZ(),
                        4, 0.3, 0.3, 0.3, 0.05);
            }
            if (diveWindup == 0) startDive();
            return;
        }

        if (isDiving) { tickDive(); }
    }

    private void startDiveWindup() {
        diveWindup = DIVE_WINDUP_TICKS;
        LivingEntity target = this.getTarget();
        if (target != null) this.setDeltaMovement(0, 0.15D, 0);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2.0F, 0.6F);
    }

    private void startDive() {
        LivingEntity target = this.getTarget();
        if (target == null) {
            isDiving = false;
            diveCooldown = DIVE_COOLDOWN_TICKS / 2;
            return;
        }
        isDiving = true;
        diveTickCounter = 0;
        diveDirection = target.position().subtract(this.position()).normalize();

        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        float yaw = (float) (Mth.atan2(dz, dx) * (180F / Math.PI)) - 90F;
        this.setYRot(yaw);
        this.setYBodyRot(yaw);

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 2.0F, 0.8F);
    }

    private void tickDive() {
        if (diveDirection == null) { isDiving = false; return; }
        this.setDeltaMovement(diveDirection.scale(DIVE_SPEED));

        LivingEntity target = this.getTarget();
        if (target != null && this.distanceTo(target) < 2.0D) { onDiveHit(target); return; }

        BlockPos below = this.blockPosition().below();
        boolean landed = !this.level().getBlockState(below).isAir()
                && this.getY() - Math.floor(this.getY()) < 0.3;
        if (landed) { onDiveLand(); return; }

        if (++diveTickCounter > DIVE_MAX_TICKS) endDive(0);
    }

    private void onDiveHit(LivingEntity target) {
        // 同化状态下，降低俯冲伤害（避免直接秒杀，让玩家能撑到同化进度条满）
        float damageMult = (state == BossState.ASSIMILATING) ? 0.2F : 2.5F;
        float damage = AbyssNightmarePhaseAI.getPhase(this) == AbyssNightmarePhaseAI.Phase.NIGHTMARE_DESCENT
                ? 10.0F : (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * damageMult;

        target.hurt(this.damageSources().mobAttack(this), damage);

        Vec3 knockback = target.position().subtract(this.position()).normalize().scale(1.0D);
        target.setDeltaMovement(target.getDeltaMovement().add(knockback.x, 0.3D, knockback.z));
        target.hurtMarked = true;

        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 0.5, target.getZ(),
                    3, 0.2, 0.2, 0.2, 0.05);
            sl.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 0.5, target.getZ(),
                    20, 0.5, 0.5, 0.5, 0.2);
        }
        this.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.5F);

        onDiveLand();
    }

    private void onDiveLand() {
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY(), this.getZ(),
                    1, 0.5, 0.1, 0.5, 0);
            sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                    this.getX(), this.getY() + 0.1, this.getZ(),
                    30, 1.5, 0.3, 1.5, 0.2);
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.4F);

        for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(4.0D))) {
            if (p.isSpectator() || p.isCreative()) continue;
            Vec3 push = p.position().subtract(this.position()).normalize().scale(1.5D);
            p.setDeltaMovement(p.getDeltaMovement().add(push.x, 0.4D, push.z));
            p.hurtMarked = true;
        }

        endDive(DIVE_LANDING_TICKS);
    }

    private void endDive(int landingTicks) {
        isDiving = false;
        diveDirection = null;
        diveTickCounter = 0;
        diveLanding = landingTicks;
        diveCooldown = DIVE_COOLDOWN_TICKS;
    }

    // ==================== 飞行控制 ====================

    private void clampFlightHeight() {
        if (!flightModeActive) return;
        if (isDiving || isGliding || diveWindup > 0 || diveLanding > 0
                || isFinalAttackActive() || isShadowStrikeActive()) return;

        LivingEntity target = this.getTarget();
        if (target == null) return;

        double currentY = this.getY();
        double targetY = target.getY();
        double maxY = targetY + MAX_FLIGHT_HEIGHT_ABOVE_TARGET;

        Vec3 v = this.getDeltaMovement();

        if (currentY > maxY) {
            this.setDeltaMovement(v.x, Math.min(v.y, 0), v.z);
            return;
        }

        if (currentY > targetY + 5.0D) {
            if (v.y > 0) {
                this.setDeltaMovement(v.x, 0, v.z);
            }
        }
    }

    private void tickMinionMovement() {
        LivingEntity p = null;
        if (dadEntity instanceof AbyssNightmareDragonBeastBossEntity boss && boss.getTarget() != null) {
            p = boss.getTarget();
        }
        if (p == null) {
            Player player = level().getNearestPlayer(this, MINION_FOLLOW_RANGE);
            if (player != null && !player.isSpectator() && !player.isCreative()) p = player;
        }

        if (p == null) { this.getNavigation().stop(); return; }

        float yaw = getYawTowards(this.position(), p.position());
        this.setYBodyRot(yaw);
        this.setYRot(yaw);
        this.getLookControl().setLookAt(p, 30.0F, 30.0F);

        double dist = this.distanceTo(p);
        if (dist > maxDist) this.getNavigation().moveTo(p, 1.0D);
        else this.getNavigation().stop();
    }

    private void updateFlightMode() {
        if (isDiving || isGliding || diveWindup > 0 || diveLanding > 0
                || isFinalAttackActive() || isShadowStrikeActive()) return;

        if (pendingGroundMode) {
            if (this.getY() - groundLevelBelow() <= MIN_HEIGHT_FOR_GROUND_SWITCH) {
                pendingGroundMode = false;
                applyFlightModeImmediate(false);
            }
            return;
        }

        boolean shouldFly = shouldUseFlight();
        if (shouldFly != flightModeActive) applyFlightMode(shouldFly);
    }

    private boolean shouldUseFlight() {
        return AbyssNightmareFlightAI.shouldUseFlight(this);
    }

    private void applyFlightMode(boolean fly) {
        if (fly) {
            applyFlightModeImmediate(true);
        } else {
            if (this.getY() - groundLevelBelow() > MIN_HEIGHT_FOR_GROUND_SWITCH) {
                this.flightModeActive = false;
                this.pendingGroundMode = true;
                this.moveControl = new FlyingMoveControl(this, 20, false);
                this.setNoGravity(false);
                this.setChangedEntityFlag(ChangedEntity.FLAG_IS_FLYING, false);
            } else {
                applyFlightModeImmediate(false);
            }
        }
    }

    private void applyFlightModeImmediate(boolean fly) {
        this.flightModeActive = fly;
        this.pendingGroundMode = false;
        this.navigation.stop();

        if (fly) {
            FlyingPathNavigation nav = new FlyingPathNavigation(this, this.level());
            nav.setCanFloat(true);
            nav.setCanOpenDoors(false);
            this.navigation = nav;
            this.moveControl = new FlyingMoveControl(this, 10, true);
            this.setNoGravity(true);
            this.setChangedEntityFlag(ChangedEntity.FLAG_IS_FLYING, true);
        } else {
            this.navigation = this.groundNavigation;
            this.moveControl = this.groundMoveControl;
            this.setNoGravity(false);
            this.setChangedEntityFlag(ChangedEntity.FLAG_IS_FLYING, false);
        }
    }

    private double groundLevelBelow() {
        BlockPos.MutableBlockPos p = this.blockPosition().mutable();
        for (int i = 0; i < 32; i++) {
            if (!level().getBlockState(p).isAir()) return p.getY() + 1.0D;
            p.move(0, -1, 0);
        }
        return this.getY();
    }

    private void createOtherEntity() {
        if (level().isClientSide()) return;
        int remain = MAX_MINION_COUNT - otherEntities.size();
        if (remain <= 0) return;
        doSpawnMinions(remain);
    }

    private void spawnAdditionalMinions() {
        if (level().isClientSide()) return;
        int remain = MAX_MINION_COUNT - otherEntities.size();
        if (remain <= 0) return;
        int count = Math.min(Mth.nextInt(this.getRandom(), 1, remain), remain);
        doSpawnMinions(count);
    }

    private void doSpawnMinions(int targetCount) {
        if (level().isClientSide()) return;
        otherEntities.removeIf(e -> !e.isAlive() || e.isRemoved());
        targetCount = Math.min(targetCount, MAX_MINION_COUNT - otherEntities.size());
        if (targetCount <= 0) return;

        EntityType<?> minionType = ChangedCreatureModEntities.ABYSS_NIGHT_MARE_DRAGON_BEAST_BOSS.get();
        final int radius = 10;

        BlockPos bossPos = this.blockPosition();
        Vec3 bossCenter = this.position();
        LivingEntity tgt = this.getTarget();
        boolean needGround = tgt != null && tgt.onGround();

        List<BlockPos> candidates = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    cursor.set(bossPos.getX() + dx, bossPos.getY() + dy, bossPos.getZ() + dz);
                    if (!level().isEmptyBlock(cursor)) continue;
                    if (!level().isEmptyBlock(cursor.above())) continue;
                    if (needGround && level().getBlockState(cursor.below()).isAir()) continue;
                    candidates.add(cursor.immutable());
                }
            }
        }
        if (candidates.isEmpty()) return;

        candidates.sort(Comparator
                .comparingDouble((BlockPos p) -> Math.abs((p.getY() + 0.5D) - bossCenter.y))
                .thenComparingDouble(p -> p.distToCenterSqr(bossCenter)));

        int poolSize = Math.min(candidates.size(), Math.max(targetCount * 4, 40));
        List<BlockPos> pool = new ArrayList<>(candidates.subList(0, poolSize));
        for (int i = pool.size() - 1; i > 0; i--) {
            Collections.swap(pool, i, this.getRandom().nextInt(i + 1));
        }

        int placed = 0;
        for (BlockPos pos : pool) {
            if (placed >= targetCount) break;
            if (trySpawnMinion(minionType, pos)) placed++;
        }
        if (placed < targetCount) {
            Set<BlockPos> tried = new HashSet<>(pool);
            for (BlockPos pos : candidates) {
                if (placed >= targetCount) break;
                if (!tried.add(pos)) continue;
                if (trySpawnMinion(minionType, pos)) placed++;
            }
        }
    }

    private boolean trySpawnMinion(EntityType<?> minionType, BlockPos pos) {
        Entity created = minionType.create(this.level());
        if (!(created instanceof AbyssNightmareDragonBeastBossEntity minion)) {
            if (created != null) created.discard();
            return false;
        }

        Vec3 spawn = Vec3.atBottomCenterOf(pos);
        minion.moveTo(spawn.x, spawn.y, spawn.z, this.getYRot(), 0.0F);
        minion.setMain(false);
        minion.setHealth(2.0F);
        minion.xpReward = 0;
        minion.dadEntity = this;
        minion.maxDist = 3.0D + random.nextDouble() * 3.0D;
        minion.applyFlightModeImmediate(this.flightModeActive);

        if (!level().noCollision(minion)) { minion.discard(); return false; }

        level().addFreshEntity(minion);
        otherEntities.add(minion);
        return true;
    }

    private float getYawTowards(Vec3 from, Vec3 to) {
        double dx = to.x - from.x;
        double dz = to.z - from.z;
        return (float) (Mth.atan2(-dx, dz) * (180F / Math.PI));
    }

    public void CheckobsidianBreak() {
        if (this.getHealth() > this.getMaxHealth() * 0.95) return;

        LivingEntity target = this.getTarget();
        if (target == null || !target.onGround()) return;

        this.teleportTo(target.getX(), target.getY() + 1.0D, target.getZ());

        Level level = this.level();
        BlockPos centerPos = this.blockPosition();

        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                BlockPos checkPos = centerPos.offset(x, 0, z);
                BlockState blockState = level.getBlockState(checkPos);

                if (blockState.is(Blocks.OBSIDIAN) && !level.isClientSide) {
                    Block block = blockState.getBlock();
                    List<ItemStack> drops = Block.getDrops(blockState, (ServerLevel) level, checkPos, null);

                    level.setBlock(checkPos, Blocks.AIR.defaultBlockState(), 3);
                    for (ItemStack drop : drops) Block.popResource(level, checkPos, drop);

                    if (level instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.EXPLOSION,
                                checkPos.getX() + 0.5, checkPos.getY() + 0.5, checkPos.getZ() + 0.5,
                                10, 0.2, 0.2, 0.2, 0.1);
                    }
                    level.playSound(null, checkPos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            }
        }
    }
}