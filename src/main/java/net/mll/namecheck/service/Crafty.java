package net.mll.namecheck.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.mll.namecheck.cache.NameHistory;
import net.mll.namecheck.cache.Profile;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static net.mll.namecheck.NameCheck.CONFIG;

public class Crafty implements Service {
	private static final String route = "https://api.crafty.gg/api/v2/players";

	// This could be a way faster alternative for bulk name -> uuid operations
//	@Override
//	public CompletableFuture<List<APIResult>> fetchManyUUIDs(List<String> names) {
//		URI uri = URI.create(route);
//		return HTTP.post(uri, names).thenApply(body -> {
//			JsonObject root = JsonParser.parseString(body).getAsJsonObject();
//			if (!root.get("success").getAsBoolean())
//				throw new RuntimeException("Crafty API reported failure: " + body);
//
//			return root.getAsJsonArray("data")
//				.asList().stream()
//				.map(JsonElement::getAsJsonObject)
//				.flatMap(o -> o.entrySet().stream())
//				.map(e -> new APIResult(
//					e.getKey(),
//					e.getValue().getAsString(),
//					null
//				))
//				.toList();
//		});
//	}

	@Override
	public CompletableFuture<Profile> fetchUUID(String name) {
		URI uri = URI.create(route);
		return HTTP.post(uri, CONFIG.nestedAPIConfigs.craftyToken(), List.of(name)).thenApply(body -> {
			JsonObject root = JsonParser.parseString(body).getAsJsonObject();
			if (!root.get("success").getAsBoolean())
				throw new RuntimeException("Crafty API reported failure: " + body);

			JsonArray entries = root.get("data").getAsJsonArray();
			if (entries.isEmpty()) return null;
			Map.Entry<String, JsonElement> entry = entries.get(0).getAsJsonObject().entrySet().iterator().next();

			return new Profile(
				UUID.fromString(entry.getValue().getAsString()),
				name,
				null
			);
		});
	}

	@Override
	public CompletableFuture<Profile> fetchName(String uuid) {
		URI uri = URI.create(route + "/" + uuid + "uuid");
		return HTTP.get(uri, CONFIG.nestedAPIConfigs.craftyToken()).thenApply(body -> {
			JsonObject parsed = JsonParser.parseString(body).getAsJsonObject();
			return new Profile(
				UUID.fromString(uuid),
				parsed.get("name").getAsString(),
				null
			);
		});
	}

	@Override
	public CompletableFuture<NameHistory> fetchHistory(String uuid) {
		URI uri = URI.create(route + "/" + uuid + "/" + "name-history");
		return HTTP.get(uri, CONFIG.nestedAPIConfigs.craftyToken()).thenApply(body -> {
			JsonObject root = JsonParser.parseString(body).getAsJsonObject();
			if (!root.get("success").getAsBoolean())
				throw new RuntimeException("Crafty API reported failure: " + body);

			List<NameHistory.Entry> entries = root.getAsJsonArray("data")
				.asList().stream()
				.map(JsonElement::getAsJsonObject)
				.map(e -> new NameHistory.Entry(
					replaceHidden(e, "name"),
					parseInstant(e, "changed_at")
				))
				.toList();

			return new NameHistory(UUID.fromString(uuid), entries);
		});
	}
}

