import java.time.LocalDateTime;

public class RequirementConfirmation {
    private Long confirmId;
    private Long reqId;
    private Long confirmedBy;
    private LocalDateTime confirmedAt;
    private ConfirmationStatus status;
    private String comments;

    public enum ConfirmationStatus {
        ACCEPTED, REJECTED, NEEDS_CHANGE
    }

    // Getter和Setter方法
    public Long getConfirmId() { return confirmId; }
    public void setConfirmId(Long confirmId) { this.confirmId = confirmId; }

    public Long getReqId() { return reqId; }
    public void setReqId(Long reqId) { this.reqId = reqId; }

    public Long getConfirmedBy() { return confirmedBy; }
    public void setConfirmedBy(Long confirmedBy) { this.confirmedBy = confirmedBy; }

    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }

    public ConfirmationStatus getStatus() { return status; }
    public void setStatus(ConfirmationStatus status) { this.status = status; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }

    @Override
    public String toString() {
        return String.format("RequirementConfirmation{confirmId=%d, reqId=%d, status=%s}",
                confirmId, reqId, status);
    }
}