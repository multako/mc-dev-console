package dev.devconsole.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.devconsole.Input;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Takes keys and typed text before screens, key bindings and movement see them. */
@Mixin(value = KeyboardHandler.class, priority = 1500)
abstract class KeyboardHandlerMixin {
	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void devconsole$key(CallbackInfo ci, @Local(argsOnly = true) int action, @Local(argsOnly = true) KeyEvent event) {
		if (Input.key(action, event)) ci.cancel();
	}

	@Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
	private void devconsole$char(CallbackInfo ci, @Local(argsOnly = true) CharacterEvent event) {
		if (Input.typed(event.codepointAsString())) ci.cancel();
	}
}
