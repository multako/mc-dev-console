package dev.devconsole;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

final class Screens {
	static Screen current() { return Minecraft.getInstance().gui.screen(); }
}
