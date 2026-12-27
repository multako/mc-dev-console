package dev.devconsole;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

final class Screens {
	static void open(Screen screen) { Minecraft.getInstance().gui.setScreen(screen); }
	static Screen current() { return Minecraft.getInstance().gui.screen(); }
}
