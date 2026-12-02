package net.hhdsj.changed_creatures.init;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ChangedCreatureModSounds {

	public static final DeferredRegister<SoundEvent> REGISTRY =
			DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ChangedCreature.MODID);

	public static final RegistryObject<SoundEvent> ALPHA_BOSS_FIGHT_MUSIC_0 = register("music.boss_exp_alpha_0");
	// ==================== 唱片音乐 ====================
	public static final RegistryObject<SoundEvent> INK_SANS = register("music.ink_sans");

	public static final RegistryObject<SoundEvent> ANIT_FURRY_MUSIC = register("music.anit_furry_music");


	private static RegistryObject<SoundEvent> register(String id) {
		return REGISTRY.register(id, () -> SoundEvent.createVariableRangeEvent(
				ChangedCreature.CCRL(id)
		));
	}
}