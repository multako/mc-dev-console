package dev.devconsole;

/** The few drawing calls the console needs. */
interface Canvas {
	int width();
	int height();
	void fill(int x1, int y1, int x2, int y2, int argb);
	/** A frame inside the rectangle. width may be fractional, down to one screen pixel. */
	void border(int x, int y, int w, int h, double width, int argb);
	/** Marks an area that should be blurred behind the console. */
	void backdrop(int x, int y, int w, int h);
	void text(String text, int x, int y, int argb);
	int textWidth(String text);
	String trim(String text, int width);
}
