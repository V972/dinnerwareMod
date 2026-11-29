package net.v972.dinnerware.datagen;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.forge.registry.ForgeModBlocks;
import net.v972.dinnerware.block.custom.PlateBlock;
import net.v972.dinnerware.forge.registry.ForgeModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.v972.dinnerware.util.DinnerwareHelper;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput pOutput) {
        super(registries, pOutput);
    }

    public static final class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected @NotNull RecipeProvider createRecipeProvider(@NotNull HolderLookup.Provider registries, @NotNull RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public @NotNull String getName() {
            return "Dinnerware NeoForge Recipes";
        }
    }

    @Override
    protected void buildRecipes() {
        generatePlateRecipes();
        generateTerracottaDyeingRecipes();
        generateTrayRecipes();
    }

    private void generatePlateRecipes() {
        for (Block block : ForgeModBlocks.getKnownPlateBlocksIterable()) {
            PlateBlock plateBlock = (PlateBlock)block;
            var recipe = shaped(RecipeCategory.BUILDING_BLOCKS, plateBlock, plateBlock.CRAFTING_AMOUNT);

            // special case for iron to NOT override vanilla bucket
            if (plateBlock == ForgeModBlocks.PLATE_BLOCK_IRON.get()) {
                recipe
                    .pattern("MMM");
            } else {
                recipe
                    .pattern("M M")
                    .pattern(" M ");
            }

            TagKey<Item> materialTag = materialTag(plateBlock);
            if (materialTag != null) {
                recipe.define('M', materialTag);
            } else {
                recipe.define('M', plateBlock.CRAFTING_MATERIAL.get());
            }

            recipe.unlockedBy("has_plate", has(plateBlock.asItem()));
            if (materialTag != null) {
                recipe.unlockedBy("has_material", has(materialTag));
            } else {
                recipe.unlockedBy("has_material", has(plateBlock.MATERIAL.asItem()));
            }
            recipe.save(output);
        }
    }

    private static TagKey<Item> materialTag(PlateBlock plateBlock) {
        if (plateBlock == ForgeModBlocks.PLATE_BLOCK_QUARTZ.get()) return Tags.Items.GEMS_QUARTZ;
        if (plateBlock == ForgeModBlocks.PLATE_BLOCK_IRON.get()) return Tags.Items.INGOTS_IRON;
        if (plateBlock == ForgeModBlocks.PLATE_BLOCK_GOLD.get()) return Tags.Items.INGOTS_GOLD;
        if (plateBlock == ForgeModBlocks.PLATE_BLOCK_DIAMOND.get()) return Tags.Items.GEMS_DIAMOND;
        return null;
    }

    private void generateTerracottaDyeingRecipes() {
        Block baseTerracottaPlate = ForgeModBlocks.PLATE_BLOCK_TERRACOTTA.get();

        for (Pair<Block, TagKey<Item>> entry : ForgeModBlocks.getTerracottaPlateBlocksDyeingMap()) {
            Block plateBlock = entry.getFirst();
            TagKey<Item> dyeTag = entry.getSecond();
            String blockId = DinnerwareHelper.getBlockId((PlateBlock) plateBlock);

            shaped(RecipeCategory.BUILDING_BLOCKS, plateBlock, 8)
                .pattern("BBB")
                .pattern("BDB")
                .pattern("BBB")
                .define('D', dyeTag)
                .define('B', baseTerracottaPlate)
                .unlockedBy("has_dye", has(dyeTag))
                .unlockedBy("has_base_plate", has(baseTerracottaPlate))
                .unlockedBy("has_plate", has(plateBlock))
                .save(output, ResourceKey.create(Registries.RECIPE, DinnerwareConstants.id(blockId + "_from_dyeing")));

            shapeless(RecipeCategory.BUILDING_BLOCKS, plateBlock, 1)
                .requires(baseTerracottaPlate)
                .requires(dyeTag)
                .unlockedBy("has_dye", has(dyeTag))
                .unlockedBy("has_base_plate", has(baseTerracottaPlate))
                .unlockedBy("has_plate", has(plateBlock))
                .save(output, ResourceKey.create(Registries.RECIPE, DinnerwareConstants.id(blockId + "_from_dyeing_single")));
        }
    }

    private void generateTrayRecipes() {
        var ironTray = ForgeModItems.TRAY_IRON.get();
        shaped(RecipeCategory.TOOLS, ForgeModItems.TRAY_IRON.get())
            .pattern("IPI")
            .define('P', Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE)
            .define('I', Tags.Items.INGOTS_IRON)
            .unlockedBy("has_iron_ingot", has(Tags.Items.INGOTS_IRON))
            .unlockedBy("has_iron_plate", has(Items.HEAVY_WEIGHTED_PRESSURE_PLATE))
            .unlockedBy("has_tray", has(ironTray))
            .save(output);

        var goldTray = ForgeModItems.TRAY_GOLD.get();
        shaped(RecipeCategory.TOOLS, ForgeModItems.TRAY_GOLD.get())
            .pattern("IPI")
            .define('P', Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE)
            .define('I', Tags.Items.INGOTS_GOLD)
            .unlockedBy("has_gold_ingot", has(Tags.Items.INGOTS_GOLD))
            .unlockedBy("has_gold_plate", has(Items.LIGHT_WEIGHTED_PRESSURE_PLATE))
            .unlockedBy("has_tray", has(goldTray))
            .save(output);
    }
}
