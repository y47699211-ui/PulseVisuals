package dev.pulse.visuals.mixin;

import dev.pulse.visuals.module.ModuleManager;
import dev.pulse.visuals.module.impl.visual.NoHurtCam;
import dev.pulse.visuals.module.impl.visual.Zoom;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(method = "getFov(Lnet/minecraft/client/render/Camera;FZ)F", at = @At("RETURN"), cancellable = true)
    private void pulse_modifyFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        Zoom zoom = ModuleManager.INSTANCE.get(Zoom.class);
        if (zoom != null && zoom.isEnabled() && zoom.isZooming()) {
            float originalFov = cir.getReturnValueF();
            cir.setReturnValue(originalFov * zoom.getFovMultiplier());
        }
    }

    @Inject(method = "tiltViewWhenHurt(Lnet/minecraft/client/util/math/MatrixStack;F)V", at = @At("HEAD"), cancellable = true)
    private void pulse_cancelHurtCam(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        NoHurtCam mod = ModuleManager.INSTANCE.get(NoHurtCam.class);
        if (mod != null && mod.isEnabled() && mod.strength.getValue() <= 0.001) {
            ci.cancel();
        }
    }
}
