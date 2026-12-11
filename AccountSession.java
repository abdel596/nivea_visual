package com.niveavisual.common.model;

public class AccountSession {
    private String username;
    private String uuid;
    private String accessToken;
    private String refreshToken;
    private long expiresAtEpochSeconds;
    private boolean microsoftAccount;

    public AccountSession(String username, String uuid, String accessToken, String refreshToken, long expiresAtEpochSeconds, boolean microsoftAccount) {
        this.username = username;
        this.uuid = uuid;
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresAtEpochSeconds = expiresAtEpochSeconds;
        this.microsoftAccount = microsoftAccount;
    }

    public String getUsername() { return username; }
    public String getUuid() { return uuid; }
    public String getAccessToken() { return accessToken; }
    public String getRefreshToken() { return refreshToken; }
    public long getExpiresAtEpochSeconds() { return expiresAtEpochSeconds; }
    public boolean isMicrosoftAccount() { return microsoftAccount; }

    public boolean isExpired() {
        return System.currentTimeMillis() / 1000L >= (expiresAtEpochSeconds - 60);
    }
}
