package net.v972.dinnerware.block.custom;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.v972.dinnerware.block.DinnerwareBlocks;
import net.v972.dinnerware.block.entity.DinnerwareBlockEntities;
import net.v972.dinnerware.block.entity.PlateBlockBlockEntity;
import net.v972.dinnerware.config.DinnerwareConfig;
import net.v972.dinnerware.config.DinnerwareEatingMode;
import net.v972.dinnerware.item.DinnerwareItems;
import net.v972.dinnerware.item.custom.TrayItem;
import net.v972.dinnerware.platform.PlatformHooks;
import net.v972.dinnerware.util.DinnerwareHelper;
import net.v972.dinnerware.util.ModTags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.OptionalInt;
import java.util.function.Supplier;

public class PlateBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static VoxelShape SHAPE = Block.box(3, 0, 3, 13, 1.5, 13);

    public final Block MATERIAL;
    public final Supplier<Ingredient> CRAFTING_MATERIAL;
    public final int CRAFTING_AMOUNT;

    public PlateBlock(
        @NotNull Block pMaterial,
        @NotNull Ingredient pCraftMaterial,
        int pCraftingAmount,
        Properties pProperties) {
        this(pMaterial, () -> pCraftMaterial, pCraftingAmount, pProperties);
    }

    public PlateBlock(
        @NotNull Block pMaterial,
        @NotNull Supplier<Ingredient> pCraftMaterial,
        int pCraftingAmount,
        Properties pProperties) {
        super(pProperties);
        this.MATERIAL = pMaterial;
        this.CRAFTING_MATERIAL = pCraftMaterial;
        this.CRAFTING_AMOUNT = pCraftingAmount;
        registerDefaultState(
            stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WATERLOGGED, Boolean.FALSE)
        );
    }

    public PlateBlock(
            @NotNull Block pMaterial,
            int pCraftingAmount,
            Properties pProperties) {
        this(
            pMaterial,
            Ingredient.of(pMaterial.asItem()),
            pCraftingAmount,
            pProperties
        );
    }

    public PlateBlock(
            @NotNull Block pMaterial,
            Properties pProperties) {
        this(
            pMaterial,
            Ingredient.of(pMaterial.asItem()),
            6,
            pProperties
        );
    }

    // 1.21 bs
    public static final MapCodec<PlateBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            BuiltInRegistries.BLOCK.byNameCodec()
                .fieldOf("material")
                .forGetter(block -> block.MATERIAL),

            Ingredient.CODEC
                .fieldOf("crafting_material")
                .forGetter(block -> block.CRAFTING_MATERIAL.get()),

            Codec.INT
                .fieldOf("crafting_amount")
                .forGetter(block -> block.CRAFTING_AMOUNT),

            propertiesCodec()
        ).apply(instance, PlateBlock::new)
    );

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @NotNull SoundType getSoundType(@NotNull BlockState pState) {
        return MATERIAL.defaultBlockState().getSoundType();
    }

    @Override
    public @NotNull BlockState updateShape(@NotNull BlockState pState, @NotNull LevelReader pLevel, @NotNull ScheduledTickAccess pScheduledTicks,
                                            @NotNull BlockPos pCurrentPos, @NotNull Direction pDirection, @NotNull BlockPos pNeighborPos,
                                            @NotNull BlockState pNeighborState, @NotNull RandomSource pRandom) {
        return pDirection == Direction.DOWN && !this.canSurvive(pState, pLevel, pCurrentPos)
            ? Blocks.AIR.defaultBlockState()
            : super.updateShape(pState, pLevel, pScheduledTicks, pCurrentPos, pDirection, pNeighborPos, pNeighborState, pRandom);
    }

    @Override
    public boolean canSurvive(@NotNull BlockState pState, @NotNull LevelReader pLevel, @NotNull BlockPos pPos) {
        return this.MATERIAL == Blocks.BEDROCK || !pLevel.isEmptyBlock(pPos.below());
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull CollisionContext pContext) {
        return SHAPE;
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState pState) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING, WATERLOGGED);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext) {
        BlockPos blockpos = pContext.getClickedPos();
        FluidState fluidstate = pContext.getLevel().getFluidState(blockpos);
        return defaultBlockState()
                .setValue(FACING, pContext.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, fluidstate.getType() == Fluids.WATER);
    }

    public FluidState getFluidState(BlockState pState) {
        return pState.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(pState);
    }

    public boolean isPathfindable(@NotNull BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull PathComputationType pType) {
        return false;
    }

    public BlockState rotate(BlockState pState, Rotation pRot) {
        return pState.setValue(FACING, pRot.rotate(pState.getValue(FACING)));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return DinnerwareBlockEntities.plateBlockEntityType().create(pPos, pState);
    }

    @Override
    public boolean hasAnalogOutputSignal(@NotNull BlockState pState) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(@NotNull BlockState pState, Level pLevel, @NotNull BlockPos pPos, @NotNull Direction pDirection) {
        return pLevel.getBlockEntity(pPos) instanceof PlateBlockBlockEntity plateEntity
            ? plateEntity.getComparatorOutput()
            : 0;
    }

    @Override
    public void attack(@NotNull BlockState pState, Level pLevel, @NotNull BlockPos pPos, @NotNull Player pPlayer) {
        BlockEntity blockEntity = pLevel.getBlockEntity(pPos);

        if (blockEntity instanceof PlateBlockBlockEntity plateEntity) {

            if (plateEntity.isEmpty() || this.MATERIAL == Blocks.BEDROCK) {
                super.attack(pState, pLevel, pPos, pPlayer);
                return;
            }

            if (DinnerwareConfig.allowPickupPlates() && pPlayer.isCrouching()) { //was isShiftDown(), test is breaks things
                pickUpPlate(plateEntity, pPlayer, pLevel, pPos);
                return;
            }

            if (hasSilkTouch(pLevel, pPlayer.getMainHandItem())) {
                breakPlateWithContents(plateEntity, pPlayer, pLevel, pPos);
                return;
            }
        }

        super.attack(pState, pLevel, pPos, pPlayer);
    }

    @Override
    public void setPlacedBy(Level pLevel, @NotNull BlockPos pPos, @NotNull BlockState pState, @Nullable LivingEntity pPlacer, @NotNull ItemStack pStack) {
        if (pLevel.isClientSide()) {
            pLevel.getBlockEntity(pPos, DinnerwareBlockEntities.plateBlockEntityType()).ifPresent((be) -> {
                be.fromItem(pStack);
            });
        } else if (pStack.has(DataComponents.CUSTOM_NAME)) {
            pLevel.getBlockEntity(pPos, DinnerwareBlockEntities.plateBlockEntityType()).ifPresent((be) -> {
                be.setCustomName(pStack.getHoverName());
            });
        }
    }

    @Override
    public void entityInside(@NotNull BlockState pState, Level pLevel, @NotNull BlockPos pPos, @NotNull Entity pEntity,
                             @NotNull InsideBlockEffectApplier effectApplier, boolean pastEdges) {
        if (pLevel.isClientSide() || !DinnerwareConfig.fragilePlates()) return;
        if (MATERIAL == Blocks.BEDROCK) return;
        if (pEntity.getType().is(ModTags.Entities.FRAGILE_PLATE_IGNORED)) return;

        AABB plateBox = pState.getShape(pLevel, pPos).bounds().move(pPos);
        plateBox = plateBox.inflate(0.05, 0.1, 0.05); // Expand slightly

        // only break if entity is actually touching from above or inside
        boolean steppedOn =
            pEntity.getY() <= pPos.getY() + 0.2 &&
            pEntity.getDeltaMovement().y <= 0;

        if (steppedOn && pEntity.getBoundingBox().intersects(plateBox)) {
            pLevel.destroyBlock(pPos, true);
            pLevel.gameEvent(pEntity, GameEvent.BLOCK_DESTROY, pPos);
        }
    }

    @Override
    protected @NotNull InteractionResult useItemOn(@NotNull ItemStack pStack, @NotNull BlockState pState, @NotNull Level pLevel,
            @NotNull BlockPos pPos, @NotNull Player pPlayer, @NotNull InteractionHand pHand, @NotNull BlockHitResult pHit) {

        BlockEntity blockEntity = pLevel.getBlockEntity(pPos);
        if (!(blockEntity instanceof PlateBlockBlockEntity plateEntity)) {
            return InteractionResult.FAIL;
        }

        // clicking with tray
        if (pStack.is(ModTags.Items.TRAYS)) {
            return pPlayer.getCooldowns().isOnCooldown(pStack)
                    ? InteractionResult.FAIL
                    : InteractionResult.PASS;
        }

        if (pPlayer.isCrouching() || plateEntity.isEmpty()) {
            // on server open menu
            if (!pLevel.isClientSide()) {
                PlatformHooks.openPlateMenu((ServerPlayer) pPlayer, plateEntity, pPos);
            }

            // on client swing arm
            return InteractionResult.SUCCESS;
        }

        return attemptEat(pLevel, pPos, pHit, plateEntity, pPlayer);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(
            @NotNull BlockState pState,
            Level pLevel,
            @NotNull BlockPos pPos,
            @NotNull Player pPlayer,
            @NotNull BlockHitResult pHit) {

        BlockEntity bEntity = pLevel.getBlockEntity(pPos);
        if (!(bEntity instanceof PlateBlockBlockEntity plateEntity)) {
            return InteractionResult.FAIL;
        }

        if (pPlayer.isCrouching() || plateEntity.isEmpty()) {
            // on server open menu
            if (!pLevel.isClientSide()) {
                PlatformHooks.openPlateMenu((ServerPlayer) pPlayer, plateEntity, pPos);
            }

            // on client swing arm
            return InteractionResult.SUCCESS;
        }

        return attemptEat(pLevel, pPos, pHit, plateEntity, pPlayer);
    }

    public static void playBreakEffects(Level level, @Nullable Player excludedPlayer, BlockPos pos, BlockState state) {
        if (!level.isClientSide()) level.levelEvent(excludedPlayer, 2001, pos, Block.getId(state));
    }

    private static boolean hasSilkTouch(Level level, ItemStack stack) {
        Holder<Enchantment> silkTouch = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH);

        return EnchantmentHelper.getItemEnchantmentLevel(silkTouch, stack) > 0;
    }

    public static void dropPlateStackWithContents(PlateBlockBlockEntity pPlateEntity, Level pLevel, BlockPos pPos) {
        ItemStack plateStack = pPlateEntity.getItem(true);
        pPlateEntity.doNotDropContent();
        popResource(pLevel, pPos, plateStack);
    }

    private static void breakPlateWithContents(PlateBlockBlockEntity pPlateEntity, Player pPlayer, Level pLevel, BlockPos pPos) {
        if (pLevel.isClientSide()) return;

        BlockState state = pLevel.getBlockState(pPos);
        Block block = state.getBlock();

        dropPlateStackWithContents(pPlateEntity, pLevel, pPos);
        playBreakEffects(pLevel, pPlayer, pPos, state);
        pLevel.removeBlock(pPos, false);

        pPlayer.awardStat(Stats.BLOCK_MINED.get(block));
        pPlayer.causeFoodExhaustion(0.005F);

        pLevel.gameEvent(pPlayer, GameEvent.BLOCK_DESTROY, pPos);
    }

    private InteractionResult pickUpPlate(PlateBlockBlockEntity pPlateEntity, Player pPlayer, Level pLevel, BlockPos pPos) {
        ItemStack selectedItemStack = pPlayer.getInventory().getSelectedItem();

        boolean isTray = selectedItemStack.is(ModTags.Items.TRAYS);
        boolean didAddToTray = false;

        // with empty hand
        if (selectedItemStack.isEmpty()) {
            // place in hand
            if (!pPlayer.getInventory().add(pPlayer.getInventory().getSelectedSlot(), pPlateEntity.getItem()))
                return InteractionResult.FAIL;

        // with not empty hand, but specifically not tray
        } else if (!isTray) {
            // place in first available slot according to vanilla MC logic
            pPlayer.getInventory().placeItemBackInInventory(pPlateEntity.getItem());

        // with tray, try to add
        } else {
            didAddToTray = TrayItem.addPlateToTray(selectedItemStack, pPlateEntity.getItem());
        }

        // and if no luck
        if (isTray && !didAddToTray) {
            // cancel the pickup
            return InteractionResult.FAIL;
        }

        // handle block removal on successful pickup
        pPlateEntity.doNotDropContent();
        pLevel.removeBlock(pPos, false);

        pPlayer.awardStat(Stats.BLOCK_MINED.get(this));
        for (Block plateType : DinnerwareBlocks.getKnownPlateBlocksIterable()) {
            pPlayer.getCooldowns().addCooldown(new ItemStack(plateType), 5);
        }
        if (didAddToTray) {
            for (Item item : DinnerwareItems.getTrayItemsArray()) {
                pPlayer.getCooldowns().addCooldown(new ItemStack(item), 5);
            }
            TrayItem.checkAndAwardTheOneTrayAdvancement(selectedItemStack, pPlayer);
            TrayItem.playInsertSound(pPlayer, false);
        }
        else {
            pPlayer.playSound(SoundEvents.ITEM_PICKUP,
                    0.8F, 0.8F + pLevel.getRandom().nextFloat() * 0.4F);
        }

        return InteractionResult.SUCCESS;
    }

    private InteractionResult attemptEat(Level pLevel, BlockPos pPos, BlockHitResult pHit, PlateBlockBlockEntity pEntity, Player pPlayer) {
        int slotToEat = switch (DinnerwareConfig.eatingMode()) {
            case QUEUE -> getSlotToEatQueue(pEntity);
            case ROUND_ROBIN -> getSlotToEatRoundRobin(pEntity);
            case AIMING -> getSlotToEatAim(pHit, pEntity, pLevel.getBlockState(pPos)
                    //, pPlayer
            );
        };

        ///////////////////////////////////
        // net.minecraft.world.phys.Vec3 loc = pHit.getLocation();
        // double x_fr = fraction3Places(loc.x);
        // double z_fr = fraction3Places(loc.z);
        // pPlayer.sendSystemMessage(Component.literal("slot " + slotToEat + " | x: " + x_fr + ", z: " + z_fr));
        // slotToEat = -1;
        ///////////////////////////////////

        if (slotToEat == -1) return InteractionResult.PASS;

        ItemStack itemStack = pEntity.getStackInSlot(slotToEat);
        if (itemStack.isEmpty() || itemStack == ItemStack.EMPTY) return InteractionResult.PASS;

        FoodProperties foodProperties = PlatformHooks.getFoodProperties(itemStack, pPlayer);
        boolean isFood = foodProperties != null && PlatformHooks.isConsumable(itemStack);
        boolean isFoodAndCanAlwaysBeEaten = foodProperties != null && foodProperties.canAlwaysEat();

        if (isFoodAndCanAlwaysBeEaten || (pPlayer.canEat(DinnerwareConfig.allowOvereating()) && isFood)
        ) {

            if (DinnerwareConfig.isInFoodBlacklist(itemStack.getItem())) {
                pPlayer.displayClientMessage(Component
                    .translatable("block.dinnerware.plate.food_blacklist_message")
                    .withStyle(ChatFormatting.RED), true);

                return InteractionResult.PASS;
            }

            ItemStack useContainer = PlatformHooks.getUseRemainder(itemStack);
            if (!useContainer.is(ModTags.Items.FOOD_CONTAINERS) &&
                !useContainer.is(ModTags.Items.DRINK_CONTAINERS)) {
                useContainer = ItemStack.EMPTY;
            }

            if (!useContainer.isEmpty()) {
                Containers.dropItemStack(
                    pLevel,
                    pPos.getX(),
                    pPos.getY(),
                    pPos.getZ(),
                    useContainer
                );
            } else if (PlatformHooks.hasCraftingRemainingItem(itemStack)) {
                Containers.dropItemStack(
                    pLevel,
                    pPos.getX(),
                    pPos.getY(),
                    pPos.getZ(),
                    PlatformHooks.getCraftingRemainingItem(itemStack)
                );
            }

            if (!pLevel.isClientSide() && pPlayer instanceof ServerPlayer serverPlayer) {
                PlatformHooks.broadcastEatingParticles(serverPlayer, itemStack.copy());
            }

            itemStack.finishUsingItem(pLevel, pPlayer);
            pLevel.gameEvent(pPlayer, GameEvent.EAT, pPos);
            pEntity.eatFromSlot(slotToEat);

            return InteractionResult.SUCCESS;
        }

        if (DinnerwareConfig.eatingMode() == DinnerwareEatingMode.ROUND_ROBIN)
            pEntity.eatingAttemptClick();

        return InteractionResult.PASS;
    }

    private int getSlotToEatQueue(PlateBlockBlockEntity pEntity) {
        OptionalInt firstNonEmptySlotOptional = pEntity.getFirstNonEmptySlot(true);
        if (firstNonEmptySlotOptional.isEmpty())
            return -1;
        return firstNonEmptySlotOptional.getAsInt();
    }

    private int getSlotToEatRoundRobin(PlateBlockBlockEntity pEntity) {
        return pEntity.getRoundRobinCurrentEatingSlot();
    }

    private int getSlotToEatAim(BlockHitResult pHit, PlateBlockBlockEntity pEntity, BlockState pBlockState
            //, Player pPlayer
    ) {
        int slotsPositions = pEntity.getSlotStacksPositions();
        Direction plateDir = pBlockState.getValue(HorizontalDirectionalBlock.FACING);

        if (pHit.getDirection() == Direction.UP) {
            Pair<Double, Double> blockHitLoc = DinnerwareHelper.getBlockHitPos(pHit, plateDir);
            double hor = blockHitLoc.getFirst();
            double vert = blockHitLoc.getSecond();

            ///////////////////////////////////
            //pPlayer.sendSystemMessage(Component.literal("\nhor: " + hor + ", vert: " + vert));
            ///////////////////////////////////

            //
            // 0.26f--˅-------------˅ horizontal gap from plate edge
            //       ├┴────────────┴┤_
            //       │              │  <-- 0.57(1)f-0.78f extra dish height
            //       │              ├-
            //       │              │
            //       │              │_
            //       └─────────┬────┼- <-- 0.24f (+0.08f when no extra dish) vertical gap from plate edge
            //                    ^
            //                    └-- 0.2f side dish length
            //

            switch (slotsPositions) {
                case 1:
                    // center
                    if (!isInRange(hor, 0.32, 0.68) || !isInRange(vert, 0.32, 0.68)) return -1;
                    OptionalInt slot = pEntity.getFirstNonEmptySlot(false);
                    return slot.isPresent() ? slot.getAsInt() : -1;
                case 2:
                    if (DinnerwareConfig.rightToLeft()) {
                        // main dish slot
                        if (isInRange(hor, 0.461, 0.74) && isInRange(vert, 0.32, 0.65)) return 0;
                        // side dish slot
                        if (isInRange(hor, 0.26, 0.46) && isInRange(vert, 0.32, 0.65)) return 1;
                    } else {
                        // main dish slot
                        if (isInRange(hor, 0.26, 0.54) && isInRange(vert, 0.32, 0.65)) return 0;
                        // side dish slot
                        if (isInRange(hor, 0.541, 0.74) && isInRange(vert, 0.32, 0.65)) return 1;
                    }
                    return -1;
                case 3:
                    if (DinnerwareConfig.rightToLeft()) {
                        // main dish slot
                        if (isInRange(hor, 0.461, 0.74) && isInRange(vert, 0.24, 0.57)) return 0;
                        // side dish slot
                        if (isInRange(hor, 0.26, 0.46) && isInRange(vert, 0.24, 0.57)) return 1;
                    } else {
                        // main dish slot
                        if (isInRange(hor, 0.26, 0.54) && isInRange(vert, 0.24, 0.57)) return 0;
                        // side dish slot
                        if (isInRange(hor, 0.541, 0.74) && isInRange(vert, 0.24, 0.57)) return 1;
                    }
                    // extra dish slot
                    if (isInRange(hor, 0.26, 0.74) && isInRange(vert, 0.571, 0.78)) return 2;
                    return -1;
                case 4:
                    // main dish slot
                    if (isInRange(hor, 0.32, 0.68) && isInRange(vert, 0.32, 0.57)) return 0;
                    // extra dish slot
                    if (isInRange(hor, 0.26, 0.74) && isInRange(vert, 0.571, 0.78)) return 2;
                    return -1;
                case 5:
                    // side dish slot
                    if (isInRange(hor, 0.32, 0.68) && isInRange(vert, 0.32, 0.57)) return 1;
                    // extra dish slot
                    if (isInRange(hor, 0.26, 0.74) && isInRange(vert, 0.571, 0.78)) return 2;
                    return -1;
                default: return -1;
            }
        }

        return -1;
    }

    private double fraction3Places(double a) { return (double) Math.round((a % 1) * 1000) / 1000; }

    private boolean isInRange(double x, double min, double max) { return x >= min && x <= max; }
}
