package com.mycompany.pawpal;

import com.mycompany.pawpal.util.Navigator;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.net.URL;

public class PawPalApp extends Application {

    @Override
    public void start(Stage stage) {
        for (String f : new String[]{"Regular", "Medium", "SemiBold", "Bold"}) {
            URL u = getClass().getResource("/fonts/Outfit-" + f + ".ttf");
            if (u != null) Font.loadFont(u.toExternalForm(), 14);
        }
        Scene scene = new Scene(new StackPane(), 1360, 900);
        scene.getStylesheets().add(getClass().getResource("/css/pawpal.css").toExternalForm());
        stage.setTitle("PawPal");
        stage.setScene(scene);
        stage.setMinWidth(360);   // small enough to reach compact (mobile) mode
        stage.setMinHeight(600);
        Navigator.init(stage, scene);
        Navigator.show("landing");
        stage.show();
    }
}
