package com.ilmusu.musuen.enchantments.utils;

import com.ilmusu.musuen.enchantments._IEnchantmentExtensions;
import com.ilmusu.musuen.registries.ModEnchantmentTags;
import com.ilmusu.musuen.registries.ModEnchantments;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.World;
import org.apache.commons.lang3.mutable.MutableFloat;

import java.util.Optional;
import java.util.function.BiConsumer;

public class ModEnchantmentHelper
{
    public static Optional<RegistryEntry.Reference<Enchantment>> getEntry(DynamicRegistryManager manager, RegistryKey<Enchantment> key)
    {
        return manager.get(RegistryKeys.ENCHANTMENT).getEntry(key);
    }

    public static Optional<RegistryEntry.Reference<Enchantment>> getEntry(World world, RegistryKey<Enchantment> key)
    {
        return getEntry(world.getRegistryManager(), key);
    }

    public static int getMaxLevel(World world, RegistryKey<Enchantment> key)
    {
        return getEntry(world, key).map(entry -> entry.value().getMaxLevel()).orElse(0);
    }

    public static boolean isDemonic(RegistryEntry<Enchantment> enchantment)
    {
        return enchantment.isIn(ModEnchantmentTags.DEMONIC);
    }

    public static void forEachEnchantment(ItemStack stack, BiConsumer<RegistryEntry<Enchantment>, Integer> consumer)
    {
        ItemEnchantmentsComponent enchantments = stack.getEnchantments();
        for(final var entry : enchantments.getEnchantmentEntries())
            consumer.accept(entry.getKey(), entry.getIntValue());
    }

    public static int getLevel(RegistryKey<Enchantment> key, ItemStack stack)
    {
        if(stack == null)
            return 0;
        // The enchantment is matched using its key, so that no registry is needed
        ItemEnchantmentsComponent enchantments = stack.getEnchantments();
        for(final var entry : enchantments.getEnchantmentEntries())
            if(entry.getKey().matchesKey(key))
                return entry.getIntValue();
        return 0;
    }

    public static int getEquipmentLevel(RegistryKey<Enchantment> key, LivingEntity entity)
    {
        // Equivalent to the vanilla method, but the enchantment is matched using its key
        int level = 0;
        for(EquipmentSlot slot : EquipmentSlot.values())
        {
            ItemStack stack = entity.getEquippedStack(slot);
            if(stack.isEmpty())
                continue;
            for(final var entry : stack.getEnchantments().getEnchantmentEntries())
                if(entry.getKey().matchesKey(key) && entry.getKey().value().slotMatches(slot))
                    level = Math.max(level, entry.getIntValue());
        }
        return level;
    }

    public static float getEnchantmentBreakSpeed(ItemStack stack)
    {
        MutableFloat mutableFloat = new MutableFloat();
        forEachEnchantment(stack, (enchantment, level) ->
        {
            _IEnchantmentExtensions extensions = ModEnchantments.getExtensions(enchantment);
            if(extensions != null)
                mutableFloat.add(extensions.getAdditionalBreakSpeed(stack, level));
        });
        return mutableFloat.floatValue();
    }

    public static float getAdditionalAttackDamage(ItemStack stack, Entity target)
    {
        MutableFloat mutableFloat = new MutableFloat();
        forEachEnchantment(stack, (enchantment, level) ->
        {
            _IEnchantmentExtensions extensions = ModEnchantments.getExtensions(enchantment);
            if(extensions != null)
                mutableFloat.add(extensions.getAdditionalAttackDamage(stack, level, target));
        });
        return mutableFloat.floatValue();
    }
}
