package net.mll.namecheck.cache;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record NameHistory(UUID uuid, List<Entry> entries) {
	public record Entry(String name, @Nullable Instant changedAt) {}
}
