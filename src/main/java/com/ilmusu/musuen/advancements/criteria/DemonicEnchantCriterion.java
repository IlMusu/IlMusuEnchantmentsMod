package com.ilmusu.musuen.advancements.criteria;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.enchantment.Enchantment;

public class DemonicEnchantCriterion extends SimpleCriterionTrigger<DemonicEnchantCriterion.Conditions>
{
    public void trigger(ServerPlayer player, Holder<Enchantment> enchantment)
    {
        this.trigger(player, conditions -> conditions.matches(enchantment));
    }

    @Override
    public Codec<Conditions> codec()
    {
        return Conditions.CODEC;
    }

    public record Conditions(Optional<Holder<LootItemCondition>> player) implements SimpleCriterionTrigger.SimpleInstance
    {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create((instance) ->
            instance.group(
                LootItemCondition.CODEC.optionalFieldOf("player")
                    .forGetter(Conditions::player))
                .apply(instance, Conditions::new));

        public boolean matches(Holder<Enchantment> enchantment)
        {
            return ModEnchantmentHelper.isDemonic(enchantment);
        }
    }
}
