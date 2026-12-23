package com.mycompany.pawpal.ui.pages;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.*;
import com.mycompany.pawpal.ui.components.*;
import com.mycompany.pawpal.util.Icons;
import com.mycompany.pawpal.util.Session;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;

public class AdminPage {
    private static int tab = 0;

    private final Runnable refresh;
    private final VBox body = new VBox();

    public AdminPage(Runnable refresh) { this.refresh = refresh; }

    public Node build(int startTab) {
        tab = startTab;
        TextField search = new TextField();
        search.setPromptText("Search doctors, pets, owners...");
        Node tabs = Ui.segmented(new String[]{"Doctors", "Pet Patients", "Schedule Grid"}, null, tab, i -> { tab = i; renderBody(); });
        VBox center = new VBox(18,
                Ui.header("Admin Dashboard", "Doctors, pet patients and appointments in one place", search),
                hero(), tabs, body);
        renderBody();
        VBox page = new VBox(Ui.responsive(center, rail(), -1, 300, 980, 20));
        page.getStyleClass().add("page");
        return page;
    }

    // ================= hero =================
    private Node hero() {
        int pending = SampleData.SIGNUPS.size();
        HBox titleRow = new HBox(8, Ui.label("Hello, " + Session.firstName() + "!", "hero-title"),
                Icons.of(Icons.HEART, 24, "icon-fill-pink"));
        titleRow.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(10, titleRow,
                Ui.wrap("The clinic is running smoothly. " + pending + " doctor sign-ups are waiting for your review.", "hero-sub"),
                Ui.tiles(Ui.statTile("Active Doctors", SampleData.activeDoctors() + "/" + SampleData.DOCTORS.size()),
                        Ui.statTile("Pet Patients", String.valueOf(SampleData.PETS.size())),
                        Ui.statTile("Booked Slots", String.valueOf(SampleData.bookedSlots())),
                        Ui.statTile("Overlaps", String.valueOf(SampleData.overlapCount()))));
        return Ui.hero(content, Ui.decor());
    }

    private void renderBody() {
        Node n = switch (tab) {
            case 0 -> doctorsTab();
            case 1 -> patientsTab();
            default -> gridTab();
        };
        body.getChildren().setAll(n);
    }

    // ================= doctors tab =================
    private Node doctorsTab() {
        FlowPane f = new FlowPane(16, 16);
        for (Doctor d : SampleData.DOCTORS) f.getChildren().add(doctorCard(d));
        return f;
    }

    private Node doctorCard(Doctor d) {
        HBox top = new HBox(12, Ui.avatar(d.initials, d.color, 44),
                new VBox(0, Ui.label(d.name, "row-title"), Ui.label(d.specialty, "muted-sm")),
                Ui.spacer(), Ui.chip(d.active ? "Active" : "On leave", d.active ? "green" : "amber"));
        top.setAlignment(Pos.CENTER_LEFT);
        VBox patients = new VBox(2, Ui.label("Patients today", "stat-label2"), Ui.label(String.valueOf(SampleData.approvedFor(d).size()), "stat-value2"));
        VBox rating = new VBox(2, Ui.label("Rating", "stat-label2"), Ui.label(String.valueOf(d.rating), "stat-value2"));
        patients.getStyleClass().add("mini-stat");
        rating.getStyleClass().add("mini-stat");
        HBox.setHgrow(patients, Priority.ALWAYS);
        HBox.setHgrow(rating, Priority.ALWAYS);
        patients.setMaxWidth(Double.MAX_VALUE);
        rating.setMaxWidth(Double.MAX_VALUE);
        HBox stats = new HBox(10, patients, rating);

        Button toggle = Ui.button(d.active ? "Set on leave" : "Set active", "btn-outline", () -> {
            d.active = !d.active;
            Toast.show(d.name + (d.active ? " is active again." : " is now on leave."));
            refresh.run();
        });
        toggle.setMaxWidth(Double.MAX_VALUE);
        VBox c = new VBox(12, top, stats, toggle);
        c.getStyleClass().add("card");
        c.setPrefWidth(330);
        return c;
    }

    // ================= patients tab =================
    private Node patientsTab() {
        VBox list = new VBox(10);
        list.getStyleClass().add("card");
        list.getChildren().add(Ui.label("Pet Patients", "card-title"));
        for (Pet p : SampleData.PETS) {
            Appt v = SampleData.visitOf(p);
            VBox name = new VBox(0, Ui.label(p.name, "row-title"), Ui.label(p.breed, "muted-sm"));
            HBox left = new HBox(10, Ui.petTile(p.species, 44), name);
            left.setAlignment(Pos.CENTER_LEFT);
            left.setMinWidth(210);
            Label owner = Ui.label(p.owner, "muted-sm");
            owner.setMinWidth(130);
            HBox doc = v == null ? new HBox(Ui.label("No visit today", "muted-sm"))
                    : new HBox(8, Ui.label(v.doctor.name, "row-title"), Ui.chip(v.time, "blue"));
            doc.setAlignment(Pos.CENTER_LEFT);
            doc.setMinWidth(250);
            Button re = Ui.button("Reassign", "btn-outline", () -> {
                Doctor nd = SampleData.reassign(v);
                if (nd == null) Toast.error("No other active doctor is free at " + v.time + ".");
                else Toast.show(p.name + " moved to " + nd.name);
                refresh.run();
            });
            re.getStyleClass().add("btn-small");
            re.setDisable(v == null);
            HBox row = new HBox(12, left, owner, doc, Ui.spacer(), re);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("row-card");
            list.getChildren().add(row);
        }
        return Ui.hscroll(list);
    }

