package net.mll.namecheck.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.mll.namecheck.util.HTTP;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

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
	public CompletableFuture<APIResult> fetchUUID(String name) {
		URI uri = URI.create(route);
		return HTTP.post(uri, List.of(name)).thenApply(body -> {
			JsonObject root = JsonParser.parseString(body).getAsJsonObject();
			if (!root.get("success").getAsBoolean())
				throw new RuntimeException("Crafty API reported failure: " + body);

			Map.Entry<String, JsonElement> entry = root.getAsJsonObject("data").entrySet().iterator().next();
			return new APIResult(
				entry.getKey(),
				entry.getValue().getAsString(),
				null
			);
		});
	}

	@Override
	public CompletableFuture<APIResult> fetchName(String uuid) {
		URI uri = URI.create(route + "/" + uuid + "uuid");
		return HTTP.get(uri).thenApply(body -> {
			JsonObject parsed = JsonParser.parseString(body).getAsJsonObject();
			return new APIResult(
				uuid,
				parsed.get("name").getAsString(),
				null
			);
		});
	}

	@Override
	public CompletableFuture<List<APIResult>> fetchHistory(String identifier) {
		URI uri = URI.create(route + "/" + identifier + "name-history");
		return HTTP.get(uri).thenApply(body -> {
			JsonObject root = JsonParser.parseString(body).getAsJsonObject();
			if (!root.get("success").getAsBoolean())
				throw new RuntimeException("Crafty API reported failure: " + body);

			return root.getAsJsonArray("data")
				.asList().stream()
				.map(JsonElement::getAsJsonObject)
				.map(e -> new APIResult(
					null, // TODO: add uuid from identifier for caching
					replaceHidden(e, "name"),
					e.get("changed_at").isJsonNull() ? null : e.get("changed_at").getAsString()
				))
				.toList();
		});
	}
}

