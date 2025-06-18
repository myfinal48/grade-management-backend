package com._projects.grade.dto.core;

import com._projects.grade.model.security.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseData {
  private Long id;
  private String username;
  private String email;
  private String firstName;
  private String lastName;
  private Role role;
}