    // ================= schedule grid tab =================
    private Node gridTab() {
        GridPane g = new GridPane();
        g.setHgap(8);
        g.setVgap(8);
        g.getStyleClass().add("card");
        g.add(Ui.label("Doctor", "grid-head"), 0, 0);
        for (int c = 0; c < SampleData.SLOTS.length; c++) g.add(Ui.label(SampleData.SLOTS[c], "grid-head"), c + 1, 0);
        int r = 1;
        for (Doctor d : SampleData.DOCTORS) {
            Label dn = Ui.label(d.name, "row-title");
            dn.setMinWidth(130);
            g.add(dn, 0, r);
            int k = 0;
            for (int c = 0; c < SampleData.SLOTS.length; c++) {
                Appt a = SampleData.bookedAt(d, SampleData.SLOTS[c]);
                Label cell;
                if (!d.active) { cell = Ui.label("On leave", "grid-leave"); }
                else if (a == null) { cell = Ui.label("Free", "tl-free"); }
                else { cell = Ui.label(a.pet.name, "grid-booked", "tl-" + (k++ % 5)); }
                cell.setMinWidth(88);
                cell.setMaxWidth(Double.MAX_VALUE);
                cell.setAlignment(Pos.CENTER);
                g.add(cell, c + 1, r);
            }
            r++;
        }
        return Ui.hscroll(g);
    }

    // ================= right rail =================
    private Node rail() {
        int booked = SampleData.bookedSlots();
        int total = SampleData.totalSlots();
        double pct = total == 0 ? 0 : booked / (double) total;
        int pend = SampleData.APPTS.stream().filter(a -> a.status == Status.PENDING).toList().size();
        HBox minis = new HBox(18,
                Ui.miniRing(SampleData.activeDoctors() / (double) Math.max(1, SampleData.DOCTORS.size()), "#FF7AA8",
                        SampleData.activeDoctors() + "/" + SampleData.DOCTORS.size(), "Doctors"),
                Ui.miniRing(pend / (double) Math.max(1, total), "#FFB020", String.valueOf(pend), "Pending"),
                Ui.miniRing((total - booked) / (double) Math.max(1, total), "#34C98B", String.valueOf(total - booked), "Free"));
        minis.setAlignment(Pos.CENTER);
        VBox util = new VBox(10, Ui.label("Clinic Utilization", "card-title"), new PawRing(170, 16, pct),
                Ui.label(Math.round(pct * 100) + "%", "big-pct"),
                Ui.label(booked + " of " + total + " slots in use", "muted-sm"), minis);
        util.setAlignment(Pos.CENTER);
        util.getStyleClass().add("card");

        VBox signups = new VBox(10);
        signups.getStyleClass().add("card");
        signups.getChildren().add(new HBox(Ui.label("Doctor Sign-ups", "card-title"), Ui.spacer(),
                Ui.label(String.valueOf(SampleData.SIGNUPS.size()), "badge")));
        if (SampleData.SIGNUPS.isEmpty()) signups.getChildren().add(Ui.emptyState("No pending sign-ups."));
        int i = 3;
        for (Signup s : new java.util.ArrayList<>(SampleData.SIGNUPS)) {
            HBox who = new HBox(10, Ui.avatar(s.initials, i++, 38),
                    new VBox(0, Ui.label(s.name, "row-title"), Ui.wrap(s.specialty + " · Licence verified", "muted-sm")));
            who.setAlignment(Pos.CENTER_LEFT);
            Button ok = Ui.button("Approve", "btn-primary", () -> {
                SampleData.approveSignup(s);
                Toast.show(s.name + " approved");
                refresh.run();
            });
            Button no = Ui.button("Decline", "btn-outline", () -> {
                SampleData.declineSignup(s);
                Toast.show(s.name + " declined");
                refresh.run();
            });
            ok.getStyleClass().add("btn-small");
            no.getStyleClass().add("btn-small");
            VBox row = new VBox(10, who, new FlowPane(8, 6, ok, no));
            row.getStyleClass().add("mini-card");
            signups.getChildren().add(row);
        }
        VBox rail = new VBox(16, util, signups);
        rail.getStyleClass().add("rail");
        return rail;
    }
}
