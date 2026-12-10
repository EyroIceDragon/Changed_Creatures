package net.hhdsj.changed_creatures.entity.dragon.boss;

import net.hhdsj.changed_creatures.entity.dragon.boss.ai.AbyssNightmareIdleAI;
import net.ltxprogrammer.changed.entity.HairStyle;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.beast.AbstractFlyingCapableEntity;
import net.ltxprogrammer.changed.entity.beast.WingedEntity;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class AbyssNightmareDragonBeastEntity extends AbstractFlyingCapableEntity implements AbyssNightmareIdleAction, WingedEntity {
    private static final EntityDataAccessor<Byte> DATA_IDLE_ACTION =
            SynchedEntityData.defineId(AbyssNightmareDragonBeastEntity.class, EntityDataSerializers.BYTE);

    private int idleActionTicks;
    private int idleCooldown = 80;

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_IDLE_ACTION, (byte) IdleAction.NONE.ordinal());
    }

    @Override
    public IdleAction getIdleAction() {
        int index = this.entityData.get(DATA_IDLE_ACTION);
        IdleAction[] actions = IdleAction.values();
        return index >= 0 && index < actions.length ? actions[index] : IdleAction.NONE;
    }

    private void setIdleAction(IdleAction action) {
        this.entityData.set(DATA_IDLE_ACTION, (byte) action.ordinal());
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            AbyssNightmareIdleAI.State state = AbyssNightmareIdleAI.tick(
                    this, getIdleAction(), this.idleActionTicks, this.idleCooldown, true);
            this.setIdleAction(state.action());
            this.idleActionTicks = state.actionTicks();
            this.idleCooldown = state.cooldown();
        }
    }

    @Override
    protected void setAttributes(AttributeMap attributes) {
        super.setAttributes(attributes);
        Objects.requireNonNull(attributes.getInstance(Attributes.MOVEMENT_SPEED)).setBaseValue(1.2);
        Objects.requireNonNull(attributes.getInstance(ForgeMod.SWIM_SPEED.get())).setBaseValue(0.98);
        Objects.requireNonNull(attributes.getInstance(Attributes.MAX_HEALTH)).setBaseValue(40.0);
    }

    @Override
    public TransfurMode getTransfurMode() {
        return TransfurMode.REPLICATION;
    }

    @Override
    public HairStyle getDefaultHairStyle() {
        return HairStyle.SHORT_MESSY.get();
    }

    public Color3 getTransfurColor(TransfurCause cause) {
        return Color3.getColor("#00c1ff");
    }

    public AbyssNightmareDragonBeastEntity(EntityType<? extends AbyssNightmareDragonBeastEntity> p_19870_, Level p_19871_) {
        super(p_19870_, p_19871_);
    }

    @Override
    public int getTicksRequiredToFreeze() {
        return 480;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }
    /**
     * 使实体免疫火焰伤害（基本方法）
     */
    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        // 如果是火焰伤害，则免疫
        if (source.is(DamageTypes.IN_FIRE))
            return false;
        if (source.is(DamageTypes.HOT_FLOOR))
            return false;
        // 调用父类方法处理其他伤害类型
        return super.hurt(source, amount);
    }

    public static void init() {
    }

    @Override
    public WingDesign getWingDesign() {
        return WingDesign.WEBBED_DARK;
    }
}