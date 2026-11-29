package net.v972.dinnerware.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.v972.dinnerware.DinnerwareConstants;
import net.v972.dinnerware.forge.registry.ForgeModItems;
import net.v972.dinnerware.util.ModTags;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModItemTagGenerator extends ItemTagsProvider {
    public ModItemTagGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, DinnerwareConstants.MOD_ID);
    }

    @Override
    public @NotNull String getName() {
        return "Common Item Tags: " + DinnerwareConstants.MOD_ID;
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider pProvider) {
        this.tag(ModTags.Items.PLATES_REGULAR).add(ForgeModItems.getKnownPlateItemsArray());
        this.tag(ModTags.Items.PLATES).add(ForgeModItems.getKnownPlateItemsArray());

        this.tag(ModTags.Items.PLATES_ONE_TRAY_LIST).add(ForgeModItems.getSurvivalPlateItemsArray());

        this.tag(ModTags.Items.TRAYS).add(ForgeModItems.getTrayItemsArray());

        this.tag(ModTags.Items.FOOD_CONTAINERS).add(Items.BOWL);
        this.tag(ModTags.Items.DRINK_CONTAINERS).add(Items.GLASS_BOTTLE);
    }
}
