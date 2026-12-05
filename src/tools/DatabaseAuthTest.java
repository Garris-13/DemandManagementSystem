import java.sql.SQLException;
import java.util.List;

public class DatabaseAuthTest {
    public static void main(String[] args) {
        System.out.println("=== requirement_db 数据库认证功能测试 ===");

        try {
            // 测试数据库连接
            System.out.println("1. 测试数据库连接:");
            DatabaseConfig.testConnection();

            UserDAO userDAO = new UserDAO();

            // 测试2: 获取所有用户
            System.out.println("\n2. requirement_db 中的用户列表:");
            List<User> users = userDAO.getAllUsers();
            for (User user : users) {
                System.out.printf("   %-10s | %-8s | %-10s | %s%n",
                        user.getUsername(), user.getFullName(), user.getDepartment(), user.getPasswordHash());
            }

            // 测试3: 验证认证功能
            System.out.println("\n3. 认证测试:");
            testAuthentication(userDAO, "admin", "admin123");
            testAuthentication(userDAO, "manager1", "manager123");
            testAuthentication(userDAO, "dev1", "dev123");
            testAuthentication(userDAO, "admin", "wrongpassword");

        } catch (SQLException e) {
            System.err.println("测试失败: " + e.getMessage());
        }
    }

    private static void testAuthentication(UserDAO userDAO, String username, String password) throws SQLException {
        boolean isValid = userDAO.validateUserPassword(username, password);
        System.out.printf("   用户: %-12s 密码: %-12s → %s%n",
                username, password, isValid ? "✅ 认证成功" : "❌ 认证失败");
    }
}