package com.mycompany.pawpal.ui.components;

import com.mycompany.pawpal.data.SampleData.Species;
import com.mycompany.pawpal.util.Icons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.transform.Scale;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** Small factory methods for the reusable UI pieces (StatTile, chips, hero, header, ...). */
public final class Ui {
    private Ui() {}

    // ---------- basics ----------
    public static Label label(String text, String... classes) {
        Label l = new Label(text);
        l.getStyleClass().addAll(classes);
        return l;
    }
    public static Label wrap(String text, String... classes) {
        Label l = label(text, classes);
        l.setWrapText(true);
        return l;
    }
    public static Label chip(String text, String variant) { return label(text, "chip", "chip-" + variant); }

    public static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }
    public static Button button(String text, String style, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add(style);
        b.setOnAction(e -> action.run());
        return b;
    }
    public static Node emptyState(String msg) { return wrap(msg, "empty"); }

    public static HBox sectionTitle(String text, String icon) {
        HBox h = new HBox(8, Icons.of(icon, 18, "icon-pink"), label(text, "section-title"));
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    // ---------- drawings ----------
    public static Node paw(double size, String color) {
        Color c = Color.web(color);
        Ellipse pad = new Ellipse(10, 13.5, 5.8, 4.8);
        Ellipse t1 = new Ellipse(3.4, 9, 2.1, 2.8); t1.setRotate(-20);
        Ellipse t2 = new Ellipse(7.3, 4.6, 2.1, 3.0);
        Ellipse t3 = new Ellipse(12.7, 4.6, 2.1, 3.0);
        Ellipse t4 = new Ellipse(16.6, 9, 2.1, 2.8); t4.setRotate(20);
        for (Ellipse e : new Ellipse[]{pad, t1, t2, t3, t4}) e.setFill(c);
        Group g = new Group(pad, t1, t2, t3, t4);
        g.getTransforms().add(new Scale(size / 20, size / 20, 0, 0));
        return g;
    }

    public static Node sparkle(double size, String color) {
        Polygon p = new Polygon(0, -10, 2.6, -2.6, 10, 0, 2.6, 2.6, 0, 10, -2.6, 2.6, -10, 0, -2.6, -2.6);
        p.setFill(Color.web(color));
        Group g = new Group(p);
        g.setScaleX(size / 20);
        g.setScaleY(size / 20);
        return g;
    }

    /** decorative paws + sparkles for hero cards */
    public static Node decor() {
        Pane p = new Pane();
        Node a = paw(34, "#FF8FB8"); a.setLayoutX(30); a.setLayoutY(6); a.setRotate(-14);
        Node b = paw(20, "#FF8FB8"); b.setLayoutX(84); b.setLayoutY(52); b.setRotate(14);
        Node s = sparkle(40, "#FFC857"); s.setLayoutX(130); s.setLayoutY(34);
        Node s2 = sparkle(16, "#C9A8FF"); s2.setLayoutX(110); s2.setLayoutY(84);
        p.getChildren().addAll(a, b, s, s2);
        p.setPrefSize(160, 110);
        p.setMaxSize(160, 110);
        p.setMouseTransparent(true);
        return p;
    }

    public static StackPane avatar(String initials, int colorIdx, double size) {
        StackPane s = new StackPane(label(initials, "avatar-text"));
        s.getStyleClass().addAll("avatar", "avatar-" + (colorIdx % 5));
        s.setMinSize(size, size);
        s.setPrefSize(size, size);
        s.setMaxSize(size, size);
        return s;
    }
    public static StackPane petTile(Species sp, double size) {
        StackPane s = new StackPane(new PetAvatar(sp, size * 0.8));     // CURRENT: drawn avatar

        // ---- OPTION B: real photos. To try it, delete the line above and un-comment these 5 lines ----
        // String file = switch (sp) { case DOG -> "dog"; case CAT -> "cat"; case BUNNY -> "bunny"; };
        // javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(new javafx.scene.image.Image(Ui.class.getResourceAsStream("/images/" + file + ".jpg")));
        // iv.setFitWidth(size * 0.9); iv.setFitHeight(size * 0.9); iv.setPreserveRatio(false);
        // iv.setClip(new Circle(size * 0.45, size * 0.45, size * 0.45));
        // StackPane s = new StackPane(iv);

        s.getStyleClass().add("pet-tile");
        s.setMinSize(size, size);
        s.setPrefSize(size, size);
        s.setMaxSize(size, size);
        return s;
    }
    public static StackPane iconTile(String path) {
        StackPane s = new StackPane(Icons.of(path, 20, "icon-pink"));
        s.getStyleClass().add("icon-tile");
        s.setMinSize(42, 42);
        s.setPrefSize(42, 42);
        s.setMaxSize(42, 42);
        return s;
    }

    // ---------- stat tile / mini ring ----------
    public static VBox statTile(String label, String value) {
        VBox v = new VBox(2, label(label, "stat-label"), label(value, "stat-value"));
        v.getStyleClass().add("stat-tile");
        v.setPrefWidth(150);
        return v;
    }
    public static FlowPane tiles(Node... kids) {
        FlowPane f = new FlowPane(12, 12, kids);
        return f;
    }
    public static VBox miniRing(double progress, String color, String value, String caption) {
        PawRing r = new PawRing(46, 7, progress, color, color, false);
        VBox v = new VBox(3, r, label(value, "ring-val"), label(caption, "ring-cap"));
        v.setAlignment(Pos.CENTER);
        return v;
    }

    // ---------- hero ----------
    public static StackPane hero(Node content, Node art) {
        StackPane h = new StackPane(content);
        h.getStyleClass().add("hero");
        StackPane.setAlignment(content, Pos.TOP_LEFT);
        if (art != null) {
            art.setMouseTransparent(true);
            StackPane.setAlignment(art, Pos.CENTER_RIGHT);
            StackPane.setMargin(art, new Insets(0, 10, 0, 0));
            h.getChildren().add(0, art);
            h.widthProperty().addListener((o, a, w) -> {
                boolean show = w.doubleValue() >= 760;
                art.setVisible(show);
                art.setManaged(show);
            });
        }
        return h;
    }

    // ---------- header (title + search pill + bell) ----------
    public static HBox header(String title, String sub, TextField search) {
        HBox h = new HBox(12);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("page-header");
        VBox t = new VBox(2, label(title, "page-title"), label(sub, "page-sub"));
        h.getChildren().addAll(t, spacer());

        if (search != null) {
            search.getStyleClass().add("search-pill");
            search.setPrefWidth(300);
            Node ic = Icons.of(Icons.SEARCH, 16, "icon-pink");
            StackPane.setAlignment(ic, Pos.CENTER_LEFT);
            StackPane.setMargin(ic, new Insets(0, 0, 0, 16));
            final StackPane sw = new StackPane(search, ic);
            sw.setMaxWidth(300);
            h.getChildren().add(sw);
            h.widthProperty().addListener((o, a, w) -> {
                boolean show = w.doubleValue() > 640;
                sw.setVisible(show);
                sw.setManaged(show);
            });
        }

        Button bell = new Button();
        bell.setGraphic(Icons.of(Icons.BELL, 18, "icon-pink"));
        bell.getStyleClass().add("icon-btn");
        bell.setOnAction(e -> Toast.show("You're all caught up"));
        Circle dot = new Circle(4.5, Color.web("#E11D48"));
        dot.setMouseTransparent(true);
        StackPane.setAlignment(dot, Pos.TOP_RIGHT);
        StackPane.setMargin(dot, new Insets(9, 11, 0, 0));
        h.getChildren().add(new StackPane(bell, dot));

        Button msg = new Button();
        msg.setGraphic(Icons.of(Icons.MSG, 18, "icon-pink"));
        msg.getStyleClass().add("icon-btn");
        msg.setOnAction(e -> Toast.show("Messages are coming soon"));
        h.getChildren().add(msg);
        return h;
    }

    // ---------- segmented tabs ----------
    public static HBox segmented(String[] names, String[] icons, int selected, IntConsumer onSelect) {
        HBox seg = new HBox(6);
        seg.getStyleClass().add("seg");
        seg.setMaxWidth(Region.USE_PREF_SIZE);
        List<Button> bs = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            Button b = new Button(names[i]);
            if (icons != null) b.setGraphic(Icons.of(icons[i], 16, "icon-pink"));
            b.getStyleClass().add("seg-btn");
            if (i == selected) b.getStyleClass().add("selected");
            b.setOnAction(e -> {
                for (Button o : bs) o.getStyleClass().remove("selected");
                b.getStyleClass().add("selected");
                onSelect.accept(idx);
            });
            bs.add(b);
        }
        seg.getChildren().addAll(bs);
        return seg;
    }

    public static ScrollPane hscroll(Node n) {
        ScrollPane sp = new ScrollPane(n);
        sp.setFitToHeight(true);
        sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.getStyleClass().add("transparent-scroll");
        return sp;
    }

    // ---------- two columns on wide screens, stacked on narrow ----------
    /** aW / bW: fixed width for a / b, or -1 to let that side grow. */
    public static Node responsive(Node a, Node b, double aW, double bW, double threshold, double gap) {
        StackPane holder = new StackPane();
        holder.setAlignment(Pos.TOP_LEFT);
        final Boolean[] wide = {null};
        holder.widthProperty().addListener((o, old, w) -> {
            boolean isWide = w.doubleValue() >= threshold;
            if (wide[0] != null && wide[0] == isWide) return;
            wide[0] = isWide;
            holder.getChildren().clear();
            if (isWide) {
                HBox h = new HBox(gap);
                h.setAlignment(Pos.TOP_LEFT);
                fix(a, aW);
                fix(b, bW);
                HBox.setHgrow(a, aW > 0 ? Priority.NEVER : Priority.ALWAYS);
                HBox.setHgrow(b, bW > 0 ? Priority.NEVER : Priority.ALWAYS);
                h.getChildren().addAll(a, b);
                holder.getChildren().add(h);
            } else {
                VBox v = new VBox(gap);
                fix(a, -1);
                fix(b, -1);
                v.getChildren().addAll(a, b);
                holder.getChildren().add(v);
            }
        });
        return holder;
    }

    private static void fix(Node n, double w) {
        if (!(n instanceof Region r)) return;
        if (w > 0) {
            r.setMinWidth(w);
            r.setPrefWidth(w);
            r.setMaxWidth(w);
        } else {
            r.setMinWidth(0);
            r.setPrefWidth(Region.USE_COMPUTED_SIZE);
            r.setMaxWidth(Double.MAX_VALUE);
        }
    }

    // ---------- login / signup right-hand art ----------
    public static Node authArt(Species sp, String headline, String sub) {
        Circle glow = new Circle(125, Color.web("#FFFFFF", 0.55));
        StackPane pet = new StackPane(glow, new PetAvatar(sp, 180));
        Node s1 = sparkle(34, "#FFC857"); s1.setTranslateX(115); s1.setTranslateY(-105);
        Node s2 = sparkle(16, "#C9A8FF"); s2.setTranslateX(-120); s2.setTranslateY(-60);
        Node p1 = paw(26, "#FF8FB8"); p1.setTranslateX(-95); p1.setTranslateY(105);
        StackPane stack = new StackPane(pet, s1, s2, p1);
        stack.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        VBox v = new VBox(18, stack, label(headline, "art-title"), wrap(sub, "art-sub"));
        v.setAlignment(Pos.CENTER);
        v.setPadding(new Insets(30));
        return v;
    }
}
