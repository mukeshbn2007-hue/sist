package com.time.approvalworkflowjwt.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

/**
 * A token that was logged out before it expired.
 */
@Document(collection = "revoked_tokens")
public class RevokedToken {

    /** The token id (the "jti" claim). */
    @Id
    private String id;

    /** MongoDB deletes the document at this time: a revoked token is no longer needed once it has expired anyway. */
    @Indexed(expireAfterSeconds = 0)
    private Date expiresAt;

    public RevokedToken() {
    }

    public RevokedToken(String id, Date expiresAt) {
        this.id = id;
        this.expiresAt = expiresAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Date getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Date expiresAt) {
        this.expiresAt = expiresAt;
    }
}
