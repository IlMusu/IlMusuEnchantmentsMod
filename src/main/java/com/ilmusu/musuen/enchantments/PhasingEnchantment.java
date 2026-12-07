package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.PlayerFovMultiplierCallback;
import com.ilmusu.musuen.mixins.interfaces._IEntityPersistentNbt;
import com.ilmusu.musuen.mixins.interfaces._IPlayerTickers;
import com.ilmusu.musuen.networking.messages.PhasingSwitchMessage;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import com.ilmusu.musuen.utils.raycasting.ModRaycast;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class PhasingEnchantment implements _IDemonicEnchantment
{
    private static final String PHASING_TAG = Resources.MOD_ID+".is_phasing";
    private static final int TICK_DELAY_BETWEEN_PHASING = 10;

    public static float clientTargetFov = 1.0F;

    @SuppressWarnings("unused")
    public static boolean onPhasingKeyBindingPress(Player player, int modifiers)
    {
        long lastPhaseTick = ((_IEntityPersistentNbt)player).getPNBT().getLongOr(PHASING_TAG, 0L);
        if(player.level().getGameTime() - lastPhaseTick <= TICK_DELAY_BETWEEN_PHASING)
            return false;

        // The phasing enchantment must be present on the legs
        int level = ModEnchantmentHelper.getEquipmentLevel(ModEnchantments.PHASING, player);
        if(level == 0)
            return false;

        // The maximum distance the player can phase to
        float distance = level * 5.0F;

        // If there was no block on the path of the ray, simply teleport the player there
        BlockHitResult hitResult = ModRaycast.raycastFullBlock(player, 0.0F, distance);
        if(hitResult.getType() == HitResult.Type.MISS)
            return performPlayerPhasing(player, hitResult, level);

        AABB box = player.getLocalBoundsForPose(player.getPose()).inflate(0.3F, 0.0F, 0.3F);
        box = box.setMinY(box.minY+0.6F);
        float travelled = ModRaycast.computeTravelDistance(player, hitResult);
        HitResult phaseResult = ModRaycast.raycastBox(player, box, travelled+0.5F, distance);

        // If it is not possible to phase, teleport to the looked block
        if(phaseResult == null)
            return performPlayerPhasing(player, offsetFromDir(hitResult), level);

        // This is the actual phasing
        return performPlayerPhasing(player, phaseResult, level);
    }

    private static boolean performPlayerPhasing(Player player, HitResult result, int level)
    {
        // Modifies the target position to make it more suitable
        Vec3 target = result.getLocation();
        if(ModUtils.blocksMotion(player.level().getBlockState(BlockPos.containing(target))))
            target = new Vec3(target.x(), ((int)target.y())+1, target.z());

        // Prevents the teleport if the position is out of world
        float preDistance = (float)player.position().distanceTo(target);
        if(player.level().isOutsideBuildHeight(BlockPos.containing(target)) || preDistance < 2.0F)
        {
            float pitch = ModUtils.range(player.level().getRandom(), 0.5F, 0.7F);
            player.level().playSound(null, player, SoundEvents.BLAZE_DEATH, SoundSource.PLAYERS, 1.0F, pitch);
            return false;
        }
        
        Vec3 finalTarget = target;
        int fovEffectTime = 13;
        ((_IPlayerTickers)player).addTicker(new _IPlayerTickers.Ticker(fovEffectTime)
            .onEntering((ticker) ->
            {
                // The player starts to phase, registering in the nbt
                ((_IEntityPersistentNbt)player).getPNBT().putLong(PHASING_TAG, player.level().getGameTime()+fovEffectTime);
                // Sending the message for updating the player fov
                new PhasingSwitchMessage(true).sendToClient((ServerPlayer) player);

                Vec3 start = player.getEyePosition();
                Vec3 direction = finalTarget.subtract(start).normalize();
                float distance = Math.min((float)finalTarget.subtract(start).length(), 3.0F);
                for(float i=0; i<distance; i+=ModUtils.range(player.getRandom(), 0.7F, 1.1F))
                {
                    Vec3 pos = start.add(direction.scale(i));
                    ((ServerLevel)player.level()).sendParticles(ParticleTypes.SONIC_BOOM, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
                }
            })
            .onExiting((ticker) ->
            {
                // Teleporting player
                player.teleportTo(finalTarget.x, finalTarget.y(), finalTarget.z());
                float pitch = ModUtils.range(player.level().getRandom(), 0.8F, 1.2F);
                player.level().playSound(null, player, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.5F, pitch);

                // Sending the message for updating the player fov
                new PhasingSwitchMessage(false).sendToClient((ServerPlayer) player);

                // Consuming health
                float percentage = new ModUtils.Linear(1, 0.2F, 5, 0.3F).of(level);
                _IDemonicEnchantment.consumeHealthValue(player, percentage, false);
            })
        );

        return true;
    }

    private static BlockHitResult offsetFromDir(BlockHitResult result)
    {
        if(result.getDirection() == Direction.UP)
        {
            Vec3 pos = new Vec3(result.getLocation().x, result.getBlockPos().getY()+1, result.getLocation().z);
            return new BlockHitResult(pos, result.getDirection(), BlockPos.containing(pos), true);
        }
        if(result.getDirection() == Direction.DOWN)
        {
            Vec3 pos = new Vec3(result.getLocation().x, result.getBlockPos().getY()-2.5F, result.getLocation().z);
            return new BlockHitResult(pos, result.getDirection(), BlockPos.containing(pos), true);
        }

        Vector3f offset = result.getDirection().step();
        Vec3 pos = result.getLocation().add(0, -1, 0).add(new Vec3(offset));
        return new BlockHitResult(pos, result.getDirection(), BlockPos.containing(pos), true);
    }

    public static void onClientPlayerPhasing(boolean enter)
    {
        PhasingEnchantment.clientTargetFov = enter ? 1.8F : 1.0F;
    }

    static
    {
        PlayerFovMultiplierCallback.AFTER.register(((player) ->
        {
            if(PhasingEnchantment.clientTargetFov == 1.0F)
                return PlayerFovMultiplierCallback.FovParams.UNCHANGED;

            return new PlayerFovMultiplierCallback.FovParams(PhasingEnchantment.clientTargetFov)
                    .unclamped().velocity(0.35F);
        }));

        LootTableEvents.MODIFY.register(((key, builder, source, registries) ->
        {
            if(!key.equals(BuiltInLootTables.ANCIENT_CITY))
                return;

            // The enchantment might be disabled from the configuration
            registries.lookupOrThrow(Registries.ENCHANTMENT).get(ModEnchantments.PHASING).ifPresent(phasing ->
                // Adding enchanted book to ancient city loot table
                builder.pool(LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(Items.BOOK)
                        .setWeight(5)
                        .apply(EnchantRandomlyFunction.randomEnchantment().withEnchantment(phasing)))
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(1)))
                    .add(EmptyLootItem.emptyItem()
                        .setWeight(10))
                    .build())
            );
        }));
    }
}
