package net.v972.dinnerware.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.v972.dinnerware.block.entity.PlateBlockBlockEntity;
import net.v972.dinnerware.config.DinnerwareConfig;
import org.jetbrains.annotations.NotNull;
import net.v972.dinnerware.block.entity.renderer.DinnerwareTrayContentsSpecialRenderer.TrayEntry;

import java.util.function.Consumer;

public final class DinnerwareRenderHelper {
    private DinnerwareRenderHelper() {
    }

    public static void submitTrayItems(PoseStack poseStack, SubmitNodeCollector collector, TrayEntry[] entries,
                                       int topStackIndex, float firstPersonCounterOffset, ItemDisplayContext displayContext,
                                       int light, int overlay) {

        // Initial offset so the plate doesn't float above the tray.
        float currentY = -0.01f;

        // The following comments are for others who want to understand wtf are all these calculations and what they do,
        // including my future self.
        //
        // In first person the tray renders much closer to the head to be in the view so plates fill the view
        // faster than they do in 3rd person. To counter this, for plate towers higher than roughly 5 plates
        // we calculate a counter-offset to make top plates be roughly under the crosshair. That being said,
        // plate tower that's so tall you can't see is still funny af, so we stop countering at 16,
        // because at that point you need to get your screen filled to get the message, buddy.
        if (DinnerwareConfig.trayDynamicPlateOffset() &&
            (displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND ||
            displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND)) {

            // More info at @getTrayCounterOffset()
            currentY -= firstPersonCounterOffset;
        }

        for (int i = 0; i < entries.length; i++) {
            TrayEntry entry = entries[i];
            if (entry == null) continue;

            currentY += 0.05f;

            for (int j = 0; j < entry.count(); j++) {
                currentY += j == 0 ? 0 : 0.025f;

                poseStack.pushPose();

                // Move to the center.
                poseStack.translate(0.5f, currentY, 0.5f);

                // Rotate based on facing (facing south to face away from player). // 1.21.11: no longer needed
                //poseStack.mulPose(Axis.YP.rotationDegrees(180));

                // Lie flat.
                poseStack.mulPose(Axis.XP.rotationDegrees(90));

                // Scale down.
                poseStack.scale(0.45f, 0.45f, 0.45f);

                boolean isTopPlate = i == topStackIndex && j == entry.count() - 1;
                ItemStackRenderState renderState = isTopPlate ? entry.fullModel() : entry.emptyModel();

                if (renderState != null && !renderState.isEmpty()) {
                    renderState.submit(poseStack, collector, light, overlay, 0);
                }

                poseStack.popPose();
            }
        }
    }


    public static ItemStack copyWithoutPlateContents(ItemStack stack) {
        TypedEntityData<BlockEntityType<?>> blockEntityData = stack.get(DataComponents.BLOCK_ENTITY_DATA);

        if (blockEntityData == null || !blockEntityData.contains(PlateBlockBlockEntity.ITEMS_TAG)) {
            return stack;
        }

        ItemStack copy = stack.copy();
        CompoundTag tag = blockEntityData.copyTagWithoutId();
        tag.remove(PlateBlockBlockEntity.ITEMS_TAG);

        copy.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(blockEntityData.type(), tag));

