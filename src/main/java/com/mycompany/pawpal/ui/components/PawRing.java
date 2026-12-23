package com.mycompany.pawpal.ui.components;

import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.*;

/** Circular progress ring with an optional paw in the middle. */
public final class PawRing extends StackPane {
    private final Arc arc;

    public PawRing(double size, double stroke, double progress) {
        this(size, stroke, progress, "#FF7AA8", "#B78BFF", true);
    }

    public PawRing(double size, double stroke, double progress, String c1, String c2, boolean paw) {
        double c = size / 2, r = (size - stroke) / 2;
        Circle track = new Circle(c, c, r);
        track.setFill(Color.TRANSPARENT);
        track.setStroke(Color.web("#FFE3F0"));
        track.setStrokeWidth(stroke);

        arc = new Arc(c, c, r, r, 90, 0);
        arc.setType(ArcType.OPEN);
        arc.setFill(Color.TRANSPARENT);
        arc.setStrokeWidth(stroke);
        arc.setStrokeLineCap(StrokeLineCap.ROUND);
        arc.setStroke(new LinearGradient(0, 1, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(c1)), new Stop(1, Color.web(c2))));

        Pane p = new Pane(track, arc);
        p.setMinSize(size, size);
        p.setPrefSize(size, size);
        p.setMaxSize(size, size);
        getChildren().add(p);
        if (paw) getChildren().add(Ui.paw(size * 0.2, "#FF9CC0"));
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);
        setProgress(progress);
    }

    public void setProgress(double p) {
        p = Math.max(0, Math.min(1, p));
        arc.setVisible(p > 0);
        arc.setLength(-p * 359.9);
    }
}
