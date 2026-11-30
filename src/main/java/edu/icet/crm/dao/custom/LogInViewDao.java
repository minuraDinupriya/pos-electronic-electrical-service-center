package edu.icet.crm.dao.custom;

import edu.icet.crm.dao.SuperDao;
import edu.icet.crm.entity.UsersEntity;

public interface LogInViewDao extends SuperDao {
    UsersEntity findByEmail(String email);

    boolean replacePassword(String userId, String currentHash, String newHash);
}
