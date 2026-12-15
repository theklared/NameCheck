package net.mll.namecheck.cache;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class NameCache {
	private final Cache<String, Profile> byName = CacheBuilder.newBuilder().maximumSize(2000).expireAfterWrite(2, TimeUnit.HOURS).build();
	private final Cache<UUID, Profile> byUUID = CacheBuilder.newBuilder().maximumSize(2000).expireAfterWrite(2, TimeUnit.HOURS).build();
	private final Cache<UUID, NameHistory> history = CacheBuilder.newBuilder().maximumSize(5000).expireAfterWrite(24, TimeUnit.HOURS).build();
	private final Cache<String, Boolean> missingNames = CacheBuilder.newBuilder().maximumSize(2000).expireAfterWrite(15, TimeUnit.MINUTES).build();
	private final Cache<UUID, Boolean> missingUUIDS = CacheBuilder.newBuilder().maximumSize(2000).expireAfterWrite(15, TimeUnit.MINUTES).build();

	private static String key(String name) {
		return name.toLowerCase(Locale.ROOT);
	}

	public @Nullable Profile fetchByName(String name) {
		return byName.getIfPresent(key(name));
	}
	public @Nullable Profile fetchByUUID(UUID uuid) {
		return byUUID.getIfPresent(uuid);
	}
	public @Nullable NameHistory fetchHistory(UUID uuid) {
		return history.getIfPresent(uuid);
	}

	public boolean isMissing(String name) {
		return missingNames.getIfPresent(key(name)) != null;
	}
	public boolean isMissing(UUID uuid) {
		return missingUUIDS.getIfPresent(uuid) != null;
	}

	public void putProfile(Profile p) {
		byName.put(key(p.name()), p);
		byUUID.put(p.uuid(), p);
		missingNames.invalidate(key(p.name()));
		missingUUIDS.invalidate(p.uuid());
	}

	public void putHistory(NameHistory h) {
		history.put(h.uuid(), h);

		// The current name would have changed_at set to null
		// so we might as well populate the profile caches too
		h.entries().stream()
			.max(Comparator.comparing(NameHistory.Entry::changedAt, Comparator.nullsLast(Comparator.naturalOrder())))
			.ifPresent(e -> putProfile(new Profile(h.uuid(), e.name(), e.changedAt())));
	}

	public void putMissing(String name) { missingNames.put(key(name), true); }
	public void putMissing(UUID uuid) { missingUUIDS.put(uuid, true); }
}
