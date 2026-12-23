package com.finausentry.service;

import com.finausentry.dto.UserDto;
import com.finausentry.model.Role;
import java.util.List;

public interface UserService {
    List<UserDto> getAllUsers();
    UserDto updateUserRole(Long userId, Role role);
    UserDto updateUserStatus(Long userId, boolean active);
}
