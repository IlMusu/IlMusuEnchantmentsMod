package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.LivingEntityElytraLandCallback;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.registries.ModSoundEvents;
import com.ilmusu.musuen.utils.ModUtils;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class WingspanEnchantment implements _IEnchantmentExtensions
{
    public static void takeWingspanKnockback(LivingEntity winged, LivingEntity entity, double strength)
    {
        if ((strength *= 1.0 - entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)) <= 0.0)
            return;

        entity.needsSync = true;
        Vec3 offset = entity.position().subtract(winged.position()).normalize();
        Vec3 knockback = new Vec3(offset.x(), 0.4F, offset.z()).scale(strength);
        entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5F).add(knockback));
    }

    static
    {
        LivingEntityElytraLandCallback.EVENT.register((entity ->
        {
            int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.WINGSPAN, entity);
            if(level == 0)
                return;

            float radius = 1.5F+level*1.5F;
            // The power of the knockback is based on both the level of the enchantment and the
            // velocity that player has when landing on the ground
            float power = (level*0.25F) + Math.min(3.0F, (float)entity.getDeltaMovement().length()*1.4F);

            AABB box = AABB.unitCubeFromLowerCorner(entity.position()).inflate(radius);
            entity.level().getEntities(entity, box, (other -> other instanceof LivingEntity))
                .forEach((living) -> takeWingspanKnockback(entity, (LivingEntity)living, power));

            float volume = Math.min(0.5F, power*0.35F);
            float pitch = ModUtils.range(entity.level().getRandom(), 1.2F, 1.6F);
            entity.level().playSound(null, entity, ModSoundEvents.LIVING_ELYTRA_WING_FLAP, SoundSource.PLAYERS, volume, pitch);
        }));
    }
}
