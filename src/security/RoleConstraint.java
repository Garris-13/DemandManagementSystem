import java.sql.Time;

/**
 * 角色约束模型
 */
public class RoleConstraint {
    private Long constraintId;
    private Long roleId;
    private ConstraintType constraintType;
    private Long relatedRoleId;
    private Integer maxCount;
    private Time startTime;
    private Time endTime;
    private String description;
    private String roleName;
    private String relatedRoleName;

    public enum ConstraintType {
        MUTUAL_EXCLUSION, CARDINALITY, TEMPORAL
    }

    // 构造函数、getter、setter
    public RoleConstraint() {}

    // getter和setter方法
    public Long getConstraintId() { return constraintId; }
    public void setConstraintId(Long constraintId) { this.constraintId = constraintId; }

    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }

    public ConstraintType getConstraintType() { return constraintType; }
    public void setConstraintType(ConstraintType constraintType) { this.constraintType = constraintType; }

    public Long getRelatedRoleId() { return relatedRoleId; }
    public void setRelatedRoleId(Long relatedRoleId) { this.relatedRoleId = relatedRoleId; }

    public Integer getMaxCount() { return maxCount; }
    public void setMaxCount(Integer maxCount) { this.maxCount = maxCount; }

    public Time getStartTime() { return startTime; }
    public void setStartTime(Time startTime) { this.startTime = startTime; }

    public Time getEndTime() { return endTime; }
    public void setEndTime(Time endTime) { this.endTime = endTime; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public String getRelatedRoleName() { return relatedRoleName; }
    public void setRelatedRoleName(String relatedRoleName) { this.relatedRoleName = relatedRoleName; }
}