package net.v972.dinnerware.item.custom;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.v972.dinnerware.block.entity.PlateBlockBlockEntity;
import net.v972.dinnerware.compat.InventorySerializationCompat;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class PlateBlockBlockItem extends BlockItem {
    private final int burnTime;

    public PlateBlockBlockItem(Block pBlock, Properties pProperties) {
        super(pBlock, pProperties);
        burnTime = 0;
    }

    public PlateBlockBlockItem(Block pBlock, Properties pProperties, int pBurnTimeTicks) {
        super(pBlock, pProperties);
        burnTime = Math.max(pBurnTimeTicks, 0);
    }

    public int getBurnTimeTicks() {
        return burnTime;
    }


    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context, @NotNull TooltipDisplay tooltipDisplay,
                                @NotNull Consumer<Component> tooltipAdder, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);

        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null || context.registries() == null) return;

        CompoundTag tag = data.copyTagWithoutId();
        CompoundTag inventoryTag = tag
            .getCompound(PlateBlockBlockEntity.ITEMS_TAG)
            .orElse(null);
        if (inventoryTag == null) return;

        NonNullList<ItemStack> items = NonNullList.withSize(PlateBlockBlockEntity.SLOT_COUNT, ItemStack.EMPTY);

        InventorySerializationCompat.loadItems(inventoryTag, items, context.registries());

        for (ItemStack item : items) {
            if (item.isEmpty()) continue;

            MutableComponent line = item.getHoverName().copy();
            line.append(" x").append(String.valueOf(item.getCount()));
            tooltipAdder.accept(line);
        }
    }
}