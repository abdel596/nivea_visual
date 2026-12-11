package com.niveavisual.launcher.auth;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.niveavisual.common.model.AccountSession;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class MicrosoftAuthService {
    private static final String CLIENT_ID = "00000000-0000-0000-0000-000000000000";
    private static final String SCOPE = "XboxLive.signin offline_access";

    private final HttpClient http = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    public CompletableFuture<AccountSession> authenticateWithDeviceCode(BiConsumer<String, String> onCodeReady) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String body = "client_id=" + enc(CLIENT_ID) + "&scope=" + enc(SCOPE);
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create("https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode"))
                        .header("Content-Type", "application/x-www-form-urlencoded")
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();

                JsonObject deviceResp = gson.fromJson(http.send(req, HttpResponse.BodyHandlers.ofString()).body(), JsonObject.class);
                String deviceCode = deviceResp.get("device_code").getAsString();
                String userCode = deviceResp.get("user_code").getAsString();
                String verificationUri = deviceResp.get("verification_uri").getAsString();
                int interval = deviceResp.get("interval").getAsInt();

                onCodeReady.accept(userCode, verificationUri);

                JsonObject msToken = pollMicrosoftToken(deviceCode, interval);
                String msAccessToken = msToken.get("access_token").getAsString();
                String msRefreshToken = msToken.get("refresh_token").getAsString();

                return completeXboxAndMinecraftChain(msAccessToken, msRefreshToken);
            } catch (Exception e) {
                throw new RuntimeException("Microsoft Authentication failed: " + e.getMessage(), e);
            }
        });
    }

    private JsonObject pollMicrosoftToken(String deviceCode, int intervalSec) throws Exception {
        String pollBody = "grant_type=" + enc("urn:ietf:params:oauth:grant-type:device_code")
                + "&client_id=" + enc(CLIENT_ID)
                + "&device_code=" + enc(deviceCode);

        while (true) {
            Thread.sleep(intervalSec * 1000L);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://login.microsoftonline.com/consumers/oauth2/v2.0/token"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(pollBody))
                    .build();

            JsonObject resp = gson.fromJson(http.send(req, HttpResponse.BodyHandlers.ofString()).body(), JsonObject.class);
            if (resp.has("access_token")) {
                return resp;
            }
            String err = resp.has("error") ? resp.get("error").getAsString() : "";
            if (!"authorization_pending".equals(err) && !"slow_down".equals(err)) {
                throw new IllegalStateException("OAuth error: " + err);
            }
        }
    }

    private AccountSession completeXboxAndMinecraftChain(String msAccessToken, String msRefreshToken) throws Exception {
        JsonObject xblPayload = new JsonObject();
        JsonObject xblProps = new JsonObject();
        xblProps.addProperty("AuthMethod", "RPS");
        xblProps.addProperty("SiteName", "user.auth.xboxlive.com");
        xblProps.addProperty("RpsTicket", "d=" + msAccessToken);
        xblPayload.add("Properties", xblProps);
        xblPayload.addProperty("RelyingParty", "http://auth.xboxlive.com");
        xblPayload.addProperty("TokenType", "JWT");

        JsonObject xblResp = postJson("https://user.auth.xboxlive.com/user/authenticate", xblPayload);
        String xblToken = xblResp.get("Token").getAsString();
        String uhs = xblResp.getAsJsonObject("DisplayClaims").getAsJsonArray("xui").get(0).getAsJsonObject().get("uhs").getAsString();

        JsonObject xstsPayload = new JsonObject();
        JsonObject xstsProps = new JsonObject();
        xstsProps.addProperty("SandboxId", "RETAIL");
        JsonArray userTokens = new JsonArray();
        userTokens.add(xblToken);
        xstsProps.add("UserTokens", userTokens);
        xstsPayload.add("Properties", xstsProps);
        xstsPayload.addProperty("RelyingParty", "rp://api.minecraftservices.com/");
        xstsPayload.addProperty("TokenType", "JWT");

        JsonObject xstsResp = postJson("https://xsts.auth.xboxlive.com/xsts/authorize", xstsPayload);
        String xstsToken = xstsResp.get("Token").getAsString();

        JsonObject mcPayload = new JsonObject();
        mcPayload.addProperty("identityToken", "XBL3.0 x=" + uhs + ";" + xstsToken);
        JsonObject mcResp = postJson("https://api.minecraftservices.com/authentication/login_with_xbox", mcPayload);
        String mcAccessToken = mcResp.get("access_token").getAsString();
        long expiresIn = mcResp.get("expires_in").getAsLong();

        HttpRequest profileReq = HttpRequest.newBuilder()
                .uri(URI.create("https://api.minecraftservices.com/minecraft/profile"))
                .header("Authorization", "Bearer " + mcAccessToken)
                .GET()
                .build();
        JsonObject profile = gson.fromJson(http.send(profileReq, HttpResponse.BodyHandlers.ofString()).body(), JsonObject.class);

        if (!profile.has("id")) {
            throw new IllegalStateException("This Microsoft account does not own Minecraft Java Edition.");
        }

        return new AccountSession(
                profile.get("name").getAsString(),
                profile.get("id").getAsString(),
                mcAccessToken,
                msRefreshToken,
                (System.currentTimeMillis() / 1000L) + expiresIn,
                true
        );
    }

    private JsonObject postJson(String url, JsonObject body) throws Exception {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                .build();
        return gson.fromJson(http.send(req, HttpResponse.BodyHandlers.ofString()).body(), JsonObject.class);
    }

    private static String enc(String val) {
        return URLEncoder.encode(val, StandardCharsets.UTF_8);
    }
}
