package com.halfsword.ultratech.util;

import com.halfsword.ultratech.recipe.IndustrialProcessRecipe.CountedIngredient;
import com.halfsword.ultratech.recipe.IndustrialProcessRecipe.FluidEntry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

/** Pure input allocation; returned remainders never alias live machine contents. */
public final class ProcessInputInventory {
    private ProcessInputInventory() {
    }

    public static Optional<List<ItemStack>> planItems(Container inventory, List<CountedIngredient> requirements) {
        int slots = inventory.getContainerSize();
        long available = 0;
        long requested = 0;
        for (int slot = 0; slot < slots; slot++) available += Math.max(0, inventory.getItem(slot).getCount());
        for (CountedIngredient requirement : requirements) {
            if (requirement.count() <= 0) return Optional.empty();
            requested += requirement.count();
        }
        if (requested > available) return Optional.empty();

        // Integer-capacity bipartite flow avoids both double-counting and greedy
        // starvation. Counts are capacities, not an expanded list of single items.
        int sink = 1 + slots + requirements.size();
        int vertices = sink + 1;
        int[][] residual = new int[vertices][vertices];
        for (int slot = 0; slot < slots; slot++) {
            ItemStack stack = inventory.getItem(slot);
            residual[0][1 + slot] = Math.max(0, stack.getCount());
            for (int index = 0; index < requirements.size(); index++) {
                if (requirements.get(index).ingredient().test(stack)) {
                    residual[1 + slot][1 + slots + index] = Math.max(0, stack.getCount());
                }
            }
        }
        for (int index = 0; index < requirements.size(); index++) {
            residual[1 + slots + index][sink] = requirements.get(index).count();
        }
        long allocated = 0;
        int[] parent = new int[vertices];
        int[] queue = new int[vertices];
        while (allocated < requested) {
            Arrays.fill(parent, -1);
            parent[0] = 0;
            int head = 0;
            int tail = 0;
            queue[tail++] = 0;
            while (head < tail && parent[sink] < 0) {
                int from = queue[head++];
                for (int to = 0; to < vertices; to++) {
                    if (parent[to] < 0 && residual[from][to] > 0) {
                        parent[to] = from;
                        queue[tail++] = to;
                    }
                }
            }
            if (parent[sink] < 0) return Optional.empty();
            int moved = Integer.MAX_VALUE;
            for (int node = sink; node != 0; node = parent[node]) {
                moved = Math.min(moved, residual[parent[node]][node]);
            }
            for (int node = sink; node != 0; node = parent[node]) {
                residual[parent[node]][node] -= moved;
                residual[node][parent[node]] += moved;
            }
            allocated += moved;
        }
        List<ItemStack> remainders = new ArrayList<>(slots);
        for (int slot = 0; slot < slots; slot++) {
            remainders.add(inventory.getItem(slot).copyWithCount(residual[0][1 + slot]));
        }
        return Optional.of(List.copyOf(remainders));
    }

    public static Optional<List<FluidStack>> planFluids(List<FluidStack> stored, List<FluidEntry> requirements) {
        List<FluidStack> remainders = stored.stream().map(FluidStack::copy).toList();
        for (FluidEntry requirement : requirements) {
            if (requirement.amount() < 0) return Optional.empty();
            int needed = requirement.amount();
            for (FluidStack stack : remainders) {
                if (needed > 0 && !stack.isEmpty() && stack.getFluid().isSame(requirement.fluid())) {
                    int used = Math.min(needed, stack.getAmount());
                    stack.shrink(used);
                    needed -= used;
                }
            }
            if (needed > 0) return Optional.empty();
        }
        return Optional.of(remainders);
    }
}
