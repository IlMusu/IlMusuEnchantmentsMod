package com.ilmusu.musuen.mixins.mixin;

import com.ilmusu.musuen.mixins.interfaces._IModDamageSources;
import com.ilmusu.musuen.registries.ModDamageTypes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DamageSources.class)
public abstract class ModDamageSources implements _IModDamageSources
{
    @Shadow public abstract DamageSource source(ResourceKey<DamageType> key);

    @Shadow public abstract DamageSource source(ResourceKey<DamageType> key, @Nullable Entity attacker);

    @Unique private DamageSource demonicEnchanting;
    @Unique private DamageSource demonicDamage;

    @Inject(method = "<init>", at = @At("TAIL"))
    public void onInitialization(RegistryAccess registryManager, CallbackInfo ci)
    {
        this.demonicEnchanting = this.source(ModDamageTypes.DEMONIC_ENCHANTING);
        this.demonicDamage = this.source(ModDamageTypes.DEMONIC_DAMAGE);
    }

    @Override
    public DamageSource demonicEnchanting()
    {
        return this.demonicEnchanting;
    }

    @Override
    public DamageSource demonicDamage()
    {
        return this.demonicDamage;
    }

    @Override
    public DamageSource colossus(@Nullable Entity attacker)
    {
        return this.source(ModDamageTypes.COLOSSUS, attacker);
    }
}
