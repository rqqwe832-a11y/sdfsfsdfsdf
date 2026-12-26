package ru.tablo.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import ru.tablo.TabloMod;

@Mixin(GuiGraphicsExtractor.class)
abstract class GuiGraphicsExtractorMixin {
    // Меняем прозрачность прямоугольников фона, но только у табло
    @ModifyVariable(method = "fill(IIIII)V", at = @At("HEAD"), argsOnly = true, ordinal = 4)
    private int tablo$background(int color) {
        if (!TabloMod.rendering) return color;
        int alpha = (color >>> 24) * TabloMod.config.background / 100;
        return (alpha << 24) | (color & 0x00FFFFFF);
    }
}
