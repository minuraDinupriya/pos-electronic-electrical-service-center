package edu.icet.crm;

import edu.icet.crm.bo.BoFactory;
import edu.icet.crm.bo.BoType;
import edu.icet.crm.bo.custom.UserViewBo;
import edu.icet.crm.dao.util.HibernateUtil;
import edu.icet.crm.security.PasswordHash;

import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import java.io.Console;
import java.io.PrintStream;
import java.util.Arrays;

final class OwnerSetup {
    private OwnerSetup() {
    }

    static boolean run(Console console, PrintStream errors) {
        if (console == null) {
            errors.println("Run --create-owner in an interactive terminal to enter the password securely.");
            return false;
        }

        String enteredEmail = console.readLine("Owner email: ");
        if (enteredEmail == null) {
            return false;
        }
        String email = enteredEmail.strip();
        if (!isValidEmail(email)) {
            errors.println("Enter a valid owner email address.");
            return false;
        }

        char[] password = console.readPassword("Owner password (%d characters minimum): ", PasswordHash.MINIMUM_LENGTH);
        if (password == null) {
            return false;
        }
        try {
            if (password.length < PasswordHash.MINIMUM_LENGTH) {
                errors.println("The owner password is too short.");
                return false;
            }
            char[] confirmation = console.readPassword("Confirm owner password: ");
            if (confirmation == null) {
                return false;
            }
            try {
                if (!Arrays.equals(password, confirmation)) {
                    errors.println("The passwords do not match.");
                    return false;
                }
            } finally {
                Arrays.fill(confirmation, '\0');
            }

            UserViewBo users = BoFactory.getInstance().getBo(BoType.USERS_VIEW_BO);
            if (!users.createFirstOwner(email, password)) {
                errors.println("Owner setup requires an empty accounts table.");
                return false;
            }
            console.printf("Owner account created.%n");
            return true;
        } catch (RuntimeException e) {
            errors.println("Could not create the owner account. Check MySQL and the POS_DB_* settings in the README.");
            return false;
        } finally {
            Arrays.fill(password, '\0');
            HibernateUtil.close();
        }
    }

    private static boolean isValidEmail(String email) {
        try {
            InternetAddress address = new InternetAddress(email, true);
            address.validate();
            return !address.isGroup() && email.equals(address.getAddress());
        } catch (AddressException e) {
            return false;
        }
    }
}
