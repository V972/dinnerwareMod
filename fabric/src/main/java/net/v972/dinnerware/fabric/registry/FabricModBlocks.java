package net.v972.dinnerware.fabric.registry;

import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.block.custom.PlateBlock;
import net.v972.dinnerware.registry.PlateDefinition;

import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Stream;

public final class FabricModBlocks {
    private static final Map<PlateDefinition, Block> PLATE_BLOCKS =
        new EnumMap<>(PlateDefinition.class);

    private static boolean registered;

    private FabricModBlocks() {
    }

    public static void register() {
        if (registered) return;

        for (PlateDefinition definition : PlateDefinition.values()) {
            Block block = createPlateBlock(definition);

            PLATE_BLOCKS.put(definition, block);

            net.minecraft.core.Registry.register(
                BuiltInRegistries.BLOCK,
                DinnerwareConstants.id(definition.block()),
                block
            );
        }

        registered = true;
    }

    // ========================================

    public static Block plateBlock(PlateDefinition definition) {
        Block block = PLATE_BLOCKS.get(definition);

        if (block == null) {
            throw new IllegalStateException("Fabric plate blocks have not been registered");
        }

        return block;
    }

    public static Block[] getKnownPlateBlocksArray() {
        return PLATE_BLOCKS.values().toArray(Block[]::new);
    }

    public static Iterable<Block> getKnownPlateBlocksIterable() {
        return PLATE_BLOCKS.values();
    }

    public static Iterable<Pair<Block, TagKey<Item>>> getTerracottaPlateBlocksDyeingMap() {
        return Stream.of(
            new Pair<>(plateBlock(PlateDefinition.WHITE_TERRACOTTA), ConventionalItemTags.WHITE_DYES),
            new Pair<>(plateBlock(PlateDefinition.ORANGE_TERRACOTTA), ConventionalItemTags.ORANGE_DYES),
            new Pair<>(plateBlock(PlateDefinition.MAGENTA_TERRACOTTA), ConventionalItemTags.MAGENTA_DYES),
            new Pair<>(plateBlock(PlateDefinition.LIGHT_BLUE_TERRACOTTA), ConventionalItemTags.LIGHT_BLUE_DYES),
            new Pair<>(plateBlock(PlateDefinition.YELLOW_TERRACOTTA), ConventionalItemTags.YELLOW_DYES),
            new Pair<>(plateBlock(PlateDefinition.LIME_TERRACOTTA), ConventionalItemTags.LIME_DYES),
            new Pair<>(plateBlock(PlateDefinition.PINK_TERRACOTTA), ConventionalItemTags.PINK_DYES),
            new Pair<>(plateBlock(PlateDefinition.GRAY_TERRACOTTA), ConventionalItemTags.GRAY_DYES),
            new Pair<>(plateBlock(PlateDefinition.LIGHT_GRAY_TERRACOTTA), ConventionalItemTags.LIGHT_GRAY_DYES),
            new Pair<>(plateBlock(PlateDefinition.CYAN_TERRACOTTA), ConventionalItemTags.CYAN_DYES),
            new Pair<>(plateBlock(PlateDefinition.PURPLE_TERRACOTTA), ConventionalItemTags.PURPLE_DYES),
            new Pair<>(plateBlock(PlateDefinition.BLUE_TERRACOTTA), ConventionalItemTags.BLUE_DYES),
            new Pair<>(plateBlock(PlateDefinition.BROWN_TERRACOTTA), ConventionalItemTags.BROWN_DYES),
            new Pair<>(plateBlock(PlateDefinition.GREEN_TERRACOTTA), ConventionalItemTags.GREEN_DYES),
            new Pair<>(plateBlock(PlateDefinition.RED_TERRACOTTA), ConventionalItemTags.RED_DYES),
            new Pair<>(plateBlock(PlateDefinition.BLACK_TERRACOTTA), ConventionalItemTags.BLACK_DYES)
        )::iterator;
    }

    // ========================================

    private static Block createPlateBlock(PlateDefinition definition) {
        return switch (definition) {
            case BEDROCK -> new PlateBlock(
                definition.material(),
                defaultPlateProperties(definition)
                    // --- copy of relevant Bedrock properties ---
                    .mapColor(MapColor.STONE)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(-1.0F, 3600000.0F)
                    // --------------------------------------------
                    .pushReaction(PushReaction.BLOCK)
            );

            case OBSIDIAN -> new PlateBlock(
                definition.material(),
                defaultPlateProperties(definition)
                    .pushReaction(PushReaction.BLOCK)
            );

            case QUARTZ -> new PlateBlock(
                definition.material(),
                Ingredient.of(Items.QUARTZ),
                1,
                defaultPlateProperties(definition)
            );

            case IRON -> new PlateBlock(
                definition.material(),
                Ingredient.of(Items.IRON_INGOT),
                1,
                defaultPlateProperties(definition)
            );

            case GOLD -> new PlateBlock(
                definition.material(),
                Ingredient.of(Items.GOLD_INGOT),
                1,
                defaultPlateProperties(definition)
            );

            case DIAMOND -> new PlateBlock(
                definition.material(),
                Ingredient.of(Items.DIAMOND),
                1,
                defaultPlateProperties(definition)
            );

            case CHISELED_NETHER_BRICKS -> new PlateBlock(
                definition.material(),
                Ingredient.of(Items.NETHER_BRICK),
                1,
                defaultPlateProperties(definition)
            );

            case PURPUR -> new PlateBlock(
                definition.material(),
                Ingredient.of(Items.POPPED_CHORUS_FRUIT),
                1,
                defaultPlateProperties(definition)
            );

            default -> new PlateBlock(
                definition.material(),
                defaultPlateProperties(definition)
            );
        };
    }

    private static BlockBehaviour.Properties defaultPlateProperties(PlateDefinition definition) {
        ResourceKey<Block> key = ResourceKey.create(
            Registries.BLOCK, DinnerwareConstants.id(definition.block())
        );

        return BlockBehaviour.Properties.of()
            .setId(key)
            .strength(0.3F)
            .isValidSpawn(Blocks::never)
            .isRedstoneConductor((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos) -> false)
            .pushReaction(PushReaction.DESTROY)
            .instabreak();
    }
}
