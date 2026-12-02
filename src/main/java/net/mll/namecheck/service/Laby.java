package net.mll.namecheck.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.mll.namecheck.NameCheck;
import net.mll.namecheck.util.HTTP;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Laby implements Service {
	private static final String route = "https://laby.net/api/v3/user";

	@Override
	public CompletableFuture<APIResult> fetchUUID(String name) {
		URI uri = URI.create(route + "/" + name + "/" + "uuid");
		NameCheck.LOGGER.info(uri.toString());
		return HTTP.get(uri).thenApply(body -> {
			JsonObject parsed = JsonParser.parseString(body).getAsJsonObject();
			return new APIResult(
				parsed.get("uuid").getAsString(),
				name,
				parsed.get("lastUpdated").getAsString()
			);
		});
	}

	@Override
	public CompletableFuture<APIResult> fetchName(String uuid) {
		URI uri = URI.create(route + "/" + uuid + "/" + "names");
		NameCheck.LOGGER.info(uri.toString());
		return HTTP.get(uri).thenApply(body -> {
			JsonObject parsed = JsonParser.parseString(body).getAsJsonArray().asList().getLast().getAsJsonObject();
			return new APIResult(
				uuid,
				parsed.get("name").getAsString(),
				parsed.get("changed_at").getAsString()
			);
		});
	}

	@Override
	public CompletableFuture<List<APIResult>> fetchHistory(String identifier) {
		URI uri = URI.create(route + "/" + identifier + "/" + "names");
		return HTTP.get(uri)
			.thenApply(body -> JsonParser.parseString(body)
				.getAsJsonArray()
				.asList().stream()
				.map(JsonElement::getAsJsonObject)
				.map(o -> new APIResult(
					null, // TODO: add uuid from identifier for caching
					replaceHidden(o, "name"),
					o.get("changed_at").getAsString()
				))
				.toList());
	}
}
