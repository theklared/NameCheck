package net.mll.namecheck.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface Service {
	CompletableFuture<APIResult> fetchUUID(String name);
	CompletableFuture<APIResult> fetchName(String uuid);
	CompletableFuture<List<APIResult>> fetchHistory(String identifier);
}
