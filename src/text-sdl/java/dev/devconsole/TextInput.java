package dev.devconsole;

import net.minecraft.client.Minecraft;

final class TextInput {
	static void start(Object owner) { Minecraft.getInstance().onTextInputFocusChange(owner, true); }
	static void stop(Object owner) { Minecraft.getInstance().onTextInputFocusChange(owner, false); }
}
