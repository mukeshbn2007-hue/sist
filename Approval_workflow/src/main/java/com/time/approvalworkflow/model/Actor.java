package com.time.approvalworkflow.model;


/**
 * Who performed an action. userId is null and role is SYSTEM for automatic jobs.
 */
public class Actor {

    private String userId;
    private String name;
    private String role;

    public Actor() {
    }

    public Actor(String userId, String name, String role) {
        this.userId = userId;
        this.name = name;
        this.role = role;
    }

    public static Actor of(User user) {
        return new Actor(user.getId(), user.getName(), user.getRole().name());
    }

    public static Actor system() {
        return new Actor(null, "SYSTEM", "SYSTEM");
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
