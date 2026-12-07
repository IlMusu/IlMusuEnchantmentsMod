package com.ilmusu.musuen.enchantments;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.callbacks.HudRenderCallback;
import com.ilmusu.musuen.callbacks.PlayerAttackCallback;
import com.ilmusu.musuen.enchantments.utils.ModEnchantmentHelper;
import com.ilmusu.musuen.networking.messages.BerserkOverlayMessage;
import com.ilmusu.musuen.registries.ModEnchantments;
import com.ilmusu.musuen.utils.ModUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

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
        return ModUtils.getCustomNbt(stack).getCompoundOrEmpty(BERSERK_TAG).getFloatOr(BERSERK_DAMAGE_TAG, 0.0F);
    }

    public static float getDamageForHealthConsumed(float health, float level)
    {
        return health + level*0.2F;
    }

    static
    {
        PlayerAttackCallback.BEFORE_ENCHANTMENT_DAMAGE.register((entity, stack, attacked, hand) ->
        {
            if (!(entity instanceof LivingEntity living) || entity.level().isClientSide())
                return;

            int level = ModEnchantmentHelper.getLevel(ModEnchantments.BERSERKER, stack);
            if(level == 0)
                return;

            CompoundTag nbt = ModUtils.getCustomNbt(stack).getCompoundOrEmpty(BERSERK_TAG);
            long time = nbt.getLongOr(BERSERK_TIME_TAG, 0L);
            long dTime = living.level().getGameTime() - time;
            long maxDTime = (long) (20*(2+level*0.5));

            // The base additional damage is the previous one if not much time has passed
            float additionalDamage = (dTime > 0 && dTime < maxDTime) ? nbt.getFloatOr(BERSERK_DAMAGE_TAG, 0.0F) : 0.0F;
            float maxAdditionalDamage = 5.0F*level;

            // The percentage of health to consume at the current level of the enchantment
            // Not using the min and max levels so that the enchantment is able to scale
            float percentage = new ModUtils.Linear(1, 0.05F, 5, 0.10F).of(level);
            // Getting the amount of actually consumed health and the related damage
            float consumed = _IDemonicEnchantment.consumeHealthValue(living, percentage, false);
            additionalDamage += getDamageForHealthConsumed(consumed, level);
            additionalDamage = Math.min(additionalDamage, maxAdditionalDamage);

            // Sending the message for the overlay
            if(living instanceof Player player)
                new BerserkOverlayMessage((int)maxDTime).sendToClient((ServerPlayer)player);

            // Setting the additional damage before attacking the entity
            nbt.putLong(BERSERK_TIME_TAG, living.level().getGameTime());
            nbt.putFloat(BERSERK_DAMAGE_TAG, additionalDamage);
            ModUtils.updateCustomNbt(stack, custom -> custom.put(BERSERK_TAG, nbt));
        });
    }

    @Environment(EnvType.CLIENT)
    public static class BerserkerOverlayRendering
    {
        public static void register()
        {
            HudRenderCallback.AFTER_OVERLAYS.register(((context, tickDelta) ->
            {
                if(berserkOverlayTime <= 0)
                    return;

                // Getting the new opacity and decreasing time
                float opacity = berserkOverlay.of(berserkOverlayTime);
                berserkOverlayTime -= tickDelta;

                // Rendering outline with the opacity
                renderBerserkOverlay(context, Resources.BERSERKER_OUTLINE_TEXTURE, opacity);

                if(berserkOverlayTime <= 0)
                {
                    // Playing a sound when the berserker effect expires
                    Player player = Minecraft.getInstance().player;
                    Vec3 pos = player.position();
                    float pitch = ModUtils.range(player.getRandom(), 0.6F, 0.8F);
                    player.level().playLocalSound(pos.x, pos.y, pos.z, SoundEvents.IRON_GOLEM_DEATH, SoundSource.NEUTRAL, 0.6F, pitch, false);
                }
            }));
        }

        public static void setBerserkOverlay(int duration)
        {
            berserkOverlay = new ModUtils.Linear(0, 0.1F, duration, 0.7F);
            berserkOverlayTime = duration+10.0F;
        }

        private static void renderBerserkOverlay(GuiGraphicsExtractor context, Identifier texture, float opacity)
        {
            int width = context.guiWidth();
            int height = context.guiHeight();
            context.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0.0F, 0.0F, width, height, width, height, ARGB.white(opacity));
        }
    }
}
