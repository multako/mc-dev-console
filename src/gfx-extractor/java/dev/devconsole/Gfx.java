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
		boolean owned = false;
		if (ConsoleConfig.get().blur) {
			try {
				g.blurBeforeThisStratum();
				owned = true;
			} catch (IllegalStateException alreadyBlurred) {
				// One blur per frame, and the menu underneath has used it.
			}
		}
		RegionBlur.begin(owned);
		ConsoleRenderer.draw(new Gfx(g));
	}

	public int width() { return g.guiWidth(); }
	public int height() { return g.guiHeight(); }
	public void fill(int x1, int y1, int x2, int y2, int argb) { g.fill(x1, y1, x2, y2, argb); }
	public void border(int x, int y, int w, int h, double width, int argb) {
		// Draw in screen pixels so that widths such as 0.5 stay sharp at any GUI scale.
		double scale = Minecraft.getInstance().getWindow().getGuiScale();
		float f = (float) (1.0 / scale);
		int t = Math.max(1, (int) Math.round(width * scale));
		int left = (int) Math.round(x * scale);
		int top = (int) Math.round(y * scale);
		int right = (int) Math.round((x + w) * scale);
		int bottom = (int) Math.round((y + h) * scale);
		g.pose().pushMatrix();
		g.pose().scale(f, f);
		g.fill(left, top, right, top + t, argb);
		g.fill(left, bottom - t, right, bottom, argb);
		g.fill(left, top + t, left + t, bottom - t, argb);
		g.fill(right - t, top + t, right, bottom - t, argb);
		g.pose().popMatrix();
	}
	public void backdrop(int x, int y, int w, int h) {
		double scale = Minecraft.getInstance().getWindow().getGuiScale();
		RegionBlur.add((int) Math.round(x * scale), (int) Math.round(y * scale),
				(int) Math.round((x + w) * scale), (int) Math.round((y + h) * scale));
	}
	public void text(String text, int x, int y, int argb) { g.text(font, text, x, y, argb); }
	public int textWidth(String text) { return font.width(text); }
	public String trim(String text, int width) { return font.plainSubstrByWidth(text, width); }
}
