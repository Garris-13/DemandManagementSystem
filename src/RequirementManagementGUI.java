import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;

public class RequirementManagementGUI {
    private JFrame mainFrame;
    private JTabbedPane tabbedPane;
    private final UserDAO userDAO;
    private final ProjectDAO projectDAO;
    private final RequirementDAO requirementDAO;
    private JTable requirementTable;
    private JTable userTable;
    private JTable projectTable;
    private User currentUser;
    private RBACService rbacService;

    // 权限控制字段
    private boolean canManageUsers = false;
    private boolean canManageProjects = false;
    private boolean canManageRequirements = false;
    private boolean canConfirmRequirements = false;

    // 按钮样式常量
    private final Font BUTTON_FONT = new Font("微软雅黑", Font.BOLD, 13);
    private final Color BUTTON_TEXT_COLOR = Color.BLACK; // 改为黑色字体
    private final Color PRIMARY_BUTTON_COLOR = new Color(40, 167, 69);
    private final Color SECONDARY_BUTTON_COLOR = new Color(108, 117, 125);
    private final Color DANGER_BUTTON_COLOR = new Color(220, 53, 69);

//    public RequirementManagementGUI(User user) {
//        this.currentUser = user;
//        this.userDAO = new UserDAO();
//        this.projectDAO = new ProjectDAO();
//        this.requirementDAO = new RequirementDAO();
//        setUserPermissions();
//        initialize();
//    }
public RequirementManagementGUI(User user) {
    this.currentUser = user;
    this.userDAO = new UserDAO();
    this.projectDAO = new ProjectDAO();
    this.requirementDAO = new RequirementDAO();
    this.rbacService = new RBACService(); // 新增
    setUserPermissions(); // 可以保留向后兼容
    initialize();
}
    /**
     * 基于RBAC的权限检查方法
     */
    private boolean checkPermission(String module, String operation) {
        try {
            return rbacService.hasPermission(currentUser.getUserId(), module, operation);
        } catch (SQLException e) {
            System.err.println("权限检查失败: " + e.getMessage());
            return false;
        }
    }
    /**
     * 应用数据范围过滤
     */
    private String applyDataScopeFilter(String baseSql, String module) {
        try {
            return rbacService.applyDataScope(baseSql, module, currentUser.getUserId());
        } catch (SQLException e) {
            System.err.println("数据范围过滤失败: " + e.getMessage());
            return baseSql;
        }
    }

//    private void setUserPermissions() {
//        if (currentUser.getRole() == null) {
//            System.out.println("⚠️ 用户角色为null，使用默认权限");
//            setDefaultPermissions();
//            return;
//        }
//
//        String roleName = currentUser.getRole().getRoleName();
//        System.out.println("🔑 设置用户权限，角色: " + roleName);
//
//        // 重置所有权限
//        resetPermissions();
//
//        // 根据角色设置权限
//        switch (roleName) {
//            case "系统管理员":
//                canManageUsers = true;        // 用户管理
//                canManageProjects = true;     // 项目管理
//                canManageRequirements = true; // 需求管理
//                canConfirmRequirements = true; // 需求确认
//                System.out.println("✅ 设置为系统管理员权限 - 全部功能");
//                break;
//
//            case "需求管理人员":
//                canManageUsers = false;       // 不能管理用户
//                canManageProjects = false;    // 不能管理项目
//                canManageRequirements = true; // 可以管理需求
//                canConfirmRequirements = false; // 不能确认需求（由系统管理员确认）
//                System.out.println("✅ 设置为需求管理人员权限 - 需求管理功能");
//                break;
//
//            case "需求开发人员":
//                canManageUsers = false;       // 不能管理用户
//                canManageProjects = false;    // 不能管理项目
//                canManageRequirements = false; // 不能管理需求
//                canConfirmRequirements = false; // 不能确认需求
//                System.out.println("✅ 设置为需求开发人员权限 - 只读权限");
//                break;
//
//            default:
//                setDefaultPermissions();
//                System.out.println("⚠️ 未知角色，使用默认权限");
//        }
//
//        printPermissionStatus();
//    }
//
    private void resetPermissions() {
        canManageUsers = false;
        canManageProjects = false;
        canManageRequirements = false;
        canConfirmRequirements = false;
    }

    private void setDefaultPermissions() {
        canManageUsers = false;
        canManageProjects = false;
        canManageRequirements = false;
        canConfirmRequirements = false;
    }

    private void printPermissionStatus() {
        System.out.println("最终权限状态:");
        System.out.println("  - 用户管理: " + canManageUsers);
        System.out.println("  - 项目管理: " + canManageProjects);
        System.out.println("  - 需求管理: " + canManageRequirements);
        System.out.println("  - 需求确认: " + canConfirmRequirements);
    }

//    private void initialize() {
//        try {
//            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
//        } catch (Exception e) {
//            System.err.println("设置外观失败: " + e.getMessage());
//        }
//
//        // 创建主窗口
//        mainFrame = new JFrame("需求管理系统 - " + currentUser.getFullName() + " (" + currentUser.getRole().getRoleName() + ")");
//        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        mainFrame.setSize(1000, 700);
//        mainFrame.setLocationRelativeTo(null);
//
//        // 创建菜单栏
//        createMenuBar();
//
//        // 创建选项卡面板
//        tabbedPane = new JTabbedPane();
//
//        // 根据权限添加选项卡
//        tabbedPane.addTab("基本信息", createDashboardPanel());
//
//        // 所有角色都可以查看需求（但权限不同）
//        tabbedPane.addTab("需求管理", createRequirementPanel());
//
//        if (canManageUsers) {
//            tabbedPane.addTab("用户管理", createUserPanel());
//        }
//
//        if (canManageProjects) {
//            tabbedPane.addTab("项目管理", createProjectPanel());
//        }
//
//        // 添加系统管理选项卡（仅管理员）
//        if (canManageUsers) {
//            tabbedPane.addTab("系统管理", createSystemAdminPanel());
//        }
//
//        //新增监听数据改变，更新显示
//        tabbedPane.addChangeListener(new ChangeListener() {
//            @Override
//            public void stateChanged(ChangeEvent e) {
//                UpdateAllTabsData();
//            }
//        });
//
//        mainFrame.add(tabbedPane);
//        mainFrame.setVisible(true);
//    }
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
    tabbedPane.addTab("基本信息", createDashboardPanel());
    // 2. 需求管理选项卡 - 检查需求查看权限
    if (checkPermission("REQUIREMENT", "view_requirements")) {
        tabbedPane.addTab("需求管理", createRequirementPanel());
        System.out.println("✅ 添加需求管理选项卡 - 用户有查看权限");
    } else {
        System.out.println("❌ 跳过需求管理选项卡 - 用户无查看权限");
    }
    // 3. 用户管理选项卡 - 检查用户查看权限
    if (checkPermission("USER", "view_users")) {
        tabbedPane.addTab("用户管理", createUserPanel());
        System.out.println("✅ 添加用户管理选项卡 - 用户有查看权限");
    } else {
        System.out.println("❌ 跳转用户管理选项卡 - 用户无查看权限");
    }
    // 4. 项目管理选项卡 - 检查项目查看权限
    if (checkPermission("PROJECT", "view_projects")) {
        tabbedPane.addTab("项目管理", createProjectPanel());
        System.out.println("✅ 添加项目管理选项卡 - 用户有查看权限");
    } else {
        System.out.println("❌ 跳转项目管理选项卡 - 用户无查看权限");
    }
    // 5. 系统管理选项卡 - 检查系统管理权限
    if (checkPermission("SYSTEM", "manage_permissions") ||
            checkPermission("SYSTEM", "view_audit_logs")) {
        tabbedPane.addTab("系统管理", createSystemAdminPanel());
        System.out.println("✅ 添加系统管理选项卡 - 用户有系统管理权限");
    } else {
        System.out.println("❌ 跳转系统管理选项卡 - 用户无系统管理权限");
    }

    // 6. 高级功能选项卡（可选）- 检查特定高级权限
    // 检查是否有任何高级功能权限
    boolean hasAdvancedPermissions =
            checkPermission("REQUIREMENT", "confirm_requirement") ||
                    checkPermission("SYSTEM", "manage_permissions") ||
                    checkPermission("SYSTEM", "view_audit_logs");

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
        recordSystemChange("用户登录",
                "用户 " + currentUser.getFullName() + " (" + currentUser.getRole().getRoleName() + ") 登录系统");
    } catch (Exception e) {
        System.err.println("记录登录日志失败: " + e.getMessage());
    }

    // 打印权限摘要
    printPermissionSummary();
}
    private void printPermissionSummary() {
        System.out.println("\n🔐 === 用户权限摘要 ===");
        System.out.println("用户: " + currentUser.getFullName() + " (" + currentUser.getUsername() + ")");
        System.out.println("角色: " + currentUser.getRole().getRoleName());

        try {
            // 检查主要模块权限
            String[] modules = {"REQUIREMENT", "USER", "PROJECT", "SYSTEM"};
            String[] operations = {"view", "create", "update", "delete", "confirm"};

            for (String module : modules) {
                System.out.println("\n" + module + "模块权限:");
                for (String operation : operations) {
                    String permissionName = module.toLowerCase() + "_" + operation;
                    boolean hasPermission = checkPermission(module, permissionName);
                    System.out.println("  - " + operation + ": " + (hasPermission ? "✅" : "❌"));
                }
            }

            // 检查数据范围
            String reqScope = rbacService.getDataScope(currentUser.getUserId(), "REQUIREMENT");
            String userScope = rbacService.getDataScope(currentUser.getUserId(), "USER");
            String projectScope = rbacService.getDataScope(currentUser.getUserId(), "PROJECT");

            System.out.println("\n数据范围:");
            System.out.println("  - 需求数据: " + reqScope);
            System.out.println("  - 用户数据: " + userScope);
            System.out.println("  - 项目数据: " + projectScope);

        } catch (SQLException e) {
            System.err.println("权限摘要生成失败: " + e.getMessage());
        }

        System.out.println("==========================================\n");
    }

    /**
     * 更新所有选项卡数据
     */
    private void updateAllTabsData() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                int selectedIndex = tabbedPane.getSelectedIndex();
                if (selectedIndex == -1) return;

                String tabTitle = tabbedPane.getTitleAt(selectedIndex);

                switch (tabTitle) {
                    case "基本信息":
                        updateBaseInfo();
                        break;
                    case "需求管理":
                        refreshRequirementTable();
                        break;
                    case "用户管理":
                        refreshUserTable();
                        break;
                    case "项目管理":
                        refreshProjectTable();
                        break;
                    case "系统管理":
                        // 系统管理选项卡通常不需要自动刷新
                        break;
                }
            }
        });
    }
    private JPanel createAccessDeniedPanel(String moduleName, String message) {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel accessDeniedLabel = new JLabel("❌ " + message, JLabel.CENTER);
        accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        accessDeniedLabel.setForeground(Color.RED);

        JLabel detailLabel = new JLabel(
                "<html><div style='text-align: center;'>" +
                        "当前用户: " + currentUser.getFullName() + "<br>" +
                        "用户角色: " + currentUser.getRole().getRoleName() + "<br>" +
                        "所需权限: " + moduleName + "模块的查看权限" +
                        "</div></html>", JLabel.CENTER);
        detailLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.add(accessDeniedLabel);
        centerPanel.add(detailLabel);

        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }
    /**
     * 基于RBAC设置用户权限（替换硬编码）
     */
    private void setUserPermissions() {
        // 重置所有权限
        resetPermissions();

        // 使用RBAC检查各个权限
        canManageUsers = checkPermission("USER", "create_user") ||
                checkPermission("USER", "update_user") ||
                checkPermission("USER", "delete_user");

        canManageProjects = checkPermission("PROJECT", "create_project") ||
                checkPermission("PROJECT", "update_project") ||
                checkPermission("PROJECT", "delete_project");

        canManageRequirements = checkPermission("REQUIREMENT", "create_requirement") ||
                checkPermission("REQUIREMENT", "update_requirement") ||
                checkPermission("REQUIREMENT", "delete_requirement");

        canConfirmRequirements = checkPermission("REQUIREMENT", "confirm_requirement");

        System.out.println("🔑 RBAC权限设置完成:");
        System.out.println("  - 用户管理: " + canManageUsers);
        System.out.println("  - 项目管理: " + canManageProjects);
        System.out.println("  - 需求管理: " + canManageRequirements);
        System.out.println("  - 需求确认: " + canConfirmRequirements);

    }

    //新增仪表盘选项卡数据更新
    private void UpdateAllTabsData()
    {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (tabbedPane.getSelectedIndex() == 0) {
                    updateBaseInfo();
                }
            }
        });
    }

    // 创建主要操作按钮（绿色）
    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setForeground(BUTTON_TEXT_COLOR); // 黑色字体
        button.setBackground(PRIMARY_BUTTON_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(30, 147, 59), 1),
                BorderFactory.createEmptyBorder(6, 15, 6, 15)
        ));
        return button;
    }

    // 创建次要操作按钮（灰色）
    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setForeground(BUTTON_TEXT_COLOR); // 黑色字体
        button.setBackground(SECONDARY_BUTTON_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(88, 107, 115), 1),
                BorderFactory.createEmptyBorder(6, 15, 6, 15)
        ));
        return button;
    }

    // 创建危险操作按钮（红色）
    private JButton createDangerButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setForeground(BUTTON_TEXT_COLOR); // 黑色字体
        button.setBackground(DANGER_BUTTON_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 35, 51), 1),
                BorderFactory.createEmptyBorder(6, 15, 6, 15)
        ));
        return button;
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
                            "\n权限: " + getPermissionSummary(),
                    "关于", JOptionPane.INFORMATION_MESSAGE);
        });

        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);

        mainFrame.setJMenuBar(menuBar);
    }

    // 仪表盘面板（所有角色都可访问）
    //新增控件，内容须更新
    JLabel Jlabel1,Jlabel2,Jlabel3,Jlabel4,Jlabel5,Jlabel6,Jlabel7,Jlabel8;

    private JPanel createDashboardPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("欢迎使用需求管理系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        panel.add(titleLabel, BorderLayout.NORTH);

        // 用户信息面板
        JPanel userInfoPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        userInfoPanel.setBorder(BorderFactory.createTitledBorder("用户信息"));

        userInfoPanel.add(new JLabel("姓名: " + currentUser.getFullName()));
        userInfoPanel.add(new JLabel("用户名: " + currentUser.getUsername()));
        userInfoPanel.add(new JLabel("部门: " + currentUser.getDepartment()));
        userInfoPanel.add(new JLabel("角色: " + currentUser.getRole().getRoleName()));
        userInfoPanel.add(new JLabel("用户ID: " + currentUser.getUserId()));
        userInfoPanel.add(new JLabel("权限: " + getPermissionSummary()));

        // 统计信息
        JPanel statsPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("系统统计"));

        try {
            List<User> users = userDAO.getAllUsers();
            List<Project> projects = projectDAO.getAllProjects();

            // 根据角色显示不同的需求统计
            int totalRequirements = 0;
            int myConfirmedRequirements = 0;

            if (currentUser.getRole().getRoleName().equals("需求开发人员")) {
                // 需求开发人员：只统计分配给自己的已确认需求
                List<Requirement> myReqs = requirementDAO.getConfirmedRequirementsByAssignee(currentUser.getUserId());
                totalRequirements = myReqs.size();
                myConfirmedRequirements = totalRequirements;
            } else {
                // 其他角色：显示全部统计
                List<Requirement> requirements = requirementDAO.getAllRequirements();
                totalRequirements = requirements.size();

                // 需求开发人员相关的统计
                List<Requirement> myReqs = requirementDAO.getConfirmedRequirementsByAssignee(currentUser.getUserId());
                myConfirmedRequirements = myReqs.size();
            }
            Jlabel1 = new JLabel("总用户数: " + users.size());
            statsPanel.add(Jlabel1);
            Jlabel2 = new JLabel("总项目数: " + projects.size());
            statsPanel.add(Jlabel2);
            Jlabel3 = new JLabel("总需求数: " + totalRequirements);
            statsPanel.add(Jlabel3);
            //statsPanel.add(new JLabel("总用户数: " + users.size()));
            //statsPanel.add(new JLabel("总项目数: " + projects.size()));
            //statsPanel.add(new JLabel("总需求数: " + totalRequirements));

            if (currentUser.getRole().getRoleName().equals("需求开发人员")) {
                Jlabel4 = new JLabel("我的已确认需求: " + myConfirmedRequirements);
                statsPanel.add(Jlabel4);
                //statsPanel.add(new JLabel("我的已确认需求: " + myConfirmedRequirements));
                statsPanel.add(new JLabel(""));
                statsPanel.add(new JLabel(""));
            } else {
                // 需求状态统计（仅管理员和需求管理人员显示）
                List<Requirement> requirements = requirementDAO.getAllRequirements();
                long newReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.NEW).count();
                long inProgressReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.IN_DEV).count();
                long doneReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.DONE).count();
                long confirmedReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.CONFIRMED).count();

                Jlabel5 = new JLabel("新需求: " + newReqs);
                statsPanel.add(Jlabel5);
                Jlabel6 = new JLabel("进行中: " + inProgressReqs);
                statsPanel.add(Jlabel6);
                Jlabel7 = new JLabel("已完成: " + doneReqs);
                statsPanel.add(Jlabel7);
                Jlabel8 = new JLabel("已确认: " + confirmedReqs);
                statsPanel.add(Jlabel8);
                //statsPanel.add(new JLabel("新需求: " + newReqs));
                //statsPanel.add(new JLabel("进行中: " + inProgressReqs));
                //statsPanel.add(new JLabel("已完成: " + doneReqs));
                //statsPanel.add(new JLabel("已确认: " + confirmedReqs));
            }

        } catch (SQLException e) {
            statsPanel.add(new JLabel("统计信息加载失败"));
        }

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.add(userInfoPanel);
        centerPanel.add(statsPanel);

        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    //新增仪表盘数据更新显示功能
    private void updateBaseInfo()
    {
        try {
            List<User> users = userDAO.getAllUsers();
            List<Project> projects = projectDAO.getAllProjects();

            // 根据角色显示不同的需求统计
            int totalRequirements = 0;
            int myConfirmedRequirements = 0;

            if (currentUser.getRole().getRoleName().equals("需求开发人员")) {
                // 需求开发人员：只统计分配给自己的已确认需求
                List<Requirement> myReqs = requirementDAO.getConfirmedRequirementsByAssignee(currentUser.getUserId());
                totalRequirements = myReqs.size();
                myConfirmedRequirements = totalRequirements;
            } else {
                // 其他角色：显示全部统计
                List<Requirement> requirements = requirementDAO.getAllRequirements();
                totalRequirements = requirements.size();

                // 需求开发人员相关的统计
                List<Requirement> myReqs = requirementDAO.getConfirmedRequirementsByAssignee(currentUser.getUserId());
                myConfirmedRequirements = myReqs.size();
            }
            Jlabel1.setText("总用户数: " + users.size());
            Jlabel2.setText("总项目数: " + projects.size());
            Jlabel3.setText("总需求数: " + totalRequirements);

            if (currentUser.getRole().getRoleName().equals("需求开发人员")) {
                Jlabel4.setText("我的已确认需求: " + myConfirmedRequirements);
            } else {
                // 需求状态统计（仅管理员和需求管理人员显示）
                List<Requirement> requirements = requirementDAO.getAllRequirements();
                long newReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.NEW).count();
                long inProgressReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.IN_DEV).count();
                long doneReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.DONE).count();
                long confirmedReqs = requirements.stream().filter(r -> r.getStatus() == Requirement.ReqStatus.CONFIRMED).count();

                Jlabel5.setText("新需求: " + newReqs);
                Jlabel6.setText("进行中: " + inProgressReqs);
                Jlabel7.setText("已完成: " + doneReqs);
                Jlabel8.setText("已确认: " + confirmedReqs);
            }

        } catch (SQLException e) {
            System.out.println("统计信息加载失败");
        }

    }

    private String getPermissionSummary() {
        StringBuilder sb = new StringBuilder();
        if (canManageUsers) sb.append("用户管理 ");
        if (canManageProjects) sb.append("项目管理 ");
        if (canManageRequirements) sb.append("需求管理 ");
        if (canConfirmRequirements) sb.append("需求确认");

        if (sb.toString().isEmpty()) {
            return "只读权限（只能查看分配给自己的已确认需求）";
        }
        return sb.toString();
    }

    // 需求管理面板 - 根据权限显示不同功能
// 需求管理面板 - 根据权限显示不同功能
//    private JPanel createRequirementPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//
//        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
//
//        if (currentUser.getRole().getRoleName().equals("需求开发人员")) {
//            // 需求开发人员：只显示刷新按钮和提示信息
//            JLabel infoLabel = new JLabel("我的已确认需求 - 只读模式");
//            infoLabel.setForeground(Color.BLUE);
//            infoLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
//            toolbar.add(infoLabel);
//
//        } else {
//            // 系统管理员和需求管理人员：显示完整功能
//            if (canManageRequirements) {
//                JButton addButton = createPrimaryButton("新建需求");
//                addButton.addActionListener(e -> showAddRequirementDialog());
//                toolbar.add(addButton);
//
//                JButton editButton = createPrimaryButton("编辑需求");
//                editButton.addActionListener(e -> showEditRequirementDialog());
//                toolbar.add(editButton);
//
//                JButton deleteButton = createDangerButton("删除需求");
//                deleteButton.addActionListener(e -> showDeleteRequirementDialog());
//                toolbar.add(deleteButton);
//
//                // 只有系统管理员可以确认需求
//                if (canConfirmRequirements) {
//                    JButton confirmButton = createPrimaryButton("确认需求");
//                    confirmButton.addActionListener(e -> showConfirmRequirementDialog());
//                    toolbar.add(confirmButton);
//                }
//
//                // 添加需求获取和追踪管理按钮
//                JButton acquisitionButton = createPrimaryButton("需求获取记录");
//                JButton traceButton = createPrimaryButton("需求追踪记录");
//
//                acquisitionButton.addActionListener(e -> {
//                    int selectedRow = requirementTable.getSelectedRow();
//                    if (selectedRow == -1) {
//                        showWarning("请先选择一个需求!");
//                        return;
//                    }
//                    Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//                    showRequirementAcquisitionDialog(reqId);
//                });
//
//                traceButton.addActionListener(e -> {
//                    int selectedRow = requirementTable.getSelectedRow();
//                    if (selectedRow == -1) {
//                        showWarning("请先选择一个需求!");
//                        return;
//                    }
//                    Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//                    showRequirementTraceDialog(reqId);
//                });
//
//                toolbar.add(acquisitionButton);
//                toolbar.add(traceButton);
//            }
//        }
//
//        JButton refreshButton = createSecondaryButton("刷新");
//        refreshButton.addActionListener(e -> refreshRequirementTable());
//        toolbar.add(refreshButton);
//
//        panel.add(toolbar, BorderLayout.NORTH);
//
//        requirementTable = createEmptyRequirementTable();
//        JScrollPane scrollPane = new JScrollPane(requirementTable);
//        panel.add(scrollPane, BorderLayout.CENTER);
//
//        SwingUtilities.invokeLater(this::refreshRequirementTable);
//
//        return panel;
//    }
    // 需求管理面板 - 根据权限显示不同功能
//    private JPanel createRequirementPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//
//        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
//
//        if (currentUser.getRole().getRoleName().equals("需求开发人员")) {
//            // 需求开发人员：只显示刷新按钮和提示信息
//            JLabel infoLabel = new JLabel("我的已确认需求 - 只读模式");
//            infoLabel.setForeground(Color.BLUE);
//            infoLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
//            toolbar.add(infoLabel);
//
//        } else {
//            // 系统管理员和需求管理人员：显示完整功能
//            if (canManageRequirements) {
//                JButton addButton = createPrimaryButton("新建需求");
//                addButton.addActionListener(e -> showAddRequirementDialog());
//                toolbar.add(addButton);
//
//                JButton editButton = createPrimaryButton("编辑需求");
//                editButton.addActionListener(e -> showEditRequirementDialog());
//                toolbar.add(editButton);
//
//                JButton deleteButton = createDangerButton("删除需求");
//                deleteButton.addActionListener(e -> showDeleteRequirementDialog());
//                toolbar.add(deleteButton);
//
//                // 只有系统管理员可以确认需求
//                if (canConfirmRequirements) {
//                    JButton confirmButton = createPrimaryButton("确认需求");
//                    confirmButton.addActionListener(e -> showConfirmRequirementDialog());
//                    toolbar.add(confirmButton);
//                }
//
//                // 添加需求获取和追踪管理按钮
//                JButton acquisitionButton = createPrimaryButton("需求获取记录");
//                JButton traceButton = createPrimaryButton("需求追踪记录");
//
//                acquisitionButton.addActionListener(e -> {
//                    int selectedRow = requirementTable.getSelectedRow();
//                    if (selectedRow == -1) {
//                        showWarning("请先选择一个需求!");
//                        return;
//                    }
//                    Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//                    showRequirementAcquisitionDialog(reqId);
//                });
//
//                traceButton.addActionListener(e -> {
//                    int selectedRow = requirementTable.getSelectedRow();
//                    if (selectedRow == -1) {
//                        showWarning("请先选择一个需求!");
//                        return;
//                    }
//                    Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//                    showRequirementTraceDialog(reqId);
//                });
//
//                toolbar.add(acquisitionButton);
//                toolbar.add(traceButton);
//
//                // 添加变更历史按钮
//                JButton changeHistoryButton = createPrimaryButton("变更历史");
//
//                changeHistoryButton.addActionListener(e -> {
//                    int selectedRow = requirementTable.getSelectedRow();
//                    if (selectedRow == -1) {
//                        showWarning("请先选择一个需求!");
//                        return;
//                    }
//                    Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//                    showRequirementChangeHistoryDialog(reqId);
//                });
//
//                toolbar.add(changeHistoryButton);
//            }
//        }
//
//        JButton refreshButton = createSecondaryButton("刷新");
//        refreshButton.addActionListener(e -> refreshRequirementTable());
//        toolbar.add(refreshButton);
//
//        panel.add(toolbar, BorderLayout.NORTH);
//
//        requirementTable = createEmptyRequirementTable();
//        JScrollPane scrollPane = new JScrollPane(requirementTable);
//        panel.add(scrollPane, BorderLayout.CENTER);
//
//        SwingUtilities.invokeLater(this::refreshRequirementTable);
//
//        return panel;
//    }

    //新增需求查看功能
//    private JPanel createRequirementPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//
//        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
//
//        // 所有角色都有的按钮 - 需求查看
//        JButton viewButton = createPrimaryButton("需求查看");
//        viewButton.addActionListener(e -> showViewRequirementDialog());
//
//        if (currentUser.getRole().getRoleName().equals("需求开发人员")) {
//            // 需求开发人员：只显示查看和刷新按钮
//            JLabel infoLabel = new JLabel("我的已确认需求 - 只读模式");
//            infoLabel.setForeground(Color.BLUE);
//            infoLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
//            toolbar.add(infoLabel);
//
//            toolbar.add(viewButton);
//
//        } else {
//            // 系统管理员和需求管理人员：显示完整功能
//            if (canManageRequirements) {
//                JButton addButton = createPrimaryButton("新建需求");
//                JButton editButton = createPrimaryButton("编辑需求");
//                JButton deleteButton = createDangerButton("删除需求");
//
//                addButton.addActionListener(e -> showAddRequirementDialog());
//                editButton.addActionListener(e -> showEditRequirementDialog());
//                deleteButton.addActionListener(e -> showDeleteRequirementDialog());
//
//                toolbar.add(addButton);
//                toolbar.add(editButton);
//                toolbar.add(deleteButton);
//                toolbar.add(viewButton); // 管理员也有查看按钮
//
//                // 只有系统管理员可以确认需求
//                if (canConfirmRequirements) {
//                    JButton confirmButton = createPrimaryButton("确认需求");
//                    confirmButton.addActionListener(e -> showConfirmRequirementDialog());
//                    toolbar.add(confirmButton);
//                }
//
//                // 添加需求获取和追踪管理按钮
//                JButton acquisitionButton = createPrimaryButton("需求获取记录");
//                JButton traceButton = createPrimaryButton("需求追踪记录");
//
//                acquisitionButton.addActionListener(e -> {
//                    int selectedRow = requirementTable.getSelectedRow();
//                    if (selectedRow == -1) {
//                        showWarning("请先选择一个需求!");
//                        return;
//                    }
//                    Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//                    showRequirementAcquisitionDialog(reqId);
//                });
//
//                traceButton.addActionListener(e -> {
//                    int selectedRow = requirementTable.getSelectedRow();
//                    if (selectedRow == -1) {
//                        showWarning("请先选择一个需求!");
//                        return;
//                    }
//                    Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//                    showRequirementTraceDialog(reqId);
//                });
//
//                toolbar.add(acquisitionButton);
//                toolbar.add(traceButton);
//
//                // 添加变更历史按钮
//                JButton changeHistoryButton = createPrimaryButton("变更历史");
//
//                changeHistoryButton.addActionListener(e -> {
//                    int selectedRow = requirementTable.getSelectedRow();
//                    if (selectedRow == -1) {
//                        showWarning("请先选择一个需求!");
//                        return;
//                    }
//                    Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//                    showRequirementChangeHistoryDialog(reqId);
//                });
//
//                toolbar.add(changeHistoryButton);
//            }
//        }
//
//        JButton refreshButton = createSecondaryButton("刷新");
//        refreshButton.addActionListener(e -> refreshRequirementTable());
//        toolbar.add(refreshButton);
//
//        panel.add(toolbar, BorderLayout.NORTH);
//
//        requirementTable = createEmptyRequirementTable();
//        JScrollPane scrollPane = new JScrollPane(requirementTable);
//        panel.add(scrollPane, BorderLayout.CENTER);
//
//        SwingUtilities.invokeLater(this::refreshRequirementTable);
//
//        return panel;
//    }
    private JPanel createRequirementPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // 所有角色都有的按钮 - 需求查看
        JButton viewButton = createPrimaryButton("需求查看");
        viewButton.addActionListener(e -> showViewRequirementDialog());

        // 使用RBAC权限检查替代角色硬编码
        // 检查各种权限
        boolean canCreateReq = checkPermission("REQUIREMENT", "create_requirement");
        boolean canEditReq = checkPermission("REQUIREMENT", "update_requirement");
        boolean canDeleteReq = checkPermission("REQUIREMENT", "delete_requirement");
        boolean canConfirmReq = checkPermission("REQUIREMENT", "confirm_requirement");
        boolean canViewReq = checkPermission("REQUIREMENT", "view_requirements");

        if (!canViewReq) {
            // 没有查看权限的用户显示提示
            JLabel accessDeniedLabel = new JLabel("❌ 您没有需求查看权限", JLabel.CENTER);
            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
            accessDeniedLabel.setForeground(Color.RED);
            panel.add(accessDeniedLabel, BorderLayout.CENTER);
            return panel;
        }

        // 根据权限显示按钮
        if (canCreateReq) {
            JButton addButton = createPrimaryButton("新建需求");
            addButton.addActionListener(e -> showAddRequirementDialog());
            toolbar.add(addButton);
        }

        if (canEditReq) {
            JButton editButton = createPrimaryButton("编辑需求");
            editButton.addActionListener(e -> showEditRequirementDialog());
            toolbar.add(editButton);
        }

        if (canDeleteReq) {
            JButton deleteButton = createDangerButton("删除需求");
            deleteButton.addActionListener(e -> showDeleteRequirementDialog());
            toolbar.add(deleteButton);
        }

        toolbar.add(viewButton);

        if (canConfirmReq) {
            JButton confirmButton = createPrimaryButton("确认需求");
            confirmButton.addActionListener(e -> showConfirmRequirementDialog());
            toolbar.add(confirmButton);
        }

        // 添加需求获取和追踪管理按钮（需要相应权限）
        if (canEditReq) {
            JButton acquisitionButton = createPrimaryButton("需求获取记录");
            JButton traceButton = createPrimaryButton("需求追踪记录");

            acquisitionButton.addActionListener(e -> {
                int selectedRow = requirementTable.getSelectedRow();
                if (selectedRow == -1) {
                    showWarning("请先选择一个需求!");
                    return;
                }
                Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
                showRequirementAcquisitionDialog(reqId);
            });

            traceButton.addActionListener(e -> {
                int selectedRow = requirementTable.getSelectedRow();
                if (selectedRow == -1) {
                    showWarning("请先选择一个需求!");
                    return;
                }
                Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
                showRequirementTraceDialog(reqId);
            });

            toolbar.add(acquisitionButton);
            toolbar.add(traceButton);

            // 添加变更历史按钮
            JButton changeHistoryButton = createPrimaryButton("变更历史");
            changeHistoryButton.addActionListener(e -> {
                int selectedRow = requirementTable.getSelectedRow();
                if (selectedRow == -1) {
                    showWarning("请先选择一个需求!");
                    return;
                }
                Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
                showRequirementChangeHistoryDialog(reqId);
            });
            toolbar.add(changeHistoryButton);
        }

        JButton refreshButton = createSecondaryButton("刷新");
        refreshButton.addActionListener(e -> refreshRequirementTable());
        toolbar.add(refreshButton);

        panel.add(toolbar, BorderLayout.NORTH);

        requirementTable = createEmptyRequirementTable();
        JScrollPane scrollPane = new JScrollPane(requirementTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::refreshRequirementTable);

        return panel;
    }
    /**
     * 显示需求查看对话框（只读模式）
     */
