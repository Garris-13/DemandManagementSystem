// Requirement.java
import java.time.LocalDateTime;

public class Requirement {
    private Long reqId;
    private String reqCode;
    private String title;
    private String description;
    private ReqType type;
    private Priority priority;
    private Severity severity;
    private ReqStatus status;
    private Long createdBy;
    private Long assignedTo;
    private Long moduleId;
    private Long versionId;
    private Long projectId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum ReqType {
        FUNCTIONAL, NON_FUNCTIONAL, PERFORMANCE, OTHER
    }

    public enum Priority {
        HIGH, MEDIUM, LOW
    }

    public enum Severity {
        BLOCKER, CRITICAL, MAJOR, MINOR, TRIVIAL
    }

    public enum ReqStatus {
        NEW, ANALYSIS, CONFIRMED, IN_DEV, DONE, CANCELLED
    }

    public Requirement() {}

    public Requirement(String reqCode, String title, String description, Long createdBy, Long projectId) {
        this.reqCode = reqCode;
        this.title = title;
        this.description = description;
        this.createdBy = createdBy;
        this.projectId = projectId;
        this.type = ReqType.FUNCTIONAL;
        this.priority = Priority.MEDIUM;
        this.severity = Severity.MAJOR;
        this.status = ReqStatus.NEW;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getter和Setter方法
    public Long getReqId() { return reqId; }
    public void setReqId(Long reqId) { this.reqId = reqId; }

    public String getReqCode() { return reqCode; }
    public void setReqCode(String reqCode) { this.reqCode = reqCode; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ReqType getType() { return type; }
    public void setType(ReqType type) { this.type = type; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public Severity getSeverity() { return severity; }
    public void setSeverity(Severity severity) { this.severity = severity; }

    public ReqStatus getStatus() { return status; }
    public void setStatus(ReqStatus status) { this.status = status; }

    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }

    public Long getAssignedTo() { return assignedTo; }
    public void setAssignedTo(Long assignedTo) { this.assignedTo = assignedTo; }

    public Long getModuleId() { return moduleId; }
    public void setModuleId(Long moduleId) { this.moduleId = moduleId; }

    public Long getVersionId() { return versionId; }
    public void setVersionId(Long versionId) { this.versionId = versionId; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return String.format("Requirement{reqId=%d, reqCode='%s', title='%s', status=%s, priority=%s}",
                reqId, reqCode, title, status, priority);
    }
}