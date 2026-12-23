package com.mycompany.pawpal.ui.pages;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.*;
import com.mycompany.pawpal.ui.components.*;
import com.mycompany.pawpal.util.Session;
import com.mycompany.pawpal.util.Icons;
import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

import java.util.List;

public class DoctorPage {
    private static Appt selected;

    private final Runnable refresh;
    private final Doctor me = SampleData.currentDoctor();

    public DoctorPage(Runnable refresh) { this.refresh = refresh; }

    private void ensureSelection() {
        List<Appt> pend = SampleData.pendingFor(me);
        if (selected == null || !pend.contains(selected)) selected = pend.isEmpty() ? null : pend.get(0);
    }

    private Node page(Node n) { VBox v = new VBox(n); v.getStyleClass().add("page"); return v; }

    // ================= pages =================
    public Node build() {
        ensureSelection();
        TextField search = new TextField();
        search.setPromptText("Search pets, owners, microchips...");
        VBox center = new VBox(18,
                Ui.header("Dashboard", "Monday, December 7 · Clinic Station #1", search),
                hero(),
                Ui.responsive(requestsColumn(), timeline(), 340, -1, 820, 18));
        return page(Ui.responsive(center, rail(), -1, 300, 980, 20));
    }

    public Node buildRequests() {
        ensureSelection();
        VBox center = new VBox(18, Ui.header("Requests", "Approve, decline or move a request", null), requestsColumn());
        return page(Ui.responsive(center, patientFile(), -1, 300, 900, 20));
    }

    public Node buildSchedule() {
        ensureSelection();
        VBox center = new VBox(18, Ui.header("Appointments", "Your daily timeline", null), timeline());
        return page(Ui.responsive(center, capacityCard(), -1, 300, 900, 20));
    }

    // ================= hero =================
    private Node hero() {
        int visits = SampleData.approvedFor(me).size();
        int pend = SampleData.pendingFor(me).size();
        Label pill = Ui.chip("PawPal Care Hub · Operational", "white");
        HBox titleRow = new HBox(8, Ui.wrap("Good Morning, Dr. " + Session.firstName() + "!", "hero-title"),
                Icons.of(Icons.HEART, 24, "icon-fill-pink"));
        titleRow.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(10, pill, titleRow,
                Ui.wrap("You have " + visits + " confirmed visits today and " + pend + " new requests waiting for your approval.", "hero-sub"),
                Ui.tiles(Ui.statTile("Today's Visits", String.valueOf(visits)),
                        Ui.statTile("Pending Requests", String.valueOf(pend)),
                        Ui.statTile("Free Slots", String.valueOf(SampleData.SLOTS.length - visits)),
                        Ui.statTile("Notes Sent", String.valueOf(SampleData.notesSent(me)))));
        pill.setMaxWidth(Region.USE_PREF_SIZE);
        return Ui.hero(content, Ui.decor());
    }

    // ================= requests =================
    private Node requestsColumn() {
        List<Appt> pend = SampleData.pendingFor(me);
        VBox col = new VBox(12);
        HBox title = new HBox(8, Icons.of(Icons.HEART, 16, "icon-fill-pink"), Ui.label("Appointment Requests", "section-title"),
                Ui.label(String.valueOf(pend.size()), "badge"));
        title.setAlignment(Pos.CENTER_LEFT);
        col.getChildren().add(title);
        if (pend.isEmpty()) col.getChildren().add(Ui.emptyState("All caught up. No pending requests."));
        for (Appt a : pend) col.getChildren().add(requestCard(a));
        return col;
    }

    private Node requestCard(Appt a) {
        String msg = SampleData.conflictMessage(a);
        VBox c = new VBox(10);
        c.getStyleClass().addAll("card", "req-card");
        if (a == selected) c.getStyleClass().add("selected");

        HBox nameRow = new HBox(4, Ui.label(a.pet.name, "row-title"), Ui.label("· " + a.pet.breed, "muted-sm"));
        nameRow.setAlignment(Pos.BASELINE_LEFT);
        VBox who = new VBox(0, nameRow, Ui.label("Owner: " + a.pet.owner, "accent-sm"));
        HBox top = new HBox(10, Ui.petTile(a.pet.species, 46), who, Ui.spacer(), Ui.label(a.time, "time-pill"));
        top.setAlignment(Pos.CENTER_LEFT);

        TextFlow tf = new TextFlow(txt("Reported issue: ", "t-accent"), txt(a.issue, "t-body"));
        VBox issue = new VBox(tf);
        issue.getStyleClass().add("reported");

        Runnable select = () -> { selected = a; refresh.run(); };
        top.setOnMouseClicked(e -> select.run());
        issue.setOnMouseClicked(e -> select.run());

        c.getChildren().addAll(top, issue);
        if (msg != null) {
            HBox warn = new HBox(8, Icons.of(Icons.WARN, 18, "icon-warn"), Ui.wrap("Overlap! " + msg, "banner-text"));
            warn.setAlignment(Pos.CENTER_LEFT);
            warn.getStyleClass().add("banner-warn");
            c.getChildren().add(warn);
        }

        Button approve = Ui.button("Approve & assign", "btn-primary", () -> {
            String err = SampleData.approve(a);
            if (err != null) Toast.error(err);
            else Toast.show(a.pet.name + " approved for " + a.time);
            refresh.run();
        });
        approve.setDisable(msg != null);
        Button next = Ui.button("Next free slot", "btn-outline", () -> {
            String t = SampleData.moveToNextFree(a);
            if (t == null) Toast.error("No free slot left today.");
            else Toast.show("Moved to " + t + ". You can approve it now.");
            refresh.run();
        });
        Button decline = Ui.button("Decline", "btn-ghost", () -> {
            SampleData.decline(a);
            Toast.show("Request declined");
            refresh.run();
        });
        FlowPane actions = new FlowPane(8, 6, approve, next, decline);
        c.getChildren().add(actions);
        return c;
    }

