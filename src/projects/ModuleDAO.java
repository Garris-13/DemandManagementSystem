import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ModuleDAO {

    /**
     * 创建模块
     */
    public Long createModule(Module module) throws SQLException {
        String sql = "INSERT INTO Module (project_id, name, description) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, module.getProjectId());
            pstmt.setString(2, module.getName());
            pstmt.setString(3, module.getDescription());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("创建模块失败");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                } else {
                    throw new SQLException("创建模块失败，未获取到ID");
                }
            }
        }
    }

    /**
     * 根据模块ID获取模块
     */
    public Module getModuleById(Long moduleId) throws SQLException {
        String sql = "SELECT * FROM Module WHERE module_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, moduleId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToModule(rs);
            }
            return null;
        }
    }

    /**
     * 根据项目ID获取模块列表
     */
    public List<Module> getModulesByProjectId(Long projectId) throws SQLException {
        List<Module> modules = new ArrayList<>();
        String sql = "SELECT * FROM Module WHERE project_id = ? ORDER BY module_id";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                modules.add(mapResultSetToModule(rs));
            }
        }
        return modules;
    }

    /**
     * 获取所有模块
     */
    public List<Module> getAllModules() throws SQLException {
        List<Module> modules = new ArrayList<>();
        String sql = "SELECT * FROM Module ORDER BY project_id, module_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                modules.add(mapResultSetToModule(rs));
            }
        }
        return modules;
    }

    /**
     * 更新模块信息
     */
    public boolean updateModule(Module module) throws SQLException {
        String sql = "UPDATE Module SET name = ?, description = ? WHERE module_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, module.getName());
            pstmt.setString(2, module.getDescription());
            pstmt.setLong(3, module.getModuleId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 删除模块
     */
    public boolean deleteModule(Long moduleId) throws SQLException {
        String sql = "DELETE FROM Module WHERE module_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, moduleId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 检查模块名称在项目中是否已存在
     */
    public boolean isModuleNameExists(Long projectId, String moduleName) throws SQLException {
        return isModuleNameExists(projectId, moduleName, null);
    }

    /**
     * 检查模块名称在项目中是否已存在（排除指定模块）
     */
    public boolean isModuleNameExists(Long projectId, String moduleName, Long excludeModuleId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Module WHERE project_id = ? AND name = ?";
        if (excludeModuleId != null) {
            sql += " AND module_id != ?";
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            pstmt.setString(2, moduleName);
            if (excludeModuleId != null) {
                pstmt.setLong(3, excludeModuleId);
            }

            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * 将ResultSet映射到Module对象
     */
    private Module mapResultSetToModule(ResultSet rs) throws SQLException {
        Module module = new Module();
        module.setModuleId(rs.getLong("module_id"));
        module.setProjectId(rs.getLong("project_id"));
        module.setName(rs.getString("name"));
        module.setDescription(rs.getString("description"));
        return module;
    }
}