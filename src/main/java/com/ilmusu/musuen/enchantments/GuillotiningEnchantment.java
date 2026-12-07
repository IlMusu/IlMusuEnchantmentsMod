package com.ilmusu.musuen.enchantments;

import net.minecraft.server.level.ServerLevel;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.EntityEquipmentDropCallback;
import com.ilmusu.musuen.recipes.HeadRecipe;
import com.ilmusu.musuen.registries.ModCustomRecipes;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

public class GuillotiningEnchantment implements _IDemonicEnchantment
{
    static
    {
        EntityEquipmentDropCallback.EVENT.register(((entity, source, causedByPlayer) ->
        {
            Entity killer = source.getEntity();
            if(!(killer instanceof LivingEntity living))
                return;

            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.GUILLOTINING, living);
            if(level == 0)
                return;

            Identifier entityIdentifier = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            HeadRecipe recipe = ModCustomRecipes.HEAD_RECIPES.get(entityIdentifier);
            if(recipe == null)
                return;

            float probability = new ModUtils.Linear(1, 0.05F, 3, 0.10F).of(level);
            if(!(entity.level() instanceof ServerLevel world) || world.getRandom().nextFloat() > probability)
                return;

            // Consumes a bit of the player health since this is demonic
            float percentage = new ModUtils.Linear(1, 0.2F, 3, 0.3F).of(level);
            _IDemonicEnchantment.consumeHealthValue(living, percentage, false);

            int idx = world.getRandom().nextInt(recipe.getHeads().size());
            Identifier headIdentifier = recipe.getHeads().get(idx);
            Item headItem = BuiltInRegistries.ITEM.getValue(headIdentifier);
            ItemStack headStack = new ItemStack(headItem);

            // Exception for when the mob is a player
            if(entity instanceof Player player)
                headStack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(player.getGameProfile()));

            entity.spawnAtLocation(world, headStack);
        }));
    }
}
