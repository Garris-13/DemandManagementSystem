import java.util.List;

public class Role {
    private Long roleId;
    private String roleName;
    private String description;
    private List<Permission> permissions; // 角色拥有的权限

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Permission> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<Permission> permissions) {
        this.permissions = permissions;
    }

    /**
     * 判断角色是否拥有某个权限
     */
    public boolean hasPermission(String action) {
        if (permissions == null) return false;
        return permissions.stream()
                .anyMatch(p -> p.getAction().equalsIgnoreCase(action));
    }
}
