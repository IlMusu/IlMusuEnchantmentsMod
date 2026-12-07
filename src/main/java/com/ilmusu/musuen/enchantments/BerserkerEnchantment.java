package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.HudRenderCallback;
import com.ilmusu.musuen.callbacks.PlayerAttackCallback;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.networking.messages.BerserkOverlayMessage;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class BerserkerEnchantment implements _IDemonicEnchantment, _IEnchantmentExtensions
{
    private static final String BERSERK_TAG = Resources.MOD_ID+".berserk";
    private static final String BERSERK_DAMAGE_TAG = Resources.MOD_ID+".berserk_damage";
    private static final String BERSERK_TIME_TAG = Resources.MOD_ID+".berserk_time";

    private static ModUtils.Linear berserkOverlay;
    private static float berserkOverlayTime;

    @Override
    public float getAdditionalAttackDamage(ItemStack stack, int level, Entity target)
    {
        if(!ModUtils.hasCustomNbt(stack, BERSERK_TAG))
            return 0.0F;
        return ModUtils.getCustomNbt(stack).getCompound(BERSERK_TAG).getFloat(BERSERK_DAMAGE_TAG);
    }

    public static float getDamageForHealthConsumed(float health, float level)
    {
        return health + level*0.2F;
    }

    static
    {
        PlayerAttackCallback.BEFORE_ENCHANTMENT_DAMAGE.register((entity, stack, attacked, hand) ->
        {
            if (!(entity instanceof LivingEntity living) || entity.getWorld().isClient)
                return;

            int level = ModEnchantmentHelper.getLevel(ModEnchantments.BERSERKER, stack);
            if(level == 0)
                return;

            NbtCompound nbt = ModUtils.getCustomNbt(stack).getCompound(BERSERK_TAG);
            long time = nbt.getLong(BERSERK_TIME_TAG);
            long dTime = living.getWorld().getTime() - time;
            long maxDTime = (long) (20*(2+level*0.5));

            // The base additional damage is the previous one if not much time has passed
            float additionalDamage = (dTime > 0 && dTime < maxDTime) ? nbt.getFloat(BERSERK_DAMAGE_TAG) : 0.0F;
            float maxAdditionalDamage = 5.0F*level;

            // The percentage of health to consume at the current level of the enchantment
            // Not using the min and max levels so that the enchantment is able to scale
            float percentage = new ModUtils.Linear(1, 0.05F, 5, 0.10F).of(level);
            // Getting the amount of actually consumed health and the related damage
            float consumed = _IDemonicEnchantment.consumeHealthValue(living, percentage, false);
            additionalDamage += getDamageForHealthConsumed(consumed, level);
            additionalDamage = Math.min(additionalDamage, maxAdditionalDamage);

            // Sending the message for the overlay
            if(living instanceof PlayerEntity player)
                new BerserkOverlayMessage((int)maxDTime).sendToClient((ServerPlayerEntity)player);

            // Setting the additional damage before attacking the entity
            nbt.putLong(BERSERK_TIME_TAG, living.getWorld().getTime());
            nbt.putFloat(BERSERK_DAMAGE_TAG, additionalDamage);
            ModUtils.updateCustomNbt(stack, custom -> custom.put(BERSERK_TAG, nbt));
        });
    }

    @Environment(EnvType.CLIENT)
    public static class BerserkerOverlayRendering
    {
        public static void register()
        {
            HudRenderCallback.AFTER_OVERLAYS.register(((matrixStack, tickDelta) ->
            {
                if(berserkOverlayTime <= 0)
                    return;

                // Getting the new opacity and decreasing time
                float opacity = berserkOverlay.of(berserkOverlayTime);
                berserkOverlayTime -= tickDelta;

                // Rendering outline with the opacity
                renderBerserkOverlay(Resources.BERSERKER_OUTLINE_TEXTURE, opacity);

                if(berserkOverlayTime <= 0)
                {
                    // Playing a sound when the berserker effect expires
                    PlayerEntity player = MinecraftClient.getInstance().player;
                    Vec3d pos = player.getPos();
                    float pitch = ModUtils.range(player.getRandom(), 0.6F, 0.8F);
                    player.getWorld().playSound(pos.x, pos.y, pos.z, SoundEvents.ENTITY_IRON_GOLEM_DEATH, SoundCategory.NEUTRAL, 0.6F, pitch, false);
                }
            }));
        }

        public static void setBerserkOverlay(int duration)
        {
            berserkOverlay = new ModUtils.Linear(0, 0.1F, duration, 0.7F);
            berserkOverlayTime = duration+10.0F;
        }

        private static void renderBerserkOverlay(Identifier texture, float opacity)
        {
            float scaledHeight = MinecraftClient.getInstance().getWindow().getScaledHeight();
            float scaledWidth = MinecraftClient.getInstance().getWindow().getScaledWidth();

            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionTexProgram);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, opacity);
            RenderSystem.setShaderTexture(0, texture);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
            bufferBuilder.vertex(0.0F, scaledHeight, -90.0F).texture(0.0f, 1.0f);
            bufferBuilder.vertex(scaledWidth, scaledHeight, -90.0F).texture(1.0f, 1.0f);
            bufferBuilder.vertex(scaledWidth, 0.0F, -90.0F).texture(1.0f, 0.0f);
            bufferBuilder.vertex(0.0F, 0.0F, -90.0F).texture(0.0f, 0.0f);
            BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }
}
