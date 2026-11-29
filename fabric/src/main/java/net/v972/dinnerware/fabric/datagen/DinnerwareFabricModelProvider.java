package net.v972.dinnerware.fabric.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.block.custom.PlateBlock;
import net.v972.dinnerware.datagen.DinnerwareDatagenPaths;
import net.v972.dinnerware.fabric.registry.FabricModBlocks;
import net.v972.dinnerware.fabric.registry.FabricModItems;
import net.v972.dinnerware.item.custom.PlateBlockBlockItem;
import net.v972.dinnerware.item.custom.TrayItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class DinnerwareFabricModelProvider implements DataProvider {

    private final PackOutput.PathProvider blockStates;
    private final PackOutput.PathProvider blockModels;
    private final PackOutput.PathProvider itemModels;
    private final PackOutput.PathProvider clientItems;

    public DinnerwareFabricModelProvider(FabricDataOutput output) {
        FabricDataOutput commonOutput = new FabricDataOutput(
            output.getModContainer(),
            DinnerwareDatagenPaths.commonOutput(),
            output.isStrictValidationEnabled()
        );

        this.blockStates = commonOutput.createPathProvider(
            PackOutput.Target.RESOURCE_PACK,
            "blockstates"
        );

        this.blockModels = commonOutput.createPathProvider(
            PackOutput.Target.RESOURCE_PACK,
            "models/block"
        );

        this.itemModels = commonOutput.createPathProvider(
            PackOutput.Target.RESOURCE_PACK,
            "models/item"
        );

        this.clientItems = commonOutput.createPathProvider(
            PackOutput.Target.RESOURCE_PACK,
            "items"
        );
    }

    @Override
    public @NotNull String getName() {
        return "Common Dinnerware Models and Blockstates";
    }

    @Override
    public @NotNull CompletableFuture<?> run(@NotNull CachedOutput output) {
        List<CompletableFuture<?>> writes = new ArrayList<>();

        // plate block models
        for (Block block : FabricModBlocks.getKnownPlateBlocksIterable()) {
            PlateBlock plateBlock = (PlateBlock) block;

            Identifier blockId = BuiltInRegistries.BLOCK.getKey(plateBlock);

            Identifier materialTexture = getTextureForMaterial(plateBlock.MATERIAL);
            writes.add(save(
                output,
                createPlateBlockModel(plateBlock, materialTexture),
                blockModels.json(blockId)
            ));

            writes.add(save(
                output,
                createPlateBlockState(blockId),
                blockStates.json(blockId)
            ));
        }

        // plate item models
        for (PlateBlockBlockItem item : FabricModItems.getKnownPlateItemsArray()) {
            Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
            PlateBlock plateBlock = (PlateBlock)item.getBlock();
            writes.add(save(
                output,
                createPlateItemModel(getTextureForMaterial(plateBlock.MATERIAL)),
                itemModels.json(itemId)
            ));
            writes.add(save(
                output,
                createClientItemModel(itemId, "plate_contents"),
                clientItems.json(itemId)
            ));
        }

        // tray models
        for (Item item : FabricModItems.getTrayItemsArray()) {
            TrayItem tray = (TrayItem) item;
            Identifier itemId = BuiltInRegistries.ITEM.getKey(tray);
            writes.add(save(
                output,
                createTrayItemModel(getTextureForMaterial(tray.MATERIAL)),
                itemModels.json(itemId)
            ));
            writes.add(save(
                output,
                createClientItemModel(itemId, "tray_contents"),
                clientItems.json(itemId)
            ));
        }

        // icon item
        Identifier iconId = BuiltInRegistries.ITEM.getKey(FabricModItems.icon());
        writes.add(save(
            output,
            createSimpleItemModel(iconId),
            itemModels.json(iconId)
        ));
        writes.add(save(
            output,
            createClientItemModel(iconId, null),
            clientItems.json(iconId)
        ));

        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private static JsonObject createPlateBlockModel(PlateBlock plateBlock, Identifier texture) {
        JsonObject json = new JsonObject();

        json.addProperty(
            "parent",
            DinnerwareConstants.id(
                plateBlock.MATERIAL instanceof RotatedPillarBlock &&
                plateBlock.MATERIAL != Blocks.QUARTZ_BLOCK
                    ? "block/plate_block_column"
                    : "block/plate_block"
            ).toString()
        );

        JsonObject textures = new JsonObject();
        textures.addProperty("0", texture.toString());
        textures.addProperty("particle", texture.toString());

        json.add("textures", textures);

        return json;
    }

    private static JsonObject createPlateBlockState(Identifier blockId) {
        JsonObject json = new JsonObject();
        JsonObject variants = new JsonObject();

        addVariant(variants, "facing=south", blockId, 0);
        addVariant(variants, "facing=west", blockId, 90);
        addVariant(variants, "facing=north", blockId, 180);
        addVariant(variants, "facing=east", blockId, 270);

        json.add("variants", variants);

        return json;
    }

    private static void addVariant(
        JsonObject variants, String key,
        Identifier blockId, int rotationY) {

        JsonObject variant = new JsonObject();

        variant.addProperty(
            "model",
            Identifier.fromNamespaceAndPath(blockId.getNamespace(), "block/" + blockId.getPath()).toString()
        );

        if (rotationY != 0) variant.addProperty("y", rotationY);

        variants.add(key, variant);
    }

    private static JsonObject createPlateItemModel(Identifier texture) {
        JsonObject json = new JsonObject();

        json.addProperty(
            "parent",
            DinnerwareConstants.id("item/plate").toString()
        );

        JsonObject textures = new JsonObject();
        textures.addProperty("0", texture.toString());
        textures.addProperty("particle", texture.toString());

        json.add("textures", textures);

        return json;
    }

    private static JsonObject createTrayItemModel(Identifier texture) {
        JsonObject json = new JsonObject();

        json.addProperty(
            "parent",
            DinnerwareConstants.id("item/tray").toString()
        );

        JsonObject textures = new JsonObject();
        textures.addProperty("0", texture.toString());
        textures.addProperty("particle", texture.toString());

        json.add("textures", textures);

        return json;
    }

    private static JsonObject createSimpleItemModel(Identifier itemId) {
        JsonObject json = new JsonObject();

        json.addProperty("parent", "minecraft:item/generated");

        JsonObject textures = new JsonObject();
        textures.addProperty(
            "layer0",
            DinnerwareConstants.id("item/" + itemId.getPath()).toString()
        );

        json.add("textures", textures);

        return json;
    }

    private static JsonObject createClientItemModel(Identifier itemId, @Nullable String specialRendererType) {
        String modelId = Identifier.fromNamespaceAndPath(
            itemId.getNamespace(), "item/" + itemId.getPath()
        ).toString();

        JsonObject baseModel = new JsonObject();

        baseModel.addProperty("type", "minecraft:model");
        baseModel.addProperty("model", modelId);

        JsonObject json = new JsonObject();
        if ("tray_contents".equals(specialRendererType)) {
            json.addProperty("oversized_in_gui", true);
        }

        if (specialRendererType == null) {
            json.add("model", baseModel);
            return json;
        }

        JsonObject renderer = new JsonObject();
        renderer.addProperty(
                "type",
                DinnerwareConstants.id(specialRendererType).toString()
        );

        JsonObject specialModel = new JsonObject();
        specialModel.addProperty("type", "minecraft:special");
        specialModel.addProperty("base", modelId);
        specialModel.add("model", renderer);

        JsonArray models = new JsonArray();
        models.add(baseModel);
        models.add(specialModel);

        JsonObject composite = new JsonObject();
        composite.addProperty("type", "minecraft:composite");
        composite.add("models", models);

        json.add("model", composite);
        return json;
    }

    private static Identifier getTextureForMaterial(Block material) {
        Identifier materialId = BuiltInRegistries.BLOCK.getKey(material);

        if (materialId == BuiltInRegistries.BLOCK.getDefaultKey())
            throw new IllegalStateException("Material block is not registered: " + material);

        boolean useTopTexture =
            material == Blocks.QUARTZ_BLOCK ||
            material instanceof RotatedPillarBlock;

        return Identifier.fromNamespaceAndPath(
            materialId.getNamespace(),
            "block/" + materialId.getPath() + (useTopTexture ? "_top" : "")
        );
    }

    private static CompletableFuture<?> save(CachedOutput output, JsonObject json, Path path) {
        return DataProvider.saveStable(output, json, path);
    }
}