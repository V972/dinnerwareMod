package net.v972.dinnerware.block.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.v972.dinnerware.util.DinnerwareInventoryHelper;
import net.v972.dinnerware.util.DinnerwareRenderHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

public final class DinnerwareTrayContentsSpecialRenderer implements
        SpecialModelRenderer<DinnerwareTrayContentsSpecialRenderer.TrayContents> {

    public record TrayEntry(ItemStackRenderState emptyModel, ItemStackRenderState fullModel, int count) {}
    public record TrayContents(TrayEntry[] entries, int topStackIndex, float firstPersonCounterOffset) {}

    @Override
    public @Nullable TrayContents extractArgument(@NotNull ItemStack tray) {
        if (!DinnerwareRenderDepthGuard.tryEnter()) {
            return null;
        }

        try {
            Minecraft minecraft = Minecraft.getInstance();

            NonNullList<ItemStack> stacks = DinnerwareInventoryHelper.trayContentFromItem(tray);

            int topStackIndex = -1;
            for (int i = stacks.size() - 1; i >= 0; i--) {
                if (!stacks.get(i).isEmpty()) {
                    topStackIndex = i;
                    break;
                }
            }

            if (topStackIndex < 0) {
                return null;
            }

            TrayEntry[] entries = new TrayEntry[stacks.size()];

            for (int i = 0; i < stacks.size(); i++) {
                ItemStack stack = stacks.get(i);

                if (stack.isEmpty()) {
                    continue;
                }

                ItemStackRenderState emptyModel = new ItemStackRenderState();

                minecraft.getItemModelResolver().updateForTopItem(
                    emptyModel, DinnerwareRenderHelper.copyWithoutPlateContents(stack),
                    ItemDisplayContext.FIXED, minecraft.level, null, i
                );

                ItemStackRenderState fullModel = null;

                if (i == topStackIndex) {
                    fullModel = new ItemStackRenderState();

                    minecraft.getItemModelResolver().updateForTopItem(
                        fullModel, stack,
                        ItemDisplayContext.FIXED, minecraft.level, null, i
                    );
                }

                entries[i] = new TrayEntry(emptyModel, fullModel, stack.getCount());
            }

            return new TrayContents(entries, topStackIndex, DinnerwareRenderHelper.getTrayCounterOffset(stacks));
        } finally {
            DinnerwareRenderDepthGuard.exit();
        }
    }

    @Override
    public void submit(TrayContents contents, @NotNull ItemDisplayContext displayContext, @NotNull PoseStack poseStack,
                       @NotNull SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int outlineColor) {
        if (contents == null) {
            return;
        }

        DinnerwareRenderHelper.submitTrayItems(
            poseStack, collector, contents.entries(), contents.topStackIndex(),
            contents.firstPersonCounterOffset(), displayContext, light, overlay
        );
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        // Provisional bounds; verify with tall plate towers.
        output.accept(new Vector3f(-1.0f, -1.0f, -1.0f));
        output.accept(new Vector3f(1.0f, 4.0f, 1.0f));
    }

    public static final class Unbaked implements SpecialModelRenderer.Unbaked {

        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public @NotNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpecialModelRenderer<?> bake(@NotNull SpecialModelRenderer.BakingContext context) {
            return new DinnerwareTrayContentsSpecialRenderer();
        }
    }
}
