package com.mycompany.pawpal.data;
import com.mycompany.pawpal.util.PasswordUtil;
import com.mycompany.pawpal.util.Session;

import java.sql.SQLException;
import com.mycompany.pawpal.model.Role;

import java.util.*;
import java.util.stream.Collectors;

/**
 * TEMPORARY local sample data + simple rules for the frontend preview.
 * Later: replace every call to this class with your service interfaces
 * (AppointmentService, PetService, ...) and move the rules to ScheduleRules.
 */
public final class SampleData {
    private SampleData() {}

    public static final String[] SLOTS = {"9:00 AM", "9:30 AM", "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM", "2:00 PM", "2:30 PM"};
    public static final String TODAY = "Dec 7";
    public static final String TODAY_LONG = "Mon, Dec 7";
    private static int seq = 0;   // gives every sample pet an id (p1, p2, ...)

    public enum Species { DOG, CAT, BUNNY }
    public enum Status { PENDING, APPROVED, DECLINED }

    // ---------- models (move to com.pawpal.model later) ----------
    public static class Doctor {
        public final String name, initials, specialty;
        public final double km, rating;
        public final int color;
        public boolean active = true;
        Doctor(String name, String specialty, double km, double rating, int color) {
            this.name = name; this.initials = SampleData.initials(name); this.specialty = specialty;
            this.km = km; this.rating = rating; this.color = color;
        }
    }

    public static class Pet {
        public String id, name, breed, age, mood, owner, vaccines, deworm;
        public Species species;
        public int activityMin, goalMin;
        Pet(String name, Species sp, String breed, String age, String mood, String owner,
            int activityMin, int goalMin, String vaccines, String deworm) {
            this.id = "p" + (++seq);
            this.name = name; this.species = sp; this.breed = breed; this.age = age; this.mood = mood;
            this.owner = owner; this.activityMin = activityMin; this.goalMin = goalMin;
            this.vaccines = vaccines; this.deworm = deworm;
        }
    }

    public static class Appt {
        public final Pet pet;
        public Doctor doctor;      // null for salon visits
        public final String place; // used when doctor == null
        public final String date, reason, issue;
        public String time;
        public Status status;
        Appt(Pet pet, Doctor doctor, String place, String date, String time, String reason, String issue, Status st) {
            this.pet = pet; this.doctor = doctor; this.place = place; this.date = date;
            this.time = time; this.reason = reason; this.issue = issue; this.status = st;
        }
        public String provider() { return doctor != null ? doctor.name : place; }
    }

    public static class Note {
        public final String doctor, date, text;
        public final Pet pet;
        Note(String doctor, Pet pet, String date, String text) {
            this.doctor = doctor; this.pet = pet; this.date = date; this.text = text;
        }
    }

    public static class Signup {
        public final String name, initials, specialty;
        Signup(String name, String specialty) {
            this.name = name; this.initials = SampleData.initials(name); this.specialty = specialty;
        }
    }

    public static class User {
        public final String email, password, name, subtitle;
        public final Role role;
        User(String email, String password, Role role, String name, String subtitle) {
            this.email = email; this.password = password; this.role = role; this.name = name; this.subtitle = subtitle;
        }
    }

    // ---------- data ----------
    public static final List<Doctor> DOCTORS = new ArrayList<>();
    public static final List<Pet> PETS = new ArrayList<>();
    public static final List<Appt> APPTS = new ArrayList<>();
    public static final List<Note> NOTES = new ArrayList<>();
    public static final List<Signup> SIGNUPS = new ArrayList<>();
    public static final Map<String, User> USERS = new HashMap<>();

