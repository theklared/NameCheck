package net.mll.namecheck.display;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.function.Function;

public class Formatter {
	public static Component render(String template, Function<Character, String> resolver) {
		MutableComponent result = Component.empty();
		StringBuilder builder = new StringBuilder();
		Style style = Style.EMPTY;

		for (int i = 0; i < template.length(); i++) {
			char c = template.charAt(i);
			boolean hasNext = i + 1 < template.length();
			char next = hasNext ? template.charAt(i + 1) : '\0';

			if (c == '&' && hasNext) {
				ChatFormatting format = ChatFormatting.getByCode(next);
				if (format != null) {
					flush(result, builder, style);
					style = applyFormat(style, format);
					i++;
					continue;
				}
			}

			if (c == '%' && hasNext) {
				String value = resolver.apply(next);
				if (value != null) {
					builder.append(value);
					i++;
					continue;
				}
			}

			builder.append(c);
		}

		flush(result, builder, style);
		return result;
	}

	private static void flush(MutableComponent output, StringBuilder builder, Style style) {
		if (builder.isEmpty())
			return;

		output.append(Component.literal(builder.toString()).withStyle(style));
		builder.setLength(0);
	}

	private static Style applyFormat(Style style, ChatFormatting format) {
		if (format == ChatFormatting.RESET) return Style.EMPTY;
		else if (format.isColor()) return Style.EMPTY.withColor(format);
		return style.applyFormat(format);
	}
}
