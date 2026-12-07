package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.LivingEntityAirJumpCallback;
import com.ilmusu.musuen.callbacks.PlayerLandCallback;
import com.ilmusu.musuen.client.particles.colored.ColoredParticleEffect;
import com.ilmusu.musuen.mixins.interfaces._IEntityPersistentNbt;
import com.ilmusu.musuen.networking.messages.SkyJumpEffectMessage;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.awt.*;

public class SkyJumpEnchantment
{
    private static final String SKY_JUMPS_TAG = Resources.MOD_ID+".count";

    protected static boolean canPerformAnotherSkyJump(Player player)
    {
        int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.SKY_JUMP, player);
        if(level == 0)
            return false;

        CompoundTag tag = ((_IEntityPersistentNbt)player).getPNBT();
        int additionalJumps = tag.getIntOr(SKY_JUMPS_TAG, 0);
        return additionalJumps < level*2;
    }

    static
    {
        LivingEntityAirJumpCallback.EVENT.register((entity, jumpCooldown) ->
        {
            // This should be executed only on the client, if on server it means that
            // the player is riding or something like that in which case we want to do nothing
            if(!entity.level().isClientSide())
                return false;

            // Player must be in air for this to work
            if(!(entity instanceof Player player) || entity.isInWater() || jumpCooldown > 5)
                return false;
            if(player.getVehicle() != null)
                return false;

            if(!canPerformAnotherSkyJump(player))
                return false;

            // Increasing the number of performed jumps
            entity.fallDistance = 0.0F;
            CompoundTag tag = ((_IEntityPersistentNbt)player).getPNBT();
            tag.putInt(SKY_JUMPS_TAG, tag.getIntOr(SKY_JUMPS_TAG, 0)+1);

            new SkyJumpEffectMessage(entity).sendToServer();
            return true;
        });

        PlayerLandCallback.EVENT.register(((player, fallDistance) ->
            ((_IEntityPersistentNbt)player).getPNBT().remove(SKY_JUMPS_TAG))
        );

        EntityElytraEvents.ALLOW.register(entity ->
        {
            if(!entity.level().isClientSide())
                return true;
            if(!(entity instanceof Player player))
                return true;
            return !canPerformAnotherSkyJump(player);
        });
    }

    public static void spawnSkyJumpEffects(Level world, Vec3 pos, RandomSource random)
    {
        float pitch = ModUtils.range(random, 0.4F, 0.6F);
        world.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.SLIME_JUMP, SoundSource.PLAYERS, 0.4F, pitch, false);

        Color gray = new Color(220, 220, 220);
        for(int i=0; i<10; ++i)
        {
            Color color = ModUtils.randomizeColor(random, gray, 20);
            Vec3 pos0 = pos.add(ModUtils.randomInCircle(random).scale(0.5F));
            Vec3 vel = ModUtils.randomInCircle(random).scale(0.1F);
            ParticleOptions particle = new ColoredParticleEffect(color).life(30).size(0.4F);
            world.addParticle(particle, pos0.x, pos0.y, pos0.z, vel.x, vel.y, vel.z);
        }
    }
}
