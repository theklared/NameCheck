package net.mll.namecheck.display;

import net.mll.namecheck.cache.NameHistory;
import net.mll.namecheck.cache.Profile;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FormatContext(@Nullable UUID uuid, @Nullable String name, @Nullable Instant changedAt) {
	public static FormatContext of(Profile p) {
		return new FormatContext(p.uuid(), p.name(), p.changedAt());
	}
	public static FormatContext of(UUID uuid, NameHistory.Entry e) {
		return new FormatContext(uuid, e.name(), e.changedAt());
	}
	public static List<FormatContext> of(NameHistory history) {
		return history.entries().stream()
			.map(e -> of(history.uuid(), e))
			.toList();
	}

}
