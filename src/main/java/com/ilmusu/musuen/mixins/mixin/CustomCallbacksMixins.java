package com.ilmusu.musuen.mixins.mixin;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.*;
import com.ilmusu.musuen.mixins.interfaces._IEntityDeathSource;
import com.ilmusu.musuen.networking.messages.PlayerJumpMessage;
import com.ilmusu.musuen.utils.ModUtils;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.levelgen.PhantomSpawner;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

public abstract class CustomCallbacksMixins
{
    @Mixin(ThrownTrident.class)
    public abstract static class TridentEntityCallbacks
    {
        @Inject(method = "onHitEntity", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyDamage(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)F"
        ))
        private void beforeComputingEnchantmentDamage(EntityHitResult result, CallbackInfo ci)
        {
            ThrownTrident trident = ((ThrownTrident)(Object)this);
            PlayerAttackCallback.BEFORE_ENCHANTMENT_DAMAGE.invoker().handler(
                    trident.getOwner(), trident.getWeaponItem(), result.getEntity(), InteractionHand.MAIN_HAND);
        }

        @Inject(method = "onHitEntity", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyDamage(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)F",
                shift = At.Shift.AFTER
        ))
        private void afterComputingEnchantmentDamage(EntityHitResult result, CallbackInfo ci)
        {
            ThrownTrident trident = ((ThrownTrident)(Object)this);
            PlayerAttackCallback.AFTER_ENCHANTMENT_DAMAGE.invoker().handler(
                    trident.getOwner(), trident.getWeaponItem(), result.getEntity(), InteractionHand.MAIN_HAND);
        }
    }

    @Mixin(TridentItem.class)
    public abstract static class TridentItemCallbacks
    {
        @ModifyExpressionValue(method = "releaseUsing", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/projectile/Projectile;spawnProjectileFromRotation(Lnet/minecraft/world/entity/projectile/Projectile$ProjectileFactory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;FFF)Lnet/minecraft/world/entity/projectile/Projectile;"
        ))
        private Projectile afterShootingTrident(Projectile projectile, ItemStack stack, Level world, LivingEntity user, int remainingUseTicks)
        {
            if(projectile instanceof ThrownTrident trident)
                ProjectileShotCallback.AFTER.invoker().handler(user, trident.getPickupItemStackOrigin(), trident);
            return projectile;
        }
    }

    @Mixin(ProjectileWeaponItem.class)
    public abstract static class RangedWeaponItemCallbacks
    {
        @ModifyExpressionValue(method = "shoot", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/projectile/Projectile;spawnProjectile(Lnet/minecraft/world/entity/projectile/Projectile;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Ljava/util/function/Consumer;)Lnet/minecraft/world/entity/projectile/Projectile;"
        ))
        private Projectile afterProjectileEntityCreated(Projectile projectile, ServerLevel world, LivingEntity shooter, InteractionHand hand,
                                                        ItemStack stack, List<ItemStack> projectiles, float speed, float divergence,
                                                        boolean critical, @Nullable LivingEntity target)
        {
            ProjectileShotCallback.AFTER.invoker().handler(shooter, stack, projectile);
            return projectile;
        }
    }

    @Mixin(CrossbowItem.class)
    public abstract static class CrossbowItemCallbacks
    {
        @Inject(method = "tryLoadProjectiles", at = @At("HEAD"))
        private static void beforeLoadingProjectiles(LivingEntity shooter, ItemStack crossbow, CallbackInfoReturnable<Boolean> cir)
        {
            ProjectileLoadCallback.BEFORE.invoker().handler(shooter, crossbow);
        }

        @Inject(method = "performShooting", at = @At("TAIL"))
        private void afterShootingAllProjectiles(Level world, LivingEntity shooter, InteractionHand hand, ItemStack stack, float speed,
                                                 float divergence, @Nullable LivingEntity target, CallbackInfo ci)
        {
            if(!world.isClientSide())
                ProjectileShotCallback.AFTER_MULTIPLE.invoker().handler(shooter, stack, null);
        }
    }

    @Mixin(AbstractArrow.class)
    public abstract static class PersistentProjectileEntityCallbacks
    {
        @Inject(method = "onHitEntity", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/Entity;setRemainingFireTicks(I)V",
                shift = At.Shift.AFTER
        ))
        private void beforeProjectileReflected(EntityHitResult hit, CallbackInfo ci)
        {
            ProjectileReflectionCallback.BEFORE.invoker().handler(hit, (AbstractArrow)(Object)this);
        }
    }

    @Mixin(Player.class)
    public abstract static class PlayerCallbacks
    {
        @Inject(method = "attack", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/player/Player;getEnchantedDamage(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)F",
                ordinal = 0
        ))
        private void beforeComputingEnchantmentDamage(Entity target, CallbackInfo ci)
        {
            Player player = (Player)(Object)this;
            PlayerAttackCallback.BEFORE_ENCHANTMENT_DAMAGE.invoker().handler(player, player.getMainHandItem(), target, InteractionHand.MAIN_HAND);
        }

        @Inject(method = "attack", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/player/Player;getEnchantedDamage(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)F",
                ordinal = 0,
                shift = At.Shift.AFTER
        ))
        private void afterComputingEnchantmentDamage(Entity target, CallbackInfo ci)
        {
            Player player = (Player)(Object)this;
            PlayerAttackCallback.AFTER_ENCHANTMENT_DAMAGE.invoker().handler(player, player.getMainHandItem(), target, InteractionHand.MAIN_HAND);
        }

        // Spears do not use the normal attack: their jab and charge attacks use the stab attack
        // Each stabbed entity counts as a separate attack
        @Inject(method = "stabAttack", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/player/Player;getEnchantedDamage(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)F"
        ))
        private void beforeComputingStabEnchantmentDamage(EquipmentSlot slot, Entity target, float baseDamage, boolean dealsDamage,
                                                          boolean dealsKnockback, boolean dismounts, CallbackInfoReturnable<Boolean> cir)
        {
            // The charge attack of the spear might only knock back or dismount the target
            if(!dealsDamage)
                return;
            Player player = (Player)(Object)this;
            InteractionHand hand = slot == EquipmentSlot.OFFHAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            PlayerAttackCallback.BEFORE_ENCHANTMENT_DAMAGE.invoker().handler(player, player.getItemBySlot(slot), target, hand);
        }

        @Inject(method = "stabAttack", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/player/Player;getEnchantedDamage(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)F",
                shift = At.Shift.AFTER
        ))
        private void afterComputingStabEnchantmentDamage(EquipmentSlot slot, Entity target, float baseDamage, boolean dealsDamage,
                                                         boolean dealsKnockback, boolean dismounts, CallbackInfoReturnable<Boolean> cir)
        {
            if(!dealsDamage)
                return;
            Player player = (Player)(Object)this;
            InteractionHand hand = slot == EquipmentSlot.OFFHAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            PlayerAttackCallback.AFTER_ENCHANTMENT_DAMAGE.invoker().handler(player, player.getItemBySlot(slot), target, hand);
        }

        @ModifyReturnValue(method = "getDestroySpeed", at = @At("RETURN"))
        private float afterComputingBlockBreakingSpeed(float speed)
        {
            Player player = (Player)(Object)this;
            BlockPos pos = ModUtils.getCurrentMiningPos(player);

            // If the player is not actually mining a block, return the default speed
            if(pos == null)
                return speed;

            // Multiplying the speed with the computed multiplier
            float multiplier = PlayerBreakSpeedCallback.AFTER.invoker().handler(player, player.getMainHandItem(), pos);
            return speed * multiplier;
        }

        @Inject(method = "causeFallDamage", at = @At("HEAD"))
        private void onPlayerLandingOnBlock(double fallDistance, float damageMultiplier, DamageSource damageSource, CallbackInfoReturnable<Boolean> cir)
        {
            PlayerLandCallback.EVENT.invoker().handler((Player)(Object)this, (float)fallDistance);
        }

        @Inject(method = "tick", at = @At("HEAD"))
        private void afterPlayerTick(CallbackInfo ci)
        {
            PlayerTickCallback.BEFORE.invoker().handler((Player)(Object)this);
        }

        @Inject(method = "tick", at = @At("TAIL"))
        private void beforePlayerTick(CallbackInfo ci)
        {
            PlayerTickCallback.AFTER.invoker().handler((Player)(Object)this);
        }

        @Inject(method = "dropEquipment", at = @At("TAIL"))
        private void afterDroppingInventory(ServerLevel world, CallbackInfo ci)
        {
            PlayerDropInventoryCallback.AFTER.invoker().handler((Player)(Object)this);
        }
    }

    @Mixin(Inventory.class)
    public abstract static class PlayerInventoryCallbacks
    {
        @Inject(method = "setItem", at = @At("TAIL"))
        private void afterSettingStackInPlayerInventory(int slot, ItemStack stack, CallbackInfo ci)
        {
            // Player might be null when a PlayerInventory is created as placeholder
            Inventory inventory = (Inventory)(Object)this;
            EquipmentSlot equipmentSlot = Inventory.EQUIPMENT_SLOT_MAPPING.get(slot);
            if(equipmentSlot == null || equipmentSlot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR || inventory.player == null)
                return;

            PlayerEquipCallback.ARMOR.invoker().handler(inventory.player, stack, equipmentSlot);
        }
    }

    @Mixin(FireworkRocketEntity.class)
    public abstract static class FireworkRocketEntityCallbacks
    {
        @Shadow private @Nullable LivingEntity attachedToEntity;

        @ModifyExpressionValue(method = "tick", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;"
        ))
        private Vec3 beforeComputingElytraVelocity(Vec3 rotation)
        {
            return FireworkElytraSpeedCallback.EVENT.invoker().handler(this.attachedToEntity, (FireworkRocketEntity)(Object)this, rotation);
        }
    }

    @Mixin(Projectile.class)
    public abstract static class ProjectileEntityCallback
    {
        @Inject(method = "onHit", at = @At("TAIL"))
        private void afterCollision(HitResult hitResult, CallbackInfo ci)
        {
            ProjectileHitCallback.AFTER.invoker().handler((Projectile)(Object)this, hitResult);
        }
    }

    @Mixin(LivingEntity.class)
    public abstract static class LivingEntityCallbacks
    {
        @Shadow public abstract boolean isFallFlying();
        @Shadow public abstract void jumpFromGround();

        @Shadow private int noJumpDelay;
        @Shadow protected boolean jumping;

        @Inject(method = "updateFallFlying", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/LivingEntity;setSharedFlag(IZ)V",
                shift = At.Shift.AFTER
        ))
        private void beforeElytraLanding(CallbackInfo ci)
        {
            if(this.isFallFlying())
                return;
            LivingEntityElytraLandCallback.EVENT.invoker().handler((LivingEntity)(Object)this);
        }

        @ModifyReturnValue(method = "getDamageAfterArmorAbsorb", at = @At("RETURN"))
        private float beforeApplyingProtectionToDamage(float damage, DamageSource source, float amount)
        {
            if(damage <= 0)
                return damage;

            LivingEntity entity = (LivingEntity)(Object)this;
            return LivingEntityDamageCallback.BEFORE_PROTECTION.invoker().handler(entity, source, damage);
        }

        @ModifyVariable(method = "causeFallDamage", at = @At(value = "LOAD", ordinal = 0))
        private int beforeApplyingFallDamageToLiving(int damage, double fallDistance, float damageMultiplier, DamageSource damageSource)
        {
            if(damage <= 0)
                return damage;

            LivingEntity entity = (LivingEntity)(Object)this;
            return (int)LivingEntityDamageCallback.BEFORE_FALL.invoker().handler(entity, damageSource, damage);
        }

        @Inject(method = "actuallyHurt", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/LivingEntity;gameEvent(Lnet/minecraft/core/Holder;)V",
                shift = At.Shift.AFTER
        ))
        private void afterApplyingDamage(ServerLevel world, DamageSource source, float amount, CallbackInfo ci)
        {
            LivingEntity entity = (LivingEntity)(Object)this;
            LivingEntityDamageCallback.AFTER.invoker().handler(entity, source, amount);
        }

        @Inject(method = "aiStep", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V",
                ordinal = 2
        ))
        private void afterJumpCheck(CallbackInfo ci)
        {
            LivingEntity entity = (LivingEntity)(Object)this;
            if(entity instanceof Player && ((Player) entity).getAbilities().flying)
                return;
            if(!this.jumping || entity.onGround() || entity.getInBlockState().getBlock() instanceof LiquidBlock)
                return;

            if(LivingEntityAirJumpCallback.EVENT.invoker().handler(entity, this.noJumpDelay))
            {
                // Making the player perform another jump
                this.jumpFromGround();
                new PlayerJumpMessage().sendToServer();
                // The jump cooldown needs to be set correctly
                this.noJumpDelay = 10;
                // Also resetting the fall distance
                entity.resetFallDistance();
            }
        }

        @Inject(method = "jumpFromGround", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/LivingEntity;isSprinting()Z")
        )
        private void onLivingJump(CallbackInfo ci)
        {
            LivingEntity entity = (LivingEntity)(Object)this;
            Vec3 velocity = LivingEntityJumpCallback.EVENT.invoker().handler(entity, entity.getDeltaMovement());
            entity.setDeltaMovement(velocity);
        }

        @ModifyArg(method = "applyItemBlocking", index = 2, at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/item/component/BlocksAttacks;resolveBlockedDamage(Lnet/minecraft/world/damagesource/DamageSource;FD)F"
        ))
        private double applyShieldCoverage(DamageSource source, float damage, double angle)
        {
            LivingEntity user = (LivingEntity)(Object)this;

            // The coverage is the cosine of the angle between the view and the direction from the source
            // Converting it to the maximum angle from the view at which the attack is blocked
            double coverage = ShieldCoverageCallback.BEFORE.invoker().handler(user, user.getUseItem(), source);
            if(coverage > 0.0 && angle < Math.acos(-Math.min(coverage, 1.0)))
                return 0.0;
            return angle;
        }

        @Inject(method = "setItemSlot", at = @At("TAIL"))
        private void afterEquippingStack(EquipmentSlot slot, ItemStack stack, CallbackInfo ci)
        {
            if(!((Object)this instanceof Player player))
                return;

            if(slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR)
                PlayerEquipCallback.ARMOR.invoker().handler(player, stack, slot);
            else if(slot == EquipmentSlot.MAINHAND)
                PlayerEquipCallback.MAINHAND.invoker().handler(player, stack, slot);
        }

        @Inject(method = "dropCustomDeathLoot", at = @At("HEAD"))
        private void onDroppingEquipment(ServerLevel world, DamageSource source, boolean causedByPlayer, CallbackInfo ci)
        {
            LivingEntity dropper = (LivingEntity)(Object)this;
            EntityEquipmentDropCallback.EVENT.invoker().handler(dropper, source, causedByPlayer);
        }
    }

    @Mixin(PhantomSpawner.class)
    public abstract static class PhantomSpawnerCallbacks
    {
        @ModifyExpressionValue(method = "tick", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/util/Mth;clamp(III)I"
        ))
        private int beforeSpawningPhantom(int insomnia, @Local ServerPlayer player)
        {
            insomnia = (int) PhantomSpawnCallback.BEFORE.invoker().handler(player, insomnia);
            return Math.max(1, insomnia);
        }
    }

    @Mixin(Entity.class)
    public abstract static class EntityCallbacks
    {
        @Inject(method = "spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/entity/item/ItemEntity;", cancellable = true, at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"
        ))
        private void beforeEntityDropsItemStack(ServerLevel world, ItemStack stack, Vec3 offset, CallbackInfoReturnable<ItemEntity> cir, @Local ItemEntity item)
        {
            DamageSource source = ((_IEntityDeathSource)this).getDeathDamageSource();
            Entity entity = (Entity)(Object)this;
            boolean shouldDrop = EntityItemDropCallback.BEFORE.invoker().handler(entity, item, source);
            if(!shouldDrop)
                cir.setReturnValue(null);
        }
    }

    @Mixin(ItemEntity.class)
    public abstract static class ItemEntityCallbacks
    {
        @Inject(method = "setItem", at = @At("TAIL"))
        private void onEntityCreation(ItemStack stack, CallbackInfo ci)
        {
            ItemEntityStackCallback.EVENT.invoker().handler((ItemEntity)(Object)this, stack);
        }
    }

    @Mixin(ItemStack.class)
    public abstract static class ItemStackCallbacks
    {
        @Inject(method = "use", at = @At("HEAD"))
        private void onItemStackUse(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir)
        {
            ItemStack stack = (ItemStack)(Object)this;
            PlayerItemUseCallback.EVENT.invoker().handler(user, hand, stack);
        }
    }

    @Mixin(FirstPersonHandsAndItems.class)
    public abstract static class HeldItemRendererMixins
    {
        @ModifyReturnValue(method = "shouldInstantlyReplaceVisibleItem", at = @At("RETURN"))
        private boolean preventNbtChangeAnimation(boolean replace, ItemStack currentStack, ItemStack newStack)
        {
            if(replace || currentStack.getItem() != newStack.getItem())
                return replace;
            return ModUtils.getCustomBoolean(newStack, Resources.DONT_ANIMATE_TAG) ||
                   ModUtils.getCustomBoolean(currentStack, Resources.DONT_ANIMATE_TAG);
        }
    }

    @Mixin(EntityRenderer.class)
    public abstract static class EntityRendererCallbacks
    {
        @Inject(method = "extractRenderState", at = @At("TAIL"))
        private void afterExtractingRenderState(Entity entity, EntityRenderState state, float tickDelta, CallbackInfo ci)
        {
            EntityRendererCallback.AFTER_EXTRACTING_STATE.invoker().handler(entity, state, tickDelta);
        }
    }

    @Mixin(Camera.class)
    public static abstract class CameraCallbacks
    {
        @Shadow private float fovModifier;
        @Shadow private float oldFovModifier;
        @Unique private static PlayerFovMultiplierCallback.FovParams fovParams = PlayerFovMultiplierCallback.FovParams.UNCHANGED;

        @ModifyExpressionValue(method = "tickFov", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/player/AbstractClientPlayer;getFieldOfViewModifier(ZF)F"
        ))
        private float afterGettingCameraFovMultiplier(float multiplier)
        {
            Player player = Minecraft.getInstance().player;
            fovParams = PlayerFovMultiplierCallback.AFTER.invoker().handler(player);

            if(fovParams.shouldNotChange())
                return multiplier;

            return multiplier * fovParams.getAdditionalMultiplier();
        }

        @Inject(method = "tickFov", at = @At(
                value = "FIELD",
                target = "Lnet/minecraft/client/Camera;fovModifier:F",
                opcode = Opcodes.PUTFIELD,
                ordinal = 0,
                shift = At.Shift.AFTER
        ))
        private void modifyUpdateSpeed(CallbackInfo ci)
        {
            if(fovParams.shouldNotChange())
                return;

            float delta = (this.fovModifier - this.oldFovModifier) * 2;
            float deltaSpeed = (fovParams.getUpdateVelocity() - 0.5F);
            this.fovModifier += delta * deltaSpeed;
        }

        @WrapOperation(method = "tickFov", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/util/Mth;clamp(FFF)F"
        ))
        private float beforeClampingFov(float value, float min, float max, Operation<Float> original)
        {
            if(fovParams.isUnclamped())
                return value;
            return original.call(value, min, max);
        }
    }

    @Mixin(GameRenderer.class)
    public static abstract class GameRendererCallbacks
    {
        @ModifyExpressionValue(method = "bobHurt", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/util/Mth;sin(D)F"
        ))
        private float changeHurtTiltingAmount(float tilt)
        {
            return tilt * PlayerHurtTiltCallback.EVENT.invoker().handler(Minecraft.getInstance().player);
        }
    }
}