    static {
        Doctor chloe = new Doctor("Dr. Fatima Naeem", "General & Dental", 1.2, 4.9, 0);
        Doctor marcus = new Doctor("Dr. Murtaza Qureshi", "Surgery & Ortho", 2.4, 4.8, 1);
        Doctor hina = new Doctor("Dr. Hina ", "Cats & Exotics", 3.1, 4.9, 2);
        DOCTORS.addAll(List.of(chloe, marcus, hina));

        Pet bella = new Pet("Bella", Species.DOG, "Golden Retriever", "3 years, 2 months", "Happy & playful", "Fatima", 43, 60, "Up to date", "Due in 20 days");
        Pet luna = new Pet("Luna", Species.CAT, "British Shorthair", "2 years", "Calm & curious", "Fatima", 25, 40, "Up to date", "Due in 6 days");
        Pet coco = new Pet("Coco", Species.BUNNY, "Holland Lop", "8 months", "Sleepy & sweet", "Fatima", 18, 30, "Due in 2 weeks", "Not needed");
        Pet mochi = new Pet("Mochi", Species.DOG, "French Bulldog", "4 years", "Itchy today", "Sophia Chen", 30, 60, "Up to date", "Due in 40 days");
        Pet peanut = new Pet("Peanut", Species.DOG, "Pomeranian", "5 years", "Limping a bit", "Clara Hughes", 12, 45, "Up to date", "Due in 12 days");
        Pet max = new Pet("Max", Species.DOG, "Labrador", "6 years", "Calm", "Liam Brooks", 40, 60, "Up to date", "Due in 30 days");
        Pet rocky = new Pet("Rocky", Species.DOG, "Beagle", "3 years", "Recovering", "Nina Patel", 20, 45, "Due in 5 days", "Up to date");
        Pet oscar = new Pet("Oscar", Species.CAT, "Tabby Cat", "1 year", "Sneezy", "Daniel Park", 22, 40, "Up to date", "Due in 18 days");
        PETS.addAll(List.of(bella, luna, coco, mochi, peanut, max, rocky, oscar));

        add(mochi, chloe, "9:30 AM", "Skin Check", "Itchy skin on the belly for a week", Status.APPROVED);
        add(bella, chloe, "10:00 AM", "Vet Checkup", "Annual checkup and ear cleaning", Status.APPROVED);
        add(peanut, chloe, "11:00 AM", "Leg Exam", "Limping on the back left leg", Status.APPROVED);
        add(max, marcus, "10:00 AM", "Dental Check", "Bad breath and tartar", Status.APPROVED);
        add(rocky, marcus, "11:00 AM", "Surgery Follow-up", "Post-surgery follow-up", Status.APPROVED);
        add(oscar, hina, "9:30 AM", "Vaccination", "Annual vaccination", Status.APPROVED);
        add(coco, hina, "10:30 AM", "Weight Check", "Nail trim and weight check", Status.APPROVED);
        add(luna, chloe, "10:00 AM", "Vet Visit", "Not eating well and hiding since yesterday", Status.PENDING); // deliberate conflict
        add(coco, chloe, "11:30 AM", "Vet Visit", "Front teeth look long, chewing less", Status.PENDING);
        add(oscar, chloe, "2:00 PM", "Vet Visit", "Sneezing and watery eyes", Status.PENDING);
        APPTS.add(new Appt(bella, null, "Paws & Care Salon", "Dec 12", "2:00 PM", "Grooming", "Full groom", Status.APPROVED));

        NOTES.add(new Note("Dr. Fatima Naeem", bella, "Nov 28", "Mild ear irritation. Clean weekly with the vet-approved solution and skip swimming for 10 days."));
        NOTES.add(new Note("Dr. Hina", luna, "Nov 20", "Healthy weight. Offer wet food twice daily and keep fresh water nearby."));

        SIGNUPS.add(new Signup("Dr. Omar Sheikh", "Dermatology"));
        SIGNUPS.add(new Signup("Dr. Zara Anas", "Feline Medicine"));

        USERS.put("admin@pawpal.local", new User("admin@pawpal.local", PasswordUtil.hash("demo123"), Role.ADMIN, "Fatima Naeem", "Clinic Admin"));
        USERS.put("doctor@pawpal.local", new User("doctor@pawpal.local", PasswordUtil.hash("demo123"), Role.DOCTOR, "Dr. Fatima Naeem", "General & Dental"));
        USERS.put("owner@pawpal.local", new User("owner@pawpal.local", PasswordUtil.hash("demo123"), Role.OWNER, "Fatima", "Pet Parent"));
    }

    private static void add(Pet p, Doctor d, String time, String reason, String issue, Status s) {
        APPTS.add(new Appt(p, d, null, TODAY, time, reason, issue, s));
    }

        // ---------- messages (frontend preview only) ----------
    public static class Msg {
        public final String text, time;
        public final boolean mine;
        Msg(String text, String time, boolean mine) { this.text = text; this.time = time; this.mine = mine; }
    }

