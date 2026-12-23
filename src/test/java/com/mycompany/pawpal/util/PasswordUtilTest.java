package com.mycompany.pawpal.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void samePasswordGivesSameHash() {
        assertEquals(PasswordUtil.hash("demo123"), PasswordUtil.hash("demo123"));
    }

    @Test
    void differentPasswordGivesDifferentHash() {
        assertNotEquals(PasswordUtil.hash("demo123"), PasswordUtil.hash("demo124"));
    }

    @Test
    void hashIsNotThePlainPassword() {
        assertNotEquals("demo123", PasswordUtil.hash("demo123"));
        assertEquals(64, PasswordUtil.hash("demo123").length());   // SHA-256 = 64 hex characters
    }
}
