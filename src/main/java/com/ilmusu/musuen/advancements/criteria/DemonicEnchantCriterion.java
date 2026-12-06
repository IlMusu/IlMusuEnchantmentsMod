package com.ilmusu.musuen.advancements.criteria;

import com.google.gson.JsonObject;
import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.enchantments._IDemonicEnchantment;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.advancement.criterion.AbstractCriterionConditions;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.predicate.entity.AdvancementEntityPredicateDeserializer;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class DemonicEnchantCriterion extends AbstractCriterion<DemonicEnchantCriterion.DemonicEnchantConditions>
{
    protected static final Identifier ID = Resources.identifier("demonic_enchantment");

    public void trigger(ServerPlayerEntity player, Enchantment enchantment)
    {
        this.trigger(player, conditions -> conditions.matches(enchantment));
    }

    @Override
    public Identifier getId()
    {
        return ID;
    }

    @Override
    protected DemonicEnchantConditions conditionsFromJson(JsonObject json, EntityPredicate.Extended predicate, AdvancementEntityPredicateDeserializer serializer)
    {
        return new DemonicEnchantConditions(predicate);
    }

    public static class DemonicEnchantConditions extends AbstractCriterionConditions
    {
        private DemonicEnchantConditions(EntityPredicate.Extended player)
        {
            super(ID, player);
        }

        public boolean matches(Enchantment enchantment)
        {
            return enchantment instanceof _IDemonicEnchantment;
        }
    }
}
