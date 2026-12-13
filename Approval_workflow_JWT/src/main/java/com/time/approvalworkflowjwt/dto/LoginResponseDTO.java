package com.time.approvalworkflowjwt.dto;
import com.time.approvalworkflowjwt.model.User;

/**
 * The login result. The same token is also set as an HttpOnly cookie.
 */
public class LoginResponseDTO {

    private String accessToken;

    private String tokenType;

    private long expiresInSeconds;

    private User user;

    public LoginResponseDTO() {
    }

    public LoginResponseDTO(String accessToken, String tokenType, long expiresInSeconds, User user) {
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.expiresInSeconds = expiresInSeconds;
        this.user = user;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public long getExpiresInSeconds() {
        return expiresInSeconds;
    }

    public void setExpiresInSeconds(long expiresInSeconds) {
        this.expiresInSeconds = expiresInSeconds;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