//    private void showViewRequirementDialog() {
//        int selectedRow = requirementTable.getSelectedRow();
//        if (selectedRow == -1) {
//            showWarning("请先选择要查看的需求!");
//            return;
//        }
//
//        Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//
//        try {
//            // 从数据库获取需求详情
//            Requirement requirement = requirementDAO.getRequirementById(reqId);
//            if (requirement == null) {
//                showError("未找到需求信息!");
//                return;
//            }
//
//            // 创建查看对话框
//            JDialog dialog = new JDialog(mainFrame, "查看需求 - " + requirement.getReqCode(), true);
//            dialog.setSize(600, 500);
//            dialog.setLocationRelativeTo(mainFrame);
//            dialog.setLayout(new BorderLayout());
//
//            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
//            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//
//            // 创建只读的显示组件
//            JTextField reqCodeField = new JTextField(requirement.getReqCode());
//            reqCodeField.setEditable(false);
//            reqCodeField.setBackground(Color.WHITE);
//
//            JTextField titleField = new JTextField(requirement.getTitle());
//            titleField.setEditable(false);
//            titleField.setBackground(Color.WHITE);
//
//            JTextArea descArea = new JTextArea(requirement.getDescription(), 4, 30);
//            descArea.setEditable(false);
//            descArea.setLineWrap(true);
//            descArea.setWrapStyleWord(true);
//            descArea.setBackground(Color.WHITE);
//
//            // 枚举类型显示框
//            JTextField typeField = new JTextField(requirement.getType().toString());
//            typeField.setEditable(false);
//            typeField.setBackground(Color.WHITE);
//
//            JTextField priorityField = new JTextField(requirement.getPriority().toString());
//            priorityField.setEditable(false);
//            priorityField.setBackground(Color.WHITE);
//
//            JTextField severityField = new JTextField(requirement.getSeverity().toString());
//            severityField.setEditable(false);
//            severityField.setBackground(Color.WHITE);
//
//            JTextField statusField = new JTextField(requirement.getStatus().toString());
//            statusField.setEditable(false);
//            statusField.setBackground(Color.WHITE);
//
//            // 负责人显示
//            String assignedToName = "未分配";
//            if (requirement.getAssignedTo() != null) {
//                assignedToName = getUserName(requirement.getAssignedTo());
//            }
//            JTextField assignedToField = new JTextField(assignedToName);
//            assignedToField.setEditable(false);
//            assignedToField.setBackground(Color.WHITE);
//
//            // 项目显示
//            String projectName = "未知项目";
//            try {
//                Project project = projectDAO.getProjectById(requirement.getProjectId());
//                if (project != null) {
//                    projectName = project.getName();
//                }
//            } catch (SQLException e) {
//                System.err.println("获取项目信息失败: " + e.getMessage());
//            }
//            JTextField projectField = new JTextField(projectName);
//            projectField.setEditable(false);
//            projectField.setBackground(Color.WHITE);
//
//            // 模块显示
//            String moduleName = "未分配";
//            if (requirement.getModuleId() != null) {
//                try {
//                    ModuleDAO moduleDAO = new ModuleDAO();
//                    Module module = moduleDAO.getModuleById(requirement.getModuleId());
//                    if (module != null) {
//                        moduleName = module.getName();
//                    }
//                } catch (SQLException e) {
//                    System.err.println("获取模块信息失败: " + e.getMessage());
//                }
//            }
//            JTextField moduleField = new JTextField(moduleName);
//            moduleField.setEditable(false);
//            moduleField.setBackground(Color.WHITE);
//
//            // 版本显示
//            String versionName = "未分配";
//            if (requirement.getVersionId() != null) {
//                try {
//                    VersionDAO versionDAO = new VersionDAO();
//                    Version version = versionDAO.getVersionById(requirement.getVersionId());
//                    if (version != null) {
//                        versionName = version.getVersionNumber();
//                    }
//                } catch (SQLException e) {
//                    System.err.println("获取版本信息失败: " + e.getMessage());
//                }
//            }
//            JTextField versionField = new JTextField(versionName);
//            versionField.setEditable(false);
//            versionField.setBackground(Color.WHITE);
//
//            // 创建人显示
//            String creatorName = getUserName(requirement.getCreatedBy());
//            JTextField createdByField = new JTextField(creatorName);
//            createdByField.setEditable(false);
//            createdByField.setBackground(Color.WHITE);
//
//            // 添加表单组件
//            formPanel.add(new JLabel("需求编号:"));
//            formPanel.add(reqCodeField);
//            formPanel.add(new JLabel("标题:"));
//            formPanel.add(titleField);
//            formPanel.add(new JLabel("描述:"));
//            formPanel.add(new JScrollPane(descArea));
//            formPanel.add(new JLabel("类型:"));
//            formPanel.add(typeField);
//            formPanel.add(new JLabel("优先级:"));
//            formPanel.add(priorityField);
//            formPanel.add(new JLabel("严重程度:"));
//            formPanel.add(severityField);
//            formPanel.add(new JLabel("状态:"));
//            formPanel.add(statusField);
//            formPanel.add(new JLabel("负责人:"));
//            formPanel.add(assignedToField);
//            formPanel.add(new JLabel("项目:"));
//            formPanel.add(projectField);
//            formPanel.add(new JLabel("模块:"));
//            formPanel.add(moduleField);
//            formPanel.add(new JLabel("版本:"));
//            formPanel.add(versionField);
//            formPanel.add(new JLabel("创建人:"));
//            formPanel.add(createdByField);
//
//            // 显示只读信息
//            JPanel readOnlyPanel = new JPanel(new GridLayout(3, 2, 5, 5));
//            readOnlyPanel.setBorder(BorderFactory.createTitledBorder("系统信息"));
//            readOnlyPanel.add(new JLabel("需求ID:"));
//            readOnlyPanel.add(new JLabel(requirement.getReqId().toString()));
//            readOnlyPanel.add(new JLabel("创建时间:"));
//            readOnlyPanel.add(new JLabel(requirement.getCreatedAt().toString()));
//            readOnlyPanel.add(new JLabel("最后更新时间:"));
//            readOnlyPanel.add(new JLabel(requirement.getUpdatedAt().toString()));
//
//            JPanel buttonPanel = new JPanel();
//            JButton closeButton = createSecondaryButton("关闭");
//
//            closeButton.addActionListener(e -> dialog.dispose());
//
//            buttonPanel.add(closeButton);
//
//            JPanel centerPanel = new JPanel(new BorderLayout());
//            centerPanel.add(formPanel, BorderLayout.CENTER);
//            centerPanel.add(readOnlyPanel, BorderLayout.SOUTH);
//
//            dialog.add(centerPanel, BorderLayout.CENTER);
//            dialog.add(buttonPanel, BorderLayout.SOUTH);
//
//            // 设置对话框不可调整大小，保持布局美观
//            dialog.setResizable(false);
//            dialog.setVisible(true);
//
//        } catch (SQLException e) {
//            showError("加载需求信息失败: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }

    //“描述”查看的能大一点
    /**
     * 显示需求查看对话框（使用GridBagLayout实现更好的布局）
     */
    private void showViewRequirementDialog() {
        int selectedRow = requirementTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("请先选择要查看的需求!");
            return;
        }

        Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);

        try {
            Requirement requirement = requirementDAO.getRequirementById(reqId);
            if (requirement == null) {
                showError("未找到需求信息!");
                return;
            }

            JDialog dialog = new JDialog(mainFrame, "查看需求 - " + requirement.getReqCode(), true);
            dialog.setSize(750, 650);
            dialog.setLocationRelativeTo(mainFrame);
            dialog.setLayout(new BorderLayout());

            // 使用GridBagLayout实现更灵活的布局
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // 基本信息区域
            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
            formPanel.add(new JLabel("需求编号:"), gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            JTextField reqCodeField = createReadOnlyField(requirement.getReqCode());
            formPanel.add(reqCodeField, gbc);

            gbc.gridx = 0; gbc.gridy = 1;
            formPanel.add(new JLabel("标题:"), gbc);
            gbc.gridx = 1;
            JTextField titleField = createReadOnlyField(requirement.getTitle());
            formPanel.add(titleField, gbc);

            // 描述区域 - 占用更多空间
            gbc.gridx = 0; gbc.gridy = 2;
            formPanel.add(new JLabel("描述:"), gbc);
            gbc.gridx = 1; gbc.gridy = 2;
            gbc.gridheight = 3; // 描述框跨越3行
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weighty = 0.4; // 描述框占40%的垂直空间

            JTextArea descArea = new JTextArea(requirement.getDescription(), 10, 50);
            descArea.setEditable(false);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);
            descArea.setBackground(Color.WHITE);
            JScrollPane descScrollPane = new JScrollPane(descArea);
            descScrollPane.setPreferredSize(new Dimension(400, 200));
            formPanel.add(descScrollPane, gbc);

            // 重置gridheight和weighty
            gbc.gridheight = 1;
            gbc.weighty = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // 其他属性区域
            gbc.gridx = 0; gbc.gridy = 5;
            formPanel.add(new JLabel("类型:"), gbc);
            gbc.gridx = 1;
            formPanel.add(createReadOnlyField(requirement.getType().toString()), gbc);

            gbc.gridx = 0; gbc.gridy = 6;
            formPanel.add(new JLabel("优先级:"), gbc);
            gbc.gridx = 1;
            formPanel.add(createReadOnlyField(requirement.getPriority().toString()), gbc);

            gbc.gridx = 0; gbc.gridy = 7;
            formPanel.add(new JLabel("严重程度:"), gbc);
            gbc.gridx = 1;
            formPanel.add(createReadOnlyField(requirement.getSeverity().toString()), gbc);

            gbc.gridx = 0; gbc.gridy = 8;
            formPanel.add(new JLabel("状态:"), gbc);
            gbc.gridx = 1;
            formPanel.add(createReadOnlyField(requirement.getStatus().toString()), gbc);

            // 负责人和项目信息
            String assignedToName = requirement.getAssignedTo() != null ?
                    getUserName(requirement.getAssignedTo()) : "未分配";
            gbc.gridx = 0; gbc.gridy = 9;
            formPanel.add(new JLabel("负责人:"), gbc);
            gbc.gridx = 1;
            formPanel.add(createReadOnlyField(assignedToName), gbc);

            String projectName = "未知项目";
            try {
                Project project = projectDAO.getProjectById(requirement.getProjectId());
                if (project != null) projectName = project.getName();
            } catch (SQLException e) {
                System.err.println("获取项目信息失败: " + e.getMessage());
            }
            gbc.gridx = 0; gbc.gridy = 10;
            formPanel.add(new JLabel("项目:"), gbc);
            gbc.gridx = 1;
            formPanel.add(createReadOnlyField(projectName), gbc);

            // 模块和版本信息
            String moduleName = "未分配";
            if (requirement.getModuleId() != null) {
                try {
                    ModuleDAO moduleDAO = new ModuleDAO();
                    Module module = moduleDAO.getModuleById(requirement.getModuleId());
                    if (module != null) moduleName = module.getName();
                } catch (SQLException e) {
                    System.err.println("获取模块信息失败: " + e.getMessage());
                }
            }
            gbc.gridx = 0; gbc.gridy = 11;
            formPanel.add(new JLabel("模块:"), gbc);
            gbc.gridx = 1;
            formPanel.add(createReadOnlyField(moduleName), gbc);

            String versionName = "未分配";
            if (requirement.getVersionId() != null) {
                try {
                    VersionDAO versionDAO = new VersionDAO();
                    Version version = versionDAO.getVersionById(requirement.getVersionId());
                    if (version != null) versionName = version.getVersionNumber();
                } catch (SQLException e) {
                    System.err.println("获取版本信息失败: " + e.getMessage());
                }
            }
            gbc.gridx = 0; gbc.gridy = 12;
            formPanel.add(new JLabel("版本:"), gbc);
            gbc.gridx = 1;
            formPanel.add(createReadOnlyField(versionName), gbc);

            // 创建人信息
            String creatorName = getUserName(requirement.getCreatedBy());
            gbc.gridx = 0; gbc.gridy = 13;
            formPanel.add(new JLabel("创建人:"), gbc);
            gbc.gridx = 1;
            formPanel.add(createReadOnlyField(creatorName), gbc);

            // 系统信息面板
            JPanel systemInfoPanel = new JPanel(new GridLayout(3, 2, 5, 5));
            systemInfoPanel.setBorder(BorderFactory.createTitledBorder("系统信息"));
            systemInfoPanel.add(new JLabel("需求ID:"));
            systemInfoPanel.add(new JLabel(requirement.getReqId().toString()));
            systemInfoPanel.add(new JLabel("创建时间:"));
            systemInfoPanel.add(new JLabel(requirement.getCreatedAt().toString().replace("T"," ")));//不显示T
            systemInfoPanel.add(new JLabel("最后更新时间:"));
            systemInfoPanel.add(new JLabel(requirement.getUpdatedAt().toString().replace("T"," ")));//不显示T

            JPanel buttonPanel = new JPanel();
            JButton closeButton = createSecondaryButton("关闭");
            closeButton.addActionListener(e -> dialog.dispose());
            buttonPanel.add(closeButton);

            JPanel centerPanel = new JPanel(new BorderLayout());
            centerPanel.add(formPanel, BorderLayout.CENTER);
            centerPanel.add(systemInfoPanel, BorderLayout.SOUTH);

            dialog.add(centerPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setResizable(true);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载需求信息失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 创建只读文本框的辅助方法
     */
    private JTextField createReadOnlyField(String text) {
        JTextField field = new JTextField(text);
        field.setEditable(false);
        field.setBackground(Color.WHITE);
        return field;
    }

    // 用户管理面板 - 只有系统管理员可以访问
//    private JPanel createUserPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//
//        if (!canManageUsers) {
//            JLabel accessDeniedLabel = new JLabel("❌ 您没有用户管理权限", JLabel.CENTER);
//            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
//            accessDeniedLabel.setForeground(Color.RED);
//            panel.add(accessDeniedLabel, BorderLayout.CENTER);
//            return panel;
//        }
//
//        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
//        JButton addButton = createPrimaryButton("新建用户");
//        JButton editButton = createPrimaryButton("编辑用户");
//        JButton deleteButton = createDangerButton("删除用户");
//        JButton refreshButton = createSecondaryButton("刷新");
//
//        addButton.addActionListener(e -> showAddUserDialog());
//        editButton.addActionListener(e -> showEditUserDialog());
//        deleteButton.addActionListener(e -> showDeleteUserDialog());
//        refreshButton.addActionListener(e -> refreshUserTable());
//
//        toolbar.add(addButton);
//        toolbar.add(editButton);
//        toolbar.add(deleteButton);
//        toolbar.add(refreshButton);
//        panel.add(toolbar, BorderLayout.NORTH);
//
//        userTable = createEmptyUserTable();
//        JScrollPane scrollPane = new JScrollPane(userTable);
//        panel.add(scrollPane, BorderLayout.CENTER);
//
//        SwingUtilities.invokeLater(this::refreshUserTable);
//
//        return panel;
//    }
    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 使用RBAC权限检查替代硬编码
        if (!checkPermission("USER", "view_users")) {
            JLabel accessDeniedLabel = new JLabel("❌ 您没有用户管理权限", JLabel.CENTER);
            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
            accessDeniedLabel.setForeground(Color.RED);
            panel.add(accessDeniedLabel, BorderLayout.CENTER);
            return panel;
        }

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // 检查具体操作权限
        boolean canCreateUser = checkPermission("USER", "create_user");
        boolean canEditUser = checkPermission("USER", "update_user");
        boolean canDeleteUser = checkPermission("USER", "delete_user");

        if (canCreateUser) {
            JButton addButton = createPrimaryButton("新建用户");
            addButton.addActionListener(e -> showAddUserDialog());
            toolbar.add(addButton);
        }

        if (canEditUser) {
            JButton editButton = createPrimaryButton("编辑用户");
            editButton.addActionListener(e -> showEditUserDialog());
            toolbar.add(editButton);
        }

        if (canDeleteUser) {
            JButton deleteButton = createDangerButton("删除用户");
            deleteButton.addActionListener(e -> showDeleteUserDialog());
            toolbar.add(deleteButton);
        }

        JButton refreshButton = createSecondaryButton("刷新");
        refreshButton.addActionListener(e -> refreshUserTable());
        toolbar.add(refreshButton);

        panel.add(toolbar, BorderLayout.NORTH);

        userTable = createEmptyUserTable();
        JScrollPane scrollPane = new JScrollPane(userTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::refreshUserTable);

        return panel;
    }

    // 项目管理面板 - 只有系统管理员可以访问
//    private JPanel createProjectPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//
//        if (!canManageProjects) {
//            JLabel accessDeniedLabel = new JLabel("❌ 您没有项目管理权限", JLabel.CENTER);
//            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
//            accessDeniedLabel.setForeground(Color.RED);
//            panel.add(accessDeniedLabel, BorderLayout.CENTER);
//            return panel;
//        }
//
//        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
//        JButton addButton = createPrimaryButton("新建项目");
//        JButton editButton = createPrimaryButton("编辑项目");
//        JButton deleteButton = createDangerButton("删除项目");
//        JButton refreshButton = createSecondaryButton("刷新");
//
//        addButton.addActionListener(e -> showAddProjectDialog());
//        editButton.addActionListener(e -> showEditProjectDialog());
//        deleteButton.addActionListener(e -> showDeleteProjectDialog());
//        refreshButton.addActionListener(e -> refreshProjectTable());
//
//        toolbar.add(addButton);
//        toolbar.add(editButton);
//        toolbar.add(deleteButton);
//        toolbar.add(refreshButton);
//        panel.add(toolbar, BorderLayout.NORTH);
//
//        projectTable = createEmptyProjectTable();
//        JScrollPane scrollPane = new JScrollPane(projectTable);
//        panel.add(scrollPane, BorderLayout.CENTER);
//
//        SwingUtilities.invokeLater(this::refreshProjectTable);
//
//        return panel;
//    }
//    private JPanel createProjectPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//
//        if (!canManageProjects) {
//            JLabel accessDeniedLabel = new JLabel("❌ 您没有项目管理权限", JLabel.CENTER);
//            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
//            accessDeniedLabel.setForeground(Color.RED);
//            panel.add(accessDeniedLabel, BorderLayout.CENTER);
//            return panel;
//        }
//
//        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
//        JButton addButton = createPrimaryButton("新建项目");
//        JButton editButton = createPrimaryButton("编辑项目");
//        JButton deleteButton = createDangerButton("删除项目");
//
//        // 添加模块和版本管理按钮
//        JButton moduleButton = createPrimaryButton("模块管理");
//        JButton versionButton = createPrimaryButton("版本管理");
//
//        JButton refreshButton = createSecondaryButton("刷新");
//
//        addButton.addActionListener(e -> showAddProjectDialog());
//        editButton.addActionListener(e -> showEditProjectDialog());
//        deleteButton.addActionListener(e -> showDeleteProjectDialog());
//
//        moduleButton.addActionListener(e -> {
//            int selectedRow = projectTable.getSelectedRow();
//            if (selectedRow == -1) {
//                showWarning("请先选择一个项目!");
//                return;
//            }
//            Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);
//            String projectName = (String) projectTable.getValueAt(selectedRow, 1);
//            showModuleManagementDialog(projectId, projectName);
//        });
//
//        versionButton.addActionListener(e -> {
//            int selectedRow = projectTable.getSelectedRow();
//            if (selectedRow == -1) {
//                showWarning("请先选择一个项目!");
//                return;
//            }
//            Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);
//            String projectName = (String) projectTable.getValueAt(selectedRow, 1);
//            showVersionManagementDialog(projectId, projectName);
//        });
//
//        refreshButton.addActionListener(e -> refreshProjectTable());
//
//        toolbar.add(addButton);
//        toolbar.add(editButton);
//        toolbar.add(deleteButton);
//        toolbar.add(moduleButton);
//        toolbar.add(versionButton);
//        toolbar.add(refreshButton);
//
//        panel.add(toolbar, BorderLayout.NORTH);
//
//        projectTable = createEmptyProjectTable();
//        JScrollPane scrollPane = new JScrollPane(projectTable);
//        panel.add(scrollPane, BorderLayout.CENTER);
//
//        SwingUtilities.invokeLater(this::refreshProjectTable);
//
//        return panel;
//    }
    private JPanel createProjectPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 使用RBAC权限检查替代硬编码
        if (!checkPermission("PROJECT", "view_projects")) {
            JLabel accessDeniedLabel = new JLabel("❌ 您没有项目管理权限", JLabel.CENTER);
            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
            accessDeniedLabel.setForeground(Color.RED);
            panel.add(accessDeniedLabel, BorderLayout.CENTER);
            return panel;
        }

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // 检查具体操作权限
        boolean canCreateProject = checkPermission("PROJECT", "create_project");
        boolean canEditProject = checkPermission("PROJECT", "update_project");
        boolean canDeleteProject = checkPermission("PROJECT", "delete_project");

        if (canCreateProject) {
            JButton addButton = createPrimaryButton("新建项目");
            addButton.addActionListener(e -> showAddProjectDialog());
            toolbar.add(addButton);
        }

        if (canEditProject) {
            JButton editButton = createPrimaryButton("编辑项目");
            editButton.addActionListener(e -> showEditProjectDialog());
            toolbar.add(editButton);
        }

        if (canDeleteProject) {
            JButton deleteButton = createDangerButton("删除项目");
            deleteButton.addActionListener(e -> showDeleteProjectDialog());
            toolbar.add(deleteButton);
        }

        // 模块和版本管理权限（需要编辑权限）
        if (canEditProject) {
            JButton moduleButton = createPrimaryButton("模块管理");
            JButton versionButton = createPrimaryButton("版本管理");

            moduleButton.addActionListener(e -> {
                int selectedRow = projectTable.getSelectedRow();
                if (selectedRow == -1) {
                    showWarning("请先选择一个项目!");
                    return;
                }
                Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);
                String projectName = (String) projectTable.getValueAt(selectedRow, 1);
                showModuleManagementDialog(projectId, projectName);
            });

            versionButton.addActionListener(e -> {
                int selectedRow = projectTable.getSelectedRow();
                if (selectedRow == -1) {
                    showWarning("请先选择一个项目!");
                    return;
                }
                Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);
                String projectName = (String) projectTable.getValueAt(selectedRow, 1);
                showVersionManagementDialog(projectId, projectName);
            });

            toolbar.add(moduleButton);
            toolbar.add(versionButton);
        }

        JButton refreshButton = createSecondaryButton("刷新");
        refreshButton.addActionListener(e -> refreshProjectTable());
        toolbar.add(refreshButton);

        panel.add(toolbar, BorderLayout.NORTH);

        projectTable = createEmptyProjectTable();
        JScrollPane scrollPane = new JScrollPane(projectTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::refreshProjectTable);

        return panel;
    }
    /**
     * 显示模块管理对话框
     */
    private void showModuleManagementDialog(Long projectId, String projectName) {
        JDialog dialog = new JDialog(mainFrame, "模块管理 - " + projectName, true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            ModuleDAO moduleDAO = new ModuleDAO();
            List<Module> modules = moduleDAO.getModulesByProjectId(projectId);

            // 创建表格
            String[] columnNames = {"模块ID", "项目ID", "模块名称", "模块描述"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable moduleTable = new JTable(model);

            // 填充数据
            for (Module module : modules) {
                model.addRow(new Object[]{
                        module.getModuleId(),
                        module.getProjectId(),
                        module.getName(),
                        module.getDescription()
                });
            }

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = createPrimaryButton("新建模块");
            JButton editButton = createPrimaryButton("编辑模块");
            JButton deleteButton = createDangerButton("删除模块");
            JButton refreshButton = createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddModuleDialog(projectId, dialog));
            editButton.addActionListener(e -> showEditModuleDialog(moduleTable, projectId, dialog));
            deleteButton.addActionListener(e -> showDeleteModuleDialog(moduleTable, dialog));
            refreshButton.addActionListener(e -> refreshModuleTable(projectId, model));

            toolbar.add(addButton);
            toolbar.add(editButton);
            toolbar.add(deleteButton);
            toolbar.add(refreshButton);

            dialog.add(toolbar, BorderLayout.NORTH);
            dialog.add(new JScrollPane(moduleTable), BorderLayout.CENTER);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载模块数据失败: " + e.getMessage());
        }
    }

    /**
     * 显示新建模块对话框
     */
    private void showAddModuleDialog(Long projectId, JDialog parentDialog) {
        JDialog dialog = new JDialog(parentDialog, "新建模块", true);
        dialog.setSize(500, 300);
        dialog.setLocationRelativeTo(parentDialog);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField();
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        formPanel.add(new JLabel("模块名称:*"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("模块描述:"));
        formPanel.add(new JScrollPane(descArea));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = createPrimaryButton("保存");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String description = descArea.getText().trim();

            if (name.isEmpty()) {
                showWarning("模块名称不能为空!");
                return;
            }

            try {
                ModuleDAO moduleDAO = new ModuleDAO();

                // 检查模块名称是否已存在
                if (moduleDAO.isModuleNameExists(projectId, name)) {
                    showError("该项目下已存在同名模块!");
                    return;
                }

                Module module = new Module(projectId, name, description);
                Long moduleId = moduleDAO.createModule(module);

                if (moduleId != null) {
                    showInfo("模块创建成功!");
                    dialog.dispose();
                    parentDialog.dispose();
                    showModuleManagementDialog(projectId, ""); // 重新打开刷新数据
                }
            } catch (SQLException ex) {
                showError("创建失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    /**
     * 显示版本管理对话框
     */
    private void showVersionManagementDialog(Long projectId, String projectName) {
        JDialog dialog = new JDialog(mainFrame, "版本管理 - " + projectName, true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            VersionDAO versionDAO = new VersionDAO();
            List<Version> versions = versionDAO.getVersionsByProjectId(projectId);

            // 创建表格
            String[] columnNames = {"版本ID", "项目ID", "版本号", "发布日期", "版本描述"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable versionTable = new JTable(model);

            // 填充数据
            for (Version version : versions) {
                model.addRow(new Object[]{
                        version.getVersionId(),
                        version.getProjectId(),
                        version.getVersionNumber(),
                        version.getReleaseDate() != null ? version.getReleaseDate().toString() : "未设置",
                        version.getDescription()
                });
            }

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = createPrimaryButton("新建版本");
            JButton editButton = createPrimaryButton("编辑版本");
            JButton deleteButton = createDangerButton("删除版本");
            JButton refreshButton = createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddVersionDialog(projectId, dialog));
            editButton.addActionListener(e -> showEditVersionDialog(versionTable, projectId, dialog));
            deleteButton.addActionListener(e -> showDeleteVersionDialog(versionTable, dialog));
            refreshButton.addActionListener(e -> refreshVersionTable(projectId, model));

            toolbar.add(addButton);
            toolbar.add(editButton);
            toolbar.add(deleteButton);
            toolbar.add(refreshButton);

            dialog.add(toolbar, BorderLayout.NORTH);
            dialog.add(new JScrollPane(versionTable), BorderLayout.CENTER);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载版本数据失败: " + e.getMessage());
        }
    }

    /**
     * 显示新建版本对话框
     */
    private void showAddVersionDialog(Long projectId, JDialog parentDialog) {
        JDialog dialog = new JDialog(parentDialog, "新建版本", true);
        dialog.setSize(500, 350);
        dialog.setLocationRelativeTo(parentDialog);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField versionNumberField = new JTextField();
        JTextField releaseDateField = new JTextField();
        releaseDateField.setText(java.time.LocalDate.now().toString());
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        formPanel.add(new JLabel("版本号:*"));
        formPanel.add(versionNumberField);
        formPanel.add(new JLabel("发布日期:*"));
        formPanel.add(releaseDateField);
        formPanel.add(new JLabel("版本描述:"));
        formPanel.add(new JScrollPane(descArea));

        // 日期格式提示
        JLabel dateHint = new JLabel("日期格式: YYYY-MM-DD (例如: 2024-01-15)");
        dateHint.setForeground(Color.GRAY);
        dateHint.setFont(new Font("微软雅黑", Font.PLAIN, 10));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = createPrimaryButton("保存");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String versionNumber = versionNumberField.getText().trim();
            String releaseDateStr = releaseDateField.getText().trim();
            String description = descArea.getText().trim();

            if (versionNumber.isEmpty() || releaseDateStr.isEmpty()) {
                showWarning("版本号和发布日期不能为空!");
                return;
            }

            try {
                VersionDAO versionDAO = new VersionDAO();

                // 检查版本号是否已存在
                if (versionDAO.isVersionNumberExists(projectId, versionNumber)) {
                    showError("该项目下已存在相同版本号!");
                    return;
                }

                // 解析日期
                java.time.LocalDate releaseDate = java.time.LocalDate.parse(releaseDateStr);

                Version version = new Version(projectId, versionNumber, releaseDate, description);
                Long versionId = versionDAO.createVersion(version);

                if (versionId != null) {
                    showInfo("版本创建成功!");
                    dialog.dispose();
                    parentDialog.dispose();
                    showVersionManagementDialog(projectId, ""); // 重新打开刷新数据
                }
            } catch (java.time.format.DateTimeParseException ex) {
                showError("日期格式错误! 请使用 YYYY-MM-DD 格式");
            } catch (SQLException ex) {
                showError("创建失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(dateHint, BorderLayout.SOUTH);

        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    /**
     * 刷新模块表格
     */
    private void refreshModuleTable(Long projectId, DefaultTableModel model) {
        try {
            model.setRowCount(0);
            ModuleDAO moduleDAO = new ModuleDAO();
            List<Module> modules = moduleDAO.getModulesByProjectId(projectId);

            for (Module module : modules) {
                model.addRow(new Object[]{
                        module.getModuleId(),
                        module.getProjectId(),
                        module.getName(),
                        module.getDescription()
                });
            }
        } catch (SQLException e) {
            showError("刷新模块数据失败: " + e.getMessage());
        }
    }

    /**
     * 刷新版本表格
     */
    private void refreshVersionTable(Long projectId, DefaultTableModel model) {
        try {
            model.setRowCount(0);
            VersionDAO versionDAO = new VersionDAO();
            List<Version> versions = versionDAO.getVersionsByProjectId(projectId);

            for (Version version : versions) {
                model.addRow(new Object[]{
                        version.getVersionId(),
                        version.getProjectId(),
                        version.getVersionNumber(),
                        version.getReleaseDate() != null ? version.getReleaseDate().toString() : "未设置",
                        version.getDescription()
                });
            }
        } catch (SQLException e) {
            showError("刷新版本数据失败: " + e.getMessage());
        }
    }

    /**
     * 显示编辑模块对话框
     */
    private void showEditModuleDialog(JTable moduleTable, Long projectId, JDialog parentDialog) {
        int selectedRow = moduleTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("请先选择要编辑的模块!");
            return;
        }

        Long moduleId = (Long) moduleTable.getValueAt(selectedRow, 0);

        try {
            ModuleDAO moduleDAO = new ModuleDAO();
            Module module = moduleDAO.getModuleById(moduleId);

            if (module == null) {
                showError("未找到模块信息!");
                return;
            }

            JDialog dialog = new JDialog(parentDialog, "编辑模块", true);
            dialog.setSize(500, 300);
            dialog.setLocationRelativeTo(parentDialog);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField nameField = new JTextField(module.getName());
            JTextArea descArea = new JTextArea(module.getDescription(), 3, 20);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);

            formPanel.add(new JLabel("模块名称:*"));
            formPanel.add(nameField);
            formPanel.add(new JLabel("模块描述:"));
            formPanel.add(new JScrollPane(descArea));

            JPanel buttonPanel = new JPanel();
            JButton saveButton = createPrimaryButton("保存");
            JButton cancelButton = createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                String name = nameField.getText().trim();
                String description = descArea.getText().trim();

                if (name.isEmpty()) {
                    showWarning("模块名称不能为空!");
                    return;
                }

                try {
                    // 检查模块名称是否已存在
                    if (moduleDAO.isModuleNameExists(projectId, name, moduleId)) {
                        showError("该项目下已存在同名模块!");
                        return;
                    }

                    module.setName(name);
                    module.setDescription(description);

                    boolean success = moduleDAO.updateModule(module);
                    if (success) {
                        showInfo("模块更新成功!");
                        dialog.dispose();
                        parentDialog.dispose();
                        showModuleManagementDialog(projectId, "");
                    } else {
                        showError("更新失败!");
                    }
                } catch (SQLException ex) {
                    showError("更新失败: " + ex.getMessage());
                }
            });

            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            dialog.add(formPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载模块信息失败: " + e.getMessage());
        }
    }

    /**
     * 显示删除模块对话框
     */
    private void showDeleteModuleDialog(JTable moduleTable, JDialog parentDialog) {
        int selectedRow = moduleTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("请先选择要删除的模块!");
            return;
        }

        Long moduleId = (Long) moduleTable.getValueAt(selectedRow, 0);
        String moduleName = (String) moduleTable.getValueAt(selectedRow, 2);
        Long projectId = (Long) moduleTable.getValueAt(selectedRow, 1);

        int result = JOptionPane.showConfirmDialog(parentDialog,
                "确定要删除模块吗？\n模块名称: " + moduleName + "\n此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                ModuleDAO moduleDAO = new ModuleDAO();
                boolean success = moduleDAO.deleteModule(moduleId);

                if (success) {
                    showInfo("模块删除成功!");
                    parentDialog.dispose();
                    showModuleManagementDialog(projectId, "");
                } else {
                    showError("删除失败!");
                }
            } catch (SQLException e) {
                showError("删除失败: " + e.getMessage());
            }
        }
    }

    /**
     * 显示编辑版本对话框
     */
    private void showEditVersionDialog(JTable versionTable, Long projectId, JDialog parentDialog) {
        int selectedRow = versionTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("请先选择要编辑的版本!");
            return;
        }

        Long versionId = (Long) versionTable.getValueAt(selectedRow, 0);

        try {
            VersionDAO versionDAO = new VersionDAO();
            Version version = versionDAO.getVersionById(versionId);

            if (version == null) {
                showError("未找到版本信息!");
                return;
            }

            JDialog dialog = new JDialog(parentDialog, "编辑版本", true);
            dialog.setSize(500, 350);
            dialog.setLocationRelativeTo(parentDialog);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField versionNumberField = new JTextField(version.getVersionNumber());
            JTextField releaseDateField = new JTextField();
            if (version.getReleaseDate() != null) {
                releaseDateField.setText(version.getReleaseDate().toString());
            }
            JTextArea descArea = new JTextArea(version.getDescription(), 3, 20);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);

            formPanel.add(new JLabel("版本号:*"));
            formPanel.add(versionNumberField);
            formPanel.add(new JLabel("发布日期:*"));
            formPanel.add(releaseDateField);
            formPanel.add(new JLabel("版本描述:"));
            formPanel.add(new JScrollPane(descArea));

            // 日期格式提示
            JLabel dateHint = new JLabel("日期格式: YYYY-MM-DD (例如: 2024-01-15)");
            dateHint.setForeground(Color.GRAY);
            dateHint.setFont(new Font("微软雅黑", Font.PLAIN, 10));

            JPanel buttonPanel = new JPanel();
            JButton saveButton = createPrimaryButton("保存");
            JButton cancelButton = createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                String versionNumber = versionNumberField.getText().trim();
                String releaseDateStr = releaseDateField.getText().trim();
                String description = descArea.getText().trim();

                if (versionNumber.isEmpty() || releaseDateStr.isEmpty()) {
                    showWarning("版本号和发布日期不能为空!");
                    return;
                }

                try {
                    // 检查版本号是否已存在
                    if (versionDAO.isVersionNumberExists(projectId, versionNumber, versionId)) {
                        showError("该项目下已存在相同版本号!");
                        return;
                    }

                    // 解析日期
                    java.time.LocalDate releaseDate = java.time.LocalDate.parse(releaseDateStr);

                    version.setVersionNumber(versionNumber);
                    version.setReleaseDate(releaseDate);
                    version.setDescription(description);

                    boolean success = versionDAO.updateVersion(version);
                    if (success) {
                        showInfo("版本更新成功!");
                        dialog.dispose();
                        parentDialog.dispose();
                        showVersionManagementDialog(projectId, "");
                    } else {
                        showError("更新失败!");
                    }
                } catch (java.time.format.DateTimeParseException ex) {
                    showError("日期格式错误! 请使用 YYYY-MM-DD 格式");
                } catch (SQLException ex) {
                    showError("更新失败: " + ex.getMessage());
                }
            });

            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.add(formPanel, BorderLayout.CENTER);
            mainPanel.add(dateHint, BorderLayout.SOUTH);

            dialog.add(mainPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载版本信息失败: " + e.getMessage());
        }
    }

    /**
     * 显示删除版本对话框
     */
    private void showDeleteVersionDialog(JTable versionTable, JDialog parentDialog) {
        int selectedRow = versionTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("请先选择要删除的版本!");
            return;
        }

        Long versionId = (Long) versionTable.getValueAt(selectedRow, 0);
        String versionNumber = (String) versionTable.getValueAt(selectedRow, 2);
        Long projectId = (Long) versionTable.getValueAt(selectedRow, 1);

        int result = JOptionPane.showConfirmDialog(parentDialog,
                "确定要删除版本吗？\n版本号: " + versionNumber + "\n此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                VersionDAO versionDAO = new VersionDAO();
                boolean success = versionDAO.deleteVersion(versionId);

                if (success) {
                    showInfo("版本删除成功!");
                    parentDialog.dispose();
                    showVersionManagementDialog(projectId, "");
                } else {
                    showError("删除失败!");
                }
            } catch (SQLException e) {
                showError("删除失败: " + e.getMessage());
            }
        }
    }

    // 系统管理面板（仅管理员）
