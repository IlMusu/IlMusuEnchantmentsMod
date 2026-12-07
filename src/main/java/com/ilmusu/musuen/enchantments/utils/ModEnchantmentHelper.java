package com.ilmusu.musuen.enchantments.utils;

import com.ilmusu.musuen.enchantments._IEnchantmentExtensions;
import com.ilmusu.musuen.registries.ModEnchantmentTags;
import com.ilmusu.musuen.registries.ModEnchantments;
import org.apache.commons.lang3.mutable.MutableFloat;

import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

public class ModEnchantmentHelper
{
    public static Optional<Holder.Reference<Enchantment>> getEntry(RegistryAccess manager, ResourceKey<Enchantment> key)
    {
        return manager.lookupOrThrow(Registries.ENCHANTMENT).get(key);
    }

    public static Optional<Holder.Reference<Enchantment>> getEntry(Level world, ResourceKey<Enchantment> key)
    {
        return getEntry(world.registryAccess(), key);
    }

    public static int getMaxLevel(Level world, ResourceKey<Enchantment> key)
    {
        return getEntry(world, key).map(entry -> entry.value().getMaxLevel()).orElse(0);
    }

    public static boolean isDemonic(Holder<Enchantment> enchantment)
    {
        return enchantment.is(ModEnchantmentTags.DEMONIC);
    }

    public static void forEachEnchantment(ItemStack stack, BiConsumer<Holder<Enchantment>, Integer> consumer)
    {
        ItemEnchantments enchantments = stack.getEnchantments();
        for(final var entry : enchantments.entrySet())
            consumer.accept(entry.getKey(), entry.getIntValue());
    }

    public static int getLevel(ResourceKey<Enchantment> key, ItemStack stack)
    {
        if(stack == null)
            return 0;
        // The enchantment is matched using its key, so that no registry is needed
        ItemEnchantments enchantments = stack.getEnchantments();
        for(final var entry : enchantments.entrySet())
            if(entry.getKey().is(key))
                return entry.getIntValue();
        return 0;
    }

    public static int getEquipmentLevel(ResourceKey<Enchantment> key, LivingEntity entity)
    {
        // Equivalent to the vanilla method, but the enchantment is matched using its key
        int level = 0;
        for(EquipmentSlot slot : EquipmentSlot.values())
        {
            ItemStack stack = entity.getItemBySlot(slot);
            if(stack.isEmpty())
                continue;
            for(final var entry : stack.getEnchantments().entrySet())
                if(entry.getKey().is(key) && entry.getKey().value().matchingSlot(slot))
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
