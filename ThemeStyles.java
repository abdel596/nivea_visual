package com.niveavisual.launcher.ui;

public final class ThemeStyles {
    private ThemeStyles() {}

    public static final String STYLESHEET = """
        .root {
            -fx-background-color: #080B10;
            -fx-font-family: "Segoe UI", "Inter", system-ui, sans-serif;
            -fx-text-fill: #F1F5F9;
        }
        .sidebar {
            -fx-background-color: linear-gradient(to bottom, #0D121A, #090D14);
            -fx-border-color: rgba(56, 189, 248, 0.14);
            -fx-border-width: 0 1 0 0;
        }
        .nav-button {
            -fx-background-color: transparent;
            -fx-text-fill: #94A3B8;
            -fx-font-size: 13px;
            -fx-font-weight: 600;
            -fx-alignment: CENTER_LEFT;
            -fx-padding: 11 16 11 16;
            -fx-background-radius: 10;
            -fx-cursor: hand;
        }
        .nav-button:hover {
            -fx-background-color: rgba(56, 189, 248, 0.08);
            -fx-text-fill: #E2E8F0;
        }
        .nav-button-active {
            -fx-background-color: linear-gradient(to right, rgba(56, 189, 248, 0.20), rgba(34, 211, 238, 0.06));
            -fx-text-fill: #38BDF8;
            -fx-border-color: rgba(56, 189, 248, 0.45);
            -fx-border-width: 0 0 0 3;
            -fx-border-radius: 10;
        }
        .glass-card {
            -fx-background-color: rgba(17, 24, 39, 0.78);
            -fx-background-radius: 14;
            -fx-border-color: rgba(148, 163, 184, 0.12);
            -fx-border-radius: 14;
            -fx-border-width: 1;
            -fx-padding: 18;
        }
        .launch-btn {
            -fx-background-color: linear-gradient(to right, #0284C7, #06B6D4);
            -fx-text-fill: #FFFFFF;
            -fx-font-size: 16px;
            -fx-font-weight: 800;
            -fx-padding: 14 38 14 38;
            -fx-background-radius: 12;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(34, 211, 238, 0.45), 18, 0.2, 0, 0);
        }
        .launch-btn:hover {
            -fx-background-color: linear-gradient(to right, #0EA5E9, #22D3EE);
        }
        .launch-btn:disabled {
            -fx-opacity: 0.55;
        }
        .console-area {
            -fx-control-inner-background: #06080C;
            -fx-text-fill: #CBD5E1;
            -fx-font-family: "JetBrains Mono", "Consolas", monospace;
            -fx-font-size: 11.5px;
            -fx-border-color: rgba(56, 189, 248, 0.2);
            -fx-border-radius: 8;
        }
        .text-field, .combo-box {
            -fx-background-color: #0F172A;
            -fx-text-fill: #F8FAFC;
            -fx-border-color: rgba(148, 163, 184, 0.22);
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 7 10 7 10;
        }
        .progress-bar > .track {
            -fx-background-color: #0F172A;
            -fx-background-radius: 6;
        }
        .progress-bar > .bar {
            -fx-background-color: linear-gradient(to right, #0284C7, #22D3EE);
            -fx-background-radius: 6;
        }
    """;
}
