package com.acuteterror233.mite.datagen;

import com.acuteterror233.mite.block.MMEBlockIds;
import com.acuteterror233.mite.block.MMEBlockItemIds;
import com.acuteterror233.mite.block.MMEBlocks;
import com.acuteterror233.mite.item.MMEItemIds;
import com.acuteterror233.mite.item.enchantment.MMEEnchantments;
import com.acuteterror233.mite.registry.tag.*;
import com.acuteterror233.mite.world.biome.MMEBiomeKeys;
import com.acuteterror233.mite.world.entity.MMEEntityTypeIds;
import com.acuteterror233.mite.world.entity.decoration.painting.MMEPaintingVariants;
import com.acuteterror233.mite.world.timeline.MMETimelines;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.references.BlockIds;
import net.minecraft.references.BlockItemIds;
import net.minecraft.references.ItemIds;
import net.minecraft.tags.*;
import net.minecraft.world.entity.EntityTypeIds;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.timeline.Timeline;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

/**
 * MME tag data generator: one nested provider per tagged registry, each writing its
 * {@code data/<namespace>/tags/...} JSON. Extends vanilla tags with MME content and defines
 * MME-specific tags (anvils, buckets, butchering targets, plant/herbaceous and scythe-mineable
 * sets, villager trade compositions). Villager-trade tags fully replace the vanilla composition
 * via {@code setReplace(true)}, as do the enchantment loot/trade pools.
 */
public class MMETagProvider {
    MMETagProvider() {

    }
    /** Generates painting variant tags: makes all MME paintings placeable. */
    public static class PaintingVariantTag extends FabricTagsProvider<PaintingVariant>{
        public PaintingVariantTag(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, Registries.PAINTING_VARIANT, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.@NonNull Provider wrapperLookup) {
            builder(PaintingVariantTags.PLACEABLE)
                    .add(MMEPaintingVariants.ABYSS)
                    .add(MMEPaintingVariants.BARON_ALMRIC)
                    .add(MMEPaintingVariants.BOAT)
                    .add(MMEPaintingVariants.CASTLE)
                    .add(MMEPaintingVariants.CASTLE_BRITANNIA)
                    .add(MMEPaintingVariants.DARKLANDS)
                    .add(MMEPaintingVariants.DEATHTRAP_DUNGEON)
                    .add(MMEPaintingVariants.DND_BASIC)
                    .add(MMEPaintingVariants.DRARACLE)
                    .add(MMEPaintingVariants.ELDEN_GROVE)
                    .add(MMEPaintingVariants.FAIR_DAY)
                    .add(MMEPaintingVariants.FALLEN_BRIDGE)
                    .add(MMEPaintingVariants.GATE_CLOSING)
                    .add(MMEPaintingVariants.GHOUL)
                    .add(MMEPaintingVariants.GLADSTONE_KEEP)
                    .add(MMEPaintingVariants.GRAVES)
                    .add(MMEPaintingVariants.KING_RICHARD)
                    .add(MMEPaintingVariants.MESSENGER)
                    .add(MMEPaintingVariants.MOUNTAINS)
                    .add(MMEPaintingVariants.ROLANDS_MANOR)
                    .add(MMEPaintingVariants.SCOTIA)
                    .add(MMEPaintingVariants.SHIP)
                    .add(MMEPaintingVariants.SUNLIGHT)
                    .add(MMEPaintingVariants.TITAN)
                    .add(MMEPaintingVariants.WOLVES);
        }
    }
    /** Generates timeline tags: MME timelines inherit the universal tag and special-moon joins the overworld tag. */
    public static class TimeLineTag extends FabricTagsProvider<Timeline>{
        public TimeLineTag(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, Registries.TIMELINE, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider wrapperLookup) {
            builder(MMETimelineTags.IN_UNDERGROUND)
                    .forceAddTag(TimelineTags.UNIVERSAL);
            builder(TimelineTags.IN_OVERWORLD)
                    .add(MMETimelines.SPECIAL_MOON);
        }
    }
    /** Generates enchantment tags: MME enchantments join NON_TREASURE and the EQUIPMENT_DROPS_EXCLUSIVE set, while ON_RANDOM_LOOT and TRADEABLE are fully replaced with MME-aware pools. */
    public static class EnchantmentTag extends FabricTagsProvider<Enchantment> {
        public EnchantmentTag(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, Registries.ENCHANTMENT, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider wrapperLookup) {
            builder(EnchantmentTags.NON_TREASURE)
                    .add(MMEEnchantments.BUTCHERING)
                    .add(MMEEnchantments.CLEAVING)
                    .add(MMEEnchantments.HARVESTING)
                    .add(MMEEnchantments.FERTILITY)
                    .add(MMEEnchantments.SPEED);
            builder(EnchantmentTags.ON_RANDOM_LOOT)
                    .setReplace(true)
                    .addTag(EnchantmentTags.NON_TREASURE)
                    .add(Enchantments.BINDING_CURSE)
                    .add(Enchantments.VANISHING_CURSE)
                    .add(Enchantments.FROST_WALKER);
            builder(EnchantmentTags.TRADEABLE)
                    .setReplace(true)
                    .addTag(EnchantmentTags.NON_TREASURE)
                    .add(Enchantments.BINDING_CURSE)
                    .add(Enchantments.VANISHING_CURSE)
                    .add(Enchantments.FROST_WALKER);
            builder(MMEEnchantmentTags.EQUIPMENT_DROPS_EXCLUSIVE)
                    .add(Enchantments.LOOTING)
                    .add(MMEEnchantments.BUTCHERING);
        }
    }


    /** Generates biome tags: MME biomes join the vanilla structure-spawning biome sets (mineshaft, ruined portals, etc.). */
    public static class BiomeTag extends FabricTagsProvider<Biome> {
        public BiomeTag(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, Registries.BIOME, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider wrapperLookup) {
            builder(BiomeTags.HAS_MINESHAFT)
                    .add(MMEBiomeKeys.DEEP_DARK)
                    .add(MMEBiomeKeys.DRIPSTONE_CAVES)
                    .add(MMEBiomeKeys.ICE_CAVES)
                    .add(MMEBiomeKeys.LUSH_CAVES)
                    .add(MMEBiomeKeys.SULFUR_CAVES)
                    .add(MMEBiomeKeys.UNDERGROUND);
            builder(BiomeTags.HAS_RUINED_PORTAL_MOUNTAIN)
                    .add(MMEBiomeKeys.DEEP_DARK)
                    .add(MMEBiomeKeys.DRIPSTONE_CAVES)
                    .add(MMEBiomeKeys.ICE_CAVES)
                    .add(MMEBiomeKeys.LUSH_CAVES)
                    .add(MMEBiomeKeys.SULFUR_CAVES)
                    .add(MMEBiomeKeys.UNDERGROUND);
        }
    }

    /** Generates entity type tags: MME mobs join the vanilla zombie/skeleton/undead/arthropod tags, and MME-specific butchering/manure/animal-size tags classify vanilla animals. */
    public static class EntityTypeTag extends FabricTagsProvider.EntityTypeTagsProvider {
        public EntityTypeTag(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider wrapperLookup) {
            builder(EntityTypeTags.ZOMBIES)
                    .add(MMEEntityTypeIds.GHOUL)
                    .add(MMEEntityTypeIds.REVENANT)
                    .add(MMEEntityTypeIds.SHADOW)
                    .add(MMEEntityTypeIds.WIGHT)
                    .add(MMEEntityTypeIds.INVISIBLE_STALKER);
            builder(EntityTypeTags.SKELETONS)
                    .add(MMEEntityTypeIds.ANCIENT_CORPSE)
                    .add(MMEEntityTypeIds.SKELETON_LORD)
                    .add(MMEEntityTypeIds.ANCIENT_SKELETON_LORD);
            builder(EntityTypeTags.UNDEAD)
                    .add(MMEEntityTypeIds.ANCIENT_CORPSE)
                    .add(MMEEntityTypeIds.SKELETON_LORD)
                    .add(MMEEntityTypeIds.ANCIENT_SKELETON_LORD);
            builder(EntityTypeTags.ARTHROPOD)
                    .add(MMEEntityTypeIds.DEMON_SPIDER)
                    .add(MMEEntityTypeIds.PHASE_SPIDER);
            builder(MMEEntityTypeTags.SENSITIVE_TO_BUTCHERING)
                    .add(EntityTypeIds.CHICKEN)
                    .add(EntityTypeIds.COW)
                    .add(EntityTypeIds.HOGLIN)
                    .add(EntityTypeIds.MOOSHROOM)
                    .add(EntityTypeIds.PIG)
                    .add(EntityTypeIds.SHEEP)
                    .add(EntityTypeIds.RABBIT);
            builder(MMEEntityTypeTags.PRODUCE_MANURE)
                    .add(EntityTypeIds.CHICKEN)
                    .add(EntityTypeIds.COW)
                    .add(EntityTypeIds.CAMEL)
                    .add(EntityTypeIds.DONKEY)
                    .add(EntityTypeIds.GOAT)
                    .add(EntityTypeIds.HORSE)
                    .add(EntityTypeIds.LLAMA)
                    .add(EntityTypeIds.MOOSHROOM)
                    .add(EntityTypeIds.MULE)
                    .add(EntityTypeIds.PANDA)
                    .add(EntityTypeIds.PIG)
                    .add(EntityTypeIds.POLAR_BEAR)
                    .add(EntityTypeIds.RABBIT)
                    .add(EntityTypeIds.SHEEP)
                    .add(EntityTypeIds.SNIFFER)
                    .add(EntityTypeIds.TRADER_LLAMA);
            builder(MMEEntityTypeTags.LARGE_ANIMALS)
                    .add(EntityTypeIds.COW)
                    .add(EntityTypeIds.CAMEL)
                    .add(EntityTypeIds.DONKEY)
                    .add(EntityTypeIds.HORSE)
                    .add(EntityTypeIds.LLAMA)
                    .add(EntityTypeIds.MOOSHROOM)
                    .add(EntityTypeIds.MULE)
                    .add(EntityTypeIds.PANDA)
                    .add(EntityTypeIds.POLAR_BEAR)
                    .add(EntityTypeIds.SNIFFER)
                    .add(EntityTypeIds.TRADER_LLAMA);
            builder(MMEEntityTypeTags.MEDIUM_ANIMALS)
                    .add(EntityTypeIds.GOAT)
                    .add(EntityTypeIds.PIG)
                    .add(EntityTypeIds.SHEEP);
            builder(MMEEntityTypeTags.SMALL_ANIMALS)
                    .add(EntityTypeIds.CHICKEN)
                    .add(EntityTypeIds.RABBIT);
        }
    }

