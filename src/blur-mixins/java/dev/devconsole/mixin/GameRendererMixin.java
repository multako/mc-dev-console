package dev.devconsole.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.devconsole.RegionBlur;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Gives the console its own blur strength, independent of the menu setting. */
@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@ModifyExpressionValue(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/Options;getMenuBackgroundBlurriness()I"))
	private int devconsole$blurStrength(int menuStrength) {
		return RegionBlur.wantsStrength() ? RegionBlur.strength() : menuStrength;
	}
}
