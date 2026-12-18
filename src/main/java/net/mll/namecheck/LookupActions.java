package net.mll.namecheck;

import net.minecraft.network.chat.Component;
import net.mll.namecheck.cache.CachedLookup;
import net.mll.namecheck.cache.NameHistory;
import net.mll.namecheck.cache.Profile;
import net.mll.namecheck.display.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static net.mll.namecheck.NameCheck.*;

public class LookupActions {
	public static final CachedLookup<String, Profile> PROFILE_BY_NAME = new CachedLookup<>(
		"name",
		CACHE::isMissing,
		CACHE::fetchByName,
		name -> getService().fetchUUID(name),
		CACHE::putMissing,
		(name, profile) -> CACHE.putProfile(profile));
	public static final CachedLookup<UUID, Profile> PROFILE_BY_UUID = new CachedLookup<>(
		"uuid",
		CACHE::isMissing,
		CACHE::fetchByUUID,
		uuid -> getService().fetchName(uuid.toString()),
		CACHE::putMissing,
		(uuid, profile) -> CACHE.putProfile(profile));
	public static final CachedLookup<UUID, NameHistory> HISTORY_BY_UUID = new CachedLookup<>(
		"history",
		CACHE::isMissing,
		CACHE::fetchHistory,
		uuid -> getService().fetchHistory(uuid.toString()),
		CACHE::putMissing,
		(name, history) -> CACHE.putHistory(history));

	// I can't be bothered to use regex
	private static CompletableFuture<NameHistory> resolveNameHistory(String identifier) {
		try {
			UUID uuid = UUID.fromString(identifier);
			return HISTORY_BY_UUID.get(uuid);
		} catch (IllegalArgumentException e) {
			return PROFILE_BY_NAME.get(identifier).thenCompose(
				profile -> profile == null
					? CompletableFuture.completedFuture(null)
					: resolveNameHistory(profile.uuid().toString()));
		}
	}

	public static void fetchUUID(String name) {
		PROFILE_BY_NAME.get(name).thenAccept(profile -> {
			if (profile == null) {
				DisplayMethod.displayOutput(Component.literal(String.format("No UUID found for '%s'", name)));
				return;
			}

			FormatContext ctx = FormatContext.of(profile, LookupType.UUID);
			Component message = new MessageBuilder()
				.line(CONFIG.outputConfigs.uuidHeaderFormat(), Resolvers.header(ctx))
				.line(CONFIG.outputConfigs.outputFormat(), Resolvers.entry(ctx))
				.build();

			DisplayMethod.displayOutput(message);
		}).exceptionally(t -> {
			LOGGER.warn("Error while fetching UUID for '{}'", name, t);
			DisplayMethod.displayOutput(Component.literal(String.format("Error while fetching UUID for '%s'", name)));
			return null;
		});
	}

	public static void fetchName(String uuid) {
		PROFILE_BY_UUID.get(UUID.fromString(uuid)).thenAccept(profile -> {
			FormatContext ctx = FormatContext.of(profile, LookupType.NAME);
			Component message = new MessageBuilder()
				.line(CONFIG.outputConfigs.nameHeaderFormat(), Resolvers.header(ctx))
				.line(CONFIG.outputConfigs.outputFormat(), Resolvers.entry(ctx))
				.build();

			DisplayMethod.displayOutput(message);
		}).exceptionally(t -> {
			LOGGER.warn("Error while fetching name for '{}'", uuid, t);
			DisplayMethod.displayOutput(Component.literal(String.format("No name found for '%s'", uuid)));
			return null;
		});
	}

	public static void fetchHistory(String identifier) {
		resolveNameHistory(identifier).thenAccept(history -> {
			List<FormatContext> ctx = FormatContext.of(history);
			Component message = new MessageBuilder()
				.line(CONFIG.outputConfigs.historyHeaderFormat(), Resolvers.header(ctx.getLast()))
				.each(CONFIG.outputConfigs.outputFormat(), ctx, Resolvers::entry)
				.build();

			DisplayMethod.displayOutput(message);
		}).exceptionally(t -> {
			LOGGER.warn("Error while fetching history for '{}'", identifier, t);
			DisplayMethod.displayOutput(Component.literal(String.format("No history found for '%s'", identifier)));
			return null;
		});
	}
}
