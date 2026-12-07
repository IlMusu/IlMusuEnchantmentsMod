package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.utils.ModUtils;
import com.ilmusu.musuen.callbacks.LivingEntityDamageCallback;
import com.ilmusu.musuen.callbacks.PlayerHurtTiltCallback;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.registries.ModConfigurations;
import com.ilmusu.musuen.registries.ModDamageTypeTags;
import com.ilmusu.musuen.registries.ModDamageTypes;
import com.ilmusu.musuen.registries.ModEnchantments;
import org.apache.commons.lang3.mutable.MutableFloat;

import java.util.concurrent.atomic.AtomicInteger;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;

public class DemonctionEnchantment
{
    @SuppressWarnings("unused")
    public static float getDemonicProtectionAmount(int level, DamageSource source)
    {
        return level * 0.2F;
    }

    public static float getDemonctionGranularity(int level)
    {
        return 0.5F - level/15.0F;
    }

    protected static Pair<Float, Integer> getDemonctionAmount(Iterable<ItemStack> equipment, DamageSource source)
    {
        MutableFloat totalDemonction = new MutableFloat(0.0F);
        AtomicInteger maxLevel = new AtomicInteger(0);
        for (ItemStack stack : equipment)
        {
            if (stack.isEmpty())
                continue;

            int level = ModEnchantmentHelper.getLevel(ModEnchantments.DEMONCTION, stack);
            if(level <= 0)
                continue;

            maxLevel.set(Math.max(maxLevel.get(), level));
            totalDemonction.add(getDemonicProtectionAmount(level, source));
        }

        return new Pair<>(totalDemonction.floatValue(), maxLevel.get());
    }

    static
    {
        LivingEntityDamageCallback.BEFORE_PROTECTION.register(((entity, source, damage) ->
        {
            // Check if the source is the right one for the demonction protection
            if(!(source.is(ModDamageTypeTags.IS_DEMONIC)) || source.is(ModDamageTypeTags.BYPASSES_DEMONCTION))
                return damage;

            // Computes the total demonction on the armor
            Pair<Float, Integer> demonction = getDemonctionAmount(ModUtils.getArmorStacks(entity), source);
            float demonctionAmount = demonction.getFirst();
            if(demonctionAmount == 0.0F)
                return damage;

            // Returns the remaining damage
            int level = demonction.getSecond();
            return Math.max(getDemonctionGranularity(level), damage-demonctionAmount);
        }));

        PlayerHurtTiltCallback.EVENT.register((player) ->
        {
            DamageSource lastDamage = player.getLastDamageSource();
            if(lastDamage == null)
                return 1.0F;

            if(!lastDamage.is(ModDamageTypes.DEMONIC_DAMAGE))
                return 1.0F;

            float defaultDumper = ModConfigurations.getDemonicDamageDefaultCameraDumping();
            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.DEMONCTION, player);
            if(level == 0)
                return defaultDumper;

            float demonctionDumper = ModConfigurations.getDemonicDamageDemonctionCameraDumping();
            return defaultDumper * demonctionDumper;
        });
    }
}
