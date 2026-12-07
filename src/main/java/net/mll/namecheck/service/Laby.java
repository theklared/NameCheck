package net.mll.namecheck.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.mll.namecheck.NameCheck;
import net.mll.namecheck.cache.NameHistory;
import net.mll.namecheck.cache.Profile;
import net.mll.namecheck.util.HTTP;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class Laby implements Service {
	private static final String route = "https://laby.net/api/v3/user";

	@Override
	public CompletableFuture<Profile> fetchUUID(String name) {
		URI uri = URI.create(route + "/" + name + "/" + "uuid");
		NameCheck.LOGGER.info(uri.toString());
		return HTTP.get(uri).thenApply(body -> {
			JsonObject parsed = JsonParser.parseString(body).getAsJsonObject();
			return new Profile(
				UUID.fromString(parsed.get("uuid").getAsString()),
				name,
				null
			);
		});
	}

	@Override
	public CompletableFuture<Profile> fetchName(String uuid) {
		URI uri = URI.create(route + "/" + uuid + "/" + "names");
		NameCheck.LOGGER.info(uri.toString());
		return HTTP.get(uri).thenApply(body -> {
			JsonObject parsed = JsonParser.parseString(body).getAsJsonArray().asList().getLast().getAsJsonObject();
			return new Profile(
				UUID.fromString(uuid),
				parsed.get("name").getAsString(),
				parseInstant(parsed, "changed_at")
			);
		});
	}

	@Override
	public CompletableFuture<NameHistory> fetchHistory(String uuid) {
		URI uri = URI.create(route + "/" + uuid + "/" + "names");
		return HTTP.get(uri).thenApply(body -> {
			List<NameHistory.Entry> entries = JsonParser.parseString(body).getAsJsonArray()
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
