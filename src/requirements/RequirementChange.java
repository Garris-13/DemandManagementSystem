import java.time.LocalDateTime;

public class RequirementChange {
    private Long changeId;
    private Long reqId;
    private Long changedBy;
    private LocalDateTime changeDate;
    private String changeType;
    private String oldValue;
    private String newValue;
    private String reason;

    // 构造函数
    public RequirementChange() {}

    public RequirementChange(Long reqId, Long changedBy, String changeType, String oldValue, String newValue, String reason) {
        this.reqId = reqId;
        this.changedBy = changedBy;
        this.changeType = changeType;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.reason = reason;
        this.changeDate = LocalDateTime.now();
    }

    // Getter 和 Setter 方法
    public Long getChangeId() { return changeId; }
    public void setChangeId(Long changeId) { this.changeId = changeId; }

    public Long getReqId() { return reqId; }
    public void setReqId(Long reqId) { this.reqId = reqId; }

    public Long getChangedBy() { return changedBy; }
    public void setChangedBy(Long changedBy) { this.changedBy = changedBy; }

    public LocalDateTime getChangeDate() { return changeDate; }
    public void setChangeDate(LocalDateTime changeDate) { this.changeDate = changeDate; }

    public String getChangeType() { return changeType; }
    public void setChangeType(String changeType) { this.changeType = changeType; }

    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }

    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    @Override
    public String toString() {
        return String.format("RequirementChange{changeId=%d, reqId=%d, changeType='%s', changeDate=%s}",
                changeId, reqId, changeType, changeDate);
    }
}