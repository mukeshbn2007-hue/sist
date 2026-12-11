package com.time.approvalworkflow.model;

import java.time.Instant;

/**
 * Service-level deadline copied from the workflow settings when a request is submitted.
 */
public class Sla {

    private Instant dueAt;
    private boolean breached;
    private Instant breachedAt;

    public Sla() {
    }

    public Sla(Instant dueAt, boolean breached, Instant breachedAt) {
        this.dueAt = dueAt;
        this.breached = breached;
        this.breachedAt = breachedAt;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public void setDueAt(Instant dueAt) {
        this.dueAt = dueAt;
    }

    public boolean isBreached() {
        return breached;
    }

    public void setBreached(boolean breached) {
        this.breached = breached;
    }

    public Instant getBreachedAt() {
        return breachedAt;
    }

    public void setBreachedAt(Instant breachedAt) {
        this.breachedAt = breachedAt;
    }
}
