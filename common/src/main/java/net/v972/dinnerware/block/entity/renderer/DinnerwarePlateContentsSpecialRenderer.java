package net.v972.dinnerware.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.v972.dinnerware.util.DinnerwareInventoryHelper;
import net.v972.dinnerware.util.DinnerwareRenderHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;

import java.util.function.Consumer;

public final class DinnerwarePlateContentsSpecialRenderer implements
        SpecialModelRenderer<DinnerwarePlateContentsSpecialRenderer.PlateContents> {

    public record PlateContents(ItemStackRenderState[] items, int nonEmptyCount) {}


    @Override
    public @Nullable PlateContents extractArgument(@NotNull ItemStack stack) {
        if (!DinnerwareRenderDepthGuard.tryEnter()) {
            return null;
        }

        try {
            Minecraft minecraft = Minecraft.getInstance();

            if (minecraft.getConnection() == null) {
                return null;
            }

            NonNullList<ItemStack> stacks = DinnerwareInventoryHelper.plateContentFromItem(
                stack, minecraft.getConnection().registryAccess()
            );

            int nonEmptyCount = DinnerwareInventoryHelper.getNonEmptySlotsCount(stacks);

            if (nonEmptyCount == 0) {
                return null;
            }

            ItemStackRenderState[] stackRenderStates = new ItemStackRenderState[stacks.size()];

            for (int i = 0; i < stacks.size(); i++) {
                stackRenderStates[i] = new ItemStackRenderState();

                if (!stacks.get(i).isEmpty()) {
                    minecraft.getItemModelResolver().updateForTopItem(
                        stackRenderStates[i], stacks.get(i), ItemDisplayContext.FIXED,
                        minecraft.level, null, i
                    );
                }
            }

            return new PlateContents(stackRenderStates, nonEmptyCount);
        } finally {
            DinnerwareRenderDepthGuard.exit();
        }
    }

    @Override
    public void submit(PlateContents contents, @NotNull ItemDisplayContext displayContext, @NotNull PoseStack pPoseStack,
                       @NotNull SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int outlineColor) {
        if (contents == null || contents.nonEmptyCount() == 0) {
            return;
        }

        DinnerwareRenderHelper.submitPlateItems(
            pPoseStack, collector, contents.items(), contents.nonEmptyCount(), Direction.SOUTH, light
        );
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer) {
        consumer.accept(new org.joml.Vector3f(-0.5f, -0.5f, -0.5f));
        consumer.accept(new org.joml.Vector3f(0.5f, 0.5f, 0.5f));
    }

    public static final class Unbaked implements SpecialModelRenderer.Unbaked {

        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public @NotNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpecialModelRenderer<?> bake(@NotNull SpecialModelRenderer.BakingContext context) {
            return new DinnerwarePlateContentsSpecialRenderer();
        }
    }
}
