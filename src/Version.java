import java.time.LocalDate;

public class Version {
    private Long versionId;
    private Long projectId;
    private String versionNumber;
    private LocalDate releaseDate;
    private String description;

    // 构造函数
    public Version() {}

    public Version(Long projectId, String versionNumber, LocalDate releaseDate, String description) {
        this.projectId = projectId;
        this.versionNumber = versionNumber;
        this.releaseDate = releaseDate;
        this.description = description;
    }

    // Getter 和 Setter 方法
    public Long getVersionId() { return versionId; }
    public void setVersionId(Long versionId) { this.versionId = versionId; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getVersionNumber() { return versionNumber; }
    public void setVersionNumber(String versionNumber) { this.versionNumber = versionNumber; }

    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return String.format("Version{versionId=%d, projectId=%d, versionNumber='%s', releaseDate=%s}",
                versionId, projectId, versionNumber, releaseDate);
    }
}