package net.hhdsj.changed_creatures.entity;

import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.OptionalInt;

public class AbyssNightmareCrystal extends LivingEntity {
    private static final EntityDataAccessor<OptionalInt> DATA_DAD_ID =
            SynchedEntityData.defineId(AbyssNightmareCrystal.class, EntityDataSerializers.OPTIONAL_UNSIGNED_INT);

    private static final int HEAL_INTERVAL_TICKS = 30;   // 每 1.5 秒回 1 点
    private static final double MAX_HEAL_DISTANCE = 15.0D;
    private static final double BEAM_STEP = 0.5D;
    private static final DustParticleOptions HEAL_BEAM =
            new DustParticleOptions(new Vector3f(0.0F, 0.72F, 1.0F), 0.65F);

    public ChangedEntity dadEntity = null;
    private int time = 0;

    public AbyssNightmareCrystal(EntityType<? extends AbyssNightmareCrystal> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;   // 不参与碰撞
    }

    // ============ 同步 ============
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_DAD_ID, OptionalInt.empty());
    }

    public void setDad(@Nullable ChangedEntity dad) {
        this.dadEntity = dad;
        this.entityData.set(DATA_DAD_ID,
                dad == null ? OptionalInt.empty() : OptionalInt.of(dad.getId()));
    }

    public @Nullable ChangedEntity getDad() {
        if (!this.level().isClientSide) return this.dadEntity;
        OptionalInt id = this.entityData.get(DATA_DAD_ID);
        if (id.isEmpty()) return null;
        Entity e = this.level().getEntity(id.getAsInt());
        return e instanceof ChangedEntity c ? c : null;
    }

    // ============ 装备占位 ============
    @Override
    public @NotNull Iterable<ItemStack> getArmorSlots() {
        return Collections.singleton(ItemStack.EMPTY);
    }

    @Override
    public @NotNull ItemStack getItemBySlot(@NotNull EquipmentSlot slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(@NotNull EquipmentSlot slot, @NotNull ItemStack stack) { }

    @Override
    public @NotNull HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    // ============ 受击 ============
    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (this.level().isClientSide()) return false;
        if (this.isInvulnerableTo(source)) return false;
        this.setHealth(0);
        this.die(source);
        return true;
    }

    // ============ 属性（static，供 EntityAttributeCreationEvent 引用） ============
    public static AttributeSupplier createAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 1.0D)
                .build();
    }

    // ============ Tick ============
    @Override
    public void tick() {
        super.tick();   // 必需：tickCount、基础状态更新

        ChangedEntity dad = getDad();
        if (dad == null || !dad.isAlive()) {
            if (!this.level().isClientSide()) this.discard();
            return;
        }

        double dist = this.position().distanceTo(dad.position());

        // 粒子渲染：只在服务端判断距离，客户端渲染由 ServerLevel.sendParticles 自动广播
        if (this.level() instanceof ServerLevel serverLevel) {
            if (dist > MAX_HEAL_DISTANCE) {
                // 距离太远：先不画线也不回血，但保留实体（等父实体靠近）
                return;
            }

            // 每 3 tick 画一次回血线
            if (this.tickCount % 3 == 0) {
                drawBeam(serverLevel, dad);
            }

            // 回血计时
            time++;
            if (time >= HEAL_INTERVAL_TICKS) {
                time = 0;
                dad.setHealth(dad.getHealth() + 1F);
            }
        }
    }

    /** 从水晶到父实体画一条粒子线（类似末影水晶 → 末影龙）。 */
    private void drawBeam(ServerLevel level, ChangedEntity dad) {
        Vec3 start = this.position().add(0, this.getBbHeight() * 0.5D, 0);  // 水晶中心
        Vec3 end   = dad.position().add(0, dad.getBbHeight() * 0.5D, 0);     // 父实体中心

        double dist = start.distanceTo(end);
        if (dist <= 1.0E-4D) return;

        for (double t = 0; t <= dist; t += BEAM_STEP) {
            double factor = t / dist;
            double px = start.x + (end.x - start.x) * factor;
            double py = start.y + (end.y - start.y) * factor;
            double pz = start.z + (end.z - start.z) * factor;
            level.sendParticles(HEAL_BEAM,
                    px, py, pz, 1, 0, 0, 0, 0);
        }
    }
}