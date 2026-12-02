package net.mll.namecheck.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.Tuple;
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
				parsed.get("timestamp").getAsString()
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
				parsed.get("name").getAsString(),
				parsed.get("changed_at").getAsString()
			);
		});
	}

	@Override
	public CompletableFuture<List<APIResult>> fetchHistory(String identifier) {
		URI uri = URI.create(route + "/" + identifier + "/" + "names");
		return HTTP.get(uri)
			.thenApply(body -> JsonParser.parseString(body).getAsJsonArray().asList().stream()
			.map(JsonElement::getAsJsonObject)
			.map(o -> new APIResult(
				isHidden(o) ? "[hidden]" : o.get("name").getAsString(),
				o.get("changed_at").getAsString()
			))
			.toList());
	}

	private static boolean isHidden(JsonObject object) {
		return object.has("hidden") || object.has("deleted");
	}
}
