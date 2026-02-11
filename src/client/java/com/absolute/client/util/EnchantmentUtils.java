package com.absolute.client.util;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;

public class EnchantmentUtils {
    public static int getEnchantmentLevel(ItemStack stack, RegistryEntry<Enchantment> enchantment) {
        if (stack.isEmpty())
            return 0;
        return EnchantmentHelper.getLevel(enchantment, stack);
    }

    public static boolean hasEnchantment(ItemStack stack, RegistryEntry<Enchantment> enchantment) {
        return getEnchantmentLevel(stack, enchantment) > 0;
    }
}
