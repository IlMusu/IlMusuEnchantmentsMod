package com.ilmusu.musuen.enchantments;

import net.minecraft.world.item.component.Consumable;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.PlayerTickCallback;
import com.ilmusu.musuen.registries.ModConfigurations;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.registries.ModSoundEvents;
import com.ilmusu.musuen.utils.ModUtils;
import com.ilmusu.musuen.utils.Ticks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

public class GluttonyEnchantment
{
    private static final float MAX_FOOD_LEVEL = 20.0F;

    static
    {
        PlayerTickCallback.AFTER.register(player ->
        {
            if(player.level().isClientSide())
                return;

            // Check if the player needs to eat something
            if(!player.getFoodData().needsFood())
                return;

            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.GLUTTONY, player);
            if(level == 0)
                return;

            // To avoid useless checks at each tick, this is done at most every two second
            if(player.tickCount % (Ticks.PER_SECOND * 2) != 0)
                return;

            // Getting food from the player inventory
            ItemStack stack = GluttonyEnchantment.findFoodInInventory(player);
            if(stack == null)
            {
                if(player.tickCount % (Ticks.PER_SECOND * 20) != 0)
                    return;
                // Playing a hungry sound to inform the player that there is no more edible food in the inventory
                float pitch = ModUtils.range(player.getRandom(), 0.7F, 1.3F);
                ModUtils.playNotifySound(player, ModSoundEvents.LIVING_STOMACH_RUMBLE, SoundSource.PLAYERS, 0.8F, pitch);
                return;
            }

            // Avoiding wasting too much food
            FoodProperties foodComponent = stack.get(DataComponents.FOOD);
            int restorableFood = foodComponent.nutrition();
            int foodLevel = player.getFoodData().getFoodLevel();
            if(!shouldEatFood(foodLevel, restorableFood))
                return;

            // Eating food if existing
            Consumable consumable = stack.get(DataComponents.CONSUMABLE);
            if(consumable == null)
                return;
            consumable.onConsume(player.level(), player, stack);
            // Inefficiency when the enchantment is not at max level
            float inefficiencyAmount = new ModUtils.Linear(1, 0.7F, 3, 1.0F).of(level);
            int newRestorableFood = Math.min((int)(restorableFood*inefficiencyAmount), 1);
            int newFoodLevel = Math.min(foodLevel + newRestorableFood, 20);
            player.getFoodData().setFoodLevel(newFoodLevel);
        });
    }

    private static boolean shouldEatFood(int foodLevel, int restorableFood)
    {
        return MAX_FOOD_LEVEL - foodLevel >= restorableFood * ModConfigurations.getGluttonyEfficiency();
    }

    protected static ItemStack findFoodInInventory(Player player)
    {
        int foodHunger = Integer.MAX_VALUE;
        ItemStack food = null;

        for(int i=0; i<player.getInventory().getContainerSize(); ++i)
        {
            ItemStack stack = player.getInventory().getItem(i);
            FoodProperties foodComponent = stack.get(DataComponents.FOOD);
            if(foodComponent == null)
                continue;
            int hunger = foodComponent.nutrition();
            if(hunger < foodHunger)
            {
                foodHunger = hunger;
                food = stack;
            }
        }

        return food;
    }
}
