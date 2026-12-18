package net.mll.namecheck.service;

import com.google.gson.Gson;
import org.jetbrains.annotations.Nullable;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.mll.namecheck.NameCheck.CONFIG;

public class HTTP {
	private static final Gson GSON = new Gson();
	private static final HttpClient client = HttpClient.newBuilder()
		.connectTimeout(Duration.ofSeconds(CONFIG.nestedAPIConfigs.timeout()))
		.build();

	public static CompletableFuture<String> get(URI uri, @Nullable String token) {
		HttpRequest.Builder builder = HttpRequest.newBuilder()
			.uri(uri)
			.timeout(Duration.ofSeconds(CONFIG.nestedAPIConfigs.timeout()))
			.header("User-Agent", "theklared/NameCheck")
			.header("Accept", "application/json")
			.GET();

		if (token != null && !token.isBlank())
			builder.header("Authorization", "Bearer " + token);
		HttpRequest request = builder.build();

		return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
			.thenApply(response -> {
				if (response.statusCode() != 200)
					throw new RuntimeException("HTTP " + response.statusCode());
				return response.body();
			});
	}

	public static CompletableFuture<String> post(URI uri, @Nullable String token, List<String> body) {
		HttpRequest.Builder builder = HttpRequest.newBuilder()
			.uri(uri)
			.timeout(Duration.ofSeconds(CONFIG.nestedAPIConfigs.timeout()))
			.header("User-Agent", "theklared/NameCheck")
			.header("Accept", "application/json")
			.header("Content-Type", "application/json")
			.POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(body)));

		if (token != null && !token.isBlank())
			builder.header("Authorization", "Bearer " + token);
		HttpRequest request = builder.build();

		return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
			.thenApply(response -> {
				if (response.statusCode() != 200)
					throw new RuntimeException("HTTP " + response.statusCode());
				return response.body();
			});
	}
}
