package com.mycompany.pawpal.ui.pages;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.data.SampleData.Appt;
import com.mycompany.pawpal.data.SampleData.Convo;
import com.mycompany.pawpal.data.SampleData.Msg;
import com.mycompany.pawpal.data.SampleData.Note;
import com.mycompany.pawpal.data.SampleData.Pet;
import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.ui.components.Toast;
import com.mycompany.pawpal.ui.components.Ui;
import com.mycompany.pawpal.util.Icons;
import com.mycompany.pawpal.util.Navigator;
import com.mycompany.pawpal.util.Session;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;

import java.util.List;
import java.util.stream.Collectors;

/** Messages, Pet Profile, Settings and Help pages. */
public final class ExtraPages {
    private ExtraPages() {}

    private static int sel = 0;
    private static boolean remind = true, notesAlert = true, emailSummary = false;

    private static VBox page(String title, String sub, Node... body) {
        VBox v = new VBox(18, Ui.header(title, sub, null));
        v.getChildren().addAll(body);
        v.getStyleClass().add("page");
        return v;
    }

    // =============== messages ===============
    public static Node messages() {
        boolean doctor = Session.role() == Role.DOCTOR;
        List<Convo> convos = doctor ? SampleData.DOCTOR_CONVOS : SampleData.OWNER_CONVOS;
        if (convos.isEmpty()) return page("Messages", "No conversations yet", Ui.emptyState("No messages yet."));

        VBox listBox = new VBox(10);
        VBox chatBox = new VBox(12);
        chatBox.getStyleClass().add("card");

        Runnable[] render = new Runnable[1];
        render[0] = () -> {
            sel = Math.max(0, Math.min(sel, convos.size() - 1));
            listBox.getChildren().clear();
            for (int i = 0; i < convos.size(); i++) {
                final int idx = i;
                Convo c = convos.get(i);
                Msg last = c.msgs.isEmpty() ? null : c.msgs.get(c.msgs.size() - 1);
                Label preview = Ui.label(last == null ? "No messages yet" : last.text, "muted-sm");
                preview.setMaxWidth(190);
                HBox row = new HBox(12, Ui.avatar(SampleData.initials(c.contact), i, 42),
                        new VBox(1, Ui.label(c.contact, "row-title"), preview));
                row.setAlignment(Pos.CENTER_LEFT);
                row.getStyleClass().add("doc-card");
                if (i == sel) row.getStyleClass().add("selected");
                row.setOnMouseClicked(e -> { sel = idx; render[0].run(); });
                listBox.getChildren().add(row);
            }
            renderChat(chatBox, convos.get(sel), render[0]);
        };
        render[0].run();

        return page("Messages", doctor ? "Chat with pet parents" : "Chat with your vets",
                Ui.responsive(listBox, chatBox, 300, -1, 760, 18));
    }

