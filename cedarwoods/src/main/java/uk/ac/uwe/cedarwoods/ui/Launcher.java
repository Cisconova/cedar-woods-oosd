package uk.ac.uwe.cedarwoods.ui;

/**
 * Plain main class so the app can be run straight from an IDE without
 * module-path settings (avoids "JavaFX runtime components are missing").
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        CedarWoodsApp.main(args);
    }
}
