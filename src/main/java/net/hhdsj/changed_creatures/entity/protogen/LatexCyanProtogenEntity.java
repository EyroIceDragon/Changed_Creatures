package net.hhdsj.changed_creatures.entity.protogen;

import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class LatexCyanProtogenEntity extends ChangedEntity {
    private static final String TAG_IS_SIT = "isSit";
    private static final EntityDataAccessor<Boolean> DATA_IS_SIT =
            SynchedEntityData.defineId(LatexCyanProtogenEntity.class, EntityDataSerializers.BOOLEAN);

    public LatexCyanProtogenEntity(EntityType<? extends ChangedEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_IS_SIT, true);
    }

    @Override
    public TransfurMode getTransfurMode() {
        return TransfurMode.ABSORPTION;
    }

    public Color3 getTransfurColor(TransfurCause cause) {
        return Color3.getColor("#ffffff");
    }

    public boolean getSit() { return this.entityData.get(DATA_IS_SIT); }

    public void setSit(boolean b) {
        this.entityData.set(DATA_IS_SIT, b);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean(TAG_IS_SIT, this.getSit());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setSit(!tag.contains(TAG_IS_SIT) || tag.getBoolean(TAG_IS_SIT));
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new SitGoal(this));
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity target) {
        if (target instanceof Player player) {
            ProcessTransfur.setPlayerTransfurVariant(player,this.getTransfurVariant(LatexAssimilationDecision.Method.ABSORPTION),TransfurCause.FACE_HAZARD);
            this.setTarget(null);
            return false;
        }
        super.doHurtTarget(target);
        return true;
    }

    @Override
    public void variantTick(Level level) {
        super.variantTick(level);

        if (level.isClientSide) return;
        if (EntityUtil.maybeGetUnderlying(this) instanceof Player) return;

        if (this.tickCount % 5 == 0 && this.getTarget() == null) {
            List<Player> players = this.level().getEntitiesOfClass(
                    Player.class, this.getBoundingBox().inflate(3.0D));

            Player nearest = null;
            double nearestDistSq = 9.0D; // 3 格内
            for (Player p : players) {
                if (p.isSpectator() || p.isCreative()) continue;
                if (ProcessTransfur.isPlayerTransfurred(p)) continue;
                double d = this.distanceToSqr(p);
                if (d <= nearestDistSq) {
                    nearestDistSq = d;
                    nearest = p;
                }
            }

            if (nearest != null) {
                if (this.getSit()) this.setSit(false);
                this.setTarget(nearest);
            } else {
                LivingEntity current = this.getTarget();
                if (current != null && (current.distanceToSqr(this) > 9.0D || !current.isAlive())) {
                    this.setTarget(null);
                }
            }
        }
    }
}