package dev.devconsole;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.sdl.SDLKeycode;
import org.lwjgl.sdl.SDLScancode;

/** Translates this version's keyboard input for the console. */
public final class Input {
	static final InputConstants.Type TYPE = InputConstants.Type.KEYBOARD;
	static final int GRAVE = SDLScancode.SDL_SCANCODE_GRAVE;

	public static boolean key(int action, KeyEvent event) {
		int code = event.key();
		int mods = event.modifiers();
		boolean toggle = bound(DevConsole.toggle, event) || bound(DevConsole.toggleAlt, event);
		return Console.INSTANCE.onKey(action == InputConstants.RELEASE, action == InputConstants.PRESS, key(code),
				(mods & SDLKeycode.SDL_KMOD_SHIFT) != 0, (mods & (SDLKeycode.SDL_KMOD_CTRL | SDLKeycode.SDL_KMOD_GUI)) != 0, toggle);
	}

	private static boolean bound(KeyMapping mapping, KeyEvent event) {
		return mapping != null && !mapping.isUnbound() && mapping.matches(event);
	}

	public static boolean typed(String text) { return Console.INSTANCE.onChar(text); }

	public static boolean blocksMouse() { return Console.INSTANCE.isOpen(); }

	static Console.Key key(int code) {
		return switch (code) {
			case SDLScancode.SDL_SCANCODE_GRAVE -> Console.Key.GRAVE;
			case SDLScancode.SDL_SCANCODE_ESCAPE -> Console.Key.ESCAPE;
			case SDLScancode.SDL_SCANCODE_TAB -> Console.Key.TAB;
			case SDLScancode.SDL_SCANCODE_UP -> Console.Key.UP;
			case SDLScancode.SDL_SCANCODE_DOWN -> Console.Key.DOWN;
			case SDLScancode.SDL_SCANCODE_LEFT -> Console.Key.LEFT;
			case SDLScancode.SDL_SCANCODE_RIGHT -> Console.Key.RIGHT;
			case SDLScancode.SDL_SCANCODE_HOME -> Console.Key.HOME;
			case SDLScancode.SDL_SCANCODE_END -> Console.Key.END;
			case SDLScancode.SDL_SCANCODE_BACKSPACE -> Console.Key.BACKSPACE;
			case SDLScancode.SDL_SCANCODE_DELETE -> Console.Key.DELETE;
			case SDLScancode.SDL_SCANCODE_V -> Console.Key.V;
			case SDLScancode.SDL_SCANCODE_C -> Console.Key.C;
			case SDLScancode.SDL_SCANCODE_PAGEUP -> Console.Key.PAGEUP;
			case SDLScancode.SDL_SCANCODE_PAGEDOWN -> Console.Key.PAGEDOWN;
			case SDLScancode.SDL_SCANCODE_RETURN, SDLScancode.SDL_SCANCODE_KP_ENTER -> Console.Key.ENTER;
			default -> Console.Key.OTHER;
		};
	}
}
