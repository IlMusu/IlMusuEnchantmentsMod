package com.ilmusu.musuen.client.renderers.entities;

import com.ilmusu.musuen.entities.ColossusEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

public class ColossusRenderer extends EntityRenderer<ColossusEntity, ColossusRenderer.ColossusRenderState>
{
    private final ItemModelResolver itemModelResolver;

    public ColossusRenderer(EntityRendererProvider.Context ctx)
    {
        super(ctx);
        this.itemModelResolver = ctx.getItemModelResolver();
    }

    @Override
    public ColossusRenderState createRenderState()
    {
        return new ColossusRenderState();
    }

    @Override
    protected boolean affectedByCulling(ColossusEntity entity)
    {
        return false;
    }

    @Override
    public void extractRenderState(ColossusEntity entity, ColossusRenderState state, float tickDelta)
    {
        super.extractRenderState(entity, state, tickDelta);
        this.itemModelResolver.updateForNonLiving(state.item, entity.getColossusStack(), ItemDisplayContext.FIXED, entity);
        state.facing = entity.getNearestViewDirection();
        state.yRot = entity.getYRot();
        state.level = entity.getLevel();
    }

    @Override
    public void submit(ColossusRenderState state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera)
    {
        if(state.ageInTicks < ColossusEntity.DAMAGE_AFTER_TICKS)
            return;

        float scale = 2.3F+(state.level-1)*1.2F;

        matrices.pushPose();

        Vec3 tr = new Vec3(state.facing.step()).scale(0.3);
        matrices.scale(scale, scale, scale);
        matrices.translate(tr.x, tr.y, tr.z);

        // Adding a random rotation when up or down
        if(state.facing == Direction.UP || state.facing == Direction.DOWN)
            matrices.rotate(Axis.YP.rotation(state.yRot));
        // Rotating to face direction
        if(state.facing == Direction.UP)
            matrices.rotate(Axis.ZP.rotationDegrees(-45));
        else if(state.facing == Direction.DOWN)
            matrices.rotate(Axis.ZP.rotationDegrees(-225));
        else if(state.facing == Direction.NORTH)
        {
            matrices.rotate(Axis.XP.rotationDegrees(-90));
            matrices.rotate(Axis.ZP.rotationDegrees(-45));
        }
        else if(state.facing == Direction.EAST)
        {
            matrices.rotate(Axis.XP.rotationDegrees(-90));
            matrices.rotate(Axis.ZP.rotationDegrees(-135));
        }
        else if(state.facing == Direction.SOUTH)
        {
            matrices.rotate(Axis.XP.rotationDegrees(-90));
            matrices.rotate(Axis.ZP.rotationDegrees(+135));
        }
        else if(state.facing == Direction.WEST)
        {
            matrices.rotate(Axis.XP.rotationDegrees(-90));
            matrices.rotate(Axis.ZP.rotationDegrees(+45));
        }

        state.item.submit(matrices, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        matrices.popPose();
        super.submit(state, matrices, collector, camera);
    }

    public static class ColossusRenderState extends EntityRenderState
    {
        public final ItemStackRenderState item = new ItemStackRenderState();
        public Direction facing = Direction.UP;
        public float yRot;
        public int level;
    }
}
