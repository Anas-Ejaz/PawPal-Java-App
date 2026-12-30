package com.mycompany.pawpal.data;

import com.mycompany.pawpal.model.Role;
import com.mycompany.pawpal.util.PasswordUtil;
import com.mycompany.pawpal.util.Session;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Central backend data service for PawPal.
 * Loads 100% of its data from XAMPP MySQL ("pawpal" database) — no hardcoded demo rows.
 * Import `database/pawpal_schema.sql` in phpMyAdmin to populate initial sample records.
 */
public final class SampleData {
    private SampleData() {}

    public static final String[] SLOTS = {
            "9:00 AM", "9:30 AM", "10:00 AM", "10:30 AM",
            "11:00 AM", "11:30 AM", "2:00 PM", "2:30 PM"
    };

    // Real current date (no longer hardcoded to "Dec 7")
    public static final String TODAY = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d"));
    public static final String TODAY_LONG = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"));

    private static int seq = 0;

    public enum Species { DOG, CAT, BUNNY }
    public enum Status { PENDING, APPROVED, DECLINED }

    // ==================== SIMPLE MODELS ====================

    public static class Doctor {
        public int id;
        public String email;
        public String name, initials, specialty, phone = "";
        public double km, rating;
        public int color;
        public boolean active = true;
        public boolean approved = true;

        public Doctor(String name, String specialty, double km, double rating, int color) {
            this.name = name;
            this.initials = SampleData.initials(name);
            this.specialty = specialty;
            this.km = km;
            this.rating = rating;
            this.color = color;
        }

        public Doctor(String name, String specialty, String email, double km, double rating, int color) {
            this(name, specialty, km, rating, color);
            this.email = email;
        }

        @Override public String toString() { return name + " (" + specialty + ")"; }
    }

    public static class Pet {
        public String id, name, breed, age, mood, owner, vaccines, deworm;
        public Species species;
        public int activityMin, goalMin;

        public Pet(String name, Species sp, String breed, String age, String mood, String owner,
                   int activityMin, int goalMin, String vaccines, String deworm) {
            this.id = "p" + (++seq);
            this.name = name;
            this.species = sp;
            this.breed = breed;
            this.age = age;
            this.mood = mood;
            this.owner = owner;
            this.activityMin = activityMin;
            this.goalMin = goalMin;
            this.vaccines = vaccines;
            this.deworm = deworm;
        }

        @Override public String toString() { return name + " (" + species + ")"; }
    }

    public static class Appt {
        public int id;
        public final Pet pet;
        public Doctor doctor;      // null for salon/grooming visits
        public final String place; // used when doctor == null
        public final String date, reason, issue;
        public String time;
        public Status status;

        public Appt(Pet pet, Doctor doctor, String place, String date, String time,
                    String reason, String issue, Status status) {
            this.pet = pet;
            this.doctor = doctor;
            this.place = place;
            this.date = date;
            this.time = time;
            this.reason = reason;
            this.issue = issue;
            this.status = status;
        }

        public String provider() { return doctor != null ? doctor.name : place; }
    }

    public static class Note {
        public int id;
        public final String doctor, date, text;
        public final Pet pet;

        public Note(String doctor, Pet pet, String date, String text) {
            this.doctor = doctor;
            this.pet = pet;
            this.date = date;
            this.text = text;
        }
    }

    public static class User {
        public final String email;
        public String password, name, subtitle;
        public final Role role;

        public User(String email, String password, Role role, String name, String subtitle) {
            this.email = email;
            this.password = password;
            this.role = role;
            this.name = name;
            this.subtitle = subtitle;
        }
    }

    public static class ChatMessage {
        public int id;
        public final String senderEmail, receiverEmail, senderName, receiverName, body, timeLabel;
        public boolean read;

        public ChatMessage(String senderEmail, String receiverEmail, String senderName, String receiverName,
                           String body, String timeLabel, boolean read) {
            this.senderEmail = senderEmail;
            this.receiverEmail = receiverEmail;
            this.senderName = senderName;
            this.receiverName = receiverName;
            this.body = body;
            this.timeLabel = timeLabel;
            this.read = read;
        }
    }

    // ==================== IN-MEMORY CACHE (loaded from MySQL) ====================

