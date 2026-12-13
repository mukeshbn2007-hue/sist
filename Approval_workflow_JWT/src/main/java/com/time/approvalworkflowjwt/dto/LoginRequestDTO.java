package com.time.approvalworkflowjwt.dto;
import com.fasterxml.jackson.annotation.JsonAlias;

import javax.validation.constraints.NotBlank;

/**
 * Body of POST /api/auth/login. The e-mail may also be sent as "username".
 */
public class LoginRequestDTO {

    @JsonAlias({"username", "userName"})
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    public LoginRequestDTO() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
