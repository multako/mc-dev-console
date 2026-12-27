package dev.devconsole;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

/** Calls into Minecraft that have the same names in every supported version. */
final class Client {
	private Client() { }

	static boolean connected() { return Minecraft.getInstance().getConnection() != null; }
	static void command(String command) { Minecraft.getInstance().getConnection().sendCommand(command); }
	static void chat(String message) { Minecraft.getInstance().getConnection().sendChat(message); }
	static String playerName() { return Minecraft.getInstance().getUser().getName(); }
	static void execute(Runnable task) { Minecraft.getInstance().execute(task); }
	static String clipboard() { return Minecraft.getInstance().keyboardHandler.getClipboard(); }
	static void copy(String text) { Minecraft.getInstance().keyboardHandler.setClipboard(text); }

	static boolean isRebindingKey() {
		return Screens.current() instanceof KeyBindsScreen controls && controls.selectedKey != null;
	}

	static boolean isTypingInScreen() {
		Screen screen = Screens.current();
		if (screen == null) return false;
		Object focused = screen.getFocused();
		return focused instanceof EditBox || focused instanceof MultiLineEditBox || screen instanceof AbstractSignEditScreen;
	}

	static void takeInput() {
		KeyMapping.releaseAll();
		if (Screens.current() == null) Minecraft.getInstance().mouseHandler.releaseMouse();
	}

	static void returnInput(Object console) {
		TextInput.stop(console);
		Screen screen = Screens.current();
		if (screen == null) {
			Minecraft.getInstance().mouseHandler.grabMouse();
		} else if (screen.getFocused() instanceof EditBox box) {
			TextInput.start(box);
		}
	}
}
