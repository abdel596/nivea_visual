package com.niveavisual.common.util;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class OSUtils {
    private OSUtils() {}

    public enum OS { WINDOWS, MACOS, LINUX }

    public static OS getOS() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) return OS.WINDOWS;
        if (os.contains("mac")) return OS.MACOS;
        return OS.LINUX;
    }

    public static String getMojangOSName() {
        return switch (getOS()) {
            case WINDOWS -> "windows";
            case MACOS -> "osx";
            case LINUX -> "linux";
        };
    }

    public static Path getDefaultClientDirectory() {
        String home = System.getProperty("user.home");
        return switch (getOS()) {
            case WINDOWS -> Paths.get(System.getenv("APPDATA"), ".niveavisual");
            case MACOS -> Paths.get(home, "Library", "Application Support", "niveavisual");
            case LINUX -> Paths.get(home, ".niveavisual");
        };
    }

    public static String getJavaExecutable() {
        String javaHome = System.getProperty("java.home");
        String bin = getOS() == OS.WINDOWS ? "javaw.exe" : "java";
        return Paths.get(javaHome, "bin", bin).toString();
    }
}
