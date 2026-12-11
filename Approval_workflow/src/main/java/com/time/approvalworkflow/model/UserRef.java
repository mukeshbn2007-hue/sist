package com.time.approvalworkflow.model;


/**
 * Extended reference to a user: the id plus a copy of the name (no join needed to show it).
 */
public class UserRef {

    private String userId;
    private String name;

    public UserRef() {
    }

    public UserRef(String userId, String name) {
        this.userId = userId;
        this.name = name;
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
}
