package com.niveavisual.launcher.core;

import com.niveavisual.common.model.AccountSession;
import com.niveavisual.common.model.ClientProfile;
import com.niveavisual.common.util.OSUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class ProcessLauncher {

    public Process launch(
            ClientProfile profile,
            AccountSession session,
            Path baseDir,
            VersionInstaller.VanillaInstallResult vanilla,
            FabricInstaller.FabricProfileData fabric,
            Path builtClientModJar,
            Consumer<String> logConsumer,
            Consumer<Integer> onExit
    ) throws Exception {

        Path gameDir = profile.getGameDirectory() != null && !profile.getGameDirectory().isBlank()
                ? Paths.get(profile.getGameDirectory())
                : baseDir.resolve("instances").resolve(profile.getName().replaceAll("[^a-zA-Z0-9_-]", "_"));

        Path modsDir = gameDir.resolve("mods");
        Path nativesDir = baseDir.resolve("natives").resolve(profile.getMinecraftVersion());
        Files.createDirectories(modsDir);
        Files.createDirectories(nativesDir);

        if (builtClientModJar != null && Files.exists(builtClientModJar)) {
            Path targetMod = modsDir.resolve("nivea-visual-client-" + profile.getMinecraftVersion() + ".jar");
            Files.copy(builtClientModJar, targetMod, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            logConsumer.accept("[NIVEA] Deployed client mod: " + targetMod.getFileName());
        }

        Set<String> classpathEntries = new LinkedHashSet<>();
        for (Path lib : fabric.libraryJars()) classpathEntries.add(lib.toAbsolutePath().toString());
        for (Path lib : vanilla.libraries()) classpathEntries.add(lib.toAbsolutePath().toString());
        classpathEntries.add(vanilla.clientJar().toAbsolutePath().toString());

        String classpath = String.join(File.pathSeparator, classpathEntries);

        List<String> command = new ArrayList<>();
        command.add(OSUtils.getJavaExecutable());
        command.add("-Xmx" + profile.getAllocatedRamMb() + "M");
        command.add("-Xms" + Math.min(1024, profile.getAllocatedRamMb()) + "M");
        command.add("-Djava.library.path=" + nativesDir.toAbsolutePath());
        command.add("-Dminecraft.launcher.brand=NiveaVisual");
        command.add("-Dminecraft.launcher.version=1.0.0");

        if (OSUtils.getOS() == OSUtils.OS.MACOS) {
            command.add("-XstartOnFirstThread");
        }

        if (profile.getJvmArguments() != null && !profile.getJvmArguments().isBlank()) {
            command.addAll(Arrays.asList(profile.getJvmArguments().trim().split("\\s+")));
        }

        command.add("-cp");
        command.add(classpath);
        command.add(fabric.mainClass());

        command.add("--username");
        command.add(session != null ? session.getUsername() : "NiveaPlayer");
        command.add("--version");
        command.add("NiveaVisual-" + profile.getMinecraftVersion());
        command.add("--gameDir");
        command.add(gameDir.toAbsolutePath().toString());
        command.add("--assetsDir");
        command.add(baseDir.resolve("assets").toAbsolutePath().toString());
        command.add("--assetIndex");
        command.add(vanilla.assetIndexId());
        command.add("--uuid");
        command.add(session != null ? session.getUuid() : "00000000-0000-0000-0000-000000000000");
        command.add("--accessToken");
        command.add(session != null ? session.getAccessToken() : "0");
        command.add("--userType");
        command.add(session != null && session.isMicrosoftAccount() ? "msa" : "legacy");
        command.add("--versionType");
        command.add("NiveaVisual");
        command.add("--width");
        command.add(String.valueOf(profile.getWindowWidth()));
        command.add("--height");
        command.add(String.valueOf(profile.getWindowHeight()));

        logConsumer.accept("[NIVEA] Launching Minecraft " + profile.getMinecraftVersion() + " with Fabric " + profile.getFabricLoaderVersion());

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(gameDir.toFile());
        pb.redirectErrorStream(true);

        Process process = pb.start();

        Thread logThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logConsumer.accept(line);
                }
                int exitCode = process.waitFor();
                logConsumer.accept("[NIVEA] Game exited with code " + exitCode);
                onExit.accept(exitCode);
            } catch (Exception e) {
                logConsumer.accept("[NIVEA ERROR] Log stream interrupted: " + e.getMessage());
            }
        }, "Nivea-Game-Logger");
        logThread.setDaemon(true);
        logThread.start();

        return process;
    }
}
