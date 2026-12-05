import java.time.LocalDateTime;

public class Permission {
    private Long permId;
    private String moduleName;
    private String action;
    private String description;
    private LocalDateTime createdAt;
    private boolean granted;

    public Permission() {
        this.createdAt = LocalDateTime.now(); // 默认值
    }

    public Permission(String moduleName, String action, String description) {
        this.moduleName = moduleName;
        this.action = action;
        this.description = description;
        this.createdAt = LocalDateTime.now();
    }

    // Getter和Setter方法
    public Long getPermId() { return permId; }
    public void setPermId(Long permId) { this.permId = permId; }

    public String getModuleName() { return moduleName; }
    public void setModuleName(String moduleName) { this.moduleName = moduleName; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public boolean isGranted() { return granted; }
    public void setGranted(boolean granted) { this.granted = granted; }

    @Override
    public String toString() {
        return String.format("Permission{permId=%d, module='%s', action='%s'}",
                permId, moduleName, action);
    }

    public String getPermissionCode() {
        return moduleName + ":" + action;
    }
}