        return copy;
    }


    private static int getPlateTowerCount(NonNullList<ItemStack> pStacks) {
        int sum = 0;
        for (ItemStack itemStack : pStacks) {
            if (itemStack.isEmpty()) continue;
            sum += itemStack.getCount();
        }
        return sum;
    }

    private static float getPlateTowerHeight(NonNullList<ItemStack> stacks, int startPlate, int limit) {
        float offset = startPlate == 0 ? -0.01f : 0.0f;

        int plateIndex = 0;     // actual plate number in tower
        int counted = 0;        // how many plates processed

        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) continue;

            for (int stackIndex = 0; stackIndex < stack.getCount(); stackIndex++) {
                if (plateIndex >= startPlate && counted < limit) {

                    if (stackIndex == 0) offset += 0.05f; // first plate of a stack adds base spacing
                    if (stackIndex > 0) offset += 0.025f; // extra plates inside same stack add smaller one

                    counted++;
                }

                plateIndex++;

                if (counted >= limit) return offset;
            }
        }

        return offset;
    }

    public static float getTrayCounterOffset(NonNullList<ItemStack> stacks) {
        int plateTowerCount = getPlateTowerCount(stacks);
        float estimatedPlateTowerY = getPlateTowerHeight(stacks, 0, plateTowerCount);

        // since plates can be mixed and matched in diff stacks, 5 plates can be as low as 0.14 and as high as 0.24,
        // so 0.21 feels like a good middle ground that doesn't counter-offsets too early nor too late...I hope.
        if (plateTowerCount > 5 && estimatedPlateTowerY > 0.21f) {

            // we get how much plates we need to calculate counter-offset for,
            // from 6th until 16th, so between 1 (6-5) and 11 (16-5) and subtract it.
            int platesCountToOffset = Math.min(plateTowerCount - 5, 11);
            return getPlateTowerHeight(stacks, 5, platesCountToOffset);
        }

        return 0.0f;
    }

    // ===============================================================

    public static void submitPlateItems(PoseStack pPoseStack, SubmitNodeCollector collector, ItemStackRenderState[] pItems,
                                        int pNonEmptyCount, Direction pFacing, int pLightLevel) {
        switch (pNonEmptyCount) {
            case 1 -> {
                int firstNonEmptySlot = -1;
                for (int i = 0; i < pItems.length; i++) {
                    if (!pItems[i].isEmpty()) {
                        firstNonEmptySlot = i;
                        break;
                    }
                }
                if (firstNonEmptySlot < 0) return;

                submitItem(
                    pPoseStack, collector,
                    pItems[firstNonEmptySlot], pFacing, pLightLevel,
                    0.045f,
                    (PoseStack p) -> {}
                );
            }
            case 2 -> submitTwoItems(
                pPoseStack, collector,
                pItems, pFacing, pLightLevel
            );
            case 3 -> submitThreeItems(
                pPoseStack, collector,
                pItems, pFacing, pLightLevel
            );
        }
    }

    private static void submitTwoItems(PoseStack pPoseStack, SubmitNodeCollector collector, ItemStackRenderState[] pItems,
                                       Direction pFacing, int pLightLevel) {

        ItemStackRenderState extraDish = pItems[2];

        if (!extraDish.isEmpty()) {
            submitItem(
                pPoseStack, collector,
                extraDish, pFacing, pLightLevel,
                0.085f,
                DinnerwareRenderHelper::positionExtraDish
            );

            int slot = !pItems[0].isEmpty() ? 0 : 1;
            ItemStackRenderState leftOverDish = pItems[slot];

            submitItem(
                pPoseStack, collector,
                leftOverDish, pFacing, pLightLevel,
                0.045f,
                (PoseStack p) -> {}
            );
        } else {
            boolean rtl = DinnerwareConfig.rightToLeft();

            ItemStackRenderState mainDish = pItems[0];
            submitItem(
                pPoseStack, collector,
                mainDish, pFacing, pLightLevel,
                0.045f,
                (PoseStack p) -> positionMainDish(p, false, rtl)
            );

            ItemStackRenderState sideDish = pItems[1];
            submitItem(
                pPoseStack, collector,
                sideDish, pFacing, pLightLevel,
                0.07f,
                (PoseStack p) -> positionSideDish(p, false, rtl)
            );
        }
    }

    private static void submitThreeItems(PoseStack pPoseStack, SubmitNodeCollector collector, ItemStackRenderState[] pItems,
                                         Direction pFacing, int pLightLevel) {

        boolean rtl = DinnerwareConfig.rightToLeft();

        for (int slot = 0; slot < pItems.length; slot++) {
            float yLevel = switch (slot) {
                case 1 -> 0.07f;
                case 2 -> 0.085f;
                default -> 0.045f;
            };

            Consumer<PoseStack> precisePositioner = switch (slot) {
                case 0 -> (PoseStack p) -> positionMainDish(p, true, rtl);
                case 1 -> (PoseStack p) -> positionSideDish(p, true, rtl);
                case 2 -> DinnerwareRenderHelper::positionExtraDish;
                default -> (PoseStack p) -> {};
            };

            submitItem(
                pPoseStack, collector,
                pItems[slot], pFacing, pLightLevel,
                yLevel,
                precisePositioner
            );
        }
    }

    private static void submitItem(PoseStack pPoseStack, SubmitNodeCollector collector, ItemStackRenderState pItem,
                                   Direction pFacing, int pLightLevel, float y, Consumer<PoseStack> precisePositioner) {
        if (pItem.isEmpty()) return;

        pPoseStack.pushPose();

        // Move to the center
        pPoseStack.translate(0.5f, y, 0.5f);

        // Rotate based on facing
        switch (pFacing) {
            case NORTH -> {} // pPoseStack.mulPose(Axis.YP.rotationDegrees(0));
            case WEST -> pPoseStack.mulPose(Axis.YP.rotationDegrees(90));
            case SOUTH -> pPoseStack.mulPose(Axis.YP.rotationDegrees(180));
            case EAST -> pPoseStack.mulPose(Axis.YN.rotationDegrees(90));
        }

        // Lie flat
        pPoseStack.mulPose(Axis.XP.rotationDegrees(90));

        // Precise positioning
        precisePositioner.accept(pPoseStack);

        // Scale down
        pPoseStack.scale(0.4f, 0.4f, 0.4f);

        pItem.submit(pPoseStack, collector, pLightLevel, OverlayTexture.NO_OVERLAY, 0);

        pPoseStack.popPose();
    }

    // ---------------------------------------------------------

    private static void positionSideDish(PoseStack pPoseStack, boolean lower, boolean mirrored) {
        // Move to plate edge
        pPoseStack.translate(
            mirrored ? 0.15f : -0.15f,
            lower ? -0.05f : 0f, -0.01f);

        // Rotate
        pPoseStack.mulPose(
            mirrored
                ? Axis.ZP.rotationDegrees(300)
                : Axis.ZN.rotationDegrees(30)
        );

        // Tilt against plate edge
        if (mirrored) {
            pPoseStack.mulPose(Axis.YP.rotationDegrees(15));
            pPoseStack.mulPose(Axis.XN.rotationDegrees(15));
        } else {
            pPoseStack.mulPose(Axis.YN.rotationDegrees(15));
            pPoseStack.mulPose(Axis.XP.rotationDegrees(15));
        }
    }

    private static void positionMainDish(PoseStack pPoseStack, boolean lower, boolean mirrored) {
        // Move to plate edge
        pPoseStack.translate(
            mirrored ? -0.075f : 0.05f,
            lower ? -0.05f : 0f, -0.01f);

        // Rotate
        if (!mirrored)
            pPoseStack.mulPose(Axis.ZP.rotationDegrees(90));

        // Tilt against plate edge
        pPoseStack.mulPose(Axis.YN.rotationDegrees(10));
        pPoseStack.mulPose(Axis.XP.rotationDegrees(10));
    }

    private static void positionExtraDish(PoseStack pPoseStack) {
        // Move to plate edge
        pPoseStack.translate(0f, 0.2f, -0.01f);

        // Rotate
        pPoseStack.mulPose(Axis.ZP.rotationDegrees(40));

        // Tilt against plate edge
        pPoseStack.mulPose(Axis.YP.rotationDegrees(20));
        pPoseStack.mulPose(Axis.XN.rotationDegrees(20));
    }

    // ---------------------------------------------------------

    public static int getLightLevel(@NotNull Level level, BlockPos pos) {
        int bLight = level.getBrightness(LightLayer.BLOCK, pos);
        int sLight = level.getBrightness(LightLayer.SKY, pos);
        return LightTexture.pack(bLight, sLight);
    }
}