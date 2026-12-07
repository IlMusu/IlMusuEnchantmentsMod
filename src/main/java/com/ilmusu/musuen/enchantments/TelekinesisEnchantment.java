package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.callbacks.EntityItemDropCallback;
import com.ilmusu.musuen.client.particles.colored.ColoredParticleEffect;
import com.ilmusu.musuen.mixins.interfaces._IPlayerTickers;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import java.awt.*;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.Vec3;

public class TelekinesisEnchantment implements _IEnchantmentExtensions
{
    static
    {
        EntityItemDropCallback.BEFORE.register(((entity, item, source) ->
        {
            if(source == null || entity.level().isClientSide() || !(source.getEntity() instanceof Player player))
                return true;

            int level;
            if(source.getDirectEntity() instanceof AbstractArrow persistent)
                level = ModEnchantmentHelper.getLevel(ModEnchantments.TELEKINESIS, persistent.getWeaponItem());
            else
                level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.TELEKINESIS, player);

            if(level == 0)
                return true;

            ((_IPlayerTickers)player).addTicker(new _IPlayerTickers.Ticker(ModUtils.range(player.getRandom(), 25, 50))
                .onExiting((ticker) ->
                {
                    if(!item.isAlive() || !player.isAlive())
                        return;

                    // Spawning effect particle
                    int count = ModUtils.range(player.getRandom(), 10, 20);
                    ParticleOptions particle = new ColoredParticleEffect(new Color(113, 50, 168)).life(20).size(0.2F);
                    ((ServerLevel)item.level()).sendParticles(particle, item.getX(), item.getY()+0.25F, item.getZ(), count, 0, 0, 0, 0.02F);
                    // Playing teleport sound
                    Vec3 pos = item.position();
                    float pitch = ModUtils.range(player.level().getRandom(), 1.0F, 1.2F);
                    item.level().playSound(null, pos.x, pos.y, pos.z, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.AMBIENT, 0.8F, pitch);

                    // Teleporting the stack to the player
                    item.setPos(player.position());
                }));

            return true;
        }));
    }
}
