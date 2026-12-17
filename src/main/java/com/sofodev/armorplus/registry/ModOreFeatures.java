package com.sofodev.armorplus.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

import static com.sofodev.armorplus.ArmorPlus.MODID;

public class ModOreFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_LAVA_CRYSTAL = createConfiguredFeatureKey("ore_lava_crystal");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_LAVA_CRYSTAL_OBSIDIAN = createConfiguredFeatureKey("ore_lava_crystal_obsidian");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_LAVA_CRYSTAL_STONE = createConfiguredFeatureKey("ore_lava_crystal_stone");

    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_FROST_CRYSTAL = createConfiguredFeatureKey("ore_frost_crystal");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_FROST_CRYSTAL_OBSIDIAN = createConfiguredFeatureKey("ore_frost_crystal_obsidian");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_FROST_CRYSTAL_STONE = createConfiguredFeatureKey("ore_frost_crystal_stone");

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest stoneOre = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateOre = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        RuleTest obsidian = new BlockMatchTest(Blocks.OBSIDIAN);

        // Vanilla-style target lists: one vein places the stone variant in stone and the
        // deepslate variant (the ORIGINAL block) in deepslate, so veins blend across the boundary.
        List<OreConfiguration.TargetBlockState> lavaTargets = List.of(
                OreConfiguration.target(stoneOre, ModBlocks.ORE_LAVA_CRYSTAL_STONE.get().defaultBlockState()),
                OreConfiguration.target(deepslateOre, ModBlocks.ORE_LAVA_CRYSTAL.get().defaultBlockState()));
        List<OreConfiguration.TargetBlockState> frostTargets = List.of(
                OreConfiguration.target(stoneOre, ModBlocks.ORE_FROST_CRYSTAL_STONE.get().defaultBlockState()),
                OreConfiguration.target(deepslateOre, ModBlocks.ORE_FROST_CRYSTAL.get().defaultBlockState()));

        // Obsidian variant always shows as obsidian. Its placed feature only allows veins next to lava.
        BlockState lavaObsidian = ModBlocks.ORE_LAVA_CRYSTAL_OBSIDIAN.get().defaultBlockState();
        List<OreConfiguration.TargetBlockState> lavaObsidianTargets = List.of(
                OreConfiguration.target(stoneOre, lavaObsidian),
                OreConfiguration.target(deepslateOre, lavaObsidian),
                OreConfiguration.target(obsidian, lavaObsidian));
        BlockState frostObsidian = ModBlocks.ORE_FROST_CRYSTAL_OBSIDIAN.get().defaultBlockState();
        List<OreConfiguration.TargetBlockState> frostObsidianTargets = List.of(
                OreConfiguration.target(stoneOre, frostObsidian),
                OreConfiguration.target(deepslateOre, frostObsidian),
                OreConfiguration.target(obsidian, frostObsidian));

        registerOre(context, ORE_LAVA_CRYSTAL, lavaTargets, 3, 0.1F);
        registerOre(context, ORE_LAVA_CRYSTAL_OBSIDIAN, lavaObsidianTargets, 4, 0.0F);
        registerOre(context, ORE_LAVA_CRYSTAL_STONE, lavaTargets, 5, 0.5F);

        registerOre(context, ORE_FROST_CRYSTAL, frostTargets, 3, 0.1F);
        registerOre(context, ORE_FROST_CRYSTAL_OBSIDIAN, frostObsidianTargets, 4, 0.0F);
        registerOre(context, ORE_FROST_CRYSTAL_STONE, frostTargets, 5, 0.5F);
    }

    /**
     * Helper method to register an ore configured feature
     *
     * @param context       Bootstrap context
     * @param key           ResourceKey for the configured feature
     * @param targets       Rule test to ore block pairs, checked in order for each replaced block
     * @param size          Vein size
     * @param discardChance Chance to discard exposed veins
     */
    private static void registerOre(BootstrapContext<ConfiguredFeature<?, ?>> context,
                                    ResourceKey<ConfiguredFeature<?, ?>> key,
                                    List<OreConfiguration.TargetBlockState> targets,
                                    int size,
                                    float discardChance) {
        context.register(key, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(targets, size, discardChance)));
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> createConfiguredFeatureKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(MODID, name));
    }

}
