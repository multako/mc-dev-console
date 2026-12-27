package dev.devconsole;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.tree.CommandNode;

/** The same suggestions chat offers, plus the console's own commands. */
final class Completions {
	/** Replace input[start, end) with text. detail is the second column. */
	record Entry(String text, String detail, int start, int end) { }

	private Completions() { }

	static CompletableFuture<List<Entry>> find(String input, int cursor) {
		if (input.isEmpty()) return done(List.of());
		if (input.equals("con") || input.startsWith("con ")) return done(ConsoleCommands.complete(input, cursor));

		List<Entry> own = new ArrayList<>(ConsoleCommands.complete(input, cursor));
		int slash = input.startsWith("/") ? 1 : 0;
		boolean chat = slash == 0 && ConsoleConfig.get().plainTextIsChat;
		if (!Client.connected() || chat || cursor < slash) return done(own);

		try {
			return server(input.substring(slash), cursor - slash, slash).thenApply(found -> {
				List<Entry> all = new ArrayList<>(found);
				all.addAll(own);
				return all;
			});
		} catch (RuntimeException e) {
			return done(own);
		}
	}

	private static CompletableFuture<List<Entry>> server(String command, int cursor, int offset) {
		CommandDispatcher<Object> dispatcher = Commands.dispatcher();
		Object source = Commands.source();

		return Commands.inContext(() -> {
			ParseResults<Object> parsed = dispatcher.parse(command, source);
			Map<CommandNode<Object>, String> usage = dispatcher.getSmartUsage(dispatcher.getRoot(), source);
			return dispatcher.getCompletionSuggestions(parsed, cursor).thenApply(result -> {
				List<Entry> entries = new ArrayList<>();
				for (Suggestion s : result.getList()) {
					String detail = s.getTooltip() == null ? "" : s.getTooltip().getString();
					if (detail.isEmpty() && s.getRange().getStart() == 0) {
						CommandNode<Object> node = dispatcher.getRoot().getChild(s.getText());
						String shape = node == null ? null : usage.get(node);
						if (shape != null) detail = shape.substring(Math.min(shape.length(), s.getText().length())).strip();
					}
					entries.add(new Entry(s.getText(), detail, s.getRange().getStart() + offset, s.getRange().getEnd() + offset));
				}
				return entries;
			});
		});
	}

	private static CompletableFuture<List<Entry>> done(List<Entry> entries) {
		return CompletableFuture.completedFuture(entries);
	}
}
