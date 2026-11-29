package net.v972.dinnerware.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.v972.dinnerware.datagen.DinnerwareDatagenPaths;
import net.v972.dinnerware.fabric.registry.FabricModItems;
import net.v972.dinnerware.util.ModTags;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public final class FabricItemTagProvider
        extends FabricTagProvider.ItemTagProvider {

    public FabricItemTagProvider(
            FabricDataOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            FabricTagProvider.BlockTagProvider blockTagProvider) {
        super(
            new FabricDataOutput(
                output.getModContainer(),
                DinnerwareDatagenPaths.commonOutput(),
                output.isStrictValidationEnabled()
            ),
            lookupProvider,
            blockTagProvider
        );
    }

    @Override
    public @NotNull String getName() {
        return "Common Item Tags: dinnerware";
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        valueLookupBuilder(ModTags.Items.PLATES_REGULAR)
            .add(FabricModItems.getKnownPlateItemsSet().toArray(Item[]::new));

        valueLookupBuilder(ModTags.Items.PLATES)
            .add(FabricModItems.getKnownPlateItemsSet().toArray(Item[]::new));

        valueLookupBuilder(ModTags.Items.PLATES_ONE_TRAY_LIST)
            .add(FabricModItems.getSurvivalPlateItemsArray());

        valueLookupBuilder(ModTags.Items.TRAYS)
            .add(FabricModItems.getTrayItemsArray());

        valueLookupBuilder(ModTags.Items.FOOD_CONTAINERS)
            .add(Items.BOWL);
        valueLookupBuilder(ModTags.Items.DRINK_CONTAINERS)
            .add(Items.GLASS_BOTTLE);
    }
}