    /** Generates block tags: MME-specific glass/anvil/portal/runestone tags plus vanilla tool, mineable, and interaction tag extensions. */
    public static class BlockTag extends FabricTagsProvider.BlockTagsProvider {
        public BlockTag(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider wrapperLookup) {
            builder(MMEBlockTags.GLASS)
                    .add(BlockItemIds.GLASS.block())
                    .addAll(BlockItemIds.STAINED_GLASS.map(id -> id.block()).asList())
                    .add(BlockItemIds.TINTED_GLASS.block());
            builder(MMEBlockTags.GLASS_PANE)
                    .add(BlockItemIds.GLASS_PANE.block())
                    .addAll(BlockItemIds.STAINED_GLASS_PANE.map(id -> id.block()).asList());
            // Anvil hierarchy: one generic ANVIL tag plus per-damage-state and per-metal tags filled from MMEBlocks collections.
            var anvilBuilder = builder(BlockTags.ANVIL);
            var intactAnvilBuilder = builder(MMEBlockTags.INTACT_ANVIL);
            var chippedAnvilBuilder = builder(MMEBlockTags.CHIPPED_ANVIL);
            var damagedAnvilBuilder = builder(MMEBlockTags.DAMAGED_ANVIL);
            for (var anvils : MMEBlocks.ANVIL_COLLECTIONS) {
                anvils.forEach(block -> anvilBuilder.add(block.builtInRegistryHolder().key()));
                intactAnvilBuilder.add(anvils.intact().builtInRegistryHolder().key());
                chippedAnvilBuilder.add(anvils.chipped().builtInRegistryHolder().key());
                damagedAnvilBuilder.add(anvils.damaged().builtInRegistryHolder().key());
            }
            var netheriteAnvilBuilder = builder(MMEBlockTags.NETHERITE_ANVIL);
            MMEBlocks.NETHERITE_ANVILS.forEach(block -> netheriteAnvilBuilder.add(block.builtInRegistryHolder().key()));
            var adamantiumAnvilBuilder = builder(MMEBlockTags.ADAMANTIUM_ANVIL);
            MMEBlocks.ADAMANTIUM_ANVILS.forEach(block -> adamantiumAnvilBuilder.add(block.builtInRegistryHolder().key()));
            var mithrilAnvilBuilder = builder(MMEBlockTags.MITHRIL_ANVIL);
            MMEBlocks.MITHRIL_ANVILS.forEach(block -> mithrilAnvilBuilder.add(block.builtInRegistryHolder().key()));
            var ancientMetalAnvilBuilder = builder(MMEBlockTags.ANCIENT_METAL_ANVIL);
            MMEBlocks.ANCIENT_METAL_ANVILS.forEach(block -> ancientMetalAnvilBuilder.add(block.builtInRegistryHolder().key()));
            var silverAnvilBuilder = builder(MMEBlockTags.SILVER_ANVIL);
            MMEBlocks.SILVER_ANVILS.forEach(block -> silverAnvilBuilder.add(block.builtInRegistryHolder().key()));
            var goldenAnvilBuilder = builder(MMEBlockTags.GOLDEN_ANVIL);
            MMEBlocks.GOLDEN_ANVILS.forEach(block -> goldenAnvilBuilder.add(block.builtInRegistryHolder().key()));
            var copperAnvilBuilder = builder(MMEBlockTags.COPPER_ANVIL);
            MMEBlocks.COPPER_ANVILS.forEach(block -> copperAnvilBuilder.add(block.builtInRegistryHolder().key()));
            builder(MMEBlockTags.IRON_ANVIL)
                    .add(BlockItemIds.ANVIL.block())
                    .add(BlockItemIds.CHIPPED_ANVIL.block())
                    .add(BlockItemIds.DAMAGED_ANVIL.block());
            builder(MMEBlockTags.PORTAL)
                    .add(MMEBlockIds.UNDERGROUND_PORTAL)
                    .add(MMEBlockIds.HOME_PORTAL)
                    .add(MMEBlockIds.RUNE_PORTAL)
                    .add(BlockIds.NETHER_PORTAL);
            var mithrilBuilder = builder(MMEBlockTags.MITHRIL_RUNESTORE);
            for (var block : MMEBlocks.MITHRIL_RUNESTONES.asList()) {
                mithrilBuilder.add(block.builtInRegistryHolder().key());
            }
            var adamantBuilder = builder(MMEBlockTags.ADAMANTIUM_RUNESTORE);
            for (var block : MMEBlocks.ADAMANTIUM_RUNESTONES.asList()) {
                adamantBuilder.add(block.builtInRegistryHolder().key());
            }
            builder(MMEBlockTags.RUNESTORE)
                    .forceAddTag(MMEBlockTags.ADAMANTIUM_RUNESTORE)
                    .forceAddTag(MMEBlockTags.MITHRIL_RUNESTORE);
            builder(MMEBlockTags.CRAFTING_TABLE)
                    .add(MMEBlockItemIds.ADAMANTIUM_CRAFTING_TABLE.blockKey())
                    .add(MMEBlockItemIds.MITHRIL_CRAFTING_TABLE.blockKey())
                    .add(MMEBlockItemIds.ANCIENT_METAL_CRAFTING_TABLE.blockKey())
                    .add(MMEBlockItemIds.IRON_CRAFTING_TABLE.blockKey())
                    .add(MMEBlockItemIds.GOLD_CRAFTING_TABLE.blockKey())
                    .add(MMEBlockItemIds.SILVER_CRAFTING_TABLE.blockKey())
                    .add(MMEBlockItemIds.COPPER_CRAFTING_TABLE.blockKey())
                    .add(MMEBlockItemIds.OBSIDIAN_CRAFTING_TABLE.blockKey())
                    .add(MMEBlockItemIds.FLINT_CRAFTING_TABLE.blockKey());
            builder(MMEBlockTags.ENCHANTING_TABLE)
                    .add(BlockItemIds.ENCHANTING_TABLE.block())
                    .add(MMEBlockItemIds.EMERALD_ENCHANTING_TABLE.blockKey());
            builder(MMEBlockTags.MINEABLE_WITH_MATTOCK)
                    .forceAddTag(BlockTags.MINEABLE_WITH_HOE)
                    .forceAddTag(BlockTags.MINEABLE_WITH_SHOVEL);

            builder(MMEBlockTags.NEEDS_ADAMANTIUM_TOOL)
                    .add(BlockItemIds.ANCIENT_DEBRIS.block())
                    .add(BlockItemIds.NETHERITE_BLOCK.block())
                    .add(MMEBlockItemIds.ADAMANTIUM_BLOCK.blockKey());
            builder(MMEBlockTags.NEEDS_MITHRIL_TOOL)
                    .add(MMEBlockItemIds.MITHRIL_BLOCK.blockKey())
                    .add(MMEBlockItemIds.ADAMANTIUM_ORE.blockKey())
                    .add(MMEBlockItemIds.DEEPSLATE_ADAMANTIUM_ORE.blockKey());
            builder(MMEBlockTags.NEEDS_ANCIENT_METAL_TOOL)
                    .add(MMEBlockItemIds.ANCIENT_METAL_BLOCK.blockKey())
                    .add(BlockItemIds.DIAMOND_ORE.block())
                    .add(BlockItemIds.DEEPSLATE_DIAMOND_ORE.block());
            builder(BlockTags.NEEDS_IRON_TOOL)
                    .add(MMEBlockItemIds.MITHRIL_ORE.blockKey())
                    .add(MMEBlockItemIds.DEEPSLATE_MITHRIL_ORE.blockKey());
            builder(MMEBlockTags.NEEDS_SILVER_OR_COPPER_TOOL)
                    .add(MMEBlockItemIds.SILVER_BLOCK.blockKey())
                    .addAll(BlockItemIds.COPPER_BLOCK.map(id -> id.block()).asList())
                    .forceAddTag(BlockTags.COPPER_ORES);

            builder(MMEBlockTags.INCORRECT_FOR_FLINT_OR_OBSIDIAN_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_SILVER_OR_COPPER_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_ANCIENT_METAL_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_MITHRIL_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_ADAMANTIUM_TOOL)
                    .forceAddTag(BlockTags.NEEDS_DIAMOND_TOOL)
                    .forceAddTag(BlockTags.NEEDS_IRON_TOOL)
                    .forceAddTag(BlockTags.NEEDS_STONE_TOOL);
            builder(MMEBlockTags.INCORRECT_FOR_COPPER_OR_SILVER_TOOL)
                    .forceAddTag(BlockTags.NEEDS_IRON_TOOL)
                    .forceAddTag(BlockTags.NEEDS_DIAMOND_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_ANCIENT_METAL_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_MITHRIL_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_ADAMANTIUM_TOOL);
            builder(MMEBlockTags.INCORRECT_FOR_RUSTED_IRON_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_ANCIENT_METAL_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_MITHRIL_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_ADAMANTIUM_TOOL);
            builder(MMEBlockTags.INCORRECT_FOR_ANCIENT_METAL_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_MITHRIL_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_ADAMANTIUM_TOOL);
            builder(MMEBlockTags.INCORRECT_FOR_MITHRIL_TOOL)
                    .forceAddTag(MMEBlockTags.NEEDS_ADAMANTIUM_TOOL);
            builder(MMEBlockTags.INCORRECT_FOR_ADAMANTIUM_TOOL);

            builder(BlockTags.MINEABLE_WITH_PICKAXE)
                    .addTag(MMEBlockTags.MITHRIL_RUNESTORE)
                    .addTag(MMEBlockTags.ADAMANTIUM_RUNESTORE)
                    .add(MMEBlockItemIds.ADAMANTIUM_ORE.blockKey())
                    .add(MMEBlockItemIds.DEEPSLATE_ADAMANTIUM_ORE.blockKey())
                    .add(MMEBlockItemIds.MITHRIL_ORE.blockKey())
                    .add(MMEBlockItemIds.DEEPSLATE_MITHRIL_ORE.blockKey())
                    .add(MMEBlockItemIds.SILVER_ORE.blockKey())
                    .add(MMEBlockItemIds.DEEPSLATE_SILVER_ORE.blockKey())
                    .add(MMEBlockItemIds.ADAMANTIUM_BLOCK.blockKey())
                    .add(MMEBlockItemIds.ANCIENT_METAL_BLOCK.blockKey())
                    .add(MMEBlockItemIds.MITHRIL_BLOCK.blockKey())
                    .add(MMEBlockItemIds.SILVER_BLOCK.blockKey());
            builder(BlockTags.BEE_GROWABLES)
                    .add(MMEBlockIds.BLUE_BERRY_BUSH);
            builder(BlockTags.FALL_DAMAGE_RESETTING)
                    .add(MMEBlockIds.BLUE_BERRY_BUSH);
            builder(MMEBlockTags.HERBACEOUS_PLANTS)
                    .add(BlockItemIds.TALL_DRY_GRASS.block())
                    .add(BlockItemIds.SHORT_GRASS.block())
                    .add(BlockItemIds.FERN.block())
                    .add(BlockItemIds.FLOWERING_AZALEA.block())
                    .add(BlockItemIds.BUSH.block())
                    .add(BlockItemIds.SUGAR_CANE.block())
                    .add(BlockItemIds.TALL_GRASS.block())
                    .add(BlockItemIds.LARGE_FERN.block())
                    .add(BlockItemIds.TWISTING_VINES.block())
                    .add(BlockItemIds.WEEPING_VINES.block())
                    .add(BlockItemIds.DEAD_BUSH.block())
                    .add(BlockItemIds.SHORT_DRY_GRASS.block());
            builder(BlockTags.SWORD_INSTANTLY_MINES)
                    .addTag(MMEBlockTags.HERBACEOUS_PLANTS)
                    .add(BlockItemIds.KELP.block());
            builder(MMEBlockTags.MINEABLE_WITH_SCYTHE)
                    .addTag(MMEBlockTags.HERBACEOUS_PLANTS)
                    .add(BlockItemIds.WHEAT_CROP.block())
                    .add(BlockItemIds.KELP.block());
            builder(BlockTags.MINEABLE_WITH_HOE)
                    .add(BlockItemIds.POTATO_CROP.block())
                    .add(BlockItemIds.CARROT_CROP.block())
                    .add(BlockItemIds.BEETROOT_CROP.block())
                    .add(BlockItemIds.MELON_CROP.block())
                    .add(BlockItemIds.PUMPKIN_CROP.block())
                    .add(BlockItemIds.NETHER_WART.block());
            builder(MMEBlockTags.PLANT_BLOCKS)
                    .add(BlockItemIds.VINE.block())
                    .add(BlockItemIds.SWEET_BERRY_CROP.block())
                    .add(BlockItemIds.BAMBOO.block())
                    .add(BlockItemIds.WHEAT_CROP.block())
                    .add(BlockItemIds.CARROT_CROP.block())
                    .add(BlockItemIds.POTATO_CROP.block())
                    .add(BlockItemIds.BEETROOT_CROP.block())
                    .add(BlockItemIds.NETHER_WART.block())
                    .add(BlockItemIds.KELP.block())
                    .forceAddTag(BlockTags.FLOWERS)
                    .forceAddTag(MMEBlockTags.HERBACEOUS_PLANTS);
            // Zombies must never tunnel through mod portals; server operators may extend this tag.
            builder(MMEBlockTags.ZOMBIE_DIG_FORBIDDEN)
                    .forceAddTag(MMEBlockTags.PORTAL);
        }
    }

