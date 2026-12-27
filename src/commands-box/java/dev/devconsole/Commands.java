package dev.devconsole;

import java.util.function.Supplier;

import com.mojang.brigadier.CommandDispatcher;
import dev.devconsole.mixin.CommandBoxAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.ParseContext;

/** The command tree chat uses for suggestions. */
final class Commands {
	@SuppressWarnings("unchecked")
	static CommandDispatcher<Object> dispatcher() {
		Object box = Minecraft.getInstance().getConnection().commandSuggestions();
		return (CommandDispatcher<Object>) ((CommandBoxAccessor) box).devconsole$dispatcher();
	}

	static Object source() { return Minecraft.getInstance().getConnection().getSuggestionsProvider(); }

	static <T> T inContext(Supplier<T> action) {
		return CommandBoxAccessor.devconsole$runWithParseContext(action::get, (ParseContext) source());
	}
}
