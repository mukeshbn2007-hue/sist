package com.time.approvalworkflow.dto;
import com.time.approvalworkflow.model.Role;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

/**
 * Body of POST /api/users. The role is optional and defaults to USER.
 */
public class UserInputDTO {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    private String email;

    private Role role;

    public UserInputDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
