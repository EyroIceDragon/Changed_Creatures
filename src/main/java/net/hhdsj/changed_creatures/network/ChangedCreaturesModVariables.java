package net.hhdsj.changed_creatures.network;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.network.packets.PlayerVariablesSyncMessage;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class ChangedCreaturesModVariables {

	public static double _Progress = 0;

	@SubscribeEvent
	public static void init(RegisterCapabilitiesEvent event) {
		event.register(PlayerVariables.class);
	}

	public static final Capability<PlayerVariables> PLAYER_VARIABLES_CAPABILITY =
			CapabilityManager.get(new CapabilityToken<PlayerVariables>() {});

	public static class PlayerVariables {
		public long Player_Infection_tick = 0;
		public Float Crystal_Jelly_Infection_Progress = 0f;
		public boolean Crystal_Jelly_Infection = false;
		public boolean Player_Is_Infection = false;
		public boolean Player_Can_Fly = false;
		public boolean Player_Can_Gliding = false;
		public boolean Player_Is_Fly = false;
		public String Latex_Contamination = "";
		public boolean Wings_Visible = false;
		public boolean Wings_Visibility_Customized = false;
		public int Wings_Style = 0;
		public boolean Wings_Color_Customized = false;
		public int Wings_Red = 255;
		public int Wings_Green = 255;
		public int Wings_Blue = 255;
		public boolean Tail_Visible = true;
		public int Tail_Red = 255;
		public int Tail_Green = 255;
		public int Tail_Blue = 255;
		public boolean Human_Disguise_Enabled = false;
		public boolean Hide_Player_Name = false;
		public UUID Disguise_Target_UUID = null;

		public void syncPlayerVariables(Entity entity) {
			if (entity instanceof ServerPlayer serverPlayer) {
				ChangedCreature.PACKETS.getPacketHandler().send(
						PacketDistributor.TRACKING_ENTITY.with(() -> serverPlayer),
						new PlayerVariablesSyncMessage(this, serverPlayer.getUUID()));

				ChangedCreature.PACKETS.getPacketHandler().send(
						PacketDistributor.PLAYER.with(() -> serverPlayer),
						new PlayerVariablesSyncMessage(this, serverPlayer.getUUID()));

			}
		}
		public Tag writeNBT() {
			CompoundTag nbt = new CompoundTag();
			nbt.putLong("Player_Infection_tick", Player_Infection_tick);
			nbt.putBoolean("Player_Is_Infection", Player_Is_Infection);
			nbt.putFloat("Crystal_Jelly_Infection_Progress", Crystal_Jelly_Infection_Progress);
			nbt.putBoolean("Crystal_Jelly_Infection", Crystal_Jelly_Infection);
			nbt.putBoolean("can_fly", Player_Can_Fly);
			nbt.putBoolean("can_gliding", Player_Can_Gliding);
			nbt.putBoolean("is_fly", Player_Is_Fly);
			nbt.putString("latex_contamination", Latex_Contamination);
			nbt.putBoolean("wings_visible", Wings_Visible);
			nbt.putBoolean("wings_visibility_customized", Wings_Visibility_Customized);
			nbt.putInt("wings_style", Wings_Style);
			nbt.putBoolean("wings_color_customized", Wings_Color_Customized);
			nbt.putInt("wings_red", Wings_Red);
			nbt.putInt("wings_green", Wings_Green);
			nbt.putInt("wings_blue", Wings_Blue);
			nbt.putBoolean("tail_visible", Tail_Visible);
			nbt.putInt("tail_red", Tail_Red);
			nbt.putInt("tail_green", Tail_Green);
			nbt.putInt("tail_blue", Tail_Blue);
			nbt.putBoolean("human_disguise_enabled", Human_Disguise_Enabled);
			nbt.putBoolean("hide_player_name", Hide_Player_Name);
			if (Disguise_Target_UUID != null) nbt.putUUID("disguise_target_uuid", Disguise_Target_UUID);
			//
			return nbt;
		}

		public void readNBT(Tag Tag) {
			CompoundTag nbt = (CompoundTag) Tag;
			Player_Infection_tick = nbt.getLong("Player_Infection_tick");
			Player_Is_Infection = nbt.getBoolean("Player_Is_Infection");
			Crystal_Jelly_Infection_Progress = nbt.getFloat("Crystal_Jelly_Infection_Progress");
			Crystal_Jelly_Infection = nbt.getBoolean("Crystal_Jelly_Infection");
			Player_Can_Fly = nbt.getBoolean("can_fly");
			Player_Can_Gliding = nbt.getBoolean("can_gliding");
			Player_Is_Fly = nbt.getBoolean("is_fly");
			Latex_Contamination = nbt.getString("latex_contamination");
			Wings_Visible = nbt.contains("wings_visible", Tag.TAG_BYTE)
					? nbt.getBoolean("wings_visible") : Player_Can_Fly;
			Wings_Visibility_Customized = nbt.getBoolean("wings_visibility_customized");
			Wings_Style = Math.max(0, Math.min(1, nbt.getInt("wings_style")));
			Wings_Color_Customized = nbt.getBoolean("wings_color_customized");
			Wings_Red = readColor(nbt, "wings_red");
			Wings_Green = readColor(nbt, "wings_green");
			Wings_Blue = readColor(nbt, "wings_blue");
			Tail_Visible = nbt.contains("tail_visible", Tag.TAG_BYTE)
					? nbt.getBoolean("tail_visible") : true;
			Tail_Red = readColor(nbt, "tail_red");
			Tail_Green = readColor(nbt, "tail_green");
			Tail_Blue = readColor(nbt, "tail_blue");
			Human_Disguise_Enabled = nbt.getBoolean("human_disguise_enabled");
			Hide_Player_Name = nbt.getBoolean("hide_player_name");
			Disguise_Target_UUID = nbt.hasUUID("disguise_target_uuid")
					? nbt.getUUID("disguise_target_uuid") : null;
		}

		private static int readColor(CompoundTag nbt, String key) {
			return nbt.contains(key, Tag.TAG_INT) ? Math.max(0, Math.min(255, nbt.getInt(key))) : 255;
		}
	}

	@Mod.EventBusSubscriber
	private static class PlayerVariablesProvider implements ICapabilitySerializable<Tag> {

		@SubscribeEvent
		public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
			if (event.getObject() instanceof Player && !(event.getObject() instanceof FakePlayer))
				event.addCapability(ChangedCreature.ChangedCreatureResourceLocation( "player_variables"), new PlayerVariablesProvider());
		}

		private final PlayerVariables playerVariables = new PlayerVariables();
		private final LazyOptional<PlayerVariables> instance = LazyOptional.of(() -> playerVariables);

		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
			return cap == PLAYER_VARIABLES_CAPABILITY ? instance.cast() : LazyOptional.empty();
		}

		@Override
		public Tag serializeNBT() {
			return playerVariables.writeNBT();
		}

		@Override
		public void deserializeNBT(Tag nbt) {
			playerVariables.readNBT(nbt);
		}
	}

	@Mod.EventBusSubscriber
	public static class EventBusVariableHandlers {

		@SubscribeEvent
		public static void onPlayerLoggedInSyncPlayerVariables(PlayerEvent.PlayerLoggedInEvent event) {
			if (!event.getEntity().level().isClientSide())
				event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null)
						.orElse(new PlayerVariables()).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void onPlayerRespawnedSyncPlayerVariables(PlayerEvent.PlayerRespawnEvent event) {
			if (!event.getEntity().level().isClientSide())
				event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null)
						.orElse(new PlayerVariables()).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void onPlayerChangedDimensionSyncPlayerVariables(PlayerEvent.PlayerChangedDimensionEvent event) {
			if (!event.getEntity().level().isClientSide())
				event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null)
						.orElse(new PlayerVariables()).syncPlayerVariables(event.getEntity());
		}

		@SubscribeEvent
		public static void clonePlayer(PlayerEvent.Clone event) {
			event.getOriginal().revive();

			PlayerVariables original = event.getOriginal().getCapability(PLAYER_VARIABLES_CAPABILITY, null)
					.orElse(new PlayerVariables());
			PlayerVariables clone = event.getEntity().getCapability(PLAYER_VARIABLES_CAPABILITY, null)
					.orElse(new PlayerVariables());

			clone.Player_Infection_tick = original.Player_Infection_tick;
			clone.Player_Is_Infection = original.Player_Is_Infection;
			clone.Crystal_Jelly_Infection_Progress = original.Crystal_Jelly_Infection_Progress;
			clone.Crystal_Jelly_Infection = original.Crystal_Jelly_Infection;
			clone.Player_Can_Fly = original.Player_Can_Fly;
			clone.Player_Can_Gliding = original.Player_Can_Gliding;
			clone.Player_Is_Fly = original.Player_Is_Fly;
			clone.Latex_Contamination = original.Latex_Contamination;
			clone.Wings_Visible = original.Wings_Visible;
			clone.Wings_Visibility_Customized = original.Wings_Visibility_Customized;
			clone.Wings_Style = original.Wings_Style;
			clone.Wings_Color_Customized = original.Wings_Color_Customized;
			clone.Wings_Red = original.Wings_Red;
			clone.Wings_Green = original.Wings_Green;
			clone.Wings_Blue = original.Wings_Blue;
			clone.Tail_Visible = original.Tail_Visible;
			clone.Tail_Red = original.Tail_Red;
			clone.Tail_Green = original.Tail_Green;
			clone.Tail_Blue = original.Tail_Blue;
			clone.Human_Disguise_Enabled = original.Human_Disguise_Enabled;
			clone.Hide_Player_Name = original.Hide_Player_Name;
			clone.Disguise_Target_UUID = original.Disguise_Target_UUID;
		}
	}

}