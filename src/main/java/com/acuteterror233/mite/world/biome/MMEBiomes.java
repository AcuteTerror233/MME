package com.acuteterror233.mite.world.biome;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * MME biome registration.
 * Registers the six underground-dimension biomes built by {@link UndergroundBiomeCreator}
 * during datagen ({@code MMEDataGenerator}).
 */
public abstract class MMEBiomes {
    /**
     * Registers the underground, dripstone caves, lush caves, deep dark, ice caves and sulfur
     * caves biomes.
     *
     * @param biomeRegisterable datagen bootstrap context for the biome registry
     */
    public static void bootstrap(BootstrapContext<Biome> biomeRegisterable){
        HolderGetter<PlacedFeature> registryEntryLookup = biomeRegisterable.lookup(Registries.PLACED_FEATURE);
        HolderGetter<WorldCarver> registryEntryLookup2 = biomeRegisterable.lookup(Registries.CARVER);
        biomeRegisterable.register(MMEBiomeKeys.UNDERGROUND,UndergroundBiomeCreator.createUnderground(registryEntryLookup,registryEntryLookup2));
        biomeRegisterable.register(MMEBiomeKeys.DRIPSTONE_CAVES,UndergroundBiomeCreator.createDripstoneCaves(registryEntryLookup,registryEntryLookup2));
        biomeRegisterable.register(MMEBiomeKeys.LUSH_CAVES,UndergroundBiomeCreator.createLushCaves(registryEntryLookup,registryEntryLookup2));
        biomeRegisterable.register(MMEBiomeKeys.DEEP_DARK,UndergroundBiomeCreator.createDeepDark(registryEntryLookup,registryEntryLookup2));
        biomeRegisterable.register(MMEBiomeKeys.ICE_CAVES,UndergroundBiomeCreator.createIceCaves(registryEntryLookup,registryEntryLookup2));
        biomeRegisterable.register(MMEBiomeKeys.SULFUR_CAVES,UndergroundBiomeCreator.createSulfurCaves(registryEntryLookup,registryEntryLookup2));
    }
}
