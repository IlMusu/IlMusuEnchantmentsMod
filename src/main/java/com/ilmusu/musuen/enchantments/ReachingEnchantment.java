package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.PlayerTickCallback;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.registries.ModEnchantments;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;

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
        return stack.is(ItemTags.SWORDS) || stack.is(Items.MACE) || stack.getItem() instanceof TridentItem;
    }

    public static AttributeModifier modifierForAdditionalReach(float reach)
    {
        return new AttributeModifier(REACHING_ENCHANTMENT_ID, reach, Operation.ADD_VALUE);
    }

    static
    {
        PlayerTickCallback.BEFORE.register((player ->
        {
            ItemStack stack = player.getMainHandItem();

            // Removing the attributes so that can be reapplied
            AttributeInstance reachAttribute = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
            AttributeInstance rangeAttribute = player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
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
                reachAttribute.addTransientModifier(ReachingEnchantment.modifierForAdditionalReach(additionalReach));
            if(shouldIncreaseAttackRange(stack))
                rangeAttribute.addTransientModifier(ReachingEnchantment.modifierForAdditionalReach(additionalReach));
        }));
    }
}
