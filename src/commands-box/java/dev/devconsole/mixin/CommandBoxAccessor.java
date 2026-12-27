package dev.devconsole.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBox;
import net.minecraft.commands.ParseContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Read-only access to the command tree that chat uses for suggestions. */
@Mixin(CommandBox.class)
public interface CommandBoxAccessor {
	@Accessor("dispatcher")
	CommandDispatcher<?> devconsole$dispatcher();

	@Invoker("runWithParseContext")
	static <T> T devconsole$runWithParseContext(ScopedValue.CallableOp<T, RuntimeException> action, ParseContext context) {
		throw new AssertionError("mixin");
	}
}
