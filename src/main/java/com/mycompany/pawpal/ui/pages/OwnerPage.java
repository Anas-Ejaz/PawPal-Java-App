package com.mycompany.pawpal.ui.pages;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.*;
import com.mycompany.pawpal.ui.components.*;
import com.mycompany.pawpal.util.Icons;
import com.mycompany.pawpal.util.Session;
import com.mycompany.pawpal.util.Navigator;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.List;
import java.util.stream.Collectors;

public class OwnerPage {
    private static int docIdx = 0;
    private static int tabIdx = 0;

    private final Runnable refresh;
    private final List<Pet> pets;
    private final Pet pet;
    private String slot;
    private String issueText = "";

    private final VBox doctorsBox = new VBox(10);
    private final VBox bookingBox = new VBox(12);
    private final VBox tabBox = new VBox();
    private final TextField search = new TextField();

    public OwnerPage(Runnable refresh) {
        this.refresh = refresh;
        this.pets = SampleData.petsOf(Session.name());
        this.pet = pets.get(Math.max(0, Math.min(Session.petIndex(), pets.size() - 1)));
    }

    // ================= full dashboard =================
    public Node build() {
        search.setPromptText("Search doctors near you...");
        search.textProperty().addListener((o, a, b) -> renderDoctors());

        VBox center = new VBox(18,
                Ui.header("Dashboard", "Welcome back, " + Session.firstName() + "!", search),
                hero(), tabs(), tabBox);
        renderTab();
        return page(Ui.responsive(center, rail(), -1, 300, 980, 20));
    }

    /** "Find Doctors" / "Book" page */
    public Node buildBooking() {
        search.setPromptText("Search by name or specialty...");
        search.textProperty().addListener((o, a, b) -> renderDoctors());
        VBox v = new VBox(18, Ui.header("Find Doctors", "Pick a doctor and a free time slot", search), bookingSection());
        v.getStyleClass().add("page");
        return v;
    }

    private Node page(Node n) {
        VBox v = new VBox(n);
        v.getStyleClass().add("page");
        return v;
    }

    // ================= hero =================
    private Node hero() {
        HBox titleRow = new HBox(8, Ui.label("Hi " + pet.name + "!", "hero-title"), Icons.of(Icons.HEART, 26, "icon-fill-pink"));
        titleRow.setAlignment(Pos.CENTER_LEFT);

        FlowPane pills = new FlowPane(8, 8);
        for (int i = 0; i < pets.size(); i++) {
            final int idx = i;
            Pet p = pets.get(i);
            Button b = new Button(p.name, new PetAvatar(p.species, 24));
            b.getStyleClass().add("pet-pill");
            if (p == pet) b.getStyleClass().add("selected");
            b.setOnAction(e -> { Session.setPetIndex(idx); refresh.run(); });
            pills.getChildren().add(b);
        }

        VBox info = new VBox(0, Ui.label(pet.name, "row-title"), Ui.label(pet.breed, "muted-sm"), Ui.label(pet.age, "muted-sm"));
        HBox who = new HBox(10, Ui.petTile(pet.species, 48), info);
        who.setAlignment(Pos.CENTER_LEFT);
        Button prof = Ui.button("View Profile", "btn-primary", () -> Navigator.go("petprofile"));
        prof.setMaxWidth(Double.MAX_VALUE);
        VBox profile = new VBox(10, who, prof);
        profile.getStyleClass().add("mini-card");
        profile.setMaxWidth(300);

        VBox content = new VBox(10, titleRow, Ui.wrap(pet.mood + " today. Have a great day!", "hero-sub"), pills, profile);
        content.setMaxWidth(400);

        Circle glow = new Circle(95, Color.web("#FFFFFF", 0.55));
        Ellipse orbit = new Ellipse(130, 30);
        orbit.setFill(Color.TRANSPARENT);
        orbit.setStroke(Color.web("#F06BA0"));
        orbit.getStrokeDashArray().addAll(5.0, 7.0);
        orbit.setTranslateY(75);
        Node paw = Ui.paw(22, "#FF8FB8"); paw.setTranslateX(120); paw.setTranslateY(70);
        Node sp = Ui.sparkle(28, "#FFC857"); sp.setTranslateX(110); sp.setTranslateY(-90);
        StackPane art = new StackPane(glow, orbit, new PetAvatar(pet.species, 160), paw, sp);
        art.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return Ui.hero(content, art);
    }

    // ================= tabs =================
    private Node tabs() {
        return Ui.segmented(new String[]{"Book Appointment", "Doctor's Notes", "Reminders"},
                new String[]{Icons.CAL, Icons.FILE, Icons.BELL}, tabIdx, i -> { tabIdx = i; renderTab(); });
    }

    private void renderTab() {
        Node n;
        if (tabIdx == 0) n = bookingSection();
        else if (tabIdx == 1) n = petNotes();
        else n = reminders();
        tabBox.getChildren().setAll(n, spacer18(), bottomRow());
    }

