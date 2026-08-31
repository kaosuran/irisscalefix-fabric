package dev.irisscalefix.mixin;

import com.mojang.blaze3d.textures.GpuTexture;
import dev.irisscalefix.FixConfig;
import net.irisshaders.iris.gl.texture.DepthBufferFormat;
import net.irisshaders.iris.shaderpack.properties.PackDirectives;
import net.irisshaders.iris.targets.RenderTargets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Iris only re-attaches the world depth texture when {@code cachedDepthBufferVersion}
 * changes, and that counter only reports "this target replaced its buffers" - it can't
 * report "this is a different target now" (e.g. after a window resize swaps Minecraft's
 * main render target for a new one). Force a mismatch when the depth texture reference
 * actually changed so the existing recreate-path runs anyway.
 */
@Mixin(value = RenderTargets.class, remap = false)
public abstract class MixinRenderTargets {
	@Shadow
	private GpuTexture currentDepthTexture;
	@Shadow
	private int cachedDepthBufferVersion;

	@Inject(method = "resizeIfNeeded(ILcom/mojang/blaze3d/textures/GpuTexture;IILnet/irisshaders/iris/gl/texture/DepthBufferFormat;Lnet/irisshaders/iris/shaderpack/properties/PackDirectives;)Z",
			at = @At("HEAD"), remap = false)
	private void irisscalefix$followTheDepthTexture(int newDepthBufferVersion, GpuTexture newDepthTexture, int newWidth, int newHeight,
			DepthBufferFormat newDepthFormat, PackDirectives packDirectives, CallbackInfoReturnable<Boolean> cir) {
		if (FixConfig.depthIdentity() && this.currentDepthTexture != newDepthTexture) {
			this.cachedDepthBufferVersion = ~newDepthBufferVersion;
		}
	}
}
