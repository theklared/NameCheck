package net.mll.namecheck.util;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import static net.mll.namecheck.NameCheck.CONFIG;

public class HTTP {
	private static final HttpClient client = HttpClient.newBuilder()
		.connectTimeout(Duration.ofSeconds(CONFIG.nestedAPIConfigs.timeout()))
		.build();

	public static CompletableFuture<String> get(URI uri) {
		HttpRequest request = HttpRequest.newBuilder()
			.uri(uri)
			.timeout(Duration.ofSeconds(CONFIG.nestedAPIConfigs.timeout()))
			.header("User-Agent", "theklared/NameCheck")
			.header("Accept", "application/json")
			.GET()
			.build();

		return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
			.thenApply(response -> {
				if (response.statusCode() != 200)
					throw new RuntimeException("HTTP " + response.statusCode());
				return response.body();
			});
	}
}
