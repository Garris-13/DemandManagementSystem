import java.time.LocalDateTime;

public class RequirementTrace {
    private Long traceId;
    private Long reqId;
    private String relatedArtifact;
    private ArtifactType artifactType;
    private Long linkedBy;
    private LocalDateTime linkedAt;

    public enum ArtifactType {
        DESIGN, CODE, TESTCASE, OTHER
    }

    // 构造函数
    public RequirementTrace() {}

    public RequirementTrace(Long reqId, String relatedArtifact, ArtifactType artifactType, Long linkedBy) {
        this.reqId = reqId;
        this.relatedArtifact = relatedArtifact;
        this.artifactType = artifactType;
        this.linkedBy = linkedBy;
        this.linkedAt = LocalDateTime.now();
    }

    // Getter 和 Setter 方法
    public Long getTraceId() { return traceId; }
    public void setTraceId(Long traceId) { this.traceId = traceId; }

    public Long getReqId() { return reqId; }
    public void setReqId(Long reqId) { this.reqId = reqId; }

    public String getRelatedArtifact() { return relatedArtifact; }
    public void setRelatedArtifact(String relatedArtifact) { this.relatedArtifact = relatedArtifact; }

    public ArtifactType getArtifactType() { return artifactType; }
    public void setArtifactType(ArtifactType artifactType) { this.artifactType = artifactType; }

    public Long getLinkedBy() { return linkedBy; }
    public void setLinkedBy(Long linkedBy) { this.linkedBy = linkedBy; }

    public LocalDateTime getLinkedAt() { return linkedAt; }
    public void setLinkedAt(LocalDateTime linkedAt) { this.linkedAt = linkedAt; }

    @Override
    public String toString() {
        return String.format("RequirementTrace{traceId=%d, reqId=%d, artifact='%s', type=%s}",
                traceId, reqId, relatedArtifact, artifactType);
    }
}