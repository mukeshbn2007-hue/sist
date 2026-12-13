package com.time.approvalworkflow.dto;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Body of approve and reject: who decides, and an optional comment (required when rejecting).
 */
public class DecisionDTO {

    @NotBlank(message = "approverId (a user id) is required")
    private String approverId;

    @Size(max = 500, message = "Comment must be at most 500 characters")
    private String comment;

    public DecisionDTO() {
    }

    public String getApproverId() {
        return approverId;
    }

    public void setApproverId(String approverId) {
        this.approverId = approverId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
