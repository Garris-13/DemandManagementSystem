// RequirementManagementSystem.java

import javax.swing.*;

/**
 * 需求管理系统 - 主程序入口类
 */
public class RequirementManagementSystem2 {

    public static void main(String[] args) {
        // 检查是否有调试参数
        boolean debugMode = args.length > 0 && "debug".equals(args[0]);

        // 设置应用程序属性
        setupApplicationProperties();

        // 显示启动信息
        showStartupInfo();

        // 调试模式：执行额外检查
        if (debugMode) {
            runDebugChecks();
        }

        // 在事件调度线程中启动图形界面
        startGUI();
    }

    private static void setupApplicationProperties() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            System.out.println("✅ 系统外观设置成功");
        } catch (Exception e) {
            System.err.println("⚠️ 设置系统外观失败: " + e.getMessage());
        }
    }

    private static void showStartupInfo() {
        System.out.println("==========================================");
        System.out.println("        需求管理系统 v2.0.0");
        System.out.println("==========================================");
        System.out.println("Java版本: " + System.getProperty("java.version"));
        System.out.println("操作系统: " + System.getProperty("os.name"));
        System.out.println("启动时间: " + new java.util.Date());
        System.out.println("==========================================");
    }

    private static void runDebugChecks() {
        System.out.println("\n🔧 调试模式启动，执行系统检查...");

        // 检查系统环境
        checkEnvironment();

        // 测试数据库连接
        testDatabaseConnection();

        // 显示系统信息
        displaySystemInfo();

        System.out.println("🔧 系统检查完成\n");
    }

    private static void startGUI() {
        SwingUtilities.invokeLater(() -> {
            try {
                createAndShowLoginGUI();
            } catch (Exception e) {
                handleStartupError(e);
            }
        });
    }

    private static void createAndShowLoginGUI() {
        try {
            System.out.println("🚀 启动登录界面...");

            // 创建登录界面实例
            new LoginGUI_Fixed();

            System.out.println("✅ 登录界面启动成功");
            printTestAccounts();

        } catch (Exception e) {
            System.err.println("❌ 登录界面启动失败: " + e.getMessage());
            showErrorDialog("登录界面启动失败", e);
        }
    }

    private static void printTestAccounts() {
        System.out.println("\n👉 可用测试账号：");
        System.out.println("   管理员     - 用户名: admin    密码: admin123");
        System.out.println("   需求经理   - 用户名: manager1 密码: manager123");
        System.out.println("   开发人员   - 用户名: dev1     密码: dev123");
        System.out.println("==========================================\n");
    }

    /**
     * 检查系统环境
     */
    private static void checkEnvironment() {
        System.out.println("🔍 检查系统环境...");

        // 检查Java版本
        String javaVersion = System.getProperty("java.version");
        System.out.println("Java版本: " + javaVersion);

        // 检查工作目录
        String workingDir = System.getProperty("user.dir");
        System.out.println("工作目录: " + workingDir);

        // 检查类路径
        String classpath = System.getProperty("java.class.path");
        System.out.println("类路径长度: " + classpath.length() + " 字符");
    }

    /**
     * 测试数据库连接（修复版）
     */
    private static void testDatabaseConnection() {
        System.out.println("\n🔍 测试数据库连接...");
        try {
            // 调用新增的testConnection方法
            DatabaseConfig.testConnection();
        } catch (Exception e) {
            System.err.println("❌ 数据库连接测试异常: " + e.getMessage());
        }
    }

    /**
     * 显示系统信息
     */
    private static void displaySystemInfo() {
        System.out.println("\n💻 系统信息:");
        System.out.println("可用处理器: " + Runtime.getRuntime().availableProcessors() + " 核");
        System.out.println("最大内存: " + Runtime.getRuntime().maxMemory() / 1024 / 1024 + " MB");
        System.out.println("总内存: " + Runtime.getRuntime().totalMemory() / 1024 / 1024 + " MB");
        System.out.println("可用内存: " + Runtime.getRuntime().freeMemory() / 1024 / 1024 + " MB");
    }

    private static void handleStartupError(Exception e) {
        System.err.println("💥 系统启动错误: " + e.getMessage());
        e.printStackTrace();
        showErrorDialog("系统启动失败", e);
    }

    private static void showErrorDialog(String title, Exception e) {
        try {
            JOptionPane.showMessageDialog(
                    null,
                    title + ":\n" + e.getMessage() +
                            "\n\n请检查：\n• 数据库服务是否启动\n• 网络连接是否正常\n• 系统配置是否正确",
                    "系统错误",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception ex) {
            System.err.println("无法显示错误对话框: " + ex.getMessage());
        }
    }

    /**
     * 静态方法：可用于其他类测试连接
     */
    public static boolean isDatabaseConnected() {
        try {
            return DatabaseConfig.testSimpleConnection();
        } catch (Exception e) {
            return false;
        }
    }
}