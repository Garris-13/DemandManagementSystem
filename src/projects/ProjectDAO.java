import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectDAO {

    /**
     * 创建新项目
     */
    public Long createProject(Project project) throws SQLException {
        String sql = "INSERT INTO Project (name, description, start_date, end_date, status) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, project.getName());
            pstmt.setString(2, project.getDescription());
            pstmt.setDate(3, project.getStartDate() != null ? Date.valueOf(project.getStartDate()) : null);
            pstmt.setDate(4, project.getEndDate() != null ? Date.valueOf(project.getEndDate()) : null);
            pstmt.setString(5, project.getStatus().name().toLowerCase());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("创建项目失败");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long projectId = generatedKeys.getLong(1);
                    System.out.println("✅ 项目创建成功，项目ID: " + projectId);
                    return projectId;
                } else {
                    throw new SQLException("创建项目失败，未获取到ID");
                }
            }
        }
    }

    /**
     * 根据项目ID获取项目
     */
    public Project getProjectById(Long projectId) throws SQLException {
        String sql = "SELECT * FROM Project WHERE project_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToProject(rs);
            }
            return null;
        }
    }

    /**
     * 获取所有项目
     */
    public List<Project> getAllProjects() throws SQLException {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM Project ORDER BY project_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                projects.add(mapResultSetToProject(rs));
            }
        }
        return projects;
    }

    /**
     * 获取活跃项目
     */
    public List<Project> getActiveProjects() throws SQLException {
        List<Project> projects = new ArrayList<>();
        String sql = "SELECT * FROM Project WHERE status = 'active' ORDER BY project_id";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                projects.add(mapResultSetToProject(rs));
            }
        }
        return projects;
    }

    /**
     * 更新项目信息
     */
    public boolean updateProject(Project project) throws SQLException {
        String sql = "UPDATE Project SET name = ?, description = ?, start_date = ?, end_date = ?, status = ? WHERE project_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, project.getName());
            pstmt.setString(2, project.getDescription());
            pstmt.setDate(3, project.getStartDate() != null ? Date.valueOf(project.getStartDate()) : null);
            pstmt.setDate(4, project.getEndDate() != null ? Date.valueOf(project.getEndDate()) : null);
            pstmt.setString(5, project.getStatus().name().toLowerCase());
            pstmt.setLong(6, project.getProjectId());

            int affectedRows = pstmt.executeUpdate();
            System.out.println("✅ 更新项目影响行数: " + affectedRows);
            return affectedRows > 0;
        }
    }

    /**
     * 删除项目
     */
    public boolean deleteProject(Long projectId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false); // 开启事务

            // 1. 检查是否有相关的需求
            if (hasProjectRelatedRequirements(projectId)) {
                throw new SQLException("项目有关联的需求记录，无法删除");
            }

            // 2. 删除相关的模块（如果存在）
            try {
                String deleteModulesSql = "DELETE FROM Module WHERE project_id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(deleteModulesSql)) {
                    pstmt.setLong(1, projectId);
                    pstmt.executeUpdate();
                }
            } catch (SQLException e) {
                System.out.println("⚠️ 删除模块记录失败或Module表不存在: " + e.getMessage());
            }

            // 3. 删除相关的版本（如果存在）
            try {
                String deleteVersionsSql = "DELETE FROM Version WHERE project_id = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(deleteVersionsSql)) {
                    pstmt.setLong(1, projectId);
                    pstmt.executeUpdate();
                }
            } catch (SQLException e) {
                System.out.println("⚠️ 删除版本记录失败或Version表不存在: " + e.getMessage());
            }

            // 4. 删除项目
            String deleteProjectSql = "DELETE FROM Project WHERE project_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteProjectSql)) {
                pstmt.setLong(1, projectId);
                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    conn.commit();
                    System.out.println("✅ 项目删除成功，项目ID: " + projectId);
                    return true;
                } else {
                    conn.rollback();
                    System.out.println("❌ 项目删除失败，未找到项目ID: " + projectId);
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
     * 检查项目是否有关联的需求
     */
    public boolean hasProjectRelatedRequirements(Long projectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Requirement WHERE project_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, projectId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }


    /**
     * 检查项目名称是否已存在
     */
    public boolean isProjectNameExists(String projectName) throws SQLException {
        return isProjectNameExists(projectName, null);
    }

    /**
     * 检查项目名称是否已存在（排除指定项目）
     */
    public boolean isProjectNameExists(String projectName, Long excludeProjectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Project WHERE name = ?";
        if (excludeProjectId != null) {
            sql += " AND project_id != ?";
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, projectName);
            if (excludeProjectId != null) {
                pstmt.setLong(2, excludeProjectId);
            }

            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * 获取项目统计信息
     */
    public ProjectStatistics getProjectStatistics() throws SQLException {
        ProjectStatistics stats = new ProjectStatistics();
        String sql = "SELECT " +
                "COUNT(*) as total, " +
                "SUM(CASE WHEN status = 'active' THEN 1 ELSE 0 END) as active, " +
                "SUM(CASE WHEN status = 'closed' THEN 1 ELSE 0 END) as closed, " +
                "SUM(CASE WHEN status = 'archived' THEN 1 ELSE 0 END) as archived " +
                "FROM Project";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                stats.setTotalProjects(rs.getInt("total"));
                stats.setActiveProjects(rs.getInt("active"));
                stats.setClosedProjects(rs.getInt("closed"));
                stats.setArchivedProjects(rs.getInt("archived"));
            }
        }
        return stats;
    }

    /**
     * 获取项目的需求数量
     */
    public int getRequirementCountByProject(Long projectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Requirement WHERE project_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, projectId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * 记录项目变更日志
     */
    public boolean recordProjectChange(Long projectId, Long changedBy, String changeType, String reason) throws SQLException {
        String sql = "INSERT INTO ProjectChange (project_id, changed_by, change_type, reason) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            pstmt.setLong(2, changedBy);
            pstmt.setString(3, changeType);
            pstmt.setString(4, reason);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 将ResultSet映射到Project对象
     */
    private Project mapResultSetToProject(ResultSet rs) throws SQLException {
        Project project = new Project();
        project.setProjectId(rs.getLong("project_id"));
        project.setName(rs.getString("name"));
        project.setDescription(rs.getString("description"));

        Date startDate = rs.getDate("start_date");
        if (startDate != null) {
            project.setStartDate(startDate.toLocalDate());
        }

        Date endDate = rs.getDate("end_date");
        if (endDate != null) {
            project.setEndDate(endDate.toLocalDate());
        }

        project.setStatus(Project.ProjectStatus.valueOf(rs.getString("status").toUpperCase()));

        return project;
    }

    /**
     * 项目统计信息类
     */
    public static class ProjectStatistics {
        private int totalProjects;
        private int activeProjects;
        private int closedProjects;
        private int archivedProjects;

        // Getter和Setter方法
        public int getTotalProjects() { return totalProjects; }
        public void setTotalProjects(int totalProjects) { this.totalProjects = totalProjects; }

        public int getActiveProjects() { return activeProjects; }
        public void setActiveProjects(int activeProjects) { this.activeProjects = activeProjects; }

        public int getClosedProjects() { return closedProjects; }
        public void setClosedProjects(int closedProjects) { this.closedProjects = closedProjects; }

        public int getArchivedProjects() { return archivedProjects; }
        public void setArchivedProjects(int archivedProjects) { this.archivedProjects = archivedProjects; }

        @Override
        public String toString() {
            return String.format("总项目数: %d, 活跃: %d, 已关闭: %d, 已归档: %d",
                    totalProjects, activeProjects, closedProjects, archivedProjects);
        }
    }

    /**
     * 项目变更记录类
     */
    public static class ProjectChangeRecord {
        private Long changeId;
        private Long projectId;
        private Long changedBy;
        private java.time.LocalDateTime changeDate;
        private String changeType;
        private String oldValue;
        private String newValue;
        private String reason;
        private String projectName;
        private String changerUsername;

        // Getter和Setter方法
        public Long getChangeId() { return changeId; }
        public void setChangeId(Long changeId) { this.changeId = changeId; }

        public Long getProjectId() { return projectId; }
        public void setProjectId(Long projectId) { this.projectId = projectId; }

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

        public String getProjectName() { return projectName; }
        public void setProjectName(String projectName) { this.projectName = projectName; }

        public String getChangerUsername() { return changerUsername; }
        public void setChangerUsername(String changerUsername) { this.changerUsername = changerUsername; }

        @Override
        public String toString() {
            return String.format("ProjectChangeRecord{changeId=%d, projectId=%d, changeType=%s, changeDate=%s}",
                    changeId, projectId, changeType, changeDate);
        }
    }

}