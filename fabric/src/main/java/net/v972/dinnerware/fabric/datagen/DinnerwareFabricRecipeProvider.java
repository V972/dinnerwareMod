package net.v972.dinnerware.fabric.datagen;

import com.mojang.datafixers.util.Pair;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.block.custom.PlateBlock;
import net.v972.dinnerware.fabric.registry.FabricModBlocks;
import net.v972.dinnerware.fabric.registry.FabricModItems;
import net.v972.dinnerware.registry.PlateDefinition;
import net.v972.dinnerware.util.DinnerwareHelper;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public final class DinnerwareFabricRecipeProvider extends FabricRecipeProvider {

    public DinnerwareFabricRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public @NotNull String getName() {
        return "Dinnerware Fabric Recipes";
    }

    @Override
    protected @NotNull RecipeProvider createRecipeProvider(HolderLookup.@NotNull Provider registries,
                                                           @NotNull RecipeOutput exporter) {
        return new DinnerwareRecipes(registries, exporter);
    }

    private static final class DinnerwareRecipes extends RecipeProvider {
        private DinnerwareRecipes(HolderLookup.Provider registries, RecipeOutput output) {
            super(registries, output);
        }

        @Override
        public void buildRecipes() {
            generatePlateRecipes(output);
            generateTerracottaDyeingRecipes(output);
            generateTrayRecipes(output);
        }


        private void generatePlateRecipes(RecipeOutput writer) {
            for (Block block : FabricModBlocks.getKnownPlateBlocksIterable()) {
                PlateBlock plateBlock = (PlateBlock) block;

                var recipe = shaped(RecipeCategory.BUILDING_BLOCKS, plateBlock, plateBlock.CRAFTING_AMOUNT);

                // special case for iron to NOT override vanilla bucket
                if (plateBlock == FabricModBlocks.plateBlock(PlateDefinition.IRON)) {
                    recipe.pattern("MMM");
                } else {
                    recipe.pattern("M M")
                          .pattern(" M ");
                }
                if (plateBlock == FabricModBlocks.plateBlock(PlateDefinition.QUARTZ)) {
                    recipe.define('M', ConventionalItemTags.QUARTZ_GEMS);
                } else if (plateBlock == FabricModBlocks.plateBlock(PlateDefinition.IRON)) {
                    recipe.define('M', ConventionalItemTags.IRON_INGOTS);
                } else if (plateBlock == FabricModBlocks.plateBlock(PlateDefinition.GOLD)) {
                    recipe.define('M', ConventionalItemTags.GOLD_INGOTS);
                } else if (plateBlock == FabricModBlocks.plateBlock(PlateDefinition.DIAMOND)) {
                    recipe.define('M', ConventionalItemTags.DIAMOND_GEMS);
                } else {
                    recipe.define('M', plateBlock.CRAFTING_MATERIAL.get());
                }

                recipe.unlockedBy("has_plate", has(plateBlock.asItem())); // Unlock by the plate itself,
                addMaterialUnlock(recipe, plateBlock);                          // OR by its crafting material.

                recipe.save(writer);
            }
        }

        private void generateTerracottaDyeingRecipes(RecipeOutput writer) {
            Block baseTerracottaPlate = FabricModBlocks.plateBlock(PlateDefinition.TERRACOTTA);

            for (Pair<Block, TagKey<Item>> pair : FabricModBlocks.getTerracottaPlateBlocksDyeingMap()) {
                PlateBlock plateBlock = (PlateBlock)pair.getFirst();
                TagKey<Item> dyeTag = pair.getSecond();

                String blockId = DinnerwareHelper.getBlockId(plateBlock);

                var dyeRes = shaped(RecipeCategory.BUILDING_BLOCKS, plateBlock, 8);
                dyeRes
                    .pattern("BBB")
                    .pattern("BDB")
                    .pattern("BBB")
                    .define('D', dyeTag)
                    .define('B', baseTerracottaPlate)
                    .unlockedBy("has_dye", has(dyeTag))
                    .unlockedBy("has_base_plate", has(baseTerracottaPlate))
                    .unlockedBy("has_plate", has(plateBlock))
                    .save(writer, ResourceKey.create(Registries.RECIPE,
                        DinnerwareConstants.id(blockId + "_from_dyeing")
                    ));

                var dyeResSingle = shapeless(RecipeCategory.BUILDING_BLOCKS, plateBlock, 1);
                dyeResSingle
                    .requires(baseTerracottaPlate)
                    .requires(dyeTag)
                    .unlockedBy("has_dye", has(dyeTag))
                    .unlockedBy("has_base_plate", has(baseTerracottaPlate))
                    .unlockedBy("has_plate", has(plateBlock))
                    .save(writer, ResourceKey.create(Registries.RECIPE,
                        DinnerwareConstants.id(blockId + "_from_dyeing_single")
                    ));
            }
        }

        private void generateTrayRecipes(RecipeOutput writer) {
            var ironRes = shaped(RecipeCategory.TOOLS, FabricModItems.ironTray());
            ironRes
                .pattern("IPI")
                .define('P', Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE)
                .define('I', ConventionalItemTags.IRON_INGOTS)
                .unlockedBy("has_iron_ingot", has(ConventionalItemTags.IRON_INGOTS))
                .unlockedBy("has_iron_plate", has(Items.HEAVY_WEIGHTED_PRESSURE_PLATE))
                .unlockedBy("has_tray", has(FabricModItems.ironTray().asItem()))
                .save(writer);

            var goldRes = shaped(RecipeCategory.TOOLS, FabricModItems.goldTray());
            goldRes
                .pattern("IPI")
                .define('P', Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE)
                .define('I', ConventionalItemTags.GOLD_INGOTS)
                .unlockedBy("has_gold_ingot", has(ConventionalItemTags.GOLD_INGOTS))
                .unlockedBy("has_gold_plate", has(Items.LIGHT_WEIGHTED_PRESSURE_PLATE))
                .unlockedBy("has_tray", has(FabricModItems.goldTray().asItem()))
                .save(writer);
        }


        private void addMaterialUnlock(ShapedRecipeBuilder recipe, PlateBlock plateBlock) {
            if (plateBlock == FabricModBlocks.plateBlock(PlateDefinition.QUARTZ)) {
                recipe.unlockedBy("has_material", has(ConventionalItemTags.QUARTZ_GEMS));
            } else if (plateBlock == FabricModBlocks.plateBlock(PlateDefinition.IRON)) {
                recipe.unlockedBy("has_material", has(ConventionalItemTags.IRON_INGOTS));
            } else if (plateBlock == FabricModBlocks.plateBlock(PlateDefinition.GOLD)) {
                recipe.unlockedBy("has_material", has(ConventionalItemTags.GOLD_INGOTS));
            } else if (plateBlock == FabricModBlocks.plateBlock(PlateDefinition.DIAMOND)) {
                recipe.unlockedBy("has_material", has(ConventionalItemTags.DIAMOND_GEMS));
            } else {
                recipe.unlockedBy("has_material", has(plateBlock.MATERIAL.asItem()));
            }
        }
    }
}