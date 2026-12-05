// DatabaseConfig.java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/requirement_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";
    private static final String USER = "root";
    private static final String PASSWORD = "ljr2234412908";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ MySQL驱动加载成功");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL驱动加载失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ 数据库连接成功");
            return conn;
        } catch (SQLException e) {
            System.err.println("❌ 数据库连接失败: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 测试数据库连接（新增方法）
     */
    public static void testConnection() {
        System.out.println("🔍 测试数据库连接...");
        System.out.println("连接URL: " + URL);
        System.out.println("用户名: " + USER);

        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ 数据库连接测试成功");

                // 获取数据库信息
                var metaData = conn.getMetaData();
                System.out.println("数据库产品: " + metaData.getDatabaseProductName());
                System.out.println("数据库版本: " + metaData.getDatabaseProductVersion());
                System.out.println("驱动版本: " + metaData.getDriverVersion());
            }
        } catch (SQLException e) {
            System.err.println("❌ 数据库连接测试失败: " + e.getMessage());
            System.out.println("请检查：");
            System.out.println("1. MySQL服务是否启动");
            System.out.println("2. 数据库是否存在: requirement_mgmt");
            System.out.println("3. 用户名密码是否正确");
            System.out.println("4. 网络连接是否正常");
        }
    }

    /**
     * 简单的连接测试（简化版）
     */
    public static boolean testSimpleConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * 获取数据库连接信息（用于调试）
     */
    public static String getConnectionInfo() {
        return String.format(
                "数据库信息:\nURL: %s\n用户: %s\n状态: %s",
                URL, USER, testSimpleConnection() ? "连接正常" : "连接失败"
        );
    }
}