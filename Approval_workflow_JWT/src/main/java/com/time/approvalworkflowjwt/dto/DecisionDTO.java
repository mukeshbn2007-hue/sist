package com.time.approvalworkflowjwt.dto;
import javax.validation.constraints.Size;

/**
 * Optional body of approve and reject. A comment is required when rejecting.
 */
public class DecisionDTO {

    @Size(max = 500, message = "Comment must be at most 500 characters")
    private String comment;

    public DecisionDTO() {
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
