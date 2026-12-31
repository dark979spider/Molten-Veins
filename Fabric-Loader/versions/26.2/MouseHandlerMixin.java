package com.moltenveins.mixin.client;

import com.moltenveins.MoltenVeinsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

    @Unique
    private static double moltenveins$scrollAccum;

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void moltenveins$onScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (!MoltenVeinsClient.isScrollCycleActive()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.screen() != null) {
            return;
        }
        if (yOffset != 0) {
            if (Math.signum(yOffset) != Math.signum(moltenveins$scrollAccum)) {
                moltenveins$scrollAccum = 0;
            }
            moltenveins$scrollAccum += yOffset;
            int steps = (int) moltenveins$scrollAccum;
            if (steps != 0) {
                moltenveins$scrollAccum -= steps;
                MoltenVeinsClient.cycleMode(steps > 0 ? 1 : -1);
            }
            ci.cancel();
        }
    }
}
