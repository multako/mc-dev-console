package dev.devconsole.mixin;

import dev.devconsole.Input;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stops clicks and scrolling from reaching the game or menu underneath. */
@Mixin(value = MouseHandler.class, priority = 1500)
abstract class MouseHandlerMixin {
	@Inject(method = {"onButton", "onScroll"}, at = @At("HEAD"), cancellable = true)
	private void devconsole$blockMouse(CallbackInfo ci) {
		if (Input.blocksMouse()) ci.cancel();
	}
}
