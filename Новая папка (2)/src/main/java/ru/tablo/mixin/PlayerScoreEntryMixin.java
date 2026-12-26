package ru.tablo.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.world.scores.PlayerScoreEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.tablo.TabloMod;

@Mixin(PlayerScoreEntry.class)
abstract class PlayerScoreEntryMixin {
    // Прячем цифры справа
    @Inject(method = "formatValue", at = @At("HEAD"), cancellable = true)
    private void tablo$numbers(NumberFormat format, CallbackInfoReturnable<MutableComponent> cir) {
        if (TabloMod.rendering && !TabloMod.config.numbers) {
            cir.setReturnValue(Component.empty());
        }
    }
}
