package dev.irisscalefix.mixin;

import com.mojang.blaze3d.textures.GpuTexture;
import dev.irisscalefix.FixConfig;
import net.irisshaders.iris.gl.IrisRenderSystem;
import net.irisshaders.iris.gl.framebuffer.GlFramebuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Detach the old depth texture before attaching the new one. Some GL drivers reuse a
 * freed texture's numeric id for the next allocation; re-attaching under a recycled id
 * without detaching first can leave the driver's framebuffer-completeness cache stale,
 * which is what produces the streaky garbage seen right after a resize.
 */
@Mixin(value = GlFramebuffer.class, remap = false)
public abstract class MixinGlFramebuffer {
	@Shadow
	public abstract int getId();

	@Inject(method = "addDepthAttachment(Lcom/mojang/blaze3d/textures/GpuTexture;)V", at = @At("HEAD"), remap = false)
	private void irisscalefix$dropTheOldAttachment(GpuTexture texture, CallbackInfo ci) {
		if (!FixConfig.clearOldAttachment()) {
			return;
		}
		IrisRenderSystem.framebufferTexture2D(this.getId(), 36160, 36096, 3553, 0, 0);
	}
}
