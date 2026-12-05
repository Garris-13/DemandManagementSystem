import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginGUI_Fixed {
    private JFrame loginFrame;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginGUI_Fixed() {
        debugDatabaseState();
        createAndShowGUI();
    }

    private void createAndShowGUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        loginFrame = new JFrame("需求管理系统 - 登录");
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setSize(400, 350);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("需求管理系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 100, 200));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        JLabel userLabel = new JLabel("用户名:");
        usernameField = new JTextField();
        JLabel passLabel = new JLabel("密码:");
        passwordField = new JPasswordField();
        JButton loginBtn = new JButton("登录");
        JButton registerBtn = new JButton("注册");
        JButton cancelBtn = new JButton("取消");

        loginBtn.setBackground(new Color(0, 120, 215));
        loginBtn.setForeground(Color.BLACK); // 改为黑色字体
        loginBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));

        registerBtn.setBackground(new Color(40, 167, 69));
        registerBtn.setForeground(Color.BLACK); // 改为黑色字体
        registerBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));

        cancelBtn.setForeground(Color.BLACK); // 改为黑色字体
        cancelBtn.setFont(new Font("微软雅黑", Font.BOLD, 14));

        formPanel.add(userLabel);
        formPanel.add(usernameField);
        formPanel.add(passLabel);
        formPanel.add(passwordField);
        formPanel.add(loginBtn);
        formPanel.add(registerBtn);
        formPanel.add(cancelBtn);
        formPanel.add(new JLabel());

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JLabel statusLabel = new JLabel(getDatabaseStatus(), JLabel.CENTER);
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        statusLabel.setForeground(Color.GRAY);
        mainPanel.add(statusLabel, BorderLayout.SOUTH);

        loginBtn.addActionListener(e -> handleLogin());
        registerBtn.addActionListener(e -> showRegisterDialog());
        cancelBtn.addActionListener(e -> System.exit(0));
        passwordField.addActionListener(e -> handleLogin());

        loginFrame.add(mainPanel);
        loginFrame.setVisible(true);
        showAvailableAccounts();
    }

    private void showRegisterDialog() {
        JDialog registerDialog = new JDialog(loginFrame, "用户注册", true);
        registerDialog.setSize(400, 450);
        registerDialog.setLocationRelativeTo(loginFrame);
        registerDialog.setLayout(new GridLayout(0, 2, 10, 10));

        JLabel usernameLabel = new JLabel("用户名:*");
        JTextField regUsernameField = new JTextField();

        JLabel passwordLabel = new JLabel("密码:*");
        JPasswordField regPasswordField = new JPasswordField();

        JLabel confirmPasswordLabel = new JLabel("确认密码:*");
        JPasswordField regConfirmPasswordField = new JPasswordField();

        JLabel fullNameLabel = new JLabel("真实姓名:*");
        JTextField fullNameField = new JTextField();

        JLabel emailLabel = new JLabel("邮箱:*");
        JTextField emailField = new JTextField();

        JLabel departmentLabel = new JLabel("部门:");
        JTextField departmentField = new JTextField();

        JLabel roleLabel = new JLabel("角色:*");
        String[] roles = {"需求管理人员", "需求开发人员"}; // 注册时不能选择系统管理员
        JComboBox<String> roleComboBox = new JComboBox<>(roles);

        JButton submitButton = new JButton("注册");
        JButton cancelButton = new JButton("取消");

        submitButton.setBackground(new Color(40, 167, 69));
        submitButton.setForeground(Color.BLACK); // 改为黑色字体

        cancelButton.setForeground(Color.BLACK); // 改为黑色字体

        registerDialog.add(usernameLabel);
        registerDialog.add(regUsernameField);
        registerDialog.add(passwordLabel);
        registerDialog.add(regPasswordField);
        registerDialog.add(confirmPasswordLabel);
        registerDialog.add(regConfirmPasswordField);
        registerDialog.add(fullNameLabel);
        registerDialog.add(fullNameField);
        registerDialog.add(emailLabel);
        registerDialog.add(emailField);
        registerDialog.add(departmentLabel);
        registerDialog.add(departmentField);
        registerDialog.add(roleLabel);
        registerDialog.add(roleComboBox);
        registerDialog.add(submitButton);
        registerDialog.add(cancelButton);

        submitButton.addActionListener(e -> {
            String username = regUsernameField.getText().trim();
            String password = new String(regPasswordField.getPassword());
            String confirmPassword = new String(regConfirmPasswordField.getPassword());
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String department = departmentField.getText().trim();
            String selectedRole = (String) roleComboBox.getSelectedItem();

            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(registerDialog, "带*的字段为必填项!", "输入错误", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(registerDialog, "两次输入的密码不一致!", "密码错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                boolean success = registerNewUser(username, password, fullName, email, department, selectedRole);
                if (success) {
                    JOptionPane.showMessageDialog(registerDialog,
                            "注册成功!\n用户名: " + username + "\n角色: " + selectedRole,
                            "注册成功", JOptionPane.INFORMATION_MESSAGE);
                    registerDialog.dispose();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(registerDialog,
                        "注册失败: " + ex.getMessage(), "注册错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> registerDialog.dispose());
        registerDialog.setVisible(true);
    }

    private boolean registerNewUser(String username, String password, String fullName,
                                    String email, String department, String roleName) throws SQLException {
        UserDAO userDAO = new UserDAO();

        User existingUser = userDAO.getUserByUsername(username);
        if (existingUser != null) {
            throw new SQLException("用户名已存在!");
        }

        if (isEmailExists(email)) {
            throw new SQLException("邮箱已被注册!");
        }

        User newUser = new User(username, fullName, email, password, department);
        newUser.setStatus(User.UserStatus.ACTIVE);

        Long userId = userDAO.createUser(newUser);

        if (userId != null) {
            Long roleId = getRoleIdByRoleName(roleName);
            if (roleId != null) {
                assignRoleToUser(userId, roleId);
                System.out.println("✅ 新用户注册成功: " + username + " 角色: " + roleName);
            }
            return true;
        }
        return false;
    }

    private boolean isEmailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM User WHERE email = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private Long getRoleIdByRoleName(String roleName) throws SQLException {
        String sql = "SELECT role_id FROM Role WHERE role_name = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roleName);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getLong("role_id");
            }
            return null;
        }
    }

    private void assignRoleToUser(Long userId, Long roleId) throws SQLException {
        String sql = "INSERT INTO UserRole (user_id, role_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            pstmt.setLong(2, roleId);
            pstmt.executeUpdate();
        }
    }

    private String getDatabaseStatus() {
        try {
            if (DatabaseConfig.testSimpleConnection()) {
                UserDAO userDAO = new UserDAO();
                int userCount = userDAO.getAllUsers().size();
                return String.format("数据库连接正常 - 共有 %d 个用户", userCount);
            }
        } catch (Exception e) {
        }
        return "数据库连接异常";
    }

    private void debugDatabaseState() {
        System.out.println("\n🔍 === 数据库调试信息 ===");

        try (Connection conn = DatabaseConfig.getConnection()) {
            System.out.println("1. 角色表数据:");
            String roleSql = "SELECT * FROM Role ORDER BY role_id";
            try (PreparedStatement pstmt = conn.prepareStatement(roleSql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    System.out.printf("   ID: %d, 名称: %s, 描述: %s%n",
                            rs.getLong("role_id"), rs.getString("role_name"), rs.getString("description"));
                }
            }

            System.out.println("2. 用户角色关联:");
            String userRoleSql = "SELECT u.user_id, u.username, r.role_id, r.role_name " +
                    "FROM User u LEFT JOIN UserRole ur ON u.user_id = ur.user_id " +
                    "LEFT JOIN Role r ON ur.role_id = r.role_id " +
                    "ORDER BY u.user_id";
            try (PreparedStatement pstmt = conn.prepareStatement(userRoleSql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Long roleId = rs.getLong("role_id");
                    String roleName = rs.getString("role_name");
                    System.out.printf("   用户: %s -> 角色: %s%n",
                            rs.getString("username"),
                            roleName != null ? roleName : "未分配");
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ 数据库调试失败: " + e.getMessage());
        }
        System.out.println("==========================================\n");
    }

    private void showAvailableAccounts() {
        System.out.println("👉 可用测试账户:");
        System.out.println("   系统管理员: admin / admin123");
        System.out.println("   需求管理人员: manager1 / manager123");
        System.out.println("   需求开发人员: dev1 / dev123");
        System.out.println("==========================================\n");
    }

//    private void handleLogin() {
//        String username = usernameField.getText().trim();
//        String password = new String(passwordField.getPassword());
//
//        if (username.isEmpty() || password.isEmpty()) {
//            showMessage("用户名和密码不能为空!", "警告", JOptionPane.WARNING_MESSAGE);
//            return;
//        }
//
//        try {
//            User user = authenticateUserFromDatabase(username, password);
//            if (user != null) {
//                loginSuccess(user);
//            } else {
//                showMessage("用户名或密码错误!", "登录失败", JOptionPane.ERROR_MESSAGE);
//                passwordField.setText("");
//            }
//        } catch (Exception e) {
//            showMessage("登录失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
//        }
//    }

    //增加diabled用户的特别提示
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showMessage("用户名和密码不能为空!", "警告", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = authenticateUserFromDatabase(username, password);
            if (user != null) {
                loginSuccess(user);
            } else {
                // 获取用户信息以确定具体原因
                UserDAO userDAO = new UserDAO();
                User checkUser = userDAO.getUserByUsername(username);

                if (checkUser == null) {
                    showMessage("用户名或密码错误!", "登录失败", JOptionPane.ERROR_MESSAGE);
                } else if (checkUser.getStatus() == User.UserStatus.DISABLED) {
                    showMessage("此用户被冻结，请联系管理员!", "登录失败", JOptionPane.ERROR_MESSAGE);
                } else if (!userDAO.validateUserPassword(username, password)) {
                    showMessage("用户名或密码错误!", "登录失败", JOptionPane.ERROR_MESSAGE);
                } else {
                    showMessage("登录失败，未知原因!", "登录失败", JOptionPane.ERROR_MESSAGE);
                }

                passwordField.setText("");
            }
        } catch (Exception e) {
            showMessage("登录失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

//    private User authenticateUserFromDatabase(String username, String password) throws SQLException {
//        System.out.println("🔐 认证用户: " + username);
//
//        UserDAO userDAO = new UserDAO();
//        User user = userDAO.getUserByUsername(username);
//        if (user == null) {
//            System.out.println("❌ 用户不存在");
//            return null;
//        }
//
//        if (!userDAO.validateUserPassword(username, password)) {
//            System.out.println("❌ 密码错误");
//            return null;
//        }
//
//        if (user.getStatus() != User.UserStatus.ACTIVE) {
//            System.out.println("❌ 账户被禁用");
//            return null;
//        }
//
//        Role userRole = getUserRoleFromDatabase(user.getUserId());
//        user.setRole(userRole);
//
//        System.out.println("✅ 认证成功: " + user.getFullName() + " -> 角色: " + user.getRole().getRoleName());
//        return user;
//    }

    //增加了disabled用户的冻结提示
private User authenticateUserFromDatabase(String username, String password) throws SQLException {
    System.out.println("🔐 认证用户: " + username);

    UserDAO userDAO = new UserDAO();
    User user = userDAO.getUserByUsername(username);
    if (user == null) {
        System.out.println("❌ 用户不存在");
        return null;
    }

    if (!userDAO.validateUserPassword(username, password)) {
        System.out.println("❌ 密码错误");
        return null;
    }

    // 修改这里的提示信息
    if (user.getStatus() != User.UserStatus.ACTIVE) {
        System.out.println("❌ 账户被禁用");
        // 这里可以记录更详细的日志，但给用户的提示信息需要在调用处修改
        return null;
    }

    Role userRole = getUserRoleFromDatabase(user.getUserId());
    user.setRole(userRole);

    System.out.println("✅ 认证成功: " + user.getFullName() + " -> 角色: " + user.getRole().getRoleName());
    return user;
}

    private Role getUserRoleFromDatabase(Long userId) throws SQLException {
        String sql = "SELECT r.role_id, r.role_name, r.description " +
                "FROM Role r " +
                "JOIN UserRole ur ON r.role_id = ur.role_id " +
                "WHERE ur.user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Role role = new Role();
                role.setRoleId(rs.getLong("role_id"));
                role.setRoleName(rs.getString("role_name"));
                role.setDescription(rs.getString("description"));
                return role;
            } else {
                return createDefaultRole();
            }
        }
    }

    private Role createDefaultRole() {
        Role role = new Role();
        role.setRoleId(5L);
        role.setRoleName("普通用户");
        role.setDescription("基本查看权限");
        return role;
    }

    private void loginSuccess(User user) {
        updateLastLoginTime(user);
        loginFrame.dispose();

        System.out.println("🎉 登录成功!");
        System.out.println("   姓名: " + user.getFullName());
        System.out.println("   角色: " + user.getRole().getRoleName());

        SwingUtilities.invokeLater(() -> {
            try {
                new RequirementManagementGUI(user);
            } catch (Exception e) {
                showMessage("启动主界面失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                new LoginGUI_Fixed();
            }
        });
    }

    private void updateLastLoginTime(User user) {
        try {
            String sql = "UPDATE User SET last_login = NOW() WHERE user_id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setLong(1, user.getUserId());
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("更新登录时间失败: " + e.getMessage());
        }
    }

    private void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(loginFrame, message, title, messageType);
    }

    public static void main(String[] args) {
        System.out.println("🚀 启动需求管理系统...");
        new LoginGUI_Fixed();
    }
}