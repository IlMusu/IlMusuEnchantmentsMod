package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.EntityEquipmentDropCallback;
import com.ilmusu.musuen.recipes.HeadRecipe;
import com.ilmusu.musuen.registries.ModCustomRecipes;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public class GuillotiningEnchantment implements _IDemonicEnchantment
{
    static
    {
        EntityEquipmentDropCallback.EVENT.register(((entity, source, causedByPlayer) ->
        {
            Entity killer = source.getAttacker();
            if(!(killer instanceof LivingEntity living))
                return;

            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.GUILLOTINING, living);
            if(level == 0)
                return;

            Identifier entityIdentifier = Registries.ENTITY_TYPE.getId(entity.getType());
            HeadRecipe recipe = ModCustomRecipes.HEAD_RECIPES.get(entityIdentifier);
            if(recipe == null)
                return;

            float probability = new ModUtils.Linear(1, 0.05F, 3, 0.10F).of(level);
            if(entity.getWorld().random.nextFloat() > probability)
                return;

            // Consumes a bit of the player health since this is demonic
            float percentage = new ModUtils.Linear(1, 0.2F, 3, 0.3F).of(level);
            _IDemonicEnchantment.consumeHealthValue(living, percentage, false);

            int idx = entity.getWorld().random.nextInt(recipe.getHeads().size());
            Identifier headIdentifier = recipe.getHeads().get(idx);
            Item headItem = Registries.ITEM.get(headIdentifier);
            ItemStack headStack = new ItemStack(headItem);

            // Exception for when the mob is a player
            if(entity instanceof PlayerEntity player)
                headStack.set(DataComponentTypes.PROFILE, new ProfileComponent(player.getGameProfile()));

            entity.dropStack(headStack);
        }));
    }
}
