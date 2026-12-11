package com.time.approvalworkflow.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import java.util.Map;

/**
 * Body for an ADMIN changing the workflow settings.
 */
public class ConfigUpdateDTO {

    @NotNull(message = "slaHours is required")
    private Map<String, Integer> slaHours;

    @NotNull(message = "maxActiveRequestsPerUser is required")
    @Min(value = 1, message = "maxActiveRequestsPerUser must be at least 1")
    private Integer maxActiveRequestsPerUser;

    @NotNull(message = "autoCloseAfterDays is required")
    @Min(value = 1, message = "autoCloseAfterDays must be at least 1")
    private Integer autoCloseAfterDays;

    @NotNull(message = "archiveAfterDays is required")
    @Min(value = 1, message = "archiveAfterDays must be at least 1")
    private Integer archiveAfterDays;

    @NotNull(message = "escalationCheckMinutes is required")
    @Min(value = 1, message = "escalationCheckMinutes must be at least 1")
    private Integer escalationCheckMinutes;


    public ConfigUpdateDTO() {
    }

    public ConfigUpdateDTO(Map<String, Integer> slaHours, Integer maxActiveRequestsPerUser, Integer autoCloseAfterDays, Integer archiveAfterDays, Integer escalationCheckMinutes) {
        this.slaHours = slaHours;
        this.maxActiveRequestsPerUser = maxActiveRequestsPerUser;
        this.autoCloseAfterDays = autoCloseAfterDays;
        this.archiveAfterDays = archiveAfterDays;
        this.escalationCheckMinutes = escalationCheckMinutes;
    }

    public Map<String, Integer> getSlaHours() {
        return slaHours;
    }

    public void setSlaHours(Map<String, Integer> slaHours) {
        this.slaHours = slaHours;
    }

    public Integer getMaxActiveRequestsPerUser() {
        return maxActiveRequestsPerUser;
    }

    public void setMaxActiveRequestsPerUser(Integer maxActiveRequestsPerUser) {
        this.maxActiveRequestsPerUser = maxActiveRequestsPerUser;
    }

    public Integer getAutoCloseAfterDays() {
        return autoCloseAfterDays;
    }

    public void setAutoCloseAfterDays(Integer autoCloseAfterDays) {
        this.autoCloseAfterDays = autoCloseAfterDays;
    }

    public Integer getArchiveAfterDays() {
        return archiveAfterDays;
    }

    public void setArchiveAfterDays(Integer archiveAfterDays) {
        this.archiveAfterDays = archiveAfterDays;
    }

    public Integer getEscalationCheckMinutes() {
        return escalationCheckMinutes;
    }

    public void setEscalationCheckMinutes(Integer escalationCheckMinutes) {
        this.escalationCheckMinutes = escalationCheckMinutes;
    }
}
