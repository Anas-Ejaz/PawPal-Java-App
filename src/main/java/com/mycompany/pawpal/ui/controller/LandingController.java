package com.mycompany.pawpal.ui.controller;

import com.mycompany.pawpal.data.SampleData.Species;
import com.mycompany.pawpal.ui.components.PawRing;
import com.mycompany.pawpal.ui.components.PetAvatar;
import com.mycompany.pawpal.ui.components.Ui;
import com.mycompany.pawpal.util.Navigator;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;

public class LandingController {
    @FXML private StackPane root, art, logoTile;

    @FXML
    private void initialize() {
        logoTile.getChildren().add(Ui.paw(22, "#FFFFFF"));
        buildArt();
        root.widthProperty().addListener((o, a, w) -> {
            boolean show = w.doubleValue() >= 900;
            art.setVisible(show);
            art.setManaged(show);
        });
    }

    @FXML private void onSignup() { Navigator.show("signup"); }
    @FXML private void onLogin() { Navigator.show("login"); }

    private void buildArt() {
        Circle blob = new Circle(215);
        blob.setFill(new RadialGradient(0, 0, 0.5, 0.35, 0.9, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#FFFFFF")), new Stop(0.55, Color.web("#FFD3E5")), new Stop(1, Color.web("#DCCBFF"))));

        Ellipse orbit = new Ellipse(250, 62);
        orbit.setFill(Color.TRANSPARENT);
        orbit.setStroke(Color.web("#F06BA0"));
        orbit.setStrokeWidth(2);
        orbit.getStrokeDashArray().addAll(7.0, 9.0);
        orbit.setTranslateY(150);

        PetAvatar dog = new PetAvatar(Species.DOG, 260);
        dog.setTranslateY(-5);

        StackPane c1 = floatCard(new PetAvatar(Species.CAT, 44), "Luna", "Checkup booked");
        c1.setTranslateX(-165); c1.setTranslateY(-215);

        VBox ringText = new VBox(0, Ui.label("72%", "row-title"), Ui.label("Daily goal", "muted-sm"));
        StackPane c2 = floatCard(new PawRing(54, 7, 0.72), ringText);
        c2.setTranslateX(175); c2.setTranslateY(-120);

        StackPane c3 = floatCard(new PetAvatar(Species.BUNNY, 44), "Coco", "Next free: 9:00 AM");
        c3.setTranslateX(-175); c3.setTranslateY(190);

        VBox apptText = new VBox(2, Ui.label("Dr. Chloe · 10:00 AM", "row-title"));
        StackPane c4 = floatCard(Ui.chip("Approved", "green"), apptText);
        c4.setTranslateX(150); c4.setTranslateY(235);

        Node s1 = Ui.sparkle(38, "#FFC857"); s1.setTranslateX(120); s1.setTranslateY(-225);
        Node s2 = Ui.sparkle(16, "#C9A8FF"); s2.setTranslateX(-230); s2.setTranslateY(-60);
        Node p1 = Ui.paw(34, "#FF8FB8"); p1.setTranslateX(205); p1.setTranslateY(90); p1.setRotate(18);
        Node p2 = Ui.paw(22, "#FF8FB8"); p2.setTranslateX(-215); p2.setTranslateY(70); p2.setRotate(-18);

        art.getChildren().addAll(blob, orbit, dog, c1, c2, c3, c4, s1, s2, p1, p2);
    }

    private StackPane floatCard(Node left, String title, String sub) {
        return floatCard(left, new VBox(0, Ui.label(title, "row-title"), Ui.label(sub, "muted-sm")));
    }

    private StackPane floatCard(Node left, Node right) {
        HBox h = new HBox(10, left, right);
        h.setAlignment(Pos.CENTER_LEFT);
        StackPane p = new StackPane(h);
        p.getStyleClass().add("float-card");
        p.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return p;
    }
}
