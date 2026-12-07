package com.ilmusu.musuen.utils.raycasting;

import com.ilmusu.musuen.utils.ModUtils;
import java.util.function.Function;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("unused")
public class ModRaycast
{
    public static HitResult raycast(Level world, Vec3 start, Vec3 direction, float range, Function<Object, Boolean> filter)
    {
        RayStepper stepper = new RayStepper(start, direction, 0.1F, range);
        while(stepper.stepForward())
        {
            HitResult resultEntity = stepper.intersectsEntity(world, filter);
            if(resultEntity != null)
                return resultEntity;

            HitResult resultBlock = stepper.intersectsBlock(world, filter);
            if(resultBlock != null)
                return resultBlock;
        }

        return stepper.createMissed();
    }

    public static HitResult raycast(LivingEntity entity, float range, Function<Object, Boolean> filter)
    {
        return raycast(entity.level(), computeStart(entity), entity.getLookAngle(), range, filter);
    }

    public static BlockHitResult raycastBlock(Level world, Vec3 start, Vec3 direction, float range, Function<Object, Boolean> filter)
    {
        RayStepper stepper = new RayStepper(start, direction, 0.1F, range);
        while(stepper.stepForward())
        {
            BlockHitResult result = stepper.intersectsBlock(world, filter);
            if(result != null)
                return result;
        }

        return stepper.createMissed();
    }

    public static BlockHitResult raycastBlock(LivingEntity entity, float from, float range)
    {
        // Adjusting the start pos with the value of "from"
        Vec3 direction = entity.getLookAngle();
        Vec3 start = computeStart(entity).add(direction.scale(from));
        // The selector for the block
        Function<Object, Boolean> filter = (state) -> ModUtils.blocksMotion((BlockState)state);
        return raycastBlock(entity.level(), start, direction, range, filter);
    }

    public static BlockHitResult raycastFullBlock(Level world, Vec3 start, Vec3 direction, float range, Function<Object, Boolean> filter)
    {
        RayStepper stepper = new RayStepper(start, direction, 0.1F, range);
        while(stepper.stepForward())
        {
            BlockHitResult result = stepper.intersectsFullBlock(world, filter);
            if(result != null)
                return result;
        }

        return stepper.createMissed();
    }

    public static BlockHitResult raycastFullBlock(LivingEntity entity, float from, float range)
    {
        // Adjusting the start pos with the value of "from"
        Vec3 direction = entity.getLookAngle();
        Vec3 start = computeStart(entity).add(direction.scale(from));
        // The selector for the block
        Function<Object, Boolean> filter = (state) -> ModUtils.blocksMotion((BlockState)state);
        return raycastFullBlock(entity.level(), start, direction, range, filter);
    }

    public static HitResult raycastBox(Level word, Vec3 start, Vec3 direction, float range, AABB box)
    {
        RayStepper stepper = new RayStepper(start, direction, 0.1F, range);
        while(stepper.stepForward())
        {
            HitResult result = stepper.intersectsEmpty(word, box);
            if(result != null)
                return result;
        }

        return null;
    }

    public static HitResult raycastBox(LivingEntity entity, AABB box, float from, float range)
    {
        // Adjusting the start pos with the value of "from"
        Vec3 direction = entity.getLookAngle();
        Vec3 start = computeStart(entity).add(direction.scale(from));
        // The selector for the block
        box = box.move(0, -entity.getEyeHeight(entity.getPose()), 0);
        return raycastBox(entity.level(), start, direction, range, box);
    }

    public static Vec3 computeStart(LivingEntity entity)
    {
        return entity.position().add(0, entity.getEyeHeight(entity.getPose()), 0);
    }

    public static float computeTravelDistance(LivingEntity entity, HitResult raycast)
    {
        return (float) computeStart(entity).distanceTo(raycast.getLocation());
    }
}
