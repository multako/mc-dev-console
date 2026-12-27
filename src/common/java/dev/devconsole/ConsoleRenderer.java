package dev.devconsole;

import java.util.List;

import net.fabricmc.loader.api.FabricLoader;

/** Draws the input bar with the suggestion list, or recent output, below it. */
final class ConsoleRenderer {
	private static final int MARGIN = 4;
	private static final int PAD = 4;
	private static final int ROW = 10;

	private ConsoleRenderer() { }

	static void draw(Canvas g) {
		Console console = Console.INSTANCE;
		ConsoleConfig c = ConsoleConfig.get();

		int left = MARGIN;
		int width = g.width() - MARGIN * 2;
		int barHeight = ROW + PAD * 2;
		box(g, c, left, MARGIN, width, barHeight, c.backgroundColor);

		String version = FabricLoader.getInstance().getModContainer("minecraft")
				.map(mod -> mod.getMetadata().getVersion().getFriendlyString()).orElse("?");
		String prefix = c.prefix.replace("{version}", version).replace("{player}", Client.playerName());
		prefix = g.trim(prefix, width / 2);
		int textY = MARGIN + PAD + 1;
		g.text(prefix, left + PAD, textY, ConsoleConfig.argb(c.prefixColor, 1.0));

		int inputX = left + PAD + g.textWidth(prefix) + 6;
		int room = left + width - PAD - inputX - 6;
		String input = console.input();
		int from = 0;
		// Scroll a long line so that the cursor stays visible.
		while (from < console.cursor() && g.textWidth(input.substring(from, console.cursor())) > room) from++;
		g.text(g.trim(input.substring(from), room), inputX, textY, ConsoleConfig.argb(c.textColor, 1.0));
		if (System.currentTimeMillis() / 500 % 2 == 0) {
			int x = inputX + g.textWidth(input.substring(from, console.cursor()));
			g.fill(x, textY - 1, x + 1, textY + 9, ConsoleConfig.argb(c.textColor, 1.0));
		}

		int y = MARGIN + barHeight + 2;
		int panelX = Math.min(inputX - PAD, g.width() / 3);
		int panelWidth = left + width - panelX;
		int fit = Math.max(1, (g.height() - y - PAD * 2 - MARGIN) / ROW);

		if (!console.suggestions().isEmpty()) {
			suggestions(g, c, console, panelX, y, panelWidth, Math.min(fit, c.suggestionLines));
		} else if (c.showOutput && !console.output().isEmpty()) {
			output(g, c, console, left, y, width, Math.min(fit, c.outputLines));
		}
	}

	private static void suggestions(Canvas g, ConsoleConfig c, Console console, int x, int y, int width, int max) {
		List<Completions.Entry> all = console.suggestions();
		int rows = Math.min(all.size(), max);
		int first = Math.clamp(console.selected() - rows + 1, 0, all.size() - rows);
		box(g, c, x, y, width, rows * ROW + PAD * 2, c.suggestionColor);

		int column = 0;
		for (int i = first; i < first + rows; i++) column = Math.max(column, g.textWidth(all.get(i).text()));
		column = Math.min(column + 16, width / 2);

		for (int i = 0; i < rows; i++) {
			Completions.Entry entry = all.get(first + i);
			int rowY = y + PAD + i * ROW + 1;
			boolean chosen = first + i == console.selected();
			g.text(g.trim(entry.text(), column - 4), x + PAD, rowY,
					ConsoleConfig.argb(chosen ? c.selectedColor : c.textColor, 1.0));
			g.text(g.trim(entry.detail(), width - column - PAD * 2), x + PAD + column, rowY,
					ConsoleConfig.argb(c.detailColor, 1.0));
		}
	}

	private static void output(Canvas g, ConsoleConfig c, Console console, int x, int y, int width, int max) {
		List<String> all = console.output();
		int end = Math.max(1, all.size() - console.logScroll());
		int start = Math.max(0, end - max);
		box(g, c, x, y, width, (end - start) * ROW + PAD * 2, c.backgroundColor);
		for (int i = start; i < end; i++) {
			g.text(g.trim(all.get(i), width - PAD * 2), x + PAD, y + PAD + (i - start) * ROW + 1,
					ConsoleConfig.argb(c.textColor, 1.0));
		}
	}

	private static void box(Canvas g, ConsoleConfig c, int x, int y, int w, int h, String color) {
		g.fill(x, y, x + w, y + h, ConsoleConfig.argb(color, c.backgroundOpacity));
		int b = c.borderWidth;
		if (b == 0) return;
		int border = ConsoleConfig.argb(c.borderColor, c.borderOpacity);
		g.fill(x, y, x + w, y + b, border);
		g.fill(x, y + h - b, x + w, y + h, border);
		g.fill(x, y + b, x + b, y + h - b, border);
		g.fill(x + w - b, y + b, x + w, y + h - b, border);
	}
}
