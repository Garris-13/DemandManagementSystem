import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequirementAcquisitionDAO {

    /**
     * 创建需求获取记录
     */
    public Long createAcquisition(RequirementAcquisition acquisition) throws SQLException {
        String sql = "INSERT INTO RequirementAcquisition (req_id, source, collected_by, notes) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, acquisition.getReqId());
            pstmt.setString(2, acquisition.getSource());
            pstmt.setLong(3, acquisition.getCollectedBy());
            pstmt.setString(4, acquisition.getNotes());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("创建需求获取记录失败");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                } else {
                    throw new SQLException("创建需求获取记录失败，未获取到ID");
                }
            }
        }
    }

    /**
     * 根据需求ID获取获取记录
     */
    public List<RequirementAcquisition> getAcquisitionsByRequirementId(Long reqId) throws SQLException {
        List<RequirementAcquisition> acquisitions = new ArrayList<>();
        String sql = "SELECT * FROM RequirementAcquisition WHERE req_id = ? ORDER BY collected_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, reqId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                acquisitions.add(mapResultSetToAcquisition(rs));
            }
        }
        return acquisitions;
    }

    /**
     * 根据获取记录ID获取详情
     */
    public RequirementAcquisition getAcquisitionById(Long acqId) throws SQLException {
        String sql = "SELECT * FROM RequirementAcquisition WHERE acq_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, acqId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToAcquisition(rs);
            }
            return null;
        }
    }

    /**
     * 更新需求获取记录
     */
    public boolean updateAcquisition(RequirementAcquisition acquisition) throws SQLException {
        String sql = "UPDATE RequirementAcquisition SET source = ?, collected_by = ?, notes = ? WHERE acq_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, acquisition.getSource());
            pstmt.setLong(2, acquisition.getCollectedBy());
            pstmt.setString(3, acquisition.getNotes());
            pstmt.setLong(4, acquisition.getAcqId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 删除需求获取记录
     */
    public boolean deleteAcquisition(Long acqId) throws SQLException {
        String sql = "DELETE FROM RequirementAcquisition WHERE acq_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, acqId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 获取所有需求获取记录
     */
    public List<RequirementAcquisition> getAllAcquisitions() throws SQLException {
        List<RequirementAcquisition> acquisitions = new ArrayList<>();
        String sql = "SELECT * FROM RequirementAcquisition ORDER BY collected_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                acquisitions.add(mapResultSetToAcquisition(rs));
            }
        }
        return acquisitions;
    }

    /**
     * 将ResultSet映射到RequirementAcquisition对象
     */
    private RequirementAcquisition mapResultSetToAcquisition(ResultSet rs) throws SQLException {
        RequirementAcquisition acquisition = new RequirementAcquisition();
        acquisition.setAcqId(rs.getLong("acq_id"));
        acquisition.setReqId(rs.getLong("req_id"));
        acquisition.setSource(rs.getString("source"));
        acquisition.setCollectedBy(rs.getLong("collected_by"));
        acquisition.setCollectedDate(rs.getTimestamp("collected_date").toLocalDateTime());
        acquisition.setNotes(rs.getString("notes"));
        return acquisition;
    }
}