package com.ilmusu.musuen.enchantments;

import net.minecraft.world.damagesource.DamageSource;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.client.particles.eblock.BlockParticleEffect;
import com.ilmusu.musuen.mixins.interfaces._IPlayerTickers;
import com.ilmusu.musuen.networking.messages.ShockwaveEffectMessage;
import com.ilmusu.musuen.networking.messages.SwingHandMessage;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ShockwaveEnchantment implements _IEnchantmentExtensions
{
    public static void damageEntitiesWithShockwave(Player user, Vec3 pos, Vec3 direction, Vec3 perpendicular, float size, float damage)
    {
        Vec3 sideVec = perpendicular.scale(size);
        AABB box = new AABB(pos, pos).inflate(sideVec.x, 0.5F, sideVec.z);
        user.level().getEntities(user, box).forEach((entity ->
        {
            if(entity instanceof LivingEntity living && living.isAlive())
            {
                Vec3 knockbackVec = direction.scale(-1).add(ModUtils.randomInCircle(user.getRandom()).scale(0.2F)).normalize();
                DamageSource source = user.level().damageSources().playerAttack(user);
                living.knockback(ModUtils.range(living.getRandom(), 0.2F, 0.3F), knockbackVec.x, knockbackVec.z, source, damage);
                entity.hurt(source, damage);
            }
        }));
    }

    @SuppressWarnings("unused")
    public static void onShockwaveKeyBindingPress(Player player, int modifiers)
    {
        // The player must have a shield in its hand and be using it
        ItemStack stack = player.getMainHandItem();
        if(!(stack.getItem() instanceof ShieldItem) || !player.isUsingItem())
            return;
        if(player.getCooldowns().isOnCooldown(stack))
            return;

        int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.SHOCKWAVE, player);
        if(level == 0)
            return;

        AtomicReference<Vec3> posAtom = new AtomicReference<>(player.position());
        Vec3 direction = player.getLookAngle().multiply(1, 0, 1).normalize();
        Vec3 perpendicular = new Vec3(-direction.z, 0, direction.x);

        float size = 1.0F + level;
        float damage = 1.0F + level*0.7F;
        int duration = 20*(1+level);

        // Swinging player hand
        new SwingHandMessage().sendToClient((ServerPlayer)player);
        // Playing shield hit sound
        float pitch = ModUtils.range(player.level().getRandom(), 0.6F, 0.8F);
        player.level().playSound(null, player, SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0F, pitch);

        ((_IPlayerTickers)player).addTicker(new _IPlayerTickers.Ticker(duration)
            .onTicking(ticker ->
            {
                // Updating the position
                Vec3 pos = posAtom.get().add(direction.scale(0.4F));
                posAtom.set(pos);

                BlockState stateDown = player.level().getBlockState(BlockPos.containing(pos).below());
                BlockState state = player.level().getBlockState(BlockPos.containing(pos));
                if(!ModUtils.blocksMotion(stateDown) || ModUtils.blocksMotion(state))
                {
                    ticker.setFinished();
                    return;
                }

                // Spawning particles on the client
                new ShockwaveEffectMessage(pos, direction, size).sendToClientsTrackingAndSelf(player);
                // Damaging entities
                ShockwaveEnchantment.damageEntitiesWithShockwave(player, pos, direction, perpendicular, size, damage);
            }));

        // Damaging the shield
        stack.hurtAndBreak(5, player, EquipmentSlot.MAINHAND);
        // Disabling the shield for some time
        player.getCooldowns().addCooldown(stack, 20);
    }

    public static void spawnShockwaveEffects(Level world, RandomSource rand, Vec3 pos, float size, Vec3 direction)
    {
        // The vector perpendicular to the direction
        Vec3 side = new Vec3(-direction.z, 0, direction.x);
        // The state under the specified position
        BlockState state = world.getBlockState(BlockPos.containing(pos).below());

        for(float s=0.1F; s<=size; s+=0.3F)
        {
            for(float s1 : List.of(-s, s))
            {
                float parabola = -0.2F*s1*s1;
                Vec3 regression = direction.scale(parabola);
                Vec3 pos1 = pos.add(side.scale(s1)).add(regression).add(ModUtils.randomInCircle(rand).scale(0.5F));
                Vec3 vel = ModUtils.randomInCircle(rand).scale(0.1F);

                int life = ModUtils.range(rand, 5, 8);
                float size0 = ModUtils.range(rand, 0.10F, 0.20F);
                float height = ModUtils.range(rand, 0.10F, 0.3F);

                // Spawning particles
                for(int i=0; i<3; ++i)
                {
                    BlockParticleEffect particle = new BlockParticleEffect(state).life(life).size(size0).gravity(0.25F);
                    world.addParticle(particle, pos1.x, pos1.y+height, pos1.z, vel.x, vel.y, vel.z);
                }
            }
        }

        // Playing the block sound
        float pitch = ModUtils.range(rand, 0.8F, 1.2F);
        world.playLocalSound(pos.x, pos.y, pos.z, state.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.6F, pitch, false);
    }
}
