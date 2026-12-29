package dev.devconsole.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.devconsole.RegionBlur;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Gives the console its own blur strength while it is open, independent of the menu setting. */
@Mixin(Options.class)
abstract class OptionsMixin {
	@ModifyReturnValue(method = "getMenuBackgroundBlurriness", at = @At("RETURN"))
	private int devconsole$blurStrength(int menuStrength) {
		return RegionBlur.wantsStrength() ? RegionBlur.strength() : menuStrength;
	}
}
