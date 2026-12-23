package com.mycompany.pawpal.ui.controller;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.components.Ui;
import com.mycompany.pawpal.ui.pages.AdminPage;
import com.mycompany.pawpal.ui.pages.DoctorPage;
import com.mycompany.pawpal.ui.pages.ExtraPages;
import com.mycompany.pawpal.ui.pages.OwnerPage;
import com.mycompany.pawpal.ui.pages.SimplePages;
import com.mycompany.pawpal.util.Icons;
import com.mycompany.pawpal.util.Navigator;
import com.mycompany.pawpal.util.Session;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;

import java.util.List;
import java.util.function.IntSupplier;

public class ShellController {

    private record Nav(String label, String icon, String key, IntSupplier badge) {}

    @FXML private StackPane root, logoTile;
    @FXML private BorderPane shell;
    @FXML private VBox sidebar, navBox, profileBox;
    @FXML private ScrollPane scroll;
    @FXML private HBox bottomNav;
    @FXML private Label roleLabel;
    @FXML private Button logoutBtn;

    private List<Nav> navs, bottom;
    private String current = "home";
    private Boolean compact;
    private final Rectangle clip = new Rectangle();

    @FXML
    private void initialize() {
        Role role = Session.role();
        logoTile.getChildren().add(Ui.paw(22, "#FFFFFF"));
        logoutBtn.setGraphic(Icons.of(Icons.LOGOUT, 18, "icon-pink"));
        roleLabel.setText(switch (role) {
            case OWNER -> "PET PARENT";
            case DOCTOR -> "DOCTOR PORTAL";
            case ADMIN -> "ADMIN CONSOLE";
        });
        navs = navsFor(role);
        bottom = bottomFor(role);

        clip.widthProperty().bind(shell.widthProperty());
        clip.heightProperty().bind(shell.heightProperty());
        clip.setArcWidth(56);
        clip.setArcHeight(56);
        shell.setClip(clip);
        BorderPane.setMargin(bottomNav, new Insets(0, 14, 14, 14));

        Navigator.setShellNav(this::go);
        root.widthProperty().addListener((o, a, w) -> applyMode(w.doubleValue()));
        show("home", false);
    }

    // ---------- responsive mode ----------
    private void applyMode(double w) {
        if (w <= 0) return;
        boolean c = w < 700;
        if (compact != null && compact == c) return;
        compact = c;
        sidebar.setVisible(!c);
        sidebar.setManaged(!c);
        bottomNav.setVisible(c);
        bottomNav.setManaged(c);
        clip.setArcWidth(c ? 0 : 56);
        clip.setArcHeight(c ? 0 : 56);
        root.getStyleClass().remove("compact");
        if (c) root.getStyleClass().add("compact");
    }

    // ---------- navigation ----------
    private void go(String key) { show(key, false); }
    private void reload() { show(current, true); }

    private void show(String key, boolean keepScroll) {
        double v = scroll.getVvalue();
        current = key;
        scroll.setContent(page(key));
        buildSidebar();
        buildBottom();
        if (keepScroll) Platform.runLater(() -> scroll.setVvalue(v));
        else scroll.setVvalue(0);
    }

    private Node page(String key) {
        Runnable r = this::reload;
        if (Session.role() == Role.OWNER && SampleData.petsOf(Session.name()).isEmpty() && (key.equals("home") || key.equals("book") || key.equals("petprofile")))
            return SimplePages.pets(this::go);   // no pets yet -> show My Pets so they can add one
        return switch (Session.role()) {
            case OWNER -> switch (key) {
                case "home" -> new OwnerPage(r).build();
                case "book" -> new OwnerPage(r).buildBooking();
                case "pets" -> SimplePages.pets(this::go);
                case "appts" -> SimplePages.ownerAppointments();
                case "notes" -> SimplePages.notes();
                case "msgs" -> ExtraPages.messages();
                case "petprofile" -> ExtraPages.petProfile();
                case "settings" -> ExtraPages.settings();
                case "help" -> ExtraPages.help();
                default -> new OwnerPage(r).build();
            };
            case DOCTOR -> switch (key) {
                case "home" -> new DoctorPage(r).build();
                case "requests" -> new DoctorPage(r).buildRequests();
                case "appts" -> new DoctorPage(r).buildSchedule();
                case "patients" -> SimplePages.doctorPatients();
                case "notes" -> SimplePages.notes();
                case "msgs" -> ExtraPages.messages();
                default -> new DoctorPage(r).build();
            };
            case ADMIN -> switch (key) {
                case "home" -> new AdminPage(r).build(0);
                case "doctors" -> new AdminPage(r).build(0);
                case "patients" -> new AdminPage(r).build(1);
                case "grid" -> new AdminPage(r).build(2);
                case "owners" -> SimplePages.owners();
                default -> SimplePages.reports();
            };
        };
    }

