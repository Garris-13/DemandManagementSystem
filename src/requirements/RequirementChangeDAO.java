import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequirementChangeDAO {

    /**
     * 创建需求变更记录（包含旧值和新值）
     */
    public Long createChange(RequirementChange change) throws SQLException {
        String sql = "INSERT INTO RequirementChange (req_id, changed_by, change_type, old_value, new_value, reason) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, change.getReqId());
            pstmt.setLong(2, change.getChangedBy());
            pstmt.setString(3, change.getChangeType());
            pstmt.setString(4, change.getOldValue());
            pstmt.setString(5, change.getNewValue());
            pstmt.setString(6, change.getReason());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("创建需求变更记录失败");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                } else {
                    throw new SQLException("创建需求变更记录失败，未获取到ID");
                }
            }
        }
    }

    /**
     * 根据需求ID获取变更记录
     */
    public List<RequirementChange> getChangesByRequirementId(Long reqId) throws SQLException {
        List<RequirementChange> changes = new ArrayList<>();
        String sql = "SELECT * FROM RequirementChange WHERE req_id = ? ORDER BY change_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, reqId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                changes.add(mapResultSetToChange(rs));
            }
        }
        return changes;
    }

    /**
     * 根据变更记录ID获取详情
     */
    public RequirementChange getChangeById(Long changeId) throws SQLException {
        String sql = "SELECT * FROM RequirementChange WHERE change_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, changeId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToChange(rs);
            }
            return null;
        }
    }

    /**
     * 获取所有需求变更记录
     */
    public List<RequirementChange> getAllChanges() throws SQLException {
        List<RequirementChange> changes = new ArrayList<>();
        String sql = "SELECT * FROM RequirementChange ORDER BY change_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                changes.add(mapResultSetToChange(rs));
            }
        }
        return changes;
    }

    /**
     * 根据变更类型获取变更记录
     */
    public List<RequirementChange> getChangesByType(String changeType) throws SQLException {
        List<RequirementChange> changes = new ArrayList<>();
        String sql = "SELECT * FROM RequirementChange WHERE change_type = ? ORDER BY change_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, changeType);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                changes.add(mapResultSetToChange(rs));
            }
        }
        return changes;
    }

    /**
     * 删除需求变更记录
     */
    public boolean deleteChange(Long changeId) throws SQLException {
        String sql = "DELETE FROM RequirementChange WHERE change_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, changeId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 将ResultSet映射到RequirementChange对象
     */
    private RequirementChange mapResultSetToChange(ResultSet rs) throws SQLException {
        RequirementChange change = new RequirementChange();
        change.setChangeId(rs.getLong("change_id"));
        change.setReqId(rs.getLong("req_id"));
        change.setChangedBy(rs.getLong("changed_by"));
        change.setChangeDate(rs.getTimestamp("change_date").toLocalDateTime());
        change.setChangeType(rs.getString("change_type"));
        change.setOldValue(rs.getString("old_value"));
        change.setNewValue(rs.getString("new_value"));
        change.setReason(rs.getString("reason"));
        return change;
    }
}