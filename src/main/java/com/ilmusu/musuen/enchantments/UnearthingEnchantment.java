package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.PlayerBreakSpeedCallback;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.mixins.interfaces._IEntityPersistentNbt;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class UnearthingEnchantment implements _IDemonicEnchantment
{
    private static final String UNEARTHING_TAG = Resources.MOD_ID+".is_unearthing";

    protected static int getSideBreakingLength(int level)
    {
        return (int)Math.min(3, 1+level*0.2F);
    }

    protected static int getForwardBreakingLength(int level)
    {
        return (int) (level*1.5F);
    }

    static
    {
        // Reduce the player break speed when using the unearthing enchantment
        PlayerBreakSpeedCallback.AFTER.register(((player, stack, pos) ->
        {
            // Check if there is a tunneling enchantment on the stack
            int level = ModEnchantmentHelper.getLevel(ModEnchantments.UNEARTHING, stack);
            if(level <= 0)
                return 1.0F;

            // Check if the state the player is trying the break is suitable for the tool
            BlockState state = player.level().getBlockState(pos);
            if(!(ModUtils.isDiggerTool(stack)) || !stack.isCorrectToolForDrops(state))
                return 1.0F;

            int side = getSideBreakingLength(level);
            int forward = getForwardBreakingLength(level);
            int volume = (1+2*side)*(1+2*side)*(1+forward);
            return 1 / (volume*0.1F);
        }));

        // The break logic of the unearthing enchantment
        // Notice that it must be true otherwise cannot retrieve facing from raycast
        PlayerBlockBreakEvents.BEFORE.register(((world, player, pos, state, blockEntity) ->
        {
            // If the player is currently unearthing, ignore this event
            CompoundTag nbt = ((_IEntityPersistentNbt)player).getPNBT();
            if(nbt.contains(UNEARTHING_TAG) && Math.abs(nbt.getIntOr(UNEARTHING_TAG, 0)-player.tickCount) < 5)
                return true;

            // Check if there is a tunneling enchantment on the stack
            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.UNEARTHING, player);
            if(level <= 0)
                return true;

            // Check if the state the player is trying the break is suitable for the tool
            ItemStack stack = player.getMainHandItem();
            if(!(ModUtils.isDiggerTool(stack)) || !stack.isCorrectToolForDrops(state))
                return true;

            // Ray cast is necessary because side is only on client
            HitResult hit = player.pick(500F, 0.0F, false);
            if(!(hit instanceof BlockHitResult blockHit))
                return true;

            int side = getSideBreakingLength(level);
            int forward = getForwardBreakingLength(level);

            // Computing percentage of blocks that the player can break with the consumed health
            float healthPercentage = new ModUtils.Linear(1, 0.20F, 5, 0.30F).of(level);
            float consumedPercentage = _IDemonicEnchantment.consumeHealthPercentage(player, healthPercentage, true);
            // Computing how many blocks the enchantment can break
            int amount = (int) ((1+2*side)*(1+2*side)*(1+forward) * consumedPercentage);
            int counter = 0;

            // Marking the player as using unearthing
            nbt.putInt(UNEARTHING_TAG, player.tickCount);

            // Computing the directions for digging the tunnel
            Vec3 forwardDir = new Vec3(blockHit.getDirection().getOpposite().step());
            Vec3 sideDir = new Vec3(forwardDir.y, forwardDir.z, forwardDir.x);
            Vec3 upDir = sideDir.cross(forwardDir);
            // Makes a tunnel with size depending on level
            outer_loop: for(int z=0; z<forward; ++z)
                for(int y=-side; y<=side; ++y)
                    for(int x=-side; x<=side; ++x)
                    {
                        if(counter++ > amount)
                            break outer_loop;

                        Vec3 offset = new Vec3(pos.getX(), pos.getY(), pos.getZ());
                        offset = offset.add(forwardDir.scale(z)).add(sideDir.scale(x)).add(upDir.scale(y));
                        ModUtils.tryBreakBlockIfSuitable(world, player, stack, BlockPos.containing(offset));
                    }

            // Unmarking the player as using unearthing
            nbt.remove(UNEARTHING_TAG);
            return true;
        }));
    }
}
