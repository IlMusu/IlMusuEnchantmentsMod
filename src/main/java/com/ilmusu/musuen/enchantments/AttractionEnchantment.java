package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.PlayerTickCallback;
import com.ilmusu.musuen.registries.ModEnchantments;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AttractionEnchantment
{
    static
    {
        PlayerTickCallback.AFTER.register((player ->
        {
            if(player.level().isClientSide())
                return;

            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.ATTRACTION, player);
            if(level <= 0)
                return;

            // Computing the attraction radius
            int radius = level*2;
            AABB box = AABB.unitCubeFromLowerCorner(player.position()).inflate(radius);

            // Getting item and experience orb entities to attract them toward the player
            List<Entity> entities = new ArrayList<>();
            entities.addAll(player.level().getEntities(EntityTypes.ITEM, box, item -> true));
            entities.addAll(player.level().getEntities(EntityTypes.EXPERIENCE_ORB, box, item -> true));

            // Attracting the entities toward the player
            entities.forEach(item ->
            {
                // Moving entity and updating on client
                Vec3 vec = player.position().subtract(item.position()).normalize();
                Vec3 delta = item.getDeltaMovement();
                item.setDeltaMovement(delta.add(vec.scale(0.03F)));
                item.syncVelocity = true;
            });
        }));
    }
}
