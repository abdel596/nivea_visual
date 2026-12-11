package com.niveavisual.launcher.core;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.niveavisual.common.util.OSUtils;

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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BiConsumer;

public class VersionInstaller {
    private static final String MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";
    private final HttpClient http = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public record VanillaInstallResult(Path clientJar, List<Path> libraries, String assetIndexId) {}

    public VanillaInstallResult installMinecraft(String targetVersion, Path baseDir, BiConsumer<Double, String> progressCallback) throws Exception {
        progressCallback.accept(0.05, "Fetching Mojang version manifest...");
        JsonObject manifest = fetchJson(MANIFEST_URL);
        String versionUrl = null;

        for (JsonElement el : manifest.getAsJsonArray("versions")) {
            JsonObject v = el.getAsJsonObject();
            if (targetVersion.equals(v.get("id").getAsString())) {
                versionUrl = v.get("url").getAsString();
                break;
            }
        }
        if (versionUrl == null) {
            throw new IllegalArgumentException("Minecraft version not found in Mojang manifest: " + targetVersion);
        }

        JsonObject versionJson = fetchJson(versionUrl);
        Path versionsDir = baseDir.resolve("versions").resolve(targetVersion);
        Path librariesDir = baseDir.resolve("libraries");
        Path assetsDir = baseDir.resolve("assets");
        Files.createDirectories(versionsDir);
        Files.createDirectories(librariesDir);
        Files.createDirectories(assetsDir.resolve("indexes"));
        Files.createDirectories(assetsDir.resolve("objects"));

        Path clientJar = versionsDir.resolve(targetVersion + ".jar");
        if (!Files.exists(clientJar)) {
            progressCallback.accept(0.15, "Downloading Minecraft " + targetVersion + " client.jar...");
            String clientUrl = versionJson.getAsJsonObject("downloads").getAsJsonObject("client").get("url").getAsString();
            downloadFile(clientUrl, clientJar);
        }

        progressCallback.accept(0.30, "Resolving game libraries...");
        List<Path> classpathLibs = new ArrayList<>();
        JsonArray libraries = versionJson.getAsJsonArray("libraries");

        for (JsonElement el : libraries) {
            JsonObject lib = el.getAsJsonObject();
            if (!isLibraryAllowed(lib)) continue;

            JsonObject downloads = lib.getAsJsonObject("downloads");
            if (downloads != null && downloads.has("artifact")) {
                JsonObject artifact = downloads.getAsJsonObject("artifact");
                String path = artifact.get("path").getAsString();
                String url = artifact.get("url").getAsString();
                Path targetLib = librariesDir.resolve(path);
                classpathLibs.add(targetLib);

                if (!Files.exists(targetLib)) {
                    Files.createDirectories(targetLib.getParent());
                    downloadFile(url, targetLib);
                }
            }
        }

        JsonObject assetIndexInfo = versionJson.getAsJsonObject("assetIndex");
        String assetIndexId = assetIndexInfo.get("id").getAsString();
        Path assetIndexFile = assetsDir.resolve("indexes").resolve(assetIndexId + ".json");
        if (!Files.exists(assetIndexFile)) {
            downloadFile(assetIndexInfo.get("url").getAsString(), assetIndexFile);
        }

        JsonObject assetIndex = gson.fromJson(Files.readString(assetIndexFile), JsonObject.class);
        JsonObject objects = assetIndex.getAsJsonObject("objects");
        int totalAssets = objects.size();
        progressCallback.accept(0.55, "Verifying " + totalAssets + " game assets...");

        try (ExecutorService pool = Executors.newFixedThreadPool(12)) {
            List<Future<?>> tasks = new ArrayList<>();
            for (String key : objects.keySet()) {
                String hash = objects.getAsJsonObject(key).get("hash").getAsString();
                String prefix = hash.substring(0, 2);
                Path objPath = assetsDir.resolve("objects").resolve(prefix).resolve(hash);
                if (!Files.exists(objPath)) {
                    tasks.add(pool.submit(() -> {
                        try {
                            Files.createDirectories(objPath.getParent());
                            downloadFile("https://resources.download.minecraft.net/" + prefix + "/" + hash, objPath);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    }));
                }
            }
            int done = 0;
            for (Future<?> f : tasks) {
                f.get();
                done++;
                if (done % 100 == 0 || done == tasks.size()) {
                    double pct = 0.55 + (0.40 * ((double) done / Math.max(1, tasks.size())));
                    progressCallback.accept(pct, "Downloading assets (" + done + "/" + tasks.size() + ")...");
                }
            }
        }

        progressCallback.accept(0.95, "Vanilla installation verified.");
        return new VanillaInstallResult(clientJar, classpathLibs, assetIndexId);
    }

    private boolean isLibraryAllowed(JsonObject lib) {
        if (!lib.has("rules")) return true;
        boolean allowed = false;
        String currentOs = OSUtils.getMojangOSName();

        for (JsonElement ruleEl : lib.getAsJsonArray("rules")) {
            JsonObject rule = ruleEl.getAsJsonObject();
            String action = rule.get("action").getAsString();
            if (rule.has("os")) {
                String osName = rule.getAsJsonObject("os").get("name").getAsString();
                if (osName.equals(currentOs)) {
                    allowed = "allow".equals(action);
                }
            } else {
                allowed = "allow".equals(action);
            }
        }
        return allowed;
    }

    private JsonObject fetchJson(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        return gson.fromJson(http.send(req, HttpResponse.BodyHandlers.ofString()).body(), JsonObject.class);
    }

    private void downloadFile(String url, Path target) throws Exception {
        HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
        HttpResponse<InputStream> resp = http.send(req, HttpResponse.BodyHandlers.ofInputStream());
        try (InputStream in = resp.body()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
