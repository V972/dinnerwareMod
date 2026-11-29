package net.v972.dinnerware.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.world.entity.EntityType;
import net.v972.dinnerware.DinnerwareCommon;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.util.ModTags;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModEntityTypeTagsGenerator extends EntityTypeTagsProvider {
    public ModEntityTypeTagsGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, DinnerwareCommon.MOD_ID);
    }

    @Override
    public @NotNull String getName() {
        return "Common Entity Type Tags: " + DinnerwareConstants.MOD_ID;
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        tag(ModTags.Entities.FRAGILE_PLATE_IGNORED)
            .add(
                EntityType.ITEM,
                EntityType.FISHING_BOBBER,
                EntityType.CAT
            );
    }
}
