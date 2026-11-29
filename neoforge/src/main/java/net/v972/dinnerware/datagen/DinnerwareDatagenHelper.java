package net.v972.dinnerware.datagen;

import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.v972.dinnerware.DinnerwareConstants;
import org.jetbrains.annotations.NotNull;

public final class DinnerwareDatagenHelper {
    private DinnerwareDatagenHelper() {}

    public static Identifier getPlateParent(Block material) {
        return DinnerwareConstants.id(material instanceof RotatedPillarBlock && material != Blocks.QUARTZ_BLOCK
            ? "block/plate_block_column"
            : "block/plate_block"
        );
    }

    public static JsonObject texturedModel(Identifier parent, Identifier texture) {
        JsonObject json = new JsonObject();
        json.addProperty("parent", parent.toString());
        JsonObject textures = new JsonObject();
        textures.addProperty("0", texture.toString());
        textures.addProperty("particle", texture.toString());
        json.add("textures", textures);
        return json;
    }

    public static @NotNull Identifier getTextureForModel(Block material) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(material);
        if (id.equals(BuiltInRegistries.BLOCK.getDefaultKey())) {
            throw new IllegalStateException("Unregistered plate/tray material: " + material);
        }
        boolean top = material == Blocks.QUARTZ_BLOCK || material instanceof RotatedPillarBlock;
        return Identifier.fromNamespaceAndPath(id.getNamespace(),
                "block/" + id.getPath() + (top ? "_top" : ""));
    }
}