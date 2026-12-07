package com.ilmusu.musuen.advancements.criteria;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Optional;

public class DemonicEnchantCriterion extends AbstractCriterion<DemonicEnchantCriterion.Conditions>
{
    public void trigger(ServerPlayerEntity player, RegistryEntry<Enchantment> enchantment)
    {
        this.trigger(player, conditions -> conditions.matches(enchantment));
    }

    @Override
    public Codec<Conditions> getConditionsCodec()
    {
        return Conditions.CODEC;
    }

    public record Conditions(Optional<LootContextPredicate> player) implements AbstractCriterion.Conditions
    {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create((instance) ->
            instance.group(
                EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC.optionalFieldOf("player")
                    .forGetter(Conditions::player))
                .apply(instance, Conditions::new));

        public boolean matches(RegistryEntry<Enchantment> enchantment)
        {
            return ModEnchantmentHelper.isDemonic(enchantment);
        }
    }
}
