package com.mycompany.pawpal.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.function.Consumer;

public final class Navigator {
    private static Stage stage;
    private static Scene scene;
    private static Consumer<String> shellNav;

    private Navigator() {}

    public static void init(Stage s, Scene sc) { stage = s; scene = sc; }
    public static Stage stage() { return stage; }

    /** name = fxml file name without extension, e.g. "login" */
    public static void show(String name) {
        try {
            Parent p = FXMLLoader.load(Navigator.class.getResource("/fxml/" + name + ".fxml"));
            scene.setRoot(p);
        } catch (IOException e) {
            throw new RuntimeException("Cannot load " + name, e);
        }
    }

    /** The shell registers itself here so any page can switch the inner page (e.g. go("book")). */
    public static void setShellNav(Consumer<String> c) { shellNav = c; }
    public static void go(String key) { if (shellNav != null) shellNav.accept(key); }
}
