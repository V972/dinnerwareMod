package net.v972.dinnerware.datagen;

import net.neoforged.fml.common.EventBusSubscriber;
import net.v972.dinnerware.DinnerwareCommon;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = DinnerwareCommon.MOD_ID)
public final class DataGenerators {
    private DataGenerators() {}

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        event.createProvider(ModRecipeProvider.Runner::new);

        event.createBlockAndItemTags(
            (output, lookup) ->
                new ModBlockTagGenerator(new PackOutput(DinnerwareDatagenPaths.commonOutput()), lookup),
            (output, lookup, blockTags) ->
                new ModItemTagGenerator(new PackOutput(DinnerwareDatagenPaths.commonOutput()), lookup)
        );
        event.createProvider(ForgeBlockTagGenerator::new);
        event.createProvider(ForgeItemTagGenerator::new);

        event.createProvider((output, lookup) ->
            new ModEntityTypeTagsGenerator(new PackOutput(DinnerwareDatagenPaths.commonOutput()), lookup));

        event.createProvider((output, lookup) ->
            new ModAdvancementProvider(new PackOutput(DinnerwareDatagenPaths.commonOutput()), lookup));

        event.createProvider((output, lookup) ->
            ModLootTableProvider.create(new PackOutput(DinnerwareDatagenPaths.commonOutput()), lookup));

        event.createProvider((output, lookup) ->
            new ModModelProvider(new PackOutput(DinnerwareDatagenPaths.commonOutput())));
    }
}
