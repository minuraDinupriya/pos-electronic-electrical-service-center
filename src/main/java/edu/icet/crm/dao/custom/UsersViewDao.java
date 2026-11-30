package edu.icet.crm.dao.custom;

import edu.icet.crm.dao.SuperDao;
import edu.icet.crm.dto.UserDto;

import java.util.List;

public interface UsersViewDao extends SuperDao {
    List<UserDto> getEmployees();
    boolean addUser(UserDto userDto);
    boolean createFirstOwner(UserDto userDto);
    boolean deleteUser(String userId);
    String getLastUserId();

}
