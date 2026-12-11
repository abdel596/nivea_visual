package com.niveavisual.common.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClientProfile {
    private String id;
    private String name;
    private String minecraftVersion;
    private String fabricLoaderVersion;
    private int allocatedRamMb;
    private String jvmArguments;
    private String gameDirectory;
    private int windowWidth;
    private int windowHeight;
    private List<String> enabledMods;

    public ClientProfile() {
        this.id = UUID.randomUUID().toString();
        this.name = "Nivea 1.21.11 Competitive";
        this.minecraftVersion = "1.21.11";
        this.fabricLoaderVersion = "0.16.10";
        this.allocatedRamMb = 4096;
        this.jvmArguments = "-XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M";
        this.windowWidth = 1280;
        this.windowHeight = 720;
        this.enabledMods = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMinecraftVersion() { return minecraftVersion; }
    public void setMinecraftVersion(String minecraftVersion) { this.minecraftVersion = minecraftVersion; }
    public String getFabricLoaderVersion() { return fabricLoaderVersion; }
    public void setFabricLoaderVersion(String fabricLoaderVersion) { this.fabricLoaderVersion = fabricLoaderVersion; }
    public int getAllocatedRamMb() { return allocatedRamMb; }
    public void setAllocatedRamMb(int allocatedRamMb) { this.allocatedRamMb = allocatedRamMb; }
    public String getJvmArguments() { return jvmArguments; }
    public void setJvmArguments(String jvmArguments) { this.jvmArguments = jvmArguments; }
    public String getGameDirectory() { return gameDirectory; }
    public void setGameDirectory(String gameDirectory) { this.gameDirectory = gameDirectory; }
    public int getWindowWidth() { return windowWidth; }
    public void setWindowWidth(int windowWidth) { this.windowWidth = windowWidth; }
    public int getWindowHeight() { return windowHeight; }
    public void setWindowHeight(int windowHeight) { this.windowHeight = windowHeight; }
    public List<String> getEnabledMods() { return enabledMods; }
}
