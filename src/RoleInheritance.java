/**
 * 角色继承模型
 */
public class RoleInheritance {
    private Long inheritanceId;
    private Long parentRoleId;
    private Long childRoleId;
    private String parentRoleName;
    private String childRoleName;

    // 构造函数、getter、setter
    public RoleInheritance() {}

    // getter和setter方法
    public Long getInheritanceId() { return inheritanceId; }
    public void setInheritanceId(Long inheritanceId) { this.inheritanceId = inheritanceId; }

    public Long getParentRoleId() { return parentRoleId; }
    public void setParentRoleId(Long parentRoleId) { this.parentRoleId = parentRoleId; }

    public Long getChildRoleId() { return childRoleId; }
    public void setChildRoleId(Long childRoleId) { this.childRoleId = childRoleId; }

    public String getParentRoleName() { return parentRoleName; }
    public void setParentRoleName(String parentRoleName) { this.parentRoleName = parentRoleName; }

    public String getChildRoleName() { return childRoleName; }
    public void setChildRoleName(String childRoleName) { this.childRoleName = childRoleName; }
}