import java.sql.*;
import java.util.*;

public class UserDAO {

    /**
     * 创建新用户
     */
    public Long createUser(User user) throws SQLException {
        String sql = "INSERT INTO User (username, full_name, email, password_hash, department, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getFullName());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getPasswordHash());
            pstmt.setString(5, user.getDepartment());
            pstmt.setString(6, user.getStatus().name().toLowerCase());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("创建用户失败");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                } else {
                    throw new SQLException("创建用户失败，未获取到ID");
                }
            }
        }
    }

    /**
     * 根据用户ID获取用户
     */
    public User getUserById(Long userId) throws SQLException {
        String sql = "SELECT * FROM User WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
        }
    }

    /**
     * 根据用户名获取用户
     */
    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM User WHERE username = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
            return null;
        }
    }

    /**
     * 获取所有用户
     */
    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM User ORDER BY user_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    /**
     * 获取活跃用户
     */
    public List<User> getActiveUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM User WHERE status = 'active' ORDER BY user_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    /**
     * 更新用户信息
     */
    public boolean updateUser(User user) throws SQLException {
        String sql = "UPDATE User SET username = ?, full_name = ?, email = ?, password_hash = ?, department = ?, status = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getFullName());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getPasswordHash());
            pstmt.setString(5, user.getDepartment());
            pstmt.setString(6, user.getStatus().name().toLowerCase());
            pstmt.setLong(7, user.getUserId());

            int affectedRows = pstmt.executeUpdate();
            System.out.println("✅ 更新用户影响行数: " + affectedRows);
            return affectedRows > 0;
        }
    }

    /**
     * 更新用户基本信息（不更新密码）
     */
    public boolean updateUserBasicInfo(User user) throws SQLException {
        String sql = "UPDATE User SET username = ?, full_name = ?, email = ?, department = ?, status = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getFullName());
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getDepartment());
            pstmt.setString(5, user.getStatus().name().toLowerCase());
            pstmt.setLong(6, user.getUserId());

            int affectedRows = pstmt.executeUpdate();
            System.out.println("✅ 更新用户基本信息影响行数: " + affectedRows);
            return affectedRows > 0;
        }
    }

    /**
     * 更新用户密码
     */
    public boolean updateUserPassword(Long userId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE User SET password_hash = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPasswordHash);
            pstmt.setLong(2, userId);

            int affectedRows = pstmt.executeUpdate();
            System.out.println("✅ 更新用户密码影响行数: " + affectedRows);
            return affectedRows > 0;
        }
    }

    /**
     * 删除用户（包括相关的角色关联）
     */
    public boolean deleteUser(Long userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false); // 开启事务

            // 1. 先删除用户角色关联
            String deleteUserRoleSql = "DELETE FROM UserRole WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteUserRoleSql)) {
                pstmt.setLong(1, userId);
                pstmt.executeUpdate();
            }

            // 2. 删除用户变更日志（如果存在）
            try {
                String deleteUserChangeSql = "DELETE FROM UserChange WHERE user_id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(deleteUserChangeSql)) {
                    pstmt.setLong(1, userId);
                    pstmt.executeUpdate();
                }
            } catch (SQLException e) {
                // 如果UserChange表不存在，忽略错误
                System.out.println("⚠️ UserChange表不存在或删除日志失败: " + e.getMessage());
            }

            // 3. 删除用户
            String deleteUserSql = "DELETE FROM User WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteUserSql)) {
                pstmt.setLong(1, userId);
                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    conn.commit();
                    System.out.println("✅ 用户删除成功，用户ID: " + userId);
                    return true;
                } else {
                    conn.rollback();
                    System.out.println("❌ 用户删除失败，未找到用户ID: " + userId);
                    return false;
                }
            }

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

    /**
     * 验证用户密码
     */
    public boolean validateUserPassword(String username, String password) throws SQLException {
        User user = getUserByUsername(username);
        if (user == null) {
            return false;
        }

        // 直接比较密码（实际项目中应该使用加密比较）
        return user.getPasswordHash().equals(password);
    }

    /**
     * 检查用户名是否已存在
     */
    public boolean isUsernameExists(String username) throws SQLException {
        return isUsernameExists(username, null);
    }

    /**
     * 检查用户名是否已存在（排除指定用户）
     */
    public boolean isUsernameExists(String username, Long excludeUserId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM User WHERE username = ?";
        if (excludeUserId != null) {
            sql += " AND user_id != ?";
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            if (excludeUserId != null) {
                pstmt.setLong(2, excludeUserId);
            }

            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * 检查邮箱是否已存在
     */
    public boolean isEmailExists(String email) throws SQLException {
        return isEmailExists(email, null);
    }

    /**
     * 检查邮箱是否已存在（排除指定用户）
     */
    public boolean isEmailExists(String email, Long excludeUserId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM User WHERE email = ?";
        if (excludeUserId != null) {
            sql += " AND user_id != ?";
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            if (excludeUserId != null) {
                pstmt.setLong(2, excludeUserId);
            }

            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * 为用户分配角色
     */
    public boolean assignRoleToUser(Long userId, Long roleId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            // 先删除现有的角色关联
            String deleteSql = "DELETE FROM UserRole WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                pstmt.setLong(1, userId);
                pstmt.executeUpdate();
            }

            // 添加新的角色关联
            String insertSql = "INSERT INTO UserRole (user_id, role_id) VALUES (?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setLong(1, userId);
                pstmt.setLong(2, roleId);
                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    conn.commit();
                    System.out.println("✅ 成功为用户ID " + userId + " 分配角色ID " + roleId);
                    return true;
                } else {
                    conn.rollback();
                    System.out.println("❌ 分配角色失败");
                    return false;
                }
            }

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

    /**
     * 获取所有角色列表
     */
    public List<Role> getAllRoles() throws SQLException {
        List<Role> roles = new ArrayList<>();
        String sql = "SELECT * FROM Role ORDER BY role_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Role role = new Role();
                role.setRoleId(rs.getLong("role_id"));
                role.setRoleName(rs.getString("role_name"));
                role.setDescription(rs.getString("description"));
                roles.add(role);
            }
        }
        return roles;
    }

    /**
     * 获取用户的角色ID
     */
    public Long getUserRoleId(Long userId) throws SQLException {
        String sql = "SELECT role_id FROM UserRole WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getLong("role_id");
            }
            return null;
        }
    }

    /**
     * 获取用户的完整角色信息
     */
    public Role getUserRole(Long userId) throws SQLException {
        String sql = "SELECT r.role_id, r.role_name, r.description " +
                "FROM Role r " +
                "JOIN UserRole ur ON r.role_id = ur.role_id " +
                "WHERE ur.user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Role role = new Role();
                role.setRoleId(rs.getLong("role_id"));
                role.setRoleName(rs.getString("role_name"));
                role.setDescription(rs.getString("description"));
                return role;
            }
            return null;
        }
    }

    /**
     * 更新用户最后登录时间
     */
    public boolean updateLastLoginTime(Long userId) throws SQLException {
        String sql = "UPDATE User SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 根据部门获取用户
     */
    public List<User> getUsersByDepartment(String department) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM User WHERE department = ? ORDER BY user_id";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, department);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    /**
     * 根据状态获取用户
     */
    public List<User> getUsersByStatus(User.UserStatus status) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM User WHERE status = ? ORDER BY user_id";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name().toLowerCase());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    /**
     * 获取用户数量统计
     */
    public UserStatistics getUserStatistics() throws SQLException {
        UserStatistics stats = new UserStatistics();
        String sql = "SELECT " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN status = 'active' THEN 1 ELSE 0 END) as active, " +
                "SUM(CASE WHEN status = 'disabled' THEN 1 ELSE 0 END) as disabled, " +
                "COUNT(DISTINCT department) as departments " +
                "FROM User";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                stats.setTotalUsers(rs.getInt("total"));
                stats.setActiveUsers(rs.getInt("active"));
                stats.setDisabledUsers(rs.getInt("disabled"));
                stats.setTotalDepartments(rs.getInt("departments"));
            }
        }
        return stats;
    }

    /**
     * 记录用户变更日志
     */
    public boolean recordUserChange(Long userId, Long changedBy, String changeType, String reason) throws SQLException {
        String sql = "INSERT INTO UserChange (user_id, changed_by, change_type, reason) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            pstmt.setLong(2, changedBy);
            pstmt.setString(3, changeType);
            pstmt.setString(4, reason);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 获取用户变更历史
     */
    public List<UserChangeRecord> getUserChangeHistory(Long userId) throws SQLException {
        List<UserChangeRecord> changes = new ArrayList<>();
        String sql = "SELECT uc.*, u1.username as target_user, u2.username as changer " +
                "FROM UserChange uc " +
                "LEFT JOIN User u1 ON uc.user_id = u1.user_id " +
                "LEFT JOIN User u2 ON uc.changed_by = u2.user_id " +
                "WHERE uc.user_id = ? ORDER BY uc.change_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                UserChangeRecord change = new UserChangeRecord();
                change.setChangeId(rs.getLong("change_id"));
                change.setUserId(rs.getLong("user_id"));
                change.setChangedBy(rs.getLong("changed_by"));
                change.setChangeDate(rs.getTimestamp("change_date").toLocalDateTime());
                change.setChangeType(rs.getString("change_type"));
                change.setOldValue(rs.getString("old_value"));
                change.setNewValue(rs.getString("new_value"));
                change.setReason(rs.getString("reason"));
                change.setTargetUsername(rs.getString("target_user"));
                change.setChangerUsername(rs.getString("changer"));
                changes.add(change);
            }
        }
        return changes;
    }

    /**
     * 将ResultSet映射到User对象
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getLong("user_id"));
        user.setUsername(rs.getString("username"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setDepartment(rs.getString("department"));
        user.setStatus(User.UserStatus.valueOf(rs.getString("status").toUpperCase()));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) {
            user.setLastLogin(lastLogin.toLocalDateTime());
        }

        return user;
    }

    /**
     * 用户统计信息类
     */
    public static class UserStatistics {
        private int totalUsers;
        private int activeUsers;
        private int disabledUsers;
        private int totalDepartments;

        // Getter和Setter方法
        public int getTotalUsers() { return totalUsers; }
        public void setTotalUsers(int totalUsers) { this.totalUsers = totalUsers; }

        public int getActiveUsers() { return activeUsers; }
        public void setActiveUsers(int activeUsers) { this.activeUsers = activeUsers; }

        public int getDisabledUsers() { return disabledUsers; }
        public void setDisabledUsers(int disabledUsers) { this.disabledUsers = disabledUsers; }

        public int getTotalDepartments() { return totalDepartments; }
        public void setTotalDepartments(int totalDepartments) { this.totalDepartments = totalDepartments; }

        @Override
        public String toString() {
            return String.format("总用户数: %d, 活跃: %d, 禁用: %d, 部门数: %d",
                    totalUsers, activeUsers, disabledUsers, totalDepartments);
        }
    }

    /**
     * 用户变更记录类
     */
    public static class UserChangeRecord {
        private Long changeId;
        private Long userId;
        private Long changedBy;
        private java.time.LocalDateTime changeDate;
        private String changeType;
        private String oldValue;
        private String newValue;
        private String reason;
        private String targetUsername;
        private String changerUsername;

        // Getter和Setter方法
        public Long getChangeId() { return changeId; }
        public void setChangeId(Long changeId) { this.changeId = changeId; }

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public Long getChangedBy() { return changedBy; }
        public void setChangedBy(Long changedBy) { this.changedBy = changedBy; }

        public java.time.LocalDateTime getChangeDate() { return changeDate; }
        public void setChangeDate(java.time.LocalDateTime changeDate) { this.changeDate = changeDate; }

        public String getChangeType() { return changeType; }
        public void setChangeType(String changeType) { this.changeType = changeType; }

        public String getOldValue() { return oldValue; }
        public void setOldValue(String oldValue) { this.oldValue = oldValue; }

        public String getNewValue() { return newValue; }
        public void setNewValue(String newValue) { this.newValue = newValue; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }

        public String getTargetUsername() { return targetUsername; }
        public void setTargetUsername(String targetUsername) { this.targetUsername = targetUsername; }

        public String getChangerUsername() { return changerUsername; }
        public void setChangerUsername(String changerUsername) { this.changerUsername = changerUsername; }

        @Override
        public String toString() {
            return String.format("UserChangeRecord{changeId=%d, userId=%d, changeType=%s, changeDate=%s}",
                    changeId, userId, changeType, changeDate);
        }
    }
    // 在 UserDAO 类中添加以下方法


    /**
     * 获取所有权限列表（修正版）
     */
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

    /**
     * 获取角色拥有的权限（修正版）
     */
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

    /**
     * 为角色分配权限
     */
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

    /**
     * 撤销角色的权限
     */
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

    /**
     * 批量更新角色权限
     */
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

    /**
     * 检查角色是否拥有特定权限
     */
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

    /**
     * 获取角色的权限统计
     */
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

    /**
     * 批量获取用户角色映射（用于用户表格显示）
     */
    public Map<Long, String> getUserRolesForUsers(List<User> users) throws SQLException {
        Map<Long, String> roleMap = new HashMap<>();
        if (users.isEmpty()) {
            return roleMap;
        }

        // 收集所有用户ID
        Set<Long> userIds = new HashSet<>();
        for (User user : users) {
            userIds.add(user.getUserId());
        }

        // 构建IN查询
        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT u.user_id, r.role_name " +
                        "FROM User u " +
                        "LEFT JOIN UserRole ur ON u.user_id = ur.user_id " +
                        "LEFT JOIN Role r ON ur.role_id = r.role_id " +
                        "WHERE u.user_id IN ("
        );

        for (int i = 0; i < userIds.size(); i++) {
            sqlBuilder.append("?");
            if (i < userIds.size() - 1) {
                sqlBuilder.append(",");
            }
        }
        sqlBuilder.append(")");

        String sql = sqlBuilder.toString();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int index = 1;
            for (Long userId : userIds) {
                pstmt.setLong(index++, userId);
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Long userId = rs.getLong("user_id");
                String roleName = rs.getString("role_name");
                if (roleName != null) {
                    roleMap.put(userId, roleName);
                } else {
                    roleMap.put(userId, "未分配角色");
                }
            }

            // 确保所有用户都有角色信息（即使没有关联角色）
            for (Long userId : userIds) {
                if (!roleMap.containsKey(userId)) {
                    roleMap.put(userId, "未分配角色");
                }
            }
        }

        return roleMap;

    }
    /**
     * 数据范围管理相关方法
     */
    public List<DataScope> getAllDataScopes() throws SQLException {
        List<DataScope> scopes = new ArrayList<>();
        String sql = "SELECT * FROM DataScope ORDER BY scope_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                DataScope scope = new DataScope();
                scope.setScopeId(rs.getLong("scope_id"));
                scope.setScopeCode(rs.getString("scope_code"));
                scope.setScopeName(rs.getString("scope_name"));
                scope.setDescription(rs.getString("description"));
                scopes.add(scope);
            }
        }
        return scopes;
    }

    public boolean updateRoleDataScope(Long roleId, String moduleName, Long scopeId) throws SQLException {
        String sql = "INSERT INTO RoleDataScope (role_id, module_name, scope_id) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE scope_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, roleId);
            pstmt.setString(2, moduleName);
            pstmt.setLong(3, scopeId);
            pstmt.setLong(4, scopeId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    public DataScope getRoleDataScope(Long roleId, String moduleName) throws SQLException {
        String sql = "SELECT ds.* FROM RoleDataScope rds " +
                "JOIN DataScope ds ON rds.scope_id = ds.scope_id " +
                "WHERE rds.role_id = ? AND rds.module_name = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, roleId);
            pstmt.setString(2, moduleName);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                DataScope scope = new DataScope();
                scope.setScopeId(rs.getLong("scope_id"));
                scope.setScopeCode(rs.getString("scope_code"));
                scope.setScopeName(rs.getString("scope_name"));
                scope.setDescription(rs.getString("description"));
                return scope;
            }
            return null;
        }
    }

    /**
     * 角色约束管理相关方法
     */
    public List<RoleConstraint> getAllRoleConstraints() throws SQLException {
        List<RoleConstraint> constraints = new ArrayList<>();
        String sql = "SELECT rc.*, r1.role_name, r2.role_name as related_role_name " +
                "FROM RoleConstraint rc " +
                "LEFT JOIN Role r1 ON rc.role_id = r1.role_id " +
                "LEFT JOIN Role r2 ON rc.related_role_id = r2.role_id " +
                "ORDER BY rc.constraint_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                RoleConstraint constraint = new RoleConstraint();
                constraint.setConstraintId(rs.getLong("constraint_id"));
                constraint.setRoleId(rs.getLong("role_id"));
                constraint.setConstraintType(RoleConstraint.ConstraintType.valueOf(rs.getString("constraint_type")));
                constraint.setRelatedRoleId(rs.getLong("related_role_id"));
                constraint.setMaxCount(rs.getInt("max_count"));
                constraint.setStartTime(rs.getTime("start_time"));
                constraint.setEndTime(rs.getTime("end_time"));
                constraint.setDescription(rs.getString("description"));
                constraint.setRoleName(rs.getString("role_name"));
                constraint.setRelatedRoleName(rs.getString("related_role_name"));
                constraints.add(constraint);
            }
        }
        return constraints;
    }

    public boolean createRoleConstraint(RoleConstraint constraint) throws SQLException {
        String sql = "INSERT INTO RoleConstraint (role_id, constraint_type, related_role_id, max_count, start_time, end_time, description) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, constraint.getRoleId());
            pstmt.setString(2, constraint.getConstraintType().name());
            setNullableLong(pstmt, 3, constraint.getRelatedRoleId());
            setNullableInt(pstmt, 4, constraint.getMaxCount());
            setNullableTime(pstmt, 5, constraint.getStartTime());
            setNullableTime(pstmt, 6, constraint.getEndTime());
            pstmt.setString(7, constraint.getDescription());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    public boolean deleteRoleConstraint(Long constraintId) throws SQLException {
        String sql = "DELETE FROM RoleConstraint WHERE constraint_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, constraintId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 角色继承管理相关方法
     */
    public List<RoleInheritance> getAllRoleInheritances() throws SQLException {
        List<RoleInheritance> inheritances = new ArrayList<>();
        String sql = "SELECT ri.*, p.role_name as parent_role_name, c.role_name as child_role_name " +
                "FROM RoleInheritance ri " +
                "JOIN Role p ON ri.parent_role_id = p.role_id " +
                "JOIN Role c ON ri.child_role_id = c.role_id " +
                "ORDER BY ri.parent_role_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                RoleInheritance inheritance = new RoleInheritance();
                inheritance.setInheritanceId(rs.getLong("inheritance_id"));
                inheritance.setParentRoleId(rs.getLong("parent_role_id"));
                inheritance.setChildRoleId(rs.getLong("child_role_id"));
                inheritance.setParentRoleName(rs.getString("parent_role_name"));
                inheritance.setChildRoleName(rs.getString("child_role_name"));
                inheritances.add(inheritance);
            }
        }
        return inheritances;
    }

    public boolean createRoleInheritance(Long parentRoleId, Long childRoleId) throws SQLException {
        String sql = "INSERT INTO RoleInheritance (parent_role_id, child_role_id) VALUES (?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, parentRoleId);
            pstmt.setLong(2, childRoleId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    public boolean deleteRoleInheritance(Long inheritanceId) throws SQLException {
        String sql = "DELETE FROM RoleInheritance WHERE inheritance_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, inheritanceId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // 辅助方法
    private void setNullableLong(PreparedStatement pstmt, int index, Long value) throws SQLException {
        if (value != null) {
            pstmt.setLong(index, value);
        } else {
            pstmt.setNull(index, Types.BIGINT);
        }
    }

    private void setNullableInt(PreparedStatement pstmt, int index, Integer value) throws SQLException {
        if (value != null) {
            pstmt.setInt(index, value);
        } else {
            pstmt.setNull(index, Types.INTEGER);
        }
    }

    private void setNullableTime(PreparedStatement pstmt, int index, Time value) throws SQLException {
        if (value != null) {
            pstmt.setTime(index, value);
        } else {
            pstmt.setNull(index, Types.TIME);
        }
    }
    /**
     * 创建新角色
     */
    public Long createRole(String roleName, String description) throws SQLException {
        String sql = "INSERT INTO Role (role_name, description) VALUES (?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, roleName);
            pstmt.setString(2, description);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("创建角色失败");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long roleId = generatedKeys.getLong(1);
                    System.out.println("✅ 角色创建成功，角色ID: " + roleId);
                    return roleId;
                } else {
                    throw new SQLException("创建角色失败，未获取到ID");
                }
            }
        }
    }

    /**
     * 检查角色名称是否已存在
     */
    public boolean isRoleNameExists(String roleName, Long excludeRoleId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Role WHERE role_name = ?";
        if (excludeRoleId != null) {
            sql += " AND role_id != ?";
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, roleName);
            if (excludeRoleId != null) {
                pstmt.setLong(2, excludeRoleId);
            }

            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }
}