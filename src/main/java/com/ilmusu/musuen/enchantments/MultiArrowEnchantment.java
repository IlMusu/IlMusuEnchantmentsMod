package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.callbacks.ProjectileShotCallback;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.mixins.mixin.AccessorRangedWeaponItem;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class MultiArrowEnchantment
{
    static
    {
        ProjectileShotCallback.AFTER.register((shooter, projectileContainer, projectile) ->
        {
            if(!(projectileContainer.getItem() instanceof BowItem))
                return;
            if(!(shooter instanceof PlayerEntity player))
                return;

            int level = ModEnchantmentHelper.getLevel(ModEnchantments.MULTI_ARROW, projectileContainer);
            if(level == 0)
                return;

            float maxSpreed = 0.4F;
            // Getting a vector perpendicular to the look direction
            Vec3d look = player.getRotationVector();
            Vec3d vec0 = new Vec3d(look.z, -look.x, look.y).normalize();
            Vec3d vec1 = look.crossProduct(vec0).normalize();
            for(int i=0; i<level; ++i)
            {
                Vec3d offset = vec0.multiply(ModUtils.range(shooter.getRandom(), 0.1, maxSpreed));
                offset = offset.add(vec1.multiply(ModUtils.range(shooter.getRandom(), 0.1, maxSpreed)));
                shootArrow(player, projectileContainer, player.getItemUseTimeLeft(), offset);
            }
        });
    }

    // Copied from the bow item since there is no dedicated function
    private static void shootArrow(PlayerEntity player, ItemStack bow, int remainingUseTicks, Vec3d offset)
    {
        World world = player.getWorld();

        // Getting the projectile from the player inventory (if creative returns a new arrow if none)
        ItemStack arrows = player.getProjectileType(bow);
        if(arrows.isEmpty())
            return;

        // The pull must be enough
        int maxUseTime = bow.getMaxUseTime(player);
        float pull = BowItem.getPullProgress(maxUseTime - remainingUseTicks);
        if(pull < 0.1)
            return;

        if (world instanceof ServerWorld)
        {
            // Consuming the projectile from the inventory as the bow does (considering infinity and creative mode)
            List<ItemStack> projectiles = AccessorRangedWeaponItem.loadAccess(bow, arrows, player);
            if(projectiles.isEmpty())
                return;

            // The enchantments of the bow are applied by the projectile itself
            ItemStack projectileStack = projectiles.getFirst();
            ArrowItem arrowItem = projectileStack.getItem() instanceof ArrowItem item ? item : (ArrowItem)Items.ARROW;
            PersistentProjectileEntity projectile = arrowItem.createArrow(world, projectileStack, player, bow);
            projectile.setPosition(projectile.getPos().add(offset));
            projectile.setVelocity(player, player.getPitch(), player.getYaw(), 0.0f, pull * 3.0f, 1.0f);
            if (pull == 1.0f)
                projectile.setCritical(true);

            bow.damage(1, player, LivingEntity.getSlotForHand(player.getActiveHand()));
            world.spawnEntity(projectile);
        }

        float pitch = 1.0f / (world.getRandom().nextFloat() * 0.4f + 1.2f) + pull * 0.5f;
        world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0f, pitch);

        player.incrementStat(Stats.USED.getOrCreateStat(bow.getItem()));
    }
}
