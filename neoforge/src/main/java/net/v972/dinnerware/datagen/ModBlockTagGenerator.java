package net.v972.dinnerware.datagen;

import net.minecraft.world.level.block.Blocks;
import net.v972.dinnerware.DinnerwareCommon;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagGenerator extends BlockTagsProvider {
    public ModBlockTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, DinnerwareCommon.MOD_ID);
    }

    @Override
    public @NotNull String getName() {
        return "Common Block Tags: " + DinnerwareConstants.MOD_ID;
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider pProvider) {
        this.tag(ModTags.Blocks.PLATE_SOFT_BREAKERS)
            .add(
                Blocks.END_ROD,
                Blocks.SPONGE,
                Blocks.WET_SPONGE
            );
    }
}
