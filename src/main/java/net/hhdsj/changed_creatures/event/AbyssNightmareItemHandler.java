package net.hhdsj.changed_creatures.event;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.init.ChangedCreatureModDamageTypes;
import net.hhdsj.changed_creatures.init.ChangedCreatureModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedCreature.MODID)
public final class AbyssNightmareItemHandler {
    private AbyssNightmareItemHandler() {
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (event.getSource().is(ChangedCreatureModDamageTypes.ABYSS_SHADOW)
                && entity.getItemBySlot(EquipmentSlot.CHEST)
                .is(ChangedCreatureModItems.SHADOW_DRAGON_SCALE_CHESTPLATE.get())) {
            event.setAmount(event.getAmount() * 0.7F);
        }

        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof LivingEntity livingAttacker
                && (livingAttacker.getMainHandItem().is(ChangedCreatureModItems.NIGHTMARE_HORN.get())
                || livingAttacker.getOffhandItem().is(ChangedCreatureModItems.NIGHTMARE_HORN.get()))) {
            entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0));
        }
    }

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEntity().getItemBySlot(EquipmentSlot.HEAD)
                .is(ChangedCreatureModItems.NIGHTMARE_HORN_HELMET.get())
                && (event.getEffectInstance().getEffect() == MobEffects.BLINDNESS
                || event.getEffectInstance().getEffect() == MobEffects.DARKNESS)) {
            event.setResult(MobEffectEvent.Applicable.Result.DENY);
        }
    }
}
