package net.mll.namecheck.display;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

public class Resolvers {
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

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
