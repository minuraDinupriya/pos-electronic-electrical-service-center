package edu.icet.crm.dao.custom.impl;

import edu.icet.crm.dao.custom.LogInViewDao;
import edu.icet.crm.dao.util.HibernateUtil;
import edu.icet.crm.entity.UsersEntity;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Iterator;
import java.util.stream.Stream;

public class LogInViewDaoImpl implements LogInViewDao {
    @Override
    public UsersEntity findByEmail(String email) {
        try (Session session = HibernateUtil.getSession();
             Stream<UsersEntity> matches = session.createQuery(
                             "FROM UsersEntity WHERE userName = :email", UsersEntity.class)
                     .setParameter("email", email)
                     .stream()) {
            // Keep the original case-sensitive lookup even when the database collation is case-insensitive.
            Iterator<UsersEntity> exactMatches = matches.filter(user -> email.equals(user.getUserName())).iterator();
            if (!exactMatches.hasNext()) {
                return null;
            }
            UsersEntity user = exactMatches.next();
            return exactMatches.hasNext() ? null : user;
        }
    }

    @Override
    public boolean replacePassword(String userId, String currentHash, String newHash) {
        try (Session session = HibernateUtil.getSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                int updated = session.createQuery(
                                "UPDATE UsersEntity SET password = :newHash"
                                        + " WHERE userId = :id AND (password = :currentHash"
                                        + " OR (password IS NULL AND :currentHash IS NULL))")
                        .setParameter("newHash", newHash)
                        .setParameter("id", userId)
                        .setParameter("currentHash", currentHash)
                        .executeUpdate();
                transaction.commit();
                return updated == 1;
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }
}
