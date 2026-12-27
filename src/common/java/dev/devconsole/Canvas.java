package dev.devconsole;

/** The few drawing calls the console needs. */
interface Canvas {
	int width();
	int height();
	void fill(int x1, int y1, int x2, int y2, int argb);
	void text(String text, int x, int y, int argb);
	int textWidth(String text);
	String trim(String text, int width);
}
