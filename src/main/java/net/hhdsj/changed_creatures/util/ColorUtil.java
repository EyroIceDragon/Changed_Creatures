package net.hhdsj.changed_creatures.util;

import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class ColorUtil {
   public static int getChangedModColor(String variantId) {
        ResourceLocation id = ResourceLocation.tryParse(variantId);
        if (id == null) return -1;

        TransfurVariant<?> variant = ChangedRegistry.TRANSFUR_VARIANT.get().getValue(id);
        if (variant != null) {
            ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(variant.getEntityType());
            if (entityId != null) {
                var colors = ChangedEntities.getEntityColor(entityId);
                if (colors != null) {
                    int baseColor = colors.getFirst();
                    return 0xFF000000 | baseColor;
                }
            }
        }

        return 0xFFFFFFFF;
    }

    public static Vec3 getChangedModColor(TransfurVariant<?> transfurVariant) {
        ResourceLocation id = transfurVariant.getFormId();
        if (id == null) return Vec3.ZERO;

        TransfurVariant<?> variant = ChangedRegistry.TRANSFUR_VARIANT.get().getValue(id);
        if (variant != null) {
            ResourceLocation entityId = ForgeRegistries.ENTITY_TYPES.getKey(variant.getEntityType());
            if (entityId != null) {
                var colors = ChangedEntities.getEntityColor(entityId);
                if (colors != null) {
                    int baseColor = colors.getFirst();
                    Color3 c = Color3.fromInt(baseColor);
                    return new Vec3(c.red(), c.green(), c.blue());
                }
            }
        }
        return new Vec3(1.0, 1.0, 1.0);
    }
}
