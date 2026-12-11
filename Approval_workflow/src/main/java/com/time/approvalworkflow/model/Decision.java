package com.time.approvalworkflow.model;

import java.time.Instant;

/**
 * Final decision on a request (outcome is APPROVED or REJECTED).
 */
public class Decision {

    private RequestStatus outcome;
    private Actor by;
    private String reason;
    private Instant at;

    public Decision() {
    }

    public Decision(RequestStatus outcome, Actor by, String reason, Instant at) {
        this.outcome = outcome;
        this.by = by;
        this.reason = reason;
        this.at = at;
    }

    public RequestStatus getOutcome() {
        return outcome;
    }

    public void setOutcome(RequestStatus outcome) {
        this.outcome = outcome;
    }

    public Actor getBy() {
        return by;
    }

    public void setBy(Actor by) {
        this.by = by;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getAt() {
        return at;
    }

    public void setAt(Instant at) {
        this.at = at;
    }
}
