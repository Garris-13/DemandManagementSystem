import java.sql.*;
import java.util.ArrayList;
import java.util.List;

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
}
