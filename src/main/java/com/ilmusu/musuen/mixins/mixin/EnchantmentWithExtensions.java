package com.ilmusu.musuen.mixins.mixin;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.registries.ModConfigurations;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.phys.EntityHitResult;

public abstract class EnchantmentWithExtensions
{
    @Mixin(EnchantmentHelper.class)
    public static abstract class EnchantmentHelperModifications
    {
        @ModifyReturnValue(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
        private static List<EnchantmentInstance> removeDemonicEntries(List<EnchantmentInstance> entries,
            int level, ItemStack stack, Stream<Holder<Enchantment>> possibleEnchantments)
        {
            // The demonic enchantments are obtained only through the demonic enchanting, when it is enabled
            if(ModConfigurations.isDemonicEnchantingEnabled())
                entries.removeIf(entry -> ModEnchantmentHelper.isDemonic(entry.enchantment()));
            return entries;
        }
    }

    @Mixin(Player.class)
    public static abstract class PlayerModifications
    {
        @ModifyReturnValue(method = "getDestroySpeed", at = @At("RETURN"))
        private float afterComputingBlockBreakingSpeed(float speed)
        {
            Player player = (Player)(Object)this;
            return speed + ModEnchantmentHelper.getEnchantmentBreakSpeed(player.getMainHandItem());
        }

        @ModifyExpressionValue(method = "attack", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/player/Player;getEnchantedDamage(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)F",
                ordinal = 0
        ))
        private float addStackDependantDamage(float damage, Entity target)
        {
            Player player = (Player)(Object)this;
            return damage + ModEnchantmentHelper.getAdditionalAttackDamage(player.getWeaponItem(), target);
        }

        // Spears do not use the normal attack: their jab and charge attacks use the stab attack
        @ModifyExpressionValue(method = "stabAttack", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/player/Player;getEnchantedDamage(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)F"
        ))
        private float addStackDependantDamageOnStab(float damage, EquipmentSlot slot, Entity target)
        {
            Player player = (Player)(Object)this;
            return damage + ModEnchantmentHelper.getAdditionalAttackDamage(player.getItemBySlot(slot), target);
        }
    }

    @Mixin(ThrownTrident.class)
    public static abstract class TridentModifications
    {
        @ModifyExpressionValue(method = "onHitEntity", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyDamage(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)F"
        ))
        private float addStackDependantDamage(float damage, EntityHitResult result)
        {
            ThrownTrident trident = (ThrownTrident)(Object)this;
            return damage + ModEnchantmentHelper.getAdditionalAttackDamage(trident.getWeaponItem(), result.getEntity());
        }
    }

    @Mixin(ItemStack.class)
    public static abstract class ItemStackExtensions
    {
        @Inject(method = "addAttributeTooltips", at = @At("TAIL"))
        private void addAdditionalSpeedToTooltip(Consumer<Component> textConsumer, TooltipDisplay display, @Nullable Player player, CallbackInfo ci)
        {
            ItemStack stack = (ItemStack)(Object)this;
            if(!display.shows(DataComponents.ATTRIBUTE_MODIFIERS))
                return;

            float additionalDigSpeed = ModEnchantmentHelper.getEnchantmentBreakSpeed(stack);
            if(additionalDigSpeed == 0.0F)
                return;

            // Adding the tooltip
            String operation = "attribute.modifier.plus."+AttributeModifier.Operation.ADD_VALUE.id();
            Component attributeName = Component.translatable("attribute.name.generic.musuen.break_speed");
            String value = ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(additionalDigSpeed);
            textConsumer.accept(Component.literal(" ").append(Component.translatable(operation, value, attributeName)).withStyle(ChatFormatting.DARK_GREEN));
        }
    }
}
