package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.PlayerTickCallback;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.registries.ModEnchantments;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.util.Identifier;

public class ReachingEnchantment implements _IEnchantmentExtensions
{
    private static final Identifier REACHING_ENCHANTMENT_ID = Resources.identifier("reaching_enchantment");

    @SuppressWarnings("unused")
    public static boolean shouldIncreaseReach(ItemStack stack)
    {
        return true;
    }

    public static boolean shouldIncreaseAttackRange(ItemStack stack)
    {
        return stack.getItem() instanceof SwordItem || stack.getItem() instanceof TridentItem;
    }

    public static EntityAttributeModifier modifierForAdditionalReach(float reach)
    {
        return new EntityAttributeModifier(REACHING_ENCHANTMENT_ID, reach, Operation.ADD_VALUE);
    }

    static
    {
        PlayerTickCallback.BEFORE.register((player ->
        {
            ItemStack stack = player.getMainHandStack();

            // Removing the attributes so that can be reapplied
            EntityAttributeInstance reachAttribute = player.getAttributeInstance(EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE);
            EntityAttributeInstance rangeAttribute = player.getAttributeInstance(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE);
            if(reachAttribute == null || rangeAttribute == null)
                return;

            reachAttribute.removeModifier(REACHING_ENCHANTMENT_ID);
            rangeAttribute.removeModifier(REACHING_ENCHANTMENT_ID);

            if(stack.isEmpty())
                return;

            float additionalReach = ModEnchantmentHelper.getLevel(ModEnchantments.REACHING, stack);
            if(additionalReach <= 0)
                return;

            if(shouldIncreaseReach(stack))
                reachAttribute.addTemporaryModifier(ReachingEnchantment.modifierForAdditionalReach(additionalReach));
            if(shouldIncreaseAttackRange(stack))
                rangeAttribute.addTemporaryModifier(ReachingEnchantment.modifierForAdditionalReach(additionalReach));
        }));
    }
}
