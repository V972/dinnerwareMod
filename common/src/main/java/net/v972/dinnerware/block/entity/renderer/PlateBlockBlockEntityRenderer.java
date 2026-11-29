package net.v972.dinnerware.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.v972.dinnerware.block.entity.PlateBlockBlockEntity;
import net.v972.dinnerware.util.DinnerwareRenderHelper;
import org.jetbrains.annotations.NotNull;

public class PlateBlockBlockEntityRenderer implements BlockEntityRenderer<PlateBlockBlockEntity, PlateBlockRenderState> {

    private final ItemModelResolver itemModelResolver;

    public PlateBlockBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = Minecraft.getInstance().getItemModelResolver();
    }

    @Override
    public PlateBlockRenderState createRenderState() {
        return new PlateBlockRenderState();
    }

    @Override
    public void extractRenderState(PlateBlockBlockEntity blockEntity, PlateBlockRenderState state, float partialTick,
                                    @NotNull Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPos, crumblingOverlay);

        state.facing = blockEntity.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);

        NonNullList<ItemStack> stacks = blockEntity.getInventoryStacks();
        state.nonEmptyCount = 0;

        for (int i = 0; i < state.items.length; i++) {
            ItemStack stack = stacks.get(i);

            if (stack.isEmpty()) {
                state.items[i].clear();
                continue;
            }

            state.nonEmptyCount++;

            itemModelResolver.updateForTopItem(
                state.items[i], stack, ItemDisplayContext.FIXED, blockEntity.getLevel(), null, i
            );
        }
    }

    @Override
    public void submit(PlateBlockRenderState state, @NotNull PoseStack poseStack,
                       @NotNull SubmitNodeCollector collector, @NotNull CameraRenderState cameraState) {
        if (state.nonEmptyCount == 0) {
            return;
        }

        DinnerwareRenderHelper.submitPlateItems(
            poseStack, collector, state.items, state.nonEmptyCount, state.facing, state.lightCoords
        );
    }
}
