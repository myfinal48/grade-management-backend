package com._projects.grade.dto.auth;

import com._projects.grade.model.security.Role;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserRequestData {
  private String username;
  private String email;
  private String firstName;
  private String lastName;
  private String registrationNumber;
  private Role role;
}
