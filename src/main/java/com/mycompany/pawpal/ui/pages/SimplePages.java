package com.mycompany.pawpal.ui.pages;
import javafx.scene.control.*;
import com.mycompany.pawpal.util.Validators;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.*;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.components.*;
import com.mycompany.pawpal.util.Icons;
import com.mycompany.pawpal.util.Session;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.*;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/** Smaller screens reached from the sidebar. */
public final class SimplePages {
    private SimplePages() {}

    private static VBox page(String title, String sub, Node... body) {
        VBox v = new VBox(18, Ui.header(title, sub, null));
        v.getChildren().addAll(body);
        v.getStyleClass().add("page");
        return v;
    }

    // ---------- reusable rows ----------
    public static Node apptRow(Appt a) {
        VBox left = new VBox(2, Ui.wrap(a.pet.name + " · " + a.reason, "row-title"), Ui.label(a.provider(), "muted-sm"));
        String st = a.status == Status.APPROVED ? "Approved" : a.status == Status.PENDING ? "Pending" : "Declined";
        String v = a.status == Status.APPROVED ? "green" : a.status == Status.PENDING ? "amber" : "orange";
        VBox right = new VBox(4, Ui.label(a.date + " · " + a.time, "row-title"), Ui.chip(st, v));
        right.setAlignment(Pos.CENTER_RIGHT);
        HBox row = new HBox(12, Ui.iconTile(Icons.CAL), left, Ui.spacer(), right);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("row-card");
        HBox.setHgrow(left, Priority.SOMETIMES);
        return row;
    }

    public static Node noteCard(Note n) {
        VBox body = new VBox(4, Ui.label(n.pet.name + " · " + n.doctor + " · " + n.date, "accent-sm"), Ui.wrap(n.text, "note-text"));
        HBox h = new HBox(12, Ui.petTile(n.pet.species, 46), body);
        h.getStyleClass().add("card");
        HBox.setHgrow(body, Priority.ALWAYS);
        return h;
    }

    // ---------- owner: My Pets ----------
    private static TextField field(String prompt) {
        TextField t = new TextField();
        t.setPromptText(prompt);
        t.getStyleClass().add("field");
        return t;
    }