    public static final List<Doctor> DOCTORS = new ArrayList<>();   // approved = 1 in `doctors`
    public static final List<Doctor> SIGNUPS = new ArrayList<>();   // approved = 0 in `doctors`
    public static final List<Pet> PETS = new ArrayList<>();
    public static final List<Appt> APPTS = new ArrayList<>();
    public static final List<Note> NOTES = new ArrayList<>();
    public static final Map<String, User> USERS = new HashMap<>();
    public static final List<ChatMessage> MESSAGES = new ArrayList<>();

    // ==================== DATABASE HELPERS ====================

    private interface DbTask { void run() throws SQLException; }

    private static void runDb(DbTask task) {
        if (!Database.enabled) return;
        try {
            task.run();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    /** Connects to XAMPP MySQL, ensures tables exist, and loads all rows from the database. */
    public static void loadFromDatabase() {
        if (!Database.enabled) return;
        try {
            Database.createTables();
            refreshFromDatabase();
        } catch (SQLException e) {
            System.out.println("MySQL not available: " + e.getMessage());
        }
    }

    /** Reloads users, doctors, pending signups, patients, appointments, and notes from XAMPP MySQL. */
    public static void refreshFromDatabase() {
        if (!Database.enabled) return;
        try {
            List<User> dbUsers = UserDao.getAllUsers();
            USERS.clear();
            for (User u : dbUsers) USERS.put(u.email, u);

            List<Doctor> dbDoctors = DoctorDao.getAllDoctors();
            DOCTORS.clear();
            SIGNUPS.clear();
            Map<Integer, Doctor> doctorsById = new HashMap<>();
            for (Doctor d : dbDoctors) {
                doctorsById.put(d.id, d);
                if (d.approved) DOCTORS.add(d);
                else SIGNUPS.add(d);
            }

            List<Pet> dbPatients = PatientDao.getAllPatients();
            PETS.clear();
            PETS.addAll(dbPatients);

            Map<String, Pet> petsById = new HashMap<>();
            for (Pet p : PETS) petsById.put(p.id, p);

            APPTS.clear();
            APPTS.addAll(AppointmentDao.getAllAppointments(petsById, doctorsById));

            NOTES.clear();
            NOTES.addAll(NoteDao.getAllNotes(petsById));
        } catch (SQLException e) {
            System.out.println("Could not refresh from MySQL: " + e.getMessage());
        }
    }

    // ==================== HELPERS ====================

    public static String initials(String name) {
        if (name == null || name.isBlank()) return "?";
        String n = name.replaceFirst("^Dr\\.\\s*", "").trim();
        String[] parts = n.split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "?";
        String s = parts[0].substring(0, 1);
        if (parts.length > 1) s += parts[1].substring(0, 1);
        return s.toUpperCase();
    }

    public static Doctor findDoctorByName(String name) {
        if (name == null) return null;
        for (Doctor d : DOCTORS) if (d.name.equalsIgnoreCase(name.trim())) return d;
        return null;
    }

    public static Doctor currentDoctor() {
        for (Doctor d : DOCTORS) if (d.name.equals(Session.name())) return d;
        return DOCTORS.isEmpty() ? null : DOCTORS.get(0);
    }

    // ==================== AUTH & PROFILE ====================

    public static User authenticate(String email, String password, Role role) {
        User u = USERS.get(email == null ? "" : email.trim().toLowerCase());
        boolean ok = u != null && password != null && u.password.equals(PasswordUtil.hash(password)) && u.role == role;
        return ok ? u : null;
    }

    /** Registers a new Doctor or Owner account directly in MySQL. Returns error message or null. */
    public static String register(Role role, String name, String email, String password, String specialty) {
        String key = email.trim().toLowerCase();
        if (USERS.containsKey(key)) return "An account with this email already exists.";

        User user;
        if (role == Role.DOCTOR) {
            String full = name.trim().startsWith("Dr.") ? name.trim() : "Dr. " + name.trim();
            user = new User(key, PasswordUtil.hash(password), Role.DOCTOR, full, specialty.trim());
            USERS.put(key, user);
            Doctor doc = new Doctor(full, specialty.trim(), key, 2.0, 4.5, (DOCTORS.size() + SIGNUPS.size()) % 5);
            doc.approved = true;
            DOCTORS.add(doc);
            runDb(() -> {
                UserDao.addUser(user);
                DoctorDao.addDoctor(doc);
            });
        } else {
            for (User u : USERS.values()) {
                if (u.role == Role.OWNER && u.name.equalsIgnoreCase(name.trim())) {
                    return "That name is already used by another owner.";
                }
            }
            user = new User(key, PasswordUtil.hash(password), Role.OWNER, name.trim(), "Pet Parent");
            USERS.put(key, user);
            runDb(() -> {
                UserDao.addUser(user);
                OwnerDao.addOwnerIfMissing(user.email, user.name, "", "");
            });
        }
        return null;
    }

    public static String updateProfile(String email, String newName, String newSubtitle) {
        User u = USERS.get(email);
        if (u == null) return "User not found.";
        String oldName = u.name;
        u.name = newName.trim();
        u.subtitle = newSubtitle.trim();
        Session.login(u.role, u.email, u.name, u.subtitle);

        if (u.role == Role.OWNER && !oldName.equals(u.name)) {
            for (Pet p : PETS) {
                if (p.owner.equals(oldName)) {
                    p.owner = u.name;
                    runDb(() -> PatientDao.updatePatient(p));
                }
            }
        }
        runDb(() -> UserDao.updateUserProfile(u.email, u.name, u.subtitle));
        return null;
    }

    public static String changePassword(String email, String currentPassword, String newPassword) {
        User u = USERS.get(email);
        if (u == null) return "User not found.";
        if (!u.password.equals(PasswordUtil.hash(currentPassword))) return "Current password is incorrect.";
        String newHash = PasswordUtil.hash(newPassword);
        u.password = newHash;
        runDb(() -> UserDao.updatePassword(email, newHash));
        return null;
    }

    // ==================== PET / PATIENT CRUD ====================

    public static Pet addPet(String owner, String name, Species sp, String breed, String age) {
        Pet p = new Pet(name, sp, breed, age, "Happy & playful", owner, 0, 60, "Not set", "Not set");
        p.id = "n" + System.currentTimeMillis();
        PETS.add(p);
        runDb(() -> PatientDao.addPatient(p));
        return p;
    }

    public static void updatePet(Pet p, String name, Species sp, String breed, String age) {
        p.name = name;
        p.species = sp;
        p.breed = breed;
        p.age = age;
        runDb(() -> PatientDao.updatePatient(p));
    }

    public static void updatePetHealth(Pet p, String mood, int activityMin, int goalMin, String vaccines, String deworm) {
        p.mood = mood;
        p.activityMin = activityMin;
        p.goalMin = goalMin;
        p.vaccines = vaccines;
        p.deworm = deworm;
        runDb(() -> PatientDao.updatePatient(p));
    }

    public static void deletePet(Pet p) {
        PETS.remove(p);
        APPTS.removeIf(a -> a.pet == p);
        NOTES.removeIf(n -> n.pet == p);
        runDb(() -> PatientDao.deletePatient(p.id));
    }

    public static String transferPet(Pet p, String email) {
        User u = USERS.get(email == null ? "" : email.trim().toLowerCase());
        if (u == null) return "No account found with that email.";
        if (u.role != Role.OWNER) return "That account is not a pet owner.";
        if (u.name.equals(p.owner)) return "You already own this pet.";
        p.owner = u.name;
        runDb(() -> PatientDao.updatePatient(p));
        return null;
    }

    // ==================== DOCTOR CRUD & SIGNUPS (MySQL `doctors` table) ====================

    public static Doctor addDoctor(String name, String specialty, String phone, double km, double rating) {
        String full = name.trim().startsWith("Dr.") ? name.trim() : "Dr. " + name.trim();
        Doctor d = new Doctor(full, specialty.trim(), km, rating, DOCTORS.size() % 5);
        d.phone = phone == null ? "" : phone.trim();
        d.approved = true;
        DOCTORS.add(d);
        runDb(() -> DoctorDao.addDoctor(d));
        return d;
    }

    public static void updateDoctor(Doctor d, String name, String specialty, String phone, double km, double rating, boolean active) {
        d.name = name.trim().startsWith("Dr.") ? name.trim() : "Dr. " + name.trim();
        d.initials = initials(d.name);
        d.specialty = specialty.trim();
        d.phone = phone == null ? "" : phone.trim();
        d.km = km;
        d.rating = rating;
        d.active = active;
        runDb(() -> DoctorDao.updateDoctor(d));
    }

    public static void toggleDoctorActive(Doctor d) {
        d.active = !d.active;
        runDb(() -> DoctorDao.setDoctorActive(d.id, d.active));
    }

    public static void deleteDoctor(Doctor d) {
        DOCTORS.remove(d);
        SIGNUPS.remove(d);
        runDb(() -> DoctorDao.deleteDoctor(d.id));
    }

    /** Approves a pending doctor signup (sets approved = 1 in MySQL `doctors` table). */
    public static void approveSignup(Doctor pending) {
        pending.approved = true;
        pending.active = true;
        SIGNUPS.remove(pending);
        if (!DOCTORS.contains(pending)) DOCTORS.add(pending);
        runDb(() -> DoctorDao.approveDoctor(pending.id));
    }

    /** Declines a pending doctor signup (removes row from MySQL `doctors` table). */
    public static void declineSignup(Doctor pending) {
        SIGNUPS.remove(pending);
        runDb(() -> DoctorDao.deleteDoctor(pending.id));
    }

    // ==================== APPOINTMENTS & SCHEDULE ====================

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
        for (Appt a : APPTS) {
            if (a.status == Status.APPROVED && a.doctor == d && a.date.equals(TODAY) && a.time.equals(time)) {
                return a;
            }
        }
        return null;
    }

    public static List<Appt> approvedFor(Doctor d) {
        return APPTS.stream()
                .filter(a -> a.status == Status.APPROVED && a.doctor == d && a.date.equals(TODAY))
                .sorted(Comparator.comparingInt((Appt a) -> slotIndex(a.time)))
                .collect(Collectors.toList());
    }

    public static List<Appt> pendingFor(Doctor d) {
        return APPTS.stream()
                .filter(a -> a.status == Status.PENDING && a.doctor == d)
                .sorted(Comparator.comparingInt((Appt a) -> slotIndex(a.time)))
                .collect(Collectors.toList());
    }

    public static Appt visitOf(Pet p) {
        for (Appt a : APPTS) {
            if (a.pet == p && a.status == Status.APPROVED && a.doctor != null && a.date.equals(TODAY)) return a;
        }
        return null;
    }

    public static boolean isFree(Doctor d, String t) { return d != null && d.active && bookedAt(d, t) == null; }

    public static boolean ownerBusy(String owner, String time, Appt except) {
        for (Appt a : APPTS) {
            if (a != except && a.status == Status.APPROVED && a.date.equals(TODAY)
                    && a.time.equals(time) && a.pet.owner.equals(owner)) return true;
        }
        return false;
    }

    public static String conflictMessage(Appt a) {
        if (a.doctor == null) return null;
        if (!a.doctor.active) return a.doctor.name + " is on leave.";
        if (bookedAt(a.doctor, a.time) != null) return a.time + " is already booked. Pick another time.";
        if (ownerBusy(a.pet.owner, a.time, a)) return a.pet.owner + " already has a visit at " + a.time + ".";
        return null;
    }

    public static String addRequest(Pet pet, Doctor d, String time, String issue) {
        if (d == null) return "Please select a doctor.";
        if (!d.active) return d.name + " is on leave.";
        if (bookedAt(d, time) != null) return "That slot was just taken.";
        for (Appt a : APPTS) {
            if (a.status != Status.DECLINED && a.doctor != d && a.doctor != null && a.date.equals(TODAY)
                    && a.time.equals(time) && a.pet.owner.equals(pet.owner)) {
                return "You already have an appointment at " + time + " with another doctor.";
            }
        }
        Appt appt = new Appt(pet, d, null, TODAY, time, "Vet Visit", issue, Status.PENDING);
        APPTS.add(appt);
        runDb(() -> AppointmentDao.addAppointment(appt));
        return null;
    }

    public static String bookAppointment(Pet pet, Doctor d, String time, String issue) {
        return addRequest(pet, d, time, issue);
    }

    public static String approve(Appt a) {
        String msg = conflictMessage(a);
        if (msg != null) return msg;
        a.status = Status.APPROVED;
        runDb(() -> AppointmentDao.updateAppointment(a));
        return null;
    }

    public static void decline(Appt a) {
        a.status = Status.DECLINED;
        runDb(() -> AppointmentDao.updateAppointment(a));
    }

    public static void cancelAppointment(Appt a) {
        APPTS.remove(a);
        if (a.id > 0) runDb(() -> AppointmentDao.deleteAppointment(a.id));
    }

    public static String moveToNextFree(Appt a) {
        for (String s : SLOTS) {
            if (isFree(a.doctor, s) && !ownerBusy(a.pet.owner, s, a)) {
                a.time = s;
                runDb(() -> AppointmentDao.updateAppointment(a));
                return s;
            }
        }
        return null;
    }

    public static Doctor reassign(Appt a) {
        for (Doctor d : DOCTORS) {
            if (d != a.doctor && isFree(d, a.time)) {
                a.doctor = d;
                runDb(() -> AppointmentDao.updateAppointment(a));
                return d;
            }
        }
        return null;
    }

    // ==================== MEDICAL NOTES ====================

    public static void addNote(Doctor d, Pet p, String text) {
        Note n = new Note(d.name, p, TODAY, text.trim());
        NOTES.add(0, n);
        runDb(() -> NoteDao.addNote(n, d));
    }

    public static int notesSent(Doctor d) {
        return (int) NOTES.stream().filter(n -> n.doctor.equals(d.name) && n.date.equals(TODAY)).count();
    }

    public static List<Note> notesFor(String owner) {
        return NOTES.stream().filter(n -> n.pet.owner.equals(owner)).collect(Collectors.toList());
    }

    // ==================== CHAT SYSTEM (MySQL-backed) ====================

    public static List<User> getChatContacts(Role myRole) {
        List<User> list = new ArrayList<>();
        String myEmail = Session.email();
        for (User u : USERS.values()) {
            if (u.email.equals(myEmail)) continue;
            if (myRole == Role.OWNER && u.role == Role.DOCTOR) list.add(u);
            else if (myRole == Role.DOCTOR && u.role == Role.OWNER) list.add(u);
            else if (myRole == Role.ADMIN && u.role != Role.ADMIN) list.add(u);
        }
        list.sort(Comparator.comparing(u -> u.name));
        return list;
    }

    public static List<ChatMessage> getConversation(String emailA, String emailB) {
        if (Database.enabled && Database.isConnected()) {
            try {
                return MessageDao.getConversation(emailA, emailB);
            } catch (SQLException e) {
                System.out.println("Chat load error: " + e.getMessage());
            }
        }
        return MESSAGES.stream()
                .filter(m -> (m.senderEmail.equals(emailA) && m.receiverEmail.equals(emailB))
                        || (m.senderEmail.equals(emailB) && m.receiverEmail.equals(emailA)))
                .collect(Collectors.toList());
    }

    public static ChatMessage sendChatMessage(String senderEmail, String senderName,
                                              String receiverEmail, String receiverName, String body) {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a"));
        ChatMessage m = new ChatMessage(senderEmail, receiverEmail, senderName, receiverName, body.trim(), time, false);
        MESSAGES.add(m);
        runDb(() -> MessageDao.sendMessage(m));
        return m;
    }

    public static void markConversationRead(String myEmail, String otherEmail) {
        for (ChatMessage m : MESSAGES) {
            if (m.receiverEmail.equals(myEmail) && m.senderEmail.equals(otherEmail)) {
                m.read = true;
            }
        }
        runDb(() -> MessageDao.markConversationRead(myEmail, otherEmail));
    }

    public static int getUnreadCount(String myEmail, String fromEmail) {
        if (Database.enabled && Database.isConnected()) {
            try {
                return MessageDao.getUnreadCount(myEmail, fromEmail);
            } catch (SQLException ignored) {}
        }
        return (int) MESSAGES.stream()
                .filter(m -> m.receiverEmail.equals(myEmail) && m.senderEmail.equals(fromEmail) && !m.read)
                .count();
    }

    // ==================== STATS ====================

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
}
