package com.ilmusu.musuen.mixins.mixin;

import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.registries.ModConfigurations;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.EntityHitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

public abstract class EnchantmentWithExtensions
{
    @Mixin(EnchantmentHelper.class)
    public static abstract class EnchantmentHelperModifications
    {
        @ModifyReturnValue(method = "getPossibleEntries", at = @At("RETURN"))
        private static List<EnchantmentLevelEntry> removeDemonicEntries(List<EnchantmentLevelEntry> entries,
            int level, ItemStack stack, Stream<RegistryEntry<Enchantment>> possibleEnchantments)
        {
            // The demonic enchantments are obtained only through the demonic enchanting, when it is enabled
            if(ModConfigurations.isDemonicEnchantingEnabled())
                entries.removeIf(entry -> ModEnchantmentHelper.isDemonic(entry.enchantment));
            return entries;
        }
    }

    @Mixin(PlayerEntity.class)
    public static abstract class PlayerModifications
    {
        @ModifyReturnValue(method = "getBlockBreakingSpeed", at = @At("RETURN"))
        private float afterComputingBlockBreakingSpeed(float speed)
        {
            PlayerEntity player = (PlayerEntity)(Object)this;
            return speed + ModEnchantmentHelper.getEnchantmentBreakSpeed(player.getMainHandStack());
        }

        @ModifyExpressionValue(method = "attack", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/entity/player/PlayerEntity;getDamageAgainst(Lnet/minecraft/entity/Entity;FLnet/minecraft/entity/damage/DamageSource;)F",
                ordinal = 0
        ))
        private float addStackDependantDamage(float damage, Entity target)
        {
            PlayerEntity player = (PlayerEntity)(Object)this;
            return damage + ModEnchantmentHelper.getAdditionalAttackDamage(player.getWeaponStack(), target);
        }
    }

    @Mixin(TridentEntity.class)
    public static abstract class TridentModifications
    {
        @ModifyExpressionValue(method = "onEntityHit", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/enchantment/EnchantmentHelper;getDamage(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/damage/DamageSource;F)F"
        ))
        private float addStackDependantDamage(float damage, EntityHitResult result)
        {
            TridentEntity trident = (TridentEntity)(Object)this;
            return damage + ModEnchantmentHelper.getAdditionalAttackDamage(trident.getWeaponStack(), result.getEntity());
        }
    }

    @Mixin(ItemStack.class)
    public static abstract class ItemStackExtensions
    {
        @Inject(method = "appendAttributeModifiersTooltip", at = @At("TAIL"))
        private void addAdditionalSpeedToTooltip(Consumer<Text> textConsumer, @Nullable PlayerEntity player, CallbackInfo ci)
        {
            ItemStack stack = (ItemStack)(Object)this;
            AttributeModifiersComponent modifiers = stack.getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, AttributeModifiersComponent.DEFAULT);
            if(!modifiers.showInTooltip())
                return;

            float additionalDigSpeed = ModEnchantmentHelper.getEnchantmentBreakSpeed(stack);
            if(additionalDigSpeed == 0.0F)
                return;

            // Adding the tooltip
            String operation = "attribute.modifier.plus."+EntityAttributeModifier.Operation.ADD_VALUE.getId();
            Text attributeName = Text.translatable("attribute.name.generic.musuen.break_speed");
            String value = AttributeModifiersComponent.DECIMAL_FORMAT.format(additionalDigSpeed);
            textConsumer.accept(Text.literal(" ").append(Text.translatable(operation, value, attributeName)).formatted(Formatting.DARK_GREEN));
        }
    }
}
