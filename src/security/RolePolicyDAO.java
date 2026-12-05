import java.sql.*;
import java.util.*;

final class RolePolicyDAO {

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
