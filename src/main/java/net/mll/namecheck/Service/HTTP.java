package net.mll.namecheck.Service;

import net.mll.namecheck.Config.ConfigModel;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import static net.mll.namecheck.Config.ConfigModel.API.APIService;
import static net.mll.namecheck.NameCheck.CONFIG;

public class HTTP {
	private static final HttpClient client = HttpClient.newBuilder()
		.connectTimeout(Duration.ofSeconds(CONFIG.nestedAPIConfigs.timeout()))
		.build();

	public static CompletableFuture<String> get(String url) {
		HttpRequest request = HttpRequest.newBuilder()
			.uri(URI.create(url))
			.timeout(Duration.ofSeconds(CONFIG.nestedAPIConfigs.timeout()))
			.header("User-Agent", "theklared/NameCheck")
			.header("Accept", "application/json")
			.GET()
			.build();

		return client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(HttpResponse::body);
	}

	public static String urlBuilder(String query, RequestType requestType) {
		APIService service = CONFIG.nestedAPIConfigs.apiService();

		String api = switch (service) {
//			case AUTO -> ""; // TODO
			case LABY -> Laby.get_api(requestType);
			case CRAFTY -> Crafty.get_api(requestType);
			default -> throw new IllegalStateException("Unexpected value: " + service);
		};

		return api.replace("<input>", query);
	}
}