    /** Generates item tags: armor slots, MME bucket families, food/materials/tools/weapons groupings, and vanilla tag extensions mirroring the block tags. */
    public static class ItemTag extends FabricTagsProvider.ItemTagsProvider {
        public ItemTag(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
            super(output, completableFuture);
        }
        @Override
        protected void addTags(HolderLookup.Provider wrapperLookup) {
            // Mushroom varieties: pigs also eat and breed with mushrooms (vanilla #minecraft:pig_food extension).
            builder(ItemTags.PIG_FOOD)
                    .add(BlockItemIds.BROWN_MUSHROOM.item())
                    .add(BlockItemIds.RED_MUSHROOM.item())
                    .add(BlockItemIds.SHELF_MUSHROOM.item());
            // Armor slot tags: every metal's plain and chainmail variants of each armor piece.
            builder(ItemTags.HEAD_ARMOR)
                    .add(MMEItemIds.ADAMANTIUM_HELMET)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_HELMET)
                    .add(MMEItemIds.ANCIENT_METAL_HELMET)
                    .add(MMEItemIds.ANCIENT_METAL_CHAINMAIL_HELMET)
                    .add(MMEItemIds.COPPER_CHAINMAIL_HELMET)
                    .add(MMEItemIds.MITHRIL_HELMET)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_HELMET)
                    .add(MMEItemIds.RUSTED_IRON_HELMET)
                    .add(MMEItemIds.RUSTED_IRON_CHAINMAIL_HELMET)
                    .add(MMEItemIds.SILVER_HELMET)
                    .add(MMEItemIds.SILVER_CHAINMAIL_HELMET)
                    .add(MMEItemIds.GOLDEN_CHAINMAIL_HELMET);
            builder(ItemTags.CHEST_ARMOR)
                    .add(MMEItemIds.ADAMANTIUM_CHESTPLATE)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.ANCIENT_METAL_CHESTPLATE)
                    .add(MMEItemIds.ANCIENT_METAL_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.COPPER_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.MITHRIL_CHESTPLATE)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.RUSTED_IRON_CHESTPLATE)
                    .add(MMEItemIds.RUSTED_IRON_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.SILVER_CHESTPLATE)
                    .add(MMEItemIds.SILVER_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.GOLDEN_CHAINMAIL_CHESTPLATE);
            builder(ItemTags.LEG_ARMOR)
                    .add(MMEItemIds.ADAMANTIUM_LEGGINGS)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.ANCIENT_METAL_LEGGINGS)
                    .add(MMEItemIds.ANCIENT_METAL_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.COPPER_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.MITHRIL_LEGGINGS)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.RUSTED_IRON_LEGGINGS)
                    .add(MMEItemIds.RUSTED_IRON_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.SILVER_LEGGINGS)
                    .add(MMEItemIds.SILVER_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.GOLDEN_CHAINMAIL_LEGGINGS);
            builder(ItemTags.FOOT_ARMOR)
                    .add(MMEItemIds.ADAMANTIUM_BOOTS)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_BOOTS)
                    .add(MMEItemIds.ANCIENT_METAL_BOOTS)
                    .add(MMEItemIds.ANCIENT_METAL_CHAINMAIL_BOOTS)
                    .add(MMEItemIds.COPPER_CHAINMAIL_BOOTS)
                    .add(MMEItemIds.MITHRIL_BOOTS)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_BOOTS)
                    .add(MMEItemIds.RUSTED_IRON_BOOTS)
                    .add(MMEItemIds.RUSTED_IRON_CHAINMAIL_BOOTS)
                    .add(MMEItemIds.SILVER_BOOTS)
                    .add(MMEItemIds.SILVER_CHAINMAIL_BOOTS)
                    .add(MMEItemIds.GOLDEN_CHAINMAIL_BOOTS);
            // Bucket families: every metal's bucket variants grouped per content, alongside the vanilla counterpart.
            builder(MMEItemTags.BUCKET)
                    .add(MMEItemIds.ADAMANTIUM_BUCKET)
                    .add(MMEItemIds.ANCIENT_METAL_BUCKET)
                    .add(MMEItemIds.COPPER_BUCKET)
                    .add(MMEItemIds.GOLD_BUCKET)
                    .add(MMEItemIds.MITHRIL_BUCKET)
                    .add(MMEItemIds.SILVER_BUCKET)
                    .add(MMEItemIds.NETHERITE_BUCKET)
                    .add(ItemIds.BUCKET);
            builder(MMEItemTags.WATER_BUCKET)
                    .add(MMEItemIds.ADAMANTIUM_WATER_BUCKET)
                    .add(MMEItemIds.ANCIENT_METAL_WATER_BUCKET)
                    .add(MMEItemIds.COPPER_WATER_BUCKET)
                    .add(MMEItemIds.GOLD_WATER_BUCKET)
                    .add(MMEItemIds.MITHRIL_WATER_BUCKET)
                    .add(MMEItemIds.SILVER_WATER_BUCKET)
                    .add(MMEItemIds.NETHERITE_WATER_BUCKET)
                    .add(ItemIds.WATER_BUCKET);
            builder(MMEItemTags.MILK_BUCKET)
                    .add(MMEItemIds.ADAMANTIUM_MILK_BUCKET)
                    .add(MMEItemIds.ANCIENT_METAL_MILK_BUCKET)
                    .add(MMEItemIds.COPPER_MILK_BUCKET)
                    .add(MMEItemIds.GOLD_MILK_BUCKET)
                    .add(MMEItemIds.MITHRIL_MILK_BUCKET)
                    .add(MMEItemIds.SILVER_MILK_BUCKET)
                    .add(MMEItemIds.NETHERITE_MILK_BUCKET)
                    .add(ItemIds.MILK_BUCKET);
            builder(MMEItemTags.LAVA_BUCKET)
                    .add(MMEItemIds.NETHERITE_LAVA_BUCKET)
                    .add(MMEItemIds.ADAMANTIUM_LAVA_BUCKET)
                    .add(MMEItemIds.MITHRIL_LAVA_BUCKET)
                    .add(MMEItemIds.ANCIENT_METAL_LAVA_BUCKET)
                    .add(MMEItemIds.COPPER_LAVA_BUCKET)
                    .add(MMEItemIds.SILVER_LAVA_BUCKET)
                    .add(MMEItemIds.GOLD_LAVA_BUCKET)
                    .add(ItemIds.LAVA_BUCKET);
            builder(MMEItemTags.FISHING_RODS)
                    .add(MMEItemIds.NETHERITE_FISHING_ROD)
                    .add(MMEItemIds.ADAMANTIUM_FISHING_ROD)
                    .add(MMEItemIds.ANCIENT_METAL_FISHING_ROD)
                    .add(MMEItemIds.COPPER_FISHING_ROD)
                    .add(MMEItemIds.MITHRIL_FISHING_ROD)
                    .add(MMEItemIds.GOLDEN_FISHING_ROD)
                    .add(MMEItemIds.IRON_FISHING_ROD)
                    .add(MMEItemIds.SILVER_FISHING_ROD)
                    .add(MMEItemIds.FLINT_FISHING_ROD)
                    .add(MMEItemIds.OBSIDIAN_FISHING_ROD)
                    .add(ItemIds.FISHING_ROD);
            builder(MMEItemTags.METAL_FISHING_RODS)
                    .add(MMEItemIds.NETHERITE_FISHING_ROD)
                    .add(MMEItemIds.ADAMANTIUM_FISHING_ROD)
                    .add(MMEItemIds.ANCIENT_METAL_FISHING_ROD)
                    .add(MMEItemIds.COPPER_FISHING_ROD)
                    .add(MMEItemIds.MITHRIL_FISHING_ROD)
                    .add(MMEItemIds.GOLDEN_FISHING_ROD)
                    .add(MMEItemIds.IRON_FISHING_ROD)
                    .add(MMEItemIds.SILVER_FISHING_ROD);
            builder(MMEItemTags.COOKED_FISH)
                    .add(ItemIds.COOKED_COD)
                    .add(ItemIds.COOKED_SALMON);
            builder(MMEItemTags.ANIMAL_PRODUCTS)
                    .forceAddTag(ItemTags.MEAT)
                    .forceAddTag(MMEItemTags.MILK_BUCKET)
                    .add(ItemIds.COD)
                    .add(ItemIds.COOKED_COD)
                    .add(ItemIds.SALMON)
                    .add(ItemIds.COOKED_SALMON)
                    .add(ItemIds.TROPICAL_FISH)
                    .add(ItemIds.PUFFERFISH)
                    .add(ItemIds.HONEY_BOTTLE)
                    .add(MMEItemIds.BOWL_MILK)
                    .add(MMEItemIds.CHEESE)
                    .add(MMEItemIds.ICE_CREAM);
            builder(MMEItemTags.PLANT_PRODUCTS)
                    .add(ItemIds.BREAD)
                    .add(ItemIds.APPLE)
                    .add(ItemIds.GOLDEN_APPLE)
                    .add(ItemIds.ENCHANTED_GOLDEN_APPLE)
                    .add(ItemIds.GOLDEN_CARROT)
                    .add(BlockItemIds.CARROT_CROP.item())
                    .add(BlockItemIds.POTATO_CROP.item())
                    .add(ItemIds.BAKED_POTATO)
                    .add(ItemIds.POISONOUS_POTATO)
                    .add(ItemIds.BEETROOT)
                    .add(ItemIds.MELON_SLICE)
                    .add(BlockItemIds.SWEET_BERRY_CROP.item())
                    .add(BlockItemIds.GLOW_BERRY_CROP.item())
                    .add(ItemIds.DRIED_KELP)
                    .add(ItemIds.PUMPKIN_PIE)
                    .add(ItemIds.COOKIE)
                    .add(ItemIds.CHORUS_FRUIT)
                    .add(MMEItemIds.BLUE_BERRIE)
                    .add(MMEItemIds.BANANA)
                    .add(MMEItemIds.ORANGE)
                    .add(MMEItemIds.LEMON)
                    .add(MMEBlockItemIds.ONION.asItem())
                    .add(MMEItemIds.CHOCOLATE)
                    .add(MMEItemIds.FLOUR)
                    .add(MMEItemIds.DOUGH)
                    .add(MMEItemIds.CEREAL)
                    .add(MMEItemIds.BOWL_SALAD)
                    .add(MMEItemIds.SORBET);
            builder(MMEItemTags.SOUPS)
                    .add(ItemIds.MUSHROOM_STEW)
                    .add(ItemIds.BEETROOT_SOUP)
                    .add(ItemIds.RABBIT_STEW)
                    .add(ItemIds.SUSPICIOUS_STEW)
                    .add(MMEItemIds.BEEF_STEW)
                    .add(MMEItemIds.CHICKEN_SOUP)
                    .add(MMEItemIds.CREAM_OF_MUSHROOM_SOUP)
                    .add(MMEItemIds.CREAM_OF_VEGETABLE_SOUP)
                    .add(MMEItemIds.PUMPKIN_SOUP)
                    .add(MMEItemIds.VEGETABLE_SOUP);
            builder(MMEItemTags.SUGARY_FOODS)
                    .add(ItemIds.SUGAR)
                    .add(BlockItemIds.CAKE.item())
                    .add(ItemIds.COOKIE)
                    .add(ItemIds.HONEY_BOTTLE)
                    .add(ItemIds.PUMPKIN_PIE)
                    .add(ItemIds.MELON_SLICE)
                    .add(ItemIds.APPLE)
                    .add(ItemIds.GOLDEN_APPLE)
                    .add(ItemIds.ENCHANTED_GOLDEN_APPLE)
                    .add(BlockItemIds.SWEET_BERRY_CROP.item())
                    .add(BlockItemIds.GLOW_BERRY_CROP.item())
                    .add(MMEItemIds.CHOCOLATE)
                    .add(MMEItemIds.ICE_CREAM)
                    .add(MMEItemIds.SORBET)
                    .add(MMEItemIds.PORRIDGE)
                    .add(MMEItemIds.BLUE_BERRIE)
                    .add(MMEItemIds.BANANA)
                    .add(MMEItemIds.ORANGE)
                    .add(MMEItemIds.LEMON);
            builder(MMEItemTags.COPPER_OR_SILVER_ORE)
                    .add(BlockItemIds.COPPER_ORE.item())
                    .add(BlockItemIds.DEEPSLATE_COPPER_ORE.item())
                    .add(ItemIds.RAW_COPPER)
                    .add(MMEItemIds.RAW_SILVER)
                    .add(MMEBlockItemIds.SILVER_ORE.itemKey())
                    .add(MMEBlockItemIds.DEEPSLATE_SILVER_ORE.itemKey());
            builder(MMEItemTags.MITHRIL_ARMOR)
                    .add(MMEItemIds.MITHRIL_HELMET)
                    .add(MMEItemIds.MITHRIL_CHESTPLATE)
                    .add(MMEItemIds.MITHRIL_LEGGINGS)
                    .add(MMEItemIds.MITHRIL_BOOTS)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_HELMET)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_BOOTS);
            builder(MMEItemTags.ADAMANTIUM_ARMOR)
                    .add(MMEItemIds.ADAMANTIUM_HELMET)
                    .add(MMEItemIds.ADAMANTIUM_CHESTPLATE)
                    .add(MMEItemIds.ADAMANTIUM_LEGGINGS)
                    .add(MMEItemIds.ADAMANTIUM_BOOTS)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_HELMET)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_BOOTS);
            builder(MMEItemTags.SILVER_ORE)
                    .add(MMEItemIds.RAW_SILVER)
                    .add(MMEBlockItemIds.SILVER_ORE.asItem())
                    .add(MMEBlockItemIds.DEEPSLATE_SILVER_ORE.asItem());
            builder(MMEItemTags.MITHRIL_ORE)
                    .add(MMEItemIds.RAW_MITHRIL)
                    .add(MMEBlockItemIds.MITHRIL_ORE.asItem())
                    .add(MMEBlockItemIds.DEEPSLATE_MITHRIL_ORE.asItem());
            builder(MMEItemTags.ADAMANTIUM_ORE)
                    .add(MMEItemIds.RAW_ADAMANTIUM)
                    .add(MMEBlockItemIds.ADAMANTIUM_ORE.asItem())
                    .add(MMEBlockItemIds.DEEPSLATE_ADAMANTIUM_ORE.asItem());
            builder(MMEItemTags.NUGGET)
                    .add(ItemIds.IRON_NUGGET)
                    .add(ItemIds.GOLD_NUGGET)
                    .add(MMEItemIds.NETHERITE_NUGGET)
                    .add(MMEItemIds.ADAMANTIUM_NUGGET)
                    .add(MMEItemIds.ANCIENT_METAL_NUGGET)
                    .add(MMEItemIds.MITHRIL_NUGGET)
                    .add(MMEItemIds.SILVER_NUGGET)
                    .add(ItemIds.COPPER_NUGGET);
            builder(MMEItemTags.SHARD)
                    .add(MMEItemIds.FLINT_SHARD)
                    .add(MMEItemIds.OBSIDIAN_SHARD);
            builder(MMEItemTags.COPPER_OR_SILVER_NUGGET)
                    .add(ItemIds.COPPER_NUGGET)
                    .add(MMEItemIds.SILVER_NUGGET);
            builder(MMEItemTags.COPPER_OR_SILVER_ARMOR)
                    .add(ItemIds.COPPER_HELMET)
                    .add(ItemIds.COPPER_CHESTPLATE)
                    .add(ItemIds.COPPER_LEGGINGS)
                    .add(ItemIds.COPPER_BOOTS)
                    .add(MMEItemIds.COPPER_CHAINMAIL_HELMET)
                    .add(MMEItemIds.COPPER_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.COPPER_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.COPPER_CHAINMAIL_BOOTS)
                    .add(MMEItemIds.SILVER_HELMET)
                    .add(MMEItemIds.SILVER_CHESTPLATE)
                    .add(MMEItemIds.SILVER_LEGGINGS)
                    .add(MMEItemIds.SILVER_BOOTS)
                    .add(MMEItemIds.SILVER_CHAINMAIL_HELMET)
                    .add(MMEItemIds.SILVER_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.SILVER_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.SILVER_CHAINMAIL_BOOTS);
            builder(MMEItemTags.COPPER_OR_SILVER_PICKAXE)
                    .add(ItemIds.COPPER_PICKAXE)
                    .add(MMEItemIds.SILVER_PICKAXE);
            builder(MMEItemTags.COPPER_OR_SILVER_INGOT)
                    .add(ItemIds.COPPER_INGOT)
                    .add(MMEItemIds.SILVER_INGOT);
            builder(MMEItemTags.LEATHER_ARMOR)
                    .add(ItemIds.LEATHER_HELMET)
                    .add(ItemIds.LEATHER_CHESTPLATE)
                    .add(ItemIds.LEATHER_LEGGINGS)
                    .add(ItemIds.LEATHER_BOOTS);
            builder(MMEItemTags.INGOT)
                    .add(ItemIds.IRON_INGOT)
                    .add(ItemIds.GOLD_INGOT)
                    .add(ItemIds.NETHERITE_INGOT)
                    .add(ItemIds.COPPER_INGOT)
                    .add(MMEItemIds.ADAMANTIUM_INGOT)
                    .add(MMEItemIds.ANCIENT_METAL_INGOT)
                    .add(MMEItemIds.MITHRIL_INGOT)
                    .add(MMEItemIds.SILVER_INGOT);
            builder(MMEItemTags.CHAINS)
                    .add(MMEItemIds.ADAMANTIUM_CHAINS)
                    .add(MMEItemIds.ANCIENT_METAL_CHAINS)
                    .add(MMEItemIds.COPPER_CHAINS)
                    .add(MMEItemIds.MITHRIL_CHAINS)
                    .add(MMEItemIds.RUSTED_IRON_CHAINS)
                    .add(MMEItemIds.SILVER_CHAINS)
                    .add(MMEItemIds.GOLDEN_CHAINS)
                    .add(MMEItemIds.IRON_CHAINS);
            builder(MMEItemTags.COINS)
                    .add(MMEItemIds.NETHERITE_COINS)
                    .add(MMEItemIds.ADAMANTIUM_COINS)
                    .add(MMEItemIds.ANCIENT_METAL_COINS)
                    .add(MMEItemIds.COPPER_COINS)
                    .add(MMEItemIds.MITHRIL_COINS)
                    .add(MMEItemIds.GOLDEN_COINS)
                    .add(MMEItemIds.SILVER_COINS)
                    .add(MMEItemIds.IRON_COINS);
            builder(MMEItemTags.NETHERITE_TOOLS)
                    .add(ItemIds.NETHERITE_AXE)
                    .add(MMEItemIds.NETHERITE_HATCHET)
                    .add(ItemIds.NETHERITE_PICKAXE)
                    .add(ItemIds.NETHERITE_SHOVEL)
                    .add(ItemIds.NETHERITE_HOE)
                    .add(MMEItemIds.NETHERITE_MATTOCK)
                    .add(MMEItemIds.NETHERITE_SCYTHE)
                    .add(MMEItemIds.NETHERITE_SHEARS)
                    .add(MMEItemIds.NETHERITE_DAGGER)
                    .add(ItemIds.NETHERITE_SWORD)
                    .add(MMEItemIds.NETHERITE_WAR_HAMMER)
                    .add(MMEItemIds.NETHERITE_BATTLE_AXE)
                    .add(ItemIds.NETHERITE_HELMET)
                    .add(ItemIds.NETHERITE_CHESTPLATE)
                    .add(ItemIds.NETHERITE_LEGGINGS)
                    .add(ItemIds.NETHERITE_BOOTS);
            builder(MMEItemTags.ADAMANTIUM_TOOLS)
                    .add(MMEItemIds.ADAMANTIUM_AXE)
                    .add(MMEItemIds.ADAMANTIUM_HATCHET)
                    .add(MMEItemIds.ADAMANTIUM_PICKAXE)
                    .add(MMEItemIds.ADAMANTIUM_SHOVEL)
                    .add(MMEItemIds.ADAMANTIUM_HOE)
                    .add(MMEItemIds.ADAMANTIUM_MATTOCK)
                    .add(MMEItemIds.ADAMANTIUM_SCYTHE)
                    .add(MMEItemIds.ADAMANTIUM_SHEARS)
                    .add(MMEItemIds.ADAMANTIUM_FISHING_ROD)
                    .add(MMEItemIds.ADAMANTIUM_DAGGER)
                    .add(MMEItemIds.ADAMANTIUM_SWORD)
                    .add(MMEItemIds.ADAMANTIUM_WAR_HAMMER)
                    .add(MMEItemIds.ADAMANTIUM_BATTLE_AXE)
                    .add(MMEItemIds.ADAMANTIUM_HELMET)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_HELMET)
                    .add(MMEItemIds.ADAMANTIUM_CHESTPLATE)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.ADAMANTIUM_LEGGINGS)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.ADAMANTIUM_BOOTS)
                    .add(MMEItemIds.ADAMANTIUM_CHAINMAIL_BOOTS);
            builder(MMEItemTags.MITHRIL_TOOLS)
                    .add(MMEItemIds.MITHRIL_AXE)
                    .add(MMEItemIds.MITHRIL_HATCHET)
                    .add(MMEItemIds.MITHRIL_PICKAXE)
                    .add(MMEItemIds.MITHRIL_SHOVEL)
                    .add(MMEItemIds.MITHRIL_HOE)
                    .add(MMEItemIds.MITHRIL_MATTOCK)
                    .add(MMEItemIds.MITHRIL_SCYTHE)
                    .add(MMEItemIds.MITHRIL_SHEARS)
                    .add(MMEItemIds.MITHRIL_FISHING_ROD)
                    .add(MMEItemIds.MITHRIL_DAGGER)
                    .add(MMEItemIds.MITHRIL_SWORD)
                    .add(MMEItemIds.MITHRIL_WAR_HAMMER)
                    .add(MMEItemIds.MITHRIL_BATTLE_AXE)
                    .add(MMEItemIds.MITHRIL_HELMET)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_HELMET)
                    .add(MMEItemIds.MITHRIL_CHESTPLATE)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.MITHRIL_LEGGINGS)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.MITHRIL_BOOTS)
                    .add(MMEItemIds.MITHRIL_CHAINMAIL_BOOTS);
            builder(MMEItemTags.ANCIENT_METAL_TOOLS)
                    .add(MMEItemIds.ANCIENT_METAL_AXE)
                    .add(MMEItemIds.ANCIENT_METAL_HATCHET)
                    .add(MMEItemIds.ANCIENT_METAL_PICKAXE)
                    .add(MMEItemIds.ANCIENT_METAL_SHOVEL)
                    .add(MMEItemIds.ANCIENT_METAL_HOE)
                    .add(MMEItemIds.ANCIENT_METAL_MATTOCK)
                    .add(MMEItemIds.ANCIENT_METAL_SCYTHE)
                    .add(MMEItemIds.ANCIENT_METAL_SHEARS)
                    .add(MMEItemIds.ANCIENT_METAL_FISHING_ROD)
                    .add(MMEItemIds.ANCIENT_METAL_DAGGER)
                    .add(MMEItemIds.ANCIENT_METAL_SWORD)
                    .add(MMEItemIds.ANCIENT_METAL_WAR_HAMMER)
                    .add(MMEItemIds.ANCIENT_METAL_BATTLE_AXE)
                    .add(MMEItemIds.ANCIENT_METAL_HELMET)
                    .add(MMEItemIds.ANCIENT_METAL_CHAINMAIL_HELMET)
                    .add(MMEItemIds.ANCIENT_METAL_CHESTPLATE)
                    .add(MMEItemIds.ANCIENT_METAL_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.ANCIENT_METAL_LEGGINGS)
                    .add(MMEItemIds.ANCIENT_METAL_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.ANCIENT_METAL_BOOTS)
                    .add(MMEItemIds.ANCIENT_METAL_CHAINMAIL_BOOTS);
            builder(MMEItemTags.GOLDEN_TOOLS)
                    .add(ItemIds.GOLDEN_AXE)
                    .add(MMEItemIds.GOLDEN_HATCHET)
                    .add(ItemIds.GOLDEN_PICKAXE)
                    .add(ItemIds.GOLDEN_SHOVEL)
                    .add(ItemIds.GOLDEN_HOE)
                    .add(MMEItemIds.GOLDEN_MATTOCK)
                    .add(MMEItemIds.GOLDEN_SCYTHE)
                    .add(MMEItemIds.GOLDEN_SHEARS)
                    .add(MMEItemIds.GOLDEN_FISHING_ROD)
                    .add(MMEItemIds.GOLDEN_DAGGER)
                    .add(ItemIds.GOLDEN_SWORD)
                    .add(MMEItemIds.GOLDEN_WAR_HAMMER)
                    .add(MMEItemIds.GOLDEN_BATTLE_AXE)
                    .add(ItemIds.GOLDEN_HELMET)
                    .add(MMEItemIds.GOLDEN_CHAINMAIL_HELMET)
                    .add(ItemIds.GOLDEN_CHESTPLATE)
                    .add(MMEItemIds.GOLDEN_CHAINMAIL_CHESTPLATE)
                    .add(ItemIds.GOLDEN_LEGGINGS)
                    .add(MMEItemIds.GOLDEN_CHAINMAIL_LEGGINGS)
                    .add(ItemIds.GOLDEN_BOOTS)
                    .add(MMEItemIds.GOLDEN_CHAINMAIL_BOOTS);
            builder(MMEItemTags.IRON_TOOLS)
                    .add(ItemIds.IRON_AXE)
                    .add(MMEItemIds.IRON_HATCHET)
                    .add(ItemIds.IRON_PICKAXE)
                    .add(ItemIds.IRON_SHOVEL)
                    .add(ItemIds.IRON_HOE)
                    .add(MMEItemIds.IRON_MATTOCK)
                    .add(MMEItemIds.IRON_SCYTHE)
                    .add(ItemIds.SHEARS)
                    .add(MMEItemIds.IRON_FISHING_ROD)
                    .add(MMEItemIds.IRON_DAGGER)
                    .add(ItemIds.IRON_SWORD)
                    .add(MMEItemIds.IRON_WAR_HAMMER)
                    .add(MMEItemIds.IRON_BATTLE_AXE)
                    .add(ItemIds.IRON_HELMET)
                    .add(ItemIds.CHAINMAIL_HELMET)
                    .add(ItemIds.IRON_CHESTPLATE)
                    .add(ItemIds.CHAINMAIL_CHESTPLATE)
                    .add(ItemIds.IRON_LEGGINGS)
                    .add(ItemIds.CHAINMAIL_LEGGINGS)
                    .add(ItemIds.IRON_BOOTS)
                    .add(ItemIds.CHAINMAIL_BOOTS);
            builder(MMEItemTags.RUSTED_IRON_TOOLS)
                    .add(MMEItemIds.RUSTED_IRON_AXE)
                    .add(MMEItemIds.RUSTED_IRON_HATCHET)
                    .add(MMEItemIds.RUSTED_IRON_PICKAXE)
                    .add(MMEItemIds.RUSTED_IRON_SHOVEL)
                    .add(MMEItemIds.RUSTED_IRON_HOE)
                    .add(MMEItemIds.RUSTED_IRON_MATTOCK)
                    .add(MMEItemIds.RUSTED_IRON_SCYTHE)
                    .add(MMEItemIds.RUSTED_IRON_SHEARS)
                    .add(MMEItemIds.RUSTED_IRON_DAGGER)
                    .add(MMEItemIds.RUSTED_IRON_SWORD)
                    .add(MMEItemIds.RUSTED_IRON_WAR_HAMMER)
                    .add(MMEItemIds.RUSTED_IRON_BATTLE_AXE)
                    .add(MMEItemIds.RUSTED_IRON_HELMET)
                    .add(MMEItemIds.RUSTED_IRON_CHAINMAIL_HELMET)
                    .add(MMEItemIds.RUSTED_IRON_CHESTPLATE)
                    .add(MMEItemIds.RUSTED_IRON_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.RUSTED_IRON_LEGGINGS)
                    .add(MMEItemIds.RUSTED_IRON_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.RUSTED_IRON_BOOTS)
                    .add(MMEItemIds.RUSTED_IRON_CHAINMAIL_BOOTS);
            builder(MMEItemTags.SILVER_TOOLS)
                    .add(MMEItemIds.SILVER_AXE)
                    .add(MMEItemIds.SILVER_HATCHET)
                    .add(MMEItemIds.SILVER_PICKAXE)
                    .add(MMEItemIds.SILVER_SHOVEL)
                    .add(MMEItemIds.SILVER_HOE)
                    .add(MMEItemIds.SILVER_MATTOCK)
                    .add(MMEItemIds.SILVER_SCYTHE)
                    .add(MMEItemIds.SILVER_SHEARS)
                    .add(MMEItemIds.SILVER_FISHING_ROD)
                    .add(MMEItemIds.SILVER_DAGGER)
                    .add(MMEItemIds.SILVER_SWORD)
                    .add(MMEItemIds.SILVER_SPEAR)
                    .add(MMEItemIds.SILVER_WAR_HAMMER)
                    .add(MMEItemIds.SILVER_BATTLE_AXE)
                    .add(MMEItemIds.SILVER_HELMET)
                    .add(MMEItemIds.SILVER_CHAINMAIL_HELMET)
                    .add(MMEItemIds.SILVER_CHESTPLATE)
                    .add(MMEItemIds.SILVER_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.SILVER_LEGGINGS)
                    .add(MMEItemIds.SILVER_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.SILVER_BOOTS)
                    .add(MMEItemIds.SILVER_CHAINMAIL_BOOTS);
            builder(MMEItemTags.SILVER_WEAPONS)
                    .add(MMEItemIds.SILVER_SWORD)
                    .add(MMEItemIds.SILVER_AXE)
                    .add(MMEItemIds.SILVER_BATTLE_AXE)
                    .add(MMEItemIds.SILVER_DAGGER)
                    .add(MMEItemIds.SILVER_HATCHET)
                    .add(MMEItemIds.SILVER_PICKAXE)
                    .add(MMEItemIds.SILVER_SHOVEL)
                    .add(MMEItemIds.SILVER_HOE)
                    .add(MMEItemIds.SILVER_MATTOCK)
                    .add(MMEItemIds.SILVER_SCYTHE)
                    .add(MMEItemIds.SILVER_WAR_HAMMER)
                    .add(MMEItemIds.SILVER_SHEARS);
            builder(MMEItemTags.SILVER_ARMOR)
                    .add(MMEItemIds.SILVER_HELMET)
                    .add(MMEItemIds.SILVER_CHAINMAIL_HELMET)
                    .add(MMEItemIds.SILVER_CHESTPLATE)
                    .add(MMEItemIds.SILVER_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.SILVER_LEGGINGS)
                    .add(MMEItemIds.SILVER_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.SILVER_BOOTS)
                    .add(MMEItemIds.SILVER_CHAINMAIL_BOOTS);
            builder(MMEItemTags.COPPER_TOOLS)
                    .add(ItemIds.COPPER_AXE)
                    .add(MMEItemIds.COPPER_HATCHET)
                    .add(ItemIds.COPPER_PICKAXE)
                    .add(ItemIds.COPPER_SHOVEL)
                    .add(ItemIds.COPPER_HOE)
                    .add(MMEItemIds.COPPER_MATTOCK)
                    .add(MMEItemIds.COPPER_SCYTHE)
                    .add(MMEItemIds.COPPER_SHEARS)
                    .add(MMEItemIds.COPPER_FISHING_ROD)
                    .add(MMEItemIds.COPPER_DAGGER)
                    .add(ItemIds.COPPER_SWORD)
                    .add(MMEItemIds.COPPER_WAR_HAMMER)
                    .add(MMEItemIds.COPPER_BATTLE_AXE)
                    .add(MMEItemIds.COPPER_CHAINMAIL_HELMET)
                    .add(MMEItemIds.COPPER_CHAINMAIL_CHESTPLATE)
                    .add(MMEItemIds.COPPER_CHAINMAIL_LEGGINGS)
                    .add(MMEItemIds.COPPER_CHAINMAIL_BOOTS);
            builder(MMEItemTags.DESTRUCTIBLE_ENDCRYSTAL)
                    .addTag(MMEItemTags.NETHERITE_TOOLS)
                    .addTag(MMEItemTags.ADAMANTIUM_TOOLS);
            builder(ConventionalItemTags.TOOLS)
                    .addTag(MMEItemTags.NETHERITE_TOOLS)
                    .addTag(MMEItemTags.ADAMANTIUM_TOOLS)
                    .addTag(MMEItemTags.MITHRIL_TOOLS)
                    .addTag(MMEItemTags.ANCIENT_METAL_TOOLS)
                    .addTag(MMEItemTags.RUSTED_IRON_TOOLS)
                    .addTag(MMEItemTags.IRON_TOOLS)
                    .addTag(MMEItemTags.GOLDEN_TOOLS)
                    .addTag(MMEItemTags.SILVER_TOOLS)
                    .addTag(MMEItemTags.COPPER_TOOLS);

            builder(MMEItemTags.NETHERITE_TOOL_MATERIALS)
                    .add(ItemIds.NETHERITE_INGOT)
                    .add(MMEItemIds.NETHERITE_NUGGET);
            builder(MMEItemTags.ADAMANTIUM_TOOL_MATERIALS)
                    .add(MMEItemIds.ADAMANTIUM_INGOT)
                    .add(MMEItemIds.ADAMANTIUM_NUGGET);
            builder(MMEItemTags.MITHRIL_TOOL_MATERIALS)
                    .add(MMEItemIds.MITHRIL_INGOT)
                    .add(MMEItemIds.MITHRIL_NUGGET);
            builder(MMEItemTags.ANCIENT_METAL_TOOL_MATERIALS)
                    .add(MMEItemIds.ANCIENT_METAL_INGOT)
                    .add(MMEItemIds.ANCIENT_METAL_NUGGET);
            builder(MMEItemTags.RUSTED_IRON_TOOL_MATERIALS);
            builder(MMEItemTags.SILVER_TOOL_MATERIALS)
                    .add(MMEItemIds.SILVER_INGOT)
                    .add(MMEItemIds.SILVER_NUGGET);
            builder(MMEItemTags.COPPER_TOOL_MATERIALS)
                    .add(ItemIds.COPPER_INGOT)
                    .add(ItemIds.COPPER_NUGGET);
            builder(MMEItemTags.FLINT_TOOL_MATERIALS)
                    .add(MMEItemIds.FLINT_SHARD);
            builder(MMEItemTags.OBSIDIAN_TOOL_MATERIALS)
                    .add(MMEItemIds.OBSIDIAN_SHARD);
            builder(ItemTags.IRON_TOOL_MATERIALS)
                    .add(ItemIds.IRON_NUGGET)
                    .add(ItemIds.IRON_INGOT);

            builder(MMEItemTags.NETHERITE_NOT_ALLOWED_MATERIAL);
            builder(MMEItemTags.ADAMANTIUM_NOT_ALLOWED_MATERIAL)
                    .addTag(MMEItemTags.NETHERITE_NOT_ALLOWED_MATERIAL)
                    .forceAddTag(ItemTags.NETHERITE_TOOL_MATERIALS);
            builder(MMEItemTags.MITHRIL_NOT_ALLOWED_MATERIAL)
                    .addTag(MMEItemTags.ADAMANTIUM_NOT_ALLOWED_MATERIAL)
                    .addTag(MMEItemTags.ADAMANTIUM_TOOL_MATERIALS);
            builder(MMEItemTags.ANCIENT_METAL_NOT_ALLOWED_MATERIAL)
                    .addTag(MMEItemTags.MITHRIL_TOOL_MATERIALS)
                    .addTag(MMEItemTags.MITHRIL_NOT_ALLOWED_MATERIAL);
            builder(MMEItemTags.IRON_NOT_ALLOWED_MATERIAL)
                    .addTag(MMEItemTags.ANCIENT_METAL_TOOL_MATERIALS)
                    .addTag(MMEItemTags.ANCIENT_METAL_NOT_ALLOWED_MATERIAL);
            builder(MMEItemTags.COPPER_OR_SILVER_NOT_ALLOWED_MATERIAL)
                    .addTag(ItemTags.IRON_TOOL_MATERIALS)
                    .addTag(MMEItemTags.IRON_NOT_ALLOWED_MATERIAL);
            builder(MMEItemTags.HAND_NOT_ALLOWED_MATERIAL)
                    .addTag(MMEItemTags.COPPER_OR_SILVER_NOT_ALLOWED_MATERIAL)
                    .addTag(MMEItemTags.COPPER_OR_SILVER_INGOT)
                    .forceAddTag(ItemTags.LOGS);
            builder(MMEItemTags.GOLD_NOT_ALLOWED_MATERIAL)
                    .addTag(ItemTags.IRON_TOOL_MATERIALS)
                    .addTag(MMEItemTags.IRON_NOT_ALLOWED_MATERIAL)
                    .addTag(MMEItemTags.COPPER_OR_SILVER_INGOT);


            builder(MMEItemTags.BATTLE_AXE)
                    .add(MMEItemIds.NETHERITE_BATTLE_AXE)
                    .add(MMEItemIds.ADAMANTIUM_BATTLE_AXE)
                    .add(MMEItemIds.MITHRIL_BATTLE_AXE)
                    .add(MMEItemIds.ANCIENT_METAL_BATTLE_AXE)
                    .add(MMEItemIds.IRON_BATTLE_AXE)
                    .add(MMEItemIds.RUSTED_IRON_BATTLE_AXE)
                    .add(MMEItemIds.GOLDEN_BATTLE_AXE)
                    .add(MMEItemIds.SILVER_BATTLE_AXE)
                    .add(MMEItemIds.COPPER_BATTLE_AXE);
            builder(MMEItemTags.HATCHET)
                    .add(MMEItemIds.NETHERITE_HATCHET)
                    .add(MMEItemIds.ADAMANTIUM_HATCHET)
                    .add(MMEItemIds.MITHRIL_HATCHET)
                    .add(MMEItemIds.ANCIENT_METAL_HATCHET)
                    .add(MMEItemIds.IRON_HATCHET)
                    .add(MMEItemIds.RUSTED_IRON_HATCHET)
                    .add(MMEItemIds.GOLDEN_HATCHET)
                    .add(MMEItemIds.SILVER_HATCHET)
                    .add(MMEItemIds.COPPER_HATCHET)
                    .add(MMEItemIds.FLINT_HATCHET)
                    .add(MMEItemIds.OBSIDIAN_HATCHET);
            builder(MMEItemTags.DAGGER)
                    .add(MMEItemIds.NETHERITE_DAGGER)
                    .add(MMEItemIds.ADAMANTIUM_DAGGER)
                    .add(MMEItemIds.MITHRIL_DAGGER)
                    .add(MMEItemIds.ANCIENT_METAL_DAGGER)
                    .add(MMEItemIds.IRON_DAGGER)
                    .add(MMEItemIds.RUSTED_IRON_DAGGER)
                    .add(MMEItemIds.GOLDEN_DAGGER)
                    .add(MMEItemIds.SILVER_DAGGER)
                    .add(MMEItemIds.COPPER_DAGGER);
            builder(MMEItemTags.DAGGER_ENCHANTABLE)
                    .addTag(MMEItemTags.DAGGER);
            builder(MMEItemTags.WAR_HAMMER)
                    .add(MMEItemIds.NETHERITE_WAR_HAMMER)
                    .add(MMEItemIds.ADAMANTIUM_WAR_HAMMER)
                    .add(MMEItemIds.MITHRIL_WAR_HAMMER)
                    .add(MMEItemIds.ANCIENT_METAL_WAR_HAMMER)
                    .add(MMEItemIds.IRON_WAR_HAMMER)
                    .add(MMEItemIds.RUSTED_IRON_WAR_HAMMER)
                    .add(MMEItemIds.GOLDEN_WAR_HAMMER)
                    .add(MMEItemIds.SILVER_WAR_HAMMER)
                    .add(MMEItemIds.COPPER_WAR_HAMMER);
            builder(MMEItemTags.MATTOCK)
                    .add(MMEItemIds.NETHERITE_MATTOCK)
                    .add(MMEItemIds.ADAMANTIUM_MATTOCK)
                    .add(MMEItemIds.MITHRIL_MATTOCK)
                    .add(MMEItemIds.ANCIENT_METAL_MATTOCK)
                    .add(MMEItemIds.IRON_MATTOCK)
                    .add(MMEItemIds.RUSTED_IRON_MATTOCK)
                    .add(MMEItemIds.GOLDEN_MATTOCK)
                    .add(MMEItemIds.SILVER_MATTOCK)
                    .add(MMEItemIds.COPPER_MATTOCK);
            builder(MMEItemTags.SCYTHE)
                    .add(MMEItemIds.NETHERITE_SCYTHE)
                    .add(MMEItemIds.ADAMANTIUM_SCYTHE)
                    .add(MMEItemIds.MITHRIL_SCYTHE)
                    .add(MMEItemIds.ANCIENT_METAL_SCYTHE)
                    .add(MMEItemIds.IRON_SCYTHE)
                    .add(MMEItemIds.RUSTED_IRON_SCYTHE)
                    .add(MMEItemIds.GOLDEN_SCYTHE)
                    .add(MMEItemIds.SILVER_SCYTHE)
                    .add(MMEItemIds.COPPER_SCYTHE);
            builder(MMEItemTags.SHEARS)
                    .add(MMEItemIds.NETHERITE_SHEARS)
                    .add(MMEItemIds.ADAMANTIUM_SHEARS)
                    .add(MMEItemIds.MITHRIL_SHEARS)
                    .add(MMEItemIds.ANCIENT_METAL_SHEARS)
                    .add(ItemIds.SHEARS)
                    .add(MMEItemIds.RUSTED_IRON_SHEARS)
                    .add(MMEItemIds.GOLDEN_SHEARS)
                    .add(MMEItemIds.SILVER_SHEARS)
                    .add(MMEItemIds.COPPER_SHEARS);
            builder(ConventionalItemTags.SHEAR_TOOLS)
                    .addTag(MMEItemTags.SHEARS);

            builder(ItemTags.SWORDS)
                    .addTag(MMEItemTags.DAGGER)
                    .add(MMEItemIds.ADAMANTIUM_SWORD)
                    .add(MMEItemIds.MITHRIL_SWORD)
                    .add(MMEItemIds.ANCIENT_METAL_SWORD)
                    .add(MMEItemIds.RUSTED_IRON_SWORD)
                    .add(MMEItemIds.SILVER_SWORD)
                    .add(ItemIds.COPPER_SWORD);
            builder(ItemTags.SPEARS)
                    .add(MMEItemIds.ADAMANTIUM_SPEAR)
                    .add(MMEItemIds.MITHRIL_SPEAR)
                    .add(MMEItemIds.ANCIENT_METAL_SPEAR)
                    .add(MMEItemIds.RUSTED_IRON_SPEAR)
                    .add(MMEItemIds.SILVER_SPEAR)
                    .add(MMEItemIds.FLINT_SPEAR);
            builder(ItemTags.AXES)
                    .addTag(MMEItemTags.BATTLE_AXE)
                    .addTag(MMEItemTags.HATCHET)
                    .add(MMEItemIds.ADAMANTIUM_AXE)
                    .add(MMEItemIds.MITHRIL_AXE)
                    .add(MMEItemIds.ANCIENT_METAL_AXE)
                    .add(MMEItemIds.RUSTED_IRON_AXE)
                    .add(MMEItemIds.SILVER_AXE)
                    .add(ItemIds.COPPER_AXE)
                    .add(MMEItemIds.FLINT_AXE)
                    .add(MMEItemIds.OBSIDIAN_AXE);
            builder(ItemTags.PICKAXES)
                    .addTag(MMEItemTags.WAR_HAMMER)
                    .add(MMEItemIds.ADAMANTIUM_PICKAXE)
                    .add(MMEItemIds.MITHRIL_PICKAXE)
                    .add(MMEItemIds.ANCIENT_METAL_PICKAXE)
                    .add(MMEItemIds.RUSTED_IRON_PICKAXE)
                    .add(MMEItemIds.SILVER_PICKAXE)
                    .add(ItemIds.COPPER_PICKAXE);
            builder(ItemTags.SHOVELS)
                    .addTag(MMEItemTags.MATTOCK)
                    .add(MMEItemIds.ADAMANTIUM_SHOVEL)
                    .add(MMEItemIds.MITHRIL_SHOVEL)
                    .add(MMEItemIds.ANCIENT_METAL_SHOVEL)
                    .add(MMEItemIds.RUSTED_IRON_SHOVEL)
                    .add(MMEItemIds.SILVER_SHOVEL)
                    .add(ItemIds.COPPER_SHOVEL);
            builder(ItemTags.HOES)
                    .add(MMEItemIds.ADAMANTIUM_HOE)
                    .add(MMEItemIds.MITHRIL_HOE)
                    .add(MMEItemIds.ANCIENT_METAL_HOE)
                    .add(MMEItemIds.RUSTED_IRON_HOE)
                    .add(MMEItemIds.SILVER_HOE)
                    .add(ItemIds.COPPER_HOE);
            builder(ItemTags.FISHING_ENCHANTABLE)
                    .add(MMEItemIds.NETHERITE_FISHING_ROD)
                    .add(MMEItemIds.ADAMANTIUM_FISHING_ROD)
                    .add(MMEItemIds.MITHRIL_FISHING_ROD)
                    .add(MMEItemIds.ANCIENT_METAL_FISHING_ROD)
                    .add(MMEItemIds.IRON_FISHING_ROD)
                    .add(MMEItemIds.SILVER_FISHING_ROD)
                    .add(MMEItemIds.COPPER_FISHING_ROD)
                    .add(MMEItemIds.GOLDEN_FISHING_ROD)
                    .add(MMEItemIds.OBSIDIAN_FISHING_ROD)
                    .add(MMEItemIds.FLINT_FISHING_ROD);
            builder(ItemTags.DURABILITY_ENCHANTABLE)
                    .add(MMEItemIds.NETHERITE_FISHING_ROD)
                    .add(MMEItemIds.ADAMANTIUM_FISHING_ROD)
                    .add(MMEItemIds.MITHRIL_FISHING_ROD)
                    .add(MMEItemIds.ANCIENT_METAL_FISHING_ROD)
                    .add(MMEItemIds.IRON_FISHING_ROD)
                    .add(MMEItemIds.SILVER_FISHING_ROD)
                    .add(MMEItemIds.COPPER_FISHING_ROD)
                    .add(MMEItemIds.GOLDEN_FISHING_ROD)
                    .add(MMEItemIds.OBSIDIAN_FISHING_ROD)
                    .add(MMEItemIds.FLINT_FISHING_ROD)
                    .addTag(MMEItemTags.SHEARS);
            builder(ItemTags.MINING_ENCHANTABLE)
                    .addTag(MMEItemTags.SHEARS);
            // MME melee weapons must be sharpness-enchantable: mobs carry MME weapons (rusted
            // iron swords, war hammers, battle axes...) and the cycle weapon enchantment in
            // MobMixin checks the sharpness support set
            builder(ItemTags.SHARP_WEAPON_ENCHANTABLE)
                    .forceAddTag(ItemTags.SWORDS)
                    .forceAddTag(ItemTags.AXES)
                    .forceAddTag(ItemTags.SPEARS)
                    .addTag(MMEItemTags.WAR_HAMMER)
                    .addTag(MMEItemTags.SCYTHE)
                    .add(MMEItemIds.WOODEN_CLUB)
                    .add(MMEItemIds.WOODEN_CUDGEL);

            builder(MMEItemTags.STRING)
                    .add(BlockItemIds.TRIPWIRE.item())
                    .add(MMEItemIds.SINEW);
            builder(MMEItemTags.HARVESTING_ENCHANTABLE)
                    .forceAddTag(ItemTags.HOES)
                    .addTag(MMEItemTags.MATTOCK)
                    .addTag(MMEItemTags.SCYTHE);
            builder(MMEItemTags.FERTILITY_ENCHANTABLE)
                    .forceAddTag(ItemTags.HOES)
                    .addTag(MMEItemTags.MATTOCK);
            builder(MMEItemTags.CRAFTING_TABLE)
                    .add(MMEBlockItemIds.ADAMANTIUM_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.MITHRIL_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.ANCIENT_METAL_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.IRON_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.COPPER_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.SILVER_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.GOLD_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.FLINT_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.OBSIDIAN_CRAFTING_TABLE.asItem());
            builder(MMEItemTags.METAL_CRAFTING_TABLE)
                    .add(MMEBlockItemIds.ADAMANTIUM_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.MITHRIL_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.ANCIENT_METAL_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.IRON_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.COPPER_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.SILVER_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.GOLD_CRAFTING_TABLE.asItem());
            builder(MMEItemTags.ADAMANTIUM_CRAFTING_TABLE_EXCEPTIONS);
            builder(MMEItemTags.MITHRIL_CRAFTING_TABLE_EXCEPTIONS)
                    .add(MMEBlockItemIds.ADAMANTIUM_CRAFTING_TABLE.asItem());
            builder(MMEItemTags.ANCIENT_METAL_CRAFTING_TABLE_EXCEPTIONS)
                    .add(MMEBlockItemIds.MITHRIL_CRAFTING_TABLE.asItem());
            builder(MMEItemTags.IRON_CRAFTING_TABLE_EXCEPTIONS)
                    .add(MMEBlockItemIds.ANCIENT_METAL_CRAFTING_TABLE.asItem());
            builder(MMEItemTags.COPPER_CRAFTING_TABLE_EXCEPTIONS)
                    .add(MMEBlockItemIds.IRON_CRAFTING_TABLE.asItem());
            builder(MMEItemTags.SILVER_CRAFTING_TABLE_EXCEPTIONS)
                    .add(MMEBlockItemIds.IRON_CRAFTING_TABLE.asItem());
            builder(MMEItemTags.GOLD_CRAFTING_TABLE_EXCEPTIONS);
            builder(MMEItemTags.FLINT_CRAFTING_TABLE_EXCEPTIONS)
                    .add(MMEBlockItemIds.COPPER_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.FLINT_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.SILVER_CRAFTING_TABLE.asItem());
            builder(MMEItemTags.OBSIDIAN_CRAFTING_TABLE_EXCEPTIONS)
                    .add(MMEBlockItemIds.COPPER_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.FLINT_CRAFTING_TABLE.asItem())
                    .add(MMEBlockItemIds.SILVER_CRAFTING_TABLE.asItem());
            builder(MMEItemTags.AIR);
            // TODO features
