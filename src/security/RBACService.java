import java.sql.*;
import java.util.*;
import java.time.LocalTime;

public class RBACService {

    /**
     * 检查用户是否有特定权限
     */
//    public boolean hasPermission(Long userId, String module, String operation) throws SQLException {
//        String sql = "SELECT COUNT(*) as perm_count " +
//                "FROM UserRole ur " +
//                "JOIN RolePermission rp ON ur.role_id = rp.role_id " +
//                "JOIN Permission p ON rp.perm_id = p.perm_id " +
//                "JOIN PermissionOperation po ON p.operation_id = po.operation_id " +
//                "WHERE ur.user_id = ? " +
//                "AND p.module_name = ? " +
//                "AND po.operation_code = ? " +
//                "AND p.is_enabled = TRUE";
//
//        try (Connection conn = DatabaseConfig.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(sql)) {
//
//            pstmt.setLong(1, userId);
//            pstmt.setString(2, module);
//            pstmt.setString(3, operation);
//
//            ResultSet rs = pstmt.executeQuery();
//            return rs.next() && rs.getInt("perm_count") > 0;
//        }
//    }
    public boolean hasPermission(Long userId, String module, String operation) throws SQLException {
        System.out.println("🔐 RBAC权限检查: userId=" + userId + ", module=" + module + ", operation=" + operation);

        String sql = "SELECT COUNT(*) as perm_count " +
                "FROM UserRole ur " +
                "JOIN RolePermission rp ON ur.role_id = rp.role_id " +
                "JOIN Permission p ON rp.perm_id = p.perm_id " +
                "WHERE ur.user_id = ? " +
                "AND p.module_name = ? " +
                "AND p.action = ? " +
                "AND p.is_enabled = TRUE";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            pstmt.setString(2, module);
            pstmt.setString(3, operation);

            ResultSet rs = pstmt.executeQuery();
            boolean hasPerm = rs.next() && rs.getInt("perm_count") > 0;

            System.out.println("RBAC查询结果: " + hasPerm);
            return hasPerm;
        }
    }
    public void debugUserPermissions(Long userId) throws SQLException {
        System.out.println("🔍 用户所有权限调试:");

        String sql = "SELECT p.perm_id, p.module_name, p.action, p.description, r.role_name " +
                "FROM UserRole ur " +
                "JOIN Role r ON ur.role_id = r.role_id " +
                "JOIN RolePermission rp ON ur.role_id = rp.role_id " +
                "JOIN Permission p ON rp.perm_id = p.perm_id " +
                "WHERE ur.user_id = ? AND p.is_enabled = TRUE " +
                "ORDER BY p.module_name, p.action";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                count++;
                System.out.println("  - " + rs.getString("module_name") + "." +
                        rs.getString("action") + " (" +
                        rs.getString("role_name") + ")");
            }

            System.out.println("总权限数量: " + count);
        }
    }


    /**
     * 获取用户对模块的数据访问范围
     */
    public String getDataScope(Long userId, String module) throws SQLException {
        String sql = "SELECT ds.scope_code " +
                "FROM UserRole ur " +
                "JOIN RoleDataScope rds ON ur.role_id = rds.role_id " +
                "JOIN DataScope ds ON rds.scope_id = ds.scope_id " +
                "WHERE ur.user_id = ? AND rds.module_name = ? " +
                "ORDER BY ds.scope_code DESC " + // ALL > DEPARTMENT > SELF
                "LIMIT 1";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            pstmt.setString(2, module);

            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? rs.getString("scope_code") : "SELF"; // 默认个人数据
        }
    }

    /**
     * 获取用户的所有权限
     */
    public List<Permission> getUserPermissions(Long userId) throws SQLException {
        List<Permission> permissions = new ArrayList<>();
        String sql = "SELECT DISTINCT p.*, po.operation_code, po.operation_name " +
                "FROM UserRole ur " +
                "JOIN RolePermission rp ON ur.role_id = rp.role_id " +
                "JOIN Permission p ON rp.perm_id = p.perm_id " +
                "JOIN PermissionOperation po ON p.operation_id = po.operation_id " +
                "WHERE ur.user_id = ? AND p.is_enabled = TRUE " +
                "ORDER BY p.module_name, po.operation_code";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Permission perm = new Permission();
                perm.setPermId(rs.getLong("perm_id"));
                perm.setModuleName(rs.getString("module_name"));
                perm.setAction(rs.getString("action"));
                perm.setDescription(rs.getString("description"));
                permissions.add(perm);
            }
        }
        return permissions;
    }

    /**
     * 检查角色约束（互斥角色）
     */
    public boolean checkMutualExclusion(Long userId, Long newRoleId) throws SQLException {
        String sql = "SELECT COUNT(*) as conflict_count " +
                "FROM RoleConstraint rc " +
                "JOIN UserRole ur ON ur.role_id = rc.related_role_id " +
                "WHERE rc.constraint_type = 'MUTUAL_EXCLUSION' " +
                "AND rc.role_id = ? AND ur.user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, newRoleId);
            pstmt.setLong(2, userId);

            ResultSet rs = pstmt.executeQuery();
            return !rs.next() || rs.getInt("conflict_count") == 0;
        }
    }

    /**
     * 检查角色基数约束
     */
    public boolean checkCardinality(Long userId, Long roleId) throws SQLException {
        String sql = "SELECT rc.max_count, COUNT(ur.user_id) as current_count " +
                "FROM RoleConstraint rc " +
                "LEFT JOIN UserRole ur ON ur.role_id = rc.role_id " +
                "WHERE rc.constraint_type = 'CARDINALITY' AND rc.role_id = ? " +
                "GROUP BY rc.role_id, rc.max_count";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, roleId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int maxCount = rs.getInt("max_count");
                int currentCount = rs.getInt("current_count");
                return currentCount < maxCount;
            }
            return true; // 无约束限制
        }
    }

    /**
     * 检查时间约束
     */
    public boolean checkTemporalConstraint(Long roleId) throws SQLException {
        String sql = "SELECT start_time, end_time " +
                "FROM RoleConstraint " +
                "WHERE constraint_type = 'TEMPORAL' AND role_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, roleId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                LocalTime startTime = rs.getTime("start_time").toLocalTime();
                LocalTime endTime = rs.getTime("end_time").toLocalTime();
                LocalTime now = LocalTime.now();

                return !now.isBefore(startTime) && !now.isAfter(endTime);
            }
            return true; // 无时间约束
        }
    }

    /**
     * 获取用户继承的所有角色（包括父角色）
     */
    public Set<Long> getUserInheritedRoles(Long userId) throws SQLException {
        Set<Long> roleIds = new HashSet<>();
        String sql = "WITH RECURSIVE RoleHierarchy AS (" +
                "  SELECT ur.role_id FROM UserRole ur WHERE ur.user_id = ? " +
                "  UNION ALL " +
                "  SELECT ri.child_role_id FROM RoleInheritance ri " +
                "  JOIN RoleHierarchy rh ON ri.parent_role_id = rh.role_id " +
                ") SELECT role_id FROM RoleHierarchy";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                roleIds.add(rs.getLong("role_id"));
            }
        }
        return roleIds;
    }

    /**
     * 根据数据范围过滤数据
     */
    public String applyDataScope(String baseSql, String module, Long userId) throws SQLException {
        String scope = getDataScope(userId, module);

        switch (scope) {
            case "ALL":
                return baseSql; // 无过滤
            case "DEPARTMENT":
                // 假设User表有department字段
                return baseSql + " AND EXISTS (SELECT 1 FROM User u WHERE u.user_id = ? AND u.department = target_table.department)";
            case "SELF":
                return baseSql + " AND created_by = ? OR assigned_to = ?";
            case "PROJECT":
                return baseSql + " AND project_id IN (SELECT project_id FROM UserProject WHERE user_id = ?)";
            default:
                return baseSql + " AND created_by = ?"; // 默认个人数据
        }
    }
    /**
     * 检查用户是否有模块的读取权限
     */
    public boolean canViewModule(Long userId, String module) throws SQLException {
        return hasPermission(userId, module, "view_requirements") ||
                hasPermission(userId, module, "view_users") ||
                hasPermission(userId, module, "view_projects");
    }

    /**
     * 检查用户是否有模块的创建权限
     */
    public boolean canCreateModule(Long userId, String module) throws SQLException {
        return hasPermission(userId, module, "create_requirement") ||
                hasPermission(userId, module, "create_user") ||
                hasPermission(userId, module, "create_project");
    }

    /**
     * 检查用户是否有模块的编辑权限
     */
    public boolean canEditModule(Long userId, String module) throws SQLException {
        return hasPermission(userId, module, "update_requirement") ||
                hasPermission(userId, module, "update_user") ||
                hasPermission(userId, module, "update_project");
    }

    /**
     * 检查用户是否有模块的删除权限
     */
    public boolean canDeleteModule(Long userId, String module) throws SQLException {
        return hasPermission(userId, module, "delete_requirement") ||
                hasPermission(userId, module, "delete_user") ||
                hasPermission(userId, module, "delete_project");
    }

    /**
     * 检查用户是否有确认需求的权限
     */
    public boolean canConfirmRequirements(Long userId) throws SQLException {
        return hasPermission(userId, "REQUIREMENT", "confirm_requirement");
    }

    /**
     * 检查用户是否有管理权限的权限
     */
//    public boolean canManagePermissions(Long userId) throws SQLException {
//        return hasPermission(userId, "SYSTEM", "manage_permissions");
//    }


    /**
     * 获取用户的数据访问范围
     */
    public boolean canViewAllData(Long userId, String module) throws SQLException {
        String scope = getDataScope(userId, module);
        return "ALL".equals(scope);
    }

    /**
     * 检查用户是否能查看其他用户的数据
     */
    public boolean canViewOtherUsersData(Long userId) throws SQLException {
        String scope = getDataScope(userId, "USER");
        return "ALL".equals(scope) || "DEPARTMENT".equals(scope);
    }
}