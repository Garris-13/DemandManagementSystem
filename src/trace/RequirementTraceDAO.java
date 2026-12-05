import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequirementTraceDAO {

    /**
     * 创建需求追踪记录
     */
    public Long createTrace(RequirementTrace trace) throws SQLException {
        String sql = "INSERT INTO RequirementTrace (req_id, related_artifact, artifact_type, linked_by) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, trace.getReqId());
            pstmt.setString(2, trace.getRelatedArtifact());
            pstmt.setString(3, trace.getArtifactType().name().toLowerCase());
            pstmt.setLong(4, trace.getLinkedBy());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("创建需求追踪记录失败");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getLong(1);
                } else {
                    throw new SQLException("创建需求追踪记录失败，未获取到ID");
                }
            }
        }
    }

    /**
     * 根据需求ID获取追踪记录
     */
    public List<RequirementTrace> getTracesByRequirementId(Long reqId) throws SQLException {
        List<RequirementTrace> traces = new ArrayList<>();
        String sql = "SELECT * FROM RequirementTrace WHERE req_id = ? ORDER BY linked_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, reqId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                traces.add(mapResultSetToTrace(rs));
            }
        }
        return traces;
    }

    /**
     * 根据追踪记录ID获取详情
     */
    public RequirementTrace getTraceById(Long traceId) throws SQLException {
        String sql = "SELECT * FROM RequirementTrace WHERE trace_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, traceId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToTrace(rs);
            }
            return null;
        }
    }

    /**
     * 更新需求追踪记录
     */
    public boolean updateTrace(RequirementTrace trace) throws SQLException {
        String sql = "UPDATE RequirementTrace SET related_artifact = ?, artifact_type = ? WHERE trace_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, trace.getRelatedArtifact());
            pstmt.setString(2, trace.getArtifactType().name().toLowerCase());
            pstmt.setLong(3, trace.getTraceId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 删除需求追踪记录
     */
    public boolean deleteTrace(Long traceId) throws SQLException {
        String sql = "DELETE FROM RequirementTrace WHERE trace_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, traceId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 获取所有需求追踪记录
     */
    public List<RequirementTrace> getAllTraces() throws SQLException {
        List<RequirementTrace> traces = new ArrayList<>();
        String sql = "SELECT * FROM RequirementTrace ORDER BY linked_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                traces.add(mapResultSetToTrace(rs));
            }
        }
        return traces;
    }

    /**
     * 根据工件类型获取追踪记录
     */
    public List<RequirementTrace> getTracesByArtifactType(RequirementTrace.ArtifactType artifactType) throws SQLException {
        List<RequirementTrace> traces = new ArrayList<>();
        String sql = "SELECT * FROM RequirementTrace WHERE artifact_type = ? ORDER BY linked_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, artifactType.name().toLowerCase());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                traces.add(mapResultSetToTrace(rs));
            }
        }
        return traces;
    }

    /**
     * 将ResultSet映射到RequirementTrace对象
     */
    private RequirementTrace mapResultSetToTrace(ResultSet rs) throws SQLException {
        RequirementTrace trace = new RequirementTrace();
        trace.setTraceId(rs.getLong("trace_id"));
        trace.setReqId(rs.getLong("req_id"));
        trace.setRelatedArtifact(rs.getString("related_artifact"));

        String artifactTypeStr = rs.getString("artifact_type");
        if (artifactTypeStr != null) {
            trace.setArtifactType(RequirementTrace.ArtifactType.valueOf(artifactTypeStr.toUpperCase()));
        }

        trace.setLinkedBy(rs.getLong("linked_by"));
        trace.setLinkedAt(rs.getTimestamp("linked_at").toLocalDateTime());
        return trace;
    }
}