//    private JPanel createSystemAdminPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//
//        if (!canManageUsers) {
//            JLabel accessDeniedLabel = new JLabel("❌ 您没有系统管理权限", JLabel.CENTER);
//            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
//            accessDeniedLabel.setForeground(Color.RED);
//            panel.add(accessDeniedLabel, BorderLayout.CENTER);
//            return panel;
//        }
//
//        JLabel titleLabel = new JLabel("系统管理功能", JLabel.CENTER);
//        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
//        panel.add(titleLabel, BorderLayout.NORTH);
//
//        JPanel functionsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
//        functionsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
//
//        JButton roleManageButton = createPrimaryButton("角色权限查看");
//        JButton systemConfigButton = createPrimaryButton("系统配置");
//        JButton dataBackupButton = createPrimaryButton("数据备份");
//        JButton auditLogButton = createPrimaryButton("审计日志");
//
//        roleManageButton.addActionListener(e -> showRoleManagementDialog());
//        systemConfigButton.addActionListener(e -> showSystemConfigDialog());
//        dataBackupButton.addActionListener(e -> performDataBackup());
//        auditLogButton.addActionListener(e -> showAuditLog());
//
//        functionsPanel.add(roleManageButton);
//        functionsPanel.add(systemConfigButton);
//        functionsPanel.add(dataBackupButton);
//        functionsPanel.add(auditLogButton);
//
//        panel.add(functionsPanel, BorderLayout.CENTER);
//
//        return panel;
//    }
//    private JPanel createSystemAdminPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//
//        if (!canManageUsers) {
//            JLabel accessDeniedLabel = new JLabel("❌ 您没有系统管理权限", JLabel.CENTER);
//            accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
//            accessDeniedLabel.setForeground(Color.RED);
//            panel.add(accessDeniedLabel, BorderLayout.CENTER);
//            return panel;
//        }
//
//        JLabel titleLabel = new JLabel("系统管理功能", JLabel.CENTER);
//        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
//        panel.add(titleLabel, BorderLayout.NORTH);
//
//        JPanel functionsPanel = new JPanel(new GridLayout(5, 1, 10, 10));
//        functionsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
//
////        JButton roleManageButton = createPrimaryButton("角色权限管理");
//        JButton permissionManageButton = createPrimaryButton("权限管理系统");
//        JButton systemConfigButton = createPrimaryButton("系统配置");
//        JButton dataBackupButton = createPrimaryButton("数据备份");
//        JButton auditLogButton = createPrimaryButton("审计日志");
//
//        // 更新事件监听
////        roleManageButton.addActionListener(e -> showRoleManagementDialog());
//        permissionManageButton.addActionListener(e -> showPermissionManagementDialog()); // 新的完整权限管理
//        systemConfigButton.addActionListener(e -> showSystemConfigDialog());
//        dataBackupButton.addActionListener(e -> performDataBackup());
//        auditLogButton.addActionListener(e -> showAuditLog());
//
////        functionsPanel.add(roleManageButton);
//        functionsPanel.add(permissionManageButton);
//        functionsPanel.add(systemConfigButton);
//        functionsPanel.add(dataBackupButton);
//        functionsPanel.add(auditLogButton);
//
//        panel.add(functionsPanel, BorderLayout.CENTER);
//
//        return panel;
//    }
private JPanel createSystemAdminPanel() {
    JPanel panel = new JPanel(new BorderLayout());

    // 使用RBAC权限检查替代硬编码
    if (!checkPermission("SYSTEM", "manage_permissions")) {
        JLabel accessDeniedLabel = new JLabel("❌ 您没有系统管理权限", JLabel.CENTER);
        accessDeniedLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        accessDeniedLabel.setForeground(Color.RED);
        panel.add(accessDeniedLabel, BorderLayout.CENTER);
        return panel;
    }

    JLabel titleLabel = new JLabel("系统管理功能", JLabel.CENTER);
    titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
    panel.add(titleLabel, BorderLayout.NORTH);

    JPanel functionsPanel = new JPanel(new GridLayout(5, 1, 10, 10));
    functionsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    JButton roleManageButton = createPrimaryButton("角色权限管理（旧版）");
    JButton permissionManageButton = createPrimaryButton("权限管理系统");
    JButton systemConfigButton = createPrimaryButton("系统配置");
    JButton dataBackupButton = createPrimaryButton("数据备份");
    JButton auditLogButton = createPrimaryButton("审计日志");

    // 检查审计日志权限
    boolean canViewAuditLogs = checkPermission("SYSTEM", "view_audit_logs");

    roleManageButton.addActionListener(e -> showRoleManagementDialog());
    permissionManageButton.addActionListener(e -> showPermissionManagementDialog());
    systemConfigButton.addActionListener(e -> showSystemConfigDialog());
    dataBackupButton.addActionListener(e -> performDataBackup());

    if (canViewAuditLogs) {
        auditLogButton.addActionListener(e -> showAuditLog());
    } else {
        auditLogButton.setEnabled(false);
        auditLogButton.setToolTipText("没有审计日志查看权限");
    }

    functionsPanel.add(roleManageButton);
    functionsPanel.add(permissionManageButton);
    functionsPanel.add(systemConfigButton);
    functionsPanel.add(dataBackupButton);
    functionsPanel.add(auditLogButton);

    panel.add(functionsPanel, BorderLayout.CENTER);

    return panel;
}

//    private void showPermissionManagementDialog() {
//        if (!canManageUsers) { // 或者使用更细粒度的权限检查
//            showError("您没有权限管理系统权限!");
//            return;
//        }
//
//        JDialog dialog = new JDialog(mainFrame, "权限管理系统", true);
//        dialog.setSize(1000, 700);
//        dialog.setLocationRelativeTo(mainFrame);
//        dialog.setLayout(new BorderLayout());
//
//        JTabbedPane tabbedPane = new JTabbedPane();
//
//        // 角色权限管理标签页
//        tabbedPane.addTab("角色权限", createRolePermissionPanel());
//
//        // 数据范围管理标签页
//        tabbedPane.addTab("数据范围", createDataScopePanel());
//
//        // 角色约束管理标签页
//        tabbedPane.addTab("角色约束", createRoleConstraintPanel());
//
//        // 权限分配统计标签页
//        tabbedPane.addTab("权限统计", createPermissionStatsPanel());
//
//        dialog.add(tabbedPane, BorderLayout.CENTER);
//        dialog.setVisible(true);
//    }
private void showPermissionManagementDialog() {
    if (!canManageUsers) {
        showError("您没有权限管理系统权限!");
        return;
    }

    JDialog dialog = new JDialog(mainFrame, "权限管理系统", true);
    dialog.setSize(1200, 800);
    dialog.setLocationRelativeTo(mainFrame);
    dialog.setLayout(new BorderLayout());

    JTabbedPane tabbedPane = new JTabbedPane();

    // 角色权限管理标签页
    tabbedPane.addTab("角色权限", createRolePermissionPanel());

    // 数据范围管理标签页
    tabbedPane.addTab("数据范围", createDataScopePanel());

    // 角色约束管理标签页
    tabbedPane.addTab("角色约束", createRoleConstraintPanel());

    // 权限分配统计标签页
    tabbedPane.addTab("权限统计", createPermissionStatsPanel());

    dialog.add(tabbedPane, BorderLayout.CENTER);

    // 添加关闭按钮
    JPanel buttonPanel = new JPanel();
    JButton closeButton = createSecondaryButton("关闭");
    closeButton.addActionListener(e -> dialog.dispose());
    buttonPanel.add(closeButton);

    dialog.add(buttonPanel, BorderLayout.SOUTH);
    dialog.setVisible(true);
}
    /**
     * 创建角色权限管理面板
     */
