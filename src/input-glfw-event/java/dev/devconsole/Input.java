package dev.devconsole;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

/** Translates this version's keyboard input for the console. */
public final class Input {
	static final InputConstants.Type TYPE = InputConstants.Type.KEYSYM;
	static final int GRAVE = GLFW.GLFW_KEY_GRAVE_ACCENT;

	public static boolean key(int action, KeyEvent event) {
		int code = event.key();
		int mods = event.modifiers();
		boolean toggle = bound(DevConsole.toggle, event) || bound(DevConsole.toggleAlt, event);
		return Console.INSTANCE.onKey(action == InputConstants.RELEASE, action == InputConstants.PRESS, key(code),
				(mods & GLFW.GLFW_MOD_SHIFT) != 0, (mods & (GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SUPER)) != 0, toggle);
	}

	private static boolean bound(KeyMapping mapping, KeyEvent event) {
		return mapping != null && !mapping.isUnbound() && mapping.matches(event);
	}

	public static boolean typed(String text) { return Console.INSTANCE.onChar(text); }

	public static boolean blocksMouse() { return Console.INSTANCE.isOpen(); }

	static Console.Key key(int code) {
		return switch (code) {
			case GLFW.GLFW_KEY_GRAVE_ACCENT -> Console.Key.GRAVE;
			case GLFW.GLFW_KEY_ESCAPE -> Console.Key.ESCAPE;
			case GLFW.GLFW_KEY_TAB -> Console.Key.TAB;
			case GLFW.GLFW_KEY_UP -> Console.Key.UP;
			case GLFW.GLFW_KEY_DOWN -> Console.Key.DOWN;
			case GLFW.GLFW_KEY_LEFT -> Console.Key.LEFT;
			case GLFW.GLFW_KEY_RIGHT -> Console.Key.RIGHT;
			case GLFW.GLFW_KEY_HOME -> Console.Key.HOME;
			case GLFW.GLFW_KEY_END -> Console.Key.END;
			case GLFW.GLFW_KEY_BACKSPACE -> Console.Key.BACKSPACE;
			case GLFW.GLFW_KEY_DELETE -> Console.Key.DELETE;
			case GLFW.GLFW_KEY_V -> Console.Key.V;
			case GLFW.GLFW_KEY_C -> Console.Key.C;
			case GLFW.GLFW_KEY_PAGE_UP -> Console.Key.PAGEUP;
			case GLFW.GLFW_KEY_PAGE_DOWN -> Console.Key.PAGEDOWN;
			case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> Console.Key.ENTER;
			default -> Console.Key.OTHER;
		};
	}
}
