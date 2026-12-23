package com.mycompany.pawpal.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorsTest {

    @Test
    void emailMustHaveAtAndDot() {
        assertTrue(Validators.email("ali@mail.com"));
        assertFalse(Validators.email("ali.mail.com"));
        assertFalse(Validators.email("ali@mail"));
        assertFalse(Validators.email(null));
    }

    @Test
    void passwordNeedsSixCharacters() {
        assertTrue(Validators.password("abcdef"));
        assertFalse(Validators.password("abc"));
        assertFalse(Validators.password(null));
    }

    @Test
    void notBlankRejectsEmptyText() {
        assertTrue(Validators.notBlank("Bella"));
        assertFalse(Validators.notBlank("   "));
        assertFalse(Validators.notBlank(null));
    }
}
