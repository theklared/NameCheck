package net.mll.namecheck.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.mll.namecheck.NameCheck;
import net.mll.namecheck.util.HTTP;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Laby implements Service {
	private static final String route = "https://laby.net/api/v3/user";

	@Override
	public CompletableFuture<String> fetchUUID(String name) {
		URI uri = URI.create(route + "/" + name + "/" + "uuid");
		NameCheck.LOGGER.info(uri.toString());
		return HTTP.get(uri).thenApply(body -> JsonParser.parseString(body).getAsJsonObject().get("uuid").getAsString());
	}

	@Override
	public CompletableFuture<String> fetchName(String uuid) {
		URI uri = URI.create(route + "/" + uuid + "/" + "names");
		NameCheck.LOGGER.info(uri.toString());
		return HTTP.get(uri).thenApply(body -> {
			JsonArray array = JsonParser.parseString(body).getAsJsonArray();
			return array.asList().getLast().getAsJsonObject().get("name").getAsString();
		});
	}

	@Override
	public CompletableFuture<List<String>> fetchHistory(String identifier) {
		URI uri = URI.create(route + "/" + identifier + "/" + "names");
		NameCheck.LOGGER.info(uri.toString());
		return HTTP.get(uri)
			.thenApply(body -> JsonParser.parseString(body).getAsJsonArray().asList().stream()
			.map(JsonElement::getAsJsonObject)
			.map(o -> o.has("hidden") ? "[hidden]" : o.get("name").getAsString())
			.toList());
	}
}
