package com.healthfirst.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordValidatorTest {
    @Test
    void validPasswords() {
        assertTrue(PasswordValidator.isValid("Abcdef1!"));
        assertTrue(PasswordValidator.isValid("StrongPassw0rd@"));
        assertTrue(PasswordValidator.isValid("Qwerty1$"));
    }

    @Test
    void invalidPasswords() {
        assertFalse(PasswordValidator.isValid("abcdefg")); // no uppercase, number, special
        assertFalse(PasswordValidator.isValid("ABCDEFGH")); // no lowercase, number, special
        assertFalse(PasswordValidator.isValid("Abcdefgh")); // no number, special
        assertFalse(PasswordValidator.isValid("Abcdefg1")); // no special
        assertFalse(PasswordValidator.isValid("Abcdef!")); // too short
    }
} 