package net.mll.namecheck.cache;

import net.minecraft.network.chat.Component;
import net.mll.namecheck.display.DisplayMethod;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import static net.mll.namecheck.NameCheck.LOGGER;

// remi you are a fucking psychopath wtf is this
// - klare

public final class CachedLookup<K, V> {
	private final String label;
	private final Predicate<K> isMissing;
	private final Function<K, V> get;
	private final Function<K, CompletableFuture<V>> fetch;
	private final Consumer<K> putMissing;
	private final BiConsumer<K, V> putValue;

	public CachedLookup(
		String label,
		Predicate<K> isMissing,
		Function<K, V> get,
		Function<K, CompletableFuture<V>> fetch,
		Consumer<K> putMissing,
		BiConsumer<K, V> putValue)
	{
		this.label = label;
		this.isMissing = isMissing;
		this.get = get;
		this.fetch = fetch;
		this.putMissing = putMissing;
		this.putValue = putValue;
	}

	public CompletableFuture<V> get(K key) {
		if (isMissing.test(key))
			return CompletableFuture.completedFuture(null);

		V hit = get.apply(key);
		if (hit != null)
			return CompletableFuture.completedFuture(hit);

		return fetch.apply(key).thenApply(value -> {
			if (value == null) putMissing.accept(key);
			else putValue.accept(key, value);
			return value;
		}).exceptionally(t -> {
			LOGGER.warn("Lookup by {} failed for '{}'", label, key, t);
			DisplayMethod.displayOutput(Component.literal(String.format("Error while fetching %s for '%s'", label, key)));
			return null;
		});
	}
}
