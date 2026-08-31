package dev.irisscalefix.mixin.dh;

import com.mojang.blaze3d.pipeline.RenderTarget;
import dev.irisscalefix.FixConfig;
import dev.irisscalefix.IrisScaleFixClient;
import net.irisshaders.iris.compat.dh.DHCompatInternal;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Distant Horizons' own depth texture has the same stale-attachment problem, plus it
 * caches a width/height it never rechecks against the current main render target.
 */
@Mixin(value = DHCompatInternal.class, remap = false)
public abstract class MixinDHCompatInternal {
	@Shadow
	private int storedDepthTex;
	@Unique
	private int irisscalefix$width = -1;
	@Unique
	private int irisscalefix$height = -1;

	@Shadow
	public abstract void createDepthTex(int width, int height);

	@Inject(method = "reconnectDHTextures(I)V", at = @At("HEAD"), remap = false)
	private void irisscalefix$restoreDhDepth(int depthTex, CallbackInfo ci) {
		if (FixConfig.dhReattach()) {
			this.storedDepthTex = -1;
		}
	}

	@Inject(method = "createDepthTex(II)V", at = @At("RETURN"), remap = false)
	private void irisscalefix$recordSize(int width, int height, CallbackInfo ci) {
		this.irisscalefix$width = width;
		this.irisscalefix$height = height;
	}

	@Inject(method = "reconnectDHTextures(I)V", at = @At("HEAD"), remap = false)
	private void irisscalefix$rebuildOnResize(int depthTex, CallbackInfo ci) {
		if (!FixConfig.dhDepthSize()) {
			return;
		}
		RenderTarget mainTarget = Minecraft.getInstance().gameRenderer.mainRenderTarget();
		if (this.irisscalefix$width == mainTarget.width && this.irisscalefix$height == mainTarget.height) {
			return;
		}
		if (this.irisscalefix$width > 0) {
			IrisScaleFixClient.LOG.info("[IrisScaleFix] DH depth texture {}x{} -> {}x{}",
				this.irisscalefix$width, this.irisscalefix$height, mainTarget.width, mainTarget.height);
		}
		this.createDepthTex(mainTarget.width, mainTarget.height);
	}
}
