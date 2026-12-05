import java.sql.SQLException;
import java.util.List;

/**
 * 密码更新工具 - 用于更新 requirement_db 数据库中的用户密码
 * 功能：将数据库中的密码更新为与登录系统一致的密码
 */
public class PasswordUpdater {

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("       密码更新工具 v1.0");
        System.out.println("==========================================");

        try {
            // 检查数据库连接
            System.out.println("🔍 检查数据库连接...");
            if (!DatabaseConfig.testSimpleConnection()) {
                System.err.println("❌ 无法连接到 requirement_db 数据库");
                System.out.println("请检查：");
                System.out.println("1. MySQL服务是否启动");
                System.out.println("2. 数据库requirement_db是否存在");
                System.out.println("3. 用户名密码是否正确");
                return;
            }
            System.out.println("✅ 数据库连接正常");

            // 执行密码更新
            updateUserPasswords();

        } catch (Exception e) {
            System.err.println("❌ 密码更新过程发生错误: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("==========================================");
    }

    /**
     * 更新所有用户密码
     */
    private static void updateUserPasswords() throws SQLException {
        UserDAO userDAO = new UserDAO();
        List<User> users = userDAO.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("⚠️ 数据库中没有任何用户记录");
            System.out.println("请先执行数据库初始化脚本");
            return;
        }

        System.out.println("\n📊 当前数据库中的用户列表:");
        System.out.println("用户名       | 姓名       | 部门       | 当前密码");
        System.out.println("------------|------------|------------|------------");

        for (User user : users) {
            System.out.printf("%-12s | %-10s | %-10s | %s%n",
                    user.getUsername(),
                    user.getFullName(),
                    user.getDepartment(),
                    user.getPasswordHash());
        }

        System.out.println("\n🔄 开始更新密码...");
        int updatedCount = 0;

        for (User user : users) {
            String oldPassword = user.getPasswordHash();
            String newPassword = getStandardPassword(user.getUsername());

            if (!oldPassword.equals(newPassword)) {
                System.out.printf("更新用户 %s: %s → %s%n",
                        user.getUsername(), oldPassword, newPassword);

                user.setPasswordHash(newPassword);
                if (userDAO.updateUser(user)) {
                    updatedCount++;
                    System.out.println("  ✅ 更新成功");
                } else {
                    System.out.println("  ❌ 更新失败");
                }
            } else {
                System.out.printf("用户 %s 密码已是最新: %s%n", user.getUsername(), oldPassword);
            }
        }

        System.out.println("\n✅ 密码更新完成!");
        System.out.println("总计处理用户: " + users.size() + " 个");
        System.out.println("成功更新: " + updatedCount + " 个");

        // 显示更新后的密码对照表
        displayPasswordReference();
    }

    /**
     * 根据用户名生成标准密码
     */
    private static String getStandardPassword(String username) {
        switch (username.toLowerCase()) {
            case "admin":
                return "admin123";
            case "manager1":
            case "manager2":
            case "pm1":
                return "manager123";
            case "dev1":
            case "dev2":
            case "test1":
                return "dev123";
            case "tester1":
                return "tester123";
            default:
                // 对于其他用户，使用基于用户名的默认密码
                return username.toLowerCase() + "123";
        }
    }

    /**
     * 显示密码参考表
     */
    private static void displayPasswordReference() {
        System.out.println("\n🔐 密码参考表（用于登录测试）:");
        System.out.println("==========================================");
        System.out.println("用户名       | 密码         | 角色描述");
        System.out.println("------------|--------------|-------------------");
        System.out.println("admin       | admin123     | 系统管理员");
        System.out.println("manager1    | manager123   | 需求管理人员");
        System.out.println("manager2    | manager123   | 需求管理人员");
        System.out.println("dev1        | dev123       | 需求开发人员");
        System.out.println("dev2        | dev123       | 需求开发人员");
        System.out.println("tester1     | tester123    | 测试人员");
        System.out.println("==========================================");
    }

    /**
     * 单独更新特定用户的密码（可选功能）
     */
    public static boolean updateSingleUserPassword(String username, String newPassword) {
        try {
            UserDAO userDAO = new UserDAO();
            User user = userDAO.getUserByUsername(username);

            if (user == null) {
                System.err.println("❌ 用户不存在: " + username);
                return false;
            }

            String oldPassword = user.getPasswordHash();
            user.setPasswordHash(newPassword);

            if (userDAO.updateUser(user)) {
                System.out.printf("✅ 用户 %s 密码更新成功: %s → %s%n",
                        username, oldPassword, newPassword);
                return true;
            } else {
                System.err.println("❌ 密码更新失败: " + username);
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ 更新密码时发生错误: " + e.getMessage());
            return false;
        }
    }

    /**
     * 重置所有用户密码为默认值（危险操作，慎用）
     */
    public static void resetAllPasswordsToDefault() {
        System.out.println("⚠️ 警告：即将重置所有用户密码!");
        System.out.println("此操作将影响所有用户的登录!");

        // 这里可以添加确认逻辑
        try {
            UserDAO userDAO = new UserDAO();
            List<User> users = userDAO.getAllUsers();

            for (User user : users) {
                String newPassword = getStandardPassword(user.getUsername());
                user.setPasswordHash(newPassword);
                userDAO.updateUser(user);
            }

            System.out.println("✅ 所有用户密码已重置为默认值");

        } catch (SQLException e) {
            System.err.println("❌ 重置密码失败: " + e.getMessage());
        }
    }
}