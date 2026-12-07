package com.ilmusu.musuen.registries;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.client.renderers.entities.ColossusPartRenderer;
import com.ilmusu.musuen.client.renderers.entities.ColossusRenderer;
import com.ilmusu.musuen.entities.ColossusEntity;
import com.ilmusu.musuen.entities.ColossusPartEntity;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities
{
    public static EntityType<ColossusEntity> COLOSSUS;
    public static EntityType<ColossusPartEntity> COLOSSUS_PART;

    public static void register()
    {
        COLOSSUS = register("colossus", EntityType.Builder.of(ColossusEntity::new, MobCategory.MISC)
            .sized(0.1F, 0.1F).clientTrackingRange(6).updateInterval(20));

        COLOSSUS_PART = register("colossus_part", EntityType.Builder.of(ColossusPartEntity::new, MobCategory.MISC)
            .sized(0.8F, 0.8F));
    }

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder)
    {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Resources.identifier(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void registerRenders()
    {
        EntityRendererRegistry.register(COLOSSUS, ColossusRenderer::new);
        EntityRendererRegistry.register(COLOSSUS_PART, ColossusPartRenderer::new);
    }
}
