package dev.nova.client.mixin;

import dev.nova.client.NovaClient;
import dev.nova.client.module.utility.ZoomModule;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void nova$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        ZoomModule z = NovaClient.modules().get(ZoomModule.class);
        if (z != null && z.isActive()) cir.setReturnValue(cir.getReturnValueD() / z.divisor());
    }
}
