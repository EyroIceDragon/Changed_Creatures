package net.hhdsj.changed_creatures.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.hhdsj.changed_creatures.init.ChangedCreatureModTransfurVariants;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AbilityLatexVariantTagsProvider implements DataProvider {
    private static final List<RegistryObject<? extends TransfurVariant<?>>> LATEX_ENTITIES = new ArrayList<>();
    private final PackOutput output;

    public AbilityLatexVariantTagsProvider(PackOutput output) {
        this.output = output;
    }

    private void addTags(){
        addLatex(ChangedCreatureModTransfurVariants.ABYSS_NIGHT_MARE_DRAGON_BEAST);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_INGERTE_FOX);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_EYRO_END_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_XUAN_JIN_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_XUAN_JIN_WOLF_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_PEAUNT_BUTTER_WOLF);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_STEPPEN_WOLF);
        addLatex(ChangedCreatureModTransfurVariants.PROTOGEN_NYXARIX);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_FROST_SCALE_DRAGON_TAUR);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_CRYSTAL_JELLY);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_EMBERSCALES_MAGMA_DRAGON_MALE);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_DUSK_DAWN_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_DUSK_DAWN_DRAGON_FEMALE);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_ETAN_KIND);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_ORANGE_FOX);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_KCAHRA_SHARK);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_BLUE_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_DARKFU_LATEX_WOLF_MALE);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_ICE_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.INK_SUGER_PUP);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_KAMONA_HSGUY_DRAGON_WOLF);
        addLatex(ChangedCreatureModTransfurVariants.BLACK_PUP_MALE);
        addLatex(ChangedCreatureModTransfurVariants.WHITE_BLUE_PUP);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_PURPLE_WS_WOLF);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_THREE_MONTH_WOLF);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_YUN_XQ_HOT_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_FRUIT_DRAGON_WOLF);
        addLatex(ChangedCreatureModTransfurVariants.LATEXYAOLINGDRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_YUN_XQ_ICE_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_PRTPLE_COOC_WOLF);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_YUN_QI_ICE_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_RADIATION_FOX);
        addLatex(ChangedCreatureModTransfurVariants.LATEXNIGHTOWL);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_LUO_HONG_EARLY_SPRING_FOX_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_IQ_GOLD_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_DARK_PURPLE_DRAGON_TAUR);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_DARK_PURPLE_DRAGON);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_NEONDIMNESS_WOLF);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_CHENG_XI);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_DIVINE_SWORD_KITSUNE);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_GAO_HUI_FOX);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_HYAZINTHE_FOX);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_YUE_XI_FOX_FEMALE);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_ENKANG_DRAGON_SHARK);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_QIAN_GUI_SHARK);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_DAWN_WOLF);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_BLUEVE_CAT);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_FLORA_FOX);
        addLatex(ChangedCreatureModTransfurVariants.LATEX_LUOLONG_DRAGON_SHARK);
    }

    private void addLatex(RegistryObject<? extends TransfurVariant<?>> registryObject){
        LATEX_ENTITIES.add(registryObject);
    }

    @Override
    public @NotNull CompletableFuture<?> run(CachedOutput cache) {
        LATEX_ENTITIES.clear();
        addTags();

        Path dataPack = output.getOutputFolder(PackOutput.Target.DATA_PACK);
        List<CompletableFuture<?>> futures = new ArrayList<>();

        addEntityTag(futures, cache, dataPack,
                ChangedTags.TransfurVariants.LATEX, LATEX_ENTITIES);

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private static void addEntityTag(
            List<CompletableFuture<?>> futures,
            CachedOutput cache,
            Path dataPack,
            TagKey<TransfurVariant<?>> tagKey,
            List<RegistryObject<? extends TransfurVariant<?>>> entities
    ) {
        JsonArray array = new JsonArray();
        for (RegistryObject<? extends TransfurVariant<?>> obj : entities) {
            ResourceLocation id = obj.getId();
            array.add(id.toString());
            System.out.println("添加内容: " + id);
        }

        JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        tag.add("values", array);

        ResourceLocation registryId = tagKey.registry().location();
        ResourceLocation tagId = tagKey.location();
        Path path = dataPack.resolve(
                "changed/tags/changed/latex_variant/" + tagId.getPath() + ".json"
        );

        System.out.println("生成 tag 文件: " + path);
        futures.add(DataProvider.saveStable(cache, tag, path));
    }

    @Override
    public String getName() {
        return "ChangedCreatures Abilities Trees Data";
    }
}