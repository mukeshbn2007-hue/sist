package com.time.approvalworkflow.dto;


/**
 * The signed token plus the basic facts a client needs to show who is logged in.
 */
public class LoginResponseDTO {

    private String accessToken;
    private String tokenType;
    private long expiresInSeconds;
    private String userId;
    private String name;
    private String role;

    public LoginResponseDTO() {
    }

    public LoginResponseDTO(String accessToken, String tokenType, long expiresInSeconds, String userId, String name, String role) {
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.expiresInSeconds = expiresInSeconds;
        this.userId = userId;
        this.name = name;
        this.role = role;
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

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