    private Region spacer18() { Region r = new Region(); r.setMinHeight(18); return r; }

    // ================= booking =================
    private Node bookingSection() {
        bookingBox.getStyleClass().add("card");
        renderDoctors();
        renderBooking();
        VBox docsCol = new VBox(12, Ui.sectionTitle("Doctors near you", Icons.PIN), doctorsBox);
        return Ui.responsive(docsCol, bookingBox, 320, -1, 760, 18);
    }

    private void renderDoctors() {
        doctorsBox.getChildren().clear();
        String q = search.getText() == null ? "" : search.getText().toLowerCase().trim();
        List<Doctor> list = SampleData.DOCTORS.stream()
                .filter(d -> q.isEmpty() || d.name.toLowerCase().contains(q) || d.specialty.toLowerCase().contains(q))
                .collect(Collectors.toList());
        if (list.isEmpty()) { doctorsBox.getChildren().add(Ui.emptyState("No doctors match your search.")); return; }
        for (Doctor d : list) doctorsBox.getChildren().add(doctorCard(d));
    }

    private Node doctorCard(Doctor d) {
        String nf = SampleData.nextFree(d);
        Label free = Ui.label(!d.active ? "On leave" : nf == null ? "Fully booked" : "Next free: " + nf, "free-text");
        VBox info = new VBox(2, Ui.label(d.name, "row-title"),
                Ui.wrap(d.specialty + " · " + String.format("%.1f", d.km) + " km away", "muted-sm"), free);
        HBox rating = new HBox(4, Icons.of(Icons.STAR, 14, "icon-fill"), Ui.label(String.valueOf(d.rating), "row-title"));
        rating.setAlignment(Pos.TOP_RIGHT);
        HBox row = new HBox(12, Ui.avatar(d.initials, d.color, 44), info, Ui.spacer(), rating);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(info, Priority.SOMETIMES);
        row.getStyleClass().add("doc-card");
        if (SampleData.DOCTORS.indexOf(d) == docIdx) row.getStyleClass().add("selected");
        row.setOnMouseClicked(e -> {
            if (!d.active) { Toast.error(d.name + " is on leave."); return; }
            docIdx = SampleData.DOCTORS.indexOf(d);
            slot = null;
            renderDoctors();
            renderBooking();
        });
        return row;
    }

    private void renderBooking() {
        Doctor d = SampleData.DOCTORS.get(Math.min(docIdx, SampleData.DOCTORS.size() - 1));
        bookingBox.getChildren().clear();

        HBox head = new HBox(8, Ui.wrap("Book " + pet.name + " with " + d.name, "card-title"), Ui.spacer(),
                Ui.label(SampleData.TODAY_LONG, "muted-sm"));
        head.setAlignment(Pos.CENTER_LEFT);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        for (int c = 0; c < 4; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            grid.getColumnConstraints().add(cc);
        }
        for (int i = 0; i < SampleData.SLOTS.length; i++) {
            String s = SampleData.SLOTS[i];
            boolean free = SampleData.isFree(d, s);
            Button b = new Button(s + "\n" + (free ? "Free" : "Taken"));
            b.getStyleClass().add("slot");
            if (!free) b.getStyleClass().add("slot-taken");
            if (s.equals(slot)) b.getStyleClass().add("slot-selected");
            b.setDisable(!free);
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> { slot = s; renderBooking(); });
            grid.add(b, i % 4, i / 4);
        }

        TextArea issue = new TextArea(issueText);
        issue.getStyleClass().add("field");
        issue.setPromptText("e.g. scratching her ears, eating less since yesterday...");
        issue.setPrefRowCount(3);
        issue.setWrapText(true);
        issue.textProperty().addListener((o, a, b) -> issueText = b);

        Button send = Ui.button("Request appointment", "btn-primary", () -> {
            String err = SampleData.addRequest(pet, d, slot, issueText.trim());
            if (err != null) { Toast.error(err); renderDoctors(); renderBooking(); return; }
            Toast.show("Request sent to " + d.name + " for " + slot);
            slot = null;
            issueText = "";
            refresh.run();
        });
        send.setMaxWidth(Double.MAX_VALUE);
        send.disableProperty().bind(Bindings.createBooleanBinding(
                () -> slot == null || issue.getText().isBlank(), issue.textProperty()));

