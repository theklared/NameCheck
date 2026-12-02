package net.mll.namecheck.service;

import com.google.gson.JsonObject;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface Service {
	CompletableFuture<APIResult> fetchUUID(String name);
	CompletableFuture<APIResult> fetchName(String uuid);
	CompletableFuture<List<APIResult>> fetchHistory(String identifier);

	default String replaceHidden(JsonObject object, String item) {
		return (object.has("hidden") || object.has("deleted")) ? "[hidden]" : object.get(item).getAsString();
	}
}