    public static class Convo {
        public final String contact, subtitle;
        public final List<Msg> msgs = new ArrayList<>();
        Convo(String contact, String subtitle) { this.contact = contact; this.subtitle = subtitle; }
    }

    public static final List<Convo> OWNER_CONVOS = new ArrayList<>();
    public static final List<Convo> DOCTOR_CONVOS = new ArrayList<>();

    static {
        Convo c1 = new Convo("Dr. Fatima Naeem", "General & Dental");
        c1.msgs.add(new Msg("Hi Fatima, Bella's ear looks much better. Keep up the weekly cleaning.", "Nov 28", false));
        c1.msgs.add(new Msg("Thank you, doctor! Should we still skip swimming?", "Nov 28", true));
        c1.msgs.add(new Msg("Yes, please skip it for 10 days.", "Nov 28", false));
        Convo c2 = new Convo("Dr. Hina", "Cats & Exotics");
        c2.msgs.add(new Msg("Luna's weight is perfect. Wet food twice a day is enough.", "Nov 20", false));
        c2.msgs.add(new Msg("Great, thanks!", "Nov 20", true));
        OWNER_CONVOS.addAll(List.of(c1, c2));

        Convo d1 = new Convo("Zaraa", "Owner of Bella, Luna and Coco");
        d1.msgs.add(new Msg("Luna has not eaten since yesterday, can you see her today?", "9:05 AM", false));
        d1.msgs.add(new Msg("I will check the schedule and get back to you shortly.", "9:12 AM", true));
        Convo d2 = new Convo("Daniel Park", "Owner of Oscar");
        d2.msgs.add(new Msg("Oscar keeps sneezing. Is 2:00 PM available?", "8:40 AM", false));
        Convo d3 = new Convo("Sophia Chen", "Owner of Mochi");
        d3.msgs.add(new Msg("Thank you for the skin check. The cream is working.", "Yesterday", false));
        DOCTOR_CONVOS.addAll(List.of(d1, d2, d3));
        loadFromDatabase();
    }

    public static void sendMessage(Convo c, String text) { c.msgs.add(new Msg(text, "Just now", true)); }
    
    // ---------- helpers ----------
    public static String initials(String name) {
        String n = name.replaceFirst("^Dr\\.\\s*", "").trim();
        String[] parts = n.split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "?";
        String s = parts[0].substring(0, 1);
        if (parts.length > 1) s += parts[1].substring(0, 1);
        return s.toUpperCase();
    }

    public static Doctor currentDoctor() {
        for (Doctor d : DOCTORS) if (d.name.equals(Session.name())) return d;
        return DOCTORS.get(0);
    }

    // ---------- database helpers ----------
    private interface DbTask { void run() throws SQLException; }

    /** Runs one database task. If MySQL is off, the app keeps working with in-memory data. */
    private static void db(DbTask task) {
        if (!Database.enabled) return;
        try { task.run(); }
        catch (SQLException e) { System.out.println("Database error: " + e.getMessage()); }
    }

    /** Runs once at start-up: creates the tables, seeds the sample data the first time, then loads everything. */
    private static void loadFromDatabase() {
        if (!Database.enabled) return;
        try {
            Database.createTables();
            if (UserDao.count() == 0) {                       // first run: save the sample data
                for (User u : USERS.values()) UserDao.insert(u);
                for (Pet p : PETS) PetDao.insert(p);
            }
            for (User u : UserDao.findAll()) {                // users (and doctors) saved earlier
                USERS.put(u.email, u);
                boolean known = DOCTORS.stream().anyMatch(d -> d.name.equals(u.name));
                if (u.role == Role.DOCTOR && !known)
                    DOCTORS.add(new Doctor(u.name, u.subtitle, 2.0, 4.5, DOCTORS.size() % 5));
            }
            Map<String, Pet> sample = new HashMap<>();        // keep the same Pet objects, so appointments still point to them
            for (Pet p : PETS) sample.put(p.id, p);
            List<Pet> saved = PetDao.findAll();
            PETS.clear();
            for (Pet row : saved) {
                Pet p = sample.getOrDefault(row.id, row);
                p.name = row.name; p.species = row.species; p.breed = row.breed; p.age = row.age; p.mood = row.mood;
                p.owner = row.owner; p.activityMin = row.activityMin; p.goalMin = row.goalMin;
                p.vaccines = row.vaccines; p.deworm = row.deworm;
                PETS.add(p);
            }
            APPTS.removeIf(a -> !PETS.contains(a.pet));       // schedules of deleted pets disappear
            NOTES.removeIf(n -> !PETS.contains(n.pet));
        } catch (SQLException e) {
            System.out.println("MySQL not available, using sample data only: " + e.getMessage());
        }
    }

