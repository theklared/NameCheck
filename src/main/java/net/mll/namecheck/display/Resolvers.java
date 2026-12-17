package net.mll.namecheck.display;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

import static net.mll.namecheck.NameCheck.CONFIG;
import static net.mll.namecheck.NameCheck.LOGGER;

public class Resolvers {
	private static final String DEFAULT_FORMAT = "yyyy-MM-dd HH:mm";
	private static volatile DateTimeFormatter TIME = tryBuildTimeFormatter(CONFIG.outputConfigs.timeFormat());

	public static void updateTimeFormat(String format) {
		TIME = tryBuildTimeFormatter(format);
	}

	private static DateTimeFormatter tryBuildTimeFormatter(String format) {
		try {
			return DateTimeFormatter.ofPattern(format).withZone(ZoneId.systemDefault());
		} catch (IllegalArgumentException e) {
			LOGGER.error("Failed to parse time format of '{}': {}", format, e.getMessage());
			return DateTimeFormatter.ofPattern(DEFAULT_FORMAT).withZone(ZoneId.systemDefault());
		}
	}

	public static Function<Character, String> header(FormatContext ctx) {
		return key -> switch (key) {
			case 'o' -> ctx.output();
			case 'u' -> String.valueOf(ctx.uuid());
			case 'n' -> ctx.name();
			default -> null;
		};
	}

	public static Function<Character, String> entry(FormatContext ctx) {
		return key -> switch (key) {
			case 'o' -> ctx.output();
			case 'u' -> String.valueOf(ctx.uuid());
			case 'n' -> ctx.name();
			case 't' -> ctx.changedAt() != null ? TIME.format(ctx.changedAt()) : null;
			default -> null;
		};
	}
}
