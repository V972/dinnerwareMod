package net.v972.dinnerware.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
//import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.v972.dinnerware.config.DinnerwareConfig;
import net.v972.dinnerware.config.DinnerwareEatingMode;
import net.v972.dinnerware.inventory.PlateInventory;
import net.v972.dinnerware.inventory.PlateInventoryContainer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.Objects;
import java.util.OptionalInt;

public class PlateBlockBlockEntity extends BlockEntity implements MenuProvider, Nameable {

    private static MenuFactory menuFactory;

    @FunctionalInterface
    public interface MenuFactory {
        AbstractContainerMenu create(
            int containerId,
            Inventory playerInventory,
            PlateBlockBlockEntity plateEntity,
            ContainerData containerData
        );
    }

    public static void setMenuFactory(MenuFactory factory) {
        menuFactory = Objects.requireNonNull(factory);
    }

    private static MenuFactory getMenuFactory() {
        if (menuFactory == null) {
            throw new IllegalStateException(
                    "Plate menu factory has not been initialized"
            );
        }

        return menuFactory;
    }

    public static final String ITEMS_TAG = "Inventory";
    public static final int SLOT_COUNT = 3;

    @Nullable
    private Component name;

    private int eatingAttemptClicks;
    private int roundRobinCurrentSlot;

    private boolean doDropContent = true;

    private final PlateInventory inventory = new PlateInventory(SLOT_COUNT, this::inventoryChanged);
    private final PlateInventoryContainer inventoryContainer = new PlateInventoryContainer(inventory, player -> true);
    protected final ContainerData containerData;

