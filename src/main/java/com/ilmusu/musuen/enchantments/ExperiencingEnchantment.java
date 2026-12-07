package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.LivingEntityDamageCallback;
import com.ilmusu.musuen.callbacks.ProjectileShotCallback;
import com.ilmusu.musuen.mixins.interfaces._IEntityPersistentNbt;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ExperiencingEnchantment
{
    private static final String EXPERIENCING_TAG = Resources.MOD_ID+"."+"experiencing";

    protected static float getExperienceDropped(int level)
    {
        return 1.0F + level*0.5F;
    }

    protected static float getExperienceDropProbability(int level)
    {
        return new ModUtils.Linear(1, 0.05F, 3, 0.15F).of(level);
    }

    static
    {
        ProjectileShotCallback.AFTER.register((shooter, stack, projectile) ->
        {
            if(!(projectile instanceof AbstractArrow))
                return;

            // The stack must have the enchantment
            int level = ModEnchantmentHelper.getLevel(ModEnchantments.EXPERIENCING, stack);
            if(level == 0)
                return;

            // Setting the tag for dropping more experience
            CompoundTag nbt = ((_IEntityPersistentNbt)projectile).getPNBT();
            nbt.putInt(EXPERIENCING_TAG, level);
        });

        LivingEntityDamageCallback.AFTER.register(((entity, source, damage) ->
        {
            int experiencingLevel = 0;
            // Getting the correct level from the correct source
            if(source.getDirectEntity() instanceof AbstractArrow projectile)
            {
                CompoundTag nbt = ((_IEntityPersistentNbt)projectile).getPNBT();
                experiencingLevel = nbt.getIntOr(EXPERIENCING_TAG, 0);
                nbt.remove(EXPERIENCING_TAG);
            }
            else if(source.getEntity() instanceof LivingEntity living)
            {
                // Does not activate when using a mining tool for attacking
                ItemStack stack = living.getMainHandItem();
                if (ModUtils.isDiggerTool(stack))
                    return 0.0F;
                experiencingLevel = ModEnchantmentHelper.getLevel(ModEnchantments.EXPERIENCING, stack);
            }

            float probability = getExperienceDropProbability(experiencingLevel);
            if(experiencingLevel == 0 || entity.getRandom().nextFloat() > probability)
                return 0.0F;

            float experience = getExperienceDropped(experiencingLevel);
            ExperienceOrb.award((ServerLevel) entity.level(), entity.position(), (int)experience);
            return 0.0F;
        }));

        PlayerBlockBreakEvents.AFTER.register(((world, player, pos, state, entity) ->
        {
            // Check the stack, should be a mining and suited for the state
            ItemStack stack = player.getMainHandItem();
            if(!(ModUtils.isDiggerTool(stack)) || !stack.isCorrectToolForDrops(state))
                return;

            int level = ModEnchantmentHelper.getLevel(ModEnchantments.EXPERIENCING, stack);
            float probability = getExperienceDropProbability(level);
            if(level == 0 || world.getRandom().nextFloat() > probability)
                return;

            float experience = getExperienceDropped(level);
            Vec3 center = new Vec3(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5);
            ExperienceOrb.award((ServerLevel) player.level(), center, (int)experience);
        }));
    }
}
