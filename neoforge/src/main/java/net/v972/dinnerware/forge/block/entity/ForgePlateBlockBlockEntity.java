package net.v972.dinnerware.forge.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.v972.dinnerware.block.entity.PlateBlockBlockEntity;
import net.v972.dinnerware.forge.inventory.ForgePlateInventoryItemHandler;
import org.jetbrains.annotations.NotNull;

public class ForgePlateBlockBlockEntity extends PlateBlockBlockEntity {
    private final ResourceHandler<ItemResource> itemHandler = new ForgePlateInventoryItemHandler(this.getInventory());

    public ForgePlateBlockBlockEntity(BlockPos pos, BlockState blockState) {
        super(pos, blockState);
    }

    public ResourceHandler<ItemResource> getItemHandler() {
        return itemHandler;
    }

    @Override
    public void handleUpdateTag(@NotNull ValueInput input) {
        loadClientData(input);
    }

    @Override
    public void onDataPacket(@NotNull Connection net, @NotNull ValueInput input) {
        loadClientData(input);
    }
}