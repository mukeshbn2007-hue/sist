package com.time.approvalworkflow.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * An approval request with its SLA, decision and complete history embedded in one document.
 */
@Document(collection = "requests")
@CompoundIndex(name = "my_requests", def = "{'createdBy.userId': 1, 'deleted': 1, 'createdAt': -1}")
@CompoundIndex(name = "reviewer_queue", def = "{'assignedReviewer.userId': 1, 'status': 1}")
@CompoundIndex(name = "sla_scan", def = "{'status': 1, 'sla.dueAt': 1}")
public class ApprovalRequest {

    @Id
    private String id;

    @Indexed(unique = true)
    private String requestNo;

    private String title;
    private String description;
    private Category category;
    private Priority priority;
    private RequestStatus status;
    private UserRef createdBy;
    private UserRef assignedReviewer;
    private Instant submittedAt;
    private Sla sla;
    private Instant escalatedAt;
    private Decision decision;
    private Instant closedAt;
    private boolean archived;
    private Instant archivedAt;
    private boolean deleted;
    private Instant deletedAt;
    private List<HistoryEntry> history = new ArrayList<>();
    private Instant createdAt;
    private Instant updatedAt;
    private long version;

    public ApprovalRequest() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRequestNo() {
        return requestNo;
    }

    public void setRequestNo(String requestNo) {
        this.requestNo = requestNo;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public UserRef getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserRef createdBy) {
        this.createdBy = createdBy;
    }

    public UserRef getAssignedReviewer() {
        return assignedReviewer;
    }

    public void setAssignedReviewer(UserRef assignedReviewer) {
        this.assignedReviewer = assignedReviewer;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public Sla getSla() {
        return sla;
    }

    public void setSla(Sla sla) {
        this.sla = sla;
    }

    public Instant getEscalatedAt() {
        return escalatedAt;
    }

    public void setEscalatedAt(Instant escalatedAt) {
        this.escalatedAt = escalatedAt;
    }

    public Decision getDecision() {
        return decision;
    }

    public void setDecision(Decision decision) {
        this.decision = decision;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public Instant getArchivedAt() {
        return archivedAt;
    }

    public void setArchivedAt(Instant archivedAt) {
        this.archivedAt = archivedAt;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    public List<HistoryEntry> getHistory() {
        return history;
    }

    public void setHistory(List<HistoryEntry> history) {
        this.history = history;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }
}
