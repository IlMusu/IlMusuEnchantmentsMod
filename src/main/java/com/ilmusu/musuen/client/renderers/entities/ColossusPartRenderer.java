package com.ilmusu.musuen.client.renderers.entities;

import com.ilmusu.musuen.entities.ColossusPartEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class ColossusPartRenderer extends EntityRenderer<ColossusPartEntity, EntityRenderState>
{
    public ColossusPartRenderer(EntityRendererProvider.Context ctx)
    {
        super(ctx);
    }

    @Override
    public EntityRenderState createRenderState()
    {
        return new EntityRenderState();
    }
}
