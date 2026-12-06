package com.halfsword.ultratech.item;

import com.halfsword.ultratech.blueprint.BlueprintLocationRestriction;
import com.halfsword.ultratech.blueprint.BlueprintRecipe;
import com.halfsword.ultratech.blueprint.ModBlueprintRecipes;
import com.halfsword.ultratech.blockentity.AutomationFacilityBlockEntity;
import com.halfsword.ultratech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;

import java.util.Map;

public class ActivatedBlueprintItem extends Item {
    private static final String BLUEPRINT_ID = "BlueprintId";

    public ActivatedBlueprintItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static ItemStack create(String recipeId) {
        ItemStack stack = new ItemStack(com.halfsword.ultratech.registry.ModItems.ACTIVATED_INDUSTRIAL_BLUEPRINT.get());
        stack.getOrCreateTag().putString(BLUEPRINT_ID, recipeId);
        return stack;
    }

    public static String blueprintId(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? "" : tag.getString(BLUEPRINT_ID);
    }

    @Override
    public Component getName(ItemStack stack) {
        return ModBlueprintRecipes.byId(blueprintId(stack))
                .<Component>map(recipe -> Component.translatable(recipe.displayNameKey()))
                .orElse(super.getName(stack));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        ItemStack stack = context.getItemInHand();
        BlueprintRecipe recipe = ModBlueprintRecipes.byId(blueprintId(stack)).orElse(null);
        if (recipe == null) {
            player.displayClientMessage(Component.translatable("message.ultratech.blueprint.invalid"), true);
            return InteractionResult.FAIL;
        }

        BlockPos target = context.getClickedPos().relative(context.getClickedFace());
        if (!level.getBlockState(target).canBeReplaced() || !matchesLocation(level, target, recipe.locationRestriction())) {
            player.displayClientMessage(Component.translatable("message.ultratech.blueprint.invalid_location"), true);
            return InteractionResult.FAIL;
        }
        if (!consumeConstructionMaterials(player, recipe)) {
            player.displayClientMessage(Component.translatable("message.ultratech.blueprint.insufficient_construction_materials"), true);
            return InteractionResult.FAIL;
        }

        level.setBlock(target, ModBlocks.AUTOMATION_FACILITY.get().defaultBlockState(), 3);
        BlockEntity blockEntity = level.getBlockEntity(target);
        if (blockEntity instanceof AutomationFacilityBlockEntity facility) {
            facility.beginConstruction(recipe.blueprintId(), player.getUUID(), Math.max(200, Math.min(600, recipe.researchTime() / 4)));
        }
        if (!player.getAbilities().instabuild) stack.shrink(1);
        player.displayClientMessage(Component.translatable("message.ultratech.blueprint.construction_started",
                Component.translatable(recipe.displayNameKey())), true);
        return InteractionResult.CONSUME;
    }

    private static boolean consumeConstructionMaterials(Player player, BlueprintRecipe recipe) {
        if (player.getAbilities().instabuild) return true;
        for (Map.Entry<Item, Integer> entry : recipe.requiredItems().entrySet()) {
            if (count(player, entry.getKey()) < recipe.constructionAmount(entry.getKey())) return false;
        }
        for (Map.Entry<net.minecraft.world.level.material.Fluid, Integer> entry : recipe.requiredFluids().entrySet()) {
            if (countFluid(player, entry.getKey()) < recipe.constructionFluidAmount(entry.getKey())) return false;
        }
        for (Map.Entry<Item, Integer> entry : recipe.requiredItems().entrySet()) {
            int remaining = recipe.constructionAmount(entry.getKey());
            for (ItemStack stack : player.getInventory().items) {
                if (remaining <= 0) break;
                if (stack.is(entry.getKey())) {
                    int consumed = Math.min(remaining, stack.getCount());
                    stack.shrink(consumed);
                    remaining -= consumed;
                }
            }
        }
        for (Map.Entry<net.minecraft.world.level.material.Fluid, Integer> entry : recipe.requiredFluids().entrySet()) {
            consumeFluid(player, entry.getKey(), recipe.constructionFluidAmount(entry.getKey()));
        }
        return true;
    }

    private static int count(Player player, Item item) {
        return player.getInventory().items.stream().filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static int countFluid(Player player, net.minecraft.world.level.material.Fluid fluid) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            total += FluidUtil.getFluidContained(stack)
                    .filter(contained -> contained.getFluid().isSame(fluid))
                    .map(FluidStack::getAmount)
                    .orElse(0);
        }
        return total;
    }

    private static void consumeFluid(Player player, net.minecraft.world.level.material.Fluid fluid, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < player.getInventory().items.size() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().items.get(slot);
            if (stack.isEmpty()) continue;
            IFluidHandlerItem handler = FluidUtil.getFluidHandler(stack).orElse(null);
            if (handler == null) continue;
            FluidStack drained = handler.drain(new FluidStack(fluid, remaining), IFluidHandler.FluidAction.EXECUTE);
            if (drained.isEmpty()) continue;
            remaining -= drained.getAmount();
            player.getInventory().setItem(slot, handler.getContainer());
        }
    }

    private static boolean matchesLocation(Level level, BlockPos pos, BlueprintLocationRestriction restriction) {
        return switch (restriction) {
            case ANY -> true;
            case GROUND -> level.getBlockState(pos.below()).isSolidRender(level, pos.below());
            case UNDERGROUND -> pos.getY() < 50;
            case OCEAN -> level.getFluidState(pos.below()).is(Fluids.WATER)
                    || level.getBiome(pos).unwrapKey().map(key -> key.location().getPath().contains("ocean")).orElse(false);
            case HIGH_ALTITUDE -> pos.getY() >= 160;
        };
    }
}
