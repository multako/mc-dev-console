package dev.devconsole;

import java.util.ArrayList;
import java.util.List;

/** Commands handled by the console itself and never sent to the server. */
final class ConsoleCommands {
	private static final List<String> ACTIONS = List.of("help", "list", "set", "reload", "reset");

	private ConsoleCommands() { }

	static boolean run(Console console, String line) {
		if (line.equals("clear")) {
			console.clearLog();
			return true;
		}
		if (!line.equals("con") && !line.startsWith("con ")) return false;

		String[] parts = line.split(" ", 4);
		String action = parts.length > 1 ? parts[1] : "help";
		switch (action) {
			case "list" -> ConsoleConfig.describe().forEach(console::log);
			case "set" -> {
				if (parts.length < 4) {
					console.log("Usage: con set <option> <value>");
				} else {
					console.log(ConsoleConfig.set(parts[2], parts[3]));
				}
			}
			case "reload" -> console.log(ConsoleConfig.load());
			case "reset" -> console.log(ConsoleConfig.reset());
			default -> {
				console.log("con list                  show every option");
				console.log("con set <option> <value>  change and save an option");
				console.log("con reload                re-read config/devconsole.json");
				console.log("con reset                 restore the defaults");
				console.log("clear                     empty the output");
				console.log("Tab completes, Up/Down pick or recall, PageUp/PageDown scroll.");
			}
		}
		return true;
	}

	static List<Completions.Entry> complete(String input, int cursor) {
		String typed = input.substring(0, cursor);
		int start = typed.lastIndexOf(' ') + 1;
		String word = typed.substring(start);
		String[] before = typed.substring(0, start).split(" ");

		List<String> options = List.of();
		if (start == 0) options = List.of("con", "clear");
		else if (before.length == 1 && before[0].equals("con")) options = ACTIONS;
		else if (before.length == 2 && before[0].equals("con") && before[1].equals("set")) options = ConsoleConfig.names();

		List<Completions.Entry> found = new ArrayList<>();
		for (String option : options) {
			if (!option.startsWith(word) || option.equals(word)) continue;
			found.add(new Completions.Entry(option, start == 0 ? "(console)" : ConsoleConfig.value(option), start, cursor));
		}
		return found;
	}
}
