package com.mycompany.pawpal.data;

import com.mycompany.pawpal.data.SampleData.Doctor;
import com.mycompany.pawpal.data.SampleData.Pet;
import com.mycompany.pawpal.data.SampleData.Species;
import com.mycompany.pawpal.model.Role;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleDataTest {

    @BeforeAll
    static void noDatabase() {
        Database.enabled = false;   // test only the Java logic, never the real MySQL
    }

    private static String newOwner(String tag) {
        String email = tag + System.nanoTime() + "@test.com";
        assertNull(SampleData.register(Role.OWNER, "Owner " + tag + System.nanoTime(), email, "secret1", ""));
        return email;
    }

    private static Doctor newDoctor(String name) {
        return SampleData.addDoctor(name, "General", "0300-0000000", 1.5, 4.8);
    }

    // ---------- authentication ----------
    @Test
    void newOwnerCanSignUpAndLogIn() {
        String email = newOwner("login");
        assertNotNull(SampleData.authenticate(email, "secret1", Role.OWNER));
    }

    @Test
    void wrongPasswordOrRoleIsRejected() {
        String email = newOwner("badpw");
        assertNull(SampleData.authenticate(email, "wrong", Role.OWNER));
        assertNull(SampleData.authenticate(email, "secret1", Role.DOCTOR));
    }

    @Test
    void newDoctorCanSignUpAndLogIn() {
        String email = "doc" + System.nanoTime() + "@test.com";
        assertNull(SampleData.register(Role.DOCTOR, "Test Doctor", email, "secret1", "Dental"));
        assertNotNull(SampleData.authenticate(email, "secret1", Role.DOCTOR));
    }

    @Test
    void sameEmailCannotSignUpTwice() {
        String email = newOwner("dup");
        assertNotNull(SampleData.register(Role.OWNER, "Someone Else", email, "secret1", ""));
    }

    @Test
    void storedPasswordIsHashed() {
        String email = newOwner("hash");
        assertNotEquals("secret1", SampleData.USERS.get(email).password);
    }

    // ---------- pet CRUD ----------
    @Test
    void addPetShowsUnderItsOwner() {
        Pet p = SampleData.addPet("Zoe Test", "Rex", Species.DOG, "Husky", "2 years");
        assertTrue(SampleData.petsOf("Zoe Test").contains(p));
    }

    @Test
    void updatePetChangesItsData() {
        Pet p = SampleData.addPet("Upd Owner", "Old", Species.CAT, "Persian", "1 year");
        SampleData.updatePet(p, "New", Species.DOG, "Lab", "3 years");
        assertEquals("New", p.name);
        assertEquals(Species.DOG, p.species);
    }

    @Test
    void deletePetRemovesItAndItsAppointments() {
        Doctor d = newDoctor("Dr. Del Test");
        Pet p = SampleData.addPet("Del Owner", "Gone", Species.DOG, "Pug", "4 years");
        assertNull(SampleData.addRequest(p, d, "2:30 PM", "Checkup"));
        SampleData.deletePet(p);
        assertFalse(SampleData.PETS.contains(p));
        assertTrue(SampleData.apptsOf(p).isEmpty());
    }

    // ---------- transfer ownership ----------
    @Test
    void transferMovesPetAndItsAppointmentsToNewOwner() {
        String email = newOwner("to");
        String newName = SampleData.USERS.get(email).name;
        Doctor d = newDoctor("Dr. Transfer Test");
        Pet p = SampleData.addPet("Old Owner", "Mover", Species.CAT, "Siamese", "2 years");
        SampleData.addRequest(p, d, "2:30 PM", "Checkup");

        assertNull(SampleData.transferPet(p, email));

        assertEquals(newName, p.owner);
        assertTrue(SampleData.petsOf(newName).contains(p));
        assertEquals(1, SampleData.upcomingOf(newName).size());
        assertTrue(SampleData.petsOf("Old Owner").isEmpty());
    }

    @Test
    void transferToUnknownEmailFails() {
        Pet p = SampleData.addPet("Some Owner", "Stay", Species.DOG, "Pug", "1 year");
        assertNotNull(SampleData.transferPet(p, "nobody@nowhere.com"));
        assertEquals("Some Owner", p.owner);
    }

    @Test
    void transferToDoctorAccountFails() {
        String docEmail = "docxfer" + System.nanoTime() + "@test.com";
        SampleData.register(Role.DOCTOR, "Dr. NoXfer", docEmail, "secret1", "Dental");
        Pet p = SampleData.addPet("Another Owner", "Stay2", Species.DOG, "Pug", "1 year");
        assertNotNull(SampleData.transferPet(p, docEmail));
    }
}
