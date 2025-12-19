public class Module {
    private Long moduleId;
    private Long projectId;
    private String name;
    private String description;

    // 构造函数
    public Module() {}

    public Module(Long projectId, String name, String description) {
        this.projectId = projectId;
        this.name = name;
        this.description = description;
    }

    // Getter 和 Setter 方法
    public Long getModuleId() { return moduleId; }
    public void setModuleId(Long moduleId) { this.moduleId = moduleId; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return String.format("Module{moduleId=%d, projectId=%d, name='%s'}",
                moduleId, projectId, name);
    }
}