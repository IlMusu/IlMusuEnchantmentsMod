package com.ilmusu.musuen.mixins.mixin;

import com.ilmusu.musuen.Resources;
import com.ilmusu.musuen.mixins.interfaces._IDemonicEnchantmentScreenHandler;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public abstract class DemonicEnchantingTableRenderingMixin
{
    @Mixin(EnchantmentScreen.class)
    public abstract static class HeartRequirementsRendering
    {
        // Int ordinals include the mouseX and mouseY parameters: the slot index is 5 and the text width is 9
        @ModifyVariable(method = "extractBackground", ordinal = 9, at = @At(value = "STORE"))
        private int modifyHieroglyphLength(int size, @Local(ordinal = 5) int slot)
        {
            // Writing less letters for making space for the hearth cost
            if(!this.isDemonicEnchantment(slot))
                return size;
            return size-20;
        }

        @ModifyArg(method = "extractBackground", index = 2, at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithWordWrap(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/FormattedText;IIIIZ)I"
        ))
        private int modifyHieroglyphPosition(int x, @Local(ordinal = 5) int slot)
        {
            // Moving the letters for making space for the hearth cost
            if(!this.isDemonicEnchantment(slot))
                return x;
            return x+22;
        }

        @Inject(method = "extractBackground", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
                ordinal = 2,
                shift = At.Shift.AFTER
        ))
        private void addUnsaturatedHealthRequirementRendering(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta,
                                                              CallbackInfo ci, @Local(ordinal = 5) int slot)
        {
            if(!this.isDemonicEnchantment(slot))
                return;
            drawHeartRequirement(context, slot, false);
        }

        @Inject(method = "extractBackground", at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
                ordinal = 5,
                shift = At.Shift.AFTER
        ))
        private void addSaturatedHealthRequirementRendering(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta,
                                                            CallbackInfo ci, @Local(ordinal = 5) int slot)
        {
            if(!this.isDemonicEnchantment(slot))
                return;
            drawHeartRequirement(context, slot, true);
        }

        @Unique
        private void drawHeartRequirement(GuiGraphicsExtractor context, int slot, boolean saturated)
        {
            EnchantmentScreen self = (EnchantmentScreen)(Object)this;
            int centerWidth = (self.width - 176) / 2;
            int centerHeight = (self.height - 166) / 2;
            int offset = saturated ? 223 : 239;

            context.blit(RenderPipelines.GUI_TEXTURED, Resources.DEMONIC_ENCHANTING_TABLE_TEXTURE,
                centerWidth+75, centerHeight+15 + 19*slot, 48+24*slot, offset, 24, 16, 256, 256);
        }

        @Unique
        private boolean isDemonicEnchantment(int slot)
        {
            return ((_IDemonicEnchantmentScreenHandler)((EnchantmentScreen)(Object)this).getMenu()).hasDemonicEnchantment(slot);
        }
    }
}