    // ---------- auth ----------
    public static User authenticate(String email, String password, Role role) {
        User u = USERS.get(email == null ? "" : email.trim().toLowerCase());
        boolean ok = u != null && password != null && u.password.equals(PasswordUtil.hash(password)) && u.role == role;
        return ok ? u : null;
    }

    /** Sign up (doctor or pet owner). Returns an error message, or null when it worked. */
    public static String register(Role role, String name, String email, String password, String specialty) {
        String key = email.trim().toLowerCase();
        if (USERS.containsKey(key)) return "An account with this email already exists.";
        User user;
        if (role == Role.DOCTOR) {
            String full = "Dr. " + name.trim();
            user = new User(key, PasswordUtil.hash(password), Role.DOCTOR, full, specialty.trim());
            DOCTORS.add(new Doctor(full, specialty.trim(), 2.0, 4.5, DOCTORS.size() % 5));
        } else {
            for (User u : USERS.values())
                if (u.role == Role.OWNER && u.name.equalsIgnoreCase(name.trim())) return "That name is already used by another owner.";
            user = new User(key, PasswordUtil.hash(password), Role.OWNER, name.trim(), "Pet Parent");
        }
        USERS.put(key, user);
        db(() -> UserDao.insert(user));
        return null;
    }

    // ---------- PET CRUD (each change goes to MySQL) ----------
    // CREATE
    public static Pet addPet(String owner, String name, Species sp, String breed, String age) {
        Pet p = new Pet(name, sp, breed, age, "Happy & playful", owner, 0, 60, "Not set", "Not set");
        p.id = "n" + System.currentTimeMillis();
        PETS.add(p);
        db(() -> PetDao.insert(p));
        return p;
    }
    // UPDATE
    public static void updatePet(Pet p, String name, Species sp, String breed, String age) {
        p.name = name; p.species = sp; p.breed = breed; p.age = age;
        db(() -> PetDao.update(p));
    }
    // DELETE (its appointments and notes are removed too)
    public static void deletePet(Pet p) {
        PETS.remove(p);
        APPTS.removeIf(a -> a.pet == p);
        NOTES.removeIf(n -> n.pet == p);
        db(() -> PetDao.delete(p.id));
    }
    // TRANSFER OWNERSHIP: appointments and notes point to the Pet, so they move with it automatically
    public static String transferPet(Pet p, String email) {
        User u = USERS.get(email == null ? "" : email.trim().toLowerCase());
        if (u == null) return "No account found with that email.";
        if (u.role != Role.OWNER) return "That account is not a pet owner.";
        if (u.name.equals(p.owner)) return "You already own this pet.";
        p.owner = u.name;
        db(() -> PetDao.update(p));
        return null;
    }

    // ---------- queries ----------
    public static List<Pet> petsOf(String owner) {
        return PETS.stream().filter(p -> p.owner.equals(owner)).collect(Collectors.toList());
    }
    public static List<Appt> apptsOf(Pet p) {
        return APPTS.stream().filter(a -> a.pet == p && a.status != Status.DECLINED).collect(Collectors.toList());
    }
    public static List<Appt> upcomingOf(String owner) {
        return APPTS.stream().filter(a -> a.pet.owner.equals(owner) && a.status != Status.DECLINED).collect(Collectors.toList());
    }
    public static int slotIndex(String t) { return Arrays.asList(SLOTS).indexOf(t); }

