package dev.devconsole.mixin;

import dev.devconsole.Input;
import net.minecraft.client.KeyboardHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KeyboardHandler.class, priority = 1500)
abstract class KeyboardHandlerMixin {
	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void devconsole$key(long window, int key, int scancode, int action, int mods, CallbackInfo ci) {
		if (Input.key(action, key, scancode, mods)) ci.cancel();
	}

	@Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
	private void devconsole$char(long window, int codepoint, int mods, CallbackInfo ci) {
		if (Input.typed(Character.toString(codepoint))) ci.cancel();
	}
}
