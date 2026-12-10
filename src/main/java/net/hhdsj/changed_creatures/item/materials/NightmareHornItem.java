package net.hhdsj.changed_creatures.item.materials;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.jetbrains.annotations.NotNull;

public class NightmareHornItem extends Item {
    private static final int ROAR_COOLDOWN_TICKS = 20 * 60;
    private static final int EFFECT_DURATION_TICKS = 100;
    private static final double ROAR_RADIUS = 8.0D;

    public NightmareHornItem() {
        super(new Item.Properties().stacksTo(1).fireResistant());
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(
            @NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            for (LivingEntity target : serverLevel.getEntitiesOfClass(
                    LivingEntity.class, player.getBoundingBox().inflate(ROAR_RADIUS),
                    entity -> entity != player && entity.isAlive()
                            && entity.distanceToSqr(player) <= ROAR_RADIUS * ROAR_RADIUS)) {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, EFFECT_DURATION_TICKS, 1));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, EFFECT_DURATION_TICKS, 1));
            }
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL,
                    SoundSource.PLAYERS, 1.5F, 0.8F);
            player.getCooldowns().addCooldown(this, ROAR_COOLDOWN_TICKS);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
