import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VersionDAO {

    /**
     * 创建版本
     */
    public Long createVersion(Version version) throws SQLException {
        String sql = "INSERT INTO Version (project_id, version_number, release_date, description) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, version.getProjectId());
            pstmt.setString(2, version.getVersionNumber());
            pstmt.setDate(3, version.getReleaseDate() != null ? Date.valueOf(version.getReleaseDate()) : null);
            pstmt.setString(4, version.getDescription());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("创建版本失败");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                } else {
                    throw new SQLException("创建版本失败，未获取到ID");
                }
            }
        }
    }

    /**
     * 根据版本ID获取版本
     */
    public Version getVersionById(Long versionId) throws SQLException {
        String sql = "SELECT * FROM Version WHERE version_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, versionId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToVersion(rs);
            }
            return null;
        }
    }

    /**
     * 根据项目ID获取版本列表
     */
    public List<Version> getVersionsByProjectId(Long projectId) throws SQLException {
        List<Version> versions = new ArrayList<>();
        String sql = "SELECT * FROM Version WHERE project_id = ? ORDER BY release_date DESC, version_id";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                versions.add(mapResultSetToVersion(rs));
            }
        }
        return versions;
    }

    /**
     * 获取所有版本
     */
    public List<Version> getAllVersions() throws SQLException {
        List<Version> versions = new ArrayList<>();
        String sql = "SELECT * FROM Version ORDER BY project_id, release_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                versions.add(mapResultSetToVersion(rs));
            }
        }
        return versions;
    }

    /**
     * 更新版本信息
     */
    public boolean updateVersion(Version version) throws SQLException {
        String sql = "UPDATE Version SET version_number = ?, release_date = ?, description = ? WHERE version_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, version.getVersionNumber());
            pstmt.setDate(2, version.getReleaseDate() != null ? Date.valueOf(version.getReleaseDate()) : null);
            pstmt.setString(3, version.getDescription());
            pstmt.setLong(4, version.getVersionId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 删除版本
     */
    public boolean deleteVersion(Long versionId) throws SQLException {
        String sql = "DELETE FROM Version WHERE version_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, versionId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 检查版本号在项目中是否已存在
     */
    public boolean isVersionNumberExists(Long projectId, String versionNumber) throws SQLException {
        return isVersionNumberExists(projectId, versionNumber, null);
    }

    /**
     * 检查版本号在项目中是否已存在（排除指定版本）
     */
    public boolean isVersionNumberExists(Long projectId, String versionNumber, Long excludeVersionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Version WHERE project_id = ? AND version_number = ?";
        if (excludeVersionId != null) {
            sql += " AND version_id != ?";
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, projectId);
            pstmt.setString(2, versionNumber);
            if (excludeVersionId != null) {
                pstmt.setLong(3, excludeVersionId);
            }

            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * 将ResultSet映射到Version对象
     */
    private Version mapResultSetToVersion(ResultSet rs) throws SQLException {
        Version version = new Version();
        version.setVersionId(rs.getLong("version_id"));
        version.setProjectId(rs.getLong("project_id"));
        version.setVersionNumber(rs.getString("version_number"));

        Date releaseDate = rs.getDate("release_date");
        if (releaseDate != null) {
            version.setReleaseDate(releaseDate.toLocalDate());
        }

        version.setDescription(rs.getString("description"));
        return version;
    }
}