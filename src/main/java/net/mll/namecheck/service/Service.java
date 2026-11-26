package net.mll.namecheck.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface Service {
	CompletableFuture<String> fetchUUID(String name);
	CompletableFuture<String> fetchName(String uuid);
	CompletableFuture<List<String>> fetchHistory(String identifier);
}
