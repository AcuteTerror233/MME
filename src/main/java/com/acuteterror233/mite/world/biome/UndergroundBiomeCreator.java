package com.acuteterror233.mite.world.biome;

import com.acuteterror233.mite.world.entity.MMEEntityTypes;
import com.acuteterror233.mite.world.gen.feature.UndergroundPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.biome.OverworldBiomes;
import net.minecraft.data.worldgen.placement.CavePlacements;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.util.ARGB;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Underground dimension biome creator.
 * Builds the parameters of each underground biome: climate, sky color, generation features and
 * mob spawn weights.
 */
public class UndergroundBiomeCreator {
    /**
     * Plain underground cave biome: default MME ores, monster rooms, cave carvers, dripstone-cave
     * spawn table plus the MME monster spawn table.
     *
     * @param featureLookup lookup for placed features added by the biome
     * @param carverLookup  lookup for configured carvers added by the biome
     * @return the built biome
     */
    public static Biome createUnderground(HolderGetter<PlacedFeature> featureLookup, HolderGetter<WorldCarver> carverLookup){
        BiomeGenerationSettings.Builder lookupBackedBuilder = new BiomeGenerationSettings.Builder(featureLookup, carverLookup);
        MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();
        addDefaultOres(lookupBackedBuilder);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_STRUCTURES, UndergroundPlacedFeatures.UNDERGROUND_MONSTER_ROOM);
        BiomeDefaultFeatures.addDefaultCrystalFormations(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultMushrooms(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultSoftDisks(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultSprings(lookupBackedBuilder);
        BiomeDefaultFeatures.dripstoneCavesSpawns(builder);
        addMonsters(builder);
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.4F)
                .downfall(0.8F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(OverworldBiomes.calculateSkyColor(0.4F)))
                .specialEffects(new BiomeSpecialEffects.Builder().waterColor(4159204).build())
                .mobSpawnSettings(builder.build())
                .generationSettings(lookupBackedBuilder
                        .addCarver(Carvers.CAVE)
                        .addCarver(Carvers.CAVE_EXTRA_UNDERGROUND)
                        .addCarver(Carvers.CANYON)
                        .build())
                .build();
    }
    /**
     * Dripstone caves variant: adds dripstone formations on top of the base underground setup.
     *
     * @param featureLookup lookup for placed features added by the biome
     * @param carverLookup  lookup for configured carvers added by the biome
     * @return the built biome
     */
    public static Biome createDripstoneCaves(HolderGetter<PlacedFeature> featureLookup, HolderGetter<WorldCarver> carverLookup){
        BiomeGenerationSettings.Builder lookupBackedBuilder = new BiomeGenerationSettings.Builder(featureLookup, carverLookup);
        MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();
        addDefaultOres(lookupBackedBuilder);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_STRUCTURES, UndergroundPlacedFeatures.UNDERGROUND_MONSTER_ROOM);
        BiomeDefaultFeatures.addDefaultCrystalFormations(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultMushrooms(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultSoftDisks(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultSprings(lookupBackedBuilder);
        BiomeDefaultFeatures.addDripstone(lookupBackedBuilder);
        BiomeDefaultFeatures.dripstoneCavesSpawns(builder);
        addMonsters(builder);
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.8F)
                .downfall(0.4F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(OverworldBiomes.calculateSkyColor(0.8F)))
                .specialEffects(new BiomeSpecialEffects.Builder().waterColor(4159204).build())
                .mobSpawnSettings(builder.build())
                .generationSettings(lookupBackedBuilder
                        .addCarver(Carvers.CAVE)
                        .addCarver(Carvers.CAVE_EXTRA_UNDERGROUND)
                        .addCarver(Carvers.CANYON)
                        .build())
                .build();
    }
    /**
     * Lush caves variant: adds lush vegetation and the lush-cave special ores.
     *
     * @param featureLookup lookup for placed features added by the biome
     * @param carverLookup  lookup for configured carvers added by the biome
     * @return the built biome
     */
    public static Biome createLushCaves(HolderGetter<PlacedFeature> featureLookup, HolderGetter<WorldCarver> carverLookup){
        BiomeGenerationSettings.Builder lookupBackedBuilder = new BiomeGenerationSettings.Builder(featureLookup, carverLookup);
        MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();
        addDefaultOres(lookupBackedBuilder);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_STRUCTURES, UndergroundPlacedFeatures.UNDERGROUND_MONSTER_ROOM);
        BiomeDefaultFeatures.addDefaultCrystalFormations(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultMushrooms(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultSoftDisks(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultSprings(lookupBackedBuilder);
        BiomeDefaultFeatures.addLushCavesSpecialOres(lookupBackedBuilder);
        BiomeDefaultFeatures.addLushCavesVegetationFeatures(lookupBackedBuilder);
        BiomeDefaultFeatures.dripstoneCavesSpawns(builder);
        addMonsters(builder);
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.5F)
                .downfall(0.5F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(OverworldBiomes.calculateSkyColor(0.5F)))
                .specialEffects(new BiomeSpecialEffects.Builder().waterColor(4159204).build())
                .mobSpawnSettings(builder.build())
                .generationSettings(lookupBackedBuilder
                        .addCarver(Carvers.CAVE)
                        .addCarver(Carvers.CAVE_EXTRA_UNDERGROUND)
                        .addCarver(Carvers.CANYON)
                        .build())
                .build();
    }
    /**
     * Deep dark variant: the base ore/monster-room setup plus sculk growth. Unlike the other
     * underground biomes it does <em>not</em> call {@link #addMonsters}, so only the vanilla
     * dripstone-cave spawn table applies; it also uses a warmer climate (0.8/0.4).
     *
     * @param featureLookup lookup for placed features added by the biome
     * @param carverLookup  lookup for configured carvers added by the biome
     * @return the built biome
     */
    public static Biome createDeepDark(HolderGetter<PlacedFeature> featureLookup, HolderGetter<WorldCarver> carverLookup){
        BiomeGenerationSettings.Builder lookupBackedBuilder = new BiomeGenerationSettings.Builder(featureLookup, carverLookup);
        MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();
        addDefaultOres(lookupBackedBuilder);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_STRUCTURES, UndergroundPlacedFeatures.UNDERGROUND_MONSTER_ROOM);
        BiomeDefaultFeatures.addDefaultCrystalFormations(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultMushrooms(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultSoftDisks(lookupBackedBuilder);
        BiomeDefaultFeatures.dripstoneCavesSpawns(builder);
        BiomeDefaultFeatures.addDefaultSprings(lookupBackedBuilder);
        BiomeDefaultFeatures.addSculk(lookupBackedBuilder);
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.8F)
                .downfall(0.4F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(OverworldBiomes.calculateSkyColor(0.8F)))
                .specialEffects(new BiomeSpecialEffects.Builder().waterColor(4159204).build())
                .mobSpawnSettings(builder.build())
                .generationSettings(lookupBackedBuilder
                        .addCarver(Carvers.CAVE)
                        .addCarver(Carvers.CAVE_EXTRA_UNDERGROUND)
                        .addCarver(Carvers.CANYON)
                        .build())
                .build();
    }
    /**
     * Ice caves variant (26.4 content): deepslate terrain decorated with packed-ice speleothems,
     * icicles, ice crystals and brittle-ice crevasses, plus the MME monster table and the two
     * vanilla cold-undead that fit the biome (stray, frostbite).
     *
     * <p>Only the decorations are taken from vanilla — the vanilla biome's bulk calcite/packed-ice
     * fill comes from {@code minecraft:overworld}'s material rules, which the underground dimension
     * does not use. Large icicles replace stone/deepslate as well, so the packed-ice body still
     * forms inside MME deepslate.</p>
     *
     * @param featureLookup lookup for placed features added by the biome
     * @param carverLookup  lookup for configured carvers added by the biome
     * @return the built biome
     */
    public static Biome createIceCaves(HolderGetter<PlacedFeature> featureLookup, HolderGetter<WorldCarver> carverLookup){
        BiomeGenerationSettings.Builder lookupBackedBuilder = new BiomeGenerationSettings.Builder(featureLookup, carverLookup);
        MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();
        addDefaultOres(lookupBackedBuilder);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_STRUCTURES, UndergroundPlacedFeatures.UNDERGROUND_MONSTER_ROOM);
        BiomeDefaultFeatures.addDefaultCrystalFormations(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultMushrooms(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultSoftDisks(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultSprings(lookupBackedBuilder);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, CavePlacements.LARGE_ICICLE);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, CavePlacements.SNOW_LAYERS);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, CavePlacements.ICE_CRYSTALS);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, CavePlacements.ICICLE_CLUSTER);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, CavePlacements.ICE_CREVASSE);
        BiomeDefaultFeatures.dripstoneCavesSpawns(builder);
        addMonsters(builder);
        builder.addSpawn(EntityTypes.STRAY, 10, UniformInt.of(4, 4));
        builder.addSpawn(EntityTypes.FROSTBITE, 25, UniformInt.of(4, 4));
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(-0.5F)
                .downfall(0.5F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(0x7FA1FF))
                .specialEffects(new BiomeSpecialEffects.Builder().waterColor(1332635).build())
                .mobSpawnSettings(builder.build())
                .generationSettings(lookupBackedBuilder
                        .addCarver(Carvers.CAVE)
                        .addCarver(Carvers.CAVE_EXTRA_UNDERGROUND)
                        .addCarver(Carvers.CANYON)
                        .build())
                .build();
    }
    /**
     * Sulfur caves variant (26.4 content): deepslate terrain with sulfur springs, sulfur pools and
     * sulfur spikes, plus the MME monster table and the vanilla {@code sulfur_cube}.
     *
     * <p>Like {@link #createIceCaves} the bulk sulfur/cinnabar bands come from the dimension's own
     * material rule ({@code mme:underground}), not from the vanilla biome, so only the decorations
     * are shared. The vanilla feature placements use generic solid/air predicates, so they grow on
     * deepslate without any extra block tag.</p>
     *
     * @param featureLookup lookup for placed features added by the biome
     * @param carverLookup  lookup for configured carvers added by the biome
     * @return the built biome
     */
    public static Biome createSulfurCaves(HolderGetter<PlacedFeature> featureLookup, HolderGetter<WorldCarver> carverLookup){
        BiomeGenerationSettings.Builder lookupBackedBuilder = new BiomeGenerationSettings.Builder(featureLookup, carverLookup);
        MobSpawnSettings.Builder builder = new MobSpawnSettings.Builder();
        addDefaultOres(lookupBackedBuilder);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_STRUCTURES, UndergroundPlacedFeatures.UNDERGROUND_MONSTER_ROOM);
        BiomeDefaultFeatures.addDefaultCrystalFormations(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultMushrooms(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultSoftDisks(lookupBackedBuilder);
        BiomeDefaultFeatures.addDefaultSprings(lookupBackedBuilder);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.LAKES, CavePlacements.ROOTED_SULFUR_SPRING);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.SULFUR_POOL);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, CavePlacements.SULFUR_SPIKE_CLUSTER);
        lookupBackedBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, CavePlacements.SULFUR_SPIKE);
        BiomeDefaultFeatures.dripstoneCavesSpawns(builder);
        addMonsters(builder);
        builder.addSpawn(EntityTypes.SULFUR_CUBE, 20, UniformInt.of(1, 3));
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.8F)
                .downfall(0.4F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(OverworldBiomes.calculateSkyColor(0.8F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.vector3fFromRGB24(0x8CB831))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.vector3fFromRGB24(0x17543C))
                .specialEffects(new BiomeSpecialEffects.Builder().waterColor(0x34BF89).build())
                .mobSpawnSettings(builder.build())
                .generationSettings(lookupBackedBuilder
                        .addCarver(Carvers.CAVE)
                        .addCarver(Carvers.CAVE_EXTRA_UNDERGROUND)
                        .addCarver(Carvers.CANYON)
                        .build())
                .build();
    }
    /**
     * Adds the full underground ore set (MME metals plus vanilla ores) and glow lichen.
     *
     * @param builder generation settings builder to add the features to
     */
    public static void addDefaultOres(BiomeGenerationSettings.Builder builder) {
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_ADAMANTIUM_BURIED);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_ADAMANTIUM_BURIED_SMALL);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_MITHRIL);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_MITHRIL_SMALL);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_SILVER);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_SILVER_SMALL);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_COPPER);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_COPPER_SMALL);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_EMERALD);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_LAPIS);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_LAPIS_BURIED);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_IRON);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_IRON_SMALL);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_REDSTONE);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_TUFF);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_DIRT);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_GRAVEL);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_DIAMOND_FIRST_LAYER);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_DIAMOND_FIRST_LAYER_BURIED);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_DIAMOND_SECOND_LAYER);
        builder.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, UndergroundPlacedFeatures.UNDERGROUND_ORE_DIAMOND_SECOND_LAYER_BURIED);
        builder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CavePlacements.GLOW_LICHEN);
    }

    /**
     * Registers the underground monster spawn table (weights and pack sizes per MME monster).
     *
     * @param builder spawn settings builder to add the spawns to
     */
    public static void addMonsters(MobSpawnSettings.Builder builder) {
        builder.addSpawn(MMEEntityTypes.GHOUL, 10, UniformInt.of(4, 4));
        builder.addSpawn(MMEEntityTypes.SHADOW, 10, UniformInt.of(1, 3));
        builder.addSpawn(MMEEntityTypes.WIGHT, 10, UniformInt.of(1, 2));
        builder.addSpawn(MMEEntityTypes.REVENANT, 5, UniformInt.of(1, 1));
        builder.addSpawn(MMEEntityTypes.ANCIENT_CORPSE, 5, UniformInt.of(1, 1));
        builder.addSpawn(MMEEntityTypes.INVISIBLE_STALKER, 5, UniformInt.of(1, 3));
        builder.addSpawn(MMEEntityTypes.DEMON_SPIDER, 6, UniformInt.of(1, 3));
        builder.addSpawn(MMEEntityTypes.PHASE_SPIDER, 9, UniformInt.of(2, 4));
        builder.addSpawn(MMEEntityTypes.INFERNAL_CREEPER, 8, UniformInt.of(1, 2));
        builder.addSpawn(MMEEntityTypes.VAMPIRE_BAT, 10, UniformInt.of(2, 5));
        builder.addSpawn(MMEEntityTypes.NIGHTWING, 10, UniformInt.of(1, 2));
        builder.addSpawn(MMEEntityTypes.GIANT_VAMPIRE_BAT, 10, UniformInt.of(1, 1));
    }
}
