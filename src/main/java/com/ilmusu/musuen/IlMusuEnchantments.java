package com.ilmusu.musuen;

import com.ilmusu.musuen.registries.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;

public class IlMusuEnchantments implements ModInitializer, ClientModInitializer
{
	@Override
	public void onInitialize()
	{
		ModConfigurations.load();
		ModCustomRecipes.register();
		ModEnchantments.register();
		ModEntities.register();
		ModParticles.register();
		ModSoundEvents.register();
		ModCriteria.register();
		ModConfigurations.write();
		ModMessages.registerPayloads();
		ModMessages.ServerHandlers.register();
	}

	@Override
	public void onInitializeClient()
	{
		ModKeybindings.register();
		ModRenderings.register();
		ModParticles.registerFactories();
		ModEntities.registerRenders();
		ModMessages.ClientHandlers.register();
	}
}
