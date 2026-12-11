package com.niveavisual.launcher;

import com.niveavisual.launcher.ui.LauncherDashboard;
import com.niveavisual.launcher.ui.ThemeStyles;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class NiveaLauncherApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.initStyle(StageStyle.UNDECORATED);
        primaryStage.setTitle("NIVEA VISUAL Launcher");

        LauncherDashboard root = new LauncherDashboard(primaryStage);
        Scene scene = new Scene(root, 1080, 680);
        scene.setFill(Color.web("#080B10"));
        scene.getStylesheets().add("data:text/css," + ThemeStyles.STYLESHEET.replace("\n", ""));

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
