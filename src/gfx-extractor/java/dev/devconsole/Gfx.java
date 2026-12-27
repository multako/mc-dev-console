package dev.devconsole;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

final class Gfx implements Canvas {
	private final GuiGraphicsExtractor g;
	private final Font font = Minecraft.getInstance().font;

	private Gfx(GuiGraphicsExtractor g) { this.g = g; }

	static void draw(GuiGraphicsExtractor g) {
		if (!Console.INSTANCE.isOpen()) return;
		g.nextStratum();
		if (ConsoleConfig.get().blur) {
			try {
				g.blurBeforeThisStratum();
			} catch (IllegalStateException alreadyBlurred) {
				// One blur per frame, and the menu underneath has used it.
			}
		}
		ConsoleRenderer.draw(new Gfx(g));
	}

	public int width() { return g.guiWidth(); }
	public int height() { return g.guiHeight(); }
	public void fill(int x1, int y1, int x2, int y2, int argb) { g.fill(x1, y1, x2, y2, argb); }
	public void text(String text, int x, int y, int argb) { g.text(font, text, x, y, argb); }
	public int textWidth(String text) { return font.width(text); }
	public String trim(String text, int width) { return font.plainSubstrByWidth(text, width); }
}
