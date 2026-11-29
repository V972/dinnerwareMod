package net.v972.dinnerware.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.v972.dinnerware.block.entity.PlateBlockBlockEntity;
import net.v972.dinnerware.compat.InventorySerializationCompat;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;

public final class DinnerwareInventoryHelper {
    private DinnerwareInventoryHelper() {
    }

    public static OptionalInt getFirstNonEmptySlot(NonNullList<ItemStack> pList) {
        return IntStream.range(0, pList.size())
            .filter(i -> !pList.get(i).isEmpty())
            .findFirst();
    }

    public static int getNonEmptySlotsCount(NonNullList<ItemStack> pList) {
        return (int) IntStream
            .range(0, pList.size())
            .filter(i -> !pList.get(i).isEmpty())
            .count();
    }

    public static NonNullList<ItemStack> plateContentFromItem(ItemStack stack, HolderLookup.Provider registries) {
        NonNullList<ItemStack> result = NonNullList.withSize(PlateBlockBlockEntity.SLOT_COUNT, ItemStack.EMPTY);

        TypedEntityData<BlockEntityType<?>> blockEntityData = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (blockEntityData == null) {
            return result;
        }

        CompoundTag tag = blockEntityData.copyTagWithoutId();
        Optional<CompoundTag> inventoryTag = tag.getCompound(PlateBlockBlockEntity.ITEMS_TAG);
        if (inventoryTag.isEmpty()) {
            return result;
        }

        CompoundTag inventory = inventoryTag.get();
        int size = inventory.getInt("Size").orElse(PlateBlockBlockEntity.SLOT_COUNT);
        if (size > 0) {
            result = NonNullList.withSize(size, ItemStack.EMPTY);
        }

        InventorySerializationCompat.loadItems(inventory, result, registries);

        return result;
    }

    public static NonNullList<ItemStack> trayContentFromItem(ItemStack pStack) {
        ItemContainerContents contents = pStack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);

        List<ItemStack> stacks = contents
            .nonEmptyStream()
            .map(ItemStack::copy)
            .toList();

        if (stacks.isEmpty()) {
            return NonNullList.withSize(64, ItemStack.EMPTY);
        }

        NonNullList<ItemStack> result = NonNullList.withSize(stacks.size(), ItemStack.EMPTY);

        for (int i = 0; i < stacks.size(); i++) {
            result.set(stacks.size() - (i + 1), stacks.get(i));
        }

        return result;
    }
}