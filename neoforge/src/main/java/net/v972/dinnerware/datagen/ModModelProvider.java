package net.v972.dinnerware.datagen;

import com.google.gson.JsonObject;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.renderer.block.model.VariantMutator;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.core.Direction;
import com.mojang.math.Quadrant;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.block.custom.PlateBlock;
import net.v972.dinnerware.block.entity.renderer.DinnerwarePlateContentsSpecialRenderer;
import net.v972.dinnerware.block.entity.renderer.DinnerwareTrayContentsSpecialRenderer;
import net.v972.dinnerware.forge.registry.ForgeModBlocks;
import net.v972.dinnerware.forge.registry.ForgeModItems;
import net.v972.dinnerware.item.custom.PlateBlockBlockItem;
import net.v972.dinnerware.item.custom.TrayItem;
import org.jetbrains.annotations.NotNull;

public final class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, DinnerwareConstants.MOD_ID);
    }

    @Override
    protected void registerModels(@NotNull BlockModelGenerators blockModels, @NotNull ItemModelGenerators itemModels) {
        registerPlateBlocks(blockModels);
        registerPlateItems(itemModels);
        registerTrays(itemModels);
        registerIcon(itemModels);
    }

    private static void registerPlateBlocks(BlockModelGenerators generator) {
        for (Block block : ForgeModBlocks.getKnownPlateBlocksIterable()) {
            PlateBlock plate = (PlateBlock)block;
            Identifier model = ModelLocationUtils.getModelLocation(plate);

            generator.modelOutput.accept(model, () ->
                DinnerwareDatagenHelper.texturedModel(
                    DinnerwareDatagenHelper.getPlateParent(plate.MATERIAL),
                    DinnerwareDatagenHelper.getTextureForModel(plate.MATERIAL)
                )
            );

            generator.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(plate,
                    BlockModelGenerators.variant(new Variant(model)))
                    .with(PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING)
                        .select(Direction.SOUTH, BlockModelGenerators.NOP)
                        .select(Direction.WEST, VariantMutator.Y_ROT.withValue(Quadrant.R90))
                        .select(Direction.NORTH, VariantMutator.Y_ROT.withValue(Quadrant.R180))
                        .select(Direction.EAST, VariantMutator.Y_ROT.withValue(Quadrant.R270)))
            );
        }
    }

    private static void registerPlateItems(ItemModelGenerators generator) {
        for (PlateBlockBlockItem item : ForgeModItems.getKnownPlateItemsArray()) {
            Identifier model = ModelLocationUtils.getModelLocation(item);
            PlateBlock plate = (PlateBlock)item.getBlock();

            generator.modelOutput.accept(model, () ->
                DinnerwareDatagenHelper.texturedModel(
                    DinnerwareConstants.id("item/plate"),
                    DinnerwareDatagenHelper.getTextureForModel(plate.MATERIAL)));
            generator.itemModelOutput.accept(item,
                ItemModelUtils.composite(
                    ItemModelUtils.plainModel(model),
                    ItemModelUtils.specialModel(model,
                        new DinnerwarePlateContentsSpecialRenderer.Unbaked())
                ));
        }
    }

    private static void registerTrays(ItemModelGenerators generator) {
        for (TrayItem item : ForgeModItems.getTrayItemsArray()) {
            Identifier model = ModelLocationUtils.getModelLocation(item);
            generator.modelOutput.accept(model, () ->
                DinnerwareDatagenHelper.texturedModel(
                    DinnerwareConstants.id("item/tray"),
                    DinnerwareDatagenHelper.getTextureForModel(item.MATERIAL)));
            generator.itemModelOutput.accept(
                item,
                ItemModelUtils.composite(
                    ItemModelUtils.plainModel(model),
                    ItemModelUtils.specialModel(model, new DinnerwareTrayContentsSpecialRenderer.Unbaked())
                ),
                new ClientItem.Properties(true, true, 1.0F)
            );
        }
    }

    private static void registerIcon(ItemModelGenerators generator) {
        Item icon = ForgeModItems.icon();
        Identifier model = ModelLocationUtils.getModelLocation(icon);
        generator.modelOutput.accept(model,
        () -> {
            JsonObject json = new JsonObject();
            json.addProperty("parent", "minecraft:item/generated");
            JsonObject textures = new JsonObject();
            textures.addProperty("layer0",
                DinnerwareConstants.id("item/" + BuiltInRegistries.ITEM.getKey(icon).getPath()).toString());
            json.add("textures", textures);
            return json;
        });
        generator.itemModelOutput.accept(icon, ItemModelUtils.plainModel(model));
    }
}
