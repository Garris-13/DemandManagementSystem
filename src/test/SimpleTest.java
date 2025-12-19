package test;// test.SimpleTest.java
import java.sql.*;

public class SimpleTest {
    public static void main(String[] args) {
        System.out.println("=== 简单连接测试 ===");

        // 修正URL拼写：jdbe → jdbc
        String url = "jdbc:mysql://127.0.0.1:3306/requirement_db?useSSL=false&serverTimezone=Asia/Shanghai";
        String user = "root";
        String password = "ljr2234412908";

        System.out.println("尝试连接: " + url);
        System.out.println("用户名: " + user);

        try {
            // 测试驱动加载
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ 驱动加载成功");

            // 测试连接
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("✅ 数据库连接成功！");

            conn.close();

        } catch (ClassNotFoundException e) {
            System.err.println("❌ 驱动加载失败: " + e.getMessage());
            System.out.println("当前classpath: " + System.getProperty("java.class.path"));
        } catch (SQLException e) {
            System.err.println("❌ 连接失败: " + e.getMessage());
        }
    }
}