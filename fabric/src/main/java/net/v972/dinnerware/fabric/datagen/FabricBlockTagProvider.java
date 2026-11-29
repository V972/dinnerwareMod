package net.v972.dinnerware.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Blocks;
import net.v972.dinnerware.datagen.DinnerwareDatagenPaths;
import net.v972.dinnerware.util.ModTags;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public final class FabricBlockTagProvider extends FabricTagProvider.BlockTagProvider {

    public FabricBlockTagProvider(
            FabricDataOutput output,
            CompletableFuture<HolderLookup.Provider>
            lookupProvider) {
        super(
            new FabricDataOutput(
                output.getModContainer(),
                DinnerwareDatagenPaths.commonOutput(),
                output.isStrictValidationEnabled()
            ),
            lookupProvider
        );
    }

    @Override
    public @NotNull String getName() {
        return "Common Block Tags: dinnerware";
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        valueLookupBuilder(ModTags.Blocks.PLATE_SOFT_BREAKERS)
            .add(Blocks.END_ROD)
            .add(Blocks.SPONGE)
            .add(Blocks.WET_SPONGE);
    }
}