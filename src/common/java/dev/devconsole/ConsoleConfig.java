package dev.devconsole;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

/** Stored in config/devconsole.json. Every public field is an option. */
public final class ConsoleConfig {
	public String prefix = "{version}: Minecraft>";
	public String prefixColor = "#FFFF55";
	public String textColor = "#FFFFFF";
	public String detailColor = "#D0D0C0";
	public String backgroundColor = "#4A4A3A";
	public String suggestionColor = "#6B6B5A";
	public String selectedColor = "#FFFF55";
	public String borderColor = "#A0A080";
	public double backgroundOpacity = 0.85;
	public double borderOpacity = 1.0;
	public double borderWidth = 1.0;
	public boolean blur = false;
	public int blurStrength = 8;
	public boolean showOutput = true;
	public int outputLines = 8;
	public int suggestionLines = 12;
	public boolean plainTextIsChat = false;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Pattern COLOR = Pattern.compile("#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})");
	private static ConsoleConfig current = new ConsoleConfig();

	static ConsoleConfig get() { return current; }

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("devconsole.json");
	}

	static String load() {
		try {
			if (!Files.exists(path())) return save("Created " + path());
			ConsoleConfig read = GSON.fromJson(Files.readString(path()), ConsoleConfig.class);
			current = read == null ? new ConsoleConfig() : read.repaired();
			return "Config loaded.";
		} catch (IOException | JsonParseException e) {
			// Keep the player's file as it is so a typo can be fixed.
			return "Could not read devconsole.json: " + e.getMessage();
		}
	}

	static String reset() {
		current = new ConsoleConfig();
		return save("Defaults restored.");
	}

	private static String save(String success) {
		try {
			Files.createDirectories(path().getParent());
			Files.writeString(path(), GSON.toJson(current));
			return success;
		} catch (IOException e) {
			return "Could not save devconsole.json: " + e.getMessage();
		}
	}

	static boolean isToggle(String name) {
		return value(name).equals("true") || value(name).equals("false");
	}

	static List<String> names() {
		List<String> names = new ArrayList<>();
		for (Field field : ConsoleConfig.class.getFields()) {
			if (!Modifier.isStatic(field.getModifiers())) names.add(field.getName());
		}
		return names;
	}

	static String value(String name) {
		if (!names().contains(name)) return "";
		try {
			return String.valueOf(ConsoleConfig.class.getField(name).get(current));
		} catch (ReflectiveOperationException e) {
			return "";
		}
	}

	static List<String> describe() {
		return names().stream().map(name -> name + " = " + value(name)).toList();
	}

	static String set(String name, String value) {
		if (!names().contains(name)) return "Unknown option: " + name;
		try {
			Field field = ConsoleConfig.class.getField(name);
			Class<?> type = field.getType();
			if (type == String.class) {
				if (name.endsWith("Color") && !COLOR.matcher(value).matches()) return "Use #RRGGBB or #AARRGGBB.";
				field.set(current, value);
			} else if (type == boolean.class) {
				if (!value.equals("true") && !value.equals("false")) return "Use true or false.";
				field.setBoolean(current, value.equals("true"));
			} else if (type == int.class) {
				field.setInt(current, Integer.parseInt(value));
			} else {
				field.setDouble(current, Double.parseDouble(value));
			}
			current.repaired();
			if (name.equals("blur") && current.blur && !Features.BLUR) return save("blur saved, but this Minecraft version's build cannot blur.");
			return save(name + " = " + value(name));
		} catch (NumberFormatException e) {
			return "Not a number: " + value;
		} catch (ReflectiveOperationException e) {
			return "Could not set " + name;
		}
	}

	/** Clamps hand-edited values to something drawable. */
	private ConsoleConfig repaired() {
		if (prefix == null) prefix = "";
		backgroundOpacity = clamp(backgroundOpacity);
		borderOpacity = clamp(borderOpacity);
		borderWidth = Double.isFinite(borderWidth) ? Math.clamp(borderWidth, 0.0, 8.0) : 1.0;
		blurStrength = Math.clamp(blurStrength, 1, 20);
		outputLines = Math.clamp(outputLines, 1, 40);
		suggestionLines = Math.clamp(suggestionLines, 1, 40);
		return this;
	}

	private static double clamp(double v) {
		return Double.isFinite(v) ? Math.clamp(v, 0.0, 1.0) : 1.0;
	}

	/** Parses a colour to ARGB, then applies an extra opacity multiplier. */
	static int argb(String color, double opacity) {
		int argb = 0xFFFFFFFF;
		if (color != null && COLOR.matcher(color).matches()) {
			long parsed = Long.parseLong(color.substring(1), 16);
			argb = color.length() == 7 ? (int) (parsed | 0xFF000000L) : (int) parsed;
		}
		int alpha = (int) Math.round((argb >>> 24) * opacity);
		return (alpha << 24) | (argb & 0xFFFFFF);
	}
}