//            builder(ItemTags.SULFUR_CUBE_ARCHETYPE_BOUNCY)
//                    .add(BlockItemIds.CRAFTING_TABLE.item())
//                    .add(BlockItemIds.FURNACE.item())
//                    .add(BlockItemIds.BLAST_FURNACE.item())
//                    .add(BlockItemIds.SMOKER.item())
//                    .add(BlockItemIds.ENCHANTING_TABLE.item())
//                    .add(BlockItemIds.ANVIL.item())
//                    .add(BlockItemIds.CHIPPED_ANVIL.item())
//                    .add(BlockItemIds.DAMAGED_ANVIL.item())
//                    .add(BlockItemIds.SMITHING_TABLE.item())
//                    .add(BlockItemIds.LOOM.item())
//                    .add(BlockItemIds.CARTOGRAPHY_TABLE.item())
//                    .add(BlockItemIds.GRINDSTONE.item())
//                    .add(BlockItemIds.STONECUTTER.item())
//                    .add(BlockItemIds.BREWING_STAND.item())
//                    .add(BlockItemIds.BARREL.item())
//                    .add(BlockItemIds.LECTERN.item())
//                    .add(BlockItemIds.CAULDRON.item())
//
//                    .add(MMEBlockItemIds.CLAY_FURNACE.asItem())
//                    .add(MMEBlockItemIds.HARDENED_CLAY_FURNACE.asItem())
//                    .add(MMEBlockItemIds.NETHERRACK_FURNACE.asItem())
//                    .add(MMEBlockItemIds.OBSIDIAN_FURNACE.asItem())
//                    .add(MMEBlockItemIds.SANDSTONE_FURNACE.asItem())
//
//                    .add(MMEBlockItemIds.DAMAGED_NETHERITE_ANVIL.asItem())
//                    .add(MMEBlockItemIds.CHIPPED_NETHERITE_ANVIL.asItem())
//                    .add(MMEBlockItemIds.NETHERITE_ANVIL.asItem())
//                    .add(MMEBlockItemIds.DAMAGED_ADAMANTIUM_ANVIL.asItem())
//                    .add(MMEBlockItemIds.CHIPPED_ADAMANTIUM_ANVIL.asItem())
//                    .add(MMEBlockItemIds.ADAMANTIUM_ANVIL.asItem())
//                    .add(MMEBlockItemIds.DAMAGED_MITHRIL_ANVIL.asItem())
//                    .add(MMEBlockItemIds.CHIPPED_MITHRIL_ANVIL.asItem())
//                    .add(MMEBlockItemIds.MITHRIL_ANVIL.asItem())
//                    .add(MMEBlockItemIds.DAMAGED_ANCIENT_METAL_ANVIL.asItem())
//                    .add(MMEBlockItemIds.CHIPPED_ANCIENT_METAL_ANVIL.asItem())
//                    .add(MMEBlockItemIds.ANCIENT_METAL_ANVIL.asItem())
//                    .add(MMEBlockItemIds.DAMAGED_GOLDEN_ANVIL.asItem())
//                    .add(MMEBlockItemIds.CHIPPED_GOLDEN_ANVIL.asItem())
//                    .add(MMEBlockItemIds.GOLDEN_ANVIL.asItem())
//                    .add(MMEBlockItemIds.DAMAGED_SILVER_ANVIL.asItem())
//                    .add(MMEBlockItemIds.CHIPPED_SILVER_ANVIL.asItem())
//                    .add(MMEBlockItemIds.SILVER_ANVIL.asItem())
//                    .add(MMEBlockItemIds.DAMAGED_COPPER_ANVIL.asItem())
//                    .add(MMEBlockItemIds.CHIPPED_COPPER_ANVIL.asItem())
//                    .add(MMEBlockItemIds.COPPER_ANVIL.asItem())
//
//                    .add(MMEBlockItemIds.ADAMANTIUM_CRAFTING_TABLE.asItem())
//                    .add(MMEBlockItemIds.MITHRIL_CRAFTING_TABLE.asItem())
//                    .add(MMEBlockItemIds.ANCIENT_METAL_CRAFTING_TABLE.asItem())
//                    .add(MMEBlockItemIds.IRON_CRAFTING_TABLE.asItem())
//                    .add(MMEBlockItemIds.COPPER_CRAFTING_TABLE.asItem())
//                    .add(MMEBlockItemIds.SILVER_CRAFTING_TABLE.asItem())
//                    .add(MMEBlockItemIds.GOLD_CRAFTING_TABLE.asItem())
//                    .add(MMEBlockItemIds.FLINT_CRAFTING_TABLE.asItem())
//                    .add(MMEBlockItemIds.OBSIDIAN_CRAFTING_TABLE.asItem())
//
//                    .add(MMEBlockItemIds.EMERALD_ENCHANTING_TABLE.asItem());
        }
    }

    /** Generates villager trade tags: replaces every vanilla per-profession/level trade composition tag with the MME rebalanced trade lists. */
    public static class VillagerTradeTag extends FabricTagsProvider<VillagerTrade> {
        public VillagerTradeTag(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, Registries.VILLAGER_TRADE, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider wrapperLookup) {
            this.tag(VillagerTradeTags.FARMER_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FARMER_1_BEETROOT_EMERALD,
                    MMEVillagerTradeProvider.FARMER_1_BLUE_BERRY_EMERALD,
                    MMEVillagerTradeProvider.FARMER_1_CARROT_EMERALD,
                    MMEVillagerTradeProvider.FARMER_1_EMERALD_BREAD,
                    MMEVillagerTradeProvider.FARMER_1_POTATO_EMERALD,
                    MMEVillagerTradeProvider.FARMER_1_WHEAT_EMERALD
                );
            this.tag(VillagerTradeTags.FARMER_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FARMER_2_EMERALD_APPLE,
                    MMEVillagerTradeProvider.FARMER_2_EMERALD_PUMPKIN_PIE,
                    MMEVillagerTradeProvider.FARMER_2_PUMPKIN_EMERALD
                );
            this.tag(VillagerTradeTags.FARMER_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FARMER_3_EMERALD_COOKIE,
                    MMEVillagerTradeProvider.FARMER_3_MELON_EMERALD
                );
            this.tag(VillagerTradeTags.FARMER_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FARMER_4_EMERALD_CAKE,
                    MMEVillagerTradeProvider.FARMER_4_EMERALD_SUSPICIOUS_STEW
                );
            this.tag(VillagerTradeTags.FARMER_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FARMER_5_EMERALD_GLISTENING_MELON_SLICE,
                    MMEVillagerTradeProvider.FARMER_5_EMERALD_GOLDEN_CARROT
                );
            this.tag(VillagerTradeTags.FISHERMAN_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FISHERMAN_1_COAL_EMERALD,
                    MMEVillagerTradeProvider.FISHERMAN_1_EMERALD_COD_COPPER_BUCKET,
                    MMEVillagerTradeProvider.FISHERMAN_1_EMERALD_COD_SILVER_BUCKET,
                    MMEVillagerTradeProvider.FISHERMAN_1_STRING_EMERALD
                );
            this.tag(VillagerTradeTags.FISHERMAN_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FISHERMAN_2_COD_12_EMERALD,
                    MMEVillagerTradeProvider.FISHERMAN_2_SALMON_12_EMERALD,
                    MMEVillagerTradeProvider.FISHERMAN_2_EMERALD_CAMPFIRE
                );
            this.tag(VillagerTradeTags.FISHERMAN_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FISHERMAN_3_EMERALD_ENCHANTED_FISHING_ROD,
                    MMEVillagerTradeProvider.FISHERMAN_3_TROPICAL_FISH_12_EMERALD,
                    MMEVillagerTradeProvider.FISHERMAN_3_SALMON_AND_EMERALD_COOKED_SALMON,
                    MMEVillagerTradeProvider.FISHERMAN_3_COD_AND_EMERALD_COOKED_COD
                );
            this.tag(VillagerTradeTags.FISHERMAN_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FISHERMAN_4_EMERALD_BUCKET,
                    MMEVillagerTradeProvider.FISHERMAN_4_EMERALD_MITHRIL_BUCKET,
                    MMEVillagerTradeProvider.FISHERMAN_4_PUFFERFISH_EMERALD
                );
            this.tag(VillagerTradeTags.FISHERMAN_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FISHERMAN_5_ACACIA_BOAT_EMERALD,
                    MMEVillagerTradeProvider.FISHERMAN_5_DARK_OAK_BOAT_EMERALD,
                    MMEVillagerTradeProvider.FISHERMAN_5_EMERALD_SUPERIOR_ENCHANTED_FISHING_ROD,
                    MMEVillagerTradeProvider.FISHERMAN_5_JUNGLE_BOAT_EMERALD,
                    MMEVillagerTradeProvider.FISHERMAN_5_OAK_BOAT_EMERALD,
                    MMEVillagerTradeProvider.FISHERMAN_5_SPRUCE_BOAT_EMERALD
                );
            this.tag(VillagerTradeTags.SHEPHERD_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.SHEPHERD_1_BLACK_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_BLUE_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_BROWN_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_CYAN_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_EMERALD_COPPER_SHEARS,
                    MMEVillagerTradeProvider.SHEPHERD_1_EMERALD_SILVER_SHEARS,
                    MMEVillagerTradeProvider.SHEPHERD_1_GRAY_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_GREEN_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_LIGHT_BLUE_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_LIGHT_GRAY_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_LIME_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_MAGENTA_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_ORANGE_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_PINK_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_PURPLE_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_RED_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_WHITE_WOOL_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_1_YELLOW_WOOL_EMERALD
                );
            this.tag(VillagerTradeTags.SHEPHERD_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.SHEPHERD_2_BLUE_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_BLACK_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_BLUE_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_BROWN_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_CYAN_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_GRAY_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_GREEN_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_LIGHT_BLUE_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_LIGHT_GRAY_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_LIME_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_MAGENTA_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_ORANGE_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_PINK_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_PURPLE_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_RED_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_WHITE_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_EMERALD_YELLOW_CARPET,
                    MMEVillagerTradeProvider.SHEPHERD_2_GREEN_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_2_RED_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_2_YELLOW_DYE_EMERALD
                );
            this.tag(VillagerTradeTags.SHEPHERD_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_SHEARS,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_BLACK_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_BLUE_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_BROWN_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_CYAN_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_GRAY_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_GREEN_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_LIGHT_BLUE_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_LIGHT_GRAY_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_LIME_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_MAGENTA_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_ORANGE_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_PINK_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_PURPLE_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_RED_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_WHITE_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_EMERALD_YELLOW_BED,
                    MMEVillagerTradeProvider.SHEPHERD_3_BLACK_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_3_BROWN_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_3_CYAN_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_3_GRAY_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_3_LIGHT_BLUE_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_3_LIME_DYE_EMERALD
                );
            this.tag(VillagerTradeTags.SHEPHERD_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_BLACK_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_BLUE_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_BROWN_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_CYAN_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_GRAY_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_GREEN_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_LIGHT_BLUE_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_LIGHT_GRAY_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_LIME_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_MAGENTA_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_ORANGE_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_PINK_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_PURPLE_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_RED_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_WHITE_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_EMERALD_YELLOW_BANNER,
                    MMEVillagerTradeProvider.SHEPHERD_4_LIGHT_GRAY_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_4_MAGENTA_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_4_ORANGE_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_4_PINK_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_4_PURPLE_DYE_EMERALD,
                    MMEVillagerTradeProvider.SHEPHERD_4_WHITE_DYE_EMERALD
                );
            this.tag(VillagerTradeTags.SHEPHERD_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_BLACK_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_BLUE_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_BROWN_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_CYAN_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_GRAY_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_GREEN_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_LIME_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_MAGENTA_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_ORANGE_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_PINK_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_PURPLE_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_RED_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_WHITE_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_YELLOW_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_LIGHT_BLUE_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_LIGHT_GRAY_WOOL,
                    MMEVillagerTradeProvider.SHEPHERD_5_EMERALD_PAINTING
                );
            this.tag(VillagerTradeTags.FLETCHER_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FLETCHER_1_EMERALD_ARROW,
                    MMEVillagerTradeProvider.FLETCHER_1_GRAVEL_AND_EMERALD_FLINT,
                    MMEVillagerTradeProvider.FLETCHER_1_STICK_EMERALD
                );
            this.tag(VillagerTradeTags.FLETCHER_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FLETCHER_2_EMERALD_BOW,
                    MMEVillagerTradeProvider.FLETCHER_2_FLINT_EMERALD
                );
            this.tag(VillagerTradeTags.FLETCHER_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FLETCHER_3_EMERALD_CROSSBOW,
                    MMEVillagerTradeProvider.FLETCHER_3_STRING_EMERALD
                );
            this.tag(VillagerTradeTags.FLETCHER_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FLETCHER_4_EMERALD_ENCHANTED_BOW,
                    MMEVillagerTradeProvider.FLETCHER_4_FEATHER_EMERALD
                );
            this.tag(VillagerTradeTags.FLETCHER_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.FLETCHER_5_ARROW_AND_EMERALD_TIPPED_ARROW,
                    MMEVillagerTradeProvider.FLETCHER_5_EMERALD_ENCHANTED_CROSSBOW,
                    MMEVillagerTradeProvider.FLETCHER_5_TRIPWIRE_HOOK_EMERALD
                );
            this.tag(VillagerTradeTags.LIBRARIAN_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.LIBRARIAN_1_EMERALD_AND_BOOK_ENCHANTED_BOOK,
                    MMEVillagerTradeProvider.LIBRARIAN_1_EMERALD_BOOKSHELF,
                    MMEVillagerTradeProvider.LIBRARIAN_1_PAPER_EMERALD
                );
            this.tag(VillagerTradeTags.LIBRARIAN_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.LIBRARIAN_2_BOOK_EMERALD,
                    MMEVillagerTradeProvider.LIBRARIAN_2_EMERALD_AND_BOOK_ENCHANTED_BOOK,
                    MMEVillagerTradeProvider.LIBRARIAN_2_EMERALD_LANTERN
                );
            this.tag(VillagerTradeTags.LIBRARIAN_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.LIBRARIAN_3_EMERALD_AND_BOOK_ENCHANTED_BOOK,
                    MMEVillagerTradeProvider.LIBRARIAN_3_EMERALD_GLASS,
                    MMEVillagerTradeProvider.LIBRARIAN_3_INK_SAC_EMERALD
                );
            this.tag(VillagerTradeTags.LIBRARIAN_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.LIBRARIAN_4_EMERALD_BOOK_AND_ENCHANTED_BOOK,
                    MMEVillagerTradeProvider.LIBRARIAN_4_EMERALD_CLOCK,
                    MMEVillagerTradeProvider.LIBRARIAN_4_EMERALD_COMPASS,
                    MMEVillagerTradeProvider.LIBRARIAN_4_WRITABLE_BOOK_EMERALD
                );
            this.tag(VillagerTradeTags.LIBRARIAN_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_BLACK_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_BLUE_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_BROWN_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_CYAN_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_GRAY_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_GREEN_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_LIGHT_BLUE_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_LIGHT_GRAY_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_LIME_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_MAGENTA_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_ORANGE_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_PINK_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_PURPLE_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_RED_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_WHITE_CANDLE,
                    MMEVillagerTradeProvider.LIBRARIAN_5_EMERALD_YELLOW_CANDLE
                );
            this.tag(VillagerTradeTags.CARTOGRAPHER_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.CARTOGRAPHER_1_EMERALD_MAP,
                    MMEVillagerTradeProvider.CARTOGRAPHER_1_PAPER_EMERALD
                );
            this.tag(VillagerTradeTags.CARTOGRAPHER_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.CARTOGRAPHER_2_EMERALD_AND_COMPASS_EXPLORER_JUNGLE_MAP,
                    MMEVillagerTradeProvider.CARTOGRAPHER_2_EMERALD_AND_COMPASS_EXPLORER_SWAMP_MAP,
                    MMEVillagerTradeProvider.CARTOGRAPHER_2_EMERALD_AND_COMPASS_VILLAGE_DESERT_MAP,
                    MMEVillagerTradeProvider.CARTOGRAPHER_2_EMERALD_AND_COMPASS_VILLAGE_PLAINS_MAP,
                    MMEVillagerTradeProvider.CARTOGRAPHER_2_EMERALD_AND_COMPASS_VILLAGE_SAVANNA_MAP,
                    MMEVillagerTradeProvider.CARTOGRAPHER_2_EMERALD_AND_COMPASS_VILLAGE_SNOWY_MAP,
                    MMEVillagerTradeProvider.CARTOGRAPHER_2_EMERALD_AND_COMPASS_VILLAGE_TAIGA_MAP,
                    MMEVillagerTradeProvider.CARTOGRAPHER_2_GLASS_PANE_EMERALD
                );
            this.tag(VillagerTradeTags.CARTOGRAPHER_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.CARTOGRAPHER_3_COMPASS_EMERALD,
                    MMEVillagerTradeProvider.CARTOGRAPHER_3_EMERALD_AND_COMPASS_OCEAN_EXPLORER_MAP,
                    MMEVillagerTradeProvider.CARTOGRAPHER_3_EMERALD_AND_COMPASS_TRIAL_CHAMBER_MAP
                );
            this.tag(VillagerTradeTags.CARTOGRAPHER_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_BLACK_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_BLUE_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_BROWN_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_CYAN_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_GRAY_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_GREEN_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_ITEM_FRAME,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_LIGHT_BLUE_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_LIME_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_MAGENTA_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_ORANGE_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_PINK_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_PURPLE_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_RED_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_WHITE_BANNER,
                    MMEVillagerTradeProvider.CARTOGRAPHER_4_EMERALD_YELLOW_BANNER
                );
            this.tag(VillagerTradeTags.CARTOGRAPHER_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.CARTOGRAPHER_5_EMERALD_AND_COMPASS_WOODLAND_MANSION_MAP,
                    MMEVillagerTradeProvider.CARTOGRAPHER_5_EMERALD_GLOBE_BANNER_PATTERN
                );
            this.tag(VillagerTradeTags.CLERIC_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.CLERIC_1_EMERALD_REDSTONE,
                    MMEVillagerTradeProvider.CLERIC_1_ROTTEN_FLESH_EMERALD
                );
            this.tag(VillagerTradeTags.CLERIC_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.CLERIC_2_EMERALD_LAPIS_LAZULI,
                    MMEVillagerTradeProvider.CLERIC_2_GOLD_INGOT_EMERALD
                );
            this.tag(VillagerTradeTags.CLERIC_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.CLERIC_3_EMERALD_GLOWSTONE,
                    MMEVillagerTradeProvider.CLERIC_3_RABBIT_FOOT_EMERALD
                );
            this.tag(VillagerTradeTags.CLERIC_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.CLERIC_4_EMERALD_ENDER_PEARL,
                    MMEVillagerTradeProvider.CLERIC_4_GLASS_BOTTLE_EMERALD,
                    MMEVillagerTradeProvider.CLERIC_4_TURTLE_SCUTE_EMERALD
                );
            this.tag(VillagerTradeTags.CLERIC_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.CLERIC_5_EMERALD_EXPERIENCE_BOTTLE,
                    MMEVillagerTradeProvider.CLERIC_5_NETHER_WART_EMERALD
                );
            this.tag(VillagerTradeTags.ARMORER_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.ARMORER_1_EMERALD_IRON_BOOTS,
                    MMEVillagerTradeProvider.ARMORER_1_EMERALD_IRON_CHESTPLATE,
                    MMEVillagerTradeProvider.ARMORER_1_EMERALD_IRON_HELMET,
                    MMEVillagerTradeProvider.ARMORER_1_EMERALD_IRON_LEGGINGS
                );
            this.tag(VillagerTradeTags.ARMORER_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.ARMORER_2_EMERALD_MITHRIL_CHAINMAIL_BOOTS,
                    MMEVillagerTradeProvider.ARMORER_2_EMERALD_MITHRIL_CHAINMAIL_LEGGINGS
                );
            this.tag(VillagerTradeTags.ARMORER_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.ARMORER_3_DIAMOND_EMERALD,
                    MMEVillagerTradeProvider.ARMORER_3_EMERALD_MITHRIL_CHAINMAIL_CHESTPLATE,
                    MMEVillagerTradeProvider.ARMORER_3_EMERALD_MITHRIL_CHAINMAIL_HELMET,
                    MMEVillagerTradeProvider.ARMORER_3_EMERALD_SHIELD
                );
            this.tag(VillagerTradeTags.ARMORER_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.ARMORER_4_DIAMOND_ENCHANTED_MITHRIL_BOOTS,
                    MMEVillagerTradeProvider.ARMORER_4_DIAMOND_ENCHANTED_MITHRIL_LEGGINGS
                );
            this.tag(VillagerTradeTags.ARMORER_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.ARMORER_5_DIAMOND_ENCHANTED_MITHRIL_CHESTPLATE,
                    MMEVillagerTradeProvider.ARMORER_5_DIAMOND_ENCHANTED_MITHRIL_HELMET
                );
            this.tag(VillagerTradeTags.WEAPONSMITH_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.WEAPONSMITH_1_COAL_EMERALD,
                    MMEVillagerTradeProvider.WEAPONSMITH_1_EMERALD_IRON_SWORD,
                    MMEVillagerTradeProvider.WEAPONSMITH_1_EMERALD_IRON_DAGGER
                );
            this.tag(VillagerTradeTags.WEAPONSMITH_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.WEAPONSMITH_2_COPPER_EMERALD,
                    MMEVillagerTradeProvider.WEAPONSMITH_2_SILVER_EMERALD,
                    MMEVillagerTradeProvider.WEAPONSMITH_2_EMERALD_BELL
                );
            this.tag(VillagerTradeTags.WEAPONSMITH_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.WEAPONSMITH_3_IRON_INGOT_EMERALD,
                    MMEVillagerTradeProvider.WEAPONSMITH_3_FLINT_EMERALD
                );
            this.tag(VillagerTradeTags.WEAPONSMITH_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.WEAPONSMITH_4_DIAMOND_EMERALD
                );
            this.tag(VillagerTradeTags.WEAPONSMITH_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.WEAPONSMITH_5_DIAMOND_MITHRIL_SWORD,
                    MMEVillagerTradeProvider.WEAPONSMITH_5_DIAMOND_MITHRIL_DAGGER
                );
            this.tag(VillagerTradeTags.TOOLSMITH_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.TOOLSMITH_1_COAL_EMERALD,
                    MMEVillagerTradeProvider.TOOLSMITH_1_EMERALD_IRON_AXE,
                    MMEVillagerTradeProvider.TOOLSMITH_1_EMERALD_IRON_BATTLE_AXE,
                    MMEVillagerTradeProvider.TOOLSMITH_1_EMERALD_IRON_HATCHET,
                    MMEVillagerTradeProvider.TOOLSMITH_1_EMERALD_IRON_HOE,
                    MMEVillagerTradeProvider.TOOLSMITH_1_EMERALD_IRON_MATTOCK,
                    MMEVillagerTradeProvider.TOOLSMITH_1_EMERALD_IRON_PICKAXE,
                    MMEVillagerTradeProvider.TOOLSMITH_1_EMERALD_IRON_SCYTHE,
                    MMEVillagerTradeProvider.TOOLSMITH_1_EMERALD_IRON_SHOVEL,
                    MMEVillagerTradeProvider.TOOLSMITH_1_EMERALD_IRON_WAR_HAMMER
                );
            this.tag(VillagerTradeTags.TOOLSMITH_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.TOOLSMITH_2_IRON_INGOT_EMERALD,
                    MMEVillagerTradeProvider.TOOLSMITH_2_EMERALD_BELL
                );
            this.tag(VillagerTradeTags.TOOLSMITH_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.TOOLSMITH_3_DIAMOND_MITHRIL_AXE,
                    MMEVillagerTradeProvider.TOOLSMITH_3_DIAMOND_MITHRIL_PICKAXE,
                    MMEVillagerTradeProvider.TOOLSMITH_3_DIAMOND_MITHRIL_SHOVEL,
                    MMEVillagerTradeProvider.TOOLSMITH_3_DIAMOND_MITHRIL_HOE,
                    MMEVillagerTradeProvider.TOOLSMITH_3_FLINT_EMERALD
                );
            this.tag(VillagerTradeTags.TOOLSMITH_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.TOOLSMITH_4_DIAMOND_EMERALD,
                    MMEVillagerTradeProvider.TOOLSMITH_4_DIAMOND_ENCHANTED_MITHRIL_HATCHET,
                    MMEVillagerTradeProvider.TOOLSMITH_4_DIAMOND_ENCHANTED_MITHRIL_MATTOCK
                );
            this.tag(VillagerTradeTags.TOOLSMITH_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.TOOLSMITH_5_DIAMOND_MITHRIL_INGOT,
                    MMEVillagerTradeProvider.TOOLSMITH_5_DIAMOND_ENCHANTED_MITHRIL_BATTLE_AXE,
                    MMEVillagerTradeProvider.TOOLSMITH_5_DIAMOND_ENCHANTED_MITHRIL_SCYTHE,
                    MMEVillagerTradeProvider.TOOLSMITH_5_DIAMOND_ENCHANTED_MITHRIL_WAR_HAMMER
                );
            this.tag(VillagerTradeTags.BUTCHER_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.BUTCHER_1_CHICKEN_EMERALD,
                    MMEVillagerTradeProvider.BUTCHER_1_EMERALD_RABBIT_STEW,
                    MMEVillagerTradeProvider.BUTCHER_1_PORKCHOP_EMERALD,
                    MMEVillagerTradeProvider.BUTCHER_1_RABBIT_EMERALD
                );
            this.tag(VillagerTradeTags.BUTCHER_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.BUTCHER_2_CHARCOAL_EMERALD,
                    MMEVillagerTradeProvider.BUTCHER_2_EMERALD_COOKED_CHICKEN,
                    MMEVillagerTradeProvider.BUTCHER_2_EMERALD_COOKED_PORKCHOP
                );
            this.tag(VillagerTradeTags.BUTCHER_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.BUTCHER_3_BEEF_EMERALD,
                    MMEVillagerTradeProvider.BUTCHER_3_MUTTON_EMERALD
                );
            this.tag(VillagerTradeTags.BUTCHER_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.BUTCHER_4_CHICKEN_AND_CHARCOAL_COOKED_CHICKEN,
                    MMEVillagerTradeProvider.BUTCHER_4_MUTTON_AND_CHARCOAL_COOKED_MUTTON,
                    MMEVillagerTradeProvider.BUTCHER_4_RABBIT_AND_CHARCOAL_COOKED_RABBIT,
                    MMEVillagerTradeProvider.BUTCHER_4_DRIED_KELP_BLOCK_EMERALD
                );
            this.tag(VillagerTradeTags.BUTCHER_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.BUTCHER_5_PORKCHOP_AND_CHARCOAL_COOKED_PORKCHOP,
                    MMEVillagerTradeProvider.BUTCHER_5_BEEF_AND_CHARCOAL_COOKED_BEEF,
                    MMEVillagerTradeProvider.BUTCHER_5_SWEET_BERRIES_EMERALD
                );
            this.tag(VillagerTradeTags.LEATHERWORKER_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.LEATHERWORKER_1_EMERALD_DYED_LEATHER_CHESTPLATE,
                    MMEVillagerTradeProvider.LEATHERWORKER_1_EMERALD_DYED_LEATHER_LEGGINGS,
                    MMEVillagerTradeProvider.LEATHERWORKER_1_LEATHER_EMERALD
                );
            this.tag(VillagerTradeTags.LEATHERWORKER_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.LEATHERWORKER_2_EMERALD_DYED_LEATHER_BOOTS,
                    MMEVillagerTradeProvider.LEATHERWORKER_2_EMERALD_DYED_LEATHER_HELMET,
                    MMEVillagerTradeProvider.LEATHERWORKER_2_FLINT_EMERALD
                );
            this.tag(VillagerTradeTags.LEATHERWORKER_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.LEATHERWORKER_3_EMERALD_DYED_LEATHER_CHESTPLATE,
                    MMEVillagerTradeProvider.LEATHERWORKER_3_RABBIT_HIDE_EMERALD
                );
            this.tag(VillagerTradeTags.LEATHERWORKER_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.LEATHERWORKER_4_EMERALD_DYED_LEATHER_HORSE_ARMOR,
                    MMEVillagerTradeProvider.LEATHERWORKER_4_TURTLE_SCUTE_EMERALD
                );
            this.tag(VillagerTradeTags.LEATHERWORKER_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.LEATHERWORKER_5_EMERALD_DYED_LEATHER_HELMET,
                    MMEVillagerTradeProvider.LEATHERWORKER_5_EMERALD_SADDLE
                );
            this.tag(VillagerTradeTags.MASON_LEVEL_1).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.MASON_1_CLAY_BALL_EMERALD,
                    MMEVillagerTradeProvider.MASON_1_EMERALD_BRICK
                );
            this.tag(VillagerTradeTags.MASON_LEVEL_2).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.MASON_2_EMERALD_STONE_BRICKS,
                    MMEVillagerTradeProvider.MASON_2_COBBLESTONE_EMERALD
                );
            this.tag(VillagerTradeTags.MASON_LEVEL_3).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.MASON_3_ANDESITE_AMETHYST_SHARD,
                    MMEVillagerTradeProvider.MASON_3_DIORITE_AMETHYST_SHARD,
                    MMEVillagerTradeProvider.MASON_3_EMERALD_DRIPSTONE_BLOCK,
                    MMEVillagerTradeProvider.MASON_3_EMERALD_POLISHED_ANDESITE,
                    MMEVillagerTradeProvider.MASON_3_EMERALD_POLISHED_DIORITE,
                    MMEVillagerTradeProvider.MASON_3_EMERALD_POLISHED_GRANITE,
                    MMEVillagerTradeProvider.MASON_3_GRANITE_AMETHYST_SHARD
                );
            this.tag(VillagerTradeTags.MASON_LEVEL_4).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.MASON_4_EMERALD_BLACK_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_BLACK_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_BLUE_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_BLUE_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_BROWN_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_BROWN_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_CYAN_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_CYAN_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_GRAY_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_GRAY_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_GREEN_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_GREEN_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_LIGHT_BLUE_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_LIGHT_BLUE_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_LIGHT_GRAY_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_LIGHT_GRAY_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_LIME_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_LIME_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_MAGENTA_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_MAGENTA_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_ORANGE_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_ORANGE_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_PINK_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_PINK_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_PURPLE_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_PURPLE_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_RED_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_RED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_WHITE_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_WHITE_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_YELLOW_GLAZED_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_YELLOW_TERRACOTTA,
                    MMEVillagerTradeProvider.MASON_4_EMERALD_QUARTZ
                );
            this.tag(VillagerTradeTags.MASON_LEVEL_5).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.MASON_5_EMERALD_QUARTZ_BLOCK,
                    MMEVillagerTradeProvider.MASON_5_EMERALD_QUARTZ_PILLAR
                );
            this.tag(VillagerTradeTags.WANDERING_TRADER_BUYING).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.WANDERING_TRADER_BAKED_POTATO_EMERALD,
                    MMEVillagerTradeProvider.WANDERING_TRADER_FERMENTED_SPIDER_EYE_EMERALD,
                    MMEVillagerTradeProvider.WANDERING_TRADER_HAY_BLOCK_EMERALD,
                    MMEVillagerTradeProvider.WANDERING_TRADER_MILK_BUCKET_EMERALD,
                    MMEVillagerTradeProvider.WANDERING_TRADER_MILK_COPPER_BUCKET_EMERALD,
                    MMEVillagerTradeProvider.WANDERING_TRADER_MILK_SILVER_BUCKET_EMERALD,
                    MMEVillagerTradeProvider.WANDERING_TRADER_WATER_BOTTLE_EMERALD,
                    MMEVillagerTradeProvider.WANDERING_TRADER_WATER_BUCKET_EMERALD,
                    MMEVillagerTradeProvider.WANDERING_TRADER_WATER_COPPER_BUCKET_EMERALD,
                    MMEVillagerTradeProvider.WANDERING_TRADER_WATER_SILVER_BUCKET_EMERALD
                );
            this.tag(VillagerTradeTags.WANDERING_TRADER_UNCOMMON).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_ACACIA_LOG,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_BIRCH_LOG,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_BLUE_ICE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_CHERRY_LOG,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_DARK_OAK_LOG,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_ENCHANTED_IRON_PICKAXE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_GUNPOWDER,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_JUNGLE_LOG,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_LONG_FIRE_RESISTANCE_POTION,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_LONG_INVISIBILITY_POTION,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_LONG_NIGHT_VISION_POTION,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_MANGROVE_LOG,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_OAK_LOG,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PACKED_ICE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PALE_OAK_LOG,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PODZOL,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_SPRUCE_LOG
                );
            this.tag(VillagerTradeTags.WANDERING_TRADER_COMMON).setReplace(true)
                .add(
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_ACACIA_SAPLING,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_ALLIUM,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_AZURE_BLUET,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_BEETROOT_SEEDS,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_BIRCH_SAPLING,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_BLACK_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_BLUE_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_BLUE_ORCHID,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_BRAIN_CORAL_BLOCK,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_BROWN_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_BROWN_MUSHROOM,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_BUBBLE_CORAL_BLOCK,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_CACTUS,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_CHERRY_SAPLING,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_CORNFLOWER,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_CYAN_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_DANDELION,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_DARK_OAK_SAPLING,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_DRY_TALL_GRASS,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_FERN,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_FIRE_CORAL_BLOCK,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_FIREFLY_BUSH,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_FISH_BUCKET,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_GLOWSTONE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_GOLDEN_DANDELION,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_GRAY_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_GREEN_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_HORN_CORAL_BLOCK,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_JUNGLE_SAPLING,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_KELP,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_LIGHT_BLUE_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_LIGHT_GRAY_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_LILY_OF_THE_VALLEY,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_LILY_PAD,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_LIME_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_MAGENTA_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_MANGROVE_PROPAGULE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_MELON_SEEDS,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_MOSS_BLOCK,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_NAME_TAG,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_NAUTILUS_SHELL,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_OAK_SAPLING,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_OPEN_EYEBLOSSOM,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_ORANGE_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_ORANGE_TULIP,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_OXEYE_DAISY,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PALE_HANGING_MOSS,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PALE_MOSS_BLOCK,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PALE_OAK_SAPLING,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PINK_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PINK_TULIP,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_POINTED_DRIPSTONE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_POPPY,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PUFFERFISH_BUCKET,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PUMPKIN,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PUMPKIN_SEEDS,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_PURPLE_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_RED_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_RED_MUSHROOM,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_RED_SAND,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_RED_TULIP,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_ROOTED_DIRT,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_SAND,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_SEA_PICKLE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_SLIME_BALL,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_SMALL_DRIPLEAF,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_SPRUCE_SAPLING,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_SUGAR_CANE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_TUBE_CORAL_BLOCK,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_VINE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_WHEAT_SEEDS,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_WHITE_DYE,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_WHITE_TULIP,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_WILDFLOWERS,
                    MMEVillagerTradeProvider.WANDERING_TRADER_EMERALD_YELLOW_DYE
                );
        }
    }
}
