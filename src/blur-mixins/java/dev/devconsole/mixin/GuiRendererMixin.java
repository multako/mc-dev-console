package dev.devconsole.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.devconsole.RegionBlur;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiRenderer.class)
abstract class GuiRendererMixin {
	@WrapOperation(method = "draw", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/GameRenderer;processBlurEffect()V"))
	private void devconsole$limitBlur(GameRenderer renderer, Operation<Void> original) {
		RegionBlur.around(() -> original.call(renderer));
	}
}
