package com.mycompany.pawpal.ui.components;

import com.mycompany.pawpal.data.SampleData.Species;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.transform.Scale;

/** Drawn pet face (no images). Designed on a 100x100 grid and scaled. */
public class PetAvatar extends Pane {

    public PetAvatar(Species sp, double size) {
        Group g = new Group();
        switch (sp) {
            case DOG -> dog(g);
            case CAT -> cat(g);
            case BUNNY -> bunny(g);
        }
        g.getTransforms().add(new Scale(size / 100, size / 100, 0, 0));
        getChildren().add(g);
        setMinSize(size, size);
        setPrefSize(size, size);
        setMaxSize(size, size);
    }

    private static Ellipse oval(double cx, double cy, double rx, double ry, String c, double rot) {
        Ellipse e = new Ellipse(cx, cy, rx, ry);
        e.setFill(Color.web(c));
        e.setRotate(rot);
        return e;
    }
    private static Circle dot(double cx, double cy, double r, String c) {
        return new Circle(cx, cy, r, Color.web(c));
    }
    private static Circle cheek(double cx, double cy, double r) {
        Circle c = dot(cx, cy, r, "#FF8FA8");
        c.setOpacity(0.7);
        return c;
    }
    private static Line whisker(double x1, double y1, double x2, double y2) {
        Line l = new Line(x1, y1, x2, y2);
        l.setStroke(Color.web("#8A8FB0"));
        l.setStrokeWidth(1.4);
        l.setStrokeLineCap(StrokeLineCap.ROUND);
        return l;
    }
    private static Arc smile(double cx, double cy, double r) {
        Arc a = new Arc(cx, cy, r, r * 0.8, 200, 140);
        a.setType(ArcType.OPEN);
        a.setFill(Color.TRANSPARENT);
        a.setStroke(Color.web("#2A1830"));
        a.setStrokeWidth(2);
        a.setStrokeLineCap(StrokeLineCap.ROUND);
        return a;
    }

    private static void dog(Group g) {
        g.getChildren().addAll(
                oval(20, 45, 11, 21, "#D9964A", 18), oval(80, 45, 11, 21, "#D9964A", -18),
                dot(50, 54, 31, "#F2C078"),
                cheek(32, 63, 6), cheek(68, 63, 6),
                dot(39, 50, 3.2, "#2A1830"), dot(61, 50, 3.2, "#2A1830"),
                oval(50, 59, 5.5, 4.2, "#2A1830", 0), smile(50, 62, 8));
    }

    private static void cat(Group g) {
        Polygon l = new Polygon(20, 14, 42, 32, 18, 48);
        Polygon r = new Polygon(80, 14, 58, 32, 82, 48);
        l.setFill(Color.web("#A9B0E6"));
        r.setFill(Color.web("#A9B0E6"));
        g.getChildren().addAll(l, r,
                dot(50, 56, 31, "#CBD0F2"),
                dot(39, 52, 3.2, "#2A1830"), dot(61, 52, 3.2, "#2A1830"),
                dot(50, 61, 3, "#E58AA6"), smile(50, 63, 6),
                whisker(24, 60, 6, 56), whisker(24, 65, 6, 67),
                whisker(76, 60, 94, 56), whisker(76, 65, 94, 67));
    }

    private static void bunny(Group g) {
        Circle head = dot(50, 62, 27, "#FFF4F8");
        head.setStroke(Color.web("#F3C3D3"));
        head.setStrokeWidth(1.5);
        g.getChildren().addAll(
                oval(36, 24, 9, 24, "#F6C6D6", -6), oval(64, 24, 9, 24, "#F6C6D6", 6),
                oval(36, 26, 4.5, 17, "#FFE6EE", -6), oval(64, 26, 4.5, 17, "#FFE6EE", 6),
                head, cheek(36, 70, 5), cheek(64, 70, 5),
                dot(41, 60, 3, "#2A1830"), dot(59, 60, 3, "#2A1830"),
                dot(50, 67, 2.8, "#E58AA6"), smile(50, 69, 5));
    }
}
