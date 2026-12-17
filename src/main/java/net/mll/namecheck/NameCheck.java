package net.mll.namecheck;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.mll.namecheck.cache.CachedLookup;
import net.mll.namecheck.cache.NameCache;
import net.mll.namecheck.cache.NameHistory;
import net.mll.namecheck.cache.Profile;
import net.mll.namecheck.NameCheckConfig;
import net.mll.namecheck.display.Resolvers;
import net.mll.namecheck.service.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class NameCheck implements ClientModInitializer {
	public static final String MOD_ID = "namecheck";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static final NameCheckConfig CONFIG = NameCheckConfig.createAndLoad();
	private static final NameCache CACHE = new NameCache();

	@Override
	public void onInitializeClient() {
		ClientCommandRegistrationCallback.EVENT.register(Commands::register);
		CONFIG.outputConfigs.subscribeToTimeFormat(Resolvers::updateTimeFormat);
	}

	private static Service getService() {
		return CONFIG.nestedAPIConfigs.apiService().getService();
	}

	public static final CachedLookup<String, Profile> PROFILE_BY_NAME = new CachedLookup<>(
		"name",
		CACHE::isMissing,
		CACHE::fetchByName,
		name -> getService().fetchUUID(name),
		CACHE::putMissing,
		(name, profile) -> CACHE.putProfile(profile));

	public static CompletableFuture<Profile> resolveProfileByName(String name) {
		return PROFILE_BY_NAME.get(name);
	}

	public static final CachedLookup<UUID, Profile> PROFILE_BY_UUID = new CachedLookup<>(
		"uuid",
		CACHE::isMissing,
		CACHE::fetchByUUID,
		uuid -> getService().fetchName(uuid.toString()),
		CACHE::putMissing,
		(uuid, profile) -> CACHE.putProfile(profile));

	public static CompletableFuture<Profile> resolveProfileByUUID(UUID uuid) {
		return PROFILE_BY_UUID.get(uuid);
	}

	public static final CachedLookup<UUID, NameHistory> HISTORY_BY_UUID = new CachedLookup<>(
		"history",
		CACHE::isMissing,
		CACHE::fetchHistory,
		uuid -> getService().fetchHistory(uuid.toString()),
		CACHE::putMissing,
		(name, history) -> CACHE.putHistory(history));

	// I can't be bothered to use regex
	public static CompletableFuture<NameHistory> resolveNameHistory(String identifier) {
		try {
			UUID uuid = UUID.fromString(identifier);
			return HISTORY_BY_UUID.get(uuid);
		} catch (IllegalArgumentException e) {
			return resolveProfileByName(identifier).thenCompose(
				profile -> profile == null
					? CompletableFuture.completedFuture(null)
					: resolveNameHistory(profile.uuid().toString()));
		}
	}
}