    private Text txt(String s, String cls) { Text t = new Text(s); t.getStyleClass().add(cls); return t; }

    // ================= timeline =================
    private Node timeline() {
        VBox card = new VBox(10);
        card.getStyleClass().addAll("card", "card-soft");
        HBox head = new HBox(12, Ui.iconTile(Icons.CAL),
                new VBox(0, Ui.label("Daily Timeline", "card-title"), Ui.label("One pet per slot, no overlaps", "muted-sm")));
        head.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(head);

        int i = 0;
        for (String s : SampleData.SLOTS) {
            Appt a = SampleData.bookedAt(me, s);
            Node box;
            if (a == null) {
                Label free = Ui.label("Free · open for requests", "tl-free");
                free.setMaxWidth(Double.MAX_VALUE);
                box = free;
            } else {
                VBox b = new VBox(2, Ui.label(a.pet.name, "tl-title"), Ui.wrap(a.issue, "tl-sub"),
                        Ui.label(a.pet.owner + " · " + a.pet.breed, "tl-owner"));
                b.getStyleClass().addAll("tl-box", "tl-" + (i++ % 5));
                box = b;
            }
            Label time = Ui.label(s, "tl-time");
            time.setMinWidth(66);
            HBox row = new HBox(10, time, box);
            row.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(box, Priority.ALWAYS);
            card.getChildren().add(row);
        }
        return card;
    }

    // ================= right rail =================
    private Node rail() {
        VBox r = new VBox(16, capacityCard(), patientFile());
        r.getStyleClass().add("rail");
        return r;
    }

    private Node capacityCard() {
        int booked = SampleData.approvedFor(me).size();
        int pend = SampleData.pendingFor(me).size();
        int total = SampleData.SLOTS.length;
        double pct = booked / (double) total;
        HBox minis = new HBox(18,
                Ui.miniRing(booked / (double) total, "#FF7AA8", String.valueOf(booked), "Booked"),
                Ui.miniRing(pend / (double) total, "#FFB020", String.valueOf(pend), "Pending"),
                Ui.miniRing((total - booked) / (double) total, "#34C98B", String.valueOf(total - booked), "Free"));
        minis.setAlignment(Pos.CENTER);
        VBox c = new VBox(10, Ui.label("Today's Capacity", "card-title"), new PawRing(170, 16, pct),
                Ui.label(Math.round(pct * 100) + "%", "big-pct"),
                Ui.label(booked + " of " + total + " slots booked", "muted-sm"), minis);
        c.setAlignment(Pos.CENTER);
        c.getStyleClass().add("card");
        return c;
    }

    private Node patientFile() {
        VBox c = new VBox(10);
        c.getStyleClass().add("card");
        if (selected == null) {
            c.getChildren().addAll(Ui.label("Patient File", "card-title"), Ui.emptyState("Select a request to open the patient file."));
            return c;
        }
        Appt a = selected;
        c.getChildren().add(new HBox(Ui.label("Patient File", "card-title"), Ui.spacer(), Ui.chip("Pending", "amber")));
        HBox who = new HBox(12, Ui.petTile(a.pet.species, 56),
                new VBox(2, Ui.label(a.pet.name, "row-title"), Ui.wrap(a.pet.breed + " · " + a.pet.owner, "muted-sm")));
        who.setAlignment(Pos.CENTER_LEFT);
        VBox reported = new VBox(new TextFlow(txt("Owner reports: ", "t-accent"), txt(a.issue, "t-body")));
        reported.getStyleClass().add("reported");

        TextArea note = new TextArea();
        note.getStyleClass().add("field");
        note.setPromptText("Diagnosis, medication, care at home...");
        note.setPrefRowCount(3);
        note.setWrapText(true);
        Button send = Ui.button("Send note to owner", "btn-primary", () -> {
            SampleData.addNote(me, a.pet, note.getText().trim());
            Toast.show("Note sent to " + a.pet.owner);
            refresh.run();
        });
        send.setMaxWidth(Double.MAX_VALUE);
        send.disableProperty().bind(Bindings.createBooleanBinding(() -> note.getText().isBlank(), note.textProperty()));
        c.getChildren().addAll(who, reported, Ui.label("Your note for the owner", "field-label2"), note, send);
        return c;
    }
}
