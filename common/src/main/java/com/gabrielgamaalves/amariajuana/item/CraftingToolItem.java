package com.gabrielgamaalves.amariajuana.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CraftingToolItem extends Item {
    public CraftingToolItem(Item.Properties properties) {
        super(properties);
    }

    // Hook NeoForge: ItemStack#getCraftingRemainingItem()
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return worn(stack);
    }

    // Hook NeoForge: ItemStack#hasCraftingRemainingItem()
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return stack.isDamageableItem();
    }

    // Hook Fabric API: FabricItem#getRecipeRemainder(ItemStack)
    public ItemStack getRecipeRemainder(ItemStack stack) {
        return worn(stack);
    }

    private static ItemStack worn(ItemStack stack) {
        if (!stack.isDamageableItem() || stack.getDamageValue() + 1 >= stack.getMaxDamage()) {
            return ItemStack.EMPTY;
        }

        ItemStack remainder = stack.copy();
        remainder.setDamageValue(stack.getDamageValue() + 1);
        return remainder;
    }
}
