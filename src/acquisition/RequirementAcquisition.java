import java.time.LocalDateTime;

public class RequirementAcquisition {
    private Long acqId;
    private Long reqId;
    private String source;
    private Long collectedBy;
    private LocalDateTime collectedDate;
    private String notes;

    // 构造函数
    public RequirementAcquisition() {}

    public RequirementAcquisition(Long reqId, String source, Long collectedBy, String notes) {
        this.reqId = reqId;
        this.source = source;
        this.collectedBy = collectedBy;
        this.notes = notes;
        this.collectedDate = LocalDateTime.now();
    }

    // Getter 和 Setter 方法
    public Long getAcqId() { return acqId; }
    public void setAcqId(Long acqId) { this.acqId = acqId; }

    public Long getReqId() { return reqId; }
    public void setReqId(Long reqId) { this.reqId = reqId; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public Long getCollectedBy() { return collectedBy; }
    public void setCollectedBy(Long collectedBy) { this.collectedBy = collectedBy; }

    public LocalDateTime getCollectedDate() { return collectedDate; }
    public void setCollectedDate(LocalDateTime collectedDate) { this.collectedDate = collectedDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return String.format("RequirementAcquisition{acqId=%d, reqId=%d, source='%s', collectedBy=%d}",
                acqId, reqId, source, collectedBy);
    }
}