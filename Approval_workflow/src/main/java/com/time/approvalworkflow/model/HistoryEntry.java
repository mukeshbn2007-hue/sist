package com.time.approvalworkflow.model;

import java.time.Instant;

/**
 * One status change of a request; stored inside the request document.
 */
public class HistoryEntry {

    private String action;
    private RequestStatus fromStatus;
    private RequestStatus toStatus;
    private Actor performedBy;
    private String remarks;
    private Instant at;

    public HistoryEntry() {
    }

    public HistoryEntry(String action, RequestStatus fromStatus, RequestStatus toStatus, Actor performedBy, String remarks, Instant at) {
        this.action = action;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.performedBy = performedBy;
        this.remarks = remarks;
        this.at = at;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public RequestStatus getFromStatus() {
        return fromStatus;
    }

    public void setFromStatus(RequestStatus fromStatus) {
        this.fromStatus = fromStatus;
    }

    public RequestStatus getToStatus() {
        return toStatus;
    }

    public void setToStatus(RequestStatus toStatus) {
        this.toStatus = toStatus;
    }

    public Actor getPerformedBy() {
        return performedBy;
    }

    public void setPerformedBy(Actor performedBy) {
        this.performedBy = performedBy;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Instant getAt() {
        return at;
    }

    public void setAt(Instant at) {
        this.at = at;
    }
}
