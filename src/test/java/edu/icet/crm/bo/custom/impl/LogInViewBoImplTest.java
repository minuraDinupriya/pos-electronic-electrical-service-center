package edu.icet.crm.bo.custom.impl;

import edu.icet.crm.dao.custom.LogInViewDao;
import edu.icet.crm.entity.UsersEntity;
import edu.icet.crm.security.PasswordHash;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogInViewBoImplTest {
    private static final String EMAIL = "employee@example.test";
    private static final String LEGACY_HASH = "5f4dcc3b5aa765d61d8327deb882cf99";
    private final InMemoryLoginDao dao = new InMemoryLoginDao();
    private final LogInViewBoImpl login = new LogInViewBoImpl(dao);

    @Test
    void upgradesLegacyPasswordAfterSuccessEvenIfItIsShorterThanNewMinimum() {
        assertEquals("employee", login.authenticate(EMAIL, "password"));
        assertFalse(PasswordHash.isLegacy(dao.user.getPassword()));
        assertTrue(PasswordHash.matches("password", dao.user.getPassword()));
        assertEquals("employee", login.authenticate(EMAIL, "password"));
        assertEquals(1, dao.writes);
    }

    @Test
    void leavesStoredPasswordAloneAfterFailedLogin() {
        assertNull(login.authenticate(EMAIL, "wrong password"));
        assertNull(login.authenticate("missing@example.test", "password"));
        assertEquals(0, dao.writes);
        assertEquals(LEGACY_HASH, dao.user.getPassword());
    }

    @Test
    void savesNewPasswordAfterResetAndRejectsShortPasswords() {
        assertFalse(login.updatePassword(EMAIL, "short"));
        assertTrue(login.updatePassword(EMAIL, "a new test passphrase"));
        assertNull(login.authenticate(EMAIL, "password"));
        assertEquals("employee", login.authenticate(EMAIL, "a new test passphrase"));
        assertEquals(1, dao.writes);
    }

    private static class InMemoryLoginDao implements LogInViewDao {
        private final UsersEntity user = new UsersEntity("user2", EMAIL, LEGACY_HASH, "employee");
        private int writes;

        @Override
        public UsersEntity findByEmail(String email) {
            return EMAIL.equals(email) ? user : null;
        }

        @Override
        public boolean replacePassword(String userId, String currentHash, String newHash) {
            if (!user.getUserId().equals(userId) || !user.getPassword().equals(currentHash)) {
                return false;
            }
            user.setPassword(newHash);
            writes++;
            return true;
        }
    }
}
