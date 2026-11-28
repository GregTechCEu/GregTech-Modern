package com.gregtechceu.gtceu.api.cover.filter;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.machine.storage.BufferMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.testframework.annotation.TestHolder;
import net.neoforged.testframework.gametest.EmptyTemplate;

@PrefixGameTestTemplate(false)
@GameTestHolder(GTCEu.MOD_ID)
public class FilterHandlerTest {

    private static ItemStack makeDiamondFilter() {
        ItemStack stack = GTItems.ITEM_FILTER.asStack();
        SimpleItemFilter filter = new SimpleItemFilter();
        filter.getMatches()[0] = Items.DIAMOND.getDefaultInstance();
        stack.set(GTDataComponents.SIMPLE_ITEM_FILTER, filter);
        return stack;
    }

    @TestHolder()
    @EmptyTemplate("5")
    @GameTest(template = "empty_5x5", batch = "coverTests")
    public static void filterHandlerRestoresFilterAfterLoadingTest(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 1, 0), GTMachines.BUFFER[GTValues.LV].getBlock());
        BufferMachine machine = (BufferMachine) helper.getBlockEntity(new BlockPos(0, 1, 0));
        HolderLookup.Provider registries = helper.getLevel().registryAccess();

        FilterHandler<ItemStack> handler = new FilterHandler<>(machine, ItemStack.class);
        handler.setFilterItem(makeDiamondFilter());
        CompoundTag saved = handler.getSyncDataHolder().serializeNBT(registries);

        FilterHandler<ItemStack> loaded = new FilterHandler<>(machine, ItemStack.class);
        loaded.getSyncDataHolder().deserializeNBT(registries, saved);

        helper.assertTrue(loaded.isFilterPresent(), "filter was not rebuilt from the loaded filter slot");
        helper.assertTrue(loaded.test(Items.DIAMOND.getDefaultInstance()), "loaded filter should accept diamonds");
        helper.assertFalse(loaded.test(Items.FLINT.getDefaultInstance()), "loaded filter should reject flint");
        helper.succeed();
    }
}
