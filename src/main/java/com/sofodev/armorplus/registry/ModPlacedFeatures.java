package com.sofodev.armorplus.registry;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;

import static com.sofodev.armorplus.ArmorPlus.MODID;

public class ModPlacedFeatures {

    // ResourceKeys for placed features - Lava
    public static final ResourceKey<PlacedFeature> ORE_LAVA_CRYSTAL_PLACED =
            createPlacedFeatureKey("ore_lava_crystal");
    public static final ResourceKey<PlacedFeature> ORE_LAVA_CRYSTAL_OBSIDIAN_PLACED =
            createPlacedFeatureKey("ore_lava_crystal_obsidian");
    public static final ResourceKey<PlacedFeature> ORE_LAVA_CRYSTAL_STONE_PLACED =
            createPlacedFeatureKey("ore_lava_crystal_stone");

    // ResourceKeys for placed features - Frost
    public static final ResourceKey<PlacedFeature> ORE_FROST_CRYSTAL_PLACED =
            createPlacedFeatureKey("ore_frost_crystal");
    public static final ResourceKey<PlacedFeature> ORE_FROST_CRYSTAL_OBSIDIAN_PLACED =
            createPlacedFeatureKey("ore_frost_crystal_obsidian");
    public static final ResourceKey<PlacedFeature> ORE_FROST_CRYSTAL_STONE_PLACED =
            createPlacedFeatureKey("ore_frost_crystal_stone");

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        // Lava crystals
        registerOrePlacedFeature(context, configuredFeatures,
                ModOreFeatures.ORE_LAVA_CRYSTAL,
                ORE_LAVA_CRYSTAL_PLACED,
                15, -60, -30
        );
        registerOrePlacedFeature(context, configuredFeatures,
                ModOreFeatures.ORE_LAVA_CRYSTAL_OBSIDIAN,
                ORE_LAVA_CRYSTAL_OBSIDIAN_PLACED,
                60, -30, 0,
                nearLava()
        );
        registerOrePlacedFeature(context, configuredFeatures,
                ModOreFeatures.ORE_LAVA_CRYSTAL_STONE,
                ORE_LAVA_CRYSTAL_STONE_PLACED,
                25, 0, 200
        );

        registerOrePlacedFeature(context, configuredFeatures,
                ModOreFeatures.ORE_FROST_CRYSTAL,
                ORE_FROST_CRYSTAL_PLACED,
                15, -60, -30
        );
        registerOrePlacedFeature(context, configuredFeatures,
                ModOreFeatures.ORE_FROST_CRYSTAL_OBSIDIAN,
                ORE_FROST_CRYSTAL_OBSIDIAN_PLACED,
                60, -30, 0,
                nearLava()
        );
        registerOrePlacedFeature(context, configuredFeatures,
                ModOreFeatures.ORE_FROST_CRYSTAL_STONE,
                ORE_FROST_CRYSTAL_STONE_PLACED,
                25, 0, 200
        );
    }


    /**
     * Helper to bootstrap a placed ore feature.
     *
     * @param context          Bootstrap context for placed features
     * @param configuredGetter HolderGetter for configured features
     * @param configuredKey    The configured feature resource key
     * @param placedKey        The placed feature resource key
     * @param count            How many veins per chunk
     * @param minHeight        Minimum Y (above bottom)
     * @param maxHeight        Maximum Y (below top)
     */
    private static void registerOrePlacedFeature(
            BootstrapContext<PlacedFeature> context,
            HolderGetter<ConfiguredFeature<?, ?>> configuredGetter,
            ResourceKey<ConfiguredFeature<?, ?>> configuredKey,
            ResourceKey<PlacedFeature> placedKey,
            int count,
            int minHeight,
            int maxHeight,
            PlacementModifier... extraFilters
    ) {
        var feature = configuredGetter.getOrThrow(configuredKey);

        List<PlacementModifier> modifiers = new ArrayList<>(List.of(
                CountPlacement.of(count),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(
                        VerticalAnchor.aboveBottom(minHeight),
                        VerticalAnchor.belowTop(maxHeight)
                )
        ));
        modifiers.addAll(List.of(extraFilters));
        modifiers.add(BiomeFilter.biome());

        context.register(placedKey, new PlacedFeature(feature, modifiers));
    }

    /**
     * Only lets a vein start when lava (lakes, pools or aquifer lava) is within 2 blocks.
     * Ores generate after the lakes step, so underground lava lakes are already present here.
     */
    private static PlacementModifier nearLava() {
        List<BlockPredicate> checks = new ArrayList<>();
        for (int x = -2; x <= 2; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -2; z <= 2; z++) {
                    if (Math.abs(x) + Math.abs(y) + Math.abs(z) <= 3) {
                        checks.add(BlockPredicate.matchesFluids(new Vec3i(x, y, z), Fluids.LAVA));
                    }
                }
            }
        }
        return BlockPredicateFilter.forPredicate(BlockPredicate.anyOf(checks));
    }

    public static ResourceKey<PlacedFeature> createPlacedFeatureKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(MODID, name));
    }
}