    // ---------- sidebar ----------
    private void buildSidebar() {
        navBox.getChildren().clear();
        for (Nav n : navs) {
            Button b = new Button();
            b.getStyleClass().add("nav-item");
            if (n.key().equals(current)) b.getStyleClass().add("active");
            b.setMaxWidth(Double.MAX_VALUE);
            HBox g = new HBox(12, Icons.of(n.icon(), 20), Ui.label(n.label(), "nav-text"));
            g.setAlignment(Pos.CENTER_LEFT);
            int c = n.badge() == null ? 0 : n.badge().getAsInt();
            if (c > 0) g.getChildren().addAll(Ui.spacer(), Ui.label(String.valueOf(c), "badge"));
            g.prefWidthProperty().bind(b.widthProperty().subtract(34));
            b.setGraphic(g);
            b.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            b.setOnAction(e -> go(n.key()));
            navBox.getChildren().add(b);
        }

        profileBox.getChildren().clear();
        HBox me = new HBox(10, Ui.avatar(Session.initials(), 0, 38),
                new VBox(0, Ui.label(Session.name(), "profile-name"), Ui.label(Session.subtitle(), "profile-sub")));
        me.setAlignment(Pos.CENTER_LEFT);
        VBox card = new VBox(8, me);
        card.getStyleClass().add("profile-card");
        if (Session.role() == Role.OWNER) {
            Button s = new Button("Settings");
            Button h = new Button("Help & Support");
            s.setOnAction(e -> go("settings"));
            h.setOnAction(e -> go("help"));
            for (Button x : new Button[]{s, h}) {
                x.getStyleClass().add("profile-link");
                x.setMaxWidth(Double.MAX_VALUE);
            }
            card.getChildren().addAll(s, h);
        }
        profileBox.getChildren().add(card);
    }

    // ---------- compact bottom nav (floating, rounded, bordered) ----------
    private void buildBottom() {
        bottomNav.getChildren().clear();
        for (Nav n : bottom) bottomNav.getChildren().add(bottomItem(n.label(), n.icon(), n.key().equals(current), () -> go(n.key())));
        bottomNav.getChildren().add(bottomItem("Log out", Icons.LOGOUT, false, this::onLogout));
    }

    private Button bottomItem(String text, String icon, boolean active, Runnable action) {
        Button b = new Button();
        b.getStyleClass().add("bottom-item");
        if (active) b.getStyleClass().add("active");
        VBox g = new VBox(3, Icons.of(icon, 22), Ui.label(text, "bottom-text"));
        g.setAlignment(Pos.CENTER);
        b.setGraphic(g);
        b.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        HBox.setHgrow(b, Priority.ALWAYS);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> action.run());
        return b;
    }

    @FXML
    private void onLogout() {
        Navigator.setShellNav(null);
        Session.logout();
        Navigator.show("landing");
    }

    // ---------- nav definitions ----------
    private static List<Nav> navsFor(Role r) {
        return switch (r) {
            case OWNER -> List.of(
                    new Nav("Dashboard", Icons.HOME, "home", null),
                    new Nav("My Pets", Icons.HEART, "pets", () -> SampleData.petsOf(Session.name()).size()),
                    new Nav("Find Doctors", Icons.PIN, "book", null),
                    new Nav("Appointments", Icons.CAL, "appts", () -> SampleData.upcomingOf(Session.name()).size()),
                    new Nav("Doctor Notes", Icons.FILE, "notes", () -> SampleData.notesFor(Session.name()).size()),
                    new Nav("Messages", Icons.MSG, "msgs", null));
            case DOCTOR -> List.of(
                    new Nav("Dashboard", Icons.HOME, "home", null),
                    new Nav("Requests", Icons.CLOCK, "requests", () -> SampleData.pendingFor(SampleData.currentDoctor()).size()),
                    new Nav("Appointments", Icons.CAL, "appts", () -> SampleData.approvedFor(SampleData.currentDoctor()).size()),
                    new Nav("Pet Patients", Icons.HEART, "patients", null),
                    new Nav("Visit Notes", Icons.FILE, "notes", null),
                    new Nav("Messages", Icons.MSG, "msgs", null));
            case ADMIN -> List.of(
                    new Nav("Dashboard", Icons.HOME, "home", null),
                    new Nav("Doctors", Icons.SHIELD, "doctors", () -> SampleData.DOCTORS.size()),
                    new Nav("Pet Patients", Icons.HEART, "patients", () -> SampleData.PETS.size()),
                    new Nav("Appointments", Icons.CAL, "grid", null),
                    new Nav("Pet Owners", Icons.USERS, "owners", null),
                    new Nav("Reports", Icons.CHART, "reports", null));
        };
    }

    private static List<Nav> bottomFor(Role r) {
        return switch (r) {
            case OWNER -> List.of(
                    new Nav("Home", Icons.HOME, "home", null), new Nav("Book", Icons.PIN, "book", null),
                    new Nav("Notes", Icons.FILE, "notes", null), new Nav("Pets", Icons.HEART, "pets", null));
            case DOCTOR -> List.of(
                    new Nav("Home", Icons.HOME, "home", null), new Nav("Requests", Icons.CLOCK, "requests", null),
                    new Nav("Schedule", Icons.CAL, "appts", null));
            case ADMIN -> List.of(
                    new Nav("Home", Icons.HOME, "home", null), new Nav("Doctors", Icons.SHIELD, "doctors", null),
                    new Nav("Pets", Icons.HEART, "patients", null), new Nav("Grid", Icons.CAL, "grid", null));
        };
    }
}