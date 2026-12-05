import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.sql.*;
import java.util.*;

public class RequirementManagementGUI {
    JFrame mainFrame;
    private JTabbedPane tabbedPane;
    final UserDAO userDAO;
    final ProjectDAO projectDAO;
    final RequirementDAO requirementDAO;
    final User currentUser;
    final RBACService rbacService;

    final DashboardView dashboard;
    final PermissionChecks permissions;
    final WindowControls controls;
    final RequirementView requirements;
    final RequirementEditor requirementEditor;
    final AcquisitionView acquisitions;
    final TraceView traces;
    final UserManagementView users;
    final ProjectView projects;
    final ModuleView modules;
    final VersionView versions;
    final SystemAdminView systemAdmin;
    final RoleManagementView roles;
    final RolePermissionsView rolePermissions;
    final RoleRulesView roleRules;

    public RequirementManagementGUI(User user) {
        this.currentUser = user;
        this.userDAO = new UserDAO();
        this.projectDAO = new ProjectDAO();
        this.requirementDAO = new RequirementDAO();
        this.rbacService = new RBACService();
        dashboard = new DashboardView(this);
        permissions = new PermissionChecks(this);
        controls = new WindowControls(this);
        requirements = new RequirementView(this);
        requirementEditor = new RequirementEditor(this);
        acquisitions = new AcquisitionView(this);
        traces = new TraceView(this);
        users = new UserManagementView(this);
        projects = new ProjectView(this);
        modules = new ModuleView(this);
        versions = new VersionView(this);
        systemAdmin = new SystemAdminView(this);
        roles = new RoleManagementView(this);
        rolePermissions = new RolePermissionsView(this);
        roleRules = new RoleRulesView(this);
        permissions.setUserPermissions();
        initialize();
    }

    private void initialize() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("设置外观失败: " + e.getMessage());
        }

        // 创建主窗口
        mainFrame = new JFrame("需求管理系统 - " + currentUser.getFullName() + " (" + currentUser.getRole().getRoleName() + ")");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1000, 700);
        mainFrame.setLocationRelativeTo(null);

        // 创建菜单栏
        createMenuBar();

        // 创建选项卡面板
        tabbedPane = new JTabbedPane();

        // 1. 基本信息选项卡 - 所有角色都可以访问
        tabbedPane.addTab("基本信息", dashboard.createDashboardPanel());
        // 2. 需求管理选项卡 - 检查需求查看权限
        if (permissions.checkPermission("REQUIREMENT", "view_requirements")) {
            tabbedPane.addTab("需求管理", requirements.createRequirementPanel());
            System.out.println("✅ 添加需求管理选项卡 - 用户有查看权限");
        } else {
            System.out.println("❌ 跳过需求管理选项卡 - 用户无查看权限");
        }
        // 3. 用户管理选项卡 - 检查用户查看权限
        if (permissions.checkPermission("USER", "view_users")) {
            tabbedPane.addTab("用户管理", users.createUserPanel());
            System.out.println("✅ 添加用户管理选项卡 - 用户有查看权限");
        } else {
            System.out.println("❌ 跳转用户管理选项卡 - 用户无查看权限");
        }
        // 4. 项目管理选项卡 - 检查项目查看权限
        if (permissions.checkPermission("PROJECT", "view_projects")) {
            tabbedPane.addTab("项目管理", projects.createProjectPanel());
            System.out.println("✅ 添加项目管理选项卡 - 用户有查看权限");
        } else {
            System.out.println("❌ 跳转项目管理选项卡 - 用户无查看权限");
        }
        // 5. 系统管理选项卡 - 检查系统管理权限
        if (permissions.checkPermission("SYSTEM", "manage_permissions") ||
                permissions.checkPermission("SYSTEM", "view_audit_logs")) {
            tabbedPane.addTab("系统管理", systemAdmin.createSystemAdminPanel());
            System.out.println("✅ 添加系统管理选项卡 - 用户有系统管理权限");
        } else {
            System.out.println("❌ 跳转系统管理选项卡 - 用户无系统管理权限");
        }

        // 6. 高级功能选项卡（可选）- 检查特定高级权限
        // 检查是否有任何高级功能权限
        boolean hasAdvancedPermissions =
                permissions.checkPermission("REQUIREMENT", "confirm_requirement") ||
                        permissions.checkPermission("SYSTEM", "manage_permissions") ||
                        permissions.checkPermission("SYSTEM", "view_audit_logs");

        if (hasAdvancedPermissions) {
            // 可以添加高级功能选项卡
            // tabbedPane.addTab("高级功能", createAdvancedFeaturesPanel());
            System.out.println("✅ 用户有高级功能权限，可以添加高级选项卡");
        }

        // 添加选项卡切换监听器，用于动态更新数据
        tabbedPane.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                updateAllTabsData();
            }
        });

        mainFrame.add(tabbedPane);
        mainFrame.setVisible(true);

        // 记录用户界面初始化日志
        try {
            systemAdmin.recordSystemChange("用户登录",
                    "用户 " + currentUser.getFullName() + " (" + currentUser.getRole().getRoleName() + ") 登录系统");
        } catch (Exception e) {
            System.err.println("记录登录日志失败: " + e.getMessage());
        }

        // 打印权限摘要
        permissions.printPermissionSummary();
    }

    private void updateAllTabsData() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                int selectedIndex = tabbedPane.getSelectedIndex();
                if (selectedIndex == -1) return;

                String tabTitle = tabbedPane.getTitleAt(selectedIndex);

                switch (tabTitle) {
                    case "基本信息":
                        dashboard.updateBaseInfo();
                        break;
                    case "需求管理":
                        requirements.refreshRequirementTable();
                        break;
                    case "用户管理":
                        users.refreshUserTable();
                        break;
                    case "项目管理":
                        projects.refreshProjectTable();
                        break;
                    case "系统管理":
                        // 系统管理选项卡通常不需要自动刷新
                        break;
                }
            }
        });
    }

    private void UpdateAllTabsData()
    {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (tabbedPane.getSelectedIndex() == 0) {
                    dashboard.updateBaseInfo();
                }
            }
        });
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // 文件菜单
        JMenu fileMenu = new JMenu("文件");
        fileMenu.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JMenuItem logoutItem = new JMenuItem("退出登录");
        JMenuItem exitItem = new JMenuItem("退出系统");

        logoutItem.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        exitItem.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        logoutItem.addActionListener(e -> {
            mainFrame.dispose();
            new LoginGUI_Fixed();
        });

        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // 帮助菜单
        JMenu helpMenu = new JMenu("帮助");
        helpMenu.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JMenuItem aboutItem = new JMenuItem("关于");
        aboutItem.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        aboutItem.addActionListener(e -> {
            JOptionPane.showMessageDialog(mainFrame,
                    "需求管理系统 v1.0.0\n当前用户: " + currentUser.getFullName() +
                            "\n角色: " + currentUser.getRole().getRoleName() +
                            "\n权限: " + dashboard.getPermissionSummary(),
                    "关于", JOptionPane.INFORMATION_MESSAGE);
        });

        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        mainFrame.setJMenuBar(menuBar);
    }

    String getUserName(Long userId) {
        if (userId == null) return "未知";
        try {
            User user = userDAO.getUserById(userId);
            return user != null ? user.getFullName() : "用户不存在";
        } catch (SQLException e) {
            return "查询错误";
        }
    }
}
