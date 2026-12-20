package net.hhdsj.changed_creatures.init;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.block.ColoredBlockEntity;
import net.hhdsj.changed_creatures.block.CryoSubjectChamberBlockEntity;
import net.hhdsj.changed_creatures.block.DNAWorkBenchEntityBlock;
import net.hhdsj.changed_creatures.block.LatexDeepCrystalDragonDollBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ChangedCreatureBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ChangedCreature.MODID);
    public static final RegistryObject<BlockEntityType<CryoSubjectChamberBlockEntity>> CRYO_SUBJECT_CHAMBER_BE =
            BLOCK_ENTITIES.register("cryo_subject_chamber_be", () -> {
                // 延迟获取 Block 引用
                return BlockEntityType.Builder.of(
                        CryoSubjectChamberBlockEntity::new,
                        ChangedCreatureModBlocks.CRYO_SUBJECT_CHAMBER.get()
                ).build(null);
            });

    public static final RegistryObject<BlockEntityType<ColoredBlockEntity>> COLORED_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("colored_block_entity", () -> BlockEntityType.Builder.of(
                    ColoredBlockEntity::new,
                    ChangedCreatureModBlocks.FILLED_LATEX_MUG_BLOCK.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<DNAWorkBenchEntityBlock>> DNA_WORKBENCH_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("dna_workbench_block_entity", () -> BlockEntityType.Builder.of(
                    DNAWorkBenchEntityBlock::new,
                    ChangedCreatureModBlocks.DNA_WORKBENCH_BLOCK.get()
            ).build(null));

    public static final RegistryObject<BlockEntityType<LatexDeepCrystalDragonDollBlockEntity>> LATEX_DEEP_CRYSTAL_DRAGON_DOLL_BE
            = BLOCK_ENTITIES.register(
            "latex_deep_crystal_dragon_doll_be",
            () -> BlockEntityType.Builder.of(
                    LatexDeepCrystalDragonDollBlockEntity::new,
                    ChangedCreatureModBlocks.LATEX_DEEP_CRYSTAL_DRAGON_DOLL.get()
            ).build(null)
    );
}
