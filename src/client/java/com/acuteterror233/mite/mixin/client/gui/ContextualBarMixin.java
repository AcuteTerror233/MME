package com.acuteterror233.mite.mixin.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Client-side mixin into {@code ContextualBar}: paints the experience-level number red while the
 * player is in debt.
 *
 * <p>{@code ContextualBar.extractExperienceLevel} paints five copies of the number: four one-pixel
 * offset copies as a dark outline and one body. The body color is hardcoded to the experience bar
 * green, so this mixin redirects just that fifth call and swaps the color when the level is
 * negative. Zero and positive levels keep the vanilla color untouched, so the only change is that
 * debt reads red. Nothing about the geometry changes, so the number keeps the vanilla position,
 * centering and outline.</p>
 *
 * <p>An interface mixin cannot declare fields, so the debt color is written at the call site
 * instead of living in a constant.</p>
 */
@Mixin(ContextualBar.class)
public interface ContextualBarMixin {

    /**
     * Replaces the body {@code text} call of {@code extractExperienceLevel}.
     *
     * @param graphics       graphics extractor passed to the text call
     * @param font           font passed to the text call
     * @param text           the formatted level text
     * @param x              x position of the text call
     * @param y              y position of the text call
     * @param color          the vanilla body color (the experience bar green)
     * @param shadow         whether to draw a drop shadow
     * @param targetGraphics the renderer's own graphics extractor
     * @param targetFont     the renderer's own font
     * @param level          the level being rendered
     */
    @Redirect(
            method = "extractExperienceLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V",
                    ordinal = 4
            )
    )
    private static void mme$recolorLevelNumber(GuiGraphicsExtractor graphics, Font font, Component text,
                                               int x, int y, int color, boolean shadow,
                                               GuiGraphicsExtractor targetGraphics, Font targetFont, int level) {
        // 0xFFFF5555 is the debt red; level zero and above keep the vanilla green passed in `color`
        graphics.text(font, text, x, y, level < 0 ? 0xFFFF5555 : color, shadow);
    }
}
