package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.PlayerAttackCallback;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class LacerationEnchantment implements _IDemonicEnchantment, _IEnchantmentExtensions
{
    private static final String LACERATION_DAMAGE_TAG = Resources.MOD_ID+".laceration_additional_damage";

    @Override
    public float getAdditionalAttackDamage(ItemStack stack, int level, Entity target)
    {
        return ModUtils.getCustomFloat(stack, LACERATION_DAMAGE_TAG);
    }

    public static float getDamageForHealthConsumed(float health, float level)
    {
        return (level*0.2F) + health*(2.0F+level*0.2F);
    }

    static
    {
        PlayerAttackCallback.BEFORE_ENCHANTMENT_DAMAGE.register((player, stack, entity, hand) ->
        {
            if (!(player instanceof LivingEntity living) || player.level().isClientSide())
                return;

            int level = ModEnchantmentHelper.getLevel(ModEnchantments.LACERATION, stack);
            if(level == 0)
                return;

            // The percentage of health to consume at the current level of the enchantment
            // Not using the min and max levels so that the enchantment is able to scale
            float percentage = new ModUtils.Linear(1, 0.10F, 5, 0.25F).of(level);
            // Getting the amount of actually consumed health and the related damage
            float consumed = _IDemonicEnchantment.consumeHealthValue(living, percentage, true);
            float additionalDamage = getDamageForHealthConsumed(consumed, level);

            // Setting the additional damage before attacking the entity
            if(additionalDamage > 0.0F)
                ModUtils.updateCustomNbt(stack, nbt -> nbt.putFloat(LACERATION_DAMAGE_TAG, additionalDamage));
        });

        PlayerAttackCallback.AFTER_ENCHANTMENT_DAMAGE.register(((player, stack, entity, hand) ->
            // Removing the eventual tag after the enchantment damage
            ModUtils.removeCustomNbt(stack, LACERATION_DAMAGE_TAG))
        );
    }
}
