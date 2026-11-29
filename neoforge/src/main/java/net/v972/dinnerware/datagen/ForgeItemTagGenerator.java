package net.v972.dinnerware.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.forge.registry.ForgeModItems;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public final class ForgeItemTagGenerator extends ItemTagsProvider {
    public ForgeItemTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, DinnerwareConstants.MOD_ID);
    }

    @Override
    public @NotNull String getName() {
        return "Forge Item Tags: " + DinnerwareConstants.MOD_ID;
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider pProvider) {
        this.tag(ItemTags.PIGLIN_LOVED)
            .replace(false)
            .add(
                ForgeModItems.PLATE_ITEM_GOLD.get(),
                ForgeModItems.TRAY_GOLD.get()
            );
    }
}