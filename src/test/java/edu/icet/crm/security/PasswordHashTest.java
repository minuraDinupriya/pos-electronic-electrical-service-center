package edu.icet.crm.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHashTest {
    @Test
    void createsDifferentHashesForTheSamePassword() {
        String password = "a test passphrase";
        String first = PasswordHash.create(password);
        String second = PasswordHash.create(password);
        assertNotEquals(first, second);
        assertTrue(PasswordHash.matches(password, first));
        assertTrue(PasswordHash.matches(password, second));
        assertFalse(PasswordHash.matches("a different passphrase", first));
    }

    @Test
    void rejectsMissingAndMalformedHashes() {
        assertFalse(PasswordHash.matches("a test passphrase", null));
        assertFalse(PasswordHash.matches("a test passphrase", "pbkdf2-sha256$600000$!$!"));
    }
}
