package edu.icet.crm.bo.custom;

import edu.icet.crm.bo.SuperBo;

public interface LogInViewBo extends SuperBo {
    String authenticate(String email, String password);

    boolean accountExists(String email);

    boolean updatePassword(String email, String newPassword);
}
