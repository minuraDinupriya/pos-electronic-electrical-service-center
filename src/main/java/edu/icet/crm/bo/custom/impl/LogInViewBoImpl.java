package edu.icet.crm.bo.custom.impl;

import edu.icet.crm.bo.custom.LogInViewBo;
import edu.icet.crm.dao.DaoFactory;
import edu.icet.crm.dao.custom.LogInViewDao;
import edu.icet.crm.dao.util.DaoType;
import edu.icet.crm.entity.UsersEntity;
import edu.icet.crm.security.PasswordHash;

public class LogInViewBoImpl implements LogInViewBo {
    private final LogInViewDao logInViewDao;

    public LogInViewBoImpl() {
        this(DaoFactory.getInstance().getDao(DaoType.LOGIN_VIEW_DAO));
    }

    LogInViewBoImpl(LogInViewDao logInViewDao) {
        this.logInViewDao = logInViewDao;
    }

    @Override
    public String authenticate(String email, String password) {
        UsersEntity user = logInViewDao.findByEmail(email);
        if (user == null || !PasswordHash.matches(password, user.getPassword())) {
            return null;
        }

        if (PasswordHash.isLegacy(user.getPassword())) {
            logInViewDao.replacePassword(user.getUserId(), user.getPassword(), PasswordHash.create(password));
        }
        return user.getRole();
    }

    @Override
    public boolean accountExists(String email) {
        return logInViewDao.findByEmail(email) != null;
    }

    @Override
    public boolean updatePassword(String email, String newPassword) {
        if (newPassword == null || newPassword.length() < PasswordHash.MINIMUM_LENGTH) {
            return false;
        }

        UsersEntity user = logInViewDao.findByEmail(email);
        return user != null && logInViewDao.replacePassword(
                user.getUserId(), user.getPassword(), PasswordHash.create(newPassword));
    }
}
