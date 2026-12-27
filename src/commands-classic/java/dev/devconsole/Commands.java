package dev.devconsole;

import java.util.function.Supplier;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.client.Minecraft;

/** The command tree chat uses for suggestions. */
final class Commands {
	@SuppressWarnings("unchecked")
	static CommandDispatcher<Object> dispatcher() {
		return (CommandDispatcher<Object>) (Object) Minecraft.getInstance().getConnection().getCommands();
	}

	static Object source() { return Minecraft.getInstance().getConnection().getSuggestionsProvider(); }

	static <T> T inContext(Supplier<T> action) { return action.get(); }
}
