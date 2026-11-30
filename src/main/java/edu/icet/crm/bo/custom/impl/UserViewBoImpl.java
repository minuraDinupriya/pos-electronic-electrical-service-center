package edu.icet.crm.bo.custom.impl;

import edu.icet.crm.bo.custom.UserViewBo;
import edu.icet.crm.dao.DaoFactory;
import edu.icet.crm.dao.custom.UsersViewDao;
import edu.icet.crm.dao.util.DaoType;
import edu.icet.crm.dto.UserDto;
import edu.icet.crm.security.PasswordHash;

import java.util.List;

public class UserViewBoImpl implements UserViewBo {

    private final UsersViewDao usersViewDao = DaoFactory.getInstance().getDao(DaoType.USERS_VIEW_DAO);

    @Override
    public List<UserDto> getUsers() {
        return usersViewDao.getEmployees();
    }

    @Override
    public boolean addUser(UserDto userDto) {
        String password = userDto.getPassword();
        if (password == null || password.length() < PasswordHash.MINIMUM_LENGTH) {
            return false;
        }

        return usersViewDao.addUser(new UserDto(userDto.getUserId(), userDto.getUserName(),
                PasswordHash.create(password), userDto.getRole()));
    }

    @Override
    public boolean createFirstOwner(String email, char[] password) {
        if (password.length < PasswordHash.MINIMUM_LENGTH) {
            return false;
        }
        return usersViewDao.createFirstOwner(new UserDto("user1", email, PasswordHash.create(password), "admin"));
    }

    @Override
    public boolean deleteUser(String userId) {
        return usersViewDao.deleteUser(userId);
    }

    @Override
    public int getLastUserId() {
        String lastId = usersViewDao.getLastUserId();
        return lastId == null ? 0 : Integer.parseInt(lastId.substring("user".length()));
    }
}