    public static Appt bookedAt(Doctor d, String time) {
        for (Appt a : APPTS)
            if (a.status == Status.APPROVED && a.doctor == d && a.date.equals(TODAY) && a.time.equals(time)) return a;
        return null;
    }
    public static List<Appt> approvedFor(Doctor d) {
        return APPTS.stream().filter(a -> a.status == Status.APPROVED && a.doctor == d && a.date.equals(TODAY))
                .sorted(Comparator.comparingInt((Appt a) -> slotIndex(a.time))).collect(Collectors.toList());
    }
    public static List<Appt> pendingFor(Doctor d) {
        return APPTS.stream().filter(a -> a.status == Status.PENDING && a.doctor == d)
                .sorted(Comparator.comparingInt((Appt a) -> slotIndex(a.time))).collect(Collectors.toList());
    }
    public static Appt visitOf(Pet p) {
        for (Appt a : APPTS)
            if (a.pet == p && a.status == Status.APPROVED && a.doctor != null && a.date.equals(TODAY)) return a;
        return null;
    }
    public static int notesSent(Doctor d) {
        return (int) NOTES.stream().filter(n -> n.doctor.equals(d.name) && n.date.equals(TODAY)).count();
    }
    public static List<Note> notesFor(String owner) {
        return NOTES.stream().filter(n -> n.pet.owner.equals(owner)).collect(Collectors.toList());
    }
    public static int activeDoctors() { return (int) DOCTORS.stream().filter(d -> d.active).count(); }
    public static int bookedSlots() {
        return (int) APPTS.stream().filter(a -> a.status == Status.APPROVED && a.doctor != null && a.date.equals(TODAY)).count();
    }
    public static int totalSlots() { return DOCTORS.size() * SLOTS.length; }
    public static int overlapCount() {
        int n = 0;
        for (Appt a : APPTS) if (a.status == Status.PENDING && conflictMessage(a) != null) n++;
        return n;
    }

    // ---------- scheduling rules (frontend preview only) ----------
    public static boolean isFree(Doctor d, String t) { return d.active && bookedAt(d, t) == null; }

    public static String nextFree(Doctor d) {
        for (String s : SLOTS) if (isFree(d, s)) return s;
        return null;
    }
    public static boolean ownerBusy(String owner, String time, Appt except) {
        for (Appt a : APPTS)
            if (a != except && a.status == Status.APPROVED && a.date.equals(TODAY) && a.time.equals(time) && a.pet.owner.equals(owner)) return true;
        return false;
    }
    public static String conflictMessage(Appt a) {
        if (a.doctor == null) return null;
        if (!a.doctor.active) return a.doctor.name + " is on leave.";
        if (bookedAt(a.doctor, a.time) != null) return a.time + " is already booked. Pick another time.";
        if (ownerBusy(a.pet.owner, a.time, a)) return a.pet.owner + " already has a visit at " + a.time + ".";
        return null;
    }
    /** error message or null */
    public static String approve(Appt a) {
        String msg = conflictMessage(a);
        if (msg != null) return msg;
        a.status = Status.APPROVED;
        return null;
    }
    public static void decline(Appt a) { a.status = Status.DECLINED; }

    public static String moveToNextFree(Appt a) {
        for (String s : SLOTS)
            if (isFree(a.doctor, s) && !ownerBusy(a.pet.owner, s, a)) { a.time = s; return s; }
        return null;
    }
    /** error message or null
     * @param pet
     * @param d
     * @param time
     * @param issue
     * @return  */
    public static String addRequest(Pet pet, Doctor d, String time, String issue) {
        if (!d.active) return d.name + " is on leave.";
        if (bookedAt(d, time) != null) return "That slot was just taken.";
        for (Appt a : APPTS)
            if (a.status != Status.DECLINED && a.doctor != d && a.doctor != null && a.date.equals(TODAY)
                    && a.time.equals(time) && a.pet.owner.equals(pet.owner))
                return "You already have an appointment at " + time + " with another doctor.";
        APPTS.add(new Appt(pet, d, null, TODAY, time, "Vet Visit", issue, Status.PENDING));
        return null;
    }
    /** next active doctor free at the same slot, or null
     * @param a
     * @return  */
    public static Doctor reassign(Appt a) {
        for (Doctor d : DOCTORS)
            if (d != a.doctor && isFree(d, a.time)) { a.doctor = d; return d; }
        return null;
    }
    public static void addNote(Doctor d, Pet p, String text) { NOTES.add(0, new Note(d.name, p, TODAY, text)); }

    public static void approveSignup(Signup s) {
        DOCTORS.add(new Doctor(s.name, s.specialty, 2.0, 4.5, DOCTORS.size() % 5));
        SIGNUPS.remove(s);
    }
    public static void declineSignup(Signup s) { SIGNUPS.remove(s); }
}