//    private JPanel createRolePermissionPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//
//        try {
//            // 获取所有角色和权限
//            List<Role> roles = userDAO.getAllRoles();
//            List<Permission> allPermissions = userDAO.getAllPermissions();
//
//            // 左侧角色列表
//            JPanel rolePanel = new JPanel(new BorderLayout());
//            rolePanel.setBorder(BorderFactory.createTitledBorder("角色列表"));
//
//            DefaultListModel<String> roleListModel = new DefaultListModel<>();
//            JList<String> roleList = new JList<>(roleListModel);
//
//            for (Role role : roles) {
//                roleListModel.addElement(role.getRoleId() + " - " + role.getRoleName());
//            }
//
//            rolePanel.add(new JScrollPane(roleList), BorderLayout.CENTER);
//
//            // 右侧权限矩阵
//            JPanel permissionPanel = new JPanel(new BorderLayout());
//            permissionPanel.setBorder(BorderFactory.createTitledBorder("权限分配"));
//
//            // 按模块分组的权限表格
//            String[] columnNames = {"模块", "操作", "描述", "分配"};
//            DefaultTableModel permissionModel = new DefaultTableModel(columnNames, 0);
//            JTable permissionTable = new JTable(permissionModel);
//
//            // 按模块分组显示权限
//            Map<String, List<Permission>> modulePermissions = new HashMap<>();
//            for (Permission perm : allPermissions) {
//                modulePermissions
//                        .computeIfAbsent(perm.getModuleName(), k -> new ArrayList<>())
//                        .add(perm);
//            }
//
//            for (Map.Entry<String, List<Permission>> entry : modulePermissions.entrySet()) {
//                for (Permission perm : entry.getValue()) {
//                    permissionModel.addRow(new Object[]{
//                            entry.getKey(),
//                            perm.getAction(),
//                            perm.getDescription(),
//                            false
//                    });
//                }
//            }
//
//            permissionPanel.add(new JScrollPane(permissionTable), BorderLayout.CENTER);
//
//            // 按钮面板
//            JPanel buttonPanel = new JPanel();
//            JButton saveButton = createPrimaryButton("保存权限");
//            JButton loadButton = createSecondaryButton("加载权限");
//
//            saveButton.addActionListener(e -> saveRolePermissions(roleList, permissionTable));
//            loadButton.addActionListener(e -> loadRolePermissions(roleList, permissionTable));
//
//            buttonPanel.add(loadButton);
//            buttonPanel.add(saveButton);
//
//            permissionPanel.add(buttonPanel, BorderLayout.SOUTH);
//
//            // 分割面板
//            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, rolePanel, permissionPanel);
//            splitPane.setDividerLocation(300);
//
//            panel.add(splitPane, BorderLayout.CENTER);
//
//        } catch (SQLException e) {
//            showError("加载权限数据失败: " + e.getMessage());
//        }
//
//        return panel;
//    }
    private JPanel createRolePermissionPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        try {
            // 获取所有角色和权限
            List<Role> roles = userDAO.getAllRoles();
            List<Permission> allPermissions = userDAO.getAllPermissions();

            // 左侧角色列表和操作面板
            JPanel leftPanel = new JPanel(new BorderLayout());
            leftPanel.setBorder(BorderFactory.createTitledBorder("角色管理"));
            leftPanel.setPreferredSize(new Dimension(300, 0));

            // 角色列表
            DefaultListModel<String> roleListModel = new DefaultListModel<>();
            JList<String> roleList = new JList<>(roleListModel);
            roleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            roleList.setFont(new Font("微软雅黑", Font.PLAIN, 12));

            Map<Long, Role> roleMap = new HashMap<>();
            for (Role role : roles) {
                roleListModel.addElement(role.getRoleId() + " - " + role.getRoleName());
                roleMap.put(role.getRoleId(), role);
            }

            JScrollPane roleScrollPane = new JScrollPane(roleList);
            leftPanel.add(roleScrollPane, BorderLayout.CENTER);

            // 角色操作按钮
            JPanel roleButtonPanel = new JPanel(new GridLayout(1, 3, 5, 5));
            JButton addRoleButton = createPrimaryButton("新增角色");
            JButton editRoleButton = createSecondaryButton("编辑角色");
            JButton deleteRoleButton = createDangerButton("删除角色");

            roleButtonPanel.add(addRoleButton);
            roleButtonPanel.add(editRoleButton);
            roleButtonPanel.add(deleteRoleButton);
            leftPanel.add(roleButtonPanel, BorderLayout.SOUTH);

            // 右侧权限矩阵
            JPanel rightPanel = new JPanel(new BorderLayout());
            rightPanel.setBorder(BorderFactory.createTitledBorder("权限分配"));

            // 权限表格
            String[] columnNames = {"选择", "模块", "操作", "描述", "权限ID"};
            DefaultTableModel permissionModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    return columnIndex == 0 ? Boolean.class : String.class;
                }

                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 0;
                }
            };

            JTable permissionTable = new JTable(permissionModel);
            permissionTable.getColumnModel().getColumn(4).setMinWidth(0);
            permissionTable.getColumnModel().getColumn(4).setMaxWidth(0);
            permissionTable.getColumnModel().getColumn(4).setWidth(0);

            // 按模块分组显示权限
            Map<String, List<Permission>> modulePermissions = new HashMap<>();
            for (Permission perm : allPermissions) {
                modulePermissions
                        .computeIfAbsent(perm.getModuleName(), k -> new ArrayList<>())
                        .add(perm);
            }

            Map<Integer, Long> rowToPermIdMap = new HashMap<>();
            int rowIndex = 0;
            for (Map.Entry<String, List<Permission>> entry : modulePermissions.entrySet()) {
                for (Permission perm : entry.getValue()) {
                    permissionModel.addRow(new Object[]{
                            false,
                            entry.getKey(),
                            perm.getAction(),
                            perm.getDescription(),
                            perm.getPermId()
                    });
                    rowToPermIdMap.put(rowIndex, perm.getPermId());
                    rowIndex++;
                }
            }

            JScrollPane permissionScrollPane = new JScrollPane(permissionTable);
            rightPanel.add(permissionScrollPane, BorderLayout.CENTER);

            // 权限操作按钮
            JPanel permButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton selectAllButton = createSecondaryButton("全选");
            JButton clearAllButton = createSecondaryButton("清空");
            JButton savePermissionsButton = createPrimaryButton("保存权限");

            permButtonPanel.add(selectAllButton);
            permButtonPanel.add(clearAllButton);
            permButtonPanel.add(savePermissionsButton);
            rightPanel.add(permButtonPanel, BorderLayout.SOUTH);

            // 角色信息显示
            JPanel roleInfoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
            roleInfoPanel.setBorder(BorderFactory.createTitledBorder("角色信息"));
            JLabel roleIdLabel = new JLabel("角色ID:");
            JLabel roleIdValue = new JLabel("未选择");
            JLabel roleNameLabel = new JLabel("角色名称:");
            JLabel roleNameValue = new JLabel("未选择");
            JLabel roleDescLabel = new JLabel("角色描述:");
            JLabel roleDescValue = new JLabel("未选择");

            roleInfoPanel.add(roleIdLabel);
            roleInfoPanel.add(roleIdValue);
            roleInfoPanel.add(roleNameLabel);
            roleInfoPanel.add(roleNameValue);
            roleInfoPanel.add(roleDescLabel);
            roleInfoPanel.add(roleDescValue);

            rightPanel.add(roleInfoPanel, BorderLayout.NORTH);

            // 事件处理
            roleList.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && roleList.getSelectedValue() != null) {
                    String selectedRole = roleList.getSelectedValue();
                    Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);

                    try {
                        // 更新角色信息
                        Role role = roleMap.get(roleId);
                        if (role != null) {
                            roleIdValue.setText(role.getRoleId().toString());
                            roleNameValue.setText(role.getRoleName());
                            roleDescValue.setText(role.getDescription() != null ? role.getDescription() : "无描述");

                            // 获取角色权限并更新表格
                            List<Permission> rolePermissions = userDAO.getPermissionsByRole(roleId);
                            refreshPermissionTable(permissionModel, allPermissions, rolePermissions, rowToPermIdMap);
                        }
                    } catch (SQLException ex) {
                        showError("加载角色权限失败: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }
            });

            selectAllButton.addActionListener(e -> {
                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    permissionModel.setValueAt(true, i, 0);
                }
            });

            clearAllButton.addActionListener(e -> {
                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    permissionModel.setValueAt(false, i, 0);
                }
            });

            savePermissionsButton.addActionListener(e -> {
                if (roleList.getSelectedValue() == null) {
                    showWarning("请先选择一个角色!");
                    return;
                }

                String selectedRole = roleList.getSelectedValue();
                Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
                String roleName = selectedRole.split(" - ")[1];

                try {
                    // 收集选中的权限ID
                    List<Long> selectedPermissionIds = new ArrayList<>();
                    for (int i = 0; i < permissionModel.getRowCount(); i++) {
                        Boolean isSelected = (Boolean) permissionModel.getValueAt(i, 0);
                        if (isSelected != null && isSelected) {
                            Long permId = rowToPermIdMap.get(i);
                            if (permId != null) {
                                selectedPermissionIds.add(permId);
                            }
                        }
                    }

                    System.out.println("为角色 " + roleName + " 选中的权限数量: " + selectedPermissionIds.size());

                    // 更新权限
                    boolean success = userDAO.updateRolePermissions(roleId, selectedPermissionIds, currentUser.getUserId());
                    if (success) {
                        showInfo("角色 '" + roleName + "' 的权限设置已保存!");

                        // 记录操作日志
                        recordSystemChange("角色权限管理",
                                "用户 " + currentUser.getFullName() + " 更新了角色 '" + roleName + "' 的权限");
                    } else {
                        showError("保存失败!");
                    }
                } catch (SQLException ex) {
                    showError("保存失败: " + ex.getMessage());
                    ex.printStackTrace();
                }
            });

            // 角色操作按钮事件
            addRoleButton.addActionListener(e -> showAddRoleDialog(roleListModel, roleMap));
            editRoleButton.addActionListener(e -> showEditRoleDialog(roleList, roleListModel, roleMap));
            deleteRoleButton.addActionListener(e -> showDeleteRoleDialog(roleList, roleListModel, roleMap));

            // 布局组合
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
            splitPane.setDividerLocation(300);
            splitPane.setResizeWeight(0.3);

            panel.add(splitPane, BorderLayout.CENTER);

        } catch (SQLException e) {
            showError("加载权限数据失败: " + e.getMessage());
            e.printStackTrace();
            panel.add(new JLabel("加载失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        return panel;
    }
    /**
     * 显示编辑角色对话框
     */
    private void showEditRoleDialog(JList<String> roleList, DefaultListModel<String> roleListModel, Map<Long, Role> roleMap) {
        if (roleList.getSelectedValue() == null) {
            showWarning("请先选择要编辑的角色!");
            return;
        }

        String selectedRole = roleList.getSelectedValue();
        Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
        Role role = roleMap.get(roleId);

        if (role == null) {
            showError("未找到角色信息!");
            return;
        }

        JDialog dialog = new JDialog(mainFrame, "编辑角色", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField(role.getRoleName());
        JTextArea descArea = new JTextArea(role.getDescription() != null ? role.getDescription() : "", 3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        formPanel.add(new JLabel("角色名称:*"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("角色描述:"));
        formPanel.add(new JScrollPane(descArea));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = createPrimaryButton("保存");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String roleName = nameField.getText().trim();
            String description = descArea.getText().trim();

            if (roleName.isEmpty()) {
                showWarning("角色名称不能为空!");
                return;
            }

            try {
                // 检查角色名称是否已存在（排除当前角色）
                if (isRoleNameExists(roleName, roleId)) {
                    showError("角色名称已存在!");
                    return;
                }

                // 更新角色信息
                role.setRoleName(roleName);
                role.setDescription(description);

                boolean success = updateRole(role);
                if (success) {
                    showInfo("角色信息更新成功!");

                    // 更新列表显示
                    int selectedIndex = roleList.getSelectedIndex();
                    roleListModel.set(selectedIndex, role.getRoleId() + " - " + role.getRoleName());
                    roleMap.put(roleId, role);

                    dialog.dispose();

                    // 记录操作日志
                    recordSystemChange("编辑角色",
                            "用户 " + currentUser.getFullName() + " 编辑了角色: " + roleName);
                } else {
                    showError("更新失败!");
                }
            } catch (SQLException ex) {
                showError("更新失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    /**
     * 显示删除角色对话框
     */
    private void showDeleteRoleDialog(JList<String> roleList, DefaultListModel<String> roleListModel, Map<Long, Role> roleMap) {
        if (roleList.getSelectedValue() == null) {
            showWarning("请先选择要删除的角色!");
            return;
        }

        String selectedRole = roleList.getSelectedValue();
        Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
        String roleName = selectedRole.split(" - ")[1];
        Role role = roleMap.get(roleId);

        if (role == null) {
            showError("未找到角色信息!");
            return;
        }

        // 检查是否有用户使用该角色
        try {
            if (hasUsersWithRole(roleId)) {
                showError("该角色已被用户使用，无法删除!\n请先修改相关用户的角色再尝试删除。");
                return;
            }
        } catch (SQLException ex) {
            showError("检查角色使用情况失败: " + ex.getMessage());
            return;
        }

        // 显示确认对话框
        JPanel messagePanel = new JPanel(new BorderLayout(10, 10));
        JLabel warningLabel = new JLabel("⚠️ 确定要删除以下角色吗？此操作不可恢复！", JLabel.CENTER);
        warningLabel.setForeground(Color.RED);
        warningLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

        JPanel detailPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        detailPanel.setBorder(BorderFactory.createTitledBorder("角色详情"));
        detailPanel.add(new JLabel("角色ID: " + roleId));
        detailPanel.add(new JLabel("角色名称: " + roleName));
        detailPanel.add(new JLabel("角色描述: " + (role.getDescription() != null ? role.getDescription() : "无")));

        messagePanel.add(warningLabel, BorderLayout.NORTH);
        messagePanel.add(detailPanel, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(mainFrame,
                messagePanel,
                "确认删除角色",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                boolean success = deleteRole(roleId);
                if (success) {
                    showInfo("角色删除成功!");

                    // 从列表中移除
                    int selectedIndex = roleList.getSelectedIndex();
                    roleListModel.remove(selectedIndex);
                    roleMap.remove(roleId);

                    // 记录操作日志
                    recordSystemChange("删除角色",
                            "用户 " + currentUser.getFullName() + " 删除了角色: " + roleName);
                } else {
                    showError("删除失败!");
                }
            } catch (SQLException ex) {
                showError("删除失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    /**
     * 检查角色名称是否已存在
     */
    private boolean isRoleNameExists(String roleName, Long excludeRoleId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Role WHERE role_name = ?";
        if (excludeRoleId != null) {
            sql += " AND role_id != ?";
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, roleName);
            if (excludeRoleId != null) {
                pstmt.setLong(2, excludeRoleId);
            }

            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * 检查是否有用户使用该角色
     */
    private boolean hasUsersWithRole(Long roleId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM UserRole WHERE role_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, roleId);
            ResultSet rs = pstmt.executeQuery();

            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * 更新角色信息
     */
    private boolean updateRole(Role role) throws SQLException {
        String sql = "UPDATE Role SET role_name = ?, description = ? WHERE role_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, role.getRoleName());
            pstmt.setString(2, role.getDescription());
            pstmt.setLong(3, role.getRoleId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * 删除角色
     */
    private boolean deleteRole(Long roleId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            // 1. 先删除角色权限关联
            String deleteRolePermSql = "DELETE FROM RolePermission WHERE role_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteRolePermSql)) {
                pstmt.setLong(1, roleId);
                pstmt.executeUpdate();
            }

            // 2. 删除角色数据范围关联
            String deleteRoleScopeSql = "DELETE FROM RoleDataScope WHERE role_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteRoleScopeSql)) {
                pstmt.setLong(1, roleId);
                pstmt.executeUpdate();
            }

            // 3. 删除角色约束
            String deleteConstraintSql = "DELETE FROM RoleConstraint WHERE role_id = ? OR related_role_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteConstraintSql)) {
                pstmt.setLong(1, roleId);
                pstmt.setLong(2, roleId);
                pstmt.executeUpdate();
            }

            // 4. 删除角色继承关系
            String deleteInheritanceSql = "DELETE FROM RoleInheritance WHERE parent_role_id = ? OR child_role_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteInheritanceSql)) {
                pstmt.setLong(1, roleId);
                pstmt.setLong(2, roleId);
                pstmt.executeUpdate();
            }

            // 5. 最后删除角色
            String deleteRoleSql = "DELETE FROM Role WHERE role_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteRoleSql)) {
                pstmt.setLong(1, roleId);
                int affectedRows = pstmt.executeUpdate();

                if (affectedRows > 0) {
                    conn.commit();
                    System.out.println("✅ 角色删除成功，角色ID: " + roleId);
                    return true;
                } else {
                    conn.rollback();
                    System.out.println("❌ 角色删除失败，未找到角色ID: " + roleId);
                    return false;
                }
            }

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("回滚事务失败: " + ex.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("关闭连接失败: " + e.getMessage());
                }
            }
        }
    }

    /**
     * 创建新角色
     */
    private boolean createRole(String roleName, String description) throws SQLException {
        String sql = "INSERT INTO Role (role_name, description) VALUES (?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, roleName);
            pstmt.setString(2, description);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("创建角色失败");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long roleId = generatedKeys.getLong(1);
                    System.out.println("✅ 角色创建成功，角色ID: " + roleId);
                    return true;
                } else {
                    throw new SQLException("创建角色失败，未获取到ID");
                }
            }
        }
    }

    // 还需要添加其他辅助方法
    /**
     * 创建数据范围管理面板
     */
    private JPanel createDataScopePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        try {
            List<Role> roles = userDAO.getAllRoles();
            List<DataScope> dataScopes = userDAO.getAllDataScopes();
            String[] modules = {"USER", "REQUIREMENT", "PROJECT", "SYSTEM"};

            // 主表格：显示各角色在不同模块的数据范围
            String[] columnNames = new String[modules.length + 1];
            columnNames[0] = "角色";
            for (int i = 0; i < modules.length; i++) {
                columnNames[i + 1] = modules[i];
            }

            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column > 0; // 只有数据范围列可编辑
                }
            };

            // 填充数据
            for (Role role : roles) {
                Object[] rowData = new Object[modules.length + 1];
                rowData[0] = role.getRoleName();

                for (int i = 0; i < modules.length; i++) {
                    DataScope scope = userDAO.getRoleDataScope(role.getRoleId(), modules[i]);
                    rowData[i + 1] = scope != null ? scope.getScopeName() : "未设置";
                }
                model.addRow(rowData);
            }

            JTable dataScopeTable = new JTable(model);

            // 设置单元格编辑器为下拉框
            for (int i = 1; i < columnNames.length; i++) {
                dataScopeTable.getColumnModel().getColumn(i).setCellEditor(new DefaultCellEditor(
                        new JComboBox<>(dataScopes.toArray(new DataScope[0]))
                ));
            }

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton saveButton = createPrimaryButton("保存数据范围");
            JButton refreshButton = createSecondaryButton("刷新");

            saveButton.addActionListener(e -> {
                try {
                    boolean allSuccess = true;
                    for (int row = 0; row < model.getRowCount(); row++) {
                        String roleName = (String) model.getValueAt(row, 0);
                        Long roleId = getRoleIdByName(roleName, roles);

                        for (int col = 1; col < columnNames.length; col++) {
                            DataScope selectedScope = (DataScope) model.getValueAt(row, col);
                            String moduleName = modules[col - 1];

                            if (selectedScope != null) {
                                boolean success = userDAO.updateRoleDataScope(roleId, moduleName, selectedScope.getScopeId());
                                if (!success) {
                                    allSuccess = false;
                                }
                            }
                        }
                    }

                    if (allSuccess) {
                        showInfo("数据范围设置已保存!");
                        recordSystemChange("数据范围管理",
                                "用户 " + currentUser.getFullName() + " 更新了数据范围设置");
                    } else {
                        showError("部分设置保存失败!");
                    }
                } catch (SQLException ex) {
                    showError("保存失败: " + ex.getMessage());
                }
            });

            refreshButton.addActionListener(e -> {
                // 重新加载数据
                // 这里可以重新创建面板或刷新表格数据
            });

            toolbar.add(saveButton);
            toolbar.add(refreshButton);

            panel.add(toolbar, BorderLayout.NORTH);
            panel.add(new JScrollPane(dataScopeTable), BorderLayout.CENTER);

            // 添加说明面板
            JPanel infoPanel = new JPanel(new BorderLayout());
            infoPanel.setBorder(BorderFactory.createTitledBorder("数据范围说明"));
            JTextArea infoArea = new JTextArea(
                    "• 全部数据(ALL): 可以访问所有数据\n" +
                            "• 部门数据(DEPARTMENT): 只能访问本部门数据\n" +
                            "• 个人数据(SELF): 只能访问自己的数据\n" +
                            "• 项目数据(PROJECT): 只能访问相关项目数据"
            );
            infoArea.setEditable(false);
            infoArea.setBackground(panel.getBackground());
            infoPanel.add(new JScrollPane(infoArea), BorderLayout.CENTER);

            panel.add(infoPanel, BorderLayout.SOUTH);

        } catch (SQLException e) {
            showError("加载数据范围失败: " + e.getMessage());
            panel.add(new JLabel("加载失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        return panel;
    }
    /**
     * 创建角色约束管理面板
     */
    private JPanel createRoleConstraintPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        try {
            List<RoleConstraint> constraints = userDAO.getAllRoleConstraints();
            List<Role> roles = userDAO.getAllRoles();

            // 约束表格
            String[] columnNames = {"约束ID", "约束类型", "角色", "相关角色", "最大数量", "开始时间", "结束时间", "描述", "操作"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 8; // 只有操作列可编辑
                }
            };

            for (RoleConstraint constraint : constraints) {
                model.addRow(new Object[]{
                        constraint.getConstraintId(),
                        constraint.getConstraintType(),
                        constraint.getRoleName(),
                        constraint.getRelatedRoleName(),
                        constraint.getMaxCount(),
                        constraint.getStartTime(),
                        constraint.getEndTime(),
                        constraint.getDescription(),
                        "删除"
                });
            }

            JTable constraintTable = new JTable(model);

            // 添加删除按钮的事件处理
            constraintTable.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    int row = constraintTable.rowAtPoint(evt.getPoint());
                    int col = constraintTable.columnAtPoint(evt.getPoint());
                    if (row >= 0 && col == 8) {
                        Long constraintId = (Long) constraintTable.getValueAt(row, 0);
                        deleteRoleConstraint(constraintId, constraintTable, model);
                    }
                }
            });

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = createPrimaryButton("添加约束");
            JButton refreshButton = createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddConstraintDialog(roles, constraintTable, model));
            refreshButton.addActionListener(e -> refreshConstraintTable(model));

            toolbar.add(addButton);
            toolbar.add(refreshButton);

            panel.add(toolbar, BorderLayout.NORTH);
            panel.add(new JScrollPane(constraintTable), BorderLayout.CENTER);

            // 添加说明面板
            JPanel infoPanel = new JPanel(new BorderLayout());
            infoPanel.setBorder(BorderFactory.createTitledBorder("约束类型说明"));
            JTextArea infoArea = new JTextArea(
                    "• 互斥约束(MUTUAL_EXCLUSION): 用户不能同时拥有这两个角色\n" +
                            "• 基数约束(CARDINALITY): 限制角色的最大用户数量\n" +
                            "• 时间约束(TEMPORAL): 限制角色在特定时间段内有效"
            );
            infoArea.setEditable(false);
            infoArea.setBackground(panel.getBackground());
            infoPanel.add(new JScrollPane(infoArea), BorderLayout.CENTER);

            panel.add(infoPanel, BorderLayout.SOUTH);

        } catch (SQLException e) {
            showError("加载角色约束失败: " + e.getMessage());
            panel.add(new JLabel("加载失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        return panel;
    }

    /**
     * 创建角色继承管理面板
     */
    private JPanel createRoleInheritancePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        try {
            List<RoleInheritance> inheritances = userDAO.getAllRoleInheritances();
            List<Role> roles = userDAO.getAllRoles();

            // 继承关系表格
            String[] columnNames = {"继承ID", "父角色", "子角色", "操作"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 3; // 只有操作列可编辑
                }
            };

            for (RoleInheritance inheritance : inheritances) {
                model.addRow(new Object[]{
                        inheritance.getInheritanceId(),
                        inheritance.getParentRoleName(),
                        inheritance.getChildRoleName(),
                        "删除"
                });
            }

            JTable inheritanceTable = new JTable(model);

            // 添加删除按钮的事件处理
            inheritanceTable.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    int row = inheritanceTable.rowAtPoint(evt.getPoint());
                    int col = inheritanceTable.columnAtPoint(evt.getPoint());
                    if (row >= 0 && col == 3) {
                        Long inheritanceId = (Long) inheritanceTable.getValueAt(row, 0);
                        deleteRoleInheritance(inheritanceId, inheritanceTable, model);
                    }
                }
            });

            // 工具栏和表单
            JPanel topPanel = new JPanel(new BorderLayout());

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = createPrimaryButton("添加继承关系");
            JButton refreshButton = createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddInheritanceDialog(roles, inheritanceTable, model));
            refreshButton.addActionListener(e -> refreshInheritanceTable(model));

            toolbar.add(addButton);
            toolbar.add(refreshButton);
            topPanel.add(toolbar, BorderLayout.NORTH);

            panel.add(topPanel, BorderLayout.NORTH);
            panel.add(new JScrollPane(inheritanceTable), BorderLayout.CENTER);

            // 添加说明面板
            JPanel infoPanel = new JPanel(new BorderLayout());
            infoPanel.setBorder(BorderFactory.createTitledBorder("角色继承说明"));
            JTextArea infoArea = new JTextArea(
                    "角色继承允许子角色自动获得父角色的所有权限。\n" +
                            "例如：系统管理员角色可以继承需求管理人员角色，\n" +
                            "这样系统管理员就自动拥有需求管理人员的所有权限。"
            );
            infoArea.setEditable(false);
            infoArea.setBackground(panel.getBackground());
            infoPanel.add(new JScrollPane(infoArea), BorderLayout.CENTER);

            panel.add(infoPanel, BorderLayout.SOUTH);

        } catch (SQLException e) {
            showError("加载角色继承失败: " + e.getMessage());
            panel.add(new JLabel("加载失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        return panel;
    }
    /**
     * 创建权限分配统计面板
     */
//    private JPanel createPermissionStatsPanel() {
//        JPanel panel = new JPanel(new BorderLayout());
//
//        try {
//            // 获取统计数据
//            List<Role> roles = userDAO.getAllRoles();
//            List<Permission> allPermissions = userDAO.getAllPermissions();
//
//            // 创建统计面板
//            JPanel statsPanel = new JPanel(new GridLayout(0, 1, 10, 10));
//            statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//
//            // 总体统计
//            JPanel overallStats = new JPanel(new GridLayout(0, 2, 5, 5));
//            overallStats.setBorder(BorderFactory.createTitledBorder("总体统计"));
//
//            int totalUsers = userDAO.getAllUsers().size();
//            int totalRoles = roles.size();
//            int totalPermissions = allPermissions.size();
//
//            overallStats.add(new JLabel("总用户数:"));
//            overallStats.add(new JLabel(String.valueOf(totalUsers)));
//            overallStats.add(new JLabel("总角色数:"));
//            overallStats.add(new JLabel(String.valueOf(totalRoles)));
//            overallStats.add(new JLabel("总权限数:"));
//            overallStats.add(new JLabel(String.valueOf(totalPermissions)));
//
//            statsPanel.add(overallStats);
//
//            // 角色权限统计
//            JPanel roleStatsPanel = new JPanel(new BorderLayout());
//            roleStatsPanel.setBorder(BorderFactory.createTitledBorder("角色权限统计"));
//
//            String[] roleColumns = {"角色", "用户数", "权限数", "数据范围"};
//            DefaultTableModel roleModel = new DefaultTableModel(roleColumns, 0);
//
//            for (Role role : roles) {
//                try {
//                    int userCount = getUserCountByRole(role.getRoleId());
//                    Map<String, Integer> permStats = userDAO.getRolePermissionStats(role.getRoleId());
//                    int permCount = permStats.getOrDefault("total", 0);
//
//                    // 获取数据范围信息
//                    String dataScopeInfo = getRoleDataScopeInfo(role.getRoleId());
//
//                    roleModel.addRow(new Object[]{
//                            role.getRoleName(),
//                            userCount,
//                            permCount,
//                            dataScopeInfo
//                    });
//                } catch (SQLException e) {
//                    e.printStackTrace();
//                }
//            }
//
//            JTable roleStatsTable = new JTable(roleModel);
//            roleStatsPanel.add(new JScrollPane(roleStatsTable), BorderLayout.CENTER);
//
//            statsPanel.add(roleStatsPanel);
//
//            // 权限分布统计
//            JPanel permStatsPanel = new JPanel(new BorderLayout());
//            permStatsPanel.setBorder(BorderFactory.createTitledBorder("权限模块分布"));
//
//            // 按模块统计权限
//            Map<String, Integer> moduleStats = new HashMap<>();
//            for (Permission perm : allPermissions) {
//                String module = perm.getModuleName();
//                moduleStats.put(module, moduleStats.getOrDefault(module, 0) + 1);
//            }
//
//            String[] permColumns = {"模块", "权限数量"};
//            DefaultTableModel permModel = new DefaultTableModel(permColumns, 0);
//
//            for (Map.Entry<String, Integer> entry : moduleStats.entrySet()) {
//                permModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
//            }
//
//            JTable permStatsTable = new JTable(permModel);
//            permStatsPanel.add(new JScrollPane(permStatsTable), BorderLayout.CENTER);
//
//            statsPanel.add(permStatsPanel);
//
//            panel.add(new JScrollPane(statsPanel), BorderLayout.CENTER);
//
//        } catch (SQLException e) {
//            showError("加载统计数据失败: " + e.getMessage());
//            e.printStackTrace();
//            panel.add(new JLabel("加载数据失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
//        }
//
//        return panel;
//    }
    private JPanel createPermissionStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        try {
            List<Role> roles = userDAO.getAllRoles();
            List<User> users = userDAO.getAllUsers();

            // 统计信息面板
            JPanel statsPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            statsPanel.setBorder(BorderFactory.createTitledBorder("系统权限统计"));

            // 基本统计
            statsPanel.add(new JLabel("总角色数量:"));
            statsPanel.add(new JLabel(String.valueOf(roles.size())));

            statsPanel.add(new JLabel("总用户数量:"));
            statsPanel.add(new JLabel(String.valueOf(users.size())));

            statsPanel.add(new JLabel("总权限数量:"));
            List<Permission> allPermissions = userDAO.getAllPermissions();
            statsPanel.add(new JLabel(String.valueOf(allPermissions.size())));

            // 角色权限统计表格
            String[] columnNames = {"角色", "用户数量", "权限数量", "数据范围"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0);

            for (Role role : roles) {
                try {
                    // 获取角色用户数量
                    int userCount = getUserCountByRole(role.getRoleId());

                    // 获取角色权限数量
                    List<Permission> rolePermissions = userDAO.getPermissionsByRole(role.getRoleId());
                    int permCount = rolePermissions.size();

                    // 获取数据范围信息
                    String dataScopeInfo = getDataScopeInfo(role.getRoleId());

                    model.addRow(new Object[]{
                            role.getRoleName(),
                            userCount,
                            permCount,
                            dataScopeInfo
                    });
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }

            JTable statsTable = new JTable(model);

            JPanel centerPanel = new JPanel(new BorderLayout());
            centerPanel.add(statsPanel, BorderLayout.NORTH);
            centerPanel.add(new JScrollPane(statsTable), BorderLayout.CENTER);

            panel.add(centerPanel, BorderLayout.CENTER);

        } catch (SQLException e) {
            showError("加载统计信息失败: " + e.getMessage());
            panel.add(new JLabel("加载失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        return panel;
    }





    private void saveRolePermissions(JList<String> roleList, JTable permissionTable) {
        // 实现保存权限的逻辑
        showInfo("保存权限功能开发中...");
    }

    private void loadRolePermissions(JList<String> roleList, JTable permissionTable) {
        // 实现加载权限的逻辑
        showInfo("加载权限功能开发中...");
    }

    // 创建空的表格方法
//    private JTable createEmptyRequirementTable() {
//        String[] columnNames = {"需求ID", "需求编号", "标题", "类型", "优先级", "状态", "创建人", "负责人", "创建时间"};
//        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
//            @Override
//            public boolean isCellEditable(int row, int column) {
//                return false; // 所有单元格不可编辑
//            }
//        };
//        return new JTable(model);
//    }
    private JTable createEmptyRequirementTable() {
        String[] columnNames = {"需求ID", "需求编号", "标题", "类型", "优先级", "状态", "项目", "创建人", "负责人", "创建时间"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 所有单元格不可编辑
            }
        };
        return new JTable(model);
    }

    //    private JTable createEmptyUserTable() {
//        String[] columnNames = {"用户ID", "用户名", "姓名", "邮箱", "部门", "状态", "创建时间"};
//        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
//            @Override
//            public boolean isCellEditable(int row, int column) {
//                return false;
//            }
//        };
//        return new JTable(model);
//    }
    private JTable createEmptyUserTable() {
        String[] columnNames = {"用户ID", "用户名", "姓名", "邮箱", "部门", "角色", "状态", "创建时间"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        return new JTable(model);
    }

    private JTable createEmptyProjectTable() {
        String[] columnNames = {"项目ID", "项目名称", "描述", "开始日期", "结束日期", "状态"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        return new JTable(model);
    }


    // 刷新表格数据方法
//    private void refreshRequirementTable() {
//        if (requirementTable == null) {
//            System.err.println("requirementTable 为 null，无法刷新");
//            return;
//        }
//
//        DefaultTableModel model = (DefaultTableModel) requirementTable.getModel();
//        model.setRowCount(0);
//
//        try {
//            List<Requirement> requirements;
//
//            if (currentUser.getRole().getRoleName().equals("需求开发人员")) {
//                // 需求开发人员：只显示审核通过且负责人是自己的需求
//                requirements = requirementDAO.getConfirmedRequirementsByAssignee(currentUser.getUserId());
//                System.out.println("✅ 需求开发人员视图 - 显示 " + requirements.size() + " 条已确认的需求");
//            } else {
//                // 系统管理员和需求管理人员：显示所有需求
//                requirements = requirementDAO.getAllRequirements();
//                System.out.println("✅ 管理员视图 - 显示所有 " + requirements.size() + " 条需求");
//            }
//
//            for (Requirement req : requirements) {
//                model.addRow(new Object[]{
//                        req.getReqId(),
//                        req.getReqCode(),
//                        req.getTitle(),
//                        req.getType().toString(),
//                        req.getPriority().toString(),
//                        req.getStatus().toString(),
//                        getUserName(req.getCreatedBy()),
//                        req.getAssignedTo() != null ? getUserName(req.getAssignedTo()) : "未分配",
//                        req.getCreatedAt().toString().substring(0, 16) // 简化时间显示
//                });
//            }
//        } catch (SQLException e) {
//            showError("加载需求数据失败: " + e.getMessage());
//        }
//    }

//    private void refreshRequirementTable() {
//        if (requirementTable == null) {
//            System.err.println("requirementTable 为 null，无法刷新");
//            return;
//        }
//
//        DefaultTableModel model = (DefaultTableModel) requirementTable.getModel();
//        model.setRowCount(0);
//
//        try {
//            List<Requirement> requirements;
//
//            if (currentUser.getRole().getRoleName().equals("需求开发人员")) {
//                // 需求开发人员：只显示审核通过且负责人是自己的需求
//                requirements = requirementDAO.getConfirmedRequirementsByAssignee(currentUser.getUserId());
//                System.out.println("✅ 需求开发人员视图 - 显示 " + requirements.size() + " 条已确认的需求");
//            } else {
//                // 系统管理员和需求管理人员：显示所有需求
//                requirements = requirementDAO.getAllRequirements();
//                System.out.println("✅ 管理员视图 - 显示所有 " + requirements.size() + " 条需求");
//            }
//
//            for (Requirement req : requirements) {
//                // 获取项目名称
//                String projectName = "未知项目";
//                try {
//                    Project project = projectDAO.getProjectById(req.getProjectId());
//                    if (project != null) {
//                        projectName = project.getName();
//                    }
//                } catch (SQLException e) {
//                    System.err.println("获取项目信息失败: " + e.getMessage());
//                }
//
//                model.addRow(new Object[]{
//                        req.getReqId(),
//                        req.getReqCode(),
//                        req.getTitle(),
//                        req.getType().toString(),
//                        req.getPriority().toString(),
//                        req.getStatus().toString(),
//                        projectName, // 新增项目列
//                        getUserName(req.getCreatedBy()),
//                        req.getAssignedTo() != null ? getUserName(req.getAssignedTo()) : "未分配",
//                        req.getCreatedAt().toString().substring(0, 16) // 简化时间显示
//                });
//            }
//        } catch (SQLException e) {
//            showError("加载需求数据失败: " + e.getMessage());
//        }
//    }

//private void refreshRequirementTable() {
//    if (requirementTable == null) {
//        System.err.println("requirementTable 为 null，无法刷新");
//        return;
//    }
//
//    DefaultTableModel model = (DefaultTableModel) requirementTable.getModel();
//    model.setRowCount(0);
//
//    try {
//        List<Requirement> requirements;
//
//        if (currentUser.getRole().getRoleName().equals("需求开发人员")) {
//            // 需求开发人员：只显示审核通过且负责人是自己的需求
//            requirements = requirementDAO.getConfirmedRequirementsByAssignee(currentUser.getUserId());
//            System.out.println("✅ 需求开发人员视图 - 显示 " + requirements.size() + " 条已确认的需求");
//        } else {
//            // 系统管理员和需求管理人员：显示所有需求
//            requirements = requirementDAO.getAllRequirements();
//            System.out.println("✅ 管理员视图 - 显示所有 " + requirements.size() + " 条需求");
//        }
//
//        // 批量获取项目信息
//        Map<Long, String> projectMap = requirementDAO.getProjectNamesForRequirements(requirements);
//
//        for (Requirement req : requirements) {
//            // 获取项目名称
//            String projectName = projectMap.getOrDefault(req.getProjectId(), "未知项目");
//
//            model.addRow(new Object[]{
//                    req.getReqId(),
//                    req.getReqCode(),
//                    req.getTitle(),
//                    req.getType().toString(),
//                    req.getPriority().toString(),
//                    req.getStatus().toString(),
//                    projectName, // 项目列
//                    getUserName(req.getCreatedBy()),
//                    req.getAssignedTo() != null ? getUserName(req.getAssignedTo()) : "未分配",
//                    req.getCreatedAt().toString().substring(0, 16)
//            });
//        }
//    } catch (SQLException e) {
//        showError("加载需求数据失败: " + e.getMessage());
//    }
//}

    //确保开发人员只能看到自己的需求
//    private void refreshRequirementTable() {
//        if (requirementTable == null) {
//            System.err.println("requirementTable 为 null，无法刷新");
//            return;
//        }
//
//        DefaultTableModel model = (DefaultTableModel) requirementTable.getModel();
//        model.setRowCount(0);
//
//        try {
//            List<Requirement> requirements;
//
//            if (currentUser.getRole().getRoleName().equals("需求开发人员")) {
//                // 需求开发人员：只显示审核通过且负责人是自己的需求
//                requirements = requirementDAO.getConfirmedRequirementsByAssignee(currentUser.getUserId());
//                System.out.println("✅ 需求开发人员视图 - 显示 " + requirements.size() + " 条已确认的需求");
//            } else {
//                // 系统管理员和需求管理人员：显示所有需求
//                requirements = requirementDAO.getAllRequirements();
//                System.out.println("✅ 管理员视图 - 显示所有 " + requirements.size() + " 条需求");
//            }
//
//            // 批量获取项目、模块、版本信息
//            Map<Long, String> projectMap = requirementDAO.getProjectNamesForRequirements(requirements);
//            Map<Long, String> moduleMap = getModuleNamesForRequirements(requirements);
//            Map<Long, String> versionMap = getVersionNamesForRequirements(requirements);
//
//            for (Requirement req : requirements) {
//                String projectName = projectMap.getOrDefault(req.getProjectId(), "未知项目");
//                String moduleName = moduleMap.getOrDefault(req.getModuleId(), "未分配");
//                String versionName = versionMap.getOrDefault(req.getVersionId(), "未分配");
//
//                model.addRow(new Object[]{
//                        req.getReqId(),
//                        req.getReqCode(),
//                        req.getTitle(),
//                        req.getType().toString(),
//                        req.getPriority().toString(),
//                        req.getStatus().toString(),
//                        projectName,
//                        //moduleName,
//                        //versionName,
//                        getUserName(req.getCreatedBy()),
//                        req.getAssignedTo() != null ? getUserName(req.getAssignedTo()) : "未分配",
//                        req.getCreatedAt().toString().substring(0, 16)
//                });
//            }
//        } catch (SQLException e) {
//            showError("加载需求数据失败: " + e.getMessage());
//        }
//    }
//    private void refreshRequirementTable() {
//        if (requirementTable == null) {
//            System.err.println("requirementTable 为 null，无法刷新");
//            return;
//        }
//
//        DefaultTableModel model = (DefaultTableModel) requirementTable.getModel();
//        model.setRowCount(0);
//
//        try {
//            List<Requirement> requirements;
//
//            if (checkPermission("REQUIREMENT", "READ_ALL")) {
//                // 有读取全部权限
//                requirements = requirementDAO.getAllRequirements();
//                System.out.println("✅ 管理员视图 - 显示所有 " + requirements.size() + " 条需求");
//            } else if (checkPermission("REQUIREMENT", "READ_SELF")) {
//                // 只能读取自己的需求
//                requirements = requirementDAO.getConfirmedRequirementsByAssignee(currentUser.getUserId());
//                System.out.println("✅ 需求开发人员视图 - 显示 " + requirements.size() + " 条已确认的需求");
//            } else {
//                showError("您没有权限查看需求!");
//                return;
//            }
//
//            // 批量获取项目、模块、版本信息
//            Map<Long, String> projectMap = requirementDAO.getProjectNamesForRequirements(requirements);
//            Map<Long, String> moduleMap = getModuleNamesForRequirements(requirements);
//            Map<Long, String> versionMap = getVersionNamesForRequirements(requirements);
//
//            for (Requirement req : requirements) {
//                String projectName = projectMap.getOrDefault(req.getProjectId(), "未知项目");
//                String moduleName = moduleMap.getOrDefault(req.getModuleId(), "未分配");
//                String versionName = versionMap.getOrDefault(req.getVersionId(), "未分配");
//
//                model.addRow(new Object[]{
//                        req.getReqId(),
//                        req.getReqCode(),
//                        req.getTitle(),
//                        req.getType().toString(),
//                        req.getPriority().toString(),
//                        req.getStatus().toString(),
//                        projectName,
//                        //moduleName,
//                        //versionName,
//                        getUserName(req.getCreatedBy()),
//                        req.getAssignedTo() != null ? getUserName(req.getAssignedTo()) : "未分配",
//                        req.getCreatedAt().toString().substring(0, 16)
//                });
//            }
//        } catch (SQLException e) {
//            showError("加载需求数据失败: " + e.getMessage());
//        }
//    }
//    private void refreshRequirementTable() {
//        if (requirementTable == null) {
//            System.err.println("requirementTable 为 null，无法刷新");
//            return;
//        }
//
//        DefaultTableModel model = (DefaultTableModel) requirementTable.getModel();
//        model.setRowCount(0);
//
//        try {
//            List<Requirement> requirements;
//
//            // 使用实际的权限名称进行检查
//            if (checkPermission("REQUIREMENT", "view_requirements")) {
//                // 有查看需求权限的用户显示所有需求
//                requirements = requirementDAO.getAllRequirements();
//                System.out.println("✅ 显示所有 " + requirements.size() + " 条需求");
//            } else {
//                // 没有权限的用户显示空列表或提示
//                showError("您没有权限查看需求!");
//                return;
//            }
//
//            // 批量获取项目、模块、版本信息
//            Map<Long, String> projectMap = requirementDAO.getProjectNamesForRequirements(requirements);
//            Map<Long, String> moduleMap = getModuleNamesForRequirements(requirements);
//            Map<Long, String> versionMap = getVersionNamesForRequirements(requirements);
//
//            for (Requirement req : requirements) {
//                String projectName = projectMap.getOrDefault(req.getProjectId(), "未知项目");
//                String moduleName = moduleMap.getOrDefault(req.getModuleId(), "未分配");
//                String versionName = versionMap.getOrDefault(req.getVersionId(), "未分配");
//
//                model.addRow(new Object[]{
//                        req.getReqId(),
//                        req.getReqCode(),
//                        req.getTitle(),
//                        req.getType().toString(),
//                        req.getPriority().toString(),
//                        req.getStatus().toString(),
//                        projectName,
//                        getUserName(req.getCreatedBy()),
//                        req.getAssignedTo() != null ? getUserName(req.getAssignedTo()) : "未分配",
//                        req.getCreatedAt().toString().substring(0, 16)
//                });
//            }
//        } catch (SQLException e) {
//            showError("加载需求数据失败: " + e.getMessage());
//        }
//    }
    private void refreshRequirementTable() {
        if (requirementTable == null) {
            System.err.println("requirementTable 为 null，无法刷新");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) requirementTable.getModel();
        model.setRowCount(0);

        try {
            List<Requirement> requirements;

            // 使用RBAC权限检查替代角色硬编码
            if (checkPermission("REQUIREMENT", "view_requirements")) {
                // 有查看需求权限，根据数据范围决定显示哪些需求
                String dataScope = rbacService.getDataScope(currentUser.getUserId(), "REQUIREMENT");

                switch (dataScope) {
                    case "ALL":
                        // 可以查看所有需求
                        requirements = requirementDAO.getAllRequirements();
                        System.out.println("✅ 显示所有需求 (" + requirements.size() + " 条)");
                        break;
                    case "DEPARTMENT":
                        // 只能查看本部门的需求
                        requirements = requirementDAO.getRequirementsByUserDepartment(currentUser.getUserId());
                        System.out.println("✅ 显示本部门需求 (" + requirements.size() + " 条)");
                        break;
                    case "SELF":
                        // 只能查看自己的需求
                        requirements = requirementDAO.getRequirementsByUser(currentUser.getUserId());
                        System.out.println("✅ 显示个人需求 (" + requirements.size() + " 条)");
                        break;
                    case "PROJECT":
                        // 只能查看相关项目的需求
                        requirements = requirementDAO.getRequirementsByUserProjects(currentUser.getUserId());
                        System.out.println("✅ 显示项目需求 (" + requirements.size() + " 条)");
                        break;
                    default:
                        // 默认个人数据
                        requirements = requirementDAO.getRequirementsByUser(currentUser.getUserId());
                        System.out.println("✅ 显示默认个人需求 (" + requirements.size() + " 条)");
                }
            } else {
                showError("您没有权限查看需求!");
                return;
            }

            // 批量获取项目信息
            Map<Long, String> projectMap = requirementDAO.getProjectNamesForRequirements(requirements);
            Map<Long, String> moduleMap = getModuleNamesForRequirements(requirements);
            Map<Long, String> versionMap = getVersionNamesForRequirements(requirements);

            for (Requirement req : requirements) {
                String projectName = projectMap.getOrDefault(req.getProjectId(), "未知项目");
                String moduleName = moduleMap.getOrDefault(req.getModuleId(), "未分配");
                String versionName = versionMap.getOrDefault(req.getVersionId(), "未分配");

                model.addRow(new Object[]{
                        req.getReqId(),
                        req.getReqCode(),
                        req.getTitle(),
                        req.getType().toString(),
                        req.getPriority().toString(),
                        req.getStatus().toString(),
                        projectName,
                        getUserName(req.getCreatedBy()),
                        req.getAssignedTo() != null ? getUserName(req.getAssignedTo()) : "未分配",
                        req.getCreatedAt().toString().substring(0, 16)
                });
            }
        } catch (SQLException e) {
            showError("加载需求数据失败: " + e.getMessage());
        }
    }

    //辅助类方法
    /**
     * 批量获取模块名称映射
     */
    private Map<Long, String> getModuleNamesForRequirements(List<Requirement> requirements) throws SQLException {
        Map<Long, String> moduleMap = new HashMap<>();
        if (requirements.isEmpty()) {
            return moduleMap;
        }

        // 收集所有模块ID
        Set<Long> moduleIds = new HashSet<>();
        for (Requirement req : requirements) {
            if (req.getModuleId() != null) {
                moduleIds.add(req.getModuleId());
            }
        }

        if (moduleIds.isEmpty()) {
            return moduleMap;
        }

        try {
            ModuleDAO moduleDAO = new ModuleDAO();
            List<Module> modules = moduleDAO.getAllModules();
            for (Module module : modules) {
                if (moduleIds.contains(module.getModuleId())) {
                    moduleMap.put(module.getModuleId(), module.getName());
                }
            }
        } catch (SQLException e) {
            System.err.println("批量获取模块信息失败: " + e.getMessage());
        }

        return moduleMap;
    }

    /**
     * 批量获取版本名称映射
     */
    private Map<Long, String> getVersionNamesForRequirements(List<Requirement> requirements) throws SQLException {
        Map<Long, String> versionMap = new HashMap<>();
        if (requirements.isEmpty()) {
            return versionMap;
        }

        // 收集所有版本ID
        Set<Long> versionIds = new HashSet<>();
        for (Requirement req : requirements) {
            if (req.getVersionId() != null) {
                versionIds.add(req.getVersionId());
            }
        }

        if (versionIds.isEmpty()) {
            return versionMap;
        }

        try {
            VersionDAO versionDAO = new VersionDAO();
            List<Version> versions = versionDAO.getAllVersions();
            for (Version version : versions) {
                if (versionIds.contains(version.getVersionId())) {
                    versionMap.put(version.getVersionId(), version.getVersionNumber());
                }
            }
        } catch (SQLException e) {
            System.err.println("批量获取版本信息失败: " + e.getMessage());
        }

        return versionMap;
    }

//单表查询
//    private void refreshUserTable() {
//        if (userTable == null) {
//            System.err.println("userTable 为 null，无法刷新");
//            return;
//        }
//
//        DefaultTableModel model = (DefaultTableModel) userTable.getModel();
//        model.setRowCount(0);
//
//        try {
//            List<User> users = userDAO.getAllUsers();
//            for (User user : users) {
//                model.addRow(new Object[]{
//                        user.getUserId(),
//                        user.getUsername(),
//                        user.getFullName(),
//                        user.getEmail(),
//                        user.getDepartment(),
//                        user.getStatus().toString(),
//                        user.getCreatedAt().toString().substring(0, 16)
//                });
//            }
//            System.out.println("✅ 刷新用户表格，共 " + users.size() + " 条记录");
//        } catch (SQLException e) {
//            showError("加载用户数据失败: " + e.getMessage());
//        }
//    }

    //联表查询
//    private void refreshUserTable() {
//        if (userTable == null) {
//            System.err.println("userTable 为 null，无法刷新");
//            return;
//        }
//
//        DefaultTableModel model = (DefaultTableModel) userTable.getModel();
//        model.setRowCount(0);
//
//        try {
//            List<User> users = userDAO.getAllUsers();
//
//            // 批量获取用户角色信息
//            Map<Long, String> userRoleMap = new HashMap<>();
//            for (User user : users) {
//                try {
//                    Role role = userDAO.getUserRole(user.getUserId());
//                    if (role != null) {
//                        userRoleMap.put(user.getUserId(), role.getRoleName());
//                    } else {
//                        userRoleMap.put(user.getUserId(), "未分配角色");
//                    }
//                } catch (SQLException e) {
//                    userRoleMap.put(user.getUserId(), "查询失败");
//                    System.err.println("获取用户 " + user.getUsername() + " 角色失败: " + e.getMessage());
//                }
//            }
//
//            for (User user : users) {
//                String roleName = userRoleMap.getOrDefault(user.getUserId(), "未知角色");
//
//                model.addRow(new Object[]{
//                        user.getUserId(),
//                        user.getUsername(),
//                        user.getFullName(),
//                        user.getEmail(),
//                        user.getDepartment(),
//                        roleName, // 新增角色列
//                        user.getStatus().toString(),
//                        user.getCreatedAt().toString().substring(0, 16)
//                });
//            }
//            System.out.println("✅ 刷新用户表格，共 " + users.size() + " 条记录");
//        } catch (SQLException e) {
//            showError("加载用户数据失败: " + e.getMessage());
//        }
//    }

    //下面的更好，使用了批量查询
    private void refreshUserTable() {
        if (userTable == null) {
            System.err.println("userTable 为 null，无法刷新");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) userTable.getModel();
        model.setRowCount(0);

        try {
            List<User> users = userDAO.getAllUsers();

            // 使用批量查询获取用户角色信息
            Map<Long, String> userRoleMap = userDAO.getUserRolesForUsers(users);

            for (User user : users) {
                String roleName = userRoleMap.getOrDefault(user.getUserId(), "未知角色");

                model.addRow(new Object[]{
                        user.getUserId(),
                        user.getUsername(),
                        user.getFullName(),
                        user.getEmail(),
                        user.getDepartment(),
                        roleName, // 角色列
                        user.getStatus().toString(),
                        user.getCreatedAt().toString().substring(0, 16)
                });
            }
            System.out.println("✅ 刷新用户表格，共 " + users.size() + " 条记录，包含角色信息");
        } catch (SQLException e) {
            showError("加载用户数据失败: " + e.getMessage());
        }
    }

    private void refreshProjectTable() {
        if (projectTable == null) {
            System.err.println("projectTable 为 null，无法刷新");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) projectTable.getModel();
        model.setRowCount(0);

        try {
            List<Project> projects = projectDAO.getAllProjects();
            for (Project project : projects) {
                String description = project.getDescription();
                String shortDesc = description != null ?
                        (description.length() > 30 ? description.substring(0, 30) + "..." : description) : "";

                model.addRow(new Object[]{
                        project.getProjectId(),
                        project.getName(),
                        shortDesc,
                        project.getStartDate(),
                        project.getEndDate() != null ? project.getEndDate() : "未设置",
                        project.getStatus().toString()
                });
            }
            System.out.println("✅ 刷新项目表格，共 " + projects.size() + " 条记录");
        } catch (SQLException e) {
            showError("加载项目数据失败: " + e.getMessage());
        }
    }

    // 对话框方法 - 需求相关（需求开发人员无法访问这些功能）
//    private void showAddRequirementDialog() {
//        if (!canManageRequirements) {
//            showError("您没有权限创建需求!");
//            return;
//        }
//
//        JComboBox<String> projectCombo = new JComboBox<>();
//        try {
//            List<Project> projects = projectDAO.getAllProjects();
//            if (projects.isEmpty())
//            {
//                showError("请先建立项目！");
//                return;
//            }
//            for (Project project : projects) {
//                projectCombo.addItem(project.getProjectId() + " - " + project.getName());
//            }
//            projectCombo.setSelectedIndex(0);
//
//        }catch (SQLException e) {
//            showError("加载项目列表失败: " + e.getMessage());
//            return;
//        }
//
//        JDialog dialog = new JDialog(mainFrame, "新建需求", true);
//        dialog.setSize(500, 400);
//        dialog.setLocationRelativeTo(mainFrame);
//        dialog.setLayout(new BorderLayout());
//
//        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
//        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//
//        JTextField reqCodeField = new JTextField();
//        JTextField titleField = new JTextField();
//        JTextArea descArea = new JTextArea(3, 20);
//        JComboBox<Requirement.ReqType> typeCombo = new JComboBox<>(Requirement.ReqType.values());
//        JComboBox<Requirement.Priority> priorityCombo = new JComboBox<>(Requirement.Priority.values());
//        JComboBox<Requirement.Severity> severityCombo = new JComboBox<>(Requirement.Severity.values());
//
//        formPanel.add(new JLabel("项目名称:*"));
//        formPanel.add(projectCombo);
//        formPanel.add(new JLabel("需求编号:*"));
//        formPanel.add(reqCodeField);
//        formPanel.add(new JLabel("标题:*"));
//        formPanel.add(titleField);
//        formPanel.add(new JLabel("描述:"));
//        formPanel.add(new JScrollPane(descArea));
//        formPanel.add(new JLabel("类型:"));
//        formPanel.add(typeCombo);
//        formPanel.add(new JLabel("优先级:"));
//        formPanel.add(priorityCombo);
//        formPanel.add(new JLabel("严重程度:"));
//        formPanel.add(severityCombo);
//
//        JPanel buttonPanel = new JPanel();
//        JButton saveButton = createPrimaryButton("保存");
//        JButton cancelButton = createSecondaryButton("取消");
//
//        saveButton.addActionListener(e -> {
//            if (reqCodeField.getText().trim().isEmpty() || titleField.getText().trim().isEmpty()) {
//                showWarning("需求编号和标题不能为空!");
//                return;
//            }
//
//            try {
//                Requirement req = new Requirement(
//                        reqCodeField.getText().trim(),
//                        titleField.getText().trim(),
//                        descArea.getText().trim(),
//                        currentUser.getUserId(),
//                        Long.parseLong(projectCombo.getSelectedItem().toString().split("-")[0].trim())
//                );
//                req.setType((Requirement.ReqType) typeCombo.getSelectedItem());
//                req.setPriority((Requirement.Priority) priorityCombo.getSelectedItem());
//                req.setSeverity((Requirement.Severity) severityCombo.getSelectedItem());
//
//                Long reqId = requirementDAO.createRequirement(req);
//                showInfo("需求创建成功! ID: " + reqId);
//                dialog.dispose();
//                refreshRequirementTable();
//            } catch (SQLException ex) {
//                showError("创建失败: " + ex.getMessage());
//            }
//        });
//
//        cancelButton.addActionListener(e -> dialog.dispose());
//
//        buttonPanel.add(saveButton);
//        buttonPanel.add(cancelButton);
//
//        dialog.add(formPanel, BorderLayout.CENTER);
//        dialog.add(buttonPanel, BorderLayout.SOUTH);
//        dialog.setVisible(true);
//    }
    private void showAddRequirementDialog() {
        // 使用RBAC权限检查
        if (!checkPermission("REQUIREMENT", "create_requirement")) {
            showError("您没有权限创建需求!");
            return;
        }

        JComboBox<String> projectCombo = new JComboBox<>();
        try {
            List<Project> projects = projectDAO.getAllProjects();
            if (projects.isEmpty()) {
                showError("请先建立项目！");
                return;
            }
            for (Project project : projects) {
                projectCombo.addItem(project.getProjectId() + " - " + project.getName());
            }
            projectCombo.setSelectedIndex(0);

        } catch (SQLException e) {
            showError("加载项目列表失败: " + e.getMessage());
            return;
        }

        JDialog dialog = new JDialog(mainFrame, "新建需求", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField reqCodeField = new JTextField();
        JTextField titleField = new JTextField();
        JTextArea descArea = new JTextArea(3, 20);
        JComboBox<Requirement.ReqType> typeCombo = new JComboBox<>(Requirement.ReqType.values());
        JComboBox<Requirement.Priority> priorityCombo = new JComboBox<>(Requirement.Priority.values());
        JComboBox<Requirement.Severity> severityCombo = new JComboBox<>(Requirement.Severity.values());

        formPanel.add(new JLabel("项目名称:*"));
        formPanel.add(projectCombo);
        formPanel.add(new JLabel("需求编号:*"));
        formPanel.add(reqCodeField);
        formPanel.add(new JLabel("标题:*"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("描述:"));
        formPanel.add(new JScrollPane(descArea));
        formPanel.add(new JLabel("类型:"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("优先级:"));
        formPanel.add(priorityCombo);
        formPanel.add(new JLabel("严重程度:"));
        formPanel.add(severityCombo);

        JPanel buttonPanel = new JPanel();
        JButton saveButton = createPrimaryButton("保存");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            if (reqCodeField.getText().trim().isEmpty() || titleField.getText().trim().isEmpty()) {
                showWarning("需求编号和标题不能为空!");
                return;
            }

            try {
                Requirement req = new Requirement(
                        reqCodeField.getText().trim(),
                        titleField.getText().trim(),
                        descArea.getText().trim(),
                        currentUser.getUserId(),
                        Long.parseLong(projectCombo.getSelectedItem().toString().split("-")[0].trim())
                );
                req.setType((Requirement.ReqType) typeCombo.getSelectedItem());
                req.setPriority((Requirement.Priority) priorityCombo.getSelectedItem());
                req.setSeverity((Requirement.Severity) severityCombo.getSelectedItem());

                Long reqId = requirementDAO.createRequirement(req);
                showInfo("需求创建成功! ID: " + reqId);
                dialog.dispose();
                refreshRequirementTable();
            } catch (SQLException ex) {
                showError("创建失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);

    }

    //    private void showEditRequirementDialog() {
//        if (!canManageRequirements) {
//            showError("您没有权限编辑需求!");
//            return;
//        }
//
//        int selectedRow = requirementTable.getSelectedRow();
//        if (selectedRow == -1) {
//            showWarning("请先选择要编辑的需求!");
//            return;
//        }
//
//        Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//
//        try {
//            // 从数据库获取需求详情
//            Requirement requirement = requirementDAO.getRequirementById(reqId);
//            if (requirement == null) {
//                showError("未找到需求信息!");
//                return;
//            }
//
//            // 创建编辑对话框
//            JDialog dialog = new JDialog(mainFrame, "编辑需求 - " + requirement.getReqCode(), true);
//            dialog.setSize(600, 500);
//            dialog.setLocationRelativeTo(mainFrame);
//            dialog.setLayout(new BorderLayout());
//
//            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
//            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//
//            // 基本信息字段
//            JTextField reqCodeField = new JTextField(requirement.getReqCode());
//            JTextField titleField = new JTextField(requirement.getTitle());
//            JTextArea descArea = new JTextArea(requirement.getDescription(), 4, 30);
//            descArea.setLineWrap(true);
//            descArea.setWrapStyleWord(true);
//
//            // 枚举类型选择框
//            JComboBox<Requirement.ReqType> typeCombo = new JComboBox<>(Requirement.ReqType.values());
//            typeCombo.setSelectedItem(requirement.getType());
//
//            JComboBox<Requirement.Priority> priorityCombo = new JComboBox<>(Requirement.Priority.values());
//            priorityCombo.setSelectedItem(requirement.getPriority());
//
//            JComboBox<Requirement.Severity> severityCombo = new JComboBox<>(Requirement.Severity.values());
//            severityCombo.setSelectedItem(requirement.getSeverity());
//
//            // 状态选择框 - 根据用户角色决定是否可编辑
//            JComboBox<Requirement.ReqStatus> statusCombo = new JComboBox<>(Requirement.ReqStatus.values());
//            boolean canEditStatus = canConfirmRequirements; // 只有系统管理员可以编辑状态
//
//            if (canEditStatus) {
//                // 系统管理员可以编辑所有状态
//                statusCombo.setSelectedItem(requirement.getStatus());
//            } else {
//                // 需求管理人员编辑需求时，状态自动变为IN_DEV，且不可编辑
//                statusCombo.setSelectedItem(Requirement.ReqStatus.IN_DEV);
//                statusCombo.setEnabled(false);
//            }
//
//            // 负责人选择框
//            JComboBox<String> assignedToCombo = new JComboBox<>();
//            assignedToCombo.addItem("未分配"); // 默认选项
//            try {
//                List<User> users = userDAO.getAllUsers();
//                for (User user : users) {
//                    assignedToCombo.addItem(user.getUserId() + " - " + user.getFullName() + " (" + user.getUsername() + ")");
//                }
//                // 设置当前负责人
//                if (requirement.getAssignedTo() != null) {
//                    for (int i = 0; i < assignedToCombo.getItemCount(); i++) {
//                        if (assignedToCombo.getItemAt(i).startsWith(requirement.getAssignedTo().toString())) {
//                            assignedToCombo.setSelectedIndex(i);
//                            break;
//                        }
//                    }
//                }
//            } catch (SQLException e) {
//                showError("加载用户列表失败: " + e.getMessage());
//            }
//
//            // 项目选择框
//            JComboBox<String> projectCombo = new JComboBox<>();
//            try {
//                List<Project> projects = projectDAO.getAllProjects();
//                for (Project project : projects) {
//                    projectCombo.addItem(project.getProjectId() + " - " + project.getName());
//                }
//                // 设置当前项目
//                if (requirement.getProjectId() != null) {
//                    for (int i = 0; i < projectCombo.getItemCount(); i++) {
//                        if (projectCombo.getItemAt(i).startsWith(requirement.getProjectId().toString())) {
//                            projectCombo.setSelectedIndex(i);
//                            break;
//                        }
//                    }
//                }
//            } catch (SQLException e) {
//                showError("加载项目列表失败: " + e.getMessage());
//            }
//
//            // 添加表单组件
//            formPanel.add(new JLabel("需求编号:*"));
//            formPanel.add(reqCodeField);
//            formPanel.add(new JLabel("标题:*"));
//            formPanel.add(titleField);
//            formPanel.add(new JLabel("描述:"));
//            formPanel.add(new JScrollPane(descArea));
//            formPanel.add(new JLabel("类型:"));
//            formPanel.add(typeCombo);
//            formPanel.add(new JLabel("优先级:"));
//            formPanel.add(priorityCombo);
//            formPanel.add(new JLabel("严重程度:"));
//            formPanel.add(severityCombo);
//            formPanel.add(new JLabel("状态:"));
//            formPanel.add(statusCombo);
//
//            // 状态编辑提示
//            if (!canEditStatus) {
//                JLabel statusHint = new JLabel("需求管理人员编辑需求时，状态自动变为'开发中'");
//                statusHint.setForeground(Color.BLUE);
//                statusHint.setFont(new Font("微软雅黑", Font.ITALIC, 10));
//                formPanel.add(new JLabel(""));
//                formPanel.add(statusHint);
//            }
//
//            formPanel.add(new JLabel("负责人:"));
//            formPanel.add(assignedToCombo);
//            formPanel.add(new JLabel("项目:"));
//            formPanel.add(projectCombo);
//
//            // 显示只读信息（需求ID和创建时间）
//            JPanel readOnlyPanel = new JPanel(new GridLayout(2, 2, 5, 5));
//            readOnlyPanel.setBorder(BorderFactory.createTitledBorder("只读信息（不可修改）"));
//            readOnlyPanel.add(new JLabel("需求ID:"));
//            readOnlyPanel.add(new JLabel(requirement.getReqId().toString()));
//            readOnlyPanel.add(new JLabel("创建时间:"));
//            readOnlyPanel.add(new JLabel(requirement.getCreatedAt().toString()));
//
//            JPanel buttonPanel = new JPanel();
//            JButton saveButton = createPrimaryButton("保存修改");
//            JButton cancelButton = createSecondaryButton("取消");
//
//            saveButton.addActionListener(e -> {
//                // 验证输入
//                if (reqCodeField.getText().trim().isEmpty() || titleField.getText().trim().isEmpty()) {
//                    showWarning("需求编号和标题不能为空!");
//                    return;
//                }
//
//                try {
//                    // 更新需求对象
//                    requirement.setReqCode(reqCodeField.getText().trim());
//                    requirement.setTitle(titleField.getText().trim());
//                    requirement.setDescription(descArea.getText().trim());
//                    requirement.setType((Requirement.ReqType) typeCombo.getSelectedItem());
//                    requirement.setPriority((Requirement.Priority) priorityCombo.getSelectedItem());
//                    requirement.setSeverity((Requirement.Severity) severityCombo.getSelectedItem());
//
//                    // 处理状态：需求管理人员编辑时自动变为IN_DEV
//                    if (canEditStatus) {
//                        // 系统管理员可以自由设置状态
//                        requirement.setStatus((Requirement.ReqStatus) statusCombo.getSelectedItem());
//                    } else {
//                        // 需求管理人员编辑时，状态自动变为开发中
//                        requirement.setStatus(Requirement.ReqStatus.IN_DEV);
//                        System.out.println("需求管理人员编辑需求，状态自动设置为: IN_DEV");
//                    }
//
//                    // 处理负责人
//                    String assignedToStr = (String) assignedToCombo.getSelectedItem();
//                    if (assignedToStr != null && !assignedToStr.equals("未分配")) {
//                        Long assignedToId = Long.parseLong(assignedToStr.split(" - ")[0]);
//                        requirement.setAssignedTo(assignedToId);
//                    } else {
//                        requirement.setAssignedTo(null);
//                    }
//
//                    // 处理项目
//                    String projectStr = (String) projectCombo.getSelectedItem();
//                    if (projectStr != null) {
//                        Long projectId = Long.parseLong(projectStr.split(" - ")[0]);
//                        requirement.setProjectId(projectId);
//                    }
//
//                    // 更新数据库
//                    boolean success = requirementDAO.updateRequirement(requirement);
//                    if (success) {
//                        String statusMessage = canEditStatus ?
//                                "状态设置为: " + requirement.getStatus() :
//                                "状态自动变为: 开发中";
//
//                        showInfo("需求更新成功! " + statusMessage);
//                        dialog.dispose();
//                        refreshRequirementTable();
//
//                        // 记录操作日志
//                        recordRequirementChange(requirement.getReqId(), "编辑需求",
//                                "用户 " + currentUser.getFullName() + " 修改了需求信息，" + statusMessage);
//                    } else {
//                        showError("更新失败!");
//                    }
//                } catch (SQLException ex) {
//                    showError("更新失败: " + ex.getMessage());
//                    ex.printStackTrace();
//                } catch (NumberFormatException ex) {
//                    showError("数据格式错误: " + ex.getMessage());
//                }
//            });
//
//            cancelButton.addActionListener(e -> dialog.dispose());
//
//            buttonPanel.add(saveButton);
//            buttonPanel.add(cancelButton);
//
//            JPanel centerPanel = new JPanel(new BorderLayout());
//            centerPanel.add(formPanel, BorderLayout.CENTER);
//            centerPanel.add(readOnlyPanel, BorderLayout.SOUTH);
//
//            dialog.add(centerPanel, BorderLayout.CENTER);
//            dialog.add(buttonPanel, BorderLayout.SOUTH);
//            dialog.setVisible(true);
//
//        } catch (SQLException e) {
//            showError("加载需求信息失败: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
    private void showEditRequirementDialog() {
        // 使用RBAC权限检查
        if (!checkPermission("REQUIREMENT", "update_requirement")) {
            showError("您没有权限编辑需求!");
            return;
        }

        int selectedRow = requirementTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("请先选择要编辑的需求!");
            return;
        }

        Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);

        try {
            // 从数据库获取需求详情
            Requirement requirement = requirementDAO.getRequirementById(reqId);
            if (requirement == null) {
                showError("未找到需求信息!");
                return;
            }

            // 创建编辑对话框
            JDialog dialog = new JDialog(mainFrame, "编辑需求 - " + requirement.getReqCode(), true);
            dialog.setSize(600, 500);
            dialog.setLocationRelativeTo(mainFrame);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // 基本信息字段
            JTextField reqCodeField = new JTextField(requirement.getReqCode());
            JTextField titleField = new JTextField(requirement.getTitle());
            JTextArea descArea = new JTextArea(requirement.getDescription(), 4, 30);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);

            // 枚举类型选择框
            JComboBox<Requirement.ReqType> typeCombo = new JComboBox<>(Requirement.ReqType.values());
            typeCombo.setSelectedItem(requirement.getType());

            JComboBox<Requirement.Priority> priorityCombo = new JComboBox<>(Requirement.Priority.values());
            priorityCombo.setSelectedItem(requirement.getPriority());

            JComboBox<Requirement.Severity> severityCombo = new JComboBox<>(Requirement.Severity.values());
            severityCombo.setSelectedItem(requirement.getSeverity());

            // 状态选择框 - 根据权限决定是否可编辑
            JComboBox<Requirement.ReqStatus> statusCombo = new JComboBox<>(Requirement.ReqStatus.values());
            boolean canEditStatus = checkPermission("REQUIREMENT", "confirm_requirement");

            if (canEditStatus) {
                // 有确认权限的用户可以编辑所有状态
                statusCombo.setSelectedItem(requirement.getStatus());
            } else {
                // 没有确认权限的用户编辑需求时，状态自动变为IN_DEV，且不可编辑
                statusCombo.setSelectedItem(Requirement.ReqStatus.IN_DEV);
                statusCombo.setEnabled(false);
            }

            // 负责人选择框
            JComboBox<String> assignedToCombo = new JComboBox<>();
            assignedToCombo.addItem("未分配"); // 默认选项
            try {
                List<User> users = userDAO.getAllUsers();
                for (User user : users) {
                    assignedToCombo.addItem(user.getUserId() + " - " + user.getFullName() + " (" + user.getUsername() + ")");
                }
                // 设置当前负责人
                if (requirement.getAssignedTo() != null) {
                    for (int i = 0; i < assignedToCombo.getItemCount(); i++) {
                        if (assignedToCombo.getItemAt(i).startsWith(requirement.getAssignedTo().toString())) {
                            assignedToCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            } catch (SQLException e) {
                showError("加载用户列表失败: " + e.getMessage());
            }

            // 项目选择框
            JComboBox<String> projectCombo = new JComboBox<>();
            try {
                List<Project> projects = projectDAO.getAllProjects();
                for (Project project : projects) {
                    projectCombo.addItem(project.getProjectId() + " - " + project.getName());
                }
                // 设置当前项目
                if (requirement.getProjectId() != null) {
                    for (int i = 0; i < projectCombo.getItemCount(); i++) {
                        if (projectCombo.getItemAt(i).startsWith(requirement.getProjectId().toString())) {
                            projectCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            } catch (SQLException e) {
                showError("加载项目列表失败: " + e.getMessage());
            }

            // 添加表单组件
            formPanel.add(new JLabel("需求编号:*"));
            formPanel.add(reqCodeField);
            formPanel.add(new JLabel("标题:*"));
            formPanel.add(titleField);
            formPanel.add(new JLabel("描述:"));
            formPanel.add(new JScrollPane(descArea));
            formPanel.add(new JLabel("类型:"));
            formPanel.add(typeCombo);
            formPanel.add(new JLabel("优先级:"));
            formPanel.add(priorityCombo);
            formPanel.add(new JLabel("严重程度:"));
            formPanel.add(severityCombo);
            formPanel.add(new JLabel("状态:"));
            formPanel.add(statusCombo);

            // 状态编辑提示
            if (!canEditStatus) {
                JLabel statusHint = new JLabel("编辑需求时，状态自动变为'开发中'");
                statusHint.setForeground(Color.BLUE);
                statusHint.setFont(new Font("微软雅黑", Font.ITALIC, 10));
                formPanel.add(new JLabel(""));
                formPanel.add(statusHint);
            }

            formPanel.add(new JLabel("负责人:"));
            formPanel.add(assignedToCombo);
            formPanel.add(new JLabel("项目:"));
            formPanel.add(projectCombo);

            // 显示只读信息（需求ID和创建时间）
            JPanel readOnlyPanel = new JPanel(new GridLayout(2, 2, 5, 5));
            readOnlyPanel.setBorder(BorderFactory.createTitledBorder("只读信息（不可修改）"));
            readOnlyPanel.add(new JLabel("需求ID:"));
            readOnlyPanel.add(new JLabel(requirement.getReqId().toString()));
            readOnlyPanel.add(new JLabel("创建时间:"));
            readOnlyPanel.add(new JLabel(requirement.getCreatedAt().toString().replace("T"," ")));

            JPanel buttonPanel = new JPanel();
            JButton saveButton = createPrimaryButton("保存修改");
            JButton cancelButton = createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                // 验证输入
                if (reqCodeField.getText().trim().isEmpty() || titleField.getText().trim().isEmpty()) {
                    showWarning("需求编号和标题不能为空!");
                    return;
                }

                try {
                    // 保存旧值用于变更记录
                    String oldReqCode = requirement.getReqCode();
                    String oldTitle = requirement.getTitle();
                    String oldDescription = requirement.getDescription();
                    String oldType = requirement.getType().toString();
                    String oldPriority = requirement.getPriority().toString();
                    String oldSeverity = requirement.getSeverity().toString();
                    String oldStatus = requirement.getStatus().toString();
                    String oldAssignedTo = requirement.getAssignedTo() != null ? getUserName(requirement.getAssignedTo()) : "未分配";
                    String oldProjectId = requirement.getProjectId().toString();

                    // 更新需求对象
                    requirement.setReqCode(reqCodeField.getText().trim());
                    requirement.setTitle(titleField.getText().trim());
                    requirement.setDescription(descArea.getText().trim());
                    requirement.setType((Requirement.ReqType) typeCombo.getSelectedItem());
                    requirement.setPriority((Requirement.Priority) priorityCombo.getSelectedItem());
                    requirement.setSeverity((Requirement.Severity) severityCombo.getSelectedItem());

                    // 处理状态：根据权限决定状态变更
                    if (canEditStatus) {
                        // 有确认权限的用户可以自由设置状态
                        requirement.setStatus((Requirement.ReqStatus) statusCombo.getSelectedItem());
                    } else {
                        // 没有确认权限的用户编辑时，状态自动变为开发中
                        requirement.setStatus(Requirement.ReqStatus.IN_DEV);
                        System.out.println("用户编辑需求，状态自动设置为: IN_DEV");
                    }

                    // 处理负责人
                    String assignedToStr = (String) assignedToCombo.getSelectedItem();
                    String newAssignedTo = "未分配";
                    if (assignedToStr != null && !assignedToStr.equals("未分配")) {
                        Long assignedToId = Long.parseLong(assignedToStr.split(" - ")[0]);
                        requirement.setAssignedTo(assignedToId);
                        newAssignedTo = getUserName(assignedToId);
                    } else {
                        requirement.setAssignedTo(null);
                    }

                    // 处理项目
                    String projectStr = (String) projectCombo.getSelectedItem();
                    String newProjectId = oldProjectId;
                    if (projectStr != null) {
                        Long projectId = Long.parseLong(projectStr.split(" - ")[0]);
                        requirement.setProjectId(projectId);
                        newProjectId = projectId.toString();
                    }

                    // 更新数据库
                    boolean success = requirementDAO.updateRequirement(requirement);
                    if (success) {
                        String statusMessage = canEditStatus ?
                                "状态设置为: " + requirement.getStatus() :
                                "状态自动变为: 开发中";

                        showInfo("需求更新成功! " + statusMessage);
                        dialog.dispose();
                        refreshRequirementTable();

                        // 记录详细的变更日志
                        recordDetailedRequirementChanges(requirement, oldReqCode, oldTitle, oldDescription,
                                oldType, oldPriority, oldSeverity, oldStatus,
                                oldAssignedTo, oldProjectId, newAssignedTo, newProjectId);
                    } else {
                        showError("更新失败!");
                    }
                } catch (SQLException ex) {
                    showError("更新失败: " + ex.getMessage());
                    ex.printStackTrace();
                } catch (NumberFormatException ex) {
                    showError("数据格式错误: " + ex.getMessage());
                }
            });

            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            JPanel centerPanel = new JPanel(new BorderLayout());
            centerPanel.add(formPanel, BorderLayout.CENTER);
            centerPanel.add(readOnlyPanel, BorderLayout.SOUTH);

            dialog.add(centerPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载需求信息失败: " + e.getMessage());
            e.printStackTrace();
        }

    }
    /**
     * 记录详细的需求变更信息
     */
    private void recordDetailedRequirementChanges(Requirement requirement, String oldReqCode, String oldTitle,
                                                  String oldDescription, String oldType, String oldPriority,
                                                  String oldSeverity, String oldStatus, String oldAssignedTo,
                                                  String oldProjectId, String newAssignedTo, String newProjectId) {

        // 检查需求编号变更
        if (!oldReqCode.equals(requirement.getReqCode())) {
            recordRequirementChange(requirement.getReqId(), "修改需求编号",
                    oldReqCode, requirement.getReqCode(),
                    "用户 " + currentUser.getFullName() + " 修改了需求编号");
        }

        // 检查标题变更
        if (!oldTitle.equals(requirement.getTitle())) {
            recordRequirementChange(requirement.getReqId(), "修改标题",
                    oldTitle, requirement.getTitle(),
                    "用户 " + currentUser.getFullName() + " 修改了需求标题");
        }

        // 检查描述变更
        if (!oldDescription.equals(requirement.getDescription())) {
            String oldDescPreview = oldDescription.length() > 50 ? oldDescription.substring(0, 50) + "..." : oldDescription;
            String newDescPreview = requirement.getDescription().length() > 50 ? requirement.getDescription().substring(0, 50) + "..." : requirement.getDescription();
            recordRequirementChange(requirement.getReqId(), "修改描述",
                    oldDescPreview, newDescPreview,
                    "用户 " + currentUser.getFullName() + " 修改了需求描述");
        }

        // 检查类型变更
        if (!oldType.equals(requirement.getType().toString())) {
            recordRequirementChange(requirement.getReqId(), "修改类型",
                    oldType, requirement.getType().toString(),
                    "用户 " + currentUser.getFullName() + " 修改了需求类型");
        }

        // 检查优先级变更
        if (!oldPriority.equals(requirement.getPriority().toString())) {
            recordRequirementChange(requirement.getReqId(), "修改优先级",
                    oldPriority, requirement.getPriority().toString(),
                    "用户 " + currentUser.getFullName() + " 修改了需求优先级");
        }

        // 检查严重程度变更
        if (!oldSeverity.equals(requirement.getSeverity().toString())) {
            recordRequirementChange(requirement.getReqId(), "修改严重程度",
                    oldSeverity, requirement.getSeverity().toString(),
                    "用户 " + currentUser.getFullName() + " 修改了需求严重程度");
        }

        // 检查状态变更
        if (!oldStatus.equals(requirement.getStatus().toString())) {
            recordRequirementChange(requirement.getReqId(), "修改状态",
                    oldStatus, requirement.getStatus().toString(),
                    "用户 " + currentUser.getFullName() + " 修改了需求状态");
        }

        // 检查负责人变更
        if (!oldAssignedTo.equals(newAssignedTo)) {
            recordRequirementChange(requirement.getReqId(), "分配负责人",
                    oldAssignedTo, newAssignedTo,
                    "用户 " + currentUser.getFullName() + " 修改了需求负责人");
        }

        // 检查项目变更
        if (!oldProjectId.equals(newProjectId)) {
            recordRequirementChange(requirement.getReqId(), "修改项目",
                    oldProjectId, newProjectId,
                    "用户 " + currentUser.getFullName() + " 修改了需求所属项目");
        }
    }

//    private void showDeleteRequirementDialog() {
//        if (!canManageRequirements) {
//            showError("您没有权限删除需求!");
//            return;
//        }
//
//        int selectedRow = requirementTable.getSelectedRow();
//        if (selectedRow == -1) {
//            showWarning("请先选择要删除的需求!");
//            return;
//        }
//
//        Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//        String reqCode = (String) requirementTable.getValueAt(selectedRow, 1);
//        String title = (String) requirementTable.getValueAt(selectedRow, 2);
//
//        try {
//            // 检查是否可以删除
//            if (!requirementDAO.canDeleteRequirement(reqId)) {
//                showError("该需求有关联的追踪记录，无法删除！\n请先删除相关追踪记录再尝试删除需求。");
//                return;
//            }
//
//            // 显示详细确认对话框
//            JPanel messagePanel = new JPanel(new BorderLayout(10, 10));
//
//            JLabel warningLabel = new JLabel("⚠️ 确定要删除以下需求吗？此操作不可恢复！", JLabel.CENTER);
//            warningLabel.setForeground(Color.RED);
//            warningLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
//
//            JPanel detailPanel = new JPanel(new GridLayout(4, 1, 5, 5));
//            detailPanel.setBorder(BorderFactory.createTitledBorder("需求详情"));
//            detailPanel.add(new JLabel("需求ID: " + reqId));
//            detailPanel.add(new JLabel("需求编号: " + reqCode));
//            detailPanel.add(new JLabel("标题: " + title));
//            detailPanel.add(new JLabel("创建时间: " + requirementTable.getValueAt(selectedRow, 8)));
//
//            messagePanel.add(warningLabel, BorderLayout.NORTH);
//            messagePanel.add(detailPanel, BorderLayout.CENTER);
//
//            int result = JOptionPane.showConfirmDialog(mainFrame,
//                    messagePanel,
//                    "确认删除需求",
//                    JOptionPane.YES_NO_OPTION,
//                    JOptionPane.WARNING_MESSAGE);
//
//            if (result == JOptionPane.YES_OPTION) {
//                // 执行删除
//                boolean success = requirementDAO.deleteRequirement(reqId);
//                if (success) {
//                    showInfo("需求删除成功！");
//                    refreshRequirementTable();
//
//                    // 记录操作日志
//                    recordRequirementChange(reqId, "删除需求",
//                            "用户 " + currentUser.getFullName() + " 删除了需求: " + reqCode);
//                } else {
//                    showError("删除失败！");
//                }
//            }
//        } catch (SQLException e) {
//            showError("删除失败: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
private void showDeleteRequirementDialog() {
    // 使用RBAC权限检查
    if (!checkPermission("REQUIREMENT", "delete_requirement")) {
        showError("您没有权限删除需求!");
        return;
    }

    int selectedRow = requirementTable.getSelectedRow();
    if (selectedRow == -1) {
        showWarning("请先选择要删除的需求!");
        return;
    }

    Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
    String reqCode = (String) requirementTable.getValueAt(selectedRow, 1);
    String title = (String) requirementTable.getValueAt(selectedRow, 2);

    try {
        // 检查是否可以删除
        if (!requirementDAO.canDeleteRequirement(reqId)) {
            showError("该需求有关联的追踪记录，无法删除！\n请先删除相关追踪记录再尝试删除需求。");
            return;
        }

        // 显示详细确认对话框
        JPanel messagePanel = new JPanel(new BorderLayout(10, 10));

        JLabel warningLabel = new JLabel("⚠️ 确定要删除以下需求吗？此操作不可恢复！", JLabel.CENTER);
        warningLabel.setForeground(Color.RED);
        warningLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

        JPanel detailPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        detailPanel.setBorder(BorderFactory.createTitledBorder("需求详情"));
        detailPanel.add(new JLabel("需求ID: " + reqId));
        detailPanel.add(new JLabel("需求编号: " + reqCode));
        detailPanel.add(new JLabel("标题: " + title));
        detailPanel.add(new JLabel("创建时间: " + requirementTable.getValueAt(selectedRow, 8)));

        messagePanel.add(warningLabel, BorderLayout.NORTH);
        messagePanel.add(detailPanel, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(mainFrame,
                messagePanel,
                "确认删除需求",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            // 执行删除
            boolean success = requirementDAO.deleteRequirement(reqId);
            if (success) {
                showInfo("需求删除成功！");
                refreshRequirementTable();

                // 记录操作日志
                recordRequirementChange(reqId, "删除需求",
                        "用户 " + currentUser.getFullName() + " 删除了需求: " + reqCode);
            } else {
                showError("删除失败！");
            }
        }
    } catch (SQLException e) {
        showError("删除失败: " + e.getMessage());
        e.printStackTrace();
    }

}

//    private void showConfirmRequirementDialog() {
//        if (!canConfirmRequirements) {
//            showError("您没有权限确认需求!");
//            return;
//        }
//
//        int selectedRow = requirementTable.getSelectedRow();
//        if (selectedRow == -1) {
//            showWarning("请先选择要确认的需求!");
//            return;
//        }
//
//        Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
//        String reqCode = (String) requirementTable.getValueAt(selectedRow, 1);
//        String currentStatus = (String) requirementTable.getValueAt(selectedRow, 5);
//
//        try {
//            // 获取需求详情
//            Requirement requirement = requirementDAO.getRequirementById(reqId);
//            if (requirement == null) {
//                showError("未找到需求信息!");
//                return;
//            }
//
//            // 创建确认对话框
//            JDialog dialog = new JDialog(mainFrame, "确认需求 - " + reqCode, true);
//            dialog.setSize(500, 500);
//            dialog.setLocationRelativeTo(mainFrame);
//            dialog.setLayout(new BorderLayout());
//
//            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
//            mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//
//            // 需求信息面板
//            JPanel infoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
//            infoPanel.setBorder(BorderFactory.createTitledBorder("需求信息"));
//
//            infoPanel.add(new JLabel("需求编号:"));
//            infoPanel.add(new JLabel(requirement.getReqCode()));
//            infoPanel.add(new JLabel("标题:"));
//            infoPanel.add(new JLabel(requirement.getTitle()));
//            infoPanel.add(new JLabel("当前状态:"));
//            infoPanel.add(new JLabel(requirement.getStatus().toString()));
//            infoPanel.add(new JLabel("优先级:"));
//            infoPanel.add(new JLabel(requirement.getPriority().toString()));
//            infoPanel.add(new JLabel("创建人:"));
//            infoPanel.add(new JLabel(getUserName(requirement.getCreatedBy())));
//
//            // 确认选项面板
//            JPanel confirmPanel = new JPanel(new GridLayout(0, 1, 10, 10));
//            confirmPanel.setBorder(BorderFactory.createTitledBorder("确认操作"));
//
//            ButtonGroup group = new ButtonGroup();
//            JRadioButton acceptButton = new JRadioButton("通过确认 - 将需求状态改为'已确认'");
//            JRadioButton rejectButton = new JRadioButton("拒绝确认 - 将需求状态改为'已取消'");
//            JRadioButton needChangeButton = new JRadioButton("需要修改 - 需求返回修改状态");
//
//            group.add(acceptButton);
//            group.add(rejectButton);
//            group.add(needChangeButton);
//            acceptButton.setSelected(true);
//
//            confirmPanel.add(acceptButton);
//            confirmPanel.add(rejectButton);
//            confirmPanel.add(needChangeButton);
//
//            // 意见输入面板
//            JPanel commentPanel = new JPanel(new BorderLayout());
//            commentPanel.setBorder(BorderFactory.createTitledBorder("确认意见"));
//            JTextArea commentArea = new JTextArea(4, 30);
//            commentArea.setLineWrap(true);
//            commentArea.setWrapStyleWord(true);
//            commentPanel.add(new JScrollPane(commentArea), BorderLayout.CENTER);
//
//            // 确认历史面板
//            JPanel historyPanel = new JPanel(new BorderLayout());
//            historyPanel.setBorder(BorderFactory.createTitledBorder("确认历史"));
//            JTextArea historyArea = new JTextArea(3, 30);
//            historyArea.setEditable(false);
//            historyArea.setBackground(UIManager.getColor("Panel.background"));
//
//            // 加载确认历史
//            List<RequirementConfirmation> confirmations = requirementDAO.getRequirementConfirmations(reqId);
//            if (confirmations.isEmpty()) {
//                historyArea.setText("暂无确认历史");
//            } else {
//                StringBuilder historyText = new StringBuilder();
//                for (RequirementConfirmation conf : confirmations) {
//                    historyText.append(String.format("%s - %s: %s\n",
//                            conf.getConfirmedAt().toString().substring(0, 16),
//                            getUserName(conf.getConfirmedBy()),
//                            conf.getStatus()));
//                }
//                historyArea.setText(historyText.toString());
//            }
//            historyPanel.add(new JScrollPane(historyArea), BorderLayout.CENTER);
//
//            // 按钮面板
//            JPanel buttonPanel = new JPanel();
//            JButton confirmButton = createPrimaryButton("提交确认");
//            JButton cancelButton = createSecondaryButton("取消");
//
//            confirmButton.addActionListener(e -> {
//                if (!acceptButton.isSelected() && !rejectButton.isSelected() && !needChangeButton.isSelected()) {
//                    showWarning("请选择确认结果!");
//                    return;
//                }
//
//                try {
//                    RequirementConfirmation.ConfirmationStatus status;
//                    if (acceptButton.isSelected()) {
//                        status = RequirementConfirmation.ConfirmationStatus.ACCEPTED;
//                    } else if (rejectButton.isSelected()) {
//                        status = RequirementConfirmation.ConfirmationStatus.REJECTED;
//                    } else {
//                        status = RequirementConfirmation.ConfirmationStatus.NEEDS_CHANGE;
//                    }
//
//                    boolean success = requirementDAO.confirmRequirement(
//                            reqId, currentUser.getUserId(), status, commentArea.getText().trim());
//
//                    if (success) {
//                        showInfo("需求确认成功!");
//                        dialog.dispose();
//                        refreshRequirementTable();
//
//                        // 记录操作日志
//                        recordRequirementChange(reqId, "确认需求",
//                                "用户 " + currentUser.getFullName() + " 将需求状态改为: " + status);
//                    } else {
//                        showError("确认失败!");
//                    }
//                } catch (SQLException ex) {
//                    showError("确认失败: " + ex.getMessage());
//                    ex.printStackTrace();
//                }
//            });
//
//            cancelButton.addActionListener(e -> dialog.dispose());
//
//            buttonPanel.add(confirmButton);
//            buttonPanel.add(cancelButton);
//
//            // 布局组合
//            JPanel centerPanel = new JPanel();
//            centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
//            centerPanel.add(infoPanel);
//            centerPanel.add(Box.createVerticalStrut(10));
//            centerPanel.add(confirmPanel);
//            centerPanel.add(Box.createVerticalStrut(10));
//            centerPanel.add(commentPanel);
//            centerPanel.add(Box.createVerticalStrut(10));
//            centerPanel.add(historyPanel);
//
//            mainPanel.add(centerPanel, BorderLayout.CENTER);
//            mainPanel.add(buttonPanel, BorderLayout.SOUTH);
//
//            dialog.add(mainPanel);
//            dialog.setVisible(true);
//
//        } catch (SQLException e) {
//            showError("加载需求信息失败: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
private void showConfirmRequirementDialog() {
    // 使用RBAC权限检查
    if (!checkPermission("REQUIREMENT", "confirm_requirement")) {
        showError("您没有权限确认需求!");
        return;
    }

    int selectedRow = requirementTable.getSelectedRow();
    if (selectedRow == -1) {
        showWarning("请先选择要确认的需求!");
        return;
    }

    Long reqId = (Long) requirementTable.getValueAt(selectedRow, 0);
    String reqCode = (String) requirementTable.getValueAt(selectedRow, 1);
    String currentStatus = (String) requirementTable.getValueAt(selectedRow, 5);

    try {
        // 获取需求详情
        Requirement requirement = requirementDAO.getRequirementById(reqId);
        if (requirement == null) {
            showError("未找到需求信息!");
            return;
        }

        // 创建确认对话框
        JDialog dialog = new JDialog(mainFrame, "确认需求 - " + reqCode, true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 需求信息面板
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("需求信息"));

        infoPanel.add(new JLabel("需求编号:"));
        infoPanel.add(new JLabel(requirement.getReqCode()));
        infoPanel.add(new JLabel("标题:"));
        infoPanel.add(new JLabel(requirement.getTitle()));
        infoPanel.add(new JLabel("当前状态:"));
        infoPanel.add(new JLabel(requirement.getStatus().toString()));
        infoPanel.add(new JLabel("优先级:"));
        infoPanel.add(new JLabel(requirement.getPriority().toString()));
        infoPanel.add(new JLabel("创建人:"));
        infoPanel.add(new JLabel(getUserName(requirement.getCreatedBy())));

        // 确认选项面板
        JPanel confirmPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        confirmPanel.setBorder(BorderFactory.createTitledBorder("确认操作"));

        ButtonGroup group = new ButtonGroup();
        JRadioButton acceptButton = new JRadioButton("通过确认 - 将需求状态改为'已确认'");
        JRadioButton rejectButton = new JRadioButton("拒绝确认 - 将需求状态改为'已取消'");
        JRadioButton needChangeButton = new JRadioButton("需要修改 - 需求返回修改状态");

        group.add(acceptButton);
        group.add(rejectButton);
        group.add(needChangeButton);
        acceptButton.setSelected(true);

        confirmPanel.add(acceptButton);
        confirmPanel.add(rejectButton);
        confirmPanel.add(needChangeButton);

        // 意见输入面板
        JPanel commentPanel = new JPanel(new BorderLayout());
        commentPanel.setBorder(BorderFactory.createTitledBorder("确认意见"));
        JTextArea commentArea = new JTextArea(4, 30);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentPanel.add(new JScrollPane(commentArea), BorderLayout.CENTER);

        // 确认历史面板
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createTitledBorder("确认历史"));
        JTextArea historyArea = new JTextArea(3, 30);
        historyArea.setEditable(false);
        historyArea.setBackground(UIManager.getColor("Panel.background"));

        // 加载确认历史
        List<RequirementConfirmation> confirmations = requirementDAO.getRequirementConfirmations(reqId);
        if (confirmations.isEmpty()) {
            historyArea.setText("暂无确认历史");
        } else {
            StringBuilder historyText = new StringBuilder();
            for (RequirementConfirmation conf : confirmations) {
                historyText.append(String.format("%s - %s: %s\n",
                        conf.getConfirmedAt().toString().substring(0, 16),
                        getUserName(conf.getConfirmedBy()),
                        conf.getStatus()));
            }
            historyArea.setText(historyText.toString());
        }
        historyPanel.add(new JScrollPane(historyArea), BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton confirmButton = createPrimaryButton("提交确认");
        JButton cancelButton = createSecondaryButton("取消");

        confirmButton.addActionListener(e -> {
            if (!acceptButton.isSelected() && !rejectButton.isSelected() && !needChangeButton.isSelected()) {
                showWarning("请选择确认结果!");
                return;
            }

            try {
                RequirementConfirmation.ConfirmationStatus status;
                if (acceptButton.isSelected()) {
                    status = RequirementConfirmation.ConfirmationStatus.ACCEPTED;
                } else if (rejectButton.isSelected()) {
                    status = RequirementConfirmation.ConfirmationStatus.REJECTED;
                } else {
                    status = RequirementConfirmation.ConfirmationStatus.NEEDS_CHANGE;
                }

                boolean success = requirementDAO.confirmRequirement(
                        reqId, currentUser.getUserId(), status, commentArea.getText().trim());

                if (success) {
                    showInfo("需求确认成功!");
                    dialog.dispose();
                    refreshRequirementTable();

                    // 记录操作日志
                    recordRequirementChange(reqId, "确认需求",
                            "用户 " + currentUser.getFullName() + " 将需求状态改为: " + status);
                } else {
                    showError("确认失败!");
                }
            } catch (SQLException ex) {
                showError("确认失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        // 布局组合
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.add(infoPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(confirmPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(commentPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(historyPanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);

    } catch (SQLException e) {
        showError("加载需求信息失败: " + e.getMessage());
        e.printStackTrace();
    }

}

    // 对话框方法 - 用户相关
//    private void showAddUserDialog() {
////        if (!canManageUsers) {
////            showError("您没有权限创建用户!");
////            return;
////        }
//        if (!checkPermission("USER", "CREATE")) {
//            showError("您没有权限创建用户!");
//            return;
//        }
//
//        JDialog dialog = new JDialog(mainFrame, "新建用户", true);
//        dialog.setSize(500, 500);
//        dialog.setLocationRelativeTo(mainFrame);
//        dialog.setLayout(new BorderLayout());
//
//        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
//        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//
//        JTextField usernameField = new JTextField();
//        JPasswordField passwordField = new JPasswordField();
//        JPasswordField confirmPasswordField = new JPasswordField();
//        JTextField fullNameField = new JTextField();
//        JTextField emailField = new JTextField();
//        JTextField departmentField = new JTextField();
//
//        // 角色选择框
//        JComboBox<String> roleCombo = new JComboBox<>();
//        try {
//            List<Role> roles = userDAO.getAllRoles();
//            for (Role role : roles) {
//                roleCombo.addItem(role.getRoleId() + " - " + role.getRoleName());
//            }
//        } catch (SQLException e) {
//            showError("加载角色列表失败: " + e.getMessage());
//            return;
//        }
//
//        // 状态选择框
//        JComboBox<User.UserStatus> statusCombo = new JComboBox<>(User.UserStatus.values());
//        statusCombo.setSelectedItem(User.UserStatus.ACTIVE);
//
//        formPanel.add(new JLabel("用户名:*"));
//        formPanel.add(usernameField);
//        formPanel.add(new JLabel("密码:*"));
//        formPanel.add(passwordField);
//        formPanel.add(new JLabel("确认密码:*"));
//        formPanel.add(confirmPasswordField);
//        formPanel.add(new JLabel("真实姓名:*"));
//        formPanel.add(fullNameField);
//        formPanel.add(new JLabel("邮箱:*"));
//        formPanel.add(emailField);
//        formPanel.add(new JLabel("部门:"));
//        formPanel.add(departmentField);
//        formPanel.add(new JLabel("角色:*"));
//        formPanel.add(roleCombo);
//        formPanel.add(new JLabel("状态:"));
//        formPanel.add(statusCombo);
//
//        JPanel buttonPanel = new JPanel();
//        JButton saveButton = createPrimaryButton("保存");
//        JButton cancelButton = createSecondaryButton("取消");
//
//        saveButton.addActionListener(e -> {
//            // 验证输入
//            String username = usernameField.getText().trim();
//            String password = new String(passwordField.getPassword());
//            String confirmPassword = new String(confirmPasswordField.getPassword());
//            String fullName = fullNameField.getText().trim();
//            String email = emailField.getText().trim();
//            String department = departmentField.getText().trim();
//            String selectedRole = (String) roleCombo.getSelectedItem();
//
//            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
//                showWarning("带*的字段为必填项!");
//                return;
//            }
//
//            if (!password.equals(confirmPassword)) {
//                showWarning("两次输入的密码不一致!");
//                return;
//            }
//
//            if (password.length() < 6) {
//                showWarning("密码长度至少6位!");
//                return;
//            }
//
//            try {
//                // 检查用户名和邮箱是否已存在
//                if (userDAO.isUsernameExists(username, null)) {
//                    showError("用户名已存在!");
//                    return;
//                }
//
//                if (userDAO.isEmailExists(email, null)) {
//                    showError("邮箱已被注册!");
//                    return;
//                }
//
//                // 创建新用户
//                User newUser = new User(username, fullName, email, password, department);
//                newUser.setStatus((User.UserStatus) statusCombo.getSelectedItem());
//
//                // 保存用户
//                Long userId = userDAO.createUser(newUser);
//                if (userId != null) {
//                    // 分配角色
//                    Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
//                    userDAO.assignRoleToUser(userId, roleId);
//
//                    showInfo("用户创建成功! 用户ID: " + userId);
//                    dialog.dispose();
//                    refreshUserTable();
//
//                    // 记录操作日志
//                    recordUserChange(userId, "新建用户",
//                            "用户 " + currentUser.getFullName() + " 创建了新用户: " + username);
//                } else {
//                    showError("创建用户失败!");
//                }
//            } catch (SQLException ex) {
//                showError("创建失败: " + ex.getMessage());
//                ex.printStackTrace();
//            } catch (NumberFormatException ex) {
//                showError("数据格式错误: " + ex.getMessage());
//            }
//        });
//
//        cancelButton.addActionListener(e -> dialog.dispose());
//
//        buttonPanel.add(saveButton);
//        buttonPanel.add(cancelButton);
//
//        dialog.add(formPanel, BorderLayout.CENTER);
//        dialog.add(buttonPanel, BorderLayout.SOUTH);
//        dialog.setVisible(true);
//    }
private void showAddUserDialog() {
    // 使用RBAC权限检查
    if (!checkPermission("USER", "create_user")) {
        showError("您没有权限创建用户!");
        return;
    }

    JDialog dialog = new JDialog(mainFrame, "新建用户", true);
    dialog.setSize(500, 500);
    dialog.setLocationRelativeTo(mainFrame);
    dialog.setLayout(new BorderLayout());

    JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
    formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JTextField usernameField = new JTextField();
    JPasswordField passwordField = new JPasswordField();
    JPasswordField confirmPasswordField = new JPasswordField();
    JTextField fullNameField = new JTextField();
    JTextField emailField = new JTextField();
    JTextField departmentField = new JTextField();

    // 角色选择框
    JComboBox<String> roleCombo = new JComboBox<>();
    try {
        List<Role> roles = userDAO.getAllRoles();
        for (Role role : roles) {
            roleCombo.addItem(role.getRoleId() + " - " + role.getRoleName());
        }
    } catch (SQLException e) {
        showError("加载角色列表失败: " + e.getMessage());
        return;
    }

    // 状态选择框
    JComboBox<User.UserStatus> statusCombo = new JComboBox<>(User.UserStatus.values());
    statusCombo.setSelectedItem(User.UserStatus.ACTIVE);

    formPanel.add(new JLabel("用户名:*"));
    formPanel.add(usernameField);
    formPanel.add(new JLabel("密码:*"));
    formPanel.add(passwordField);
    formPanel.add(new JLabel("确认密码:*"));
    formPanel.add(confirmPasswordField);
    formPanel.add(new JLabel("真实姓名:*"));
    formPanel.add(fullNameField);
    formPanel.add(new JLabel("邮箱:*"));
    formPanel.add(emailField);
    formPanel.add(new JLabel("部门:"));
    formPanel.add(departmentField);
    formPanel.add(new JLabel("角色:*"));
    formPanel.add(roleCombo);
    formPanel.add(new JLabel("状态:"));
    formPanel.add(statusCombo);

    JPanel buttonPanel = new JPanel();
    JButton saveButton = createPrimaryButton("保存");
    JButton cancelButton = createSecondaryButton("取消");

    saveButton.addActionListener(e -> {
        // 验证输入
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String department = departmentField.getText().trim();
        String selectedRole = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
            showWarning("带*的字段为必填项!");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showWarning("两次输入的密码不一致!");
            return;
        }

        if (password.length() < 6) {
            showWarning("密码长度至少6位!");
            return;
        }

        try {
            // 检查用户名和邮箱是否已存在
            if (userDAO.isUsernameExists(username, null)) {
                showError("用户名已存在!");
                return;
            }

            if (userDAO.isEmailExists(email, null)) {
                showError("邮箱已被注册!");
                return;
            }

            // 创建新用户
            User newUser = new User(username, fullName, email, password, department);
            newUser.setStatus((User.UserStatus) statusCombo.getSelectedItem());

            // 保存用户
            Long userId = userDAO.createUser(newUser);
            if (userId != null) {
                // 分配角色
                Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
                userDAO.assignRoleToUser(userId, roleId);

                showInfo("用户创建成功! 用户ID: " + userId);
                dialog.dispose();
                refreshUserTable();

                // 记录操作日志
                recordUserChange(userId, "新建用户",
                        "用户 " + currentUser.getFullName() + " 创建了新用户: " + username);
            } else {
                showError("创建用户失败!");
            }
        } catch (SQLException ex) {
            showError("创建失败: " + ex.getMessage());
            ex.printStackTrace();
        } catch (NumberFormatException ex) {
            showError("数据格式错误: " + ex.getMessage());
        }
    });

    cancelButton.addActionListener(e -> dialog.dispose());

    buttonPanel.add(saveButton);
    buttonPanel.add(cancelButton);

    dialog.add(formPanel, BorderLayout.CENTER);
    dialog.add(buttonPanel, BorderLayout.SOUTH);
    dialog.setVisible(true);

}

//    private void showEditUserDialog() {
//        if (!canManageUsers) {
//            showError("您没有权限编辑用户!");
//            return;
//        }
//
//        int selectedRow = userTable.getSelectedRow();
//        if (selectedRow == -1) {
//            showWarning("请先选择要编辑的用户!");
//            return;
//        }
//
//        Long userId = (Long) userTable.getValueAt(selectedRow, 0);
//
//        try {
//            // 获取用户详情
//            User user = userDAO.getUserById(userId);
//            if (user == null) {
//                showError("未找到用户信息!");
//                return;
//            }
//
//            // 获取用户当前角色
//            Long currentRoleId = userDAO.getUserRoleId(userId);
//
//            // 创建编辑对话框
//            JDialog dialog = new JDialog(mainFrame, "编辑用户 - " + user.getUsername(), true);
//            dialog.setSize(500, 500);
//            dialog.setLocationRelativeTo(mainFrame);
//            dialog.setLayout(new BorderLayout());
//
//            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
//            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//
//            JTextField usernameField = new JTextField(user.getUsername());
//            JTextField fullNameField = new JTextField(user.getFullName());
//            JTextField emailField = new JTextField(user.getEmail());
//            JTextField departmentField = new JTextField(user.getDepartment());
//
//            // 角色选择框
//            JComboBox<String> roleCombo = new JComboBox<>();
//            List<Role> roles = userDAO.getAllRoles();
//            int selectedIndex = 0;
//            for (int i = 0; i < roles.size(); i++) {
//                Role role = roles.get(i);
//                roleCombo.addItem(role.getRoleId() + " - " + role.getRoleName());
//                if (currentRoleId != null && currentRoleId.equals(role.getRoleId())) {
//                    selectedIndex = i;
//                }
//            }
//            roleCombo.setSelectedIndex(selectedIndex);
//
//            // 状态选择框
//            JComboBox<User.UserStatus> statusCombo = new JComboBox<>(User.UserStatus.values());
//            statusCombo.setSelectedItem(user.getStatus());
//
//            // 密码字段（可选修改）
//            JPasswordField passwordField = new JPasswordField();
//            JPasswordField confirmPasswordField = new JPasswordField();
//
//            formPanel.add(new JLabel("用户名:*"));
//            formPanel.add(usernameField);
//            formPanel.add(new JLabel("密码（留空不修改）:"));
//            formPanel.add(passwordField);
//            formPanel.add(new JLabel("确认密码:"));
//            formPanel.add(confirmPasswordField);
//            formPanel.add(new JLabel("真实姓名:*"));
//            formPanel.add(fullNameField);
//            formPanel.add(new JLabel("邮箱:*"));
//            formPanel.add(emailField);
//            formPanel.add(new JLabel("部门:"));
//            formPanel.add(departmentField);
//            formPanel.add(new JLabel("角色:*"));
//            formPanel.add(roleCombo);
//            formPanel.add(new JLabel("状态:"));
//            formPanel.add(statusCombo);
//
//            // 显示只读信息
//            JPanel readOnlyPanel = new JPanel(new GridLayout(2, 2, 5, 5));
//            readOnlyPanel.setBorder(BorderFactory.createTitledBorder("只读信息"));
//            readOnlyPanel.add(new JLabel("用户ID:"));
//            readOnlyPanel.add(new JLabel(user.getUserId().toString()));
//            readOnlyPanel.add(new JLabel("创建时间:"));
//            readOnlyPanel.add(new JLabel(user.getCreatedAt().toString().substring(0, 16)));
//
//            JPanel buttonPanel = new JPanel();
//            JButton saveButton = createPrimaryButton("保存修改");
//            JButton cancelButton = createSecondaryButton("取消");
//
//            saveButton.addActionListener(e -> {
//                // 验证输入
//                String username = usernameField.getText().trim();
//                String password = new String(passwordField.getPassword());
//                String confirmPassword = new String(confirmPasswordField.getPassword());
//                String fullName = fullNameField.getText().trim();
//                String email = emailField.getText().trim();
//                String department = departmentField.getText().trim();
//                String selectedRole = (String) roleCombo.getSelectedItem();
//
//                if (username.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
//                    showWarning("带*的字段为必填项!");
//                    return;
//                }
//
//                if (!password.isEmpty() && !password.equals(confirmPassword)) {
//                    showWarning("两次输入的密码不一致!");
//                    return;
//                }
//
//                if (!password.isEmpty() && password.length() < 6) {
//                    showWarning("密码长度至少6位!");
//                    return;
//                }
//
//                try {
//                    // 检查用户名和邮箱是否已存在（排除当前用户）
//                    if (userDAO.isUsernameExists(username, userId)) {
//                        showError("用户名已存在!");
//                        return;
//                    }
//
//                    if (userDAO.isEmailExists(email, userId)) {
//                        showError("邮箱已被注册!");
//                        return;
//                    }
//
//                    // 更新用户信息
//                    user.setUsername(username);
//                    user.setFullName(fullName);
//                    user.setEmail(email);
//                    user.setDepartment(department);
//                    user.setStatus((User.UserStatus) statusCombo.getSelectedItem());
//
//                    // 如果密码不为空，更新密码
//                    if (!password.isEmpty()) {
//                        user.setPasswordHash(password);
//                    }
//
//                    // 更新用户
//                    boolean success = userDAO.updateUser(user);
//                    if (success) {
//                        // 更新角色
//                        Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
//                        userDAO.assignRoleToUser(userId, roleId);
//
//                        showInfo("用户信息更新成功!");
//                        dialog.dispose();
//                        refreshUserTable();
//
//                        // 记录操作日志
//                        recordUserChange(userId, "编辑用户",
//                                "用户 " + currentUser.getFullName() + " 修改了用户信息: " + username);
//                    } else {
//                        showError("更新失败!");
//                    }
//                } catch (SQLException ex) {
//                    showError("更新失败: " + ex.getMessage());
//                    ex.printStackTrace();
//                } catch (NumberFormatException ex) {
//                    showError("数据格式错误: " + ex.getMessage());
//                }
//            });
//
//            cancelButton.addActionListener(e -> dialog.dispose());
//
//            buttonPanel.add(saveButton);
//            buttonPanel.add(cancelButton);
//
//            JPanel centerPanel = new JPanel(new BorderLayout());
//            centerPanel.add(formPanel, BorderLayout.CENTER);
//            centerPanel.add(readOnlyPanel, BorderLayout.SOUTH);
//
//            dialog.add(centerPanel, BorderLayout.CENTER);
//            dialog.add(buttonPanel, BorderLayout.SOUTH);
//            dialog.setVisible(true);
//
//        } catch (SQLException e) {
//            showError("加载用户信息失败: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }

//    private void showEditUserDialog() {
//        if (!canManageUsers) {
//            showError("您没有权限编辑用户!");
//            return;
//        }
//
//        int selectedRow = userTable.getSelectedRow();
//        if (selectedRow == -1) {
//            showWarning("请先选择要编辑的用户!");
//            return;
//        }
//
//        Long userId = (Long) userTable.getValueAt(selectedRow, 0);
//
//        try {
//            // 获取用户详情
//            User user = userDAO.getUserById(userId);
//            if (user == null) {
//                showError("未找到用户信息!");
//                return;
//            }
//
//            // 获取用户当前角色
//            Long currentRoleId = userDAO.getUserRoleId(userId);
//
//            // 创建编辑对话框
//            JDialog dialog = new JDialog(mainFrame, "编辑用户 - " + user.getUsername(), true);
//            dialog.setSize(500, 500);
//            dialog.setLocationRelativeTo(mainFrame);
//            dialog.setLayout(new BorderLayout());
//
//            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
//            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//
//            JTextField usernameField = new JTextField(user.getUsername());
//            JTextField fullNameField = new JTextField(user.getFullName());
//            JTextField emailField = new JTextField(user.getEmail());
//            JTextField departmentField = new JTextField(user.getDepartment());
//
//            // 角色选择框
//            JComboBox<String> roleCombo = new JComboBox<>();
//            List<Role> roles = userDAO.getAllRoles();
//            int selectedIndex = 0;
//            for (int i = 0; i < roles.size(); i++) {
//                Role role = roles.get(i);
//                roleCombo.addItem(role.getRoleId() + " - " + role.getRoleName());
//                if (currentRoleId != null && currentRoleId.equals(role.getRoleId())) {
//                    selectedIndex = i;
//                }
//            }
//            roleCombo.setSelectedIndex(selectedIndex);
//
//            // 状态选择框
//            JComboBox<User.UserStatus> statusCombo = new JComboBox<>(User.UserStatus.values());
//            statusCombo.setSelectedItem(user.getStatus());
//
//            // 密码字段（可选修改）
//            JPasswordField passwordField = new JPasswordField();
//            JPasswordField confirmPasswordField = new JPasswordField();
//
//            formPanel.add(new JLabel("用户名:*"));
//            formPanel.add(usernameField);
//            formPanel.add(new JLabel("密码（留空不修改）:"));
//            formPanel.add(passwordField);
//            formPanel.add(new JLabel("确认密码:"));
//            formPanel.add(confirmPasswordField);
//            formPanel.add(new JLabel("真实姓名:*"));
//            formPanel.add(fullNameField);
//            formPanel.add(new JLabel("邮箱:*"));
//            formPanel.add(emailField);
//            formPanel.add(new JLabel("部门:"));
//            formPanel.add(departmentField);
//            formPanel.add(new JLabel("角色:*"));
//            formPanel.add(roleCombo);
//            formPanel.add(new JLabel("状态:"));
//            formPanel.add(statusCombo);
//
//            // 显示只读信息
//            JPanel readOnlyPanel = new JPanel(new GridLayout(3, 2, 5, 5));
//            readOnlyPanel.setBorder(BorderFactory.createTitledBorder("只读信息"));
//            readOnlyPanel.add(new JLabel("用户ID:"));
//            readOnlyPanel.add(new JLabel(user.getUserId().toString()));
//            readOnlyPanel.add(new JLabel("创建时间:"));
//            readOnlyPanel.add(new JLabel(user.getCreatedAt().toString().substring(0, 16)));
//            readOnlyPanel.add(new JLabel("最后登录:"));
//            String lastLogin = user.getLastLogin() != null ? user.getLastLogin().toString().substring(0, 16) : "从未登录";
//            readOnlyPanel.add(new JLabel(lastLogin));
//
//            JPanel buttonPanel = new JPanel();
//            JButton saveButton = createPrimaryButton("保存修改");
//            JButton cancelButton = createSecondaryButton("取消");
//
//            saveButton.addActionListener(e -> {
//                // 验证输入
//                String username = usernameField.getText().trim();
//                String password = new String(passwordField.getPassword());
//                String confirmPassword = new String(confirmPasswordField.getPassword());
//                String fullName = fullNameField.getText().trim();
//                String email = emailField.getText().trim();
//                String department = departmentField.getText().trim();
//                String selectedRole = (String) roleCombo.getSelectedItem();
//
//                if (username.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
//                    showWarning("带*的字段为必填项!");
//                    return;
//                }
//
//                if (!password.isEmpty() && !password.equals(confirmPassword)) {
//                    showWarning("两次输入的密码不一致!");
//                    return;
//                }
//
//                if (!password.isEmpty() && password.length() < 6) {
//                    showWarning("密码长度至少6位!");
//                    return;
//                }
//
//                try {
//                    // 检查用户名和邮箱是否已存在（排除当前用户）
//                    if (userDAO.isUsernameExists(username, userId)) {
//                        showError("用户名已存在!");
//                        return;
//                    }
//
//                    if (userDAO.isEmailExists(email, userId)) {
//                        showError("邮箱已被注册!");
//                        return;
//                    }
//
//                    // 更新用户信息
//                    user.setUsername(username);
//                    user.setFullName(fullName);
//                    user.setEmail(email);
//                    user.setDepartment(department);
//                    user.setStatus((User.UserStatus) statusCombo.getSelectedItem());
//
//                    // 如果密码不为空，更新密码
//                    if (!password.isEmpty()) {
//                        user.setPasswordHash(password);
//                        boolean updateSuccess = userDAO.updateUser(user);
//
//                        if (updateSuccess) {
//                            // 更新角色
//                            Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
//                            userDAO.assignRoleToUser(userId, roleId);
//
//                            showInfo("用户信息更新成功!");
//                            dialog.dispose();
//                            refreshUserTable();
//
//                            // 记录操作日志
//                            recordUserChange(userId, "编辑用户",
//                                    "用户 " + currentUser.getFullName() + " 修改了用户信息: " + username);
//                        } else {
//                            showError("更新失败!");
//                        }
//                    } else {
//                        // 不更新密码，只更新基本信息
//                        boolean updateSuccess = userDAO.updateUserBasicInfo(user);
//
//                        if (updateSuccess) {
//                            // 更新角色
//                            Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
//                            userDAO.assignRoleToUser(userId, roleId);
//
//                            showInfo("用户信息更新成功!");
//                            dialog.dispose();
//                            refreshUserTable();
//
//                            // 记录操作日志
//                            recordUserChange(userId, "编辑用户",
//                                    "用户 " + currentUser.getFullName() + " 修改了用户信息: " + username);
//                        } else {
//                            showError("更新失败!");
//                        }
//                    }
//                } catch (SQLException ex) {
//                    showError("更新失败: " + ex.getMessage());
//                    ex.printStackTrace();
//                } catch (NumberFormatException ex) {
//                    showError("数据格式错误: " + ex.getMessage());
//                }
//            });
//
//            cancelButton.addActionListener(e -> dialog.dispose());
//
//            buttonPanel.add(saveButton);
//            buttonPanel.add(cancelButton);
//
//            JPanel centerPanel = new JPanel(new BorderLayout());
//            centerPanel.add(formPanel, BorderLayout.CENTER);
//            centerPanel.add(readOnlyPanel, BorderLayout.SOUTH);
//
//            dialog.add(centerPanel, BorderLayout.CENTER);
//            dialog.add(buttonPanel, BorderLayout.SOUTH);
//            dialog.setVisible(true);
//
//        } catch (SQLException e) {
//            showError("加载用户信息失败: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
private void showEditUserDialog() {
    // 使用RBAC权限检查
    if (!checkPermission("USER", "update_user")) {
        showError("您没有权限编辑用户!");
        return;
    }

    int selectedRow = userTable.getSelectedRow();
    if (selectedRow == -1) {
        showWarning("请先选择要编辑的用户!");
        return;
    }

    Long userId = (Long) userTable.getValueAt(selectedRow, 0);

    try {
        // 获取用户详情
        User user = userDAO.getUserById(userId);
        if (user == null) {
            showError("未找到用户信息!");
            return;
        }

        // 获取用户当前角色
        Long currentRoleId = userDAO.getUserRoleId(userId);

        // 创建编辑对话框
        JDialog dialog = new JDialog(mainFrame, "编辑用户 - " + user.getUsername(), true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField usernameField = new JTextField(user.getUsername());
        JTextField fullNameField = new JTextField(user.getFullName());
        JTextField emailField = new JTextField(user.getEmail());
        JTextField departmentField = new JTextField(user.getDepartment());

        // 角色选择框
        JComboBox<String> roleCombo = new JComboBox<>();
        List<Role> roles = userDAO.getAllRoles();
        int selectedIndex = 0;
        for (int i = 0; i < roles.size(); i++) {
            Role role = roles.get(i);
            roleCombo.addItem(role.getRoleId() + " - " + role.getRoleName());
            if (currentRoleId != null && currentRoleId.equals(role.getRoleId())) {
                selectedIndex = i;
            }
        }
        roleCombo.setSelectedIndex(selectedIndex);

        // 状态选择框
        JComboBox<User.UserStatus> statusCombo = new JComboBox<>(User.UserStatus.values());
        statusCombo.setSelectedItem(user.getStatus());

        // 密码字段（可选修改）
        JPasswordField passwordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        formPanel.add(new JLabel("用户名:*"));
        formPanel.add(usernameField);
        formPanel.add(new JLabel("密码（留空不修改）:"));
        formPanel.add(passwordField);
        formPanel.add(new JLabel("确认密码:"));
        formPanel.add(confirmPasswordField);
        formPanel.add(new JLabel("真实姓名:*"));
        formPanel.add(fullNameField);
        formPanel.add(new JLabel("邮箱:*"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("部门:"));
        formPanel.add(departmentField);
        formPanel.add(new JLabel("角色:*"));
        formPanel.add(roleCombo);
        formPanel.add(new JLabel("状态:"));
        formPanel.add(statusCombo);

        // 显示只读信息
        JPanel readOnlyPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        readOnlyPanel.setBorder(BorderFactory.createTitledBorder("只读信息"));
        readOnlyPanel.add(new JLabel("用户ID:"));
        readOnlyPanel.add(new JLabel(user.getUserId().toString()));
        readOnlyPanel.add(new JLabel("创建时间:"));
        readOnlyPanel.add(new JLabel(user.getCreatedAt().toString().substring(0, 16)));
        readOnlyPanel.add(new JLabel("最后登录:"));
        String lastLogin = user.getLastLogin() != null ? user.getLastLogin().toString().substring(0, 16) : "从未登录";
        readOnlyPanel.add(new JLabel(lastLogin));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = createPrimaryButton("保存修改");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            // 验证输入
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String department = departmentField.getText().trim();
            String selectedRole = (String) roleCombo.getSelectedItem();

            if (username.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
                showWarning("带*的字段为必填项!");
                return;
            }

            if (!password.isEmpty() && !password.equals(confirmPassword)) {
                showWarning("两次输入的密码不一致!");
                return;
            }

            if (!password.isEmpty() && password.length() < 6) {
                showWarning("密码长度至少6位!");
                return;
            }

            try {
                // 检查用户名和邮箱是否已存在（排除当前用户）
                if (userDAO.isUsernameExists(username, userId)) {
                    showError("用户名已存在!");
                    return;
                }

                if (userDAO.isEmailExists(email, userId)) {
                    showError("邮箱已被注册!");
                    return;
                }

                // 更新用户信息
                user.setUsername(username);
                user.setFullName(fullName);
                user.setEmail(email);
                user.setDepartment(department);
                user.setStatus((User.UserStatus) statusCombo.getSelectedItem());

                // 如果密码不为空，更新密码
                if (!password.isEmpty()) {
                    user.setPasswordHash(password);
                    boolean updateSuccess = userDAO.updateUser(user);

                    if (updateSuccess) {
                        // 更新角色
                        Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
                        userDAO.assignRoleToUser(userId, roleId);

                        showInfo("用户信息更新成功!");
                        dialog.dispose();
                        refreshUserTable();

                        // 记录操作日志
                        recordUserChange(userId, "编辑用户",
                                "用户 " + currentUser.getFullName() + " 修改了用户信息: " + username);
                    } else {
                        showError("更新失败!");
                    }
                } else {
                    // 不更新密码，只更新基本信息
                    boolean updateSuccess = userDAO.updateUserBasicInfo(user);

                    if (updateSuccess) {
                        // 更新角色
                        Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
                        userDAO.assignRoleToUser(userId, roleId);

                        showInfo("用户信息更新成功!");
                        dialog.dispose();
                        refreshUserTable();

                        // 记录操作日志
                        recordUserChange(userId, "编辑用户",
                                "用户 " + currentUser.getFullName() + " 修改了用户信息: " + username);
                    } else {
                        showError("更新失败!");
                    }
                }
            } catch (SQLException ex) {
                showError("更新失败: " + ex.getMessage());
                ex.printStackTrace();
            } catch (NumberFormatException ex) {
                showError("数据格式错误: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(formPanel, BorderLayout.CENTER);
        centerPanel.add(readOnlyPanel, BorderLayout.SOUTH);

        dialog.add(centerPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);

    } catch (SQLException e) {
        showError("加载用户信息失败: " + e.getMessage());
        e.printStackTrace();
    }

}


//    private void showDeleteUserDialog() {
//        if (!canManageUsers) {
//            showError("您没有权限删除用户!");
//            return;
//        }
//
//        int selectedRow = userTable.getSelectedRow();
//        if (selectedRow == -1) {
//            showWarning("请先选择要删除的用户!");
//            return;
//        }
//
//        Long userId = (Long) userTable.getValueAt(selectedRow, 0);
//        String username = (String) userTable.getValueAt(selectedRow, 1);
//        String fullName = (String) userTable.getValueAt(selectedRow, 2);
//
//        // 防止删除当前登录用户
//        if (userId.equals(currentUser.getUserId())) {
//            showError("不能删除当前登录的用户!");
//            return;
//        }
//
//        try {
//            // 检查用户是否有关联的需求
//            if (hasUserRelatedRequirements(userId)) {
//                showError("该用户有关联的需求记录，无法删除！\n请先处理相关需求再尝试删除用户。");
//                return;
//            }
//
//            // 显示详细确认对话框
//            JPanel messagePanel = new JPanel(new BorderLayout(10, 10));
//
//            JLabel warningLabel = new JLabel("⚠️ 确定要删除以下用户吗？此操作不可恢复！", JLabel.CENTER);
//            warningLabel.setForeground(Color.RED);
//            warningLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
//
//            JPanel detailPanel = new JPanel(new GridLayout(4, 1, 5, 5));
//            detailPanel.setBorder(BorderFactory.createTitledBorder("用户详情"));
//            detailPanel.add(new JLabel("用户ID: " + userId));
//            detailPanel.add(new JLabel("用户名: " + username));
//            detailPanel.add(new JLabel("姓名: " + fullName));
//            detailPanel.add(new JLabel("创建时间: " + userTable.getValueAt(selectedRow, 6)));
//
//            messagePanel.add(warningLabel, BorderLayout.NORTH);
//            messagePanel.add(detailPanel, BorderLayout.CENTER);
//
//            int result = JOptionPane.showConfirmDialog(mainFrame,
//                    messagePanel,
//                    "确认删除用户",
//                    JOptionPane.YES_NO_OPTION,
//                    JOptionPane.WARNING_MESSAGE);
//
//            if (result == JOptionPane.YES_OPTION) {
//                // 执行删除
//                boolean success = userDAO.deleteUser(userId);
//                if (success) {
//                    showInfo("用户删除成功！");
//                    refreshUserTable();
//
//                    // 记录操作日志
//                    recordUserChange(userId, "删除用户",
//                            "用户 " + currentUser.getFullName() + " 删除了用户: " + username);
//                } else {
//                    showError("删除失败！");
//                }
//            }
//        } catch (SQLException e) {
//            showError("删除失败: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
private void showDeleteUserDialog() {
    // 使用RBAC权限检查
    if (!checkPermission("USER", "delete_user")) {
        showError("您没有权限删除用户!");
        return;
    }

    int selectedRow = userTable.getSelectedRow();
    if (selectedRow == -1) {
        showWarning("请先选择要删除的用户!");
        return;
    }

    Long userId = (Long) userTable.getValueAt(selectedRow, 0);
    String username = (String) userTable.getValueAt(selectedRow, 1);
    String fullName = (String) userTable.getValueAt(selectedRow, 2);

    // 防止删除当前登录用户
    if (userId.equals(currentUser.getUserId())) {
        showError("不能删除当前登录的用户!");
        return;
    }

    try {
        // 检查用户是否有关联的需求
        if (hasUserRelatedRequirements(userId)) {
            showError("该用户有关联的需求记录，无法删除！\n请先处理相关需求再尝试删除用户。");
            return;
        }

        // 显示详细确认对话框
        JPanel messagePanel = new JPanel(new BorderLayout(10, 10));

        JLabel warningLabel = new JLabel("⚠️ 确定要删除以下用户吗？此操作不可恢复！", JLabel.CENTER);
        warningLabel.setForeground(Color.RED);
        warningLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

        JPanel detailPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        detailPanel.setBorder(BorderFactory.createTitledBorder("用户详情"));
        detailPanel.add(new JLabel("用户ID: " + userId));
        detailPanel.add(new JLabel("用户名: " + username));
        detailPanel.add(new JLabel("姓名: " + fullName));
        detailPanel.add(new JLabel("创建时间: " + userTable.getValueAt(selectedRow, 6)));

        messagePanel.add(warningLabel, BorderLayout.NORTH);
        messagePanel.add(detailPanel, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(mainFrame,
                messagePanel,
                "确认删除用户",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            // 执行删除
            boolean success = userDAO.deleteUser(userId);
            if (success) {
                showInfo("用户删除成功！");
                refreshUserTable();

                // 记录操作日志
                recordUserChange(userId, "删除用户",
                        "用户 " + currentUser.getFullName() + " 删除了用户: " + username);
            } else {
                showError("删除失败！");
            }
        }
    } catch (SQLException e) {
        showError("删除失败: " + e.getMessage());
        e.printStackTrace();
    }

}

    /**
     * 检查用户是否有关联的需求
     */
    private boolean hasUserRelatedRequirements(Long userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Requirement WHERE created_by = ? OR assigned_to = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setLong(2, userId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    // 对话框方法 - 项目相关
//    private void showAddProjectDialog() {
//        if (!canManageProjects) {
//            showError("您没有权限创建项目!");
//            return;
//        }
//
//        JDialog dialog = new JDialog(mainFrame, "新建项目", true);
//        dialog.setSize(500, 400);
//        dialog.setLocationRelativeTo(mainFrame);
//        dialog.setLayout(new BorderLayout());
//
//        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
//        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//
//        JTextField nameField = new JTextField();
//        JTextArea descArea = new JTextArea(3, 20);
//        descArea.setLineWrap(true);
//        descArea.setWrapStyleWord(true);
//
//        // 日期选择器
//        JTextField startDateField = new JTextField();
//        startDateField.setText(java.time.LocalDate.now().toString());
//
//        JTextField endDateField = new JTextField();
//
//        // 状态选择框
//        JComboBox<Project.ProjectStatus> statusCombo = new JComboBox<>(Project.ProjectStatus.values());
//        statusCombo.setSelectedItem(Project.ProjectStatus.ACTIVE);
//
//        formPanel.add(new JLabel("项目名称:*"));
//        formPanel.add(nameField);
//        formPanel.add(new JLabel("项目描述:"));
//        formPanel.add(new JScrollPane(descArea));
//        formPanel.add(new JLabel("开始日期:*"));
//        formPanel.add(startDateField);
//        formPanel.add(new JLabel("结束日期:"));
//        formPanel.add(endDateField);
//        formPanel.add(new JLabel("状态:*"));
//        formPanel.add(statusCombo);
//
//        // 添加日期格式提示
//        JLabel dateHint = new JLabel("日期格式: YYYY-MM-DD (例如: 2024-01-15)");
//        dateHint.setForeground(Color.GRAY);
//        dateHint.setFont(new Font("微软雅黑", Font.PLAIN, 10));
//
//        JPanel buttonPanel = new JPanel();
//        JButton saveButton = createPrimaryButton("保存");
//        JButton cancelButton = createSecondaryButton("取消");
//
//        saveButton.addActionListener(e -> {
//            // 验证输入
//            String name = nameField.getText().trim();
//            String description = descArea.getText().trim();
//            String startDateStr = startDateField.getText().trim();
//            String endDateStr = endDateField.getText().trim();
//
//            if (name.isEmpty() || startDateStr.isEmpty()) {
//                showWarning("项目名称和开始日期为必填项!");
//                return;
//            }
//
//            try {
//                // 检查项目名称是否已存在
//                if (projectDAO.isProjectNameExists(name)) {
//                    showError("项目名称已存在!");
//                    return;
//                }
//
//                // 解析日期
//                java.time.LocalDate startDate = java.time.LocalDate.parse(startDateStr);
//                java.time.LocalDate endDate = null;
//
//                if (!endDateStr.isEmpty()) {
//                    endDate = java.time.LocalDate.parse(endDateStr);
//
//                    // 检查结束日期是否早于开始日期
//                    if (endDate.isBefore(startDate)) {
//                        showError("结束日期不能早于开始日期!");
//                        return;
//                    }
//                }
//
//                // 创建新项目
//                Project project = new Project(name, description, startDate, endDate);
//                project.setStatus((Project.ProjectStatus) statusCombo.getSelectedItem());
//
//                // 保存项目
//                Long projectId = projectDAO.createProject(project);
//                if (projectId != null) {
//                    showInfo("项目创建成功! 项目ID: " + projectId);
//                    dialog.dispose();
//                    refreshProjectTable();
//
//                    // 记录操作日志
//                    recordProjectChange(projectId, "新建项目",
//                            "用户 " + currentUser.getFullName() + " 创建了新项目: " + name);
//                } else {
//                    showError("创建项目失败!");
//                }
//            } catch (java.time.format.DateTimeParseException ex) {
//                showError("日期格式错误! 请使用 YYYY-MM-DD 格式");
//            } catch (SQLException ex) {
//                showError("创建失败: " + ex.getMessage());
//                ex.printStackTrace();
//            }
//        });
//
//        cancelButton.addActionListener(e -> dialog.dispose());
//
//        buttonPanel.add(saveButton);
//        buttonPanel.add(cancelButton);
//
//        JPanel mainPanel = new JPanel(new BorderLayout());
//        mainPanel.add(formPanel, BorderLayout.CENTER);
//        mainPanel.add(dateHint, BorderLayout.SOUTH);
//
//        dialog.add(mainPanel, BorderLayout.CENTER);
//        dialog.add(buttonPanel, BorderLayout.SOUTH);
//        dialog.setVisible(true);
//    }
    private void showAddProjectDialog() {
        // 使用RBAC权限检查
        if (!checkPermission("PROJECT", "create_project")) {
            showError("您没有权限创建项目!");
            return;
        }

        JDialog dialog = new JDialog(mainFrame, "新建项目", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField();
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        // 日期选择器
        JTextField startDateField = new JTextField();
        startDateField.setText(java.time.LocalDate.now().toString());

        JTextField endDateField = new JTextField();

        // 状态选择框
        JComboBox<Project.ProjectStatus> statusCombo = new JComboBox<>(Project.ProjectStatus.values());
        statusCombo.setSelectedItem(Project.ProjectStatus.ACTIVE);

        formPanel.add(new JLabel("项目名称:*"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("项目描述:"));
        formPanel.add(new JScrollPane(descArea));
        formPanel.add(new JLabel("开始日期:*"));
        formPanel.add(startDateField);
        formPanel.add(new JLabel("结束日期:"));
        formPanel.add(endDateField);
        formPanel.add(new JLabel("状态:*"));
        formPanel.add(statusCombo);

        // 添加日期格式提示
        JLabel dateHint = new JLabel("日期格式: YYYY-MM-DD (例如: 2024-01-15)");
        dateHint.setForeground(Color.GRAY);
        dateHint.setFont(new Font("微软雅黑", Font.PLAIN, 10));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = createPrimaryButton("保存");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            // 验证输入
            String name = nameField.getText().trim();
            String description = descArea.getText().trim();
            String startDateStr = startDateField.getText().trim();
            String endDateStr = endDateField.getText().trim();

            if (name.isEmpty() || startDateStr.isEmpty()) {
                showWarning("项目名称和开始日期为必填项!");
                return;
            }

            try {
                // 检查项目名称是否已存在
                if (projectDAO.isProjectNameExists(name)) {
                    showError("项目名称已存在!");
                    return;
                }

                // 解析日期
                java.time.LocalDate startDate = java.time.LocalDate.parse(startDateStr);
                java.time.LocalDate endDate = null;

                if (!endDateStr.isEmpty()) {
                    endDate = java.time.LocalDate.parse(endDateStr);

                    // 检查结束日期是否早于开始日期
                    if (endDate.isBefore(startDate)) {
                        showError("结束日期不能早于开始日期!");
                        return;
                    }
                }

                // 创建新项目
                Project project = new Project(name, description, startDate, endDate);
                project.setStatus((Project.ProjectStatus) statusCombo.getSelectedItem());

                // 保存项目
                Long projectId = projectDAO.createProject(project);
                if (projectId != null) {
                    showInfo("项目创建成功! 项目ID: " + projectId);
                    dialog.dispose();
                    refreshProjectTable();

                    // 记录操作日志
                    recordProjectChange(projectId, "新建项目",
                            "用户 " + currentUser.getFullName() + " 创建了新项目: " + name);
                } else {
                    showError("创建项目失败!");
                }
            } catch (java.time.format.DateTimeParseException ex) {
                showError("日期格式错误! 请使用 YYYY-MM-DD 格式");
            } catch (SQLException ex) {
                showError("创建失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(dateHint, BorderLayout.SOUTH);

        dialog.add(mainPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);

    }

//    private void showEditProjectDialog() {
//        if (!canManageProjects) {
//            showError("您没有权限编辑项目!");
//            return;
//        }
//
//        int selectedRow = projectTable.getSelectedRow();
//        if (selectedRow == -1) {
//            showWarning("请先选择要编辑的项目!");
//            return;
//        }
//
//        Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);
//
//        try {
//            // 获取项目详情
//            Project project = projectDAO.getProjectById(projectId);
//            if (project == null) {
//                showError("未找到项目信息!");
//                return;
//            }
//
//            // 创建编辑对话框
//            JDialog dialog = new JDialog(mainFrame, "编辑项目 - " + project.getName(), true);
//            dialog.setSize(500, 450);
//            dialog.setLocationRelativeTo(mainFrame);
//            dialog.setLayout(new BorderLayout());
//
//            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
//            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
//
//            JTextField nameField = new JTextField(project.getName());
//            JTextArea descArea = new JTextArea(project.getDescription(), 3, 20);
//            descArea.setLineWrap(true);
//            descArea.setWrapStyleWord(true);
//
//            // 日期字段
//            JTextField startDateField = new JTextField();
//            if (project.getStartDate() != null) {
//                startDateField.setText(project.getStartDate().toString().replace("T"," "));
//            }
//
//            JTextField endDateField = new JTextField();
//            if (project.getEndDate() != null) {
//                endDateField.setText(project.getEndDate().toString().replace("T"," "));
//            }
//
//            // 状态选择框
//            JComboBox<Project.ProjectStatus> statusCombo = new JComboBox<>(Project.ProjectStatus.values());
//            statusCombo.setSelectedItem(project.getStatus());
//
//            formPanel.add(new JLabel("项目名称:*"));
//            formPanel.add(nameField);
//            formPanel.add(new JLabel("项目描述:"));
//            formPanel.add(new JScrollPane(descArea));
//            formPanel.add(new JLabel("开始日期:*"));
//            formPanel.add(startDateField);
//            formPanel.add(new JLabel("结束日期:"));
//            formPanel.add(endDateField);
//            formPanel.add(new JLabel("状态:*"));
//            formPanel.add(statusCombo);
//
//            // 显示只读信息和统计
//            JPanel infoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
//            infoPanel.setBorder(BorderFactory.createTitledBorder("项目信息"));
//
//            int requirementCount = projectDAO.getRequirementCountByProject(projectId);
//
//            infoPanel.add(new JLabel("项目ID:"));
//            infoPanel.add(new JLabel(project.getProjectId().toString()));
//            infoPanel.add(new JLabel("需求数量:"));
//            infoPanel.add(new JLabel(String.valueOf(requirementCount)));
//
//            // 日期格式提示
//            JLabel dateHint = new JLabel("日期格式: YYYY-MM-DD (例如: 2024-01-15)");
//            dateHint.setForeground(Color.GRAY);
//            dateHint.setFont(new Font("微软雅黑", Font.PLAIN, 10));
//
//            JPanel buttonPanel = new JPanel();
//            JButton saveButton = createPrimaryButton("保存修改");
//            JButton cancelButton = createSecondaryButton("取消");
//
//            saveButton.addActionListener(e -> {
//                // 验证输入
//                String name = nameField.getText().trim();
//                String description = descArea.getText().trim();
//                String startDateStr = startDateField.getText().trim();
//                String endDateStr = endDateField.getText().trim();
//
//                if (name.isEmpty() || startDateStr.isEmpty()) {
//                    showWarning("项目名称和开始日期为必填项!");
//                    return;
//                }
//
//                try {
//                    // 检查项目名称是否已存在（排除当前项目）
//                    if (projectDAO.isProjectNameExists(name, projectId)) {
//                        showError("项目名称已存在!");
//                        return;
//                    }
//
//                    // 解析日期
//                    java.time.LocalDate startDate = java.time.LocalDate.parse(startDateStr);
//                    java.time.LocalDate endDate = null;
//
//                    if (!endDateStr.isEmpty()) {
//                        endDate = java.time.LocalDate.parse(endDateStr);
//
//                        // 检查结束日期是否早于开始日期
//                        if (endDate.isBefore(startDate)) {
//                            showError("结束日期不能早于开始日期!");
//                            return;
//                        }
//                    }
//
//                    // 更新项目信息
//                    project.setName(name);
//                    project.setDescription(description);
//                    project.setStartDate(startDate);
//                    project.setEndDate(endDate);
//                    project.setStatus((Project.ProjectStatus) statusCombo.getSelectedItem());
//
//                    // 更新项目
//                    boolean success = projectDAO.updateProject(project);
//                    if (success) {
//                        showInfo("项目信息更新成功!");
//                        dialog.dispose();
//                        refreshProjectTable();
//
//                        // 记录操作日志
//                        recordProjectChange(projectId, "编辑项目",
//                                "用户 " + currentUser.getFullName() + " 修改了项目信息: " + name);
//                    } else {
//                        showError("更新失败!");
//                    }
//                } catch (java.time.format.DateTimeParseException ex) {
//                    showError("日期格式错误! 请使用 YYYY-MM-DD 格式");
//                } catch (SQLException ex) {
//                    showError("更新失败: " + ex.getMessage());
//                    ex.printStackTrace();
//                }
//            });
//
//            cancelButton.addActionListener(e -> dialog.dispose());
//
//            buttonPanel.add(saveButton);
//            buttonPanel.add(cancelButton);
//
//            JPanel centerPanel = new JPanel(new BorderLayout());
//            centerPanel.add(formPanel, BorderLayout.CENTER);
//
//            JPanel southPanel = new JPanel(new BorderLayout());
//            southPanel.add(infoPanel, BorderLayout.NORTH);
//            southPanel.add(dateHint, BorderLayout.SOUTH);
//
//            centerPanel.add(southPanel, BorderLayout.SOUTH);
//
//            dialog.add(centerPanel, BorderLayout.CENTER);
//            dialog.add(buttonPanel, BorderLayout.SOUTH);
//            dialog.setVisible(true);
//
//        } catch (SQLException e) {
//            showError("加载项目信息失败: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
private void showEditProjectDialog() {
    // 使用RBAC权限检查
    if (!checkPermission("PROJECT", "update_project")) {
        showError("您没有权限编辑项目!");
        return;
    }

    int selectedRow = projectTable.getSelectedRow();
    if (selectedRow == -1) {
        showWarning("请先选择要编辑的项目!");
        return;
    }

    Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);

    try {
        // 获取项目详情
        Project project = projectDAO.getProjectById(projectId);
        if (project == null) {
            showError("未找到项目信息!");
            return;
        }

        // 创建编辑对话框
        JDialog dialog = new JDialog(mainFrame, "编辑项目 - " + project.getName(), true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField(project.getName());
        JTextArea descArea = new JTextArea(project.getDescription(), 3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        // 日期字段
        JTextField startDateField = new JTextField();
        if (project.getStartDate() != null) {
            startDateField.setText(project.getStartDate().toString().replace("T"," "));
        }

        JTextField endDateField = new JTextField();
        if (project.getEndDate() != null) {
            endDateField.setText(project.getEndDate().toString().replace("T"," "));
        }

        // 状态选择框
        JComboBox<Project.ProjectStatus> statusCombo = new JComboBox<>(Project.ProjectStatus.values());
        statusCombo.setSelectedItem(project.getStatus());

        formPanel.add(new JLabel("项目名称:*"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("项目描述:"));
        formPanel.add(new JScrollPane(descArea));
        formPanel.add(new JLabel("开始日期:*"));
        formPanel.add(startDateField);
        formPanel.add(new JLabel("结束日期:"));
        formPanel.add(endDateField);
        formPanel.add(new JLabel("状态:*"));
        formPanel.add(statusCombo);

        // 显示只读信息和统计
        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        infoPanel.setBorder(BorderFactory.createTitledBorder("项目信息"));

        int requirementCount = projectDAO.getRequirementCountByProject(projectId);

        infoPanel.add(new JLabel("项目ID:"));
        infoPanel.add(new JLabel(project.getProjectId().toString()));
        infoPanel.add(new JLabel("需求数量:"));
        infoPanel.add(new JLabel(String.valueOf(requirementCount)));

        // 日期格式提示
        JLabel dateHint = new JLabel("日期格式: YYYY-MM-DD (例如: 2024-01-15)");
        dateHint.setForeground(Color.GRAY);
        dateHint.setFont(new Font("微软雅黑", Font.PLAIN, 10));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = createPrimaryButton("保存修改");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            // 验证输入
            String name = nameField.getText().trim();
            String description = descArea.getText().trim();
            String startDateStr = startDateField.getText().trim();
            String endDateStr = endDateField.getText().trim();

            if (name.isEmpty() || startDateStr.isEmpty()) {
                showWarning("项目名称和开始日期为必填项!");
                return;
            }

            try {
                // 检查项目名称是否已存在（排除当前项目）
                if (projectDAO.isProjectNameExists(name, projectId)) {
                    showError("项目名称已存在!");
                    return;
                }

                // 解析日期
                java.time.LocalDate startDate = java.time.LocalDate.parse(startDateStr);
                java.time.LocalDate endDate = null;

                if (!endDateStr.isEmpty()) {
                    endDate = java.time.LocalDate.parse(endDateStr);

                    // 检查结束日期是否早于开始日期
                    if (endDate.isBefore(startDate)) {
                        showError("结束日期不能早于开始日期!");
                        return;
                    }
                }

                // 更新项目信息
                project.setName(name);
                project.setDescription(description);
                project.setStartDate(startDate);
                project.setEndDate(endDate);
                project.setStatus((Project.ProjectStatus) statusCombo.getSelectedItem());

                // 更新项目
                boolean success = projectDAO.updateProject(project);
                if (success) {
                    showInfo("项目信息更新成功!");
                    dialog.dispose();
                    refreshProjectTable();

                    // 记录操作日志
                    recordProjectChange(projectId, "编辑项目",
                            "用户 " + currentUser.getFullName() + " 修改了项目信息: " + name);
                } else {
                    showError("更新失败!");
                }
            } catch (java.time.format.DateTimeParseException ex) {
                showError("日期格式错误! 请使用 YYYY-MM-DD 格式");
            } catch (SQLException ex) {
                showError("更新失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(formPanel, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(infoPanel, BorderLayout.NORTH);
        southPanel.add(dateHint, BorderLayout.SOUTH);

        centerPanel.add(southPanel, BorderLayout.SOUTH);

        dialog.add(centerPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);

    } catch (SQLException e) {
        showError("加载项目信息失败: " + e.getMessage());
        e.printStackTrace();
    }

}

//    private void showDeleteProjectDialog() {
//        if (!canManageProjects) {
//            showError("您没有权限删除项目!");
//            return;
//        }
//
//        int selectedRow = projectTable.getSelectedRow();
//        if (selectedRow == -1) {
//            showWarning("请先选择要删除的项目!");
//            return;
//        }
//
//        Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);
//        String projectName = (String) projectTable.getValueAt(selectedRow, 1);
//
//        try {
//            // 检查项目是否有关联的需求
//            if (projectDAO.hasProjectRelatedRequirements(projectId)) {
//                int requirementCount = projectDAO.getRequirementCountByProject(projectId);
//                showError("该项目有 " + requirementCount + " 个关联的需求记录，无法删除！\n请先处理相关需求再尝试删除项目。");
//                return;
//            }
//
//            // 显示详细确认对话框
//            JPanel messagePanel = new JPanel(new BorderLayout(10, 10));
//
//            JLabel warningLabel = new JLabel("⚠️ 确定要删除以下项目吗？此操作不可恢复！", JLabel.CENTER);
//            warningLabel.setForeground(Color.RED);
//            warningLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
//
//            JPanel detailPanel = new JPanel(new GridLayout(4, 1, 5, 5));
//            detailPanel.setBorder(BorderFactory.createTitledBorder("项目详情"));
//            detailPanel.add(new JLabel("项目ID: " + projectId));
//            detailPanel.add(new JLabel("项目名称: " + projectName));
//            detailPanel.add(new JLabel("开始日期: " + projectTable.getValueAt(selectedRow, 3)));
//            detailPanel.add(new JLabel("状态: " + projectTable.getValueAt(selectedRow, 5)));
//
//            messagePanel.add(warningLabel, BorderLayout.NORTH);
//            messagePanel.add(detailPanel, BorderLayout.CENTER);
//
//            int result = JOptionPane.showConfirmDialog(mainFrame,
//                    messagePanel,
//                    "确认删除项目",
//                    JOptionPane.YES_NO_OPTION,
//                    JOptionPane.WARNING_MESSAGE);
//
//            if (result == JOptionPane.YES_OPTION) {
//                // 执行删除
//                boolean success = projectDAO.deleteProject(projectId);
//                if (success) {
//                    showInfo("项目删除成功！");
//                    refreshProjectTable();
//
//                    // 记录操作日志
//                    recordProjectChange(projectId, "删除项目",
//                            "用户 " + currentUser.getFullName() + " 删除了项目: " + projectName);
//                } else {
//                    showError("删除失败！");
//                }
//            }
//        } catch (SQLException e) {
//            showError("删除失败: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
private void showDeleteProjectDialog() {
    // 使用RBAC权限检查
    if (!checkPermission("PROJECT", "delete_project")) {
        showError("您没有权限删除项目!");
        return;
    }

    int selectedRow = projectTable.getSelectedRow();
    if (selectedRow == -1) {
        showWarning("请先选择要删除的项目!");
        return;
    }

    Long projectId = (Long) projectTable.getValueAt(selectedRow, 0);
    String projectName = (String) projectTable.getValueAt(selectedRow, 1);

    try {
        // 检查项目是否有关联的需求
        if (projectDAO.hasProjectRelatedRequirements(projectId)) {
            int requirementCount = projectDAO.getRequirementCountByProject(projectId);
            showError("该项目有 " + requirementCount + " 个关联的需求记录，无法删除！\n请先处理相关需求再尝试删除项目。");
            return;
        }

        // 显示详细确认对话框
        JPanel messagePanel = new JPanel(new BorderLayout(10, 10));

        JLabel warningLabel = new JLabel("⚠️ 确定要删除以下项目吗？此操作不可恢复！", JLabel.CENTER);
        warningLabel.setForeground(Color.RED);
        warningLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));

        JPanel detailPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        detailPanel.setBorder(BorderFactory.createTitledBorder("项目详情"));
        detailPanel.add(new JLabel("项目ID: " + projectId));
        detailPanel.add(new JLabel("项目名称: " + projectName));
        detailPanel.add(new JLabel("开始日期: " + projectTable.getValueAt(selectedRow, 3)));
        detailPanel.add(new JLabel("状态: " + projectTable.getValueAt(selectedRow, 5)));

        messagePanel.add(warningLabel, BorderLayout.NORTH);
        messagePanel.add(detailPanel, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(mainFrame,
                messagePanel,
                "确认删除项目",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            // 执行删除
            boolean success = projectDAO.deleteProject(projectId);
            if (success) {
                showInfo("项目删除成功！");
                refreshProjectTable();

                // 记录操作日志
                recordProjectChange(projectId, "删除项目",
                        "用户 " + currentUser.getFullName() + " 删除了项目: " + projectName);
            } else {
                showError("删除失败！");
            }
        }
    } catch (SQLException e) {
        showError("删除失败: " + e.getMessage());
        e.printStackTrace();
    }

}

    /**
     * 记录项目变更日志
     */
    private void recordProjectChange(Long projectId, String changeType, String description) {
        try {
            String sql = "INSERT INTO ProjectChange (project_id, changed_by, change_type, reason) VALUES (?, ?, ?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setLong(1, projectId);
                pstmt.setLong(2, currentUser.getUserId());
                pstmt.setString(3, changeType);
                pstmt.setString(4, description);
                pstmt.executeUpdate();
            }
            System.out.println("✅ 记录项目变更: " + description);
        } catch (SQLException e) {
            System.err.println("❌ 记录项目变更日志失败: " + e.getMessage());
        }
    }

    // 系统管理对话框
    private void showRoleManagementDialog() {
        if (!canManageUsers) {
            showError("您没有系统管理权限!");
            return;
        }

        JDialog dialog = new JDialog(mainFrame, "角色权限管理", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            // 获取所有角色和权限
            List<Role> roles = userDAO.getAllRoles();
            List<Permission> allPermissions = userDAO.getAllPermissions();

            // 主面板
            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            // 左侧角色列表
            JPanel rolePanel = new JPanel(new BorderLayout());
            rolePanel.setBorder(BorderFactory.createTitledBorder("角色列表"));

            DefaultListModel<String> roleListModel = new DefaultListModel<>();
            Map<Long, Role> roleMap = new HashMap<>(); // 用于快速查找角色

            for (Role role : roles) {
                roleListModel.addElement(role.getRoleId() + " - " + role.getRoleName());
                roleMap.put(role.getRoleId(), role);
            }

            JList<String> roleList = new JList<>(roleListModel);
            roleList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            roleList.setFont(new Font("微软雅黑", Font.PLAIN, 12));

            JScrollPane roleScrollPane = new JScrollPane(roleList);
            roleScrollPane.setPreferredSize(new Dimension(200, 0));
            rolePanel.add(roleScrollPane, BorderLayout.CENTER);

            // 右侧权限面板
            JPanel permissionPanel = new JPanel(new BorderLayout());
            permissionPanel.setBorder(BorderFactory.createTitledBorder("权限设置"));

            // 权限表格 - 修正列定义
            String[] columnNames = {"选择", "模块", "操作", "描述", "权限ID"}; // 添加权限ID列但隐藏
            DefaultTableModel permissionModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    return columnIndex == 0 ? Boolean.class : String.class;
                }

                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 0; // 只有选择列可编辑
                }
            };

            JTable permissionTable = new JTable(permissionModel);

            // 设置列宽并隐藏权限ID列
            permissionTable.getColumnModel().getColumn(0).setPreferredWidth(50);
            permissionTable.getColumnModel().getColumn(1).setPreferredWidth(100);
            permissionTable.getColumnModel().getColumn(2).setPreferredWidth(80);
            permissionTable.getColumnModel().getColumn(3).setPreferredWidth(200);
            permissionTable.getColumnModel().getColumn(4).setMinWidth(0); // 隐藏权限ID列
            permissionTable.getColumnModel().getColumn(4).setMaxWidth(0);
            permissionTable.getColumnModel().getColumn(4).setWidth(0);

            JScrollPane permissionScrollPane = new JScrollPane(permissionTable);
            permissionPanel.add(permissionScrollPane, BorderLayout.CENTER);

            // 角色信息面板
            JPanel roleInfoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
            roleInfoPanel.setBorder(BorderFactory.createTitledBorder("角色信息"));

            JLabel roleIdLabel = new JLabel("角色ID:");
            JLabel roleIdValue = new JLabel("未选择");
            JLabel roleNameLabel = new JLabel("角色名称:");
            JLabel roleNameValue = new JLabel("未选择");
            JLabel roleDescLabel = new JLabel("角色描述:");
            JLabel roleDescValue = new JLabel("未选择");
            JLabel permCountLabel = new JLabel("权限数量:");
            JLabel permCountValue = new JLabel("0");

            roleInfoPanel.add(roleIdLabel);
            roleInfoPanel.add(roleIdValue);
            roleInfoPanel.add(roleNameLabel);
            roleInfoPanel.add(roleNameValue);
            roleInfoPanel.add(roleDescLabel);
            roleInfoPanel.add(roleDescValue);
            roleInfoPanel.add(permCountLabel);
            roleInfoPanel.add(permCountValue);

            permissionPanel.add(roleInfoPanel, BorderLayout.NORTH);

            // 按钮面板
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton saveButton = createPrimaryButton("保存权限设置");
            JButton selectAllButton = createSecondaryButton("全选");
            JButton clearAllButton = createSecondaryButton("清空");
            JButton closeButton = createSecondaryButton("关闭");

            buttonPanel.add(selectAllButton);
            buttonPanel.add(clearAllButton);
            buttonPanel.add(saveButton);
            buttonPanel.add(closeButton);

            // 布局组合
            JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, rolePanel, permissionPanel);
            splitPane.setDividerLocation(250);
            splitPane.setResizeWeight(0.3);

            mainPanel.add(splitPane, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            // 存储权限映射，用于快速查找
            Map<Integer, Long> rowToPermIdMap = new HashMap<>();

            // 初始化权限表格
            refreshPermissionTable(permissionModel, allPermissions, null, rowToPermIdMap);

            // 事件处理
            roleList.addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && roleList.getSelectedValue() != null) {
                    String selectedRole = roleList.getSelectedValue();
                    Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);

                    try {
                        // 更新角色信息
                        Role role = roleMap.get(roleId);

                        if (role != null) {
                            roleIdValue.setText(role.getRoleId().toString());
                            roleNameValue.setText(role.getRoleName());
                            roleDescValue.setText(role.getDescription() != null ? role.getDescription() : "无描述");

                            // 获取角色权限
                            List<Permission> rolePermissions = userDAO.getPermissionsByRole(roleId);
                            Map<String, Integer> stats = userDAO.getRolePermissionStats(roleId);
                            permCountValue.setText(stats.getOrDefault("total", 0) + " 个权限");

                            // 更新权限表格
                            refreshPermissionTable(permissionModel, allPermissions, rolePermissions, rowToPermIdMap);
                        }
                    } catch (SQLException ex) {
                        showError("加载角色权限失败: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }
            });

            selectAllButton.addActionListener(e -> {
                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    permissionModel.setValueAt(true, i, 0);
                }
            });

            clearAllButton.addActionListener(e -> {
                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    permissionModel.setValueAt(false, i, 0);
                }
            });

            // 修正保存按钮的事件处理
            saveButton.addActionListener(e -> {
                if (roleList.getSelectedValue() == null) {
                    showWarning("请先选择一个角色!");
                    return;
                }

                String selectedRole = roleList.getSelectedValue();
                Long roleId = Long.parseLong(selectedRole.split(" - ")[0]);
                String roleName = selectedRole.split(" - ")[1];

                try {
                    // 收集选中的权限ID - 修正索引问题
                    List<Long> selectedPermissionIds = new ArrayList<>();
                    for (int i = 0; i < permissionModel.getRowCount(); i++) {
                        Boolean isSelected = (Boolean) permissionModel.getValueAt(i, 0);
                        if (isSelected != null && isSelected) {
                            // 从映射中获取权限ID，而不是直接从表格获取
                            Long permId = rowToPermIdMap.get(i);
                            if (permId != null) {
                                selectedPermissionIds.add(permId);
                            }
                        }
                    }

                    System.out.println("为角色 " + roleName + " 选中的权限数量: " + selectedPermissionIds.size());

                    // 更新权限
                    boolean success = userDAO.updateRolePermissions(roleId, selectedPermissionIds, currentUser.getUserId());
                    if (success) {
                        showInfo("角色 '" + roleName + "' 的权限设置已保存!");

                        // 刷新显示
                        List<Permission> rolePermissions = userDAO.getPermissionsByRole(roleId);
                        Map<String, Integer> stats = userDAO.getRolePermissionStats(roleId);
                        permCountValue.setText(stats.getOrDefault("total", 0) + " 个权限");
                        refreshPermissionTable(permissionModel, allPermissions, rolePermissions, rowToPermIdMap);

                        // 记录操作日志
                        recordSystemChange("角色权限管理",
                                "用户 " + currentUser.getFullName() + " 更新了角色 '" + roleName + "' 的权限");
                    } else {
                        showError("保存失败!");
                    }
                } catch (SQLException ex) {
                    showError("保存失败: " + ex.getMessage());
                    ex.printStackTrace();
                }
            });

            closeButton.addActionListener(e -> dialog.dispose());

            dialog.add(mainPanel);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载角色权限数据失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 刷新权限表格（修正版）
     */


    /**
     * 刷新权限表格
     */
//    private void refreshPermissionTable(DefaultTableModel model, List<Permission> allPermissions, List<Permission> rolePermissions) {
//        model.setRowCount(0);
//
//        // 创建权限映射，便于快速查找
//        Map<Long, Boolean> permissionMap = new HashMap<>();
//        if (rolePermissions != null) {
//            for (Permission perm : rolePermissions) {
//                permissionMap.put(perm.getPermId(), true);
//            }
//        }
//
//        for (Permission perm : allPermissions) {
//            boolean isGranted = permissionMap.getOrDefault(perm.getPermId(), false);
//            model.addRow(new Object[]{
//                    isGranted,
//                    perm.getModuleName(),
//                    perm.getAction(),
//                    perm.getDescription(),
//                    perm.getPermId() // 隐藏列，用于存储权限ID
//            });
//        }
//    }
    // 辅助方法实现
    private void refreshPermissionTable(DefaultTableModel model, List<Permission> allPermissions,
                                        List<Permission> rolePermissions, Map<Integer, Long> rowToPermIdMap) {
        model.setRowCount(0);
        rowToPermIdMap.clear();

        // 创建权限映射，便于快速查找
        Map<Long, Boolean> permissionMap = new HashMap<>();
        if (rolePermissions != null) {
            for (Permission perm : rolePermissions) {
                permissionMap.put(perm.getPermId(), true);
            }
        }

        // 按模块分组显示权限
        Map<String, List<Permission>> modulePermissions = new HashMap<>();
        for (Permission perm : allPermissions) {
            modulePermissions
                    .computeIfAbsent(perm.getModuleName(), k -> new ArrayList<>())
                    .add(perm);
        }

        int rowIndex = 0;
        for (Map.Entry<String, List<Permission>> entry : modulePermissions.entrySet()) {
            for (Permission perm : entry.getValue()) {
                boolean isGranted = permissionMap.getOrDefault(perm.getPermId(), false);
                model.addRow(new Object[]{
                        isGranted,
                        entry.getKey(),
                        perm.getAction(),
                        perm.getDescription(),
                        perm.getPermId()
                });
                rowToPermIdMap.put(rowIndex, perm.getPermId());
                rowIndex++;
            }
        }
    }

    /**
     * 记录系统变更日志
     */
    private void recordSystemChange(String changeType, String description) {
        try {
            String sql = "INSERT INTO SystemChange (changed_by, change_type, reason) VALUES (?, ?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setLong(1, currentUser.getUserId());
                pstmt.setString(2, changeType);
                pstmt.setString(3, description);
                pstmt.executeUpdate();
            }
            System.out.println("✅ 记录系统变更: " + description);
        } catch (SQLException e) {
            System.err.println("❌ 记录系统变更日志失败: " + e.getMessage());
        }
    }
    private Long getRoleIdByName(String roleName, List<Role> roles) {
        for (Role role : roles) {
            if (role.getRoleName().equals(roleName)) {
                return role.getRoleId();
            }
        }
        return null;
    }

    private int getUserCountByRole(Long roleId) throws SQLException {
        String sql = "SELECT COUNT(*) as user_count FROM UserRole WHERE role_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, roleId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() ? rs.getInt("user_count") : 0;
        }
    }

    private String getDataScopeInfo(Long roleId) throws SQLException {
        String[] modules = {"USER", "REQUIREMENT", "PROJECT"};
        StringBuilder info = new StringBuilder();

        for (String module : modules) {
            DataScope scope = userDAO.getRoleDataScope(roleId, module);
            if (scope != null) {
                if (info.length() > 0) info.append(", ");
                info.append(module).append(":").append(scope.getScopeCode());
            }
        }

        return info.length() > 0 ? info.toString() : "默认";
    }
    /**
     * 显示新增角色对话框（完整实现）
     */
    private void showAddRoleDialog(DefaultListModel<String> roleListModel, Map<Long, Role> roleMap) {
        JDialog dialog = new JDialog(mainFrame, "新增角色", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 表单面板
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));

        JTextField nameField = new JTextField();
        JTextArea descArea = new JTextArea(4, 30);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        // 权限选择面板
        JPanel permissionPanel = new JPanel(new BorderLayout());
        permissionPanel.setBorder(BorderFactory.createTitledBorder("选择权限"));

        try {
            // 获取所有权限
            List<Permission> allPermissions = userDAO.getAllPermissions();

            // 按模块分组
            Map<String, List<Permission>> modulePermissions = new HashMap<>();
            for (Permission perm : allPermissions) {
                modulePermissions
                        .computeIfAbsent(perm.getModuleName(), k -> new ArrayList<>())
                        .add(perm);
            }

            // 创建权限选择表格
            String[] columnNames = {"选择", "模块", "操作", "描述"};
            DefaultTableModel permissionModel = new DefaultTableModel(columnNames, 0) {
                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    return columnIndex == 0 ? Boolean.class : String.class;
                }

                @Override
                public boolean isCellEditable(int row, int column) {
                    return column == 0;
                }
            };

            // 填充权限数据
            for (Map.Entry<String, List<Permission>> entry : modulePermissions.entrySet()) {
                for (Permission perm : entry.getValue()) {
                    permissionModel.addRow(new Object[]{
                            false,
                            entry.getKey(),
                            perm.getAction(),
                            perm.getDescription()
                    });
                }
            }

            JTable permissionTable = new JTable(permissionModel);
            permissionTable.getColumnModel().getColumn(0).setPreferredWidth(50);
            permissionTable.getColumnModel().getColumn(1).setPreferredWidth(100);
            permissionTable.getColumnModel().getColumn(2).setPreferredWidth(80);
            permissionTable.getColumnModel().getColumn(3).setPreferredWidth(200);

            JScrollPane permissionScrollPane = new JScrollPane(permissionTable);
            permissionScrollPane.setPreferredSize(new Dimension(450, 200));
            permissionPanel.add(permissionScrollPane, BorderLayout.CENTER);

            // 权限操作按钮
            JPanel permButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton selectAllButton = createSecondaryButton("全选");
            JButton clearAllButton = createSecondaryButton("清空");

            selectAllButton.addActionListener(e -> {
                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    permissionModel.setValueAt(true, i, 0);
                }
            });

            clearAllButton.addActionListener(e -> {
                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    permissionModel.setValueAt(false, i, 0);
                }
            });

            permButtonPanel.add(selectAllButton);
            permButtonPanel.add(clearAllButton);
            permissionPanel.add(permButtonPanel, BorderLayout.SOUTH);

        } catch (SQLException e) {
            showError("加载权限数据失败: " + e.getMessage());
            permissionPanel.add(new JLabel("加载权限失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        // 基本信息表单
        formPanel.add(new JLabel("角色名称:*"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("角色描述:"));
        formPanel.add(new JScrollPane(descArea));

        // 数据范围选择
        JPanel dataScopePanel = new JPanel(new BorderLayout());
        dataScopePanel.setBorder(BorderFactory.createTitledBorder("数据范围设置"));

        try {
            List<DataScope> dataScopes = userDAO.getAllDataScopes();
            String[] modules = {"USER", "REQUIREMENT", "PROJECT", "SYSTEM"};

            JPanel scopePanel = new JPanel(new GridLayout(modules.length + 1, 2, 5, 5));
            scopePanel.add(new JLabel("模块"));
            scopePanel.add(new JLabel("数据范围"));

            Map<String, JComboBox<DataScope>> scopeComboBoxes = new HashMap<>();

            for (String module : modules) {
                scopePanel.add(new JLabel(module + ":"));
                JComboBox<DataScope> scopeCombo = new JComboBox<>(dataScopes.toArray(new DataScope[0]));
                // 默认选择个人数据范围
                for (int i = 0; i < dataScopes.size(); i++) {
                    if ("SELF".equals(dataScopes.get(i).getScopeCode())) {
                        scopeCombo.setSelectedIndex(i);
                        break;
                    }
                }
                scopeComboBoxes.put(module, scopeCombo);
                scopePanel.add(scopeCombo);
            }

            dataScopePanel.add(scopePanel, BorderLayout.CENTER);

        } catch (SQLException e) {
            dataScopePanel.add(new JLabel("加载数据范围失败: " + e.getMessage(), JLabel.CENTER), BorderLayout.CENTER);
        }

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = createPrimaryButton("保存角色");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String roleName = nameField.getText().trim();
            String description = descArea.getText().trim();

            if (roleName.isEmpty()) {
                showWarning("角色名称不能为空!");
                nameField.requestFocus();
                return;
            }

            if (roleName.length() > 50) {
                showWarning("角色名称不能超过50个字符!");
                nameField.requestFocus();
                return;
            }

            try {
                // 检查角色名称是否已存在
                if (userDAO.isRoleNameExists(roleName, null)) {
                    showError("角色名称已存在!");
                    nameField.requestFocus();
                    return;
                }

                // 收集选中的权限
                List<Long> selectedPermissionIds = new ArrayList<>();
                DefaultTableModel permissionModel = (DefaultTableModel) ((JTable) ((JScrollPane) permissionPanel.getComponent(0)).getViewport().getView()).getModel();

                for (int i = 0; i < permissionModel.getRowCount(); i++) {
                    Boolean isSelected = (Boolean) permissionModel.getValueAt(i, 0);
                    if (isSelected != null && isSelected) {
                        // 获取权限ID - 需要从数据库中查找对应的权限ID
                        String module = (String) permissionModel.getValueAt(i, 1);
                        String action = (String) permissionModel.getValueAt(i, 2);

                        // 在实际应用中，这里应该根据模块和操作查找权限ID
                        // 为了简化，我们暂时使用一个占位符方法
                        Long permId = findPermissionId(module, action);
                        if (permId != null) {
                            selectedPermissionIds.add(permId);
                        }
                    }
                }

                // 创建新角色
                Long roleId = userDAO.createRole(roleName, description);
                if (roleId != null) {
                    // 为角色分配权限
                    if (!selectedPermissionIds.isEmpty()) {
                        userDAO.updateRolePermissions(roleId, selectedPermissionIds, currentUser.getUserId());
                    }

                    // 设置数据范围
                    try {
                        setRoleDataScopes(roleId, dataScopePanel);
                    } catch (SQLException ex) {
                        System.err.println("设置数据范围失败: " + ex.getMessage());
                    }

                    showInfo("角色 '" + roleName + "' 创建成功! 角色ID: " + roleId);

                    // 刷新角色列表
                    refreshRoleList(roleListModel, roleMap);

                    dialog.dispose();

                    // 记录操作日志
                    recordSystemChange("新增角色",
                            "用户 " + currentUser.getFullName() + " 创建了新角色: " + roleName +
                                    " (权限数量: " + selectedPermissionIds.size() + ")");
                } else {
                    showError("创建角色失败!");
                }
            } catch (SQLException ex) {
                showError("创建失败: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        // 布局组合
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.add(formPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.add(formContainer);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(permissionPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(dataScopePanel);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    /**
     * 根据模块和操作查找权限ID
     */
    private Long findPermissionId(String module, String action) {
        try {
            List<Permission> allPermissions = userDAO.getAllPermissions();
            for (Permission perm : allPermissions) {
                if (perm.getModuleName().equals(module) && perm.getAction().equals(action)) {
                    return perm.getPermId();
                }
            }
        } catch (SQLException e) {
            System.err.println("查找权限ID失败: " + e.getMessage());
        }
        return null;
    }

    /**
     * 设置角色的数据范围
     */
    private void setRoleDataScopes(Long roleId, JPanel dataScopePanel) throws SQLException {
        // 从数据范围面板中获取设置
        JPanel scopePanel = (JPanel) ((BorderLayout) dataScopePanel.getLayout()).getLayoutComponent(BorderLayout.CENTER);

        if (scopePanel instanceof JPanel) {
            Component[] components = scopePanel.getComponents();
            for (int i = 2; i < components.length; i += 2) {
                if (components[i] instanceof JLabel) {
                    JLabel moduleLabel = (JLabel) components[i];
                    String module = moduleLabel.getText().replace(":", "");

                    if (i + 1 < components.length && components[i + 1] instanceof JComboBox) {
                        @SuppressWarnings("unchecked")
                        JComboBox<DataScope> scopeCombo = (JComboBox<DataScope>) components[i + 1];
                        DataScope selectedScope = (DataScope) scopeCombo.getSelectedItem();

                        if (selectedScope != null) {
                            userDAO.updateRoleDataScope(roleId, module, selectedScope.getScopeId());
                        }
                    }
                }
            }
        }
    }

    /**
     * 刷新角色列表
     */
    private void refreshRoleList(DefaultListModel<String> roleListModel, Map<Long, Role> roleMap) {
        try {
            roleListModel.clear();
            roleMap.clear();

            List<Role> roles = userDAO.getAllRoles();
            for (Role role : roles) {
                String displayText = String.format("%d - %s", role.getRoleId(), role.getRoleName());
                roleListModel.addElement(displayText);
                roleMap.put(role.getRoleId(), role);
            }

            System.out.println("✅ 角色列表刷新完成，共 " + roles.size() + " 个角色");
        } catch (SQLException e) {
            System.err.println("❌ 刷新角色列表失败: " + e.getMessage());
            showError("刷新角色列表失败: " + e.getMessage());
        }
    }

    private void showAddConstraintDialog(List<Role> roles, JTable constraintTable, DefaultTableModel model) {
        JDialog dialog = new JDialog(mainFrame, "添加角色约束", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JComboBox<Role> roleCombo = new JComboBox<>(roles.toArray(new Role[0]));
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"MUTUAL_EXCLUSION", "CARDINALITY", "TEMPORAL"});
        JComboBox<Role> relatedRoleCombo = new JComboBox<>(roles.toArray(new Role[0]));
        JTextField maxCountField = new JTextField();
        JTextField startTimeField = new JTextField("09:00:00");
        JTextField endTimeField = new JTextField("17:00:00");
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        formPanel.add(new JLabel("约束类型:*"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("角色:*"));
        formPanel.add(roleCombo);
        formPanel.add(new JLabel("相关角色:"));
        formPanel.add(relatedRoleCombo);
        formPanel.add(new JLabel("最大数量:"));
        formPanel.add(maxCountField);
        formPanel.add(new JLabel("开始时间:"));
        formPanel.add(startTimeField);
        formPanel.add(new JLabel("结束时间:"));
        formPanel.add(endTimeField);
        formPanel.add(new JLabel("描述:"));
        formPanel.add(new JScrollPane(descArea));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = createPrimaryButton("保存");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            try {
                Role selectedRole = (Role) roleCombo.getSelectedItem();
                String constraintType = (String) typeCombo.getSelectedItem();
                Role relatedRole = (Role) relatedRoleCombo.getSelectedItem();

                RoleConstraint constraint = new RoleConstraint();
                constraint.setRoleId(selectedRole.getRoleId());
                constraint.setConstraintType(RoleConstraint.ConstraintType.valueOf(constraintType));

                if (relatedRole != null) {
                    constraint.setRelatedRoleId(relatedRole.getRoleId());
                }

                if (!maxCountField.getText().trim().isEmpty()) {
                    constraint.setMaxCount(Integer.parseInt(maxCountField.getText().trim()));
                }

                if (!startTimeField.getText().trim().isEmpty()) {
                    constraint.setStartTime(Time.valueOf(startTimeField.getText().trim()));
                }

                if (!endTimeField.getText().trim().isEmpty()) {
                    constraint.setEndTime(Time.valueOf(endTimeField.getText().trim()));
                }

                constraint.setDescription(descArea.getText().trim());

                boolean success = userDAO.createRoleConstraint(constraint);
                if (success) {
                    showInfo("角色约束添加成功!");
                    dialog.dispose();
                    refreshConstraintTable(model);
                } else {
                    showError("添加失败!");
                }
            } catch (Exception ex) {
                showError("添加失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showAddInheritanceDialog(List<Role> roles, JTable inheritanceTable, DefaultTableModel model) {
        JDialog dialog = new JDialog(mainFrame, "添加角色继承", true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JComboBox<Role> parentRoleCombo = new JComboBox<>(roles.toArray(new Role[0]));
        JComboBox<Role> childRoleCombo = new JComboBox<>(roles.toArray(new Role[0]));

        formPanel.add(new JLabel("父角色:*"));
        formPanel.add(parentRoleCombo);
        formPanel.add(new JLabel("子角色:*"));
        formPanel.add(childRoleCombo);

        JPanel buttonPanel = new JPanel();
        JButton saveButton = createPrimaryButton("保存");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            try {
                Role parentRole = (Role) parentRoleCombo.getSelectedItem();
                Role childRole = (Role) childRoleCombo.getSelectedItem();

                if (parentRole.getRoleId().equals(childRole.getRoleId())) {
                    showWarning("父角色和子角色不能相同!");
                    return;
                }

                boolean success = userDAO.createRoleInheritance(parentRole.getRoleId(), childRole.getRoleId());
                if (success) {
                    showInfo("角色继承关系添加成功!");
                    dialog.dispose();
                    refreshInheritanceTable(model);
                } else {
                    showError("添加失败!");
                }
            } catch (Exception ex) {
                showError("添加失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void deleteRoleConstraint(Long constraintId, JTable table, DefaultTableModel model) {
        int result = JOptionPane.showConfirmDialog(mainFrame,
                "确定要删除这个角色约束吗？此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                boolean success = userDAO.deleteRoleConstraint(constraintId);
                if (success) {
                    showInfo("角色约束删除成功!");
                    refreshConstraintTable(model);
                } else {
                    showError("删除失败!");
                }
            } catch (SQLException e) {
                showError("删除失败: " + e.getMessage());
            }
        }
    }

    private void deleteRoleInheritance(Long inheritanceId, JTable table, DefaultTableModel model) {
        int result = JOptionPane.showConfirmDialog(mainFrame,
                "确定要删除这个角色继承关系吗？此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                boolean success = userDAO.deleteRoleInheritance(inheritanceId);
                if (success) {
                    showInfo("角色继承关系删除成功!");
                    refreshInheritanceTable(model);
                } else {
                    showError("删除失败!");
                }
            } catch (SQLException e) {
                showError("删除失败: " + e.getMessage());
            }
        }
    }

    private void refreshConstraintTable(DefaultTableModel model) {
        try {
            model.setRowCount(0);
            List<RoleConstraint> constraints = userDAO.getAllRoleConstraints();

            for (RoleConstraint constraint : constraints) {
                model.addRow(new Object[]{
                        constraint.getConstraintId(),
                        constraint.getConstraintType(),
                        constraint.getRoleName(),
                        constraint.getRelatedRoleName(),
                        constraint.getMaxCount(),
                        constraint.getStartTime(),
                        constraint.getEndTime(),
                        constraint.getDescription(),
                        "删除"
                });
            }
        } catch (SQLException e) {
            showError("刷新约束数据失败: " + e.getMessage());
        }
    }

    private void refreshInheritanceTable(DefaultTableModel model) {
        try {
            model.setRowCount(0);
            List<RoleInheritance> inheritances = userDAO.getAllRoleInheritances();

            for (RoleInheritance inheritance : inheritances) {
                model.addRow(new Object[]{
                        inheritance.getInheritanceId(),
                        inheritance.getParentRoleName(),
                        inheritance.getChildRoleName(),
                        "删除"
                });
            }
        } catch (SQLException e) {
            showError("刷新继承数据失败: " + e.getMessage());
        }
    }


    private void showSystemConfigDialog() {
        showInfo("系统配置功能开发中...");
    }

    private void performDataBackup() {
        showInfo("数据备份功能开发中...");
    }

    private void showAuditLog() {
        showInfo("审计日志功能开发中...");
    }

    // 辅助方法
    private String getUserName(Long userId) {
        if (userId == null) return "未知";
        try {
            User user = userDAO.getUserById(userId);
            return user != null ? user.getFullName() : "用户不存在";
        } catch (SQLException e) {
            return "查询错误";
        }
    }

    /**
     * 记录需求变更日志
     */
//    private void recordRequirementChange(Long reqId, String changeType, String description) {
//        try {
//            String sql = "INSERT INTO RequirementChange (req_id, changed_by, change_type, reason) VALUES (?, ?, ?, ?)";
//            try (Connection conn = DatabaseConfig.getConnection();
//                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
//                pstmt.setLong(1, reqId);
//                pstmt.setLong(2, currentUser.getUserId());
//                pstmt.setString(3, changeType);
//                pstmt.setString(4, description);
//                pstmt.executeUpdate();
//            }
//            System.out.println("✅ 记录需求变更: " + description);
//        } catch (SQLException e) {
//            System.err.println("❌ 记录变更日志失败: " + e.getMessage());
//        }
//    }
    /**
     * 记录需求变更日志（包含旧值和新值）
     */
    private void recordRequirementChange(Long reqId, String changeType, String oldValue, String newValue, String reason) {
        try {
            RequirementChange change = new RequirementChange(reqId, currentUser.getUserId(), changeType, oldValue, newValue, reason);
            RequirementChangeDAO changeDAO = new RequirementChangeDAO();
            changeDAO.createChange(change);

            System.out.println("✅ 记录需求变更: " + changeType + " | 旧值: " + oldValue + " | 新值: " + newValue);
        } catch (SQLException e) {
            System.err.println("❌ 记录变更日志失败: " + e.getMessage());
        }
    }

    /**
     * 重载方法，向后兼容
     */
    private void recordRequirementChange(Long reqId, String changeType, String description) {
        recordRequirementChange(reqId, changeType, "", "", description);
    }

    /**
     * 记录用户变更日志
     */
    private void recordUserChange(Long userId, String changeType, String description) {
        try {
            String sql = "INSERT INTO UserChange (user_id, changed_by, change_type, reason) VALUES (?, ?, ?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setLong(1, userId);
                pstmt.setLong(2, currentUser.getUserId());
                pstmt.setString(3, changeType);
                pstmt.setString(4, description);
                pstmt.executeUpdate();
            }
            System.out.println("✅ 记录用户变更: " + description);
        } catch (SQLException e) {
            System.err.println("❌ 记录用户变更日志失败: " + e.getMessage());
        }
    }

    /**
     * 显示需求获取记录对话框
     */
//    private void showRequirementAcquisitionDialog(Long reqId) {
//        if (!canManageRequirements) {
//            showError("您没有权限管理需求获取记录!");
//            return;
//        }
//
//        JDialog dialog = new JDialog(mainFrame, "需求获取记录管理", true);
//        dialog.setSize(800, 600);
//        dialog.setLocationRelativeTo(mainFrame);
//        dialog.setLayout(new BorderLayout());
//
//        try {
//            RequirementAcquisitionDAO acquisitionDAO = new RequirementAcquisitionDAO();
//            List<RequirementAcquisition> acquisitions = acquisitionDAO.getAcquisitionsByRequirementId(reqId);
//
//            // 创建表格
//            String[] columnNames = {"记录ID", "需求ID", "来源", "收集人", "收集时间", "备注"};
//            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
//                @Override
//                public boolean isCellEditable(int row, int column) {
//                    return false;
//                }
//            };
//
//            JTable acquisitionTable = new JTable(model);
//
//            // 填充数据
//            for (RequirementAcquisition acquisition : acquisitions) {
//                String collectorName = getUserName(acquisition.getCollectedBy());
//                model.addRow(new Object[]{
//                        acquisition.getAcqId(),
//                        acquisition.getReqId(),
//                        acquisition.getSource(),
//                        collectorName,
//                        acquisition.getCollectedDate().toString().substring(0, 16),
//                        acquisition.getNotes()
//                });
//            }
//
//            // 工具栏
//            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
//            JButton addButton = createPrimaryButton("添加获取记录");
//            JButton editButton = createPrimaryButton("编辑记录");
//            JButton deleteButton = createDangerButton("删除记录");
//            JButton refreshButton = createSecondaryButton("刷新");
//
//            addButton.addActionListener(e -> showAddAcquisitionDialog(reqId, dialog));
//            editButton.addActionListener(e -> showEditAcquisitionDialog(acquisitionTable, dialog));
//            deleteButton.addActionListener(e -> showDeleteAcquisitionDialog(acquisitionTable, dialog));
//            refreshButton.addActionListener(e -> refreshAcquisitionTable(reqId, model));
//
//            toolbar.add(addButton);
//            toolbar.add(editButton);
//            toolbar.add(deleteButton);
//            toolbar.add(refreshButton);
//
//            dialog.add(toolbar, BorderLayout.NORTH);
//            dialog.add(new JScrollPane(acquisitionTable), BorderLayout.CENTER);
//            dialog.setVisible(true);
//
//        } catch (SQLException e) {
//            showError("加载需求获取记录失败: " + e.getMessage());
//        }
//    }
    private void showRequirementAcquisitionDialog(Long reqId) {
        // 使用RBAC权限检查
        if (!checkPermission("REQUIREMENT", "update_requirement")) {
            showError("您没有权限管理需求获取记录!");
            return;
        }

        JDialog dialog = new JDialog(mainFrame, "需求获取记录管理", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            RequirementAcquisitionDAO acquisitionDAO = new RequirementAcquisitionDAO();
            List<RequirementAcquisition> acquisitions = acquisitionDAO.getAcquisitionsByRequirementId(reqId);

            // 创建表格
            String[] columnNames = {"记录ID", "需求ID", "来源", "收集人", "收集时间", "备注"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable acquisitionTable = new JTable(model);

            // 填充数据
            for (RequirementAcquisition acquisition : acquisitions) {
                String collectorName = getUserName(acquisition.getCollectedBy());
                model.addRow(new Object[]{
                        acquisition.getAcqId(),
                        acquisition.getReqId(),
                        acquisition.getSource(),
                        collectorName,
                        acquisition.getCollectedDate().toString().substring(0, 16),
                        acquisition.getNotes()
                });
            }

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = createPrimaryButton("添加获取记录");
            JButton editButton = createPrimaryButton("编辑记录");
            JButton deleteButton = createDangerButton("删除记录");
            JButton refreshButton = createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddAcquisitionDialog(reqId, dialog));
            editButton.addActionListener(e -> showEditAcquisitionDialog(acquisitionTable, dialog));
            deleteButton.addActionListener(e -> showDeleteAcquisitionDialog(acquisitionTable, dialog));
            refreshButton.addActionListener(e -> refreshAcquisitionTable(reqId, model));

            toolbar.add(addButton);
            toolbar.add(editButton);
            toolbar.add(deleteButton);
            toolbar.add(refreshButton);

            dialog.add(toolbar, BorderLayout.NORTH);
            dialog.add(new JScrollPane(acquisitionTable), BorderLayout.CENTER);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载需求获取记录失败: " + e.getMessage());
        }

    }

    /**
     * 显示添加需求获取记录对话框
     */
    private void showAddAcquisitionDialog(Long reqId, JDialog parentDialog) {
        JDialog dialog = new JDialog(parentDialog, "添加需求获取记录", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(parentDialog);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField sourceField = new JTextField();
        JTextArea notesArea = new JTextArea(4, 20);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);

        formPanel.add(new JLabel("来源:*"));
        formPanel.add(sourceField);
        formPanel.add(new JLabel("备注:"));
        formPanel.add(new JScrollPane(notesArea));

        JPanel buttonPanel = new JPanel();
        JButton saveButton = createPrimaryButton("保存");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String source = sourceField.getText().trim();
            String notes = notesArea.getText().trim();

            if (source.isEmpty()) {
                showWarning("来源不能为空!");
                return;
            }

            try {
                RequirementAcquisition acquisition = new RequirementAcquisition(
                        reqId, source, currentUser.getUserId(), notes
                );

                RequirementAcquisitionDAO acquisitionDAO = new RequirementAcquisitionDAO();
                Long acqId = acquisitionDAO.createAcquisition(acquisition);

                if (acqId != null) {
                    showInfo("需求获取记录添加成功!");
                    dialog.dispose();
                    parentDialog.dispose();
                    showRequirementAcquisitionDialog(reqId); // 重新打开刷新数据
                }
            } catch (SQLException ex) {
                showError("添加失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    /**
     * 显示需求追踪记录对话框
     */
//    private void showRequirementTraceDialog(Long reqId) {
//        if (!canManageRequirements) {
//            showError("您没有权限管理需求追踪记录!");
//            return;
//        }
//
//        JDialog dialog = new JDialog(mainFrame, "需求追踪记录管理", true);
//        dialog.setSize(800, 600);
//        dialog.setLocationRelativeTo(mainFrame);
//        dialog.setLayout(new BorderLayout());
//
//        try {
//            RequirementTraceDAO traceDAO = new RequirementTraceDAO();
//            List<RequirementTrace> traces = traceDAO.getTracesByRequirementId(reqId);
//
//            // 创建表格
//            String[] columnNames = {"记录ID", "需求ID", "关联工件", "工件类型", "关联人", "关联时间"};
//            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
//                @Override
//                public boolean isCellEditable(int row, int column) {
//                    return false;
//                }
//            };
//
//            JTable traceTable = new JTable(model);
//
//            // 填充数据
//            for (RequirementTrace trace : traces) {
//                String linkerName = getUserName(trace.getLinkedBy());
//                model.addRow(new Object[]{
//                        trace.getTraceId(),
//                        trace.getReqId(),
//                        trace.getRelatedArtifact(),
//                        trace.getArtifactType().toString(),
//                        linkerName,
//                        trace.getLinkedAt().toString().substring(0, 16)
//                });
//            }
//
//            // 工具栏
//            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
//            JButton addButton = createPrimaryButton("添加追踪记录");
//            JButton editButton = createPrimaryButton("编辑记录");
//            JButton deleteButton = createDangerButton("删除记录");
//            JButton refreshButton = createSecondaryButton("刷新");
//
//            addButton.addActionListener(e -> showAddTraceDialog(reqId, dialog));
//            editButton.addActionListener(e -> showEditTraceDialog(traceTable, dialog));
//            deleteButton.addActionListener(e -> showDeleteTraceDialog(traceTable, dialog));
//            refreshButton.addActionListener(e -> refreshTraceTable(reqId, model));
//
//            toolbar.add(addButton);
//            toolbar.add(editButton);
//            toolbar.add(deleteButton);
//            toolbar.add(refreshButton);
//
//            dialog.add(toolbar, BorderLayout.NORTH);
//            dialog.add(new JScrollPane(traceTable), BorderLayout.CENTER);
//            dialog.setVisible(true);
//
//        } catch (SQLException e) {
//            showError("加载需求追踪记录失败: " + e.getMessage());
//        }
//    }
    private void showRequirementTraceDialog(Long reqId) {
        // 使用RBAC权限检查
        if (!checkPermission("REQUIREMENT", "update_requirement")) {
            showError("您没有权限管理需求追踪记录!");
            return;
        }

        JDialog dialog = new JDialog(mainFrame, "需求追踪记录管理", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            RequirementTraceDAO traceDAO = new RequirementTraceDAO();
            List<RequirementTrace> traces = traceDAO.getTracesByRequirementId(reqId);

            // 创建表格
            String[] columnNames = {"记录ID", "需求ID", "关联工件", "工件类型", "关联人", "关联时间"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable traceTable = new JTable(model);

            // 填充数据
            for (RequirementTrace trace : traces) {
                String linkerName = getUserName(trace.getLinkedBy());
                model.addRow(new Object[]{
                        trace.getTraceId(),
                        trace.getReqId(),
                        trace.getRelatedArtifact(),
                        trace.getArtifactType().toString(),
                        linkerName,
                        trace.getLinkedAt().toString().substring(0, 16)
                });
            }

            // 工具栏
            JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton addButton = createPrimaryButton("添加追踪记录");
            JButton editButton = createPrimaryButton("编辑记录");
            JButton deleteButton = createDangerButton("删除记录");
            JButton refreshButton = createSecondaryButton("刷新");

            addButton.addActionListener(e -> showAddTraceDialog(reqId, dialog));
            editButton.addActionListener(e -> showEditTraceDialog(traceTable, dialog));
            deleteButton.addActionListener(e -> showDeleteTraceDialog(traceTable, dialog));
            refreshButton.addActionListener(e -> refreshTraceTable(reqId, model));

            toolbar.add(addButton);
            toolbar.add(editButton);
            toolbar.add(deleteButton);
            toolbar.add(refreshButton);

            dialog.add(toolbar, BorderLayout.NORTH);
            dialog.add(new JScrollPane(traceTable), BorderLayout.CENTER);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载需求追踪记录失败: " + e.getMessage());
        }

    }

    /**
     * 显示添加需求追踪记录对话框
     */
    private void showAddTraceDialog(Long reqId, JDialog parentDialog) {
        JDialog dialog = new JDialog(parentDialog, "添加需求追踪记录", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(parentDialog);
        dialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField artifactField = new JTextField();
        JComboBox<RequirementTrace.ArtifactType> typeCombo =
                new JComboBox<>(RequirementTrace.ArtifactType.values());

        formPanel.add(new JLabel("关联工件:*"));
        formPanel.add(artifactField);
        formPanel.add(new JLabel("工件类型:*"));
        formPanel.add(typeCombo);

        JPanel buttonPanel = new JPanel();
        JButton saveButton = createPrimaryButton("保存");
        JButton cancelButton = createSecondaryButton("取消");

        saveButton.addActionListener(e -> {
            String artifact = artifactField.getText().trim();
            RequirementTrace.ArtifactType artifactType =
                    (RequirementTrace.ArtifactType) typeCombo.getSelectedItem();

            if (artifact.isEmpty()) {
                showWarning("关联工件不能为空!");
                return;
            }

            try {
                RequirementTrace trace = new RequirementTrace(
                        reqId, artifact, artifactType, currentUser.getUserId()
                );

                RequirementTraceDAO traceDAO = new RequirementTraceDAO();
                Long traceId = traceDAO.createTrace(trace);

                if (traceId != null) {
                    showInfo("需求追踪记录添加成功!");
                    dialog.dispose();
                    parentDialog.dispose();
                    showRequirementTraceDialog(reqId); // 重新打开刷新数据
                }
            } catch (SQLException ex) {
                showError("添加失败: " + ex.getMessage());
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    /**
     * 刷新需求获取表格
     */
    private void refreshAcquisitionTable(Long reqId, DefaultTableModel model) {
        try {
            model.setRowCount(0);
            RequirementAcquisitionDAO acquisitionDAO = new RequirementAcquisitionDAO();
            List<RequirementAcquisition> acquisitions = acquisitionDAO.getAcquisitionsByRequirementId(reqId);

            for (RequirementAcquisition acquisition : acquisitions) {
                String collectorName = getUserName(acquisition.getCollectedBy());
                model.addRow(new Object[]{
                        acquisition.getAcqId(),
                        acquisition.getReqId(),
                        acquisition.getSource(),
                        collectorName,
                        acquisition.getCollectedDate().toString().substring(0, 16),
                        acquisition.getNotes()
                });
            }
        } catch (SQLException e) {
            showError("刷新获取记录失败: " + e.getMessage());
        }
    }

    /**
     * 刷新需求追踪表格
     */
    private void refreshTraceTable(Long reqId, DefaultTableModel model) {
        try {
            model.setRowCount(0);
            RequirementTraceDAO traceDAO = new RequirementTraceDAO();
            List<RequirementTrace> traces = traceDAO.getTracesByRequirementId(reqId);

            for (RequirementTrace trace : traces) {
                String linkerName = getUserName(trace.getLinkedBy());
                model.addRow(new Object[]{
                        trace.getTraceId(),
                        trace.getReqId(),
                        trace.getRelatedArtifact(),
                        trace.getArtifactType().toString(),
                        linkerName,
                        trace.getLinkedAt().toString().substring(0, 16)
                });
            }
        } catch (SQLException e) {
            showError("刷新追踪记录失败: " + e.getMessage());
        }
    }

    /**
     * 显示编辑需求获取记录对话框
     */
    private void showEditAcquisitionDialog(JTable acquisitionTable, JDialog parentDialog) {
        int selectedRow = acquisitionTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("请先选择要编辑的获取记录!");
            return;
        }

        Long acqId = (Long) acquisitionTable.getValueAt(selectedRow, 0);
        Long reqId = (Long) acquisitionTable.getValueAt(selectedRow, 1);

        try {
            RequirementAcquisitionDAO acquisitionDAO = new RequirementAcquisitionDAO();
            RequirementAcquisition acquisition = acquisitionDAO.getAcquisitionById(acqId);

            if (acquisition == null) {
                showError("未找到获取记录信息!");
                return;
            }

            JDialog dialog = new JDialog(parentDialog, "编辑需求获取记录", true);
            dialog.setSize(500, 400);
            dialog.setLocationRelativeTo(parentDialog);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField sourceField = new JTextField(acquisition.getSource());
            JTextArea notesArea = new JTextArea(acquisition.getNotes(), 4, 20);
            notesArea.setLineWrap(true);
            notesArea.setWrapStyleWord(true);

            formPanel.add(new JLabel("来源:*"));
            formPanel.add(sourceField);
            formPanel.add(new JLabel("备注:"));
            formPanel.add(new JScrollPane(notesArea));

            JPanel buttonPanel = new JPanel();
            JButton saveButton = createPrimaryButton("保存");
            JButton cancelButton = createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                String source = sourceField.getText().trim();
                String notes = notesArea.getText().trim();

                if (source.isEmpty()) {
                    showWarning("来源不能为空!");
                    return;
                }

                try {
                    acquisition.setSource(source);
                    acquisition.setNotes(notes);

                    boolean success = acquisitionDAO.updateAcquisition(acquisition);
                    if (success) {
                        showInfo("需求获取记录更新成功!");
                        dialog.dispose();
                        parentDialog.dispose();
                        showRequirementAcquisitionDialog(reqId);
                    } else {
                        showError("更新失败!");
                    }
                } catch (SQLException ex) {
                    showError("更新失败: " + ex.getMessage());
                }
            });

            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            dialog.add(formPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载获取记录失败: " + e.getMessage());
        }
    }

    /**
     * 显示删除需求获取记录对话框
     */
    private void showDeleteAcquisitionDialog(JTable acquisitionTable, JDialog parentDialog) {
        int selectedRow = acquisitionTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("请先选择要删除的获取记录!");
            return;
        }

        Long acqId = (Long) acquisitionTable.getValueAt(selectedRow, 0);
        Long reqId = (Long) acquisitionTable.getValueAt(selectedRow, 1);
        String source = (String) acquisitionTable.getValueAt(selectedRow, 2);

        // 确认删除对话框
        int result = JOptionPane.showConfirmDialog(parentDialog,
                "确定要删除获取记录吗？\n来源: " + source + "\n此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                RequirementAcquisitionDAO acquisitionDAO = new RequirementAcquisitionDAO();
                boolean success = acquisitionDAO.deleteAcquisition(acqId);

                if (success) {
                    showInfo("获取记录删除成功!");
                    parentDialog.dispose();
                    showRequirementAcquisitionDialog(reqId);
                } else {
                    showError("删除失败!");
                }
            } catch (SQLException e) {
                showError("删除失败: " + e.getMessage());
            }
        }
    }

    /**
     * 显示编辑需求追踪记录对话框
     */
    private void showEditTraceDialog(JTable traceTable, JDialog parentDialog) {
        int selectedRow = traceTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("请先选择要编辑的追踪记录!");
            return;
        }

        Long traceId = (Long) traceTable.getValueAt(selectedRow, 0);
        Long reqId = (Long) traceTable.getValueAt(selectedRow, 1);

        try {
            RequirementTraceDAO traceDAO = new RequirementTraceDAO();
            RequirementTrace trace = traceDAO.getTraceById(traceId);

            if (trace == null) {
                showError("未找到追踪记录信息!");
                return;
            }

            JDialog dialog = new JDialog(parentDialog, "编辑需求追踪记录", true);
            dialog.setSize(500, 400);
            dialog.setLocationRelativeTo(parentDialog);
            dialog.setLayout(new BorderLayout());

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
            formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField artifactField = new JTextField(trace.getRelatedArtifact());
            JComboBox<RequirementTrace.ArtifactType> typeCombo =
                    new JComboBox<>(RequirementTrace.ArtifactType.values());
            typeCombo.setSelectedItem(trace.getArtifactType());

            formPanel.add(new JLabel("关联工件:*"));
            formPanel.add(artifactField);
            formPanel.add(new JLabel("工件类型:*"));
            formPanel.add(typeCombo);

            JPanel buttonPanel = new JPanel();
            JButton saveButton = createPrimaryButton("保存");
            JButton cancelButton = createSecondaryButton("取消");

            saveButton.addActionListener(e -> {
                String artifact = artifactField.getText().trim();
                RequirementTrace.ArtifactType artifactType =
                        (RequirementTrace.ArtifactType) typeCombo.getSelectedItem();

                if (artifact.isEmpty()) {
                    showWarning("关联工件不能为空!");
                    return;
                }

                try {
                    trace.setRelatedArtifact(artifact);
                    trace.setArtifactType(artifactType);

                    boolean success = traceDAO.updateTrace(trace);
                    if (success) {
                        showInfo("需求追踪记录更新成功!");
                        dialog.dispose();
                        parentDialog.dispose();
                        showRequirementTraceDialog(reqId);
                    } else {
                        showError("更新失败!");
                    }
                } catch (SQLException ex) {
                    showError("更新失败: " + ex.getMessage());
                }
            });

            cancelButton.addActionListener(e -> dialog.dispose());

            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);

            dialog.add(formPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载追踪记录失败: " + e.getMessage());
        }
    }

    /**
     * 显示删除需求追踪记录对话框
     */
    private void showDeleteTraceDialog(JTable traceTable, JDialog parentDialog) {
        int selectedRow = traceTable.getSelectedRow();
        if (selectedRow == -1) {
            showWarning("请先选择要删除的追踪记录!");
            return;
        }

        Long traceId = (Long) traceTable.getValueAt(selectedRow, 0);
        Long reqId = (Long) traceTable.getValueAt(selectedRow, 1);
        String artifact = (String) traceTable.getValueAt(selectedRow, 2);
        String artifactType = (String) traceTable.getValueAt(selectedRow, 3);

        // 确认删除对话框
        int result = JOptionPane.showConfirmDialog(parentDialog,
                "确定要删除追踪记录吗？\n工件: " + artifact + "\n类型: " + artifactType + "\n此操作不可恢复！",
                "确认删除",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                RequirementTraceDAO traceDAO = new RequirementTraceDAO();
                boolean success = traceDAO.deleteTrace(traceId);

                if (success) {
                    showInfo("追踪记录删除成功!");
                    parentDialog.dispose();
                    showRequirementTraceDialog(reqId);
                } else {
                    showError("删除失败!");
                }
            } catch (SQLException e) {
                showError("删除失败: " + e.getMessage());
            }
        }
    }

    /**
     * 显示需求变更历史对话框
     */
    private void showRequirementChangeHistoryDialog(Long reqId) {
        JDialog dialog = new JDialog(mainFrame, "需求变更历史", true);
        dialog.setSize(900, 600);
        dialog.setLocationRelativeTo(mainFrame);
        dialog.setLayout(new BorderLayout());

        try {
            RequirementChangeDAO changeDAO = new RequirementChangeDAO();
            List<RequirementChange> changes = changeDAO.getChangesByRequirementId(reqId);

            // 创建表格
            String[] columnNames = {"变更ID", "变更类型", "变更人", "变更时间", "旧值", "新值", "原因"};
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable changeTable = new JTable(model);

            // 设置列宽
            changeTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // 变更ID
            changeTable.getColumnModel().getColumn(1).setPreferredWidth(100); // 变更类型
            changeTable.getColumnModel().getColumn(2).setPreferredWidth(80);  // 变更人
            changeTable.getColumnModel().getColumn(3).setPreferredWidth(120); // 变更时间
            changeTable.getColumnModel().getColumn(4).setPreferredWidth(150); // 旧值
            changeTable.getColumnModel().getColumn(5).setPreferredWidth(150); // 新值
            changeTable.getColumnModel().getColumn(6).setPreferredWidth(200); // 原因

            // 填充数据
            for (RequirementChange change : changes) {
                String changerName = getUserName(change.getChangedBy());
                model.addRow(new Object[]{
                        change.getChangeId(),
                        change.getChangeType(),
                        changerName,
                        change.getChangeDate().toString().substring(0, 16),
                        change.getOldValue(),
                        change.getNewValue(),
                        change.getReason()
                });
            }

            JScrollPane scrollPane = new JScrollPane(changeTable);
            dialog.add(scrollPane, BorderLayout.CENTER);

            // 添加关闭按钮
            JPanel buttonPanel = new JPanel();
            JButton closeButton = createSecondaryButton("关闭");
            closeButton.addActionListener(e -> dialog.dispose());
            buttonPanel.add(closeButton);

            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);

        } catch (SQLException e) {
            showError("加载变更历史失败: " + e.getMessage());
        }
    }
    private boolean canManagePermissions() {
        return checkPermission("SYSTEM", "manage_permissions");
    }


    private void showError(String message) {
        JOptionPane.showMessageDialog(mainFrame, message, "错误", JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(mainFrame, message, "警告", JOptionPane.WARNING_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(mainFrame, message, "提示", JOptionPane.INFORMATION_MESSAGE);
    }
}