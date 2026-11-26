package net.mll.namecheck.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.mll.namecheck.util.HTTP;

import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Crafty implements Service {
	private static final String route = "https://api.crafty.gg/api/v2";

	//		return switch (requestType) {
//			case UUID -> apiPrefix + "/<input>/uuid"; // uuid
//			case NAME -> apiPrefix + "/players"; // + data. list, "data": [{ name: uuid }]
//			case HISTORY -> apiPrefix + "/<input>/name-history"; // + token. "data": [{ "username": "", "hidden": bool }]
//		};

	@Override
	public CompletableFuture<String> fetchUUID(String name) {
		URI uri = URI.create(route + "/" + name + "uuid");
		return HTTP.get(uri).thenApply(body -> JsonParser.parseString(body).getAsJsonObject().get("uuid").getAsString());
	}

	@Override
	public CompletableFuture<String> fetchName(String name) {
		URI uri = URI.create(route + "/" + name + "uuid");
		return HTTP.get(uri).thenApply(body -> {
			JsonArray array = JsonParser.parseString(body).getAsJsonArray();
			return array.asList().getLast().getAsJsonObject().get("name").getAsString();
		});
	}

	@Override
	public CompletableFuture<List<String>> fetchHistory(String name) {
		URI uri = URI.create(route + "/" + name + "uuid");
		return HTTP.get(uri)
			.thenApply(body -> JsonParser.parseString(body).getAsJsonArray().asList().stream()
				.map(JsonElement::getAsJsonObject)
				.map(o -> o.has("hidden") ? "[hidden]" : o.get("name").getAsString())
				.toList());
	}
}

