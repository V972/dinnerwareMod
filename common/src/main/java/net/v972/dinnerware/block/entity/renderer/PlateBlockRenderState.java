
package net.v972.dinnerware.block.entity.renderer;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;
import net.v972.dinnerware.block.entity.PlateBlockBlockEntity;

public final class PlateBlockRenderState extends BlockEntityRenderState {

    public Direction facing = Direction.NORTH;
    public int nonEmptyCount;

    public final ItemStackRenderState[] items = new ItemStackRenderState[PlateBlockBlockEntity.SLOT_COUNT];

    public PlateBlockRenderState() {
        for (int i = 0; i < items.length; i++) {
            items[i] = new ItemStackRenderState();
        }
    }
}
