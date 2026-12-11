package com.niveavisual.launcher.ui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.niveavisual.common.model.AccountSession;
import com.niveavisual.common.model.ClientProfile;
import com.niveavisual.common.util.OSUtils;
import com.niveavisual.launcher.auth.MicrosoftAuthService;
import com.niveavisual.launcher.core.FabricInstaller;
import com.niveavisual.launcher.core.ProcessLauncher;
import com.niveavisual.launcher.core.VersionInstaller;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.io.File;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class LauncherDashboard extends BorderPane {
    private final Stage stage;
    private final Path baseDir = OSUtils.getDefaultClientDirectory();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private ClientProfile activeProfile;
    private AccountSession activeSession;

    private final StackPane contentArea = new StackPane();
    private final VBox homeView = new VBox(18);
    private final VBox settingsView = new VBox(16);
    private final VBox modsView = new VBox(14);
    private final VBox consoleView = new VBox(10);

    private final TextArea logConsole = new TextArea();
    private final ProgressBar installProgress = new ProgressBar(0);
    private final Label statusLabel = new Label("Ready to launch Minecraft 1.21.11 (Fabric)");
    private final Label accountBadge = new Label("Offline / Guest");
    private final Button playButton = new Button("LAUNCH NIVEA 1.21.11");

    private double dragOffsetX;
    private double dragOffsetY;

    public LauncherDashboard(Stage stage) {
        this.stage = stage;
        loadOrCreateProfile();
        buildTopChrome();
        buildSidebar();
        buildHomeView();
        buildSettingsView();
        buildModsView();
        buildConsoleView();

        contentArea.setPadding(new Insets(24));
        contentArea.getChildren().setAll(homeView);
        setCenter(contentArea);
    }

    private void loadOrCreateProfile() {
        try {
            Files.createDirectories(baseDir);
            Path profileFile = baseDir.resolve("profile.json");
            if (Files.exists(profileFile)) {
                activeProfile = gson.fromJson(Files.readString(profileFile), ClientProfile.class);
            } else {
                activeProfile = new ClientProfile();
                saveProfile();
            }
            Path sessionFile = baseDir.resolve("session.json");
            if (Files.exists(sessionFile)) {
                activeSession = gson.fromJson(Files.readString(sessionFile), AccountSession.class);
                if (activeSession != null) {
                    accountBadge.setText(activeSession.getUsername() + (activeSession.isMicrosoftAccount() ? " (MSA)" : ""));
                }
            }
        } catch (Exception e) {
            activeProfile = new ClientProfile();
        }
    }

    private void saveProfile() {
        try {
            Files.writeString(baseDir.resolve("profile.json"), gson.toJson(activeProfile));
        } catch (Exception ignored) {}
    }

    private void buildTopChrome() {
        HBox titleBar = new HBox(12);
        titleBar.setPadding(new Insets(10, 16, 10, 16));
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setStyle("-fx-background-color: #06080D; -fx-border-color: rgba(56,189,248,0.12); -fx-border-width: 0 0 1 0;");

        Label brand = new Label("NIVEA VISUAL");
        brand.setStyle("-fx-font-size: 14px; -fx-font-weight: 900; -fx-text-fill: #38BDF8; -fx-letter-spacing: 1.5px;");

        Label badge = new Label("v1.0.0 • MC 1.21.11");
        badge.setStyle("-fx-background-color: rgba(56,189,248,0.12); -fx-text-fill: #7DD3FC; -fx-padding: 3 8; -fx-background-radius: 6; -fx-font-size: 11px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button minBtn = new Button("—");
        minBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #94A3B8; -fx-cursor: hand;");
        minBtn.setOnAction(e -> stage.setIconified(true));

        Button closeBtn = new Button("✕");
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #F87171; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> Platform.exit());

        titleBar.getChildren().addAll(brand, badge, spacer, minBtn, closeBtn);

        titleBar.setOnMousePressed(e -> {
            dragOffsetX = e.getSceneX();
            dragOffsetY = e.getSceneY();
        });
        titleBar.setOnMouseDragged(e -> {
            stage.setX(e.getScreenX() - dragOffsetX);
            stage.setY(e.getScreenY() - dragOffsetY);
        });

        setTop(titleBar);
    }

    private void buildSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(20, 14, 20, 14));

        Button homeBtn = createNavButton("Home & Play", true);
        Button modsBtn = createNavButton("Mods & Packs", false);
        Button settingsBtn = createNavButton("JVM & Settings", false);
        Button logsBtn = createNavButton("Game Console", false);

        List<Button> navButtons = List.of(homeBtn, modsBtn, settingsBtn, logsBtn);

        homeBtn.setOnAction(e -> switchTab(homeBtn, navButtons, homeView));
        modsBtn.setOnAction(e -> switchTab(modsBtn, navButtons, modsView));
        settingsBtn.setOnAction(e -> switchTab(settingsBtn, navButtons, settingsView));
        logsBtn.setOnAction(e -> switchTab(logsBtn, navButtons, consoleView));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox accountCard = new VBox(8);
        accountCard.getStyleClass().add("glass-card");
        accountBadge.setStyle("-fx-font-weight: 700; -fx-text-fill: #E2E8F0;");

        Button loginBtn = new Button("Microsoft Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle("-fx-background-color: rgba(56,189,248,0.16); -fx-text-fill: #38BDF8; -fx-font-weight: 700; -fx-background-radius: 8; -fx-cursor: hand;");
        loginBtn.setOnAction(e -> triggerMicrosoftLogin());

        accountCard.getChildren().addAll(new Label("ACTIVE ACCOUNT"), accountBadge, loginBtn);
        sidebar.getChildren().addAll(homeBtn, modsBtn, settingsBtn, logsBtn, spacer, accountCard);
        setLeft(sidebar);
    }

    private Button createNavButton(String text, boolean active) {
        Button b = new Button(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.getStyleClass().add("nav-button");
        if (active) b.getStyleClass().add("nav-button-active");
        return b;
    }

    private void switchTab(Button selected, List<Button> all, javafx.scene.Node view) {
        all.forEach(b -> b.getStyleClass().remove("nav-button-active"));
        selected.getStyleClass().add("nav-button-active");
        contentArea.getChildren().setAll(view);
    }

    private void buildHomeView() {
        VBox heroCard = new VBox(12);
        heroCard.getStyleClass().add("glass-card");
        heroCard.setStyle("-fx-background-color: linear-gradient(to right, rgba(14, 116, 144, 0.28), rgba(15, 23, 42, 0.85)); -fx-background-radius: 14; -fx-border-color: rgba(56,189,248,0.35); -fx-border-radius: 14; -fx-padding: 24;");

        Label heroTitle = new Label("NIVEA VISUAL — 1.21.11 FABRIC EDITION");
        heroTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: 900; -fx-text-fill: #F8FAFC;");
        Label heroSub = new Label("Hardware-accelerated HUD rendering, custom 3D player cosmetics, low-latency frame pacing, and modular visual overlays.");
        heroSub.setWrapText(true);
        heroSub.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 13px;");

        HBox launchRow = new HBox(16);
        launchRow.setAlignment(Pos.CENTER_LEFT);
        playButton.getStyleClass().add("launch-btn");
        playButton.setOnAction(e -> startLaunchPipeline());

        VBox progressBox = new VBox(6);
        HBox.setHgrow(progressBox, Priority.ALWAYS);
        installProgress.setMaxWidth(Double.MAX_VALUE);
        installProgress.setPrefHeight(10);
        statusLabel.setStyle("-fx-text-fill: #7DD3FC; -fx-font-size: 12px;");
        progressBox.getChildren().addAll(statusLabel, installProgress);

        launchRow.getChildren().addAll(playButton, progressBox);
        heroCard.getChildren().addAll(heroTitle, heroSub, launchRow);

        HBox statsRow = new HBox(16);
        statsRow.getChildren().addAll(
                createInfoCard("TARGET VERSION", "Minecraft Java 1.21.11\nFabric Loader 0.16.10"),
                createInfoCard("MEMORY ALLOCATION", activeProfile.getAllocatedRamMb() + " MB Allocated\nG1GC Low-Pause Preset"),
                createInfoCard("CLIENT ENGINE", "OpenGL Core / Mixin 0.8.7\nCosmetics & HUD Ready")
        );

        homeView.getChildren().addAll(heroCard, statsRow);
    }

    private VBox createInfoCard(String title, String body) {
        VBox card = new VBox(8);
        card.getStyleClass().add("glass-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 11px; -fx-font-weight: 800; -fx-text-fill: #38BDF8;");
        Label b = new Label(body);
        b.setStyle("-fx-font-size: 13px; -fx-text-fill: #E2E8F0;");
        card.getChildren().addAll(t, b);
        return card;
    }

    private void buildSettingsView() {
        VBox card = new VBox(14);
        card.getStyleClass().add("glass-card");

        Label heading = new Label("RUNTIME & JVM CONFIGURATION");
        heading.setStyle("-fx-font-size: 15px; -fx-font-weight: 800; -fx-text-fill: #38BDF8;");

        Label ramLabel = new Label("Allocated RAM: " + activeProfile.getAllocatedRamMb() + " MB");
        Slider ramSlider = new Slider(1024, 16384, activeProfile.getAllocatedRamMb());
        ramSlider.setBlockIncrement(512);
        ramSlider.valueProperty().addListener((obs, oldV, newV) -> {
            int rounded = (newV.intValue() / 512) * 512;
            activeProfile.setAllocatedRamMb(rounded);
            ramLabel.setText("Allocated RAM: " + rounded + " MB");
            saveProfile();
        });

        TextField jvmField = new TextField(activeProfile.getJvmArguments());
        jvmField.textProperty().addListener((o, a, b) -> {
            activeProfile.setJvmArguments(b);
            saveProfile();
        });

        TextField dirField = new TextField(activeProfile.getGameDirectory() == null ? baseDir.resolve("instances").toString() : activeProfile.getGameDirectory());
        Button browseBtn = new Button("Browse");
        browseBtn.setOnAction(e -> {
            DirectoryChooser chooser = new DirectoryChooser();
            File chosen = chooser.showDialog(stage);
            if (chosen != null) {
                dirField.setText(chosen.getAbsolutePath());
                activeProfile.setGameDirectory(chosen.getAbsolutePath());
                saveProfile();
            }
        });
        HBox dirRow = new HBox(8, dirField, browseBtn);
        HBox.setHgrow(dirField, Priority.ALWAYS);

        card.getChildren().addAll(
                heading,
                ramLabel, ramSlider,
                new Label("JVM Arguments"), jvmField,
                new Label("Instance Game Directory"), dirRow
        );
        settingsView.getChildren().add(card);
    }

    private void buildModsView() {
        VBox card = new VBox(12);
        card.getStyleClass().add("glass-card");
        Label title = new Label("FABRIC MODS & RESOURCE PACKS");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: 800; -fx-text-fill: #38BDF8;");

        Label info = new Label("Place additional Fabric 1.21.11 mods (e.g., Fabric API, Sodium, Lithium) into the instance /mods folder.");
        info.setWrapText(true);
        info.setStyle("-fx-text-fill: #94A3B8;");

        Button openModsBtn = new Button("Open Instance Mods Folder");
        openModsBtn.setStyle("-fx-background-color: #0284C7; -fx-text-fill: white; -fx-font-weight: 700; -fx-background-radius: 8; -fx-cursor: hand;");
        openModsBtn.setOnAction(e -> {
            try {
                Path mods = baseDir.resolve("instances").resolve(activeProfile.getName().replaceAll("[^a-zA-Z0-9_-]", "_")).resolve("mods");
                Files.createDirectories(mods);
                Desktop.getDesktop().open(mods.toFile());
            } catch (Exception ex) {
                appendLog("[ERROR] Cannot open mods folder: " + ex.getMessage());
            }
        });

        card.getChildren().addAll(title, info, openModsBtn);
        modsView.getChildren().add(card);
    }

    private void buildConsoleView() {
        Label title = new Label("LIVE GAME & INSTALLER LOGS");
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: 800; -fx-text-fill: #38BDF8;");
        logConsole.getStyleClass().add("console-area");
        logConsole.setEditable(false);
        VBox.setVgrow(logConsole, Priority.ALWAYS);
        consoleView.getChildren().addAll(title, logConsole);
    }

    private void triggerMicrosoftLogin() {
        MicrosoftAuthService auth = new MicrosoftAuthService();
        auth.authenticateWithDeviceCode((code, url) -> Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Microsoft Authentication");
            alert.setHeaderText("Enter Code: " + code);
            alert.setContentText("Opening " + url + " in your browser. Enter the code above to link your Minecraft Java account.");
            alert.show();
            try { Desktop.getDesktop().browse(URI.create(url)); } catch (Exception ignored) {}
        })).thenAccept(session -> Platform.runLater(() -> {
            this.activeSession = session;
            this.accountBadge.setText(session.getUsername() + (session.isMicrosoftAccount() ? " (MSA)" : ""));
            try {
                Files.writeString(baseDir.resolve("session.json"), gson.toJson(session));
            } catch (Exception ignored) {}
        })).exceptionally(ex -> {
            Platform.runLater(() -> appendLog("[AUTH ERROR] " + ex.getMessage()));
            return null;
        });
    }

    private void startLaunchPipeline() {
        playButton.setDisable(true);
        installProgress.setProgress(-1);

        new Thread(() -> {
            try {
                VersionInstaller vanillaInstaller = new VersionInstaller();
                VersionInstaller.VanillaInstallResult vanilla = vanillaInstaller.installMinecraft(
                        activeProfile.getMinecraftVersion(),
                        baseDir,
                        (pct, msg) -> Platform.runLater(() -> {
                            installProgress.setProgress(pct);
                            statusLabel.setText(msg);
                            appendLog("[INSTALL] " + msg);
                        })
                );

                FabricInstaller fabricInstaller = new FabricInstaller();
                FabricInstaller.FabricProfileData fabric = fabricInstaller.installFabric(
                        activeProfile.getMinecraftVersion(),
                        activeProfile.getFabricLoaderVersion(),
                        baseDir.resolve("libraries"),
                        msg -> Platform.runLater(() -> {
                            statusLabel.setText(msg);
                            appendLog("[FABRIC] " + msg);
                        })
                );

                Platform.runLater(() -> {
                    installProgress.setProgress(1.0);
                    statusLabel.setText("Starting Minecraft 1.21.11...");
                });

                Path localBuiltJar = Paths.get("client", "build", "libs", "nivea-visual-client-1.0.0.jar");
                ProcessLauncher launcher = new ProcessLauncher();
                launcher.launch(
                        activeProfile,
                        activeSession,
                        baseDir,
                        vanilla,
                        fabric,
                        localBuiltJar,
                        line -> Platform.runLater(() -> appendLog(line)),
                        exitCode -> Platform.runLater(() -> {
                            playButton.setDisable(false);
                            statusLabel.setText("Session ended (Exit Code: " + exitCode + ")");
                        })
                );
            } catch (Exception e) {
                Platform.runLater(() -> {
                    playButton.setDisable(false);
                    installProgress.setProgress(0);
                    statusLabel.setText("Launch failed: " + e.getMessage());
                    appendLog("[FATAL] " + e.getMessage());
                });
            }
        }, "Nivea-Launch-Pipeline").start();
    }

    private void appendLog(String line) {
        logConsole.appendText(line + "\n");
    }
}
