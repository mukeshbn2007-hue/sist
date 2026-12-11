package com.time.approvalworkflow.dto;

import javax.validation.constraints.Size;

/**
 * Optional reason (required when rejecting) or closing remark.
 */
public class DecisionDTO {

    @Size(max = 500, message = "Reason must not exceed 500 characters")
    private String reason;


    public DecisionDTO() {
    }

    public DecisionDTO(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