    public static Node pets(Consumer<String> go) {
        List<Pet> mine = SampleData.petsOf(Session.name());

        // BLOCK 1: the form (one form for both Add and Edit)
        TextField nameF = field("Pet name");
        TextField breedF = field("Breed");
        TextField ageF = field("Age (e.g. 2 years)");
        ComboBox<Species> speciesBox = new ComboBox<>();
        speciesBox.getItems().addAll(Species.values());
        speciesBox.setValue(Species.DOG);
        speciesBox.getStyleClass().add("field");
        Label formTitle = Ui.label("Add a new pet", "card-title");
        Pet[] editing = {null};                      // null = adding, otherwise the pet being edited
        Button saveBtn = new Button("Add pet");
        saveBtn.getStyleClass().add("btn-primary");
        Button clearBtn = Ui.button("Clear", "btn-outline", () -> go.accept("pets"));

        // BLOCK 2: CREATE and UPDATE
        saveBtn.setOnAction(e -> {
            if (!Validators.notBlank(nameF.getText()) || !Validators.notBlank(breedF.getText()) || !Validators.notBlank(ageF.getText())) {
                Toast.error("Please fill in name, breed and age.");
                return;
            }
            if (editing[0] == null) {
                SampleData.addPet(Session.name(), nameF.getText().trim(), speciesBox.getValue(), breedF.getText().trim(), ageF.getText().trim());
                Toast.show("Pet added");
            } else {
                SampleData.updatePet(editing[0], nameF.getText().trim(), speciesBox.getValue(), breedF.getText().trim(), ageF.getText().trim());
                Toast.show("Pet updated");
            }
            go.accept("pets");
        });
        FlowPane formRow = new FlowPane(10, 10, nameF, speciesBox, breedF, ageF, saveBtn, clearBtn);
        VBox formCard = new VBox(10, formTitle, formRow);
        formCard.getStyleClass().add("card");

        // BLOCK 3: READ (one card per pet) with Edit / Delete / Transfer
        FlowPane cards = new FlowPane(16, 16);
        if (mine.isEmpty()) cards.getChildren().add(Ui.emptyState("You have no pets yet. Add one above."));
        for (int i = 0; i < mine.size(); i++) {
            final int idx = i;
            Pet p = mine.get(i);

            Button open = Ui.button("Open dashboard", "btn-primary", () -> { Session.setPetIndex(idx); go.accept("home"); });
            open.setMaxWidth(Double.MAX_VALUE);

            // UPDATE: put this pet's data into the form
            Button edit = Ui.button("Edit", "btn-soft", () -> {
                editing[0] = p;
                nameF.setText(p.name); breedF.setText(p.breed); ageF.setText(p.age); speciesBox.setValue(p.species);
                formTitle.setText("Edit " + p.name);
                saveBtn.setText("Save changes");
            });

            // DELETE: ask first
            Button del = Ui.button("Delete", "btn-outline", () -> {
                Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                        "Delete " + p.name + "? Its appointments and notes will be removed too.", ButtonType.YES, ButtonType.NO);
                a.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
                    SampleData.deletePet(p);
                    Toast.show(p.name + " deleted");
                    go.accept("pets");
                });
            });

            // TRANSFER: give the pet (with its schedules and notes) to another owner account
            TextField toF = field("New owner's email");
            Button give = Ui.button("Transfer", "btn-soft", () -> {
                String err = SampleData.transferPet(p, toF.getText());
                if (err != null) { Toast.error(err); return; }
                Toast.show(p.name + " now belongs to " + p.owner);
                go.accept("pets");
            });
            give.setMaxWidth(Double.MAX_VALUE);

            HBox editRow = new HBox(8, edit, del);
            editRow.setAlignment(Pos.CENTER);
            VBox c = new VBox(8, Ui.petTile(p.species, 84), Ui.label(p.name, "card-title"),
                    Ui.label(p.breed + " · " + p.age, "muted-sm"), Ui.chip(p.mood, "pink"), open, editRow, toF, give);
            c.setAlignment(Pos.CENTER);
            c.getStyleClass().add("card");
            c.setPrefWidth(260);
            cards.getChildren().add(c);
        }
        return page("My Pets", mine.size() + " pets in your family", formCard, cards);
    }

    public static Node ownerAppointments() {
        VBox list = new VBox(10);
        List<Appt> all = SampleData.upcomingOf(Session.name());
        if (all.isEmpty()) list.getChildren().add(Ui.emptyState("No appointments yet."));
        for (Appt a : all) list.getChildren().add(apptRow(a));
        return page("Appointments", "Pending and approved visits", list);
    }

    public static Node notes() {
        VBox list = new VBox(12);
        List<Note> ns;
        if (Session.role() == Role.OWNER) ns = SampleData.notesFor(Session.name());
        else if (Session.role() == Role.DOCTOR) ns = SampleData.NOTES.stream().filter(n -> n.doctor.equals(SampleData.currentDoctor().name)).collect(Collectors.toList());
        else ns = SampleData.NOTES;
        if (ns.isEmpty()) list.getChildren().add(Ui.emptyState("No notes yet."));
        for (Note n : ns) list.getChildren().add(noteCard(n));
        return page(Session.role() == Role.OWNER ? "Doctor Notes" : "Visit Notes", "Care instructions from your vet", list);
    }

    // ---------- doctor ----------
    public static Node doctorPatients() {
        Doctor me = SampleData.currentDoctor();
        VBox list = new VBox(10);
        Set<Pet> seen = new LinkedHashSet<>();
        for (Appt a : SampleData.APPTS) if (a.doctor == me && a.status != Status.DECLINED) seen.add(a.pet);
        for (Pet p : seen) {
            Appt a = SampleData.APPTS.stream().filter(x -> x.pet == p && x.doctor == me && x.status != Status.DECLINED).findFirst().get();
            HBox row = new HBox(12, Ui.petTile(p.species, 46),
                    new VBox(2, Ui.label(p.name, "row-title"), Ui.label(p.breed + " · " + p.owner, "muted-sm")),
                    Ui.spacer(), Ui.label(a.time, "time-pill"),
                    Ui.chip(a.status == Status.APPROVED ? "Approved" : "Pending", a.status == Status.APPROVED ? "green" : "amber"));
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("row-card");
            list.getChildren().add(row);
        }
        return page("Pet Patients", seen.size() + " patients on your list", list);
    }

    // ---------- admin ----------
    public static Node owners() {
        Map<String, List<Pet>> by = new LinkedHashMap<>();
        for (Pet p : SampleData.PETS) by.computeIfAbsent(p.owner, k -> new ArrayList<>()).add(p);
        VBox list = new VBox(10);
        int i = 0;
        for (var e : by.entrySet()) {
            String names = e.getValue().stream().map(p -> p.name).collect(Collectors.joining(", "));
            HBox row = new HBox(12, Ui.avatar(SampleData.initials(e.getKey()), i++, 42),
                    new VBox(2, Ui.label(e.getKey(), "row-title"), Ui.wrap(names, "muted-sm")),
                    Ui.spacer(), Ui.chip(e.getValue().size() + (e.getValue().size() == 1 ? " pet" : " pets"), "pink"));
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("row-card");
            list.getChildren().add(row);
        }
        return page("Pet Owners", by.size() + " owners registered", list);
    }

    public static Node reports() {
        long approved = SampleData.APPTS.stream().filter(a -> a.status == Status.APPROVED && a.doctor != null).count();
        long pending = SampleData.APPTS.stream().filter(a -> a.status == Status.PENDING).count();
        long declined = SampleData.APPTS.stream().filter(a -> a.status == Status.DECLINED).count();
        FlowPane tiles = new FlowPane(12, 12,
                tile("Approved", approved), tile("Pending", pending), tile("Declined", declined),
                tile("Overlaps", SampleData.overlapCount()));
        VBox load = new VBox(12, Ui.label("Doctor load today", "card-title"));
        load.getStyleClass().add("card");
        for (Doctor d : SampleData.DOCTORS) {
            int n = SampleData.approvedFor(d).size();
            ProgressBar pb = new ProgressBar(n / (double) SampleData.SLOTS.length);
            pb.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(pb, Priority.ALWAYS);
            Label_ l = null;
            HBox row = new HBox(12, Ui.label(d.name, "row-title"), pb, Ui.label(n + "/" + SampleData.SLOTS.length, "muted-sm"));
            row.setAlignment(Pos.CENTER_LEFT);
            load.getChildren().add(row);
        }
        return page("Reports", "Clinic activity at a glance", tiles, load);
    }
    private static final class Label_ {} // (unused helper placeholder, safe to delete together with the 'l' line above)

    private static Node tile(String t, long v) {
        VBox b = Ui.statTile(t, String.valueOf(v));
        b.getStyleClass().add("stat-tile-dark");
        return b;
    }

    // ---------- placeholder ----------
    public static Node placeholder(String title) {
        VBox c = new VBox(14, new PawRing(120, 10, 0.35), Ui.label(title, "card-title"),
                Ui.wrap("This screen is part of the next phase. The layout is ready for it.", "muted-sm"));
        c.setAlignment(Pos.CENTER);
        c.getStyleClass().add("card");
        c.setPadding(new javafx.geometry.Insets(40));
        return page(title, "Coming soon", c);
    }
}
