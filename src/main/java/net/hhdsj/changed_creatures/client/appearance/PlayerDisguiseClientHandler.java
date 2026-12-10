package net.hhdsj.changed_creatures.client.appearance;

import com.mojang.blaze3d.vertex.PoseStack;
import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.event.client.ClientSetupHandler;
import net.hhdsj.changed_creatures.mixin.Player.DisguiseEntityAccessor;
import net.hhdsj.changed_creatures.mixin.Player.DisguiseLivingEntityAccessor;
import net.hhdsj.changed_creatures.network.ChangedCreaturesModVariables;
import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.ltxprogrammer.changed.client.FormRenderHandler;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.beast.LatexHuman;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedParticles;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ChangedCreature.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlayerDisguiseClientHandler {
    private static final Map<UUID, ProxyEntry> HUMAN_PROXIES = new HashMap<>();

    private PlayerDisguiseClientHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        AbstractClientPlayer player = (AbstractClientPlayer) event.getEntity();
        if (event.isCanceled() || player.isRemoved() || player.isSpectator() || player.isInvisible()) return;
        if (ProcessTransfur.getPlayerTransfurVariant(player) == null) return;

        AppearancePreview.Settings appearance = AppearancePreview.get(player);
        if (!appearance.humanDisguiseEnabled()) return;

        UUID targetUUID = appearance.disguiseTargetUUID() == null
                ? player.getUUID() : appearance.disguiseTargetUUID();
        LatexHuman human = getProxy(player, targetUUID);
        if (human == null) return;

        updateProxy(player, human);
        event.setCanceled(true);
        FormRenderHandler.renderLiving(human, event.getPoseStack(), event.getMultiBufferSource(),
                event.getPackedLight(), event.getPartialTick());
    }

        public static boolean renderDisguisedHand(PlayerRenderer renderer, PoseStack poseStack,
                              net.minecraft.client.renderer.MultiBufferSource buffer,
                              int packedLight, AbstractClientPlayer player,
                              net.minecraft.client.model.geom.ModelPart arm) {
        if (player != Minecraft.getInstance().getCameraEntity()
            || ProcessTransfur.getPlayerTransfurVariant(player) == null) return false;
        AppearancePreview.Settings appearance = AppearancePreview.get(player);
        if (!appearance.humanDisguiseEnabled()) return false;

        UUID targetUUID = appearance.disguiseTargetUUID() == null
            ? player.getUUID() : appearance.disguiseTargetUUID();
        LatexHuman human = getProxy(player, targetUUID);
        if (human == null) return false;
        updateProxy(player, human);

        HumanoidArm hand = renderer.getModel().rightArm != arm ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
        FormRenderHandler.renderHand(human, hand, arm.storePose(), poseStack, buffer, packedLight,
            Minecraft.getInstance().getDeltaFrameTime());
        return true;
        }

    @SubscribeEvent
    public static void onRenderNameTag(RenderNameTagEvent event) {
        Player player = null;
        if (event.getEntity() instanceof Player target) {
            player = target;
        } else if (event.getEntity() instanceof ChangedEntity changed) {
            player = changed.getUnderlyingPlayer();
        }

        if (player == null) return;
        ChangedCreaturesModVariables.PlayerVariables data = PlayerDataGetHelper.get(player);
        if (data.Hide_Player_Name) event.setResult(Event.Result.DENY);
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        HUMAN_PROXIES.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().level == null) return;
        for (AbstractClientPlayer player : Minecraft.getInstance().level.players().stream()
                .filter(Objects::nonNull)
                .toList()) {
            if (player.tickCount % 30 != 0 || player.isInvisible()
                    || ProcessTransfur.getPlayerTransfurVariant(player) == null
                    || !AppearancePreview.get(player).humanDisguiseEnabled()) continue;
            Vec3 color_vec3 = ClientSetupHandler.getChangedModColor(ProcessTransfur.getPlayerTransfurVariant(player).getParent());
            Vec3 position = player.position().add(
                    (player.getRandom().nextDouble() - 0.3D) * 0.55D,
                    0.35D + player.getRandom().nextDouble() * 1.0D,
                    (player.getRandom().nextDouble() - 0.3D) * 0.55D);
            Minecraft.getInstance().level.addParticle(
                    ChangedParticles.drippingLatex(new Color3((float) color_vec3.x, (float) color_vec3.y, (float) color_vec3.z)),
                    position.x, position.y, position.z,
                    (player.getRandom().nextDouble() - 0.3D) * 0.025D,
                    -0.005D,
                    (player.getRandom().nextDouble() - 0.3D) * 0.025D);
        }
    }

    private static LatexHuman getProxy(AbstractClientPlayer player, UUID targetUUID) {
        ProxyEntry entry = HUMAN_PROXIES.get(player.getUUID());
        if (entry != null && entry.targetUUID.equals(targetUUID) && entry.human.level() == player.level()) {
            return entry.human;
        }

        LatexHuman human = ChangedEntities.LATEX_HUMAN.get().create(player.level());
        if (human == null) return null;
        human.setRepresentPlayer(targetUUID);
        human.setUnderlyingPlayer(player);
        human.setNoAi(true);
        HUMAN_PROXIES.put(player.getUUID(), new ProxyEntry(targetUUID, human));
        return human;
    }

    private static void updateProxy(AbstractClientPlayer player, LatexHuman human) {
        human.setPos(player.getX(), player.getY(), player.getZ());
        human.xo = player.xo;
        human.yo = player.yo;
        human.zo = player.zo;
        human.setYRot(player.getYRot());
        human.yRotO = player.yRotO;
        human.setXRot(player.getXRot());
        human.xRotO = player.xRotO;
        human.yBodyRot = player.yBodyRot;
        human.yBodyRotO = player.yBodyRotO;
        human.yHeadRot = player.yHeadRot;
        human.yHeadRotO = player.yHeadRotO;
        human.setPose(player.getPose());
        human.setSprinting(player.isSprinting());
        human.setSwimming(player.isSwimming());
        human.setShiftKeyDown(player.isShiftKeyDown());
        human.setOnGround(player.onGround());
        human.setDeltaMovement(player.getDeltaMovement());
        human.tickCount = player.tickCount;
        ProxyEntry entry = HUMAN_PROXIES.get(player.getUUID());
        if (entry != null && entry.human == human && entry.lastAnimationTick != player.tickCount) {
            human.walkAnimation.update(player.walkAnimation.speed(), 1.0F);
            entry.lastAnimationTick = player.tickCount;
        }
        human.swinging = player.swinging;
        human.swingTime = player.swingTime;
        human.swingingArm = player.swingingArm;
        human.attackAnim = player.attackAnim;
        human.oAttackAnim = player.oAttackAnim;
        human.hurtTime = player.hurtTime;
        human.hurtDuration = player.hurtDuration;
        human.deathTime = player.deathTime;
        DisguiseLivingEntityAccessor livingAccessor = (DisguiseLivingEntityAccessor) (Object) human;
        livingAccessor.changedCreatures$setSwimAmount(player.getSwimAmount(1.0F));
        livingAccessor.changedCreatures$setSwimAmountOld(player.getSwimAmount(0.0F));
        livingAccessor.changedCreatures$setFallFlyTicks(player.getFallFlyingTicks());
        ((DisguiseEntityAccessor) (Object) human).changedCreatures$setSharedFlag(7, player.isFallFlying());
        human.flyAmount = player.getAbilities().flying ? 1.0F : 0.0F;
        human.flyAmountO = human.flyAmount;
        human.setSwimming(player.isSwimming());
        copySlot(player, human, EquipmentSlot.MAINHAND);
        copySlot(player, human, EquipmentSlot.OFFHAND);
        copySlot(player, human, EquipmentSlot.HEAD);
        copySlot(player, human, EquipmentSlot.CHEST);
        copySlot(player, human, EquipmentSlot.LEGS);
        copySlot(player, human, EquipmentSlot.FEET);
        if (player.isUsingItem()) {
            if (!human.isUsingItem() || human.getUsedItemHand() != player.getUsedItemHand()) {
                human.startUsingItem(player.getUsedItemHand());
            }
            livingAccessor.changedCreatures$setUseItemRemaining(player.getUseItemRemainingTicks());
        } else if (human.isUsingItem()) {
            human.stopUsingItem();
        }
    }

    private static void copySlot(Player source, LatexHuman target, EquipmentSlot slot) {
        ItemStack stack = source.getItemBySlot(slot);
        target.setItemSlot(slot, stack.isEmpty() ? ItemStack.EMPTY : stack.copy());
    }

    private static final class ProxyEntry {
        private final UUID targetUUID;
        private final LatexHuman human;
        private int lastAnimationTick = Integer.MIN_VALUE;

        private ProxyEntry(UUID targetUUID, LatexHuman human) {
            this.targetUUID = targetUUID;
            this.human = human;
        }
    }
}