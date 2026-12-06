package net.hhdsj.changed_creatures.client.gui;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedCreature.MODID, value = Dist.CLIENT)
public final class AppearanceGuiCommand {
    private AppearanceGuiCommand() {
    }

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("open-gui").executes(context -> {
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().setScreen(new WingAppearanceScreen());
            }
            return 1;
        }));
    }
}