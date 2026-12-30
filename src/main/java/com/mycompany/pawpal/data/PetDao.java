package com.mycompany.pawpal.data;

import com.mycompany.pawpal.data.SampleData.Pet;

import java.sql.SQLException;
import java.util.List;

/**
 * Simple wrapper kept for compatibility; all queries run against the `patients` table via PatientDao.
 */
public final class PetDao {
    private PetDao() {}

    public static void insert(Pet p) throws SQLException { PatientDao.addPatient(p); }
    public static List<Pet> findAll() throws SQLException { return PatientDao.getAllPatients(); }
    public static void update(Pet p) throws SQLException { PatientDao.updatePatient(p); }
    public static void delete(String id) throws SQLException { PatientDao.deletePatient(id); }
}
