package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.callbacks.ProjectileShotCallback;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.mixins.mixin.AccessorRangedWeaponItem;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class MultiArrowEnchantment
{
    static
    {
        ProjectileShotCallback.AFTER.register((shooter, projectileContainer, projectile) ->
        {
            if(!(projectileContainer.getItem() instanceof BowItem))
                return;
            if(!(shooter instanceof Player player))
                return;

            int level = ModEnchantmentHelper.getLevel(ModEnchantments.MULTI_ARROW, projectileContainer);
            if(level == 0)
                return;

            float maxSpreed = 0.4F;
            // Getting a vector perpendicular to the look direction
            Vec3 look = player.getLookAngle();
            Vec3 vec0 = new Vec3(look.z, -look.x, look.y).normalize();
            Vec3 vec1 = look.cross(vec0).normalize();
            for(int i=0; i<level; ++i)
            {
                Vec3 offset = vec0.scale(ModUtils.range(shooter.getRandom(), 0.1, maxSpreed));
                offset = offset.add(vec1.scale(ModUtils.range(shooter.getRandom(), 0.1, maxSpreed)));
                shootArrow(player, projectileContainer, player.getUseItemRemainingTicks(), offset);
            }
        });
    }

    // Copied from the bow item since there is no dedicated function
    private static void shootArrow(Player player, ItemStack bow, int remainingUseTicks, Vec3 offset)
    {
        Level world = player.level();

        // Getting the projectile from the player inventory (if creative returns a new arrow if none)
        ItemStack arrows = player.getProjectile(bow);
        if(arrows.isEmpty())
            return;

        // The pull must be enough
        int maxUseTime = bow.getUseDuration(player);
        float pull = BowItem.getPowerForTime(maxUseTime - remainingUseTicks);
        if(pull < 0.1)
            return;

        if (world instanceof ServerLevel)
        {
            // Consuming the projectile from the inventory as the bow does (considering infinity and creative mode)
            List<ItemStack> projectiles = AccessorRangedWeaponItem.loadAccess(bow, arrows, player);
            if(projectiles.isEmpty())
                return;

            // The enchantments of the bow are applied by the projectile itself
            ItemStack projectileStack = projectiles.getFirst();
            ArrowItem arrowItem = projectileStack.getItem() instanceof ArrowItem item ? item : (ArrowItem)Items.ARROW;
            AbstractArrow projectile = arrowItem.createArrow(world, projectileStack, player, bow);
            projectile.setPos(projectile.position().add(offset));
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, pull * 3.0f, 1.0f);
            if (pull == 1.0f)
                projectile.setCritArrow(true);

            bow.hurtAndBreak(1, player, player.getUsedItemHand().asEquipmentSlot());
            world.addFreshEntity(projectile);
        }

        float pitch = 1.0f / (world.getRandom().nextFloat() * 0.4f + 1.2f) + pull * 0.5f;
        world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0f, pitch);

        player.awardStat(Stats.ITEM_USED.get(bow.getItem()));
    }
}
