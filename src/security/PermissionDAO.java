import java.sql.*;
import java.util.*;

public class PermissionDAO {
    public List<Permission> getPermissionsByRoleId(Long roleId) throws SQLException {
        List<Permission> permissions = new ArrayList<>();
        String sql = "SELECT p.* FROM Permission p " +
                "JOIN RolePermission rp ON p.perm_id = rp.perm_id " +
                "WHERE rp.role_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roleId);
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

    public List<Permission> getAllPermissions() throws SQLException {
        List<Permission> permissions = new ArrayList<>();
        String sql = "SELECT * FROM Permission ORDER BY module_name, action";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Permission permission = new Permission();
                permission.setPermId(rs.getLong("perm_id"));
                permission.setModuleName(rs.getString("module_name"));
                permission.setAction(rs.getString("action"));
                permission.setDescription(rs.getString("description"));

                // 安全地处理 created_at 字段（如果存在）
                try {
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    if (createdAt != null) {
                        permission.setCreatedAt(createdAt.toLocalDateTime());
                    } else {
                        permission.setCreatedAt(java.time.LocalDateTime.now());
                    }
                } catch (SQLException e) {
                    // 如果 created_at 字段不存在，使用当前时间
                    permission.setCreatedAt(java.time.LocalDateTime.now());
                }

                permissions.add(permission);
            }
        }
        return permissions;
    }

    public List<Permission> getPermissionsByRole(Long roleId) throws SQLException {
        List<Permission> permissions = new ArrayList<>();
        String sql = "SELECT p.* FROM Permission p " +
                "JOIN RolePermission rp ON p.perm_id = rp.perm_id " +
                "WHERE rp.role_id = ? ORDER BY p.module_name, p.action";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, roleId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Permission permission = new Permission();
                permission.setPermId(rs.getLong("perm_id"));
                permission.setModuleName(rs.getString("module_name"));
                permission.setAction(rs.getString("action"));
                permission.setDescription(rs.getString("description"));

                // 安全地处理 created_at 字段
                try {
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    if (createdAt != null) {
                        permission.setCreatedAt(createdAt.toLocalDateTime());
                    } else {
                        permission.setCreatedAt(java.time.LocalDateTime.now());
                    }
                } catch (SQLException e) {
                    permission.setCreatedAt(java.time.LocalDateTime.now());
                }

                permission.setGranted(true);
                permissions.add(permission);
            }
        }
        return permissions;
    }

    public boolean grantPermissionToRole(Long roleId, Long permId, Long grantedBy) throws SQLException {
        String sql = "INSERT INTO RolePermission (role_id, perm_id, granted_by) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE granted_at = CURRENT_TIMESTAMP";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, roleId);
            pstmt.setLong(2, permId);
            pstmt.setLong(3, grantedBy);

            int affectedRows = pstmt.executeUpdate();
            System.out.println("✅ 分配权限影响行数: " + affectedRows);
            return affectedRows > 0;
        }
    }

    public boolean revokePermissionFromRole(Long roleId, Long permId) throws SQLException {
        String sql = "DELETE FROM RolePermission WHERE role_id = ? AND perm_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, roleId);
            pstmt.setLong(2, permId);

            int affectedRows = pstmt.executeUpdate();
            System.out.println("✅ 撤销权限影响行数: " + affectedRows);
            return affectedRows > 0;
        }
    }

    public boolean updateRolePermissions(Long roleId, List<Long> permissionIds, Long grantedBy) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            // 1. 删除该角色的所有现有权限
            String deleteSql = "DELETE FROM RolePermission WHERE role_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                pstmt.setLong(1, roleId);
                pstmt.executeUpdate();
            }

            // 2. 添加新的权限
            if (permissionIds != null && !permissionIds.isEmpty()) {
                String insertSql = "INSERT INTO RolePermission (role_id, perm_id, granted_by) VALUES (?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    for (Long permId : permissionIds) {
                        pstmt.setLong(1, roleId);
                        pstmt.setLong(2, permId);
                        pstmt.setLong(3, grantedBy);
                        pstmt.addBatch();
                    }
                    pstmt.executeBatch();
                }
            }

            conn.commit();
            System.out.println("✅ 角色权限更新成功，角色ID: " + roleId);
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("回滚事务失败: " + ex.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("关闭连接失败: " + e.getMessage());
                }
            }
        }
    }

    public boolean hasPermission(Long roleId, String moduleName, String action) throws SQLException {
        String sql = "SELECT COUNT(*) FROM RolePermission rp " +
                "JOIN Permission p ON rp.perm_id = p.perm_id " +
                "WHERE rp.role_id = ? AND p.module_name = ? AND p.action = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, roleId);
            pstmt.setString(2, moduleName);
            pstmt.setString(3, action);

            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    public Map<String, Integer> getRolePermissionStats(Long roleId) throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT COUNT(*) as total FROM RolePermission WHERE role_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, roleId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                stats.put("total", rs.getInt("total"));
            }
        }

        // 按模块统计
        String moduleSql = "SELECT p.module_name, COUNT(*) as count " +
                "FROM RolePermission rp " +
                "JOIN Permission p ON rp.perm_id = p.perm_id " +
                "WHERE rp.role_id = ? GROUP BY p.module_name";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(moduleSql)) {

            pstmt.setLong(1, roleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                stats.put(rs.getString("module_name"), rs.getInt("count"));
            }
        }

        return stats;
    }
}
