package com.niveavisual.launcher.core;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class FabricInstaller {
    private static final String FABRIC_META_URL = "https://meta.fabricmc.net/v2/versions/loader/%s/%s/profile/json";
    private final HttpClient http = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public record FabricProfileData(String mainClass, List<Path> libraryJars, JsonObject rawJson) {}

    public FabricProfileData installFabric(String mcVersion, String loaderVersion, Path librariesDir, Consumer<String> statusLogger) throws Exception {
        statusLogger.accept("Fetching Fabric Meta for " + mcVersion + " (Loader " + loaderVersion + ")...");
        String url = String.format(FABRIC_META_URL, mcVersion, loaderVersion);

        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            throw new IllegalStateException("Failed to fetch Fabric profile JSON: HTTP " + resp.statusCode());
        }

        JsonObject profile = gson.fromJson(resp.body(), JsonObject.class);
        String mainClass = profile.get("mainClass").getAsString();
        JsonArray libraries = profile.getAsJsonArray("libraries");

        List<Path> resolvedJars = new ArrayList<>();
        for (JsonElement el : libraries) {
            JsonObject lib = el.getAsJsonObject();
            String name = lib.get("name").getAsString();
            String baseUrl = lib.has("url") ? lib.get("url").getAsString() : "https://maven.fabricmc.net/";
            if (!baseUrl.endsWith("/")) baseUrl += "/";

            String mavenPath = mavenCoordinateToPath(name);
            Path targetFile = librariesDir.resolve(mavenPath);
            resolvedJars.add(targetFile);

            if (!Files.exists(targetFile)) {
                Files.createDirectories(targetFile.getParent());
                statusLogger.accept("Downloading Fabric lib: " + name);
                downloadFile(baseUrl + mavenPath, targetFile);
            }
        }

        return new FabricProfileData(mainClass, resolvedJars, profile);
    }

    public static String mavenCoordinateToPath(String coord) {
        String[] parts = coord.split(":");
        String groupPath = parts[0].replace('.', '/');
        String artifact = parts[1];
        String version = parts[2];
        String classifier = parts.length > 3 ? "-" + parts[3] : "";
        return String.format("%s/%s/%s/%s-%s%s.jar", groupPath, artifact, version, artifact, version, classifier);
    }

    private void downloadFile(String url, Path target) throws Exception {
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<InputStream> resp = http.send(req, HttpResponse.BodyHandlers.ofInputStream());
        if (resp.statusCode() >= 400) {
            throw new RuntimeException("Download failed (" + resp.statusCode() + ") for " + url);
        }
        try (InputStream in = resp.body()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