        bookingBox.getChildren().addAll(head, grid, Ui.label("What is happening with " + pet.name + "?", "field-label2"), issue, send);
    }

    // ================= other tabs =================
    private Node petNotes() {
        VBox v = new VBox(12, Ui.sectionTitle("Doctor's notes for " + pet.name, Icons.FILE));
        List<Note> ns = SampleData.notesFor(Session.name()).stream().filter(n -> n.pet == pet).collect(Collectors.toList());
        if (ns.isEmpty()) v.getChildren().add(Ui.emptyState("No notes yet for " + pet.name + "."));
        for (Note n : ns) v.getChildren().add(SimplePages.noteCard(n));
        return v;
    }

    private Node reminders() {
        VBox v = new VBox(10, Ui.sectionTitle("Care reminders for " + pet.name, Icons.BELL));
        v.getChildren().addAll(
                healthRow(Icons.SHIELD, "Vaccinations: " + pet.vaccines, "Check", "pink"),
                healthRow(Icons.DROP, "Deworming: " + pet.deworm, "Check", "pink"),
                healthRow(Icons.CAL, "Grooming at Paws & Care Salon", "Dec 12", "blue"));
        return v;
    }

    // ================= bottom row =================
    private Node bottomRow() {
        return Ui.responsive(upcomingCard(), healthCard(), -1, -1, 700, 18);
    }

    private Node upcomingCard() {
        List<Appt> list = SampleData.apptsOf(pet);
        VBox c = new VBox(10);
        c.getStyleClass().addAll("card", "card-soft");
        HBox head = new HBox(Ui.label("Upcoming", "card-title"), Ui.spacer(), Ui.label(list.size() + " booked", "link-text"));
        c.getChildren().add(head);
        if (list.isEmpty()) c.getChildren().add(Ui.emptyState("No appointments yet."));
        for (Appt a : list) c.getChildren().add(SimplePages.apptRow(a));
        return c;
    }

    private Node healthCard() {
        VBox c = new VBox(10);
        c.getStyleClass().addAll("card", "card-soft");
        c.getChildren().add(new HBox(Ui.label("Health Overview", "card-title"), Ui.spacer(), Ui.label(pet.name, "link-text")));
        Appt next = SampleData.apptsOf(pet).stream().filter(a -> a.doctor != null).findFirst().orElse(null);
        c.getChildren().addAll(
                healthRow(Icons.SHIELD, "Vaccinations", pet.vaccines, pet.vaccines.startsWith("Up") ? "green" : "orange"),
                healthRow(Icons.DROP, "Deworming", pet.deworm, "orange"),
                healthRow(Icons.CAL, "Next checkup", next == null ? "Not booked" : next.date + " · " + next.time, "blue"));
        return c;
    }

    private Node healthRow(String icon, String title, String chip, String variant) {
        HBox r = new HBox(12, Ui.iconTile(icon), Ui.wrap(title, "row-title"), Ui.spacer(), Ui.chip(chip, variant));
        r.setAlignment(Pos.CENTER_LEFT);
        r.getStyleClass().add("row-card");
        return r;
    }

    // ================= right rail =================
    private Node rail() {
        int goal = pet.goalMin;
        double pct = Math.min(1.0, pet.activityMin / (double) goal);
        long play = Math.round(pet.activityMin * 0.47);
        double km = pet.activityMin * 0.028;

        PawRing ring = new PawRing(170, 16, pct);
        Label big = Ui.label(Math.round(pct * 100) + "%", "big-pct");
        HBox minis = new HBox(18,
                Ui.miniRing(pct, "#FFB020", pet.activityMin + " min", "Walk"),
                Ui.miniRing(Math.min(1, play / (goal / 2.0)), "#34C98B", play + " min", "Play"),
                Ui.miniRing(Math.min(1, km / 2.0), "#5BB8FF", String.format("%.1f km", km), "Distance"));
        minis.setAlignment(Pos.CENTER);
        Button plus = Ui.button("+10 min walk", "btn-soft", () -> { pet.activityMin += 10; refresh.run(); });

        VBox activity = new VBox(10, Ui.label("Today's Activity", "card-title"), ring, big,
                Ui.label("Daily goal: " + goal + " min", "muted-sm"), minis, plus);
        activity.setAlignment(Pos.CENTER);
        activity.getStyleClass().add("card");

        TextFlow tip = new TextFlow(tipText("Keep your pet "), tipHl("hydrated"), tipText(" and provide fresh water throughout the day."));
        VBox tipCard = new VBox(8, Ui.label("Daily Tip", "card-title"), tip);
        tipCard.getStyleClass().add("card");

        Doctor chloe = SampleData.DOCTORS.get(0);
        Button book = Ui.button("Book now", "btn-white", () -> {
            docIdx = 0; tabIdx = 0; slot = null; refresh.run();
        });
        VBox vet = new VBox(8, Ui.label("Need a vet fast?", "card-title"),
                Ui.wrap(chloe.name + " is " + String.format("%.1f", chloe.km) + " km away and has openings tomorrow.", "tip-body"), book);
        vet.getStyleClass().addAll("card", "card-gradient");

        VBox rail = new VBox(16, activity, tipCard, vet);
        rail.getStyleClass().add("rail");
        return rail;
    }

    private Text tipText(String s) { Text t = new Text(s); t.getStyleClass().add("tip-text"); return t; }
    private Text tipHl(String s) { Text t = new Text(s); t.getStyleClass().add("tip-hl"); return t; }
}
