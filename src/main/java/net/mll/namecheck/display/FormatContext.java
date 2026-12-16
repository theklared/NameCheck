package net.mll.namecheck.display;

import net.mll.namecheck.cache.NameHistory;
import net.mll.namecheck.cache.Profile;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FormatContext(@Nullable UUID uuid, @Nullable String name, @Nullable Instant changedAt, LookupType type) {
	public static FormatContext of(Profile p, LookupType type) {
		return new FormatContext(p.uuid(), p.name(), p.changedAt(), type);
	}
	public static FormatContext of(UUID uuid, NameHistory.Entry e) {
		return new FormatContext(uuid, e.name(), e.changedAt(), LookupType.HISTORY);
	}
	public static List<FormatContext> of(NameHistory history) {
		return history.entries().stream()
			.map(e -> of(history.uuid(), e))
			.toList();
	}

	public String output() {
		return switch (type) {
			case UUID -> uuid != null ? uuid.toString() : "";
			case NAME, HISTORY -> name != null ? name : "";
		};
	}
}
