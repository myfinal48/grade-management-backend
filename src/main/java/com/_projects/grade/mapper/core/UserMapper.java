package com._projects.grade.mapper.core;

import com._projects.grade.dto.core.UserResponseData;
import com._projects.grade.model.security.User;

public class UserMapper {
  public static UserResponseData toUserResponseData(User user) {
    UserResponseData userResponseData = new UserResponseData();
    userResponseData.setId(user.getId());
    userResponseData.setUsername(user.getUsername());
    userResponseData.setEmail(user.getEmail());
    userResponseData.setFirstName(user.getFirstName());
    userResponseData.setLastName(user.getLastName());
    userResponseData.setRole(user.getRole());
    return userResponseData;
  }
}
