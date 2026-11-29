package net.v972.dinnerware.forge.inventory;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.v972.dinnerware.inventory.PlateInventory;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public final class ForgePlateInventoryItemHandler extends SnapshotJournal<NonNullList<ItemStack>> implements ResourceHandler<ItemResource> {
    private final PlateInventory inventory;

    public ForgePlateInventoryItemHandler(PlateInventory inventory) {
        this.inventory = Objects.requireNonNull(inventory);
    }

    @Override
    public int size() {
        return inventory.getSlotCount();
    }

    @Override
    public ItemResource getResource(int index) {
        ItemStack stack = inventory.getStackInSlot(index);
        return stack.isEmpty()
            ? ItemResource.EMPTY
            : ItemResource.of(stack);
    }

    @Override
    public long getAmountAsLong(int index) {
        return inventory.getStackInSlot(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        int slotLimit = inventory.getSlotLimit(index);
        if (resource.isEmpty()) return slotLimit;
        return Math.min(slotLimit, resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return !resource.isEmpty() && inventory.canPlaceItem(index, resource.toStack());
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, @NotNull TransactionContext transaction) {
        ItemStack existing = inventory.getStackInSlot(index);

        if (amount <= 0 || resource.isEmpty())                  return 0;
        if (!isValid(index, resource))                          return 0;
        if (!existing.isEmpty() && !resource.matches(existing)) return 0;

        int capacity = (int) getCapacityAsLong(index, resource);
        int available = capacity - existing.getCount();
        int inserted = Math.min(amount, available);

        if (inserted <= 0) return 0;

        // Record the original inventory before mutation.
        updateSnapshots(transaction);

        if (existing.isEmpty()) {
            inventory.setStackInSlotWithoutUpdate(index, resource.toStack(inserted));
        } else {
            ItemStack updated = existing.copy();
            updated.grow(inserted);
            inventory.setStackInSlotWithoutUpdate(index, updated);
        }

        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, @NotNull TransactionContext transaction) {
        ItemStack existing = inventory.getStackInSlot(index);

        if (amount <= 0 || resource.isEmpty() || existing.isEmpty())    return 0;
        if (!resource.matches(existing))                                return 0;

        int extracted = Math.min(amount, existing.getCount());

        if (extracted <= 0) return 0;

        // Record the original inventory before mutation.
        updateSnapshots(transaction);

        ItemStack updated = existing.copy();
        updated.shrink(extracted);

        inventory.setStackInSlotWithoutUpdate(index,
            updated.isEmpty()
                ? ItemStack.EMPTY
                : updated);

        return extracted;
    }

    @Override
    protected NonNullList<ItemStack> createSnapshot() {
        return inventory.getStackCopies();
    }

    @Override
    protected void revertToSnapshot(NonNullList<ItemStack> snapshot) {
        for (int i = 0; i < snapshot.size(); i++) {
            inventory.setStackInSlotWithoutUpdate(i, snapshot.get(i).copy());
        }
    }

    @Override
    protected void onRootCommit(NonNullList<ItemStack> originalState) {
        inventory.notifyChanged();
    }
}
