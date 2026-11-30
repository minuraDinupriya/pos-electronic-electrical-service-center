package edu.icet.crm.dao.custom.impl;

import edu.icet.crm.dao.custom.UsersViewDao;
import edu.icet.crm.dao.util.HibernateUtil;
import edu.icet.crm.dto.UserDto;

import edu.icet.crm.entity.UsersEntity;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class UsersViewDaoImpl implements UsersViewDao {

    @Override
    public List<UserDto> getEmployees() {
        try (Session session = HibernateUtil.getSession()) {
            return session.createQuery("SELECT new edu.icet.crm.dto.UserDto(userId, userName)"
                            + " FROM UsersEntity WHERE role = :role", UserDto.class)
                    .setParameter("role", "employee")
                    .list();
        }
    }

    @Override
    public boolean addUser(UserDto userDto) {
        Session session = HibernateUtil.getSession();
        Transaction transaction = session.beginTransaction();

        try {
            long matches = session.createQuery(
                            "SELECT count(*) FROM UsersEntity WHERE userName = :email", Long.class)
                    .setParameter("email", userDto.getUserName())
                    .getSingleResult();
            if (matches != 0) {
                transaction.rollback();
                return false;
            }

            UsersEntity userEntity = new UsersEntity(
                    userDto.getUserId(),
                    userDto.getUserName(),
                    userDto.getPassword(),
                    userDto.getRole()
            );

            session.save(userEntity);

            transaction.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            transaction.rollback();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public boolean createFirstOwner(UserDto userDto) {
        try (Session session = HibernateUtil.getSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                long users = session.createQuery("SELECT count(*) FROM UsersEntity", Long.class).getSingleResult();
                if (users != 0) {
                    transaction.rollback();
                    return false;
                }
                // Concurrent first-owner attempts use the same primary key, so only one insert can succeed.
                session.persist(new UsersEntity(userDto.getUserId(), userDto.getUserName(),
                        userDto.getPassword(), userDto.getRole()));
                transaction.commit();
                return true;
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    @Override
    public boolean deleteUser(String userId) {
        Session session = HibernateUtil.getSession();
        Transaction transaction = session.beginTransaction();

        try {

            Query<UsersEntity> query = session.createQuery(
                    "FROM UsersEntity WHERE userId = :userId AND role = :role", UsersEntity.class);
            query.setParameter("userId", userId);
            query.setParameter("role", "employee");
            UsersEntity userEntity = query.uniqueResult();

            if (userEntity != null) {
                session.delete(userEntity);
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            transaction.rollback();
            return false;
        } finally {
            session.close();
        }
    }

    @Override
    public String getLastUserId() {
        String hql = "SELECT u.userId FROM UsersEntity u ORDER BY length(u.userId) DESC, u.userId DESC";

        try (Session session = HibernateUtil.getSession()) {
            Query<String> query = session.createQuery(hql, String.class);
            query.setMaxResults(1);

            List<String> result = query.getResultList();
            return result.isEmpty() ? null : result.get(0);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
