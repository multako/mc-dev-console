package dev.devconsole;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;

public final class DevConsole implements ClientModInitializer {
	static KeyMapping toggle;
	static KeyMapping toggleAlt;

	@Override
	public void onInitializeClient() {
		ConsoleConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath("devconsole", "main"));
		// ` and ~ are the same physical key, so one binding covers both.
		toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.devconsole.toggle", Input.TYPE, Input.GRAVE, category));
		toggleAlt = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.devconsole.toggle_alt", Input.TYPE,
				InputConstants.UNKNOWN.getValue(), category));

		// With no screen open, draw as part of the HUD.
		HudRenderCallback.EVENT.register((graphics, delta) -> {
			if (Screens.current() == null) Gfx.draw(graphics);
		});
		// With a screen open, draw on top of it.
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) -> Gfx.draw(graphics));
			Console.INSTANCE.keepTextInput();
		});

		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (!overlay) Console.INSTANCE.log(message.getString());
		});
	}
}
