package net.mll.namecheck.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.mll.namecheck.cache.NameHistory;
import net.mll.namecheck.cache.Profile;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.concurrent.CompletableFuture;

public interface Service {
	CompletableFuture<Profile> fetchUUID(String name);
	CompletableFuture<Profile> fetchName(String uuid);
	CompletableFuture<NameHistory> fetchHistory(String uuid);

	default @Nullable Instant parseInstant(JsonObject object, String item) {
		JsonElement element = object.get(item);
		if (element == null || element.isJsonNull())
			return null;

		String timestamp = element.getAsString();
		if (timestamp == null || timestamp.isEmpty())
			return null;

		// Thank you, Stack Overflow user from 11 years ago but wtf is this
		try { return Instant.parse(timestamp); }
		catch (DateTimeParseException e) {
			try { return OffsetDateTime.parse(timestamp).toInstant(); }
			catch (DateTimeParseException e2) {
				try { return Instant.ofEpochSecond(Long.parseLong(timestamp)); }
				catch (NumberFormatException e3) { return null; }
			}
		}
	}

	default String replaceHidden(JsonObject object, String item) {
		return (object.has("hidden") || object.has("deleted")) ? "[hidden]" : object.get(item).getAsString();
	}
}
