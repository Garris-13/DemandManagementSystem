import java.sql.*;
import java.util.*;

public class RequirementDAO {

    /**
     * 创建新需求
     */
    public Long createRequirement(Requirement requirement) throws SQLException {
        String sql = "INSERT INTO Requirement (req_code, title, description, type, priority, severity, status, created_by, project_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, requirement.getReqCode());
            pstmt.setString(2, requirement.getTitle());
            pstmt.setString(3, requirement.getDescription());
            pstmt.setString(4, requirement.getType().name().toLowerCase());
            pstmt.setString(5, requirement.getPriority().name().toLowerCase());
            pstmt.setString(6, requirement.getSeverity().name().toLowerCase());
            pstmt.setString(7, requirement.getStatus().name().toLowerCase());
            pstmt.setLong(8, requirement.getCreatedBy());
            pstmt.setLong(9, requirement.getProjectId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("创建需求失败");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                } else {
                    throw new SQLException("创建需求失败，未获取到ID");
                }
            }
        }
    }

    /**
     * 根据需求ID获取需求详情
     */
    public Requirement getRequirementById(Long reqId) throws SQLException {
        String sql = "SELECT * FROM Requirement WHERE req_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, reqId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToRequirement(rs);
            }
            return null;
        }
    }

    /**
     * 获取所有需求
     */
    public List<Requirement> getAllRequirements() throws SQLException {
        List<Requirement> requirements = new ArrayList<>();
        String sql = "SELECT * FROM Requirement ORDER BY req_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                requirements.add(mapResultSetToRequirement(rs));
            }
        }
        return requirements;
    }

    /**
     * 根据项目ID获取需求
     */
    public List<Requirement> getRequirementsByProject(Long projectId) throws SQLException {
        List<Requirement> requirements = new ArrayList<>();
        String sql = "SELECT * FROM Requirement WHERE project_id = ? ORDER BY req_id";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                requirements.add(mapResultSetToRequirement(rs));
            }
        }
        return requirements;
    }

    /**
     * 根据状态获取需求
     */
    public List<Requirement> getRequirementsByStatus(Requirement.ReqStatus status) throws SQLException {
        List<Requirement> requirements = new ArrayList<>();
        String sql = "SELECT * FROM Requirement WHERE status = ? ORDER BY req_id";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name().toLowerCase());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                requirements.add(mapResultSetToRequirement(rs));
            }
        }
        return requirements;
    }

    /**
     * 更新需求状态
     */
    public boolean updateRequirementStatus(Long reqId, Requirement.ReqStatus status) throws SQLException {
        String sql = "UPDATE Requirement SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE req_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name().toLowerCase());
            pstmt.setLong(2, reqId);

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * 分配需求给用户
     */
    public boolean assignRequirement(Long reqId, Long assignedTo) throws SQLException {
        String sql = "UPDATE Requirement SET assigned_to = ?, updated_at = CURRENT_TIMESTAMP WHERE req_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, assignedTo);
            pstmt.setLong(2, reqId);

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * 更新需求信息（不更新需求ID和创建时间）
     */
    public boolean updateRequirement(Requirement requirement) throws SQLException {
        String sql = "UPDATE Requirement SET " +
                "req_code = ?, title = ?, description = ?, type = ?, " +
                "priority = ?, severity = ?, status = ?, assigned_to = ?, " +
                "module_id = ?, version_id = ?, project_id = ?, updated_at = CURRENT_TIMESTAMP " +
                "WHERE req_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, requirement.getReqCode());
            pstmt.setString(2, requirement.getTitle());
            pstmt.setString(3, requirement.getDescription());
            pstmt.setString(4, requirement.getType().name().toLowerCase());
            pstmt.setString(5, requirement.getPriority().name().toLowerCase());
            pstmt.setString(6, requirement.getSeverity().name().toLowerCase());
            pstmt.setString(7, requirement.getStatus().name().toLowerCase());

            if (requirement.getAssignedTo() != null) {
                pstmt.setLong(8, requirement.getAssignedTo());
            } else {
                pstmt.setNull(8, java.sql.Types.BIGINT);
            }

            if (requirement.getModuleId() != null) {
                pstmt.setLong(9, requirement.getModuleId());
            } else {
                pstmt.setNull(9, java.sql.Types.BIGINT);
            }

            if (requirement.getVersionId() != null) {
                pstmt.setLong(10, requirement.getVersionId());
            } else {
                pstmt.setNull(10, java.sql.Types.BIGINT);
            }

            pstmt.setLong(11, requirement.getProjectId());
            pstmt.setLong(12, requirement.getReqId());

            int affectedRows = pstmt.executeUpdate();
            System.out.println("✅ 更新需求影响行数: " + affectedRows);
            return affectedRows > 0;
        }
    }

    /**
     * 获取所有用户列表（用于分配负责人）
     */
    public List<User> getAllUsers() throws SQLException {
        UserDAO userDAO = new UserDAO();
        return userDAO.getAllUsers();
    }

    /**
     * 获取所有项目列表（用于选择项目）
     */
    public List<Project> getAllProjects() throws SQLException {
        ProjectDAO projectDAO = new ProjectDAO();
        return projectDAO.getAllProjects();
    }

    /**
     * 将ResultSet映射到Requirement对象
     */
    private Requirement mapResultSetToRequirement(ResultSet rs) throws SQLException {
        Requirement requirement = new Requirement();
        requirement.setReqId(rs.getLong("req_id"));
        requirement.setReqCode(rs.getString("req_code"));
        requirement.setTitle(rs.getString("title"));
        requirement.setDescription(rs.getString("description"));

        // 处理枚举类型
        String typeStr = rs.getString("type");
        if (typeStr != null) {
            requirement.setType(Requirement.ReqType.valueOf(typeStr.toUpperCase()));
        }

        String priorityStr = rs.getString("priority");
        if (priorityStr != null) {
            requirement.setPriority(Requirement.Priority.valueOf(priorityStr.toUpperCase()));
        }

        String severityStr = rs.getString("severity");
        if (severityStr != null) {
            requirement.setSeverity(Requirement.Severity.valueOf(severityStr.toUpperCase()));
        }

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            requirement.setStatus(Requirement.ReqStatus.valueOf(statusStr.toUpperCase()));
        }

        requirement.setCreatedBy(rs.getLong("created_by"));

        long assignedTo = rs.getLong("assigned_to");
        requirement.setAssignedTo(rs.wasNull() ? null : assignedTo);

        long moduleId = rs.getLong("module_id");
        requirement.setModuleId(rs.wasNull() ? null : moduleId);

        long versionId = rs.getLong("version_id");
        requirement.setVersionId(rs.wasNull() ? null : versionId);

        requirement.setProjectId(rs.getLong("project_id"));
        requirement.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        requirement.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());

        return requirement;
    }
    // 在 RequirementDAO 类中添加以下方法

    /**
     * 删除需求
     */
    public boolean deleteRequirement(Long reqId) throws SQLException {
        // 先删除相关的子表记录（避免外键约束错误）
        String[] deleteSqls = {
                "DELETE FROM RequirementChange WHERE req_id = ?",
                "DELETE FROM RequirementTrace WHERE req_id = ?",
                "DELETE FROM RequirementConfirmation WHERE req_id = ?",
                "DELETE FROM RequirementAcquisition WHERE req_id = ?",
                "DELETE FROM Requirement WHERE req_id = ?"
        };

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false); // 开启事务

            for (String sql : deleteSqls) {
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setLong(1, reqId);
                    pstmt.executeUpdate();
                }
            }

            conn.commit();
            System.out.println("✅ 需求删除成功，需求ID: " + reqId);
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
     * 确认需求
     */
    public boolean confirmRequirement(Long reqId, Long confirmedBy,
                                      RequirementConfirmation.ConfirmationStatus status,
                                      String comments) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            // 1. 更新需求状态
            String updateReqSql = "UPDATE Requirement SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE req_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateReqSql)) {
                String newStatus = status == RequirementConfirmation.ConfirmationStatus.ACCEPTED ?
                        "confirmed" : "cancelled";
                pstmt.setString(1, newStatus);
                pstmt.setLong(2, reqId);
                pstmt.executeUpdate();
            }

            // 2. 记录确认信息
            String insertConfirmSql = "INSERT INTO RequirementConfirmation (req_id, confirmed_by, status, comments) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertConfirmSql)) {
                pstmt.setLong(1, reqId);
                pstmt.setLong(2, confirmedBy);
                pstmt.setString(3, status.name().toLowerCase());
                pstmt.setString(4, comments);
                pstmt.executeUpdate();
            }

            conn.commit();
            System.out.println("✅ 需求确认成功，需求ID: " + reqId + "，状态: " + status);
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
     * 获取需求的确认历史
     */
    public List<RequirementConfirmation> getRequirementConfirmations(Long reqId) throws SQLException {
        List<RequirementConfirmation> confirmations = new ArrayList<>();
        String sql = "SELECT * FROM RequirementConfirmation WHERE req_id = ? ORDER BY confirmed_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, reqId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                RequirementConfirmation confirmation = new RequirementConfirmation();
                confirmation.setConfirmId(rs.getLong("confirm_id"));
                confirmation.setReqId(rs.getLong("req_id"));
                confirmation.setConfirmedBy(rs.getLong("confirmed_by"));
                confirmation.setConfirmedAt(rs.getTimestamp("confirmed_at").toLocalDateTime());

                String statusStr = rs.getString("status");
                if (statusStr != null) {
                    confirmation.setStatus(RequirementConfirmation.ConfirmationStatus.valueOf(statusStr.toUpperCase()));
                }

                confirmation.setComments(rs.getString("comments"));
                confirmations.add(confirmation);
            }
        }
        return confirmations;
    }

    /**
     * 检查需求是否可以被删除（没有关联的重要数据）
     */
    public boolean canDeleteRequirement(Long reqId) throws SQLException {
        // 检查是否有重要的关联数据
        String sql = "SELECT COUNT(*) as count FROM RequirementTrace WHERE req_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, reqId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int traceCount = rs.getInt("count");
                return traceCount == 0; // 如果没有追踪记录，可以删除
            }
        }
        return true;
    }


    /**
     * 获取需求对应的项目信息
     */
    public String getProjectNameByRequirementId(Long reqId) throws SQLException {
        String sql = "SELECT p.name FROM Project p " +
                "JOIN Requirement r ON p.project_id = r.project_id " +
                "WHERE r.req_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, reqId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("name");
            }
            return "未知项目";
        }
    }

    /**
     * 批量获取项目名称映射
     */
    public Map<Long, String> getProjectNamesForRequirements(List<Requirement> requirements) throws SQLException {
        Map<Long, String> projectMap = new HashMap<>();
        if (requirements.isEmpty()) {
            return projectMap;
        }

        // 收集所有项目ID
        Set<Long> projectIds = new HashSet<>();
        for (Requirement req : requirements) {
            if (req.getProjectId() != null) {
                projectIds.add(req.getProjectId());
            }
        }

        if (projectIds.isEmpty()) {
            return projectMap;
        }

        // 构建IN查询
        String placeholders = String.join(",", Collections.nCopies(projectIds.size(), "?"));
        String sql = "SELECT project_id, name FROM Project WHERE project_id IN (" + placeholders + ")";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            int index = 1;
            for (Long projectId : projectIds) {
                pstmt.setLong(index++, projectId);
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                projectMap.put(rs.getLong("project_id"), rs.getString("name"));
            }
        }

        return projectMap;
    }

    /**
     * 根据用户ID获取用户自己的需求（SELF数据范围）
     */
    public List<Requirement> getRequirementsByUser(Long userId) throws SQLException {
        List<Requirement> requirements = new ArrayList<>();
        String sql = "SELECT * FROM Requirement WHERE created_by = ? OR assigned_to = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            pstmt.setLong(2, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                requirements.add(mapResultSetToRequirement(rs));
            }
        }
        return requirements;
    }

    /**
     * 根据用户部门获取需求（DEPARTMENT数据范围）
     */
    public List<Requirement> getRequirementsByUserDepartment(Long userId) throws SQLException {
        List<Requirement> requirements = new ArrayList<>();
        String sql = "SELECT r.* FROM Requirement r " +
                "JOIN User u ON r.created_by = u.user_id " +
                "WHERE u.department = (SELECT department FROM User WHERE user_id = ?) " +
                "ORDER BY r.created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                requirements.add(mapResultSetToRequirement(rs));
            }
        }
        return requirements;
    }

    /**
     * 根据用户参与的项目获取需求（PROJECT数据范围）
     */
    public List<Requirement> getRequirementsByUserProjects(Long userId) throws SQLException {
        List<Requirement> requirements = new ArrayList<>();
        String sql = "SELECT r.* FROM Requirement r " +
                "WHERE r.project_id IN ( " +
                "    SELECT project_id FROM UserProject WHERE user_id = ? " +
                "    UNION " +
                "    SELECT p.project_id FROM Project p " +
                "    JOIN User u ON p.created_by = u.user_id " +
                "    WHERE u.user_id = ? " +
                ") ORDER BY r.created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            pstmt.setLong(2, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                requirements.add(mapResultSetToRequirement(rs));
            }
        }
        return requirements;
    }

    /**
     * 获取分配给指定用户的已确认需求（用于需求开发人员）
     */
    public List<Requirement> getConfirmedRequirementsByAssignee(Long userId) throws SQLException {
        List<Requirement> requirements = new ArrayList<>();
        String sql = "SELECT * FROM Requirement WHERE assigned_to = ? AND status = 'CONFIRMED' ORDER BY created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                requirements.add(mapResultSetToRequirement(rs));
            }
        }
        return requirements;
    }

    /**
     * 获取用户创建的需求
     */
    public List<Requirement> getRequirementsCreatedByUser(Long userId) throws SQLException {
        List<Requirement> requirements = new ArrayList<>();
        String sql = "SELECT * FROM Requirement WHERE created_by = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                requirements.add(mapResultSetToRequirement(rs));
            }
        }
        return requirements;
    }

}