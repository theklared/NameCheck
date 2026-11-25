package net.mll.namecheck.util;

import net.mll.namecheck.service.Crafty;
import net.mll.namecheck.service.Laby;
import net.mll.namecheck.service.RequestType;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import static net.mll.namecheck.config.ConfigModel.API.APIService;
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

		return client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(HttpResponse::body);
	}

	public static URI urlBuilder(String query, RequestType requestType) {
		APIService service = CONFIG.nestedAPIConfigs.apiService();
		String api = switch (service) {
//			case AUTO -> ""; // TODO
			case LABY -> Laby.get_api(requestType);
			case CRAFTY -> Crafty.get_api(requestType);
			default -> throw new IllegalStateException("Unexpected value: " + service);
		};

		return URI.create(api.replace("<input>", query));
	}
}
