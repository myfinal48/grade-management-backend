package com._projects.grade.service;

import com._projects.grade.dto.auth.RegisterRequest;
import com._projects.grade.dto.auth.UpdateUserRequestData;
import com._projects.grade.model.security.Role;
import com._projects.grade.model.security.User;

import java.util.List;

public interface UserService {

    User createUser(RegisterRequest user);

    User updateUser(Long userId, UpdateUserRequestData user);

    void deleteUser(Long userId);

    User getUserById(Long userId);

    List<User> getAllUsers();

    List<User> getUsersByRole(Role role);

}