    private static void renderChat(VBox box, Convo c, Runnable rerender) {
        box.getChildren().clear();
        HBox head = new HBox(12, Ui.avatar(SampleData.initials(c.contact), 0, 44),
                new VBox(0, Ui.label(c.contact, "card-title"), Ui.label(c.subtitle, "muted-sm")));
        head.setAlignment(Pos.CENTER_LEFT);
        box.getChildren().add(head);

        for (Msg m : c.msgs) {
            Label bubble = Ui.wrap(m.text, "bubble", m.mine ? "bubble-mine" : "bubble-theirs");
            bubble.setMaxWidth(380);
            VBox col = new VBox(3, bubble, Ui.label(m.time, "bubble-time"));
            col.setAlignment(m.mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            HBox line = new HBox(col);
            line.setAlignment(m.mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            box.getChildren().add(line);
        }

        TextField input = new TextField();
        input.getStyleClass().add("field");
        input.setPromptText("Type a message...");
        HBox.setHgrow(input, Priority.ALWAYS);
        Runnable send = () -> {
            String t = input.getText() == null ? "" : input.getText().trim();
            if (t.isEmpty()) return;
            SampleData.sendMessage(c, t);
            rerender.run();
        };
        input.setOnAction(e -> send.run());
        HBox bar = new HBox(10, input, Ui.button("Send", "btn-primary", send));
        bar.setAlignment(Pos.CENTER);
        box.getChildren().add(bar);
    }

    // =============== pet profile ===============
    public static Node petProfile() {
        List<Pet> pets = SampleData.petsOf(Session.name());
        if (pets.isEmpty()) return page("Pet Profile", "No pets yet", Ui.emptyState("No pets found for this account."));
        final Pet pet = pets.get(Math.max(0, Math.min(Session.petIndex(), pets.size() - 1)));

        Label mood = Ui.chip(pet.mood, "white");
        mood.setMaxWidth(Region.USE_PREF_SIZE);
        VBox who = new VBox(6, Ui.label(pet.name, "hero-title"),
                Ui.label(pet.breed + " · " + pet.age, "hero-sub"), mood);
        HBox top = new HBox(18, Ui.petTile(pet.species, 110), who);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox content = new VBox(14, top, Ui.tiles(
                Ui.statTile("Vaccinations", pet.vaccines),
                Ui.statTile("Deworming", pet.deworm),
                Ui.statTile("Daily goal", pet.goalMin + " min"),
                Ui.statTile("Walked today", pet.activityMin + " min")));
        Node hero = Ui.hero(content, Ui.decor());

        VBox upcoming = new VBox(10, Ui.sectionTitle("Upcoming visits", Icons.CAL));
        List<Appt> appts = SampleData.apptsOf(pet);
        if (appts.isEmpty()) upcoming.getChildren().add(Ui.emptyState("No visits booked."));
        for (Appt a : appts) upcoming.getChildren().add(SimplePages.apptRow(a));

        VBox notes = new VBox(10, Ui.sectionTitle("Doctor's notes", Icons.FILE));
        List<Note> ns = SampleData.notesFor(Session.name()).stream()
                .filter(n -> n.pet == pet).collect(Collectors.toList());
        if (ns.isEmpty()) notes.getChildren().add(Ui.emptyState("No notes yet for " + pet.name + "."));
        for (Note n : ns) notes.getChildren().add(SimplePages.noteCard(n));

        HBox actions = new HBox(10,
                Ui.button("Book a visit", "btn-primary", () -> Navigator.go("book")),
                Ui.button("Back to dashboard", "btn-outline", () -> Navigator.go("home")));

        return page("Pet Profile", pet.name + "'s health and visits", hero, actions,
                Ui.responsive(upcoming, notes, -1, -1, 760, 18));
    }

    // =============== settings ===============
    public static Node settings() {
        VBox profile = new VBox(10, Ui.label("Profile", "card-title"),
                readOnly("Name", Session.name()),
                readOnly("Email", Session.email()),
                readOnly("Account", Session.subtitle()));
        profile.getStyleClass().add("card");

        CheckBox c1 = toggle("Appointment reminders", remind, v -> remind = v);
        CheckBox c2 = toggle("Doctor note alerts", notesAlert, v -> notesAlert = v);
        CheckBox c3 = toggle("Weekly email summary", emailSummary, v -> emailSummary = v);
        Button save = Ui.button("Save changes", "btn-primary", () -> Toast.show("Settings saved"));
        VBox prefs = new VBox(12, Ui.label("Notifications", "card-title"), c1, c2, c3, save);
        prefs.getStyleClass().add("card");

        return page("Settings", "Your account and notifications", Ui.responsive(profile, prefs, -1, -1, 700, 18));
    }

    private static VBox readOnly(String label, String value) {
        TextField tf = new TextField(value);
        tf.setEditable(false);
        tf.getStyleClass().add("field");
        return new VBox(4, Ui.label(label, "field-label"), tf);
    }

    private static CheckBox toggle(String text, boolean on, java.util.function.Consumer<Boolean> set) {
        CheckBox cb = new CheckBox(text);
        cb.setSelected(on);
        cb.selectedProperty().addListener((o, a, b) -> set.accept(b));
        return cb;
    }

    // =============== help ===============
    public static Node help() {
        VBox faq = new VBox(12,
                faqCard("How do I book an appointment?",
                        "Open Find Doctors, pick a doctor and a free time slot, describe what is wrong with your pet and send the request. The doctor then approves it."),
                faqCard("Why is a time slot greyed out?",
                        "That slot is already booked. A doctor cannot have two visits at the same time, and you cannot hold two visits at the same time with different doctors."),
                faqCard("What does Pending mean?",
                        "Your request was sent and the doctor has not approved it yet. You will see it as Approved once it is confirmed."),
                faqCard("Where do I find my doctor's notes?",
                        "Open Doctor Notes in the sidebar, or the Doctor's Notes tab on your dashboard."));

        VBox contact = new VBox(10, Ui.label("Need more help?", "card-title"),
                Ui.wrap("Our care team replies within one working day.", "muted-sm"),
                Ui.button("Contact support", "btn-primary", () -> Toast.show("Support request sent")));
        contact.getStyleClass().add("card");

        return page("Help & Support", "Answers to common questions", faq, contact);
    }

    private static Node faqCard(String q, String a) {
        VBox c = new VBox(6, Ui.wrap(q, "row-title"), Ui.wrap(a, "note-text"));
        c.getStyleClass().add("card");
        return c;
    }
}
