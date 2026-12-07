package com.ilmusu.musuen.utils.raycasting;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class RayStepper
{
    protected final Vec3 start;
    protected final Vec3 direction;
    protected final float step;
    protected final float range;

    protected  Vec3 position;
    protected float current;

    public RayStepper(Vec3 start, Vec3 direction, float step, float range)
    {
        this.start = start;
        this.direction = direction.normalize();
        this.step = step;
        this.range = range;

        this.current = 0;
        this.updatePosition();
    }

    public boolean stepForward()
    {
        // Computing the new position of the ray
        this.current += this.step;
        this.updatePosition();
        // Return true if this is not complete
        return this.current < this.range;
    }

    public void stepBackward()
    {
        // Stepping the ray backwards
        this.current -= this.step;
        this.updatePosition();
    }

    protected void updatePosition()
    {
        this.position = this.start.add(this.direction.scale(this.current));
    }

    public HitResult intersectsEmpty(Level world, AABB box)
    {
        // The box must be centered at its center position!
        box = box.move(this.position);
        // Trying to find and empty position by moving the box up
        if(!world.getBlockCollisions(null, box).iterator().hasNext())
        {
            Vec3 center = box.getCenter();
            return BlockHitResult.miss(center, Direction.UP, BlockPos.containing(center));
        }

        return null;
    }

    public BlockHitResult intersectsBlock(Level world, Function<Object, Boolean> filter)
    {
        BlockPos pos = BlockPos.containing(this.position);
        BlockState state = world.getBlockState(pos);

        if(state.isAir() || !filter.apply(state))
            return null;

        // The box needs to be at the origin
        float f = this.step/2.0F;
        AABB box = new AABB(-f, -f, -f, +f, +f, +f);
        // Check if the block shape actually intersects the box
        List<AABB> boxes = state.getShape(world, pos).toAabbs();
        if(boxes.stream().noneMatch((box::intersects)))
            return null;

        this.stepBackward();
        Vec3 delta = this.position.subtract(new Vec3(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5));
        return new BlockHitResult(this.position, Direction.getApproximateNearest(delta.x, delta.y, delta.z), pos, true);
    }

    public BlockHitResult intersectsFullBlock(Level world, Function<Object, Boolean> filter)
    {
        BlockPos pos = BlockPos.containing(this.position);
        BlockState state = world.getBlockState(pos);

        if(state.isAir() || !filter.apply(state))
            return null;

        this.stepBackward();
        Vec3 delta = this.position.subtract(new Vec3(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()+0.5));
        return new BlockHitResult(this.position, Direction.getApproximateNearest(delta.x, delta.y, delta.z), pos, true);
    }

    public EntityHitResult intersectsEntity(Level world, Function<Object, Boolean> filter)
    {
        float f = this.step/2.0F;
        Vec3 vec0 = this.position.add(-f, -f, -f);
        Vec3 vec1 = this.position.add(+f, +f, +f);
        AABB aabb = new AABB(vec0, vec1);

        List<Entity> list = world.getEntitiesOfClass(Entity.class, aabb);
        list.removeIf((entity) -> !filter.apply(entity));

        if(list.isEmpty())
            return null;

        return new EntityHitResult(list.get(0), this.position);
    }

    public BlockHitResult createMissed()
    {
        Vec3 missVec = this.start.add(this.direction.scale(this.range));
        return BlockHitResult.miss(missVec, Direction.UP, BlockPos.containing(missVec));
    }
}
