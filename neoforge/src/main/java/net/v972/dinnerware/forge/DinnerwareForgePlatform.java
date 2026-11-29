package net.v972.dinnerware.forge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.v972.dinnerware.forge.client.network.ForgeClientNetworkRequests;
import net.v972.dinnerware.forge.network.ForgeNetwork;
import net.v972.dinnerware.platform.DinnerwarePlatform;
import net.v972.dinnerware.platform.TrayAdvancementCheckSource;
import org.jetbrains.annotations.Nullable;

public final class DinnerwareForgePlatform implements DinnerwarePlatform {
    @Override
    public void openPlateMenu(ServerPlayer player, MenuProvider menuProvider, BlockPos pos) {
        player.openMenu(menuProvider, buffer -> buffer.writeBlockPos(pos));
    }

    @Override
    public @Nullable FoodProperties getFoodProperties(ItemStack stack, Player player) {
        return stack.get(DataComponents.FOOD);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return !getCraftingRemainingItem(stack).isEmpty();
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return stack.getCraftingRemainder();
    }

    @Override
    public void requestTrayAdvancementCheck(Player player, TrayAdvancementCheckSource source, ItemStack traySnapshot) {
        if (player.level().isClientSide()) {
            ForgeClientNetworkRequests.requestTrayAdvancementCheck(source, traySnapshot);
        }
    }

    @Override
    public void broadcastEatingParticles(ServerPlayer player, ItemStack foodStack) {
        ForgeNetwork.broadcastEatingParticles(player, foodStack);
    }
}