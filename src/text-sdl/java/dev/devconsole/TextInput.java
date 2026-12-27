package dev.devconsole;

import net.minecraft.client.Minecraft;

final class TextInput {
	static void start(Object owner) { Minecraft.getInstance().textInputManager().onTextInputFocusChange(owner, true); }
	static void stop(Object owner) { Minecraft.getInstance().textInputManager().onTextInputFocusChange(owner, false); }
}
