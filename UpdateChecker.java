package com.niveavisual.launcher.core;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class UpdateChecker {
    private final HttpClient http = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public record UpdateStatus(boolean upToDate, String currentVersion, String latestVersion, String notes) {}

    public CompletableFuture<UpdateStatus> checkManifestUrl(String currentVersion, String manifestUrl) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (manifestUrl == null || manifestUrl.isBlank()) {
                    return new UpdateStatus(true, currentVersion, currentVersion, "Local build mode active.");
                }
                HttpRequest req = HttpRequest.newBuilder().uri(URI.create(manifestUrl)).GET().build();
                HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() != 200) {
                    return new UpdateStatus(true, currentVersion, currentVersion, "Unable to reach update server (HTTP " + resp.statusCode() + ").");
                }
                JsonObject obj = gson.fromJson(resp.body(), JsonObject.class);
                String latest = obj.has("latestVersion") ? obj.get("latestVersion").getAsString() : currentVersion;
                String notes = obj.has("notes") ? obj.get("notes").getAsString() : "Latest client release.";
                return new UpdateStatus(currentVersion.equals(latest), currentVersion, latest, notes);
            } catch (Exception e) {
                return new UpdateStatus(true, currentVersion, currentVersion, "Offline / update check skipped: " + e.getMessage());
            }
        });
    }
}
