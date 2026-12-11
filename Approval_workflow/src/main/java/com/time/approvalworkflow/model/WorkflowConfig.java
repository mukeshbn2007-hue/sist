package com.time.approvalworkflow.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

/**
 * The single settings document (_id = WORKFLOW): SLA hours per priority and the limits.
 */
@Document(collection = "workflow_config")
public class WorkflowConfig {

    @Id
    private String id;

    private Map<String, Integer> slaHours;
    private int maxActiveRequestsPerUser;
    private int autoCloseAfterDays;
    private int archiveAfterDays;
    private int escalationCheckMinutes;
    private UserRef updatedBy;
    private Instant updatedAt;

    public WorkflowConfig() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Map<String, Integer> getSlaHours() {
        return slaHours;
    }

    public void setSlaHours(Map<String, Integer> slaHours) {
        this.slaHours = slaHours;
    }

    public int getMaxActiveRequestsPerUser() {
        return maxActiveRequestsPerUser;
    }

    public void setMaxActiveRequestsPerUser(int maxActiveRequestsPerUser) {
        this.maxActiveRequestsPerUser = maxActiveRequestsPerUser;
    }

    public int getAutoCloseAfterDays() {
        return autoCloseAfterDays;
    }

    public void setAutoCloseAfterDays(int autoCloseAfterDays) {
        this.autoCloseAfterDays = autoCloseAfterDays;
    }

    public int getArchiveAfterDays() {
        return archiveAfterDays;
    }

    public void setArchiveAfterDays(int archiveAfterDays) {
        this.archiveAfterDays = archiveAfterDays;
    }

    public int getEscalationCheckMinutes() {
        return escalationCheckMinutes;
    }

    public void setEscalationCheckMinutes(int escalationCheckMinutes) {
        this.escalationCheckMinutes = escalationCheckMinutes;
    }

    public UserRef getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(UserRef updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
