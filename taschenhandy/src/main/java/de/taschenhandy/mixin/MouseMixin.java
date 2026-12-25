package de.taschenhandy.mixin;

import de.taschenhandy.Handy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void taschenhandy$scroll(long window, double x, double y, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (Handy.held && mc.screen == null && mc.player != null && y != 0) {
            Handy.scroll(y > 0 ? -1 : 1);
            ci.cancel();
        }
    }
}
