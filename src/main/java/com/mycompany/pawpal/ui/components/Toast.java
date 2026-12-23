package com.mycompany.pawpal.ui.components;

import com.mycompany.pawpal.util.Navigator;
import javafx.animation.PauseTransition;
import javafx.scene.control.Label;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;

public final class Toast {
    private Toast() {}

    public static void show(String msg) { pop(msg, "#1F2437"); }
    public static void error(String msg) { pop(msg, "#A3124F"); }

    private static void pop(String msg, String bg) {
        Stage s = Navigator.stage();
        if (s == null) return;
        Label l = new Label(msg);
        l.setWrapText(true);
        double w = Math.max(160, Math.min(s.getWidth() - 40, msg.length() * 8.5 + 60));
        l.setMaxWidth(w);
        l.setStyle("-fx-background-color:" + bg + ";-fx-text-fill:white;-fx-font-weight:bold;-fx-font-size:14px;"
                + "-fx-padding:12 22;-fx-background-radius:24;"
                + "-fx-effect:dropshadow(gaussian,rgba(0,0,0,.25),16,0,0,4);");
        Popup p = new Popup();
        p.getContent().add(l);
        p.show(s, s.getX() + (s.getWidth() - w) / 2, s.getY() + s.getHeight() - 130);
        PauseTransition t = new PauseTransition(Duration.seconds(2.6));
        t.setOnFinished(e -> p.hide());
        t.play();
    }
}