    public PlateBlockBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(DinnerwareBlockEntities.plateBlockEntityType(), pPos, pBlockState);
        eatingAttemptClicks = 0;
        roundRobinCurrentSlot = 0;
        this.containerData = new ContainerData() {
            @Override
            public int get(int pIndex) {
                if (pIndex == 0) return roundRobinCurrentSlot;
                return -1;
            }

            @Override
            public void set(int pIndex, int pValue) {
                if (pIndex == 0) roundRobinCurrentSlot = pValue;
            }

            @Override
            public int getCount() {  return 1; }
        };
    }

    // ========================================

    public PlateInventory getInventory() {
        return this.inventory;
    }

    public boolean stillValidForPlayer(@NotNull Player player) {
        if (this.level == null || this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        }

        return player.distanceToSqr(
            this.worldPosition.getX() + 0.5D,
            this.worldPosition.getY() + 0.5D,
            this.worldPosition.getZ() + 0.5D
        ) <= 64.0D;
    }

    private void inventoryChanged() {
        setChanged();

        if (level == null) {
            System.out.println("Level is null in inventoryChanged()");
            return;
        }

        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);

        if (!level.isClientSide()) {
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }

    // ========================================

    @Override
    public @Nullable AbstractContainerMenu createMenu(int pContainerId, @NotNull Inventory pPlayerInventory, @NotNull Player pPlayer) {
        return getMenuFactory().create(pContainerId, pPlayerInventory, this, this.containerData);
    }

    protected AbstractContainerMenu createMenu(int pContainerId, Inventory pInventory) {
        return getMenuFactory().create(pContainerId, pInventory, this, this.containerData);
    }

    // ========================================

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        loadClientData(input);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        if (level != null) {
            saveClientData(output, level.registryAccess());
        }
    }

    // ========================================

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        return saveWithoutMetadata(registries);
    }

    // ========================================

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // ========================================

    protected void saveClientData(ValueOutput output, HolderLookup.Provider registries) {
        CompoundTag inventoryTag = new CompoundTag();
        this.inventory.save(inventoryTag, registries);
        output.store(ITEMS_TAG, CompoundTag.CODEC, inventoryTag);

        if (this.name != null) {
            output.store("CustomName", ComponentSerialization.CODEC, this.name);
        }
    }

    protected void loadClientData(ValueInput input) {
        input.read(ITEMS_TAG, CompoundTag.CODEC).ifPresent(tag ->
            this.inventory.load(tag, input.lookup())
        );
        input.read("CustomName", ComponentSerialization.CODEC)
            .ifPresent(component -> this.name = component);
    }

    // ========================================

    @Override
    public @NotNull Component getName() {
        return this.name != null ? this.name : this.getDefaultName();
    }

    @Override
    public @NotNull Component getDisplayName() {
        return this.getName();
    }

    @Nullable
    public Component getCustomName() {
        return this.name;
    }

    public void setCustomName(@Nullable Component pName) {
        this.name = pName;
    }

    protected Component getDefaultName() {
        return Component.translatable("block.dinnerware.plate_block");
    }

    // ========================================

    public void fromItem(ItemStack pItem) {
        if (this.level == null) return;

        TypedEntityData<BlockEntityType<?>> blockEntityData = pItem.get(DataComponents.BLOCK_ENTITY_DATA);

        if (blockEntityData != null && blockEntityData.type() == this.getType()) {
            loadClientData(TagValueInput.create(ProblemReporter.DISCARDING,
                this.level.registryAccess(), blockEntityData.copyTagWithoutId()));
        }

        Component customName = pItem.get(DataComponents.CUSTOM_NAME);
        if (customName != null) {
            this.name = customName;
        }
    }


    public ItemStack getItem() {
        return this.getItem(true);
    }

    public ItemStack getItem(boolean pWithContent) {
        ItemStack itemstack = new ItemStack(getBlock());
        if (!this.isEmpty() && pWithContent) {

            CompoundTag inventoryTag = new CompoundTag();
            HolderLookup.Provider registries = Objects.requireNonNull(this.level).registryAccess();
            this.inventory.save(inventoryTag, registries);
            TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
            output.store(ITEMS_TAG, CompoundTag.CODEC, inventoryTag);

            BlockItem.setBlockEntityData(itemstack, this.getType(), output);
        }

        if (this.name != null) {
            itemstack.set(DataComponents.CUSTOM_NAME, this.name);
        }

        return itemstack;
    }


    // ========================================

    public int getInventorySize() {
        return this.inventory.getSlotCount();
    }

    public boolean isEmpty() {
        return this.inventory.isEmpty();
    }

    public int getNonEmptySlotsCount() {
        return this.inventory.getNonEmptySlotsCount();
    }

    public OptionalInt getFirstNonEmptySlot(boolean validateBlacklist) {
        return this.inventory.getFirstNonEmptySlot(validateBlacklist);
    }

    public boolean hasPlateInside() {
        return this.inventory.hasPlateInside();
    }

    ///  Returns **a copy** of the item stacks in all slots
    public NonNullList<ItemStack> getInventoryStacks() {
        return this.inventory.getStackCopies();
    }

    ///  Returns **a copy** of the item stack in the slot
    public ItemStack getStackInSlot(int pSlot) {
        return this.inventory.getStackCopyInSlot(pSlot);
    }

    public ItemStack extractItem(int pIndex) {
        return extractItem(pIndex, 1);
    }

    public ItemStack extractItem(int pIndex, int pCount) {
        return this.inventory.extractItem(pIndex, pCount, false);
    }

    public void clearContent() {
        this.inventory.clearContent();
    }

    public void dropContents() {
        if (this.level == null) return;

        Containers.dropContents(this.level, getBlockPos(), getInventoryStacks());
        this.clearContent();
    }

    public int getComparatorOutput() {
        return AbstractContainerMenu.getRedstoneSignalFromContainer(inventoryContainer);
    }

    // ========================================

    private int advanceRoundRobinEatingSlot() {
        int newSlot = (roundRobinCurrentSlot + 1) % SLOT_COUNT;

        if (getStackInSlot(newSlot).isEmpty() ||
                DinnerwareConfig.isInFoodBlacklist(getStackInSlot(newSlot))
        ) {
            newSlot = (newSlot + 1) % SLOT_COUNT;
        } else return newSlot;

        if (getStackInSlot(newSlot).isEmpty() ||
                DinnerwareConfig.isInFoodBlacklist(getStackInSlot(newSlot))
        ) {
            newSlot = (newSlot + 1) % SLOT_COUNT;
        } else return newSlot;

        if (getStackInSlot(newSlot).isEmpty() ||
                DinnerwareConfig.isInFoodBlacklist(getStackInSlot(newSlot))
        ) {
            return 0;
        }

        return newSlot;
    }

    public int getRoundRobinCurrentEatingSlot() {
        return roundRobinCurrentSlot;
    }

    public int getEatingAttemptClicks() { return eatingAttemptClicks; }

    public int eatingAttemptClick() {
        eatingAttemptClicks++;
        this.roundRobinCurrentSlot = this.advanceRoundRobinEatingSlot();
        return eatingAttemptClicks;
    }

    /// 1 - one item in any slot;<br>
    /// 2 - main and side dish slots;<br>
    /// 3 - all slots;<br>
    /// 4 - main dish slot and extra dish slot;<br>
    /// 5 - side dish slot and extra dish slot;
    public int getSlotStacksPositions() {
        int result = this.getNonEmptySlotsCount();

        if (result == 2 && !getStackInSlot(2).isEmpty()) {
            result *= 2; // 4

            if (!getStackInSlot(1).isEmpty())
                result += 1; // 5
        }

        return result;
    }

    public void eatFromSlot(int pSlot) {
        this.extractItem(pSlot);
        if (DinnerwareConfig.eatingMode() == DinnerwareEatingMode.ROUND_ROBIN)
            eatingAttemptClick();
    }

    // ========================================

    public Block getBlock(Level pLevel) {
        return pLevel.getBlockState(getBlockPos()).getBlock();
    }

    public Block getBlock() {
        if (level == null) return Blocks.AIR;
        return this.getBlock(level);
    }

    // ========================================

    @Override
    public void preRemoveSideEffects(@NonNull BlockPos pPos, @NonNull BlockState pState) {
        super.preRemoveSideEffects(pPos, pState);

        if (this.level != null && !this.level.isClientSide() && this.doDropContent) {
            dropContents();
        }
    }

    public void doDropContent() { doDropContent = true; }

    public void doNotDropContent() { doDropContent = false; }

    public boolean isDoDropContent() { return doDropContent; }
}
