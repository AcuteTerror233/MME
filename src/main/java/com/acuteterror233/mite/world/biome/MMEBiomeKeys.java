package com.acuteterror233.mite.world.biome;

import com.acuteterror233.mite.MME;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

/**
 * MME biome resource keys, all in the {@code mme} namespace; the six underground biomes are
 * registered by {@link MMEBiomes}.
 */
public class MMEBiomeKeys {
    /** Catch-all underground cave biome of the underground dimension. */
    public static final ResourceKey<Biome> UNDERGROUND = key("underground");
    /** Underground variant of the dripstone caves biome. */
    public static final ResourceKey<Biome> DRIPSTONE_CAVES = key("dripstone_caves");
    /** Underground variant of the lush caves biome. */
    public static final ResourceKey<Biome> LUSH_CAVES = key("lush_caves");
    /** Underground variant of the deep dark biome. */
    public static final ResourceKey<Biome> DEEP_DARK = key("deep_dark");
    /**
     * Underground variant of the {@code minecraft:ice_caves} biome introduced in 26.4.
     *
     * <p>Kept in the MME namespace on purpose: the vanilla biome's calcite/packed-ice bands come
     * from {@code minecraft:overworld}'s material rules, which this dimension does not use, so the
     * biome has to be rebuilt for the deepslate terrain anyway. Building it here also keeps the
     * monster table MME-owned, which a reference to the vanilla biome could not do without
     * changing the overworld ice caves.</p>
     */
    public static final ResourceKey<Biome> ICE_CAVES = key("ice_caves");
    /**
     * Underground variant of the {@code minecraft:sulfur_caves} biome introduced in 26.4.
     *
     * <p>Same reasoning as {@link #ICE_CAVES}: the vanilla biome's sulfur/cinnabar bands live in
     * {@code minecraft:overworld}'s material rules, which this dimension does not use, so the biome
     * is rebuilt here to keep the deepslate terrain and the MME monster table.</p>
     */
    public static final ResourceKey<Biome> SULFUR_CAVES = key("sulfur_caves");
    /**
     * Creates a biome resource key under the MME namespace.
     *
     * @param id path of the biome id
     * @return the resource key for {@code mme:<id>} in {@code minecraft:biome}
     */
    public static ResourceKey<Biome> key(String id){
        return ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MME.MOD_ID,id));
    }
}
